package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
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
import com.example.game.model.FeedCatalog
import com.example.game.model.FeedCategory
import com.example.game.model.FeedDef
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import kotlin.math.roundToInt

@Composable
fun FeedMarketSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    var searchQuery by remember { mutableStateOf("") }
    var targetFilter by remember { mutableStateOf("ALL") } // ALL, BIRD, FISH, OWNED
    var selectedCategory by remember { mutableStateOf<FeedCategory?>(null) }

    val activeBird = remember(state.activeBirdFeedId) { FeedCatalog.resolveForBird(state.activeBirdFeedId) }
    val activeFish = remember(state.activeFishFeedId) { FeedCatalog.resolveForFish(state.activeFishFeedId) }

    val filteredFeeds = remember(searchQuery, targetFilter, selectedCategory, state.feedStocks) {
        val q = searchQuery.trim().lowercase()
        FeedCatalog.allFeeds.filter { feed ->
            val matchesTarget = when (targetFilter) {
                "BIRD" -> feed.targetKind == CreatureKind.BIRD || feed.targetKind == null
                "FISH" -> feed.targetKind == CreatureKind.FISH || feed.targetKind == null
                "OWNED" -> feed.isFreeBasic || (state.feedStocks[feed.id] ?: 0) > 0 || state.player.creativeMode
                else -> true
            }
            val matchesCat = selectedCategory == null || feed.category == selectedCategory
            val matchesQuery = q.isBlank() ||
                feed.name.lowercase().contains(q) ||
                feed.flavorNote.lowercase().contains(q) ||
                feed.category.title.lowercase().contains(q)
            matchesTarget && matchesCat && matchesQuery
        }
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 10.dp,
        shadowElevation = 14.dp,
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Vivid Gradient Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFF1E293B), Color(0xFF0F766E), Color(0xFF7C3AED))
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.Restaurant, contentDescription = null, tint = HoneyAmber)
                            Text(
                                "200 Çeşit Yem & Gurme Merkezi",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Text(
                            "Keşfedilen: ${state.discoveredFeedIds.size} / ${FeedCatalog.allFeeds.size} Çeşit • Altın: ${if (state.player.creativeMode) "∞" else state.player.gold}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.35f))
                            .testTag("close_feed_market_btn")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Kapat", tint = Color.White)
                    }
                }
            }

            // Active Bird & Fish Feed Summary Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ActiveFeedSummaryPill(
                    title = "Aktif Kuş Yemi",
                    feed = activeBird,
                    stock = state.feedStocks[activeBird.id] ?: 0,
                    creativeMode = state.player.creativeMode,
                    modifier = Modifier.weight(1f)
                )
                ActiveFeedSummaryPill(
                    title = "Aktif Balık Yemi",
                    feed = activeFish,
                    stock = state.feedStocks[activeFish.id] ?: 0,
                    creativeMode = state.player.creativeMode,
                    modifier = Modifier.weight(1f)
                )
            }

            // Search + Free Basic Refill + Category Discovery Box
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    placeholder = { Text("200 yem içinde ara (örn: Artemia, Darı, İso, Kuantum)...") },
                    modifier = Modifier.weight(1f).testTag("feed_search_input")
                )
                OutlinedButton(
                    onClick = { vm.refillBasicFeedsFree() },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("refill_basic_feed_btn")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Temel Yem (Ücretsiz)")
                }
                val boxCat = selectedCategory ?: FeedCategory.BIRD_MILLET_FRUIT
                Button(
                    onClick = { vm.buyFeedCategoryBox(boxCat) },
                    colors = ButtonDefaults.buttonColors(containerColor = boxCat.accentColor),
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("buy_feed_box_btn")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("8'li Keşif Sandığı (%20 İnd.)")
                }
            }

            // Filter Pills: Target & 6 Categories
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = targetFilter == "ALL",
                    onClick = { targetFilter = "ALL" },
                    label = { Text("Tümü (${FeedCatalog.allFeeds.size})") }
                )
                FilterChip(
                    selected = targetFilter == "BIRD",
                    onClick = { targetFilter = "BIRD" },
                    label = { Text("Kuş Yemleri (${FeedCatalog.feedsFor(CreatureKind.BIRD).size})") }
                )
                FilterChip(
                    selected = targetFilter == "FISH",
                    onClick = { targetFilter = "FISH" },
                    label = { Text("Balık Yemleri (${FeedCatalog.feedsFor(CreatureKind.FISH).size})") }
                )
                FilterChip(
                    selected = targetFilter == "OWNED",
                    onClick = { targetFilter = "OWNED" },
                    label = { Text("Stokta Var") }
                )
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text("Tüm Kategoriler") }
                )
                FeedCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        leadingIcon = {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(cat.accentColor))
                        },
                        label = { Text(cat.shortLabel) }
                    )
                }
            }

            // 200-Feed Scrollable List
            if (filteredFeeds.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = LagoonTeal, modifier = Modifier.size(32.dp))
                        Text("Aramanıza uygun yem bulunamadı.", style = MaterialTheme.typography.titleMedium)
                        Text("Filtreleri sıfırlayarak tüm 200 yem çeşidini görebilirsiniz.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredFeeds, key = { it.id }) { feed ->
                        val stock = state.feedStocks[feed.id] ?: 0
                        val isSelected = feed.id == state.activeBirdFeedId || feed.id == state.activeFishFeedId
                        val isDiscovered = feed.id in state.discoveredFeedIds
                        FeedCatalogRowCard(
                            feed = feed,
                            stock = stock,
                            isSelected = isSelected,
                            isDiscovered = isDiscovered,
                            creativeMode = state.player.creativeMode,
                            onSelect = { vm.selectActiveFeed(feed.id) },
                            onBuy = { vm.buyFeedPack(feed.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveFeedSummaryPill(
    title: String,
    feed: FeedDef,
    stock: Int,
    creativeMode: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = feed.badgeColor.copy(alpha = 0.14f),
        modifier = modifier.border(1.dp, feed.badgeColor.copy(alpha = 0.45f), RoundedCornerShape(14.dp))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(feed.badgeColor))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(feed.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Text(
                if (feed.isFreeBasic || creativeMode) "∞" else "${stock}x",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = feed.badgeColor
            )
        }
    }
}

@Composable
private fun FeedCatalogRowCard(
    feed: FeedDef,
    stock: Int,
    isSelected: Boolean,
    isDiscovered: Boolean,
    creativeMode: Boolean,
    onSelect: () -> Unit,
    onBuy: () -> Unit
) {
    val stars = "★".repeat(feed.rarityTier.coerceIn(1, 4))
    val targetText = when (feed.targetKind) {
        CreatureKind.BIRD -> "Kuş"
        CreatureKind.FISH -> "Balık"
        null -> "Evrensel (Kuş+Balık)"
    }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isSelected) feed.badgeColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = if (isSelected) 4.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isSelected) Modifier.border(1.5.dp, feed.badgeColor, RoundedCornerShape(16.dp)) else Modifier
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(feed.badgeColor.copy(alpha = 0.22f))
                    .border(1.dp, feed.badgeColor.copy(alpha = 0.65f), RoundedCornerShape(11.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stars,
                    style = MaterialTheme.typography.labelSmall,
                    color = feed.badgeColor,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(feed.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = feed.badgeColor.copy(alpha = 0.18f)
                    ) {
                        Text(
                            targetText,
                            style = MaterialTheme.typography.labelSmall,
                            color = feed.badgeColor,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                    if (isDiscovered) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Keşfedildi",
                            tint = LeafEmerald,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    feed.flavorNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                val ammoniaNote = if (feed.ammoniaDelta < 0f) {
                    " • NH₃ ${String.format("%.2f", feed.ammoniaDelta)}"
                } else if (feed.ammoniaDelta > 0f) {
                    " • NH₃ +${String.format("%.2f", feed.ammoniaDelta)}"
                } else ""
                Text(
                    "+${feed.hungerGain.roundToInt()} Açlık • +${feed.bondGain.roundToInt()} Bağ • +${feed.healthGain.roundToInt()} Sağlık • +${feed.funGain.roundToInt()} Neşe$ammoniaNote",
                    style = MaterialTheme.typography.labelSmall,
                    color = LagoonTeal,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val canEquip = feed.isFreeBasic || creativeMode || stock > 0
                if (canEquip) {
                    if (isSelected) {
                        Button(
                            onClick = onSelect,
                            colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("Seçili (${if (feed.isFreeBasic || creativeMode) "∞" else "${stock}x"})")
                        }
                    } else {
                        OutlinedButton(
                            onClick = onSelect,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Text("Kullan (${if (feed.isFreeBasic || creativeMode) "∞" else "${stock}x"})")
                        }
                    }
                }
                if (!feed.isFreeBasic) {
                    Button(
                        onClick = onBuy,
                        colors = ButtonDefaults.buttonColors(containerColor = feed.badgeColor),
                        modifier = Modifier.minimumInteractiveComponentSize().testTag("buy_feed_${feed.id}")
                    ) {
                        Icon(Icons.Rounded.ShoppingBag, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("+${feed.packSize} • ${if (creativeMode) 0 else feed.priceGold}")
                    }
                }
            }
        }
    }
}
