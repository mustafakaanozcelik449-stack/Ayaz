package com.example.game.engine

import com.example.game.data.CreatureEntity
import com.example.game.data.HabitatEntity
import com.example.game.data.PlayerStateEntity
import com.example.game.model.ChainBranchState
import com.example.game.model.CityAndChainCatalog
import com.example.game.model.ContestDivisionDef
import com.example.game.model.ContestEntryResult
import com.example.game.model.CreatureKind
import com.example.game.model.DynamicWeatherType
import com.example.game.model.MegaContentCatalog
import com.example.game.model.SpeciesCatalog
import com.example.game.model.TurkeySeason
import com.example.game.model.WeatherPhysicsCatalog
import kotlin.math.roundToInt

data class LeagueRankEntry(
    val id: String,
    val name: String,
    val shopName: String,
    val cityName: String,
    val title: String,
    val netWorthGold: Int,
    val rating: Float,
    val isPlayer: Boolean
)

object WorldExpansionEngine {

    fun parseCsvSet(raw: String): Set<String> {
        if (raw.isBlank()) return emptySet()
        return raw.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet()
    }

    fun joinCsvSet(items: Set<String>): String =
        items.filter { it.isNotBlank() }.sorted().joinToString(",")

    fun comboKey(kind: CreatureKind, speciesId: String, morphOrVariantId: String): String =
        "${kind.name}:$speciesId:$morphOrVariantId"

    fun evaluateContest(
        division: ContestDivisionDef,
        creature: CreatureEntity,
        shopRating: Float
    ): ContestEntryResult {
        val rarityMul = if (creature.kind == CreatureKind.BIRD) {
            SpeciesCatalog.morphById(creature.morphOrVariantId).rarityMultiplier
        } else {
            SpeciesCatalog.variantById(creature.morphOrVariantId).rarityMultiplier
        }
        val wordsCount = creature.learnedWordsCsv
            .split(",")
            .count { it.isNotBlank() }

        val healthPts = (creature.health * 0.25f).roundToInt()
        val carePts = (creature.careScore * 0.22f).roundToInt()
        val bondPts = (creature.bond * 0.20f).roundToInt()
        val rarityPts = ((rarityMul - 1.0f).coerceAtLeast(0f) * 18f).roundToInt().coerceAtMost(28)
        val focusBonus = when {
            division.id.endsWith("_talk") -> (wordsCount * 6).coerceAtMost(24)
            division.id.endsWith("_song") -> ((creature.funScore + creature.social) * 0.09f).roundToInt()
            division.id.endsWith("_morph") -> ((rarityMul * 9f).roundToInt()).coerceAtMost(26)
            else -> ((creature.health + creature.careScore) * 0.08f).roundToInt()
        }
        val ratingPts = (shopRating * 3.0f).roundToInt()
        val diseasePenalty = if (creature.disease.name == "NONE") 0 else -18

        val totalScore = (healthPts + carePts + bondPts + rarityPts + focusBonus + ratingPts + diseasePenalty)
            .coerceIn(15, 130)

        val difficultyThreshold = 64 + (division.minLevel * 2).coerceAtMost(22)
        val placement = when {
            totalScore >= difficultyThreshold + 12 -> 1
            totalScore >= difficultyThreshold -> 2
            totalScore >= difficultyThreshold - 10 -> 3
            else -> 4
        }

        val rewardGold = when (placement) {
            1 -> division.firstPrizeGold
            2 -> (division.firstPrizeGold * 0.55f).roundToInt()
            3 -> (division.firstPrizeGold * 0.28f).roundToInt()
            else -> (division.entryFee * 0.40f).roundToInt()
        }
        val trophyId = if (placement == 1) division.trophyId else null
        val breakdown = "Sağlık +$healthPts • Bakım +$carePts • Bağ +$bondPts • Nadirlik +$rarityPts • Jüri +$focusBonus"

        return ContestEntryResult(
            divisionTitle = division.title,
            creatureName = creature.name,
            score = totalScore,
            placement = placement,
            rewardGold = rewardGold,
            trophyUnlocked = trophyId,
            breakdown = breakdown
        )
    }

    fun computePlayerNetWorth(
        player: PlayerStateEntity,
        habitats: List<HabitatEntity>,
        creatures: List<CreatureEntity>,
        branches: List<ChainBranchState>,
        trophiesCount: Int,
        relicsCount: Int
    ): Int {
        val habitatsVal = habitats.sumOf { it.type.price }
        val creaturesVal = creatures.sumOf { it.salePrice.coerceAtLeast(40) }
        val branchesVal = branches.sumOf { st ->
            val def = CityAndChainCatalog.branchById(st.id)
            (def?.purchasePrice ?: 500) + (st.level - 1) * 450 + st.totalWorkerCount * 220
        }
        val trophyVal = trophiesCount * 380 + relicsCount * 140
        val cityVal = player.gold + player.bankSavings - player.loanDebt
        return (cityVal + habitatsVal + creaturesVal + branchesVal + trophyVal).coerceAtLeast(0)
    }

    fun buildLeagueLeaderboard(
        player: PlayerStateEntity,
        habitats: List<HabitatEntity>,
        creatures: List<CreatureEntity>,
        branches: List<ChainBranchState>,
        trophiesCount: Int,
        relicsCount: Int,
        shopRating: Float
    ): List<LeagueRankEntry> {
        val playerCity = CityAndChainCatalog.cityById(player.currentCityId).name
        val playerWorth = computePlayerNetWorth(
            player = player,
            habitats = habitats,
            creatures = creatures,
            branches = branches,
            trophiesCount = trophiesCount,
            relicsCount = relicsCount
        )
        val playerEntry = LeagueRankEntry(
            id = "player",
            name = "Senin İmparatorluğun",
            shopName = "Kuş & Akva Dünyası (${branches.size + 1} Mağaza)",
            cityName = playerCity,
            title = "Seviye ${player.level} • ${trophiesCount} Kupa",
            netWorthGold = playerWorth,
            rating = shopRating,
            isPlayer = true
        )
        val rivalEntries = MegaContentCatalog.rivalTycoons.map { rival ->
            LeagueRankEntry(
                id = rival.id,
                name = rival.name,
                shopName = rival.shopName,
                cityName = CityAndChainCatalog.cityById(rival.cityId).name,
                title = rival.title,
                netWorthGold = rival.netWorthGold,
                rating = rival.shopRating,
                isPlayer = false
            )
        }
        return (rivalEntries + playerEntry).sortedByDescending { it.netWorthGold }
    }

    fun stepDynamicWeather(
        current: DynamicWeatherType,
        cityId: String,
        season: TurkeySeason,
        dayCount: Int,
        timeOfDay: Float
    ): DynamicWeatherType {
        val slot = (timeOfDay * 6f).toInt().coerceIn(0, 5)
        return WeatherPhysicsCatalog.pickNextWeather(
            cityId = cityId,
            season = season,
            seedStep = dayCount * 7 + slot
        )
    }

    enum class TrafficSignalColor { GREEN, YELLOW, RED }

    data class TrafficIntersectionLight(
        val x: Float,
        val z: Float,
        val phaseOffsetSec: Float
    )

    val boulevardTrafficLights: List<TrafficIntersectionLight> = listOf(
        TrafficIntersectionLight(x = -16.0f, z = 3.8f, phaseOffsetSec = 0f),
        TrafficIntersectionLight(x = 18.0f, z = 3.8f, phaseOffsetSec = 5.5f),
        TrafficIntersectionLight(x = 48.0f, z = 3.8f, phaseOffsetSec = 11.0f)
    )

    val coralDiveSpots: List<Pair<Float, Float>> = listOf(
        -8.0f to 44.0f,
        18.0f to 46.0f
    )

    fun trafficLightSignal(timeSec: Float, phaseOffsetSec: Float = 0f): TrafficSignalColor {
        val cycle = ((timeSec + phaseOffsetSec) % 16f + 16f) % 16f
        return when {
            cycle < 7.5f -> TrafficSignalColor.GREEN
            cycle < 9.5f -> TrafficSignalColor.YELLOW
            else -> TrafficSignalColor.RED
        }
    }
}
