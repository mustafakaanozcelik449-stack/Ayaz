package com.example.game.engine

import android.app.Application
import androidx.compose.runtime.Stable
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.game.audio.SoundEngine
import com.example.game.data.CreatureEntity
import com.example.game.data.EggFryEntity
import com.example.game.data.HabitatEntity
import com.example.game.data.PlayerStateEntity
import com.example.game.data.SandboxTileEntity
import com.example.game.data.WorldRepository
import com.example.game.model.AuctionLot
import com.example.game.model.ActiveIntlShipment
import com.example.game.model.ActiveRaceState
import com.example.game.model.ActiveTool
import com.example.game.model.BirdPersonality
import com.example.game.model.ActiveBossBattleState
import com.example.game.model.BranchWorkerRole
import com.example.game.model.CargoCrateItem
import com.example.game.model.ChainBranchState
import com.example.game.model.CityAndChainCatalog
import com.example.game.model.CityCargoContract
import com.example.game.model.CombatArsenalCatalog
import com.example.game.model.CombatCategory
import com.example.game.model.CombatElement
import com.example.game.model.CombatItemDef
import com.example.game.model.CombatLoadoutState
import com.example.game.model.CombatMoveKind
import com.example.game.model.CombatStateCodec
import com.example.game.model.ContestEntryResult
import com.example.game.model.CourierPhase
import com.example.game.model.CourierProfile
import com.example.game.model.CratePayloadKind
import com.example.game.model.CreatureKind
import com.example.game.model.CustomerProfile
import com.example.game.model.DailyQuest
import com.example.game.model.DiseaseType
import com.example.game.model.DynamicWeatherType
import com.example.game.model.EscapedThiefCase
import com.example.game.model.FeedCatalog
import com.example.game.model.FeedCategory
import com.example.game.model.FeedDef
import com.example.game.model.GeneticsEngine
import com.example.game.model.GraphicsPreset
import com.example.game.model.HabitatType
import com.example.game.model.HeistTarget
import com.example.game.model.HeistToolType
import com.example.game.model.HudControlLayoutSettings
import com.example.game.model.HudLayoutCodec
import com.example.game.model.InternationalTradePartner
import com.example.game.model.MegaContentCatalog
import com.example.game.model.PerfControlSettings
import com.example.game.model.PlayableCityDef
import com.example.game.model.PoliceArrestSummary
import com.example.game.model.PoliceOfficerProfile
import com.example.game.model.PolicePhase
import com.example.game.model.RaceCourse
import com.example.game.model.Sex
import com.example.game.model.SpeciesCatalog
import com.example.game.model.StockTicker
import com.example.game.model.TargetFpsOption
import com.example.game.model.TabletOrder
import com.example.game.model.ThiefPhase
import com.example.game.model.ThiefProfile
import com.example.game.model.TurkeyClock
import com.example.game.model.VehicleType
import com.example.game.model.WeatherPhysicsCatalog
import com.example.game.model.WorldActivitiesCatalog
import com.example.game.model.WorldZone
import com.example.game.model.ActiveInterworldShipment
import com.example.game.model.ActiveWeddingRaidState
import com.example.game.model.CosmicAndNationCatalog
import com.example.game.model.EmpireAndAdventureCatalog
import com.example.game.model.EmpireFlagDef
import com.example.game.model.EmpireRank
import com.example.game.model.GovernedCountryState
import com.example.game.model.InterworldStockTicker
import com.example.game.model.MythicCompanionDef
import com.example.game.model.PresidentialDecree
import com.example.game.model.TacticalGadgetType
import com.example.game.net.DailyNatureCard
import com.example.game.net.LiveWeatherInfo
import com.example.game.net.OnlineSpeciesInfo
import android.content.Intent
import com.example.game.coop.CoopRenderPlayer
import com.example.game.net.OnlineSpeciesRepository
import com.example.game.update.AppUpdateStatus
import com.example.game.update.AppUpdateUiState
import com.example.game.update.AppUpdater
import com.example.game.update.UpdateCheckResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

enum class ActivePanel {
    NONE,
    HABITAT_DETAIL,
    AQUA_CHEM,
    GENETICS_LAB,
    PARROT_STUDIO,
    SHOP_CATALOG,
    HAGGLE_COUNTER,
    NET_CATCH_GAME,
    MINI_GAMES,
    ALBUM_ACHIEVEMENTS,
    QUESTS_CALENDAR,
    PIER_FISHING,
    STAFF_UPGRADES,
    CREATURE_TRANSFER,
    VET_CLINIC,
    POLICE_ENCOUNTER,
    COURIER_CODE,
    POLICE_STATION,
    VEHICLE_CARGO,
    GLOBAL_TRADE,
    HEIST_ACTIVITIES,
    WORLD_MAP,
    DELIVERY_VERIFY,
    CONTEST_TROPHY,
    AUCTION_RIVALS,
    SETTINGS_PERFORMANCE,
    CORAL_DIVE,
    BIRD_SHOW,
    ONLINE_COOP,
    INTERWORLD_TRADE,
    PALACE_GOVERNANCE,
    WEDDING_RAID,
    FEED_MARKET,
    EMPIRE_STORY,
    TERRARIUM_COMPANIONS,
    GARAGE_TUNING,
    VILLA_ZOO,
    ADVENTURE_MINIGAMES,
    COMBAT_ARENA
}

enum class CrosshairHitKind {
    NONE,
    HABITAT,
    CUSTOMER,
    THIEF,
    POLICE,
    COURIER,
    CARGO_CRATE,
    POLICE_STATION,
    CITY_DEALERSHIP,
    BANK_VAULT,
    TRADE_PORT,
    HELIPAD,
    SKY_TRAVEL_GATE,
    CHAIN_BRANCH,
    WORLD_RELIC,
    CARGO_DROP,
    PARKED_VEHICLE,
    SHOP_SIGN,
    COUNTER,
    TEA_GAZEBO,
    PIER_WATER,
    PIER_BOAT_DOCK,
    SANDBOX_GROUND,
    BED,
    DELIVERY_CRATE,
    VET_CLINIC,
    DECOR_FOUNTAIN,
    PARK_BENCH,
    FEEDING_BELL,
    FRIENDLY_NPC,
    UPSTAIRS_TV,
    UPSTAIRS_SOFA,
    CORAL_DIVE_SPOT,
    INTERWORLD_PORTAL,
    PRESIDENTIAL_PALACE,
    WEDDING_VENUE,
    WEDDING_GIFT_CHEST,
    MOON_CRYSTAL,
    TREASURE_CHEST,
    AQUA_ZOO_BOOTH,
    LUXURY_VILLA_GATE
}

data class CrosshairTarget(
    val kind: CrosshairHitKind = CrosshairHitKind.NONE,
    val label: String = "",
    val subtitle: String = "",
    val habitatId: Long? = null,
    val crateId: String? = null,
    val relicId: String? = null,
    val gridX: Int = 0,
    val gridZ: Int = 0
)

data class WorldUiState(
    val isReady: Boolean = false,
    val player: PlayerStateEntity = PlayerStateEntity(),
    val habitats: List<HabitatEntity> = emptyList(),
    val creatures: List<CreatureEntity> = emptyList(),
    val eggs: List<EggFryEntity> = emptyList(),
    val tiles: Map<String, SandboxTileEntity> = emptyMap(),
    val activeZone: WorldZone = WorldZone.SHOP,
    // 1st-Person 3D Grounded Camera & Movement
    val playerX: Float = 6.5f,
    val playerFloorY: Float = 0f,
    val playerY: Float = 1.64f,
    val playerZ: Float = -3.5f,
    val walkBobY: Float = 0f,
    val walkSwayX: Float = 0f,
    val isSprinting: Boolean = false,
    val vehicleCockpitView: Boolean = true,
    val vehicleSpeedMps: Float = 0f,
    val vehicleSteerNorm: Float = 0f,
    val vehicleRollDeg: Float = 0f,
    val vehiclePitchDeg: Float = 0f,
    val wheelSpinDeg: Float = 0f,
    val toolSwingProgress: Float = 0f,
    val yawDeg: Float = 0f, // Facing -Z directly toward showcase bird cages, aquariums & shop banner
    val pitchDeg: Float = -3f,
    val crosshairTarget: CrosshairTarget = CrosshairTarget(),
    val activeTool: ActiveTool = ActiveTool.INTERACT,
    val selectedBuildItemId: String = "pond_koi",
    val selectedHabitatId: Long? = null,
    val selectedCreatureId: Long? = null,
    val activePanel: ActivePanel = ActivePanel.NONE,
    val activeCustomer: CustomerProfile? = null,
    val activeThief: ThiefProfile? = null,
    val activePolice: PoliceOfficerProfile? = null,
    val lastArrestSummary: PoliceArrestSummary? = null,
    val stolenCreatureStash: CreatureEntity? = null,
    val unboxedCrates: List<CargoCrateItem> = emptyList(),
    val activeCourier: CourierProfile? = null,
    val escapedThiefCases: List<EscapedThiefCase> = emptyList(),
    val availableCargoContracts: List<CityCargoContract> = emptyList(),
    val activeCargoContract: CityCargoContract? = null,
    val incomingOrderAlert: CityCargoContract? = null,
    val mapWaypointX: Float? = null,
    val mapWaypointZ: Float? = null,
    val mapWaypointLabel: String? = null,
    val preferredVehicleFilter: Int = 0,
    val activeShipments: List<ActiveIntlShipment> = emptyList(),
    val chainBranches: List<ChainBranchState> = emptyList(),
    val activeRace: ActiveRaceState? = null,
    val flightAltitudeAdjust: Float = 0f,
    val ambientParrotSpeech: Pair<Long, String>? = null, // habitatId to spoken text
    val netCatchTargetCreatureId: Long? = null,
    val wholesaleTargetHabitatId: Long? = null,
    val onlineSpecies: Map<String, OnlineSpeciesInfo> = emptyMap(),
    val liveWeather: LiveWeatherInfo? = null,
    val dailyNatureCard: DailyNatureCard? = null,
    val pendingCrateRewards: Int = 0,
    val shopRating: Float = 4.5f,
    val toastMessage: String? = null,
    val photoMode: Boolean = false,
    val hudEditMode: Boolean = false,
    val hudLayout: HudControlLayoutSettings = HudControlLayoutSettings(),
    val simTimeSec: Float = 0f,
    val urgentCareCount: Int = 0,
    val vetAlertCount: Int = 0,
    val perfSettings: PerfControlSettings = PerfControlSettings(),
    val dynamicWeather: DynamicWeatherType = DynamicWeatherType.SUNNY,
    val auctionLots: List<AuctionLot> = emptyList(),
    val collectedRelics: Set<String> = emptySet(),
    val earnedTrophies: Set<String> = emptySet(),
    val discoveredCombos: Set<String> = emptySet(),
    val lastContestResult: ContestEntryResult? = null,
    val upstairsTvChannel: Int = 0,
    val coopRoomCode: String? = null,
    val coopMyUserId: String = "",
    val coopPlayers: List<CoopRenderPlayer> = emptyList(),
    val governedCountries: List<GovernedCountryState> = emptyList(),
    val interworldShipments: List<ActiveInterworldShipment> = emptyList(),
    val activeDecrees: Set<PresidentialDecree> = emptySet(),
    val cosmicStocks: List<InterworldStockTicker> = CosmicAndNationCatalog.parseCosmicStocks(""),
    val activeWeddingRaid: ActiveWeddingRaidState? = null,
    val feedStocks: Map<String, Int> = FeedCatalog.parseFeedStock(""),
    val activeBirdFeedId: String = FeedCatalog.DEFAULT_BIRD_FEED_ID,
    val activeFishFeedId: String = FeedCatalog.DEFAULT_FISH_FEED_ID,
    val discoveredFeedIds: Set<String> = setOf(FeedCatalog.DEFAULT_BIRD_FEED_ID, FeedCatalog.DEFAULT_FISH_FEED_ID),
    val empireName: String = "Altın Kanat İmparatorluğu",
    val empireFlagId: String = "flag_crescent_gold",
    val empireCurrencyName: String = "Altın",
    val ownedBillboards: Set<String> = emptySet(),
    val villaOwned: Boolean = false,
    val ownedVillaUpgrades: Set<String> = emptySet(),
    val ownedTuningParts: Set<String> = emptySet(),
    val activeNeonColorId: String = "none",
    val customPlateText: String = "TR-01",
    val ownedGadgets: Set<String> = emptySet(),
    val jetpackEnabled: Boolean = false,
    val jetpackActive: Boolean = false,
    val activeCompanionId: String = "",
    val activeCompanion: MythicCompanionDef? = null,
    val ownedReptiles: Set<String> = emptySet(),
    val ownedCompanions: Set<String> = emptySet(),
    val storyMissionIndex: Int = 0,
    val storyProgress: Int = 0,
    val zooTicketsLevel: Int = 1,
    val zooTicketBankGold: Int = 0,
    val moonCrystals: Int = 0,
    val treasureChestsOpened: Int = 0,
    val gadgetCooldowns: Map<String, Float> = emptyMap(),
    val lastAquascapeScore: Int = 0,
    val lastRhythmScore: Int = 0,
    val combatLoadout: CombatLoadoutState = CombatLoadoutState(),
    val activeBossBattle: ActiveBossBattleState? = null,
    val activeCutscene: com.example.game.model.ActiveCutsceneState? = null,
    val cameraShake: Float = 0f,
    val stumbleTimerSec: Float = 0f,
    val fishingSession: com.example.game.model.FishingSessionState = com.example.game.model.FishingSessionState(),
    val extraSim: com.example.game.model.ExtraSimState = com.example.game.model.ExtraSimState(),
    val activePatrolMissionId: String? = null,
    val patrolTimerSec: Float = 0f
)

@Stable
class WorldViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = WorldRepository(application)
    private val onlineRepo = OnlineSpeciesRepository(application)
    val soundEngine = SoundEngine(application)
    val particles = ParticlePool(160)

    private val stateLock = Any()

    @Volatile
    var liveRenderState: WorldUiState = WorldUiState()
        private set

    private val _uiState = MutableStateFlow(WorldUiState())
    val uiState: StateFlow<WorldUiState> = _uiState.asStateFlow()

    private val _updateState = MutableStateFlow(AppUpdateUiState())
    val updateState: StateFlow<AppUpdateUiState> = _updateState.asStateFlow()

    private var lastCratesRef: List<CargoCrateItem>? = null
    private var lastEncodedCrates: String = ""
    private var lastCasesRef: List<EscapedThiefCase>? = null
    private var lastEncodedCases: String = ""
    private var lastShipmentsRef: List<ActiveIntlShipment>? = null
    private var lastEncodedShipments: String = ""
    private var lastBranchesRef: List<ChainBranchState>? = null
    private var lastEncodedBranches: String = ""
    private var lastAuctionLotsRef: List<AuctionLot>? = null
    private var lastEncodedAuctionLots: String = ""
    private var lastRelicsRef: Set<String>? = null
    private var lastEncodedRelics: String = ""
    private var lastTrophiesRef: Set<String>? = null
    private var lastEncodedTrophies: String = ""
    private var lastCombosRef: Set<String>? = null
    private var lastEncodedCombos: String = ""
    private var lastGovernedRef: List<GovernedCountryState>? = null
    private var lastEncodedGoverned: String = ""
    private var lastInterworldRef: List<ActiveInterworldShipment>? = null
    private var lastEncodedInterworld: String = ""
    private var lastDecreesRef: Set<PresidentialDecree>? = null
    private var lastEncodedDecrees: String = ""
    private var lastCosmicStocksRef: List<InterworldStockTicker>? = null
    private var lastEncodedCosmicStocks: String = "LUNR:220:220:0,MARS:380:380:0,ATLN:540:540:0,QNTX:860:860:0"
    private var lastFeedStocksRef: Map<String, Int>? = null
    private var lastEncodedFeedStocks: String = FeedCatalog.DEFAULT_STOCK_CSV
    private var lastDiscoveredFeedsRef: Set<String>? = null
    private var lastEncodedDiscoveredFeeds: String = "${FeedCatalog.DEFAULT_BIRD_FEED_ID},${FeedCatalog.DEFAULT_FISH_FEED_ID}"
    private var lastBillboardsRef: Set<String>? = null
    private var lastEncodedBillboards: String = ""
    private var lastVillaUpgradesRef: Set<String>? = null
    private var lastEncodedVillaUpgrades: String = ""
    private var lastTuningRef: Set<String>? = null
    private var lastEncodedTuning: String = ""
    private var lastGadgetsRef: Set<String>? = null
    private var lastEncodedGadgets: String = ""
    private var lastReptilesRef: Set<String>? = null
    private var lastEncodedReptiles: String = ""
    private var lastCompanionsRef: Set<String>? = null
    private var lastEncodedCompanions: String = ""
    private var lastCombatLoadoutRef: CombatLoadoutState? = null
    private var lastEncodedCombatState: String = ""
    private var lastExtraSimRef: com.example.game.model.ExtraSimState? = null
    private var lastEncodedExtraSim: String = ""
    private var treasuryFractionAcc = 0f
    private var zooTicketFractionAcc = 0f
    private var villaIncomeFractionAcc = 0f
    private var jetpackExhaustAcc = 0f
    private var bioAccumulator = 0f
    private var saveAccumulator = 0f
    private var hudAccumulator = 0f
    private var crosshairAccumulator = 0.12f
    private var creatureMotionAcc = 0.042f
    private var speechTimer = 0f
    private var speechShowTimer = 0f
    private var weatherCycleTimerSec = 0f
    private var wheelSpinDeg = 0f

    private inline fun mutateState(
        syncHud: Boolean = true,
        syncCollections: Boolean = true,
        transform: (WorldUiState) -> WorldUiState
    ): WorldUiState {
        val next = synchronized(stateLock) {
            val prev = liveRenderState
            val updated = transform(prev)
            if (!syncCollections) {
                liveRenderState = updated
                updated
            } else {
                if (updated.unboxedCrates !== lastCratesRef) {
                    lastCratesRef = updated.unboxedCrates
                    lastEncodedCrates = encodeCrates(updated.unboxedCrates)
                }
            if (updated.escapedThiefCases !== lastCasesRef) {
                lastCasesRef = updated.escapedThiefCases
                lastEncodedCases = encodeEscapedCases(updated.escapedThiefCases)
            }
            if (updated.activeShipments !== lastShipmentsRef) {
                lastShipmentsRef = updated.activeShipments
                lastEncodedShipments = WorldActivitiesCatalog.encodeShipments(updated.activeShipments)
            }
            if (updated.chainBranches !== lastBranchesRef) {
                lastBranchesRef = updated.chainBranches
                lastEncodedBranches = CityAndChainCatalog.encodeBranches(updated.chainBranches)
            }
            if (updated.auctionLots !== lastAuctionLotsRef) {
                lastAuctionLotsRef = updated.auctionLots
                lastEncodedAuctionLots = MegaContentCatalog.encodeAuctionLots(updated.auctionLots)
            }
            if (updated.collectedRelics !== lastRelicsRef) {
                lastRelicsRef = updated.collectedRelics
                lastEncodedRelics = WorldExpansionEngine.joinCsvSet(updated.collectedRelics)
            }
            if (updated.earnedTrophies !== lastTrophiesRef) {
                lastTrophiesRef = updated.earnedTrophies
                lastEncodedTrophies = WorldExpansionEngine.joinCsvSet(updated.earnedTrophies)
            }
            if (updated.discoveredCombos !== lastCombosRef) {
                lastCombosRef = updated.discoveredCombos
                lastEncodedCombos = WorldExpansionEngine.joinCsvSet(updated.discoveredCombos)
            }
            if (updated.governedCountries !== lastGovernedRef) {
                lastGovernedRef = updated.governedCountries
                lastEncodedGoverned = CosmicAndNationCatalog.encodeGovernedCountries(updated.governedCountries)
            }
            if (updated.interworldShipments !== lastInterworldRef) {
                lastInterworldRef = updated.interworldShipments
                lastEncodedInterworld = CosmicAndNationCatalog.encodeInterworldShipments(updated.interworldShipments)
            }
            if (updated.activeDecrees !== lastDecreesRef) {
                lastDecreesRef = updated.activeDecrees
                lastEncodedDecrees = updated.activeDecrees.joinToString(",") { it.name }
            }
            if (updated.cosmicStocks !== lastCosmicStocksRef) {
                lastCosmicStocksRef = updated.cosmicStocks
                lastEncodedCosmicStocks = CosmicAndNationCatalog.encodeCosmicStocks(updated.cosmicStocks)
            }
            if (updated.feedStocks !== lastFeedStocksRef) {
                lastFeedStocksRef = updated.feedStocks
                lastEncodedFeedStocks = FeedCatalog.encodeFeedStock(updated.feedStocks)
            }
            if (updated.discoveredFeedIds !== lastDiscoveredFeedsRef) {
                lastDiscoveredFeedsRef = updated.discoveredFeedIds
                lastEncodedDiscoveredFeeds = FeedCatalog.encodeDiscoveredIds(updated.discoveredFeedIds)
            }
            if (updated.ownedBillboards !== lastBillboardsRef) {
                lastBillboardsRef = updated.ownedBillboards
                lastEncodedBillboards = EmpireAndAdventureCatalog.encodeCsvSet(updated.ownedBillboards)
            }
            if (updated.ownedVillaUpgrades !== lastVillaUpgradesRef) {
                lastVillaUpgradesRef = updated.ownedVillaUpgrades
                lastEncodedVillaUpgrades = EmpireAndAdventureCatalog.encodeCsvSet(updated.ownedVillaUpgrades)
            }
            if (updated.ownedTuningParts !== lastTuningRef) {
                lastTuningRef = updated.ownedTuningParts
                lastEncodedTuning = EmpireAndAdventureCatalog.encodeCsvSet(updated.ownedTuningParts)
            }
            if (updated.ownedGadgets !== lastGadgetsRef) {
                lastGadgetsRef = updated.ownedGadgets
                lastEncodedGadgets = EmpireAndAdventureCatalog.encodeCsvSet(updated.ownedGadgets)
            }
            if (updated.ownedReptiles !== lastReptilesRef) {
                lastReptilesRef = updated.ownedReptiles
                lastEncodedReptiles = EmpireAndAdventureCatalog.encodeCsvSet(updated.ownedReptiles)
            }
            if (updated.ownedCompanions !== lastCompanionsRef) {
                lastCompanionsRef = updated.ownedCompanions
                lastEncodedCompanions = EmpireAndAdventureCatalog.encodeCsvSet(updated.ownedCompanions)
            }
            if (updated.combatLoadout !== lastCombatLoadoutRef) {
                lastCombatLoadoutRef = updated.combatLoadout
                lastEncodedCombatState = CombatStateCodec.encode(updated.combatLoadout)
            }
            if (updated.extraSim !== lastExtraSimRef) {
                lastExtraSimRef = updated.extraSim
                lastEncodedExtraSim = com.example.game.model.ExtraSimCodec.encode(updated.extraSim)
            }
            val syncedPlayer = if (
                updated.player.pendingCratesJson != lastEncodedCrates ||
                updated.player.escapedCasesJson != lastEncodedCases ||
                updated.player.intlShipmentsJson != lastEncodedShipments ||
                updated.player.chainBranchesJson != lastEncodedBranches ||
                updated.player.auctionLotsJson != lastEncodedAuctionLots ||
                updated.player.collectedRelicsCsv != lastEncodedRelics ||
                updated.player.trophiesCsv != lastEncodedTrophies ||
                updated.player.discoveredCombosCsv != lastEncodedCombos ||
                updated.player.governedCountriesJson != lastEncodedGoverned ||
                updated.player.interworldShipmentsJson != lastEncodedInterworld ||
                updated.player.activeDecreesCsv != lastEncodedDecrees ||
                updated.player.cosmicStocksCsv != lastEncodedCosmicStocks ||
                updated.player.feedStockCsv != lastEncodedFeedStocks ||
                updated.player.activeBirdFeedId != updated.activeBirdFeedId ||
                updated.player.activeFishFeedId != updated.activeFishFeedId ||
                updated.player.usedFeedIdsCsv != lastEncodedDiscoveredFeeds ||
                updated.player.empireName != updated.empireName ||
                updated.player.empireFlagId != updated.empireFlagId ||
                updated.player.empireCurrencyName != updated.empireCurrencyName ||
                updated.player.billboardsCsv != lastEncodedBillboards ||
                updated.player.villaOwned != updated.villaOwned ||
                updated.player.villaUpgradesCsv != lastEncodedVillaUpgrades ||
                updated.player.tuningUpgradesCsv != lastEncodedTuning ||
                updated.player.activeNeonColorId != updated.activeNeonColorId ||
                updated.player.plateText != updated.customPlateText ||
                updated.player.gadgetsCsv != lastEncodedGadgets ||
                updated.player.jetpackEnabled != updated.jetpackEnabled ||
                updated.player.activeCompanionId != updated.activeCompanionId ||
                updated.player.ownedReptilesCsv != lastEncodedReptiles ||
                updated.player.ownedCompanionsCsv != lastEncodedCompanions ||
                updated.player.storyMissionIndex != updated.storyMissionIndex ||
                updated.player.storyProgress != updated.storyProgress ||
                updated.player.zooTicketsLevel != updated.zooTicketsLevel ||
                updated.player.zooTicketBankGold != updated.zooTicketBankGold ||
                updated.player.moonCrystals != updated.moonCrystals ||
                updated.player.treasureChestsOpened != updated.treasureChestsOpened ||
                updated.player.combatStateJson != lastEncodedCombatState ||
                updated.player.extraSimJson != lastEncodedExtraSim
            ) {
                updated.player.copy(
                    pendingCratesJson = lastEncodedCrates,
                    escapedCasesJson = lastEncodedCases,
                    intlShipmentsJson = lastEncodedShipments,
                    chainBranchesJson = lastEncodedBranches,
                    auctionLotsJson = lastEncodedAuctionLots,
                    collectedRelicsCsv = lastEncodedRelics,
                    trophiesCsv = lastEncodedTrophies,
                    discoveredCombosCsv = lastEncodedCombos,
                    governedCountriesJson = lastEncodedGoverned,
                    interworldShipmentsJson = lastEncodedInterworld,
                    activeDecreesCsv = lastEncodedDecrees,
                    cosmicStocksCsv = lastEncodedCosmicStocks,
                    feedStockCsv = lastEncodedFeedStocks,
                    activeBirdFeedId = updated.activeBirdFeedId,
                    activeFishFeedId = updated.activeFishFeedId,
                    usedFeedIdsCsv = lastEncodedDiscoveredFeeds,
                    empireName = updated.empireName,
                    empireFlagId = updated.empireFlagId,
                    empireCurrencyName = updated.empireCurrencyName,
                    billboardsCsv = lastEncodedBillboards,
                    villaOwned = updated.villaOwned,
                    villaUpgradesCsv = lastEncodedVillaUpgrades,
                    tuningUpgradesCsv = lastEncodedTuning,
                    activeNeonColorId = updated.activeNeonColorId,
                    plateText = updated.customPlateText,
                    gadgetsCsv = lastEncodedGadgets,
                    jetpackEnabled = updated.jetpackEnabled,
                    activeCompanionId = updated.activeCompanionId,
                    ownedReptilesCsv = lastEncodedReptiles,
                    ownedCompanionsCsv = lastEncodedCompanions,
                    storyMissionIndex = updated.storyMissionIndex,
                    storyProgress = updated.storyProgress,
                    zooTicketsLevel = updated.zooTicketsLevel,
                    zooTicketBankGold = updated.zooTicketBankGold,
                    moonCrystals = updated.moonCrystals,
                    treasureChestsOpened = updated.treasureChestsOpened,
                    combatStateJson = lastEncodedCombatState,
                    extraSimJson = lastEncodedExtraSim
                )
            } else {
                updated.player
            }
            val urgentCount = if (updated.habitats !== prev.habitats) {
                countUrgentCare(updated.habitats)
            } else {
                updated.urgentCareCount
            }
            val finalized = if (syncedPlayer !== updated.player || urgentCount != updated.urgentCareCount) {
                updated.copy(player = syncedPlayer, urgentCareCount = urgentCount)
            } else {
                updated
            }
            liveRenderState = finalized
            finalized
            }
        }
        if (syncHud) {
            _uiState.value = next
        }
        return next
    }

    @Volatile var moveStickX: Float = 0f
    @Volatile var moveStickY: Float = 0f
    @Volatile var vehicleSteerInput: Float = 0f
    @Volatile var vehicleThrottleInput: Float = 0f

    private var dirtySave = false
    private var velX = 0f
    private var velZ = 0f
    private var signedVehicleSpeed = 0f
    private var smoothSteerNorm = 0f
    private var vehicleRollDeg = 0f
    private var vehiclePitchDeg = 0f
    private var vehicleImpactTimer = 0f
    private var dismountConfirmTimer = 0f
    private var walkPhase = 0f
    private var lastStepHalf = 0
    private var toolSwing = 0f
    private var knockVx = 0f
    private var knockVz = 0f
    private var trafficHitCooldownSec = 0f
    @Volatile var fishingReelHeld: Boolean = false
    private var fishingTickAcc = 0f
    private var thiefCooldownSec = 85f
    private var policeCooldownSec = 0f
    private var incomingOrderTimerSec = 10f
    private var cityArrivalCooldownSec = 0f
    private var lastFountainWishSec = -30f
    private var lastBenchRestSec = -30f
    private var lastSofaRestSec = -30f
    private var lastBellRingSec = -30f
    private var lastNpcGreetSec = -30f
    private var zoneAmbientTimerSec = 3f
    private var cachedHabitatsRef: List<HabitatEntity> = emptyList()
    private var cachedHabitatsMap: Map<Long, HabitatEntity> = emptyMap()
    private var cachedHabMinX = -20f
    private var cachedHabMaxX = 55f
    private var cachedHabMinZ = -25f
    private var cachedHabMaxZ = 15f

    init {
        viewModelScope.launch {
            val loaded = repo.loadOrSeedWorld()
            soundEngine.enabled = loaded.player.soundEnabled

            val nowMs = System.currentTimeMillis()
            val offlineElapsedSec = ((nowMs - loaded.player.lastSavedMs) / 1000f).coerceAtLeast(0f)
            var p = loaded.player
            var h = loaded.habitats
            var c = loaded.creatures
            var e = loaded.eggs
            var initAlertToast: String? = null
            val offlineDeadIds = mutableListOf<Long>()

            if (offlineElapsedSec > 60f && c.isNotEmpty()) {
                val off = SimulationTicker.stepOfflineElapsed(p, h, c, e, nowMs)
                p = off.player
                h = off.habitats
                c = off.creatures
                e = off.eggs
                offlineDeadIds.addAll(off.deadCreatureIds)
                if (off.alerts.isNotEmpty()) {
                    initAlertToast = off.alerts.first()
                }
            } else if (offlineElapsedSec > 10f && c.isNotEmpty()) {
                val brief = SimulationTicker.stepBiology4Hz(p, h, c, e, (offlineElapsedSec * 0.15f).coerceAtMost(15f), nowMs)
                p = brief.player
                h = brief.habitats
                c = brief.creatures
                e = brief.eggs
                offlineDeadIds.addAll(brief.deadCreatureIds)
                if (brief.alerts.isNotEmpty()) {
                    initAlertToast = brief.alerts.first()
                }
            }

            if (offlineDeadIds.isNotEmpty()) {
                repo.creatureDao.deleteByIds(offlineDeadIds)
            }
            if (initAlertToast == null && c.isEmpty()) {
                initAlertToast = "Mütevazı dükkanın hazır! 220 Altınla Toptancıdan ilk kuşunu veya balığını al."
            }

            val trNow = TurkeyClock.snapshot(nowMs)
            p = p.copy(
                timeOfDay = trNow.timeOfDay,
                lastTurkeyDateKey = p.lastTurkeyDateKey.ifBlank { trNow.dateKey }
            )

            val loadedCrates = decodeCrates(p.pendingCratesJson)
            val loadedCases = decodeEscapedCases(p.escapedCasesJson)
            val loadedShipments = WorldActivitiesCatalog.decodeShipments(p.intlShipmentsJson)
            val loadedBranches = CityAndChainCatalog.decodeBranches(p.chainBranchesJson)
            val restoredPerf = PerfControlSettings(
                graphicsPreset = GraphicsPreset.fromId(p.graphicsPreset),
                targetFps = TargetFpsOption.fromInt(p.targetFps).fps,
                drawDistanceMul = p.drawDistanceMul.coerceIn(0.6f, 1.5f),
                steerSensitivity = p.steerSensitivity.coerceIn(0.5f, 2.0f),
                tiltSteering = p.tiltSteering,
                weatherAutoCycle = p.weatherAutoCycle
            )
            val restoredHudLayout = HudLayoutCodec.decode(p.hudLayoutJson)
            val restoredWeather = DynamicWeatherType.fromId(p.weather)
            val restoredRelics = WorldExpansionEngine.parseCsvSet(p.collectedRelicsCsv)
            val restoredTrophies = WorldExpansionEngine.parseCsvSet(p.trophiesCsv)
            val ownedCombos = c.map { WorldExpansionEngine.comboKey(it.kind, it.speciesId, it.morphOrVariantId) }
            val restoredCombos = WorldExpansionEngine.parseCsvSet(p.discoveredCombosCsv) + ownedCombos
            val restoredAuctions = MegaContentCatalog.decodeAuctionLots(p.auctionLotsJson).ifEmpty {
                MegaContentCatalog.generateDailyAuctionLots(p.dayCount)
            }
            val restoredGoverned = CosmicAndNationCatalog.decodeGovernedCountries(p.governedCountriesJson)
            val restoredInterworld = CosmicAndNationCatalog.decodeInterworldShipments(p.interworldShipmentsJson)
            val restoredDecrees = p.activeDecreesCsv.split(",")
                .mapNotNull { runCatching { PresidentialDecree.valueOf(it.trim()) }.getOrNull() }
                .toSet()
            val restoredCosmicStocks = CosmicAndNationCatalog.parseCosmicStocks(p.cosmicStocksCsv)
            val restoredFeedStocks = FeedCatalog.parseFeedStock(p.feedStockCsv).toMutableMap().apply {
                val syncedMillet = maxOf(this["bird_golden_millet"] ?: 0, p.milletCount)
                if (syncedMillet > 0) this["bird_golden_millet"] = syncedMillet
            }
            val restoredBirdFeed = FeedCatalog.resolveForBird(p.activeBirdFeedId).id
            val restoredFishFeed = FeedCatalog.resolveForFish(p.activeFishFeedId).id
            val restoredDiscoveredFeeds = FeedCatalog.parseDiscoveredIds(p.usedFeedIdsCsv) + restoredFeedStocks.keys
            val restoredBillboards = EmpireAndAdventureCatalog.parseCsvSet(p.billboardsCsv)
            val restoredVillaUpgrades = EmpireAndAdventureCatalog.parseCsvSet(p.villaUpgradesCsv)
            val restoredTuning = EmpireAndAdventureCatalog.parseCsvSet(p.tuningUpgradesCsv)
            val restoredGadgets = EmpireAndAdventureCatalog.parseCsvSet(p.gadgetsCsv)
            val restoredReptiles = EmpireAndAdventureCatalog.parseCsvSet(p.ownedReptilesCsv)
            val restoredCompanions = EmpireAndAdventureCatalog.parseCsvSet(p.ownedCompanionsCsv)
            val restoredCompanionDef = EmpireAndAdventureCatalog.companionById(p.activeCompanionId)
            val restoredCombatLoadout = CombatStateCodec.decode(p.combatStateJson)
            val restoredExtraSimRaw = com.example.game.model.ExtraSimCodec.decode(p.extraSimJson)
            val seenCsvSet = restoredExtraSimRaw.seenCutscenesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
            val firstLaunchCutscene = if ("grand_opening" !in seenCsvSet && c.isEmpty()) {
                seenCsvSet += "grand_opening"
                com.example.game.model.CutsceneCatalog.byId("grand_opening")?.let {
                    com.example.game.model.ActiveCutsceneState(def = it, elapsedSec = 0f)
                }
            } else null
            val restoredExtraSim = restoredExtraSimRaw.copy(seenCutscenesCsv = seenCsvSet.joinToString(","))
            val codeCrate = loadedCrates.firstOrNull { it.needsCourierCode }
            val restoredCourier = if (codeCrate != null) {
                CourierProfile(
                    id = "cour_restore",
                    courierName = "Kurye Emre",
                    worldX = 4.8f,
                    worldZ = -0.5f,
                    phase = CourierPhase.WAITING_CODE,
                    expectedCode = codeCrate.deliveryCode,
                    cratesCount = loadedCrates.size,
                    summaryLabel = codeCrate.label
                )
            } else null

            val initialRating = computeShopRating(h, c)
            mutateState(syncHud = true) {
                it.copy(
                    isReady = true,
                    player = p,
                    habitats = h,
                    creatures = c,
                    eggs = e,
                    tiles = loaded.tiles.associateBy { tile -> tile.key },
                    selectedHabitatId = h.firstOrNull()?.id,
                    shopRating = initialRating,
                    unboxedCrates = loadedCrates,
                    activeCourier = restoredCourier,
                    escapedThiefCases = loadedCases,
                    activeShipments = loadedShipments,
                    chainBranches = loadedBranches,
                    availableCargoContracts = buildCityCargoContracts(p.dayCount, p.cityDeliveriesDone, p.currentCityId),
                    activeCustomer = if (p.shopOpen) spawnCustomer(p, c, initialRating) else null,
                    toastMessage = initAlertToast,
                    urgentCareCount = countUrgentCare(h),
                    vetAlertCount = countVetAlerts(c),
                    perfSettings = restoredPerf,
                    hudLayout = restoredHudLayout,
                    dynamicWeather = restoredWeather,
                    auctionLots = restoredAuctions,
                    collectedRelics = restoredRelics,
                    earnedTrophies = restoredTrophies,
                    discoveredCombos = restoredCombos,
                    governedCountries = restoredGoverned,
                    interworldShipments = restoredInterworld,
                    activeDecrees = restoredDecrees,
                    cosmicStocks = restoredCosmicStocks,
                    feedStocks = restoredFeedStocks,
                    activeBirdFeedId = restoredBirdFeed,
                    activeFishFeedId = restoredFishFeed,
                    discoveredFeedIds = restoredDiscoveredFeeds,
                    empireName = p.empireName.ifBlank { "Altın Kanat İmparatorluğu" },
                    empireFlagId = p.empireFlagId.ifBlank { "flag_crescent_gold" },
                    empireCurrencyName = p.empireCurrencyName.ifBlank { "Altın" },
                    ownedBillboards = restoredBillboards,
                    villaOwned = p.villaOwned,
                    ownedVillaUpgrades = restoredVillaUpgrades,
                    ownedTuningParts = restoredTuning,
                    activeNeonColorId = p.activeNeonColorId.ifBlank { "none" },
                    customPlateText = p.plateText.ifBlank { "TR-01" },
                    ownedGadgets = restoredGadgets,
                    jetpackEnabled = p.jetpackEnabled,
                    activeCompanionId = p.activeCompanionId,
                    activeCompanion = restoredCompanionDef,
                    ownedReptiles = restoredReptiles,
                    ownedCompanions = restoredCompanions,
                    storyMissionIndex = p.storyMissionIndex.coerceIn(0, EmpireAndAdventureCatalog.storyMissions.lastIndex),
                    storyProgress = p.storyProgress,
                    zooTicketsLevel = p.zooTicketsLevel.coerceAtLeast(1),
                    zooTicketBankGold = p.zooTicketBankGold.coerceAtLeast(0),
                    moonCrystals = p.moonCrystals.coerceAtLeast(0),
                    treasureChestsOpened = p.treasureChestsOpened.coerceAtLeast(0),
                    combatLoadout = restoredCombatLoadout,
                    extraSim = restoredExtraSim,
                    activeCutscene = firstLaunchCutscene,
                    fishingSession = com.example.game.model.FishingSessionState(bestWeightKg = restoredExtraSim.bestFishWeightKg)
                )
            }
            onlineRepo.prefetchDefaults(c.map { it.speciesId }.distinct())
            viewModelScope.launch {
                onlineRepo.speciesInfoMap.collect { map ->
                    mutateState(syncHud = true) { it.copy(onlineSpecies = map) }
                }
            }
            viewModelScope.launch {
                onlineRepo.liveWeather.collect { w ->
                    if (w != null) {
                        mutateState(syncHud = true) {
                            it.copy(
                                liveWeather = w,
                                player = it.player.copy(weather = w.weatherCode)
                            )
                        }
                    }
                }
            }
            viewModelScope.launch {
                onlineRepo.dailyNatureCard.collect { card ->
                    if (card != null) {
                        mutateState(syncHud = true) { it.copy(dailyNatureCard = card) }
                    }
                }
            }
            startLoops()
            viewModelScope.launch {
                delay(1200L)
                checkForAppUpdate(manual = false)
            }
        }
    }

    fun loadOnlineSpeciesInfo(speciesId: String) {
        onlineRepo.requestSpeciesInfo(speciesId)
    }

    fun refreshOnlineShowcase() {
        soundEngine.playUiPop()
        onlineRepo.refreshOnlineShowcase()
    }

    private fun startLoops() {
        viewModelScope.launch(Dispatchers.Default) {
            var lastNano = System.nanoTime()
            while (true) {
                val fpsCap = liveRenderState.perfSettings.targetFps
                val sleepMs = when {
                    fpsCap <= 32 -> 32L
                    fpsCap <= 48 -> 21L
                    else -> 16L
                }
                delay(sleepMs)
                val nowNano = System.nanoTime()
                val dt = ((nowNano - lastNano) / 1_000_000_000f).coerceIn(0.005f, 0.045f)
                lastNano = nowNano
                stepSimulationFrame(dt)
            }
        }
    }

    private fun stepSimulationFrame(dt: Float) {
        val s = liveRenderState
        if (s.isReady) {
            // 0. Step shared live city traffic & active cinematic camera rail
            com.example.game.model.CityTrafficManager.stepTraffic(
                simTimeSec = s.simTimeSec,
                dt = dt,
                trafficScale = s.perfSettings.graphicsPreset.trafficScale
            )
            val curCutscene = s.activeCutscene
            if (curCutscene != null) {
                val nextElapsed = curCutscene.elapsedSec + dt
                val finished = nextElapsed >= curCutscene.def.totalDurationSec
                val nextCut = if (finished) null else curCutscene.copy(elapsedSec = nextElapsed)
                val nextState = mutateState(syncHud = false, syncCollections = false) { cur ->
                    cur.copy(
                        activeCutscene = nextCut,
                        simTimeSec = cur.simTimeSec + dt,
                        toastMessage = if (finished) "${curCutscene.def.title} tamamlandı!" else cur.toastMessage
                    )
                }
                hudAccumulator += dt
                if (finished || hudAccumulator >= 0.08f) {
                    hudAccumulator = 0f
                    _uiState.value = nextState
                }
                return
            }

            // 1. 1st-Person Grounded Walking / Dedicated Vehicle Driving & Flight Physics + Collision + Knockback
            var px = s.playerX
                var pz = s.playerZ
                var floorY = s.playerFloorY
                var yaw = s.yawDeg
                var activeVehicle = s.player.activeVehicle
                var parkedVehicleType = s.player.parkedVehicleType
                var parkedVehicleX = s.player.parkedVehicleX
                var parkedVehicleZ = s.player.parkedVehicleZ
                var vehicleToast: String? = null
                var nextCamShake = (s.cameraShake - dt * 1.45f).coerceAtLeast(0f)
                var nextStumbleSec = (s.stumbleTimerSec - dt).coerceAtLeast(0f)
                var trafficGoldPenalty = 0
                if (trafficHitCooldownSec > 0f) {
                    trafficHitCooldownSec = (trafficHitCooldownSec - dt).coerceAtLeast(0f)
                }
                if (cityArrivalCooldownSec > 0f) {
                    cityArrivalCooldownSec = (cityArrivalCooldownSec - dt).coerceAtLeast(0f)
                }

                val isMounted = activeVehicle != VehicleType.NONE
                val isBoatOnly = isMounted && activeVehicle.isWatercraft && !activeVehicle.isAircraft && activeVehicle.styleTag != "ATV"
                val isAmphibian = activeVehicle == VehicleType.AMPHIBIAN_BUGGY
                val weatherFx = s.dynamicWeather
                val steerSens = if (isMounted) s.perfSettings.steerSensitivity.coerceIn(0.5f, 2.0f) else 1.0f
                val rawSteerNow = if (abs(vehicleSteerInput) > 0.04f) vehicleSteerInput else moveStickX
                val steerNow = (rawSteerNow * steerSens).coerceIn(-1.25f, 1.25f)
                val throttleNow = if (abs(vehicleThrottleInput) > 0.04f) vehicleThrottleInput else moveStickY
                val hasInput = if (isMounted) {
                    abs(steerNow) > 0.04f || abs(throttleNow) > 0.04f
                } else {
                    abs(moveStickX) > 0.05f || abs(moveStickY) > 0.05f
                }
                val tuningSpeedBonusPct = if (isMounted && s.ownedTuningParts.isNotEmpty()) {
                    var sumPct = 0
                    for (partId in s.ownedTuningParts) {
                        sumPct += EmpireAndAdventureCatalog.tuningPartById(partId)?.speedBonusPct ?: 0
                    }
                    sumPct
                } else 0
                val isJetpackFlying = !isMounted && s.jetpackEnabled && s.jetpackActive
                val isOnMoonBase = px in 165f..225f && pz in 60f..115f
                val maxSpeed = when {
                    isMounted -> {
                        val base = if (s.isSprinting) activeVehicle.speedMps + 3.2f else activeVehicle.speedMps
                        base * (1f + tuningSpeedBonusPct / 100f)
                    }
                    isJetpackFlying -> if (s.isSprinting) 15.8f else 12.2f
                    isOnMoonBase -> if (s.isSprinting) 8.4f else 5.8f
                    s.isSprinting -> 7.6f
                    else -> 4.9f
                }

                if (dismountConfirmTimer > 0f) {
                    dismountConfirmTimer = (dismountConfirmTimer - dt).coerceAtLeast(0f)
                }
                if (vehicleImpactTimer > 0f) {
                    vehicleImpactTimer = (vehicleImpactTimer - dt).coerceAtLeast(0f)
                }

                val onPaved = isOnPavedRoad(px, pz)
                val offRoadDrag = if (isMounted && !activeVehicle.isAircraft && !isBoatOnly && !onPaved && activeVehicle.styleTag != "ATV") {
                    0.86f * (0.90f + weatherFx.roadGripMul * 0.10f)
                } else 1.0f

                if (isMounted) {
                    val steerSmoothRate = if (activeVehicle.isAircraft) 5.5f else if (isBoatOnly) 6.0f else 9.5f
                    smoothSteerNorm += (steerNow.coerceIn(-1f, 1f) - smoothSteerNorm) * (dt * steerSmoothRate).coerceIn(0.08f, 0.50f)
                    val effectiveMaxSpeed = maxSpeed * offRoadDrag
                    val targetSpeed = when {
                        throttleNow > 0.04f -> throttleNow * effectiveMaxSpeed
                        throttleNow < -0.04f -> throttleNow * (effectiveMaxSpeed * 0.42f)
                        else -> 0f
                    }
                    var accelBias = 0f
                    if (abs(throttleNow) > 0.04f) {
                        val isBraking = (signedVehicleSpeed > 0.4f && throttleNow < -0.04f) ||
                            (signedVehicleSpeed < -0.4f && throttleNow > 0.04f)
                        val speedFrac = (abs(signedVehicleSpeed) / effectiveMaxSpeed.coerceAtLeast(1f)).coerceIn(0f, 1.2f)
                        val gripAccelMul = if (!activeVehicle.isAircraft && !isBoatOnly) weatherFx.roadGripMul.coerceIn(0.45f, 1.0f) else 1.0f
                        val accelRate = when {
                            isBraking -> if (activeVehicle.isAircraft) 4.2f else 11.5f * gripAccelMul
                            activeVehicle.isAircraft -> 4.6f
                            isBoatOnly -> 3.8f
                            else -> (6.8f - speedFrac * 2.6f).coerceAtLeast(2.8f) * gripAccelMul
                        }
                        val prevSpd = signedVehicleSpeed
                        signedVehicleSpeed += (targetSpeed - signedVehicleSpeed) * (dt * accelRate).coerceIn(0.05f, 0.60f)
                        accelBias = ((signedVehicleSpeed - prevSpd) / dt.coerceAtLeast(0.01f)).coerceIn(-18f, 18f)
                    } else {
                        val coastRate = if (activeVehicle.isAircraft) 0.85f else if (isBoatOnly) 1.35f else 2.25f * weatherFx.roadGripMul.coerceIn(0.55f, 1.0f)
                        val coastDamp = kotlin.math.exp(-coastRate * dt).coerceIn(0.45f, 0.995f)
                        signedVehicleSpeed *= coastDamp
                        if (abs(signedVehicleSpeed) < 0.08f) signedVehicleSpeed = 0f
                    }

                    if (abs(steerNow) > 0.04f) {
                        val baseTurnRate = when {
                            activeVehicle.isAircraft -> 54f
                            activeVehicle.isWatercraft -> 52f
                            activeVehicle.styleTag == "SUPERCAR" || activeVehicle.styleTag == "SPORT" -> 82f
                            activeVehicle.styleTag in BIKE_MOTO_ATV_STYLES -> 90f
                            activeVehicle.styleTag == "TRUCK" -> 54f
                            else -> 70f
                        }
                        val turnAuthority = when {
                            activeVehicle.isAircraft -> 0.55f + 0.45f * (abs(signedVehicleSpeed) / maxSpeed.coerceAtLeast(1f)).coerceIn(0f, 1f)
                            activeVehicle.isWatercraft -> 0.35f + 0.65f * (abs(signedVehicleSpeed) / maxSpeed.coerceAtLeast(1f)).coerceIn(0f, 1f)
                            else -> {
                                val crawlAuthority = (abs(signedVehicleSpeed) / 3.8f).coerceIn(0.08f, 1.0f)
                                val highSpeedTrim = 1.0f - (abs(signedVehicleSpeed) / (maxSpeed * 1.8f).coerceAtLeast(1f)).coerceIn(0f, 0.25f)
                                (crawlAuthority * highSpeedTrim).coerceIn(0.08f, 1.0f)
                            }
                        }
                        val reverseDir = if (signedVehicleSpeed < -0.6f) -1f else 1f
                        yaw = (yaw + steerNow * reverseDir * baseTurnRate * turnAuthority * dt) % 360f
                    }

                    val yawRad = Math.toRadians(yaw.toDouble())
                    val fwdX = sin(yawRad).toFloat()
                    val fwdZ = -cos(yawRad).toFloat()
                    val rightX = cos(yawRad).toFloat()
                    val rightZ = sin(yawRad).toFloat()

                    if (activeVehicle.isAircraft) {
                        // Weather-driven crosswind drift + aerodynamic momentum
                        val windScale = 0.45f + weatherFx.windStrength * 0.55f
                        val windX = sin(s.simTimeSec * 0.45f) * windScale
                        val windZ = cos(s.simTimeSec * 0.37f) * windScale
                        val targetVx = fwdX * signedVehicleSpeed + windX
                        val targetVz = fwdZ * signedVehicleSpeed + windZ
                        val aeroBlend = (dt * 4.5f).coerceIn(0.06f, 0.45f)
                        velX += (targetVx - velX) * aeroBlend
                        velZ += (targetVz - velZ) * aeroBlend
                    } else {
                        // Real 2D tire/hull grip modulated by dynamic weather grip (rain/snow drift!)
                        val curFwd = velX * fwdX + velZ * fwdZ
                        val curLat = velX * rightX + velZ * rightZ
                        val nextFwd = curFwd + (signedVehicleSpeed - curFwd) * (dt * 12f).coerceIn(0.15f, 0.85f)
                        val gripDampRate = when {
                            isBoatOnly -> 2.8f
                            onPaved -> 9.8f * weatherFx.roadGripMul.coerceIn(0.38f, 1.0f)
                            else -> 5.2f * weatherFx.roadGripMul.coerceIn(0.35f, 1.0f)
                        }
                        val nextLat = curLat * kotlin.math.exp(-gripDampRate * dt).coerceIn(0.35f, 0.98f)
                        velX = fwdX * nextFwd + rightX * nextLat
                        velZ = fwdZ * nextFwd + rightZ * nextLat
                    }

                    // Advance tire spin degrees smoothly
                    wheelSpinDeg = (wheelSpinDeg + signedVehicleSpeed * 115f * dt) % 360f

                    // Dynamic realistic bank roll & suspension pitch modulated by waves & wind
                    val spdRatio = (abs(signedVehicleSpeed) / maxSpeed.coerceAtLeast(1f)).coerceIn(0f, 1.25f)
                    val waveScale = weatherFx.waveAmpMul
                    val targetRoll = when {
                        activeVehicle.isAircraft -> -smoothSteerNorm * (9f + 11f * spdRatio) + sin(s.simTimeSec * 1.4f) * (0.9f + weatherFx.windStrength * 0.7f)
                        isBoatOnly -> -smoothSteerNorm * 6.5f * spdRatio + sin(s.simTimeSec * 2.1f) * (2.2f * waveScale)
                        activeVehicle.styleTag in BIKE_MOTO_STYLES -> -smoothSteerNorm * 11f * spdRatio
                        else -> smoothSteerNorm * 4.2f * spdRatio
                    }
                    val climbDelta = ((activeVehicle.flightAltitude + s.flightAltitudeAdjust) - floorY).coerceIn(-6f, 6f)
                    val targetPitch = when {
                        activeVehicle.isAircraft -> (climbDelta * 1.8f + accelBias * 0.35f + sin(s.simTimeSec * 1.9f) * (0.5f + weatherFx.windStrength * 0.35f)).coerceIn(-12f, 12f)
                        isBoatOnly -> (spdRatio * 3.8f + sin(s.simTimeSec * 2.5f) * (1.2f * waveScale)).coerceIn(-6f, 8f)
                        else -> (accelBias * 0.24f).coerceIn(-4.2f, 4.2f)
                    }
                    vehicleRollDeg += (targetRoll - vehicleRollDeg) * (dt * 6.5f).coerceIn(0.08f, 0.45f)
                    vehiclePitchDeg += (targetPitch - vehiclePitchDeg) * (dt * 7.5f).coerceIn(0.08f, 0.50f)
                } else {
                    signedVehicleSpeed = 0f
                    smoothSteerNorm *= kotlin.math.exp(-12f * dt).coerceIn(0.2f, 0.9f)
                    vehicleRollDeg *= kotlin.math.exp(-10f * dt).coerceIn(0.2f, 0.9f)
                    vehiclePitchDeg *= kotlin.math.exp(-10f * dt).coerceIn(0.2f, 0.9f)
                    if (hasInput) {
                        val yawRad = Math.toRadians(yaw.toDouble())
                        val fwdX = sin(yawRad).toFloat()
                        val fwdZ = -cos(yawRad).toFloat()
                        val rightX = cos(yawRad).toFloat()
                        val rightZ = sin(yawRad).toFloat()
                        val targetVx = (fwdX * moveStickY + rightX * moveStickX) * maxSpeed
                        val targetVz = (fwdZ * moveStickY + rightZ * moveStickX) * maxSpeed
                        val accel = (dt * 16f).coerceIn(0.15f, 0.65f)
                        velX += (targetVx - velX) * accel
                        velZ += (targetVz - velZ) * accel
                    } else {
                        val damp = kotlin.math.exp(-16f * dt).coerceIn(0.2f, 0.9f)
                        velX *= damp
                        velZ *= damp
                    }
                }

                val speedNow = hypot(velX, velZ)
                var bobY = 0f
                var swayX = 0f
                if (speedNow > 0.14f) {
                    val activeCityId = s.player.currentCityId
                    val moveDist = speedNow * dt
                    if (activeVehicle.isAircraft) {
                        val subSteps = kotlin.math.ceil((moveDist / 0.75f).toDouble()).toInt().coerceIn(1, 6)
                        val stepDx = (velX * dt) / subSteps
                        val stepDz = (velZ * dt) / subSteps
                        for (stIdx in 0 until subSteps) {
                            val candX = (px + stepDx).coerceIn(-1250f, 1250f)
                            if (isAircraftAirspaceClear(candX, pz, floorY, activeCityId)) {
                                px = candX
                            } else {
                                velX = -velX * 0.25f
                                signedVehicleSpeed *= 0.65f
                            }
                            val candZ = (pz + stepDz).coerceIn(-360f, 1080f)
                            if (isAircraftAirspaceClear(px, candZ, floorY, activeCityId)) {
                                pz = candZ
                            } else {
                                velZ = -velZ * 0.25f
                                signedVehicleSpeed *= 0.65f
                            }
                        }
                    } else if (isBoatOnly) {
                        val subSteps = kotlin.math.ceil((moveDist / 0.45f).toDouble()).toInt().coerceIn(1, 8)
                        val stepDx = (velX * dt) / subSteps
                        val stepDz = (velZ * dt) / subSteps
                        var movedAny = false
                        for (stIdx in 0 until subSteps) {
                            val clampedX = (px + stepDx).coerceIn(-1250f, 1250f)
                            if (isWaterNavigable(clampedX, pz)) {
                                px = clampedX
                                movedAny = true
                            } else {
                                velX = -velX * 0.25f
                            }
                            val clampedZ = (pz + stepDz).coerceIn(-360f, 1080f)
                            if (isWaterNavigable(px, clampedZ)) {
                                pz = clampedZ
                                movedAny = true
                            } else {
                                velZ = -velZ * 0.25f
                            }
                        }
                        if (!movedAny && abs(signedVehicleSpeed) > 1.5f) {
                            signedVehicleSpeed *= -0.18f
                            vehicleImpactTimer = 0.22f
                        }
                    } else if (isAmphibian) {
                        val subSteps = kotlin.math.ceil((moveDist / 0.30f).toDouble()).toInt().coerceIn(1, 10)
                        val stepDx = (velX * dt) / subSteps
                        val stepDz = (velZ * dt) / subSteps
                        var movedAny = false
                        for (stIdx in 0 until subSteps) {
                            val clampedX = (px + stepDx).coerceIn(-1250f, 1250f)
                            if (isWalkableWithMargin(clampedX, pz, floorY, s.habitats, margin = 0.56f, cityId = activeCityId) ||
                                isWaterNavigable(clampedX, pz)
                            ) {
                                px = clampedX
                                movedAny = true
                            } else {
                                velX = -velX * 0.25f
                            }
                            val clampedZ = (pz + stepDz).coerceIn(-360f, 1080f)
                            if (isWalkableWithMargin(px, clampedZ, floorY, s.habitats, margin = 0.56f, cityId = activeCityId) ||
                                isWaterNavigable(px, clampedZ)
                            ) {
                                pz = clampedZ
                                movedAny = true
                            } else {
                                velZ = -velZ * 0.25f
                            }
                        }
                        if (!movedAny && abs(signedVehicleSpeed) > 1.5f) {
                            signedVehicleSpeed *= -0.18f
                            vehicleImpactTimer = 0.22f
                        }
                    } else if (isJetpackFlying) {
                        val subSteps = kotlin.math.ceil((moveDist / 0.55f).toDouble()).toInt().coerceIn(1, 6)
                        val stepDx = (velX * dt) / subSteps
                        val stepDz = (velZ * dt) / subSteps
                        for (stIdx in 0 until subSteps) {
                            val candX = (px + stepDx).coerceIn(-1250f, 1250f)
                            if (isAircraftAirspaceClear(candX, pz, floorY, activeCityId)) {
                                px = candX
                            } else {
                                velX = 0f
                            }
                            val candZ = (pz + stepDz).coerceIn(-360f, 1080f)
                            if (isAircraftAirspaceClear(px, candZ, floorY, activeCityId)) {
                                pz = candZ
                            } else {
                                velZ = 0f
                            }
                        }
                    } else {
                        val allowSwim = !isMounted
                        val margin = when {
                            !isMounted -> 0.26f
                            activeVehicle.styleTag in FOUR_WHEEL_STYLES -> 0.72f
                            else -> 0.42f
                        }
                        if (!isWalkableWithMargin(px, pz, floorY, s.habitats, margin = margin, cityId = activeCityId) &&
                            !(allowSwim && isWaterNavigable(px, pz))
                        ) {
                            val unstuck = resolveClosestWalkable(px, pz, floorY, s.habitats, margin = margin, cityId = activeCityId)
                            px = unstuck.first
                            pz = unstuck.second
                        }
                        val subSteps = kotlin.math.ceil((moveDist / 0.24f).toDouble()).toInt().coerceIn(1, 12)
                        val stepDx = (velX * dt) / subSteps
                        val stepDz = (velZ * dt) / subSteps
                        var movedAny = false
                        for (stIdx in 0 until subSteps) {
                            val candX = (px + stepDx).coerceIn(-1250f, 1250f)
                            if (isWalkableWithMargin(candX, pz, floorY, s.habitats, margin = margin, cityId = activeCityId) ||
                                (allowSwim && isWaterNavigable(candX, pz))
                            ) {
                                px = candX
                                movedAny = true
                            } else {
                                velX = if (isMounted) -velX * 0.24f else 0f
                            }
                            val candZ = (pz + stepDz).coerceIn(-360f, 1080f)
                            if (isWalkableWithMargin(px, candZ, floorY, s.habitats, margin = margin, cityId = activeCityId) ||
                                (allowSwim && isWaterNavigable(px, candZ))
                            ) {
                                pz = candZ
                                movedAny = true
                            } else {
                                velZ = if (isMounted) -velZ * 0.24f else 0f
                            }
                        }
                        if (isMounted && !movedAny) {
                            if (abs(signedVehicleSpeed) > 4.5f) {
                                vehicleImpactTimer = 0.28f
                                soundEngine.playUiPop()
                            }
                            signedVehicleSpeed *= -0.20f
                        }
                    }

                    if (isMounted) {
                        val spdFactor = (speedNow / maxSpeed.coerceAtLeast(1f)).coerceIn(0.1f, 1.3f)
                        val impactJolt = if (vehicleImpactTimer > 0f) sin(s.simTimeSec * 48f) * 0.055f else 0f
                        val surfaceAmp = when {
                            activeVehicle.isAircraft -> 0.032f * spdFactor
                            activeVehicle.isWatercraft -> 0.058f
                            onPaved -> 0.011f * spdFactor
                            else -> 0.029f * spdFactor
                        }
                        val waveFreq = if (activeVehicle.isAircraft) 3.2f else if (activeVehicle.isWatercraft) 3.1f else if (onPaved) 24f else 31f
                        bobY = sin(s.simTimeSec * waveFreq) * surfaceAmp +
                            cos(s.simTimeSec * (waveFreq * 0.57f)) * (surfaceAmp * 0.45f) + impactJolt
                        swayX = smoothSteerNorm * (if (activeVehicle.isAircraft) 0.035f else 0.022f)
                    } else if (isJetpackFlying) {
                        bobY = sin(s.simTimeSec * 3.8f) * 0.055f
                        swayX = moveStickX * 0.03f
                    } else {
                        walkPhase += dt * (if (s.isSprinting) 13.5f else 9.8f) * (speedNow / maxSpeed).coerceIn(0.4f, 1.15f)
                        val moonHopAmp = if (isOnMoonBase) 0.085f else if (s.isSprinting) 0.045f else 0.030f
                        bobY = sin(walkPhase) * moonHopAmp
                        swayX = cos(walkPhase * 0.5f) * 0.016f
                        val stepHalf = (walkPhase / PI).toInt()
                        if (stepHalf != lastStepHalf) {
                            lastStepHalf = stepHalf
                            val onBalcony = floorY >= 2.2f && pz > 2.0f
                            val surf = when {
                                isWaterNavigable(px, pz) && !isArchitectureWalkable(px, pz, floorY, s.player.currentCityId) -> "WATER"
                                onPaved -> "ASPHALT"
                                s.activeZone == WorldZone.PIER || floorY >= 2.2f -> "WOOD"
                                px > 14f || px < -10f || pz > 3f -> "GRASS"
                                else -> "TILE"
                            }
                            soundEngine.playFootstep(
                                outdoor = onBalcony || (floorY < 2.2f && (pz > 2.2f || px > 14f || px < -10f)),
                                surfaceKind = surf
                            )
                        }
                    }
                } else {
                    walkPhase = 0f
                    val idleAmp = if (isJetpackFlying) 0.065f else if (activeVehicle.isWatercraft && !activeVehicle.isAircraft) 0.040f else if (isMounted) 0.004f else 0.007f
                    bobY = sin(s.simTimeSec * 2.1f) * idleAmp
                    swayX = if (isMounted) smoothSteerNorm * 0.010f else 0f
                    if (!activeVehicle.isAircraft && !isJetpackFlying && !isBoatOnly) {
                        val idleMargin = if (!isMounted) 0.26f else if (activeVehicle.styleTag in FOUR_WHEEL_STYLES) 0.72f else 0.42f
                        if (!isWalkableWithMargin(px, pz, floorY, s.habitats, margin = idleMargin, cityId = s.player.currentCityId) &&
                            !(!isMounted && isWaterNavigable(px, pz))
                        ) {
                            val unstuck = resolveClosestWalkable(px, pz, floorY, s.habitats, margin = idleMargin, cityId = s.player.currentCityId)
                            px = unstuck.first
                            pz = unstuck.second
                        }
                    }
                }

                // 1B. Moving City Traffic Collision & Physics Knockback Impulse
                if (trafficHitCooldownSec <= 0f && s.player.currentCityId == "MERKEZ") {
                    val colMargin = if (isMounted) 0.85f else 0.36f
                    val impact = com.example.game.model.CityTrafficManager.checkPlayerCollision(
                        px = px,
                        pz = pz,
                        floorY = floorY,
                        isFlying = activeVehicle.isAircraft || isJetpackFlying,
                        playerMargin = colMargin
                    )
                    if (impact.hit) {
                        trafficHitCooldownSec = 1.65f
                        knockVx = impact.knockVx
                        knockVz = impact.knockVz
                        nextCamShake = 0.62f
                        nextStumbleSec = 1.15f
                        soundEngine.playCarCrashAndScreech()
                        particles.spawnBurst3D(px, floorY + 0.9f, pz, 16, Color(0xFFFFB300), kind = 4)
                        if (isMounted && activeVehicle.styleTag in BIKE_MOTO_ATV_STYLES) {
                            parkedVehicleType = activeVehicle
                            parkedVehicleX = px
                            parkedVehicleZ = pz
                            activeVehicle = VehicleType.NONE
                            signedVehicleSpeed = 0f
                        } else if (isMounted) {
                            signedVehicleSpeed = -signedVehicleSpeed * 0.35f
                        }
                        if (s.extraSim.hasInsurancePolicy) {
                            vehicleToast = "ÇARPIŞMA! ${impact.vehicleTitle} çarptı — Trafik sigortan hasarı karşıladı!"
                        } else {
                            trafficGoldPenalty = minOf(s.player.gold, 25)
                            vehicleToast = "ÇARPIŞMA! ${impact.vehicleTitle} seni savurdu!" +
                                if (trafficGoldPenalty > 0) " (-$trafficGoldPenalty Altın hasar)" else ""
                        }
                    }
                }
                if (abs(knockVx) > 0.08f || abs(knockVz) > 0.08f) {
                    val kMargin = if (isMounted) 0.52f else 0.26f
                    val kCandX = (px + knockVx * dt).coerceIn(-1250f, 1250f)
                    if (isWalkableWithMargin(kCandX, pz, floorY, s.habitats, margin = kMargin, cityId = s.player.currentCityId) ||
                        isWaterNavigable(kCandX, pz)
                    ) {
                        px = kCandX
                    } else {
                        knockVx = -knockVx * 0.35f
                    }
                    val kCandZ = (pz + knockVz * dt).coerceIn(-360f, 1080f)
                    if (isWalkableWithMargin(px, kCandZ, floorY, s.habitats, margin = kMargin, cityId = s.player.currentCityId) ||
                        isWaterNavigable(px, kCandZ)
                    ) {
                        pz = kCandZ
                    } else {
                        knockVz = -knockVz * 0.35f
                    }
                    val kDecay = kotlin.math.exp(-4.6f * dt).coerceIn(0.3f, 0.98f)
                    knockVx *= kDecay
                    knockVz *= kDecay
                } else {
                    knockVx = 0f
                    knockVz = 0f
                }

                if (isJetpackFlying) {
                    jetpackExhaustAcc += dt
                    if (jetpackExhaustAcc >= 0.09f) {
                        jetpackExhaustAcc = 0f
                        particles.spawnBurst3D(px, floorY + 0.5f, pz, 2, Color(0xFF00E5FF), kind = 0)
                    }
                }

                val onSeaSurface = isWaterNavigable(px, pz) && !isArchitectureWalkable(px, pz, floorY, s.player.currentCityId)
                val onStairsBand = px in 8.40f..12.85f && pz in 0.16f..1.76f
                val targetFloorY = if (activeVehicle.isAircraft) {
                    (activeVehicle.flightAltitude + s.flightAltitudeAdjust).coerceIn(0.45f, 36.0f)
                } else if (isJetpackFlying) {
                    (5.2f + s.flightAltitudeAdjust).coerceIn(1.2f, 26.0f)
                } else if (isBoatOnly || (onSeaSurface && isAmphibian)) {
                    -0.14f + sin(s.simTimeSec * 2.2f) * 0.045f
                } else if (!isMounted && onSeaSurface) {
                    -0.55f + sin(s.simTimeSec * 2.4f) * 0.05f
                } else if (onStairsBand) {
                    val sy = stairSurfaceY(px)
                    if (abs(floorY - sy) <= 1.65f) sy else floorY
                } else if (floorY >= 2.20f && px <= 13.9f && pz <= 4.4f) {
                    4.13f
                } else if (px in 165f..225f && pz in 60f..115f) {
                    0.25f + if (hasInput) kotlin.math.abs(sin(walkPhase * 0.5f)) * 0.24f else 0f
                } else if (px in 72f..101f && pz in 182f..210f) {
                    0.65f
                } else if (px in 81f..89f && pz in 168f..176f) {
                    0.38f
                } else if (px in 65f..108f && pz in 175f..218f) {
                    0.25f
                } else if ((px in -152f..-98f || px in -92f..-52f) && pz in 14f..44f) {
                    0.20f
                } else {
                    0f
                }
                val floorBlend = if (activeVehicle.isAircraft || isJetpackFlying) 3.8f else if (onStairsBand) 34f else 18f
                floorY += (targetFloorY - floorY) * (dt * floorBlend).coerceIn(0.05f, 1f)
                val isFourWheelCab = activeVehicle.styleTag in FOUR_WHEEL_STYLES
                val py = floorY + when {
                    activeVehicle.isAircraft -> 1.48f
                    isBoatOnly -> 1.45f
                    activeVehicle.styleTag == "SUPERCAR" || activeVehicle.styleTag == "SPORT" -> 1.38f
                    activeVehicle.styleTag == "TRUCK" -> 1.92f
                    isFourWheelCab -> 1.54f
                    else -> 1.64f
                }

                if (toolSwing > 0f) {
                    toolSwing = (toolSwing - dt * 3.8f).coerceAtLeast(0f)
                }

                // 2. Thief 60Hz Movement AI (Can steal Birds/Fish OR proportional Cash)
                var thief = s.activeThief
                if (thief == null && thiefCooldownSec > 0f) {
                    thiefCooldownSec = (thiefCooldownSec - dt).coerceAtLeast(0f)
                }
                var goldDelta = 0
                var thiefToast: String? = null
                var stolenPet: CreatureEntity? = null
                var escapedCreatureIdToDelete: Long? = null
                var clearStash = false
                var escapedNewCase: EscapedThiefCase? = null
                if (thief != null) {
                    val speed = if (s.player.hasSecurityAlarm) 1.50f else 2.15f
                    when (thief.phase) {
                        ThiefPhase.SNEAKING -> {
                            val dx = thief.targetX - thief.worldX
                            val dz = thief.targetZ - thief.worldZ
                            val dist = hypot(dx, dz)
                            val triggerDist = if (thief.isPetThief) 1.15f else 0.70f
                            if (dist < triggerDist) {
                                if (thief.isPetThief) {
                                    val victim = s.creatures.firstOrNull { it.id == thief.targetCreatureId }
                                        ?: s.creatures.firstOrNull { it.habitatId == thief.targetHabitatId }
                                    if (victim != null) {
                                        stolenPet = victim
                                        val kindWord = if (victim.kind == CreatureKind.BIRD) "kuşunu" else "balığını"
                                        thief = thief.copy(
                                            phase = ThiefPhase.FLEEING,
                                            stolenCreatureName = victim.name
                                        )
                                        soundEngine.playThiefAlarm()
                                        thiefToast = "DİKKAT! ${thief.coatColorLabel} giyen hırsız '${victim.name}' $kindWord çalıp ${thief.fleeDirectionLabel} kaçıyor!"
                                    } else {
                                        val stolen = computeCashStealAmount(s.player.gold)
                                        goldDelta = -stolen
                                        thief = thief.copy(
                                            phase = ThiefPhase.FLEEING,
                                            isPetThief = false,
                                            stolenGold = stolen
                                        )
                                        soundEngine.playThiefAlarm()
                                        thiefToast = if (stolen > 0) {
                                            "DİKKAT! ${thief.coatColorLabel} giyen hırsız kasadan $stolen Altın çalıp ${thief.fleeDirectionLabel} kaçıyor!"
                                        } else {
                                            "Hırsız kafeste canlı bulamayıp kaçıyor!"
                                        }
                                    }
                                } else {
                                    val stolen = computeCashStealAmount(s.player.gold)
                                    goldDelta = -stolen
                                    thief = thief.copy(phase = ThiefPhase.FLEEING, stolenGold = stolen)
                                    soundEngine.playThiefAlarm()
                                    thiefToast = if (stolen > 0) {
                                        "DİKKAT! ${thief.coatColorLabel} giyen hırsız kasadan $stolen Altın çalıp ${thief.fleeDirectionLabel} kaçıyor!"
                                    } else {
                                        "Hırsız kasada yeterince para bulamayıp kaçıyor!"
                                    }
                                }
                                } else {
                                    val (wx, wz) = computeThiefNextWaypoint(
                                        phase = ThiefPhase.SNEAKING,
                                        curX = thief.worldX,
                                        curZ = thief.worldZ,
                                        targetX = thief.targetX,
                                        targetZ = thief.targetZ,
                                        escapeX = thief.escapeX,
                                        escapeZ = thief.escapeZ
                                    )
                                    val wdx = wx - thief.worldX
                                    val wdz = wz - thief.worldZ
                                    val wDist = hypot(wdx, wdz).coerceAtLeast(0.01f)
                                    thief = thief.copy(
                                        worldX = thief.worldX + (wdx / wDist) * speed * dt,
                                        worldZ = thief.worldZ + (wdz / wDist) * speed * dt
                                    )
                                }
                        }
                        ThiefPhase.STEALING -> {
                            thief = thief.copy(phase = ThiefPhase.FLEEING)
                        }
                        ThiefPhase.FLEEING -> {
                            val (tx, tz) = computeThiefNextWaypoint(
                                phase = ThiefPhase.FLEEING,
                                curX = thief.worldX,
                                curZ = thief.worldZ,
                                targetX = thief.targetX,
                                targetZ = thief.targetZ,
                                escapeX = thief.escapeX,
                                escapeZ = thief.escapeZ
                            )
                            val dx = tx - thief.worldX
                            val dz = tz - thief.worldZ
                            val dist = hypot(dx, dz)
                            if (thief.worldZ >= 2.2f && hypot(thief.escapeX - thief.worldX, thief.escapeZ - thief.worldZ) < 1.1f) {
                                val stashed = s.stolenCreatureStash
                                if (stashed != null) {
                                    escapedCreatureIdToDelete = stashed.id
                                    clearStash = true
                                    escapedNewCase = EscapedThiefCase(
                                        id = "case_${System.currentTimeMillis()}",
                                        thiefName = thief.name,
                                        stolenGold = thief.stolenGold,
                                        stolenCreatureName = stashed.name,
                                        stolenCreatureKind = stashed.kind,
                                        stolenSpeciesId = stashed.speciesId,
                                        stolenMorphOrVariantId = stashed.morphOrVariantId,
                                        targetHabitatId = stashed.habitatId,
                                        coatColorLabel = thief.coatColorLabel,
                                        accessoryLabel = thief.accessoryLabel,
                                        fleeDirectionLabel = thief.fleeDirectionLabel
                                    )
                                    thiefToast = "Hırsız '${thief.stolenCreatureName}' ile kaçtı! Eşkalini hatırla, Polis Karakolundan şikayetçi ol!"
                                } else if (thief.stolenGold > 0) {
                                    escapedNewCase = EscapedThiefCase(
                                        id = "case_${System.currentTimeMillis()}",
                                        thiefName = thief.name,
                                        stolenGold = thief.stolenGold,
                                        coatColorLabel = thief.coatColorLabel,
                                        accessoryLabel = thief.accessoryLabel,
                                        fleeDirectionLabel = thief.fleeDirectionLabel
                                    )
                                    thiefToast = "Hırsız ${thief.stolenGold} Altın ile kaçtı! Polis Karakoluna bilgi ver, yarısını (%50) geri al!"
                                } else {
                                    thiefToast = "Hırsız eli boş kaçtı!"
                                }
                                thief = null
                                thiefCooldownSec = 105f
                            } else {
                                val stepD = dist.coerceAtLeast(0.01f)
                                thief = thief.copy(
                                    worldX = thief.worldX + (dx / stepD) * speed * 1.08f * dt,
                                    worldZ = thief.worldZ + (dz / stepD) * speed * 1.08f * dt
                                )
                            }
                        }
                    }
                }
                if (escapedCreatureIdToDelete != null) {
                    val delId = escapedCreatureIdToDelete
                    viewModelScope.launch(Dispatchers.IO) {
                        repo.creatureDao.deleteById(delId)
                    }
                }

                // 2a. Courier 60Hz Delivery AI
                var courier = s.activeCourier
                var courierToast: String? = null
                var openCourierModal = false
                if (courier != null) {
                    val cSpeed = 2.35f
                    when (courier.phase) {
                        CourierPhase.WALKING_IN -> {
                            val (aimX, aimZ) = if (courier.worldZ > 2.2f) 6.5f to 1.6f else 4.9f to -0.45f
                            val dx = aimX - courier.worldX
                            val dz = aimZ - courier.worldZ
                            val dist = hypot(dx, dz).coerceAtLeast(0.01f)
                            if (courier.worldZ <= 2.2f && hypot(4.9f - courier.worldX, -0.45f - courier.worldZ) < 0.45f) {
                                val needsCode = s.unboxedCrates.any { it.needsCourierCode }
                                if (needsCode) {
                                    courier = courier.copy(phase = CourierPhase.WAITING_CODE, worldX = 4.9f, worldZ = -0.45f)
                                    soundEngine.playUiPop()
                                    courierToast = "${courier.courierName} geldi! Kargo Kodu istiyor (SMS: ${courier.expectedCode}). Kargocuya dokun!"
                                    if (s.activeZone == WorldZone.SHOP && s.activePanel == ActivePanel.NONE) {
                                        openCourierModal = true
                                    }
                                } else {
                                    courier = courier.copy(phase = CourierPhase.WALKING_OUT, worldX = 4.9f, worldZ = -0.45f)
                                    soundEngine.playUiPop()
                                    courierToast = "Kurye koliyi dükkan köşesine bıraktı! Kutuyla konuşup/dokunup aç."
                                }
                            } else {
                                courier = courier.copy(
                                    worldX = courier.worldX + (dx / dist) * cSpeed * dt,
                                    worldZ = courier.worldZ + (dz / dist) * cSpeed * dt
                                )
                            }
                        }
                        CourierPhase.WAITING_CODE -> {
                            if (s.unboxedCrates.none { it.needsCourierCode }) {
                                courier = courier.copy(phase = CourierPhase.WALKING_OUT)
                            }
                        }
                        CourierPhase.WALKING_OUT -> {
                            val (aimX, aimZ) = if (courier.worldZ < 2.2f) 6.5f to 2.5f else 13.5f to 7.4f
                            val dx = aimX - courier.worldX
                            val dz = aimZ - courier.worldZ
                            val dist = hypot(dx, dz).coerceAtLeast(0.01f)
                            if (courier.worldZ >= 2.2f && hypot(13.5f - courier.worldX, 7.4f - courier.worldZ) < 0.9f) {
                                courier = null
                            } else {
                                courier = courier.copy(
                                    worldX = courier.worldX + (dx / dist) * cSpeed * dt,
                                    worldZ = courier.worldZ + (dz / dist) * cSpeed * dt
                                )
                            }
                        }
                    }
                }

                // 2b. Police 60Hz Tax Enforcement & Arrest AI
                var police = s.activePolice
                if (police == null && policeCooldownSec > 0f) {
                    policeCooldownSec = (policeCooldownSec - dt).coerceAtLeast(0f)
                }
                var policeToast: String? = null
                var openPoliceModal = false
                var autoArrest = false
                if (police != null) {
                    if (s.player.creativeMode || (s.player.taxDue <= 0 && s.player.policeFineDue <= 0 && police.phase != PolicePhase.LEAVING)) {
                        police = police.copy(phase = PolicePhase.LEAVING)
                    }
                    val pSpeed = if (police.phase == PolicePhase.ARRESTING) 2.85f else 2.25f
                    val distToPlayer = hypot(px - police.worldX, pz - police.worldZ)
                    when (police.phase) {
                        PolicePhase.APPROACHING -> {
                            val (aimX, aimZ) = if (police.worldZ > 2.2f && pz < 2.2f && abs(police.worldX - 6.5f) > 1.35f) {
                                6.5f to 1.85f
                            } else {
                                px.coerceIn(-8.5f, 44.5f) to pz.coerceIn(-8.5f, 12.2f)
                            }
                            val dx = aimX - police.worldX
                            val dz = aimZ - police.worldZ
                            val dist = hypot(dx, dz).coerceAtLeast(0.01f)
                            if (distToPlayer < 2.25f && floorY < 2.2f) {
                                police = police.copy(phase = PolicePhase.WAITING_CITATIONS, chaseTimerSec = 18f)
                                openPoliceModal = true
                                soundEngine.playPoliceSiren()
                                policeToast = "${police.officerName}: Vergi borcunuz için tutanak ve para cezası kesildi!"
                            } else {
                                police = police.copy(
                                    worldX = police.worldX + (dx / dist) * pSpeed * dt,
                                    worldZ = police.worldZ + (dz / dist) * pSpeed * dt
                                )
                            }
                        }
                        PolicePhase.WAITING_CITATIONS -> {
                            if (s.activePanel != ActivePanel.POLICE_ENCOUNTER) {
                                val rem = police.chaseTimerSec - dt
                                if (distToPlayer > 5.0f || rem <= 0f) {
                                    police = police.copy(phase = PolicePhase.ARRESTING, chaseTimerSec = 15f)
                                    soundEngine.playPoliceSiren()
                                    policeToast = "DUR! ${police.officerName}: Vergi cezasından kaçıyorsunuz — yakalama başladı!"
                                } else {
                                    police = police.copy(chaseTimerSec = rem)
                                }
                            }
                        }
                        PolicePhase.ARRESTING -> {
                            val (aimX, aimZ) = if (police.worldZ > 2.2f && pz < 2.2f && abs(police.worldX - 6.5f) > 1.35f) {
                                6.5f to 1.85f
                            } else {
                                px.coerceIn(-8.5f, 44.5f) to pz.coerceIn(-8.5f, 12.2f)
                            }
                            val dx = aimX - police.worldX
                            val dz = aimZ - police.worldZ
                            val dist = hypot(dx, dz).coerceAtLeast(0.01f)
                            val rem = police.chaseTimerSec - dt
                            if ((distToPlayer < 1.85f && floorY < 2.2f) || rem <= 0f) {
                                autoArrest = true
                            } else {
                                police = police.copy(
                                    worldX = police.worldX + (dx / dist) * pSpeed * dt,
                                    worldZ = police.worldZ + (dz / dist) * pSpeed * dt,
                                    chaseTimerSec = rem
                                )
                            }
                        }
                        PolicePhase.LEAVING -> {
                            val (aimX, aimZ) = if (police.worldZ < 2.15f) 6.5f to 2.5f else 11.4f to 7.4f
                            val dx = aimX - police.worldX
                            val dz = aimZ - police.worldZ
                            val dist = hypot(dx, dz).coerceAtLeast(0.01f)
                            if (police.worldZ >= 2.15f && hypot(11.4f - police.worldX, 7.4f - police.worldZ) < 0.9f) {
                                police = null
                                policeCooldownSec = 65f
                            } else {
                                police = police.copy(
                                    worldX = police.worldX + (dx / dist) * pSpeed * dt,
                                    worldZ = police.worldZ + (dz / dist) * pSpeed * dt
                                )
                            }
                        }
                    }
                }

                // 3. Creature Motion (30Hz accumulated step -> 2x fewer allocations, identical velocity) & 3D Particles
                if (s.habitats !== cachedHabitatsRef) {
                    cachedHabitatsRef = s.habitats
                    cachedHabitatsMap = s.habitats.associateBy { it.id }
                    var minX = 999f; var maxX = -999f; var minZ = 999f; var maxZ = -999f
                    for (h in s.habitats) {
                        val hx = h.gridX.toFloat()
                        val hz = h.gridY.toFloat()
                        if (hx < minX) minX = hx
                        if (hx > maxX) maxX = hx
                        if (hz < minZ) minZ = hz
                        if (hz > maxZ) maxZ = hz
                    }
                    cachedHabMinX = minX - 2.2f
                    cachedHabMaxX = maxX + 2.2f
                    cachedHabMinZ = minZ - 2.2f
                    cachedHabMaxZ = maxZ + 2.2f
                }
                val habMap = cachedHabitatsMap
                val nowClockMs = System.currentTimeMillis()
                val clockSnap = TurkeyClock.cachedSnapshot(nowClockMs)
                val isNight = TurkeyClock.isNight(s.player.timeOfDay, clockSnap.sunriseHour, clockSnap.sunsetHour)
                val nearAnyHabitatForMotion =
                    px >= cachedHabMinX - 24f && px <= cachedHabMaxX + 24f &&
                    pz >= cachedHabMinZ - 24f && pz <= cachedHabMaxZ + 24f
                creatureMotionAcc += dt
                val moved = if (nearAnyHabitatForMotion && creatureMotionAcc >= 0.042f) {
                    val motionDt = creatureMotionAcc
                    creatureMotionAcc = 0f
                    SimulationTicker.stepMotion60Hz(s.creatures, habMap, isNight, motionDt)
                } else {
                    if (!nearAnyHabitatForMotion) creatureMotionAcc = 0f
                    s.creatures
                }
                particles.step(dt)

                // Ambient Parrot Chatter & Realistic Daytime Bird Chirping
                speechTimer += dt
                var speechBubble = s.ambientParrotSpeech
                if (speechBubble != null) {
                    speechShowTimer += dt
                    if (speechShowTimer >= 4.2f) {
                        speechBubble = null
                        speechShowTimer = 0f
                    }
                }
                if (speechTimer > 8.5f) {
                    speechTimer = 0f
                    var talker: CreatureEntity? = null
                    var talkerHits = 0
                    for (cr in moved) {
                        if (cr.kind == CreatureKind.BIRD && cr.learnedWordsCsv.isNotBlank()) {
                            talkerHits++
                            if (Random.nextInt(talkerHits) == 0) talker = cr
                        }
                    }
                    if (talker != null) {
                        val word = talker.learnedWordsCsv.split(",").filter { it.isNotBlank() }.randomOrNull()
                        if (word != null) {
                            speechBubble = talker.habitatId to "${talker.name}: \"$word\""
                            speechShowTimer = 0f
                            val th = habMap[talker.habitatId]
                            if (th != null) {
                                val thY = if (th.zone == WorldZone.UPSTAIRS) 4.13f else 0f
                                if (hypot(px - th.gridX.toFloat(), pz - th.gridY.toFloat()) < 9f && abs(floorY - thY) < 2.2f) {
                                    soundEngine.speakParrotPhrase(word)
                                    particles.spawnBurst3D(th.gridX.toFloat(), thY + 1.65f, th.gridY.toFloat(), 5, Color(0xFFFFD54F), kind = 0)
                                }
                            }
                        }
                    } else if (!isNight) {
                        var singer: CreatureEntity? = null
                        var singerHits = 0
                        for (cr in moved) {
                            if (cr.kind == CreatureKind.BIRD) {
                                val ch = habMap[cr.habitatId] ?: continue
                                if (ch.isCovered) continue
                                val chY = if (ch.zone == WorldZone.UPSTAIRS) 4.13f else 0f
                                if (hypot(px - ch.gridX.toFloat(), pz - ch.gridY.toFloat()) < 9.5f && abs(floorY - chY) < 2.4f) {
                                    singerHits++
                                    if (Random.nextInt(singerHits) == 0) singer = cr
                                }
                            }
                        }
                        if (singer != null) {
                            val sp = SpeciesCatalog.birdById(singer.speciesId)
                            soundEngine.playRealisticBirdCall(sp.id, sp.songPitchHz, ambient = true)
                        }
                    }
                }

                val zone = detectZone(px, pz, floorY, activeVehicle.isAircraft)
                zoneAmbientTimerSec += dt
                if (zoneAmbientTimerSec >= 9.2f) {
                    zoneAmbientTimerSec = 0f
                    if (s.activePanel == ActivePanel.NONE) {
                        soundEngine.playZoneAmbientTick(zone.name, isNight)
                    }
                }
                crosshairAccumulator += dt
                val panelClosed = s.activePanel == ActivePanel.NONE
                val nextTarget = if (panelClosed && crosshairAccumulator >= 0.12f) {
                    crosshairAccumulator = 0f
                    computeCrosshairTarget(
                        px, py, pz, yaw, s.pitchDeg,
                        s.habitats, moved, s.activeCustomer, thief, police, courier,
                        s.unboxedCrates, s.activeCargoContract, activeVehicle, parkedVehicleType, parkedVehicleX, parkedVehicleZ,
                        s.player.shopOpen, s.activeTool, s.pendingCrateRewards
                    )
                } else {
                    s.crosshairTarget
                }

                bioAccumulator += dt
                saveAccumulator += dt
                hudAccumulator += dt

                var runBio = false
                if (bioAccumulator >= 0.25f) {
                    bioAccumulator = 0f
                    runBio = true
                }

                // 3b. 60Hz Active Race Waypoint & Countdown Check
                var nextRace = s.activeRace
                var raceGold = 0
                var raceXp = 0
                var raceToast: String? = null
                if (nextRace != null) {
                    val newTimeLeft = nextRace.timeLeftSec - dt
                    val newElapsed = nextRace.elapsedSec + dt
                    if (newTimeLeft <= 0f) {
                        nextRace = null
                        raceToast = "Yarış süresi doldu! Tekrar deneyip ödülü kapabilirsin."
                    } else {
                        val course = WorldActivitiesCatalog.raceCourses.firstOrNull { it.id == nextRace.courseId }
                        val distWp = kotlin.math.sqrt(
                            (nextRace.targetX - px) * (nextRace.targetX - px) +
                                (nextRace.targetY - py) * (nextRace.targetY - py) +
                                (nextRace.targetZ - pz) * (nextRace.targetZ - pz)
                        )
                        val hitRadius = if (nextRace.requiresAircraft) 5.8f else 4.6f
                        if (distWp <= hitRadius) {
                            soundEngine.playCoinChime()
                            particles.spawnBurst3D(nextRace.targetX, nextRace.targetY, nextRace.targetZ, 18, Color(0xFF00E5FF), kind = 0)
                            val nextIdx = nextRace.currentWaypointIndex + 1
                            if (course != null && nextIdx >= course.waypoints.size) {
                                raceGold = course.rewardGold + (newTimeLeft * 8f).roundToInt()
                                raceXp = course.xpReward
                                nextRace = null
                                raceToast = "YARIŞ TAMAMLANDI! ${course.title} -> +$raceGold Altın ve +$raceXp XP!"
                            } else if (course != null) {
                                val wp = course.waypoints[nextIdx]
                                nextRace = nextRace.copy(
                                    currentWaypointIndex = nextIdx,
                                    timeLeftSec = newTimeLeft + 4.0f,
                                    elapsedSec = newElapsed,
                                    targetX = wp.x,
                                    targetY = wp.y,
                                    targetZ = wp.z
                                )
                                raceToast = "Kapı ${nextIdx}/${course.waypoints.size} geçildi! +4 sn bonus"
                            }
                        } else {
                            nextRace = nextRace.copy(timeLeftSec = newTimeLeft, elapsedSec = newElapsed)
                        }
                    }
                }

                // Physical Open-Sea / Airspace City Arrival Check (no teleport buttons!)
                var arrivedCity: PlayableCityDef? = null
                if (cityArrivalCooldownSec <= 0f && (pz > 44f || px < -280f || px > 330f || pz < -275f)) {
                    val currentCity = CityAndChainCatalog.cityById(s.player.currentCityId)
                    val globalX = currentCity.seaWorldX + px
                    val globalZ = currentCity.seaWorldZ + pz
                    arrivedCity = CityAndChainCatalog.playableCities.firstOrNull { cand ->
                        cand.id != currentCity.id &&
                            hypot(globalX - cand.seaWorldX, globalZ - cand.seaWorldZ) <= 125f
                    }
                    if (arrivedCity != null) {
                        cityArrivalCooldownSec = 8f
                        px = arrivedCity.arrivalX
                        pz = arrivedCity.arrivalZ
                        yaw = 0f
                        soundEngine.playCoinChime()
                        val cityBranches = CityAndChainCatalog.branchesForCity(arrivedCity.id)
                        val openHint = if (cityBranches.isNotEmpty()) {
                            " • Şube açmak için Yönetim > Zincir Market veya haritadaki Şube pinini kullan!"
                        } else ""
                        vehicleToast = "${arrivedCity.name} (${arrivedCity.countryLabel}) kıyısına ulaştınız! (+%${arrivedCity.marketBonusPct} bonus)$openHint"
                    }
                }

                // Periodic Dynamic Incoming Orders when idle
                var newIncomingOrder: CityCargoContract? = null
                if (s.activeCargoContract == null && s.incomingOrderAlert == null) {
                    incomingOrderTimerSec -= dt
                    if (incomingOrderTimerSec <= 0f) {
                        incomingOrderTimerSec = 26f
                        val pool = s.availableCargoContracts
                        if (pool.isNotEmpty()) {
                            newIncomingOrder = pool.random()
                            soundEngine.playUiPop()
                        }
                    }
                } else {
                    incomingOrderTimerSec = 20f
                }

                // Periodic Dynamic Weather Transition when auto-cycle enabled
                var nextDynamicWeather = s.dynamicWeather
                var weatherToast: String? = null
                if (s.perfSettings.weatherAutoCycle) {
                    weatherCycleTimerSec += dt
                    if (weatherCycleTimerSec >= 90f) {
                        weatherCycleTimerSec = 0f
                        val candidateWeather = WorldExpansionEngine.stepDynamicWeather(
                            current = s.dynamicWeather,
                            cityId = arrivedCity?.id ?: s.player.currentCityId,
                            season = clockSnap.season,
                            dayCount = s.player.dayCount,
                            timeOfDay = s.player.timeOfDay
                        )
                        if (candidateWeather != s.dynamicWeather) {
                            nextDynamicWeather = candidateWeather
                            weatherToast = "Hava Değişti: ${candidateWeather.title} • ${candidateWeather.description}"
                        }
                    }
                }

                // Interactive Skill-Based Fishing & Police Patrol Countdown
                var nextFishing = s.fishingSession
                var fishingToast: String? = null
                var fishingGoldDelta = 0
                var fishingNewRecordCutscene: com.example.game.model.ActiveCutsceneState? = null
                var nextExtraSimLoop = s.extraSim
                if (s.activePanel == ActivePanel.PIER_FISHING) {
                    fishingTickAcc += dt
                    when (nextFishing.phase) {
                        com.example.game.model.FishingPhase.WAITING_BITE -> {
                            val rem = nextFishing.waitTimerSec - dt
                            if (rem <= 0f) {
                                soundEngine.playWaterSplash()
                                val hs = nextFishing.selectedHotspot
                                val targetSp = hs.fishPool.random()
                                nextFishing = nextFishing.copy(
                                    phase = com.example.game.model.FishingPhase.BITE_STRIKE_WINDOW,
                                    waitTimerSec = 0f,
                                    hookWindowSec = 2.4f,
                                    targetSpeciesId = targetSp,
                                    lineTension = 0.25f
                                )
                                fishingToast = "Şamandıra battı! Hemen 'TASMA AT!' butonuna bas!"
                            } else {
                                nextFishing = nextFishing.copy(waitTimerSec = rem)
                            }
                        }
                        com.example.game.model.FishingPhase.BITE_STRIKE_WINDOW -> {
                            val rem = nextFishing.hookWindowSec - dt
                            if (rem <= 0f) {
                                nextFishing = nextFishing.copy(
                                    phase = com.example.game.model.FishingPhase.IDLE_SETUP,
                                    hookWindowSec = 0f
                                )
                                fishingToast = "Geç kaldın! Balık yemi alıp kaçtı."
                            } else {
                                nextFishing = nextFishing.copy(hookWindowSec = rem)
                            }
                        }
                        com.example.game.model.FishingPhase.REEL_FIGHT -> {
                            val surgeCycle = (s.simTimeSec * 0.9f) % 3.4f
                            val surging = surgeCycle < 1.15f
                            val diff = nextFishing.selectedHotspot.difficultyMul
                            val pull = (0.36f + if (surging) 0.42f else 0.12f) * diff
                            val tensionDelta = if (fishingReelHeld) {
                                (0.58f + if (surging) 0.45f else 0f) * dt
                            } else {
                                -0.52f * dt
                            }
                            val newTension = (nextFishing.lineTension + tensionDelta).coerceIn(0f, 1.05f)
                            if (newTension >= 1.0f) {
                                fishingReelHeld = false
                                nextFishing = nextFishing.copy(
                                    phase = com.example.game.model.FishingPhase.IDLE_SETUP,
                                    lineTension = 0f
                                )
                                fishingToast = "MİSİNA KOPTU! Balık çırpınırken sarmayı bırakmalısın!"
                            } else {
                                val distChange = if (fishingReelHeld) {
                                    -(5.4f - if (surging) 2.1f else 0f) * dt
                                } else {
                                    (if (surging) 2.2f else 0.6f) * dt
                                }
                                val newDist = (nextFishing.fishDistanceM + distChange).coerceIn(0f, nextFishing.totalCastM + 8f)
                                if (fishingReelHeld && fishingTickAcc >= 0.18f) {
                                    fishingTickAcc = 0f
                                    soundEngine.playFishingReelTick(newTension)
                                }
                                if (newDist <= 0f) {
                                    fishingReelHeld = false
                                    val sp = SpeciesCatalog.fishById(nextFishing.targetSpeciesId)
                                    val bait = nextFishing.selectedBait
                                    val hs = nextFishing.selectedHotspot
                                    val baseKg = (0.45f + Random.nextFloat() * 3.8f) * hs.weightBonusMul * (1f + bait.rarityBonus * 0.55f)
                                    val wKg = ((baseKg * 100f).roundToInt() / 100f).coerceAtLeast(0.25f)
                                    val lenCm = (18 + (wKg * 14f).roundToInt()).coerceIn(14, 240)
                                    val isRec = wKg > nextExtraSimLoop.bestFishWeightKg
                                    val grade = when {
                                        wKg >= 5.5f -> "EFSANE TROFE"
                                        wKg >= 3.0f -> "ALTIN KUPA"
                                        wKg >= 1.5f -> "GÜMÜŞ"
                                        else -> "STANDART"
                                    }
                                    val sellVal = (sp.basePrice * 1.45f + wKg * 36f + bait.rarityBonus * 45f).roundToInt()
                                    val summary = com.example.game.model.CaughtFishSummary(
                                        speciesId = sp.id,
                                        speciesName = sp.name,
                                        weightKg = wKg,
                                        lengthCm = lenCm,
                                        trophyGrade = grade,
                                        sellGold = sellVal,
                                        isRecord = isRec,
                                        canKeepInTank = true
                                    )
                                    soundEngine.playFishingCatchFanfare(isRec)
                                    if (isRec) {
                                        nextExtraSimLoop = nextExtraSimLoop.copy(
                                            bestFishWeightKg = wKg,
                                            bestFishName = sp.name
                                        )
                                        val seenSet = nextExtraSimLoop.seenCutscenesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
                                        if ("trophy_catch" !in seenSet) {
                                            seenSet += "trophy_catch"
                                            nextExtraSimLoop = nextExtraSimLoop.copy(
                                                seenCutscenesCsv = seenSet.joinToString(",")
                                            )
                                            fishingNewRecordCutscene = com.example.game.model.CutsceneCatalog.byId("trophy_catch")?.let {
                                                com.example.game.model.ActiveCutsceneState(def = it)
                                            }
                                        }
                                    }
                                    nextFishing = nextFishing.copy(
                                        phase = com.example.game.model.FishingPhase.CAUGHT_RESULT,
                                        fishDistanceM = 0f,
                                        lineTension = 0f,
                                        lastCatch = summary,
                                        totalCaughtCount = nextFishing.totalCaughtCount + 1,
                                        bestWeightKg = maxOf(nextFishing.bestWeightKg, wKg)
                                    )
                                    fishingToast = "${sp.name} (${wKg} kg • $grade) yakalandı!"
                                } else {
                                    nextFishing = nextFishing.copy(
                                        fishDistanceM = newDist,
                                        lineTension = newTension,
                                        fishPullForce = pull,
                                        fishIsSurging = surging,
                                        fishStamina = (nextFishing.fishStamina - dt * 0.08f).coerceAtLeast(0.15f)
                                    )
                                }
                            }
                        }
                        else -> Unit
                    }
                }

                // Step active Police Patrol Mission timer
                var nextPatrolId = s.activePatrolMissionId
                var nextPatrolSec = s.patrolTimerSec
                var patrolGoldReward = 0
                var patrolToast: String? = null
                if (nextPatrolId != null) {
                    nextPatrolSec -= dt
                    if (nextPatrolSec <= 0f) {
                        val def = com.example.game.model.PoliceAndBankCatalog.patrolMissions.firstOrNull { it.id == nextPatrolId }
                        nextPatrolId = null
                        nextPatrolSec = 0f
                        if (def != null) {
                            val rank = com.example.game.model.PoliceRankTier.forPoints(nextExtraSimLoop.policePoints)
                            val bonus = (def.rewardGold * (1f + rank.bonusPct / 100f)).roundToInt()
                            patrolGoldReward = bonus
                            val newPts = nextExtraSimLoop.policePoints + def.policePoints
                            val newRank = com.example.game.model.PoliceRankTier.forPoints(newPts)
                            nextExtraSimLoop = nextExtraSimLoop.copy(
                                policePoints = newPts,
                                patrolsCompleted = nextExtraSimLoop.patrolsCompleted + 1
                            )
                            soundEngine.playCoinChime()
                            patrolToast = "Devriye Tamamlandı: ${def.title} (+$bonus Altın, +${def.policePoints} Puan • ${newRank.title})!"
                        }
                    }
                }

                val movedAfterTheft = if (stolenPet != null) moved.filterNot { it.id == stolenPet.id } else moved
                val discreteUiChanged =
                    nextTarget != s.crosshairTarget ||
                        zone != s.activeZone ||
                        thiefToast != null ||
                        policeToast != null ||
                        courierToast != null ||
                        vehicleToast != null ||
                        raceToast != null ||
                        weatherToast != null ||
                        fishingToast != null ||
                        patrolToast != null ||
                        trafficGoldPenalty != 0 ||
                        patrolGoldReward != 0 ||
                        arrivedCity != null ||
                        newIncomingOrder != null ||
                        escapedNewCase != null ||
                        courier !== s.activeCourier ||
                        police !== s.activePolice ||
                        openPoliceModal ||
                        openCourierModal ||
                        autoArrest ||
                        goldDelta != 0 ||
                        raceGold != 0 ||
                        stolenPet != null ||
                        clearStash ||
                        nextPatrolId != s.activePatrolMissionId ||
                        nextFishing.phase != s.fishingSession.phase ||
                        fishingNewRecordCutscene != null ||
                        speechBubble != s.ambientParrotSpeech

                val hudInterval = when {
                    s.activePanel == ActivePanel.PIER_FISHING || nextPatrolId != null -> 0.05f
                    isMounted || nextRace != null || isJetpackFlying || nextCamShake > 0.01f -> 0.10f
                    hasInput || toolSwing > 0f -> 0.18f
                    else -> 1.10f
                }
                val emitHud = discreteUiChanged || (panelClosed && hudAccumulator >= hudInterval)
                var bioHudDirty = false

                val yawDelta = yaw - s.yawDeg
                val pushed = mutateState(
                    syncHud = false,
                    syncCollections = runBio || escapedNewCase != null || arrivedCity != null || nextExtraSimLoop !== s.extraSim
                ) { cur ->
                    val updatedStash = when {
                        clearStash -> null
                        stolenPet != null -> stolenPet
                        else -> cur.stolenCreatureStash
                    }
                    val updatedCasesAfterEscape = if (escapedNewCase != null) {
                        (cur.escapedThiefCases + escapedNewCase).takeLast(8)
                    } else cur.escapedThiefCases
                    val arrivalCityId = arrivedCity?.id ?: cur.player.currentCityId
                    val cityChanged = arrivedCity != null
                    val weatherChanged = nextDynamicWeather != cur.dynamicWeather
                    val sameExternalPos = !cityChanged && cur.playerX == s.playerX && cur.playerZ == s.playerZ && cur.playerFloorY == s.playerFloorY
                    val playerChanged = goldDelta != 0 ||
                        raceGold != 0 ||
                        trafficGoldPenalty != 0 ||
                        patrolGoldReward != 0 ||
                        fishingGoldDelta != 0 ||
                        raceXp != 0 ||
                        cityChanged ||
                        weatherChanged ||
                        (sameExternalPos && (
                            activeVehicle != cur.player.activeVehicle ||
                                parkedVehicleType != cur.player.parkedVehicleType ||
                                (parkedVehicleType != VehicleType.NONE &&
                                    (parkedVehicleX != cur.player.parkedVehicleX || parkedVehicleZ != cur.player.parkedVehicleZ))
                            ))
                    val updatedPlayer = if (playerChanged) {
                        val nextXpAfterRace = cur.player.xp + raceXp
                        cur.player.copy(
                            gold = (cur.player.gold + goldDelta + raceGold + patrolGoldReward + fishingGoldDelta - trafficGoldPenalty).coerceAtLeast(0),
                            xp = nextXpAfterRace,
                            level = (1 + nextXpAfterRace / 180).coerceAtLeast(cur.player.level),
                            currentCityId = arrivalCityId,
                            weather = nextDynamicWeather.id,
                            activeVehicle = if (sameExternalPos || cityChanged) activeVehicle else cur.player.activeVehicle,
                            parkedVehicleType = if (sameExternalPos || cityChanged) parkedVehicleType else cur.player.parkedVehicleType,
                            parkedVehicleX = if (cityChanged) px else if (sameExternalPos) parkedVehicleX else cur.player.parkedVehicleX,
                            parkedVehicleZ = if (cityChanged) pz else if (sameExternalPos) parkedVehicleZ else cur.player.parkedVehicleZ
                        )
                    } else cur.player
                    val refreshedContractsForArrival = arrivedCity?.let {
                        buildCityCargoContracts(updatedPlayer.dayCount, updatedPlayer.cityDeliveriesDone, it.id)
                    } ?: cur.availableCargoContracts
                    var next = cur.copy(
                        playerX = if (sameExternalPos || cityChanged) px else cur.playerX,
                        playerFloorY = if (sameExternalPos || cityChanged) floorY else cur.playerFloorY,
                        playerY = if (sameExternalPos || cityChanged) py else cur.playerY,
                        playerZ = if (sameExternalPos || cityChanged) pz else cur.playerZ,
                        yawDeg = if (cityChanged) 0f else if (sameExternalPos && abs(yawDelta) > 0.0001f) (cur.yawDeg + yawDelta) % 360f else cur.yawDeg,
                        walkBobY = bobY,
                        walkSwayX = swayX,
                        vehicleSpeedMps = signedVehicleSpeed,
                        vehicleSteerNorm = smoothSteerNorm,
                        vehicleRollDeg = vehicleRollDeg,
                        vehiclePitchDeg = vehiclePitchDeg,
                        wheelSpinDeg = wheelSpinDeg,
                        toolSwingProgress = toolSwing,
                        cameraShake = nextCamShake,
                        stumbleTimerSec = nextStumbleSec,
                        fishingSession = nextFishing,
                        extraSim = nextExtraSimLoop,
                        activePatrolMissionId = nextPatrolId,
                        patrolTimerSec = nextPatrolSec,
                        activeCutscene = fishingNewRecordCutscene ?: cur.activeCutscene,
                        activeZone = if (sameExternalPos || cityChanged) zone else cur.activeZone,
                        crosshairTarget = nextTarget,
                        creatures = movedAfterTheft,
                        activeThief = thief,
                        activePolice = police,
                        activeCourier = courier,
                        activeRace = nextRace,
                        escapedThiefCases = updatedCasesAfterEscape,
                        availableCargoContracts = refreshedContractsForArrival,
                        activeCargoContract = if (cityChanged) null else cur.activeCargoContract,
                        incomingOrderAlert = newIncomingOrder ?: cur.incomingOrderAlert,
                        mapWaypointX = if (cityChanged) null else cur.mapWaypointX,
                        mapWaypointZ = if (cityChanged) null else cur.mapWaypointZ,
                        mapWaypointLabel = if (cityChanged) null else cur.mapWaypointLabel,
                        activePanel = when {
                            fishingNewRecordCutscene != null -> ActivePanel.NONE
                            openPoliceModal && cur.activePanel == ActivePanel.NONE -> ActivePanel.POLICE_ENCOUNTER
                            openCourierModal && cur.activePanel == ActivePanel.NONE -> ActivePanel.COURIER_CODE
                            else -> cur.activePanel
                        },
                        stolenCreatureStash = updatedStash,
                        ambientParrotSpeech = speechBubble,
                        dynamicWeather = nextDynamicWeather,
                        player = updatedPlayer,
                        toastMessage = patrolToast ?: fishingToast ?: raceToast ?: policeToast ?: courierToast ?: thiefToast ?: vehicleToast ?: weatherToast ?: cur.toastMessage,
                        simTimeSec = cur.simTimeSec + dt
                    )
                    if (autoArrest) {
                        next = applyPoliceArrestToState(next, autoCaught = true)
                    }
                    if (runBio) {
                        val bio = SimulationTicker.stepBiology4Hz(
                            next.player,
                            next.habitats,
                            next.creatures,
                            next.eggs,
                            dtSec = 0.25f,
                            nowMs = nowClockMs,
                            useRealTurkeyClock = true
                        )
                        if (bio.deadCreatureIds.isNotEmpty()) {
                            val deadCopy = bio.deadCreatureIds.toList()
                            viewModelScope.launch(Dispatchers.IO) {
                                repo.creatureDao.deleteByIds(deadCopy)
                            }
                        }
                        if (bio.newlyHatchedNames.isNotEmpty()) {
                            particles.spawnBurst3D(px, 1.5f, pz - 1.5f, 10, Color(0xFFFFD54F), kind = 0)
                            val remainingIds = bio.eggs.map { it.id }.toSet()
                            val hatchedEggIds = next.eggs.filter { it.id !in remainingIds }.map { it.id }
                            if (hatchedEggIds.isNotEmpty()) {
                                viewModelScope.launch(Dispatchers.IO) {
                                    hatchedEggIds.forEach { eid -> repo.eggFryDao.deleteById(eid) }
                                }
                            }
                        }
                        val rating = computeShopRating(bio.habitats, bio.creatures)
                        val customer = if (bio.player.shopOpen) {
                            next.activeCustomer?.let { cust ->
                                val np = cust.patience - 0.30f
                                if (np <= 0f) null else cust.copy(patience = np)
                            } ?: if (Random.nextFloat() < 0.08f) spawnCustomer(bio.player, bio.creatures, rating) else null
                        } else {
                            null
                        }

                        var spawnedThief = next.activeThief
                        var alarmMsg: String? = null
                        val allowThief = canSpawnThief(
                            shopOpen = bio.player.shopOpen,
                            hasActiveThief = spawnedThief != null,
                            cooldownSec = thiefCooldownSec,
                            dayCount = bio.player.dayCount,
                            gold = bio.player.gold,
                            creatureCount = bio.creatures.size
                        )
                        if (allowThief && Random.nextFloat() < 0.0045f) {
                            val shopCreatures = bio.creatures.filter { c ->
                                habMap[c.habitatId]?.let { it.zone == WorldZone.SHOP || it.zone == WorldZone.ROOM } == true
                            }
                            val cashCap = computeCashStealAmount(bio.player.gold)
                            val stealPet = shopCreatures.isNotEmpty() && (Random.nextFloat() < 0.65f || cashCap <= 0)
                            val coatLabel = THIEF_COATS.random()
                            val accLabel = THIEF_ACCESSORIES.random()
                            val escapeSpec = THIEF_ESCAPES.random()
                            if (stealPet) {
                                val victim = shopCreatures.random()
                                val vHab = habMap[victim.habitatId]
                                if (vHab != null) {
                                    thiefCooldownSec = 105f
                                    spawnedThief = ThiefProfile(
                                        id = "thief_${System.currentTimeMillis()}",
                                        name = THIEF_NAMES.random(),
                                        worldX = 6.5f + (Random.nextFloat() - 0.5f) * 3f,
                                        worldZ = 7.8f,
                                        phase = ThiefPhase.SNEAKING,
                                        stolenGold = 0,
                                        targetLabel = "${victim.name} (${vHab.title})",
                                        alertTimeLeft = 20f,
                                        isPetThief = true,
                                        targetX = vHab.gridX.toFloat(),
                                        targetZ = vHab.gridY.toFloat(),
                                        targetHabitatId = vHab.id,
                                        targetCreatureId = victim.id,
                                        coatColorLabel = coatLabel,
                                        accessoryLabel = accLabel,
                                        fleeDirectionLabel = escapeSpec.first,
                                        escapeX = escapeSpec.second,
                                        escapeZ = escapeSpec.third
                                    )
                                    alarmMsg = if (bio.player.hasSecurityAlarm) {
                                        soundEngine.playThiefAlarm()
                                        "ALARM! $coatLabel ($accLabel) hırsız '${victim.name}' kafesine sızıyor!"
                                    } else {
                                        "Dikkat! $coatLabel giyen şüpheli '${vHab.title}' yanına yaklaşıyor!"
                                    }
                                }
                            } else if (cashCap > 0) {
                                thiefCooldownSec = 105f
                                spawnedThief = ThiefProfile(
                                    id = "thief_${System.currentTimeMillis()}",
                                    name = THIEF_NAMES.random(),
                                    worldX = 6.5f + (Random.nextFloat() - 0.5f) * 3f,
                                    worldZ = 7.8f,
                                    phase = ThiefPhase.SNEAKING,
                                    stolenGold = 0,
                                    targetLabel = "Dükkan Kasası",
                                    alertTimeLeft = 18f,
                                    isPetThief = false,
                                    targetX = 7.0f,
                                    targetZ = -2.2f,
                                    coatColorLabel = coatLabel,
                                    accessoryLabel = accLabel,
                                    fleeDirectionLabel = escapeSpec.first,
                                    escapeX = escapeSpec.second,
                                    escapeZ = escapeSpec.third
                                )
                                alarmMsg = if (bio.player.hasSecurityAlarm) {
                                    soundEngine.playThiefAlarm()
                                    "ALARM ÇALDI! $coatLabel giyen hırsız kasaya sızıyor!"
                                } else {
                                    "Dikkat! Dükkan kapısından $coatLabel giyen şüpheli girdi!"
                                }
                            }
                        }

                        var spawnedPolice = next.activePolice
                        var policeDispatchMsg: String? = null
                        val allowPolice = shouldDispatchPolice(
                            creativeMode = bio.player.creativeMode,
                            taxDue = bio.player.taxDue,
                            taxOverdueDays = bio.player.taxOverdueDays,
                            hasActivePolice = spawnedPolice != null,
                            cooldownSec = policeCooldownSec
                        )
                        if (allowPolice && Random.nextFloat() < 0.08f) {
                            val fine = SimulationTicker.computeTaxFine(bio.player.taxDue, bio.player.taxOverdueDays)
                            val officer = POLICE_OFFICERS.random()
                            spawnedPolice = PoliceOfficerProfile(
                                id = "police_${System.currentTimeMillis()}",
                                officerName = officer,
                                rankTitle = "Maliye & Belediye Polisi",
                                worldX = 9.8f,
                                worldZ = 7.4f,
                                phase = PolicePhase.APPROACHING,
                                taxDueAtDispatch = bio.player.taxDue,
                                fineAmount = fine,
                                chaseTimerSec = 20f,
                                reason = "${bio.player.taxOverdueDays} gündür ödenmeyen ${bio.player.taxDue} Altın vergi borcu"
                            )
                            soundEngine.playPoliceSiren()
                            policeDispatchMsg = "POLİS DEVRIYESI GELDİ! $officer vergi borcu (${bio.player.taxDue}) + $fine Altın ceza kesiyor!"
                        }

                        val (progressedCases, capturedNotice) = stepPoliceCases4Hz(next.escapedThiefCases, 0.25f)

                        // Progress international cargo shipments every 0.25s
                        val warpFleetMul = if (PresidentialDecree.WARP_FLEET in next.activeDecrees) 1.75f else 1.0f
                        var shipmentGold = 0
                        var shipmentXp = 0
                        var shipmentDoneCount = 0
                        var shipmentToast: String? = null
                        val updatedShipments = if (next.activeShipments.isNotEmpty()) {
                            buildList {
                                for (sh in next.activeShipments) {
                                    val np = sh.progressSec + 0.25f * warpFleetMul
                                    if (np >= sh.totalDurationSec) {
                                        shipmentGold += sh.expectedPayoutGold
                                        shipmentXp += sh.xpReward
                                        shipmentDoneCount++
                                        shipmentToast = "DIŞ TİCARET TESLİMATI (${sh.countryCode}): +${sh.expectedPayoutGold} Altın kâr!"
                                        soundEngine.playCoinChime()
                                    } else {
                                        add(sh.copy(progressSec = np))
                                    }
                                }
                            }
                        } else next.activeShipments

                        // Progress inter-world cosmic shipments every 0.25s
                        var cosmicGold = 0
                        var cosmicXp = 0
                        var cosmicDoneCount = 0
                        var cosmicToast: String? = null
                        val cosmicDt = 0.25f * if (PresidentialDecree.WARP_FLEET in next.activeDecrees) 2.0f else 1.0f
                        val customsBonusMul = if (PresidentialDecree.ZERO_CUSTOMS in next.activeDecrees) 1.12f else 1.0f
                        val updatedInterworld = if (next.interworldShipments.isNotEmpty()) {
                            buildList {
                                for (cw in next.interworldShipments) {
                                    val np = cw.progress + cosmicDt
                                    if (np >= cw.totalSec) {
                                        val pay = (cw.payoutGold * customsBonusMul).roundToInt()
                                        cosmicGold += pay
                                        cosmicXp += cw.bonusXp
                                        cosmicDoneCount++
                                        cosmicToast = "DÜNYALAR ARASI TESLİMAT (${cw.worldName}): +$pay Altın geldi!"
                                        soundEngine.playCoinChime()
                                    } else {
                                        add(cw.copy(progress = np))
                                    }
                                }
                            }
                        } else next.interworldShipments

                        // Passive National Treasury Tax accumulation from Governed Countries
                        var treasuryGain = 0
                        if (next.governedCountries.isNotEmpty()) {
                            var perMin = 0f
                            val mintMul = if (PresidentialDecree.GOLDEN_MINT in next.activeDecrees) 1.5f else 1.0f
                            for (g in next.governedCountries) {
                                val pal = CosmicAndNationCatalog.palaceForCity(g.cityId)
                                perMin += pal.passiveTaxPerMin * (0.75f + g.controlLevel * 0.35f) * (g.taxRatePct / 15f) * mintMul
                            }
                            treasuryFractionAcc += (perMin / 60f) * 0.25f
                            if (treasuryFractionAcc >= 1f) {
                                treasuryGain = treasuryFractionAcc.toInt()
                                treasuryFractionAcc -= treasuryGain
                            }
                        }

                        // Treasury Festival bonus from active chain branches
                        var festivalBonusGold = 0
                        if (PresidentialDecree.TREASURY_FESTIVAL in next.activeDecrees && next.chainBranches.isNotEmpty()) {
                            if (Random.nextFloat() < 0.08f) {
                                festivalBonusGold = next.chainBranches.size * 6
                            }
                        }

                        // Step active Wedding Raid alert countdown
                        var updatedWeddingRaid = next.activeWeddingRaid
                        var weddingToast: String? = null
                        var weddingWantedAdd = 0
                        if (updatedWeddingRaid != null) {
                            val left = updatedWeddingRaid.alertTimeLeftSec - 0.25f
                            if (left <= 0f) {
                                val escapeGold = (updatedWeddingRaid.accumulatedGold / 2).coerceAtLeast(180)
                                cosmicGold += escapeGold
                                weddingWantedAdd = if (PresidentialDecree.IMMUNITY_SHIELD in next.activeDecrees) 0 else 1
                                weddingToast = "Düğün güvenliği baskını fark etti! +$escapeGold Altınla sıyrıldın!"
                                updatedWeddingRaid = null
                            } else {
                                updatedWeddingRaid = updatedWeddingRaid.copy(alertTimeLeftSec = left)
                            }
                        }

                        val nextCosmicStocks = if (bio.player.dayCount != next.player.dayCount) {
                            CosmicAndNationCatalog.fluctuateCosmicStocks(next.cosmicStocks, Random)
                        } else {
                            next.cosmicStocks
                        }

                        // High wanted stars can also trigger a police patrol encounter when on the ground
                        if (spawnedPolice == null && bio.player.wantedLevel >= 3 && policeCooldownSec <= 0f &&
                            !bio.player.creativeMode && !activeVehicle.isAircraft &&
                            PresidentialDecree.IMMUNITY_SHIELD !in next.activeDecrees && Random.nextFloat() < 0.05f
                        ) {
                            val bountyFine = bio.player.wantedLevel * 140
                            spawnedPolice = PoliceOfficerProfile(
                                id = "police_wanted_${System.currentTimeMillis()}",
                                officerName = "Komiser Kaya",
                                rankTitle = "Asayiş & Narkotik Timi",
                                worldX = (px + 11f).coerceIn(-52f, 84f),
                                worldZ = 7.4f,
                                phase = PolicePhase.APPROACHING,
                                taxDueAtDispatch = 0,
                                fineAmount = bountyFine,
                                chaseTimerSec = 18f,
                                reason = "Soygun Aranması (${bio.player.wantedLevel} Yıldız)"
                            )
                            soundEngine.playPoliceSiren()
                            policeDispatchMsg = "ARANMA ALARMI (${bio.player.wantedLevel}⭐): Polis devriyesi seni arıyor!"
                        }

                        // Step gadget & crystal/chest node cooldowns at 4Hz
                        val nextCooldowns = if (next.gadgetCooldowns.isNotEmpty()) {
                            val m = LinkedHashMap<String, Float>(next.gadgetCooldowns.size)
                            for ((k, v) in next.gadgetCooldowns) {
                                val rem = v - 0.25f
                                if (rem > 0f) m[k] = rem
                            }
                            m
                        } else next.gadgetCooldowns
                        for (ni in 0 until 4) {
                            if (moonCrystalCooldowns[ni] > 0f) moonCrystalCooldowns[ni] = (moonCrystalCooldowns[ni] - 0.25f).coerceAtLeast(0f)
                            if (chestCooldowns[ni] > 0f) chestCooldowns[ni] = (chestCooldowns[ni] - 0.25f).coerceAtLeast(0f)
                        }

                        // Active 3D Companion auto-collects nearby World Relics within autoCollectRadiusM
                        var companionRelicId: String? = null
                        var companionRelicGold = 0
                        var companionRelicXp = 0
                        var companionRelicToast: String? = null
                        val activeComp = next.activeCompanion
                        if (activeComp != null) {
                            val rad = activeComp.autoCollectRadiusM
                            val curCity = bio.player.currentCityId
                            for (rel in MegaContentCatalog.worldRelics) {
                                if (rel.cityId != curCity || rel.id in next.collectedRelics) continue
                                if (abs(rel.worldX - px) <= rad && abs(rel.worldZ - pz) <= rad) {
                                    val bonusGold = (rel.rewardGold * (1f + activeComp.luckBonusPct / 100f)).roundToInt()
                                    companionRelicId = rel.id
                                    companionRelicGold = bonusGold
                                    companionRelicXp = rel.xpReward
                                    companionRelicToast = "${activeComp.name} eser topladı: ${rel.title} (+$bonusGold Altın)!"
                                    particles.spawnBurst3D(rel.worldX, rel.worldY + 0.4f, rel.worldZ, 12, activeComp.glowColor, kind = 4)
                                    soundEngine.playCoinChime()
                                    break
                                }
                            }
                        }

                        // Passive Aqua Zoo ticket accumulation + Luxury Villa upgrade income
                        var zooTicketGain = 0
                        if (next.zooTicketsLevel >= 1 && (next.zooTicketsLevel > 1 || next.creatures.isNotEmpty())) {
                            val ratePerMin = next.zooTicketsLevel * 42f + next.ownedReptiles.size * 3f
                            zooTicketFractionAcc += (ratePerMin / 60f) * 0.25f
                            if (zooTicketFractionAcc >= 1f) {
                                zooTicketGain = zooTicketFractionAcc.toInt()
                                zooTicketFractionAcc -= zooTicketGain
                            }
                        }
                        var villaGoldGain = 0
                        if (next.villaOwned && next.ownedVillaUpgrades.isNotEmpty()) {
                            var villaPerMin = 0f
                            for (uid in next.ownedVillaUpgrades) {
                                villaPerMin += EmpireAndAdventureCatalog.villaUpgrades.firstOrNull { it.id == uid }?.passiveGoldPerMin ?: 0
                            }
                            villaIncomeFractionAcc += (villaPerMin / 60f) * 0.25f
                            if (villaIncomeFractionAcc >= 1f) {
                                villaGoldGain = villaIncomeFractionAcc.toInt()
                                villaIncomeFractionAcc -= villaGoldGain
                            }
                        }

                        val nextCollectedRelics = if (companionRelicId != null) next.collectedRelics + companionRelicId else next.collectedRelics
                        val computedStoryProg = computeStoryProgressFor(
                            missionIndex = next.storyMissionIndex,
                            creatures = bio.creatures,
                            discoveredFeedCount = (next.discoveredFeedIds.size - 2).coerceAtLeast(0),
                            cityDeliveries = bio.player.cityDeliveriesDone,
                            thievesCaught = bio.player.thievesCaught,
                            activeCompanionId = next.activeCompanionId,
                            treasureChestsOpened = next.treasureChestsOpened,
                            zooTicketsLevel = next.zooTicketsLevel,
                            villaOwned = next.villaOwned,
                            villaUpgradesCount = next.ownedVillaUpgrades.size,
                            weddingsRaided = bio.player.weddingsRaided,
                            moonCrystals = next.moonCrystals,
                            governedCount = next.governedCountries.size,
                            relicsCount = nextCollectedRelics.size
                        )

                        val toast = when {
                            companionRelicToast != null -> companionRelicToast
                            cosmicToast != null -> cosmicToast
                            weddingToast != null -> weddingToast
                            shipmentToast != null -> shipmentToast
                            capturedNotice != null -> capturedNotice
                            policeDispatchMsg != null -> policeDispatchMsg
                            alarmMsg != null -> alarmMsg
                            bio.newlyHatchedNames.isNotEmpty() -> "Yumurtadan çıktı: ${bio.newlyHatchedNames.first()}!"
                            bio.newlyUnlockedAlbumIds.isNotEmpty() -> "Yeni Albüm Kartı Açıldı!"
                            bio.alerts.isNotEmpty() -> bio.alerts.first()
                            else -> next.toastMessage
                        }
                        dirtySave = true
                        val totalBioXp = bio.player.xp + shipmentXp + cosmicXp + companionRelicXp
                        val hatchedCombos = if (bio.newlyHatchedNames.isNotEmpty()) {
                            next.discoveredCombos + bio.creatures.map {
                                WorldExpansionEngine.comboKey(it.kind, it.speciesId, it.morphOrVariantId)
                            }
                        } else next.discoveredCombos
                        val newUrgent = countUrgentCare(bio.habitats)
                        val newVet = countVetAlerts(bio.creatures)
                        val totalExtraGold = shipmentGold + cosmicGold + festivalBonusGold + companionRelicGold + villaGoldGain
                        val zooCap = next.zooTicketsLevel * 1250
                        val nextZooBank = (next.zooTicketBankGold + zooTicketGain).coerceAtMost(zooCap)
                        if (bio.newlyHatchedNames.isNotEmpty() ||
                            bio.newlyUnlockedAlbumIds.isNotEmpty() ||
                            bio.deadCreatureIds.isNotEmpty() ||
                            bio.alerts.isNotEmpty() ||
                            toast != next.toastMessage ||
                            bio.player.gold + totalExtraGold != next.player.gold ||
                            bio.player.dayCount != next.player.dayCount ||
                            bio.player.taxDue != next.player.taxDue ||
                            customer !== next.activeCustomer ||
                            spawnedThief !== next.activeThief ||
                            spawnedPolice !== next.activePolice ||
                            shipmentDoneCount > 0 ||
                            cosmicDoneCount > 0 ||
                            treasuryGain > 0 ||
                            nextZooBank != next.zooTicketBankGold ||
                            computedStoryProg != next.storyProgress ||
                            companionRelicId != null ||
                            updatedWeddingRaid !== next.activeWeddingRaid ||
                            newUrgent != next.urgentCareCount ||
                            newVet != next.vetAlertCount ||
                            cur.activePanel in BIO_LIVE_PANELS
                        ) {
                            bioHudDirty = true
                        }
                        next = next.copy(
                            player = bio.player.copy(
                                gold = bio.player.gold + totalExtraGold,
                                xp = totalBioXp,
                                level = (1 + totalBioXp / 180).coerceAtLeast(bio.player.level),
                                tradeDealsDone = bio.player.tradeDealsDone + shipmentDoneCount,
                                worldTradeDealsDone = bio.player.worldTradeDealsDone + cosmicDoneCount,
                                treasuryGold = bio.player.treasuryGold + treasuryGain,
                                wantedLevel = (bio.player.wantedLevel + weddingWantedAdd).coerceIn(0, 5)
                            ),
                            habitats = bio.habitats,
                            creatures = bio.creatures,
                            eggs = bio.eggs,
                            collectedRelics = nextCollectedRelics,
                            discoveredCombos = hatchedCombos,
                            shopRating = rating,
                            activeCustomer = customer,
                            activeThief = spawnedThief,
                            activePolice = spawnedPolice,
                            escapedThiefCases = progressedCases,
                            activeShipments = updatedShipments,
                            interworldShipments = updatedInterworld,
                            cosmicStocks = nextCosmicStocks,
                            activeWeddingRaid = updatedWeddingRaid,
                            gadgetCooldowns = nextCooldowns,
                            zooTicketBankGold = nextZooBank,
                            storyProgress = computedStoryProg,
                            toastMessage = toast,
                            urgentCareCount = newUrgent,
                            vetAlertCount = newVet
                        )
                    }
                    next
                }
            if (emitHud || bioHudDirty) {
                hudAccumulator = 0f
                _uiState.value = pushed
            }

            if (saveAccumulator >= 14.0f && dirtySave) {
                saveAccumulator = 0f
                dirtySave = false
                persistSnapshot(pushed)
            }
        }
    }

    private fun stairSurfaceY(x: Float): Float = (((x - 8.60f) / 4.00f).coerceIn(0f, 1f)) * 4.12f

    private fun isStreetMarginSafe(x: Float, z: Float, floorY: Float): Boolean {
        if (floorY >= 2.20f) return false
        if (x in cachedHabMinX..cachedHabMaxX && z in cachedHabMinZ..cachedHabMaxZ) return false
        return (x in -267.5f..317.5f && (
            (z in 5.48f..10.32f) ||
                (z in -37.55f..-30.95f) ||
                (z in -85.55f..-78.45f) ||
                (z in -135.55f..-129.45f) ||
                (z in -195.55f..-188.45f) ||
                (z in -255.55f..-248.45f)
            )) ||
            (z in -255.55f..10.32f && (
                (x in -205.75f..-199.25f) ||
                    (x in -94.55f..-88.45f) ||
                    (x in 108.45f..114.55f) ||
                    (x in 184.45f..190.95f) ||
                    (x in 258.45f..264.95f)
                ))
    }

    private fun isWalkableWithMargin(
        x: Float,
        z: Float,
        floorY: Float,
        habitats: List<HabitatEntity>,
        margin: Float = 0.24f,
        cityId: String = liveRenderState.player.currentCityId
    ): Boolean {
        if (floorY < 2.20f && hasLandmarkOrBranchCollisionWithMargin(x, z, margin, cityId)) {
            return false
        }
        if (margin <= 0.45f && isStreetMarginSafe(x, z, floorY)) return true
        val m = margin.coerceAtLeast(0.22f)
        if (!isArchitectureWalkable(x, z, floorY, cityId) ||
            !isArchitectureWalkable(x + m, z, floorY, cityId) ||
            !isArchitectureWalkable(x - m, z, floorY, cityId) ||
            !isArchitectureWalkable(x, z + m, floorY, cityId) ||
            !isArchitectureWalkable(x, z - m, floorY, cityId)
        ) {
            return false
        }
        if (x < cachedHabMinX || x > cachedHabMaxX || z < cachedHabMinZ || z > cachedHabMaxZ) {
            return true
        }
        val onUpstairs = floorY >= 2.20f
        for (h in habitats) {
            if (onUpstairs != (h.zone == WorldZone.UPSTAIRS)) continue
            val isLarge = h.type.name.startsWith("AVIARY") || h.type.name.startsWith("POND")
            val rad = (if (isLarge) 1.30f else 0.72f) + m
            if (abs(x - h.gridX.toFloat()) < rad && abs(z - h.gridY.toFloat()) < rad) {
                return false
            }
        }
        return true
    }

    private fun hasLandmarkOrBranchCollisionWithMargin(x: Float, z: Float, m: Float, cityId: String): Boolean {
        if (isLandmarkOrBranchBlocked(x, z, cityId)) return true
        if (m <= 0f) return false
        return isLandmarkOrBranchBlocked(x + m, z, cityId) ||
            isLandmarkOrBranchBlocked(x - m, z, cityId) ||
            isLandmarkOrBranchBlocked(x, z + m, cityId) ||
            isLandmarkOrBranchBlocked(x, z - m, cityId)
    }

    private fun isAircraftAirspaceClear(x: Float, z: Float, floorY: Float, cityId: String): Boolean {
        // Core shop + room 2-story structure & roof
        if (x in -10.8f..14.8f && z in -10.8f..2.8f && floorY < 10.8f) return false
        if (x in 34.4f..46.6f && z in -8.0f..2.6f && floorY < 6.4f) return false
        if (x in -48.6f..-36.0f && z in -8.0f..2.6f && floorY < 5.8f) return false
        if (x in 56.0f..69.0f && z in -8.0f..2.6f && floorY < 6.0f) return false
        if (floorY < 5.8f && (isLandmarkOrBranchBlocked(x, z, cityId) || isBranchRoofBlocked(x, z, cityId))) return false
        val roofY = maxCityBlockRoofHeightAt(x, z)
        if (roofY > 0f && floorY < roofY + 0.6f) return false
        return true
    }

    private fun resolveClosestWalkable(
        x: Float,
        z: Float,
        floorY: Float,
        habitats: List<HabitatEntity>,
        margin: Float,
        cityId: String
    ): Pair<Float, Float> {
        val radii = floatArrayOf(0.16f, 0.34f, 0.60f, 0.95f, 1.45f, 2.20f)
        for (r in radii) {
            for (step in 0 until 8) {
                val ang = step * (PI / 4.0)
                val cx = (x + cos(ang).toFloat() * r).coerceIn(-1248f, 1248f)
                val cz = (z + sin(ang).toFloat() * r).coerceIn(-358f, 1078f)
                if (isWalkableWithMargin(cx, cz, floorY, habitats, margin = margin, cityId = cityId)) {
                    return cx to cz
                }
            }
        }
        return if (floorY >= 2.20f) {
            11.2f to -2.5f
        } else {
            findNearestSafeOutdoorSpot(x, z, habitats, cityId)
        }
    }

    private fun findNearestSafeOutdoorSpot(
        x: Float,
        z: Float,
        habitats: List<HabitatEntity>,
        cityId: String
    ): Pair<Float, Float> {
        if (isWalkableWithMargin(x, z, 0f, habitats, margin = 0.28f, cityId = cityId)) return x to z
        for (r in 2..28 step 2) {
            for (step in 0 until 12) {
                val ang = (step * 30.0) * PI / 180.0
                val cx = (x + cos(ang).toFloat() * r).coerceIn(-264f, 314f)
                val cz = (z + sin(ang).toFloat() * r).coerceIn(-256f, 28f)
                if (isWalkableWithMargin(cx, cz, 0f, habitats, margin = 0.30f, cityId = cityId)) {
                    return cx to cz
                }
            }
        }
        return 6.5f to 8.2f
    }

    private fun isWalkable(x: Float, z: Float, floorY: Float, habitats: List<HabitatEntity>): Boolean {
        if (!isArchitectureWalkable(x, z, floorY)) return false
        if (x < cachedHabMinX || x > cachedHabMaxX || z < cachedHabMinZ || z > cachedHabMaxZ) {
            return true
        }
        val onUpstairs = floorY >= 2.20f
        for (h in habitats) {
            if (onUpstairs != (h.zone == WorldZone.UPSTAIRS)) continue
            val isLarge = h.type.name.startsWith("AVIARY") || h.type.name.startsWith("POND")
            val rad = if (isLarge) 1.30f else 0.72f
            if (abs(x - h.gridX.toFloat()) < rad && abs(z - h.gridY.toFloat()) < rad) {
                return false
            }
        }
        return true
    }

    private fun isArchitectureWalkable(
        x: Float,
        z: Float,
        floorY: Float,
        cityId: String = liveRenderState.player.currentCityId
    ): Boolean = isArchitectureWalkableAt(x, z, floorY, cityId)

    private fun isOnPavedRoad(x: Float, z: Float): Boolean =
        (z in 5.25f..10.55f) ||
            (z in -37.8f..-30.7f) ||
            (z in -85.8f..-78.2f) ||
            (z in -135.8f..-129.2f) ||
            (z in -195.8f..-188.2f) ||
            (z in -255.8f..-248.2f) ||
            (z in -24.5f..-20.2f && x in -88.2f..108.2f) ||
            (x in -206.0f..-199.0f && z in -255.8f..10.55f) ||
            (x in -94.8f..-88.2f && z in -255.8f..10.55f) ||
            (x in -35.6f..-30.6f && z in -255.8f..5.25f) ||
            (x in 50.6f..55.6f && z in -255.8f..5.25f) ||
            (x in 108.2f..114.8f && z in -255.8f..10.55f) ||
            (x in 184.2f..191.2f && z in -255.8f..10.55f) ||
            (x in 258.2f..265.2f && z in -255.8f..10.55f) ||
            (x in -196.0f..-96.0f && z in -64.0f..-50.0f) ||
            (x in -260.0f..-208.0f && z in -124.0f..-104.0f)

    private fun isWaterNavigable(x: Float, z: Float): Boolean {
        val inOceanCoast = z >= 14.3f || x <= -276f || x >= 326f || z <= -272f
        if (!inOceanCoast) return false
        // Avoid pier solid wooden planks & T-head dock
        if (x in 3.8f..9.2f && z in 13.8f..30.2f) return false
        if (x in 1.0f..12.0f && z in 27.1f..30.2f) return false
        // Avoid Galactic Spaceport waterfront deck (118..152, 14..34)
        if (x in 117.5f..152.5f && z in 13.8f..34.5f) return false
        // Avoid Aqua Zoo Marine Park (-152..-98, 14..44) & Luxury Villa (-92..-52, 14..44)
        if (x in -152.5f..-97.5f && z in 13.8f..44.5f) return false
        if (x in -92.5f..-51.5f && z in 13.8f..44.5f) return false
        // Avoid Moon Base platform (165..225, 60..115) & Treasure Island (65..108, 168..218)
        if (x in 164.5f..225.5f && z in 59.5f..115.5f) return false
        if (x in 64.5f..108.5f && z in 167.5f..218.5f) return false
        // Avoid lighthouse rocky headland (-28..-20, 28..36)
        if (x in -28.6f..-19.4f && z in 27.4f..36.6f) return false
        return true
    }

    private fun isInsideSmallBuildingRoom(x: Float, z: Float, floorY: Float): Boolean {
        if (floorY >= 2.2f) return false
        return (x in -10.3f..14.1f && z in -10.3f..2.2f) ||
            (x in 34.7f..46.3f && z in -7.7f..2.2f) ||
            (x in -48.3f..-36.3f && z in -7.7f..2.2f) ||
            (x in 56.3f..68.7f && z in -7.7f..2.2f)
    }

    private fun isOutdoorsForVehicle(x: Float, z: Float, floorY: Float): Boolean {
        if (floorY >= 1.0f) return false
        if (z > 2.25f || z < -8.5f) return true
        if (x in 14.3f..34.7f && z >= -19.8f) return true
        if (x in 46.3f..56.3f) return true
        if (x in -36.3f..-27.3f) return true
        if (x < -48.3f || x > 68.7f) return true
        return false
    }

    private fun detectZone(
        x: Float,
        z: Float,
        floorY: Float = liveRenderState.playerFloorY,
        isAircraft: Boolean = liveRenderState.player.activeVehicle.isAircraft
    ): WorldZone = when {
        x in 165.0f..225.0f && z in 60.0f..115.0f -> WorldZone.MOON_BASE
        x in 65.0f..108.0f && z in 168.0f..218.0f -> WorldZone.TREASURE_ISLAND
        x in -152.0f..-98.0f && z in 13.5f..44.0f -> WorldZone.AQUA_ZOO
        x in -92.0f..-52.0f && z in 13.5f..44.0f -> WorldZone.LUXURY_VILLA
        z > 34f || x < -278f || x > 328f || z < -274f -> WorldZone.OPEN_SEA
        x <= -95f && z in -132f..-34f -> WorldZone.CITY_AIRPORT
        isAircraft && floorY >= 3.2f -> WorldZone.AIRPORT_HELIPAD
        floorY >= 2.20f -> WorldZone.UPSTAIRS
        x in 118.0f..152.0f && z in 13.5f..34.0f -> WorldZone.COSMIC_PORT
        z > 13.5f -> WorldZone.PIER
        x in 58.0f..106.0f && z in -184.0f..-136.0f -> WorldZone.CAPITOL_PALACE
        x in -85.0f..-38.0f && z in -244.0f..-198.0f -> WorldZone.WEDDING_GARDEN
        z <= -84f -> WorldZone.NORTH_VILLAS
        z in -78f..-36f && x in -34f..50f -> WorldZone.CENTRAL_PARK
        z in -78f..-36f && x in 56f..112f -> WorldZone.LOGISTICS_HUB
        x >= 112f -> WorldZone.EAST_PLAZA
        x in -36.0f..-28.0f && z in 1.0f..11.5f -> if (z < 6.0f) WorldZone.BANK_PLAZA else WorldZone.AIRPORT_HELIPAD
        x in 46.5f..54.5f && z in 7.0f..13.5f -> WorldZone.TRADE_PORT
        x in -48.2f..-36.3f && z in -7.6f..2.3f -> WorldZone.POLICE_STATION
        x in 56.3f..68.7f && z in -7.6f..2.3f -> WorldZone.CITY_CENTER
        x in 34.8f..46.2f && z in -7.6f..2.3f -> WorldZone.VET_CLINIC
        z > 2.2f || z < -20.0f || x < -10.2f || x > 50.0f -> WorldZone.STREET
        x < 0f -> WorldZone.ROOM
        x < 14f -> WorldZone.SHOP
        else -> WorldZone.SANDBOX
    }

    private fun computeCrosshairTarget(
        px: Float,
        py: Float,
        pz: Float,
        yawDeg: Float,
        pitchDeg: Float,
        habitats: List<HabitatEntity>,
        creatures: List<CreatureEntity>,
        customer: CustomerProfile?,
        thief: ThiefProfile?,
        police: PoliceOfficerProfile?,
        courier: CourierProfile?,
        unboxedCrates: List<CargoCrateItem>,
        activeContract: CityCargoContract?,
        activeVehicle: VehicleType,
        parkedVehicleType: VehicleType,
        parkedVehicleX: Float,
        parkedVehicleZ: Float,
        shopOpen: Boolean,
        tool: ActiveTool,
        pendingCrateRewards: Int
    ): CrosshairTarget {
        val yawRad = Math.toRadians(yawDeg.toDouble())
        val pitchRad = Math.toRadians(pitchDeg.toDouble())
        val dx = (sin(yawRad) * cos(pitchRad)).toFloat()
        val dy = sin(pitchRad).toFloat()
        val dz = (-cos(yawRad) * cos(pitchRad)).toFloat()
        val onGroundFloor = py < 3.4f

        // 1. Check Thief first (ground floor/street, high priority, up to 6.0m!)
        if (thief != null && onGroundFloor) {
            val tx = thief.worldX - px
            val tz = thief.worldZ - pz
            val dist = hypot(tx, tz)
            val dot = (tx * dx + tz * dz) / dist.coerceAtLeast(0.01f)
            if (dist < 6.0f && dot > 0.70f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.THIEF,
                    label = "HIRSIZ (${thief.name})",
                    subtitle = "${thief.coatColorLabel} • ${dist.roundToInt()}m • Dokunarak yakala!"
                )
            }
        }

        // 1b. Check Police Officer (tax enforcement & citations)
        if (police != null && police.phase != PolicePhase.LEAVING && onGroundFloor) {
            val polX = police.worldX - px
            val polZ = police.worldZ - pz
            val dist = hypot(polX, polZ)
            val dot = (polX * dx + polZ * dz) / dist.coerceAtLeast(0.01f)
            if (dist < 6.0f && dot > 0.70f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.POLICE,
                    label = "${police.rankTitle}: ${police.officerName}",
                    subtitle = "Vergi & Ceza Tutanağı (${police.taxDueAtDispatch + police.fineAmount} Altın) • Dokun!"
                )
            }
        }

        // 1c. Check Courier NPC (asking for 4-digit delivery code)
        if (courier != null && courier.phase != CourierPhase.WALKING_OUT && onGroundFloor) {
            val cx = courier.worldX - px
            val cz = courier.worldZ - pz
            val dist = hypot(cx, cz)
            val dot = (cx * dx + cz * dz) / dist.coerceAtLeast(0.01f)
            if (dist < 5.0f && dot > 0.72f) {
                val sub = if (courier.phase == CourierPhase.WAITING_CODE) {
                    "Kargo Kodu istiyor (SMS: ${courier.expectedCode}) • Dokun & Kodu Ver!"
                } else {
                    "${courier.summaryLabel} teslimatı getiriyor..."
                }
                return CrosshairTarget(
                    kind = CrosshairHitKind.COURIER,
                    label = courier.courierName,
                    subtitle = sub
                )
            }
        }

        // 1d. Active City Cargo Drop Recipient / Scammer Encounter
        if (activeContract != null && onGroundFloor) {
            val bx = activeContract.targetX - px
            val bz = activeContract.targetZ - pz
            val dist = hypot(bx, bz)
            val dot = (bx * dx + bz * dz) / dist.coerceAtLeast(0.01f)
            if (dist < 7.5f && dot > 0.60f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.CARGO_DROP,
                    label = "Sipariş ${activeContract.orderNumber}: ${activeContract.recipientName}",
                    subtitle = "Kod (${activeContract.deliveryCode}) sor & doğrula — Dokun!"
                )
            }
        }

        // 2. Check Shop Customer (at ground counter X=6.8, Z=-0.6)
        if (customer != null && onGroundFloor) {
            val cx = 6.8f - px
            val cz = -0.6f - pz
            val dist = hypot(cx, cz)
            val dot = (cx * dx + cz * dz) / dist.coerceAtLeast(0.01f)
            if (dist < 4.5f && dot > 0.76f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.CUSTOMER,
                    label = "Müşteri: ${customer.archetypeTitle}",
                    subtitle = "Teklif: ${customer.currentOffer} Altın • Sabır %${customer.patience.roundToInt()}"
                )
            }
        }

        // 3. Physical Cargo Crates in Shop (Must open crate to unpack animals/cages/supplies!)
        if (onGroundFloor && unboxedCrates.isNotEmpty()) {
            var bestCrate: CargoCrateItem? = null
            var bestCrateDist = 4.2f
            for (crate in unboxedCrates) {
                val crx = crate.worldX - px
                val crz = crate.worldZ - pz
                val d = hypot(crx, crz)
                if (d < bestCrateDist) {
                    val dot = (crx * dx + crz * dz) / d.coerceAtLeast(0.01f)
                    if (dot > 0.72f) {
                        bestCrateDist = d
                        bestCrate = crate
                    }
                }
            }
            if (bestCrate != null) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.CARGO_CRATE,
                    label = "Kargo Kutusu: ${bestCrate.label}",
                    subtitle = if (bestCrate.needsCourierCode) {
                        "Kargocuya Kodu (${bestCrate.deliveryCode}) verince açılır!"
                    } else {
                        "Dokunarak kutuyu aç ve içeriği yerleştir!"
                    },
                    crateId = bestCrate.id
                )
            }
        }

        // 3b. Ground floor stations & city desks
        if (onGroundFloor) {
            if (pendingCrateRewards > 0) {
                val crx = 4.5f - px
                val crz = -2.0f - pz
                val crDist = hypot(crx, crz)
                if (crDist < 3.8f && (crx * dx + crz * dz) / crDist.coerceAtLeast(0.01f) > 0.74f) {
                    return CrosshairTarget(
                        kind = CrosshairHitKind.DELIVERY_CRATE,
                        label = "Toptancı Bonus Kolisi ($pendingCrateRewards)",
                        subtitle = "Açarak bonus Dal Darı, İlaç ve Altın al!"
                    )
                }
            }

            // Parked Vehicle outdoors
            if (activeVehicle == VehicleType.NONE && parkedVehicleType != VehicleType.NONE) {
                val pvx = parkedVehicleX - px
                val pvz = parkedVehicleZ - pz
                val pvDist = hypot(pvx, pvz)
                if (pvDist < 4.8f && (pvx * dx + pvz * dz) / pvDist.coerceAtLeast(0.01f) > 0.72f) {
                    return CrosshairTarget(
                        kind = CrosshairHitKind.PARKED_VEHICLE,
                        label = parkedVehicleType.title,
                        subtitle = "Dokunarak araca bin (${parkedVehicleType.speedMps.roundToInt()} m/s)"
                    )
                }
            }

            // Polis Karakolu Desk (X=-42.0, Z=-3.6)
            val psx = -42.0f - px
            val psz = -3.6f - pz
            val psDist = hypot(psx, psz)
            if (psDist < 5.2f && (psx * dx + psz * dz) / psDist.coerceAtLeast(0.01f) > 0.70f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.POLICE_STATION,
                    label = "Polis Karakolu: Komiser Kaya",
                    subtitle = "Hırsız şikayeti yap, bilgi ver & %50 geri ödeme al"
                )
            }

            // Oto, Motor, Tekne & Hava Aracı Galerisi Desk (X=62.5, Z=-3.6)
            val cdx = 62.5f - px
            val cdz = -3.6f - pz
            val cdDist = hypot(cdx, cdz)
            if (cdDist < 5.4f && (cdx * dx + cdz * dz) / cdDist.coerceAtLeast(0.01f) > 0.70f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.CITY_DEALERSHIP,
                    label = "Oto, Tekne & Hava Aracı Galerisi",
                    subtitle = "$TOTAL_BUYABLE_VEHICLES Araç (Tekne, Uçak, Helikopter dahil) & Kargo"
                )
            }

            // Şehir Bankası & Borsa & Soygun Kasası (X=-32.0, Z=-1.5)
            val bkx = -32.0f - px
            val bkz = -1.5f - pz
            val bkDist = hypot(bkx, bkz)
            if (bkDist < 5.8f && (bkx * dx + bkz * dz) / bkDist.coerceAtLeast(0.01f) > 0.68f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.BANK_VAULT,
                    label = "Şehir Bankası & Kuyumcu Kasası",
                    subtitle = "Banka/Borsa veya Gece Soygun Operasyonu!"
                )
            }

            // Uluslararası Dış Ticaret Limanı (X=49.5, Z=12.0)
            val tpx = 49.5f - px
            val tpz = 12.0f - pz
            val tpDist = hypot(tpx, tpz)
            if (tpDist < 5.8f && (tpx * dx + tpz * dz) / tpDist.coerceAtLeast(0.01f) > 0.68f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.TRADE_PORT,
                    label = "Uluslararası Ticaret & Gümrük Limanı",
                    subtitle = "8 Ülke ile İhracat/İthalat & Hisse Borsası"
                )
            }

            // Havaalanı Helipad Pisti (X=-32.5, Z=12.0)
            val hpx = -32.5f - px
            val hpz = 12.0f - pz
            val hpDist = hypot(hpx, hpz)
            if (hpDist < 5.8f && (hpx * dx + hpz * dz) / hpDist.coerceAtLeast(0.01f) > 0.68f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.HELIPAD,
                    label = "Şehir Helipad & Uçuş Pisti",
                    subtitle = "Hava Araçları & Gökyüzü Halkası Yarışları"
                )
            }

            // Uluslararası Havalimanı Terminali (X=-112.0, Z=-57.0)
            val apx = -112.0f - px
            val apz = -57.0f - pz
            val apDist = hypot(apx, apz)
            if (apDist < 12.0f && (apx * dx + apz * dz) / apDist.coerceAtLeast(0.01f) > 0.65f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.SKY_TRAVEL_GATE,
                    label = "Uluslararası Havalimanı & Rota Haritası",
                    subtitle = "Haritayı açıp denizaşırı şehirlere uçuş rotası çiz!"
                )
            }

            // Galaktik Yıldız Limanı & Dünyalar Arası Stargate Portalı (X=135.0, Z=25.0)
            val gpx = 135.0f - px
            val gpz = 25.0f - pz
            val gpDist = hypot(gpx, gpz)
            if (gpDist < 11.5f && (gpx * dx + gpz * dz) / gpDist.coerceAtLeast(0.01f) > 0.55f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.INTERWORLD_PORTAL,
                    label = "Galaktik Yıldız Portalı & Boyut Limanı",
                    subtitle = "Ay, Mars, Atlantis & 8 Evrenle Ticaret + Karaborsa"
                )
            }

            // Beyaz Saray / Ülke Başkanlık Sarayı (X=82.0, Z=-153.5)
            val plx = 82.0f - px
            val plz = -153.5f - pz
            val plDist = hypot(plx, plz)
            if (plDist < 10.5f && (plx * dx + plz * dz) / plDist.coerceAtLeast(0.01f) > 0.56f) {
                val cityIdNow = liveRenderState.player.currentCityId
                val palace = CosmicAndNationCatalog.palaceForCity(cityIdNow)
                val ownedPalace = liveRenderState.governedCountries.any { it.cityId == cityIdNow }
                return CrosshairTarget(
                    kind = CrosshairHitKind.PRESIDENTIAL_PALACE,
                    label = palace.palaceName,
                    subtitle = if (ownedPalace) {
                        "YÖNETİM SENDE • Hazine, Vergi & Kararnameler"
                    } else {
                        "Baskın Düzenle ve ${palace.countryName} Yönetimini Ele Al!"
                    }
                )
            }

            // İso Düğün Alanı - Takı Sandığı (X=-61.5, Z=-226.8)
            val chx = -61.5f - px
            val chz = -226.8f - pz
            val chDist = hypot(chx, chz)
            if (chDist < 5.6f && (chx * dx + chz * dz) / chDist.coerceAtLeast(0.01f) > 0.66f) {
                val raid = liveRenderState.activeWeddingRaid
                return CrosshairTarget(
                    kind = CrosshairHitKind.WEDDING_GIFT_CHEST,
                    label = "Altın Takı Sandığı & Çeyrek Kasa",
                    subtitle = if (raid != null && !raid.chestLootCollected) {
                        "Dokun ve +750 Altın takı sandığını kap!"
                    } else {
                        "Düğün Baskını Menüsünü Aç (İso'nun Kır Düğünü)"
                    }
                )
            }

            // İso Kır Düğünü Sahnesi & Çiçek Tagı (X=-61.5, Z=-231.5) veya DJ Sahnesi (-75.5, -222.0)
            val wvx = -61.5f - px
            val wvz = -231.5f - pz
            val wvDist = hypot(wvx, wvz)
            val djx = -75.5f - px
            val djz = -222.0f - pz
            val djDist = hypot(djx, djz)
            if ((wvDist < 10.0f && (wvx * dx + wvz * dz) / wvDist.coerceAtLeast(0.01f) > 0.56f) ||
                (djDist < 8.5f && (djx * dx + djz * dz) / djDist.coerceAtLeast(0.01f) > 0.56f)
            ) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.WEDDING_VENUE,
                    label = "İso'nun Mafya Kır Düğünü Sahnesi",
                    subtitle = "Orkestra sızması, pasta oyalaması & Takı Baskını!"
                )
            }

            // Ay Üssü Parlayan Ay Kristalleri (4 Düğüm)
            if (px in 162f..228f && pz in 58f..118f) {
                for (i in 0 until 4) {
                    val mcx = (if (i % 2 == 0) 178f + i * 7f else 208f + i * 2.5f) - px
                    val mcz = (68f + i * 9f) - pz
                    val mcDist = hypot(mcx, mcz)
                    if (mcDist < 6.8f && (mcx * dx + mcz * dz) / mcDist.coerceAtLeast(0.01f) > 0.60f) {
                        val ready = moonCrystalCooldowns[i] <= 0f
                        return CrosshairTarget(
                            kind = CrosshairHitKind.MOON_CRYSTAL,
                            label = "Ay Kristali Damarı #${i + 1}",
                            subtitle = if (ready) "Dokun ve nadir Ay Kristali + Altın çıkar!" else "Yeniden kristalleşiyor (${moonCrystalCooldowns[i].roundToInt()}sn)",
                            gridX = i
                        )
                    }
                }
            }

            // Hazine Adası Korsan Sandıkları (4 Sandık)
            if (px in 60f..112f && pz in 166f..220f) {
                for (i in 0 until 4) {
                    val tcx = CHEST_COORDS_X[i] - px
                    val tcz = CHEST_COORDS_Z[i] - pz
                    val tcDist = hypot(tcx, tcz)
                    if (tcDist < 7.8f && (tcx * dx + tcz * dz) / tcDist.coerceAtLeast(0.01f) > 0.60f) {
                        val ready = chestCooldowns[i] <= 0f
                        return CrosshairTarget(
                            kind = CrosshairHitKind.TREASURE_CHEST,
                            label = "Korsan Hazine Sandığı #${i + 1}",
                            subtitle = if (ready) "Sandığı kaz & altın ganimetini çıkar!" else "Yeni hazine gömülüyor (${chestCooldowns[i].roundToInt()}sn)",
                            gridX = i
                        )
                    }
                }
            }

            // Aqua Zoo Bilet Gişesi (-125, 16)
            val zbx = -125.0f - px
            val zbz = 16.0f - pz
            val zbDist = hypot(zbx, zbz)
            if (zbDist < 6.2f && (zbx * dx + zbz * dz) / zbDist.coerceAtLeast(0.01f) > 0.62f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.AQUA_ZOO_BOOTH,
                    label = "Aqua Zoo Bilet & Tünel Gişesi",
                    subtitle = "Biriken ${liveRenderState.zooTicketBankGold} Altını topla & Parkı yönet"
                )
            }

            // Boğaziçi Lüks Villa Kapısı (-72, 16.2)
            val vgx = -72.0f - px
            val vgz = 16.2f - pz
            val vgDist = hypot(vgx, vgz)
            if (vgDist < 6.2f && (vgx * dx + vgz * dz) / vgDist.coerceAtLeast(0.01f) > 0.62f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.LUXURY_VILLA_GATE,
                    label = if (liveRenderState.villaOwned) "Boğaziçi Lüks Malikanen" else "Satılık Lüks Malikane",
                    subtitle = "Villa yükseltmelerini, Koi deresi & helipadini aç"
                )
            }

            // 3D Koleksiyon Eserleri (Her şehirde 20 adet)
            val curCity = liveRenderState.player.currentCityId
            val collectedSet = liveRenderState.collectedRelics
            for (relic in MegaContentCatalog.worldRelics) {
                if (relic.cityId != curCity || relic.id in collectedSet) continue
                val rx = relic.worldX - px
                if (abs(rx) > 5.0f) continue
                val rz = relic.worldZ - pz
                if (abs(rz) > 5.0f) continue
                val ry = relic.worldY - py
                if (abs(ry) > 5.0f) continue
                val rDist = kotlin.math.sqrt(rx * rx + ry * ry + rz * rz)
                if (rDist < 5.0f && (rx * dx + ry * dy + rz * dz) / rDist.coerceAtLeast(0.01f) > 0.70f) {
                    return CrosshairTarget(
                        kind = CrosshairHitKind.WORLD_RELIC,
                        label = "${relic.kind.label}: ${relic.title}",
                        subtitle = "${relic.districtHint} • +${relic.rewardGold} Altın için Dokun!",
                        relicId = relic.id
                    )
                }
            }

            // Zincir Market Şube Noktaları (Dış cephe veya yürüyerek girdiğin iç tezgah!)
            for (br in CityAndChainCatalog.branchesForCity(curCity)) {
                val bx = br.worldX - px
                if (abs(bx) > 8.5f) continue
                val bz = (br.worldZ - 2.3f) - pz
                if (abs(bz) > 8.5f) continue
                val bDist = hypot(bx, bz)
                if (bDist < 8.5f && (bx * dx + bz * dz) / bDist.coerceAtLeast(0.01f) > 0.62f) {
                    val owned = liveRenderState.chainBranches.any { it.id == br.id }
                    return CrosshairTarget(
                        kind = CrosshairHitKind.CHAIN_BRANCH,
                        label = br.name,
                        subtitle = if (owned) "Şuben açık • İçeriden işçi al & gelir topla" else "Kapıdan içeri gir veya şubeyi satın al (${br.purchasePrice} Altın)!"
                    )
                }
            }

            val sx = 4.2f - px
            val sz = 1.7f - pz
            val sDist = hypot(sx, sz)
            if (sDist < 4.0f && (sx * dx + sz * dz) / sDist.coerceAtLeast(0.01f) > 0.76f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.SHOP_SIGN,
                    label = "Dükkan Tabelası: ${if (shopOpen) "AÇIK" else "KAPALI"}",
                    subtitle = "Dokunarak kapıyı aç/kapat"
                )
            }

            val kx = 7.0f - px
            val kz = -2.0f - pz
            val kDist = hypot(kx, kz)
            if (kDist < 4.0f && (kx * dx + kz * dz) / kDist.coerceAtLeast(0.01f) > 0.76f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.COUNTER,
                    label = "Kasa & Yönetim Tableti",
                    subtitle = "Vergi, kira, personel ve güvenlik alarmı"
                )
            }
        }

        // 5. Check 3D Habitats (Floor-filtered 3D distance & dot product)
        var bestHab: HabitatEntity? = null
        var bestDist = 5.5f
        for (h in habitats) {
            val habBaseY = if (h.zone == WorldZone.UPSTAIRS) 4.13f else 0f
            val hy = (habBaseY + 1.15f) - py
            if (abs(hy) > 2.8f) continue
            val hx = h.gridX.toFloat() - px
            val hz = h.gridY.toFloat() - pz
            val d = kotlin.math.sqrt(hx * hx + hy * hy + hz * hz)
            if (d < bestDist) {
                val dot = (hx * dx + hy * dy + hz * dz) / d.coerceAtLeast(0.01f)
                if (dot > 0.78f) {
                    bestDist = d
                    bestHab = h
                }
            }
        }
        if (bestHab != null) {
            val count = creatures.count { it.habitatId == bestHab.id }
            val sub = if (bestHab.type.isAquatic) {
                "$count/${bestHab.type.capacity} Balık • ${String.format("%.1f", bestHab.tempC)}°C • NH₃ ${String.format("%.2f", bestHab.ammonia)}"
            } else {
                "$count/${bestHab.type.capacity} Kuş • Yem %${bestHab.foodLevel.roundToInt()} • Temiz %${bestHab.cleanliness.roundToInt()}"
            }
            return CrosshairTarget(
                kind = CrosshairHitKind.HABITAT,
                label = bestHab.title,
                subtitle = sub,
                habitatId = bestHab.id
            )
        }

        // 5b. Check Personal Bed at (-8.8, -8.6) on ground floor
        if (onGroundFloor) {
            val bx = -8.8f - px
            val bz = -8.6f - pz
            val bDist = hypot(bx, bz)
            if (bDist < 4.0f && (bx * dx + bz * dz) / bDist.coerceAtLeast(0.01f) > 0.76f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.BED,
                    label = "Kişisel Yatak",
                    subtitle = "Uyu, sabahı aç ve yumurtaları hızlandır"
                )
            }

            // 6. Check Tea Gazebos at (1, 11) and (24, -1)
            for (gIdx in 0 until 2) {
                val tx = TEA_GAZEBO_X[gIdx] - px
                val tz = TEA_GAZEBO_Z[gIdx] - pz
                val tDist = hypot(tx, tz)
                if (tDist < 4.5f && (tx * dx + tz * dz) / tDist.coerceAtLeast(0.01f) > 0.76f) {
                    return CrosshairTarget(
                        kind = CrosshairHitKind.TEA_GAZEBO,
                        label = "Mahalle Çay Çardağı",
                        subtitle = "Dinlen, neşelen ve +1 İtibar kazan"
                    )
                }
            }

            // 6b. Check Veterinarian Dr. Selin & Clinic Counter (X=40.5, Z=-3.5)
            val vx = 40.5f - px
            val vz = -3.5f - pz
            val vDist = hypot(vx, vz)
            if (vDist < 5.0f && (vx * dx + vz * dz) / vDist.coerceAtLeast(0.01f) > 0.72f) {
                val sickOrStarving = creatures.count { it.disease != DiseaseType.NONE || it.unfedHours >= 20f || it.health < 85f }
                return CrosshairTarget(
                    kind = CrosshairHitKind.VET_CLINIC,
                    label = "Veteriner Dr. Selin",
                    subtitle = if (sickOrStarving > 0) "$sickOrStarving canlı muayene/tedavi bekliyor!" else "Klinik muayene, vitamin ve ilaç"
                )
            }

            // 6c. Interactive Placed Sandbox Props (Fountain, Bell, Bench / Swing / Pergola)
            for (tile in liveRenderState.tiles.values) {
                val tx = tile.gridX.toFloat() - px
                val tz = tile.gridY.toFloat() - pz
                val dist = hypot(tx, tz)
                if (dist >= 4.4f) continue
                val dot = (tx * dx + tz * dz) / dist.coerceAtLeast(0.01f)
                if (dot <= 0.74f) continue
                when (tile.itemId) {
                    "decor_fountain" -> return CrosshairTarget(
                        kind = CrosshairHitKind.DECOR_FOUNTAIN,
                        label = "Dilek Havuzu & Kuş Şadırvanı",
                        subtitle = "Dilek altını at • Tüm canlılara +4 Bağ & şans bonusu!",
                        gridX = tile.gridX,
                        gridZ = tile.gridY
                    )
                    "decor_feeding_bell" -> return CrosshairTarget(
                        kind = CrosshairHitKind.FEEDING_BELL,
                        label = "Bahçe Besleme Çanı",
                        subtitle = "Çanı çal • Canlıları neşelendir & +4 Bağ kazan!",
                        gridX = tile.gridX,
                        gridZ = tile.gridY
                    )
                    "decor_bench", "decor_swing", "decor_pergola" -> return CrosshairTarget(
                        kind = CrosshairHitKind.PARK_BENCH,
                        label = "Bahçe Dinlenme Köşesi",
                        subtitle = "Oturup dinlen • +1 İtibar & neşe kazan",
                        gridX = tile.gridX,
                        gridZ = tile.gridY
                    )
                }
            }

            // 6d. Boulevard Neighborhood Pedestrians (greet & chat)
            val simT = liveRenderState.simTimeSec
            val p1Cycle = (simT * 1.12f) % 80f
            val ped1X = if (p1Cycle < 40f) -22f + p1Cycle else 18f - (p1Cycle - 40f)
            val p2Cycle = (simT * 0.94f + 16f) % 70f
            val ped2X = if (p2Cycle < 35f) 43f - p2Cycle else 8f + (p2Cycle - 35f)
            val p3Cycle = (simT * 0.88f + 9f) % 96f
            val ped3X = if (p3Cycle < 48f) -12f + p3Cycle else 36f - (p3Cycle - 48f)
            val pedCoords = floatArrayOf(ped1X, 3.55f, ped2X, 4.25f, ped3X, 11.8f)
            for (pIdx in 0 until 3) {
                val nx = pedCoords[pIdx * 2] - px
                val nz = pedCoords[pIdx * 2 + 1] - pz
                val nDist = hypot(nx, nz)
                if (nDist < 4.4f && (nx * dx + nz * dz) / nDist.coerceAtLeast(0.01f) > 0.72f) {
                    return CrosshairTarget(
                        kind = CrosshairHitKind.FRIENDLY_NPC,
                        label = when (pIdx) {
                            0 -> "Mahalle Sakini Can"
                            1 -> "Müşteri Adayı Elif"
                            else -> "Sahil Yürüyüşçüsü Mert"
                        },
                        subtitle = "Selam ver & sohbet et • +8 Altın/XP kazan!"
                    )
                }
            }

            // 7. Check Pier Boats & Water
            val dockBoatDist = hypot(px - 10.5f, pz - 25.0f)
            if (pz > 16.0f && dockBoatDist < 11.5f && dx > -0.15f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.PIER_BOAT_DOCK,
                    label = "İskele Tekne Rıhtımı",
                    subtitle = "Tekne / Yat al veya hemen denize açıl!"
                )
            }
            if (pz > 13.0f && dz > 0.15f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.PIER_WATER,
                    label = "Sahil İskelesi",
                    subtitle = "Oltanı atıp nadir balık ve altın yakala"
                )
            }

            // 7c. Open-Sea Coral Reef Dive Spots
            for ((spotIdx, spot) in WorldExpansionEngine.coralDiveSpots.withIndex()) {
                val csx = spot.first - px
                val csz = spot.second - pz
                val cDist = hypot(csx, csz)
                if (cDist < 11.5f && (csx * dx + csz * dz) / cDist.coerceAtLeast(0.01f) > 0.55f) {
                    return CrosshairTarget(
                        kind = CrosshairHitKind.CORAL_DIVE_SPOT,
                        label = "Mercan Resifi Dalış Noktası #${spotIdx + 1}",
                        subtitle = "Dalışa başla • İnci, mercan & nadir deniz hazinesi topla!"
                    )
                }
            }

            // 8. Ground raycast for Sandbox Building
            if (tool == ActiveTool.BUILD_MODE && dy < -0.05f) {
                val t = (-py / dy).coerceIn(1.5f, 11.0f)
                val gx = (px + dx * t).roundToInt().coerceIn(-27, 48)
                val gz = (pz + dz * t).roundToInt().coerceIn(-19, 12)
                return CrosshairTarget(
                    kind = CrosshairHitKind.SANDBOX_GROUND,
                    label = "İnşa Konumu ($gx, $gz)",
                    subtitle = SpeciesCatalog.sandboxById(liveRenderState.selectedBuildItemId)?.name ?: "Yapı",
                    gridX = gx,
                    gridZ = gz
                )
            }
        } else {
            // Upstairs 2nd Floor Interactive Loft Furniture
            val tvx = -5.5f - px
            val tvy = 5.15f - py
            val tvz = -2.1f - pz
            val tvDist = kotlin.math.sqrt(tvx * tvx + tvy * tvy + tvz * tvz)
            if (tvDist < 4.8f && (tvx * dx + tvy * dy + tvz * dz) / tvDist.coerceAtLeast(0.01f) > 0.72f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.UPSTAIRS_TV,
                    label = "Akıllı Loft TV",
                    subtitle = "Dokunarak kanal değiştir (Belgesel / Kuş Şovu / Akvaryum / Haber)"
                )
            }

            val sfx = -6.5f - px
            val sfy = 4.55f - py
            val sfz = -7.8f - pz
            val sfDist = kotlin.math.sqrt(sfx * sfx + sfy * sfy + sfz * sfz)
            if (sfDist < 4.5f && (sfx * dx + sfy * dy + sfz * dz) / sfDist.coerceAtLeast(0.01f) > 0.70f) {
                return CrosshairTarget(
                    kind = CrosshairHitKind.UPSTAIRS_SOFA,
                    label = "Loft L-Koltuk",
                    subtitle = "Dinlen & canlılara +6 Keyif kazandır"
                )
            }
        }

        return CrosshairTarget()
    }

    fun setMoveJoystick(x: Float, y: Float) {
        moveStickX = x.coerceIn(-1f, 1f)
        moveStickY = y.coerceIn(-1f, 1f)
    }

    fun setVehicleSteer(steer: Float) {
        vehicleSteerInput = steer.coerceIn(-1f, 1f)
    }

    fun setVehicleThrottle(throttle: Float) {
        vehicleThrottleInput = throttle.coerceIn(-1f, 1f)
    }

    fun toggleVehicleCamera() {
        soundEngine.playUiPop()
        mutateState { st ->
            val nextCockpit = !st.vehicleCockpitView
            st.copy(
                vehicleCockpitView = nextCockpit,
                toastMessage = if (nextCockpit) "İç Kokpit Kamerası" else "3. Şahıs Dış Araç Kamerası"
            )
        }
    }

    fun honkVehicleHorn() {
        val v = liveRenderState.player.activeVehicle
        soundEngine.playVehicleHorn(
            isAircraft = v.isAircraft,
            isBoat = v.isWatercraft && !v.isAircraft
        )
    }

    fun toggleSprint() {
        soundEngine.playUiPop()
        mutateState { it.copy(isSprinting = !it.isSprinting) }
    }

    fun addLookDelta(dYawDeg: Float, dPitchDeg: Float) {
        synchronized(stateLock) {
            val st = liveRenderState
            liveRenderState = st.copy(
                yawDeg = (st.yawDeg + dYawDeg) % 360f,
                pitchDeg = (st.pitchDeg + dPitchDeg).coerceIn(-42f, 45f)
            )
        }
    }

    fun triggerCrosshairAction() {
        toolSwing = 1.0f
        val s = liveRenderState
        val target = s.crosshairTarget
        when (target.kind) {
            CrosshairHitKind.THIEF -> catchActiveThief()
            CrosshairHitKind.POLICE -> openPanel(ActivePanel.POLICE_ENCOUNTER)
            CrosshairHitKind.COURIER -> openPanel(ActivePanel.COURIER_CODE)
            CrosshairHitKind.CARGO_CRATE -> target.crateId?.let { unpackCargoCrate(it) }
            CrosshairHitKind.POLICE_STATION -> openPanel(ActivePanel.POLICE_STATION)
            CrosshairHitKind.CITY_DEALERSHIP -> openPanel(ActivePanel.VEHICLE_CARGO)
            CrosshairHitKind.BANK_VAULT -> openPanel(ActivePanel.HEIST_ACTIVITIES)
            CrosshairHitKind.TRADE_PORT -> openPanel(ActivePanel.GLOBAL_TRADE)
            CrosshairHitKind.HELIPAD -> openPanel(ActivePanel.VEHICLE_CARGO)
            CrosshairHitKind.SKY_TRAVEL_GATE -> openPanel(ActivePanel.WORLD_MAP)
            CrosshairHitKind.CHAIN_BRANCH -> openPanel(ActivePanel.STAFF_UPGRADES)
            CrosshairHitKind.WORLD_RELIC -> target.relicId?.let { collectWorldRelic(it) }
            CrosshairHitKind.CARGO_DROP -> openDeliveryVerify()
            CrosshairHitKind.PARKED_VEHICLE -> toggleMountVehicle()
            CrosshairHitKind.CUSTOMER -> openPanel(ActivePanel.HAGGLE_COUNTER)
            CrosshairHitKind.DELIVERY_CRATE -> openDeliveryCrate()
            CrosshairHitKind.SHOP_SIGN -> toggleShopOpen()
            CrosshairHitKind.COUNTER -> openPanel(ActivePanel.STAFF_UPGRADES)
            CrosshairHitKind.BED -> sleepInBed()
            CrosshairHitKind.TEA_GAZEBO -> restAtTeaGarden()
            CrosshairHitKind.PIER_WATER -> openPanel(ActivePanel.PIER_FISHING)
            CrosshairHitKind.PIER_BOAT_DOCK -> openBoatDealership()
            CrosshairHitKind.VET_CLINIC -> openPanel(ActivePanel.VET_CLINIC)
            CrosshairHitKind.DECOR_FOUNTAIN -> tossCoinInFountain(target.gridX, target.gridZ)
            CrosshairHitKind.PARK_BENCH -> restOnBench()
            CrosshairHitKind.FEEDING_BELL -> ringFeedingBell(target.gridX, target.gridZ)
            CrosshairHitKind.FRIENDLY_NPC -> greetFriendlyNpc()
            CrosshairHitKind.UPSTAIRS_TV -> cycleUpstairsTvChannel()
            CrosshairHitKind.UPSTAIRS_SOFA -> restOnUpstairsSofa()
            CrosshairHitKind.CORAL_DIVE_SPOT -> openPanel(ActivePanel.CORAL_DIVE)
            CrosshairHitKind.INTERWORLD_PORTAL -> openPanel(ActivePanel.INTERWORLD_TRADE)
            CrosshairHitKind.PRESIDENTIAL_PALACE -> openPanel(ActivePanel.PALACE_GOVERNANCE)
            CrosshairHitKind.WEDDING_VENUE -> openPanel(ActivePanel.WEDDING_RAID)
            CrosshairHitKind.WEDDING_GIFT_CHEST -> collectWeddingChestInWorld()
            CrosshairHitKind.MOON_CRYSTAL -> harvestMoonCrystal(target.gridX)
            CrosshairHitKind.TREASURE_CHEST -> digTreasureChest(target.gridX)
            CrosshairHitKind.AQUA_ZOO_BOOTH -> openPanel(ActivePanel.VILLA_ZOO)
            CrosshairHitKind.LUXURY_VILLA_GATE -> openPanel(ActivePanel.VILLA_ZOO)
            CrosshairHitKind.HABITAT -> {
                val hab = s.habitats.firstOrNull { it.id == target.habitatId }
                if (hab != null) applyToolOnHabitat(hab)
            }
            CrosshairHitKind.SANDBOX_GROUND -> {
                if (s.activeTool == ActiveTool.BUILD_MODE) {
                    placeSandboxItemAt(target.gridX, target.gridZ, s.selectedBuildItemId)
                }
            }
            CrosshairHitKind.NONE -> {
                if (s.activeTool == ActiveTool.BUILD_MODE) {
                    val yawRad = Math.toRadians(s.yawDeg.toDouble())
                    val gx = (s.playerX + sin(yawRad) * 3.5).roundToInt().coerceIn(-27, 48)
                    val gz = (s.playerZ - cos(yawRad) * 3.5).roundToInt().coerceIn(-19, 12)
                    placeSandboxItemAt(gx, gz, s.selectedBuildItemId)
                }
            }
        }
    }

    fun openDeliveryCrate() {
        val pending = liveRenderState.pendingCrateRewards
        if (pending <= 0) {
            showToast("Şu an açılacak kargo kolisi yok. Toptancıdan sipariş verin!")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(4.5f, 1.0f, -2.0f, 16, Color(0xFFFFD54F), kind = 4)
        mutateState { st ->
            val p = st.player
            val nextXp = p.xp + 20
            st.copy(
                pendingCrateRewards = (st.pendingCrateRewards - 1).coerceAtLeast(0),
                player = p.copy(
                    milletCount = p.milletCount + 2,
                    medicineCount = p.medicineCount + 1,
                    gold = p.gold + 45,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(p.level)
                ),
                toastMessage = "Kargo kolisi açıldı! +2 Dal Darı, +1 İlaç ve +45 Altın iade bonusu!"
            )
        }
        dirtySave = true
    }

    fun quickCareAllHabitats() {
        val s = liveRenderState
        if (s.habitats.isEmpty()) return
        soundEngine.playWaterSplash()
        var caredCount = 0
        val updatedHabitats = s.habitats.map { h ->
            if (h.type.isAquatic) {
                if (h.algaeLevel > 10f || h.ammonia > 0.25f || h.waterFillPercent < 98f) {
                    caredCount++
                    h.copy(
                        algaeLevel = 0f,
                        filterDirtiness = 5f,
                        ammonia = h.ammonia * 0.65f,
                        nitrite = h.nitrite * 0.65f,
                        nitrate = h.nitrate * 0.70f,
                        waterFillPercent = 100f,
                        oxygen = (h.oxygen + 12f).coerceAtMost(100f)
                    )
                } else h
            } else {
                if (h.foodLevel < 90f || h.waterFreshness < 90f || h.cleanliness < 90f) {
                    caredCount++
                    h.copy(foodLevel = 100f, waterFreshness = 100f, cleanliness = 100f)
                } else h
            }
        }
        val nowMs = System.currentTimeMillis()
        val updatedCreatures = s.creatures.map { cr ->
            cr.copy(
                hunger = (cr.hunger + 35f).coerceAtMost(100f),
                thirst = 100f,
                lastFedMs = nowMs,
                unfedHours = 0f
            )
        }
        val nextRating = computeShopRating(updatedHabitats, updatedCreatures)
        mutateState { st ->
            val p = st.player
            val xpGain = (caredCount * 8).coerceAtLeast(10)
            st.copy(
                habitats = updatedHabitats,
                creatures = updatedCreatures,
                shopRating = nextRating,
                player = p.copy(
                    xp = p.xp + xpGain,
                    reputation = p.reputation + if (caredCount > 0) 1 else 0
                ),
                toastMessage = if (caredCount > 0) {
                    "Hızlı Dükkan Bakımı tamamlandı ($caredCount alan tazelendi, Puan: ★ ${String.format("%.1f", nextRating)})!"
                } else {
                    "Tüm kafesler ve akvaryumlar zaten pırıl pırıl!"
                }
            )
        }
        advanceQuest("feed", 1)
        advanceQuest("clean", 1)
        dirtySave = true
    }

    fun openNetCatchForHabitat(habitatId: Long) {
        val s = liveRenderState
        val firstFish = s.creatures.firstOrNull { it.habitatId == habitatId && it.kind == CreatureKind.FISH }
        if (firstFish == null) {
            showToast("Bu akvaryumda kepçeyle yakalanacak balık yok!")
            return
        }
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                selectedHabitatId = habitatId,
                netCatchTargetCreatureId = firstFish.id,
                activePanel = ActivePanel.NET_CATCH_GAME
            )
        }
    }

    fun sleepInBed() {
        soundEngine.playUiPop()
        particles.spawnBurst3D(-8.8f, 1.1f, -8.6f, 12, Color(0xFF90CAF9), kind = 0)
        val trNow = TurkeyClock.snapshot(System.currentTimeMillis())
        mutateState { st ->
            val p = st.player
            val nextDay = p.dayCount + 1
            var nextTaxDue = p.taxDue
            var nextOverdue = p.taxOverdueDays
            if (!p.creativeMode) {
                if (nextTaxDue > 0) nextOverdue += 1
                nextTaxDue += SimulationTicker.computeDailyTax(nextDay, st.habitats.size, st.creatures.size)
            }
            val msg = if (!p.creativeMode && nextTaxDue > 0 && nextOverdue >= 2) {
                "Dinlendiniz! Türkiye Saati: ${trNow.formattedTime} (${trNow.season.title}) • DİKKAT: $nextTaxDue Altın vergi borcu!"
            } else {
                "Dinlendiniz! Canlılar %100 dinlendi, yumurtalar hızlandı (TR ${trNow.formattedTime} • ${trNow.season.title})."
            }
            st.copy(
                player = p.copy(
                    dayCount = nextDay,
                    calendarDay = ((p.calendarDay) % 28) + 1,
                    timeOfDay = trNow.timeOfDay,
                    lastTurkeyDateKey = trNow.dateKey,
                    xp = p.xp + 20,
                    taxDue = nextTaxDue,
                    taxOverdueDays = nextOverdue
                ),
                creatures = st.creatures.map { it.copy(rest = 100f) },
                eggs = st.eggs.map { if (it.fertile) it.copy(progress = (it.progress + 12f).coerceAtMost(99f)) else it },
                toastMessage = msg
            )
        }
        dirtySave = true
    }

    fun catchActiveThief() {
        val thief = liveRenderState.activeThief ?: return
        val dist = hypot(thief.worldX - liveRenderState.playerX, thief.worldZ - liveRenderState.playerZ)
        if (dist > 6.5f) {
            showToast("Hırsıza biraz daha yaklaşın!")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(thief.worldX, 1.3f, thief.worldZ, 14, Color(0xFFFFD54F), kind = 4)
        thiefCooldownSec = 110f
        val reward = thief.stolenGold + 150
        mutateState { st ->
            val rescued = st.stolenCreatureStash
            val restoredCreatures = if (rescued != null && st.creatures.none { it.id == rescued.id }) {
                st.creatures + rescued.copy(posX = 0.5f, posY = 0.5f)
            } else {
                st.creatures
            }
            val msg = if (rescued != null) {
                "HIRSIZ YAKALANDI! '${rescued.name}' kurtarıldı ve +150 Altın ödül kazandın!"
            } else {
                "HIRSIZ YAKALANDI! Çalınan altınlar + 150 Altın ödül alındı!"
            }
            st.copy(
                activeThief = null,
                stolenCreatureStash = null,
                creatures = restoredCreatures,
                player = st.player.copy(
                    gold = st.player.gold + reward,
                    reputation = st.player.reputation + 5,
                    xp = st.player.xp + 45,
                    thievesCaught = st.player.thievesCaught + 1
                ),
                toastMessage = msg
            )
        }
        dirtySave = true
    }

    fun toggleShopOpen() {
        soundEngine.playUiPop()
        mutateState { st ->
            val next = !st.player.shopOpen
            val msg = when {
                !next -> "Dükkan KAPATILDI! Huzurlu bakım zamanı."
                st.creatures.isEmpty() -> "Dükkan AÇILDI! Şimdi Toptancıdan ilk kuş veya balığını al!"
                else -> "Dükkan AÇILDI! Müşteriler bekleniyor."
            }
            st.copy(
                player = st.player.copy(shopOpen = next),
                activeCustomer = if (next) st.activeCustomer ?: spawnCustomer(st.player, st.creatures, st.shopRating) else null,
                toastMessage = msg
            )
        }
        dirtySave = true
    }

    fun buySecurityAlarm() {
        val s = liveRenderState
        val cost = 350
        if (s.player.hasSecurityAlarm) return
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("Güvenlik alarmı için $cost Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                    hasSecurityAlarm = true
                ),
                toastMessage = "Güvenlik Alarmı kuruldu! Hırsız girince anında uyarır ve yavaşlatır."
            )
        }
        dirtySave = true
    }

    private fun persistSnapshot(state: WorldUiState) {
        viewModelScope.launch(Dispatchers.IO) {
            repo.saveWorldSnapshot(state.player, state.habitats, state.creatures, state.eggs)
        }
    }

    fun saveNow() {
        persistSnapshot(liveRenderState)
    }

    override fun onCleared() {
        saveNow()
        soundEngine.shutdown()
        super.onCleared()
    }

    fun clearToast() {
        mutateState { it.copy(toastMessage = null) }
    }

    fun showToast(msg: String) {
        mutateState { it.copy(toastMessage = msg) }
    }

    fun jumpToZone(zone: WorldZone) {
        soundEngine.playUiPop()
        val floorY = when (zone) {
            WorldZone.UPSTAIRS -> 4.13f
            WorldZone.MOON_BASE -> 0.25f
            WorldZone.TREASURE_ISLAND -> 0.65f
            WorldZone.AQUA_ZOO, WorldZone.LUXURY_VILLA -> 0.20f
            else -> 0f
        }
        val yaw = when (zone) {
            WorldZone.ROOM -> 0f
            WorldZone.SHOP -> 0f
            WorldZone.UPSTAIRS -> -90f
            WorldZone.STREET -> 180f
            WorldZone.SANDBOX -> 0f
            WorldZone.VET_CLINIC -> 0f
            WorldZone.POLICE_STATION -> 0f
            WorldZone.CITY_CENTER -> 0f
            WorldZone.BANK_PLAZA -> 0f
            WorldZone.TRADE_PORT -> 180f
            WorldZone.AIRPORT_HELIPAD -> 180f
            WorldZone.CITY_AIRPORT -> 90f
            WorldZone.CENTRAL_PARK -> 0f
            WorldZone.NORTH_VILLAS -> 0f
            WorldZone.LOGISTICS_HUB -> 180f
            WorldZone.EAST_PLAZA -> -90f
            WorldZone.CAPITOL_PALACE -> 0f
            WorldZone.WEDDING_GARDEN -> 0f
            WorldZone.COSMIC_PORT -> 180f
            WorldZone.PIER -> 180f
            WorldZone.OPEN_SEA -> 180f
            WorldZone.MOON_BASE -> 0f
            WorldZone.TREASURE_ISLAND -> 0f
            WorldZone.AQUA_ZOO -> 180f
            WorldZone.LUXURY_VILLA -> 180f
        }
        mutateState { st ->
            val v = st.player.activeVehicle
            val isOpenSea = zone == WorldZone.OPEN_SEA
            val forcedSeaDismount = isOpenSea && v != VehicleType.NONE && !v.isWatercraft && !v.isAircraft && v.styleTag != "ATV"
            val dismountOutside = (v != VehicleType.NONE && isInsideSmallBuildingRoom(zone.worldX, zone.worldZ, floorY)) || forcedSeaDismount
            val targetFlightY = when {
                isOpenSea && (v == VehicleType.NONE || forcedSeaDismount) -> -0.55f
                v.isAircraft && !dismountOutside -> v.flightAltitude + st.flightAltitudeAdjust
                else -> floorY
            }
            val safeParkX = if (forcedSeaDismount) 6.5f else zone.worldX
            val safeParkZ = if (forcedSeaDismount) 12.2f else 4.2f
            val (safeZoneX, safeZoneZ) = if (!isOpenSea && zone != WorldZone.UPSTAIRS &&
                !isWalkableWithMargin(zone.worldX, zone.worldZ, floorY, st.habitats, margin = 0.26f, cityId = st.player.currentCityId)
            ) {
                resolveClosestWalkable(zone.worldX, zone.worldZ, floorY, st.habitats, margin = 0.26f, cityId = st.player.currentCityId)
            } else {
                zone.worldX to zone.worldZ
            }
            st.copy(
                activeZone = zone,
                playerX = safeZoneX,
                playerFloorY = targetFlightY,
                playerY = targetFlightY + 1.64f,
                playerZ = safeZoneZ,
                yawDeg = yaw,
                pitchDeg = -4f,
                activePanel = ActivePanel.NONE,
                player = if (dismountOutside) {
                    st.player.copy(
                        activeVehicle = VehicleType.NONE,
                        parkedVehicleType = v,
                        parkedVehicleX = safeParkX,
                        parkedVehicleZ = safeParkZ
                    )
                } else st.player,
                toastMessage = if (forcedSeaDismount) "Kara aracın iskeleye park edildi, açık denizdesin!" else st.toastMessage
            )
        }
    }

    fun selectTool(tool: ActiveTool) {
        soundEngine.playUiPop()
        mutateState { it.copy(activeTool = tool) }
    }

    fun selectBuildItem(itemId: String) {
        soundEngine.playUiPop()
        mutateState { it.copy(selectedBuildItemId = itemId, activeTool = ActiveTool.BUILD_MODE) }
    }

    fun openPanel(panel: ActivePanel) {
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                activePanel = panel,
                preferredVehicleFilter = if (panel == ActivePanel.VEHICLE_CARGO) it.preferredVehicleFilter else 0,
                wholesaleTargetHabitatId = if (panel == ActivePanel.SHOP_CATALOG) it.wholesaleTargetHabitatId else null
            )
        }
    }

    fun openBoatDealership() {
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                activePanel = ActivePanel.VEHICLE_CARGO,
                preferredVehicleFilter = 4
            )
        }
    }

    fun setVehicleFilter(filterIdx: Int) {
        mutateState { it.copy(preferredVehicleFilter = filterIdx) }
    }

    fun setMapWaypoint(x: Float?, z: Float?, label: String?) {
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                mapWaypointX = x,
                mapWaypointZ = z,
                mapWaypointLabel = label,
                toastMessage = if (label != null) "Rota işaretlendi: $label (Pusula ve haritadan takip et)" else "Rota işareti temizlendi."
            )
        }
    }

    fun openWholesaleForHabitat(habitatId: Long) {
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                selectedHabitatId = habitatId,
                wholesaleTargetHabitatId = habitatId,
                activePanel = ActivePanel.SHOP_CATALOG
            )
        }
    }

    fun closePanel() {
        mutateState { it.copy(activePanel = ActivePanel.NONE, wholesaleTargetHabitatId = null) }
    }

    fun updateCoopWorldOverlay(roomCode: String?, myUserId: String, players: List<CoopRenderPlayer>) {
        val cur = liveRenderState
        if (cur.coopRoomCode == roomCode && cur.coopMyUserId == myUserId && cur.coopPlayers == players) return
        mutateState {
            it.copy(
                coopRoomCode = roomCode,
                coopMyUserId = myUserId,
                coopPlayers = players
            )
        }
    }

    fun teleportToCoopPlayer(
        targetX: Float,
        targetY: Float,
        targetZ: Float,
        targetCityId: String,
        targetNickname: String
    ) {
        soundEngine.playUiPop()
        val safeCity = CityAndChainCatalog.cityById(targetCityId).id
        mutateState { st ->
            val offsetX = targetX + 1.8f
            val offsetZ = targetZ + 1.2f
            st.copy(
                player = st.player.copy(currentCityId = safeCity),
                playerX = offsetX,
                playerFloorY = targetY,
                playerY = targetY + 1.64f,
                playerZ = offsetZ,
                activePanel = ActivePanel.NONE,
                toastMessage = "$targetNickname oyuncusunun yanına ışınlandın!"
            )
        }
        dirtySave = true
    }

    fun spendGoldForCoopGift(amount: Int, targetName: String): Boolean {
        val cur = liveRenderState
        if (cur.player.gold < amount && !cur.player.creativeMode) {
            showToast("$targetName oyuncusuna hediye için $amount Altın gerekli.")
            return false
        }
        if (!cur.player.creativeMode) {
            mutateState { st ->
                st.copy(player = st.player.copy(gold = (st.player.gold - amount).coerceAtLeast(0)))
            }
            dirtySave = true
        }
        soundEngine.playCoinChime()
        return true
    }

    fun receiveCoopGift(amount: Int, senderName: String) {
        if (amount <= 0) return
        soundEngine.playCoinChime()
        val cur = liveRenderState
        particles.spawnBurst3D(cur.playerX, cur.playerFloorY + 1.2f, cur.playerZ, 20, Color(0xFFFFD54F), kind = 2)
        mutateState { st ->
            st.copy(
                player = st.player.copy(gold = st.player.gold + amount),
                toastMessage = "$senderName sana +$amount Altın hediye gönderdi!"
            )
        }
        dirtySave = true
    }

    fun togglePhotoMode() {
        mutateState { it.copy(photoMode = !it.photoMode) }
    }

    fun toggleSound() {
        val next = !liveRenderState.player.soundEnabled
        soundEngine.enabled = next
        mutateState { it.copy(player = it.player.copy(soundEnabled = next)) }
        dirtySave = true
    }

    fun toggleCreativeMode() {
        val next = !liveRenderState.player.creativeMode
        mutateState {
            it.copy(
                player = it.player.copy(creativeMode = next),
                toastMessage = if (next) "Yaratıcı Mod Açık: Sınırsız İnşa & Katalog!" else "Normal Ekonomi Moduna Dönüldü"
            )
        }
        dirtySave = true
    }

    fun applyToolOnHabitat(habitat: HabitatEntity) {
        val s = liveRenderState
        val firstCreature = s.creatures.firstOrNull { it.habitatId == habitat.id }
        when (s.activeTool) {
            ActiveTool.INTERACT -> {
                soundEngine.playUiPop()
                if (!habitat.type.isAquatic && firstCreature != null) {
                    val sp = SpeciesCatalog.birdById(firstCreature.speciesId)
                    soundEngine.playRealisticBirdCall(sp.id, sp.songPitchHz)
                } else {
                    soundEngine.playWaterSplash()
                }
                mutateState {
                    it.copy(
                        selectedHabitatId = habitat.id,
                        selectedCreatureId = firstCreature?.id,
                        activePanel = ActivePanel.HABITAT_DETAIL
                    )
                }
            }
            ActiveTool.FEED_BIRD -> feedBirdsInHabitat(habitat.id, useMillet = false)
            ActiveTool.WATER_BIRD -> refreshBirdWater(habitat.id)
            ActiveTool.CLEAN_CAGE -> cleanCage(habitat.id)
            ActiveTool.COVER_CAGE -> toggleCageCover(habitat.id)
            ActiveTool.FREE_FLIGHT -> toggleFreeFlightInHabitat(habitat.id)
            ActiveTool.FEED_FISH -> feedFishInTank(habitat.id)
            ActiveTool.SIPHON_TANK -> siphonWaterChange(habitat.id)
            ActiveTool.ALGAE_SCRAPE -> scrapeAlgaeAndFilter(habitat.id)
            ActiveTool.NET_CATCH -> {
                if (habitat.type.isAquatic && firstCreature != null) {
                    mutateState {
                        it.copy(
                            selectedHabitatId = habitat.id,
                            netCatchTargetCreatureId = firstCreature.id,
                            activePanel = ActivePanel.NET_CATCH_GAME
                        )
                    }
                } else {
                    showToast("Kepçe sadece balık akvaryumlarında veya göletlerde kullanılır!")
                }
            }
            ActiveTool.TREAT_VET -> {
                if (firstCreature != null) {
                    treatCreatureDisease(firstCreature.id, useCopper = false, useAntibiotic = true)
                }
            }
            ActiveTool.BUILD_MODE -> Unit
        }
    }

    fun feedBirdsInHabitat(habitatId: Long, useMillet: Boolean, customFeedId: String? = null) {
        val s = liveRenderState
        if (useMillet && s.player.milletCount <= 0 && !s.player.creativeMode) {
            showToast("Dal darı kalmadı! Toptancıdan veya 200 Çeşit Yem Merkezinden alabilirsiniz.")
            return
        }
        val requestedFeed = when {
            customFeedId != null -> FeedCatalog.resolveForBird(customFeedId)
            useMillet -> FeedCatalog.resolveForBird("bird_golden_millet")
            else -> FeedCatalog.resolveForBird(s.activeBirdFeedId)
        }
        val stockCount = s.feedStocks[requestedFeed.id] ?: 0
        val effectiveFeed = if (
            requestedFeed.isFreeBasic ||
            s.player.creativeMode ||
            stockCount > 0 ||
            (useMillet && s.player.milletCount > 0)
        ) {
            requestedFeed
        } else {
            FeedCatalog.resolveForBird(FeedCatalog.DEFAULT_BIRD_FEED_ID)
        }
        val hab = liveRenderState.habitats.firstOrNull { it.id == habitatId }
        if (hab != null) {
            val baseY = if (hab.zone == WorldZone.UPSTAIRS) 4.13f else 0f
            particles.spawnBurst3D(hab.gridX.toFloat(), baseY + 1.45f, hab.gridY.toFloat(), 10, effectiveFeed.badgeColor, kind = 3)
        }
        val firstBird = s.creatures.firstOrNull { it.habitatId == habitatId && it.kind == CreatureKind.BIRD }
        val feedSp = firstBird?.let { SpeciesCatalog.birdById(it.speciesId) }
        soundEngine.playRealisticBirdCall(feedSp?.id ?: "budgie", feedSp?.songPitchHz ?: 2200f)
        val nowMs = System.currentTimeMillis()
        mutateState { st ->
            val updatedStocks = st.feedStocks.toMutableMap()
            if (!effectiveFeed.isFreeBasic && !st.player.creativeMode) {
                val cur = updatedStocks[effectiveFeed.id] ?: 0
                if (cur > 0) updatedStocks[effectiveFeed.id] = cur - 1
            }
            val nextMillet = if (effectiveFeed.id == "bird_golden_millet" && !st.player.creativeMode) {
                (st.player.milletCount - 1).coerceAtLeast(0)
            } else st.player.milletCount
            val nextBirdFeedId = if (
                effectiveFeed.id == st.activeBirdFeedId &&
                !effectiveFeed.isFreeBasic &&
                (updatedStocks[effectiveFeed.id] ?: 0) <= 0
            ) FeedCatalog.DEFAULT_BIRD_FEED_ID else st.activeBirdFeedId
            st.copy(
                player = st.player.copy(
                    milletCount = nextMillet,
                    xp = st.player.xp + 8 + effectiveFeed.rarityTier * 2
                ),
                feedStocks = updatedStocks,
                activeBirdFeedId = nextBirdFeedId,
                discoveredFeedIds = st.discoveredFeedIds + effectiveFeed.id,
                habitats = st.habitats.map { if (it.id == habitatId) it.copy(foodLevel = 100f) else it },
                creatures = st.creatures.map {
                    if (it.habitatId == habitatId && it.kind == CreatureKind.BIRD) {
                        it.copy(
                            hunger = (it.hunger + effectiveFeed.hungerGain).coerceAtMost(100f),
                            bond = (it.bond + effectiveFeed.bondGain).coerceAtMost(100f),
                            health = (it.health + effectiveFeed.healthGain).coerceAtMost(100f),
                            funScore = (it.funScore + effectiveFeed.funGain).coerceAtMost(100f),
                            lastFedMs = nowMs,
                            unfedHours = 0f
                        )
                    } else it
                },
                toastMessage = if (effectiveFeed.id == requestedFeed.id) {
                    "${effectiveFeed.name} verildi! (+${effectiveFeed.hungerGain.roundToInt()} Açlık, +${effectiveFeed.bondGain.roundToInt()} Bağ)"
                } else {
                    "${requestedFeed.name} tükendi, standart kuş yemi verildi!"
                }
            )
        }
        advanceQuest("feed", 1)
        dirtySave = true
    }

    fun refreshBirdWater(habitatId: Long) {
        soundEngine.playWaterSplash()
        mutateState { st ->
            st.copy(
                habitats = st.habitats.map { if (it.id == habitatId) it.copy(waterFreshness = 100f) else it },
                creatures = st.creatures.map {
                    if (it.habitatId == habitatId && it.kind == CreatureKind.BIRD) it.copy(thirst = 100f) else it
                },
                toastMessage = "Suluklar taze suyla yenilendi."
            )
        }
        dirtySave = true
    }

    fun cleanCage(habitatId: Long) {
        soundEngine.playUiPop()
        liveRenderState.habitats.firstOrNull { it.id == habitatId }?.let { hab ->
            val baseY = if (hab.zone == WorldZone.UPSTAIRS) 4.13f else 0f
            particles.spawnBurst3D(hab.gridX.toFloat(), baseY + 1.35f, hab.gridY.toFloat(), 10, Color(0xFF81C784), kind = 0)
        }
        mutateState { st ->
            st.copy(
                player = st.player.copy(xp = st.player.xp + 10),
                habitats = st.habitats.map { if (it.id == habitatId) it.copy(cleanliness = 100f) else it },
                toastMessage = "Kafes tabanı tertemiz temizlendi!"
            )
        }
        advanceQuest("clean", 1)
        dirtySave = true
    }

    fun toggleCageCover(habitatId: Long) {
        soundEngine.playUiPop()
        mutateState { st ->
            val hab = st.habitats.firstOrNull { it.id == habitatId } ?: return@mutateState st
            val nextCovered = !hab.isCovered
            st.copy(
                habitats = st.habitats.map { if (it.id == habitatId) it.copy(isCovered = nextCovered) else it },
                toastMessage = if (nextCovered) "Gece örtüsü örtüldü, kuşlar dinleniyor." else "Gece örtüsü açıldı, günaydın!"
            )
        }
        dirtySave = true
    }

    fun toggleFreeFlightInHabitat(habitatId: Long) {
        val flyer = liveRenderState.creatures.firstOrNull { it.habitatId == habitatId && it.kind == CreatureKind.BIRD }
        val flySp = flyer?.let { SpeciesCatalog.birdById(it.speciesId) }
        soundEngine.playRealisticBirdCall(flySp?.id ?: "cockatiel", flySp?.songPitchHz ?: 2000f)
        mutateState { st ->
            val hasFlying = st.creatures.any { it.habitatId == habitatId && it.isFreeFlying }
            val nextFly = !hasFlying
            st.copy(
                creatures = st.creatures.map {
                    if (it.habitatId == habitatId && it.kind == CreatureKind.BIRD) {
                        it.copy(
                            isFreeFlying = nextFly,
                            funScore = (it.funScore + 16f).coerceAtMost(100f),
                            bond = (it.bond + 4f).coerceAtMost(100f)
                        )
                    } else it
                },
                toastMessage = if (nextFly) "Kafes kapısı açıldı! Kuşlar özgürce uçuyor." else "Kuşlar çağrınızla tüneğe geri döndü."
            )
        }
        dirtySave = true
    }

    fun petBird(creatureId: Long) {
        val c = liveRenderState.creatures.firstOrNull { it.id == creatureId } ?: return
        val sp = SpeciesCatalog.birdById(c.speciesId)
        soundEngine.playRealisticBirdCall(sp.id, sp.songPitchHz)
        mutateState { st ->
            st.copy(
                creatures = st.creatures.map {
                    if (it.id == creatureId) {
                        it.copy(
                            bond = (it.bond + 7f).coerceAtMost(100f),
                            social = (it.social + 15f).coerceAtMost(100f),
                            funScore = (it.funScore + 12f).coerceAtMost(100f)
                        )
                    } else it
                },
                toastMessage = "${c.name} okşanmaktan çok mutlu oldu!"
            )
        }
        dirtySave = true
    }

    fun toggleHabitatAccessory(habitatId: Long, accessory: String) {
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                habitats = st.habitats.map { h ->
                    if (h.id != habitatId) h else when (accessory) {
                        "bath" -> h.copy(hasBath = !h.hasBath)
                        "cuttlebone" -> h.copy(hasCuttlebone = !h.hasCuttlebone)
                        "heater" -> h.copy(hasHeater = !h.hasHeater)
                        "filter" -> h.copy(hasFilter = !h.hasFilter)
                        "airstone" -> h.copy(hasAirStone = !h.hasAirStone)
                        "co2" -> h.copy(hasCo2 = !h.hasCo2)
                        "light" -> h.copy(lightOn = !h.lightOn)
                        else -> h
                    }
                }
            )
        }
        dirtySave = true
    }

    fun setTankTargetTemp(habitatId: Long, tempC: Float) {
        mutateState { st ->
            st.copy(
                habitats = st.habitats.map {
                    if (it.id == habitatId) it.copy(targetTempC = tempC.coerceIn(14f, 32f)) else it
                }
            )
        }
        dirtySave = true
    }

    fun setTankSubstrate(habitatId: Long, substrate: String) {
        mutateState { st ->
            st.copy(
                habitats = st.habitats.map { if (it.id == habitatId) it.copy(substrateType = substrate) else it },
                toastMessage = "Taban kumu güncellendi: $substrate"
            )
        }
        dirtySave = true
    }

    fun addPlantToTank(habitatId: Long, plantId: String) {
        val plant = SpeciesCatalog.plantById(plantId) ?: return
        val s = liveRenderState
        if (s.player.gold < plant.price && !s.player.creativeMode) {
            showToast("Yeterli altın yok (${plant.price} Altın).")
            return
        }
        soundEngine.playWaterSplash()
        mutateState { st ->
            st.copy(
                player = st.player.copy(gold = if (st.player.creativeMode) st.player.gold else st.player.gold - plant.price),
                habitats = st.habitats.map { h ->
                    if (h.id != habitatId) h else {
                        val list = h.plantsCsv.split(",").filter { it.isNotBlank() }.toMutableList()
                        list.add(plantId)
                        h.copy(plantsCsv = list.joinToString(","))
                    }
                },
                toastMessage = "${plant.name} akvaryuma dikildi!"
            )
        }
        dirtySave = true
    }

    fun feedFishInTank(habitatId: Long, customFeedId: String? = null) {
        val s = liveRenderState
        val hab = s.habitats.firstOrNull { it.id == habitatId } ?: return
        val requestedFeed = FeedCatalog.resolveForFish(customFeedId ?: s.activeFishFeedId)
        val stockCount = s.feedStocks[requestedFeed.id] ?: 0
        val effectiveFeed = if (requestedFeed.isFreeBasic || s.player.creativeMode || stockCount > 0) {
            requestedFeed
        } else {
            FeedCatalog.resolveForFish(FeedCatalog.DEFAULT_FISH_FEED_ID)
        }
        val baseY = if (hab.zone == WorldZone.UPSTAIRS) 4.13f else 0f
        particles.spawnBurst3D(hab.gridX.toFloat(), baseY + 1.55f, hab.gridY.toFloat(), 10, effectiveFeed.badgeColor, kind = 2)
        soundEngine.playWaterSplash()
        val nextCount = hab.fedTodayCount + 1
        val overfed = nextCount > 2
        val nowMs = System.currentTimeMillis()
        mutateState { st ->
            val updatedStocks = st.feedStocks.toMutableMap()
            if (!effectiveFeed.isFreeBasic && !st.player.creativeMode) {
                val cur = updatedStocks[effectiveFeed.id] ?: 0
                if (cur > 0) updatedStocks[effectiveFeed.id] = cur - 1
            }
            val nextFishFeedId = if (
                effectiveFeed.id == st.activeFishFeedId &&
                !effectiveFeed.isFreeBasic &&
                (updatedStocks[effectiveFeed.id] ?: 0) <= 0
            ) FeedCatalog.DEFAULT_FISH_FEED_ID else st.activeFishFeedId
            st.copy(
                player = st.player.copy(xp = st.player.xp + 6 + effectiveFeed.rarityTier * 2),
                feedStocks = updatedStocks,
                activeFishFeedId = nextFishFeedId,
                discoveredFeedIds = st.discoveredFeedIds + effectiveFeed.id,
                habitats = st.habitats.map { h ->
                    if (h.id == habitatId) {
                        val baseDelta = if (overfed) 0.65f else 0f
                        val nextAmmonia = (h.ammonia + baseDelta + effectiveFeed.ammoniaDelta).coerceIn(0f, 8f)
                        h.copy(
                            fedTodayCount = nextCount,
                            foodLevel = 100f,
                            ammonia = nextAmmonia
                        )
                    } else h
                },
                creatures = st.creatures.map {
                    if (it.habitatId == habitatId && it.kind == CreatureKind.FISH) {
                        it.copy(
                            hunger = (it.hunger + effectiveFeed.hungerGain).coerceAtMost(100f),
                            bond = (it.bond + effectiveFeed.bondGain).coerceAtMost(100f),
                            health = (it.health + effectiveFeed.healthGain).coerceAtMost(100f),
                            funScore = (it.funScore + effectiveFeed.funGain).coerceAtMost(100f),
                            lastFedMs = nowMs,
                            unfedHours = 0f
                        )
                    } else it
                },
                toastMessage = if (overfed) {
                    "Uyarı: Günde 2'den fazla yem amonyağı yükseltti! (${effectiveFeed.name})"
                } else {
                    "${effectiveFeed.name} verildi ($nextCount/2 öğün)."
                }
            )
        }
        advanceQuest("feed", 1)
        dirtySave = true
    }

    fun siphonWaterChange(habitatId: Long) {
        soundEngine.playWaterSplash()
        liveRenderState.habitats.firstOrNull { it.id == habitatId }?.let { hab ->
            val baseY = if (hab.zone == WorldZone.UPSTAIRS) 4.13f else 0f
            particles.spawnBurst3D(hab.gridX.toFloat(), baseY + 1.45f, hab.gridY.toFloat(), 12, Color(0xFF80DEEA), kind = 2)
        }
        mutateState { st ->
            st.copy(
                player = st.player.copy(xp = st.player.xp + 12),
                habitats = st.habitats.map { h ->
                    if (h.id != habitatId) h else h.copy(
                        ammonia = h.ammonia * 0.60f,
                        nitrite = h.nitrite * 0.60f,
                        nitrate = h.nitrate * 0.65f,
                        waterFillPercent = 100f,
                        oxygen = (h.oxygen + 12f).coerceAtMost(100f)
                    )
                },
                toastMessage = "Dip çekimi ve %35 taze su değişimi yapıldı!"
            )
        }
        advanceQuest("clean", 1)
        dirtySave = true
    }

    fun scrapeAlgaeAndFilter(habitatId: Long) {
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                habitats = st.habitats.map { h ->
                    if (h.id != habitatId) h else h.copy(
                        algaeLevel = 0f,
                        filterDirtiness = 5f
                    )
                },
                toastMessage = "Cam yosunları kazındı ve filtre süngeri akvaryum suyuyla yıkandı!"
            )
        }
        dirtySave = true
    }

    fun treatCreatureDisease(creatureId: Long, useCopper: Boolean, useAntibiotic: Boolean) {
        val s = liveRenderState
        val c = s.creatures.firstOrNull { it.id == creatureId } ?: return
        if (s.player.medicineCount <= 0 && !s.player.creativeMode) {
            showToast("İlaç stoğunuz bitti! Toptancıdan ilaç alın.")
            return
        }
        val hab = s.habitats.firstOrNull { it.id == c.habitatId }
        val copperKillsInverts = useCopper && hab != null && s.creatures.any {
            it.habitatId == hab.id && it.kind == CreatureKind.FISH && SpeciesCatalog.fishById(it.speciesId).isInvertebrate
        }
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    medicineCount = if (st.player.creativeMode) st.player.medicineCount else (st.player.medicineCount - 1).coerceAtLeast(0),
                    xp = st.player.xp + 15
                ),
                habitats = st.habitats.map { h ->
                    if (h.id == c.habitatId && useAntibiotic && h.type.isAquatic) {
                        h.copy(bacteriaLevel = (h.bacteriaLevel * 0.68f).coerceAtLeast(10f))
                    } else h
                },
                creatures = st.creatures.map { cr ->
                    when {
                        cr.id == creatureId -> cr.copy(disease = DiseaseType.NONE, health = 95f)
                        copperKillsInverts && cr.habitatId == c.habitatId && cr.kind == CreatureKind.FISH &&
                            SpeciesCatalog.fishById(cr.speciesId).isInvertebrate ->
                            cr.copy(health = (cr.health - 45f).coerceAtLeast(5f))
                        else -> cr
                    }
                },
                toastMessage = when {
                    copperKillsInverts -> "Tedavi uygulandı ama bakır omurgasızları (karides/salyangoz) çok sarstı!"
                    useAntibiotic && c.kind == CreatureKind.FISH -> "Antibiyotik uygulandı (filtre bakterileri biraz azaldı)."
                    else -> "${c.name} tedavi edildi ve sağlığına kavuştu!"
                }
            )
        }
        dirtySave = true
    }

    fun vetTreatCreature(creatureId: Long) {
        val s = liveRenderState
        val c = s.creatures.firstOrNull { it.id == creatureId } ?: return
        val cost = 25
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("Veteriner muayenesi için $cost Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(40.5f, 1.35f, -3.5f, 12, Color(0xFF4CAF50), kind = 1)
        val nowMs = System.currentTimeMillis()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                    xp = st.player.xp + 18,
                    reputation = st.player.reputation + 1
                ),
                creatures = st.creatures.map { cr ->
                    if (cr.id == creatureId) {
                        cr.copy(
                            disease = DiseaseType.NONE,
                            health = (cr.health + 48f).coerceIn(90f, 100f),
                            hunger = maxOf(cr.hunger, 82f),
                            thirst = 100f,
                            lastFedMs = nowMs,
                            unfedHours = 0f
                        )
                    } else cr
                },
                toastMessage = "Dr. Selin ${c.name} için tedavi ve vitamin serumunu uyguladı!"
            )
        }
        dirtySave = true
    }

    fun vetHealAndFeedAll() {
        val s = liveRenderState
        val needy = s.creatures.filter { it.disease != DiseaseType.NONE || it.unfedHours >= 18f || it.health < 85f }
        if (needy.isEmpty()) {
            showToast("Tüm hayvanların sağlıklı ve tok! Hasta veya aç canlı bulunmuyor.")
            return
        }
        val totalCost = needy.size * 20
        if (s.player.gold < totalCost && !s.player.creativeMode) {
            showToast("Toplu klinik tedavi için $totalCost Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(40.5f, 1.4f, -3.5f, 16, Color(0xFF26D07C), kind = 1)
        val nowMs = System.currentTimeMillis()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - totalCost,
                    xp = st.player.xp + needy.size * 12,
                    reputation = st.player.reputation + 2
                ),
                habitats = st.habitats.map { h -> h.copy(foodLevel = maxOf(h.foodLevel, 70f)) },
                creatures = st.creatures.map { cr ->
                    if (cr.disease != DiseaseType.NONE || cr.unfedHours >= 18f || cr.health < 85f) {
                        cr.copy(
                            disease = DiseaseType.NONE,
                            health = 98f,
                            hunger = maxOf(cr.hunger, 85f),
                            thirst = 100f,
                            lastFedMs = nowMs,
                            unfedHours = 0f
                        )
                    } else cr
                },
                toastMessage = "Toplu tedavi tamamlandı! ${needy.size} canlı sağlığına kavuştu."
            )
        }
        dirtySave = true
    }

    fun vetVitaminPreventiveCheckup() {
        val s = liveRenderState
        if (s.creatures.isEmpty()) {
            showToast("Muayene edilecek canlı yok. Önce Toptancıdan kuş veya balık alın!")
            return
        }
        val cost = 30
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("Koruyucu vitamin kürü için $cost Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        val nowMs = System.currentTimeMillis()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                    xp = st.player.xp + 20,
                    reputation = st.player.reputation + 2
                ),
                creatures = st.creatures.map { cr ->
                    cr.copy(
                        health = 100f,
                        bond = (cr.bond + 6f).coerceAtMost(100f),
                        hunger = (cr.hunger + 20f).coerceAtMost(100f),
                        lastFedMs = nowMs,
                        unfedHours = 0f
                    )
                },
                toastMessage = "Tüm sürün koruyucu vitamin & sağlık kontrolünden geçti (%100 Sağlık)!"
            )
        }
        dirtySave = true
    }

    fun runDnaTest(creatureId: Long) {
        val s = liveRenderState
        val cost = 75
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("DNA Testi için $cost Altın gerekiyor.")
            return
        }
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                player = st.player.copy(gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost),
                creatures = st.creatures.map { if (it.id == creatureId) it.copy(dnaTested = true) else it },
                toastMessage = "DNA Testi tamamlandı! Gizli taşıyıcı gen açığa çıkarıldı."
            )
        }
        dirtySave = true
    }

    fun startBreedingPair(parentAId: Long, parentBId: Long, targetHabitatId: Long) {
        val s = liveRenderState
        val a = s.creatures.firstOrNull { it.id == parentAId } ?: return
        val b = s.creatures.firstOrNull { it.id == parentBId } ?: return
        if (a.speciesId != b.speciesId || a.sex == b.sex) {
            showToast("Çiftleştirme için aynı türden 1 Erkek ve 1 Dişi seçmelisiniz!")
            return
        }
        soundEngine.playCoinChime()
        s.habitats.firstOrNull { it.id == targetHabitatId }?.let { hab ->
            val baseY = if (hab.zone == WorldZone.UPSTAIRS) 4.13f else 0f
            particles.spawnBurst3D(hab.gridX.toFloat(), baseY + 1.55f, hab.gridY.toFloat(), 12, Color(0xFFF48FB1), kind = 1)
        }
        val (childMorph, childCarrier) = if (a.kind == CreatureKind.BIRD) {
            GeneticsEngine.rollBirdOffspring(a.morphOrVariantId, a.carrierGeneId, b.morphOrVariantId, b.carrierGeneId)
        } else {
            GeneticsEngine.rollFishOffspring(a.morphOrVariantId, a.carrierGeneId, b.morphOrVariantId, b.carrierGeneId)
        }
        val newEgg = EggFryEntity(
            id = System.currentTimeMillis(),
            habitatId = targetHabitatId,
            kind = a.kind,
            speciesId = a.speciesId,
            morphOrVariantId = childMorph,
            carrierGeneId = childCarrier,
            progress = 5f,
            candled = false,
            fertile = Random.nextFloat() < 0.92f,
            parentNames = "${a.name} × ${b.name}",
            idealTempC = if (a.kind == CreatureKind.BIRD) 37.2f else 26.0f
        )
        viewModelScope.launch(Dispatchers.IO) {
            val savedId = repo.eggFryDao.upsert(newEgg.copy(id = 0L))
            mutateState { st ->
                st.copy(
                    eggs = st.eggs + newEgg.copy(id = savedId),
                    player = st.player.copy(xp = st.player.xp + 25),
                    toastMessage = "${a.name} & ${b.name} eşleşti! Yuvalıkta yeni yumurta oluştu."
                )
            }
        }
    }

    fun candleEgg(eggId: Long) {
        soundEngine.playUiPop()
        mutateState { st ->
            val target = st.eggs.firstOrNull { it.id == eggId } ?: return@mutateState st
            st.copy(
                eggs = st.eggs.map { if (it.id == eggId) it.copy(candled = true) else it },
                toastMessage = if (target.fertile) "Işığa tutuldu: Yumurta DOLU, damarlanma görülüyor!" else "Işığa tutuldu: Yumurta boş çıktı."
            )
        }
        dirtySave = true
    }

    fun assignBirdRing(creatureId: Long, customName: String) {
        val code = "TR-${Random.nextInt(1000, 9999)}"
        mutateState { st ->
            st.copy(
                creatures = st.creatures.map {
                    if (it.id == creatureId) it.copy(
                        ringCode = if (it.ringCode.isBlank()) code else it.ringCode,
                        name = customName.ifBlank { it.name }
                    ) else it
                },
                toastMessage = "Bilezik takıldı ve isim güncellendi ($code)!"
            )
        }
        dirtySave = true
    }

    /**
     * Multi-stage realistic Parrot Speech Training:
     * Requires Bond >= 35% (unless Creative Mode), starts a target word, and advances +20% per focused practice step!
     */
    fun beginParrotWordTraining(creatureId: Long, phrase: String) {
        val clean = phrase.trim()
        if (clean.isEmpty()) return
        val bird = liveRenderState.creatures.firstOrNull { it.id == creatureId } ?: return
        if (bird.bond < 35f && !liveRenderState.player.creativeMode) {
            showToast("${bird.name} konuşma eğitimi için önce Bağ >= %35 olmalı (Şu an: ${bird.bond.roundToInt()}%). Okşayın veya dal darı verin!")
            return
        }
        val bSp = SpeciesCatalog.birdById(bird.speciesId)
        soundEngine.playRealisticBirdCall(bSp.id, bSp.songPitchHz)
        mutateState { st ->
            st.copy(
                creatures = st.creatures.map {
                    if (it.id == creatureId) it.copy(trainingTargetWord = clean, trainingProgress = 0) else it
                },
                toastMessage = "Eğitim başladı: \"$clean\" — Tekrar seanslarıyla %100'e çıkarın!"
            )
        }
        dirtySave = true
    }

    fun practiceParrotTrainingStep(creatureId: Long, rhythmMatched: Boolean) {
        val bird = liveRenderState.creatures.firstOrNull { it.id == creatureId } ?: return
        val target = bird.trainingTargetWord
        if (target.isBlank()) return

        val gain = if (rhythmMatched) 25 else 15
        val nextProg = (bird.trainingProgress + gain).coerceAtMost(100)
        if (nextProg < 100) {
            // Partial mimic chirp — bird hasn't mastered the word yet!
            val sp = SpeciesCatalog.birdById(bird.speciesId)
            soundEngine.playRealisticBirdCall(sp.id, sp.songPitchHz * (0.9f + nextProg / 400f))
            mutateState { st ->
                st.copy(
                    creatures = st.creatures.map {
                        if (it.id == creatureId) it.copy(
                            trainingProgress = nextProg,
                            bond = (it.bond + 3f).coerceAtMost(100f)
                        ) else it
                    },
                    toastMessage = "${bird.name} kelimeyi taklit etmeye çalışıyor... (%$nextProg)"
                )
            }
        } else {
            // Mastered! Now bird actually learns and speaks the full phrase!
            soundEngine.speakParrotPhrase(target)
            mutateState { st ->
                st.copy(
                    player = st.player.copy(xp = st.player.xp + 35),
                    creatures = st.creatures.map { c ->
                        if (c.id != creatureId) c else {
                            val words = c.learnedWordsCsv.split(",").filter { it.isNotBlank() }.toMutableList()
                            if (!words.contains(target)) words.add(target)
                            c.copy(
                                learnedWordsCsv = words.joinToString(","),
                                trainingTargetWord = "",
                                trainingProgress = 0,
                                bond = (c.bond + 10f).coerceAtMost(100f)
                            )
                        }
                    },
                    ambientParrotSpeech = bird.habitatId to "${bird.name}: \"$target\"",
                    toastMessage = "BAŞARI! ${bird.name} \"$target\" sözünü tamamen öğrendi ve söyledi!"
                )
            }
        }
        dirtySave = true
    }

    fun transferCreature(creatureId: Long, targetHabitatId: Long, markForSale: Boolean) {
        val s = liveRenderState
        val targetHab = s.habitats.firstOrNull { it.id == targetHabitatId } ?: return
        val creature = s.creatures.firstOrNull { it.id == creatureId } ?: return
        if ((creature.kind == CreatureKind.FISH) != targetHab.type.isAquatic) {
            showToast("Kuşlar kafes/voliyere, balıklar ise akvaryum/gölete taşınabilir!")
            return
        }
        val countInTarget = s.creatures.count { it.habitatId == targetHabitatId }
        if (countInTarget >= targetHab.type.capacity) {
            showToast("${targetHab.title} kapasitesi dolu!")
            return
        }
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                creatures = st.creatures.map {
                    if (it.id == creatureId) {
                        it.copy(
                            habitatId = targetHabitatId,
                            isOnSale = markForSale,
                            isFreeFlying = targetHab.type == HabitatType.AVIARY_GARDEN || targetHab.type == HabitatType.AVIARY_INDOOR
                        )
                    } else it
                },
                toastMessage = "${creature.name}, ${targetHab.title} alanına taşındı!"
            )
        }
        dirtySave = true
    }

    fun toggleCreatureOnSale(creatureId: Long) {
        soundEngine.playUiPop()
        var nowOnSale = true
        var targetName = ""
        mutateState { st ->
            st.copy(
                creatures = st.creatures.map {
                    if (it.id == creatureId) {
                        nowOnSale = !it.isOnSale
                        targetName = it.name
                        it.copy(isOnSale = nowOnSale)
                    } else it
                },
                toastMessage = if (targetName.isNotBlank()) {
                    if (nowOnSale) "$targetName satış vitrinine açıldı."
                    else "$targetName koruma altına alındı (damızlık/özel)."
                } else st.toastMessage
            )
        }
        dirtySave = true
    }

    fun buyWholesaleCreature(
        kind: CreatureKind,
        speciesId: String,
        morphOrVariantId: String,
        targetHabitatId: Long,
        forSale: Boolean,
        forcedSex: Sex? = null
    ) {
        val s = liveRenderState
        val hab = s.habitats.firstOrNull { it.id == targetHabitatId } ?: return
        val pendingForHab = s.unboxedCrates.sumOf {
            if (it.targetHabitatId == targetHabitatId) when (it.payloadKind) {
                CratePayloadKind.CREATURE -> 1
                CratePayloadKind.PAIR -> 2
                else -> 0
            } else 0
        }
        val count = s.creatures.count { it.habitatId == targetHabitatId } + pendingForHab
        if (count >= hab.type.capacity) {
            showToast("${hab.title} kapasitesi dolu (${count}/${hab.type.capacity})! Yeni kafes veya voliyer alın.")
            return
        }
        val price = if (kind == CreatureKind.BIRD) {
            val sp = SpeciesCatalog.birdById(speciesId)
            val m = SpeciesCatalog.morphById(morphOrVariantId)
            (sp.basePrice * m.rarityMultiplier * 0.72f).roundToInt()
        } else {
            val sp = SpeciesCatalog.fishById(speciesId)
            val v = SpeciesCatalog.variantById(morphOrVariantId)
            (sp.basePrice * v.rarityMultiplier * 0.72f).roundToInt()
        }

        if (s.player.gold < price && !s.player.creativeMode) {
            showToast("Toptancı siparişi için $price Altın gerekli.")
            return
        }

        val speciesLabel = if (kind == CreatureKind.BIRD) {
            SpeciesCatalog.birdById(speciesId).name
        } else {
            SpeciesCatalog.fishById(speciesId).name
        }
        val slotIdx = s.unboxedCrates.size
        val crate = createQueuedCrate(
            existing = s.unboxedCrates,
            activeCourier = s.activeCourier,
            label = "$speciesLabel Taşıma Kutusu",
            payloadKind = CratePayloadKind.CREATURE,
            kind = kind,
            speciesId = speciesId,
            morphOrVariantId = morphOrVariantId,
            targetHabitatId = targetHabitatId,
            forSale = forSale,
            forcedSex = forcedSex,
            slotIdx = slotIdx
        )
        soundEngine.playCoinChime()
        onlineRepo.requestSpeciesInfo(speciesId)
        enqueueCrateAndSpawnCourier(
            cost = price,
            crate = crate,
            toastIfCode = "Sipariş verildi! Kurye kapıya geliyor — SMS Kodu (${crate.deliveryCode}) isteyecek!",
            toastIfDirect = "Sipariş verildi! Kurye ${crate.label} kolisini dükkan köşesine bırakıyor."
        )
    }

    fun buyWholesalePair(
        kind: CreatureKind,
        speciesId: String,
        morphOrVariantId: String,
        targetHabitatId: Long,
        forSale: Boolean
    ) {
        val s = liveRenderState
        val hab = s.habitats.firstOrNull { it.id == targetHabitatId } ?: return
        val pendingForHab = s.unboxedCrates.sumOf {
            if (it.targetHabitatId == targetHabitatId) when (it.payloadKind) {
                CratePayloadKind.CREATURE -> 1
                CratePayloadKind.PAIR -> 2
                else -> 0
            } else 0
        }
        val count = s.creatures.count { it.habitatId == targetHabitatId } + pendingForHab
        if (count + 2 > hab.type.capacity) {
            showToast("Damızlık çift için ${hab.title} içinde en az 2 boş yer olmalı (${count}/${hab.type.capacity})!")
            return
        }
        val unitPrice = if (kind == CreatureKind.BIRD) {
            val sp = SpeciesCatalog.birdById(speciesId)
            val m = SpeciesCatalog.morphById(morphOrVariantId)
            (sp.basePrice * m.rarityMultiplier * 0.72f).roundToInt()
        } else {
            val sp = SpeciesCatalog.fishById(speciesId)
            val v = SpeciesCatalog.variantById(morphOrVariantId)
            (sp.basePrice * v.rarityMultiplier * 0.72f).roundToInt()
        }
        val pairPrice = (unitPrice * 2 * 0.90f).roundToInt()
        if (s.player.gold < pairPrice && !s.player.creativeMode) {
            showToast("Çift siparişi için $pairPrice Altın gerekli.")
            return
        }

        val speciesLabel = if (kind == CreatureKind.BIRD) {
            SpeciesCatalog.birdById(speciesId).name
        } else {
            SpeciesCatalog.fishById(speciesId).name
        }
        val crate = createQueuedCrate(
            existing = s.unboxedCrates,
            activeCourier = s.activeCourier,
            label = "$speciesLabel Çift (1♂+1♀) Kutusu",
            payloadKind = CratePayloadKind.PAIR,
            kind = kind,
            speciesId = speciesId,
            morphOrVariantId = morphOrVariantId,
            targetHabitatId = targetHabitatId,
            forSale = forSale,
            slotIdx = s.unboxedCrates.size
        )
        soundEngine.playCoinChime()
        onlineRepo.requestSpeciesInfo(speciesId)
        enqueueCrateAndSpawnCourier(
            cost = pairPrice,
            crate = crate,
            toastIfCode = "Üretim çifti kargoya verildi! Kurye SMS Kodu (${crate.deliveryCode}) isteyecek!",
            toastIfDirect = "Üretim çifti kutusu yola çıktı! Kurye bırakınca kutuyu aç."
        )
    }

    fun buyAndPlaceNewHabitat(type: HabitatType, zone: WorldZone = liveRenderState.activeZone) {
        val s = liveRenderState
        val cost = type.price
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("${type.title} için $cost Altın gerekiyor.")
            return
        }
        val effectiveZone = if (
            zone == WorldZone.STREET || zone == WorldZone.PIER ||
            zone == WorldZone.VET_CLINIC || zone == WorldZone.POLICE_STATION || zone == WorldZone.CITY_CENTER
        ) WorldZone.SHOP else zone
        val crate = createQueuedCrate(
            existing = s.unboxedCrates,
            activeCourier = s.activeCourier,
            label = "${type.title} Kolisi",
            payloadKind = CratePayloadKind.HABITAT,
            habitatType = type,
            targetZone = effectiveZone,
            slotIdx = s.unboxedCrates.size
        )
        soundEngine.playCoinChime()
        enqueueCrateAndSpawnCourier(
            cost = cost,
            crate = crate,
            toastIfCode = "${type.title} siparişi yola çıktı! Kurye Kargo Kodu (${crate.deliveryCode}) soracak.",
            toastIfDirect = "${type.title} kolisi yola çıktı! Dükkan içinde kutuyu açınca kurulacak."
        )
    }

    fun buySupplyPack(isMillet: Boolean) {
        val s = liveRenderState
        val cost = if (isMillet) 60 else 95
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("Yeterli altın yok ($cost Altın).")
            return
        }
        val crate = createQueuedCrate(
            existing = s.unboxedCrates,
            activeCourier = s.activeCourier,
            label = if (isMillet) "6x Dal Darı Paketi" else "5x İlaç & Vitamin Kolisi",
            payloadKind = if (isMillet) CratePayloadKind.SUPPLY_MILLET else CratePayloadKind.SUPPLY_MED,
            slotIdx = s.unboxedCrates.size
        )
        soundEngine.playCoinChime()
        enqueueCrateAndSpawnCourier(
            cost = cost,
            crate = crate,
            toastIfCode = "${crate.label} kargoya verildi! Kurye Kodu: ${crate.deliveryCode}.",
            toastIfDirect = "${crate.label} yola çıktı! Teslim edilince kutuyu aç."
        )
    }

    private fun createQueuedCrate(
        existing: List<CargoCrateItem>,
        activeCourier: CourierProfile?,
        label: String,
        payloadKind: CratePayloadKind,
        kind: CreatureKind = CreatureKind.BIRD,
        speciesId: String = "",
        morphOrVariantId: String = "",
        targetHabitatId: Long = 0L,
        forSale: Boolean = true,
        forcedSex: Sex? = null,
        habitatType: HabitatType? = null,
        targetZone: WorldZone = WorldZone.SHOP,
        slotIdx: Int = 0
    ): CargoCrateItem {
        val code = activeCourier?.expectedCode
            ?: existing.firstOrNull { it.needsCourierCode }?.deliveryCode
            ?: Random.nextInt(1000, 9999).toString()
        val needsCode = activeCourier?.phase == CourierPhase.WAITING_CODE ||
            existing.any { it.needsCourierCode } ||
            Random.nextFloat() < 0.55f
        val wx = 3.55f + (slotIdx % 3) * 0.72f
        val wz = -1.65f + (slotIdx / 3) * 0.68f
        return CargoCrateItem(
            id = "cr_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
            label = label,
            payloadKind = payloadKind,
            deliveryCode = code,
            kind = kind,
            speciesId = speciesId,
            morphOrVariantId = morphOrVariantId,
            targetHabitatId = targetHabitatId,
            forSale = forSale,
            forcedSex = forcedSex,
            habitatType = habitatType,
            targetZone = targetZone,
            worldX = wx,
            worldZ = wz.coerceAtMost(-0.4f),
            needsCourierCode = needsCode
        )
    }

    private fun enqueueCrateAndSpawnCourier(
        cost: Int,
        crate: CargoCrateItem,
        toastIfCode: String,
        toastIfDirect: String
    ) {
        mutateState { st ->
            val updatedCrates = st.unboxedCrates + crate
            val nextCourier = st.activeCourier?.copy(
                cratesCount = updatedCrates.size,
                summaryLabel = crate.label
            ) ?: CourierProfile(
                id = "cour_${System.currentTimeMillis()}",
                courierName = listOf("Kurye Emre", "Kurye Burak", "Kurye Deniz").random(),
                worldX = 8.4f,
                worldZ = 7.4f,
                phase = CourierPhase.WALKING_IN,
                expectedCode = crate.deliveryCode,
                cratesCount = updatedCrates.size,
                summaryLabel = crate.label
            )
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else (st.player.gold - cost).coerceAtLeast(0),
                    xp = st.player.xp + 6
                ),
                unboxedCrates = updatedCrates,
                activeCourier = nextCourier,
                toastMessage = if (crate.needsCourierCode) toastIfCode else toastIfDirect
            )
        }
        dirtySave = true
    }

    fun verifyCourierCode(inputCode: String) {
        val clean = inputCode.trim()
        val s = liveRenderState
        val expected = s.activeCourier?.expectedCode
            ?: s.unboxedCrates.firstOrNull { it.needsCourierCode }?.deliveryCode
        if (expected == null) {
            closePanel()
            return
        }
        if (clean != expected) {
            showToast("Kargo kodu hatalı! Telefondaki SMS Kodu: $expected")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(4.4f, 1.0f, -1.6f, 14, Color(0xFF4CAF50), kind = 0)
        mutateState { st ->
            st.copy(
                unboxedCrates = st.unboxedCrates.map { it.copy(needsCourierCode = false) },
                activeCourier = st.activeCourier?.copy(phase = CourierPhase.WALKING_OUT),
                activePanel = ActivePanel.NONE,
                toastMessage = "Kargo Kodu doğrulandı! Kutular dükkana bırakıldı — şimdi kutulara dokunup aç!"
            )
        }
        dirtySave = true
    }

    fun unpackCargoCrate(crateId: String) {
        val s = liveRenderState
        val crate = s.unboxedCrates.firstOrNull { it.id == crateId } ?: return
        if (crate.needsCourierCode) {
            openPanel(ActivePanel.COURIER_CODE)
            showToast("Önce Kargocuya 4 haneli Kargo Kodunu (${crate.deliveryCode}) söylemelisin!")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(crate.worldX, 0.8f, crate.worldZ, 18, Color(0xFFFFD54F), kind = 4)

        when (crate.payloadKind) {
            CratePayloadKind.SUPPLY_MILLET, CratePayloadKind.SUPPLY_MED -> {
                val isMillet = crate.payloadKind == CratePayloadKind.SUPPLY_MILLET
                mutateState { st ->
                    val nextStocks = if (isMillet) {
                        st.feedStocks.toMutableMap().apply {
                            this["bird_golden_millet"] = (this["bird_golden_millet"] ?: 0) + 6
                        }
                    } else st.feedStocks
                    st.copy(
                        unboxedCrates = st.unboxedCrates.filterNot { it.id == crateId },
                        feedStocks = nextStocks,
                        discoveredFeedIds = if (isMillet) st.discoveredFeedIds + "bird_golden_millet" else st.discoveredFeedIds,
                        player = st.player.copy(
                            milletCount = if (isMillet) st.player.milletCount + 6 else st.player.milletCount,
                            medicineCount = if (!isMillet) st.player.medicineCount + 5 else st.player.medicineCount,
                            xp = st.player.xp + 14
                        ),
                        toastMessage = if (isMillet) "Kutu açıldı: +6 Dal Darı stoğa eklendi!" else "Kutu açıldı: +5 İlaç & Vitamin stoğa eklendi!"
                    )
                }
                dirtySave = true
            }
            CratePayloadKind.HABITAT -> {
                val type = crate.habitatType ?: HabitatType.CAGE_STARTER
                val occupied = s.habitats.filter { it.zone == crate.targetZone }.map { it.gridX to it.gridY }.toSet()
                val spot = pickFreeHabitatSpot(crate.targetZone, occupied, s.habitats.size)
                val newHab = HabitatEntity(
                    zone = crate.targetZone,
                    type = type,
                    title = "${type.title} #${s.habitats.size + 1}",
                    gridX = spot.first,
                    gridY = spot.second,
                    hasHeater = type.isAquatic && !type.name.startsWith("POND_"),
                    plantsCsv = if (type.isAquatic) "anubias,java_fern" else ""
                )
                viewModelScope.launch(Dispatchers.IO) {
                    val hid = repo.habitatDao.upsert(newHab)
                    mutateState { st ->
                        val updatedHabitats = st.habitats + newHab.copy(id = hid)
                        st.copy(
                            unboxedCrates = st.unboxedCrates.filterNot { it.id == crateId },
                            habitats = updatedHabitats,
                            selectedHabitatId = hid,
                            player = st.player.copy(xp = st.player.xp + 20),
                            shopRating = computeShopRating(updatedHabitats, st.creatures),
                            toastMessage = "Kutu açıldı ve kuruldu: ${newHab.title}!"
                        )
                    }
                    dirtySave = true
                }
            }
            CratePayloadKind.CREATURE -> {
                val hab = s.habitats.firstOrNull { it.id == crate.targetHabitatId } ?: s.habitats.firstOrNull {
                    it.type.isAquatic == (crate.kind == CreatureKind.FISH)
                } ?: return
                val price = if (crate.kind == CreatureKind.BIRD) {
                    (SpeciesCatalog.birdById(crate.speciesId).basePrice * SpeciesCatalog.morphById(crate.morphOrVariantId).rarityMultiplier * 0.72f).roundToInt()
                } else {
                    (SpeciesCatalog.fishById(crate.speciesId).basePrice * SpeciesCatalog.variantById(crate.morphOrVariantId).rarityMultiplier * 0.72f).roundToInt()
                }
                val chosenSex = crate.forcedSex ?: if (Random.nextBoolean()) Sex.MALE else Sex.FEMALE
                val name = if (crate.kind == CreatureKind.BIRD) {
                    "${SpeciesCatalog.birdById(crate.speciesId).name.split(" ").first()} #${Random.nextInt(10, 99)}"
                } else {
                    "${SpeciesCatalog.fishById(crate.speciesId).name.split(" ").first()} #${Random.nextInt(10, 99)}"
                }
                val newEntity = CreatureEntity(
                    habitatId = hab.id,
                    kind = crate.kind,
                    speciesId = crate.speciesId,
                    morphOrVariantId = crate.morphOrVariantId,
                    carrierGeneId = crate.morphOrVariantId,
                    name = name,
                    ringCode = if (crate.kind == CreatureKind.BIRD) "WS-${Random.nextInt(100, 999)}" else "",
                    sex = chosenSex,
                    personality = BirdPersonality.entries.random(),
                    isOnSale = crate.forSale,
                    salePrice = (price * 1.48f).roundToInt(),
                    isFreeFlying = hab.type == HabitatType.AVIARY_GARDEN || hab.type == HabitatType.AVIARY_INDOOR,
                    posX = 0.25f + Random.nextFloat() * 0.5f,
                    posY = 0.30f + Random.nextFloat() * 0.4f
                )
                viewModelScope.launch(Dispatchers.IO) {
                    val id = repo.creatureDao.upsert(newEntity)
                    onlineRepo.requestSpeciesInfo(crate.speciesId)
                    mutateState { st ->
                        val updatedCreatures = st.creatures + newEntity.copy(id = id)
                        val combo = WorldExpansionEngine.comboKey(newEntity.kind, newEntity.speciesId, newEntity.morphOrVariantId)
                        st.copy(
                            unboxedCrates = st.unboxedCrates.filterNot { it.id == crateId },
                            creatures = updatedCreatures,
                            discoveredCombos = st.discoveredCombos + combo,
                            player = st.player.copy(xp = st.player.xp + 14),
                            shopRating = computeShopRating(st.habitats, updatedCreatures),
                            toastMessage = "Kutu açıldı: $name, ${hab.title} içine yerleştirildi!"
                        )
                    }
                    dirtySave = true
                }
            }
            CratePayloadKind.PAIR -> {
                val hab = s.habitats.firstOrNull { it.id == crate.targetHabitatId } ?: s.habitats.firstOrNull {
                    it.type.isAquatic == (crate.kind == CreatureKind.FISH)
                } ?: return
                val unitPrice = if (crate.kind == CreatureKind.BIRD) {
                    (SpeciesCatalog.birdById(crate.speciesId).basePrice * SpeciesCatalog.morphById(crate.morphOrVariantId).rarityMultiplier * 0.72f).roundToInt()
                } else {
                    (SpeciesCatalog.fishById(crate.speciesId).basePrice * SpeciesCatalog.variantById(crate.morphOrVariantId).rarityMultiplier * 0.72f).roundToInt()
                }
                val prefix = if (crate.kind == CreatureKind.BIRD) {
                    SpeciesCatalog.birdById(crate.speciesId).name.split(" ").first()
                } else {
                    SpeciesCatalog.fishById(crate.speciesId).name.split(" ").first()
                }
                val freeFly = hab.type == HabitatType.AVIARY_GARDEN || hab.type == HabitatType.AVIARY_INDOOR
                val male = CreatureEntity(
                    habitatId = hab.id,
                    kind = crate.kind,
                    speciesId = crate.speciesId,
                    morphOrVariantId = crate.morphOrVariantId,
                    carrierGeneId = crate.morphOrVariantId,
                    name = "$prefix ♂#${Random.nextInt(10, 99)}",
                    ringCode = if (crate.kind == CreatureKind.BIRD) "PR-${Random.nextInt(100, 999)}" else "",
                    sex = Sex.MALE,
                    personality = BirdPersonality.entries.random(),
                    isOnSale = crate.forSale,
                    salePrice = (unitPrice * 1.48f).roundToInt(),
                    isFreeFlying = freeFly,
                    posX = 0.28f,
                    posY = 0.42f
                )
                val female = CreatureEntity(
                    habitatId = hab.id,
                    kind = crate.kind,
                    speciesId = crate.speciesId,
                    morphOrVariantId = crate.morphOrVariantId,
                    carrierGeneId = crate.morphOrVariantId,
                    name = "$prefix ♀#${Random.nextInt(10, 99)}",
                    ringCode = if (crate.kind == CreatureKind.BIRD) "PR-${Random.nextInt(100, 999)}" else "",
                    sex = Sex.FEMALE,
                    personality = BirdPersonality.entries.random(),
                    isOnSale = crate.forSale,
                    salePrice = (unitPrice * 1.48f).roundToInt(),
                    isFreeFlying = freeFly,
                    posX = 0.68f,
                    posY = 0.44f
                )
                viewModelScope.launch(Dispatchers.IO) {
                    val mid = repo.creatureDao.upsert(male)
                    val fid = repo.creatureDao.upsert(female)
                    onlineRepo.requestSpeciesInfo(crate.speciesId)
                    mutateState { st ->
                        val updatedCreatures = st.creatures + male.copy(id = mid) + female.copy(id = fid)
                        val combo = WorldExpansionEngine.comboKey(crate.kind, crate.speciesId, crate.morphOrVariantId)
                        st.copy(
                            unboxedCrates = st.unboxedCrates.filterNot { it.id == crateId },
                            creatures = updatedCreatures,
                            discoveredCombos = st.discoveredCombos + combo,
                            player = st.player.copy(xp = st.player.xp + 24),
                            shopRating = computeShopRating(st.habitats, updatedCreatures),
                            toastMessage = "Çift kutusu açıldı: ${male.name} & ${female.name} -> ${hab.title}!"
                        )
                    }
                    dirtySave = true
                }
            }
        }
    }

    private fun pickFreeHabitatSpot(zone: WorldZone, occupied: Set<Pair<Int, Int>>, indexSeed: Int): Pair<Int, Int> {
        val candidates = when (zone) {
            WorldZone.ROOM -> listOf(-8 to -7, -6 to -7, -4 to -7, -2 to -7, -8 to -4, -3 to -4)
            WorldZone.UPSTAIRS -> listOf(2 to -7, 8 to -7, 2 to -3, 7 to -3, -2 to -4)
            WorldZone.SANDBOX -> listOf(18 to -14, 22 to -14, 26 to -14, 30 to -14, 18 to -7, 22 to -7, 26 to -7, 30 to -7, 38 to -14, 43 to -14)
            else -> listOf(3 to -8, 6 to -8, 9 to -8, 12 to -8, 3 to -6, 10 to -6, 2 to -2, 11 to -2)
        }
        val fallbackRing = when (zone) {
            WorldZone.ROOM -> listOf(-7 to -5, -5 to -5, -3 to -5, -6 to -3, -4 to -3)
            WorldZone.UPSTAIRS -> listOf(4 to -7, 6 to -7, 4 to -5, 6 to -5, 0 to -3)
            WorldZone.SANDBOX -> listOf(19 to -11, 24 to -11, 28 to -11, 19 to -4, 24 to -4, 28 to -4)
            else -> listOf(4 to -7, 7 to -7, 10 to -7, 4 to -4, 9 to -4, 2 to -5)
        }
        return candidates.firstOrNull { it !in occupied }
            ?: fallbackRing.firstOrNull { it !in occupied }
            ?: fallbackRing[indexSeed % fallbackRing.size]
    }

    // ============================================================
    // VEHICLES & DISTANT CITY CARGO DELIVERIES
    // ============================================================

    fun buyVehicle(type: VehicleType) {
        if (type == VehicleType.NONE) return
        val s = liveRenderState
        val owned = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        if (type in owned) {
            selectOrMountVehicle(type)
            return
        }
        if (s.player.level < type.minLevel && !s.player.creativeMode) {
            showToast("${type.title} için Seviye ${type.minLevel} gerekiyor!")
            return
        }
        if (s.player.gold < type.price && !s.player.creativeMode) {
            showToast("${type.title} için ${type.price} Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        val nextOwned = (owned + type).distinct().joinToString(",") { it.name }
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - type.price,
                    ownedVehiclesCsv = nextOwned,
                    xp = st.player.xp + 30
                )
            )
        }
        selectOrMountVehicle(type)
        dirtySave = true
    }

    fun selectOrMountVehicle(type: VehicleType) {
        val s = liveRenderState
        val owned = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        if (type != VehicleType.NONE && type !in owned && !s.player.creativeMode) return
        soundEngine.playUiPop()
        if (type == VehicleType.NONE) {
            vehicleSteerInput = 0f
            vehicleThrottleInput = 0f
            signedVehicleSpeed = 0f
        }
        mutateState { st ->
            if (type == VehicleType.NONE) {
                val cur = st.player.activeVehicle
                val inOpenWater = isWaterNavigable(st.playerX, st.playerZ) && !isArchitectureWalkable(st.playerX, st.playerZ, 0f, st.player.currentCityId)
                val nearPier = hypot(st.playerX - 6.5f, st.playerZ - 29.0f) < 12f
                val rawX = if (inOpenWater && nearPier) 6.5f else st.playerX
                val rawZ = if (inOpenWater && nearPier) 28.4f else st.playerZ
                val stepFloor = if (inOpenWater && !nearPier) -0.55f else 0f
                val (stepX, stepZ) = if (stepFloor == 0f &&
                    !isWalkableWithMargin(rawX, rawZ, 0f, st.habitats, margin = 0.28f, cityId = st.player.currentCityId)
                ) {
                    findNearestSafeOutdoorSpot(rawX, rawZ, st.habitats, st.player.currentCityId)
                } else {
                    rawX to rawZ
                }
                st.copy(
                    playerX = stepX,
                    playerZ = stepZ,
                    playerFloorY = stepFloor,
                    playerY = stepFloor + 1.64f,
                    vehicleSpeedMps = 0f,
                    vehicleSteerNorm = 0f,
                    player = st.player.copy(
                        activeVehicle = VehicleType.NONE,
                        parkedVehicleType = if (cur != VehicleType.NONE) cur else st.player.parkedVehicleType,
                        parkedVehicleX = if (cur != VehicleType.NONE) stepX else st.player.parkedVehicleX,
                        parkedVehicleZ = if (cur != VehicleType.NONE) stepZ else st.player.parkedVehicleZ
                    ),
                    toastMessage = if (inOpenWater && !nearPier) "Denize atladın — yüzerek veya 'Bin' ile tekneye dönebilirsin!" else "Yaya moda geçildi."
                )
            } else {
                val isBoatOnly = type.isWatercraft && !type.isAircraft && type.styleTag != "ATV"
                val onWaterNow = isWaterNavigable(st.playerX, st.playerZ)
                val inRoom = isInsideSmallBuildingRoom(st.playerX, st.playerZ, st.playerFloorY)
                val spawnX: Float
                val spawnZ: Float
                val spawnFloorY: Float
                val spawnYaw: Float
                when {
                    isBoatOnly && !onWaterNow -> {
                        spawnX = 12.6f
                        spawnZ = 24.5f
                        spawnFloorY = -0.14f
                        spawnYaw = 180f
                    }
                    type.isAircraft -> {
                        spawnX = st.playerX
                        spawnZ = if (inRoom) 4.5f else st.playerZ
                        spawnFloorY = (type.flightAltitude + st.flightAltitudeAdjust).coerceAtLeast(3.6f)
                        spawnYaw = st.yawDeg
                    }
                    inRoom -> {
                        spawnX = st.playerX
                        spawnZ = 3.8f
                        spawnFloorY = 0f
                        spawnYaw = st.yawDeg
                    }
                    else -> {
                        spawnX = st.playerX
                        spawnZ = st.playerZ
                        spawnFloorY = if (onWaterNow) -0.14f else 0f
                        spawnYaw = st.yawDeg
                    }
                }
                val actionMsg = when {
                    type.isAircraft -> "${type.title} ile havalandın! İstediğin yere ve denizin üzerine uçabilirsin."
                    type.isWatercraft -> "${type.title} suya indi! Dümeni çevirip açık denize açıl!"
                    else -> "${type.title} sürüşe hazır!"
                }
                val seenSet = st.extraSim.seenCutscenesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
                val triggerFlightScene = if (type.isAircraft && "first_flight" !in seenSet) {
                    seenSet += "first_flight"
                    com.example.game.model.CutsceneCatalog.byId("first_flight")?.let {
                        com.example.game.model.ActiveCutsceneState(def = it)
                    }
                } else null
                st.copy(
                    playerX = spawnX,
                    playerZ = spawnZ,
                    playerFloorY = spawnFloorY,
                    playerY = spawnFloorY + 1.54f,
                    yawDeg = spawnYaw,
                    activePanel = ActivePanel.NONE,
                    activeCutscene = triggerFlightScene ?: st.activeCutscene,
                    extraSim = st.extraSim.copy(seenCutscenesCsv = seenSet.joinToString(",")),
                    player = st.player.copy(
                        activeVehicle = type,
                        parkedVehicleType = type,
                        parkedVehicleX = spawnX,
                        parkedVehicleZ = spawnZ
                    ),
                    toastMessage = actionMsg
                )
            }
        }
        dirtySave = true
    }

    fun toggleMountVehicle() {
        val s = liveRenderState
        val owned = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        val candidate = s.player.parkedVehicleType.takeIf { it != VehicleType.NONE }
            ?: owned.lastOrNull()
        if (candidate == null && !s.player.creativeMode) {
            openPanel(ActivePanel.VEHICLE_CARGO)
            showToast("Henüz aracın yok — Oto, Tekne & Uçak Galerisinden alabilirsin!")
            return
        }
        if (s.player.activeVehicle != VehicleType.NONE) {
            if (abs(signedVehicleSpeed) > 6.5f && dismountConfirmTimer <= 0f) {
                signedVehicleSpeed *= 0.45f
                velX *= 0.45f
                velZ *= 0.45f
                dismountConfirmTimer = 2.6f
                soundEngine.playUiPop()
                showToast("Hızlı giderken inmek için yavaşla veya İN butonuna tekrar dokun!")
                return
            }
            dismountConfirmTimer = 0f
            selectOrMountVehicle(VehicleType.NONE)
            return
        }
        selectOrMountVehicle(candidate ?: VehicleType.SCOOTER)
    }

    fun acceptIncomingOrder() {
        val s = liveRenderState
        val order = s.incomingOrderAlert ?: return
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                activeCargoContract = order,
                incomingOrderAlert = null,
                mapWaypointX = order.targetX,
                mapWaypointZ = order.targetZ,
                mapWaypointLabel = "${order.recipientName} (${order.orderNumber})",
                toastMessage = "Sipariş ${order.orderNumber} kabul edildi! Kod: ${order.deliveryCode} — Hedefe git!"
            )
        }
    }

    fun dismissIncomingOrder() {
        mutateState { it.copy(incomingOrderAlert = null) }
    }

    fun acceptCityCargo(contractId: String) {
        val s = liveRenderState
        val chosen = s.availableCargoContracts.firstOrNull { it.id == contractId } ?: return
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                activeCargoContract = chosen,
                incomingOrderAlert = null,
                mapWaypointX = chosen.targetX,
                mapWaypointZ = chosen.targetZ,
                mapWaypointLabel = "${chosen.recipientName} (${chosen.orderNumber})",
                activePanel = ActivePanel.NONE,
                toastMessage = "Sipariş ${chosen.orderNumber} alındı! Teslimat Kodu: ${chosen.deliveryCode} (${chosen.distanceMeters}m)"
            )
        }
    }

    fun openDeliveryVerify() {
        val s = liveRenderState
        val contract = s.activeCargoContract ?: return
        val dist = hypot(contract.targetX - s.playerX, contract.targetZ - s.playerZ)
        if (dist > 9.5f) {
            showToast("Teslimat noktasına yaklaşın (${dist.roundToInt()}m kaldı)!")
            return
        }
        openPanel(ActivePanel.DELIVERY_VERIFY)
    }

    fun reportScammerAtDropoff() {
        val s = liveRenderState
        val contract = s.activeCargoContract ?: return
        if (!contract.hasScammer || contract.scammerExposed) return
        soundEngine.playCoinChime()
        particles.spawnBurst3D(
            contract.targetX + contract.scammerOffsetX,
            1.4f,
            contract.targetZ + contract.scammerOffsetZ,
            16,
            Color(0xFF42A5F5),
            kind = 0
        )
        mutateState { st ->
            val nextXp = st.player.xp + 25
            st.copy(
                activeCargoContract = contract.copy(scammerExposed = true),
                player = st.player.copy(
                    gold = st.player.gold + 50,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 1
                ),
                toastMessage = "Dolandırıcı ${contract.scammerName} yakalanıp kovuldu! +50 Altın uyanıklık ödülü!"
            )
        }
        dirtySave = true
    }

    fun verifyCargoDelivery(choseRealCustomer: Boolean) {
        val s = liveRenderState
        val contract = s.activeCargoContract ?: return
        val dist = hypot(contract.targetX - s.playerX, contract.targetZ - s.playerZ)
        if (dist > 10.5f) {
            showToast("Teslimat noktasına yaklaşın (${dist.roundToInt()}m kaldı)!")
            return
        }
        if (!choseRealCustomer) {
            soundEngine.playThiefAlarm()
            mutateState { st ->
                val nextDone = st.player.cityDeliveriesDone
                st.copy(
                    player = st.player.copy(
                        reputation = (st.player.reputation - 3).coerceAtLeast(0)
                    ),
                    activeCargoContract = null,
                    activePanel = ActivePanel.NONE,
                    mapWaypointX = null,
                    mapWaypointZ = null,
                    mapWaypointLabel = null,
                    availableCargoContracts = buildCityCargoContracts(st.player.dayCount, nextDone + 1, st.player.currentCityId),
                    toastMessage = "EYVAH! Kodu kontrol etmeden dolandırıcı ${contract.scammerName}'ya verdin — paketi alıp kaçtı! (-3 İtibar)"
                )
            }
            dirtySave = true
            return
        }
        val activeVeh = s.player.activeVehicle.takeIf { it != VehicleType.NONE }
            ?: s.player.parkedVehicleType.takeIf { hypot(s.playerX - s.player.parkedVehicleX, s.playerZ - s.player.parkedVehicleZ) < 16f }
            ?: VehicleType.NONE
        val scamBonus = if (contract.hasScammer) 65 else 0
        val finalReward = computeCargoContractPayout(contract.baseRewardGold, activeVeh) + scamBonus
        soundEngine.playCoinChime()
        particles.spawnBurst3D(contract.targetX, 1.3f, contract.targetZ, 22, Color(0xFFFFD54F), kind = 4)
        mutateState { st ->
            val nextDone = st.player.cityDeliveriesDone + 1
            val nextXp = st.player.xp + contract.xpReward
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + finalReward,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 3,
                    cityDeliveriesDone = nextDone
                ),
                activeCargoContract = null,
                activePanel = ActivePanel.NONE,
                mapWaypointX = null,
                mapWaypointZ = null,
                mapWaypointLabel = null,
                availableCargoContracts = buildCityCargoContracts(st.player.dayCount, nextDone, st.player.currentCityId),
                toastMessage = if (contract.hasScammer) {
                    "Kod doğrulandı (${contract.deliveryCode})! Gerçek alıcı ${contract.recipientName} aldı: +$finalReward Altın!"
                } else {
                    "Sipariş ${contract.orderNumber} teslim edildi (${contract.recipientName})! +$finalReward Altın!"
                }
            )
        }
        dirtySave = true
    }

    fun completeCityCargoDelivery() {
        openDeliveryVerify()
    }

    // ============================================================
    // POLICE STATION: WITNESS REPORT, DELAYED SEARCH & 50% RECOVERY
    // ============================================================

    fun submitThiefComplaint(
        caseId: String,
        coatGuess: String,
        accessoryGuess: String,
        directionGuess: String
    ) {
        val s = liveRenderState
        val target = s.escapedThiefCases.firstOrNull { it.id == caseId } ?: return
        val accuracy = computeClueAccuracy(target, coatGuess, accessoryGuess, directionGuess)
        val searchSec = computePoliceSearchSeconds(accuracy)
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                escapedThiefCases = st.escapedThiefCases.map {
                    if (it.id == caseId) it.copy(
                        reportedToPolice = true,
                        clueAccuracy = accuracy,
                        searchProgress = 0.04f
                    ) else it
                },
                toastMessage = "Şikayet alındı ($accuracy/3 doğru eşkal). Polis yaklaşık ${searchSec.roundToInt()}sn arama başlatıyor!"
            )
        }
        dirtySave = true
    }

    fun claimPoliceRecovery(caseId: String) {
        val s = liveRenderState
        val target = s.escapedThiefCases.firstOrNull { it.id == caseId } ?: return
        if (!target.capturedByPolice || target.claimedReward) {
            showToast("Polis henüz bu hırsızı yakalamadı! Aramayı takip edin.")
            return
        }
        val refundGold = computePoliceRecoveryGold(target.stolenGold)
        soundEngine.playCoinChime()
        particles.spawnBurst3D(-42.0f, 1.3f, -3.6f, 16, Color(0xFFFFD54F), kind = 4)

        if (target.stolenCreatureName.isNotBlank() && target.stolenSpeciesId.isNotBlank()) {
            val compatHab = s.habitats.firstOrNull { it.id == target.targetHabitatId }
                ?: s.habitats.firstOrNull { it.type.isAquatic == (target.stolenCreatureKind == CreatureKind.FISH) }
            if (compatHab != null) {
                val restored = CreatureEntity(
                    habitatId = compatHab.id,
                    kind = target.stolenCreatureKind,
                    speciesId = target.stolenSpeciesId,
                    morphOrVariantId = target.stolenMorphOrVariantId.ifBlank { "wild_green" },
                    carrierGeneId = target.stolenMorphOrVariantId.ifBlank { "wild_green" },
                    name = target.stolenCreatureName,
                    sex = Sex.FEMALE,
                    isOnSale = true
                )
                viewModelScope.launch(Dispatchers.IO) {
                    val rid = repo.creatureDao.upsert(restored)
                    mutateState { st ->
                        st.copy(
                            creatures = st.creatures + restored.copy(id = rid),
                            player = st.player.copy(gold = st.player.gold + refundGold, xp = st.player.xp + 25),
                            escapedThiefCases = st.escapedThiefCases.map {
                                if (it.id == caseId) it.copy(claimedReward = true) else it
                            },
                            toastMessage = "Polis '${target.stolenCreatureName}' ve $refundGold Altın (%50 pay) teslim etti!"
                        )
                    }
                    dirtySave = true
                }
                return
            }
        }

        mutateState { st ->
            st.copy(
                player = st.player.copy(gold = st.player.gold + refundGold, xp = st.player.xp + 25),
                escapedThiefCases = st.escapedThiefCases.map {
                    if (it.id == caseId) it.copy(claimedReward = true) else it
                },
                toastMessage = if (refundGold > 0) {
                    "Polis hırsızdan ele geçirilen paranın yarısını ($refundGold Altın / %50) teslim etti!"
                } else {
                    "Polis dosyayı kapattı!"
                }
            )
        }
        dirtySave = true
    }

    // ============================================================
    // EXPANDED POLICE: PATROLS, CCTV EVIDENCE, COMMUNITY SERVICE & IMPOUND
    // ============================================================

    fun startPatrolMission(missionId: String) {
        val s = liveRenderState
        if (s.activePatrolMissionId != null) {
            showToast("Zaten aktif bir devriye görevin var!")
            return
        }
        val def = com.example.game.model.PoliceAndBankCatalog.patrolMissions.firstOrNull { it.id == missionId } ?: return
        soundEngine.playPoliceSiren()
        mutateState { st ->
            st.copy(
                activePatrolMissionId = def.id,
                patrolTimerSec = def.durationSec.toFloat(),
                toastMessage = "Devriye Başladı: ${def.title} (${def.durationSec}sn)..."
            )
        }
    }

    fun submitCctvEvidence(caseId: String, coatGuess: String, plateGuess: String, routeGuess: String) {
        val s = liveRenderState
        val c = com.example.game.model.PoliceAndBankCatalog.cctvTemplates.firstOrNull { it.id == caseId } ?: return
        var score = 0
        if (coatGuess == c.trueCoatColor) score++
        if (plateGuess == c.truePlatePrefix) score++
        if (routeGuess == c.trueEscapeRoute) score++
        if (score >= 2) {
            val pts = score * 12
            val reward = if (score == 3) c.stolenValueGold else c.stolenValueGold / 2
            soundEngine.playCoinChime()
            mutateState { st ->
                st.copy(
                    player = st.player.copy(
                        gold = st.player.gold + reward,
                        xp = st.player.xp + pts
                    ),
                    extraSim = st.extraSim.copy(
                        policePoints = st.extraSim.policePoints + pts,
                        cctvSolvedCount = st.extraSim.cctvSolvedCount + 1
                    ),
                    toastMessage = "CCTV Eşleşti ($score/3)! +$reward Altın & +$pts Polis Puanı!"
                )
            }
            dirtySave = true
        } else {
            soundEngine.playUiPop()
            showToast("CCTV incelemesi yetersiz ($score/3). İpucunu tekrar oku!")
        }
    }

    fun doCommunityService() {
        val s = liveRenderState
        if (s.player.wantedLevel <= 0 && s.player.policeFineDue <= 0) {
            showToast("Temiz sicil! Aranma yıldızın veya cezan bulunmuyor.")
            return
        }
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    wantedLevel = (st.player.wantedLevel - 1).coerceAtLeast(0),
                    policeFineDue = (st.player.policeFineDue - 90).coerceAtLeast(0)
                ),
                extraSim = st.extraSim.copy(policePoints = st.extraSim.policePoints + 10),
                toastMessage = "Kamu hizmeti tamamlandı: -1 Yıldız & -90 Altın ceza silindi!"
            )
        }
        dirtySave = true
    }

    fun recoverImpoundedVehicle() {
        val s = liveRenderState
        val imp = s.extraSim.impoundedVehicle
        if (imp.isBlank()) {
            showToast("Yediemin otoparkında bekleyen aracın yok.")
            return
        }
        val fee = if (s.extraSim.hasInsurancePolicy) 40 else 140
        if (s.player.gold < fee && !s.player.creativeMode) {
            showToast("Yediemin çıkış ücreti için $fee Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - fee
                ),
                extraSim = st.extraSim.copy(impoundedVehicle = ""),
                toastMessage = "Yediemindeki aracın ($imp) teslim alındı!"
            )
        }
        dirtySave = true
    }

    // ============================================================
    // MULTI-STAGE SKILL-BASED PIER FISHING & CUTSCENE DIRECTOR
    // ============================================================

    fun selectFishingBait(bait: com.example.game.model.FishingBaitType) {
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(fishingSession = st.fishingSession.copy(selectedBait = bait))
        }
    }

    fun selectFishingHotspot(hotspot: com.example.game.model.FishingHotspot) {
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(fishingSession = st.fishingSession.copy(selectedHotspot = hotspot))
        }
    }

    fun setFishingCastPower(power: Float) {
        mutateState(syncHud = false, syncCollections = false) { st ->
            st.copy(fishingSession = st.fishingSession.copy(castPower = power.coerceIn(0.1f, 1.0f)))
        }
    }

    fun castFishingRod() {
        val s = liveRenderState
        val bait = s.fishingSession.selectedBait
        if (s.player.gold < bait.costGold && !s.player.creativeMode) {
            showToast("${bait.title} için ${bait.costGold} Altın gerekiyor!")
            return
        }
        soundEngine.playFishingCast()
        val waitSec = (2.6f / bait.biteSpeedMul + Random.nextFloat() * 1.8f).coerceIn(1.2f, 4.5f)
        val castDist = 14f + s.fishingSession.castPower * 22f
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - bait.costGold
                ),
                fishingSession = st.fishingSession.copy(
                    phase = com.example.game.model.FishingPhase.WAITING_BITE,
                    waitTimerSec = waitSec,
                    totalCastM = castDist,
                    fishDistanceM = castDist,
                    lineTension = 0.20f,
                    fishStamina = 1f,
                    lastCatch = null
                ),
                toastMessage = "Olta ${castDist.roundToInt()}m uzağa atıldı (${bait.title})..."
            )
        }
    }

    fun strikeFishingHook() {
        val s = liveRenderState
        if (s.fishingSession.phase != com.example.game.model.FishingPhase.BITE_STRIKE_WINDOW) return
        soundEngine.playFishingReelTick(0.45f)
        mutateState { st ->
            st.copy(
                fishingSession = st.fishingSession.copy(
                    phase = com.example.game.model.FishingPhase.REEL_FIGHT,
                    lineTension = 0.35f,
                    fishStamina = 1f
                ),
                toastMessage = "TASMA OTURDU! Balık çekiyor — 'SAR' tuşuna basılı tut, kırmızıda bırak!"
            )
        }
    }

    fun setFishingReeling(held: Boolean) {
        fishingReelHeld = held
    }

    fun sellCaughtFish() {
        val s = liveRenderState
        val c = s.fishingSession.lastCatch ?: return
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + c.sellGold,
                    xp = st.player.xp + 28
                ),
                fishingSession = st.fishingSession.copy(
                    phase = com.example.game.model.FishingPhase.IDLE_SETUP,
                    lastCatch = null
                ),
                toastMessage = "${c.speciesName} (${c.weightKg}kg) satıldı! +${c.sellGold} Altın!"
            )
        }
        dirtySave = true
    }

    fun keepCaughtFishInTank() {
        val s = liveRenderState
        val c = s.fishingSession.lastCatch ?: return
        val tank = s.habitats.firstOrNull { h ->
            h.type.isAquatic && s.creatures.count { it.habitatId == h.id } < h.type.capacity
        }
        if (tank == null) {
            showToast("Boş akvaryum yok! Önce yeni tank kur veya balığı sat.")
            return
        }
        val entity = CreatureEntity(
            habitatId = tank.id,
            kind = CreatureKind.FISH,
            speciesId = c.speciesId,
            morphOrVariantId = SpeciesCatalog.fishVariants.random().id,
            carrierGeneId = "natural",
            name = "${c.speciesName} Trofesi",
            sex = if (Random.nextBoolean()) Sex.MALE else Sex.FEMALE,
            isOnSale = false
        )
        soundEngine.playWaterSplash()
        viewModelScope.launch(Dispatchers.IO) {
            val newId = repo.creatureDao.upsert(entity)
            mutateState { st ->
                st.copy(
                    creatures = st.creatures + entity.copy(id = newId),
                    fishingSession = st.fishingSession.copy(
                        phase = com.example.game.model.FishingPhase.IDLE_SETUP,
                        lastCatch = null
                    ),
                    toastMessage = "${c.speciesName} (${c.weightKg}kg) '${tank.title}' akvaryumuna konuldu!"
                )
            }
            dirtySave = true
        }
    }

    fun resetFishingSession() {
        fishingReelHeld = false
        mutateState { st ->
            st.copy(
                fishingSession = st.fishingSession.copy(
                    phase = com.example.game.model.FishingPhase.IDLE_SETUP,
                    lineTension = 0f,
                    lastCatch = null
                )
            )
        }
    }

    fun playCutscene(cutsceneId: String) {
        val def = com.example.game.model.CutsceneCatalog.byId(cutsceneId) ?: return
        soundEngine.playCutsceneChord()
        mutateState { st ->
            val seenSet = st.extraSim.seenCutscenesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
            seenSet += cutsceneId
            st.copy(
                activePanel = ActivePanel.NONE,
                activeCutscene = com.example.game.model.ActiveCutsceneState(def = def, elapsedSec = 0f),
                extraSim = st.extraSim.copy(seenCutscenesCsv = seenSet.joinToString(","))
            )
        }
        dirtySave = true
    }

    fun skipCutscene() {
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(activeCutscene = null)
        }
    }

    fun placeSandboxItemAt(gridX: Int, gridZ: Int, itemId: String) {
        val s = liveRenderState
        val item = SpeciesCatalog.sandboxById(itemId) ?: return
        if (s.player.gold < item.price && !s.player.creativeMode) {
            showToast("${item.name} için ${item.price} Altın gerekiyor.")
            return
        }
        val zone = detectZone(gridX.toFloat(), gridZ.toFloat())
        val key = "$gridX,$gridZ"
        val tile = SandboxTileEntity(key = key, gridX = gridX, gridY = gridZ, zone = zone, itemId = itemId)

        viewModelScope.launch(Dispatchers.IO) {
            repo.sandboxDao.upsert(tile)
            var createdHab: HabitatEntity? = null
            if (item.createsHabitatType != null) {
                val hab = HabitatEntity(
                    zone = zone,
                    type = item.createsHabitatType,
                    title = item.name,
                    gridX = gridX,
                    gridY = gridZ,
                    hasHeater = item.createsHabitatType.isAquatic && !item.createsHabitatType.name.startsWith("POND_"),
                    plantsCsv = if (item.createsHabitatType.isAquatic) "red_lotus,hornwort" else ""
                )
                val hid = repo.habitatDao.upsert(hab)
                createdHab = hab.copy(id = hid)
            }

            soundEngine.playUiPop()

            mutateState { st ->
                val newXp = st.player.xp + 15
                val newLevel = 1 + (newXp / 180)
                st.copy(
                    player = st.player.copy(
                        gold = if (st.player.creativeMode) st.player.gold else st.player.gold - item.price,
                        xp = newXp,
                        level = newLevel.coerceAtLeast(st.player.level),
                        reputation = st.player.reputation + item.ecoBonus,
                        shopThemeId = if (item.category.name == "SHOP_THEME") item.id else st.player.shopThemeId
                    ),
                    tiles = st.tiles + (key to tile),
                    habitats = if (createdHab != null) st.habitats + createdHab else st.habitats,
                    toastMessage = "${item.name} 3D dünyaya yerleştirildi!"
                )
            }
        }
    }

    fun counterOfferCustomer(deltaPercent: Int) {
        val cust = liveRenderState.activeCustomer ?: return
        val nextOffer = (cust.currentOffer * (1f + deltaPercent / 100f)).roundToInt()
        val patienceLoss = if (deltaPercent > 12) 32f else 18f
        val newPatience = cust.patience - patienceLoss
        if (newPatience <= 0f || nextOffer > cust.maxBudget * 1.15f) {
            mutateState {
                it.copy(
                    activeCustomer = null,
                    activePanel = ActivePanel.NONE,
                    toastMessage = "${cust.archetypeTitle} fiyatı yüksek bulup dükkandan ayrıldı!"
                )
            }
        } else {
            soundEngine.playUiPop()
            val acceptedOffer = nextOffer.coerceAtMost(cust.maxBudget)
            mutateState {
                it.copy(
                    activeCustomer = cust.copy(
                        currentOffer = acceptedOffer,
                        patience = newPatience,
                        dialog = "Pekala, $acceptedOffer Altına anlaşabiliriz!"
                    )
                )
            }
        }
    }

    fun dismissCustomerAndCallNext() {
        val s = liveRenderState
        val oldCust = s.activeCustomer ?: return
        soundEngine.playUiPop()
        val nextCust = if (s.player.shopOpen) spawnCustomer(s.player, s.creatures, s.shopRating) else null
        mutateState {
            it.copy(
                activeCustomer = nextCust,
                activePanel = if (nextCust != null) ActivePanel.HAGGLE_COUNTER else ActivePanel.NONE,
                toastMessage = if (nextCust != null) {
                    "${oldCust.archetypeTitle} uğurlandı. Yeni müşteri: ${nextCust.archetypeTitle}!"
                } else {
                    "${oldCust.archetypeTitle} kibarca uğurlandı."
                }
            )
        }
    }

    fun completeSaleToCustomer(creatureId: Long) {
        val s = liveRenderState
        val cust = s.activeCustomer ?: return
        val creature = s.creatures.firstOrNull { it.id == creatureId } ?: return
        val price = cust.currentOffer
        soundEngine.playCoinChime()
        particles.spawnBurst3D(6.8f, 1.45f, -0.8f, 14, Color(0xFFFFD54F), kind = 4)

        viewModelScope.launch(Dispatchers.IO) {
            repo.creatureDao.deleteById(creatureId)
            mutateState { st ->
                val newXp = st.player.xp + 35
                val newLevel = 1 + (newXp / 180)
                st.copy(
                    creatures = st.creatures.filterNot { it.id == creatureId },
                    player = st.player.copy(
                        gold = st.player.gold + price,
                        xp = newXp,
                        level = newLevel.coerceAtLeast(st.player.level),
                        reputation = st.player.reputation + if (cust.isVip) 5 else 2
                    ),
                    activeCustomer = null,
                    activePanel = ActivePanel.NONE,
                    toastMessage = "${creature.name} satıldı! +$price Altın kazanıldı."
                )
            }
            advanceQuest("sell", 1)
        }
    }

    fun completeNetCatch(creatureId: Long) {
        val s = liveRenderState
        val cust = s.activeCustomer
        if (cust != null && cust.requestedKind == CreatureKind.FISH) {
            completeSaleToCustomer(creatureId)
        } else {
            soundEngine.playWaterSplash()
            mutateState {
                it.copy(
                    activePanel = ActivePanel.NONE,
                    player = it.player.copy(gold = it.player.gold + 45, xp = it.player.xp + 20),
                    toastMessage = "Balık başarıyla kepçeyle yakalandı! (+45 Altın)"
                )
            }
        }
    }

    fun fulfillTabletOrder(order: TabletOrder) {
        val s = liveRenderState
        val matching = s.creatures.filter { it.kind == order.kind && it.speciesId == order.speciesId }
        if (matching.size < order.count) {
            showToast("Bu sipariş için elinizde ${order.count} adet olmalı (Şu an: ${matching.size}).")
            return
        }
        val toDeliver = matching.take(order.count)
        soundEngine.playCoinChime()
        viewModelScope.launch(Dispatchers.IO) {
            toDeliver.forEach { repo.creatureDao.deleteById(it.id) }
            val nextOrder = generateTabletOrder(s.player.dayCount)
            val newOrderStr = "${nextOrder.customerGroup}|${nextOrder.kind.name}|${nextOrder.speciesId}|${nextOrder.count}|${nextOrder.rewardGold}|${nextOrder.reputationBonus}"
            mutateState { st ->
                st.copy(
                    creatures = st.creatures.filterNot { c -> toDeliver.any { it.id == c.id } },
                    player = st.player.copy(
                        gold = st.player.gold + order.rewardGold,
                        reputation = st.player.reputation + order.reputationBonus,
                        xp = st.player.xp + 50,
                        tabletOrdersCsv = newOrderStr
                    ),
                    toastMessage = "Özel tablet siparişi teslim edildi! +${order.rewardGold} Altın!"
                )
            }
        }
    }

    fun payRent() {
        val s = liveRenderState
        val due = s.player.rentDue
        if (due <= 0) {
            showToast("Ödenmemiş kira veya fatura borcunuz yok!")
            return
        }
        if (s.player.gold < due && !s.player.creativeMode) {
            showToast("Kira ödemek için $due Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - due,
                    rentDue = 0,
                    rentSealed = false
                ),
                toastMessage = "Kira ve faturalar ödendi! Tüm dükkan alanları açık."
            )
        }
        dirtySave = true
    }

    fun payAllTaxesAndFines() {
        val s = liveRenderState
        val p = s.player
        val officerFine = s.activePolice?.fineAmount ?: 0
        val total = p.taxDue + p.policeFineDue + officerFine
        if (total <= 0) {
            showToast("Ödenmemiş vergi veya polis cezası borcunuz yok!")
            return
        }
        if (p.gold < total && !p.creativeMode) {
            showToast("Vergi ve cezayı ödemek için $total Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        policeCooldownSec = 65f
        mutateState { st ->
            val sp = st.player
            val fineNow = st.activePolice?.fineAmount ?: 0
            val dueNow = sp.taxDue + sp.policeFineDue + fineNow
            val leavingPolice = st.activePolice?.copy(phase = PolicePhase.LEAVING)
            st.copy(
                player = sp.copy(
                    gold = if (sp.creativeMode) sp.gold else (sp.gold - dueNow).coerceAtLeast(0),
                    taxDue = 0,
                    taxOverdueDays = 0,
                    policeFineDue = 0,
                    wantedLevel = 0,
                    totalTaxesPaid = sp.totalTaxesPaid + dueNow
                ),
                activePolice = leavingPolice,
                lastArrestSummary = null,
                activePanel = if (st.activePanel == ActivePanel.POLICE_ENCOUNTER) ActivePanel.NONE else st.activePanel,
                toastMessage = if (leavingPolice != null) {
                    "Vergi + ceza ($dueNow Altın) ödendi! Polis memuru teşekkür edip devriyeye döndü."
                } else {
                    "Vergi borcu ($dueNow Altın) ödendi! Maliye siciliniz tertemiz."
                }
            )
        }
        dirtySave = true
    }

    fun executePoliceArrest(autoCaught: Boolean = false) {
        soundEngine.playPoliceSiren()
        policeCooldownSec = 75f
        mutateState { st -> applyPoliceArrestToState(st, autoCaught) }
        dirtySave = true
    }

    fun dismissArrestSummary() {
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                lastArrestSummary = null,
                activePanel = ActivePanel.NONE
            )
        }
    }

    private fun applyPoliceArrestToState(st: WorldUiState, autoCaught: Boolean): WorldUiState {
        val p = st.player
        val officer = st.activePolice
        val officerName = officer?.officerName ?: "Komiser Kaya"
        val taxOwed = p.taxDue
        val fine = officer?.fineAmount ?: SimulationTicker.computeTaxFine(taxOwed, p.taxOverdueDays)
        val totalDebt = taxOwed + p.policeFineDue + fine
        val seized = (p.gold - 35).coerceAtLeast(0).coerceAtMost(totalDebt)
        val remaining = (totalDebt - seized).coerceAtLeast(0)
        val repLoss = 4
        val nextDay = p.dayCount + 1
        val summary = PoliceArrestSummary(
            officerName = officerName,
            taxOwed = taxOwed,
            fineApplied = fine,
            cashSeized = seized,
            remainingDebt = remaining,
            reputationLost = repLoss,
            message = if (autoCaught) {
                "$officerName sizi yakalayıp karakola götürdü! Vergi + $fine Altın para cezası kesildi, $seized Altın kasadan haczedildi ve dükkan 1 gün kapatıldı."
            } else {
                "Vergi borcu ödenemediği için $officerName sizi karakola götürdü! $fine Altın para cezası yazıldı ve dükkan 1 gün kapatıldı."
            }
        )
        policeCooldownSec = 75f
        return st.copy(
            player = p.copy(
                gold = (p.gold - seized).coerceAtLeast(0),
                reputation = (p.reputation - repLoss).coerceAtLeast(0),
                taxDue = 0,
                taxOverdueDays = 0,
                policeFineDue = remaining,
                wantedLevel = 0,
                jailPenaltyCount = p.jailPenaltyCount + 1,
                shopOpen = false,
                dayCount = nextDay,
                calendarDay = ((p.calendarDay) % 28) + 1,
                timeOfDay = 0.28f
            ),
            activePolice = null,
            activeCustomer = null,
            lastArrestSummary = summary,
            activePanel = ActivePanel.POLICE_ENCOUNTER,
            playerX = -5.0f,
            playerFloorY = 0f,
            playerY = 1.64f,
            playerZ = -5.0f,
            toastMessage = "KARAKOL TUTANAĞI: $fine Altın para cezası kesildi, $seized Altın tahsil edildi!"
        )
    }

    fun hireStaff(isCashier: Boolean) {
        val s = liveRenderState
        val cost = if (isCashier) 650 else 480
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("İşe alım için $cost Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                    hasCashier = if (isCashier) true else st.player.hasCashier,
                    hasApprentice = if (!isCashier) true else st.player.hasApprentice
                ),
                toastMessage = if (isCashier) "Kasiyer işe alındı! Otomatik satış desteği aktif." else "Çırak işe alındı! Kafes ve cam temizliğine yardım ediyor."
            )
        }
        dirtySave = true
    }

    fun unlockShopExtension(upstairs: Boolean) {
        val s = liveRenderState
        val cost = if (upstairs) 900 else 600
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("Genişletme için $cost Altın gerekiyor.")
            return
        }
        soundEngine.playCoinChime()
        viewModelScope.launch(Dispatchers.IO) {
            val newHab = if (upstairs) {
                HabitatEntity(
                    zone = WorldZone.UPSTAIRS,
                    type = HabitatType.AVIARY_INDOOR,
                    title = "2. Kat Egzotik Voliyer",
                    gridX = 1,
                    gridY = -6
                )
            } else {
                HabitatEntity(
                    zone = WorldZone.SHOP,
                    type = HabitatType.TANK_SHOWCASE,
                    title = "Arka Oda Dev Vitrini",
                    gridX = 2,
                    gridY = -3,
                    plantsCsv = "amazon_sword,anubias"
                )
            }
            val hid = repo.habitatDao.upsert(newHab)
            mutateState { st ->
                st.copy(
                    player = st.player.copy(
                        gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                        upstairsUnlocked = if (upstairs) true else st.player.upstairsUnlocked,
                        backroomUnlocked = if (!upstairs) true else st.player.backroomUnlocked
                    ),
                    habitats = st.habitats + newHab.copy(id = hid),
                    toastMessage = if (upstairs) "Üst Kat Papağan Voliyeri açıldı!" else "Arka Oda Dev Vitrini açıldı!"
                )
            }
        }
    }

    fun restAtTeaGarden() {
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                player = st.player.copy(xp = st.player.xp + 20, reputation = st.player.reputation + 1),
                creatures = st.creatures.map { it.copy(rest = 100f, funScore = (it.funScore + 15f).coerceAtMost(100f)) },
                toastMessage = "Çay bahçesinde dinlendiniz! Tüm kuşlar ve canlılar neşelendi."
            )
        }
        dirtySave = true
    }

    fun tossCoinInFountain(gx: Int, gz: Int) {
        val now = liveRenderState.simTimeSec
        if (now - lastFountainWishSec < 12f) {
            showToast("Havuzda az önce dilek tuttun — suyun durulmasını bekle!")
            return
        }
        lastFountainWishSec = now
        soundEngine.playCoinChime()
        particles.spawnBurst3D(gx.toFloat(), 1.25f, gz.toFloat(), 18, Color(0xFFFFD54F), kind = 4)
        val luckyBonus = if (((now * 10f).toInt() % 3) == 0) 35 else 15
        mutateState { st ->
            val p = st.player
            val nextXp = p.xp + 15
            st.copy(
                creatures = st.creatures.map { it.copy(bond = (it.bond + 4f).coerceAtMost(100f)) },
                player = p.copy(
                    gold = p.gold + luckyBonus,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(p.level),
                    reputation = p.reputation + 1
                ),
                toastMessage = "Dilek havuzu parıldadı! Tüm canlılara +4 Bağ ve +$luckyBonus Altın şans bonusu!"
            )
        }
        dirtySave = true
    }

    fun restOnBench() {
        val now = liveRenderState.simTimeSec
        if (now - lastBenchRestSec < 12f) {
            showToast("Zaten dinlendin ve enerjin yerinde!")
            return
        }
        lastBenchRestSec = now
        soundEngine.playUiPop()
        mutateState { st ->
            val p = st.player
            val nextXp = p.xp + 12
            st.copy(
                player = p.copy(xp = nextXp, level = (1 + nextXp / 180).coerceAtLeast(p.level), reputation = p.reputation + 1),
                creatures = st.creatures.map { it.copy(rest = (it.rest + 18f).coerceAtMost(100f), funScore = (it.funScore + 8f).coerceAtMost(100f)) },
                toastMessage = "Bahçe köşesinde nefeslendin! +1 İtibar ve canlılara +8 Keyif!"
            )
        }
        dirtySave = true
    }

    fun ringFeedingBell(gx: Int, gz: Int) {
        val now = liveRenderState.simTimeSec
        if (now - lastBellRingSec < 10f) {
            showToast("Besleme çanı hâlâ çınlıyor!")
            return
        }
        lastBellRingSec = now
        soundEngine.playCoinChime()
        particles.spawnBurst3D(gx.toFloat(), 1.65f, gz.toFloat(), 16, Color(0xFFFF8A65), kind = 3)
        mutateState { st ->
            val p = st.player
            val nextXp = p.xp + 14
            st.copy(
                player = p.copy(xp = nextXp, level = (1 + nextXp / 180).coerceAtLeast(p.level)),
                creatures = st.creatures.map {
                    it.copy(
                        funScore = (it.funScore + 10f).coerceAtMost(100f),
                        bond = (it.bond + 4f).coerceAtMost(100f)
                    )
                },
                toastMessage = "Çan çaldı! Tüm kuşlar ve balıklar sevinçle +4 Bağ kazandı!"
            )
        }
        dirtySave = true
    }

    fun greetFriendlyNpc() {
        val now = liveRenderState.simTimeSec
        if (now - lastNpcGreetSec < 14f) {
            showToast("Komşular dükkânını zaten çok beğeniyor!")
            return
        }
        lastNpcGreetSec = now
        soundEngine.playUiPop()
        val quotes = listOf(
            "Vitrinin ışıl ışıl parlıyor, kuş sesleri sokağa neşe katıyor!",
            "Akvaryum bitkilerin harika görünüyor, arkadaşlarıma da tavsiye ettim!",
            "Yeni nadir türlerin şehrin gözdesi oldu, iyi iş çıkarıyorsun!",
            "Dükkân bahçen çok huzurlu, hafta sonu alışverişe uğrayacağım!"
        )
        val msg = quotes[((now * 7f).toInt().coerceAtLeast(0)) % quotes.size]
        mutateState { st ->
            val p = st.player
            val nextXp = p.xp + 12
            st.copy(
                player = p.copy(
                    gold = p.gold + 10,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(p.level)
                ),
                toastMessage = "Komşu: \"$msg\" (+10 Altın & +12 XP)"
            )
        }
        dirtySave = true
    }

    fun rewardMiniGame(title: String, goldEarned: Int, xpEarned: Int) {
        soundEngine.playCoinChime()
        mutateState { st ->
            val newXp = st.player.xp + xpEarned
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + goldEarned,
                    xp = newXp,
                    level = (1 + newXp / 180).coerceAtLeast(st.player.level)
                ),
                toastMessage = "$title tamamlandı! +$goldEarned Altın, +$xpEarned XP"
            )
        }
        dirtySave = true
    }

    fun cycleUpstairsTvChannel() {
        soundEngine.playUiPop()
        val channels = listOf(
            "Kanal 1: Tropikal Mercan Belgeseli",
            "Kanal 2: Amazon Papağanları Şovu",
            "Kanal 3: Akvaryum Kurulum Rehberi",
            "Kanal 4: Şehir Haberleri & Hava"
        )
        mutateState { st ->
            val nextCh = (st.upstairsTvChannel + 1) % channels.size
            st.copy(
                upstairsTvChannel = nextCh,
                toastMessage = "Loft TV: ${channels[nextCh]}"
            )
        }
    }

    fun restOnUpstairsSofa() {
        val now = liveRenderState.simTimeSec
        if (now - lastSofaRestSec < 12f) {
            showToast("Az önce dinlendin — enerjin yerinde!")
            return
        }
        lastSofaRestSec = now
        soundEngine.playUiPop()
        particles.spawnBurst3D(-6.2f, 4.9f, -6.5f, 12, Color(0xFFFFD54F), kind = 3)
        mutateState { st ->
            val nextXp = st.player.xp + 12
            st.copy(
                player = st.player.copy(
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 1
                ),
                creatures = st.creatures.map {
                    it.copy(
                        rest = (it.rest + 15f).coerceAtMost(100f),
                        funScore = (it.funScore + 6f).coerceAtMost(100f)
                    )
                },
                toastMessage = "Üst katta koltukta dinlendin! +1 İtibar & canlılara +6 Keyif!"
            )
        }
        dirtySave = true
    }

    fun rewardCoralDive(pearls: Int, goldEarned: Int, xpEarned: Int) {
        soundEngine.playCoinChime()
        particles.spawnBurst3D(liveRenderState.playerX, 0.8f, liveRenderState.playerZ, 18, Color(0xFF4DD0E1), kind = 2)
        mutateState { st ->
            val newXp = st.player.xp + xpEarned
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + goldEarned,
                    xp = newXp,
                    level = (1 + newXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 1
                ),
                toastMessage = "Mercan Dalışı tamamlandı! $pearls inci toplandı • +$goldEarned Altın, +$xpEarned XP!"
            )
        }
        dirtySave = true
    }

    fun rewardBirdShow(creatureId: Long?, stageTitle: String, score: Int, goldEarned: Int, xpEarned: Int) {
        soundEngine.playBirdChirp(2320f)
        soundEngine.playCoinChime()
        mutateState { st ->
            val newXp = st.player.xp + xpEarned
            val updatedCreatures = if (creatureId != null) {
                st.creatures.map {
                    if (it.id == creatureId) {
                        it.copy(
                            bond = (it.bond + 6f).coerceAtMost(100f),
                            funScore = (it.funScore + 15f).coerceAtMost(100f),
                            careScore = (it.careScore + 4f).coerceAtMost(100f)
                        )
                    } else it
                }
            } else st.creatures
            st.copy(
                creatures = updatedCreatures,
                player = st.player.copy(
                    gold = st.player.gold + goldEarned,
                    xp = newXp,
                    level = (1 + newXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 2
                ),
                toastMessage = "$stageTitle (Skor: $score) alkış topladı! +$goldEarned Altın, +2 İtibar!"
            )
        }
        dirtySave = true
    }

    fun parseQuests(csv: String): List<DailyQuest> {
        return csv.split(",").mapNotNull { token ->
            val parts = token.split(":")
            if (parts.size < 3) return@mapNotNull null
            val id = parts[0]
            val progParts = parts[1].split("/")
            val p = progParts.getOrNull(0)?.toIntOrNull() ?: 0
            val t = progParts.getOrNull(1)?.toIntOrNull() ?: 5
            val r = parts[2].toIntOrNull() ?: 100
            val claimed = parts.getOrNull(3) == "1"
            val title = when (id) {
                "feed" -> "Kuş ve Balıkları Besle"
                "clean" -> "Kafes veya Akvaryum Temizle"
                "sell" -> "Müşteriye Canlı Satışı Yap"
                else -> "Günlük Bakım"
            }
            DailyQuest(id, title, t, p, r, claimed)
        }
    }

    private fun advanceQuest(questId: String, amount: Int) {
        var completedTitle: String? = null
        mutateState { st ->
            val updated = parseQuests(st.player.questsStateCsv).joinToString(",") { q ->
                val nextP = if (q.id == questId) (q.progress + amount).coerceAtMost(q.targetCount) else q.progress
                if (q.id == questId && q.progress < q.targetCount && nextP >= q.targetCount && !q.claimed) {
                    completedTitle = q.title
                }
                "${q.id}:$nextP/${q.targetCount}:${q.rewardGold}:${if (q.claimed) "1" else "0"}"
            }
            st.copy(
                player = st.player.copy(questsStateCsv = updated),
                toastMessage = completedTitle?.let { "Görev tamamlandı: $it! Menü > Görev'den ödülünü al." } ?: st.toastMessage
            )
        }
    }

    fun claimQuest(questId: String) {
        val s = liveRenderState
        val quests = parseQuests(s.player.questsStateCsv)
        val q = quests.firstOrNull { it.id == questId } ?: return
        if (q.progress < q.targetCount || q.claimed) return
        soundEngine.playCoinChime()
        val updatedCsv = quests.joinToString(",") { item ->
            val cl = if (item.id == questId) true else item.claimed
            "${item.id}:${item.progress}/${item.targetCount}:${item.rewardGold}:${if (cl) "1" else "0"}"
        }
        mutateState {
            it.copy(
                player = it.player.copy(
                    gold = it.player.gold + q.rewardGold,
                    questsStateCsv = updatedCsv
                ),
                toastMessage = "Görev ödülü alındı: +${q.rewardGold} Altın!"
            )
        }
        dirtySave = true
    }

    fun parseTabletOrder(csv: String): TabletOrder {
        val parts = csv.split("|")
        return TabletOrder(
            id = "tab_1",
            customerGroup = parts.getOrNull(0) ?: "Anaokulu Grubu",
            kind = runCatching { CreatureKind.valueOf(parts.getOrNull(1) ?: "BIRD") }.getOrDefault(CreatureKind.BIRD),
            speciesId = parts.getOrNull(2) ?: "budgie",
            count = parts.getOrNull(3)?.toIntOrNull() ?: 2,
            rewardGold = parts.getOrNull(4)?.toIntOrNull() ?: 290,
            reputationBonus = parts.getOrNull(5)?.toIntOrNull() ?: 2,
            expiresOnDay = liveRenderState.player.dayCount + 2
        )
    }

    private fun generateTabletOrder(day: Int): TabletOrder {
        val isBird = day % 2 == 0
        val groups = listOf(
            "Mahalle İlkokulu",
            "Sahil Oteli Akvaryumu",
            "Botanik Kafe Terası",
            "Şehir Bilim Müzesi",
            "Egzotik Kuş & Doğa Derneği",
            "Belediye Kültür Parkı"
        )
        val group = groups[(day + Random.nextInt(groups.size)) % groups.size]
        return if (isBird) {
            val sp = SpeciesCatalog.birdSpecies.take(16).random()
            TabletOrder("tab_$day", group, CreatureKind.BIRD, sp.id, 2, (sp.basePrice * 2.8f).roundToInt(), 3, day + 2)
        } else {
            val sp = SpeciesCatalog.fishSpecies.take(20).random()
            TabletOrder("tab_$day", group, CreatureKind.FISH, sp.id, 2, (sp.basePrice * 2.8f).roundToInt(), 3, day + 2)
        }
    }

    private fun spawnCustomer(
        player: PlayerStateEntity,
        creatures: List<CreatureEntity>,
        shopRating: Float = 4.5f
    ): CustomerProfile? {
        val shopStock = creatures.filter { it.isOnSale }
        val pool = if (shopStock.isNotEmpty()) shopStock else creatures
        if (pool.isEmpty()) return null
        val target = pool.random()
        val archetypes = listOf(
            "Meraklı Öğrenci" to false,
            "Genç Aile" to false,
            "Emekli Kanarya Sever" to false,
            "Şehir Fotoğrafçısı" to false,
            "Kafe Sahibi" to false,
            "Biyoloji Öğretmeni" to false,
            "Nadir Renk Koleksiyoncusu" to true,
            "Akvaryum Uzmanı" to true,
            "Egzotik Tür Meraklısı" to true,
            "Denizcilik Kulübü Üyesi" to true
        )
        val (title, vip) = archetypes.random()
        val spName = if (target.kind == CreatureKind.BIRD) {
            SpeciesCatalog.birdById(target.speciesId).name
        } else {
            SpeciesCatalog.fishById(target.speciesId).name
        }
        val baseVal = if (target.kind == CreatureKind.BIRD) {
            (SpeciesCatalog.birdById(target.speciesId).basePrice * SpeciesCatalog.morphById(target.morphOrVariantId).rarityMultiplier).roundToInt()
        } else {
            (SpeciesCatalog.fishById(target.speciesId).basePrice * SpeciesCatalog.variantById(target.morphOrVariantId).rarityMultiplier).roundToInt()
        }
        val ratingMult = when {
            shopRating >= 4.5f -> 1.25f
            shopRating >= 4.2f -> 1.16f
            shopRating >= 3.5f -> 1.0f
            else -> 0.88f
        }
        val offer = (baseVal * (if (vip) 1.35f else 1.15f) * ratingMult).roundToInt()
        return CustomerProfile(
            id = "cust_${System.currentTimeMillis()}",
            archetypeTitle = title,
            personality = BirdPersonality.entries.random(),
            requestedKind = target.kind,
            requestedSpeciesId = target.speciesId,
            requestedMorphOrVariantId = target.morphOrVariantId,
            maxBudget = (offer * 1.32f).roundToInt(),
            currentOffer = offer,
            patience = 100f,
            maxPatience = 100f,
            isVip = vip,
            dialog = if (shopRating >= 4.2f) {
                "Merhaba! Pırıl pırıl dükkanınız için güzel bir $spName arıyorum, $offer Altın teklif ediyorum."
            } else {
                "Merhaba! Güzel bir $spName arıyorum, $offer Altın teklif ediyorum."
            }
        )
    }

    // ============================================================
    // AIRCRAFT FLIGHT CONTROLS & 3D TIME-TRIAL / SKY-RING RACES
    // ============================================================

    fun adjustFlightAltitude(delta: Float) {
        val s = liveRenderState
        if (!s.player.activeVehicle.isAircraft) return
        mutateState { st ->
            st.copy(flightAltitudeAdjust = (st.flightAltitudeAdjust + delta).coerceIn(-10.0f, 22.0f))
        }
    }

    fun startRace(courseId: String) {
        val s = liveRenderState
        val course = WorldActivitiesCatalog.raceCourses.firstOrNull { it.id == courseId } ?: return
        val owned = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        val curVeh = s.player.activeVehicle.takeIf { it != VehicleType.NONE }
            ?: s.player.parkedVehicleType.takeIf { it != VehicleType.NONE }
            ?: owned.lastOrNull()
            ?: VehicleType.NONE
        if (course.requiresAircraft && !curVeh.isAircraft && !s.player.creativeMode) {
            showToast("Gökyüzü yarışı için bir Hava Aracı (Drone/Helikopter/Uçak) seçmelisin!")
            return
        }
        val useVeh = when {
            course.requiresAircraft && curVeh.isAircraft -> curVeh
            course.requiresAircraft && s.player.creativeMode -> VehicleType.ROBINSON_HELI
            !course.requiresAircraft && curVeh != VehicleType.NONE && !curVeh.isAircraft -> curVeh
            else -> owned.firstOrNull { !it.isAircraft } ?: VehicleType.SCOOTER
        }
        val firstWp = course.waypoints.first()
        val startX = if (course.requiresAircraft) -32.5f else 6.5f
        val startZ = if (course.requiresAircraft) 8.2f else 7.6f
        val startFloor = if (useVeh.isAircraft) useVeh.flightAltitude else 0f
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                activePanel = ActivePanel.NONE,
                playerX = startX,
                playerZ = startZ,
                playerFloorY = startFloor,
                playerY = startFloor + 1.56f,
                yawDeg = if (course.requiresAircraft) 90f else 90f,
                player = st.player.copy(activeVehicle = useVeh, parkedVehicleType = useVeh),
                activeRace = ActiveRaceState(
                    courseId = course.id,
                    title = course.title,
                    requiresAircraft = course.requiresAircraft,
                    currentWaypointIndex = 0,
                    totalWaypoints = course.waypoints.size,
                    timeLeftSec = course.timeLimitSec,
                    elapsedSec = 0f,
                    targetX = firstWp.x,
                    targetY = firstWp.y,
                    targetZ = firstWp.z
                ),
                toastMessage = "YARIŞ BAŞLADI: ${course.title}! Işıklı kapılara sür/uç!"
            )
        }
    }

    fun cancelRace() {
        mutateState { it.copy(activeRace = null, toastMessage = "Yarış iptal edildi.") }
    }

    // ============================================================
    // INTERNATIONAL TRADE, BANKING & STOCK MARKET
    // ============================================================

    fun launchIntlShipment(countryCode: String) {
        val s = liveRenderState
        val partner = WorldActivitiesCatalog.internationalPartners.firstOrNull { it.code == countryCode } ?: return
        if (s.activeShipments.size >= 4) {
            showToast("Aynı anda en fazla 4 uluslararası sevkiyat aktif olabilir!")
            return
        }
        val cost = partner.importCostGold
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("${partner.countryName} sevkiyatı için $cost Altın sermaye gerekiyor!")
            return
        }
        val owned = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        val bestVeh = s.player.activeVehicle.takeIf { it != VehicleType.NONE }
            ?: owned.maxByOrNull { it.cargoBonus }
            ?: VehicleType.NONE
        val zeroCustoms = PresidentialDecree.ZERO_CUSTOMS in s.activeDecrees
        val payout = (WorldActivitiesCatalog.computeIntlProfit(partner, bestVeh, s.player.dayCount) *
            if (zeroCustoms) 1.15f else 1.0f).roundToInt()
        val duration = WorldActivitiesCatalog.computeIntlDurationSec(partner, bestVeh) /
            if (PresidentialDecree.WARP_FLEET in s.activeDecrees) 1.4f else 1.0f
        val shipment = ActiveIntlShipment(
            id = "intl_${System.currentTimeMillis()}_${partner.code}",
            countryCode = partner.code,
            title = "${partner.countryName}: ${partner.exportTitle}",
            investedGold = cost,
            expectedPayoutGold = payout,
            vehicleUsedTitle = if (bestVeh != VehicleType.NONE) bestVeh.title else "Ticaret Gemisi",
            progressSec = 0f,
            totalDurationSec = duration,
            xpReward = 26 + (cost / 40)
        )
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost
                ),
                activeShipments = st.activeShipments + shipment,
                toastMessage = "${partner.hubCity} sevkiyatı yola çıktı (${duration.roundToInt()}sn • Tahmini +$payout Altın)!"
            )
        }
        dirtySave = true
    }

    fun exportCreatureIntl(countryCode: String, creatureId: Long) {
        val s = liveRenderState
        val partner = WorldActivitiesCatalog.internationalPartners.firstOrNull { it.code == countryCode } ?: return
        val cr = s.creatures.firstOrNull { it.id == creatureId } ?: return
        val basePrice = if (cr.kind == CreatureKind.BIRD) {
            SpeciesCatalog.birdById(cr.speciesId).basePrice * SpeciesCatalog.morphById(cr.morphOrVariantId).rarityMultiplier
        } else {
            SpeciesCatalog.fishById(cr.speciesId).basePrice * SpeciesCatalog.variantById(cr.morphOrVariantId).rarityMultiplier
        }
        val matchBonus = if (cr.kind == partner.preferredKind) 1.38f else 1.05f
        val owned = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        val bestAir = owned.filter { it.isAircraft }.maxByOrNull { it.cargoBonus }
        val vehMult = if (bestAir != null) 1.35f else 1.0f
        val market = WorldActivitiesCatalog.countryMarketMultiplier(partner.code, s.player.dayCount)
        val finalGold = (basePrice * matchBonus * vehMult * market).roundToInt().coerceAtLeast(110)

        soundEngine.playCoinChime()
        viewModelScope.launch(Dispatchers.IO) { repo.creatureDao.deleteById(cr.id) }
        mutateState { st ->
            val nextXp = st.player.xp + 34
            st.copy(
                creatures = st.creatures.filterNot { it.id == cr.id },
                player = st.player.copy(
                    gold = st.player.gold + finalGold,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 2,
                    tradeDealsDone = st.player.tradeDealsDone + 1
                ),
                toastMessage = "${cr.name} -> ${partner.countryName} ihracatı tamamlandı! +$finalGold Altın!"
            )
        }
        dirtySave = true
    }

    fun depositBank(amount: Int) {
        val s = liveRenderState
        val amt = amount.coerceAtMost(s.player.gold)
        if (amt <= 0) {
            showToast("Yatırılacak yeterli nakit yok!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold - amt,
                    bankSavings = st.player.bankSavings + amt
                ),
                toastMessage = "$amt Altın bankaya yatırıldı (Günlük +%8 faiz işliyor)."
            )
        }
        dirtySave = true
    }

    fun withdrawBank(amount: Int) {
        val s = liveRenderState
        val amt = amount.coerceAtMost(s.player.bankSavings)
        if (amt <= 0) {
            showToast("Banka hesabında bakiye yok!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + amt,
                    bankSavings = st.player.bankSavings - amt
                ),
                toastMessage = "$amt Altın banka hesabından çekildi."
            )
        }
        dirtySave = true
    }

    fun takeLoan(amount: Int) {
        val s = liveRenderState
        val creditMul = 0.65f + (s.extraSim.creditScore / 620f) * 0.55f
        val maxDebt = ((4000 + s.player.level * 1200) * creditMul).roundToInt()
        if (s.player.loanDebt + amount > maxDebt) {
            showToast("Kredi limitiniz dolu (Kredi Notu ${s.extraSim.creditScore} • Maks: $maxDebt Altın)!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + amount,
                    loanDebt = st.player.loanDebt + amount
                ),
                toastMessage = "$amount Altın ticari kredi alındı! (Günlük %10 faiz işler)"
            )
        }
        dirtySave = true
    }

    fun repayLoan(amount: Int) {
        val s = liveRenderState
        val pay = minOf(amount, s.player.loanDebt, s.player.gold)
        if (pay <= 0) {
            showToast("Ödenecek kredi veya yeterli altın yok!")
            return
        }
        soundEngine.playCoinChime()
        val scoreBoost = (pay / 100).coerceIn(4, 35)
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold - pay,
                    loanDebt = (st.player.loanDebt - pay).coerceAtLeast(0)
                ),
                extraSim = st.extraSim.copy(
                    creditScore = (st.extraSim.creditScore + scoreBoost).coerceIn(300, 900)
                ),
                toastMessage = "$pay Altın kredi ödendi! Kredi Notu +$scoreBoost arttı."
            )
        }
        dirtySave = true
    }

    fun openTermDeposit(amount: Int, days: Int, bonusPct: Int) {
        val s = liveRenderState
        if (s.extraSim.termDepositPrincipal > 0) {
            showToast("Aktif vadeli mevduatın zaten açık!")
            return
        }
        val amt = amount.coerceAtMost(s.player.gold)
        if (amt < 200) {
            showToast("Vadeli mevduat için en az 200 Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(gold = st.player.gold - amt),
                extraSim = st.extraSim.copy(
                    termDepositPrincipal = amt,
                    termDepositMaturityDay = st.player.dayCount + days,
                    termDepositBonusPct = bonusPct,
                    creditScore = (st.extraSim.creditScore + 12).coerceIn(300, 900)
                ),
                toastMessage = "$amt Altın ($days Gün • +%$bonusPct bonus) vadeli mevduat açıldı!"
            )
        }
        dirtySave = true
    }

    fun claimTermDeposit() {
        val s = liveRenderState
        val principal = s.extraSim.termDepositPrincipal
        if (principal <= 0) return
        val matured = s.player.dayCount >= s.extraSim.termDepositMaturityDay
        val payout = if (matured) {
            (principal * (1f + s.extraSim.termDepositBonusPct / 100f)).roundToInt()
        } else {
            principal
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(gold = st.player.gold + payout),
                extraSim = st.extraSim.copy(
                    termDepositPrincipal = 0,
                    termDepositMaturityDay = 0,
                    termDepositBonusPct = 0
                ),
                toastMessage = if (matured) {
                    "Vade Doldu! +$payout Altın kârlı mevduat çekildi!"
                } else {
                    "Erken bozum: Anapara $payout Altın iade edildi."
                }
            )
        }
        dirtySave = true
    }

    fun toggleInsurancePolicy() {
        val s = liveRenderState
        if (!s.extraSim.hasInsurancePolicy) {
            val fee = 350
            if (s.player.gold < fee && !s.player.creativeMode) {
                showToast("Kapsamlı Dükkan & Trafik Sigortası için $fee Altın gerekiyor!")
                return
            }
            soundEngine.playCoinChime()
            mutateState { st ->
                st.copy(
                    player = st.player.copy(
                        gold = if (st.player.creativeMode) st.player.gold else st.player.gold - fee
                    ),
                    extraSim = st.extraSim.copy(hasInsurancePolicy = true),
                    toastMessage = "Sigorta Poliçesi Aktif! Trafik hasarı ve yediemin ücreti artık güvende."
                )
            }
        } else {
            soundEngine.playUiPop()
            mutateState { st ->
                st.copy(
                    extraSim = st.extraSim.copy(hasInsurancePolicy = false),
                    toastMessage = "Sigorta poliçesi iptal edildi."
                )
            }
        }
        dirtySave = true
    }

    fun depositSafeBox(amount: Int) {
        val s = liveRenderState
        val amt = amount.coerceAtMost(s.player.gold)
        if (amt <= 0) {
            showToast("Kiralık kasaya koyulacak yeterli nakit yok!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(gold = st.player.gold - amt),
                extraSim = st.extraSim.copy(safeDepositGold = st.extraSim.safeDepositGold + amt),
                toastMessage = "$amt Altın zırhlı kiralık kasaya kilitlendi."
            )
        }
        dirtySave = true
    }

    fun withdrawSafeBox(amount: Int) {
        val s = liveRenderState
        val amt = amount.coerceAtMost(s.extraSim.safeDepositGold)
        if (amt <= 0) {
            showToast("Kiralık kasada altın yok!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(gold = st.player.gold + amt),
                extraSim = st.extraSim.copy(safeDepositGold = st.extraSim.safeDepositGold - amt),
                toastMessage = "$amt Altın kiralık kasadan alındı."
            )
        }
        dirtySave = true
    }

    fun buyStock(symbol: String, qty: Int) {
        val s = liveRenderState
        val list = WorldActivitiesCatalog.parseStocks(s.player.stocksCsv)
        val target = list.firstOrNull { it.symbol == symbol } ?: return
        val cost = target.price * qty
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("$qty lot ${target.symbol} için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        val updated = list.map {
            if (it.symbol == symbol) it.copy(ownedShares = it.ownedShares + qty) else it
        }
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                    stocksCsv = WorldActivitiesCatalog.encodeStocks(updated)
                ),
                toastMessage = "$qty adet ${target.name} hissesi alındı (-$cost Altın)."
            )
        }
        dirtySave = true
    }

    fun sellStockAll(symbol: String) {
        val s = liveRenderState
        val list = WorldActivitiesCatalog.parseStocks(s.player.stocksCsv)
        val target = list.firstOrNull { it.symbol == symbol } ?: return
        if (target.ownedShares <= 0) return
        val revenue = target.price * target.ownedShares
        soundEngine.playCoinChime()
        val updated = list.map {
            if (it.symbol == symbol) it.copy(ownedShares = 0) else it
        }
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + revenue,
                    stocksCsv = WorldActivitiesCatalog.encodeStocks(updated)
                ),
                toastMessage = "${target.ownedShares} adet ${target.symbol} satıldı (+$revenue Altın)!"
            )
        }
        dirtySave = true
    }

    // ============================================================
    // HEIST OPERATIONS, WANTED LEVEL, PET CONTEST & VIP AUCTION
    // ============================================================

    fun buyHeistTool(tool: HeistToolType) {
        val s = liveRenderState
        val owned = s.player.ownedToolsCsv.split(",").filter { it.isNotBlank() }.toSet()
        if (tool.name in owned) return
        if (s.player.gold < tool.price && !s.player.creativeMode) {
            showToast("${tool.title} için ${tool.price} Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        val nextCsv = (owned + tool.name).joinToString(",")
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - tool.price,
                    ownedToolsCsv = nextCsv
                ),
                toastMessage = "${tool.title} alındı! Soygun kasa şansı & gizlilik arttı."
            )
        }
        dirtySave = true
    }

    fun completeHeist(targetId: String, perfectPins: Boolean) {
        val s = liveRenderState
        val target = WorldActivitiesCatalog.heistTargets.firstOrNull { it.id == targetId } ?: return
        val ownedTools = s.player.ownedToolsCsv.split(",").filter { it.isNotBlank() }.toSet()
        val hasThermite = HeistToolType.THERMITE.name in ownedTools
        val hasJammer = HeistToolType.JAMMER.name in ownedTools
        val ownedVeh = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        val getaway = s.player.activeVehicle.takeIf { it != VehicleType.NONE }
            ?: ownedVeh.maxByOrNull { it.speedMps }
            ?: VehicleType.NONE

        val speedBonus = (getaway.speedMps / 25f).coerceIn(0f, 0.35f)
        val thermiteMult = if (hasThermite) 1.22f else 1.0f
        val perfectMult = if (perfectPins) 1.25f else 1.0f
        val baseLoot = Random.nextInt(target.minLootGold, target.maxLootGold + 1)
        val finalLoot = (baseLoot * (1f + speedBonus) * thermiteMult * perfectMult).roundToInt()

        val starGain = if (hasJammer && target.wantedStarsAdd > 1) target.wantedStarsAdd - 1 else target.wantedStarsAdd
        val newWanted = (s.player.wantedLevel + starGain).coerceIn(0, 5)

        val bonusCrates = if (target.grantsExoticCrate) {
            val isBird = Random.nextBoolean()
            val exoticSpecies = if (isBird) {
                listOf("sun_conure", "lorikeet", "african_grey", "cockatoo", "scarlet_macaw").random()
            } else {
                listOf("axolotl", "discus", "flowerhorn", "koi", "arowana").random()
            }
            val morphOrVar = if (isBird) SpeciesCatalog.birdMorphs.random().id else SpeciesCatalog.fishVariants.random().id
            val label = if (isBird) SpeciesCatalog.birdById(exoticSpecies).name else SpeciesCatalog.fishById(exoticSpecies).name
            listOf(
                CargoCrateItem(
                    id = "heist_crate_${System.currentTimeMillis()}",
                    label = "Ganimet: $label",
                    payloadKind = CratePayloadKind.CREATURE,
                    deliveryCode = "0000",
                    kind = if (isBird) CreatureKind.BIRD else CreatureKind.FISH,
                    speciesId = exoticSpecies,
                    morphOrVariantId = morphOrVar,
                    targetHabitatId = 0L,
                    forSale = true,
                    targetZone = WorldZone.SHOP,
                    worldX = 3.2f + Random.nextFloat() * 3.0f,
                    worldZ = -1.6f,
                    needsCourierCode = false
                )
            )
        } else emptyList()

        soundEngine.playVaultDrill()
        soundEngine.playCoinChime()
        particles.spawnBurst3D(s.playerX, s.playerFloorY + 1.4f, s.playerZ, 20, Color(0xFFFFD54F), kind = 4)
        mutateState { st ->
            val seenSet = st.extraSim.seenCutscenesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
            val heistScene = if ("heist_breach" !in seenSet) {
                seenSet += "heist_breach"
                com.example.game.model.CutsceneCatalog.byId("heist_breach")?.let {
                    com.example.game.model.ActiveCutsceneState(def = it)
                }
            } else null
            val nextXp = st.player.xp + 55
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + finalLoot,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    wantedLevel = newWanted,
                    heistsCompleted = st.player.heistsCompleted + 1
                ),
                unboxedCrates = st.unboxedCrates + bonusCrates,
                activeCutscene = heistScene ?: st.activeCutscene,
                extraSim = st.extraSim.copy(seenCutscenesCsv = seenSet.joinToString(",")),
                toastMessage = buildString {
                    append("SOYGUN BAŞARILI! +$finalLoot Altın ganimet (${getaway.title} kaçışı)")
                    if (bonusCrates.isNotEmpty()) append(" + Dükkanda 1 Egzotik Kutu!")
                    append(" • Aranma: ${newWanted}⭐")
                }
            )
        }
        dirtySave = true
    }

    fun completeTacticalHeist(targetId: String, stealthBonusPct: Int, perfectPins: Boolean) {
        val s = liveRenderState
        val target = WorldActivitiesCatalog.heistTargets.firstOrNull { it.id == targetId } ?: return
        val ownedTools = s.player.ownedToolsCsv.split(",").filter { it.isNotBlank() }.toSet()
        val hasThermite = HeistToolType.THERMITE.name in ownedTools
        val hasJammer = HeistToolType.JAMMER.name in ownedTools
        val ownedVeh = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        val getaway = s.player.activeVehicle.takeIf { it != VehicleType.NONE }
            ?: ownedVeh.maxByOrNull { it.speedMps }
            ?: VehicleType.NONE

        val speedBonus = (getaway.speedMps / 25f).coerceIn(0f, 0.35f)
        val thermiteMult = if (hasThermite) 1.22f else 1.0f
        val perfectMult = if (perfectPins) 1.25f else 1.0f
        val stealthMult = 1f + (stealthBonusPct.coerceIn(0, 100) / 250f)
        val baseLoot = Random.nextInt(target.minLootGold, target.maxLootGold + 1)
        val finalLoot = (baseLoot * (1f + speedBonus) * thermiteMult * perfectMult * stealthMult).roundToInt()

        val rawStarGain = if (stealthBonusPct >= 85) (target.wantedStarsAdd - 1).coerceAtLeast(0) else target.wantedStarsAdd
        val starGain = if (hasJammer && rawStarGain > 1) rawStarGain - 1 else rawStarGain
        val newWanted = (s.player.wantedLevel + starGain).coerceIn(0, 5)

        val bonusCrates = if (target.grantsExoticCrate) {
            val isBird = Random.nextBoolean()
            val exoticSpecies = if (isBird) {
                listOf("sun_conure", "lorikeet", "african_grey", "cockatoo", "scarlet_macaw").random()
            } else {
                listOf("axolotl", "discus", "flowerhorn", "koi", "arowana").random()
            }
            val morphOrVar = if (isBird) SpeciesCatalog.birdMorphs.random().id else SpeciesCatalog.fishVariants.random().id
            val label = if (isBird) SpeciesCatalog.birdById(exoticSpecies).name else SpeciesCatalog.fishById(exoticSpecies).name
            listOf(
                CargoCrateItem(
                    id = "heist_crate_${System.currentTimeMillis()}",
                    label = "Ganimet: $label",
                    payloadKind = CratePayloadKind.CREATURE,
                    deliveryCode = "0000",
                    kind = if (isBird) CreatureKind.BIRD else CreatureKind.FISH,
                    speciesId = exoticSpecies,
                    morphOrVariantId = morphOrVar,
                    targetHabitatId = 0L,
                    forSale = true,
                    targetZone = WorldZone.SHOP,
                    worldX = 3.2f + Random.nextFloat() * 3.0f,
                    worldZ = -1.6f,
                    needsCourierCode = false
                )
            )
        } else emptyList()

        soundEngine.playVaultDrill()
        soundEngine.playCoinChime()
        particles.spawnBurst3D(s.playerX, s.playerFloorY + 1.4f, s.playerZ, 24, Color(0xFFFFD54F), kind = 4)
        mutateState { st ->
            val seenSet = st.extraSim.seenCutscenesCsv.split(",").filter { it.isNotBlank() }.toMutableSet()
            val heistScene = if ("heist_breach" !in seenSet) {
                seenSet += "heist_breach"
                com.example.game.model.CutsceneCatalog.byId("heist_breach")?.let {
                    com.example.game.model.ActiveCutsceneState(def = it)
                }
            } else null
            val nextXp = st.player.xp + 75
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + finalLoot,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    wantedLevel = newWanted,
                    heistsCompleted = st.player.heistsCompleted + 1
                ),
                unboxedCrates = st.unboxedCrates + bonusCrates,
                activeCutscene = heistScene ?: st.activeCutscene,
                extraSim = st.extraSim.copy(seenCutscenesCsv = seenSet.joinToString(",")),
                toastMessage = buildString {
                    append("TAKTİK SOYGUN TAMAMLANDI! +%$stealthBonusPct Gizlilik • +$finalLoot Altın")
                    if (bonusCrates.isNotEmpty()) append(" + Egzotik Kutu!")
                    append(" • Aranma: ${newWanted}⭐")
                }
            )
        }
        dirtySave = true
    }

    fun failHeist(targetId: String) {
        val s = liveRenderState
        val target = WorldActivitiesCatalog.heistTargets.firstOrNull { it.id == targetId } ?: return
        soundEngine.playPoliceSiren()
        val nextWanted = (s.player.wantedLevel + target.wantedStarsAdd).coerceIn(1, 5)
        val fine = (target.minLootGold * 0.25f).roundToInt().coerceAtLeast(90)
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    wantedLevel = nextWanted,
                    policeFineDue = st.player.policeFineDue + fine
                ),
                toastMessage = "ALARM ÇALDI! Soygun başarısız — +$fine Altın ceza ve ${nextWanted}⭐ Aranma!"
            )
        }
        dirtySave = true
    }

    fun payWantedBail() {
        val s = liveRenderState
        val stars = s.player.wantedLevel
        if (stars <= 0) {
            showToast("Şu anda polis tarafından aranmıyorsun!")
            return
        }
        val bailCost = stars * 180
        if (s.player.gold < bailCost && !s.player.creativeMode) {
            showToast("Kefaletle sicil temizlemek için $bailCost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        policeCooldownSec = 60f
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - bailCost,
                    wantedLevel = 0
                ),
                activePolice = st.activePolice?.copy(phase = PolicePhase.LEAVING),
                toastMessage = "Kefalet ödendi ($bailCost Altın)! Aranma yıldızları temizlendi."
            )
        }
        dirtySave = true
    }

    fun enterPetContest(creatureId: Long) {
        val s = liveRenderState
        val cr = s.creatures.firstOrNull { it.id == creatureId } ?: return
        val entryFee = 50
        if (s.player.gold < entryFee && !s.player.creativeMode) {
            showToast("Yarışma katılım ücreti $entryFee Altın!")
            return
        }
        val rarity = if (cr.kind == CreatureKind.BIRD) {
            SpeciesCatalog.morphById(cr.morphOrVariantId).rarityMultiplier
        } else {
            SpeciesCatalog.variantById(cr.morphOrVariantId).rarityMultiplier
        }
        val talkBonus = if (cr.kind == CreatureKind.BIRD && cr.learnedWordsCsv.isNotBlank()) 16 else 0
        val score = (cr.health * 0.35f + cr.bond * 0.30f + cr.careScore * 0.25f + rarity * 12f + talkBonus).roundToInt()
        val prize = when {
            score >= 95 -> 420
            score >= 78 -> 240
            score >= 60 -> 130
            else -> 65
        }
        val rank = when {
            score >= 95 -> "ALTIN KUPA (1.)"
            score >= 78 -> "GÜMÜŞ MADALYA (2.)"
            score >= 60 -> "BRONZ ÖDÜL (3.)"
            else -> "Mansiyon Ödülü"
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            val nextXp = st.player.xp + 30
            st.copy(
                player = st.player.copy(
                    gold = (if (st.player.creativeMode) st.player.gold else st.player.gold - entryFee) + prize,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 2
                ),
                toastMessage = "${cr.name} ($score puan) -> $rank! +$prize Altın ödül kazandın!"
            )
        }
        dirtySave = true
    }

    fun runVipAuction(creatureId: Long) {
        val s = liveRenderState
        val cr = s.creatures.firstOrNull { it.id == creatureId } ?: return
        val baseVal = if (cr.kind == CreatureKind.BIRD) {
            SpeciesCatalog.birdById(cr.speciesId).basePrice * SpeciesCatalog.morphById(cr.morphOrVariantId).rarityMultiplier
        } else {
            SpeciesCatalog.fishById(cr.speciesId).basePrice * SpeciesCatalog.variantById(cr.morphOrVariantId).rarityMultiplier
        }
        val repBoost = 1.0f + (s.player.reputation / 120f).coerceIn(0f, 0.35f)
        val auctionRoll = 1.42f + Random.nextFloat() * 0.72f
        val finalBid = (baseVal * repBoost * auctionRoll).roundToInt().coerceAtLeast(140)
        val buyerName = AUCTION_BUYERS.random()
        soundEngine.playCoinChime()
        viewModelScope.launch(Dispatchers.IO) { repo.creatureDao.deleteById(cr.id) }
        mutateState { st ->
            val nextXp = st.player.xp + 40
            st.copy(
                creatures = st.creatures.filterNot { it.id == cr.id },
                player = st.player.copy(
                    gold = st.player.gold + finalBid,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 3
                ),
                toastMessage = "MÜZAYEDE SATILDI! $buyerName '${cr.name}' için $finalBid Altın ödedi!"
            )
        }
        dirtySave = true
    }

    // ============================================================
    // OPEN-SEA TRAVEL TO PLAYABLE CITIES & CHAIN MARKET EMPIRE
    // ============================================================

    fun buyChainBranch(branchId: String) {
        val s = liveRenderState
        val def = CityAndChainCatalog.branchById(branchId) ?: return
        if (s.chainBranches.any { it.id == branchId }) {
            showToast("${def.name} şubesine zaten sahipsin!")
            return
        }
        if (s.player.gold < def.purchasePrice && !s.player.creativeMode) {
            showToast("${def.name} açılışı için ${def.purchasePrice} Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            val nextXp = st.player.xp + 75
            val newList = st.chainBranches + ChainBranchState(id = branchId, level = 1)
            st.copy(
                chainBranches = newList,
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - def.purchasePrice,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 8
                ),
                toastMessage = "YENİ ZİNCİR ŞUBE AÇILDI: ${def.name}! Şimdi işçi alarak pasif gelirini büyüt!"
            )
        }
        dirtySave = true
    }

    fun hireBranchWorker(branchId: String, role: BranchWorkerRole) {
        val s = liveRenderState
        val branchDef = CityAndChainCatalog.branchById(branchId) ?: return
        val stBranch = s.chainBranches.firstOrNull { it.id == branchId }
        if (stBranch == null) {
            showToast("İşçi almak için önce ${branchDef.name} şubesini satın alın!")
            return
        }
        val curCount = stBranch.workers[role] ?: 0
        if (curCount >= 6) {
            showToast("Bu şubede maksimum 6 ${role.title} çalıştırılabilir!")
            return
        }
        if (s.player.gold < role.hireCost && !s.player.creativeMode) {
            showToast("${role.title} işe almak için ${role.hireCost} Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            val updatedBranches = st.chainBranches.map { b ->
                if (b.id == branchId) {
                    val m = b.workers.toMutableMap()
                    m[role] = curCount + 1
                    b.copy(workers = m)
                } else b
            }
            st.copy(
                chainBranches = updatedBranches,
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - role.hireCost,
                    xp = st.player.xp + 22,
                    reputation = st.player.reputation + 2
                ),
                toastMessage = "${branchDef.name} şubesine ${role.title} alındı! (+${role.passiveGoldPerMin} Altın/dk)"
            )
        }
        dirtySave = true
    }

    fun upgradeChainBranch(branchId: String) {
        val s = liveRenderState
        val def = CityAndChainCatalog.branchById(branchId) ?: return
        val stBranch = s.chainBranches.firstOrNull { it.id == branchId } ?: return
        if (stBranch.level >= 5) {
            showToast("${def.name} zaten maksimum Seviye 5!")
            return
        }
        val cost = CityAndChainCatalog.branchUpgradeCost(def, stBranch.level)
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("Şube yükseltmesi için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        val nextLv = stBranch.level + 1
        mutateState { st ->
            val updated = st.chainBranches.map {
                if (it.id == branchId) it.copy(level = nextLv) else it
            }
            st.copy(
                chainBranches = updated,
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost,
                    xp = st.player.xp + 40,
                    reputation = st.player.reputation + 4
                ),
                toastMessage = "${def.name} Seviye $nextLv oldu! Pasif geliri %35 arttı!"
            )
        }
        dirtySave = true
    }

    fun setBranchTheme(branchId: String, themeName: String) {
        val def = CityAndChainCatalog.branchById(branchId) ?: return
        soundEngine.playUiPop()
        mutateState { st ->
            val updated = st.chainBranches.map {
                if (it.id == branchId) it.copy(interiorTheme = themeName) else it
            }
            st.copy(
                chainBranches = updated,
                toastMessage = "${def.name} iç dekorasyonu '$themeName' temasına güncellendi!"
            )
        }
        dirtySave = true
    }

    // ============================================================
    // GRAPHICS / PERFORMANCE SETTINGS, WEATHER, RELICS, CONTESTS, AUCTION & RIVALS
    // ============================================================

    fun updatePerfSettings(transform: (PerfControlSettings) -> PerfControlSettings) {
        mutateState { st ->
            val updated = transform(st.perfSettings).let { ps ->
                ps.copy(
                    targetFps = TargetFpsOption.fromInt(ps.targetFps).fps,
                    drawDistanceMul = ps.drawDistanceMul.coerceIn(0.6f, 1.5f),
                    steerSensitivity = ps.steerSensitivity.coerceIn(0.5f, 2.0f)
                )
            }
            st.copy(
                perfSettings = updated,
                player = st.player.copy(
                    graphicsPreset = updated.graphicsPreset.id,
                    targetFps = updated.targetFps,
                    drawDistanceMul = updated.drawDistanceMul,
                    steerSensitivity = updated.steerSensitivity,
                    tiltSteering = updated.tiltSteering,
                    weatherAutoCycle = updated.weatherAutoCycle
                )
            )
        }
        dirtySave = true
    }

    fun setHudEditMode(enabled: Boolean) {
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                hudEditMode = enabled,
                activePanel = if (enabled) ActivePanel.NONE else st.activePanel,
                photoMode = if (enabled) false else st.photoMode,
                toastMessage = if (enabled) {
                    "Kontrol Düzenleyici: Parçaları sürükle, boyut/şeffaflık ayarla ve Kaydet'e bas."
                } else {
                    "Kontrol düzeni kaydedildi!"
                }
            )
        }
        if (!enabled) dirtySave = true
    }

    fun toggleHudEditMode() {
        setHudEditMode(!liveRenderState.hudEditMode)
    }

    fun updateHudLayout(transform: (HudControlLayoutSettings) -> HudControlLayoutSettings) {
        mutateState { st ->
            val updated = transform(st.hudLayout).normalized()
            st.copy(
                hudLayout = updated,
                player = st.player.copy(hudLayoutJson = HudLayoutCodec.encode(updated))
            )
        }
        dirtySave = true
    }

    fun resetHudLayout() {
        soundEngine.playUiPop()
        val defaults = HudControlLayoutSettings()
        mutateState { st ->
            st.copy(
                hudLayout = defaults,
                player = st.player.copy(hudLayoutJson = HudLayoutCodec.encode(defaults)),
                toastMessage = "Joystick ve HUD düzeni varsayılana sıfırlandı."
            )
        }
        dirtySave = true
    }

    fun applyHudLayoutPreset(preset: HudControlLayoutSettings, label: String) {
        soundEngine.playUiPop()
        val normalized = preset.normalized()
        mutateState { st ->
            st.copy(
                hudLayout = normalized,
                player = st.player.copy(hudLayoutJson = HudLayoutCodec.encode(normalized)),
                toastMessage = "Kontrol Düzeni: $label uygulandı!"
            )
        }
        dirtySave = true
    }

    fun setManualWeather(weather: DynamicWeatherType) {
        soundEngine.playUiPop()
        weatherCycleTimerSec = 0f
        mutateState { st ->
            val nextPerf = st.perfSettings.copy(weatherAutoCycle = false)
            st.copy(
                dynamicWeather = weather,
                perfSettings = nextPerf,
                player = st.player.copy(
                    weather = weather.id,
                    weatherAutoCycle = false
                ),
                toastMessage = "Hava Durumu: ${weather.title} • ${weather.description}"
            )
        }
        dirtySave = true
    }

    fun toggleWeatherAutoCycle() {
        soundEngine.playUiPop()
        mutateState { st ->
            val nextAuto = !st.perfSettings.weatherAutoCycle
            st.copy(
                perfSettings = st.perfSettings.copy(weatherAutoCycle = nextAuto),
                player = st.player.copy(weatherAutoCycle = nextAuto),
                toastMessage = if (nextAuto) "Otomatik Mevsimsel Hava Döngüsü AÇILDI." else "Manuel Hava Kontrolü Açık."
            )
        }
        dirtySave = true
    }

    fun collectWorldRelic(relicId: String) {
        val s = liveRenderState
        val relic = MegaContentCatalog.worldRelics.firstOrNull { it.id == relicId } ?: return
        if (relicId in s.collectedRelics) {
            showToast("${relic.title} zaten müzene eklendi!")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(relic.worldX, relic.worldY + 0.4f, relic.worldZ, 22, relic.kind.color, kind = 4)
        mutateState { st ->
            val nextXp = st.player.xp + relic.xpReward
            val nextCollected = st.collectedRelics + relic.id
            st.copy(
                collectedRelics = nextCollected,
                player = st.player.copy(
                    gold = st.player.gold + relic.rewardGold,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 2
                ),
                toastMessage = "ESER BULUNDU (${nextCollected.size}/${MegaContentCatalog.worldRelics.size}): ${relic.title}! +${relic.rewardGold} Altın!"
            )
        }
        dirtySave = true
    }

    fun enterContest(divisionId: String, creatureId: Long) {
        val s = liveRenderState
        val division = MegaContentCatalog.contestDivisions.firstOrNull { it.id == divisionId } ?: return
        val creature = s.creatures.firstOrNull { it.id == creatureId } ?: return
        if (creature.kind != division.kind) {
            showToast("Bu kategori yalnızca ${if (division.kind == CreatureKind.BIRD) "Kuşlar" else "Balıklar"} içindir!")
            return
        }
        if (s.player.level < division.minLevel && !s.player.creativeMode) {
            showToast("${division.title} için Seviye ${division.minLevel} gerekiyor!")
            return
        }
        if (s.player.gold < division.entryFee && !s.player.creativeMode) {
            showToast("Katılım ücreti için ${division.entryFee} Altın gerekiyor!")
            return
        }
        val res = WorldExpansionEngine.evaluateContest(division, creature, s.shopRating)
        if (res.placement <= 2) soundEngine.playCoinChime() else soundEngine.playUiPop()
        mutateState { st ->
            val fee = if (st.player.creativeMode) 0 else division.entryFee
            val nextGold = (st.player.gold - fee + res.rewardGold).coerceAtLeast(0)
            val xpGain = (5 - res.placement) * 18
            val nextXp = st.player.xp + xpGain
            val newTrophies = if (res.trophyUnlocked != null) st.earnedTrophies + res.trophyUnlocked else st.earnedTrophies
            val isWin = res.placement == 1
            st.copy(
                earnedTrophies = newTrophies,
                lastContestResult = res,
                player = st.player.copy(
                    gold = nextGold,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + if (isWin) 5 else 1,
                    contestWins = st.player.contestWins + if (isWin) 1 else 0,
                    bestContestScore = maxOf(st.player.bestContestScore, res.score)
                ),
                toastMessage = if (isWin) {
                    "1. OLDU! ${creature.name} kupayı ve +${res.rewardGold} Altın ödülü kazandı!"
                } else {
                    "${res.placement}. Sıra (${res.score} Puan) • +${res.rewardGold} Altın"
                }
            )
        }
        dirtySave = true
    }

    fun refreshAuctionLots() {
        val s = liveRenderState
        soundEngine.playUiPop()
        val seedDay = s.player.dayCount + (s.simTimeSec.toInt() / 10) + 1
        val lots = MegaContentCatalog.generateDailyAuctionLots(seedDay)
        mutateState { st ->
            st.copy(
                auctionLots = lots,
                toastMessage = "Dünya Açık Artırma Salonuna 6 yeni nadir ilan eklendi!"
            )
        }
        dirtySave = true
    }

    fun bidAuctionLot(lotId: String) {
        val s = liveRenderState
        val lot = s.auctionLots.firstOrNull { it.id == lotId } ?: return
        if (lot.isPlayerListing) {
            showToast("Kendi ilanına teklif veremezsin!")
            return
        }
        val bidStep = (lot.currentBid * 0.14f).roundToInt().coerceAtLeast(35)
        val nextBid = lot.currentBid + bidStep
        if (s.player.gold < nextBid && !s.player.creativeMode) {
            showToast("Teklif için $nextBid Altın gerekiyor!")
            return
        }
        val winsImmediately = nextBid >= (lot.buyoutPrice * 0.90f).roundToInt() || Random.nextFloat() < 0.42f
        if (winsImmediately) {
            acquireAuctionCreature(lot, paidPrice = nextBid)
        } else {
            soundEngine.playUiPop()
            val rivalRaise = nextBid + (bidStep / 2).coerceAtLeast(20)
            mutateState { st ->
                val updated = st.auctionLots.map {
                    if (it.id == lotId) it.copy(currentBid = rivalRaise.coerceAtMost(it.buyoutPrice)) else it
                }
                st.copy(
                    auctionLots = updated,
                    toastMessage = "Teklif verdin ($nextBid), rakip koleksiyoner $rivalRaise Altına yükseltti!"
                )
            }
            dirtySave = true
        }
    }

    fun buyoutAuctionLot(lotId: String) {
        val lot = liveRenderState.auctionLots.firstOrNull { it.id == lotId } ?: return
        if (lot.isPlayerListing) return
        acquireAuctionCreature(lot, paidPrice = lot.buyoutPrice)
    }

    private fun acquireAuctionCreature(lot: AuctionLot, paidPrice: Int) {
        val s = liveRenderState
        if (s.player.gold < paidPrice && !s.player.creativeMode) {
            showToast("Satın almak için $paidPrice Altın gerekiyor!")
            return
        }
        val targetHab = s.habitats.firstOrNull { hab ->
            hab.type.isAquatic == (lot.kind == CreatureKind.FISH) &&
                s.creatures.count { it.habitatId == hab.id } < hab.type.capacity
        }
        if (targetHab == null) {
            showToast("Açık Artırma canlısını yerleştirmek için boş bir ${if (lot.kind == CreatureKind.BIRD) "kafes" else "akvaryum"} açmalısın!")
            return
        }
        val entity = CreatureEntity(
            habitatId = targetHab.id,
            kind = lot.kind,
            speciesId = lot.speciesId,
            morphOrVariantId = lot.morphOrVariantId,
            carrierGeneId = lot.morphOrVariantId,
            name = lot.petName,
            ringCode = if (lot.kind == CreatureKind.BIRD) "AUC-${Random.nextInt(100, 999)}" else "",
            sex = if (Random.nextBoolean()) Sex.MALE else Sex.FEMALE,
            personality = BirdPersonality.entries.random(),
            bond = lot.bondLevel.toFloat(),
            isOnSale = false,
            salePrice = (paidPrice * 1.35f).roundToInt(),
            isFreeFlying = targetHab.type == HabitatType.AVIARY_GARDEN || targetHab.type == HabitatType.AVIARY_INDOOR,
            posX = 0.35f + Random.nextFloat() * 0.3f,
            posY = 0.35f + Random.nextFloat() * 0.3f
        )
        soundEngine.playCoinChime()
        viewModelScope.launch(Dispatchers.IO) {
            val newId = repo.creatureDao.upsert(entity)
            val combo = WorldExpansionEngine.comboKey(entity.kind, entity.speciesId, entity.morphOrVariantId)
            mutateState { st ->
                val actualCost = if (st.player.creativeMode) 0 else paidPrice
                val nextXp = st.player.xp + 36
                st.copy(
                    creatures = st.creatures + entity.copy(id = newId),
                    auctionLots = st.auctionLots.filterNot { it.id == lot.id },
                    discoveredCombos = st.discoveredCombos + combo,
                    player = st.player.copy(
                        gold = (st.player.gold - actualCost).coerceAtLeast(0),
                        xp = nextXp,
                        level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                        reputation = st.player.reputation + 4
                    ),
                    toastMessage = "MÜZAYEDE KAZANILDI! ${lot.petName} -> ${targetHab.title} içine yerleşti!"
                )
            }
            dirtySave = true
        }
    }

    fun listCreatureOnAuction(creatureId: Long) {
        val s = liveRenderState
        val cr = s.creatures.firstOrNull { it.id == creatureId } ?: return
        val salePayout = (cr.salePrice * 1.45f + cr.bond * 3.5f).roundToInt().coerceAtLeast(120)
        soundEngine.playCoinChime()
        viewModelScope.launch(Dispatchers.IO) {
            repo.creatureDao.deleteById(creatureId)
            mutateState { st ->
                val updated = st.creatures.filterNot { it.id == creatureId }
                val nextXp = st.player.xp + 28
                st.copy(
                    creatures = updated,
                    shopRating = computeShopRating(st.habitats, updated),
                    player = st.player.copy(
                        gold = st.player.gold + salePayout,
                        xp = nextXp,
                        level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                        reputation = st.player.reputation + 2
                    ),
                    toastMessage = "İHALE SATIŞI: ${cr.name} Dünya Açık Artırmasında $salePayout Altına satıldı!"
                )
            }
            dirtySave = true
        }
    }

    fun buyRivalSignaturePet(rivalId: String) {
        val s = liveRenderState
        val rival = MegaContentCatalog.rivalTycoons.firstOrNull { it.id == rivalId } ?: return
        if (s.player.gold < rival.signaturePrice && !s.player.creativeMode) {
            showToast("${rival.name} özel soyu için ${rival.signaturePrice} Altın gerekiyor!")
            return
        }
        val targetHab = s.habitats.firstOrNull { hab ->
            hab.type.isAquatic == (rival.specialtyKind == CreatureKind.FISH) &&
                s.creatures.count { it.habitatId == hab.id } < hab.type.capacity
        }
        if (targetHab == null) {
            showToast("Özel canlı için boş ${if (rival.specialtyKind == CreatureKind.BIRD) "kafes" else "akvaryum"} gerekiyor!")
            return
        }
        val pet = CreatureEntity(
            habitatId = targetHab.id,
            kind = rival.specialtyKind,
            speciesId = rival.signatureSpeciesId,
            morphOrVariantId = rival.signatureVariantId,
            carrierGeneId = rival.signatureVariantId,
            name = "${rival.name.substringAfter(" ")} Özel Soyu",
            ringCode = if (rival.specialtyKind == CreatureKind.BIRD) "VIP-${Random.nextInt(100, 999)}" else "",
            sex = if (Random.nextBoolean()) Sex.MALE else Sex.FEMALE,
            personality = BirdPersonality.TALKATIVE,
            bond = 65f,
            careScore = 96f,
            health = 100f,
            isOnSale = false,
            salePrice = (rival.signaturePrice * 1.4f).roundToInt(),
            isFreeFlying = targetHab.type == HabitatType.AVIARY_GARDEN || targetHab.type == HabitatType.AVIARY_INDOOR,
            posX = 0.45f,
            posY = 0.45f
        )
        soundEngine.playCoinChime()
        viewModelScope.launch(Dispatchers.IO) {
            val id = repo.creatureDao.upsert(pet)
            val combo = WorldExpansionEngine.comboKey(pet.kind, pet.speciesId, pet.morphOrVariantId)
            mutateState { st ->
                val cost = if (st.player.creativeMode) 0 else rival.signaturePrice
                val nextXp = st.player.xp + 45
                st.copy(
                    creatures = st.creatures + pet.copy(id = id),
                    discoveredCombos = st.discoveredCombos + combo,
                    player = st.player.copy(
                        gold = (st.player.gold - cost).coerceAtLeast(0),
                        xp = nextXp,
                        level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                        reputation = st.player.reputation + 5
                    ),
                    toastMessage = "${rival.name} dükkanından özel soy alındı -> ${targetHab.title}!"
                )
            }
            dirtySave = true
        }
    }

    // ============================================================
    // INTER-WORLD TRADE, COUNTRY PALACE GOVERNANCE, BLACK MARKET & WEDDING RAIDS
    // ============================================================

    fun launchInterworldShipment(worldId: String) {
        val s = liveRenderState
        val world = CosmicAndNationCatalog.worldById(worldId)
        if (s.player.level < world.minLevel && !s.player.creativeMode) {
            showToast("${world.name} rotası için Seviye ${world.minLevel} gerekiyor!")
            return
        }
        if (s.interworldShipments.size >= 4) {
            showToast("Aynı anda en fazla 4 dünyalar arası portal sevkiyatı çalışabilir!")
            return
        }
        val cost = world.launchCostGold
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("${world.name} kargosu için $cost Altın gerekiyor!")
            return
        }
        val owned = parseOwnedVehicles(s.player.ownedVehiclesCsv)
        val hasUfo = s.player.activeVehicle == VehicleType.UFO_SAUCER || VehicleType.UFO_SAUCER in owned
        val hasJet = s.player.activeVehicle.isAircraft || owned.any { it.isAircraft }
        val mul = when {
            hasUfo -> world.ufoBonusMultiplier
            hasJet -> 1.25f
            else -> 1.0f
        }
        val payout = (world.basePayoutGold * mul).roundToInt()
        val duration = if (hasUfo) (world.transitSec * 0.65f).coerceAtLeast(8f) else world.transitSec
        val shipment = ActiveInterworldShipment(
            id = "iw_${System.currentTimeMillis()}_${world.id}",
            worldId = world.id,
            worldName = world.name,
            cargoLabel = world.importItemTitle,
            progress = 0f,
            totalSec = duration,
            payoutGold = payout,
            bonusXp = 42 + world.minLevel * 10
        )
        soundEngine.playCoinChime()
        particles.spawnBurst3D(135f, 2.5f, 25f, 18, world.accentColor, kind = 4)
        mutateState { st ->
            st.copy(
                interworldShipments = st.interworldShipments + shipment,
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost
                ),
                toastMessage = "PORTAL AÇILDI! ${world.name} kargosu fırlatıldı (${duration.roundToInt()}sn • +$payout Altın)!"
            )
        }
        dirtySave = true
    }

    fun buyCosmicStock(symbol: String, qty: Int) {
        val s = liveRenderState
        val target = s.cosmicStocks.firstOrNull { it.symbol == symbol } ?: return
        val cost = target.price * qty
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("$qty lot ${target.symbol} için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        val updated = s.cosmicStocks.map {
            if (it.symbol == symbol) it.copy(ownedShares = it.ownedShares + qty) else it
        }
        mutateState { st ->
            st.copy(
                cosmicStocks = updated,
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost
                ),
                toastMessage = "$qty adet ${target.name} (${target.worldTag}) hissesi alındı!"
            )
        }
        dirtySave = true
    }

    fun sellCosmicStockAll(symbol: String) {
        val s = liveRenderState
        val target = s.cosmicStocks.firstOrNull { it.symbol == symbol } ?: return
        if (target.ownedShares <= 0) return
        val revenue = target.price * target.ownedShares
        soundEngine.playCoinChime()
        val updated = s.cosmicStocks.map {
            if (it.symbol == symbol) it.copy(ownedShares = 0) else it
        }
        mutateState { st ->
            st.copy(
                cosmicStocks = updated,
                player = st.player.copy(gold = st.player.gold + revenue),
                toastMessage = "${target.ownedShares} adet ${target.symbol} satıldı (+$revenue Altın)!"
            )
        }
        dirtySave = true
    }

    fun buyBlackMarketDeal(dealId: String) {
        val s = liveRenderState
        val deal = CosmicAndNationCatalog.blackMarketDeals.firstOrNull { it.id == dealId } ?: return
        if (s.player.gold < deal.costGold && !s.player.creativeMode) {
            showToast("${deal.title} için ${deal.costGold} Altın gerekiyor!")
            return
        }
        val fee = if (s.player.creativeMode) 0 else deal.costGold
        soundEngine.playCoinChime()
        when (deal.id) {
            "bm_cosmic_egg" -> {
                val targetHab = s.habitats.firstOrNull { h ->
                    s.creatures.count { it.habitatId == h.id } < h.type.capacity
                }
                if (targetHab != null) {
                    val isAqua = targetHab.type.isAquatic
                    val exoticSpecies = if (isAqua) {
                        SpeciesCatalog.fishSpecies.random()
                    } else {
                        null
                    }
                    val pet = if (isAqua && exoticSpecies != null) {
                        val v = SpeciesCatalog.fishVariants.filter { it.rarityMultiplier >= 1.4f }.ifEmpty { SpeciesCatalog.fishVariants }.random()
                        CreatureEntity(
                            habitatId = targetHab.id,
                            kind = CreatureKind.FISH,
                            speciesId = exoticSpecies.id,
                            morphOrVariantId = v.id,
                            carrierGeneId = v.id,
                            name = "Kozmik ${exoticSpecies.name}",
                            sex = if (Random.nextBoolean()) Sex.MALE else Sex.FEMALE,
                            bond = 60f,
                            careScore = 95f,
                            salePrice = 1150,
                            posX = 0.45f,
                            posY = 0.45f
                        )
                    } else {
                        val bird = SpeciesCatalog.birdSpecies.random()
                        val m = SpeciesCatalog.birdMorphs.filter { it.rarityMultiplier >= 1.5f }.ifEmpty { SpeciesCatalog.birdMorphs }.random()
                        CreatureEntity(
                            habitatId = targetHab.id,
                            kind = CreatureKind.BIRD,
                            speciesId = bird.id,
                            morphOrVariantId = m.id,
                            carrierGeneId = m.id,
                            name = "Kozmik ${bird.name}",
                            ringCode = "COS-${Random.nextInt(100, 999)}",
                            sex = if (Random.nextBoolean()) Sex.MALE else Sex.FEMALE,
                            personality = BirdPersonality.TALKATIVE,
                            bond = 65f,
                            careScore = 96f,
                            salePrice = 1280,
                            isFreeFlying = targetHab.type == HabitatType.AVIARY_GARDEN || targetHab.type == HabitatType.AVIARY_INDOOR,
                            posX = 0.45f,
                            posY = 0.45f
                        )
                    }
                    viewModelScope.launch(Dispatchers.IO) {
                        val id = repo.creatureDao.upsert(pet)
                        val combo = WorldExpansionEngine.comboKey(pet.kind, pet.speciesId, pet.morphOrVariantId)
                        mutateState { st ->
                            val nextXp = st.player.xp + 95
                            st.copy(
                                creatures = st.creatures + pet.copy(id = id),
                                discoveredCombos = st.discoveredCombos + combo,
                                player = st.player.copy(
                                    gold = (st.player.gold - fee).coerceAtLeast(0),
                                    xp = nextXp,
                                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                                    reputation = st.player.reputation + 5
                                ),
                                toastMessage = "KARABORSADAN MUTASYON! ${pet.name} -> ${targetHab.title} kafesine eklendi!"
                            )
                        }
                        dirtySave = true
                    }
                    return
                } else {
                    val payout = Random.nextInt(1750, 2650)
                    mutateState { st ->
                        val nextXp = st.player.xp + 110
                        st.copy(
                            player = st.player.copy(
                                gold = (st.player.gold - fee + payout).coerceAtLeast(0),
                                xp = nextXp,
                                level = (1 + nextXp / 180).coerceAtLeast(st.player.level)
                            ),
                            toastMessage = "Sandıktan nadir boyut kristali çıktı! +$payout Altın & +110 XP!"
                        )
                    }
                }
            }
            "bm_palace_key" -> {
                mutateState { st ->
                    val nextXp = st.player.xp + 220
                    st.copy(
                        activePolice = null,
                        player = st.player.copy(
                            gold = (st.player.gold - fee).coerceAtLeast(0),
                            wantedLevel = 0,
                            milletCount = st.player.milletCount + 5,
                            medicineCount = st.player.medicineCount + 3,
                            xp = nextXp,
                            level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                            reputation = st.player.reputation + 6
                        ),
                        toastMessage = "Zırhlı Kart aktive edildi! Aranma 0⭐, +5 Dal Darı, +3 İlaç, +220 XP!"
                    )
                }
            }
            "bm_wedding_vip" -> {
                val winGold = Random.nextInt(1200, 2401)
                mutateState { st ->
                    val nextXp = st.player.xp + 80
                    st.copy(
                        player = st.player.copy(
                            gold = (st.player.gold - fee + winGold).coerceAtLeast(0),
                            xp = nextXp,
                            level = (1 + nextXp / 180).coerceAtLeast(st.player.level)
                        ),
                        toastMessage = "İso VIP Davetiyesi satıldı! Karaborsadan +$winGold Altın ciro!"
                    )
                }
            }
            else -> {
                mutateState { st ->
                    val nextXp = st.player.xp + 70
                    st.copy(
                        activePolice = null,
                        player = st.player.copy(
                            gold = (st.player.gold - fee + 1150).coerceAtLeast(0),
                            taxDue = 0,
                            taxOverdueDays = 0,
                            policeFineDue = 0,
                            xp = nextXp,
                            level = (1 + nextXp / 180).coerceAtLeast(st.player.level)
                        ),
                        toastMessage = "Vergi & Polis cezaları sıfırlandı + 1150 Altın temettü eklendi!"
                    )
                }
            }
        }
        dirtySave = true
    }

    fun stormPalace(cityId: String, perfectStealth: Boolean) {
        val s = liveRenderState
        val palace = CosmicAndNationCatalog.palaceForCity(cityId)
        val alreadyGoverned = s.governedCountries.any { it.cityId == cityId }
        val starGain = if (PresidentialDecree.IMMUNITY_SHIELD in s.activeDecrees || perfectStealth) {
            1
        } else {
            (palace.securityTier / 2).coerceIn(1, 3)
        }
        val loot = if (alreadyGoverned) {
            (palace.raidGoldLoot * 0.45f).roundToInt()
        } else {
            (palace.raidGoldLoot * if (perfectStealth) 1.25f else 1.0f).roundToInt()
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(82f, 2.2f, -154f, 26, Color(0xFFFFD54F), kind = 4)
        mutateState { st ->
            val updatedGoverned = if (alreadyGoverned) {
                st.governedCountries.map {
                    if (it.cityId == cityId) it.copy(totalCollectedGold = it.totalCollectedGold + loot) else it
                }
            } else {
                st.governedCountries + GovernedCountryState(
                    cityId = cityId,
                    controlLevel = 1,
                    taxRatePct = 15,
                    totalCollectedGold = loot
                )
            }
            val nextXp = st.player.xp + 95 + palace.securityTier * 18
            st.copy(
                governedCountries = updatedGoverned,
                player = st.player.copy(
                    gold = st.player.gold + loot,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 8,
                    heistsCompleted = st.player.heistsCompleted + 1,
                    wantedLevel = if (PresidentialDecree.IMMUNITY_SHIELD in st.activeDecrees) {
                        st.player.wantedLevel
                    } else {
                        (st.player.wantedLevel + starGain).coerceIn(0, 5)
                    }
                ),
                toastMessage = if (alreadyGoverned) {
                    "${palace.palaceName} hazinesi denetlendi! +$loot Altın ekstra gelir!"
                } else {
                    "DARBE BAŞARILI! ${palace.palaceName} ele geçirildi (${palace.countryName})! +$loot Altın!"
                }
            )
        }
        dirtySave = true
    }

    fun fortifyGovernedCountry(cityId: String) {
        val s = liveRenderState
        val cur = s.governedCountries.firstOrNull { it.cityId == cityId } ?: return
        if (cur.controlLevel >= 3) {
            showToast("Bu ülke zaten Seviye 3 Mutlak Yönetim gücünde!")
            return
        }
        val cost = if (cur.controlLevel == 1) 900 else 1600
        if (s.player.gold < cost && !s.player.creativeMode) {
            showToast("Saray tahkimatı için $cost Altın gerekiyor!")
            return
        }
        val palace = CosmicAndNationCatalog.palaceForCity(cityId)
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                governedCountries = st.governedCountries.map {
                    if (it.cityId == cityId) it.copy(controlLevel = (it.controlLevel + 1).coerceAtMost(3)) else it
                },
                player = st.player.copy(
                    gold = if (st.player.creativeMode) st.player.gold else st.player.gold - cost
                ),
                toastMessage = "${palace.palaceName} Seviye ${cur.controlLevel + 1} yönetime yükseltildi!"
            )
        }
        dirtySave = true
    }

    fun setCountryTaxRate(cityId: String, taxRatePct: Int) {
        val s = liveRenderState
        if (s.governedCountries.none { it.cityId == cityId }) return
        val clamped = when {
            taxRatePct <= 10 -> 10
            taxRatePct <= 15 -> 15
            else -> 25
        }
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                governedCountries = st.governedCountries.map {
                    if (it.cityId == cityId) it.copy(taxRatePct = clamped) else it
                },
                toastMessage = "Ülke vergi oranı %$clamped olarak güncellendi!"
            )
        }
        dirtySave = true
    }

    fun collectTreasuryGold() {
        val s = liveRenderState
        val amt = s.player.treasuryGold
        if (amt <= 0) {
            showToast("Devlet hazinesinde henüz birikmiş vergi yok. Önce bir sarayı ele geçir!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                player = st.player.copy(
                    gold = st.player.gold + amt,
                    treasuryGold = 0
                ),
                toastMessage = "DEVLET HAZİNESİ ÇEKİLDİ! +$amt Altın kasana eklendi!"
            )
        }
        dirtySave = true
    }

    fun enactPresidentialDecree(decree: PresidentialDecree) {
        val s = liveRenderState
        val isImmunity = decree == PresidentialDecree.IMMUNITY_SHIELD
        if (decree in s.activeDecrees && !isImmunity) {
            showToast("${decree.title} zaten yürürlükte!")
            return
        }
        if (s.player.gold < decree.costGold && !s.player.creativeMode) {
            showToast("${decree.title} için ${decree.costGold} Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            val fee = if (st.player.creativeMode) 0 else decree.costGold
            val clearedPlayer = if (isImmunity) {
                st.player.copy(
                    gold = (st.player.gold - fee).coerceAtLeast(0),
                    wantedLevel = 0,
                    taxDue = 0,
                    taxOverdueDays = 0,
                    policeFineDue = 0
                )
            } else {
                st.player.copy(
                    gold = (st.player.gold - fee).coerceAtLeast(0)
                )
            }
            st.copy(
                activeDecrees = st.activeDecrees + decree,
                activePolice = if (isImmunity) null else st.activePolice,
                player = clearedPlayer,
                toastMessage = "KARARNAME İMZALANDI: ${decree.title}!"
            )
        }
        dirtySave = true
    }

    fun startWeddingRaid(raidId: String) {
        val s = liveRenderState
        val def = CosmicAndNationCatalog.weddingRaids.firstOrNull { it.id == raidId } ?: return
        if (s.player.level < def.minLevel && !s.player.creativeMode) {
            showToast("${def.title} için Seviye ${def.minLevel} gerekiyor!")
            return
        }
        soundEngine.playThiefAlarm()
        particles.spawnBurst3D(-61.5f, 1.8f, -226f, 22, def.accentColor, kind = 4)
        mutateState { st ->
            st.copy(
                activeWeddingRaid = ActiveWeddingRaidState(
                    raidId = def.id,
                    title = def.title,
                    hostName = def.hostName,
                    currentPhaseIndex = 0,
                    totalPhases = def.phases.size,
                    chestLootCollected = false,
                    alertTimeLeftSec = 48f,
                    accumulatedGold = 0
                ),
                toastMessage = "DÜĞÜN BASKINI BAŞLADI! ${def.title} — Takı sandığını kap!"
            )
        }
    }

    fun advanceWeddingRaidPhase() {
        val s = liveRenderState
        val active = s.activeWeddingRaid ?: return
        val def = CosmicAndNationCatalog.weddingRaids.firstOrNull { it.id == active.raidId } ?: return
        val nextIndex = active.currentPhaseIndex + 1
        soundEngine.playCoinChime()
        particles.spawnBurst3D(-61.5f, 2.0f, -226.8f, 20, def.accentColor, kind = 4)

        if (nextIndex >= def.phases.size) {
            val totalLoot = def.baseLootGold + active.accumulatedGold
            val starGain = if (PresidentialDecree.IMMUNITY_SHIELD in s.activeDecrees) 0 else def.wantedStarsAdd
            mutateState { st ->
                val nextXp = st.player.xp + 75 + def.securityGuards * 12
                st.copy(
                    activeWeddingRaid = null,
                    player = st.player.copy(
                        gold = st.player.gold + totalLoot,
                        xp = nextXp,
                        level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                        reputation = st.player.reputation + 5,
                        weddingsRaided = st.player.weddingsRaided + 1,
                        wantedLevel = (st.player.wantedLevel + starGain).coerceIn(0, 5)
                    ),
                    toastMessage = "DÜĞÜN BASKINI TAMAMLANDI! ${def.hostName} düğününden +$totalLoot Altın!"
                )
            }
            dirtySave = true
        } else {
            val stageBonus = (def.baseLootGold * 0.25f).roundToInt()
            mutateState { st ->
                st.copy(
                    activeWeddingRaid = active.copy(
                        currentPhaseIndex = nextIndex,
                        alertTimeLeftSec = (active.alertTimeLeftSec + 12f).coerceAtMost(60f),
                        accumulatedGold = active.accumulatedGold + stageBonus
                    ),
                    toastMessage = "AŞAMA ${nextIndex}/${def.phases.size} GEÇİLDİ! +$stageBonus Altın cep ganimeti!"
                )
            }
        }
    }

    fun collectWeddingChestInWorld() {
        val s = liveRenderState
        val active = s.activeWeddingRaid
        if (active == null) {
            openPanel(ActivePanel.WEDDING_RAID)
            return
        }
        if (active.chestLootCollected) {
            openPanel(ActivePanel.WEDDING_RAID)
            showToast("Takı sandığı zaten boşaltıldı! Baskını tamamla.")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(-61.5f, 1.4f, -226.8f, 24, Color(0xFFFFD54F), kind = 4)
        mutateState { st ->
            st.copy(
                activeWeddingRaid = active.copy(
                    chestLootCollected = true,
                    accumulatedGold = active.accumulatedGold + 750
                ),
                toastMessage = "TAKI SANDIĞI KAPILDI! +750 Altın çeyrek altın ganimete eklendi!"
            )
        }
    }

    // ==================== 200 ÇEŞİT YEM MERKEZİ ====================

    fun openFeedMarketPanel() {
        openPanel(ActivePanel.FEED_MARKET)
    }

    fun selectActiveFeed(feedId: String) {
        val feed = FeedCatalog.byId(feedId) ?: return
        val s = liveRenderState
        val count = s.feedStocks[feed.id] ?: 0
        if (!feed.isFreeBasic && !s.player.creativeMode && count <= 0) {
            showToast("${feed.name} stoğun 0 — önce satın al!")
            return
        }
        soundEngine.playUiPop()
        mutateState { st ->
            val nextBird = if (feed.targetKind == null || feed.targetKind == CreatureKind.BIRD) feed.id else st.activeBirdFeedId
            val nextFish = if (feed.targetKind == null || feed.targetKind == CreatureKind.FISH) feed.id else st.activeFishFeedId
            st.copy(
                activeBirdFeedId = nextBird,
                activeFishFeedId = nextFish,
                toastMessage = "Aktif yem seçildi: ${feed.name}"
            )
        }
        dirtySave = true
    }

    fun buyFeedPack(feedId: String) {
        val feed = FeedCatalog.byId(feedId) ?: return
        val s = liveRenderState
        val cost = if (feed.isFreeBasic || s.player.creativeMode) 0 else feed.priceGold
        if (s.player.gold < cost) {
            showToast("${feed.name} paketi için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            val updatedStocks = st.feedStocks.toMutableMap()
            updatedStocks[feed.id] = (updatedStocks[feed.id] ?: 0) + feed.packSize
            val nextMillet = if (feed.id == "bird_golden_millet") st.player.milletCount + feed.packSize else st.player.milletCount
            val nextBird = if (feed.targetKind == null || feed.targetKind == CreatureKind.BIRD) feed.id else st.activeBirdFeedId
            val nextFish = if (feed.targetKind == null || feed.targetKind == CreatureKind.FISH) feed.id else st.activeFishFeedId
            st.copy(
                player = st.player.copy(
                    gold = (st.player.gold - cost).coerceAtLeast(0),
                    milletCount = nextMillet,
                    xp = st.player.xp + 6
                ),
                feedStocks = updatedStocks,
                activeBirdFeedId = nextBird,
                activeFishFeedId = nextFish,
                discoveredFeedIds = st.discoveredFeedIds + feed.id,
                toastMessage = "+${feed.packSize} porsiyon ${feed.name} alındı ve seçildi!"
            )
        }
        dirtySave = true
    }

    fun buyFeedCategoryBox(category: FeedCategory) {
        val s = liveRenderState
        val pool = FeedCatalog.allFeeds.filter { it.category == category && !it.isFreeBasic }
        if (pool.isEmpty()) return
        val undiscovered = pool.filter { it.id !in s.discoveredFeedIds }
        val picks = (if (undiscovered.isNotEmpty()) undiscovered else pool).shuffled().take(8)
        val rawPrice = picks.sumOf { (it.priceGold * 0.45f).roundToInt() }.coerceAtLeast(120)
        val boxCost = if (s.player.creativeMode) 0 else (rawPrice * 0.80f).roundToInt()
        if (s.player.gold < boxCost) {
            showToast("${category.title} Keşif Sandığı için $boxCost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            val updatedStocks = st.feedStocks.toMutableMap()
            var addedMillet = 0
            picks.forEach { f ->
                updatedStocks[f.id] = (updatedStocks[f.id] ?: 0) + 4
                if (f.id == "bird_golden_millet") addedMillet += 4
            }
            st.copy(
                player = st.player.copy(
                    gold = (st.player.gold - boxCost).coerceAtLeast(0),
                    milletCount = st.player.milletCount + addedMillet,
                    xp = st.player.xp + 28
                ),
                feedStocks = updatedStocks,
                discoveredFeedIds = st.discoveredFeedIds + picks.map { it.id },
                toastMessage = "${category.shortLabel} Sandığı açıldı! ${picks.size} farklı yeme +4 porsiyon eklendi!"
            )
        }
        dirtySave = true
    }

    fun refillBasicFeedsFree() {
        soundEngine.playUiPop()
        mutateState { st ->
            val updated = st.feedStocks.toMutableMap()
            updated[FeedCatalog.DEFAULT_BIRD_FEED_ID] = maxOf(updated[FeedCatalog.DEFAULT_BIRD_FEED_ID] ?: 0, 25)
            updated[FeedCatalog.DEFAULT_FISH_FEED_ID] = maxOf(updated[FeedCatalog.DEFAULT_FISH_FEED_ID] ?: 0, 25)
            st.copy(
                feedStocks = updated,
                toastMessage = "Standart kuş ve balık yemleri ücretsiz tazelendi!"
            )
        }
        dirtySave = true
    }

    fun checkForAppUpdate(manual: Boolean = true) {
        val currentStatus = _updateState.value.status
        if (currentStatus == AppUpdateStatus.DOWNLOADING || currentStatus == AppUpdateStatus.CHECKING) {
            if (manual) {
                _updateState.value = _updateState.value.copy(visible = true, manualCheck = true)
            }
            return
        }
        viewModelScope.launch {
            _updateState.value = AppUpdateUiState(
                status = AppUpdateStatus.CHECKING,
                visible = manual,
                manualCheck = manual
            )
            when (val res = AppUpdater.checkForUpdate(getApplication(), forceManual = manual)) {
                is UpdateCheckResult.UpdateAvailable -> {
                    if (manual) AppUpdater.clearSkippedRelease(getApplication())
                    _updateState.value = AppUpdateUiState(
                        status = AppUpdateStatus.AVAILABLE,
                        visible = true,
                        release = res.release,
                        totalBytes = res.release.apkSizeBytes,
                        manualCheck = manual
                    )
                }
                is UpdateCheckResult.Skipped -> {
                    _updateState.value = AppUpdateUiState(status = AppUpdateStatus.IDLE, visible = false)
                }
                UpdateCheckResult.UpToDate -> {
                    _updateState.value = if (manual) {
                        AppUpdateUiState(
                            status = AppUpdateStatus.UP_TO_DATE,
                            visible = true,
                            manualCheck = true
                        )
                    } else {
                        AppUpdateUiState(status = AppUpdateStatus.IDLE, visible = false)
                    }
                }
                is UpdateCheckResult.Failed -> {
                    _updateState.value = if (manual) {
                        AppUpdateUiState(
                            status = AppUpdateStatus.ERROR,
                            visible = true,
                            errorMessage = res.message,
                            manualCheck = true
                        )
                    } else {
                        AppUpdateUiState(status = AppUpdateStatus.IDLE, visible = false)
                    }
                }
            }
        }
    }

    fun startAppUpdateDownload() {
        val cur = _updateState.value
        val release = cur.release ?: return
        if (cur.status == AppUpdateStatus.DOWNLOADING) return

        viewModelScope.launch {
            _updateState.value = cur.copy(
                status = AppUpdateStatus.DOWNLOADING,
                visible = true,
                progress = 0f,
                downloadedBytes = 0L,
                totalBytes = release.apkSizeBytes,
                errorMessage = null
            )
            val result = AppUpdater.downloadApk(
                context = getApplication(),
                release = release,
                onProgress = { pct, dlBytes, totalBytes ->
                    _updateState.value = _updateState.value.copy(
                        progress = pct,
                        downloadedBytes = dlBytes,
                        totalBytes = totalBytes
                    )
                }
            )
            result.onSuccess { apkFile ->
                val ctx = getApplication<Application>()
                val canInstall = AppUpdater.canInstallPackages(ctx)
                _updateState.value = _updateState.value.copy(
                    status = if (canInstall) AppUpdateStatus.READY_TO_INSTALL else AppUpdateStatus.NEEDS_INSTALL_PERMISSION,
                    visible = true,
                    progress = 1f,
                    downloadedApkPath = apkFile.absolutePath,
                    errorMessage = null
                )
            }.onFailure { err ->
                _updateState.value = _updateState.value.copy(
                    status = AppUpdateStatus.ERROR,
                    visible = true,
                    errorMessage = err.localizedMessage ?: "APK indirilirken bir hata oluştu."
                )
            }
        }
    }

    fun buildPendingInstallIntent(): Intent? {
        val path = _updateState.value.downloadedApkPath ?: return null
        val file = File(path)
        if (!file.exists()) return null
        val ctx = getApplication<Application>()
        if (!AppUpdater.canInstallPackages(ctx)) return null
        return AppUpdater.buildInstallApkIntent(ctx, file)
    }

    fun onResumeCheckPendingInstall(): Intent? {
        val cur = _updateState.value
        if (cur.status == AppUpdateStatus.NEEDS_INSTALL_PERMISSION && cur.downloadedApkPath != null) {
            val ctx = getApplication<Application>()
            if (AppUpdater.canInstallPackages(ctx)) {
                val file = File(cur.downloadedApkPath)
                if (file.exists()) {
                    _updateState.value = cur.copy(status = AppUpdateStatus.READY_TO_INSTALL, visible = true)
                    return AppUpdater.buildInstallApkIntent(ctx, file)
                }
            }
        }
        return null
    }

    fun dismissUpdatePrompt(skipRelease: Boolean = false) {
        val cur = _updateState.value
        if (skipRelease && cur.release != null) {
            AppUpdater.markReleaseSkipped(getApplication(), cur.release.releaseKey)
        }
        _updateState.value = cur.copy(visible = false)
    }

    // ==================== İMPARATORLUK, TERARYUM, MODİFİYE, VİLLA & MİNİ OYUNLAR ====================

    private val moonCrystalCooldowns = FloatArray(4)
    private val chestCooldowns = FloatArray(4)

    fun buyCompanion(companionId: String) {
        val comp = EmpireAndAdventureCatalog.companionById(companionId) ?: return
        val s = liveRenderState
        if (comp.id in s.ownedCompanions) {
            selectCompanion(comp.id)
            return
        }
        if (s.player.level < comp.unlockLevel && !s.player.creativeMode) {
            showToast("${comp.name} için Seviye ${comp.unlockLevel} gerekiyor!")
            return
        }
        val cost = if (s.player.creativeMode) 0 else comp.priceGold
        if (s.player.gold < cost) {
            showToast("${comp.name} için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(s.playerX, s.playerY, s.playerZ - 1.2f, 18, comp.glowColor, kind = 4)
        mutateState { st ->
            val nextXp = st.player.xp + 40
            st.copy(
                ownedCompanions = st.ownedCompanions + comp.id,
                activeCompanionId = comp.id,
                activeCompanion = comp,
                player = st.player.copy(
                    gold = st.player.gold - cost,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level)
                ),
                toastMessage = "3D YOLDAŞ AÇILDI: ${comp.name}! Omzunun yanında uçuyor ve eser topluyor!"
            )
        }
        dirtySave = true
    }

    fun selectCompanion(companionId: String) {
        val s = liveRenderState
        if (companionId.isBlank()) {
            mutateState { it.copy(activeCompanionId = "", activeCompanion = null, toastMessage = "Yoldaş dinlenmeye çekildi.") }
            dirtySave = true
            return
        }
        if (companionId !in s.ownedCompanions && !s.player.creativeMode) {
            showToast("Önce bu yoldaşı açmalısın!")
            return
        }
        val comp = EmpireAndAdventureCatalog.companionById(companionId) ?: return
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                activeCompanionId = comp.id,
                activeCompanion = comp,
                toastMessage = "Aktif 3D Yoldaş: ${comp.name} (+%${comp.luckBonusPct} şans)"
            )
        }
        dirtySave = true
    }

    fun buyReptile(speciesId: String, morphId: String) {
        val sp = EmpireAndAdventureCatalog.reptileById(speciesId)
        val morph = EmpireAndAdventureCatalog.reptileMorphById(morphId)
        val comboId = "${sp.id}:$morphId"
        val s = liveRenderState
        if (comboId in s.ownedReptiles) {
            showToast("${morph.name} ${sp.name} teraryum koleksiyonunda zaten var!")
            return
        }
        if (s.player.level < sp.unlockLevel && !s.player.creativeMode) {
            showToast("${sp.name} için Seviye ${sp.unlockLevel} gerekiyor!")
            return
        }
        val price = if (s.player.creativeMode) 0 else (sp.basePrice * morph.rarityMultiplier).roundToInt()
        if (s.player.gold < price) {
            showToast("${sp.name} (${morph.name}) için $price Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            val nextXp = st.player.xp + 28
            st.copy(
                ownedReptiles = st.ownedReptiles + comboId,
                player = st.player.copy(
                    gold = st.player.gold - price,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 1
                ),
                toastMessage = "Teraryum Koleksiyonuna Eklendi: ${morph.name} ${sp.name} (${st.ownedReptiles.size + 1}/576)!"
            )
        }
        dirtySave = true
    }

    fun buyTuningPart(partId: String) {
        val part = EmpireAndAdventureCatalog.tuningPartById(partId) ?: return
        val s = liveRenderState
        if (part.id in s.ownedTuningParts) {
            showToast("${part.title} zaten takılı!")
            return
        }
        val cost = if (s.player.creativeMode) 0 else part.costGold
        if (s.player.gold < cost) {
            showToast("${part.title} için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            val nextXp = st.player.xp + 30
            st.copy(
                ownedTuningParts = st.ownedTuningParts + part.id,
                player = st.player.copy(
                    gold = st.player.gold - cost,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level)
                ),
                toastMessage = "GARAJ MODİFİYESİ TAKILDI: ${part.title}!"
            )
        }
        dirtySave = true
    }

    fun selectNeonColor(neonId: String) {
        val neon = EmpireAndAdventureCatalog.neonById(neonId)
        val s = liveRenderState
        val cost = if (s.player.creativeMode || neon.id == s.activeNeonColorId) 0 else neon.costGold
        if (s.player.gold < cost) {
            showToast("${neon.title} alt neon ışığı için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                activeNeonColorId = neon.id,
                player = st.player.copy(gold = st.player.gold - cost),
                toastMessage = if (neon.id == "none") "Alt neon ışığı kapatıldı." else "3D Araç Alt Neon Rengi: ${neon.title}!"
            )
        }
        dirtySave = true
    }

    fun setCustomPlate(plate: String) {
        val cleaned = plate.trim().uppercase().take(10).ifBlank { "TR-01" }
        soundEngine.playUiPop()
        mutateState { it.copy(customPlateText = cleaned, toastMessage = "Özel Araç Plakası Güncellendi: [$cleaned]") }
        dirtySave = true
    }

    fun buyGadget(gadget: TacticalGadgetType) {
        val s = liveRenderState
        if (gadget.name in s.ownedGadgets) {
            showToast("${gadget.title} zaten envanterinde!")
            return
        }
        val cost = if (s.player.creativeMode) 0 else gadget.priceGold
        if (s.player.gold < cost) {
            showToast("${gadget.title} için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                ownedGadgets = st.ownedGadgets + gadget.name,
                jetpackEnabled = st.jetpackEnabled || gadget == TacticalGadgetType.JETPACK,
                player = st.player.copy(gold = st.player.gold - cost, xp = st.player.xp + 35),
                toastMessage = "TAKTİK EKİPMAN AÇILDI: ${gadget.title}!"
            )
        }
        dirtySave = true
    }

    fun toggleJetpack() {
        val s = liveRenderState
        if (!s.jetpackEnabled && TacticalGadgetType.JETPACK.name !in s.ownedGadgets && !s.player.creativeMode) {
            openPanel(ActivePanel.GARAGE_TUNING)
            showToast("Önce Modifiye & Ekipman atölyesinden Kozmik Jetpack'i açmalısın!")
            return
        }
        if (s.player.activeVehicle != VehicleType.NONE) {
            showToast("Jetpack'i açmak için önce araçtan in!")
            return
        }
        soundEngine.playUiPop()
        mutateState { st ->
            val nextActive = !st.jetpackActive
            val (safeX, safeZ) = if (!nextActive &&
                !isWalkableWithMargin(st.playerX, st.playerZ, 0f, st.habitats, margin = 0.28f, cityId = st.player.currentCityId) &&
                !isWaterNavigable(st.playerX, st.playerZ)
            ) {
                findNearestSafeOutdoorSpot(st.playerX, st.playerZ, st.habitats, st.player.currentCityId)
            } else {
                st.playerX to st.playerZ
            }
            st.copy(
                jetpackEnabled = true,
                jetpackActive = nextActive,
                playerX = safeX,
                playerZ = safeZ,
                toastMessage = if (nextActive) "KOZMİK JETPACK AKTİF! Gökyüzünde süzülüyorsun!" else "Jetpack güvenli iniş moduna geçti."
            )
        }
    }

    fun useNetLauncher() {
        val s = liveRenderState
        if (TacticalGadgetType.NET_LAUNCHER.name !in s.ownedGadgets && !s.player.creativeMode) {
            showToast("Önce Elektrikli Ağ Fırlatıcı satın al!")
            return
        }
        val cd = s.gadgetCooldowns[TacticalGadgetType.NET_LAUNCHER.name] ?: 0f
        if (cd > 0f) {
            showToast("Ağ Fırlatıcı şarj oluyor (${cd.roundToInt()}sn)!")
            return
        }
        val thief = s.activeThief
        if (thief == null) {
            showToast("Görüş alanında yakalanacak aktif hırsız yok!")
            return
        }
        val dist = hypot(thief.worldX - s.playerX, thief.worldZ - s.playerZ)
        if (dist > 18f) {
            showToast("Hırsız çok uzakta (${dist.roundToInt()}m • menzil 18m)!")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(thief.worldX, 1.3f, thief.worldZ, 18, Color(0xFFFFB300), kind = 4)
        thiefCooldownSec = 105f
        val reward = thief.stolenGold + 190
        mutateState { st ->
            val rescued = st.stolenCreatureStash
            val restoredCreatures = if (rescued != null && st.creatures.none { it.id == rescued.id }) {
                st.creatures + rescued.copy(posX = 0.5f, posY = 0.5f)
            } else st.creatures
            st.copy(
                activeThief = null,
                stolenCreatureStash = null,
                creatures = restoredCreatures,
                gadgetCooldowns = st.gadgetCooldowns + (TacticalGadgetType.NET_LAUNCHER.name to TacticalGadgetType.NET_LAUNCHER.cooldownSec),
                player = st.player.copy(
                    gold = st.player.gold + reward,
                    reputation = st.player.reputation + 6,
                    xp = st.player.xp + 55,
                    thievesCaught = st.player.thievesCaught + 1
                ),
                toastMessage = "ELEKTRİKLİ AĞ İSABETİ! ${thief.name} ${dist.roundToInt()}m uzaktan yakalandı (+$reward Altın)!"
            )
        }
        dirtySave = true
    }

    fun useSmokeBomb() {
        val s = liveRenderState
        if (TacticalGadgetType.SMOKE_BOMB.name !in s.ownedGadgets && !s.player.creativeMode) {
            showToast("Önce Taktik Sis Bombası satın al!")
            return
        }
        val cd = s.gadgetCooldowns[TacticalGadgetType.SMOKE_BOMB.name] ?: 0f
        if (cd > 0f) {
            showToast("Sis bombası hazırlanıyor (${cd.roundToInt()}sn)!")
            return
        }
        soundEngine.playUiPop()
        particles.spawnBurst3D(s.playerX, s.playerY, s.playerZ, 26, Color(0xFFCE93D8), kind = 0)
        mutateState { st ->
            val nextWanted = (st.player.wantedLevel - 1).coerceAtLeast(0)
            val pausedRaid = st.activeWeddingRaid?.copy(alertTimeLeftSec = (st.activeWeddingRaid.alertTimeLeftSec + 14f).coerceAtMost(60f))
            st.copy(
                activePolice = null,
                activeWeddingRaid = pausedRaid,
                gadgetCooldowns = st.gadgetCooldowns + (TacticalGadgetType.SMOKE_BOMB.name to TacticalGadgetType.SMOKE_BOMB.cooldownSec),
                player = st.player.copy(wantedLevel = nextWanted),
                toastMessage = "SİS BOMBASI ATILDI! Korumalar şaşırdı, aranma seviyesi: $nextWanted⭐"
            )
        }
        dirtySave = true
    }

    fun useTreasureSonar() {
        val s = liveRenderState
        if (TacticalGadgetType.TREASURE_SONAR.name !in s.ownedGadgets && !s.player.creativeMode) {
            showToast("Önce Hazine Sonarı satın al!")
            return
        }
        val cd = s.gadgetCooldowns[TacticalGadgetType.TREASURE_SONAR.name] ?: 0f
        if (cd > 0f) {
            showToast("Sonar taraması soğuyor (${cd.roundToInt()}sn)!")
            return
        }
        soundEngine.playUiPop()
        val curCity = s.player.currentCityId
        val nearestRelic = MegaContentCatalog.worldRelics
            .filter { it.cityId == curCity && it.id !in s.collectedRelics }
            .minByOrNull { hypot(it.worldX - s.playerX, it.worldZ - s.playerZ) }
        val (wx, wz, label) = if (nearestRelic != null) {
            Triple(nearestRelic.worldX, nearestRelic.worldZ, "Sonar: ${nearestRelic.title}")
        } else {
            Triple(85f, 195f, "Sonar: Korsan Hazine Adası")
        }
        val distM = hypot(wx - s.playerX, wz - s.playerZ).roundToInt()
        mutateState {
            it.copy(
                mapWaypointX = wx,
                mapWaypointZ = wz,
                mapWaypointLabel = label,
                gadgetCooldowns = it.gadgetCooldowns + (TacticalGadgetType.TREASURE_SONAR.name to TacticalGadgetType.TREASURE_SONAR.cooldownSec),
                toastMessage = "SONAR TESPİTİ: $label ($distM m) haritaya işaretlendi!"
            )
        }
    }

    fun buyLuxuryVilla() {
        val s = liveRenderState
        if (s.villaOwned) {
            showToast("Boğaziçi Lüks Malikanesi zaten senin!")
            return
        }
        val cost = if (s.player.creativeMode) 0 else 2800
        if (s.player.gold < cost) {
            showToast("Boğaziçi Lüks Villa tapusu için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(-72f, 2.5f, 24f, 24, Color(0xFF26D07C), kind = 4)
        mutateState { st ->
            val nextXp = st.player.xp + 120
            st.copy(
                villaOwned = true,
                player = st.player.copy(
                    gold = st.player.gold - cost,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 10
                ),
                toastMessage = "TEBRİKLER! Boğaziçi Lüks Malikanesi artık senin! (-72, 28)"
            )
        }
        dirtySave = true
    }

    fun buyVillaUpgrade(upgradeId: String) {
        val upg = EmpireAndAdventureCatalog.villaUpgrades.firstOrNull { it.id == upgradeId } ?: return
        val s = liveRenderState
        if (!s.villaOwned) {
            showToast("Önce Boğaziçi Lüks Malikanesi tapusunu almalısın!")
            return
        }
        if (upg.id in s.ownedVillaUpgrades) {
            showToast("${upg.title} villanda zaten kurulu!")
            return
        }
        val cost = if (s.player.creativeMode) 0 else upg.costGold
        if (s.player.gold < cost) {
            showToast("${upg.title} için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(-72f, 3.0f, 28f, 20, upg.accentColor, kind = 4)
        mutateState { st ->
            val nextXp = st.player.xp + 65
            st.copy(
                ownedVillaUpgrades = st.ownedVillaUpgrades + upg.id,
                player = st.player.copy(
                    gold = st.player.gold - cost,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + upg.prestigeBonus
                ),
                toastMessage = "VİLLA YÜKSELTMESİ KURULDU: ${upg.title} (+${upg.passiveGoldPerMin} Altın/dk)!"
            )
        }
        dirtySave = true
    }

    fun upgradeAquaZooTickets() {
        val s = liveRenderState
        val curLvl = s.zooTicketsLevel
        if (curLvl >= 10) {
            showToast("Aqua Zoo gişesi maksimum Seviye 10!")
            return
        }
        val cost = if (s.player.creativeMode) 0 else curLvl * 620
        if (s.player.gold < cost) {
            showToast("Aqua Zoo Seviye ${curLvl + 1} için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                zooTicketsLevel = curLvl + 1,
                player = st.player.copy(
                    gold = st.player.gold - cost,
                    xp = st.player.xp + 55,
                    reputation = st.player.reputation + 5
                ),
                toastMessage = "AQUA ZOO BÜYÜDÜ: Seviye ${curLvl + 1}! Bilet geliri arttı!"
            )
        }
        dirtySave = true
    }

    fun claimZooTicketBank() {
        val s = liveRenderState
        val bank = s.zooTicketBankGold
        if (bank <= 0) {
            showToast("Gişe kasası henüz boş — turistler gezdikçe dolacak!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            st.copy(
                zooTicketBankGold = 0,
                player = st.player.copy(gold = st.player.gold + bank, xp = st.player.xp + 15),
                toastMessage = "Aqua Zoo bilet gişesinden +$bank Altın tahsil edildi!"
            )
        }
        dirtySave = true
    }

    fun harvestMoonCrystal(crystalIndex: Int) {
        val idx = crystalIndex.coerceIn(0, 3)
        if (moonCrystalCooldowns[idx] > 0f) {
            showToast("Ay Kristali yeniden oluşuyor (${moonCrystalCooldowns[idx].roundToInt()}sn)!")
            return
        }
        val s = liveRenderState
        val cx = if (idx % 2 == 0) 178f + idx * 7f else 208f + idx * 2.5f
        val cz = 68f + idx * 9f
        moonCrystalCooldowns[idx] = 16f
        val crystalGain = if (s.activeCompanionId == "comp_lunar_falcon") 2 else 1
        val goldGain = 145 + idx * 25 + (if (s.activeCompanionId == "comp_lunar_falcon") 70 else 0)
        soundEngine.playCoinChime()
        particles.spawnBurst3D(cx, 1.4f, cz, 22, Color(0xFF00E5FF), kind = 4)
        mutateState { st ->
            val nextXp = st.player.xp + 30
            st.copy(
                moonCrystals = st.moonCrystals + crystalGain,
                player = st.player.copy(
                    gold = st.player.gold + goldGain,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level)
                ),
                toastMessage = "AY KRİSTALİ TOPLANDI! +$crystalGain Kristal ve +$goldGain Altın!"
            )
        }
        dirtySave = true
    }

    fun digTreasureChest(chestIndex: Int) {
        val idx = chestIndex.coerceIn(0, 3)
        if (chestCooldowns[idx] > 0f) {
            showToast("Bu noktadaki hazine sandığı yeni doluyor (${chestCooldowns[idx].roundToInt()}sn)!")
            return
        }
        val s = liveRenderState
        chestCooldowns[idx] = 22f
        val pirateMul = when {
            s.activeCompanionId == "comp_pirate_macaw" || s.player.activeVehicle == VehicleType.PIRATE_GALLEON -> 1.35f
            else -> 1.0f
        }
        val goldGain = ((380 + idx * 95) * pirateMul).roundToInt()
        soundEngine.playCoinChime()
        particles.spawnBurst3D(CHEST_COORDS_X[idx], 1.2f, CHEST_COORDS_Z[idx], 26, Color(0xFFFFD54F), kind = 4)
        mutateState { st ->
            val nextXp = st.player.xp + 42
            st.copy(
                treasureChestsOpened = st.treasureChestsOpened + 1,
                player = st.player.copy(
                    gold = st.player.gold + goldGain,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 2
                ),
                toastMessage = "KORSAN HAZİNE SANDIĞI AÇILDI! +$goldGain Altın ganimet!"
            )
        }
        dirtySave = true
    }

    fun updateEmpireIdentity(name: String, flagId: String, currencyName: String) {
        val cleanName = name.trim().take(28).ifBlank { "Altın Kanat İmparatorluğu" }
        val cleanCurr = currencyName.trim().take(12).ifBlank { "Altın" }
        val validFlag = EmpireAndAdventureCatalog.flagById(flagId).id
        soundEngine.playUiPop()
        mutateState {
            it.copy(
                empireName = cleanName,
                empireFlagId = validFlag,
                empireCurrencyName = cleanCurr,
                toastMessage = "İmparatorluk Kimliği Güncellendi: $cleanName ($cleanCurr)!"
            )
        }
        dirtySave = true
    }

    fun placeEmpireBillboard(slotId: String) {
        val slot = EmpireAndAdventureCatalog.billboardSlots.firstOrNull { it.slotId == slotId } ?: return
        val s = liveRenderState
        if (slot.slotId in s.ownedBillboards) {
            setMapWaypoint(slot.worldX, slot.worldZ, slot.label)
            return
        }
        val cost = if (s.player.creativeMode) 0 else 420
        if (s.player.gold < cost) {
            showToast("${slot.label} kurulumu için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        particles.spawnBurst3D(slot.worldX, 4.8f, slot.worldZ, 18, Color(0xFFFFD54F), kind = 4)
        mutateState { st ->
            st.copy(
                ownedBillboards = st.ownedBillboards + slot.slotId,
                player = st.player.copy(
                    gold = st.player.gold - cost,
                    reputation = st.player.reputation + 3,
                    xp = st.player.xp + 30
                ),
                toastMessage = "3D İMPARATORLUK TABELASI DİKİLDİ: ${slot.label}!"
            )
        }
        dirtySave = true
    }

    fun serveVipCelebrity(vipId: String) {
        val vip = EmpireAndAdventureCatalog.vipCelebrities.firstOrNull { it.id == vipId } ?: return
        val s = liveRenderState
        val match = s.creatures.firstOrNull { it.kind == vip.requestedKind && it.speciesId == vip.requestedSpeciesId }
        if (match == null) {
            val spName = if (vip.requestedKind == CreatureKind.BIRD) {
                SpeciesCatalog.birdById(vip.requestedSpeciesId).name
            } else {
                SpeciesCatalog.fishById(vip.requestedSpeciesId).name
            }
            showToast("${vip.name} için dükkanında 1 adet '$spName' bulunmalı!")
            return
        }
        val baseVal = if (match.kind == CreatureKind.BIRD) {
            SpeciesCatalog.birdById(match.speciesId).basePrice * SpeciesCatalog.morphById(match.morphOrVariantId).rarityMultiplier
        } else {
            SpeciesCatalog.fishById(match.speciesId).basePrice * SpeciesCatalog.variantById(match.morphOrVariantId).rarityMultiplier
        }
        val vipPay = (baseVal * vip.tipMultiplier * (0.85f + s.shopRating * 0.08f)).roundToInt().coerceAtLeast(180)
        soundEngine.playCoinChime()
        viewModelScope.launch(Dispatchers.IO) {
            repo.creatureDao.deleteById(match.id)
        }
        mutateState { st ->
            val nextXp = st.player.xp + 65
            st.copy(
                creatures = st.creatures.filterNot { it.id == match.id },
                player = st.player.copy(
                    gold = st.player.gold + vipPay,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + vip.bonusRep
                ),
                toastMessage = "VIP TESLİMAT (${vip.name}): '${match.name}' satıldı! +$vipPay Altın & +${vip.bonusRep} İtibar!"
            )
        }
        dirtySave = true
    }

    fun claimStoryMissionReward() {
        val s = liveRenderState
        val missions = EmpireAndAdventureCatalog.storyMissions
        if (s.storyMissionIndex >= missions.size) {
            showToast("Tüm hikaye bölümlerini tamamladın!")
            return
        }
        val mission = missions[s.storyMissionIndex]
        val prog = computeStoryProgressFor(
            missionIndex = s.storyMissionIndex,
            creatures = s.creatures,
            discoveredFeedCount = (s.discoveredFeedIds.size - 2).coerceAtLeast(0),
            cityDeliveries = s.player.cityDeliveriesDone,
            thievesCaught = s.player.thievesCaught,
            activeCompanionId = s.activeCompanionId,
            treasureChestsOpened = s.treasureChestsOpened,
            zooTicketsLevel = s.zooTicketsLevel,
            villaOwned = s.villaOwned,
            villaUpgradesCount = s.ownedVillaUpgrades.size,
            weddingsRaided = s.player.weddingsRaided,
            moonCrystals = s.moonCrystals,
            governedCount = s.governedCountries.size,
            relicsCount = s.collectedRelics.size
        )
        if (prog < mission.targetGoal && !s.player.creativeMode) {
            showToast("Görev henüz bitmedi ($prog / ${mission.targetGoal}): ${mission.objectiveHint}")
            return
        }
        soundEngine.playCoinChime()
        mutateState { st ->
            val nextIdx = (st.storyMissionIndex + 1).coerceAtMost(missions.lastIndex)
            val nextXp = st.player.xp + mission.rewardXp
            st.copy(
                storyMissionIndex = nextIdx,
                storyProgress = 0,
                moonCrystals = st.moonCrystals + mission.rewardMoonCrystals,
                player = st.player.copy(
                    gold = st.player.gold + mission.rewardGold,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + 5
                ),
                toastMessage = "HİKAYE GÖREVİ TAMAM: ${mission.title}! +${mission.rewardGold} Altın & +${mission.rewardMoonCrystals} Ay Kristali!"
            )
        }
        dirtySave = true
    }

    fun submitAquascapeContest(themeId: String, chosenPlantId: String, chosenSubstrate: String) {
        val theme = EmpireAndAdventureCatalog.aquascapeThemes.firstOrNull { it.id == themeId } ?: return
        var score = 55
        if (chosenPlantId == theme.idealPlantId) score += 25
        if (chosenSubstrate == theme.idealSubstrate) score += 20
        val reward = ((theme.rewardGold * score) / 100f).roundToInt()
        soundEngine.playCoinChime()
        mutateState { st ->
            val nextXp = st.player.xp + score / 2
            st.copy(
                lastAquascapeScore = score,
                player = st.player.copy(
                    gold = st.player.gold + reward,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + if (score >= 90) 3 else 1
                ),
                toastMessage = "AKVARYUM PEYZAJ JÜRİSİ: $score/100 Puan! +$reward Altın ödül!"
            )
        }
        dirtySave = true
    }

    fun completeParrotRhythmDuel(trackId: String, accuracyPct: Int) {
        val track = EmpireAndAdventureCatalog.parrotRhythmTracks.firstOrNull { it.id == trackId } ?: return
        val acc = accuracyPct.coerceIn(0, 100)
        val reward = ((track.entryRewardGold * (40 + acc)) / 100f).roundToInt()
        soundEngine.playCoinChime()
        mutateState { st ->
            val nextXp = st.player.xp + 25 + acc / 4
            st.copy(
                lastRhythmScore = acc,
                player = st.player.copy(
                    gold = st.player.gold + reward,
                    xp = nextXp,
                    level = (1 + nextXp / 180).coerceAtLeast(st.player.level),
                    reputation = st.player.reputation + if (acc >= 85) 2 else 1
                ),
                toastMessage = "PAPAĞAN RİTİM DÜELLOSU (%$acc Uyum): +$reward Altın kazandın!"
            )
        }
        dirtySave = true
    }

    fun startCoopSharedChallenge(isRace: Boolean) {
        if (isRace) {
            val firstGround = WorldActivitiesCatalog.raceCourses.firstOrNull { !it.requiresAircraft }
            if (firstGround != null) {
                startRace(firstGround.id)
            } else {
                openPanel(ActivePanel.NONE)
            }
        } else {
            jumpToZone(WorldZone.WEDDING_GARDEN)
            startWeddingRaid(CosmicAndNationCatalog.weddingRaids.first().id)
        }
    }

    // =========================================================================
    // 108,000+ COMBAT ARSENAL, BOSS ARENA, FORGE, BOUNTIES & CYBER PET ARMOR
    // =========================================================================

    fun openCombatArenaPanel() {
        openPanel(ActivePanel.COMBAT_ARENA)
    }

    fun startBossBattle(bossId: String) {
        val boss = CombatArsenalCatalog.bossById(bossId)
        val loadout = liveRenderState.combatLoadout
        val armorItem = CombatArsenalCatalog.resolveById(loadout.equippedArmorId)
        val moduleItem = CombatArsenalCatalog.resolveById(loadout.equippedModuleId)
        val petArmor = CombatArsenalCatalog.petArmorById(loadout.equippedPetArmorId)
        val armorForge = 1f + (loadout.forgeLevels[loadout.equippedArmorId] ?: 0) * 0.14f
        val maxHp = (340 +
            ((armorItem?.defensePower ?: 40) * armorForge * 3.8f).roundToInt() +
            (moduleItem?.defensePower ?: 20) * 3 +
            liveRenderState.player.level * 24 +
            (petArmor?.bonusDefense ?: 0) * 3).coerceAtLeast(360)
        val startShield = (80 +
            ((armorItem?.defensePower ?: 40) * armorForge * 1.9f).roundToInt() +
            (if (petArmor?.id == "pet_aegis") 65 else (petArmor?.bonusDefense ?: 0))).coerceAtLeast(80)

        soundEngine.playUiPop()
        mutateState { st ->
            st.copy(
                activeBossBattle = ActiveBossBattleState(
                    boss = boss,
                    bossHp = boss.maxHp,
                    bossShield = boss.shieldHp,
                    playerHp = maxHp,
                    playerMaxHp = maxHp,
                    playerShield = startShield,
                    stamina = 100,
                    adrenaline = 20,
                    comboCount = 0,
                    turnNumber = 1,
                    lastReactionName = null,
                    lastLog = "${boss.name} (${boss.element.title}) arenaya çıktı! İpucu: ${boss.specialMechanic}"
                ),
                toastMessage = "ARENA SAVAŞI BAŞLADI: ${boss.name}!"
            )
        }
    }

    fun dismissBossBattle() {
        soundEngine.playUiPop()
        mutateState { it.copy(activeBossBattle = null) }
    }

    fun performCombatMove(move: CombatMoveKind) {
        val st = liveRenderState
        val battle = st.activeBossBattle ?: return
        if (battle.isVictory || battle.isDefeat) return

        val loadout = st.combatLoadout
        val weapon = CombatArsenalCatalog.resolveById(loadout.equippedWeaponId)
        val armor = CombatArsenalCatalog.resolveById(loadout.equippedArmorId)
        val vehicle = CombatArsenalCatalog.resolveById(loadout.equippedVehicleId)
        val mechanic = CombatArsenalCatalog.resolveById(loadout.equippedMechanicId)
        val drone = CombatArsenalCatalog.resolveById(loadout.equippedDroneId)
        val module = CombatArsenalCatalog.resolveById(loadout.equippedModuleId)
        val petArmor = CombatArsenalCatalog.petArmorById(loadout.equippedPetArmorId)

        if (move == CombatMoveKind.ADRENALINE_ULTIMATE && battle.adrenaline < 100) {
            showToast("İmparatorluk Ultisi için %100 Adrenalin gerekir!")
            return
        }
        val staminaDiscount = if (mechanic?.archetypeName?.contains("Gölge") == true) 5 else 0
        val realStaminaCost = (move.staminaCost - staminaDiscount).coerceAtLeast(0)
        if (battle.stamina < realStaminaCost) {
            showToast("Yetersiz Stamina ($realStaminaCost gerekir)! Hızlı Saldırı veya Savuşturma yap.")
            return
        }

        val weaponMul = 1f + (loadout.forgeLevels[loadout.equippedWeaponId] ?: 0) * 0.14f
        val vehicleMul = 1f + (loadout.forgeLevels[loadout.equippedVehicleId] ?: 0) * 0.14f
        val mechMul = 1f + (loadout.forgeLevels[loadout.equippedMechanicId] ?: 0) * 0.14f
        val droneMul = 1f + (loadout.forgeLevels[loadout.equippedDroneId] ?: 0) * 0.14f
        val armorMul = 1f + (loadout.forgeLevels[loadout.equippedArmorId] ?: 0) * 0.14f

        val baseAtk = ((weapon?.attackPower ?: 42) * weaponMul +
            (mechanic?.attackPower ?: 20) * mechMul * 0.55f +
            (module?.attackPower ?: 15) * 0.65f +
            (petArmor?.bonusAttack ?: 0) +
            (st.activeCompanion?.luckBonusPct ?: 0) * 1.4f).roundToInt()

        val critChance = ((weapon?.critChancePct ?: 10) +
            (mechanic?.critChancePct ?: 8) / 2 +
            (module?.critChancePct ?: 5) / 2 +
            (petArmor?.bonusCritPct ?: 0)).coerceIn(8, 85)
        val isCrit = Random.nextInt(100) < critChance
        val critMul = if (isCrit) 1.55f else 1.0f
        val comboMul = 1f + (battle.comboCount.coerceAtMost(10) * 0.08f)

        var rawDamage = 0
        var shieldBonusMul = 1.0f
        var parryReduceMul = 1.0f
        var healAmount = 0
        var shieldGain = 0
        var adrenalineGain = 16
        var staminaGain = 14
        var reactionName: String? = null
        val logParts = mutableListOf<String>()

        when (move) {
            CombatMoveKind.QUICK_STRIKE -> {
                rawDamage = (baseAtk * 1.10f * critMul * comboMul).roundToInt()
                adrenalineGain = 22
                staminaGain = 26
                logParts += "Hızlı Saldırı"
            }
            CombatMoveKind.HEAVY_CLEAVE -> {
                rawDamage = (baseAtk * 1.85f * critMul * comboMul).roundToInt()
                shieldBonusMul = 1.80f
                adrenalineGain = 20
                logParts += "Ağır Parçalayıcı"
            }
            CombatMoveKind.PARRY_GUARD -> {
                rawDamage = (baseAtk * 0.95f * critMul).roundToInt()
                parryReduceMul = 0.20f
                shieldGain = ((armor?.defensePower ?: 35) * armorMul * 1.15f).roundToInt().coerceAtLeast(32)
                staminaGain = 28
                adrenalineGain = 26
                logParts += "Kusursuz Savuşturma (+$shieldGain Kalkan)"
            }
            CombatMoveKind.ELEMENTAL_BURST -> {
                val wElem = weapon?.element ?: CombatElement.FIRE
                val mElem = mechanic?.element ?: CombatElement.PLASMA
                val rx = CombatArsenalCatalog.resolveElementalReaction(wElem, mElem)
                val rxMul = rx?.bonusDamageMul ?: 1.38f
                reactionName = rx?.title ?: "${wElem.title} Patlaması"
                rawDamage = (baseAtk * 1.65f * rxMul * critMul * comboMul).roundToInt()
                if (rx != null && rx.bonusHealPct > 0) {
                    healAmount += (battle.playerMaxHp * rx.bonusHealPct / 100f).roundToInt()
                }
                adrenalineGain = 24
                logParts += "Element Reaksiyonu: $reactionName"
            }
            CombatMoveKind.DRONE_SWARM -> {
                val droneAtk = ((drone?.attackPower ?: 34) * droneMul * 2.15f + (petArmor?.bonusAttack ?: 0) * 1.5f).roundToInt()
                rawDamage = ((baseAtk * 0.72f + droneAtk) * critMul).roundToInt()
                healAmount += ((drone?.defensePower ?: 20) * droneMul * 1.25f).roundToInt().coerceAtLeast(28) +
                    (if (petArmor?.id == "pet_medic") 18 else 0)
                shieldGain += 24
                adrenalineGain = 22
                logParts += "Dron & Pet Desteği (+$healAmount HP)"
            }
            CombatMoveKind.VEHICLE_STRIKE -> {
                val vehAtk = ((vehicle?.attackPower ?: 70) * vehicleMul * 2.45f).roundToInt()
                rawDamage = ((baseAtk * 0.85f + vehAtk) * critMul).roundToInt()
                shieldBonusMul = 1.65f
                shieldGain += ((vehicle?.defensePower ?: 40) * vehicleMul * 0.45f).roundToInt()
                adrenalineGain = 28
                logParts += "${vehicle?.archetypeName ?: "Savaş Aracı"} Salvosu"
            }
            CombatMoveKind.ADRENALINE_ULTIMATE -> {
                val vehPart = ((vehicle?.attackPower ?: 70) * vehicleMul * 1.4f).roundToInt()
                rawDamage = ((baseAtk * 2.9f + vehPart) * critMul * comboMul).roundToInt()
                healAmount += (battle.playerMaxHp * 0.14f).roundToInt()
                shieldGain += 60
                adrenalineGain = 0
                logParts += "İMPARATORLUK ULTİSİ"
            }
        }

        // Passive Drone & Companion auto-assist every turn
        val droneAssist = ((drone?.attackPower ?: 24) * droneMul * 0.42f).roundToInt().coerceAtLeast(8)
        rawDamage += droneAssist
        if (isCrit) logParts += "KRİTİK!"

        // Apply damage to Boss Shield first, then Boss HP
        var nextBossShield = battle.bossShield
        var nextBossHp = battle.bossHp
        if (nextBossShield > 0) {
            val shieldDmg = (rawDamage * shieldBonusMul).roundToInt()
            if (shieldDmg >= nextBossShield) {
                val overflow = ((shieldDmg - nextBossShield) / shieldBonusMul).roundToInt().coerceAtLeast(0)
                nextBossShield = 0
                nextBossHp = (nextBossHp - overflow).coerceAtLeast(0)
                logParts += "Boss Kalkanı Kırıldı!"
            } else {
                nextBossShield -= shieldDmg
            }
        } else {
            nextBossHp = (nextBossHp - rawDamage).coerceAtLeast(0)
        }

        val nextStamina = (battle.stamina - realStaminaCost + staminaGain).coerceIn(0, 100)
        val nextAdrenaline = if (move == CombatMoveKind.ADRENALINE_ULTIMATE) 0 else (battle.adrenaline + adrenalineGain).coerceIn(0, 100)
        val nextCombo = if (move == CombatMoveKind.PARRY_GUARD) battle.comboCount + 1 else (battle.comboCount + 1).coerceAtMost(15)

        if (nextBossHp <= 0) {
            val boss = battle.boss
            val rankTier = CombatArsenalCatalog.rankForPoints(loadout.arenaPoints)
            val bonusGold = (boss.rewardGold * (1f + rankTier.goldBonusPct / 100f)).roundToInt()
            val nextArenaPts = loadout.arenaPoints + 45 + boss.stage * 18
            val nextLoadout = loadout.copy(
                arenaPoints = nextArenaPts,
                bossesDefeated = loadout.bossesDefeated + 1,
                lootChestsPending = loadout.lootChestsPending + 1,
                totalDamageDealt = loadout.totalDamageDealt + rawDamage
            )
            soundEngine.playCoinChime()
            mutateState { cur ->
                cur.copy(
                    combatLoadout = nextLoadout,
                    moonCrystals = cur.moonCrystals + boss.rewardCrystals,
                    player = cur.player.copy(
                        gold = cur.player.gold + bonusGold,
                        xp = cur.player.xp + boss.rewardXp,
                        reputation = cur.player.reputation + 5 + boss.stage
                    ),
                    activeBossBattle = battle.copy(
                        bossHp = 0,
                        bossShield = 0,
                        stamina = nextStamina,
                        adrenaline = nextAdrenaline,
                        comboCount = nextCombo,
                        turnNumber = battle.turnNumber + 1,
                        lastReactionName = reactionName,
                        isVictory = true,
                        lastLog = "ZAFER! ${boss.name} yenildi! +$bonusGold Altın, +${boss.rewardCrystals} Ay Kristali, +1 Ganimet Sandığı!"
                    ),
                    toastMessage = "BOSS ZAFERİ: ${boss.name} (+$bonusGold Altın)"
                )
            }
            dirtySave = true
            return
        }

        // Boss Counterattack mitigated by Defense & Parry
        val defMitigation = ((armor?.defensePower ?: 36) * armorMul * 0.42f + (petArmor?.bonusDefense ?: 0) * 0.4f).roundToInt()
        val bossRaw = ((battle.boss.attackDamage - defMitigation).coerceAtLeast(8) * parryReduceMul).roundToInt().coerceAtLeast(4)
        var nextPlayerShield = (battle.playerShield + shieldGain).coerceAtMost(battle.playerMaxHp)
        var nextPlayerHp = (battle.playerHp + healAmount).coerceAtMost(battle.playerMaxHp)
        if (nextPlayerShield >= bossRaw) {
            nextPlayerShield -= bossRaw
        } else {
            val hpLoss = bossRaw - nextPlayerShield
            nextPlayerShield = 0
            nextPlayerHp = (nextPlayerHp - hpLoss).coerceAtLeast(0)
        }

        val defeated = nextPlayerHp <= 0
        if (defeated) {
            soundEngine.playUiPop()
        } else {
            soundEngine.playUiPop()
        }

        val updatedLoadout = loadout.copy(totalDamageDealt = loadout.totalDamageDealt + rawDamage)
        mutateState { cur ->
            cur.copy(
                combatLoadout = updatedLoadout,
                activeBossBattle = battle.copy(
                    bossHp = nextBossHp,
                    bossShield = nextBossShield,
                    playerHp = nextPlayerHp,
                    playerShield = nextPlayerShield,
                    stamina = nextStamina,
                    adrenaline = nextAdrenaline,
                    comboCount = if (defeated) 0 else nextCombo,
                    turnNumber = battle.turnNumber + 1,
                    lastReactionName = reactionName,
                    isDefeat = defeated,
                    lastLog = if (defeated) {
                        "Yenildin! Cephanelikten daha güçlü zırh/silah kuşan veya Demirci yükseltmesi yap."
                    } else {
                        "${logParts.joinToString(" • ")}: -$rawDamage hasar! Boss saldırısı: -$bossRaw"
                    }
                )
            )
        }
        dirtySave = true
    }

    fun buyOrEquipCombatItem(item: CombatItemDef) {
        val st = liveRenderState
        val loadout = st.combatLoadout
        val alreadyOwned = item.id in loadout.ownedItemIds
        if (!alreadyOwned) {
            if (!st.player.creativeMode && st.player.level < item.minLevel) {
                showToast("Bu ekipman için Seviye ${item.minLevel} gerekir (Mevcut Sv.${st.player.level})!")
                return
            }
            val cost = if (st.player.creativeMode) 0 else item.priceGold
            if (st.player.gold < cost) {
                showToast("${item.name} için $cost Altın gerekiyor!")
                return
            }
            soundEngine.playCoinChime()
            val equipped = equipSlotOnLoadout(loadout.copy(ownedItemIds = loadout.ownedItemIds + item.id), item)
            mutateState { cur ->
                cur.copy(
                    combatLoadout = equipped,
                    player = cur.player.copy(gold = cur.player.gold - cost, xp = cur.player.xp + 22),
                    toastMessage = "${item.name} satın alındı ve kuşanıldı! (Güç ${item.totalPower})"
                )
            }
            dirtySave = true
        } else {
            soundEngine.playUiPop()
            val equipped = equipSlotOnLoadout(loadout, item)
            mutateState { cur ->
                cur.copy(
                    combatLoadout = equipped,
                    toastMessage = "Kuşanıldı: ${item.name} (${item.category.shortLabel})"
                )
            }
            dirtySave = true
        }
    }

    private fun equipSlotOnLoadout(loadout: CombatLoadoutState, item: CombatItemDef): CombatLoadoutState =
        when (item.category) {
            CombatCategory.WEAPON -> loadout.copy(equippedWeaponId = item.id)
            CombatCategory.ARMOR -> loadout.copy(equippedArmorId = item.id)
            CombatCategory.VEHICLE -> loadout.copy(equippedVehicleId = item.id)
            CombatCategory.MECHANIC -> loadout.copy(equippedMechanicId = item.id)
            CombatCategory.DRONE -> loadout.copy(equippedDroneId = item.id)
            CombatCategory.MODULE -> loadout.copy(equippedModuleId = item.id)
        }

    fun forgeUpgradeCombatSlot(category: CombatCategory) {
        val st = liveRenderState
        val loadout = st.combatLoadout
        val targetId = when (category) {
            CombatCategory.WEAPON -> loadout.equippedWeaponId
            CombatCategory.ARMOR -> loadout.equippedArmorId
            CombatCategory.VEHICLE -> loadout.equippedVehicleId
            CombatCategory.MECHANIC -> loadout.equippedMechanicId
            CombatCategory.DRONE -> loadout.equippedDroneId
            CombatCategory.MODULE -> loadout.equippedModuleId
        }
        val curLv = loadout.forgeLevels[targetId] ?: 0
        if (curLv >= 15) {
            showToast("${category.shortLabel} zaten maksimum Demirci +15 seviyesinde!")
            return
        }
        val costGold = if (st.player.creativeMode) 0 else 280 * (curLv + 1)
        if (st.player.gold < costGold) {
            showToast("Demirci +${curLv + 1} için $costGold Altın gerekir!")
            return
        }
        soundEngine.playCoinChime()
        val itemName = CombatArsenalCatalog.resolveById(targetId)?.name ?: category.shortLabel
        val nextLoadout = loadout.copy(forgeLevels = loadout.forgeLevels + (targetId to (curLv + 1)))
        mutateState { cur ->
            cur.copy(
                combatLoadout = nextLoadout,
                player = cur.player.copy(gold = cur.player.gold - costGold, xp = cur.player.xp + 30),
                toastMessage = "DEMİRCİ BAŞARILI: $itemName +${curLv + 1} (+%${(curLv + 1) * 14} Güç)!"
            )
        }
        dirtySave = true
    }

    fun claimBountyContract(contractId: String) {
        val st = liveRenderState
        val loadout = st.combatLoadout
        val contract = CombatArsenalCatalog.bountyContracts.firstOrNull { it.id == contractId } ?: return
        if (contractId in loadout.bountiesClaimed) {
            showToast("Bu ödül avı kontratı zaten tamamlandı!")
            return
        }
        if (loadout.bossesDefeated < contract.requiredWins) {
            showToast("Bu kontrat için ${contract.requiredWins} Boss zaferi gerekir (Mevcut: ${loadout.bossesDefeated})!")
            return
        }
        soundEngine.playCoinChime()
        val nextLoadout = loadout.copy(
            bountiesClaimed = loadout.bountiesClaimed + contractId,
            arenaPoints = loadout.arenaPoints + 80
        )
        mutateState { cur ->
            cur.copy(
                combatLoadout = nextLoadout,
                moonCrystals = cur.moonCrystals + contract.rewardCrystals,
                player = cur.player.copy(
                    gold = cur.player.gold + contract.rewardGold,
                    xp = cur.player.xp + contract.rewardXp,
                    reputation = cur.player.reputation + 8
                ),
                toastMessage = "ÖDÜL AVI ALINDI: ${contract.targetName} (+${contract.rewardGold} Altın, +${contract.rewardCrystals} Kristal)!"
            )
        }
        dirtySave = true
    }

    fun buyOrEquipPetArmor(armorId: String) {
        val st = liveRenderState
        val loadout = st.combatLoadout
        val def = CombatArsenalCatalog.petArmorById(armorId) ?: return
        if (armorId in loadout.ownedPetArmors) {
            soundEngine.playUiPop()
            mutateState { cur ->
                cur.copy(
                    combatLoadout = cur.combatLoadout.copy(equippedPetArmorId = armorId),
                    toastMessage = "Siber Pet Zırhı kuşanıldı: ${def.name}"
                )
            }
            dirtySave = true
            return
        }
        val cost = if (st.player.creativeMode) 0 else def.priceGold
        if (st.player.gold < cost) {
            showToast("${def.name} için $cost Altın gerekiyor!")
            return
        }
        soundEngine.playCoinChime()
        mutateState { cur ->
            cur.copy(
                combatLoadout = cur.combatLoadout.copy(
                    ownedPetArmors = cur.combatLoadout.ownedPetArmors + armorId,
                    equippedPetArmorId = armorId
                ),
                player = cur.player.copy(gold = cur.player.gold - cost, xp = cur.player.xp + 35),
                toastMessage = "SİBER PET ZIRHI AÇILDI: ${def.name}!"
            )
        }
        dirtySave = true
    }

    fun openCombatLootChest() {
        val st = liveRenderState
        val loadout = st.combatLoadout
        if (loadout.lootChestsPending <= 0) {
            showToast("Açılacak Ganimet Sandığı yok! Boss yenerek sandık kazan.")
            return
        }
        val catIdx = Random.nextInt(CombatCategory.entries.size)
        val archIdx = Random.nextInt(CombatArsenalCatalog.ARCHETYPES_PER_CAT)
        val matIdx = Random.nextInt(6, CombatArsenalCatalog.MATERIALS_COUNT)
        val elemIdx = Random.nextInt(CombatArsenalCatalog.ELEMENTS_COUNT)
        val rankRoll = Random.nextInt(100)
        val rankIdx = when {
            rankRoll >= 90 -> 4
            rankRoll >= 70 -> 3
            rankRoll >= 38 -> 2
            else -> 1
        }
        val rewardId = "cbt_${catIdx}_${archIdx}_${matIdx}_${elemIdx}_${rankIdx}"
        val item = CombatArsenalCatalog.resolveById(rewardId) ?: CombatArsenalCatalog.itemAt(0)
        val bonusGold = 180 + rankIdx * 160
        soundEngine.playCoinChime()
        mutateState { cur ->
            cur.copy(
                combatLoadout = cur.combatLoadout.copy(
                    lootChestsPending = (cur.combatLoadout.lootChestsPending - 1).coerceAtLeast(0),
                    ownedItemIds = cur.combatLoadout.ownedItemIds + item.id
                ),
                moonCrystals = cur.moonCrystals + (rankIdx.coerceAtLeast(1)),
                player = cur.player.copy(gold = cur.player.gold + bonusGold, xp = cur.player.xp + 45),
                toastMessage = "SANDIK GANİMETİ: ${item.name} + $bonusGold Altın!"
            )
        }
        dirtySave = true
    }

    private fun computeStoryProgressFor(
        missionIndex: Int,
        creatures: List<CreatureEntity>,
        discoveredFeedCount: Int,
        cityDeliveries: Int,
        thievesCaught: Int,
        activeCompanionId: String,
        treasureChestsOpened: Int,
        zooTicketsLevel: Int,
        villaOwned: Boolean,
        villaUpgradesCount: Int,
        weddingsRaided: Int,
        moonCrystals: Int,
        governedCount: Int,
        relicsCount: Int
    ): Int = when (missionIndex) {
        0 -> creatures.count { it.health >= 60f }
        1 -> discoveredFeedCount
        2 -> cityDeliveries
        3 -> thievesCaught
        4 -> if (activeCompanionId.isNotBlank()) 1 else 0
        5 -> treasureChestsOpened
        6 -> zooTicketsLevel
        7 -> if (villaOwned && villaUpgradesCount > 0) 1 else 0
        8 -> weddingsRaided
        9 -> moonCrystals
        10 -> governedCount
        else -> relicsCount
    }

    companion object {
        private val CHEST_COORDS_X = floatArrayOf(78f, 89f, 99f, 75f)
        private val CHEST_COORDS_Z = floatArrayOf(188f, 200f, 195f, 203f)
        private val FOUR_WHEEL_STYLES = setOf("SEDAN", "SUV", "SPORT", "SUPERCAR", "PICKUP", "VAN", "TRUCK", "LIMO")
        private val THIEF_COATS = listOf("Siyah Mont", "Kırmızı Ceket", "Lacivert Parka", "Yeşil Kapüşonlu")
        private val THIEF_ACCESSORIES = listOf("Siyah Göz Maskesi", "Bere Şapka", "Güneş Gözlüğü", "Sırt Çantası")
        private val THIEF_ESCAPES = listOf(
            Triple("Sahil İskelesi Yönü", 6.5f, 13.0f),
            Triple("Batı Karakol Bulvarı", -28.0f, 8.2f),
            Triple("Doğu Oto Galeri Yönü", 54.0f, 8.2f)
        )
        private val THIEF_NAMES = listOf("Kurnaz Tilki", "Gölge Maske", "Hızlı Cepçi", "Kafes Hırsızı")
        private val POLICE_OFFICERS = listOf("Komiser Kaya", "Memur Demir", "Müfettiş Aras")
        private val AUCTION_BUYERS = listOf("Dubai Koleksiyoneri", "Tokyo Koi Vakfı", "Londra Kuş Derneği", "VIP Milyoner")

        /**
         * Routes thieves through the open ground-floor shop doorway (X=6.5, Z=2.0) whenever crossing
         * between interior and exterior boulevard so they never clip through solid front walls.
         */
        fun computeThiefNextWaypoint(
            phase: ThiefPhase,
            curX: Float,
            curZ: Float,
            targetX: Float,
            targetZ: Float,
            escapeX: Float,
            escapeZ: Float
        ): Pair<Float, Float> {
            return when (phase) {
                ThiefPhase.SNEAKING -> {
                    val crossingWall = (curZ > 2.25f && targetZ < 1.85f) || (curZ < 1.85f && targetZ > 2.25f)
                    if (crossingWall && abs(curX - 6.5f) > 1.35f) {
                        6.5f to (if (curZ > 2.0f) 1.75f else 2.25f)
                    } else {
                        targetX to targetZ
                    }
                }
                ThiefPhase.FLEEING, ThiefPhase.STEALING -> {
                    if (curZ < 2.2f) {
                        if (abs(curX - 6.5f) > 1.35f) 6.5f to 2.25f else 6.5f to 5.5f
                    } else {
                        escapeX to escapeZ
                    }
                }
            }
        }

        /**
         * All solid building AABBs [minX, maxX, minZ, maxZ, ...] across the 600m x 340m Mega Metropolis,
         * indexed at init into a 64m spatial hash grid (CITY_SPATIAL_BUCKETS) for O(1) collision checks.
         */
        private val SOLID_CITY_BLOCKS = floatArrayOf(
            // Core inner avenues towers & townhouses
            -62.8f, -50.0f, -9.8f, 2.2f,
            -62.8f, -48.8f, -19.5f, -10.8f,
            -47.8f, -37.0f, -19.5f, -10.8f,
            -28.2f, -11.3f, -19.3f, -11.2f,
            70.0f, 82.0f, -9.8f, 2.2f,
            83.0f, 94.2f, -9.8f, 2.2f,
            57.0f, 74.2f, -19.5f, -10.8f,
            76.0f, 94.2f, -19.5f, -10.8f,
            -27.2f, -19.0f, -7.2f, 2.2f,
            -18.2f, -10.3f, -8.2f, 2.2f,
            // Waterfront boardwalk kiosks
            -56.2f, -46.8f, 10.65f, 14.0f,
            -26.2f, -17.8f, 10.65f, 14.0f,
            -13.3f, -3.8f, 10.65f, 14.0f,
            13.8f, 22.2f, 10.65f, 14.0f,
            22.8f, 32.2f, 10.65f, 14.0f,
            34.8f, 44.2f, 10.65f, 14.0f,
            59.8f, 69.2f, 10.65f, 14.0f,
            73.8f, 84.2f, 10.65f, 14.0f,
            // Trade Port office & shipping containers + Helipad ATC tower
            46.1f, 52.8f, 10.9f, 14.0f,
            -37.8f, -35.6f, 11.1f, 13.3f,
            // Airport Terminal, Hangar 2 & Control Tower
            -140f, -102f, -76f, -66f,
            -188f, -152f, -76f, -65f,
            -140f, -128f, -50f, -40f,
            // Central Park Lake Basin
            -2f, 24f, -65f, -49f,
            // Logistics Hub Warehouses & Cargo Containers
            60f, 72f, -74f, -59f,
            88f, 104f, -74f, -44f,
            74f, 80f, -72f, -68f,
            81f, 86f, -72f, -68f,
            // North & West Suburb Villas
            -26f, -14f, -120f, -102f,
            -6f, 6f, -122f, -108f,
            24f, 40f, -120f, -100f,
            60f, 80f, -122f, -102f,
            86f, 102f, -120f, -98f,
            -186f, -166f, -120f, -102f,
            -150f, -130f, -122f, -102f,
            -118f, -102f, -120f, -100f,
            // Downtown Financial Skyscrapers (X: 118..300)
            118f, 134f, -26f, -8f,
            142f, 160f, -26f, -6f,
            120f, 136f, -72f, -52f,
            144f, 164f, -72f, -44f,
            120f, 140f, -124f, -100f,
            150f, 174f, -124f, -96f,
            196f, 218f, -26f, -6f,
            228f, 250f, -26f, -6f,
            198f, 222f, -74f, -46f,
            230f, 252f, -74f, -46f,
            198f, 224f, -178f, -146f,
            272f, 298f, -26f, -6f,
            272f, 300f, -74f, -46f,
            // Metro Sports Stadium stands (field inside -183..-121 x -233..-211 remains playable!)
            -192f, -112f, -242f, -234f,
            -192f, -112f, -210f, -202f,
            -192f, -184f, -234f, -210f,
            -120f, -112f, -234f, -210f,
            // University & Hospital Complex + North Grand Towers
            -82f, -42f, -180f, -150f,
            -26f, -4f, -240f, -212f,
            12f, 36f, -240f, -212f,
            62f, 92f, -240f, -210f,
            -256f, -216f, -76f, -46f,
            -256f, -214f, -28f, -6f
        )

        private const val GRID_MIN_X = -280f
        private const val GRID_MIN_Z = -280f
        private const val GRID_CELL_SIZE = 64f
        private const val GRID_COLS = 10
        private const val GRID_ROWS = 5

        private val CITY_SPATIAL_BUCKETS: Array<FloatArray> = run {
            val collectors = Array(GRID_COLS * GRID_ROWS) { ArrayList<Float>(18) }
            fun insertBox(x1: Float, x2: Float, z1: Float, z2: Float, roofY: Float) {
                val c0 = ((x1 - GRID_MIN_X) / GRID_CELL_SIZE).toInt().coerceIn(0, GRID_COLS - 1)
                val c1 = ((x2 - GRID_MIN_X) / GRID_CELL_SIZE).toInt().coerceIn(0, GRID_COLS - 1)
                val r0 = ((z1 - GRID_MIN_Z) / GRID_CELL_SIZE).toInt().coerceIn(0, GRID_ROWS - 1)
                val r1 = ((z2 - GRID_MIN_Z) / GRID_CELL_SIZE).toInt().coerceIn(0, GRID_ROWS - 1)
                for (r in r0..r1) {
                    for (c in c0..c1) {
                        val b = collectors[r * GRID_COLS + c]
                        b.add(x1); b.add(x2); b.add(z1); b.add(z2); b.add(roofY)
                    }
                }
            }
            var i = 0
            while (i < SOLID_CITY_BLOCKS.size) {
                val x1 = SOLID_CITY_BLOCKS[i]
                val x2 = SOLID_CITY_BLOCKS[i + 1]
                val z1 = SOLID_CITY_BLOCKS[i + 2]
                val z2 = SOLID_CITY_BLOCKS[i + 3]
                val roofY = when {
                    x1 >= 118f -> 48f
                    x1 <= -100f && z1 <= -140f -> 18f
                    z1 <= -200f -> 22f
                    z1 >= 10f -> 5.5f
                    else -> 15.5f
                }
                insertBox(x1, x2, z1, z2, roofY)
                i += 4
            }
            for (ub in com.example.game.render3d.World3DMeshBuilder.DENSE_URBAN_BLOCKS) {
                insertBox(ub.x1 - 0.15f, ub.x2 + 0.15f, ub.z1 - 0.15f, ub.z2 + 0.15f, ub.height + 2.0f)
            }
            Array(collectors.size) { idx -> collectors[idx].toFloatArray() }
        }

        fun hasCityBlockCollision(x: Float, z: Float): Boolean {
            val col = ((x - GRID_MIN_X) / GRID_CELL_SIZE).toInt()
            val row = ((z - GRID_MIN_Z) / GRID_CELL_SIZE).toInt()
            if (col !in 0 until GRID_COLS || row !in 0 until GRID_ROWS) return false
            val bucket = CITY_SPATIAL_BUCKETS[row * GRID_COLS + col]
            var i = 0
            val len = bucket.size
            while (i < len) {
                if (x >= bucket[i] &&
                    x <= bucket[i + 1] &&
                    z >= bucket[i + 2] &&
                    z <= bucket[i + 3]
                ) {
                    return true
                }
                i += 5
            }
            return false
        }

        fun maxCityBlockRoofHeightAt(x: Float, z: Float): Float {
            val col = ((x - GRID_MIN_X) / GRID_CELL_SIZE).toInt()
            val row = ((z - GRID_MIN_Z) / GRID_CELL_SIZE).toInt()
            if (col !in 0 until GRID_COLS || row !in 0 until GRID_ROWS) return 0f
            val bucket = CITY_SPATIAL_BUCKETS[row * GRID_COLS + col]
            var maxH = 0f
            var i = 0
            val len = bucket.size
            while (i < len) {
                if (x >= bucket[i] &&
                    x <= bucket[i + 1] &&
                    z >= bucket[i + 2] &&
                    z <= bucket[i + 3] &&
                    bucket[i + 4] > maxH
                ) {
                    maxH = bucket[i + 4]
                }
                i += 5
            }
            return maxH
        }

        fun isLandmarkOrBranchBlocked(x: Float, z: Float, cityId: String): Boolean {
            // Bank Vault Stone Building (-32.0, -2.2)
            if (x in -35.2f..-28.8f && z in -4.1f..0.4f) return true
            // Capitol / White House Palace Complex (X: 58..106, Z: -184..-140)
            if (x in 61.6f..102.4f && z in -180.4f..-157.8f) return true
            if ((x in 58.3f..62.2f || x in 101.8f..105.7f) && z in -176.2f..-161.8f) return true
            if (x in 78.6f..85.4f && z in -150.4f..-143.6f) return true
            // Altin Kir Dugunu & Iso Wedding Venue (X: -85..-38, Z: -244..-202, gate open at X: -65..-58)
            if (z in -203.2f..-201.6f && (x in -85.2f..-65.2f || x in -57.8f..-37.8f)) return true
            if (x in -85.2f..-37.8f && z in -244.4f..-242.6f) return true
            if ((x in -85.4f..-84.0f || x in -39.0f..-37.6f) && z in -244.2f..-201.8f) return true
            if (x in -81.4f..-70.6f && z in -228.4f..-215.6f) return true
            if (x in -52.5f..-48.5f && z in -225.8f..-222.2f) return true
            // Galactic Spaceport Stargate Pylon Bases (130..131.6 and 138.4..140, Z: 23.8..26.2)
            if ((x in 130.0f..131.6f || x in 138.4f..140.0f) && z in 23.8f..26.2f) return true
            // Physically Walk-In Chain Market branches: open doorway & walkable interior, solid walls & interior counter
            for (br in CityAndChainCatalog.chainBranches) {
                if (br.cityId == cityId) {
                    val leftWall = x in (br.worldX - 3.05f)..(br.worldX - 2.55f) && z in (br.worldZ - 4.45f)..(br.worldZ + 0.15f)
                    val rightWall = x in (br.worldX + 2.55f)..(br.worldX + 3.05f) && z in (br.worldZ - 4.45f)..(br.worldZ + 0.15f)
                    val backWall = x in (br.worldX - 3.05f)..(br.worldX + 3.05f) && z in (br.worldZ - 4.45f)..(br.worldZ - 3.95f)
                    val frontWing = z in (br.worldZ - 0.55f)..(br.worldZ + 0.15f) &&
                        ((x in (br.worldX - 3.05f)..(br.worldX - 1.05f)) || (x in (br.worldX + 1.05f)..(br.worldX + 3.05f)))
                    val innerCounter = x in (br.worldX - 1.35f)..(br.worldX + 1.35f) && z in (br.worldZ - 3.55f)..(br.worldZ - 2.75f)
                    if (leftWall || rightWall || backWall || frontWing || innerCounter) return true
                }
            }
            return false
        }

        fun isBranchRoofBlocked(x: Float, z: Float, cityId: String): Boolean {
            for (br in CityAndChainCatalog.chainBranches) {
                if (br.cityId == cityId &&
                    x in (br.worldX - 3.05f)..(br.worldX + 3.05f) &&
                    z in (br.worldZ - 4.45f)..(br.worldZ + 0.15f)
                ) {
                    return true
                }
            }
            return false
        }

        private fun isOnPavedRoadStatic(x: Float, z: Float): Boolean =
            (z in 5.25f..10.55f) ||
                (z in -37.8f..-30.7f) ||
                (z in -85.8f..-78.2f) ||
                (z in -135.8f..-129.2f) ||
                (z in -195.8f..-188.2f) ||
                (z in -255.8f..-248.2f) ||
                (z in -24.5f..-20.2f && x in -88.2f..108.2f) ||
                (x in -206.0f..-199.0f && z in -255.8f..10.55f) ||
                (x in -94.8f..-88.2f && z in -255.8f..10.55f) ||
                (x in -35.6f..-30.6f && z in -255.8f..5.25f) ||
                (x in 50.6f..55.6f && z in -255.8f..5.25f) ||
                (x in 108.2f..114.8f && z in -255.8f..10.55f) ||
                (x in 184.2f..191.2f && z in -255.8f..10.55f) ||
                (x in 258.2f..265.2f && z in -255.8f..10.55f) ||
                (x in -196.0f..-96.0f && z in -64.0f..-50.0f) ||
                (x in -260.0f..-208.0f && z in -124.0f..-104.0f)

        fun isArchitectureWalkableAt(
            x: Float,
            z: Float,
            floorY: Float,
            cityId: String = "MERKEZ"
        ): Boolean {
            // Top Stair Landing Bridge (X: 12.55..13.75, Z: -0.25..1.85) — open -Z exit onto 2nd floor loft!
            if (floorY >= 2.20f && x in 12.55f..13.75f && z in -0.25f..1.85f) {
                return true
            }

            // Oak Staircase Flight (X: 8.45..12.62, Z: 0.20..1.72)
            if (x in 8.45f..12.62f && z in 0.20f..1.72f) {
                val sy = (((x - 8.60f) / 4.00f).coerceIn(0f, 1f)) * 4.12f
                return abs(floorY - sy) <= 1.45f
            }

            // 2nd Floor Loft + Open-Air Terrace Balcony
            if (floorY >= 2.20f) {
                val inLoft = x in -9.55f..13.75f && z in -9.55f..1.85f
                val inBalcony = x in -1.75f..11.75f && z in 1.80f..4.25f
                if (!inLoft && !inBalcony) return false
                if (z in 1.72f..2.26f && (x < 3.55f || x > 7.25f)) return false
                if (x in 8.32f..12.55f && z in -0.04f..1.85f) return false
                if (x in -8.95f..-4.05f && z in -8.75f..-7.25f) return false
                if (x in -8.95f..-7.35f && z in -7.25f..-4.45f) return false
                if (x in -6.75f..-4.65f && z in -6.45f..-4.95f) return false
                if (x in 0.25f..1.75f && z in 2.70f..4.00f) return false
                if (x in 8.85f..11.55f && z in 3.70f..4.45f) return false
                return true
            }

            // New Waterfront & Offshore Expansions (Aqua Zoo, Luxury Villa, Moon Base, Treasure Island)
            if (x in -152.0f..-98.0f && z in 13.5f..44.0f) {
                if (x in -129.0f..-126.5f && z in 14.5f..17.5f) return false
                if (x in -123.5f..-121.0f && z in 14.5f..17.5f) return false
                if (x in -139.0f..-111.0f && z in 23.0f..39.0f) return false
                if ((x in -150.0f..-141.0f || x in -109.0f..-100.0f) && z in 22.0f..36.0f) return false
                return true
            }
            if (x in -92.0f..-52.0f && z in 13.5f..44.0f) {
                if (z in 13.8f..14.8f && (x < -76.0f || x > -68.0f)) return false
                if (x in -88.0f..-68.0f && z in 21.0f..38.0f) return false
                if (x in -65.4f..-54.6f && z in 23.6f..38.4f) return false
                return true
            }
            if (x in 167.5f..222.5f && z in 62.5f..112.5f) {
                if (x in 172.0f..188.0f && z in 92.0f..108.0f) return false
                if (x in 201.0f..215.0f && z in 79.0f..91.0f) return false
                return true
            }
            if ((x in 81.0f..89.0f && z in 168.0f..176.0f) || (x in 65.5f..107.5f && z in 175.5f..217.5f)) {
                if (x in 80.0f..90.0f && z in 204.0f..212.0f) return false
                if (x in 95.0f..103.0f && z in 190.0f..201.0f) return false
                return true
            }

            // Mega Metropolis 600m x 340m Grid Bounds (X: -268..318, Z: -260..29.6)
            if (x < -268f || x > 318f || z < -260f || z > 29.6f) return false
            if (z > 13.5f && !(
                    (z <= 29.6f && x in 4.45f..8.55f) ||
                        (z in 27.6f..29.6f && x in 1.5f..11.5f) ||
                        (z in 13.5f..34.0f && x in 118.0f..152.0f)
                    )
            ) return false

            if (isLandmarkOrBranchBlocked(x, z, cityId)) return false
            if (isOnPavedRoadStatic(x, z)) return true
            if (hasCityBlockCollision(x, z)) return false

            // Personal Room & Pet Shop Walls + North Sandbox Perimeter Fence (gate open at X=19..27)
            if (x in -10.3f..14.1f && z in -10.4f..-9.45f) return false
            if (x in -10.3f..-9.55f && z in -10.0f..2.2f) return false
            if (x in -10.0f..-7.65f && z in -10.0f..-7.25f) return false
            if (x in -10.0f..-7.45f && z in -3.45f..-1.35f) return false
            if (x in -10.0f..14.0f && z in -10.4f..-9.05f && (x in 0.9f..4.6f || x in 9.4f..13.3f)) return false
            if (abs(x - 0f) < 0.45f && z in -10.0f..2.2f && (z < -5.5f || z > -1.5f)) return false
            if (abs(x - 14f) < 0.45f && z in -10.0f..2.2f && (z < -5.5f || z > -1.5f)) return false
            if (abs(z - 2f) < 0.45f && x in -10.2f..14.0f && (x < 4.75f || x > 8.25f)) return false
            // Shop Checkout Counter (tightened to real mesh bounds so left door corridor is wide & smooth)
            if (x in 5.75f..8.35f && z in -2.55f..-1.35f) return false
            if (x in 14.0f..50.0f && z in -20.2f..-19.7f && x !in 19.0f..27.0f) return false
            if (x in 49.65f..50.25f && z in -20.0f..2.2f) return false

            // Veteriner Kliniği Walls (X: 35..46, Z: -7.5..2.0, Door X: 38.55..42.45) & Exam Counter
            if (x in 34.7f..46.3f && z in -7.8f..-7.2f) return false
            if (x in 34.7f..35.3f && z in -7.5f..2.2f) return false
            if (x in 45.7f..46.3f && z in -7.5f..2.2f) return false
            if (z in 1.75f..2.25f && x in 34.7f..46.3f && (x < 38.55f || x > 42.45f)) return false
            if (x in 39.2f..41.8f && z in -4.35f..-2.95f) return false

            // Polis Karakolu Walls (X: -48..-36.5, Z: -7.5..2.0, Door X: -43.5..-40.5) & Reception Desk
            if (x in -48.3f..-36.3f && z in -7.8f..-7.2f) return false
            if (x in -48.3f..-47.7f && z in -7.5f..2.2f) return false
            if (x in -36.8f..-36.3f && z in -7.5f..2.2f) return false
            if (z in 1.75f..2.25f && x in -48.3f..-36.3f && (x < -43.45f || x > -40.55f)) return false
            if (x in -43.7f..-40.3f && z in -4.5f..-3.1f) return false

            // Şehir Oto & Motor Galerisi Walls (X: 56.5..68.5, Z: -7.5..2.0, Door X: 60.5..64.5) & Desk
            if (x in 56.3f..68.7f && z in -7.8f..-7.2f) return false
            if (x in 56.3f..56.8f && z in -7.5f..2.2f) return false
            if (x in 68.2f..68.7f && z in -7.5f..2.2f) return false
            if (z in 1.75f..2.25f && x in 56.3f..68.7f && (x < 60.55f || x > 64.45f)) return false
            if (x in 60.7f..64.3f && z in -4.5f..-3.1f) return false

            return true
        }

        fun computeShopRating(
            habitats: List<HabitatEntity>,
            creatures: List<CreatureEntity>
        ): Float {
            if (habitats.isEmpty()) return 3.0f
            var totalScore = 0f
            habitats.forEach { h ->
                val habScore = if (h.type.isAquatic) {
                    val toxicPenalty = ((h.ammonia * 22f) + (h.nitrite * 28f) + (h.algaeLevel * 0.45f)).coerceIn(0f, 60f)
                    val o2Bonus = (h.oxygen - 50f).coerceIn(-15f, 15f)
                    (85f + o2Bonus - toxicPenalty).coerceIn(15f, 100f)
                } else {
                    ((h.foodLevel * 0.30f) + (h.waterFreshness * 0.35f) + (h.cleanliness * 0.35f)).coerceIn(15f, 100f)
                }
                totalScore += habScore
            }
            val avgCare = totalScore / habitats.size
            val distinctSpecies = creatures.map { it.speciesId }.distinct().size
            val diversityBonus = (distinctSpecies * 0.08f).coerceAtMost(0.45f)
            val avgHealth = if (creatures.isNotEmpty()) {
                creatures.map { it.health }.average().toFloat() / 100f
            } else 0.8f
            val rawStars = 2.0f + (avgCare / 100f) * 2.15f + diversityBonus + avgHealth * 0.4f
            return ((rawStars * 10f).roundToInt() / 10f).coerceIn(1.0f, 5.0f)
        }

        fun canSpawnThief(
            shopOpen: Boolean,
            hasActiveThief: Boolean,
            cooldownSec: Float,
            dayCount: Int,
            gold: Int,
            creatureCount: Int
        ): Boolean {
            if (!shopOpen || hasActiveThief || cooldownSec > 0f) return false
            if (creatureCount < 2) return false
            return dayCount >= 2 || gold >= 380 || creatureCount >= 3
        }

        fun computeCashStealAmount(gold: Int): Int {
            if (gold < 180) return 0
            val fairCut = (gold * 0.20f).roundToInt().coerceIn(30, 110)
            return fairCut.coerceAtMost((gold - 90).coerceAtLeast(0))
        }

        fun shouldDispatchPolice(
            creativeMode: Boolean,
            taxDue: Int,
            taxOverdueDays: Int,
            hasActivePolice: Boolean,
            cooldownSec: Float
        ): Boolean {
            if (creativeMode || hasActivePolice || cooldownSec > 0f) return false
            return taxDue > 0 && taxOverdueDays >= 2
        }

        fun parseOwnedVehicles(csv: String): List<VehicleType> =
            csv.split(",")
                .mapNotNull { token -> runCatching { VehicleType.valueOf(token.trim()) }.getOrNull() }
                .filter { it != VehicleType.NONE }

        fun buildCityCargoContracts(
            day: Int,
            deliveriesDone: Int,
            cityId: String = "MERKEZ"
        ): List<CityCargoContract> {
            val cityMult = CityAndChainCatalog.cityById(cityId).cargoBonusMultiplier
            val baseScale = (1.0f + (day.coerceAtLeast(1) - 1) * 0.08f + deliveriesDone * 0.03f) * cityMult
            val scammerNames = listOf("Serkan K.", "Tolga B.", "Cemil Y.", "Hakan D.", "Murat S.", "Ferhat E.")
            val rawSpecs = listOf(
                Triple("cargo_nw_$deliveriesDone", "Kuzeybatı Lojistik Yem Teslimatı", "Kuzeybatı Pet Depo") to Triple("Kuzeybatı Çevre Yolu (-57, -21)", -57.0f to -21.2f, 95 to 28),
                Triple("cargo_airport_$deliveriesDone", "Havalimanı VIP Canlı Kargo Sandığı", "Havalimanı Kargo Terminali") to Triple("Batı Havalimanı (-96, -57)", -96.0f to -57.0f, 210 to 55),
                Triple("cargo_park_$deliveriesDone", "Merkez Göl Parkı Kuş Yemi İstasyonu", "Merkez Park Kuş Evi") to Triple("Merkez Göl Parkı (10, -40)", 10.0f to -40.0f, 128 to 34),
                Triple("cargo_villas_$deliveriesDone", "Kuzey Villalar Özel Akvaryum Seti", "Kuzey Villa Sitesi") to Triple("Kuzey Villa Mahallesi (14, -104)", 14.0f to -104.0f, 245 to 62),
                Triple("cargo_stadium_$deliveriesDone", "Metro Stadyumu Maskot Kuş Yemleri", "Metro Stadyum Yönetimi") to Triple("Metro Stadyumu (-150, -192)", -150.0f to -192.0f, 325 to 82),
                Triple("cargo_east_plaza_$deliveriesDone", "Doğu Gökdelen Meydanı VIP Kafes", "Skyline Holding") to Triple("Doğu Gökdelen Plaza (188, -34)", 188.0f to -34.0f, 310 to 78),
                Triple("cargo_hospital_$deliveriesDone", "Üniversite Hastanesi Terapi Akvaryumu", "Üniversite Tıp Merkezi") to Triple("Üniversite Hastanesi (-33, -162)", -33.0f to -162.0f, 285 to 72),
                Triple("cargo_marina_$deliveriesDone", "Doğu Sahil Yat Kulübü Mercan Tuzu", "Mavi Kıyı Marina") to Triple("Doğu Sahil Rıhtımı (260, 8)", 260.0f to 8.0f, 340 to 86),
                Triple("cargo_gal_$deliveriesDone", "Oto Galeri Özel Yedek Parça Kolisi", "Usta Kemal Servis") to Triple("Şehir Oto Galerisi (64, 7)", 64.0f to 7.4f, 108 to 30),
                Triple("cargo_west_villas_$deliveriesDone", "Batı Havalimanı Villaları Kuş Evi", "Batı Villa Sitesi") to Triple("Batı Villalar (-202, -82)", -202.0f to -82.0f, 295 to 74),
                Triple("cargo_north_ring_$deliveriesDone", "Kuzey Çevre Yolu Tropikal Sevkiyat", "Kuzey Kargo İstasyonu") to Triple("Kuzey Çevre Bulvarı (-33, -82)", -33.0f to -82.0f, 188 to 45),
                Triple("cargo_hub_$deliveriesDone", "Lojistik Merkezi Paletli Dal Darı", "Doğu Lojistik Hub") to Triple("Lojistik Merkezi (80, -55)", 80.0f to -55.0f, 195 to 48)
            )
            val masterPool = rawSpecs.mapIndexed { idx, (head, tail) ->
                val (id, title, recipient) = head
                val (zoneLabel, pos, rewardPair) = tail
                val (baseGold, xp) = rewardPair
                val seed = day * 131 + deliveriesDone * 47 + idx * 19 + cityId.hashCode().let { kotlin.math.abs(it) % 97 }
                val codeInt = 1000 + (seed * 73) % 8999
                val realCode = codeInt.toString()
                val orderNum = "#${2100 + (seed * 29) % 7800}"
                val spawnScam = (seed % 3 != 0) // ~67% orders test vigilance against scammers!
                val swappedChar = (((realCode[2] - '0') + 3) % 10).digitToChar()
                val wrongCode = "${realCode[0]}${realCode[1]}$swappedChar${realCode[3]}"
                val scamName = scammerNames[idx % scammerNames.size]
                val scamPitch = when (seed % 3) {
                    0 -> "Sipariş benim! Telefonum kapandı, acelem var kodu sormadan ver bahşiş bırakayım!"
                    1 -> "Evet $recipient adına ben geldim! Teslimat kodum $wrongCode — hadi hızlıca ver!"
                    else -> "Kardeşiyim ben, kodu $wrongCode olarak söylemişti sanki. Paket benim, uzatma!"
                }
                CityCargoContract(
                    id = id,
                    title = title,
                    recipientName = recipient,
                    targetZoneLabel = zoneLabel,
                    targetX = pos.first,
                    targetZ = pos.second,
                    baseRewardGold = (baseGold * baseScale).roundToInt(),
                    xpReward = xp,
                    distanceMeters = hypot(pos.first - 6.5f, pos.second - 2f).roundToInt().coerceAtLeast(45),
                    orderNumber = orderNum,
                    deliveryCode = realCode,
                    hasScammer = spawnScam,
                    scammerName = scamName,
                    scammerClaimCode = if (seed % 3 == 0) "KOD YOK" else wrongCode,
                    scammerPitch = scamPitch,
                    realCustomerPitch = "Merhaba, $recipient yetkilisiyim. Sipariş $orderNum teslimat kodum: $realCode.",
                    scammerOffsetX = if (idx % 2 == 0) 2.2f else -2.2f,
                    scammerOffsetZ = 0.7f,
                    realPersonIsFirst = (seed % 2 == 0)
                )
            }
            val startIdx = (deliveriesDone + day.coerceAtLeast(1) - 1) % masterPool.size
            return List(4) { i -> masterPool[(startIdx + i * 3) % masterPool.size] }
        }

        fun computeCargoContractPayout(baseRewardGold: Int, vehicle: VehicleType): Int =
            (baseRewardGold * vehicle.cargoBonus).roundToInt()

        fun computeClueAccuracy(
            target: EscapedThiefCase,
            coatGuess: String,
            accessoryGuess: String,
            directionGuess: String
        ): Int {
            var hits = 0
            if (coatGuess == target.coatColorLabel) hits++
            if (accessoryGuess == target.accessoryLabel) hits++
            if (directionGuess == target.fleeDirectionLabel) hits++
            return hits
        }

        fun computePoliceSearchSeconds(clueAccuracy: Int): Float = when (clueAccuracy.coerceIn(0, 3)) {
            3 -> 32f
            2 -> 42f
            1 -> 54f
            else -> 68f
        }

        fun computePoliceRecoveryGold(stolenGold: Int): Int =
            (stolenGold / 2).coerceAtLeast(0)

        fun stepPoliceCases4Hz(
            cases: List<EscapedThiefCase>,
            dtSec: Float
        ): Pair<List<EscapedThiefCase>, String?> {
            if (cases.isEmpty()) return cases to null
            var notice: String? = null
            val updated = cases.map { c ->
                if (!c.reportedToPolice || c.capturedByPolice || c.claimedReward) {
                    c
                } else {
                    val totalSec = computePoliceSearchSeconds(c.clueAccuracy)
                    val nextProg = (c.searchProgress + dtSec / totalSec).coerceIn(0f, 1f)
                    if (nextProg >= 1f) {
                        val half = computePoliceRecoveryGold(c.stolenGold)
                        notice = "MÜJDE! Polis '${c.thiefName}' hırsızını yakaladı! Karakoldan $half Altın (%50) al!"
                        c.copy(searchProgress = 1f, capturedByPolice = true)
                    } else {
                        c.copy(searchProgress = nextProg)
                    }
                }
            }
            return updated to notice
        }

        fun encodeCrates(crates: List<CargoCrateItem>): String =
            crates.joinToString(";;") { c ->
                listOf(
                    c.id,
                    c.label.replace("|", " ").replace(";", " "),
                    c.payloadKind.name,
                    c.deliveryCode,
                    c.kind.name,
                    c.speciesId,
                    c.morphOrVariantId,
                    c.targetHabitatId.toString(),
                    if (c.forSale) "1" else "0",
                    c.forcedSex?.name ?: "",
                    c.habitatType?.name ?: "",
                    c.targetZone.name,
                    c.worldX.toString(),
                    c.worldZ.toString(),
                    if (c.needsCourierCode) "1" else "0"
                ).joinToString("|")
            }

        fun decodeCrates(raw: String): List<CargoCrateItem> {
            if (raw.isBlank()) return emptyList()
            return raw.split(";;").mapNotNull { row ->
                val p = row.split("|")
                if (p.size < 15) return@mapNotNull null
                runCatching {
                    CargoCrateItem(
                        id = p[0],
                        label = p[1],
                        payloadKind = CratePayloadKind.valueOf(p[2]),
                        deliveryCode = p[3],
                        kind = CreatureKind.valueOf(p[4]),
                        speciesId = p[5],
                        morphOrVariantId = p[6],
                        targetHabitatId = p[7].toLongOrNull() ?: 0L,
                        forSale = p[8] == "1",
                        forcedSex = p[9].takeIf { it.isNotBlank() }?.let { Sex.valueOf(it) },
                        habitatType = p[10].takeIf { it.isNotBlank() }?.let { HabitatType.valueOf(it) },
                        targetZone = WorldZone.valueOf(p[11]),
                        worldX = p[12].toFloatOrNull() ?: 4.5f,
                        worldZ = p[13].toFloatOrNull() ?: -1.6f,
                        needsCourierCode = p[14] == "1"
                    )
                }.getOrNull()
            }
        }

        fun encodeEscapedCases(cases: List<EscapedThiefCase>): String =
            cases.joinToString(";;") { c ->
                listOf(
                    c.id,
                    c.thiefName.replace("|", " ").replace(";", " "),
                    c.stolenGold.toString(),
                    c.stolenCreatureName.replace("|", " ").replace(";", " "),
                    c.stolenCreatureKind.name,
                    c.stolenSpeciesId,
                    c.stolenMorphOrVariantId,
                    c.targetHabitatId.toString(),
                    c.coatColorLabel,
                    c.accessoryLabel,
                    c.fleeDirectionLabel,
                    if (c.reportedToPolice) "1" else "0",
                    c.clueAccuracy.toString(),
                    c.searchProgress.toString(),
                    if (c.capturedByPolice) "1" else "0",
                    if (c.claimedReward) "1" else "0"
                ).joinToString("|")
            }

        fun decodeEscapedCases(raw: String): List<EscapedThiefCase> {
            if (raw.isBlank()) return emptyList()
            return raw.split(";;").mapNotNull { row ->
                val p = row.split("|")
                if (p.size < 16) return@mapNotNull null
                runCatching {
                    EscapedThiefCase(
                        id = p[0],
                        thiefName = p[1],
                        stolenGold = p[2].toIntOrNull() ?: 0,
                        stolenCreatureName = p[3],
                        stolenCreatureKind = CreatureKind.valueOf(p[4]),
                        stolenSpeciesId = p[5],
                        stolenMorphOrVariantId = p[6],
                        targetHabitatId = p[7].toLongOrNull() ?: 0L,
                        coatColorLabel = p[8],
                        accessoryLabel = p[9],
                        fleeDirectionLabel = p[10],
                        reportedToPolice = p[11] == "1",
                        clueAccuracy = p[12].toIntOrNull() ?: 0,
                        searchProgress = p[13].toFloatOrNull() ?: 0f,
                        capturedByPolice = p[14] == "1",
                        claimedReward = p[15] == "1"
                    )
                }.getOrNull()
            }
        }

        private val TEA_GAZEBO_X = floatArrayOf(1f, 24f)
        private val TEA_GAZEBO_Z = floatArrayOf(11f, -1f)
        private val BIKE_MOTO_ATV_STYLES = setOf("BIKE", "SCOOTER", "MOTO", "ATV")
        private val BIKE_MOTO_STYLES = setOf("BIKE", "SCOOTER", "MOTO")
        private val TOTAL_BUYABLE_VEHICLES = VehicleType.entries.count { it != VehicleType.NONE }
        private val BIO_LIVE_PANELS = setOf(
            ActivePanel.HABITAT_DETAIL,
            ActivePanel.AQUA_CHEM,
            ActivePanel.VET_CLINIC,
            ActivePanel.STAFF_UPGRADES
        )

        fun countUrgentCare(habitats: List<HabitatEntity>): Int {
            var count = 0
            for (h in habitats) {
                val urgent = if (h.type.isAquatic) {
                    h.ammonia > 0.35f || h.nitrite > 0.25f || h.algaeLevel > 60f || h.oxygen < 55f
                } else {
                    h.foodLevel < 30f || h.waterFreshness < 30f || h.cleanliness < 35f
                }
                if (urgent) count++
            }
            return count
        }

        fun countVetAlerts(creatures: List<CreatureEntity>): Int {
            var count = 0
            for (c in creatures) {
                if (c.disease != DiseaseType.NONE || c.unfedHours >= 20f || c.health < 85f) count++
            }
            return count
        }
    }
}
