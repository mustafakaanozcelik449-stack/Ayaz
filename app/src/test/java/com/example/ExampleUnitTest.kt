package com.example

import com.example.game.data.CreatureEntity
import com.example.game.data.HabitatEntity
import com.example.game.engine.WorldViewModel
import com.example.game.model.CreatureKind
import com.example.game.model.HabitatType
import com.example.game.model.Sex
import com.example.game.model.WorldZone
import org.junit.Assert.*
import org.junit.Test

/**
 * Local unit tests for store mechanics and rating logic.
 */
class ExampleUnitTest {
  @Test
  fun addition_isCorrect() {
    assertEquals(4, 2 + 2)
  }

  @Test
  fun computeShopRating_rewardsCleanAndDiverseShop() {
    val cleanCage = HabitatEntity(
      id = 1L,
      zone = WorldZone.SHOP,
      type = HabitatType.CAGE_DOME,
      title = "Kafes",
      gridX = 3,
      gridY = -5,
      foodLevel = 100f,
      waterFreshness = 100f,
      cleanliness = 100f
    )
    val cleanTank = HabitatEntity(
      id = 2L,
      zone = WorldZone.SHOP,
      type = HabitatType.TANK_STANDARD,
      title = "Akvaryum",
      gridX = 6,
      gridY = -5,
      ammonia = 0f,
      nitrite = 0f,
      algaeLevel = 0f,
      oxygen = 90f
    )
    val dirtyCage = cleanCage.copy(foodLevel = 15f, waterFreshness = 10f, cleanliness = 10f)
    val dirtyTank = cleanTank.copy(ammonia = 2.0f, nitrite = 1.5f, algaeLevel = 80f, oxygen = 35f)

    val diverseCreatures = listOf(
      CreatureEntity(id = 1L, habitatId = 1L, kind = CreatureKind.BIRD, speciesId = "budgie", morphOrVariantId = "sky", carrierGeneId = "sky", name = "Maviş", sex = Sex.MALE, health = 100f),
      CreatureEntity(id = 2L, habitatId = 1L, kind = CreatureKind.BIRD, speciesId = "cockatiel", morphOrVariantId = "lutino", carrierGeneId = "lutino", name = "Limon", sex = Sex.FEMALE, health = 100f),
      CreatureEntity(id = 3L, habitatId = 2L, kind = CreatureKind.FISH, speciesId = "neon_tetra", morphOrVariantId = "neon", carrierGeneId = "neon", name = "Neon", sex = Sex.MALE, health = 100f),
      CreatureEntity(id = 4L, habitatId = 2L, kind = CreatureKind.FISH, speciesId = "guppy", morphOrVariantId = "red", carrierGeneId = "red", name = "Kızıl", sex = Sex.FEMALE, health = 100f)
    )

    val highRating = WorldViewModel.computeShopRating(listOf(cleanCage, cleanTank), diverseCreatures)
    val lowRating = WorldViewModel.computeShopRating(listOf(dirtyCage, dirtyTank), diverseCreatures)

    assertTrue("Expected clean diverse shop >= 4.4, got $highRating", highRating >= 4.4f)
    assertTrue("Expected dirty shop < clean shop ($lowRating vs $highRating)", lowRating < highRating - 1.0f)
    assertEquals(3.0f, WorldViewModel.computeShopRating(emptyList(), emptyList()), 0.01f)
  }

  @Test
  fun humbleStarter_defaultsAndVetClinicZone() {
    val starter = com.example.game.data.PlayerStateEntity()
    assertEquals(220, starter.gold)
    assertEquals(WorldZone.VET_CLINIC.worldX, 40.5f, 0.01f)
    assertEquals(WorldZone.VET_CLINIC.worldZ, 0.5f, 0.01f)
    assertTrue("Pier should extend past 24m", WorldZone.PIER.worldZ > 24f)
  }

  @Test
  fun careDrivenDisease_cleanHabitatNeverGetsRandomDisease() {
    val player = com.example.game.data.PlayerStateEntity()
    val cleanCage = HabitatEntity(
      id = 1L,
      zone = WorldZone.SHOP,
      type = HabitatType.CAGE_STARTER,
      title = "Başlangıç Kafesi",
      gridX = 3,
      gridY = -6,
      cleanliness = 100f,
      foodLevel = 100f,
      waterFreshness = 100f
    )
    var creatures = listOf(
      CreatureEntity(
        id = 10L,
        habitatId = 1L,
        kind = CreatureKind.BIRD,
        speciesId = "budgie",
        morphOrVariantId = "sky",
        carrierGeneId = "sky",
        name = "Limon",
        sex = Sex.MALE,
        health = 100f,
        hunger = 100f,
        thirst = 100f
      )
    )
    var habs = listOf(cleanCage)
    var p = player
    repeat(40) {
      val res = com.example.game.engine.SimulationTicker.stepBiology4Hz(p, habs, creatures, emptyList(), 0.25f)
      p = res.player
      habs = res.habitats
      creatures = res.creatures
    }
    assertEquals(com.example.game.model.DiseaseType.NONE, creatures.first().disease)
    assertTrue(creatures.first().health >= 95f)
  }

  @Test
  fun starvationAfterOneDay_dropsHealthGraduallyThenDiesIfUntreated() {
    val now = 1_000_000_000L
    val thirtyHoursMs = 30L * 3_600_000L
    val ninetySixHoursMs = 96L * 3_600_000L
    val p30 = com.example.game.data.PlayerStateEntity(lastSavedMs = now - thirtyHoursMs)
    val emptyCage = HabitatEntity(
      id = 1L,
      zone = WorldZone.SHOP,
      type = HabitatType.CAGE_STARTER,
      title = "Kafes",
      gridX = 3,
      gridY = -6,
      foodLevel = 0f,
      waterFreshness = 80f,
      cleanliness = 85f
    )
    val bird = CreatureEntity(
      id = 55L,
      habitatId = 1L,
      kind = CreatureKind.BIRD,
      speciesId = "budgie",
      morphOrVariantId = "sky",
      carrierGeneId = "sky",
      name = "Boncuk",
      sex = Sex.FEMALE,
      health = 100f,
      hunger = 90f,
      lastFedMs = now - thirtyHoursMs
    )

    val gradual = com.example.game.engine.SimulationTicker.stepOfflineElapsed(p30, listOf(emptyCage), listOf(bird), emptyList(), now)
    assertTrue("Bird should still be alive after 30h unfed (gradual decline)", gradual.deadCreatureIds.isEmpty())
    assertEquals(1, gradual.creatures.size)
    assertTrue("Health should have dropped gradually below 100", gradual.creatures.first().health in 40f..95f)
    assertTrue(gradual.creatures.first().unfedHours >= 24f)

    val p96 = com.example.game.data.PlayerStateEntity(lastSavedMs = now - ninetySixHoursMs)
    val neglectedBird = bird.copy(lastFedMs = now - ninetySixHoursMs)
    val fatal = com.example.game.engine.SimulationTicker.stepOfflineElapsed(p96, listOf(emptyCage), listOf(neglectedBird), emptyList(), now)
    assertTrue("Bird left unfed & untreated for 96h should die", fatal.deadCreatureIds.contains(55L))
    assertTrue(fatal.creatures.isEmpty())
  }

  @Test
  fun thiefSpawnProtection_blocksEarlyGameAndCapsCashLoss() {
    // Starter with 0 or 1 creature on Day 1 must NEVER get robbed
    assertFalse(WorldViewModel.canSpawnThief(shopOpen = true, hasActiveThief = false, cooldownSec = 0f, dayCount = 1, gold = 220, creatureCount = 0))
    assertFalse(WorldViewModel.canSpawnThief(shopOpen = true, hasActiveThief = false, cooldownSec = 0f, dayCount = 1, gold = 220, creatureCount = 1))
    assertFalse(WorldViewModel.canSpawnThief(shopOpen = true, hasActiveThief = false, cooldownSec = 0f, dayCount = 1, gold = 220, creatureCount = 2))
    assertFalse(WorldViewModel.canSpawnThief(shopOpen = true, hasActiveThief = false, cooldownSec = 30f, dayCount = 3, gold = 600, creatureCount = 4))
    assertTrue(WorldViewModel.canSpawnThief(shopOpen = true, hasActiveThief = false, cooldownSec = 0f, dayCount = 2, gold = 260, creatureCount = 2))

    // Cash theft is fair and leaves at least 90 Altin untouched
    assertEquals(0, WorldViewModel.computeCashStealAmount(150))
    val stealFrom220 = WorldViewModel.computeCashStealAmount(220)
    assertTrue("Should steal <= 50 from 220, got $stealFrom220", stealFrom220 in 30..50)
    assertTrue("Should leave at least 90 gold", 220 - stealFrom220 >= 90)
    assertEquals(110, WorldViewModel.computeCashStealAmount(900))
  }

  @Test
  fun taxSystem_accruesProgressivelyAndDispatchesPoliceOnlyWhenOverdue() {
    // Starter day 1 with empty habitats pays 0 tax
    assertEquals(0, com.example.game.engine.SimulationTicker.computeDailyTax(dayCount = 1, habitatCount = 2, creatureCount = 0))
    assertEquals(0, com.example.game.engine.SimulationTicker.computeDailyTax(dayCount = 2, habitatCount = 2, creatureCount = 0))

    val day2Tax = com.example.game.engine.SimulationTicker.computeDailyTax(dayCount = 2, habitatCount = 2, creatureCount = 3)
    assertTrue("Expected reasonable starter tax 35..60, got $day2Tax", day2Tax in 35..60)

    val fine = com.example.game.engine.SimulationTicker.computeTaxFine(taxDue = 100, overdueDays = 2)
    assertTrue("Expected fine 35..60 for 100 overdue tax, got $fine", fine in 35..60)

    // Police must NOT spawn if tax isn't overdue >= 2 days or in creative mode
    assertFalse(WorldViewModel.shouldDispatchPolice(creativeMode = false, taxDue = 80, taxOverdueDays = 0, hasActivePolice = false, cooldownSec = 0f))
    assertFalse(WorldViewModel.shouldDispatchPolice(creativeMode = false, taxDue = 80, taxOverdueDays = 1, hasActivePolice = false, cooldownSec = 0f))
    assertFalse(WorldViewModel.shouldDispatchPolice(creativeMode = true, taxDue = 150, taxOverdueDays = 4, hasActivePolice = false, cooldownSec = 0f))
    assertTrue(WorldViewModel.shouldDispatchPolice(creativeMode = false, taxDue = 120, taxOverdueDays = 2, hasActivePolice = false, cooldownSec = 0f))

    // Day rollover in SimulationTicker increments taxDue and taxOverdueDays cleanly
    val pBefore = com.example.game.data.PlayerStateEntity(dayCount = 2, timeOfDay = 0.999f, taxDue = 50, taxOverdueDays = 1)
    val cage = HabitatEntity(id = 1L, zone = WorldZone.SHOP, type = HabitatType.CAGE_STARTER, title = "Kafes", gridX = 3, gridY = -6)
    val bird = CreatureEntity(id = 1L, habitatId = 1L, kind = CreatureKind.BIRD, speciesId = "budgie", morphOrVariantId = "sky", carrierGeneId = "sky", name = "Maviş", sex = Sex.MALE)
    val res = com.example.game.engine.SimulationTicker.stepBiology4Hz(pBefore, listOf(cage), listOf(bird), emptyList(), 0.25f)
    assertEquals(3, res.player.dayCount)
    assertEquals(2, res.player.taxOverdueDays)
    assertTrue(res.player.taxDue > 50)
  }

  @Test
  fun cityExpansion_vehiclesAndDistantCargoPayout() {
    val contracts = WorldViewModel.buildCityCargoContracts(day = 1, deliveriesDone = 0)
    assertEquals(4, contracts.size)
    assertTrue(contracts.all { it.distanceMeters >= 55 })

    val base = 100
    assertEquals(100, WorldViewModel.computeCargoContractPayout(base, com.example.game.model.VehicleType.NONE))
    assertEquals(115, WorldViewModel.computeCargoContractPayout(base, com.example.game.model.VehicleType.SCOOTER))
    assertEquals(135, WorldViewModel.computeCargoContractPayout(base, com.example.game.model.VehicleType.MOTORCYCLE))
    assertEquals(165, WorldViewModel.computeCargoContractPayout(base, com.example.game.model.VehicleType.CARGO_CAR))
    assertTrue(com.example.game.model.VehicleType.SCOOTER.speedMps < com.example.game.model.VehicleType.MOTORCYCLE.speedMps)
    assertTrue(com.example.game.model.VehicleType.MOTORCYCLE.speedMps < com.example.game.model.VehicleType.CARGO_CAR.speedMps)
  }

  @Test
  fun physicalCratesAndPoliceCases_roundtripSerialization() {
    val crate = com.example.game.model.CargoCrateItem(
      id = "cr_1",
      label = "Muhabbet Kuşu Kutusu",
      payloadKind = com.example.game.model.CratePayloadKind.CREATURE,
      deliveryCode = "4821",
      kind = CreatureKind.BIRD,
      speciesId = "budgie",
      morphOrVariantId = "sky",
      targetHabitatId = 3L,
      forSale = true,
      forcedSex = Sex.FEMALE,
      targetZone = WorldZone.SHOP,
      worldX = 4.27f,
      worldZ = -1.65f,
      needsCourierCode = true
    )
    val decodedCrates = WorldViewModel.decodeCrates(WorldViewModel.encodeCrates(listOf(crate)))
    assertEquals(1, decodedCrates.size)
    assertEquals("4821", decodedCrates.first().deliveryCode)
    assertTrue(decodedCrates.first().needsCourierCode)
    assertEquals(Sex.FEMALE, decodedCrates.first().forcedSex)

    val escaped = com.example.game.model.EscapedThiefCase(
      id = "case_1",
      thiefName = "Kurnaz Tilki",
      stolenGold = 180,
      stolenCreatureName = "Limon",
      stolenCreatureKind = CreatureKind.BIRD,
      stolenSpeciesId = "budgie",
      stolenMorphOrVariantId = "lutino",
      targetHabitatId = 2L,
      coatColorLabel = "Kırmızı Ceket",
      accessoryLabel = "Bere Şapka",
      fleeDirectionLabel = "Batı Karakol Bulvarı",
      reportedToPolice = true,
      clueAccuracy = 3,
      searchProgress = 0.5f,
      capturedByPolice = false,
      claimedReward = false
    )
    val decodedCases = WorldViewModel.decodeEscapedCases(WorldViewModel.encodeEscapedCases(listOf(escaped)))
    assertEquals(1, decodedCases.size)
    assertEquals(180, decodedCases.first().stolenGold)
    assertEquals("Kırmızı Ceket", decodedCases.first().coatColorLabel)
    assertEquals(3, decodedCases.first().clueAccuracy)
  }

  @Test
  fun policeStationInvestigation_clueAccuracyGradualSearchAndFiftyPercentRecovery() {
    val c = com.example.game.model.EscapedThiefCase(
      id = "case_p1",
      thiefName = "Gölge Maske",
      stolenGold = 240,
      coatColorLabel = "Lacivert Parka",
      accessoryLabel = "Güneş Gözlüğü",
      fleeDirectionLabel = "Doğu Oto Galeri Yönü",
      reportedToPolice = true
    )
    assertEquals(3, WorldViewModel.computeClueAccuracy(c, "Lacivert Parka", "Güneş Gözlüğü", "Doğu Oto Galeri Yönü"))
    assertEquals(1, WorldViewModel.computeClueAccuracy(c, "Siyah Mont", "Güneş Gözlüğü", "Sahil İskelesi Yönü"))
    assertEquals(0, WorldViewModel.computeClueAccuracy(c, "Siyah Mont", "Bere Şapka", "Sahil İskelesi Yönü"))

    val fastSec = WorldViewModel.computePoliceSearchSeconds(3)
    val slowSec = WorldViewModel.computePoliceSearchSeconds(0)
    assertTrue("Even 3/3 accuracy must take non-instant search time", fastSec >= 30f)
    assertTrue("0/3 accuracy should take noticeably longer", slowSec > fastSec)

    // 1 second of 0.25s ticks with 3/3 accuracy should advance progress, NOT capture immediately
    var activeList = listOf(c.copy(clueAccuracy = 3))
    repeat(4) {
      activeList = WorldViewModel.stepPoliceCases4Hz(activeList, 0.25f).first
    }
    assertFalse("Police should not catch thief in 1 second", activeList.first().capturedByPolice)
    assertTrue(activeList.first().searchProgress > 0f && activeList.first().searchProgress < 0.2f)

    // After full search duration (~32s = 130 ticks of 0.25s), police catches thief
    var notice: String? = null
    repeat(130) {
      val step = WorldViewModel.stepPoliceCases4Hz(activeList, 0.25f)
      activeList = step.first
      if (step.second != null) notice = step.second
    }
    assertTrue(activeList.first().capturedByPolice)
    assertNotNull(notice)
    assertEquals(120, WorldViewModel.computePoliceRecoveryGold(c.stolenGold))
  }

  @Test
  fun expandedVarietyCatalog_vehiclesHabitatsAndRotatingContracts() {
    val purchasableVehicles = com.example.game.model.VehicleType.entries.filter {
      it != com.example.game.model.VehicleType.NONE
    }
    assertEquals(77, purchasableVehicles.size)
    com.example.game.model.VehicleCategory.entries.forEach { cat ->
      val group = purchasableVehicles.filter { it.category == cat }
      val expectedCount = when (cat) {
        com.example.game.model.VehicleCategory.WATERCRAFT -> 8
        com.example.game.model.VehicleCategory.CAR_SPORT -> 18
        com.example.game.model.VehicleCategory.AIRCRAFT -> 19
        else -> 16
      }
      assertEquals("Expected $expectedCount vehicles in $cat", expectedCount, group.size)
      assertTrue("Expected ordered or positive prices in $cat", group.all { it.price > 0 })
    }
    val aircrafts = purchasableVehicles.filter { it.isAircraft }
    assertEquals(19, aircrafts.size)
    assertTrue(aircrafts.all { it.flightAltitude > 4f })
    val watercrafts = purchasableVehicles.filter { it.isWatercraft }
    assertEquals(10, watercrafts.size) // 8 dedicated watercraft + AMPHIBIAN_BUGGY + SEAPLANE_AMPHIBIAN
    assertEquals(195, WorldViewModel.computeCargoContractPayout(100, com.example.game.model.VehicleType.SPORTS_GT))
    assertEquals(150, WorldViewModel.computeCargoContractPayout(100, com.example.game.model.VehicleType.PICKUP_TRUCK))

    val catalog = com.example.game.model.SpeciesCatalog
    assertTrue("Expected >= 50 bird species", catalog.birdSpecies.size >= 50)
    assertTrue("Expected >= 75 bird morphs", catalog.birdMorphs.size >= 75)
    assertTrue("Expected >= 55 fish species", catalog.fishSpecies.size >= 55)
    assertTrue("Expected >= 60 fish variants", catalog.fishVariants.size >= 60)
    assertTrue("Expected >= 12 aquatic plants", catalog.aquaticPlants.size >= 12)
    assertTrue("Expected >= 45 sandbox items", catalog.sandboxItems.size >= 45)
    assertEquals(28, HabitatType.entries.size)

    // Verify new IDs resolve directly (not falling back to index 0)
    assertEquals("sun_conure", catalog.birdById("sun_conure").id)
    assertEquals("hyacinth_macaw", catalog.birdById("hyacinth_macaw").id)
    assertEquals("obsidian_flare", catalog.morphById("obsidian_flare").id)
    assertEquals("axolotl", catalog.fishById("axolotl").id)
    assertEquals("flowerhorn", catalog.fishById("flowerhorn").id)
    assertEquals("blue_crayfish", catalog.fishById("blue_crayfish").id)
    assertEquals("koi_tancho", catalog.variantById("koi_tancho").id)
    assertNotNull(catalog.plantById("rotala_red"))
    assertNotNull(catalog.sandboxById("tree_lemon"))
    assertNotNull(catalog.sandboxById("shop_paint_ocean"))

    // Verify rotating city cargo contracts keep 4 active per cycle while cycling across the pool
    val batchA = WorldViewModel.buildCityCargoContracts(day = 1, deliveriesDone = 0)
    val batchB = WorldViewModel.buildCityCargoContracts(day = 1, deliveriesDone = 2)
    assertEquals(4, batchA.size)
    assertEquals(4, batchB.size)
    assertNotEquals(batchA.map { it.title }, batchB.map { it.title })
  }

  @Test
  fun worldExpansion_aircraftIntlTradeStocksHeistsAndRaces() {
    val activities = com.example.game.model.WorldActivitiesCatalog
    assertEquals(15, activities.internationalPartners.size)
    assertEquals(4, activities.heistTargets.size)
    assertEquals(3, activities.raceCourses.size)
    assertTrue(activities.raceCourses.any { it.requiresAircraft })

    val jp = activities.internationalPartners.first { it.code == "JP" }
    val groundPayout = activities.computeIntlProfit(jp, com.example.game.model.VehicleType.SCOOTER, day = 2)
    val jetPayout = activities.computeIntlProfit(jp, com.example.game.model.VehicleType.CARGO_JUMBO_FREIGHTER, day = 2)
    assertTrue("Aircraft cargo payout ($jetPayout) must exceed scooter ($groundPayout)", jetPayout > groundPayout)

    val groundDur = activities.computeIntlDurationSec(jp, com.example.game.model.VehicleType.SCOOTER)
    val jetDur = activities.computeIntlDurationSec(jp, com.example.game.model.VehicleType.CARGO_JUMBO_FREIGHTER)
    assertTrue("Aircraft duration ($jetDur) must be faster than scooter ($groundDur)", jetDur < groundDur)

    val stocksBefore = activities.parseStocks(activities.defaultStocksCsv())
    assertEquals(4, stocksBefore.size)
    val rolled = activities.parseStocks(activities.rollDailyStocksCsv(activities.defaultStocksCsv(), day = 3))
    assertEquals(4, rolled.size)
    assertTrue(rolled.any { it.price != it.prevPrice })

    // Verify bank interest (+8%), loan interest (+10%) on day rollover
    val pBefore = com.example.game.data.PlayerStateEntity(
      dayCount = 1,
      timeOfDay = 0.999f,
      bankSavings = 1000,
      loanDebt = 500
    )
    val cage = HabitatEntity(id = 1L, zone = WorldZone.SHOP, type = HabitatType.CAGE_STARTER, title = "Kafes", gridX = 3, gridY = -6)
    val res = com.example.game.engine.SimulationTicker.stepBiology4Hz(pBefore, listOf(cage), emptyList(), emptyList(), 0.25f)
    assertEquals(2, res.player.dayCount)
    assertEquals(1080, res.player.bankSavings)
    assertEquals(550, res.player.loanDebt)
  }

  @Test
  fun turkeyClockAndSeasons_solarBoundsAndRealTimeSimulation() {
    val trClock = com.example.game.model.TurkeyClock
    assertEquals(com.example.game.model.TurkeySeason.KIS, trClock.seasonForMonth(1))
    assertEquals(com.example.game.model.TurkeySeason.ILKBAHAR, trClock.seasonForMonth(4))
    assertEquals(com.example.game.model.TurkeySeason.YAZ, trClock.seasonForMonth(7))
    assertEquals(com.example.game.model.TurkeySeason.SONBAHAR, trClock.seasonForMonth(10))

    val (winterRise, winterSet) = trClock.solarBoundsForDayOfYear(355)
    val (summerRise, summerSet) = trClock.solarBoundsForDayOfYear(172)
    assertTrue("Summer day length must exceed winter day length", (summerSet - summerRise) > (winterSet - winterRise) + 4f)
    assertTrue("At 06:00, winter should be night while summer is daytime", trClock.isNight(6f / 24f, winterRise, winterSet))
    assertFalse("At 06:00, summer should already be daylight", trClock.isNight(6f / 24f, summerRise, summerSet))

    // Real-time Turkey clock sync preserves real UTC+3 timeOfDay instead of 120s loop
    val cal = java.util.Calendar.getInstance(trClock.timeZone).apply {
      set(2026, java.util.Calendar.JULY, 15, 14, 30, 0)
      set(java.util.Calendar.MILLISECOND, 0)
    }
    val snap = trClock.snapshot(cal.timeInMillis)
    assertEquals(14, snap.hour)
    assertEquals(30, snap.minute)
    assertEquals(com.example.game.model.TurkeySeason.YAZ, snap.season)
    assertFalse(snap.isNight)

    val pBefore = com.example.game.data.PlayerStateEntity(dayCount = 1, lastTurkeyDateKey = "2026-07-15")
    val cage = HabitatEntity(id = 1L, zone = WorldZone.SHOP, type = HabitatType.CAGE_STARTER, title = "Kafes", gridX = 3, gridY = -6)
    val res = com.example.game.engine.SimulationTicker.stepBiology4Hz(
      player = pBefore,
      habitats = listOf(cage),
      creatures = emptyList(),
      eggs = emptyList(),
      dtSec = 0.25f,
      nowMs = cal.timeInMillis,
      useRealTurkeyClock = true
    )
    assertEquals(snap.timeOfDay, res.player.timeOfDay, 0.001f)
    assertEquals(1, res.player.dayCount)
  }

  @Test
  fun chainMarketAndExpandedCityGrid_branchesWorkersAndWalkability() {
    val catalog = com.example.game.model.CityAndChainCatalog
    assertEquals(16, catalog.playableCities.size)
    assertEquals(19, catalog.chainBranches.size)

    val branchDef = catalog.branchById("branch_park_kiosk")!!
    val baseState = com.example.game.model.ChainBranchState(
      id = branchDef.id,
      level = 2,
      workers = mapOf(
        com.example.game.model.BranchWorkerRole.CASHIER to 2,
        com.example.game.model.BranchWorkerRole.COURIER to 1
      ),
      totalEarnedGold = 150
    )
    val goldPerMin = catalog.branchGoldPerMinute(branchDef, baseState)
    assertTrue("Upgraded branch with 3 workers must beat base passive rate", goldPerMin > branchDef.baseGoldPerMin)

    val roundTrip = catalog.decodeBranches(catalog.encodeBranches(listOf(baseState)))
    assertEquals(1, roundTrip.size)
    assertEquals(2, roundTrip.first().level)
    assertEquals(2, roundTrip.first().workers[com.example.game.model.BranchWorkerRole.CASHIER])
    assertEquals(1, roundTrip.first().workers[com.example.game.model.BranchWorkerRole.COURIER])

    // Walkable avenues and airport runway must be collision-free; solid towers/lake must block
    assertFalse("West Airport runway apron should be walkable", WorldViewModel.hasCityBlockCollision(-112f, -57f))
    assertFalse("North-South Central Boulevard should be walkable", WorldViewModel.hasCityBlockCollision(26f, -56f))
    assertTrue("Central Park Lake basin should block walking", WorldViewModel.hasCityBlockCollision(10f, -56f))
    assertTrue("Airport terminal building should block walking", WorldViewModel.hasCityBlockCollision(-120f, -70f))

    val dubaiContracts = WorldViewModel.buildCityCargoContracts(day = 1, deliveriesDone = 0, cityId = "DUBAI")
    val centerContracts = WorldViewModel.buildCityCargoContracts(day = 1, deliveriesDone = 0, cityId = "MERKEZ")
    assertEquals(4, dubaiContracts.size)
    assertTrue(
      "Dubai contracts should pay higher city bonus than Merkez",
      dubaiContracts.sumOf { it.baseRewardGold } > centerContracts.sumOf { it.baseRewardGold }
    )
  }

  @Test
  fun megaMetropolis_spatialHashCachedClockAndVehicleDefaults() {
    // O(1) spatial hash covers Stadium, Downtown Skyscrapers, University & Waterfront while avenues remain open
    assertTrue("Downtown skyscraper block should collide", WorldViewModel.hasCityBlockCollision(150f, -60f))
    assertTrue("Stadium north stand should collide", WorldViewModel.hasCityBlockCollision(-152f, -238f))
    assertFalse("Stadium interior pitch should stay playable", WorldViewModel.hasCityBlockCollision(-152f, -222f))
    assertFalse("Far East 260m Avenue should stay walkable/drivable", WorldViewModel.hasCityBlockCollision(261.5f, -56f))

    // Zero-alloc cached TurkeyClock snapshot & sunWorldPositionInto
    val sunOut = FloatArray(3)
    val snap = com.example.game.model.TurkeyClock.cachedSnapshot(1_780_000_000_000L)
    com.example.game.model.TurkeyClock.sunWorldPositionInto(sunOut, 0.5f, snap.dayOfYear, snap.season)
    assertTrue("Noon sun Y elevation should be positive", sunOut[1] > 10f)

    // Default cockpit view enabled and neutral driving telemetry
    val uiDefaults = com.example.game.engine.WorldUiState()
    assertTrue(uiDefaults.vehicleCockpitView)
    assertEquals(0f, uiDefaults.vehicleSpeedMps, 0.001f)
    assertEquals(0f, uiDefaults.vehicleSteerNorm, 0.001f)
  }

  @Test
  fun seaTravelDeliveryCodesAndScammer_validation() {
    val contracts = WorldViewModel.buildCityCargoContracts(day = 2, deliveriesDone = 1, cityId = "MERKEZ")
    assertEquals(4, contracts.size)
    assertTrue(contracts.all { it.deliveryCode.length == 4 && it.deliveryCode.all(Char::isDigit) })
    assertTrue(contracts.all { it.orderNumber.startsWith("#") })
    assertTrue("At least one contract should feature a scammer impersonator", contracts.any { it.hasScammer })
    contracts.filter { it.hasScammer }.forEach { sc ->
      assertNotEquals("Scammer claim code should not match real code", sc.deliveryCode, sc.scammerClaimCode)
      assertTrue(sc.scammerName.isNotBlank())
    }

    val cities = com.example.game.model.CityAndChainCatalog.playableCities
    val seaCoords = cities.map { it.seaWorldX to it.seaWorldZ }.toSet()
    assertEquals("All 16 cities must have distinct sea coordinates", 16, seaCoords.size)
    assertEquals(WorldZone.OPEN_SEA.title.isNotBlank(), true)
  }

  @Test
  fun appUpdater_detectsNewerReleaseAndParsesTimestamp() {
    val t1 = com.example.game.update.AppUpdater.parseIso8601UtcMs("2026-12-11T10:00:00Z")
    val t2 = com.example.game.update.AppUpdater.parseIso8601UtcMs("2026-12-11T10:05:00Z")
    assertTrue("Later UTC timestamp must exceed earlier timestamp", t2 > t1)

    // Higher versionCode is always newer
    assertTrue(
      com.example.game.update.AppUpdater.isRemoteReleaseNewer(
        remoteVersionCode = 2,
        remotePublishedAtMs = t1,
        localVersionCode = 1,
        localInstalledTimeMs = t2 + 600_000L
      )
    )
    // Same versionCode published strictly after install time (>2 min) is detected as newer CI build
    assertTrue(
      com.example.game.update.AppUpdater.isRemoteReleaseNewer(
        remoteVersionCode = 1,
        remotePublishedAtMs = 1_700_000_600_000L,
        localVersionCode = 1,
        localInstalledTimeMs = 1_700_000_000_000L
      )
    )
    // Same versionCode installed after release publish must NOT re-prompt
    assertFalse(
      com.example.game.update.AppUpdater.isRemoteReleaseNewer(
        remoteVersionCode = 1,
        remotePublishedAtMs = 1_700_000_000_000L,
        localVersionCode = 1,
        localInstalledTimeMs = 1_700_000_300_000L
      )
    )
  }

  @Test
  fun allCities_haveClearBranchLocationsAndSolidBuildingCollisions() {
    val catalog = com.example.game.model.CityAndChainCatalog
    // Every playable city must have at least one purchasable ChainBranchDef
    for (city in catalog.playableCities) {
      val cityBranches = catalog.chainBranches.filter { it.cityId == city.id }
      assertTrue("City ${city.id} must have at least one purchasable branch", cityBranches.isNotEmpty())
      for (branch in cityBranches) {
        assertFalse(
          "Branch ${branch.id} at (${branch.worldX}, ${branch.worldZ}) must not overlap a static city building",
          WorldViewModel.hasCityBlockCollision(branch.worldX, branch.worldZ)
        )
        assertFalse(
          "Branch ${branch.id} open doorway at (${branch.worldX}, ${branch.worldZ}) must allow walking in",
          WorldViewModel.isLandmarkOrBranchBlocked(branch.worldX, branch.worldZ, branch.cityId)
        )
        assertFalse(
          "Branch ${branch.id} interior walkway must be walkable",
          WorldViewModel.isLandmarkOrBranchBlocked(branch.worldX, branch.worldZ - 1.5f, branch.cityId)
        )
        assertTrue(
          "Branch ${branch.id} left wall must block",
          WorldViewModel.isLandmarkOrBranchBlocked(branch.worldX - 2.8f, branch.worldZ - 2.0f, branch.cityId)
        )
        assertTrue(
          "Branch ${branch.id} interior counter must block",
          WorldViewModel.isLandmarkOrBranchBlocked(branch.worldX, branch.worldZ - 3.15f, branch.cityId)
        )
      }
    }

    // Previously uncollided buildings & landmarks must now block walking/driving
    assertTrue("Trade Port office/containers must block", WorldViewModel.hasCityBlockCollision(49.5f, 12.2f))
    assertTrue("Helipad ATC tower must block", WorldViewModel.hasCityBlockCollision(-36.7f, 12.2f))
    assertTrue("Logistics cargo container must block", WorldViewModel.hasCityBlockCollision(77.0f, -70.0f))
    assertTrue("Bank Vault building must block", WorldViewModel.isLandmarkOrBranchBlocked(-32.0f, -1.5f, "MERKEZ"))
    assertTrue("Skyscraper roof height should be tall enough to block low aircraft", WorldViewModel.maxCityBlockRoofHeightAt(128.0f, -62.0f) > 20f)
    assertFalse("Open storefront sidewalk in front of plaza branches should be clear", WorldViewModel.isLandmarkOrBranchBlocked(126.0f, 3.0f, "TOKYO"))
  }

  @Test
  fun megaCatalog_hasOver4000CreativeEntriesAndCompleteCityRelics() {
    val mega = com.example.game.model.MegaContentCatalog
    val species = com.example.game.model.SpeciesCatalog
    val cities = com.example.game.model.CityAndChainCatalog.playableCities

    assertTrue(
      "Total creative catalog entries should exceed 9000 (actual=${mega.totalCreativeCatalogEntries()})",
      mega.totalCreativeCatalogEntries() >= 9000
    )
    assertEquals(540, mega.worldRelics.size)
    assertEquals(540, mega.worldRelics.map { it.id }.toSet().size)
    assertEquals(80, mega.contestDivisions.size)
    assertEquals(80, mega.contestDivisions.map { it.trophyId }.toSet().size)
    assertTrue("Expected >= 170 parrot phrases (actual=${mega.parrotMasterPhrases.size})", mega.parrotMasterPhrases.size >= 170)
    assertEquals(12, mega.rivalTycoons.size)

    assertTrue(species.birdSpecies.size >= 34)
    assertTrue(species.birdMorphs.size >= 58)
    assertTrue(species.fishSpecies.size >= 42)
    assertTrue(species.fishVariants.size >= 44)
    assertTrue(species.aquaticPlants.size >= 18)
    assertTrue(species.sandboxItems.size >= 56)
    assertEquals("toucan", species.birdById("toucan").id)
    assertEquals("dwarf_seahorse", species.fishById("dwarf_seahorse").id)
    assertEquals("dwarf_puffer", species.fishById("dwarf_puffer").id)
    assertEquals("monte_carlo", species.plantById("monte_carlo")?.id)
    assertEquals("decor_windmill", species.sandboxById("decor_windmill")?.id)

    for (city in cities) {
      val relicsHere = mega.worldRelics.filter { it.cityId == city.id }
      assertEquals("City ${city.id} should have 30 relics", 30, relicsHere.size)
      val rivalsHere = mega.rivalTycoons.filter { it.cityId == city.id }
      if (city.id in setOf("MERKEZ", "IZMIR", "ANTALYA", "TOKYO", "MIAMI", "DUBAI")) {
        assertEquals("City ${city.id} should have 2 master rivals", 2, rivalsHere.size)
      }
    }

    val lots = mega.generateDailyAuctionLots(day = 3)
    assertEquals(6, lots.size)
    assertTrue(lots.all { it.currentBid > 0 && it.buyoutPrice > it.currentBid })
  }

  @Test
  fun worldExpansionEngine_evaluatesContestsLeaderboardAndWeather() {
    val mega = com.example.game.model.MegaContentCatalog
    val talkDivision = mega.contestDivisions.first { it.id.endsWith("_talk") }
    val champParrot = com.example.game.data.CreatureEntity(
      id = 99L,
      habitatId = 1L,
      kind = com.example.game.model.CreatureKind.BIRD,
      speciesId = "hyacinth_macaw",
      morphOrVariantId = "obsidian_flare",
      carrierGeneId = "obsidian_flare",
      name = "Kral",
      sex = com.example.game.model.Sex.MALE,
      bond = 98f,
      careScore = 98f,
      health = 100f,
      learnedWordsCsv = "Merhaba,Cici kuş,Şampiyon,Günaydın"
    )
    val res = com.example.game.engine.WorldExpansionEngine.evaluateContest(talkDivision, champParrot, shopRating = 5.0f)
    assertEquals(1, res.placement)
    assertEquals(talkDivision.trophyId, res.trophyUnlocked)
    assertEquals(talkDivision.firstPrizeGold, res.rewardGold)

    val perfDefaults = com.example.game.model.PerfControlSettings()
    assertEquals(com.example.game.model.GraphicsPreset.BALANCED, perfDefaults.graphicsPreset)
    assertEquals(60, perfDefaults.targetFps)
    assertTrue(com.example.game.model.DynamicWeatherType.STORM.waveAmpMul > com.example.game.model.DynamicWeatherType.SUNNY.waveAmpMul)
    assertTrue(com.example.game.model.DynamicWeatherType.SNOW.roadGripMul < com.example.game.model.DynamicWeatherType.SUNNY.roadGripMul)

    val board = com.example.game.engine.WorldExpansionEngine.buildLeagueLeaderboard(
      player = com.example.game.data.PlayerStateEntity(gold = 2500, bankSavings = 500),
      habitats = emptyList(),
      creatures = listOf(champParrot),
      branches = emptyList(),
      trophiesCount = 2,
      relicsCount = 5,
      shopRating = 4.8f
    )
    assertEquals(13, board.size)
    assertTrue(board.any { it.isPlayer })
    assertTrue(board.zipWithNext().all { (a, b) -> a.netWorthGold >= b.netWorthGold })
  }

  @Test
  fun simulationTicker_settledBirdsZeroAllocFastPath() {
    val coveredCage = com.example.game.data.HabitatEntity(
      id = 1L,
      zone = com.example.game.model.WorldZone.SHOP,
      type = com.example.game.model.HabitatType.CAGE_STARTER,
      title = "Kafes",
      gridX = 0,
      gridY = -2,
      isCovered = true
    )
    val settledBird = com.example.game.data.CreatureEntity(
      id = 10L,
      habitatId = 1L,
      kind = com.example.game.model.CreatureKind.BIRD,
      speciesId = "budgie",
      morphOrVariantId = "wild_green",
      carrierGeneId = "wild_green",
      name = "Maviş",
      sex = com.example.game.model.Sex.MALE,
      posX = 0.34f,
      posY = 0.44f,
      velX = 0.005f,
      velY = 0f
    )
    val inputList = listOf(settledBird)
    val result = com.example.game.engine.SimulationTicker.stepMotion60Hz(
      creatures = inputList,
      habitatsById = mapOf(1L to coveredCage),
      isNight = false,
      dt = 0.016f
    )
    assertTrue("Settled covered birds should reuse the input list without allocations", result === inputList)
  }

  @Test
  fun worldViewModel_thiefDoorwayRoutingAvoidsWalls() {
    val enterWaypoint = WorldViewModel.computeThiefNextWaypoint(
      phase = com.example.game.model.ThiefPhase.SNEAKING,
      curX = 1.0f,
      curZ = 4.5f,
      targetX = 2.0f,
      targetZ = -4.0f,
      escapeX = -28f,
      escapeZ = 8.2f
    )
    assertEquals(6.5f, enterWaypoint.first, 0.01f)
    assertTrue(enterWaypoint.second < 2.0f)

    val exitWaypoint = WorldViewModel.computeThiefNextWaypoint(
      phase = com.example.game.model.ThiefPhase.FLEEING,
      curX = -1.5f,
      curZ = -3.0f,
      targetX = 2.0f,
      targetZ = -4.0f,
      escapeX = -28f,
      escapeZ = 8.2f
    )
    assertEquals(6.5f, exitWaypoint.first, 0.01f)
    assertTrue(exitWaypoint.second > 2.0f)
  }

  @Test
  fun phase3_branchThemeTrafficLightsAndCoralDive_validatesCleanly() {
    val catalog = com.example.game.model.CityAndChainCatalog
    val styled = com.example.game.model.ChainBranchState(
      id = "branch_park_kiosk",
      level = 3,
      workers = mapOf(com.example.game.model.BranchWorkerRole.MANAGER to 1),
      totalEarnedGold = 420,
      interiorTheme = "Deniz Mercanı"
    )
    val decoded = catalog.decodeBranches(catalog.encodeBranches(listOf(styled)))
    assertEquals(1, decoded.size)
    assertEquals("Deniz Mercanı", decoded.first().interiorTheme)

    // Backward compatibility with legacy 4-part encoded rows
    val legacyDecoded = catalog.decodeBranches("branch_park_kiosk|2|150|CASHIER:1")
    assertEquals(1, legacyDecoded.size)
    assertEquals("Klasik", legacyDecoded.first().interiorTheme)

    // Traffic light phases cycle deterministically GREEN -> YELLOW -> RED
    val engine = com.example.game.engine.WorldExpansionEngine
    assertEquals(com.example.game.engine.WorldExpansionEngine.TrafficSignalColor.GREEN, engine.trafficLightSignal(2.0f, 0f))
    assertEquals(com.example.game.engine.WorldExpansionEngine.TrafficSignalColor.YELLOW, engine.trafficLightSignal(8.5f, 0f))
    assertEquals(com.example.game.engine.WorldExpansionEngine.TrafficSignalColor.RED, engine.trafficLightSignal(12.0f, 0f))
    assertEquals(3, engine.boulevardTrafficLights.size)
    assertEquals(2, engine.coralDiveSpots.size)
    assertTrue(engine.coralDiveSpots.all { it.second > 35f })
  }

  @Test
  fun interworldPalaceAndWeddingExpansion_roundtripsAndCollisions() {
    val cat = com.example.game.model.CosmicAndNationCatalog
    assertEquals(8, cat.cosmicWorlds.size)
    assertEquals(16, cat.countryPalaces.size)
    assertEquals(5, cat.weddingRaids.size)
    assertEquals(4, cat.blackMarketDeals.size)
    assertEquals(6, com.example.game.model.PresidentialDecree.entries.size)

    val whiteHouse = cat.palaceForCity("WASHINGTON")
    assertTrue(whiteHouse.palaceName.contains("Beyaz Saray"))
    assertEquals("iso_kir_dugunu", cat.weddingRaids.first().id)

    val governed = listOf(
      com.example.game.model.GovernedCountryState("WASHINGTON", controlLevel = 3, taxRatePct = 25, totalCollectedGold = 4200),
      com.example.game.model.GovernedCountryState("PARIS", controlLevel = 1, taxRatePct = 10, totalCollectedGold = 1200)
    )
    val decodedGov = cat.decodeGovernedCountries(cat.encodeGovernedCountries(governed))
    assertEquals(2, decodedGov.size)
    assertEquals("WASHINGTON", decodedGov.first().cityId)
    assertEquals(3, decodedGov.first().controlLevel)
    assertEquals(25, decodedGov.first().taxRatePct)

    val ship = com.example.game.model.ActiveInterworldShipment(
      id = "iw_1",
      worldId = "MARS_BIYO",
      worldName = "Mars Kızıl Biyo-Kubbesi",
      cargoLabel = "Mars Oksijen Kuş Evi",
      progress = 6.5f,
      totalSec = 22f,
      payoutGold = 1480,
      bonusXp = 70
    )
    val decodedShip = cat.decodeInterworldShipments(cat.encodeInterworldShipments(listOf(ship)))
    assertEquals(1, decodedShip.size)
    assertEquals("MARS_BIYO", decodedShip.first().worldId)
    assertEquals(1480, decodedShip.first().payoutGold)

    val stocks = cat.parseCosmicStocks("")
    assertEquals(4, stocks.size)
    val rolledStocks = cat.fluctuateCosmicStocks(stocks, kotlin.random.Random(42))
    assertEquals(4, rolledStocks.size)
    val decodedStocks = cat.parseCosmicStocks(cat.encodeCosmicStocks(rolledStocks))
    assertEquals(rolledStocks.map { it.price }, decodedStocks.map { it.price })

    // Verify 3D Palace / Wedding / Spaceport collisions allow entryways while blocking solid structures
    assertTrue("White House main hall should block", WorldViewModel.isLandmarkOrBranchBlocked(82f, -168f, "WASHINGTON"))
    assertFalse("White House lawn walkway should be open", WorldViewModel.isLandmarkOrBranchBlocked(82f, -141f, "WASHINGTON"))
    assertFalse("Wedding garden open south gate should allow entry", WorldViewModel.isLandmarkOrBranchBlocked(-61.5f, -202.5f, "MERKEZ"))
    assertTrue("Wedding DJ stage should block", WorldViewModel.isLandmarkOrBranchBlocked(-75.5f, -222f, "MERKEZ"))
    assertTrue("Spaceport pylon should block", WorldViewModel.isLandmarkOrBranchBlocked(130.8f, 25f, "MERKEZ"))
    assertFalse("Spaceport central portal pad should be walkable", WorldViewModel.isLandmarkOrBranchBlocked(135f, 25f, "MERKEZ"))
  }

  @Test
  fun feedCatalog_has200UniqueFeedsAndValidSerialization() {
    val cat = com.example.game.model.FeedCatalog
    assertEquals(200, cat.allFeeds.size)
    assertEquals(200, cat.allFeeds.map { it.id }.toSet().size)
    assertEquals(200, cat.allFeeds.map { it.name }.toSet().size)

    assertEquals(35, cat.allFeeds.count { it.category == com.example.game.model.FeedCategory.BIRD_SEED })
    assertEquals(35, cat.allFeeds.count { it.category == com.example.game.model.FeedCategory.BIRD_MILLET_FRUIT })
    assertEquals(30, cat.allFeeds.count { it.category == com.example.game.model.FeedCategory.BIRD_PELLET_PROTEIN })
    assertEquals(35, cat.allFeeds.count { it.category == com.example.game.model.FeedCategory.FISH_FLAKE_PELLET })
    assertEquals(35, cat.allFeeds.count { it.category == com.example.game.model.FeedCategory.FISH_LIVE_FROZEN })
    assertEquals(30, cat.allFeeds.count { it.category == com.example.game.model.FeedCategory.EXOTIC_COSMIC })

    val cosmicFeed = cat.resolveForBird("exotic_200_emperor")
    assertEquals("exotic_200_emperor", cosmicFeed.id)
    assertEquals("exotic_200_emperor", cat.resolveForFish("exotic_200_emperor").id)
    assertEquals(cat.DEFAULT_BIRD_FEED_ID, cat.resolveForBird("fish_live_artemia").id)
    assertEquals(cat.DEFAULT_FISH_FEED_ID, cat.resolveForFish("bird_golden_millet").id)

    val stocks = mapOf(
      "bird_seed_classic" to 20,
      "fish_flake_classic" to 20,
      "fish_live_artemia" to 6,
      "exotic_200_emperor" to 4
    )
    val encoded = cat.encodeFeedStock(stocks)
    val decoded = cat.parseFeedStock(encoded)
    assertEquals(6, decoded["fish_live_artemia"])
    assertEquals(4, decoded["exotic_200_emperor"])
  }

  @Test
  fun empireAdventureAnd9000PlusCatalog_validatesAllNewSystems() {
    val mega = com.example.game.model.MegaContentCatalog
    val emp = com.example.game.model.EmpireAndAdventureCatalog
    assertTrue(
      "Expected >= 9000 total entries, got ${mega.totalCreativeCatalogEntries()}",
      mega.totalCreativeCatalogEntries() >= 9000
    )
    assertEquals(576, emp.reptileComboCount())
    assertEquals(16, emp.mythicCompanions.size)
    assertEquals(12, emp.empireFlags.size)
    assertEquals(12, emp.storyMissions.size)
    assertEquals(12, emp.vipCelebrities.size)
    assertEquals(8, emp.villaUpgrades.size)
    assertEquals(10, emp.tuningParts.size)
    assertEquals(10, emp.neonColors.size)
    assertEquals(8, emp.aquascapeThemes.size)
    assertEquals(8, emp.parrotRhythmTracks.size)
    assertEquals(8, emp.billboardSlots.size)

    assertEquals(600, com.example.game.model.GraphicsPreset.TURBO.maxRenderLongSidePx)
    assertTrue(WorldZone.entries.containsAll(listOf(
      WorldZone.MOON_BASE,
      WorldZone.TREASURE_ISLAND,
      WorldZone.AQUA_ZOO,
      WorldZone.LUXURY_VILLA
    )))
    assertEquals(
      com.example.game.model.EmpireRank.COSMIC_SOVEREIGN,
      emp.empireRankFor(reputation = 250, governedCountriesCount = 12)
    )
  }

  @Test
  fun hudControlLayout_codecAndPresets_roundTripSafely() {
    val custom = com.example.game.model.HudControlLayoutSettings(
      joystickSizeDp = 136f,
      controlsOpacity = 0.62f,
      buttonScale = 1.24f,
      lookSensitivity = 1.65f,
      floatingJoystick = true,
      swapLeftRightHands = true,
      showMinimap = false,
      joystickOffsetX = 48f,
      joystickOffsetY = -36f,
      utilityOffsetX = -18f,
      utilityOffsetY = 24f,
      actionOffsetX = -60f,
      actionOffsetY = -44f,
      minimapOffsetX = 95f,
      minimapOffsetY = 40f
    )
    val encoded = com.example.game.model.HudLayoutCodec.encode(custom)
    val decoded = com.example.game.model.HudLayoutCodec.decode(encoded)
    assertEquals(136f, decoded.joystickSizeDp, 0.01f)
    assertEquals(0.62f, decoded.controlsOpacity, 0.01f)
    assertEquals(1.24f, decoded.buttonScale, 0.01f)
    assertEquals(1.65f, decoded.lookSensitivity, 0.01f)
    assertTrue(decoded.floatingJoystick)
    assertTrue(decoded.swapLeftRightHands)
    assertEquals(false, decoded.showMinimap)
    assertEquals(48f, decoded.joystickOffsetX, 0.01f)
    assertEquals(-36f, decoded.joystickOffsetY, 0.01f)
    assertEquals(-60f, decoded.actionOffsetX, 0.01f)

    // Out-of-bounds values must clamp cleanly
    val clamped = com.example.game.model.HudControlLayoutSettings(
      joystickSizeDp = 999f,
      controlsOpacity = 0.01f,
      buttonScale = 9.0f,
      lookSensitivity = 0.05f
    ).normalized()
    assertEquals(152f, clamped.joystickSizeDp, 0.01f)
    assertEquals(0.35f, clamped.controlsOpacity, 0.01f)
    assertEquals(1.38f, clamped.buttonScale, 0.01f)
    assertEquals(0.45f, clamped.lookSensitivity, 0.01f)

    assertTrue(com.example.game.model.HudControlLayoutSettings.leftHandedPreset().swapLeftRightHands)
    assertTrue(com.example.game.model.HudControlLayoutSettings.bigEasyPreset().joystickSizeDp >= 125f)
    assertTrue(com.example.game.model.HudControlLayoutSettings.minimalPreset().floatingJoystick)
  }

  @Test
  fun combatArsenalAndSpecies9kPlus_validatesCountsSearchAndCodecs() {
    val sp = com.example.game.model.SpeciesCatalog
    assertTrue("Bird varieties must be >= 9,000 (actual=${sp.birdComboCount()})", sp.birdComboCount() >= 9_000)
    assertTrue("Fish varieties must be >= 9,000 (actual=${sp.fishComboCount()})", sp.fishComboCount() >= 9_000)
    assertTrue("Total bird+fish must be >= 18,000", sp.totalBirdAndFishVarieties() >= 18_000)
    assertEquals(sp.birdSpecies.size, sp.birdSpecies.map { it.id }.toSet().size)
    assertEquals(sp.birdMorphs.size, sp.birdMorphs.map { it.id }.toSet().size)
    assertEquals(sp.fishSpecies.size, sp.fishSpecies.map { it.id }.toSet().size)
    assertEquals(sp.fishVariants.size, sp.fishVariants.map { it.id }.toSet().size)

    val combat = com.example.game.model.CombatArsenalCatalog
    assertTrue("Combat arsenal must exceed 90,000 (actual=${combat.totalEntries()})", combat.totalEntries() >= 90_000)
    assertEquals(108_000, combat.totalEntries())
    assertEquals(16, combat.bosses.size)
    assertEquals(8, combat.bountyContracts.size)
    assertEquals(8, combat.cyberPetArmors.size)
    assertEquals(10, combat.elementalReactions.size)

    val firstItem = combat.itemAt(0)
    val midItem = combat.itemAt(54_321)
    val lastItem = combat.itemAt(combat.totalEntries() - 1)
    assertEquals(firstItem.id, combat.resolveById(firstItem.id)?.id)
    assertEquals(midItem.id, combat.resolveById(midItem.id)?.id)
    assertEquals(lastItem.id, combat.resolveById(lastItem.id)?.id)

    val zeroAllocPage = combat.searchPaged(
      categoryFilter = com.example.game.model.CombatCategory.VEHICLE,
      page = 2,
      pageSize = 24
    )
    assertEquals(18_000, zeroAllocPage.totalMatchingCount)
    assertEquals(24, zeroAllocPage.items.size)
    assertTrue(zeroAllocPage.items.all { it.category == com.example.game.model.CombatCategory.VEHICLE })

    val queryPage = combat.searchPaged(
      query = "Kuantum Katana",
      categoryFilter = com.example.game.model.CombatCategory.WEAPON,
      page = 0,
      pageSize = 20
    )
    assertTrue(queryPage.totalMatchingCount > 0)
    assertTrue(queryPage.items.all { it.name.contains("Katana") })

    val rxThermal = combat.resolveElementalReaction(
      com.example.game.model.CombatElement.FIRE,
      com.example.game.model.CombatElement.ICE
    )
    assertNotNull(rxThermal)
    assertTrue(rxThermal!!.bonusDamageMul >= 1.5f)

    val sampleLoadout = com.example.game.model.CombatLoadoutState(
      equippedWeaponId = midItem.id,
      forgeLevels = mapOf(midItem.id to 5),
      arenaPoints = 1250,
      bossesDefeated = 7,
      bountiesClaimed = setOf("bnt_pier", "bnt_alley"),
      ownedPetArmors = setOf("pet_pyro"),
      equippedPetArmorId = "pet_pyro",
      lootChestsPending = 3,
      totalDamageDealt = 48_920L
    )
    val encoded = com.example.game.model.CombatStateCodec.encode(sampleLoadout)
    val decoded = com.example.game.model.CombatStateCodec.decode(encoded)
    assertEquals(midItem.id, decoded.equippedWeaponId)
    assertEquals(5, decoded.forgeLevels[midItem.id])
    assertEquals(1250, decoded.arenaPoints)
    assertEquals(7, decoded.bossesDefeated)
    assertTrue("bnt_pier" in decoded.bountiesClaimed)
    assertEquals("pet_pyro", decoded.equippedPetArmorId)
    assertEquals(3, decoded.lootChestsPending)
    assertEquals(48_920L, decoded.totalDamageDealt)
  }

  @Test
  fun stairAndBlockWalkability_preventsInvisibleWallsAndBadSpawns() {
    val margin = 0.26f
    fun walkableWithMargin(x: Float, z: Float, floorY: Float): Boolean =
      WorldViewModel.isArchitectureWalkableAt(x, z, floorY) &&
        WorldViewModel.isArchitectureWalkableAt(x + margin, z, floorY) &&
        WorldViewModel.isArchitectureWalkableAt(x - margin, z, floorY) &&
        WorldViewModel.isArchitectureWalkableAt(x, z + margin, floorY) &&
        WorldViewModel.isArchitectureWalkableAt(x, z - margin, floorY)

    // Climb full staircase -> top landing bridge -> step north (-Z) onto 2nd floor loft with player margin
    val stairPoints = listOf(
      Triple(8.60f, 0.95f, 0.00f),
      Triple(9.60f, 0.95f, 1.03f),
      Triple(10.60f, 0.95f, 2.06f),
      Triple(11.60f, 0.95f, 3.09f),
      Triple(12.60f, 0.95f, 4.12f),
      Triple(13.15f, 0.95f, 4.12f),
      Triple(13.15f, 0.30f, 4.12f),
      Triple(13.15f, 0.10f, 4.12f),
      Triple(13.15f, -0.50f, 4.12f),
      Triple(11.20f, -2.50f, 4.12f)
    )
    stairPoints.forEach { (px, pz, fy) ->
      assertTrue(
        "Stair/landing point ($px, $pz, y=$fy) must be walkable with ±$margin margin",
        walkableWithMargin(px, pz, fy)
      )
    }

    // Shop doorway and left corridor past checkout counter must stay clear
    assertTrue("Shop doorway should be walkable", walkableWithMargin(6.50f, 2.00f, 0f))
    assertTrue("Left checkout corridor should be walkable", walkableWithMargin(5.20f, -2.00f, 0f))
    assertFalse("Solid checkout counter body should still block", WorldViewModel.isArchitectureWalkableAt(7.00f, -2.00f, 0f))

    // Aqua Zoo & Luxury Villa spawns must be clear with player margin (not inside tank/villa)
    assertTrue(
      "Aqua Zoo spawn must be clear with margin",
      walkableWithMargin(WorldZone.AQUA_ZOO.worldX, WorldZone.AQUA_ZOO.worldZ, 0f)
    )
    assertTrue(
      "Luxury Villa spawn must be clear with margin",
      walkableWithMargin(WorldZone.LUXURY_VILLA.worldX, WorldZone.LUXURY_VILLA.worldZ, 0f)
    )

    // Every land/platform WorldZone teleport target must land on walkable architecture
    WorldZone.entries
      .filter { it != WorldZone.OPEN_SEA }
      .forEach { zone ->
        val fy = if (zone == WorldZone.UPSTAIRS) 4.13f else 0f
        assertTrue(
          "Zone ${zone.name} at (${zone.worldX}, ${zone.worldZ}, y=$fy) must be walkable",
          WorldViewModel.isArchitectureWalkableAt(zone.worldX, zone.worldZ, fy)
        )
      }
  }

  @Test
  fun trafficPhysicsCutscenes120MAndFishingPoliceBank_validatesCleanly() {
    // 1. Moving traffic knockback collision physics
    val tm = com.example.game.model.CityTrafficManager
    tm.stepTraffic(simTimeSec = 1.0f, dt = 0.05f, trafficScale = 1f)
    val activePose = tm.poses.first { it.active && !it.stoppedAtLight }
    val impact = tm.checkPlayerCollision(
      px = activePose.x,
      pz = activePose.z,
      floorY = 0f,
      isFlying = false,
      playerMargin = 0.35f
    )
    assertTrue("Direct overlap with moving traffic vehicle must trigger impact", impact.hit)
    assertTrue("Impact must impart strong knockback velocity", kotlin.math.hypot(impact.knockVx, impact.knockVz) > 5f)
    val flyingSafe = tm.checkPlayerCollision(
      px = activePose.x,
      pz = activePose.z,
      floorY = 8f,
      isFlying = true,
      playerMargin = 0.35f
    )
    assertFalse("Flying overhead must not collide with ground vehicles", flyingSafe.hit)

    // 2. Cinematic Cutscene 3D spline evaluation
    assertEquals(5, com.example.game.model.CutsceneCatalog.cutscenes.size)
    val grand = com.example.game.model.CutsceneCatalog.byId("grand_opening")
    val pStart = com.example.game.model.CutsceneCatalog.evaluateCameraPose(grand, 0f)
    val pEnd = com.example.game.model.CutsceneCatalog.evaluateCameraPose(grand, grand.totalDurationSec)
    assertEquals(0f, pStart.progress, 0.01f)
    assertEquals(1f, pEnd.progress, 0.01f)
    assertTrue(pStart.subtitle.isNotBlank())

    // 3. 120,000,000+ zero-allocation procedural universe catalog
    val uni = com.example.game.model.ProceduralUniverseCatalog
    assertTrue(com.example.game.model.ProceduralUniverseCatalog.TOTAL_UNIVERSE_ITEMS >= 120_000_000L)
    val e0 = uni.generateByIndex(0L)
    val eHigh = uni.generateByIndex(119_999_999L)
    assertNotEquals(e0.serialCode, eHigh.serialCode)
    val page = uni.samplePage(page = 3, pageSize = 10, categoryFilter = com.example.game.model.ProceduralCategory.FISH_SUBSPECIES)
    assertEquals(10, page.size)
    assertTrue(page.all { it.category == com.example.game.model.ProceduralCategory.FISH_SUBSPECIES })

    // 4. ExtraSimCodec round-trip + Police Rank + Fishing Bait/Hotspot
    val sim = com.example.game.model.ExtraSimState(
      creditScore = 785,
      termDepositPrincipal = 1200,
      termDepositMaturityDay = 10,
      termDepositBonusPct = 65,
      safeDepositGold = 900,
      hasInsurancePolicy = true,
      policePoints = 270,
      patrolsCompleted = 5,
      cctvSolvedCount = 3,
      impoundedVehicle = "FAMILY_SEDAN",
      bestFishWeightKg = 18.45f,
      bestFishName = "Dev Koi",
      seenCutscenesCsv = "grand_opening,first_flight"
    )
    val decoded = com.example.game.model.ExtraSimCodec.decode(com.example.game.model.ExtraSimCodec.encode(sim))
    assertEquals(785, decoded.creditScore)
    assertEquals(1200, decoded.termDepositPrincipal)
    assertTrue(decoded.hasInsurancePolicy)
    assertEquals(270, decoded.policePoints)
    assertEquals(18.45f, decoded.bestFishWeightKg, 0.01f)
    assertEquals("Dev Koi", decoded.bestFishName)
    assertEquals(com.example.game.model.PoliceRankTier.CHIEF_INSPECTOR, com.example.game.model.PoliceRankTier.forPoints(270))
    assertTrue(com.example.game.model.FishingHotspot.DEEP_CHANNEL.weightBonusMul > com.example.game.model.FishingHotspot.PIER_SHALLOWS.weightBonusMul)
    assertTrue(com.example.game.model.FishingBaitType.GOLDEN_SPOON.rarityBonus > com.example.game.model.FishingBaitType.BREAD_DOUGH.rarityBonus)
  }
}
