package com.example.game.model

// =========================================================================
// 1. MULTI-STAGE SKILL-BASED FISHING MODELS
// =========================================================================

enum class FishingBaitType(
    val title: String,
    val costGold: Int,
    val biteSpeedMul: Float,
    val rarityBonus: Float,
    val description: String
) {
    BREAD_DOUGH("Ekmek Hamuru", 0, 1.0f, 0.0f, "Ücretsiz klasik kıyı yemi."),
    EARTHWORM("Canlı Solucan", 18, 1.25f, 0.22f, "Orta boy kıyı ve resif balıklarını çeker."),
    SHRIMP_LURE("Karides Takımı", 45, 1.42f, 0.48f, "Nadir lüfer, orfoz ve kılıçbalığı ilgisini artırır."),
    GLOW_JIG("Fosforlu Kalamar", 95, 1.55f, 0.78f, "Derin kanal trofeleri ve dev balıklar için parlar."),
    GOLDEN_SPOON("Altın Kaşık Yem", 180, 1.72f, 1.15f, "Efsanevi dev balık & antik deniz hazinesi şansı!")
}

enum class FishingHotspot(
    val title: String,
    val depthLabel: String,
    val difficultyMul: Float,
    val weightBonusMul: Float,
    val fishPool: List<String>
) {
    PIER_SHALLOWS(
        title = "İskele Sığlığı",
        depthLabel = "3-6 m • Sakin Akıntı",
        difficultyMul = 0.85f,
        weightBonusMul = 1.0f,
        fishPool = listOf("guppy", "goldfish", "clownfish", "royal_gramma", "blue_tang", "koi")
    ),
    CORAL_DROPOFF(
        title = "Mercan Kayalığı",
        depthLabel = "10-18 m • Orta Dalga",
        difficultyMul = 1.12f,
        weightBonusMul = 1.38f,
        fishPool = listOf("clownfish", "mandarin", "discus", "angelfish", "flowerhorn", "axolotl")
    ),
    DEEP_CHANNEL(
        title = "Açık Mavi Kanal",
        depthLabel = "25-45 m • Güçlü Akıntı",
        difficultyMul = 1.40f,
        weightBonusMul = 1.95f,
        fishPool = listOf("koi", "arowana", "flowerhorn", "discus", "mandarin", "clownfish")
    )
}

enum class FishingPhase {
    IDLE_SETUP,
    WAITING_BITE,
    BITE_STRIKE_WINDOW,
    REEL_FIGHT,
    CAUGHT_RESULT
}

data class CaughtFishSummary(
    val speciesId: String,
    val speciesName: String,
    val weightKg: Float,
    val lengthCm: Int,
    val trophyGrade: String,
    val sellGold: Int,
    val isRecord: Boolean,
    val canKeepInTank: Boolean
)

data class FishingSessionState(
    val phase: FishingPhase = FishingPhase.IDLE_SETUP,
    val selectedBait: FishingBaitType = FishingBaitType.BREAD_DOUGH,
    val selectedHotspot: FishingHotspot = FishingHotspot.PIER_SHALLOWS,
    val castPower: Float = 0.65f,
    val waitTimerSec: Float = 0f,
    val biteDurationSec: Float = 0f,
    val hookWindowSec: Float = 0f,
    val fishDistanceM: Float = 24f,
    val totalCastM: Float = 24f,
    val lineTension: Float = 0.30f,
    val fishPullForce: Float = 0.45f,
    val fishSurgeTimerSec: Float = 0f,
    val fishIsSurging: Boolean = false,
    val fishStamina: Float = 1f,
    val targetSpeciesId: String = "koi",
    val lastCatch: CaughtFishSummary? = null,
    val totalCaughtCount: Int = 0,
    val bestWeightKg: Float = 0f
)

// =========================================================================
// 2. EXPANDED POLICE STATION: PATROLS, CCTV EVIDENCE & RANKS
// =========================================================================

enum class PoliceRankTier(val title: String, val minPoints: Int, val bonusPct: Int) {
    CITIZEN("Duyarlı Vatandaş", 0, 0),
    HONORARY_WATCH("Fahri Bekçi", 40, 10),
    DEPUTY_INSPECTOR("Fahri Komiser", 120, 22),
    CHIEF_INSPECTOR("Başkomiser", 260, 35),
    COMMISSIONER("Emniyet Müfettişi", 500, 50);

    companion object {
        fun forPoints(pts: Int): PoliceRankTier =
            entries.lastOrNull { pts >= it.minPoints } ?: CITIZEN
    }
}

data class PolicePatrolMissionDef(
    val id: String,
    val title: String,
    val district: String,
    val rewardGold: Int,
    val policePoints: Int,
    val durationSec: Int,
    val description: String
)

data class CctvSuspectCase(
    val id: String,
    val cameraZone: String,
    val timestampLabel: String,
    val stolenValueGold: Int,
    val trueCoatColor: String,
    val truePlatePrefix: String,
    val trueEscapeRoute: String,
    val hintText: String
)

object PoliceAndBankCatalog {

    val patrolMissions: List<PolicePatrolMissionDef> = listOf(
        PolicePatrolMissionDef(
            id = "patrol_pier",
            title = "Sahil İskelesi Gece Devriyesi",
            district = "Sahil & İskele",
            rewardGold = 180,
            policePoints = 20,
            durationSec = 10,
            description = "İskele çevresinde kaçak tekne ve şüpheli hareketliliği denetle."
        ),
        PolicePatrolMissionDef(
            id = "patrol_bank",
            title = "Şehir Bankası Zırhlı Eskort",
            district = "Finans Bulvarı",
            rewardGold = 310,
            policePoints = 32,
            durationSec = 14,
            description = "Para nakil konvoyuna banka önünden merkeze kadar eşlik et."
        ),
        PolicePatrolMissionDef(
            id = "patrol_radar",
            title = "Bulvar Hız & Kırmızı Işık Radarı",
            district = "Sahil Bulvarı",
            rewardGold = 240,
            policePoints = 26,
            durationSec = 12,
            description = "Trafik kurallarını ihlal eden sürücüleri tespit et."
        ),
        PolicePatrolMissionDef(
            id = "patrol_port",
            title = "Liman Gümrük Konteyner Kontrolü",
            district = "Ticaret Limanı",
            rewardGold = 420,
            policePoints = 45,
            durationSec = 16,
            description = "Gümrükten geçen egzotik canlı kasalarının belgelerini onayla."
        )
    )

    val cctvTemplates: List<CctvSuspectCase> = listOf(
        CctvSuspectCase(
            id = "cctv_cam1",
            cameraZone = "Kamera-02 • Dükkan Önü",
            timestampLabel = "21:42",
            stolenValueGold = 260,
            trueCoatColor = "Siyah Mont",
            truePlatePrefix = "34-KRS",
            trueEscapeRoute = "Doğu Limanı",
            hintText = "Kayıt: Karanlık yansıma, siyah kapüşonlu şahıs 34-KRS plakalı araca binip liman yönüne sürdü."
        ),
        CctvSuspectCase(
            id = "cctv_cam2",
            cameraZone = "Kamera-07 • Banka Kavşağı",
            timestampLabel = "14:15",
            stolenValueGold = 380,
            trueCoatColor = "Kırmızı Ceket",
            truePlatePrefix = "06-VLT",
            trueEscapeRoute = "Kuzey Bulvarı",
            hintText = "Kayıt: Parlak kırmızı ceketli şüpheli, 06-VLT plakalı sedanla kuzey bulvarına döndü."
        ),
        CctvSuspectCase(
            id = "cctv_cam3",
            cameraZone = "Kamera-11 • Veteriner Sokağı",
            timestampLabel = "03:08",
            stolenValueGold = 320,
            trueCoatColor = "Lacivert Parka",
            truePlatePrefix = "35-MRN",
            trueEscapeRoute = "Batı Garajı",
            hintText = "Kayıt: Lacivert parkalı zanlı 35-MRN plakalı kamyonetle batı garajına kaçtı."
        )
    )
}

// =========================================================================
// 3. PERSISTENT EXTRA SIMULATION STATE (Bank, Police, Fishing, Cutscenes)
// =========================================================================

data class ExtraSimState(
    val creditScore: Int = 620,
    val termDepositPrincipal: Int = 0,
    val termDepositMaturityDay: Int = 0,
    val termDepositBonusPct: Int = 0,
    val safeDepositGold: Int = 0,
    val hasInsurancePolicy: Boolean = false,
    val policePoints: Int = 0,
    val patrolsCompleted: Int = 0,
    val cctvSolvedCount: Int = 0,
    val impoundedVehicle: String = "",
    val bestFishWeightKg: Float = 0f,
    val bestFishName: String = "",
    val seenCutscenesCsv: String = ""
)

object ExtraSimCodec {
    fun encode(s: ExtraSimState): String = buildString {
        append(s.creditScore).append('|')
        append(s.termDepositPrincipal).append('|')
        append(s.termDepositMaturityDay).append('|')
        append(s.termDepositBonusPct).append('|')
        append(s.safeDepositGold).append('|')
        append(if (s.hasInsurancePolicy) 1 else 0).append('|')
        append(s.policePoints).append('|')
        append(s.patrolsCompleted).append('|')
        append(s.cctvSolvedCount).append('|')
        append(s.impoundedVehicle.replace('|', ' ')).append('|')
        append(((s.bestFishWeightKg * 100f).toInt())).append('|')
        append(s.bestFishName.replace('|', ' ')).append('|')
        append(s.seenCutscenesCsv.replace('|', ' '))
    }

    fun decode(raw: String): ExtraSimState {
        if (raw.isBlank()) return ExtraSimState()
        val p = raw.split('|')
        return ExtraSimState(
            creditScore = p.getOrNull(0)?.toIntOrNull()?.coerceIn(300, 900) ?: 620,
            termDepositPrincipal = p.getOrNull(1)?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            termDepositMaturityDay = p.getOrNull(2)?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            termDepositBonusPct = p.getOrNull(3)?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            safeDepositGold = p.getOrNull(4)?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            hasInsurancePolicy = p.getOrNull(5) == "1",
            policePoints = p.getOrNull(6)?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            patrolsCompleted = p.getOrNull(7)?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            cctvSolvedCount = p.getOrNull(8)?.toIntOrNull()?.coerceAtLeast(0) ?: 0,
            impoundedVehicle = p.getOrNull(9) ?: "",
            bestFishWeightKg = (p.getOrNull(10)?.toIntOrNull() ?: 0) / 100f,
            bestFishName = p.getOrNull(11) ?: "",
            seenCutscenesCsv = p.getOrNull(12) ?: ""
        )
    }
}
