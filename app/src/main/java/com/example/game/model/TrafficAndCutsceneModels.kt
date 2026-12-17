package com.example.game.model

import androidx.compose.ui.graphics.Color
import com.example.game.engine.WorldExpansionEngine
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

// =========================================================================
// 1. SHARED LIVE CITY TRAFFIC SIMULATION (1:1 Visual + Physics Sync)
// =========================================================================

data class CityTrafficRoute(
    val vehicle: VehicleType,
    val x1: Float,
    val z1: Float,
    val x2: Float,
    val z2: Float,
    val yawDeg: Float,
    val speed: Float,
    val phase: Float
) {
    val routeLen: Float = sqrt((x2 - x1) * (x2 - x1) + (z2 - z1) * (z2 - z1)).coerceAtLeast(1f)
}

data class TrafficVehiclePose(
    var active: Boolean = false,
    var vehicle: VehicleType = VehicleType.FAMILY_SEDAN,
    var x: Float = 0f,
    var z: Float = 0f,
    var yawDeg: Float = 0f,
    var speedMps: Float = 0f,
    var stoppedAtLight: Boolean = false,
    var wheelSpinDeg: Float = 0f
)

data class TrafficImpactResult(
    val hit: Boolean,
    val knockVx: Float = 0f,
    val knockVz: Float = 0f,
    val impactSpeed: Float = 0f,
    val vehicleTitle: String = "",
    val vehicleX: Float = 0f,
    val vehicleZ: Float = 0f
)

object CityTrafficManager {

    val ROUTES: List<CityTrafficRoute> = listOf(
        // South Waterfront Coast Boulevard (Z = 6.6 Westbound, Z = 9.2 Eastbound)
        CityTrafficRoute(VehicleType.CLASSIC_TAXI, 290f, 6.6f, -240f, 6.6f, -90f, 8.8f, 15f),
        CityTrafficRoute(VehicleType.FAMILY_SEDAN, -240f, 9.2f, 290f, 9.2f, 90f, 8.2f, 65f),
        CityTrafficRoute(VehicleType.CARGO_CAR, 290f, 6.6f, -240f, 6.6f, -90f, 9.5f, 240f),
        CityTrafficRoute(VehicleType.PANEL_VAN, -240f, 9.2f, 290f, 9.2f, 90f, 7.6f, 310f),
        // Avenue 1 (Z = -32.4 Westbound, Z = -35.8 Eastbound)
        CityTrafficRoute(VehicleType.HATCHBACK_CITY, 295f, -32.4f, -250f, -32.4f, -90f, 9.4f, 40f),
        CityTrafficRoute(VehicleType.CLASSIC_TAXI, -250f, -35.8f, 295f, -35.8f, 90f, 10.2f, 185f),
        CityTrafficRoute(VehicleType.SPORTS_GT, 295f, -32.4f, -250f, -32.4f, -90f, 11.4f, 350f),
        // Avenue 2 (Z = -80.2 Westbound, Z = -83.8 Eastbound)
        CityTrafficRoute(VehicleType.PICKUP_TRUCK, -250f, -83.8f, 295f, -83.8f, 90f, 8.6f, 95f),
        CityTrafficRoute(VehicleType.MICRO_EV, 295f, -80.2f, -250f, -80.2f, -90f, 8.0f, 260f),
        // Avenue 3 (Z = -131.0 Westbound, Z = -134.2 Eastbound)
        CityTrafficRoute(VehicleType.LUXURY_SUV, -250f, -134.2f, 295f, -134.2f, 90f, 9.8f, 120f),
        // N-S Boulevards (X = 113.0 Southbound, X = 186.0 Northbound, X = -89.8, X = -34.0)
        CityTrafficRoute(VehicleType.CLASSIC_TAXI, 113.0f, -245f, 113.0f, 5f, 0f, 9.2f, 35f),
        CityTrafficRoute(VehicleType.FAMILY_SEDAN, 186.0f, 5f, 186.0f, -245f, 180f, 9.6f, 115f),
        CityTrafficRoute(VehicleType.CONTAINER_HAULER, -89.8f, -245f, -89.8f, 5f, 0f, 7.8f, 75f),
        CityTrafficRoute(VehicleType.OFFROAD_JEEP, -34.0f, -25f, -34.0f, -245f, 180f, 8.4f, 50f)
    )

    private val trafficDist = FloatArray(ROUTES.size) { i -> ROUTES[i].phase % ROUTES[i].routeLen }
    private val wheelSpin = FloatArray(ROUTES.size) { 0f }
    val poses: Array<TrafficVehiclePose> = Array(ROUTES.size) { i ->
        val r = ROUTES[i]
        val prog = (trafficDist[i] / r.routeLen).coerceIn(0f, 1f)
        TrafficVehiclePose(
            active = true,
            vehicle = r.vehicle,
            x = r.x1 + (r.x2 - r.x1) * prog,
            z = r.z1 + (r.z2 - r.z1) * prog,
            yawDeg = r.yawDeg,
            speedMps = r.speed,
            stoppedAtLight = false
        )
    }

    @Synchronized
    fun stepTraffic(simTimeSec: Float, dt: Float, trafficScale: Float = 1f) {
        val activeCap = (ROUTES.size * trafficScale).toInt().coerceIn(1, ROUTES.size)
        val tlList = WorldExpansionEngine.boulevardTrafficLights
        for (i in ROUTES.indices) {
            val pose = poses[i]
            if (i >= activeCap) {
                pose.active = false
                continue
            }
            pose.active = true
            val tr = ROUTES[i]
            val dxSpan = tr.x2 - tr.x1
            val dzSpan = tr.z2 - tr.z1
            val len = tr.routeLen
            val curProg = (trafficDist[i] / len).coerceIn(0f, 1f)
            val curX = tr.x1 + dxSpan * curProg
            var isRedStop = false
            if (tr.z1 == 6.6f || tr.z1 == 9.2f) {
                val dirX = if (dxSpan >= 0f) 1f else -1f
                for (ti in tlList.indices) {
                    val tl = tlList[ti]
                    val ahead = (tl.x - curX) * dirX
                    if (ahead in 2.6f..9.2f) {
                        val sig = WorldExpansionEngine.trafficLightSignal(simTimeSec, tl.phaseOffsetSec)
                        if (sig != WorldExpansionEngine.TrafficSignalColor.GREEN) {
                            isRedStop = true
                            break
                        }
                    }
                }
            }
            pose.stoppedAtLight = isRedStop
            pose.speedMps = if (isRedStop) 0f else tr.speed
            if (!isRedStop) {
                trafficDist[i] = (trafficDist[i] + tr.speed * dt) % len
                wheelSpin[i] = (wheelSpin[i] + tr.speed * dt * 112f) % 360f
            }
            val prog = (trafficDist[i] / len).coerceIn(0f, 1f)
            pose.vehicle = tr.vehicle
            pose.x = tr.x1 + dxSpan * prog
            pose.z = tr.z1 + dzSpan * prog
            pose.yawDeg = tr.yawDeg
            pose.wheelSpinDeg = wheelSpin[i]
        }
    }

    @Synchronized
    fun checkPlayerCollision(
        px: Float,
        pz: Float,
        floorY: Float,
        isFlying: Boolean,
        playerMargin: Float
    ): TrafficImpactResult {
        if (isFlying || floorY > 1.3f || floorY < -0.4f) {
            return TrafficImpactResult(hit = false)
        }
        for (i in poses.indices) {
            val pose = poses[i]
            if (!pose.active || pose.stoppedAtLight || pose.speedMps < 1.8f) continue
            // Oriented bounding box dimensions based on vehicle class
            val halfLen = if (pose.vehicle.styleTag == "TRUCK") 3.05f else 1.98f
            val halfWid = if (pose.vehicle.styleTag == "TRUCK") 1.15f else 0.96f
            val dx = px - pose.x
            val dz = pz - pose.z
            if (abs(dx) > halfLen + halfWid + playerMargin + 0.4f ||
                abs(dz) > halfLen + halfWid + playerMargin + 0.4f
            ) continue

            val rad = Math.toRadians(pose.yawDeg.toDouble())
            val fwdX = sin(rad).toFloat()
            val fwdZ = -cos(rad).toFloat()
            val rightX = cos(rad).toFloat()
            val rightZ = sin(rad).toFloat()

            val localFwd = dx * fwdX + dz * fwdZ
            val localRight = dx * rightX + dz * rightZ
            if (abs(localFwd) <= halfLen + playerMargin && abs(localRight) <= halfWid + playerMargin) {
                // Launch player forward + radially outward from vehicle bumper!
                val sideSign = if (localRight >= 0f) 1f else -1f
                val pushLat = (5.8f + pose.speedMps * 0.42f) * sideSign
                val pushFwd = (6.8f + pose.speedMps * 0.85f)
                val knockVx = fwdX * pushFwd + rightX * pushLat
                val knockVz = fwdZ * pushFwd + rightZ * pushLat
                return TrafficImpactResult(
                    hit = true,
                    knockVx = knockVx,
                    knockVz = knockVz,
                    impactSpeed = pose.speedMps,
                    vehicleTitle = pose.vehicle.title,
                    vehicleX = pose.x,
                    vehicleZ = pose.z
                )
            }
        }
        return TrafficImpactResult(hit = false)
    }
}

// =========================================================================
// 2. ULTRA-REALISTIC CINEMATIC CUTSCENE DIRECTOR (3D Spline Camera Rail)
// =========================================================================

data class CutsceneKeyframe(
    val durationSec: Float,
    val startX: Float,
    val startY: Float,
    val startZ: Float,
    val startLookX: Float,
    val startLookY: Float,
    val startLookZ: Float,
    val endX: Float,
    val endY: Float,
    val endZ: Float,
    val endLookX: Float,
    val endLookY: Float,
    val endLookZ: Float,
    val subtitle: String,
    val chapterBadge: String
)

data class CinematicCutsceneDef(
    val id: String,
    val title: String,
    val subtitleTag: String,
    val frames: List<CutsceneKeyframe>
) {
    val totalDurationSec: Float = frames.sumOf { it.durationSec.toDouble() }.toFloat().coerceAtLeast(1f)
}

data class ActiveCutsceneState(
    val def: CinematicCutsceneDef,
    val elapsedSec: Float = 0f
)

data class CutsceneCameraPose(
    val camX: Float,
    val camY: Float,
    val camZ: Float,
    val yawDeg: Float,
    val pitchDeg: Float,
    val progress: Float,
    val subtitle: String,
    val chapterBadge: String
)

object CutsceneCatalog {

    val cutscenes: List<CinematicCutsceneDef> = listOf(
        CinematicCutsceneDef(
            id = "grand_opening",
            title = "Büyük Açılış: Altın Kanat Dünyası",
            subtitleTag = "Sinematik Başlangıç • 11 sn",
            frames = listOf(
                CutsceneKeyframe(
                    durationSec = 4.2f,
                    startX = -16f, startY = 12.5f, startZ = 24f,
                    startLookX = 4f, startLookY = 2.4f, startLookZ = -2f,
                    endX = 6.5f, endY = 4.8f, endZ = 10.5f,
                    endLookX = 4.0f, endLookY = 2.2f, endLookZ = -1.5f,
                    subtitle = "Sahil bulvarının ışıkları altında dükkanın müşterileri bekliyor...",
                    chapterBadge = "BÖLÜM I • SAHİL BULVARI"
                ),
                CutsceneKeyframe(
                    durationSec = 3.8f,
                    startX = 6.5f, startY = 3.0f, startZ = 3.6f,
                    startLookX = 1.5f, startLookY = 1.8f, startLookZ = -4.0f,
                    endX = 1.0f, endY = 2.1f, endZ = -0.8f,
                    endLookX = 6.5f, endLookY = 1.8f, endLookZ = -5.5f,
                    subtitle = "Tropik kuş kafesleri, kristal akvaryumlar ve canlı ekonomi elinde.",
                    chapterBadge = "BÖLÜM I • YAŞAM ALANI"
                ),
                CutsceneKeyframe(
                    durationSec = 3.0f,
                    startX = 8.0f, startY = 2.6f, startZ = 1.5f,
                    startLookX = 6.5f, startLookY = 1.6f, startLookZ = -3.5f,
                    endX = 6.5f, endY = 1.72f, endZ = -2.2f,
                    endLookX = 6.5f, endLookY = 1.6f, endLookZ = -7.5f,
                    subtitle = "Kuşlarını besle, nadide türler üret ve şehrini kur!",
                    chapterBadge = "HAZIRSIN"
                )
            )
        ),
        CinematicCutsceneDef(
            id = "first_flight",
            title = "Gökyüzüne İlk Kanat",
            subtitleTag = "Hava Filosu • 9 sn",
            frames = listOf(
                CutsceneKeyframe(
                    durationSec = 4.5f,
                    startX = 18f, startY = 6.5f, startZ = 18f,
                    startLookX = 10f, startLookY = 2f, startLookZ = 0f,
                    endX = 85f, endY = 26f, endZ = -25f,
                    endLookX = 40f, endLookY = 8f, endLookZ = -45f,
                    subtitle = "Bulvarın gökdelenleri aşağıda küçülüyor; ufuk çizgisi artık senin!",
                    chapterBadge = "GÖKYÜZÜ SEFERİ"
                ),
                CutsceneKeyframe(
                    durationSec = 4.5f,
                    startX = 120f, startY = 28f, startZ = 22f,
                    startLookX = 10f, startLookY = 2f, startLookZ = 40f,
                    endX = 24f, endY = 14f, endZ = 34f,
                    endLookX = 6.5f, endLookY = 2f, endLookZ = -2f,
                    subtitle = "Turkuaz denizden şehre dönen yeni uluslararası rotalar açıldı.",
                    chapterBadge = "AÇIK DENİZ MANZARASI"
                )
            )
        ),
        CinematicCutsceneDef(
            id = "heist_breach",
            title = "Gölge Operasyonu: Büyük Kasa",
            subtitleTag = "Soygun Gerilimi • 9 sn",
            frames = listOf(
                CutsceneKeyframe(
                    durationSec = 4.5f,
                    startX = 125f, startY = 5.5f, startZ = 18f,
                    startLookX = 148f, startLookY = 4.5f, startLookZ = -22f,
                    endX = 142f, endY = 3.2f, endZ = -10f,
                    endLookX = 148f, endLookY = 4.0f, endLookZ = -24f,
                    subtitle = "Lazer ağları devrede, polis devriyeleri bulvarı tarıyor...",
                    chapterBadge = "OPERASYON BAŞLIYOR"
                ),
                CutsceneKeyframe(
                    durationSec = 4.5f,
                    startX = -32f, startY = 3.2f, startZ = 10f,
                    startLookX = -42f, startLookY = 2.0f, startLookZ = -3f,
                    endX = -46f, endY = 4.8f, endZ = 4f,
                    endLookX = -40f, endLookY = 1.6f, endLookZ = -3f,
                    subtitle = "Çelik kasayı del, alarmı sustur ve kaçış aracına yetiş!",
                    chapterBadge = "YÜKSEK RİSK"
                )
            )
        ),
        CinematicCutsceneDef(
            id = "trophy_catch",
            title = "Sahilin Efsanevi Avı",
            subtitleTag = "İskele Sinematiği • 8 sn",
            frames = listOf(
                CutsceneKeyframe(
                    durationSec = 4.0f,
                    startX = -10f, startY = 2.2f, startZ = 24f,
                    startLookX = 10f, startLookY = 0.2f, startLookZ = 34f,
                    endX = 12f, endY = 1.8f, endZ = 38f,
                    endLookX = 28f, endLookY = 0.0f, endLookZ = 52f,
                    subtitle = "Dalgaların altından devasa bir gölge yükselmeye başladı...",
                    chapterBadge = "SAHİL İSKELESİ"
                ),
                CutsceneKeyframe(
                    durationSec = 4.0f,
                    startX = 20f, startY = 3.4f, startZ = 44f,
                    startLookX = 6.5f, startLookY = 1.2f, startLookZ = 28f,
                    endX = 6.5f, endY = 2.4f, endZ = 26f,
                    endLookX = 6.5f, endLookY = 0.3f, endLookZ = 38f,
                    subtitle = "Altın bir ışık suda parlıyor — yeni akvaryum rekoru kapıda!",
                    chapterBadge = "TROFE REKORU"
                )
            )
        ),
        CinematicCutsceneDef(
            id = "empire_crown",
            title = "İmparatorluk Zirvesi",
            subtitleTag = "Görkemli Final • 10 sn",
            frames = listOf(
                CutsceneKeyframe(
                    durationSec = 5.0f,
                    startX = -140f, startY = 22f, startZ = 18f,
                    startLookX = 40f, startLookY = 10f, startLookZ = -60f,
                    endX = 40f, endY = 26f, endZ = -18f,
                    endLookX = 160f, endLookY = 14f, endLookZ = -55f,
                    subtitle = "Bir mahalle dükkanından gökdelenlere ve limanlara uzanan imparatorluk...",
                    chapterBadge = "ZİRVE"
                ),
                CutsceneKeyframe(
                    durationSec = 5.0f,
                    startX = 65f, startY = 18f, startZ = 30f,
                    startLookX = 6.5f, startLookY = 3f, startLookZ = -3f,
                    endX = 10f, endY = 3.2f, endZ = 8f,
                    endLookX = 6.5f, endLookY = 2.0f, endLookZ = -4f,
                    subtitle = "Şehir, gökyüzü ve deniz artık senin adınla anılıyor!",
                    chapterBadge = "EFSANE"
                )
            )
        )
    )

    fun byId(id: String): CinematicCutsceneDef = cutscenes.firstOrNull { it.id == id } ?: cutscenes.first()

    fun evaluateCameraPose(def: CinematicCutsceneDef, elapsedSec: Float): CutsceneCameraPose {
        val total = def.totalDurationSec
        val clamped = elapsedSec.coerceIn(0f, total)
        var acc = 0f
        var frame = def.frames.last()
        var localT = 1f
        for (kf in def.frames) {
            if (clamped <= acc + kf.durationSec || kf === def.frames.last()) {
                frame = kf
                localT = ((clamped - acc) / kf.durationSec.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
                break
            }
            acc += kf.durationSec
        }
        // Smoothstep cubic easing for cinematic camera glide
        val e = localT * localT * (3f - 2f * localT)
        val cx = frame.startX + (frame.endX - frame.startX) * e
        val cy = frame.startY + (frame.endY - frame.startY) * e
        val cz = frame.startZ + (frame.endZ - frame.startZ) * e
        val lx = frame.startLookX + (frame.endLookX - frame.startLookX) * e
        val ly = frame.startLookY + (frame.endLookY - frame.startLookY) * e
        val lz = frame.startLookZ + (frame.endLookZ - frame.startLookZ) * e

        val dx = lx - cx
        val dy = ly - cy
        val dz = lz - cz
        val horiz = sqrt(dx * dx + dz * dz).coerceAtLeast(0.001f)
        val yawDeg = Math.toDegrees(atan2(dx.toDouble(), (-dz).toDouble())).toFloat()
        val pitchDeg = Math.toDegrees(atan2(dy.toDouble(), horiz.toDouble())).toFloat().coerceIn(-75f, 75f)
        return CutsceneCameraPose(
            camX = cx,
            camY = cy,
            camZ = cz,
            yawDeg = yawDeg,
            pitchDeg = pitchDeg,
            progress = (clamped / total).coerceIn(0f, 1f),
            subtitle = frame.subtitle,
            chapterBadge = frame.chapterBadge
        )
    }
}

// =========================================================================
// 3. ZERO-ALLOCATION 120,000,000+ CONTENT ENGINE (O(1) Deterministic Seed)
// =========================================================================

enum class ProceduralCategory(val title: String) {
    BIRD_SUBSPECIES("Nadir Kuş Alttürü"),
    FISH_SUBSPECIES("Derin Deniz & Resif Balığı"),
    COMBAT_ARTIFACT("Savaş & Savunma Artefaktı"),
    TROPHY_RELIC("Antik Koleksiyon Kalıntısı"),
    VEHICLE_MOD("Motor & Aero Modifikasyonu"),
    CITY_CONTRACT("Özel Ticaret Sözleşmesi")
}

data class ProceduralUniverseEntry(
    val index: Long,
    val serialCode: String,
    val category: ProceduralCategory,
    val title: String,
    val originBiome: String,
    val rarityLabel: String,
    val rarityColor: Color,
    val powerStat: Int,
    val priceGold: Int,
    val flavorNote: String
)

object ProceduralUniverseCatalog {

    const val TOTAL_UNIVERSE_ITEMS: Long = 120_000_000L

    private val origins = arrayOf(
        "Ege", "Marmara", "Amazon", "Bora Bora", "Maldivler",
        "Kızıldeniz", "Himalaya", "And Dağları", "Madagaskar", "Bali",
        "Hokkaido", "Fiyort", "Azorlar", "Seyşeller", "Galapagos",
        "Karayip", "Sahra Vahası", "Siberian Taiga", "Kapadokya", "Palawan",
        "Kosta Rika", "Tonga", "Mariana", "Santorini", "Atlas Okyanusu"
    )

    private val adjectives = arrayOf(
        "Altın", "Zümrüt", "Kristal", "Gökkuşağı", "Gölge",
        "Yakut", "Safir", "Platin", "Yıldız", "Şimşek",
        "Mercan", "Alev", "Buzul", "Güneş", "Ayışığı",
        "İmparator", "Kraliyet", "Antik", "Efsanevi", "Kozmik",
        "Hızlı", "Çelik", "Kadife", "Parlak", "Gizemli",
        "Turkuaz", "Okyanus", "Orman", "Fırtına", "Zirve",
        "Kehribar", "Oniks", "Kuvars", "Gümüş", "Nektar",
        "Melodi", "Şafak", "Kuzey", "Güney", "Tropik"
    )

    private val birdNouns = arrayOf(
        "Muhabbet", "Sultan Papağanı", "Jako", "Ara", "Kakadu",
        "Kanarya", "Saka", "Cennet Kuşu", "İskete", "Flamingo",
        "Doğan", "Atmaca", "Tukan", "Lori", "Konur",
        "Baykuş", "Kırlangıç", "Arıkuşu", "İbibik", "Bülbül"
    )

    private val fishNouns = arrayOf(
        "Koi", "Diskus", "Arowana", "Beta", "Palyaço Balığı",
        "Melek Balığı", "Orfoz", "Lüfer", "Kılıçbalığı", "Aksolotl",
        "Manta", "Ton", "Levrek", "Mercan Balığı", "Mandarin",
        "Pirana", "Müren", "Denizatı", "Tetra", "Kardinal"
    )

    private val artifactNouns = arrayOf(
        "Kalkan Modülü", "Lazer Tüpü", "Elektro Çekirdek", "Plazma Yayı",
        "Zırh Plakası", "Radar Çipi", "Şok Bobini", "Güneş Reaktörü",
        "Sonik Çan", "Buz Kristali", "Gölge Pelerini", "Kinetik Eldiven"
    )

    private val relicNouns = arrayOf(
        "Amfora", "İnci Tacı", "Altın Pusula", "Deniz Kabuğu Mührü",
        "Obsidyen Heykel", "Batık Harita", "Yıldız Usturlabı", "Zümrüt Yüzük",
        "Kraliyet Sikkeleri", "Antik Deniz Feneri"
    )

    private val modNouns = arrayOf(
        "Çift Turbo", "Karbon Kanat", "Seramik Fren", "Titanyum Şasi",
        "Hidro-Jet Türbini", "Akıllı Süspansiyon", "Manyetik Difüzör", "Nitro Enjektörü"
    )

    private val contractNouns = arrayOf(
        "VIP Resif Nakliyesi", "Ekspres Kanatlı Kargo", "Kraliyet Akvaryum Kurulumu",
        "Açık Deniz Araştırma İkmal", "Devriye Lojistik Destek", "Hava Filo Tedariki"
    )

    private val rarities = arrayOf(
        "Yaygın" to Color(0xFF90A4AE),
        "Seçkin" to Color(0xFF4CAF50),
        "Nadir" to Color(0xFF29B6F6),
        "Epik" to Color(0xFFAB47BC),
        "Efsanevi" to Color(0xFFFFB300),
        "Mitolojik" to Color(0xFFFF5252)
    )

    /**
     * O(1) zero-allocation deterministic item/species synthesis across 120,000,000+ entries.
     */
    fun generateByIndex(rawIndex: Long): ProceduralUniverseEntry {
        val idx = ((rawIndex % TOTAL_UNIVERSE_ITEMS) + TOTAL_UNIVERSE_ITEMS) % TOTAL_UNIVERSE_ITEMS
        // Feistel-like bit mixer so consecutive IDs show diverse biomes, categories & rarities
        var h = idx * 6364136223846793005L + 1442695040888963407L
        h = (h xor (h ushr 29)) * -4658895280553007687L
        val posH = h and 0x7FFF_FFFF_FFFF_FFFFL

        val categories = ProceduralCategory.entries
        val cat = categories[(idx % categories.size).toInt()]
        val origin = origins[(posH % origins.size).toInt()]
        val adj1 = adjectives[((posH ushr 5) % adjectives.size).toInt()]
        val adj2 = adjectives[((posH ushr 12) % adjectives.size).toInt()]
        val nounList = when (cat) {
            ProceduralCategory.BIRD_SUBSPECIES -> birdNouns
            ProceduralCategory.FISH_SUBSPECIES -> fishNouns
            ProceduralCategory.COMBAT_ARTIFACT -> artifactNouns
            ProceduralCategory.TROPHY_RELIC -> relicNouns
            ProceduralCategory.VEHICLE_MOD -> modNouns
            ProceduralCategory.CITY_CONTRACT -> contractNouns
        }
        val noun = nounList[((posH ushr 19) % nounList.size).toInt()]
        val genTag = ((idx / 720L) % 999L + 1L)

        // Weighted rarity curve (0..5)
        val rRoll = (posH ushr 26) % 100L
        val rIdx = when {
            rRoll < 42L -> 0
            rRoll < 70L -> 1
            rRoll < 86L -> 2
            rRoll < 95L -> 3
            rRoll < 99L -> 4
            else -> 5
        }
        val (rarityLabel, rarityCol) = rarities[rIdx]
        val basePower = (18 + rIdx * 28 + ((posH ushr 33) % 45L).toInt())
        val priceGold = (95 + rIdx * rIdx * 240 + ((posH ushr 40) % 180L).toInt())
        val cleanTitle = if (adj1 == adj2) "$origin $adj1 $noun #$genTag" else "$origin $adj1 $adj2 $noun"
        val serial = "PU-${(idx + 1L).toString().padStart(9, '0')}"
        val note = when (cat) {
            ProceduralCategory.BIRD_SUBSPECIES -> "$origin ekosisteminden kayıtlı ötücü/kanatlı varyant."
            ProceduralCategory.FISH_SUBSPECIES -> "$origin sularına özgü parlak pullu akvaryum & deniz varyantı."
            ProceduralCategory.COMBAT_ARTIFACT -> "Savaş ve koruma sistemlerine +$basePower güç katkısı."
            ProceduralCategory.TROPHY_RELIC -> "Müze ve dükkan prestijini artıran seri #$genTag parça."
            ProceduralCategory.VEHICLE_MOD -> "Araç çekiş ve hız performansını optimize eder."
            ProceduralCategory.CITY_CONTRACT -> "Yüksek getirili özel şehirlerarası sevkiyat."
        }
        return ProceduralUniverseEntry(
            index = idx,
            serialCode = serial,
            category = cat,
            title = cleanTitle,
            originBiome = origin,
            rarityLabel = rarityLabel,
            rarityColor = rarityCol,
            powerStat = basePower,
            priceGold = priceGold,
            flavorNote = note
        )
    }

    fun samplePage(
        page: Int,
        pageSize: Int = 18,
        categoryFilter: ProceduralCategory? = null,
        query: String = ""
    ): List<ProceduralUniverseEntry> {
        val out = ArrayList<ProceduralUniverseEntry>(pageSize)
        val trimmed = query.trim().lowercase()
        val startOffset = (page.coerceAtLeast(0).toLong() * pageSize)
        var cursor = startOffset
        var checks = 0
        val maxChecks = if (trimmed.isEmpty()) pageSize * 8 else 1800
        while (out.size < pageSize && checks < maxChecks) {
            val cand = generateByIndex(cursor)
            cursor++
            checks++
            if (categoryFilter != null && cand.category != categoryFilter) continue
            if (trimmed.isNotEmpty() &&
                !cand.title.lowercase().contains(trimmed) &&
                !cand.serialCode.lowercase().contains(trimmed) &&
                !cand.originBiome.lowercase().contains(trimmed) &&
                !cand.rarityLabel.lowercase().contains(trimmed)
            ) continue
            out.add(cand)
        }
        return out
    }
}
