package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.CosmicAndNationCatalog
import com.example.game.model.PresidentialDecree
import com.example.game.model.VehicleType
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import kotlin.math.roundToInt

@Composable
fun InterWorldAndBlackMarketSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var tab by remember { mutableIntStateOf(0) }
    val ownedVehicles = remember(state.player.ownedVehiclesCsv) {
        WorldViewModel.parseOwnedVehicles(state.player.ownedVehiclesCsv)
    }
    val hasUfo = state.player.activeVehicle == VehicleType.UFO_SAUCER || VehicleType.UFO_SAUCER in ownedVehicles
    val hasAircraft = state.player.activeVehicle.isAircraft || ownedVehicles.any { it.isAircraft }
    val warpActive = PresidentialDecree.WARP_FLEET in state.activeDecrees
    val zeroCustoms = PresidentialDecree.ZERO_CUSTOMS in state.activeDecrees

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
                    .background(Brush.horizontalGradient(listOf(Color(0xFF140D3A), Color(0xFF0E4D64))))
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
                            Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = Color(0xFF00F5D4), modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(
                                text = "Dünyalar Arası Ticaret & Portal",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Altın: ${state.player.gold} • Galaktik Sefer: ${state.player.worldTradeDealsDone} • Sv.${state.player.level}",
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
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChip(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    label = { Text("8 Boyut & Evren") },
                    leadingIcon = { Icon(Icons.Rounded.RocketLaunch, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("tab_interworld_routes")
                )
                FilterChip(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    label = { Text("Boyut Borsası") },
                    leadingIcon = { Icon(Icons.Rounded.ShowChart, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("tab_cosmic_stocks")
                )
                FilterChip(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    label = { Text("Karaborsa & Kasa") },
                    leadingIcon = { Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("tab_black_market")
                )
                OutlinedButton(
                    onClick = {
                        vm.setMapWaypoint(135f, 20f, "Galaktik Yıldız Limanı")
                        onDismiss()
                    },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("gps_cosmic_port_btn")
                ) {
                    Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Portala Git")
                }
            }

            when (tab) {
                0 -> {
                    val bonusSummary = buildString {
                        append(
                            when {
                                hasUfo -> "UFO Yıldız Gemisi Aktif (Çok Yüksek Kâr & %35 Hızlı)"
                                hasAircraft -> "Hava Aracı Bonusu (+%25 Kâr)"
                                else -> "Standart Portal Gemisi (UFO ile 2.8x'e kadar çık!)"
                            }
                        )
                        if (warpActive) append(" • Hipersürücü 2x Hız")
                        if (zeroCustoms) append(" • %0 Gümrük +%12")
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFF00F5D4).copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = bonusSummary,
                            style = MaterialTheme.typography.labelMedium,
                            color = LagoonTeal,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    if (state.interworldShipments.isNotEmpty()) {
                        Text("Aktif Boyut Sevkiyatları (${state.interworldShipments.size}/4)", fontWeight = FontWeight.Bold)
                        state.interworldShipments.forEach { sh ->
                            val frac = (sh.progress / sh.totalSec.coerceAtLeast(1f)).coerceIn(0f, 1f)
                            val rem = (sh.totalSec - sh.progress).coerceAtLeast(0f).roundToInt()
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(sh.worldName, fontWeight = FontWeight.Bold)
                                        Text("+${sh.payoutGold} Altın • ${rem}sn", color = LeafEmerald, fontWeight = FontWeight.Bold)
                                    }
                                    Text(sh.cargoLabel, style = MaterialTheme.typography.bodySmall)
                                    LinearProgressIndicator(
                                        progress = { frac },
                                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(4.dp)),
                                        color = Color(0xFF00F5D4)
                                    )
                                }
                            }
                        }
                    }

                    CosmicAndNationCatalog.cosmicWorlds.forEach { w ->
                        val unlocked = state.player.level >= w.minLevel || state.player.creativeMode
                        val mult = when {
                            hasUfo -> w.ufoBonusMultiplier
                            hasAircraft -> 1.25f
                            else -> 1.0f
                        } * if (zeroCustoms) 1.12f else 1.0f
                        val estPayout = (w.basePayoutGold * mult).roundToInt()
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = w.accentColor.copy(alpha = 0.11f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.2.dp, w.accentColor.copy(alpha = 0.50f), RoundedCornerShape(16.dp))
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
                                        Text(w.name, fontWeight = FontWeight.Bold)
                                        Text(w.dimensionLabel, style = MaterialTheme.typography.labelSmall, color = LagoonTeal, fontWeight = FontWeight.SemiBold)
                                    }
                                    Text(
                                        text = if (unlocked) "Sv.${w.minLevel}+" else "Kilitli (Sv.${w.minLevel})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (unlocked) LeafEmerald else AlertCrimson,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text("İhracat: ${w.exportResource}", style = MaterialTheme.typography.bodySmall)
                                Text("İthalat: ${w.importItemTitle} • ${w.description}", style = MaterialTheme.typography.bodySmall)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("Maliyet: ${w.launchCostGold} Altın • Süre: ${w.transitSec.roundToInt()}sn", style = MaterialTheme.typography.labelSmall)
                                        Text("Tahmini Getiri: +$estPayout Altın", color = LeafEmerald, fontWeight = FontWeight.Bold)
                                    }
                                    Button(
                                        onClick = { vm.launchInterworldShipment(w.id) },
                                        enabled = unlocked,
                                        colors = ButtonDefaults.buttonColors(containerColor = w.accentColor.copy(alpha = 0.88f)),
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("launch_world_${w.id}")
                                    ) {
                                        Text("Portal Gönder", color = Color(0xFF0A1929), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    Text(
                        text = "Galaktik Şirket Hisse Borsası (Her gün yeni dalgalanma)",
                        style = MaterialTheme.typography.bodySmall
                    )
                    state.cosmicStocks.forEach { st ->
                        val diff = st.price - st.prevPrice
                        val diffColor = if (diff >= 0) LeafEmerald else AlertCrimson
                        val diffSign = if (diff >= 0) "+$diff" else "$diff"
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("${st.symbol} • ${st.name}", fontWeight = FontWeight.Bold)
                                        Text("Sektör: ${st.worldTag} • Elindeki: ${st.ownedShares} Lot", style = MaterialTheme.typography.labelSmall)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("${st.price} Altın", fontWeight = FontWeight.Bold, color = HoneyAmber)
                                        Text(diffSign, style = MaterialTheme.typography.labelSmall, color = diffColor, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { vm.buyCosmicStock(st.symbol, 1) },
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("buy_cosmic_${st.symbol}_1")
                                    ) { Text("1 Lot Al") }
                                    Button(
                                        onClick = { vm.buyCosmicStock(st.symbol, 5) },
                                        colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("buy_cosmic_${st.symbol}_5")
                                    ) { Text("5 Lot Al") }
                                    OutlinedButton(
                                        onClick = { vm.sellCosmicStockAll(st.symbol) },
                                        enabled = st.ownedShares > 0,
                                        modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("sell_cosmic_${st.symbol}")
                                    ) { Text("Sat (${st.ownedShares})") }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = HoneyAmber.copy(alpha = 0.14f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Storefront, contentDescription = null, tint = HoneyAmber)
                            Text(
                                text = "Gizli Yıldız Kasası & Karaborsa: Galaktik mutasyonlar, dokunulmazlık kartları ve VIP düğün davetiyeleri!",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    CosmicAndNationCatalog.blackMarketDeals.forEach { deal ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = deal.accentColor.copy(alpha = 0.12f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.2.dp, deal.accentColor.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(deal.title, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    Text(deal.tag, color = deal.accentColor, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                                }
                                Text(deal.description, style = MaterialTheme.typography.bodySmall)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Fiyat: ${deal.costGold} Altın", fontWeight = FontWeight.Bold, color = HoneyAmber)
                                    Button(
                                        onClick = { vm.buyBlackMarketDeal(deal.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = deal.accentColor),
                                        modifier = Modifier.minimumInteractiveComponentSize().testTag("black_market_${deal.id}")
                                    ) {
                                        Text("Satın Al", color = Color(0xFF0E1320), fontWeight = FontWeight.Bold)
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
