package com.example.game.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DragIndicator
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.OpenWith
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.engine.WorldViewModel
import com.example.game.model.HudControlLayoutSettings
import com.example.game.model.HudEditableTarget
import com.example.ui.theme.HoneyAmber
import com.example.ui.theme.LagoonTeal
import com.example.ui.theme.LeafEmerald
import kotlin.math.roundToInt

@Composable
fun HudLayoutEditorOverlay(
    layout: HudControlLayoutSettings,
    vm: WorldViewModel,
    modifier: Modifier = Modifier
) {
    var selectedTarget by remember { mutableStateOf(HudEditableTarget.JOYSTICK) }
    var panelCollapsed by remember { mutableStateOf(false) }
    val density = LocalDensity.current.density

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0x8807110F))
            .windowInsetsPadding(WindowInsets.displayCutout)
            .testTag("hud_layout_editor_overlay")
    ) {
        // Subtle blueprint snap grid
        Canvas(modifier = Modifier.fillMaxSize()) {
            val step = 48.dp.toPx()
            var x = step
            while (x < size.width) {
                drawLine(Color(0x18FFFFFF), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                x += step
            }
            var y = step
            while (y < size.height) {
                drawLine(Color(0x18FFFFFF), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                y += step
            }
        }

        // 1. Draggable Minimap Block
        if (layout.showMinimap) {
            val isSel = selectedTarget == HudEditableTarget.MINIMAP
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(top = 56.dp, start = 12.dp)
                    .offset(x = layout.minimapOffsetX.dp, y = layout.minimapOffsetY.dp)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { selectedTarget = HudEditableTarget.MINIMAP },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                vm.updateHudLayout { cur ->
                                    cur.copy(
                                        minimapOffsetX = cur.minimapOffsetX + dragAmount.x / density,
                                        minimapOffsetY = cur.minimapOffsetY + dragAmount.y / density
                                    )
                                }
                            }
                        )
                    }
                    .clickable { selectedTarget = HudEditableTarget.MINIMAP }
                    .testTag("hud_edit_drag_minimap")
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xCC112420),
                    modifier = Modifier
                        .size(width = 112.dp, height = 84.dp)
                        .graphicsLayer { alpha = layout.controlsOpacity.coerceAtLeast(0.55f) }
                        .border(2.dp, if (isSel) HoneyAmber else Color(0xFF00E5FF), RoundedCornerShape(14.dp))
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Map, contentDescription = "Mini Harita", tint = Color(0xFF00E5FF), modifier = Modifier.size(22.dp))
                        Text("Mini Harita", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("Sürükle", color = HoneyAmber, fontSize = 9.sp)
                    }
                }
            }
        }

        // 2. Draggable Joystick Block
        val joyAlign = if (layout.swapLeftRightHands) Alignment.BottomEnd else Alignment.BottomStart
        val joySel = selectedTarget == HudEditableTarget.JOYSTICK
        Box(
            modifier = Modifier
                .align(joyAlign)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .offset(x = layout.joystickOffsetX.dp, y = layout.joystickOffsetY.dp)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { selectedTarget = HudEditableTarget.JOYSTICK },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            vm.updateHudLayout { cur ->
                                cur.copy(
                                    joystickOffsetX = cur.joystickOffsetX + dragAmount.x / density,
                                    joystickOffsetY = cur.joystickOffsetY + dragAmount.y / density
                                )
                            }
                        }
                    )
                }
                .clickable { selectedTarget = HudEditableTarget.JOYSTICK }
                .testTag("hud_edit_drag_joystick")
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(layout.joystickSizeDp.dp)
                    .graphicsLayer { alpha = layout.controlsOpacity }
                    .clip(CircleShape)
                    .background(Color(0x77102420))
                    .border(2.5.dp, if (joySel) HoneyAmber else Color(0xFF00E5FF), CircleShape)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size((layout.joystickSizeDp * 0.38f).dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.88f))
                        .border(2.dp, LagoonTeal, CircleShape)
                ) {
                    Icon(Icons.Rounded.OpenWith, contentDescription = "Joystick Konumu", tint = Color(0xFF0F211E), modifier = Modifier.size(18.dp))
                }
            }
        }

        // 3. Draggable Utility Buttons Block (Koş / Jet / Sür)
        val utilAlign = if (layout.swapLeftRightHands) Alignment.BottomEnd else Alignment.BottomStart
        val utilStartPad = if (layout.swapLeftRightHands) 14.dp else 132.dp
        val utilEndPad = if (layout.swapLeftRightHands) 132.dp else 14.dp
        val utilSel = selectedTarget == HudEditableTarget.UTILITY
        Box(
            modifier = Modifier
                .align(utilAlign)
                .navigationBarsPadding()
                .padding(start = utilStartPad, end = utilEndPad, bottom = 14.dp)
                .offset(x = layout.utilityOffsetX.dp, y = layout.utilityOffsetY.dp)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { selectedTarget = HudEditableTarget.UTILITY },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            vm.updateHudLayout { cur ->
                                cur.copy(
                                    utilityOffsetX = cur.utilityOffsetX + dragAmount.x / density,
                                    utilityOffsetY = cur.utilityOffsetY + dragAmount.y / density
                                )
                            }
                        }
                    )
                }
                .clickable { selectedTarget = HudEditableTarget.UTILITY }
                .testTag("hud_edit_drag_utility")
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0x88102420),
                modifier = Modifier
                    .graphicsLayer {
                        alpha = layout.controlsOpacity
                        scaleX = layout.buttonScale
                        scaleY = layout.buttonScale
                    }
                    .border(2.dp, if (utilSel) HoneyAmber else Color(0xFF00E5FF), RoundedCornerShape(18.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.DragIndicator, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(16.dp))
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0xFF1E3632))) {
                        Icon(Icons.AutoMirrored.Rounded.DirectionsRun, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    }
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0xFF1E3632))) {
                        Icon(Icons.Rounded.RocketLaunch, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(18.dp))
                    }
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(0xFF1E3632))) {
                        Icon(Icons.Rounded.TwoWheeler, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // 4. Draggable Action & Tool Cluster
        val actAlign = if (layout.swapLeftRightHands) Alignment.BottomStart else Alignment.BottomEnd
        val actSel = selectedTarget == HudEditableTarget.ACTION
        Box(
            modifier = Modifier
                .align(actAlign)
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .offset(x = layout.actionOffsetX.dp, y = layout.actionOffsetY.dp)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { selectedTarget = HudEditableTarget.ACTION },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            vm.updateHudLayout { cur ->
                                cur.copy(
                                    actionOffsetX = cur.actionOffsetX + dragAmount.x / density,
                                    actionOffsetY = cur.actionOffsetY + dragAmount.y / density
                                )
                            }
                        }
                    )
                }
                .clickable { selectedTarget = HudEditableTarget.ACTION }
                .testTag("hud_edit_drag_action")
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = Color(0x88102420),
                modifier = Modifier
                    .graphicsLayer {
                        alpha = layout.controlsOpacity
                        scaleX = layout.buttonScale
                        scaleY = layout.buttonScale
                    }
                    .border(2.dp, if (actSel) HoneyAmber else Color(0xFF00E5FF), RoundedCornerShape(22.dp))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(14.dp), color = LagoonTeal.copy(alpha = 0.8f)) {
                        Text("Araçlar", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp))
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(LagoonTeal)
                            .border(2.dp, Color.White, CircleShape)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.TouchApp, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                            Text("ETKİLEŞ", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }
            }
        }

        // 5. Floating Editor Control Bar at Top Center
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xF0101E1C),
            shadowElevation = 12.dp,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp, start = 14.dp, end = 14.dp)
                .widthIn(max = 560.dp)
                .border(1.5.dp, Color(0x8800E5FF), RoundedCornerShape(20.dp))
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Tune, contentDescription = null, tint = Color(0xFF00E5FF), modifier = Modifier.size(20.dp))
                        Column {
                            Text(
                                text = "Joystick & HUD Düzeni • Seçili: ${selectedTarget.label}",
                                color = Color.White,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Parçaları parmağınla sürükle veya aşağıdaki ayarları kullan",
                                color = Color.White.copy(alpha = 0.72f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0x28FFFFFF),
                            modifier = Modifier
                                .clickable { panelCollapsed = !panelCollapsed }
                                .minimumInteractiveComponentSize()
                        ) {
                            Text(
                                text = if (panelCollapsed) "Aç" else "Gizle",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            )
                        }
                        Button(
                            onClick = { vm.setHudEditMode(false) },
                            colors = ButtonDefaults.buttonColors(containerColor = LeafEmerald, contentColor = Color(0xFF0C1814)),
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("hud_editor_save_btn")
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Kaydet", fontWeight = FontWeight.ExtraBold)
                        }
                    }
                }

                if (!panelCollapsed) {
                    // Presets & Quick Toggles Row
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterChip(
                            selected = !layout.swapLeftRightHands && !layout.floatingJoystick && layout.joystickSizeDp in 98f..110f && layout.buttonScale in 0.95f..1.05f,
                            onClick = { vm.applyHudLayoutPreset(HudControlLayoutSettings(), "Varsayılan") },
                            label = { Text("Varsayılan") },
                            modifier = Modifier.testTag("hud_preset_default")
                        )
                        FilterChip(
                            selected = layout.swapLeftRightHands,
                            onClick = { vm.updateHudLayout { it.copy(swapLeftRightHands = !it.swapLeftRightHands) } },
                            leadingIcon = { Icon(Icons.Rounded.SwapHoriz, null, modifier = Modifier.size(16.dp)) },
                            label = { Text(if (layout.swapLeftRightHands) "Solak: Açık" else "Sol/Sağ Değiştir") },
                            modifier = Modifier.testTag("hud_swap_hands_chip")
                        )
                        FilterChip(
                            selected = layout.floatingJoystick,
                            onClick = { vm.updateHudLayout { it.copy(floatingJoystick = !it.floatingJoystick) } },
                            label = { Text(if (layout.floatingJoystick) "Serbest Joystick: Açık" else "Serbest Joystick") },
                            modifier = Modifier.testTag("hud_floating_joystick_chip")
                        )
                        FilterChip(
                            selected = layout.joystickSizeDp >= 125f,
                            onClick = { vm.applyHudLayoutPreset(HudControlLayoutSettings.bigEasyPreset(), "Büyük & Rahat") },
                            label = { Text("Büyük") },
                            modifier = Modifier.testTag("hud_preset_big")
                        )
                        FilterChip(
                            selected = layout.controlsOpacity <= 0.65f,
                            onClick = { vm.applyHudLayoutPreset(HudControlLayoutSettings.minimalPreset(), "Minimal") },
                            label = { Text("Minimal") },
                            modifier = Modifier.testTag("hud_preset_minimal")
                        )
                        FilterChip(
                            selected = layout.showMinimap,
                            onClick = { vm.updateHudLayout { it.copy(showMinimap = !it.showMinimap) } },
                            label = { Text(if (layout.showMinimap) "Mini Harita: Açık" else "Mini Harita: Gizli") },
                            modifier = Modifier.testTag("hud_toggle_minimap_chip")
                        )
                    }

                    // Precision Sliders (2 compact rows)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Joystick Boyutu: ${layout.joystickSizeDp.roundToInt()} dp",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Slider(
                                value = layout.joystickSizeDp,
                                onValueChange = { v -> vm.updateHudLayout { it.copy(joystickSizeDp = v) } },
                                valueRange = 76f..152f,
                                colors = SliderDefaults.colors(thumbColor = HoneyAmber, activeTrackColor = LagoonTeal),
                                modifier = Modifier.height(26.dp).testTag("hud_joystick_size_slider")
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Buton Ölçeği: ${String.format("%.2fx", layout.buttonScale)}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Slider(
                                value = layout.buttonScale,
                                onValueChange = { v -> vm.updateHudLayout { it.copy(buttonScale = v) } },
                                valueRange = 0.78f..1.38f,
                                colors = SliderDefaults.colors(thumbColor = HoneyAmber, activeTrackColor = LagoonTeal),
                                modifier = Modifier.height(26.dp).testTag("hud_button_scale_slider")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Şeffaflık: %${(layout.controlsOpacity * 100f).roundToInt()}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Slider(
                                value = layout.controlsOpacity,
                                onValueChange = { v -> vm.updateHudLayout { it.copy(controlsOpacity = v) } },
                                valueRange = 0.35f..1.0f,
                                colors = SliderDefaults.colors(thumbColor = Color(0xFF00E5FF), activeTrackColor = LagoonTeal),
                                modifier = Modifier.height(26.dp).testTag("hud_opacity_slider")
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kamera Hızı: ${String.format("%.2fx", layout.lookSensitivity)}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Slider(
                                value = layout.lookSensitivity,
                                onValueChange = { v -> vm.updateHudLayout { it.copy(lookSensitivity = v) } },
                                valueRange = 0.45f..2.25f,
                                colors = SliderDefaults.colors(thumbColor = Color(0xFF00E5FF), activeTrackColor = LagoonTeal),
                                modifier = Modifier.height(26.dp).testTag("hud_look_sens_slider")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { vm.resetHudLayout() },
                            modifier = Modifier.minimumInteractiveComponentSize().testTag("hud_editor_reset_btn")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = HoneyAmber, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Tümünü Sıfırla", color = Color.White, fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { vm.setHudEditMode(false) },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Kapat", color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
