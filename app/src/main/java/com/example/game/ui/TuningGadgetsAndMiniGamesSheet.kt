package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.EmpireAndAdventureCatalog
import com.example.game.model.TacticalGadgetType
import com.example.game.model.WorldZone
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlin.math.roundToInt

private val AQUASCAPE_PLANTS = listOf(
    "monte_carlo" to "Monte Carlo Halı",
    "amazon_sword" to "Amazon Kılıç Yaprağı",
    "rotala_red" to "Kızıl Rotala",
    "bucephalandra" to "Bucephalandra",
    "red_lotus" to "Kızıl Lotus Nilüfer",
    "java_moss" to "Java Yosun Halısı",
    "biolum_anemone" to "Biyo-Işıldayan Anemon",
    "sea_fan_purple" to "Mor Mercan Yelpazesi"
)

private val AQUASCAPE_SUBSTRATES = listOf(
    "AQUASOIL" to "Aktif Aquasoil",
    "SAND" to "Nehir Kumu",
    "CORAL_SAND" to "Resif Mercan Kumu",
    "SILICA" to "Beyaz Silika",
    "LAVA_ROCK" to "Volkanik Lav Taşı",
    "MOON_QUARTZ" to "Ay Kuvars Kumu"
)

@Composable
fun TuningGadgetsAndMiniGamesSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    initialTab: Int = 0,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0 = Garaj Modifiye, 1 = Jetpack & Ekipman, 2 = 3 Mini Oyun
    var plateInput by remember(state.customPlateText) { mutableStateOf(state.customPlateText) }

    // Aquascape state
    var selectedThemeId by remember { mutableStateOf(EmpireAndAdventureCatalog.aquascapeThemes.first().id) }
    var chosenPlantId by remember { mutableStateOf(AQUASCAPE_PLANTS.first().first) }
    var chosenSubstrate by remember { mutableStateOf(AQUASCAPE_SUBSTRATES.first().first) }

    // Parrot Rhythm state
    var activeTrackId by remember { mutableStateOf(EmpireAndAdventureCatalog.parrotRhythmTracks.first().id) }
    var rhythmStep by remember(activeTrackId) { mutableIntStateOf(0) }
    var rhythmHits by remember(activeTrackId) { mutableIntStateOf(0) }
    var rhythmMistakes by remember(activeTrackId) { mutableIntStateOf(0) }

    val speedBonusTotal = remember(state.ownedTuningParts) {
        EmpireAndAdventureCatalog.tuningParts.filter { it.id in state.ownedTuningParts }.sumOf { it.speedBonusPct }
    }
    val cargoBonusTotal = remember(state.ownedTuningParts) {
        EmpireAndAdventureCatalog.tuningParts.filter { it.id in state.ownedTuningParts }.sumOf { it.cargoBonusPct }
    }
    val stealthBonusTotal = remember(state.ownedTuningParts) {
        EmpireAndAdventureCatalog.tuningParts.filter { it.id in state.ownedTuningParts }.sumOf { it.stealthBonusPct }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 16.dp,
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .testTag("tuning_gadgets_minigames_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF1D263B), Color(0xFF0E6E78))))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Build, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(
                                text = "Modifiye, Jetpack & Yeni Oyunlar",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Hız +%$speedBonusTotal • Kargo +%$cargoBonusTotal • Gizlilik +%$stealthBonusTotal • Plaka: [${state.customPlateText}]",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("garage_sheet_close_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Garaj Modifiye (10+10)") },
                    leadingIcon = { Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("tab_garage_tuning")
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Jetpack & Ekipman (4)") },
                    leadingIcon = { Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("tab_tactical_gadgets")
                )
                FilterChip(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    label = { Text("Yeni Mini Oyunlar") },
                    leadingIcon = { Icon(Icons.Rounded.Games, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("tab_adventure_minigames")
                )
            }

            when (selectedTab) {
                0 -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Özel 3D Araç Plakası & Alt Neon Işığı", fontWeight = FontWeight.Bold)
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        OutlinedTextField(
                                            value = plateInput,
                                            onValueChange = { plateInput = it.uppercase().take(10) },
                                            label = { Text("Plaka (Örn: 35-VIP)") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1f).testTag("custom_plate_input")
                                        )
                                        Button(
                                            onClick = { vm.setCustomPlate(plateInput) },
                                            colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("save_plate_btn")
                                        ) {
                                            Text("Kaydet")
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        EmpireAndAdventureCatalog.neonColors.forEach { neon ->
                                            val active = state.activeNeonColorId == neon.id
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (active) neon.color.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surface,
                                                modifier = Modifier
                                                    .border(if (active) 2.dp else 1.dp, if (active) neon.color else Color.Gray.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                                    .clickable { vm.selectNeonColor(neon.id) }
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("neon_chip_${neon.id}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(neon.color))
                                                    Text(
                                                        text = if (active) "${neon.title} (Aktif)" else if (neon.costGold == 0) neon.title else "${neon.title} (${neon.costGold}G)",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        items(EmpireAndAdventureCatalog.tuningParts, key = { it.id }) { part ->
                            val owned = part.id in state.ownedTuningParts
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (owned) LeafEmerald.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, if (owned) LeafEmerald else Color.Transparent, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("${part.title} • [${part.category}]", fontWeight = FontWeight.Bold)
                                        Text(part.description, style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            text = "Hız +%${part.speedBonusPct} • Kargo +%${part.cargoBonusPct} • Gizlilik +%${part.stealthBonusPct}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = part.accentColor,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    if (owned) {
                                        Text("Takılı ✓", color = LeafEmerald, fontWeight = FontWeight.ExtraBold)
                                    } else {
                                        Button(
                                            onClick = { vm.buyTuningPart(part.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("buy_tuning_${part.id}")
                                        ) {
                                            Text(if (state.player.creativeMode) "∞" else "${part.costGold}G")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(TacticalGadgetType.entries, key = { it.name }) { gadget ->
                            val owned = gadget.name in state.ownedGadgets || (gadget == TacticalGadgetType.JETPACK && state.jetpackEnabled) || state.player.creativeMode
                            val cdSec = state.gadgetCooldowns[gadget.name] ?: 0f
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (owned) gadget.accentColor.copy(alpha = 0.13f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.2.dp, if (owned) gadget.accentColor else Color.Transparent, RoundedCornerShape(16.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(gadget.title, fontWeight = FontWeight.Bold)
                                            Text(gadget.description, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        if (!owned) {
                                            Button(
                                                onClick = { vm.buyGadget(gadget) },
                                                colors = ButtonDefaults.buttonColors(containerColor = HoneyAmber, contentColor = Color(0xFF1A1A1A)),
                                                modifier = Modifier.minimumInteractiveComponentSize().testTag("buy_gadget_${gadget.name.lowercase()}")
                                            ) {
                                                Text("${gadget.priceGold} Altın", fontWeight = FontWeight.Bold)
                                            }
                                        } else {
                                            Button(
                                                onClick = {
                                                    when (gadget) {
                                                        TacticalGadgetType.JETPACK -> {
                                                            vm.toggleJetpack()
                                                            onDismiss()
                                                        }
                                                        TacticalGadgetType.NET_LAUNCHER -> {
                                                            vm.useNetLauncher()
                                                            onDismiss()
                                                        }
                                                        TacticalGadgetType.SMOKE_BOMB -> {
                                                            vm.useSmokeBomb()
                                                            onDismiss()
                                                        }
                                                        TacticalGadgetType.TREASURE_SONAR -> {
                                                            vm.useTreasureSonar()
                                                            onDismiss()
                                                        }
                                                    }
                                                },
                                                enabled = cdSec <= 0.1f,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (gadget == TacticalGadgetType.JETPACK && state.jetpackActive) AlertCrimson else LeafEmerald
                                                ),
                                                modifier = Modifier.minimumInteractiveComponentSize().testTag("use_gadget_${gadget.name.lowercase()}")
                                            ) {
                                                val label = when {
                                                    cdSec > 0.1f -> "${cdSec.roundToInt()}sn"
                                                    gadget == TacticalGadgetType.JETPACK -> if (state.jetpackActive) "İndir" else "Uç!"
                                                    else -> "Kullan"
                                                }
                                                Text(label, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    val activeTrack = EmpireAndAdventureCatalog.parrotRhythmTracks.firstOrNull { it.id == activeTrackId }
                        ?: EmpireAndAdventureCatalog.parrotRhythmTracks.first()
                    val selectedTheme = EmpireAndAdventureCatalog.aquascapeThemes.firstOrNull { it.id == selectedThemeId }
                        ?: EmpireAndAdventureCatalog.aquascapeThemes.first()

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Mini-Game 1: Aquascape Contest
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = selectedTheme.accentColor.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, selectedTheme.accentColor, RoundedCornerShape(18.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = selectedTheme.accentColor)
                                        Text(
                                            text = "1. Akvaryum Peyzaj Yarışması (Son Puan: ${state.lastAquascapeScore}/100)",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text("Jüri temasını seçip uyumlu bitki + taban kumu kombinasyonunu kur:", style = MaterialTheme.typography.bodySmall)
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        EmpireAndAdventureCatalog.aquascapeThemes.forEach { t ->
                                            FilterChip(
                                                selected = selectedThemeId == t.id,
                                                onClick = { selectedThemeId = t.id },
                                                label = { Text("${t.title} (${t.rewardGold}G)") },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            )
                                        }
                                    }
                                    Text(selectedTheme.description, style = MaterialTheme.typography.labelMedium, color = selectedTheme.accentColor)
                                    Text("Bitki Seç:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AQUASCAPE_PLANTS.forEach { (pid, pLabel) ->
                                            FilterChip(
                                                selected = chosenPlantId == pid,
                                                onClick = { chosenPlantId = pid },
                                                label = { Text(pLabel) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            )
                                        }
                                    }
                                    Text("Taban Zemini:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AQUASCAPE_SUBSTRATES.forEach { (sid, sLabel) ->
                                            FilterChip(
                                                selected = chosenSubstrate == sid,
                                                onClick = { chosenSubstrate = sid },
                                                label = { Text(sLabel) },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { vm.submitAquascapeContest(selectedTheme.id, chosenPlantId, chosenSubstrate) },
                                        colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("submit_aquascape_btn")
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Jüriye Sun & Puan Al")
                                    }
                                }
                            }
                        }

                        // Mini-Game 2: Parrot Rhythm Duel
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = SunlitTerracotta.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, SunlitTerracotta, RoundedCornerShape(18.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = SunlitTerracotta)
                                        Text(
                                            text = "2. Papağan Ritim Düellosu (Son Uyum: %${state.lastRhythmScore})",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        EmpireAndAdventureCatalog.parrotRhythmTracks.forEach { track ->
                                            FilterChip(
                                                selected = activeTrackId == track.id,
                                                onClick = { activeTrackId = track.id },
                                                label = { Text("${track.title} (${track.bpmLabel})") },
                                                modifier = Modifier.minimumInteractiveComponentSize()
                                            )
                                        }
                                    }
                                    val expectedCue = activeTrack.sequence.getOrNull(rhythmStep) ?: "Bitti!"
                                    Text(
                                        text = "Sıradaki Nota (${rhythmStep + 1}/${activeTrack.sequence.size}): \"$expectedCue\" • İsabet: $rhythmHits • Hata: $rhythmMistakes",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = HoneyAmber
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        activeTrack.sequence.distinct().forEach { note ->
                                            Button(
                                                onClick = {
                                                    if (rhythmStep < activeTrack.sequence.size) {
                                                        val expected = activeTrack.sequence[rhythmStep]
                                                        val hitOk = note == expected
                                                        val nextHits = rhythmHits + if (hitOk) 1 else 0
                                                        val nextMistakes = rhythmMistakes + if (hitOk) 0 else 1
                                                        val nextStep = rhythmStep + 1
                                                        rhythmHits = nextHits
                                                        rhythmMistakes = nextMistakes
                                                        rhythmStep = nextStep
                                                        if (nextStep >= activeTrack.sequence.size) {
                                                            val acc = ((nextHits.toFloat() / (nextHits + nextMistakes).coerceAtLeast(1)) * 100f).roundToInt()
                                                            vm.completeParrotRhythmDuel(activeTrack.id, acc)
                                                            rhythmStep = 0
                                                            rhythmHits = 0
                                                            rhythmMistakes = 0
                                                        }
                                                    }
                                                },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (note == expectedCue) LeafEmerald else LagoonTeal
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("rhythm_note_$note")
                                            ) {
                                                Text(note, fontWeight = FontWeight.Bold, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Mini-Game 3: Moon Crystals & Pirate Treasure Island Expedition
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFF00E5FF).copy(alpha = 0.12f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, Color(0xFF00E5FF), RoundedCornerShape(18.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(Icons.Rounded.Explore, contentDescription = null, tint = Color(0xFF00E5FF))
                                        Text("3. Ay Üssü Kristal Avı & Korsan Hazine Adası", fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = "Ay Kristalleri: ${state.moonCrystals} • Açılan Hazine Sandığı: ${state.treasureChestsOpened}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                vm.jumpToZone(WorldZone.MOON_BASE)
                                                onDismiss()
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3949AB)),
                                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("jump_moon_base_btn")
                                        ) {
                                            Text("Ay Üssüne Işınlan")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                vm.jumpToZone(WorldZone.TREASURE_ISLAND)
                                                onDismiss()
                                            },
                                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("jump_treasure_island_btn")
                                        ) {
                                            Text("Hazine Adasına Git")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
