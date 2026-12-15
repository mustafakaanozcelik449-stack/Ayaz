package com.example.game.coop

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.CityAndChainCatalog
import com.example.game.model.VehicleType
import com.example.game.model.WorldZone
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.google.firebase.auth.FirebaseUser
import kotlin.math.hypot
import kotlin.math.roundToInt

private val CoopPanelBg = Color(0xF5111E1C)
private val CoopCardBg = Color(0xFF172926)
private val CoopCardAltBg = Color(0xFF1D3330)
private val CoopBorder = Color(0x38FFFFFF)

@Composable
fun OnlineCoopSheet(
    currentUser: FirebaseUser?,
    coopVm: CoopViewModel?,
    worldState: WorldUiState,
    worldVm: WorldViewModel,
    onDismiss: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = CoopPanelBg,
        modifier = Modifier
            .fillMaxSize()
            .border(1.5.dp, Color(0x5500E5FF), RoundedCornerShape(24.dp))
            .testTag("online_coop_sheet")
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Public, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(26.dp))
                    Column {
                        Text(
                            text = "Uzaktan Online Dünya (Co-Op)",
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (currentUser == null) "Tek tıkla bağlan, Dünya Kodu ile arkadaşlarınla buluş"
                            else "Dünya Kodu oluştur veya arkadaşının kodunu gir",
                            color = Color.White.copy(alpha = 0.72f),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("coop_close_btn")
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White)
                }
            }

            Spacer(Modifier.height(10.dp))

            if (currentUser == null || coopVm == null) {
                CoopSignInView(
                    onSignedIn = { worldVm.showToast("Google bağlantısı kuruldu! Şimdi kullanıcı adını seçip Dünya Kodu alabilirsin.") }
                )
            } else {
                CoopAuthenticatedLobby(
                    coopVm = coopVm,
                    worldState = worldState,
                    worldVm = worldVm,
                    onDismiss = onDismiss
                )
            }
        }
    }
}

@Composable
private fun CoopSignInView(
    onSignedIn: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var authError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        resumePendingBrowserSignIn(
            context = context,
            onAuthSuccess = {
                authError = null
                onSignedIn()
            },
            onAuthError = { msg -> authError = msg }
        )
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onSignedIn,
            onUnauthenticated = { /* User clicks visible Sign-In button */ },
            scope = scope
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = CoopCardBg,
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .border(1.dp, CoopBorder, RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Group,
                    contentDescription = null,
                    tint = Color(0xFF00E5FF),
                    modifier = Modifier.size(42.dp)
                )
                Text(
                    text = "Kayıt Formu Yok — 1 Tıkla Online Dünya",
                    color = Color.White,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Farklı şehirlerden bile aynı 3D dünyada yan yana gezmek, Dünya Kodu oluşturmak ve sohbet etmek için Google hesabınla hızlıca bağlan. İstersen doğrudan tarayıcıya yönlendirilip giriş/kayıt da yapabilirsin; ardından istediğin basit kullanıcı adını koyabilirsin!",
                    color = Color.White.copy(alpha = 0.80f),
                    style = MaterialTheme.typography.bodySmall
                )
                if (authError != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AlertCrimson.copy(alpha = 0.25f),
                        modifier = Modifier.border(1.dp, AlertCrimson, RoundedCornerShape(12.dp))
                    ) {
                        Text(
                            text = "$authError\nİpucu: Aşağıdaki 'Tarayıcıda Google ile Giriş / Kayıt Ol' seçeneğini kullanabilirsin.",
                            color = Color(0xFFFFCDD2),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
                GoogleSignInButton(
                    onAuthSuccess = {
                        authError = null
                        onSignedIn()
                    },
                    onAuthError = { msg -> authError = msg },
                    onAuthCancelled = {
                        authError = "Giriş iptal edildi. Tekrar deneyebilir veya tarayıcı girişini kullanabilirsin."
                    }
                )
                BrowserGoogleSignInButton(
                    onAuthSuccess = {
                        authError = null
                        onSignedIn()
                    },
                    onAuthError = { msg -> authError = msg },
                    onAuthCancelled = {
                        authError = "Tarayıcı girişi iptal edildi. Tekrar denemek için düğmeye dokun."
                    }
                )
            }
        }
    }
}

@Composable
private fun CoopAuthenticatedLobby(
    coopVm: CoopViewModel,
    worldState: WorldUiState,
    worldVm: WorldViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val control by coopVm.control.collectAsStateWithLifecycle()
    val roomState by coopVm.liveRoomState.collectAsStateWithLifecycle()
    val profileState by coopVm.profileState.collectAsStateWithLifecycle()

    val liveRoomData = (roomState as? CoopUiState.Success)?.data
    val activeRoom = liveRoomData?.room

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // Error / Status Banner
        val bannerErr = control.errorMessage ?: (roomState as? CoopUiState.Error)?.message
        ?: (profileState as? CoopUiState.Error)?.message
        if (bannerErr != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = AlertCrimson.copy(alpha = 0.28f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AlertCrimson, RoundedCornerShape(12.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(bannerErr, color = Color(0xFFFFCDD2), style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f))
                    Text(
                        "Tamam",
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.clickable { coopVm.clearMessages() }.padding(start = 8.dp)
                    )
                }
            }
        } else if (control.infoMessage != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LeafEmerald.copy(alpha = 0.25f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, LeafEmerald, RoundedCornerShape(12.dp))
            ) {
                Text(
                    text = control.infoMessage!!,
                    color = Color(0xFFB9F6CA),
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        if (activeRoom == null) {
            // LOBBY: Profile customization + Create Code / Join by Code
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left card: Simple Nickname + 3D Avatar Look + Sign-Out
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CoopCardBg,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .border(1.dp, CoopBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Person, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(18.dp))
                            Text("Kullanıcı Adı ve Karakterin", color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        OutlinedTextField(
                            value = control.nicknameInput,
                            onValueChange = { coopVm.updateNickname(it) },
                            label = { Text("Kullanıcı Adın (3-24 harf)") },
                            singleLine = true,
                            colors = coopFieldColors(),
                            modifier = Modifier.fillMaxWidth().testTag("coop_nickname_input")
                        )

                        Text("Gömlek Rengi (${CoopAvatarPalette.shirtNames[control.shirtIndex]})", color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.labelSmall)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CoopAvatarPalette.shirtColors.forEachIndexed { idx, col ->
                                val selected = control.shirtIndex == idx
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(col)
                                        .border(if (selected) 2.5.dp else 1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.3f), CircleShape)
                                        .clickable { coopVm.selectShirt(idx) }
                                        .testTag("coop_shirt_$idx")
                                )
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ToggleChipButton(
                                label = if (control.wearingCap) "Şapka: Var" else "Şapka: Yok",
                                active = control.wearingCap,
                                tag = "coop_cap_toggle",
                                onClick = { coopVm.toggleCap() }
                            )
                            ToggleChipButton(
                                label = if (control.wearingGlasses) "Gözlük: Var" else "Gözlük: Yok",
                                active = control.wearingGlasses,
                                tag = "coop_glasses_toggle",
                                onClick = { coopVm.toggleGlasses() }
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { coopVm.saveProfileOnly() },
                                enabled = !control.isBusy,
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("coop_save_profile_btn")
                            ) {
                                Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Kaydet", maxLines = 1)
                            }
                            OutlinedButton(
                                onClick = {
                                    signOutCoop(
                                        credentialManager = credentialManager,
                                        scope = scope,
                                        beforeFirebaseSignOut = { coopVm.cleanupBeforeSignOut() }
                                    )
                                },
                                enabled = !control.isBusy,
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("coop_sign_out_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ExitToApp, contentDescription = "Çıkış Yap", tint = AlertCrimson, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Çıkış", color = AlertCrimson, maxLines = 1)
                            }
                        }
                    }
                }

                // Right card: Create World Code OR Enter Friend's Code
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CoopCardBg,
                    modifier = Modifier
                        .weight(1.1f)
                        .fillMaxHeight()
                        .border(1.dp, CoopBorder, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Create new room
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CoopCardAltBg,
                            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0x4400E5FF), RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("1. Yeni Dünya Kodu Oluştur", color = Color(0xFF00E5FF), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = control.worldNameInput,
                                    onValueChange = { coopVm.updateWorldName(it) },
                                    label = { Text("Dünya Adı (isteğe bağlı)") },
                                    singleLine = true,
                                    colors = coopFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("coop_world_name_input")
                                )
                                Button(
                                    onClick = { coopVm.createWorldRoom(worldState) },
                                    enabled = !control.isBusy,
                                    colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("coop_create_room_btn")
                                ) {
                                    if (control.isBusy) {
                                        CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Icon(Icons.Rounded.AddCircleOutline, contentDescription = null)
                                        Spacer(Modifier.width(6.dp))
                                        Text("Dünya Kodu Al ve Odayı Aç", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        // Join existing room
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CoopCardAltBg,
                            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0x44FFB300), RoundedCornerShape(14.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("2. Arkadaşının Dünya Kodunu Gir", color = HoneyAmber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                OutlinedTextField(
                                    value = control.joinCodeInput,
                                    onValueChange = { coopVm.updateJoinCode(it) },
                                    label = { Text("6 Haneli Kod (örn: KUS84A)") },
                                    singleLine = true,
                                    colors = coopFieldColors(),
                                    modifier = Modifier.fillMaxWidth().testTag("coop_join_code_input")
                                )
                                Button(
                                    onClick = { coopVm.joinWorldRoom(worldState) },
                                    enabled = !control.isBusy && control.joinCodeInput.length == 6,
                                    colors = ButtonDefaults.buttonColors(containerColor = HoneyAmber, contentColor = Color(0xFF1A1200)),
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("coop_join_room_btn")
                                ) {
                                    Icon(Icons.Rounded.Login, contentDescription = null)
                                    Spacer(Modifier.width(6.dp))
                                    Text("Dünyaya Katıl", fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // ACTIVE ROOM: Code Share Bar + Live Players + Chat / Emotes
            val players = liveRoomData.players
            val messages = liveRoomData.messages
            val isHost = activeRoom.hostUid == coopVm.currentUserId

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = CoopCardAltBg,
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0x5500E5FF), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFF00E5FF).copy(alpha = 0.18f),
                            modifier = Modifier.border(1.dp, Color(0xFF00E5FF), RoundedCornerShape(10.dp))
                        ) {
                            Text(
                                text = "KOD: ${activeRoom.roomCode}",
                                color = Color(0xFF80F7FF),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                        Column {
                            Text(activeRoom.worldName, color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text("${players.size}/8 Çevrimiçi • Ev Sahibi: ${activeRoom.hostName}", color = Color.White.copy(alpha = 0.72f), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                                cm?.setPrimaryClip(ClipData.newPlainText("Dünya Kodu", activeRoom.roomCode))
                                worldVm.showToast("Dünya Kodu kopyalandı: ${activeRoom.roomCode}")
                            },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("coop_copy_code_btn")
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Kopyala", modifier = Modifier.size(15.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Kopyala", fontSize = 12.sp)
                        }
                        if (isHost) {
                            OutlinedButton(
                                onClick = { coopVm.toggleRoomOpen(!activeRoom.roomOpen) },
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("coop_toggle_lock_btn")
                            ) {
                                Icon(
                                    imageVector = if (activeRoom.roomOpen) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = if (activeRoom.roomOpen) LeafEmerald else HoneyAmber,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(if (activeRoom.roomOpen) "Açık" else "Kilitli", fontSize = 12.sp)
                            }
                        }
                        Button(
                            onClick = { coopVm.leaveRoom() },
                            colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("coop_leave_room_btn")
                        ) {
                            Text(if (isHost) "Odayı Kapat" else "Ayrıl", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        worldVm.startCoopSharedChallenge(false)
                        coopVm.sendQuickEmote("⚔️ Ortak Düğün Baskını başlattı!", worldState)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD81B60)),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("coop_shared_raid_btn")
                ) {
                    Icon(Icons.Rounded.Celebration, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Ortak Düğün Baskını", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
                Button(
                    onClick = {
                        worldVm.startCoopSharedChallenge(true)
                        coopVm.sendQuickEmote("🏁 1v1 Bulvar Yarışı başlattı!", worldState)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B)),
                    modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("coop_shared_race_btn")
                ) {
                    Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("1v1 Bulvar Yarışı", fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            Row(modifier = Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                // Left: Connected Players List + Teleport + Gift Gold
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CoopCardBg,
                    modifier = Modifier.weight(1f).fillMaxHeight().border(1.dp, CoopBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
                        Text("Bağlı Oyuncular", color = HoneyAmber, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(players, key = { it.userId.ifBlank { it.playerId } }) { p ->
                                val isSelf = p.userId == coopVm.currentUserId
                                val cityTitle = CityAndChainCatalog.cityById(p.cityId).name
                                val zoneTitle = WorldZone.entries.firstOrNull { it.name == p.zoneName }?.title ?: p.zoneName
                                val dist = hypot(p.posX.toFloat() - worldState.playerX, p.posZ.toFloat() - worldState.playerZ).roundToInt()
                                val vehicle = VehicleType.entries.firstOrNull { it.name == p.vehicleName } ?: VehicleType.NONE
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSelf) Color(0x2800E5FF) else CoopCardAltBg,
                                    modifier = Modifier.fillMaxWidth().border(1.dp, if (isSelf) Color(0x6600E5FF) else CoopBorder, RoundedCornerShape(12.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(14.dp)
                                                    .clip(CircleShape)
                                                    .background(CoopAvatarPalette.colorForIndex(p.shirtIndex))
                                                    .border(1.dp, Color.White, CircleShape)
                                            )
                                            Column {
                                                Text(
                                                    text = if (isSelf) "${p.nickname} (Sen)" else p.nickname,
                                                    color = Color.White,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                val vText = if (vehicle != VehicleType.NONE) " • ${vehicle.title}" else ""
                                                Text(
                                                    text = "$cityTitle / $zoneTitle${if (!isSelf) " • ${dist}m" else ""}$vText",
                                                    color = Color.White.copy(alpha = 0.72f),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        if (!isSelf) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                IconButton(
                                                    onClick = {
                                                        worldVm.teleportToCoopPlayer(
                                                            targetX = p.posX.toFloat(),
                                                            targetY = p.posY.toFloat(),
                                                            targetZ = p.posZ.toFloat(),
                                                            targetCityId = p.cityId,
                                                            targetNickname = p.nickname
                                                        )
                                                        onDismiss()
                                                    },
                                                    modifier = Modifier.testTag("coop_tp_${p.userId}")
                                                ) {
                                                    Icon(Icons.Rounded.FlightTakeoff, contentDescription = "${p.nickname} yanına git", tint = Color(0xFF00E5FF))
                                                }
                                                IconButton(
                                                    onClick = {
                                                        if (worldVm.spendGoldForCoopGift(50, p.nickname)) {
                                                            coopVm.sendGoldGift(p.userId, p.nickname, 50)
                                                        }
                                                    },
                                                    modifier = Modifier.testTag("coop_gift_${p.userId}")
                                                ) {
                                                    Icon(Icons.Rounded.CardGiftcard, contentDescription = "50 Altın Hediye Et", tint = HoneyAmber)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Right: Live Room Chat + 1-Tap Emotes
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CoopCardBg,
                    modifier = Modifier.weight(1f).fillMaxHeight().border(1.dp, CoopBorder, RoundedCornerShape(16.dp))
                ) {
                    var chatDraft by remember { mutableStateOf("") }
                    Column(modifier = Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Oda Sohbeti ve Tepkiler", color = Color(0xFF00E5FF), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("👋 Selam!", "🦜 Kuşlara bak", "🚗 Yarışalım!", "🚤 Deniz turu!").forEachIndexed { idx, emote ->
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = CoopCardAltBg,
                                    modifier = Modifier
                                        .border(1.dp, CoopBorder, RoundedCornerShape(10.dp))
                                        .clickable { coopVm.sendQuickEmote(emote, worldState) }
                                        .testTag("coop_emote_$idx")
                                ) {
                                    Text(emote, color = Color.White, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp))
                                }
                            }
                        }
                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(messages, key = { it.id.ifBlank { "${it.senderUid}_${it.text.hashCode()}" } }) { msg ->
                                val kind = CoopMsgKind.safeValueOf(msg.kind)
                                val tagColor = when (kind) {
                                    CoopMsgKind.SYSTEM -> Color(0xFF80DEEA)
                                    CoopMsgKind.GIFT -> HoneyAmber
                                    CoopMsgKind.EMOTE -> LeafEmerald
                                    CoopMsgKind.CHAT -> Color.White
                                }
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0x20FFFFFF),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = if (kind == CoopMsgKind.SYSTEM) msg.text else "${msg.senderName}: ${msg.text}",
                                        color = tagColor,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = chatDraft,
                                onValueChange = { chatDraft = it.take(140) },
                                placeholder = { Text("Arkadaşlarına yaz...", fontSize = 12.sp) },
                                singleLine = true,
                                colors = coopFieldColors(),
                                modifier = Modifier.weight(1f).testTag("coop_chat_input")
                            )
                            IconButton(
                                onClick = {
                                    if (chatDraft.isNotBlank()) {
                                        coopVm.sendChatMessage(chatDraft)
                                        chatDraft = ""
                                    }
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(LagoonTeal)
                                    .testTag("coop_send_chat_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Gönder", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToggleChipButton(
    label: String,
    active: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (active) LagoonTeal.copy(alpha = 0.35f) else CoopCardAltBg,
        modifier = Modifier
            .border(1.dp, if (active) Color(0xFF00E5FF) else CoopBorder, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .testTag(tag)
    ) {
        Text(
            text = label,
            color = Color.White,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun coopFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedBorderColor = Color(0xFF00E5FF),
    unfocusedBorderColor = CoopBorder,
    focusedLabelColor = Color(0xFF00E5FF),
    unfocusedLabelColor = Color.White.copy(alpha = 0.7f),
    cursorColor = Color(0xFF00E5FF)
)
