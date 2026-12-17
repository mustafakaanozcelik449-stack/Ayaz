package com.example.game.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsBoat
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalPolice
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Navigation
import androidx.compose.material.icons.rounded.PedalBike
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Warning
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
import androidx.compose.runtime.mutableStateMapOf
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
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.engine.ActivePanel
import com.example.game.engine.WorldUiState
import com.example.game.engine.WorldViewModel
import com.example.game.model.CityAndChainCatalog
import com.example.game.model.PoliceAndBankCatalog
import com.example.game.model.PoliceRankTier
import com.example.game.model.VehicleCategory
import com.example.game.model.VehicleType
import com.example.ui.theme.AlertCrimson
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import com.example.ui.theme.SunlitTerracotta
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun CourierCodeSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val courier = state.activeCourier
    val expectedCode = courier?.expectedCode
        ?: state.unboxedCrates.firstOrNull { it.needsCourierCode }?.deliveryCode
        ?: ""
    var codeInput by remember(expectedCode) { mutableStateOf("") }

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
                    .background(Brush.horizontalGradient(listOf(Color(0xFF9C4221), Color(0xFFD97706))))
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
                            Icon(Icons.Rounded.LocalShipping, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(
                                text = courier?.courierName ?: "Kargo Kuryesi",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Siparişin kapıda! Kutuları teslim etmek için kargo kodunu soruyor.",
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

            if (expectedCode.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = LagoonTeal.copy(alpha = 0.14f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LagoonTeal.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Sms, contentDescription = null, tint = LagoonTeal)
                            Column {
                                Text("Kurye SMS Kargonuz Geldi", fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Teslimat Doğrulama Kodu: $expectedCode",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LagoonTeal,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        OutlinedButton(
                            onClick = { codeInput = expectedCode },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("courier_autofill_btn")
                        ) {
                            Icon(Icons.Rounded.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Kodu Gir")
                        }
                    }
                }

                OutlinedTextField(
                    value = codeInput,
                    onValueChange = { raw ->
                        codeInput = raw.filter { it.isDigit() }.take(4)
                    },
                    label = { Text("4 Haneli Kargo Kodu") },
                    placeholder = { Text(expectedCode) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("courier_code_input")
                )

                // Tactile quick numeric pad for one-handed mobile play
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (0..9).forEach { digit ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable {
                                    if (codeInput.length < 4) codeInput += digit.toString()
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("$digit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = AlertCrimson.copy(alpha = 0.14f),
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { if (codeInput.isNotEmpty()) codeInput = codeInput.dropLast(1) }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                            Text("Sil", color = AlertCrimson, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Button(
                    onClick = { vm.verifyCourierCode(codeInput) },
                    enabled = codeInput.length == 4,
                    colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("courier_verify_btn")
                ) {
                    Text("Kodu Doğrula ve Kutuları Teslim Al")
                }
            } else {
                Text("Şu anda kargo kodu bekleyen bir teslimat yok. Dükkandaki kutulara dokunup açabilirsin!")
            }

            if (state.unboxedCrates.isNotEmpty()) {
                Text("Bekleyen Kargo Kutuları (${state.unboxedCrates.size}):", fontWeight = FontWeight.Bold)
                state.unboxedCrates.forEach { crate ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.Inventory2, contentDescription = null, tint = SunlitTerracotta)
                                Column {
                                    Text(crate.label, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = if (crate.needsCourierCode) "Kurye kodu bekleniyor" else "Dükkanda kutuya dokunup aç!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (crate.needsCourierCode) SunlitTerracotta else LeafEmerald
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
fun VehicleAndCargoSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var tabIndex by remember { mutableIntStateOf(0) }
    var vehicleFilter by remember(state.preferredVehicleFilter) { mutableIntStateOf(state.preferredVehicleFilter) } // 0=Tümü, 1..5=categories, 6=Sahip Olduklarım
    var searchQuery by remember { mutableStateOf("") }
    val totalPurchasableVehicles = remember { VehicleType.entries.count { it != VehicleType.NONE } }
    val watercraftCount = remember { VehicleType.entries.count { it != VehicleType.NONE && (it.category == VehicleCategory.WATERCRAFT || it.isWatercraft) } }
    val aircraftCount = remember { VehicleType.entries.count { it != VehicleType.NONE && it.category == VehicleCategory.AIRCRAFT } }
    val ownedVehicles = remember(state.player.ownedVehiclesCsv) {
        WorldViewModel.parseOwnedVehicles(state.player.ownedVehiclesCsv)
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
                    .background(Brush.horizontalGradient(listOf(Color(0xFF1F2D3A), Color(0xFFD96B27))))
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
                            Icon(Icons.Rounded.DirectionsCar, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(
                                text = "Şehir Araç, Tekne & Hava Filosu ($totalPurchasableVehicles Araç)",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "İstediğin yerde araba sür, iskeleden tekne/yat açıl veya uçakla denizleri aş!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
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

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = tabIndex == 0,
                    onClick = { tabIndex = 0 },
                    label = { Text("Araçlar & Havacılık (${ownedVehicles.size}/$totalPurchasableVehicles)") },
                    leadingIcon = { Icon(Icons.Rounded.TwoWheeler, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
                FilterChip(
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1 },
                    label = { Text("Uzak Kargo Görevleri (${state.player.cityDeliveriesDone})") },
                    leadingIcon = { Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp)) }
                )
            }

            if (tabIndex == 0) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Araç ara (ör: Helikopter, Jet, TIR, Süper, Scooter...)") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(vehicleFilter == 0, { vehicleFilter = 0; vm.setVehicleFilter(0) }, { Text("Tümü ($totalPurchasableVehicles)") })
                    FilterChip(vehicleFilter == 1, { vehicleFilter = 1; vm.setVehicleFilter(1) }, { Text(VehicleCategory.TWO_WHEEL.title) })
                    FilterChip(vehicleFilter == 2, { vehicleFilter = 2; vm.setVehicleFilter(2) }, { Text(VehicleCategory.CAR_SPORT.title) })
                    FilterChip(vehicleFilter == 3, { vehicleFilter = 3; vm.setVehicleFilter(3) }, { Text(VehicleCategory.CARGO_TRUCK.title) })
                    FilterChip(vehicleFilter == 4, { vehicleFilter = 4; vm.setVehicleFilter(4) }, { Text("Tekne & Yatlar ($watercraftCount)") }, leadingIcon = { Icon(Icons.Rounded.DirectionsBoat, contentDescription = null, modifier = Modifier.size(16.dp)) })
                    FilterChip(vehicleFilter == 5, { vehicleFilter = 5; vm.setVehicleFilter(5) }, { Text("Hava Araçları ($aircraftCount)") }, leadingIcon = { Icon(Icons.Rounded.Flight, contentDescription = null, modifier = Modifier.size(16.dp)) })
                    FilterChip(vehicleFilter == 6, { vehicleFilter = 6; vm.setVehicleFilter(6) }, { Text("Sahip Olduklarım (${ownedVehicles.size})") })
                }
                val filteredVehicles = remember(vehicleFilter, searchQuery, ownedVehicles) {
                    val q = searchQuery.trim().lowercase()
                    VehicleType.entries.filter { vType ->
                        if (vType == VehicleType.NONE) return@filter false
                        val matchesCat = when (vehicleFilter) {
                            1 -> vType.category == VehicleCategory.TWO_WHEEL
                            2 -> vType.category == VehicleCategory.CAR_SPORT
                            3 -> vType.category == VehicleCategory.CARGO_TRUCK
                            4 -> vType.category == VehicleCategory.WATERCRAFT || vType.isWatercraft
                            5 -> vType.category == VehicleCategory.AIRCRAFT
                            6 -> vType in ownedVehicles
                            else -> true
                        }
                        if (!matchesCat) return@filter false
                        q.isEmpty() || vType.title.lowercase().contains(q) || vType.description.lowercase().contains(q)
                    }
                }
                if (filteredVehicles.isEmpty()) {
                    Text("Filtreye uygun araç bulunamadı.", style = MaterialTheme.typography.bodyMedium)
                }
                filteredVehicles.forEach { vType ->
                    val owned = vType in ownedVehicles
                    val active = state.player.activeVehicle == vType
                    val parked = state.player.parkedVehicleType == vType
                    val bonusPct = ((vType.cargoBonus - 1f) * 100f).roundToInt()
                    val levelOk = state.player.level >= vType.minLevel || state.player.creativeMode
                    val goldOk = state.player.gold >= vType.price || state.player.creativeMode
                    val vIcon = when {
                        vType.isAircraft -> Icons.Rounded.Flight
                        vType.isWatercraft -> Icons.Rounded.DirectionsBoat
                        vType.styleTag == "BIKE" -> Icons.Rounded.PedalBike
                        vType.category == VehicleCategory.TWO_WHEEL || vType.styleTag == "ATV" -> Icons.Rounded.TwoWheeler
                        vType.category == VehicleCategory.CARGO_TRUCK -> Icons.Rounded.LocalShipping
                        else -> Icons.Rounded.DirectionsCar
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (active || parked) LagoonTeal.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                1.dp,
                                if (active) LeafEmerald else if (owned) LagoonTeal.copy(alpha = 0.5f) else Color.Transparent,
                                RoundedCornerShape(16.dp)
                            )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = vIcon,
                                    contentDescription = vType.title,
                                    tint = if (vType.isAircraft) LagoonTeal else if (owned) LeafEmerald else SunlitTerracotta,
                                    modifier = Modifier.size(30.dp)
                                )
                                Column {
                                    Text("${vType.title} (Sv.${vType.minLevel}+)", fontWeight = FontWeight.Bold)
                                    Text(vType.description, style = MaterialTheme.typography.bodySmall)
                                    val airInfo = if (vType.isAircraft) " • Uçuş: ${vType.flightAltitude.roundToInt()}m" else ""
                                    Text(
                                        text = "Hız: ${vType.speedMps.roundToInt()} m/s • Kargo: +%$bonusPct$airInfo",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (vType.isAircraft) LagoonTeal else LeafEmerald,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            if (!owned) {
                                Button(
                                    enabled = levelOk && goldOk,
                                    onClick = { vm.buyVehicle(vType) },
                                    colors = ButtonDefaults.buttonColors(containerColor = if (vType.isAircraft) LagoonTeal else SunlitTerracotta),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("buy_vehicle_${vType.name.lowercase()}")
                                ) {
                                    Text("${vType.price} Altın")
                                }
                            } else {
                                Button(
                                    onClick = {
                                        if (active) vm.selectOrMountVehicle(VehicleType.NONE)
                                        else vm.selectOrMountVehicle(vType)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (active) AlertCrimson else LeafEmerald
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("mount_vehicle_${vType.name.lowercase()}")
                                ) {
                                    Text(
                                        when {
                                            active -> "İn"
                                            vType.isAircraft -> "Uçur"
                                            vType.isWatercraft -> "Yelken Aç"
                                            else -> "Kullan"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                val curContract = state.activeCargoContract
                if (curContract != null) {
                    val dist = hypot(curContract.targetX - state.playerX, curContract.targetZ - state.playerZ).roundToInt()
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = HoneyAmber.copy(alpha = 0.16f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, HoneyAmber, RoundedCornerShape(16.dp))
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Aktif Sipariş ${curContract.orderNumber}: ${curContract.title}", fontWeight = FontWeight.Bold)
                            Text("Alıcı: ${curContract.recipientName} • Teslimat Kodu: ${curContract.deliveryCode}")
                            Text("Konum: ${curContract.targetZoneLabel} • Kalan Mesafe: ${dist}m", color = SunlitTerracotta, fontWeight = FontWeight.SemiBold)
                            if (dist <= 9) {
                                Button(
                                    onClick = { vm.openDeliveryVerify() },
                                    colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize()
                                ) {
                                    Text("Alıcı Kodunu Doğrula & Teslim Et")
                                }
                            }
                        }
                    }
                }

                val vehicleForBonus = state.player.activeVehicle.takeIf { it != VehicleType.NONE }
                    ?: state.player.parkedVehicleType
                state.availableCargoContracts.forEach { contract ->
                    val payout = WorldViewModel.computeCargoContractPayout(contract.baseRewardGold, vehicleForBonus)
                    val isThisActive = curContract?.id == contract.id
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("${contract.orderNumber} • ${contract.title}", fontWeight = FontWeight.Bold)
                                Text(
                                    text = "${contract.recipientName} • ${contract.targetZoneLabel} (${contract.distanceMeters}m)",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = "Teslimat Kodu: ${contract.deliveryCode} • Dolandırıcılara dikkat!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SunlitTerracotta,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Ödül: $payout Altın (${vehicleForBonus.title} ile) • +${contract.xpReward} XP",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = LeafEmerald,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Button(
                                enabled = !isThisActive,
                                onClick = { vm.acceptCityCargo(contract.id) },
                                colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("accept_cargo_${contract.id}")
                            ) {
                                Text(if (isThisActive) "Aktif" else "Yük Al")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PoliceStationComplaintSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }

    var policeTab by remember { mutableIntStateOf(0) }
    val coatOptions = remember { listOf("Siyah Mont", "Kırmızı Ceket", "Lacivert Parka", "Yeşil Kapüşonlu") }
    val accOptions = remember { listOf("Siyah Göz Maskesi", "Bere Şapka", "Güneş Gözlüğü", "Sırt Çantası") }
    val dirOptions = remember { listOf("Sahil İskelesi Yönü", "Batı Karakol Bulvarı", "Doğu Oto Galeri Yönü") }
    val plateOptions = remember { listOf("34-KRS", "06-VLT", "35-MRN") }
    val routeOptions = remember { listOf("Doğu Limanı", "Kuzey Bulvarı", "Batı Garajı") }

    val selectedCoat = remember { mutableStateMapOf<String, String>() }
    val selectedAcc = remember { mutableStateMapOf<String, String>() }
    val selectedDir = remember { mutableStateMapOf<String, String>() }
    val cctvCoat = remember { mutableStateMapOf<String, String>() }
    val cctvPlate = remember { mutableStateMapOf<String, String>() }
    val cctvRoute = remember { mutableStateMapOf<String, String>() }

    val rank = remember(state.extraSim.policePoints) {
        PoliceRankTier.forPoints(state.extraSim.policePoints)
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
                    .background(Brush.horizontalGradient(listOf(Color(0xFF0E254D), Color(0xFF1F538D))))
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
                            Icon(Icons.Rounded.LocalPolice, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(
                                text = "Polis Karakolu • ${rank.title}",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Puan: ${state.extraSim.policePoints} • Devriye Prim +%${rank.bonusPct} • CCTV Çözülen: ${state.extraSim.cctvSolvedCount}",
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
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = policeTab == 0,
                    onClick = { policeTab = 0 },
                    label = { Text("Eşkal & Şikayet (${state.escapedThiefCases.size})") },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("police_tab_reports")
                )
                FilterChip(
                    selected = policeTab == 1,
                    onClick = { policeTab = 1 },
                    label = { Text("Devriye (${state.extraSim.patrolsCompleted})") },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("police_tab_patrol")
                )
                FilterChip(
                    selected = policeTab == 2,
                    onClick = { policeTab = 2 },
                    label = { Text("CCTV İncele (${state.extraSim.cctvSolvedCount})") },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("police_tab_cctv")
                )
                FilterChip(
                    selected = policeTab == 3,
                    onClick = { policeTab = 3 },
                    label = { Text("Kamu & Yediemin") },
                    modifier = Modifier.minimumInteractiveComponentSize().testTag("police_tab_service")
                )
            }

            when (policeTab) {
                0 -> {
                    if (state.escapedThiefCases.isEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("Kayıtlı Kaçan Hırsız Dosyası Yok", fontWeight = FontWeight.Bold)
                                Text(
                                    text = "Bir hırsızı elinden kaçırırsan hemen buraya gelip mont rengini, aksesuarını ve kaçış yönünü bildir. Doğru bilgi polisin aramasını hızlandırır!",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    } else {
                        state.escapedThiefCases.reversed().forEach { c ->
                            val refund = WorldViewModel.computePoliceRecoveryGold(c.stolenGold)
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = when {
                                    c.capturedByPolice && !c.claimedReward -> LeafEmerald.copy(alpha = 0.14f)
                                    c.claimedReward -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        if (c.capturedByPolice && !c.claimedReward) LeafEmerald else Color.Transparent,
                                        RoundedCornerShape(16.dp)
                                    )
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("Şüpheli: ${c.thiefName}", fontWeight = FontWeight.Bold)
                                            val lossText = buildString {
                                                if (c.stolenGold > 0) append("Çalınan: ${c.stolenGold} Altın (Polis payı %50: $refund Altın)")
                                                if (c.stolenCreatureName.isNotBlank()) {
                                                    if (isNotEmpty()) append(" • ")
                                                    append("Hayvan: ${c.stolenCreatureName}")
                                                }
                                            }
                                            Text(lossText, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }

                                    when {
                                        !c.reportedToPolice -> {
                                            val coatGuess = selectedCoat[c.id] ?: coatOptions.first()
                                            val accGuess = selectedAcc[c.id] ?: accOptions.first()
                                            val dirGuess = selectedDir[c.id] ?: dirOptions.first()

                                            Text("1. Hırsızın Mont / Ceket Rengi:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                coatOptions.forEach { opt ->
                                                    FilterChip(
                                                        selected = coatGuess == opt,
                                                        onClick = { selectedCoat[c.id] = opt },
                                                        label = { Text(opt) }
                                                    )
                                                }
                                            }

                                            Text("2. Dikkat Çeken Aksesuar:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                accOptions.forEach { opt ->
                                                    FilterChip(
                                                        selected = accGuess == opt,
                                                        onClick = { selectedAcc[c.id] = opt },
                                                        label = { Text(opt) }
                                                    )
                                                }
                                            }

                                            Text("3. Kaçtığı Yön:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                dirOptions.forEach { opt ->
                                                    FilterChip(
                                                        selected = dirGuess == opt,
                                                        onClick = { selectedDir[c.id] = opt },
                                                        label = { Text(opt) }
                                                    )
                                                }
                                            }

                                            Button(
                                                onClick = { vm.submitThiefComplaint(c.id, coatGuess, accGuess, dirGuess) },
                                                colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("submit_complaint_${c.id}")
                                            ) {
                                                Text("Şikayetçi Ol & Polis Aramasını Başlat")
                                            }
                                        }

                                        !c.capturedByPolice -> {
                                            val pct = (c.searchProgress * 100f).roundToInt().coerceIn(0, 99)
                                            Text(
                                                text = "Polis Devriyesi Arıyor (${c.clueAccuracy}/3 eşkal doğru) — %$pct",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = LagoonTeal,
                                                fontWeight = FontWeight.Bold
                                            )
                                            LinearProgressIndicator(
                                                progress = { c.searchProgress.coerceIn(0f, 1f) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(8.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                            )
                                        }

                                        !c.claimedReward -> {
                                            Text(
                                                text = "Hırsız Yakalandı! Çalınan paranın yarısı ($refund Altın)${if (c.stolenCreatureName.isNotBlank()) " ve '${c.stolenCreatureName}'" else ""} karakolda hazır.",
                                                color = LeafEmerald,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Button(
                                                onClick = { vm.claimPoliceRecovery(c.id) },
                                                colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("claim_recovery_${c.id}")
                                            ) {
                                                Text("%50 Geri Ödemeyi Teslim Al (+$refund Altın)")
                                            }
                                        }

                                        else -> {
                                            Text(
                                                text = "Dosya Kapandı • $refund Altın (%50 pay) teslim alındı.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    val activeId = state.activePatrolMissionId
                    if (activeId != null) {
                        val activeDef = PoliceAndBankCatalog.patrolMissions.firstOrNull { it.id == activeId }
                        val remSec = state.patrolTimerSec.roundToInt().coerceAtLeast(0)
                        val frac = if (activeDef != null && activeDef.durationSec > 0) {
                            1f - (state.patrolTimerSec / activeDef.durationSec.toFloat()).coerceIn(0f, 1f)
                        } else 0.5f
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = LagoonTeal.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, LagoonTeal, RoundedCornerShape(16.dp))
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Aktif Devriye: ${activeDef?.title ?: activeId}", fontWeight = FontWeight.Bold, color = LagoonTeal)
                                Text("Kalan Süre: ${remSec}sn • Bölge: ${activeDef?.district ?: "Şehir"}")
                                LinearProgressIndicator(progress = { frac }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)))
                            }
                        }
                    }

                    Text("Fahri Devriye Görevleri (Rütbene göre +%${rank.bonusPct} ek prim):", fontWeight = FontWeight.Bold)
                    PoliceAndBankCatalog.patrolMissions.forEach { m ->
                        val payout = (m.rewardGold * (1f + rank.bonusPct / 100f)).roundToInt()
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(m.title, fontWeight = FontWeight.Bold)
                                    Text("${m.district} • ${m.durationSec}sn", style = MaterialTheme.typography.bodySmall)
                                    Text(m.description, style = MaterialTheme.typography.bodySmall)
                                    Text("Ödül: +$payout Altın • +${m.policePoints} Puan", color = LeafEmerald, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                                }
                                Button(
                                    enabled = activeId == null,
                                    onClick = { vm.startPatrolMission(m.id) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                    modifier = Modifier.minimumInteractiveComponentSize().testTag("start_patrol_${m.id}")
                                ) {
                                    Text(if (activeId == m.id) "Devriyede" else "Başla")
                                }
                            }
                        }
                    }
                }

                2 -> {
                    Text("Güvenlik Kamerası (CCTV) Kanıt Masası — İpucunu okuyup mont, plaka ve kaçış yönünü eşleştir!", style = MaterialTheme.typography.bodySmall)
                    PoliceAndBankCatalog.cctvTemplates.forEach { cctv ->
                        val cGuess = cctvCoat[cctv.id] ?: coatOptions.first()
                        val pGuess = cctvPlate[cctv.id] ?: plateOptions.first()
                        val rGuess = cctvRoute[cctv.id] ?: routeOptions.first()
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("${cctv.cameraZone} (${cctv.timestampLabel})", fontWeight = FontWeight.Bold)
                                    Text("+${cctv.stolenValueGold} Altın", color = HoneyAmber, fontWeight = FontWeight.Bold)
                                }
                                Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFF102027), modifier = Modifier.fillMaxWidth()) {
                                    Text(
                                        text = cctv.hintText,
                                        color = Color(0xFF80DEEA),
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    coatOptions.take(3).forEach { opt ->
                                        FilterChip(selected = cGuess == opt, onClick = { cctvCoat[cctv.id] = opt }, label = { Text(opt) })
                                    }
                                }
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    plateOptions.forEach { opt ->
                                        FilterChip(selected = pGuess == opt, onClick = { cctvPlate[cctv.id] = opt }, label = { Text(opt) })
                                    }
                                }
                                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    routeOptions.forEach { opt ->
                                        FilterChip(selected = rGuess == opt, onClick = { cctvRoute[cctv.id] = opt }, label = { Text(opt) })
                                    }
                                }
                                Button(
                                    onClick = { vm.submitCctvEvidence(cctv.id, cGuess, pGuess, rGuess) },
                                    colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("submit_cctv_${cctv.id}")
                                ) {
                                    Text("Kanıtları Savcılığa Sun")
                                }
                            }
                        }
                    }
                }

                else -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (state.player.wantedLevel > 0 || state.player.policeFineDue > 0) AlertCrimson.copy(alpha = 0.12f) else LeafEmerald.copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Kamu Hizmeti & Sicil Affı", fontWeight = FontWeight.Bold)
                            Text("Mevcut Aranma: ${state.player.wantedLevel}⭐ • Trafik / Polis Cezası: ${state.player.policeFineDue} Altın")
                            Button(
                                onClick = { vm.doCommunityService() },
                                colors = ButtonDefaults.buttonColors(containerColor = LagoonTeal),
                                modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("community_service_btn")
                            ) {
                                Text("Kamu Hizmeti Yap (-1⭐ & -90 Altın Ceza Affı)")
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Yediemin Otoparkı", fontWeight = FontWeight.Bold)
                            val imp = state.extraSim.impoundedVehicle
                            if (imp.isBlank()) {
                                Text("Yediemine çekilmiş aracın yok.", style = MaterialTheme.typography.bodySmall)
                            } else {
                                val fee = if (state.extraSim.hasInsurancePolicy) 40 else 140
                                Text("Bağlanan Araç: $imp • Çıkış Ücreti: $fee Altın ${if (state.extraSim.hasInsurancePolicy) "(Sigorta İndirimli)" else ""}")
                                Button(
                                    onClick = { vm.recoverImpoundedVehicle() },
                                    colors = ButtonDefaults.buttonColors(containerColor = HoneyAmber),
                                    modifier = Modifier.fillMaxWidth().minimumInteractiveComponentSize().testTag("recover_impound_btn")
                                ) {
                                    Text("Aracı Yedieminden Teslim Al ($fee Altın)")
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
fun WorldMapSheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    var mapTab by remember { mutableIntStateOf(0) } // 0 = Dünya & Deniz Rotası, 1 = Şehir İçi Harita
    val activeCity = CityAndChainCatalog.cityById(state.player.currentCityId)
    val globalX = activeCity.seaWorldX + state.playerX
    val globalZ = activeCity.seaWorldZ + state.playerZ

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
                    .background(Brush.horizontalGradient(listOf(Color(0xFF0A2E47), Color(0xFF0E6E78))))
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
                            Icon(Icons.Rounded.Map, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(
                                text = "Deniz & Şehir Navigasyon Haritası",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Bulunduğun Şehir: ${activeCity.name} • Haritadan rota işaretle, tekne veya uçakla denizden geç!",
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = mapTab == 0,
                        onClick = { mapTab = 0 },
                        label = { Text("Dünya & Açık Deniz") },
                        leadingIcon = { Icon(Icons.Rounded.DirectionsBoat, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                    FilterChip(
                        selected = mapTab == 1,
                        onClick = { mapTab = 1 },
                        label = { Text("Şehir İçi Planı") },
                        leadingIcon = { Icon(Icons.Rounded.Place, contentDescription = null, modifier = Modifier.size(18.dp)) }
                    )
                }
                if (state.mapWaypointLabel != null) {
                    OutlinedButton(onClick = { vm.setMapWaypoint(null, null, null) }) {
                        Text("Rotayı Temizle (${state.mapWaypointLabel})")
                    }
                }
            }

            if (mapTab == 0) {
                // Interactive Sea & Archipelagos Canvas (tap city or sea coordinate to mark waypoint)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF072236),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .border(1.5.dp, Color(0xFF00E5FF).copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(activeCity.id) {
                                    detectTapGestures { tap ->
                                        val w = size.width.toFloat().coerceAtLeast(1f)
                                        val h = size.height.toFloat().coerceAtLeast(1f)
                                        val gx = ((tap.x / w) - 0.5f) * 2100f
                                        val gz = ((tap.y / h) - 0.44f) * 1180f + 280f
                                        val nearest = CityAndChainCatalog.playableCities.minByOrNull { c ->
                                            hypot(c.seaWorldX - gx, c.seaWorldZ - gz)
                                        }
                                        if (nearest != null && hypot(nearest.seaWorldX - gx, nearest.seaWorldZ - gz) < 160f) {
                                            vm.setMapWaypoint(
                                                nearest.seaWorldX - activeCity.seaWorldX,
                                                nearest.seaWorldZ - activeCity.seaWorldZ,
                                                nearest.name
                                            )
                                        } else {
                                            vm.setMapWaypoint(
                                                gx - activeCity.seaWorldX,
                                                gz - activeCity.seaWorldZ,
                                                "Açık Deniz Noktası"
                                            )
                                        }
                                    }
                                }
                        ) {
                            val w = size.width
                            val h = size.height
                            fun toPt(gx: Float, gz: Float): Offset = Offset(
                                (gx / 2100f + 0.5f) * w,
                                ((gz - 280f) / 1180f + 0.44f) * h
                            )

                            // Subtle maritime grid lines
                            for (i in 1..4) {
                                drawLine(Color(0x18FFFFFF), Offset(w * i / 5f, 0f), Offset(w * i / 5f, h), strokeWidth = 1f)
                                drawLine(Color(0x18FFFFFF), Offset(0f, h * i / 5f), Offset(w, h * i / 5f), strokeWidth = 1f)
                            }

                            val pPt = toPt(globalX, globalZ)
                            val wpX = state.mapWaypointX
                            val wpZ = state.mapWaypointZ
                            if (wpX != null && wpZ != null) {
                                val wPt = toPt(activeCity.seaWorldX + wpX, activeCity.seaWorldZ + wpZ)
                                drawLine(
                                    color = Color(0xFF00E5FF),
                                    start = pPt,
                                    end = wPt,
                                    strokeWidth = 3.5f,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                                )
                                drawCircle(color = Color(0xFF00E5FF), radius = 10f, center = wPt)
                            }

                            val governedIds = state.governedCountries.map { it.cityId }.toSet()
                            for (city in CityAndChainCatalog.playableCities) {
                                val cPt = toPt(city.seaWorldX, city.seaWorldZ)
                                val isHere = city.id == activeCity.id
                                val isGoverned = city.id in governedIds
                                if (isGoverned) {
                                    drawCircle(
                                        color = Color(0xFFFFD54F),
                                        radius = 22f,
                                        center = cPt
                                    )
                                }
                                drawCircle(
                                    color = if (isHere) Color(0xFF2E7D32) else Color(0xFF1F5D4A),
                                    radius = 17f,
                                    center = cPt
                                )
                                drawCircle(
                                    color = if (isHere) HoneyAmber else if (isGoverned) Color(0xFFFFF59D) else Color(0xFF00E5FF),
                                    radius = if (isHere) 9f else 7f,
                                    center = cPt
                                )
                            }

                            // Player heading marker
                            val rad = Math.toRadians(state.yawDeg.toDouble())
                            val hx = sin(rad).toFloat()
                            val hy = -cos(rad).toFloat()
                            drawLine(Color(0xFFFFD54F), pPt, Offset(pPt.x + hx * 20f, pPt.y + hy * 20f), strokeWidth = 4f)
                            drawCircle(Color.White, radius = 8f, center = pPt)
                        }
                        Text(
                            text = "Haritaya dokun veya aşağıdaki şehirlerden rota işaretle",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(8.dp)
                        )
                    }
                }

                CityAndChainCatalog.playableCities.forEach { city ->
                    val isHere = city.id == activeCity.id
                    val isGoverned = state.governedCountries.any { it.cityId == city.id }
                    val relX = city.seaWorldX - activeCity.seaWorldX
                    val relZ = city.seaWorldZ - activeCity.seaWorldZ
                    val distM = hypot(relX - state.playerX, relZ - state.playerZ).roundToInt()
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isHere) LagoonTeal.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.2.dp, if (isHere) LagoonTeal else if (isGoverned) HoneyAmber else Color.Transparent, RoundedCornerShape(16.dp))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = if (isGoverned) "${city.name} • ${city.countryLabel} (YÖNETİM SENDE)" else "${city.name} • ${city.countryLabel}",
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (isHere) "Şu an buradasın • Piyasa +%${city.marketBonusPct}"
                                    else "Deniz Mesafesi: ${distM}m • İklim: ${city.climateLabel} • +%${city.marketBonusPct}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isHere) LeafEmerald else LagoonTeal,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(city.description, style = MaterialTheme.typography.bodySmall)
                            }
                            Spacer(Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    vm.setMapWaypoint(
                                        if (isHere) 6.5f else relX,
                                        if (isHere) 24.5f else relZ,
                                        if (isHere) "${city.name} İskelesi" else city.name
                                    )
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = if (isHere) LeafEmerald else LagoonTeal),
                                modifier = Modifier.minimumInteractiveComponentSize().testTag("route_city_${city.id}")
                            ) {
                                Icon(Icons.Rounded.Navigation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (isHere) "İskeleye" else "Rotaya Ekle")
                            }
                        }
                    }
                }
            } else {
                // Local Metropolis Map (Mega city layout + landmarks)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF0A2C46),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .border(1.5.dp, HoneyAmber.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                ) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { tap ->
                                    val w = size.width.toFloat().coerceAtLeast(1f)
                                    val h = size.height.toFloat().coerceAtLeast(1f)
                                    val wx = -295f + (tap.x / w) * 640f
                                    val wz = -280f + (tap.y / h) * 365f
                                    vm.setMapWaypoint(wx, wz, "Harita Pini (${wx.roundToInt()}, ${wz.roundToInt()})")
                                }
                            }
                    ) {
                        val w = size.width
                        val h = size.height
                        fun toCity(wx: Float, wz: Float): Offset = Offset(
                            ((wx + 295f) / 640f) * w,
                            ((wz + 280f) / 365f) * h
                        )
                        val landTL = toCity(-295f, -280f)
                        val landBR = toCity(345f, 13.8f)
                        drawRect(Color(0xFF285038), topLeft = landTL, size = Size(landBR.x - landTL.x, landBR.y - landTL.y))

                        // Avenues
                        for (az in listOf(7.8f, -34f, -82f, -132f, -192f, -252f)) {
                            drawLine(Color(0xFF607D8B), toCity(-268f, az), toCity(318f, az), strokeWidth = 4f)
                        }
                        for (ax in listOf(-178f, -90f, -34f, 52f, 113f, 189f, 260f)) {
                            drawLine(Color(0xFF607D8B), toCity(ax, -255f), toCity(ax, 10f), strokeWidth = 3f)
                        }
                        // Pier & Marina
                        val pStart = toCity(6.5f, 13.8f)
                        val pEnd = toCity(6.5f, 28f)
                        drawLine(Color(0xFFA0744F), pStart, pEnd, strokeWidth = 6f)

                        // Landmarks
                        drawCircle(LeafEmerald, radius = 7f, center = toCity(4f, -3f))          // Shop
                        drawCircle(Color(0xFF00E5FF), radius = 7f, center = toCity(12.6f, 24.5f)) // Boat Dock
                        drawCircle(HoneyAmber, radius = 7f, center = toCity(62.5f, -3.5f))      // Dealership
                        drawCircle(Color(0xFF90CAF9), radius = 7f, center = toCity(-112f, -57f))// Airport
                        drawCircle(Color(0xFF42A5F5), radius = 7f, center = toCity(-42f, -3.5f))// Police
                        drawCircle(Color(0xFFFFB300), radius = 7f, center = toCity(49.5f, 12.2f))// Port
                        drawCircle(Color(0xFFFFD54F), radius = 8f, center = toCity(82f, -162f)) // Capitol / White House
                        drawCircle(Color(0xFFFF4081), radius = 8f, center = toCity(-61.5f, -223f)) // Wedding Raid Garden
                        drawCircle(Color(0xFF00F5D4), radius = 8f, center = toCity(135f, 25f))  // Galactic Spaceport
                        drawCircle(Color(0xFFB39DDB), radius = 8f, center = toCity(195f, 85f))  // Moon Base
                        drawCircle(Color(0xFFFFCA28), radius = 8f, center = toCity(85f, 195f))  // Treasure Island
                        drawCircle(Color(0xFF26C6DA), radius = 8f, center = toCity(-125f, 28f)) // Aqua Zoo
                        drawCircle(Color(0xFF66BB6A), radius = 8f, center = toCity(-72f, 28f))  // Luxury Villa

                        // Active city's Chain Branch shops (Amber = For Sale, Emerald = Owned)
                        val ownedIds = state.chainBranches.map { it.id }.toSet()
                        val cityBranches = CityAndChainCatalog.chainBranches.filter { it.cityId == state.player.currentCityId }
                        cityBranches.forEach { def ->
                            val bPt = toCity(def.worldX, def.worldZ)
                            val isOwned = def.id in ownedIds
                            drawCircle(Color.White, radius = 8.5f, center = bPt)
                            drawCircle(
                                color = if (isOwned) Color(0xFF26D07C) else Color(0xFFFFB300),
                                radius = 6.2f,
                                center = bPt
                            )
                        }

                        val pPt = toCity(state.playerX, state.playerZ)
                        state.activeCargoContract?.let { cargo ->
                            val cPt = toCity(cargo.targetX, cargo.targetZ)
                            drawLine(Color(0xFF26D07C), pPt, cPt, strokeWidth = 2.5f)
                            drawCircle(Color(0xFF26D07C), radius = 8f, center = cPt)
                        }
                        val wpX = state.mapWaypointX
                        val wpZ = state.mapWaypointZ
                        if (wpX != null && wpZ != null) {
                            val wPt = toCity(wpX, wpZ)
                            drawLine(Color(0xFF00E5FF), pPt, wPt, strokeWidth = 2.5f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f))
                            drawCircle(Color(0xFF00E5FF), radius = 8f, center = wPt)
                        }
                        drawCircle(Color.White, radius = 7.5f, center = pPt)
                    }
                }

                val cityBranches = CityAndChainCatalog.chainBranches.filter { it.cityId == state.player.currentCityId }
                val branchLandmarks = cityBranches.map { def ->
                    val isOwned = state.chainBranches.any { it.id == def.id }
                    val label = if (isOwned) "Şubem: ${def.name}" else "Satılık Şube: ${def.name}"
                    Triple(label, def.worldX to def.worldZ, if (isOwned) LeafEmerald else HoneyAmber)
                }
                val landmarks = branchLandmarks + listOf(
                    Triple("Ay & Mars Biyo-Üssü", 195.0f to 85.0f, Color(0xFFB39DDB)),
                    Triple("Korsan Hazine Adası", 85.0f to 195.0f, Color(0xFFFFCA28)),
                    Triple("Aqua Zoo & Köpekbalığı Tüneli", -125.0f to 28.0f, Color(0xFF26C6DA)),
                    Triple("VIP Sahil Malikanesi (Villa)", -72.0f to 28.0f, Color(0xFF66BB6A)),
                    Triple("Beyaz Saray / Başkent Sarayı", 82.0f to -142.0f, HoneyAmber),
                    Triple("İso Kır Düğünü Baskın Alanı", -61.5f to -206.0f, Color(0xFFFF4081)),
                    Triple("Galaktik Yıldız Portalı", 135.0f to 20.0f, Color(0xFF00F5D4)),
                    Triple("İskele & Tekne Rıhtımı", 12.6f to 24.5f, Color(0xFF00E5FF)),
                    Triple("Ana Dükkan", 4.0f to -3.0f, LeafEmerald),
                    Triple("Oto & Hava Galerisi", 62.5f to -3.5f, HoneyAmber),
                    Triple("Uluslararası Havalimanı", -112.0f to -57.0f, Color(0xFF90CAF9)),
                    Triple("Ticaret Limanı", 49.5f to 12.2f, SunlitTerracotta),
                    Triple("Polis Karakolu", -42.0f to -3.5f, Color(0xFF42A5F5))
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    landmarks.forEach { (title, coords, tint) ->
                        FilterChip(
                            selected = state.mapWaypointLabel == title,
                            onClick = { vm.setMapWaypoint(coords.first, coords.second, title) },
                            label = { Text(title) },
                            leadingIcon = { Icon(Icons.Rounded.Flag, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp)) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeliveryVerifySheet(
    state: WorldUiState,
    vm: WorldViewModel,
    onDismiss: () -> Unit
) {
    BackHandler { onDismiss() }
    val contract = state.activeCargoContract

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
                                .background(Color.White.copy(alpha = 0.20f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.VerifiedUser, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(26.dp))
                        }
                        Column {
                            Text(
                                text = "Sipariş Teslimat Doğrulaması",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Kodu karşılaştır! Yanlış kişiye verirsen dolandırıcı paketi çalabilir.",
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

            if (contract == null) {
                Text("Aktif teslim edilecek kargo siparişi bulunamadı.")
                return@Column
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = HoneyAmber.copy(alpha = 0.16f),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.5.dp, HoneyAmber, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${contract.orderNumber} • ${contract.title}", fontWeight = FontWeight.Bold)
                    Text("Gerçek Alıcı: ${contract.recipientName} • Ödül: +${contract.baseRewardGold} Altın")
                    Text(
                        text = "Sipariş Doğrulama Kodu: ${contract.deliveryCode}",
                        style = MaterialTheme.typography.titleMedium,
                        color = LagoonTeal,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            val showScammer = contract.hasScammer && !contract.scammerExposed
            val recipients = buildList {
                if (contract.realPersonIsFirst) {
                    add(Triple(true, contract.recipientName, contract.realCustomerPitch))
                    if (showScammer) add(Triple(false, contract.scammerName, contract.scammerPitch))
                } else {
                    if (showScammer) add(Triple(false, contract.scammerName, contract.scammerPitch))
                    add(Triple(true, contract.recipientName, contract.realCustomerPitch))
                }
            }

            Text("Teslimat Noktasında Bekleyen Kişiler:", fontWeight = FontWeight.Bold)

            recipients.forEach { (isReal, personName, pitch) ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                if (isReal) Icons.Rounded.Person else Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = if (isReal) LagoonTeal else SunlitTerracotta,
                                modifier = Modifier.size(26.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(personName, fontWeight = FontWeight.Bold)
                                Text(pitch, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { vm.verifyCargoDelivery(choseRealCustomer = isReal) },
                                colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag(if (isReal) "deliver_to_real_btn" else "deliver_to_scammer_btn")
                            ) {
                                Text("Paketi Teslim Et")
                            }
                            if (showScammer) {
                                OutlinedButton(
                                    onClick = {
                                        if (!isReal) {
                                            vm.reportScammerAtDropoff()
                                        } else {
                                            vm.showToast("Dikkat! Bu kişinin kodu eşleşiyor, gerçek müşteri olabilir!")
                                        }
                                    },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag(if (!isReal) "expose_scammer_btn" else "check_real_customer_btn")
                                ) {
                                    Text("Dolandırıcı! Kov", color = AlertCrimson)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
