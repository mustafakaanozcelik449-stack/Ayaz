package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.CityAndChainCatalog
import com.example.game.model.CosmicAndNationCatalog
import com.example.game.model.CountryPalaceDef
import com.example.game.model.PresidentialDecree
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun PalaceGovernanceSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var tab by remember { mutableIntStateOf(0) }
    var stormTarget by remember { mutableStateOf<CountryPalaceDef?>(null) }
    var bypassedGates by remember { mutableIntStateOf(0) }
    var strikes by remember { mutableIntStateOf(0) }
    var sweetCenter by remember { mutableFloatStateOf(0.50f) }
    var cursorPos by remember { mutableFloatStateOf(0.12f) }

    LaunchedEffect(stormTarget?.cityId, bypassedGates) {
        if (stormTarget != null) {
            var dir = 1f
            while (stormTarget != null) {
                val speed = 0.022f + (stormTarget?.securityTier ?: 2) * 0.004f + bypassedGates * 0.005f
                cursorPos += dir * speed
                if (cursorPos >= 0.96f) {
                    cursorPos = 0.96f
                    dir = -1f
                } else if (cursorPos <= 0.04f) {
                    cursorPos = 0.04f
                    dir = 1f
                }
                delay(16L)
            }
        }
    }

    val currentCityPalace = CosmicAndNationCatalog.palaceForCity(state.player.currentCityId)
    val orderedPalaces = remember(state.player.currentCityId) {
        buildList {
            add(currentCityPalace)
            CosmicAndNationCatalog.countryPalaces.firstOrNull { it.cityId == "WASHINGTON" }?.let {
                if (it.cityId != currentCityPalace.cityId) add(it)
            }
            CosmicAndNationCatalog.countryPalaces.forEach { pal ->
                if (pal.cityId != currentCityPalace.cityId && pal.cityId != "WASHINGTON") add(pal)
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF102247), Color(0xFF284B9A))))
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
                                .background(Color.White.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(
                                text = "Beyaz Saray & Ülke Yönetimi",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Yönetilen Ülke: ${state.governedCountries.size}/16 • Devlet Hazinesi: ${state.player.treasuryGold} Altın",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.90f)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }
            }

            // Treasury collection quick card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = HoneyAmber.copy(alpha = 0.15f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.2.dp, HoneyAmber, RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Biriken Milli Vergi Hazinesi", fontWeight = FontWeight.Bold)
                        Text(
                            text = "${state.player.treasuryGold} Altın • Şu anki Saray: ${currentCityPalace.palaceName}",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Button(
                        onClick = { vm.collectTreasuryGold() },
                        colors = ButtonDefaults.buttonColors(containerColor = HoneyAmber),
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("collect_treasury_btn")
                    ) {
                        Text("Hazineyi Topla", color = Color(0xFF1F1600), fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Interactive Palace Storming Mini-Game
            val activeStorm = stormTarget
            if (activeStorm != null) {
                val tolerance = (0.14f - activeStorm.securityTier * 0.01f).coerceAtLeast(0.08f)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = AlertCrimson.copy(alpha = 0.10f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, AlertCrimson, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Baskın: ${activeStorm.palaceName}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("Kapı: $bypassedGates / 3", color = LeafEmerald, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "Yeşil lazer güvenlik bölgesinde 'Güvenliği Aş' düğmesine bas! Hata: $strikes/2",
                            style = MaterialTheme.typography.bodySmall
                        )
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF1A2230))
                        ) {
                            val totalW = maxWidth
                            val zoneStart = (sweetCenter - tolerance).coerceIn(0f, 1f)
                            val zoneWidth = (tolerance * 2f).coerceIn(0.06f, 0.35f)
                            Box(
                                modifier = Modifier
                                    .offset { IntOffset((zoneStart * totalW.toPx()).roundToInt(), 0) }
                                    .width(totalW * zoneWidth)
                                    .fillMaxHeight()
                                    .background(LeafEmerald.copy(alpha = 0.85f))
                            )
                            Box(
                                modifier = Modifier
                                    .offset { IntOffset(((cursorPos * totalW.toPx()) - 4.dp.toPx()).roundToInt(), 0) }
                                    .width(8.dp)
                                    .fillMaxHeight()
                                    .background(HoneyAmber)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    if (abs(cursorPos - sweetCenter) <= tolerance) {
                                        val nextGates = bypassedGates + 1
                                        if (nextGates >= 3) {
                                            vm.stormPalace(activeStorm.cityId, perfectStealth = strikes == 0)
                                            stormTarget = null
                                            bypassedGates = 0
                                            strikes = 0
                                        } else {
                                            bypassedGates = nextGates
                                            sweetCenter = listOf(0.26f, 0.50f, 0.74f)[nextGates % 3]
                                        }
                                    } else {
                                        strikes++
                                        if (strikes >= 2) {
                                            vm.showToast("${activeStorm.palaceName} alarm çaldı! Tekrar baskın dene.")
                                            stormTarget = null
                                            bypassedGates = 0
                                            strikes = 0
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = AlertCrimson),
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("palace_bypass_btn")
                            ) {
                                Icon(Icons.Rounded.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Güvenliği Aş!", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    stormTarget = null
                                    bypassedGates = 0
                                    strikes = 0
                                },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) { Text("Geri Çekil") }
                        }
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
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    label = { Text("16 Ülke Sarayı") },
                    leadingIcon = { Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("tab_palaces")
                )
                FilterChip(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    label = { Text("Yönetimim (${state.governedCountries.size})") },
                    leadingIcon = { Icon(Icons.Rounded.Shield, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("tab_governed")
                )
                FilterChip(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    label = { Text("Kararnameler (${state.activeDecrees.size})") },
                    leadingIcon = { Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("tab_decrees")
                )
                OutlinedButton(
                    onClick = {
                        vm.setMapWaypoint(82f, -142f, currentCityPalace.palaceName)
                        onDismiss()
                    },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("gps_palace_btn")
                ) {
                    Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Saray Kapısı")
                }
            }

            when (tab) {
                0 -> {
                    orderedPalaces.forEach { pal ->
                        val isGoverned = state.governedCountries.any { it.cityId == pal.cityId }
                        val isWhiteHouse = pal.cityId == "WASHINGTON"
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isWhiteHouse) Color(0xFF1565C0).copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (isGoverned || isWhiteHouse) 1.5.dp else 0.dp,
                                    color = if (isGoverned) HoneyAmber else if (isWhiteHouse) Color(0xFF64B5F6) else Color.Transparent,
                                    shape = RoundedCornerShape(16.dp)
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${pal.flagTag} • ${pal.palaceName}", fontWeight = FontWeight.Bold)
                                        Text("${pal.countryName} • Unvan: ${pal.presidentTitle}", style = MaterialTheme.typography.labelSmall, color = LagoonTeal)
                                    }
                                    if (isGoverned) {
                                        Text("YÖNETİM SENDE", color = LeafEmerald, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                    } else {
                                        Text("Güvenlik Sv.${pal.securityTier}", color = AlertCrimson, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                                Text(pal.description, style = MaterialTheme.typography.bodySmall)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Baskın: +${pal.raidGoldLoot} Altın • Vergi: +${pal.passiveTaxPerMin}/dk",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HoneyAmber,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Button(
                                        onClick = {
                                            stormTarget = pal
                                            bypassedGates = 0
                                            strikes = 0
                                            sweetCenter = 0.50f
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isGoverned) LeafEmerald else AlertCrimson
                                        ),
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("storm_palace_${pal.cityId}")
                                    ) {
                                        Text(if (isGoverned) "Hazine Denetle" else "Sarayı Bas!")
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (state.governedCountries.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Henüz ele geçirilmiş bir ülke sarayı yok. ABD Beyaz Saray veya diğer 15 ülkeden birini basıp yönetimi al!",
                                modifier = Modifier.padding(14.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    } else {
                        state.governedCountries.forEach { gov ->
                            val pal = CosmicAndNationCatalog.palaceForCity(gov.cityId)
                            val upgradeCost = if (gov.controlLevel == 1) 900 else 1600
                            val perMin = (pal.passiveTaxPerMin * (0.75f + gov.controlLevel * 0.35f) * (gov.taxRatePct / 15f)).roundToInt()
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = HoneyAmber.copy(alpha = 0.12f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.2.dp, HoneyAmber, RoundedCornerShape(16.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Column {
                                            Text("${pal.countryName} — ${pal.palaceName}", fontWeight = FontWeight.Bold)
                                            Text("Kontrol Sv.${gov.controlLevel}/3 • Gelir: +$perMin Altın/dk • Vergi: %${gov.taxRatePct}", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        listOf(10, 15, 25).forEach { rate ->
                                            FilterChip(
                                                selected = gov.taxRatePct == rate,
                                                onClick = { vm.setCountryTaxRate(gov.cityId, rate) },
                                                label = { Text("%$rate Vergi") },
                                                modifier = Modifier.testTag("tax_${gov.cityId}_$rate")
                                            )
                                        }
                                        Spacer(Modifier.weight(1f))
                                        if (gov.controlLevel < 3) {
                                            Button(
                                                onClick = { vm.fortifyGovernedCountry(gov.cityId) },
                                                colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                                modifier = Modifier.minimumInteractiveComponentSize().testTag("fortify_${gov.cityId}")
                                            ) { Text("Tahkim ($upgradeCost)") }
                                        } else {
                                            Text("MAKS GÜÇ", color = LeafEmerald, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    PresidentialDecree.entries.forEach { d ->
                        val active = d in state.activeDecrees
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = d.accentColor.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.2.dp, if (active) LeafEmerald else d.accentColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(d.title, fontWeight = FontWeight.Bold)
                                    Text(d.summary, style = MaterialTheme.typography.bodySmall)
                                }
                                Spacer(Modifier.width(8.dp))
                                Button(
                                    onClick = { vm.enactPresidentialDecree(d) },
                                    enabled = !active || d == PresidentialDecree.IMMUNITY_SHIELD,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (active && d != PresidentialDecree.IMMUNITY_SHIELD) LeafEmerald else d.accentColor
                                    ),
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("decree_${d.name}")
                                ) {
                                    Text(
                                        text = if (active && d != PresidentialDecree.IMMUNITY_SHIELD) "Yürürlükte" else "${d.costGold} Altın",
                                        color = Color(0xFF0C1524),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeddingRaidSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val activeRaid = state.activeWeddingRaid
    val activeDef = remember(activeRaid?.raidId) {
        activeRaid?.let { r -> CosmicAndNationCatalog.weddingRaids.firstOrNull { it.id == r.raidId } }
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Brush.horizontalGradient(listOf(Color(0xFF4A0B2B), Color(0xFFAD1457))))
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
                                .background(Color.White.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Celebration, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(
                                text = "İso & VIP Düğün Baskını",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Basılan Düğün: ${state.player.weddingsRaided} • Altın: ${state.player.gold} • Sv.${state.player.level}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.90f)
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Sahne: Kır Düğünü Bahçesi (-61.5, -223)", style = MaterialTheme.typography.labelMedium, color = SunlitTerracotta, fontWeight = FontWeight.Bold)
                OutlinedButton(
                    onClick = {
                        vm.setMapWaypoint(-61.5f, -206f, "İso Kır Düğünü Bahçesi")
                        onDismiss()
                    },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("gps_wedding_btn")
                ) {
                    Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Bahçeye Git")
                }
            }

            if (activeRaid != null && activeDef != null) {
                val curPhaseText = activeDef.phases.getOrElse(activeRaid.currentPhaseIndex) { "" }
                val progressFrac = ((activeRaid.currentPhaseIndex) / activeRaid.totalPhases.toFloat()).coerceIn(0f, 1f)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = activeDef.accentColor.copy(alpha = 0.16f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.8.dp, activeDef.accentColor, RoundedCornerShape(18.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("AKTİF BASKIN: ${activeRaid.title}", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Text("${activeRaid.alertTimeLeftSec.roundToInt()}sn", color = AlertCrimson, fontWeight = FontWeight.Bold)
                        }
                        Text("Ev Sahibi: ${activeRaid.hostName} • Cepteki Ganimet: +${activeRaid.accumulatedGold} Altın", style = MaterialTheme.typography.labelSmall)
                        LinearProgressIndicator(
                            progress = { progressFrac },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                            color = HoneyAmber
                        )
                        Text(curPhaseText, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.advanceWeddingRaidPhase() },
                                colors = ButtonDefaults.buttonColors(containerColor = activeDef.accentColor),
                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("advance_wedding_raid_btn")
                            ) {
                                Text(
                                    text = if (activeRaid.currentPhaseIndex + 1 >= activeRaid.totalPhases) "Takı Sandığını Al & Kaç!" else "Aşamayı Geç!",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (!activeRaid.chestLootCollected) {
                                OutlinedButton(
                                    onClick = { vm.collectWeddingChestInWorld() },
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("collect_wedding_chest_btn")
                                ) {
                                    Text("+750 Sandık")
                                }
                            }
                        }
                    }
                }
            }

            CosmicAndNationCatalog.weddingRaids.forEach { raid ->
                val unlocked = state.player.level >= raid.minLevel || state.player.creativeMode
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = raid.accentColor.copy(alpha = 0.10f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.2.dp, raid.accentColor.copy(alpha = 0.50f), RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(raid.title, fontWeight = FontWeight.Bold)
                                Text("${raid.hostName} • ${raid.difficultyLabel}", style = MaterialTheme.typography.labelSmall, color = raid.accentColor, fontWeight = FontWeight.Bold)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(14.dp))
                                Text("+${raid.wantedStarsAdd}", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(raid.description, style = MaterialTheme.typography.bodySmall)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Koruma: ${raid.securityGuards} • Min Sv.${raid.minLevel}", style = MaterialTheme.typography.labelSmall)
                                Text("Ödül: +${raid.baseLootGold} Altın (+750 Sandık)", color = LeafEmerald, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { vm.startWeddingRaid(raid.id) },
                                enabled = unlocked && activeRaid == null,
                                colors = ButtonDefaults.buttonColors(containerColor = raid.accentColor),
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("start_wedding_${raid.id}")
                            ) {
                                Text(if (activeRaid != null) "Baskında" else "Baskını Başlat")
                            }
                        }
                    }
                }
            }
        }
    }
}
