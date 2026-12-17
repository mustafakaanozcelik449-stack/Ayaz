package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.graphics.Brush
import com.example.game.model.CreatureKind
import com.example.game.model.FishingBaitType
import com.example.game.model.FishingHotspot
import com.example.game.model.FishingPhase
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun NetCatchMiniGameSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var netX by remember { mutableFloatStateOf(0.5f) }
    var netY by remember { mutableFloatStateOf(0.5f) }
    var fishX by remember { mutableFloatStateOf(0.3f) }
    var fishY by remember { mutableFloatStateOf(0.4f) }
    var fishVx by remember { mutableFloatStateOf(0.45f) }
    var fishVy by remember { mutableFloatStateOf(0.32f) }
    var stamina by remember { mutableFloatStateOf(100f) }
    val targetFish = state.creatures.firstOrNull { it.id == state.netCatchTargetCreatureId }
        ?: state.creatures.firstOrNull { it.kind == CreatureKind.FISH }

    LaunchedEffect(Unit) {
        while (true) {
            delay(16L)
            val dist = hypot(netX - fishX, netY - fishY)
            val speedScale = (stamina / 100f).coerceIn(0.25f, 1.1f)
            if (dist < 0.22f) {
                stamina = (stamina - 0.85f).coerceAtLeast(0f)
                // Flee from net!
                fishVx = (fishX - netX) * 2.4f * speedScale
                fishVy = (fishY - netY) * 2.4f * speedScale
            }
            fishX = (fishX + fishVx * 0.016f).coerceIn(0.08f, 0.92f)
            fishY = (fishY + fishVy * 0.016f).coerceIn(0.12f, 0.88f)
            if (fishX <= 0.09f || fishX >= 0.91f) fishVx = -fishVx
            if (fishY <= 0.13f || fishY >= 0.87f) fishVy = -fishVy
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
    ) {
        Column(modifier = Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Kepçeyle Balık Yakala!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Kapat") }
            }
            Text("Parmağınızla kepçeyi sürükleyip balığı yorun ve yakalayın! Enerji: ${stamina.toInt()}%", style = MaterialTheme.typography.bodySmall)
            LinearProgressIndicator(progress = { stamina / 100f }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)))

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(165.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            netX = (change.position.x / size.width).coerceIn(0.05f, 0.95f)
                            netY = (change.position.y / size.height).coerceIn(0.05f, 0.95f)
                            if (hypot(netX - fishX, netY - fishY) < 0.10f && stamina < 35f && targetFish != null) {
                                vm.completeNetCatch(targetFish.id)
                            }
                        }
                    }
            ) {
                drawRect(Color(0xFF188894), size = size)
                // Target Fish
                val fx = fishX * size.width
                val fy = fishY * size.height
                drawOval(Color(0xFFFF8C42), topLeft = Offset(fx - 18f, fy - 10f), size = Size(36f, 20f))
                // Net Circle
                val nx = netX * size.width
                val ny = netY * size.height
                drawCircle(Color.White.copy(alpha = 0.25f), radius = 34f, center = Offset(nx, ny))
                drawCircle(Color.White, radius = 34f, center = Offset(nx, ny), style = Stroke(width = 4f))
            }

            Button(
                enabled = targetFish != null && hypot(netX - fishX, netY - fishY) < 0.22f,
                onClick = { targetFish?.let { vm.completeNetCatch(it.id) } },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Poşetle ve Teslim Et!")
            }
        }
    }
}

@Composable
fun PierFishingSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler {
        vm.setFishingReeling(false)
        onDismiss()
    }
    val fs = state.fishingSession
    var animTick by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(fs.phase) {
        while (fs.phase == FishingPhase.WAITING_BITE || fs.phase == FishingPhase.BITE_STRIKE_WINDOW || fs.phase == FishingPhase.REEL_FIGHT) {
            delay(32L)
            animTick += 0.032f
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 14.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF0A3A52), Color(0xFF147D88))))
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Sahil İskelesi — Gerçekçi Balıkçılık",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        val recText = if (state.extraSim.bestFishWeightKg > 0f) {
                            " • Rekor: ${((state.extraSim.bestFishWeightKg * 100f).roundToInt() / 100f)}kg ${state.extraSim.bestFishName}"
                        } else ""
                        Text(
                            text = "${fs.selectedHotspot.title} • Yakalanan: ${fs.totalCaughtCount}$recText",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.90f)
                        )
                    }
                    IconButton(
                        onClick = {
                            vm.setFishingReeling(false)
                            onDismiss()
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }
            }

            when (fs.phase) {
                FishingPhase.IDLE_SETUP -> {
                    Text("1. Avlanma Noktası Seç:", fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FishingHotspot.entries.forEach { spot ->
                            FilterChip(
                                selected = fs.selectedHotspot == spot,
                                onClick = { vm.selectFishingHotspot(spot) },
                                label = { Text("${spot.title} (${spot.depthLabel})") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("fish_spot_${spot.name.lowercase()}")
                            )
                        }
                    }

                    Text("2. Yem & Olta Takımı Seç:", fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FishingBaitType.entries.forEach { bait ->
                            val costTxt = if (bait.costGold == 0) "Ücretsiz" else "${bait.costGold} Altın"
                            FilterChip(
                                selected = fs.selectedBait == bait,
                                onClick = { vm.selectFishingBait(bait) },
                                label = { Text("${bait.title} ($costTxt)") },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("fish_bait_${bait.name.lowercase()}")
                            )
                        }
                    }
                    Text(
                        text = fs.selectedBait.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = LagoonTeal
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("3. Atış Gücü & Mesafesi:", fontWeight = FontWeight.Bold)
                        Text(
                            text = "${(14f + fs.castPower * 22f).roundToInt()} metre",
                            color = HoneyAmber,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Slider(
                        value = fs.castPower,
                        onValueChange = { vm.setFishingCastPower(it) },
                        valueRange = 0.1f..1.0f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("pier_cast_power_slider")
                    )

                    Button(
                        onClick = { vm.castFishingRod() },
                        colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("pier_cast_btn")
                    ) {
                        Text("Oltayı Savur & Suya Sal!", fontWeight = FontWeight.Bold)
                    }
                }

                FishingPhase.WAITING_BITE -> {
                    Text(
                        text = "Şamandıra suda (${fs.totalCastM.roundToInt()}m)... Balık yemini inceliyor. Vurduğu an 'TASMA AT!' tuşuna bas!",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        drawRect(Color(0xFF0E4B63), size = size)
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.52f + sin(animTick * 4.2f) * 4f
                        val r1 = ((animTick * 28f) % 44f) + 12f
                        drawCircle(Color.White.copy(alpha = 0.35f), radius = r1, center = Offset(cx, cy), style = Stroke(width = 3f))
                        drawCircle(Color(0xFFE53935), radius = 12f, center = Offset(cx, cy - 6f))
                        drawCircle(Color.White, radius = 12f, center = Offset(cx, cy + 4f))
                    }
                    OutlinedButton(
                        onClick = { vm.resetFishingSession() },
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Text("Oltayı Geri Topla")
                    }
                }

                FishingPhase.BITE_STRIKE_WINDOW -> {
                    Text(
                        text = "VURUŞ VAR! Şamandıra battı — kaçırmadan hemen tasma at! (${((fs.hookWindowSec * 10f).roundToInt() / 10f)}sn)",
                        color = AlertCrimson,
                        fontWeight = FontWeight.ExtraBold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(95.dp)
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        drawRect(Color(0xFF153243), size = size)
                        val pulse = (sin(animTick * 18f) * 0.5f + 0.5f)
                        drawCircle(HoneyAmber.copy(alpha = 0.25f + pulse * 0.45f), radius = 24f + pulse * 26f, center = Offset(size.width * 0.5f, size.height * 0.5f))
                        drawCircle(AlertCrimson, radius = 16f, center = Offset(size.width * 0.5f, size.height * 0.55f))
                    }
                    Button(
                        onClick = { vm.strikeFishingHook() },
                        colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("pier_strike_btn")
                    ) {
                        Text("TASMA AT! 🎣", fontWeight = FontWeight.ExtraBold)
                    }
                }

                FishingPhase.REEL_FIGHT -> {
                    val remDist = ((fs.fishDistanceM * 10f).roundToInt() / 10f)
                    val tensionPct = (fs.lineTension * 100f).roundToInt().coerceIn(0, 100)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Kalan Mesafe: ${remDist}m", fontWeight = FontWeight.Bold, color = LagoonTeal)
                        Text(
                            text = if (fs.fishIsSurging) "BALIK ÇIRPINIYOR — BIRAK!" else "Misina Gerilimi: %$tensionPct",
                            fontWeight = FontWeight.ExtraBold,
                            color = if (fs.fishIsSurging || fs.lineTension > 0.78f) AlertCrimson else LeafEmerald
                        )
                    }

                    // Tension & Fish Position Canvas
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(96.dp)
                            .clip(RoundedCornerShape(16.dp))
                    ) {
                        drawRect(Color(0xFF10384A), size = size)
                        // Distance track (pier on left -> deep water on right)
                        val trackY = size.height * 0.34f
                        drawLine(Color.White.copy(alpha = 0.3f), Offset(28f, trackY), Offset(size.width - 28f, trackY), strokeWidth = 6f)
                        val frac = (fs.fishDistanceM / fs.totalCastM.coerceAtLeast(5f)).coerceIn(0f, 1f)
                        val fishPx = 28f + frac * (size.width - 56f)
                        drawOval(
                            color = if (fs.fishIsSurging) AlertCrimson else HoneyAmber,
                            topLeft = Offset(fishPx - 18f, trackY - 10f),
                            size = Size(36f, 20f)
                        )
                        // Tension bar at bottom
                        val barY = size.height * 0.68f
                        drawRect(Color(0xFF1D2A32), topLeft = Offset(20f, barY), size = Size(size.width - 40f, 20f))
                        drawRect(LeafEmerald.copy(alpha = 0.35f), topLeft = Offset(20f + (size.width - 40f) * 0.25f, barY), size = Size((size.width - 40f) * 0.50f, 20f))
                        drawRect(AlertCrimson.copy(alpha = 0.50f), topLeft = Offset(20f + (size.width - 40f) * 0.82f, barY), size = Size((size.width - 40f) * 0.18f, 20f))
                        val tCol = if (fs.lineTension > 0.80f) AlertCrimson else if (fs.lineTension > 0.25f) LeafEmerald else HoneyAmber
                        drawRect(tCol, topLeft = Offset(20f, barY), size = Size((size.width - 40f) * fs.lineTension.coerceIn(0f, 1f), 20f))
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (fs.fishIsSurging) SunlitTerracotta else LeafEmerald,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .minimumInteractiveComponentSize()
                            .testTag("pier_reel_hold_btn")
                            .pointerInput(Unit) {
                                detectTapGestures(
                                    onPress = {
                                        vm.setFishingReeling(true)
                                        tryAwaitRelease()
                                        vm.setFishingReeling(false)
                                    }
                                )
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (fs.fishIsSurging) "DİKKAT: ÇIRPINIYOR (PARMAĞINI ÇEK!)" else "MAKİNEYİ SAR (BASILI TUT)",
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { vm.resetFishingSession() },
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                    ) {
                        Text("Avı İptal Et")
                    }
                }

                FishingPhase.CAUGHT_RESULT -> {
                    val catch = fs.lastCatch
                    if (catch != null) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = HoneyAmber.copy(alpha = 0.14f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(2.dp, HoneyAmber, RoundedCornerShape(18.dp))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${catch.speciesName} (${catch.trophyGrade})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                    if (catch.isRecord) {
                                        Text("YENİ REKOR! 🏆", color = SunlitTerracotta, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                                Text("Ağırlık: ${catch.weightKg} kg • Boy: ${catch.lengthCm} cm", fontWeight = FontWeight.SemiBold)
                                Text("Pazar Değeri: +${catch.sellGold} Altın", color = LeafEmerald, fontWeight = FontWeight.Bold)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.sellCaughtFish() },
                                colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("pier_sell_btn")
                            ) {
                                Text("Sat (+${catch.sellGold} Altın)")
                            }
                            Button(
                                enabled = catch.canKeepInTank,
                                onClick = { vm.keepCaughtFishInTank() },
                                colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("pier_keep_btn")
                            ) {
                                Text("Akvaryuma Koy")
                            }
                        }
                        OutlinedButton(
                            onClick = { vm.resetFishingSession() },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text("Yeni Olta At")
                        }
                    } else {
                        Button(
                            onClick = { vm.resetFishingSession() },
                            modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                        ) {
                            Text("Tekrar Dene")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BirdMiniGamesSheet(
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var tab by remember { mutableIntStateOf(0) }
    val titles = listOf("Yem Yakala", "Ötüşü Tekrarla", "Halka Parkuru", "Hafıza Kartı", "Bilgi Yarışması")

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier.fillMaxWidth().navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("5 Eğlenceli Mini Oyun", style = MaterialTheme.typography.headlineSmall)
                IconButton(onClick = onDismiss) { Icon(Icons.Rounded.Close, contentDescription = "Kapat") }
            }

            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                titles.forEachIndexed { i, t ->
                    FilterChip(selected = tab == i, onClick = { tab = i }, label = { Text(t) })
                }
                OutlinedButton(
                    onClick = { vm.openPanel(com.example.game.engine.ActivePanel.BIRD_SHOW) },
                    modifier = Modifier.testTag("open_bird_show_btn")
                ) { Text("Sahne Şovu ✨") }
                OutlinedButton(
                    onClick = { vm.openPanel(com.example.game.engine.ActivePanel.CORAL_DIVE) },
                    modifier = Modifier.testTag("open_coral_dive_btn")
                ) { Text("Mercan Dalışı 🤿") }
            }

            when (tab) {
                0 -> SeedCatchMiniGame(vm)
                1 -> ChirpRepeatMiniGame(vm)
                2 -> RingFlightMiniGame(vm)
                3 -> MemoryMatchMiniGame(vm)
                4 -> TriviaQuizMiniGame(vm)
            }
        }
    }
}

@Composable
private fun SeedCatchMiniGame(vm: WorldViewModel) {
    var seedX by remember { mutableFloatStateOf(0.5f) }
    var seedY by remember { mutableFloatStateOf(0.1f) }
    var score by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(20L)
            seedY += 0.015f
            if (seedY > 0.95f) {
                seedY = 0.08f
                seedX = 0.15f + Random.nextFloat() * 0.7f
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Düşen altın dal darı tanelerine dokun! Skor: $score/5", fontWeight = FontWeight.Bold)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val tx = offset.x / size.width
                        val ty = offset.y / size.height
                        if (hypot(tx - seedX, ty - seedY) < 0.16f) {
                            score += 1
                            vm.soundEngine.playBirdChirp(2200f)
                            seedY = 0.08f
                            seedX = 0.15f + Random.nextFloat() * 0.7f
                            if (score >= 5) {
                                score = 0
                                vm.rewardMiniGame("Yem Yakala", 85, 25)
                            }
                        }
                    }
                }
        ) {
            drawRect(Color(0xFFFAF0D7), size = size)
            drawCircle(HoneyAmber, radius = 22f, center = Offset(seedX * size.width, seedY * size.height))
        }
    }
}

@Composable
private fun ChirpRepeatMiniGame(vm: WorldViewModel) {
    val notes = listOf("Do (1600Hz)" to 1600f, "Mi (1950Hz)" to 1950f, "Sol (2300Hz)" to 2300f)
    var targetIndex by remember { mutableIntStateOf(Random.nextInt(3)) }
    var streak by remember { mutableIntStateOf(0) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Kuşun öttüğü notayı dinle ve aynısını çal! Seri: $streak/3", fontWeight = FontWeight.Bold)
        Button(onClick = { vm.soundEngine.playBirdChirp(notes[targetIndex].second) }) {
            Text("Ötüşü Dinle")
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            notes.forEachIndexed { idx, (label, hz) ->
                OutlinedButton(
                    onClick = {
                        vm.soundEngine.playBirdChirp(hz)
                        if (idx == targetIndex) {
                            streak += 1
                            targetIndex = Random.nextInt(3)
                            if (streak >= 3) {
                                streak = 0
                                vm.rewardMiniGame("Ötüşü Tekrarla", 95, 30)
                            }
                        } else {
                            streak = 0
                            vm.showToast("Yanlış nota, tekrar dinleyin!")
                        }
                    },
                    modifier = Modifier.weight(1f)
                ) { Text(label) }
            }
        }
    }
}

@Composable
private fun RingFlightMiniGame(vm: WorldViewModel) {
    var birdY by remember { mutableFloatStateOf(0.5f) }
    var ringX by remember { mutableFloatStateOf(0.9f) }
    var ringY by remember { mutableFloatStateOf(0.45f) }
    var passed by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(20L)
            birdY = (birdY + 0.012f).coerceIn(0.1f, 0.9f)
            ringX -= 0.016f
            if (ringX < 0.08f) {
                if (kotlin.math.abs(birdY - ringY) < 0.20f) {
                    passed += 1
                    vm.soundEngine.playBirdChirp(2100f)
                    if (passed >= 4) {
                        passed = 0
                        vm.rewardMiniGame("Halka Parkuru", 110, 35)
                    }
                }
                ringX = 0.92f
                ringY = 0.25f + Random.nextFloat() * 0.5f
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Dokunarak kuşu yükselt ve halkalardan geçir! Geçilen: $passed/4", fontWeight = FontWeight.Bold)
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(170.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable { birdY = (birdY - 0.18f).coerceAtLeast(0.1f) }
        ) {
            drawRect(Color(0xFFCDEEE5), size = size)
            drawCircle(SunlitTerracotta, radius = 26f, center = Offset(ringX * size.width, ringY * size.height), style = Stroke(width = 6f))
            drawCircle(LagoonTeal, radius = 14f, center = Offset(size.width * 0.22f, birdY * size.height))
        }
    }
}

@Composable
private fun MemoryMatchMiniGame(vm: WorldViewModel) {
    val symbols = remember { listOf("Kuş", "Koi", "Yumurta", "Kuş", "Koi", "Yumurta").shuffled() }
    var opened by remember { mutableStateOf(setOf<Int>()) }
    var matched by remember { mutableStateOf(setOf<Int>()) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Eşleşen kartları bul! (${matched.size}/6)", fontWeight = FontWeight.Bold)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            symbols.forEachIndexed { idx, sym ->
                val vis = opened.contains(idx) || matched.contains(idx)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (matched.contains(idx)) LeafEmerald else if (vis) HoneyAmber else LagoonTeal,
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                        .clickable {
                            if (matched.contains(idx) || opened.contains(idx)) return@clickable
                            val next = opened + idx
                            if (next.size == 2) {
                                val list = next.toList()
                                if (symbols[list[0]] == symbols[list[1]]) {
                                    val newM = matched + next
                                    matched = newM
                                    opened = emptySet()
                                    if (newM.size == 6) {
                                        matched = emptySet()
                                        vm.rewardMiniGame("Hafıza Kartları", 90, 25)
                                    }
                                } else {
                                    opened = setOf(idx)
                                }
                            } else {
                                opened = next
                            }
                        }
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text(if (vis) sym else "?", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun TriviaQuizMiniGame(vm: WorldViewModel) {
    val questions = remember {
        listOf(
            Triple("Akvaryum azot döngüsünde amonyağı önce neye dönüştürürüz?", listOf("Nitrit (NO₂)", "Oksijen", "Klor"), 0),
            Triple("Hangi ilaç akvaryumdaki karides ve salyangozlar için ölümcüldür?", listOf("Bakır İlacı", "Vitamin", "Su Düzenleyici"), 0),
            Triple("Hangi kuş türü tüy dökümünde doğal olarak sessizleşir?", listOf("Kanarya", "Koi", "Beta"), 0),
            Triple("Hangi balık türünün iki erkeği aynı tankta kavga eder?", listOf("Beta", "Neon Tetra", "Corydoras"), 0)
        )
    }
    var qIdx by remember { mutableIntStateOf(0) }
    val (qText, opts, correct) = questions[qIdx]

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(qText, style = MaterialTheme.typography.titleMedium)
        opts.forEachIndexed { i, opt ->
            OutlinedButton(
                onClick = {
                    if (i == correct) {
                        vm.rewardMiniGame("Bilgi Yarışması", 75, 25)
                        qIdx = (qIdx + 1) % questions.size
                    } else {
                        vm.showToast("Yanlış cevap, tekrar deneyin!")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(opt) }
        }
    }
}
