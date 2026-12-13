package com.example.game.coop

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.engine.WorldUiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.math.abs

sealed interface CoopUiState<out T> {
    data object Loading : CoopUiState<Nothing>
    data class Success<T>(val data: T) : CoopUiState<T>
    data class Error(val message: String) : CoopUiState<Nothing>
}

data class CoopLiveRoomData(
    val room: CoopWorldRoom? = null,
    val players: List<CoopPlayerPresence> = emptyList(),
    val messages: List<CoopChatMessage> = emptyList()
)

data class CoopControlState(
    val nicknameInput: String = "",
    val worldNameInput: String = "",
    val joinCodeInput: String = "",
    val shirtIndex: Int = 0,
    val wearingCap: Boolean = false,
    val wearingGlasses: Boolean = false,
    val isBusy: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val activeRoomCode: String? = null,
    val seenRoomLoaded: Boolean = false,
    val pendingGiftGold: Pair<String, Int>? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class CoopViewModel(
    private val repo: CoopRepository,
    val currentUserId: String,
    initialDisplayName: String
) : ViewModel() {

    private val _control = MutableStateFlow(
        CoopControlState(
            nicknameInput = CoopRepository.sanitizeNickname(initialDisplayName.ifBlank { "KuşSever" })
        )
    )
    val control: StateFlow<CoopControlState> = _control.asStateFlow()

    private val activeRoomCodeFlow = MutableStateFlow<String?>(null)

    val profileState: StateFlow<CoopUiState<CoopUserProfile?>> = repo.observeUserProfile(currentUserId)
        .map<CoopUserProfile?, CoopUiState<CoopUserProfile?>> { profile ->
            if (profile != null) {
                val cur = _control.value
                if (!cur.isBusy && cur.activeRoomCode == null) {
                    _control.value = cur.copy(
                        nicknameInput = profile.nickname,
                        shirtIndex = profile.shirtIndex.coerceIn(0, 7),
                        wearingCap = profile.wearingCap,
                        wearingGlasses = profile.wearingGlasses
                    )
                }
            }
            CoopUiState.Success(profile)
        }
        .catch { error ->
            val fsError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Profile stream error", root)
            emit(CoopUiState.Error(formatFriendlyCoopError(root)))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CoopUiState.Loading
        )

    val liveRoomState: StateFlow<CoopUiState<CoopLiveRoomData>> = activeRoomCodeFlow
        .flatMapLatest { code ->
            if (code.isNullOrBlank()) {
                flowOf(CoopUiState.Success(CoopLiveRoomData()))
            } else {
                combine(
                    repo.observeWorldRoom(code),
                    repo.observeRoomPlayers(code, currentUserId),
                    repo.observeRoomMessages(code, currentUserId)
                ) { room, players, messages ->
                    CoopLiveRoomData(
                        room = room,
                        players = players,
                        messages = messages
                    )
                }
                    .map<CoopLiveRoomData, CoopUiState<CoopLiveRoomData>> { data ->
                        if (data.room != null && !_control.value.seenRoomLoaded) {
                            _control.value = _control.value.copy(seenRoomLoaded = true)
                        } else if (data.room == null && _control.value.seenRoomLoaded) {
                            // Host closed/deleted room cleanly
                            activeRoomCodeFlow.value = null
                            _control.value = _control.value.copy(
                                activeRoomCode = null,
                                seenRoomLoaded = false,
                                infoMessage = "Oda sahibi dünyayı kapattı."
                            )
                        }
                        CoopUiState.Success(data)
                    }
                    .catch { error ->
                        val fsError = generateSequence(error) { it.cause }
                            .filterIsInstance<FirebaseFirestoreException>()
                            .firstOrNull()
                        if (fsError == null && error is CancellationException) throw error
                        val root = fsError ?: error
                        Log.w(TAG, "Room stream error", root)
                        emit(CoopUiState.Error(formatFriendlyCoopError(root)))
                    }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CoopUiState.Success(CoopLiveRoomData())
        )

    private var lastSyncedX = Float.NaN
    private var lastSyncedY = Float.NaN
    private var lastSyncedZ = Float.NaN
    private var lastSyncedYaw = Float.NaN
    private var lastSyncedZone = ""
    private var lastSyncedCity = ""
    private var lastSyncedVehicle = ""
    private var lastSyncedMembers: List<String> = emptyList()
    private var lastSyncMs = 0L
    private var activeEmoteText: String = ""
    private var activeEmoteUntilMs: Long = 0L
    private var emoteJob: Job? = null
    private val claimedGiftIds = HashSet<String>(32)
    private var roomJoinedAtEpochSec: Long = 0L

    fun updateNickname(value: String) {
        _control.value = _control.value.copy(nicknameInput = value.take(24), errorMessage = null)
    }

    fun updateWorldName(value: String) {
        _control.value = _control.value.copy(worldNameInput = value.take(40), errorMessage = null)
    }

    fun updateJoinCode(value: String) {
        val cleaned = value.uppercase().filter { it.isLetterOrDigit() }.take(6)
        _control.value = _control.value.copy(joinCodeInput = cleaned, errorMessage = null)
    }

    fun selectShirt(index: Int) {
        _control.value = _control.value.copy(shirtIndex = index.coerceIn(0, 7))
        forceNextPresenceSync()
    }

    fun toggleCap() {
        _control.value = _control.value.copy(wearingCap = !_control.value.wearingCap)
        forceNextPresenceSync()
    }

    fun toggleGlasses() {
        _control.value = _control.value.copy(wearingGlasses = !_control.value.wearingGlasses)
        forceNextPresenceSync()
    }

    fun clearMessages() {
        _control.value = _control.value.copy(errorMessage = null, infoMessage = null)
    }

    fun saveProfileOnly() {
        val c = _control.value
        if (c.nicknameInput.trim().length < 3) {
            _control.value = c.copy(errorMessage = "Kullanıcı adı en az 3 karakter olmalı.")
            return
        }
        viewModelScope.launch {
            _control.value = _control.value.copy(isBusy = true, errorMessage = null)
            val res = repo.saveUserProfile(
                userId = currentUserId,
                nickname = c.nicknameInput,
                shirtIndex = c.shirtIndex,
                wearingCap = c.wearingCap,
                wearingGlasses = c.wearingGlasses,
                lastRoomCode = c.activeRoomCode
            )
            _control.value = _control.value.copy(
                isBusy = false,
                infoMessage = if (res.isSuccess) "Profil ve görünüm kaydedildi." else null,
                errorMessage = res.exceptionOrNull()?.let { formatFriendlyCoopError(it) }
            )
        }
    }

    fun createWorldRoom(worldState: WorldUiState) {
        val c = _control.value
        if (c.nicknameInput.trim().length < 3) {
            _control.value = c.copy(errorMessage = "Önce en az 3 harfli bir kullanıcı adı yaz.")
            return
        }
        viewModelScope.launch {
            _control.value = _control.value.copy(isBusy = true, errorMessage = null, infoMessage = null)
            repo.saveUserProfile(
                userId = currentUserId,
                nickname = c.nicknameInput,
                shirtIndex = c.shirtIndex,
                wearingCap = c.wearingCap,
                wearingGlasses = c.wearingGlasses,
                lastRoomCode = null
            )
            val res = repo.createWorldRoom(
                nickname = c.nicknameInput,
                worldName = c.worldNameInput,
                cityId = worldState.player.currentCityId,
                zoneName = worldState.activeZone.name,
                posX = worldState.playerX,
                posY = worldState.playerFloorY,
                posZ = worldState.playerZ,
                yawDeg = worldState.yawDeg,
                vehicleName = worldState.player.activeVehicle.name,
                shirtIndex = c.shirtIndex,
                wearingCap = c.wearingCap,
                wearingGlasses = c.wearingGlasses
            )
            res.onSuccess { room ->
                roomJoinedAtEpochSec = System.currentTimeMillis() / 1000L - 5L
                claimedGiftIds.clear()
                forceNextPresenceSync()
                activeRoomCodeFlow.value = room.roomCode
                repo.saveUserProfile(
                    userId = currentUserId,
                    nickname = c.nicknameInput,
                    shirtIndex = c.shirtIndex,
                    wearingCap = c.wearingCap,
                    wearingGlasses = c.wearingGlasses,
                    lastRoomCode = room.roomCode
                )
                _control.value = _control.value.copy(
                    isBusy = false,
                    activeRoomCode = room.roomCode,
                    seenRoomLoaded = true,
                    infoMessage = "Dünya kuruldu! Kodun: ${room.roomCode}"
                )
            }.onFailure { err ->
                _control.value = _control.value.copy(
                    isBusy = false,
                    errorMessage = formatFriendlyCoopError(err)
                )
            }
        }
    }

    fun joinWorldRoom(worldState: WorldUiState) {
        val c = _control.value
        if (c.nicknameInput.trim().length < 3) {
            _control.value = c.copy(errorMessage = "Önce en az 3 harfli bir kullanıcı adı yaz.")
            return
        }
        val code = c.joinCodeInput.trim().uppercase()
        if (code.length != 6) {
            _control.value = c.copy(errorMessage = "Lütfen 6 haneli Dünya Kodunu eksiksiz gir.")
            return
        }
        viewModelScope.launch {
            _control.value = _control.value.copy(isBusy = true, errorMessage = null, infoMessage = null)
            repo.saveUserProfile(
                userId = currentUserId,
                nickname = c.nicknameInput,
                shirtIndex = c.shirtIndex,
                wearingCap = c.wearingCap,
                wearingGlasses = c.wearingGlasses,
                lastRoomCode = code
            )
            val res = repo.joinWorldRoom(
                rawCode = code,
                nickname = c.nicknameInput,
                cityId = worldState.player.currentCityId,
                zoneName = worldState.activeZone.name,
                posX = worldState.playerX,
                posY = worldState.playerFloorY,
                posZ = worldState.playerZ,
                yawDeg = worldState.yawDeg,
                vehicleName = worldState.player.activeVehicle.name,
                shirtIndex = c.shirtIndex,
                wearingCap = c.wearingCap,
                wearingGlasses = c.wearingGlasses
            )
            res.onSuccess { room ->
                roomJoinedAtEpochSec = System.currentTimeMillis() / 1000L - 2L
                claimedGiftIds.clear()
                forceNextPresenceSync()
                activeRoomCodeFlow.value = room.roomCode
                _control.value = _control.value.copy(
                    isBusy = false,
                    activeRoomCode = room.roomCode,
                    seenRoomLoaded = true,
                    infoMessage = "${room.worldName} dünyasına katıldın!"
                )
            }.onFailure { err ->
                _control.value = _control.value.copy(
                    isBusy = false,
                    errorMessage = formatFriendlyCoopError(err)
                )
            }
        }
    }

    fun toggleRoomOpen(open: Boolean) {
        val code = _control.value.activeRoomCode ?: return
        viewModelScope.launch {
            val res = repo.toggleRoomOpen(code, open)
            if (res.isFailure) {
                _control.value = _control.value.copy(
                    errorMessage = res.exceptionOrNull()?.let { formatFriendlyCoopError(it) }
                )
            } else {
                _control.value = _control.value.copy(
                    infoMessage = if (open) "Dünya yeni katılımlara açıldı." else "Dünya kilitlendi (yeni giriş kapalı)."
                )
            }
        }
    }

    fun leaveRoom() {
        val code = _control.value.activeRoomCode ?: return
        val roomStateData = (liveRoomState.value as? CoopUiState.Success)?.data?.room
        val isHost = roomStateData?.hostUid == currentUserId
        viewModelScope.launch {
            _control.value = _control.value.copy(isBusy = true)
            activeRoomCodeFlow.value = null
            val res = repo.leaveWorldRoom(code, isHost)
            _control.value = _control.value.copy(
                isBusy = false,
                activeRoomCode = null,
                seenRoomLoaded = false,
                infoMessage = if (isHost) "Dünya odası kapatıldı." else "Dünyadan ayrıldın.",
                errorMessage = res.exceptionOrNull()?.let { formatFriendlyCoopError(it) }
            )
        }
    }

    suspend fun cleanupBeforeSignOut() {
        val code = _control.value.activeRoomCode
        val roomStateData = (liveRoomState.value as? CoopUiState.Success)?.data?.room
        val isHost = roomStateData?.hostUid == currentUserId
        activeRoomCodeFlow.value = null
        _control.value = _control.value.copy(activeRoomCode = null, seenRoomLoaded = false)
        if (!code.isNullOrBlank()) {
            repo.leaveWorldRoom(code, isHost)
        }
    }

    fun sendChatMessage(text: String) {
        val code = _control.value.activeRoomCode ?: return
        val room = (liveRoomState.value as? CoopUiState.Success)?.data?.room ?: return
        val clean = text.trim()
        if (clean.isEmpty()) return
        viewModelScope.launch {
            val res = repo.sendRoomMessage(
                roomCode = code,
                senderName = _control.value.nicknameInput,
                text = clean,
                kind = CoopMsgKind.CHAT,
                memberUids = room.memberUids
            )
            if (res.isFailure) {
                _control.value = _control.value.copy(
                    errorMessage = res.exceptionOrNull()?.let { formatFriendlyCoopError(it) }
                )
            }
        }
    }

    fun sendQuickEmote(emote: String, worldState: WorldUiState) {
        val code = _control.value.activeRoomCode ?: return
        val room = (liveRoomState.value as? CoopUiState.Success)?.data?.room ?: return
        activeEmoteText = emote.take(40)
        activeEmoteUntilMs = System.currentTimeMillis() + 4500L
        forceNextPresenceSync()
        syncPresenceTick(worldState, force = true)
        emoteJob?.cancel()
        emoteJob = viewModelScope.launch {
            repo.sendRoomMessage(
                roomCode = code,
                senderName = _control.value.nicknameInput,
                text = emote,
                kind = CoopMsgKind.EMOTE,
                memberUids = room.memberUids
            )
            delay(4600L)
            activeEmoteText = ""
            forceNextPresenceSync()
        }
    }

    fun sendGoldGift(targetUid: String, targetName: String, amount: Int = 50): Boolean {
        val code = _control.value.activeRoomCode ?: return false
        val room = (liveRoomState.value as? CoopUiState.Success)?.data?.room ?: return false
        viewModelScope.launch {
            val res = repo.sendRoomMessage(
                roomCode = code,
                senderName = _control.value.nicknameInput,
                text = "$targetName oyuncusuna +$amount Altın hediye etti!",
                kind = CoopMsgKind.GIFT,
                memberUids = room.memberUids,
                targetUid = targetUid,
                giftGold = amount
            )
            if (res.isSuccess) {
                _control.value = _control.value.copy(infoMessage = "$targetName oyuncusuna $amount Altın gönderildi!")
            } else {
                _control.value = _control.value.copy(
                    errorMessage = res.exceptionOrNull()?.let { formatFriendlyCoopError(it) }
                )
            }
        }
        return true
    }

    fun checkIncomingGifts(messages: List<CoopChatMessage>): Pair<String, Int>? {
        for (msg in messages) {
            if (msg.id.isBlank() || msg.id in claimedGiftIds) continue
            val tsSec = msg.createdAt?.seconds ?: 0L
            if (tsSec > 0L && tsSec < roomJoinedAtEpochSec) {
                claimedGiftIds.add(msg.id)
                continue
            }
            if (CoopMsgKind.safeValueOf(msg.kind) == CoopMsgKind.GIFT &&
                msg.senderUid != currentUserId &&
                msg.targetUid == currentUserId &&
                msg.giftGold > 0L
            ) {
                claimedGiftIds.add(msg.id)
                return msg.senderName to msg.giftGold.toInt()
            }
        }
        return null
    }

    fun syncPresenceTick(worldState: WorldUiState, force: Boolean = false) {
        val code = _control.value.activeRoomCode ?: return
        val roomStateData = (liveRoomState.value as? CoopUiState.Success)?.data ?: return
        val room = roomStateData.room ?: return
        val nowMs = System.currentTimeMillis()
        if (nowMs > activeEmoteUntilMs) {
            activeEmoteText = ""
        }
        val movedDist = if (lastSyncedX.isNaN()) 99f else {
            abs(worldState.playerX - lastSyncedX) +
                abs(worldState.playerFloorY - lastSyncedY) +
                abs(worldState.playerZ - lastSyncedZ)
        }
        val yawDelta = if (lastSyncedYaw.isNaN()) 99f else abs(worldState.yawDeg - lastSyncedYaw)
        val metaChanged = worldState.activeZone.name != lastSyncedZone ||
            worldState.player.currentCityId != lastSyncedCity ||
            worldState.player.activeVehicle.name != lastSyncedVehicle ||
            room.memberUids != lastSyncedMembers
        val heartbeatDue = (nowMs - lastSyncMs) >= 3500L
        val motionSyncDue = (nowMs - lastSyncMs) >= 340L && (movedDist > 0.14f || yawDelta > 4.5f)
        if (!force && !metaChanged && !heartbeatDue && !motionSyncDue) return

        lastSyncedX = worldState.playerX
        lastSyncedY = worldState.playerFloorY
        lastSyncedZ = worldState.playerZ
        lastSyncedYaw = worldState.yawDeg
        lastSyncedZone = worldState.activeZone.name
        lastSyncedCity = worldState.player.currentCityId
        lastSyncedVehicle = worldState.player.activeVehicle.name
        lastSyncedMembers = room.memberUids
        lastSyncMs = nowMs

        val c = _control.value
        val walkSpeed = when {
            worldState.vehicleSpeedMps > 0.2f -> (worldState.vehicleSpeedMps / 8f).coerceIn(0.4f, 2.6f)
            abs(worldState.walkBobY) > 0.004f -> if (worldState.isSprinting) 1.55f else 1.0f
            else -> 0f
        }
        viewModelScope.launch {
            repo.syncMyPresence(
                roomCode = code,
                nickname = c.nicknameInput,
                cityId = worldState.player.currentCityId,
                zoneName = worldState.activeZone.name,
                posX = worldState.playerX,
                posY = worldState.playerFloorY,
                posZ = worldState.playerZ,
                yawDeg = worldState.yawDeg,
                walkSpeed = walkSpeed,
                vehicleName = worldState.player.activeVehicle.name,
                shirtIndex = c.shirtIndex,
                wearingCap = c.wearingCap,
                wearingGlasses = c.wearingGlasses,
                emoteText = activeEmoteText.ifBlank { null },
                memberUids = room.memberUids
            )
        }
    }

    private fun forceNextPresenceSync() {
        lastSyncedX = Float.NaN
        lastSyncMs = 0L
    }

    companion object {
        private const val TAG = "CoopViewModel"
        private const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
