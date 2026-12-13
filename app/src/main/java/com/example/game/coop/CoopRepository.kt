package com.example.game.coop

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class CoopRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "Online Dünya için önce Google ile giriş yapılmalıdır." }
        return uid
    }

    fun observeUserProfile(userId: String): Flow<CoopUserProfile?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Kullanıcı kimliği uyuşmuyor." }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        CoopUserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveUserProfile(
        userId: String,
        nickname: String,
        shirtIndex: Int,
        wearingCap: Boolean,
        wearingGlasses: Boolean,
        lastRoomCode: String? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Kullanıcı kimliği uyuşmuyor." }
            val cleanNick = sanitizeNickname(nickname)
            val safeShirt = shirtIndex.coerceIn(0, 7)
            val safeRoom = lastRoomCode?.trim()?.uppercase()?.take(6)?.takeIf { ROOM_CODE_REGEX.matches(it) }

            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val payload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "nickname" to cleanNick,
                    "shirtIndex" to safeShirt,
                    "wearingCap" to wearingCap,
                    "wearingGlasses" to wearingGlasses,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeRoom != null) {
                    payload["lastRoomCode"] = safeRoom
                }
                docRef.set(payload).await()
            } else {
                val updatePayload = mutableMapOf<String, Any>(
                    "nickname" to cleanNick,
                    "shirtIndex" to safeShirt,
                    "wearingCap" to wearingCap,
                    "wearingGlasses" to wearingGlasses,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeRoom != null) {
                    updatePayload["lastRoomCode"] = safeRoom
                }
                docRef.update(updatePayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun createWorldRoom(
        nickname: String,
        worldName: String,
        cityId: String,
        zoneName: String,
        posX: Float,
        posY: Float,
        posZ: Float,
        yawDeg: Float,
        vehicleName: String,
        shirtIndex: Int,
        wearingCap: Boolean,
        wearingGlasses: Boolean
    ): Result<CoopWorldRoom> {
        var roomPath = "coop_worlds"
        return try {
            val uid = requireUserId()
            val cleanNick = sanitizeNickname(nickname)
            val cleanWorldName = worldName.trim().ifBlank { "$cleanNick Dünyası" }.take(40)
                .let { if (it.length < 2) "Kuş Dünyası" else it }
            val safeCity = sanitizeCode(cityId, "MERKEZ", 24)

            var chosenCode = ""
            repeat(6) {
                val candidate = generateRandomRoomCode()
                val snap = db.collection("coop_worlds").document(candidate).get().await()
                if (!snap.exists()) {
                    chosenCode = candidate
                    return@repeat
                }
            }
            if (chosenCode.isBlank()) {
                chosenCode = generateRandomRoomCode()
            }

            roomPath = "coop_worlds/$chosenCode"
            val roomRef = db.collection("coop_worlds").document(chosenCode)
            val members = listOf(uid)
            val roomPayload = mapOf(
                "hostUid" to uid,
                "hostName" to cleanNick,
                "worldName" to cleanWorldName,
                "cityId" to safeCity,
                "memberUids" to members,
                "roomOpen" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            roomRef.set(roomPayload).await()

            val playerPayload = buildPresenceCreatePayload(
                uid = uid,
                nickname = cleanNick,
                cityId = safeCity,
                zoneName = zoneName,
                posX = posX,
                posY = posY,
                posZ = posZ,
                yawDeg = yawDeg,
                walkSpeed = 0f,
                vehicleName = vehicleName,
                shirtIndex = shirtIndex,
                wearingCap = wearingCap,
                wearingGlasses = wearingGlasses,
                emoteText = "Oda açıldı!",
                memberUids = members
            )
            roomRef.collection("players").document(uid).set(playerPayload).await()

            val sysMsg = mapOf(
                "senderUid" to uid,
                "senderName" to cleanNick,
                "text" to "$cleanNick yeni bir dünya kurdu! Kod: $chosenCode",
                "kind" to CoopMsgKind.SYSTEM.name,
                "giftGold" to 0,
                "memberUids" to members,
                "createdAt" to FieldValue.serverTimestamp()
            )
            roomRef.collection("messages").document().set(sysMsg).await()

            Result.success(
                CoopWorldRoom(
                    roomCode = chosenCode,
                    hostUid = uid,
                    hostName = cleanNick,
                    worldName = cleanWorldName,
                    cityId = safeCity,
                    memberUids = members,
                    roomOpen = true
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, roomPath)
            Result.failure(e)
        }
    }

    suspend fun joinWorldRoom(
        rawCode: String,
        nickname: String,
        cityId: String,
        zoneName: String,
        posX: Float,
        posY: Float,
        posZ: Float,
        yawDeg: Float,
        vehicleName: String,
        shirtIndex: Int,
        wearingCap: Boolean,
        wearingGlasses: Boolean
    ): Result<CoopWorldRoom> {
        val code = rawCode.trim().uppercase()
        val roomPath = "coop_worlds/$code"
        return try {
            val uid = requireUserId()
            require(ROOM_CODE_REGEX.matches(code)) {
                "Dünya kodu 6 haneli harf ve rakamlardan oluşmalıdır."
            }
            val cleanNick = sanitizeNickname(nickname)
            val roomRef = db.collection("coop_worlds").document(code)
            val snap = roomRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalStateException("'$code' kodlu bir dünya bulunamadı."))
            }
            val room = snap.toObject(
                CoopWorldRoom::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: return Result.failure(IllegalStateException("Dünya verisi okunamadı."))

            val alreadyMember = uid in room.memberUids
            if (!alreadyMember) {
                if (!room.roomOpen) {
                    return Result.failure(IllegalStateException("Bu dünya şu anda yeni katılımlara kapalı."))
                }
                if (room.memberUids.size >= 8) {
                    return Result.failure(IllegalStateException("Bu dünya dolu (en fazla 8 oyuncu)."))
                }
                val updatedMembers = (room.memberUids + uid).distinct()
                roomRef.update(
                    mapOf(
                        "memberUids" to updatedMembers,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val finalMembers = (if (alreadyMember) room.memberUids else room.memberUids + uid).distinct()
            val playerRef = roomRef.collection("players").document(uid)
            val existingPlayer = playerRef.get().await()
            if (!existingPlayer.exists()) {
                playerRef.set(
                    buildPresenceCreatePayload(
                        uid = uid,
                        nickname = cleanNick,
                        cityId = cityId,
                        zoneName = zoneName,
                        posX = posX,
                        posY = posY,
                        posZ = posZ,
                        yawDeg = yawDeg,
                        walkSpeed = 0f,
                        vehicleName = vehicleName,
                        shirtIndex = shirtIndex,
                        wearingCap = wearingCap,
                        wearingGlasses = wearingGlasses,
                        emoteText = "Katıldı!",
                        memberUids = finalMembers
                    )
                ).await()
            } else {
                playerRef.update(
                    buildPresenceUpdatePayload(
                        nickname = cleanNick,
                        cityId = cityId,
                        zoneName = zoneName,
                        posX = posX,
                        posY = posY,
                        posZ = posZ,
                        yawDeg = yawDeg,
                        walkSpeed = 0f,
                        vehicleName = vehicleName,
                        shirtIndex = shirtIndex,
                        wearingCap = wearingCap,
                        wearingGlasses = wearingGlasses,
                        emoteText = "Katıldı!",
                        memberUids = finalMembers
                    )
                ).await()
            }

            val joinMsg = mapOf(
                "senderUid" to uid,
                "senderName" to cleanNick,
                "text" to "$cleanNick dünyaya katıldı!",
                "kind" to CoopMsgKind.SYSTEM.name,
                "giftGold" to 0,
                "memberUids" to finalMembers,
                "createdAt" to FieldValue.serverTimestamp()
            )
            roomRef.collection("messages").document().set(joinMsg).await()

            Result.success(room.copy(roomCode = code, memberUids = finalMembers))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, roomPath)
            Result.failure(e)
        }
    }

    fun observeWorldRoom(roomCode: String): Flow<CoopWorldRoom?> = flow {
        val uid = requireUserId()
        require(ROOM_CODE_REGEX.matches(roomCode)) { "Geçersiz dünya kodu" }
        val path = "coop_worlds/$roomCode"
        emitAll(
            db.collection("coop_worlds").document(roomCode)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        CoopWorldRoom::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeRoomPlayers(roomCode: String, userId: String): Flow<List<CoopPlayerPresence>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Kullanıcı kimliği uyuşmuyor." }
        require(ROOM_CODE_REGEX.matches(roomCode)) { "Geçersiz dünya kodu" }
        val path = "coop_worlds/$roomCode/players"
        emitAll(
            db.collection("coop_worlds").document(roomCode)
                .collection("players")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CoopPlayerPresence::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeRoomMessages(roomCode: String, userId: String): Flow<List<CoopChatMessage>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Kullanıcı kimliği uyuşmuyor." }
        require(ROOM_CODE_REGEX.matches(roomCode)) { "Geçersiz dünya kodu" }
        val path = "coop_worlds/$roomCode/messages"
        emitAll(
            db.collection("coop_worlds").document(roomCode)
                .collection("messages")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CoopChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: 0L }
                        .takeLast(45)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun syncMyPresence(
        roomCode: String,
        nickname: String,
        cityId: String,
        zoneName: String,
        posX: Float,
        posY: Float,
        posZ: Float,
        yawDeg: Float,
        walkSpeed: Float,
        vehicleName: String,
        shirtIndex: Int,
        wearingCap: Boolean,
        wearingGlasses: Boolean,
        emoteText: String?,
        memberUids: List<String>
    ): Result<Unit> {
        val path = "coop_worlds/$roomCode/players"
        return try {
            val uid = requireUserId()
            require(ROOM_CODE_REGEX.matches(roomCode)) { "Geçersiz dünya kodu" }
            val safeMembers = if (uid in memberUids) memberUids.distinct().take(8) else (memberUids + uid).distinct().take(8)
            val playerRef = db.collection("coop_worlds").document(roomCode)
                .collection("players").document(uid)
            val snap = playerRef.get().await()
            if (!snap.exists()) {
                playerRef.set(
                    buildPresenceCreatePayload(
                        uid = uid,
                        nickname = sanitizeNickname(nickname),
                        cityId = cityId,
                        zoneName = zoneName,
                        posX = posX,
                        posY = posY,
                        posZ = posZ,
                        yawDeg = yawDeg,
                        walkSpeed = walkSpeed,
                        vehicleName = vehicleName,
                        shirtIndex = shirtIndex,
                        wearingCap = wearingCap,
                        wearingGlasses = wearingGlasses,
                        emoteText = emoteText,
                        memberUids = safeMembers
                    )
                ).await()
            } else {
                playerRef.update(
                    buildPresenceUpdatePayload(
                        nickname = sanitizeNickname(nickname),
                        cityId = cityId,
                        zoneName = zoneName,
                        posX = posX,
                        posY = posY,
                        posZ = posZ,
                        yawDeg = yawDeg,
                        walkSpeed = walkSpeed,
                        vehicleName = vehicleName,
                        shirtIndex = shirtIndex,
                        wearingCap = wearingCap,
                        wearingGlasses = wearingGlasses,
                        emoteText = emoteText,
                        memberUids = safeMembers
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleRoomOpen(roomCode: String, open: Boolean): Result<Unit> {
        val path = "coop_worlds/$roomCode"
        return try {
            requireUserId()
            db.collection("coop_worlds").document(roomCode)
                .update(
                    mapOf(
                        "roomOpen" to open,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendRoomMessage(
        roomCode: String,
        senderName: String,
        text: String,
        kind: CoopMsgKind,
        memberUids: List<String>,
        targetUid: String? = null,
        giftGold: Int = 0
    ): Result<Unit> {
        val path = "coop_worlds/$roomCode/messages"
        return try {
            val uid = requireUserId()
            require(ROOM_CODE_REGEX.matches(roomCode)) { "Geçersiz dünya kodu" }
            val cleanText = text.trim().take(160)
            require(cleanText.isNotEmpty()) { "Mesaj boş olamaz." }
            val safeMembers = if (uid in memberUids) memberUids.distinct().take(8) else (memberUids + uid).distinct().take(8)
            val payload = mutableMapOf<String, Any>(
                "senderUid" to uid,
                "senderName" to sanitizeNickname(senderName),
                "text" to cleanText,
                "kind" to kind.name,
                "giftGold" to giftGold.coerceIn(0, 500),
                "memberUids" to safeMembers,
                "createdAt" to FieldValue.serverTimestamp()
            )
            val cleanTarget = targetUid?.trim()?.take(128)?.takeIf { it.isNotEmpty() }
            if (cleanTarget != null) {
                payload["targetUid"] = cleanTarget
            }
            db.collection("coop_worlds").document(roomCode)
                .collection("messages").document()
                .set(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun leaveWorldRoom(roomCode: String, isHost: Boolean): Result<Unit> {
        val path = "coop_worlds/$roomCode"
        return try {
            val uid = requireUserId()
            if (!ROOM_CODE_REGEX.matches(roomCode)) return Result.success(Unit)
            val roomRef = db.collection("coop_worlds").document(roomCode)
            try {
                roomRef.collection("players").document(uid).delete().await()
            } catch (_: Exception) {
                // Player presence doc might already be absent
            }
            val snap = roomRef.get().await()
            if (snap.exists()) {
                val room = snap.toObject(CoopWorldRoom::class.java)
                if (room != null) {
                    if (isHost || room.hostUid == uid) {
                        roomRef.delete().await()
                    } else if (uid in room.memberUids) {
                        val remaining = room.memberUids.filter { it != uid }
                        if (remaining.isNotEmpty()) {
                            roomRef.update(
                                mapOf(
                                    "memberUids" to remaining,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            ).await()
                        }
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun buildPresenceCreatePayload(
        uid: String,
        nickname: String,
        cityId: String,
        zoneName: String,
        posX: Float,
        posY: Float,
        posZ: Float,
        yawDeg: Float,
        walkSpeed: Float,
        vehicleName: String,
        shirtIndex: Int,
        wearingCap: Boolean,
        wearingGlasses: Boolean,
        emoteText: String?,
        memberUids: List<String>
    ): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "userId" to uid,
            "nickname" to nickname,
            "cityId" to sanitizeCode(cityId, "MERKEZ", 24),
            "zoneName" to sanitizeCode(zoneName, "SHOP", 32),
            "posX" to posX.toDouble().coerceIn(-1999.0, 1999.0),
            "posY" to posY.toDouble().coerceIn(-49.0, 499.0),
            "posZ" to posZ.toDouble().coerceIn(-1999.0, 1999.0),
            "yawDeg" to yawDeg.toDouble().coerceIn(-719.0, 719.0),
            "walkSpeed" to walkSpeed.toDouble().coerceIn(0.0, 9.9),
            "vehicleName" to sanitizeCode(vehicleName, "NONE", 40),
            "shirtIndex" to shirtIndex.coerceIn(0, 7),
            "wearingCap" to wearingCap,
            "wearingGlasses" to wearingGlasses,
            "memberUids" to memberUids,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val cleanEmote = emoteText?.trim()?.take(40)?.takeIf { it.isNotEmpty() }
        if (cleanEmote != null) {
            map["emoteText"] = cleanEmote
        }
        return map
    }

    private fun buildPresenceUpdatePayload(
        nickname: String,
        cityId: String,
        zoneName: String,
        posX: Float,
        posY: Float,
        posZ: Float,
        yawDeg: Float,
        walkSpeed: Float,
        vehicleName: String,
        shirtIndex: Int,
        wearingCap: Boolean,
        wearingGlasses: Boolean,
        emoteText: String?,
        memberUids: List<String>
    ): Map<String, Any> {
        val map = mutableMapOf<String, Any>(
            "nickname" to nickname,
            "cityId" to sanitizeCode(cityId, "MERKEZ", 24),
            "zoneName" to sanitizeCode(zoneName, "SHOP", 32),
            "posX" to posX.toDouble().coerceIn(-1999.0, 1999.0),
            "posY" to posY.toDouble().coerceIn(-49.0, 499.0),
            "posZ" to posZ.toDouble().coerceIn(-1999.0, 1999.0),
            "yawDeg" to yawDeg.toDouble().coerceIn(-719.0, 719.0),
            "walkSpeed" to walkSpeed.toDouble().coerceIn(0.0, 9.9),
            "vehicleName" to sanitizeCode(vehicleName, "NONE", 40),
            "shirtIndex" to shirtIndex.coerceIn(0, 7),
            "wearingCap" to wearingCap,
            "wearingGlasses" to wearingGlasses,
            "memberUids" to memberUids,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val cleanEmote = emoteText?.trim()?.take(40)?.takeIf { it.isNotEmpty() }
        if (cleanEmote != null) {
            map["emoteText"] = cleanEmote
        }
        return map
    }

    companion object {
        private val ROOM_CODE_REGEX = Regex("^[A-Z0-9]{6}$")
        private const val CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

        fun generateRandomRoomCode(): String = buildString(6) {
            repeat(6) {
                append(CODE_CHARS[Random.nextInt(CODE_CHARS.length)])
            }
        }

        fun sanitizeNickname(raw: String): String {
            val trimmed = raw.trim().replace(Regex("\\s+"), " ").take(24)
            return when {
                trimmed.length >= 3 -> trimmed
                trimmed.isNotEmpty() -> trimmed.padEnd(3, '_')
                else -> "KuşSever"
            }
        }

        private fun sanitizeCode(raw: String, fallback: String, maxLen: Int): String {
            val cleaned = raw.trim().take(maxLen)
            return if (cleaned.length >= 2) cleaned else fallback
        }
    }
}
