package com.example

import android.content.Context
import android.content.pm.ActivityInfo
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Bundle
import android.view.Surface
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.game.coop.CoopRepository
import com.example.game.coop.CoopUiState
import com.example.game.coop.CoopViewModel
import com.example.game.coop.OnlineCoopSheet
import com.example.game.coop.safeAuthStateFlow
import com.example.game.coop.safeCurrentFirebaseUser
import com.example.game.coop.toRenderPlayer
import com.example.game.engine.ActivePanel
import com.example.game.engine.WorldViewModel
import com.example.game.model.TurkeyClock
import com.example.game.model.VehicleType
import com.example.game.ui.AlbumAndQuestsSheet
import com.example.game.ui.AuctionRivalsAndLeagueSheet
import com.example.game.ui.BirdMiniGamesSheet
import com.example.game.ui.BirdStageShowSheet
import com.example.game.ui.CinematicCutsceneOverlay
import com.example.game.ui.CombatArenaAndArsenalSheet
import com.example.game.ui.ContestTrophyAndCatalogSheet
import com.example.game.ui.CoralDiveSheet
import com.example.game.ui.CourierCodeSheet
import com.example.game.ui.DeliveryVerifySheet
import com.example.game.ui.EmpireAndStorySheet
import com.example.game.ui.FeedMarketSheet
import com.example.game.ui.FirstPerson3DView
import com.example.game.ui.GeneticsLabSheet
import com.example.game.ui.GlobalTradeAndFinanceSheet
import com.example.game.ui.HabitatDetailSheet
import com.example.game.ui.HaggleCounterSheet
import com.example.game.ui.HeistAndActivitySheet
import com.example.game.ui.InterWorldAndBlackMarketSheet
import com.example.game.ui.NetCatchMiniGameSheet
import com.example.game.ui.PalaceGovernanceSheet
import com.example.game.ui.ParrotStudioSheet
import com.example.game.ui.PerfAndWeatherSettingsSheet
import com.example.game.ui.PierFishingSheet
import com.example.game.ui.PoliceEncounterSheet
import com.example.game.ui.PoliceStationComplaintSheet
import com.example.game.ui.ShopCatalogSheet
import com.example.game.ui.ShopManagementSheet
import com.example.game.ui.TuningGadgetsAndMiniGamesSheet
import com.example.game.ui.UpdatePromptDialog
import com.example.game.ui.VehicleAndCargoSheet
import com.example.game.ui.VetClinicSheet
import com.example.game.ui.VillaZooAndTerrariumSheet
import com.example.game.ui.WeddingRaidSheet
import com.example.game.ui.WorldHudOverlay
import com.example.game.ui.WorldMapSheet
import com.example.game.update.AppUpdateStatus
import com.example.game.update.AppUpdater
import com.example.ui.theme.KusAkvaTheme
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlin.math.abs

class MainActivity : ComponentActivity() {

    private val worldViewModel: WorldViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        enableEdgeToEdge()
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.statusBars())
        }

        setContent {
            val state by worldViewModel.uiState.collectAsStateWithLifecycle()
            val updateState by worldViewModel.updateState.collectAsStateWithLifecycle()
            var autoLaunchedForPath by remember { mutableStateOf<String?>(null) }
            val turkeySnap = TurkeyClock.cachedSnapshot()
            val isNight = TurkeyClock.isNight(state.player.timeOfDay, turkeySnap.sunriseHour, turkeySnap.sunsetHour)

            LaunchedEffect(updateState.status, updateState.downloadedApkPath) {
                if (updateState.status == AppUpdateStatus.READY_TO_INSTALL &&
                    updateState.downloadedApkPath != null &&
                    autoLaunchedForPath != updateState.downloadedApkPath
                ) {
                    autoLaunchedForPath = updateState.downloadedApkPath
                    worldViewModel.buildPendingInstallIntent()?.let { startActivity(it) }
                }
            }

            val authStateFlow = remember { safeAuthStateFlow(this@MainActivity) }
            val currentUser by authStateFlow.collectAsStateWithLifecycle(
                initialValue = safeCurrentFirebaseUser(this@MainActivity)
            )

            KusAkvaTheme(darkTheme = isNight) {
                val signedInUser = currentUser
                val activeCoopVm: CoopViewModel? = if (signedInUser == null) {
                    LaunchedEffect(Unit) {
                        worldViewModel.updateCoopWorldOverlay(null, "", emptyList())
                    }
                    null
                } else {
                    androidx.compose.runtime.key(signedInUser.uid) {
                        val coopVm: CoopViewModel = viewModel(
                            key = signedInUser.uid,
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY])
                                    val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                                    CoopViewModel(
                                        repo = CoopRepository(db),
                                        currentUserId = signedInUser.uid,
                                        initialDisplayName = signedInUser.displayName.orEmpty()
                                    )
                                }
                            }
                        )
                        val coopControl by coopVm.control.collectAsStateWithLifecycle()
                        val liveRoomState by coopVm.liveRoomState.collectAsStateWithLifecycle()

                        LaunchedEffect(coopControl.activeRoomCode) {
                            if (!coopControl.activeRoomCode.isNullOrBlank()) {
                                while (true) {
                                    coopVm.syncPresenceTick(worldViewModel.liveRenderState)
                                    delay(340L)
                                }
                            }
                        }

                        LaunchedEffect(liveRoomState, coopControl.activeRoomCode, signedInUser.uid) {
                            val data = (liveRoomState as? CoopUiState.Success)?.data
                            val renderPlayers = data?.players?.map { it.toRenderPlayer() }.orEmpty()
                            worldViewModel.updateCoopWorldOverlay(
                                roomCode = coopControl.activeRoomCode,
                                myUserId = signedInUser.uid,
                                players = renderPlayers
                            )
                            val gift = data?.let { coopVm.checkIncomingGifts(it.messages) }
                            if (gift != null) {
                                worldViewModel.receiveCoopGift(amount = gift.second, senderName = gift.first)
                            }
                        }
                        coopVm
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    if (!state.isReady) {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    } else {
                        val stateProvider = remember(worldViewModel) { { worldViewModel.liveRenderState } }
                        val onLookDelta = remember(worldViewModel) { { dYaw: Float, dPitch: Float -> worldViewModel.addLookDelta(dYaw, dPitch) } }
                        val onDismissPanel = remember(worldViewModel) { { worldViewModel.closePanel() } }

                        BackHandler(enabled = state.activeCutscene != null || state.activePanel != ActivePanel.NONE || state.hudEditMode) {
                            if (state.activeCutscene != null) {
                                worldViewModel.skipCutscene()
                            } else if (state.activePanel != ActivePanel.NONE) {
                                onDismissPanel()
                            } else if (state.hudEditMode) {
                                worldViewModel.setHudEditMode(false)
                            }
                        }

                        val tiltEnabled = state.perfSettings.tiltSteering &&
                            state.player.activeVehicle != VehicleType.NONE &&
                            state.activePanel == ActivePanel.NONE
                        val ctx = LocalContext.current
                        DisposableEffect(tiltEnabled) {
                            if (!tiltEnabled) {
                                onDispose { }
                            } else {
                                val sm = ctx.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
                                val accel = sm?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
                                val listener = object : SensorEventListener {
                                    override fun onSensorChanged(event: SensorEvent) {
                                        @Suppress("DEPRECATION")
                                        val rot = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                            this@MainActivity.display?.rotation ?: Surface.ROTATION_90
                                        } else {
                                            (ctx.getSystemService(Context.WINDOW_SERVICE) as? WindowManager)?.defaultDisplay?.rotation ?: Surface.ROTATION_90
                                        }
                                        val rawTilt = if (rot == Surface.ROTATION_270) -event.values[1] else event.values[1]
                                        val norm = (rawTilt / 4.2f).coerceIn(-1f, 1f)
                                        val steer = if (abs(norm) < 0.08f) 0f else norm
                                        worldViewModel.setVehicleSteer(steer)
                                    }
                                    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
                                }
                                if (sm != null && accel != null) {
                                    sm.registerListener(listener, accel, SensorManager.SENSOR_DELAY_GAME)
                                }
                                onDispose {
                                    sm?.unregisterListener(listener)
                                    worldViewModel.setVehicleSteer(0f)
                                }
                            }
                        }

                        // Zero-menu direct launch into grounded 1st-Person 3D OpenGL ES world!
                        FirstPerson3DView(
                            stateProvider = stateProvider,
                            particlePool = worldViewModel.particles,
                            onLookDelta = onLookDelta,
                            maxRenderLongSidePx = state.perfSettings.graphicsPreset.maxRenderLongSidePx,
                            lookSensitivity = state.hudLayout.lookSensitivity
                        )

                        val activeCutscene = state.activeCutscene
                        if (activeCutscene != null) {
                            CinematicCutsceneOverlay(
                                cutscene = activeCutscene,
                                onSkip = { worldViewModel.skipCutscene() }
                            )
                        } else {
                            WorldHudOverlay(
                                state = state,
                                vm = worldViewModel
                            )
                        }

                        // Dim scrim when Simulator Tablet panel is open
                        if (activeCutscene == null && state.activePanel != ActivePanel.NONE) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.52f))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = onDismissPanel
                                    )
                            )
                        }

                        // Centered Landscape Simulator Tablet Window
                        AnimatedVisibility(
                            visible = activeCutscene == null && state.activePanel != ActivePanel.NONE,
                            enter = fadeIn() + scaleIn(initialScale = 0.94f),
                            exit = fadeOut() + scaleOut(targetScale = 0.94f),
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 24.dp, vertical = 14.dp)
                                .fillMaxWidth(0.94f)
                                .widthIn(max = 880.dp)
                                .fillMaxHeight(0.90f)
                        ) {
                            when (state.activePanel) {
                                ActivePanel.HABITAT_DETAIL,
                                ActivePanel.AQUA_CHEM,
                                ActivePanel.CREATURE_TRANSFER -> HabitatDetailSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.GENETICS_LAB -> GeneticsLabSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.PARROT_STUDIO -> ParrotStudioSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.SHOP_CATALOG -> ShopCatalogSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.HAGGLE_COUNTER -> HaggleCounterSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.STAFF_UPGRADES -> ShopManagementSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.ALBUM_ACHIEVEMENTS -> AlbumAndQuestsSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    isAlbumMode = true,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.QUESTS_CALENDAR -> AlbumAndQuestsSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    isAlbumMode = false,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.NET_CATCH_GAME -> NetCatchMiniGameSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.PIER_FISHING -> PierFishingSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.MINI_GAMES -> BirdMiniGamesSheet(
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.VET_CLINIC -> VetClinicSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.POLICE_ENCOUNTER -> PoliceEncounterSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.COURIER_CODE -> CourierCodeSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.POLICE_STATION -> PoliceStationComplaintSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.VEHICLE_CARGO -> VehicleAndCargoSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.GLOBAL_TRADE -> GlobalTradeAndFinanceSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.HEIST_ACTIVITIES -> HeistAndActivitySheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.WORLD_MAP -> WorldMapSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.DELIVERY_VERIFY -> DeliveryVerifySheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.CONTEST_TROPHY -> ContestTrophyAndCatalogSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.AUCTION_RIVALS -> AuctionRivalsAndLeagueSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.SETTINGS_PERFORMANCE -> PerfAndWeatherSettingsSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.CORAL_DIVE -> CoralDiveSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.BIRD_SHOW -> BirdStageShowSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.ONLINE_COOP -> OnlineCoopSheet(
                                    currentUser = currentUser,
                                    coopVm = activeCoopVm,
                                    worldState = state,
                                    worldVm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.INTERWORLD_TRADE -> InterWorldAndBlackMarketSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.PALACE_GOVERNANCE -> PalaceGovernanceSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.WEDDING_RAID -> WeddingRaidSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.FEED_MARKET -> FeedMarketSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.EMPIRE_STORY -> EmpireAndStorySheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.TERRARIUM_COMPANIONS -> VillaZooAndTerrariumSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    initialTab = 1,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.VILLA_ZOO -> VillaZooAndTerrariumSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    initialTab = 0,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.GARAGE_TUNING -> TuningGadgetsAndMiniGamesSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    initialTab = 0,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.ADVENTURE_MINIGAMES -> TuningGadgetsAndMiniGamesSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    initialTab = 2,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.COMBAT_ARENA -> CombatArenaAndArsenalSheet(
                                    state = state,
                                    vm = worldViewModel,
                                    onDismiss = onDismissPanel
                                )
                                ActivePanel.NONE -> Unit
                            }
                        }
                    }

                    UpdatePromptDialog(
                        updateState = updateState,
                        onStartDownload = { worldViewModel.startAppUpdateDownload() },
                        onOpenInstallPermission = {
                            startActivity(AppUpdater.buildManageUnknownSourcesIntent(this@MainActivity))
                        },
                        onLaunchInstall = {
                            worldViewModel.buildPendingInstallIntent()?.let { startActivity(it) }
                        },
                        onRetryCheck = { worldViewModel.checkForAppUpdate(manual = true) },
                        onDismissLater = { worldViewModel.dismissUpdatePrompt(skipRelease = false) },
                        onSkipRelease = { worldViewModel.dismissUpdatePrompt(skipRelease = true) }
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        worldViewModel.onResumeCheckPendingInstall()?.let { startActivity(it) }
    }

    override fun onPause() {
        super.onPause()
        worldViewModel.saveNow()
    }
}
