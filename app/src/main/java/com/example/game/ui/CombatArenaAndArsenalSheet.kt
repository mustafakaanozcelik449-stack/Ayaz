package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Pets
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.game.engine.ActivePanel
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.ActiveBossBattleState
import com.example.game.model.CombatArsenalCatalog
import com.example.game.model.CombatBossDef
import com.example.game.model.CombatCategory
import com.example.game.model.CombatElement
import com.example.game.model.CombatItemDef
import com.example.game.model.CombatMoveKind
import com.example.game.model.CombatRank
import com.example.game.model.SpeciesCatalog
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlin.math.roundToInt

@Composable
fun CombatArenaAndArsenalSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    var selectedTab by remember { mutableIntStateOf(0) }
    val loadout = state.combatLoadout
    val totalPower = remember(loadout) { CombatArsenalCatalog.computeLoadoutPower(loadout) }
    val rankTier = remember(loadout.arenaPoints) { CombatArsenalCatalog.rankForPoints(loadout.arenaPoints) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 8.dp,
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .testTag("combat_arena_sheet")
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            // Top Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Savaş Arenası & 108.000+ Cephanelik",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${rankTier.title} • Güç: $totalPower • Zafer: ${loadout.bossesDefeated} • ${SpeciesCatalog.totalBirdAndFishVarieties()} Kuş/Balık Çeşidi",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = HoneyAmber.copy(alpha = 0.18f)
                    ) {
                        Text(
                            text = if (state.player.creativeMode) "∞ Altın" else "${state.player.gold} Altın",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = HoneyAmber,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("close_combat_arena_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Savaş Panelini Kapat")
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.testTag("combat_tab_arena"),
                    text = { Text("Arena & Boss", maxLines = 1) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.testTag("combat_tab_arsenal"),
                    text = { Text("108B+ Cephanelik", maxLines = 1) }
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    modifier = Modifier.testTag("combat_tab_bounties"),
                    text = { Text("Ödül & Pet Zırhı", maxLines = 1) }
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    modifier = Modifier.testTag("combat_tab_species"),
                    text = { Text("21B+ Kuş/Balık", maxLines = 1) }
                )
            }

            Spacer(Modifier.height(10.dp))

            when (selectedTab) {
                0 -> ArenaBattleTab(state = state, totalPower = totalPower, vm = vm)
                1 -> ArsenalCatalogTab(state = state, totalPower = totalPower, vm = vm)
                2 -> BountiesAndPetArmorTab(state = state, vm = vm)
                else -> BirdAndFishShowcaseTab(vm = vm)
            }
        }
    }
}

@Composable
private fun ArenaBattleTab(
    state: WorldUiState,
    totalPower: Int,
    vm: WorldViewModel
) {
    val loadout = state.combatLoadout
    val activeBattle = state.activeBossBattle

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 12.dp)
    ) {
        // Loot Chest & Active Summary Row
        item(key = "loot_chest_banner") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                border = BorderStroke(1.dp, HoneyAmber.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = HoneyAmber)
                        Column {
                            Text(
                                text = "Ganimet Sandıkları: ${loadout.lootChestsPending} Bekliyor",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Toplam Hasar: ${loadout.totalDamageDealt} • Arena Puanı: ${loadout.arenaPoints}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Button(
                        onClick = { vm.openCombatLootChest() },
                        enabled = loadout.lootChestsPending > 0,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("open_loot_chest_btn")
                    ) {
                        Text("Sandık Aç")
                    }
                }
            }
        }

        // Active Boss Battle Card
        if (activeBattle != null) {
            item(key = "active_boss_battle") {
                ActiveBossBattleCard(battle = activeBattle, vm = vm)
            }
        }

        // Boss Wave Roster Header
        item(key = "boss_list_header") {
            Text(
                text = "16 Efsanevi Boss Dalgası (Seç ve Arenaya Çık)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        items(CombatArsenalCatalog.bosses, key = { it.id }) { boss ->
            BossChallengeCard(
                boss = boss,
                playerPower = totalPower,
                isBattleActive = activeBattle != null,
                onChallenge = { vm.startBossBattle(boss.id) }
            )
        }
    }
}

@Composable
private fun ActiveBossBattleCard(
    battle: ActiveBossBattleState,
    vm: WorldViewModel
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = battle.boss.accentColor.copy(alpha = 0.11f),
        border = BorderStroke(1.5.dp, battle.boss.accentColor)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tur ${battle.turnNumber} • ${battle.boss.name} (${battle.boss.element.title})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = battle.boss.specialMechanic,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                OutlinedButton(
                    onClick = { vm.dismissBossBattle() },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Text(if (battle.isVictory || battle.isDefeat) "Kapat" else "Geri Çekil")
                }
            }

            // Boss HP & Shield Bars
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Boss Canı", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("${battle.bossHp} / ${battle.boss.maxHp} HP • Kalkan: ${battle.bossShield}", style = MaterialTheme.typography.labelMedium)
                }
                LinearProgressIndicator(
                    progress = { (battle.bossHp.toFloat() / battle.boss.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    color = AlertCrimson,
                    modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(6.dp))
                )
                if (battle.boss.shieldHp > 0) {
                    LinearProgressIndicator(
                        progress = { (battle.bossShield.toFloat() / battle.boss.shieldHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        color = Color(0xFF38BDF8),
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(6.dp))
                    )
                }
            }

            // Player HP, Shield, Stamina, Adrenaline
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Oyuncu HP: ${battle.playerHp}/${battle.playerMaxHp} (Kalkan ${battle.playerShield})", style = MaterialTheme.typography.labelMedium)
                    Text("Kombo x${battle.comboCount} • Stamina ${battle.stamina} • Ulti %${battle.adrenaline}", style = MaterialTheme.typography.labelMedium, color = HoneyAmber)
                }
                LinearProgressIndicator(
                    progress = { (battle.playerHp.toFloat() / battle.playerMaxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    color = LeafEmerald,
                    modifier = Modifier.fillMaxWidth().height(9.dp).clip(RoundedCornerShape(6.dp))
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LinearProgressIndicator(
                        progress = { (battle.stamina / 100f).coerceIn(0f, 1f) },
                        color = LagoonTeal,
                        modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(6.dp))
                    )
                    LinearProgressIndicator(
                        progress = { (battle.adrenaline / 100f).coerceIn(0f, 1f) },
                        color = HoneyAmber,
                        modifier = Modifier.weight(1f).height(6.dp).clip(RoundedCornerShape(6.dp))
                    )
                }
            }

            // Combat Log & Active Reaction
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (!battle.lastReactionName.isNullOrBlank()) {
                        Text(
                            text = "ELEMENT REAKSİYONU TETİKLENDİ: ${battle.lastReactionName}!",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = SunlitTerracotta
                        )
                    }
                    Text(
                        text = battle.lastLog,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            if (!battle.isVictory && !battle.isDefeat) {
                // 7 Interactive Combat Moves
                val rows = remember { CombatMoveKind.entries.chunked(2) }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    rows.forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            pair.forEach { move ->
                                val isUlt = move == CombatMoveKind.ADRENALINE_ULTIMATE
                                val enabled = if (isUlt) battle.adrenaline >= 100 else battle.stamina >= move.staminaCost
                                Button(
                                    onClick = { vm.performCombatMove(move) },
                                    enabled = enabled,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isUlt) HoneyAmber else MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("combat_move_${move.name.lowercase()}")
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = move.title,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (move.staminaCost > 0) "${move.staminaCost} Stamina" else move.cooldownDesc,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            } else {
                Button(
                    onClick = { vm.startBossBattle(battle.boss.id) },
                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                ) {
                    Text(if (battle.isVictory) "Bu Bossu Tekrar Kes" else "Tekrar Dene")
                }
            }
        }
    }
}

@Composable
private fun BossChallengeCard(
    boss: CombatBossDef,
    playerPower: Int,
    isBattleActive: Boolean,
    onChallenge: () -> Unit
) {
    val readyRatio = playerPower.toFloat() / boss.recommendedPower.coerceAtLeast(1)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, boss.accentColor.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Dalga ${boss.stage}: ${boss.name} • ${boss.element.title}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${boss.title} • HP: ${boss.maxHp} • Kalkan: ${boss.shieldHp} • Önerilen Güç: ${boss.recommendedPower}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Ödül: +${boss.rewardGold} Altın, +${boss.rewardCrystals} Ay Kristali, +1 Sandık",
                    style = MaterialTheme.typography.labelSmall,
                    color = HoneyAmber
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onChallenge,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (readyRatio >= 0.9f) LeafEmerald else boss.accentColor
                ),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("challenge_${boss.id}")
            ) {
                Text(if (isBattleActive) "Değiştir" else "Savaş")
            }
        }
    }
}

@Composable
private fun ArsenalCatalogTab(
    state: WorldUiState,
    totalPower: Int,
    vm: WorldViewModel
) {
    val loadout = state.combatLoadout
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<CombatCategory?>(null) }
    var selectedElement by remember { mutableStateOf<CombatElement?>(null) }
    var selectedRank by remember { mutableStateOf<CombatRank?>(null) }
    var currentPage by remember { mutableIntStateOf(0) }

    val pageResult = remember(searchQuery, selectedCategory, selectedElement, selectedRank, currentPage) {
        CombatArsenalCatalog.searchPaged(
            query = searchQuery,
            categoryFilter = selectedCategory,
            elementFilter = selectedElement,
            rankFilter = selectedRank,
            page = currentPage,
            pageSize = 24
        )
    }

    val equippedList = remember(loadout) {
        listOf(
            CombatCategory.WEAPON to loadout.equippedWeaponId,
            CombatCategory.ARMOR to loadout.equippedArmorId,
            CombatCategory.VEHICLE to loadout.equippedVehicleId,
            CombatCategory.MECHANIC to loadout.equippedMechanicId,
            CombatCategory.DRONE to loadout.equippedDroneId,
            CombatCategory.MODULE to loadout.equippedModuleId
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
        // Active Equipped Loadout + Forge Upgrade Bar
        item(key = "loadout_forge_panel") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Aktif 6'lı Savaş Dizilimi & Demirci (+%14/Sv.) • Toplam Güç: $totalPower",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(equippedList, key = { it.first.name }) { (cat, id) ->
                            val item = CombatArsenalCatalog.resolveById(id)
                            val forgeLv = loadout.forgeLevels[id] ?: 0
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, cat.accentColor.copy(alpha = 0.5f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${cat.shortLabel} (+$forgeLv)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = cat.accentColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item?.name ?: "Varsayılan",
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    OutlinedButton(
                                        onClick = { vm.forgeUpgradeCombatSlot(cat) },
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .testTag("forge_${cat.name.lowercase()}")
                                    ) {
                                        Icon(Icons.Rounded.Upgrade, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(if (forgeLv >= 15) "MAX" else "Yükselt (${280 * (forgeLv + 1)})")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Search & Filters
        item(key = "arsenal_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        currentPage = 0
                    },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    label = { Text("108.000+ Silah, Mech, Dron, Mekanik & Efsun Ara") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("arsenal_search_input")
                )

                // Category Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item(key = "cat_all") {
                        FilterChip(
                            selected = selectedCategory == null,
                            onClick = { selectedCategory = null; currentPage = 0 },
                            label = { Text("Tümü (108.000)") }
                        )
                    }
                    items(CombatCategory.entries, key = { it.name }) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = {
                                selectedCategory = if (selectedCategory == cat) null else cat
                                currentPage = 0
                            },
                            label = { Text("${cat.shortLabel} (18B)") }
                        )
                    }
                }

                // Element & Rank Chips
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CombatElement.entries.forEach { elem ->
                        FilterChip(
                            selected = selectedElement == elem,
                            onClick = {
                                selectedElement = if (selectedElement == elem) null else elem
                                currentPage = 0
                            },
                            label = { Text(elem.title) }
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CombatRank.entries.forEach { rk ->
                        FilterChip(
                            selected = selectedRank == rk,
                            onClick = {
                                selectedRank = if (selectedRank == rk) null else rk
                                currentPage = 0
                            },
                            label = { Text(rk.title) }
                        )
                    }
                }

                // Pagination Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${pageResult.totalMatchingCount} eşleşme • Sayfa ${pageResult.page + 1} / ${pageResult.totalPages}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { currentPage = (pageResult.page - 1).coerceAtLeast(0) },
                            enabled = pageResult.page > 0,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) { Text("Önceki") }
                        OutlinedButton(
                            onClick = { currentPage = (pageResult.page + 1).coerceAtMost(pageResult.totalPages - 1) },
                            enabled = pageResult.page + 1 < pageResult.totalPages,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) { Text("Sonraki") }
                    }
                }
            }
        }

        items(pageResult.items, key = { it.id }) { item ->
            val owned = item.id in loadout.ownedItemIds
            val equipped = item.id == loadout.equippedWeaponId ||
                item.id == loadout.equippedArmorId ||
                item.id == loadout.equippedVehicleId ||
                item.id == loadout.equippedMechanicId ||
                item.id == loadout.equippedDroneId ||
                item.id == loadout.equippedModuleId
            CombatArsenalItemRow(
                item = item,
                owned = owned,
                equipped = equipped,
                creativeMode = state.player.creativeMode,
                onAction = { vm.buyOrEquipCombatItem(item) }
            )
        }
    }
}

@Composable
private fun CombatArsenalItemRow(
    item: CombatItemDef,
    owned: Boolean,
    equipped: Boolean,
    creativeMode: Boolean,
    onAction: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        border = BorderStroke(
            width = if (equipped) 1.6.dp else 1.dp,
            color = if (equipped) LeafEmerald else item.rank.color.copy(alpha = 0.45f)
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = item.rank.color,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${item.category.shortLabel} • Saldırı ${item.attackPower} • Savunma ${item.defensePower} • Hız +${item.speedBonus} • Kritik %${item.critChancePct}",
                    style = MaterialTheme.typography.bodySmall
                )
                Text(
                    text = "${item.mechanicSummary} (Sv.${item.minLevel}+)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onAction,
                enabled = !equipped,
                colors = ButtonDefaults.buttonColors(
                    containerColor = when {
                        equipped -> LeafEmerald
                        owned -> LagoonTeal
                        else -> item.category.accentColor
                    }
                ),
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    when {
                        equipped -> "Kuşanıldı"
                        owned -> "Kuşan"
                        creativeMode -> "Ücretsiz Al"
                        else -> "${item.priceGold} Altın"
                    }
                )
            }
        }
    }
}

@Composable
private fun BountiesAndPetArmorTab(
    state: WorldUiState,
    vm: WorldViewModel
) {
    val loadout = state.combatLoadout
    val rankTier = remember(loadout.arenaPoints) { CombatArsenalCatalog.rankForPoints(loadout.arenaPoints) }
    val nextTier = remember(rankTier) {
        CombatArsenalCatalog.arenaRanks.firstOrNull { it.tier == rankTier.tier + 1 }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(bottom = 14.dp)
    ) {
        // Gladiator Arena League Banner
        item(key = "arena_league_card") {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = rankTier.color.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, rankTier.color)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Gladyatör Ligi: ${rankTier.title} (Rütbe ${rankTier.tier}/9)",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Arena Puanı: ${loadout.arenaPoints} • Zafer Altın Bonusu: +%${rankTier.goldBonusPct}" +
                            if (nextTier != null) " • Sonraki: ${nextTier.title} (${nextTier.minPoints} puan)" else " • ZİRVE RÜTBE!",
                        style = MaterialTheme.typography.bodySmall
                    )
                    if (nextTier != null) {
                        val span = (nextTier.minPoints - rankTier.minPoints).coerceAtLeast(1)
                        val prog = ((loadout.arenaPoints - rankTier.minPoints).toFloat() / span).coerceIn(0f, 1f)
                        LinearProgressIndicator(
                            progress = { prog },
                            color = rankTier.color,
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(6.dp))
                        )
                    }
                }
            }
        }

        // Bounty Contracts
        item(key = "bounty_header") {
            Text(
                text = "8 Ödül Avı Kontratı (Boss Zaferleriyle Açılır)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(CombatArsenalCatalog.bountyContracts, key = { it.id }) { contract ->
            val claimed = contract.id in loadout.bountiesClaimed
            val ready = !claimed && loadout.bossesDefeated >= contract.requiredWins
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${contract.targetName} (${contract.regionLabel})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Şart: ${contract.requiredWins} Boss Zaferi (${loadout.bossesDefeated}/${contract.requiredWins}) • Ödül: ${contract.rewardGold} Altın + ${contract.rewardCrystals} Kristal",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { vm.claimBountyContract(contract.id) },
                        enabled = ready,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(if (claimed) "Alındı" else if (ready) "Ödülü Al" else "Kilitli")
                    }
                }
            }
        }

        // Cyber Pet Armors
        item(key = "pet_armor_header") {
            Text(
                text = "8 Siber Kuş & Yoldaş Savaş Zırhı",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(CombatArsenalCatalog.cyberPetArmors, key = { it.id }) { petArmor ->
            val owned = petArmor.id in loadout.ownedPetArmors
            val equipped = petArmor.id == loadout.equippedPetArmorId
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, if (equipped) LeafEmerald else petArmor.accentColor.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = petArmor.name,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = petArmor.accentColor
                        )
                        Text(
                            text = "Saldırı +${petArmor.bonusAttack} • Savunma +${petArmor.bonusDefense} • Kritik +%${petArmor.bonusCritPct}",
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = petArmor.passiveSkill,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = { vm.buyOrEquipPetArmor(petArmor.id) },
                        enabled = !equipped,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text(
                            when {
                                equipped -> "Kuşanıldı"
                                owned -> "Kuşan"
                                state.player.creativeMode -> "Ücretsiz"
                                else -> "${petArmor.priceGold} Altın"
                            }
                        )
                    }
                }
            }
        }

        // Elemental Reactions Matrix
        item(key = "reactions_header") {
            Text(
                text = "10 Element Kombo Reaksiyonu Rehberi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
        items(CombatArsenalCatalog.elementalReactions, key = { it.id }) { rx ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = rx.color.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, rx.color.copy(alpha = 0.4f))
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                    Text(
                        text = "${rx.title} (${rx.elemA.title} + ${rx.elemB.title}) • x${rx.bonusDamageMul} Hasar",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = rx.color
                    )
                    Text(rx.description, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun BirdAndFishShowcaseTab(vm: WorldViewModel) {
    var showBirds by remember { mutableStateOf(true) }
    var filterQuery by remember { mutableStateOf("") }
    var page by remember { mutableIntStateOf(0) }

    val pageSize = 24
    val q = filterQuery.trim().lowercase()

    val filteredBirds = remember(q) {
        if (q.isEmpty()) SpeciesCatalog.birdSpecies
        else SpeciesCatalog.birdSpecies.filter { it.name.lowercase().contains(q) }
    }
    val filteredFish = remember(q) {
        if (q.isEmpty()) SpeciesCatalog.fishSpecies
        else SpeciesCatalog.fishSpecies.filter { it.name.lowercase().contains(q) }
    }

    val morphs = SpeciesCatalog.birdMorphs
    val variants = SpeciesCatalog.fishVariants
    val totalMatches = if (showBirds) filteredBirds.size * morphs.size else filteredFish.size * variants.size
    val totalPages = ((totalMatches + pageSize - 1) / pageSize).coerceAtLeast(1)
    val safePage = page.coerceIn(0, totalPages - 1)
    val startIdx = safePage * pageSize
    val endIdx = (startIdx + pageSize).coerceAtMost(totalMatches)

    val pageEntries = remember(showBirds, filteredBirds, filteredFish, safePage) {
        val list = ArrayList<Triple<String, String, String>>(pageSize)
        if (showBirds) {
            for (idx in startIdx until endIdx) {
                val sp = filteredBirds[idx / morphs.size]
                val mp = morphs[idx % morphs.size]
                list.add(Triple("${sp.name} — ${mp.name}", "Baz ${sp.basePrice} Altın • Sv.${sp.unlockLevel} • ${sp.description}", "c_${sp.id}_${mp.id}"))
            }
        } else {
            for (idx in startIdx until endIdx) {
                val sp = filteredFish[idx / variants.size]
                val vr = variants[idx % variants.size]
                list.add(Triple("${sp.name} — ${vr.name}", "Baz ${sp.basePrice} Altın • Sv.${sp.unlockLevel} • ${sp.description}", "f_${sp.id}_${vr.id}"))
            }
        }
        list
    }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = LagoonTeal.copy(alpha = 0.14f)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${SpeciesCatalog.totalBirdAndFishVarieties()} Kuş & Balık Çeşidi",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${SpeciesCatalog.birdSpecies.size} Kuş × ${morphs.size} Morf = ${SpeciesCatalog.birdComboCount()} • ${SpeciesCatalog.fishSpecies.size} Balık × ${variants.size} Varyant = ${SpeciesCatalog.fishComboCount()}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                Button(
                    onClick = { vm.openPanel(ActivePanel.SHOP_CATALOG) },
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Toptancıya Git")
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            FilterChip(
                selected = showBirds,
                onClick = { showBirds = true; page = 0 },
                label = { Text("Kuşlar (${SpeciesCatalog.birdComboCount()})") }
            )
            FilterChip(
                selected = !showBirds,
                onClick = { showBirds = false; page = 0 },
                label = { Text("Balıklar (${SpeciesCatalog.fishComboCount()})") }
            )
            OutlinedTextField(
                value = filterQuery,
                onValueChange = { filterQuery = it; page = 0 },
                label = { Text("Tür Ara") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$totalMatches çeşit • Sayfa ${safePage + 1} / $totalPages",
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { page = (safePage - 1).coerceAtLeast(0) },
                    enabled = safePage > 0,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) { Text("Önceki") }
                OutlinedButton(
                    onClick = { page = (safePage + 1).coerceAtMost(totalPages - 1) },
                    enabled = safePage + 1 < totalPages,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) { Text("Sonraki") }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            items(pageEntries, key = { it.third }) { (title, desc, _) ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                        Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
