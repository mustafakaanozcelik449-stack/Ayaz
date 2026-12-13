package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ScubaDiving
import androidx.compose.material.icons.rounded.TheaterComedy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.CreatureKind
import com.example.game.model.SpeciesCatalog
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private data class DiveLootNode(
    val id: Int,
    var x: Float,
    var y: Float,
    val isGoldenPearl: Boolean
)

@Composable
fun CoralDiveSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var oxygen by remember { mutableFloatStateOf(100f) }
    var pearlsCollected by remember { mutableIntStateOf(0) }
    var bonusGold by remember { mutableIntStateOf(0) }
    var wavePhase by remember { mutableFloatStateOf(0f) }
    var diveFinished by remember { mutableStateOf(false) }

    val nodes = remember {
        mutableStateListOf(
            DiveLootNode(0, 0.22f, 0.35f, true),
            DiveLootNode(1, 0.74f, 0.42f, false),
            DiveLootNode(2, 0.48f, 0.68f, false),
            DiveLootNode(3, 0.84f, 0.75f, true)
        )
    }

    LaunchedEffect(diveFinished) {
        while (!diveFinished) {
            delay(40L)
            wavePhase += 0.08f
            oxygen = (oxygen - 0.38f).coerceAtLeast(0f)
            if (oxygen <= 0f) {
                diveFinished = true
            }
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.ScubaDiving, contentDescription = null, tint = LagoonTeal)
                    Text(
                        "Mercan Resifi Dalışı",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat")
                }
            }

            Text(
                "Oksijenin bitmeden parlayan incilere ve altın mercan kabuklarına dokun! İnci: $pearlsCollected • Ödül: ${bonusGold} Altın",
                style = MaterialTheme.typography.bodySmall
            )
            LinearProgressIndicator(
                progress = { (oxygen / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = if (oxygen > 30f) LagoonTeal else SunlitTerracotta
            )

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .pointerInput(diveFinished) {
                        detectTapGestures { offset ->
                            if (diveFinished) return@detectTapGestures
                            val tx = offset.x / size.width
                            val ty = offset.y / size.height
                            val hitIdx = nodes.indexOfFirst { hypot(it.x - tx, it.y - ty) < 0.14f }
                            if (hitIdx >= 0) {
                                val hit = nodes[hitIdx]
                                pearlsCollected += 1
                                bonusGold += if (hit.isGoldenPearl) 45 else 24
                                oxygen = (oxygen + 8f).coerceAtMost(100f)
                                vm.soundEngine.playWaterSplash()
                                nodes[hitIdx] = DiveLootNode(
                                    id = hit.id,
                                    x = 0.14f + Random.nextFloat() * 0.72f,
                                    y = 0.20f + Random.nextFloat() * 0.65f,
                                    isGoldenPearl = Random.nextFloat() < 0.35f
                                )
                            }
                        }
                    }
            ) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color(0xFF0A4F6E), Color(0xFF062C43), Color(0xFF031926))
                    ),
                    size = size
                )
                // Coral seabed silhouette
                drawRect(
                    color = Color(0xFF0D5C63),
                    topLeft = Offset(0f, size.height * 0.85f),
                    size = Size(size.width, size.height * 0.15f)
                )
                for (i in 0..5) {
                    val cx = size.width * (0.10f + i * 0.17f)
                    val ch = 26f + (i % 3) * 14f
                    drawOval(
                        color = if (i % 2 == 0) Color(0xFFFF7043) else Color(0xFF26A69A),
                        topLeft = Offset(cx - 16f, size.height * 0.86f - ch),
                        size = Size(32f, ch + 8f)
                    )
                }
                // Drifting pearls & shells
                nodes.forEach { n ->
                    val bob = sin(wavePhase + n.id * 1.4f) * 6f
                    val px = n.x * size.width
                    val py = n.y * size.height + bob
                    drawCircle(
                        color = if (n.isGoldenPearl) HoneyAmber.copy(alpha = 0.30f) else Color.White.copy(alpha = 0.25f),
                        radius = 28f,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = if (n.isGoldenPearl) HoneyAmber else Color(0xFFE0F7FA),
                        radius = 16f,
                        center = Offset(px, py)
                    )
                    drawCircle(
                        color = Color.White,
                        radius = 5f,
                        center = Offset(px - 4f, py - 4f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    enabled = pearlsCollected > 0,
                    onClick = {
                        val gold = bonusGold.coerceAtLeast(25)
                        val xp = 20 + pearlsCollected * 6
                        vm.rewardCoralDive(pearlsCollected, gold, xp)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("coral_dive_claim_btn")
                ) {
                    Text("Yüzeye Çık & Ödül Al (${bonusGold} Altın)")
                }
                if (diveFinished) {
                    OutlinedButton(
                        onClick = {
                            oxygen = 100f
                            pearlsCollected = 0
                            bonusGold = 0
                            diveFinished = false
                        },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Tekrar Dal")
                    }
                }
            }
        }
    }
}

@Composable
fun BirdStageShowSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val birds = remember(state.creatures) {
        state.creatures.filter { it.kind == CreatureKind.BIRD }
    }
    var selectedBirdIdx by remember { mutableIntStateOf(0) }
    val actNames = remember { listOf("Halka Uçuşu", "Konuşma & Islık", "Dans & Kanat Şovu") }
    var actIdx by remember { mutableIntStateOf(0) }
    var cursor by remember { mutableFloatStateOf(0.5f) }
    var dir by remember { mutableFloatStateOf(1f) }
    var round by remember { mutableIntStateOf(1) }
    var stageScore by remember { mutableIntStateOf(0) }

    LaunchedEffect(actIdx) {
        while (true) {
            delay(16L)
            val spd = 0.017f + actIdx * 0.004f
            cursor += dir * spd
            if (cursor >= 1f) { cursor = 1f; dir = -1f }
            if (cursor <= 0f) { cursor = 0f; dir = 1f }
        }
    }

    val chosenBird = birds.getOrNull(selectedBirdIdx.coerceIn(0, (birds.size - 1).coerceAtLeast(0)))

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.TheaterComedy, contentDescription = null, tint = HoneyAmber)
                    Text(
                        "Kuş Sahne Gösterisi",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat")
                }
            }

            if (birds.isNotEmpty()) {
                Text("Sahne Yıldızı Seç:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    birds.forEachIndexed { idx, bird ->
                        val spName = SpeciesCatalog.birdById(bird.speciesId).name
                        FilterChip(
                            selected = selectedBirdIdx == idx,
                            onClick = { selectedBirdIdx = idx },
                            label = { Text("${bird.name} ($spName)") }
                        )
                    }
                }
            } else {
                Text(
                    "Henüz kuşun yoksa bile konuk gösteri kuşuyla prova yapabilirsin!",
                    style = MaterialTheme.typography.bodySmall,
                    color = LagoonTeal
                )
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                actNames.forEachIndexed { idx, title ->
                    FilterChip(
                        selected = actIdx == idx,
                        onClick = { actIdx = idx },
                        label = { Text(title) }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1A2238))
                    .padding(12.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Tur $round / 3 • Alkış Skoru: $stageScore",
                        color = HoneyAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        drawRect(Color(0xFF283556), size = size)
                        drawRect(
                            color = LeafEmerald,
                            topLeft = Offset(size.width * 0.38f, 0f),
                            size = Size(size.width * 0.24f, size.height)
                        )
                        drawRect(
                            color = HoneyAmber,
                            topLeft = Offset(cursor * size.width - 6f, 0f),
                            size = Size(12f, size.height)
                        )
                        drawCircle(
                            color = Color.White,
                            radius = 12f,
                            center = Offset(size.width * 0.50f, size.height * 0.50f),
                            style = Stroke(width = 3f)
                        )
                    }
                }
            }

            Button(
                onClick = {
                    val dist = abs(cursor - 0.50f)
                    val pts = when {
                        dist <= 0.12f -> 40
                        dist <= 0.22f -> 22
                        else -> 8
                    }
                    stageScore += pts
                    vm.soundEngine.playBirdChirp(1850f + actIdx * 240f + pts * 10f)
                    if (round >= 3) {
                        val totalGold = 55 + stageScore
                        val totalXp = 22 + stageScore / 3
                        vm.rewardBirdShow(chosenBird?.id, actNames[actIdx], stageScore, totalGold, totalXp)
                        round = 1
                        stageScore = 0
                    } else {
                        round += 1
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = SunlitTerracotta),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("bird_show_perform_btn")
            ) {
                Text(if (round >= 3) "Büyük Finali Yap ve Alkışı Topla!" else "Gösteri Hareketi Yap ($round/3)")
            }
        }
    }
}
