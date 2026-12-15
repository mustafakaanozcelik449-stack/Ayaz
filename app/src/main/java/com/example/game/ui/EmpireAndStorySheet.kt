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
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Verified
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
import com.example.game.model.CreatureKind
import com.example.game.model.EmpireAndAdventureCatalog
import com.example.game.model.SpeciesCatalog
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta

@Composable
fun EmpireAndStorySheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = İmparatorluk, 1 = Hikaye, 2 = VIP Ünlüler
    var empireNameInput by remember(state.empireName) { mutableStateOf(state.empireName) }
    var currencyInput by remember(state.empireCurrencyName) { mutableStateOf(state.empireCurrencyName) }
    var selectedFlagId by remember(state.empireFlagId) { mutableStateOf(state.empireFlagId) }

    val rank = remember(state.player.reputation, state.governedCountries.size) {
        EmpireAndAdventureCatalog.empireRankFor(state.player.reputation, state.governedCountries.size)
    }
    val activeFlag = remember(selectedFlagId) { EmpireAndAdventureCatalog.flagById(selectedFlagId) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 16.dp,
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .testTag("empire_story_sheet")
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
                    .background(Brush.horizontalGradient(listOf(Color(0xFF1F1638), Color(0xFF3E246E))))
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
                                .background(activeFlag.primaryColor)
                                .border(2.dp, activeFlag.secondaryColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = activeFlag.symbolTag,
                                style = MaterialTheme.typography.titleLarge,
                                color = activeFlag.secondaryColor
                            )
                        }
                        Column {
                            Text(
                                text = state.empireName,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${rank.title} • +${rank.passiveBonusPct}% Pasif Güç • ${state.ownedBillboards.size}/${EmpireAndAdventureCatalog.billboardSlots.size} Tabela",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("empire_sheet_close_btn")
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
                    label = { Text("İmparatorluk & Tabelalar") },
                    leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("tab_empire_identity")
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Hikaye (${(state.storyMissionIndex + 1).coerceAtMost(12)}/12)") },
                    leadingIcon = { Icon(Icons.Rounded.MenuBook, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("tab_story_missions")
                )
                FilterChip(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    label = { Text("VIP Ünlüler (${EmpireAndAdventureCatalog.vipCelebrities.size})") },
                    leadingIcon = { Icon(Icons.Rounded.Star, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("tab_vip_celebrities")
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
                                color = rank.badgeColor.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, rank.badgeColor, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = rank.badgeColor, modifier = Modifier.size(34.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Mevcut Ünvan: ${rank.title}", fontWeight = FontWeight.ExtraBold)
                                        Text(
                                            "İtibar: ${state.player.reputation} • Yönetilen Ülke: ${state.governedCountries.size} • Altın: ${if (state.player.creativeMode) "∞" else state.player.gold} ${state.empireCurrencyName}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text("İmparatorluk Kimliği & Bayrağı", fontWeight = FontWeight.Bold)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = empireNameInput,
                                            onValueChange = { empireNameInput = it.take(28) },
                                            label = { Text("İmparatorluk Adı") },
                                            singleLine = true,
                                            modifier = Modifier.weight(1.4f).testTag("empire_name_input")
                                        )
                                        OutlinedTextField(
                                            value = currencyInput,
                                            onValueChange = { currencyInput = it.take(12) },
                                            label = { Text("Para Birimi") },
                                            singleLine = true,
                                            modifier = Modifier.weight(0.9f).testTag("empire_currency_input")
                                        )
                                    }
                                    Text("İmparatorluk Bayrağını Seç (12 Arma):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        EmpireAndAdventureCatalog.empireFlags.forEach { flag ->
                                            val isSelected = flag.id == selectedFlagId
                                            Surface(
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (isSelected) flag.primaryColor.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
                                                modifier = Modifier
                                                    .border(
                                                        if (isSelected) 2.dp else 1.dp,
                                                        if (isSelected) HoneyAmber else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f),
                                                        RoundedCornerShape(12.dp)
                                                    )
                                                    .clickable { selectedFlagId = flag.id }
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("flag_chip_${flag.id}")
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(20.dp)
                                                            .clip(CircleShape)
                                                            .background(flag.primaryColor),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(flag.symbolTag, color = flag.secondaryColor, style = MaterialTheme.typography.labelSmall)
                                                    }
                                                    Text(flag.title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                                }
                                            }
                                        }
                                    }
                                    Button(
                                        onClick = { vm.updateEmpireIdentity(empireNameInput, selectedFlagId, currencyInput) },
                                        colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .minimumInteractiveComponentSize()
                                            .testTag("save_empire_identity_btn")
                                    ) {
                                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("İmparatorluk Adı & Bayrağını Kaydet")
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "3D Şehir İmparatorluk Tabelaları (${state.ownedBillboards.size}/${EmpireAndAdventureCatalog.billboardSlots.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        items(EmpireAndAdventureCatalog.billboardSlots, key = { it.slotId }) { slot ->
                            val owned = slot.slotId in state.ownedBillboards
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
                                        Text(slot.label, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = if (owned) "3D Tabelan bu noktada yükseliyor! Rotaya eklemek için tıkla."
                                            else "Koordinat (${slot.worldX.toInt()}, ${slot.worldZ.toInt()}) • +3 İtibar • 420 Altın",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    if (owned) {
                                        OutlinedButton(
                                            onClick = {
                                                vm.placeEmpireBillboard(slot.slotId)
                                                onDismiss()
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("billboard_nav_${slot.slotId}")
                                        ) {
                                            Icon(Icons.Rounded.Place, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("İşaretle")
                                        }
                                    } else {
                                        Button(
                                            onClick = { vm.placeEmpireBillboard(slot.slotId) },
                                            colors = ButtonDefaults.buttonColors(containerColor = HoneyAmber, contentColor = Color(0xFF1B1B1B)),
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("billboard_buy_${slot.slotId}")
                                        ) {
                                            Text(if (state.player.creativeMode) "Dik (∞)" else "420 Altın", fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val missions = EmpireAndAdventureCatalog.storyMissions
                    val curIdx = state.storyMissionIndex.coerceIn(0, missions.lastIndex)
                    val curMission = missions[curIdx]
                    val ratio = (state.storyProgress.toFloat() / curMission.targetGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
                    val canClaim = state.storyProgress >= curMission.targetGoal || state.player.creativeMode

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = LagoonTeal.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.5.dp, LagoonTeal, RoundedCornerShape(18.dp))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(curMission.chapterTitle, style = MaterialTheme.typography.labelLarge, color = LagoonTeal, fontWeight = FontWeight.ExtraBold)
                                    Text(curMission.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text(curMission.objectiveHint, style = MaterialTheme.typography.bodyMedium)
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(6.dp)),
                                        color = if (canClaim) LeafEmerald else HoneyAmber
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "İlerleme: ${state.storyProgress} / ${curMission.targetGoal} • Ödül: +${curMission.rewardGold} Altın, +${curMission.rewardMoonCrystals} Ay Kristali",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Button(
                                            onClick = { vm.claimStoryMissionReward() },
                                            enabled = canClaim,
                                            colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                                            modifier = Modifier.minimumInteractiveComponentSize().testTag("claim_story_mission_btn")
                                        ) {
                                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Ödülü Al")
                                        }
                                    }
                                }
                            }
                        }

                        items(missions, key = { it.id }) { m ->
                            val isDone = m.index < state.storyMissionIndex
                            val isActive = m.index == state.storyMissionIndex
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = when {
                                    isDone -> LeafEmerald.copy(alpha = 0.12f)
                                    isActive -> HoneyAmber.copy(alpha = 0.14f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = if (isDone) LeafEmerald else if (isActive) HoneyAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${m.chapterTitle} — ${m.title}", fontWeight = FontWeight.Bold)
                                        Text(m.objectiveHint, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text(
                                        text = if (isDone) "Tamam" else "+${m.rewardGold}G",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDone) LeafEmerald else SunlitTerracotta
                                    )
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
                        items(EmpireAndAdventureCatalog.vipCelebrities, key = { it.id }) { vip ->
                            val reqSpeciesName = if (vip.requestedKind == CreatureKind.BIRD) {
                                SpeciesCatalog.birdById(vip.requestedSpeciesId).name
                            } else {
                                SpeciesCatalog.fishById(vip.requestedSpeciesId).name
                            }
                            val hasMatch = state.creatures.any { it.kind == vip.requestedKind && it.speciesId == vip.requestedSpeciesId }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (hasMatch) vip.accentColor.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.2.dp, if (hasMatch) vip.accentColor else Color.Transparent, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Icon(Icons.Rounded.Verified, contentDescription = null, tint = vip.accentColor, modifier = Modifier.size(18.dp))
                                            Text("${vip.name} • ${vip.title}", fontWeight = FontWeight.Bold)
                                        }
                                        Text("\"${vip.quote}\"", style = MaterialTheme.typography.bodySmall)
                                        Text(
                                            text = "İstenen Tür: $reqSpeciesName • Ödeme: ${vip.tipMultiplier}x • +${vip.bonusRep} İtibar",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (hasMatch) LeafEmerald else LagoonTeal
                                        )
                                    }
                                    Spacer(Modifier.width(8.dp))
                                    Button(
                                        onClick = { vm.serveVipCelebrity(vip.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = if (hasMatch) LeafEmerald else LagoonTeal),
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("serve_vip_${vip.id}")
                                    ) {
                                        Text(if (hasMatch) "Teslim Et" else "Tür Gerek")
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
