package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.game.engine.WorldExpansionEngine
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.CityAndChainCatalog
import com.example.game.model.CombatArsenalCatalog
import com.example.game.model.CreatureKind
import com.example.game.model.DynamicWeatherType
import com.example.game.model.GraphicsPreset
import com.example.game.model.HabitatType
import com.example.game.model.HudControlLayoutSettings
import com.example.game.model.MegaContentCatalog
import com.example.game.model.SpeciesCatalog
import com.example.game.model.TargetFpsOption
import com.example.game.model.VehicleType
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlin.math.roundToInt

@Composable
fun ContestTrophyAndCatalogSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var tabIndex by remember { mutableIntStateOf(0) }
    var selectedKind by remember { mutableStateOf(CreatureKind.BIRD) }
    val eligiblePets = remember(state.creatures, selectedKind) {
        state.creatures.filter { it.kind == selectedKind }
    }
    var selectedPetId by remember(selectedKind, eligiblePets) {
        mutableStateOf(eligiblePets.firstOrNull()?.id)
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .testTag("contest_trophy_sheet")
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(28.dp))
                    Column {
                        Text("Yarışmalar, Kupa Müzesi & Ansiklopedi", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            "${state.earnedTrophies.size}/${MegaContentCatalog.contestDivisions.size} Kupa • ${state.collectedRelics.size}/${MegaContentCatalog.worldRelics.size} Eser • ${MegaContentCatalog.totalCreativeCatalogEntries()} İçerik",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize().testTag("close_contest_sheet_btn")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat")
                }
            }

            Spacer(Modifier.height(8.dp))
            TabRow(selectedTabIndex = tabIndex) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("${MegaContentCatalog.contestDivisions.size} Yarışma") }, icon = { Icon(Icons.Rounded.EmojiEvents, null) })
                Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Müze & Eserler") }, icon = { Icon(Icons.Rounded.Explore, null) })
                Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text("Ansiklopedi") }, icon = { Icon(Icons.Rounded.MenuBook, null) })
            }
            Spacer(Modifier.height(10.dp))

            val filteredContests = remember(selectedKind) {
                MegaContentCatalog.contestDivisions.filter { it.kind == selectedKind }
            }
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (tabIndex) {
                    0 -> {
                        state.lastContestResult?.let { res ->
                            item(key = "last_contest_res") {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (res.placement == 1) LeafEmerald.copy(alpha = 0.16f) else MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.fillMaxWidth().border(1.dp, if (res.placement == 1) LeafEmerald else LagoonTeal, RoundedCornerShape(16.dp))
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text("Son Jüri Sonucu: ${res.divisionTitle}", fontWeight = FontWeight.Bold)
                                        Text("${res.creatureName} • ${res.placement}. Sıra (${res.score} Puan) • +${res.rewardGold} Altın", color = LagoonTeal, fontWeight = FontWeight.SemiBold)
                                        Text(res.breakdown, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }

                        item(key = "contest_kind_filter") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FilterChip(selected = selectedKind == CreatureKind.BIRD, onClick = { selectedKind = CreatureKind.BIRD }, label = { Text("Kuş Kategorileri") })
                                    FilterChip(selected = selectedKind == CreatureKind.FISH, onClick = { selectedKind = CreatureKind.FISH }, label = { Text("Akvaryum & Koi") })
                                }

                                if (eligiblePets.isEmpty()) {
                                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            "Bu kategori için dükkanında henüz canlı yok. Toptancıdan kuş veya balık alıp yarıştırabilirsin!",
                                            modifier = Modifier.padding(14.dp),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                } else {
                                    Text("Yarışacak Canlını Seç:", style = MaterialTheme.typography.labelLarge)
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(eligiblePets, key = { it.id }) { pet ->
                                            FilterChip(
                                                selected = pet.id == selectedPetId,
                                                onClick = { selectedPetId = pet.id },
                                                label = { Text("${pet.name} (Bağ %${pet.bond.roundToInt()})") }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        items(filteredContests, key = { it.id }) { div ->
                            val won = div.trophyId in state.earnedTrophies
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().border(1.dp, if (won) HoneyAmber else Color.Transparent, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text("${div.title} ${if (won) "🏆" else ""}", fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${div.focusStat} • Min Sv.${div.minLevel} • Ödül: ${div.firstPrizeGold} Altın", style = MaterialTheme.typography.bodySmall, color = LagoonTeal)
                                        Text(div.description, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                    }
                                    Button(
                                        enabled = selectedPetId != null,
                                        onClick = { selectedPetId?.let { vm.enterContest(div.id, it) } },
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("enter_${div.id}")
                                    ) {
                                        Text(if (div.entryFee == 0 || state.player.creativeMode) "Katıl" else "${div.entryFee}A")
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        item(key = "museum_header") {
                            val activeCity = CityAndChainCatalog.cityById(state.player.currentCityId)
                            val cityRelics = remember(activeCity.id) { MegaContentCatalog.worldRelics.filter { it.cityId == activeCity.id } }
                            val cityFound = remember(cityRelics, state.collectedRelics) { cityRelics.count { it.id in state.collectedRelics } }
                            val nextUnfound = remember(cityRelics, state.collectedRelics) { cityRelics.firstOrNull { it.id !in state.collectedRelics } }

                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("${activeCity.name} 3D Dünya Eserleri: $cityFound / ${cityRelics.size}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        LinearProgressIndicator(
                                            progress = { (state.collectedRelics.size / MegaContentCatalog.worldRelics.size.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                                        )
                                        Text("Toplam Dünya Müzesi: ${state.collectedRelics.size} / ${MegaContentCatalog.worldRelics.size} Eser • ${state.earnedTrophies.size} / ${MegaContentCatalog.contestDivisions.size} Sergi Kupası", style = MaterialTheme.typography.bodySmall)
                                        if (nextUnfound != null) {
                                            Button(
                                                onClick = {
                                                    vm.setMapWaypoint(nextUnfound.worldX, nextUnfound.worldZ, nextUnfound.title)
                                                    onDismiss()
                                                },
                                                modifier = Modifier.minimumInteractiveComponentSize().testTag("track_next_relic_btn")
                                            ) {
                                                Icon(Icons.Rounded.Place, null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.size(6.dp))
                                                Text("En Yakın Eseri İşaretle (${nextUnfound.districtHint})")
                                            }
                                        }
                                    }
                                }

                                Text("Şehirlere Göre Eser İlerlemesi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                CityAndChainCatalog.playableCities.forEach { city ->
                                    val list = MegaContentCatalog.worldRelics.filter { it.cityId == city.id }
                                    val found = list.count { it.id in state.collectedRelics }
                                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${city.name} (${city.countryLabel})", fontWeight = FontWeight.SemiBold)
                                        Text("$found / ${list.size}", color = if (found == list.size) LeafEmerald else HoneyAmber, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Text("Kazanılan Sergi Kupaları (${state.earnedTrophies.size}/${MegaContentCatalog.contestDivisions.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }

                        items(MegaContentCatalog.contestDivisions, key = { "trophy_${it.id}" }) { div ->
                            val unlocked = div.trophyId in state.earnedTrophies
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (unlocked) HoneyAmber.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(modifier = Modifier.padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(div.trophyTitle, fontWeight = if (unlocked) FontWeight.Bold else FontWeight.Normal)
                                    Text(if (unlocked) "Kazanıldı" else "Kilitli", color = if (unlocked) LeafEmerald else Color.Gray, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }

                    2 -> {
                        item(key = "encyclopedia_summary") {
                            val totalPossibleCombos = MegaContentCatalog.birdComboCount() + MegaContentCatalog.fishComboCount()
                            val totalAllContent = MegaContentCatalog.totalCreativeCatalogEntries() + CombatArsenalCatalog.totalEntries()
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text("Büyük Keşif Ansiklopedisi", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text("Toplam Yaratıcı & Savaş İçeriği: $totalAllContent Öğe", color = LagoonTeal, fontWeight = FontWeight.Bold)
                                        Text("Keşfedilen Genetik Soy: ${state.discoveredCombos.size} / $totalPossibleCombos", style = MaterialTheme.typography.bodyMedium)
                                        LinearProgressIndicator(
                                            progress = { (state.discoveredCombos.size.toFloat() / totalPossibleCombos.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                                        )
                                    }
                                }
                                val breakdown = listOf(
                                    "Savaş Silahları, Zırhlar, Araçlar & Mekanikler" to "${CombatArsenalCatalog.totalEntries()}",
                                    "Kuş Türü x Genetik Mutasyon Kombinasyonu" to "${MegaContentCatalog.birdComboCount()}",
                                    "Balık Türü x Varyant Kombinasyonu" to "${MegaContentCatalog.fishComboCount()}",
                                    "3D Dünya Koleksiyon Eseri (6 Şehir)" to "${MegaContentCatalog.worldRelics.size}",
                                    "Yarışma Kategorisi & Kupa" to "${MegaContentCatalog.contestDivisions.size}",
                                    "Papağan Eğitilebilir Cümle" to "${MegaContentCatalog.parrotMasterPhrases.size}",
                                    "Kara, Deniz & Hava Aracı" to "${VehicleType.entries.count { it != VehicleType.NONE }}",
                                    "Kafes, Voliyer, Akvaryum & Gölet" to "${HabitatType.entries.size}",
                                    "Dekor, Ağaç, Bitki & Şube" to "${SpeciesCatalog.sandboxItems.size + SpeciesCatalog.aquaticPlants.size + CityAndChainCatalog.chainBranches.size}",
                                    "Şehir, Boss & Rakip İmparator" to "${CityAndChainCatalog.playableCities.size + MegaContentCatalog.rivalTycoons.size + CombatArsenalCatalog.bosses.size}"
                                )
                                breakdown.forEach { (label, count) ->
                                    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(label, style = MaterialTheme.typography.bodyMedium)
                                            Text(count, fontWeight = FontWeight.Bold, color = HoneyAmber)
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

@Composable
fun AuctionRivalsAndLeagueSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var tabIndex by remember { mutableIntStateOf(0) }
    val leaderboard = remember(
        state.player.gold,
        state.player.bankSavings,
        state.player.loanDebt,
        state.habitats.size,
        state.creatures.size,
        state.chainBranches.size,
        state.earnedTrophies.size,
        state.collectedRelics.size,
        state.shopRating
    ) {
        WorldExpansionEngine.buildLeagueLeaderboard(
            player = state.player,
            habitats = state.habitats,
            creatures = state.creatures,
            branches = state.chainBranches,
            trophiesCount = state.earnedTrophies.size,
            relicsCount = state.collectedRelics.size,
            shopRating = state.shopRating
        )
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .testTag("auction_rivals_sheet")
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Gavel, contentDescription = null, tint = SunlitTerracotta, modifier = Modifier.size(28.dp))
                    Column {
                        Text("Dünya Müzayedesi, Rakipler & Lig", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Nadir türlere teklif ver, ${MegaContentCatalog.rivalTycoons.size} şehir üstadını ziyaret et & liderliğe çık", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize().testTag("close_auction_sheet_btn")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat")
                }
            }

            Spacer(Modifier.height(8.dp))
            TabRow(selectedTabIndex = tabIndex) {
                Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("Açık Artırma") }, icon = { Icon(Icons.Rounded.Gavel, null) })
                Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("${MegaContentCatalog.rivalTycoons.size} Şehir Üstadı") }, icon = { Icon(Icons.Rounded.Storefront, null) })
                Tab(selected = tabIndex == 2, onClick = { tabIndex = 2 }, text = { Text("Şampiyonlar Ligi") }, icon = { Icon(Icons.Rounded.Leaderboard, null) })
            }
            Spacer(Modifier.height(10.dp))

            Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                when (tabIndex) {
                    0 -> {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Aktif İlanlar (${state.auctionLots.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            OutlinedButton(onClick = { vm.refreshAuctionLots() }, modifier = Modifier.minimumInteractiveComponentSize().testTag("refresh_auction_btn")) {
                                Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.size(4.dp))
                                Text("İlanları Yenile")
                            }
                        }
                        if (state.auctionLots.isEmpty()) {
                            Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                Text("Bugünkü tüm müzayede ilanları kapandı. Yeni lotlar için 'İlanları Yenile'ye bas!", modifier = Modifier.padding(14.dp))
                            }
                        } else {
                            state.auctionLots.forEach { lot ->
                                Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("${lot.petName} • ${lot.rareTag}", fontWeight = FontWeight.Bold)
                                            Text("Bağ %${lot.bondLevel}", color = LeafEmerald, fontWeight = FontWeight.SemiBold)
                                        }
                                        Text("Satıcı: ${lot.sellerName} • Tür: ${lot.speciesId} (${lot.morphOrVariantId})", style = MaterialTheme.typography.bodySmall)
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { vm.bidAuctionLot(lot.id) },
                                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("bid_${lot.id}")
                                            ) {
                                                Text("Teklif (${lot.currentBid}A)")
                                            }
                                            Button(
                                                onClick = { vm.buyoutAuctionLot(lot.id) },
                                                modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("buyout_${lot.id}")
                                            ) {
                                                Text("Hemen Al (${lot.buyoutPrice}A)")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (state.creatures.size > 1) {
                            Text("Kendi Canlını Açık Artırmada Sat:", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                state.creatures.take(8).forEach { cr ->
                                    val payout = (cr.salePrice * 1.45f + cr.bond * 3.5f).roundToInt().coerceAtLeast(120)
                                    OutlinedButton(onClick = { vm.listCreatureOnAuction(cr.id) }, modifier = Modifier.minimumInteractiveComponentSize()) {
                                        Text("${cr.name} -> +${payout}A")
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        MegaContentCatalog.rivalTycoons.forEach { rival ->
                            val city = CityAndChainCatalog.cityById(rival.cityId)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().border(1.dp, rival.accentColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${rival.name} • ${city.name}", fontWeight = FontWeight.Bold, color = rival.accentColor)
                                        Text("★${rival.shopRating} • ${rival.netWorthGold}A", fontWeight = FontWeight.SemiBold)
                                    }
                                    Text("${rival.shopName} — ${rival.title}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                    Text("\"${rival.motto}\"", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = { vm.buyRivalSignaturePet(rival.id) },
                                            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("buy_rival_${rival.id}")
                                        ) {
                                            Text("Özel Soy Al (${rival.signaturePrice}A)")
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                val cur = CityAndChainCatalog.cityById(state.player.currentCityId)
                                                vm.setMapWaypoint(
                                                    city.seaWorldX - cur.seaWorldX,
                                                    city.seaWorldZ - cur.seaWorldZ,
                                                    city.name
                                                )
                                                onDismiss()
                                            },
                                            modifier = Modifier.minimumInteractiveComponentSize()
                                        ) {
                                            Text("Rota İşaretle")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        leaderboard.forEachIndexed { idx, entry ->
                            val rank = idx + 1
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (entry.isPlayer) LeafEmerald.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth().border(if (entry.isPlayer) 2.dp else 0.dp, if (entry.isPlayer) LeafEmerald else Color.Transparent, RoundedCornerShape(16.dp))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("#$rank ${entry.name} (${entry.cityName})", fontWeight = FontWeight.Bold)
                                        Text("${entry.shopName} • ${entry.title}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("${entry.netWorthGold} Altın", fontWeight = FontWeight.Bold, color = HoneyAmber)
                                        Text("★${String.format("%.1f", entry.rating)}", style = MaterialTheme.typography.labelSmall)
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

@Composable
fun PerfAndWeatherSettingsSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val perf = state.perfSettings

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .testTag("perf_settings_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Rounded.Tune, contentDescription = null, tint = LagoonTeal, modifier = Modifier.size(28.dp))
                    Column {
                        Text("Optimizasyon, Kontroller & Hava", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Tüm ayarlar yerel oyun verisine otomatik kaydedilir", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = onDismiss, modifier = Modifier.minimumInteractiveComponentSize().testTag("close_perf_settings_btn")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Kapat")
                }
            }

            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Speed, null, tint = HoneyAmber)
                        Text("Grafik & Performans Kalitesi", fontWeight = FontWeight.Bold)
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GraphicsPreset.entries.forEach { preset ->
                            FilterChip(
                                selected = perf.graphicsPreset == preset,
                                onClick = { vm.updatePerfSettings { it.copy(graphicsPreset = preset) } },
                                label = { Text(preset.title) },
                                modifier = Modifier.testTag("preset_${preset.id.lowercase()}")
                            )
                        }
                    }
                    Text(
                        "${perf.graphicsPreset.description} (${perf.graphicsPreset.maxRenderLongSidePx}p 3D çözünürlük)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("Hedef Kare Hızı (FPS Kilidi):", fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TargetFpsOption.entries.forEach { opt ->
                            FilterChip(
                                selected = perf.targetFps == opt.fps,
                                onClick = { vm.updatePerfSettings { it.copy(targetFps = opt.fps) } },
                                label = { Text(opt.label) },
                                modifier = Modifier.testTag("fps_${opt.fps}")
                            )
                        }
                    }
                    Text("Görüş Mesafesi: ${(perf.drawDistanceMul * 100).roundToInt()}%", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = perf.drawDistanceMul,
                        onValueChange = { v -> vm.updatePerfSettings { it.copy(drawDistanceMul = v) } },
                        valueRange = 0.6f..1.5f
                    )
                }
            }

            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Settings, null, tint = LagoonTeal)
                        Text("Araç & Direksiyon Kontrolleri", fontWeight = FontWeight.Bold)
                    }
                    Text("Direksiyon Hassasiyeti: ${String.format("%.2fx", perf.steerSensitivity)}", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = perf.steerSensitivity,
                        onValueChange = { v -> vm.updatePerfSettings { it.copy(steerSensitivity = v) } },
                        valueRange = 0.5f..2.0f
                    )
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Telefonu Eğerek Direksiyon (Tilt)", fontWeight = FontWeight.SemiBold)
                            Text("Araç sürerken cihazı sağa/sola eğerek yön ver", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = perf.tiltSteering,
                            onCheckedChange = { checked -> vm.updatePerfSettings { it.copy(tiltSteering = checked) } },
                            modifier = Modifier.testTag("tilt_steering_switch")
                        )
                    }
                }
            }

            val hud = state.hudLayout
            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.OpenWith, null, tint = Color(0xFF00E5FF))
                            Column {
                                Text("Joystick & HUD Düzeni", fontWeight = FontWeight.Bold)
                                Text("Buton konumlarını, boyutunu, şeffaflığını ve el düzenini özelleştir", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }

                    Button(
                        onClick = { vm.setHudEditMode(true) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00838F), contentColor = Color.White),
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("open_hud_editor_btn")
                    ) {
                        Icon(Icons.Rounded.OpenWith, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Ekran Üzerinde Sürükleyerek Düzenle", fontWeight = FontWeight.Bold)
                    }

                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = !hud.swapLeftRightHands && !hud.floatingJoystick && hud.joystickSizeDp in 98f..110f,
                            onClick = { vm.applyHudLayoutPreset(HudControlLayoutSettings(), "Varsayılan") },
                            label = { Text("Varsayılan") },
                            modifier = Modifier.testTag("settings_hud_preset_default")
                        )
                        FilterChip(
                            selected = hud.swapLeftRightHands,
                            onClick = { vm.applyHudLayoutPreset(HudControlLayoutSettings.leftHandedPreset(), "Solak Düzen") },
                            label = { Text("Solak Düzen") },
                            modifier = Modifier.testTag("settings_hud_preset_left")
                        )
                        FilterChip(
                            selected = hud.joystickSizeDp >= 125f,
                            onClick = { vm.applyHudLayoutPreset(HudControlLayoutSettings.bigEasyPreset(), "Büyük & Rahat") },
                            label = { Text("Büyük Butonlar") },
                            modifier = Modifier.testTag("settings_hud_preset_big")
                        )
                        FilterChip(
                            selected = hud.controlsOpacity <= 0.65f,
                            onClick = { vm.applyHudLayoutPreset(HudControlLayoutSettings.minimalPreset(), "Minimal") },
                            label = { Text("Minimal / Şeffaf") },
                            modifier = Modifier.testTag("settings_hud_preset_minimal")
                        )
                    }

                    Text("Joystick Boyutu: ${hud.joystickSizeDp.roundToInt()} dp", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = hud.joystickSizeDp,
                        onValueChange = { v -> vm.updateHudLayout { it.copy(joystickSizeDp = v) } },
                        valueRange = 76f..152f
                    )

                    Text("Buton Ölçeği: ${String.format("%.2fx", hud.buttonScale)}", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = hud.buttonScale,
                        onValueChange = { v -> vm.updateHudLayout { it.copy(buttonScale = v) } },
                        valueRange = 0.78f..1.38f
                    )

                    Text("Kontrol Şeffaflığı: %${(hud.controlsOpacity * 100f).roundToInt()}", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = hud.controlsOpacity,
                        onValueChange = { v -> vm.updateHudLayout { it.copy(controlsOpacity = v) } },
                        valueRange = 0.35f..1.0f
                    )

                    Text("Kamera Bakış Hassasiyeti: ${String.format("%.2fx", hud.lookSensitivity)}", fontWeight = FontWeight.SemiBold)
                    Slider(
                        value = hud.lookSensitivity,
                        onValueChange = { v -> vm.updateHudLayout { it.copy(lookSensitivity = v) } },
                        valueRange = 0.45f..2.25f
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Serbest Joystick (Dokunulan Yerde)", fontWeight = FontWeight.SemiBold)
                            Text("Sol bölgede parmağının dokunduğu noktada joystick açılır", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = hud.floatingJoystick,
                            onCheckedChange = { checked -> vm.updateHudLayout { it.copy(floatingJoystick = checked) } },
                            modifier = Modifier.testTag("floating_joystick_switch")
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Sol / Sağ El Yer Değiştir", fontWeight = FontWeight.SemiBold)
                            Text("Joystick ile etkileşim ve araç butonlarını ters çevir", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = hud.swapLeftRightHands,
                            onCheckedChange = { checked -> vm.updateHudLayout { it.copy(swapLeftRightHands = checked) } },
                            modifier = Modifier.testTag("swap_hands_switch")
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Mini Haritayı Göster", fontWeight = FontWeight.SemiBold)
                            Text("Sol üst mini radar kutusunu aç/gizle", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = hud.showMinimap,
                            onCheckedChange = { checked -> vm.updateHudLayout { it.copy(showMinimap = checked) } },
                            modifier = Modifier.testTag("show_minimap_switch")
                        )
                    }

                    OutlinedButton(
                        onClick = { vm.resetHudLayout() },
                        modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("reset_hud_layout_btn")
                    ) {
                        Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(17.dp))
                        Spacer(Modifier.size(6.dp))
                        Text("Joystick & HUD Konumlarını Sıfırla")
                    }
                }
            }

            Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceVariant, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.WbSunny, null, tint = HoneyAmber)
                            Column {
                                Text("Dinamik Hava & Fizik: ${state.dynamicWeather.title}", fontWeight = FontWeight.Bold)
                                Text(state.dynamicWeather.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(
                            checked = perf.weatherAutoCycle,
                            onCheckedChange = { vm.toggleWeatherAutoCycle() },
                            modifier = Modifier.testTag("weather_autocycle_switch")
                        )
                    }
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        DynamicWeatherType.entries.forEach { w ->
                            FilterChip(
                                selected = state.dynamicWeather == w,
                                onClick = { vm.setManualWeather(w) },
                                label = { Text(w.title) },
                                modifier = Modifier.testTag("weather_${w.id.lowercase()}")
                            )
                        }
                    }
                    Text(
                        "Yol Tutuşu: %${(state.dynamicWeather.roadGripMul * 100).roundToInt()} • Dalga: ${String.format("%.1fx", state.dynamicWeather.waveAmpMul)} • Rüzgar: ${String.format("%.1f", state.dynamicWeather.windStrength)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = LagoonTeal
                    )
                }
            }

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text("Ayarları Kaydet ve Oyuna Dön")
            }
        }
    }
}
