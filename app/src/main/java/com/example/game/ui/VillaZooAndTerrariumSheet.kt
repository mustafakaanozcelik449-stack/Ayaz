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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Search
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
import com.example.game.model.HabitatType
import com.example.game.model.WorldZone
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlin.math.roundToInt

@Composable
fun VillaZooAndTerrariumSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    initialTab: Int = 0,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab) } // 0 = Villa & Aqua Zoo, 1 = 576 Teraryum, 2 = 16 Yoldaş
    var selectedMorphId by remember { mutableStateOf(EmpireAndAdventureCatalog.reptileMorphs.first().id) }
    var reptileSearch by remember { mutableStateOf("") }

    val activeMorph = remember(selectedMorphId) { EmpireAndAdventureCatalog.reptileMorphById(selectedMorphId) }
    val filteredReptiles = remember(reptileSearch) {
        val q = reptileSearch.trim().lowercase()
        if (q.isBlank()) EmpireAndAdventureCatalog.reptileSpecies
        else EmpireAndAdventureCatalog.reptileSpecies.filter {
            it.name.lowercase().contains(q) || it.rarityTag.lowercase().contains(q) || it.habitatHint.lowercase().contains(q)
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 16.dp,
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .testTag("villa_zoo_terrarium_sheet")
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
                    .background(Brush.horizontalGradient(listOf(Color(0xFF0E4D45), Color(0xFF1E847F))))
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
                            Icon(Icons.Rounded.Home, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(
                                text = "Lüks Villa, Aqua Zoo & 576 Teraryum",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Teraryum: ${state.ownedReptiles.size}/576 • Yoldaş: ${state.ownedCompanions.size}/16 • Zoo Gişe Sv.${state.zooTicketsLevel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("villa_sheet_close_btn")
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
                    label = { Text("Villa & Aqua Zoo") },
                    leadingIcon = { Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("tab_villa_zoo")
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("576 Teraryum (${state.ownedReptiles.size})") },
                    leadingIcon = { Icon(Icons.Rounded.Pets, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("tab_terrarium_576")
                )
                FilterChip(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    label = { Text("16 Efsane Yoldaş (${state.ownedCompanions.size})") },
                    leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("tab_companions_16")
                )
            }

            when (selectedTab) {
                0 -> {
                    val zooUpgradeCost = state.zooTicketsLevel * 620
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Aqua Zoo card
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = Color(0xFF00BCD4).copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, Color(0xFF00ACC1), RoundedCornerShape(18.dp))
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
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Rounded.WaterDrop, contentDescription = null, tint = LagoonTeal)
                                            Text("Akva Zoo & Köpekbalığı Tüneli (Sv.${state.zooTicketsLevel}/10)", fontWeight = FontWeight.Bold)
                                        }
                                        Text(
                                            text = "Kasa: ${state.zooTicketBankGold}G",
                                            color = HoneyAmber,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                    Text(
                                        text = "3D Dev Deniz Canlıları havuzunda yüzerken turist biletleri otomatik kasada birikir!",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { vm.claimZooTicketBank() },
                                            enabled = state.zooTicketBankGold > 0,
                                            colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("claim_zoo_bank_btn")
                                        ) {
                                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Bilet Tahsil Et")
                                        }
                                        Button(
                                            onClick = { vm.upgradeAquaZooTickets() },
                                            enabled = state.zooTicketsLevel < 10,
                                            colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("upgrade_zoo_tickets_btn")
                                        ) {
                                            Text(
                                                if (state.zooTicketsLevel >= 10) "Maks. Sv"
                                                else "Gişe Geliştir (${if (state.player.creativeMode) "∞" else "${zooUpgradeCost}G"})"
                                            )
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                vm.jumpToZone(WorldZone.AQUA_ZOO)
                                                onDismiss()
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("jump_aqua_zoo_btn")
                                        ) {
                                            Icon(Icons.Rounded.Place, contentDescription = "Aqua Zoo'ya Git", modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }

                        // Luxury Villa card
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = HoneyAmber.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, HoneyAmber, RoundedCornerShape(18.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (state.villaOwned) "Boğaziçi VIP Sahil Malikanesi (Senin)" else "Boğaziçi VIP Sahil Malikanesi",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (state.villaOwned) "Kurulu yükseltmeler: ${state.ownedVillaUpgrades.size}/8 • Villanın içinde pasif altın geliri üretiliyor!"
                                        else "Kıyıdaki devasa villayı satın al, 8 özel yükseltme kur ve çatı helipadine iniş yap!",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (!state.villaOwned) {
                                            Button(
                                                onClick = { vm.buyLuxuryVilla() },
                                                colors = ButtonDefaults.buttonColors(containerColor = HoneyAmber, contentColor = Color(0xFF1A1A1A)),
                                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("buy_luxury_villa_btn")
                                            ) {
                                                Text(
                                                    text = if (state.player.creativeMode) "Malikaneyi Al (∞)" else "Tapu Al (2800 Altın)",
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                vm.jumpToZone(WorldZone.LUXURY_VILLA)
                                                onDismiss()
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("jump_luxury_villa_btn")
                                        ) {
                                            Icon(Icons.Rounded.Place, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Villaya Işınlan")
                                        }
                                    }
                                }
                            }
                        }

                        // Special Terrarium & Zoo Shark Tank Placements
                        item {
                            Text("Özel Teraryum & Akva Zoo Üniteleri Kur", fontWeight = FontWeight.Bold)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState())
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    HabitatType.TERRARIUM_GLASS,
                                    HabitatType.TERRARIUM_BIO,
                                    HabitatType.ZOO_SHARK_TANK
                                ).forEach { ht ->
                                    OutlinedButton(
                                        onClick = { vm.buyAndPlaceNewHabitat(ht, state.activeZone) },
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("install_habitat_${ht.name.lowercase()}")
                                    ) {
                                        Text("${ht.title} (${if (state.player.creativeMode) "∞" else "${ht.price}G"})")
                                    }
                                }
                            }
                        }

                        items(EmpireAndAdventureCatalog.villaUpgrades, key = { it.id }) { upg ->
                            val owned = upg.id in state.ownedVillaUpgrades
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
                                        Text(upg.title, fontWeight = FontWeight.Bold)
                                        Text(upg.description, style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            text = "+${upg.passiveGoldPerMin} Altın/dk • +${upg.prestigeBonus} İtibar",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = upg.accentColor,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    if (owned) {
                                        Text("Kurulu ✓", color = LeafEmerald, fontWeight = FontWeight.ExtraBold)
                                    } else {
                                        Button(
                                            onClick = { vm.buyVillaUpgrade(upg.id) },
                                            enabled = state.villaOwned,
                                            colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("buy_villa_upg_${upg.id}")
                                        ) {
                                            Text(if (state.player.creativeMode) "∞" else "${upg.costGold}G")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = reptileSearch,
                            onValueChange = { reptileSearch = it },
                            placeholder = { Text("24 sürüngen / amfibi türü ara...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("reptile_search_input")
                        )
                        Text(
                            text = "Genetik Renk Morfu Seç (24 Morf × 24 Tür = 576 Koleksiyon):",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            EmpireAndAdventureCatalog.reptileMorphs.forEach { morph ->
                                val isSel = morph.id == selectedMorphId
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isSel) morph.primaryColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .border(if (isSel) 2.dp else 1.dp, if (isSel) HoneyAmber else Color.Transparent, RoundedCornerShape(12.dp))
                                        .clickable { selectedMorphId = morph.id }
                                        .minimumInteractiveComponentSize()
                                        .testTag("reptile_morph_${morph.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(morph.primaryColor))
                                        Text("${morph.name} (${morph.rarityMultiplier}x)", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredReptiles, key = { it.id }) { sp ->
                                val comboId = "${sp.id}:${activeMorph.id}"
                                val ownedCombo = comboId in state.ownedReptiles
                                val estPrice = (sp.basePrice * activeMorph.rarityMultiplier).roundToInt()
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (ownedCombo) LeafEmerald.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, if (ownedCombo) LeafEmerald else Color.Transparent, RoundedCornerShape(16.dp))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text("${activeMorph.name} ${sp.name}", fontWeight = FontWeight.Bold)
                                            Text(sp.description, style = MaterialTheme.typography.bodySmall)
                                            Text(
                                                text = "${sp.rarityTag} • ${sp.habitatHint} • Sv.${sp.unlockLevel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = LagoonTeal,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Button(
                                            onClick = { vm.buyReptile(sp.id, activeMorph.id) },
                                            enabled = !ownedCombo,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (ownedCombo) LeafEmerald else SunlitTerracotta
                                            ),
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("buy_reptile_${sp.id}")
                                        ) {
                                            Text(if (ownedCombo) "Var ✓" else if (state.player.creativeMode) "∞" else "${estPrice}G")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (state.activeCompanionId.isNotBlank()) {
                            item {
                                OutlinedButton(
                                    onClick = { vm.selectCompanion("") },
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("retire_companion_btn")
                                ) {
                                    Text("Aktif 3D Yoldaşı Dinlendir")
                                }
                            }
                        }

                        items(EmpireAndAdventureCatalog.mythicCompanions, key = { it.id }) { comp ->
                            val owned = comp.id in state.ownedCompanions || state.player.creativeMode
                            val active = comp.id == state.activeCompanionId
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (active) comp.glowColor.copy(alpha = 0.20f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, if (active) comp.glowColor else Color.Transparent, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(comp.bodyColor)
                                                .border(2.dp, comp.glowColor, CircleShape)
                                        )
                                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text("${comp.name} (${comp.speciesLabel})", fontWeight = FontWeight.Bold)
                                            Text(comp.description, style = MaterialTheme.typography.bodySmall)
                                            Text(
                                                text = "Oto-Eser: ${comp.autoCollectRadiusM}m • Şans +%${comp.luckBonusPct}${if (comp.squawksAtThieves) " • Hırsız Alarmı" else ""} • Sv.${comp.unlockLevel}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = LagoonTeal,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = {
                                            if (owned) vm.selectCompanion(comp.id)
                                            else vm.buyCompanion(comp.id)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = when {
                                                active -> LeafEmerald
                                                owned -> LagoonTeal
                                                else -> HoneyAmber
                                            },
                                            contentColor = if (!owned) Color(0xFF1A1A1A) else Color.White
                                        ),
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("companion_btn_${comp.id}")
                                    ) {
                                        Text(
                                            text = when {
                                                active -> "Aktif ✓"
                                                owned -> "Çağır"
                                                state.player.creativeMode -> "∞"
                                                else -> "${comp.priceGold}G"
                                            },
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
}
