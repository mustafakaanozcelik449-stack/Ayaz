package com.example.game.data

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.room.withTransaction
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.game.model.BirdPersonality
import com.example.game.model.CreatureKind
import com.example.game.model.HabitatType
import com.example.game.model.Sex
import com.example.game.model.WorldZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WorldRepository(context: Context) {

    private val migration8To9 = object : Migration(8, 9) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE player_state ADD COLUMN governedCountriesJson TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE player_state ADD COLUMN interworldShipmentsJson TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE player_state ADD COLUMN activeDecreesCsv TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE player_state ADD COLUMN worldTradeDealsDone INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE player_state ADD COLUMN weddingsRaided INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE player_state ADD COLUMN treasuryGold INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE player_state ADD COLUMN cosmicStocksCsv TEXT NOT NULL DEFAULT 'LUNR:220:220:0,MARS:380:380:0,ATLN:540:540:0,QNTX:860:860:0'")
        }
    }

    private val migration9To10 = object : Migration(9, 10) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE player_state ADD COLUMN feedStockCsv TEXT NOT NULL DEFAULT 'bird_seed_classic:20,fish_flake_classic:20,bird_golden_millet:3'")
            db.execSQL("ALTER TABLE player_state ADD COLUMN activeBirdFeedId TEXT NOT NULL DEFAULT 'bird_seed_classic'")
            db.execSQL("ALTER TABLE player_state ADD COLUMN activeFishFeedId TEXT NOT NULL DEFAULT 'fish_flake_classic'")
            db.execSQL("ALTER TABLE player_state ADD COLUMN usedFeedIdsCsv TEXT NOT NULL DEFAULT 'bird_seed_classic,fish_flake_classic'")
        }
    }

    private val migration10To11 = object : Migration(10, 11) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE player_state ADD COLUMN empireName TEXT NOT NULL DEFAULT 'Altın Kanat İmparatorluğu'")
            db.execSQL("ALTER TABLE player_state ADD COLUMN empireFlagId TEXT NOT NULL DEFAULT 'flag_crescent_gold'")
            db.execSQL("ALTER TABLE player_state ADD COLUMN empireCurrencyName TEXT NOT NULL DEFAULT 'Altın'")
            db.execSQL("ALTER TABLE player_state ADD COLUMN billboardsCsv TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE player_state ADD COLUMN villaOwned INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE player_state ADD COLUMN villaUpgradesCsv TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE player_state ADD COLUMN tuningUpgradesCsv TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE player_state ADD COLUMN activeNeonColorId TEXT NOT NULL DEFAULT 'none'")
            db.execSQL("ALTER TABLE player_state ADD COLUMN plateText TEXT NOT NULL DEFAULT 'TR-01'")
            db.execSQL("ALTER TABLE player_state ADD COLUMN gadgetsCsv TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE player_state ADD COLUMN jetpackEnabled INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE player_state ADD COLUMN activeCompanionId TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE player_state ADD COLUMN ownedReptilesCsv TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE player_state ADD COLUMN ownedCompanionsCsv TEXT NOT NULL DEFAULT ''")
            db.execSQL("ALTER TABLE player_state ADD COLUMN storyMissionIndex INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE player_state ADD COLUMN storyProgress INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE player_state ADD COLUMN zooTicketsLevel INTEGER NOT NULL DEFAULT 1")
            db.execSQL("ALTER TABLE player_state ADD COLUMN zooTicketBankGold INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE player_state ADD COLUMN moonCrystals INTEGER NOT NULL DEFAULT 0")
            db.execSQL("ALTER TABLE player_state ADD COLUMN treasureChestsOpened INTEGER NOT NULL DEFAULT 0")
        }
    }

    private val migration11To12 = object : Migration(11, 12) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE player_state ADD COLUMN hudLayoutJson TEXT NOT NULL DEFAULT ''")
        }
    }

    private val migration12To13 = object : Migration(12, 13) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE player_state ADD COLUMN combatStateJson TEXT NOT NULL DEFAULT ''")
        }
    }

    private val migration13To14 = object : Migration(13, 14) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE player_state ADD COLUMN extraSimJson TEXT NOT NULL DEFAULT ''")
        }
    }

    private val db: AppGameDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppGameDatabase::class.java,
        "kus_akva_world.db"
    ).addMigrations(migration8To9, migration9To10, migration10To11, migration11To12, migration12To13, migration13To14).fallbackToDestructiveMigration().build()

    val habitatDao = db.habitatDao()
    val creatureDao = db.creatureDao()
    val eggFryDao = db.eggFryDao()
    val sandboxDao = db.sandboxDao()
    val playerStateDao = db.playerStateDao()

    data class LoadedWorld(
        val player: PlayerStateEntity,
        val habitats: List<HabitatEntity>,
        val creatures: List<CreatureEntity>,
        val eggs: List<EggFryEntity>,
        val tiles: List<SandboxTileEntity>
    )

    suspend fun loadOrSeedWorld(): LoadedWorld = withContext(Dispatchers.IO) {
        var player = playerStateDao.getNow()
        var habitats = habitatDao.getAllNow()
        var creatures = creatureDao.getAllNow()
        var eggs = eggFryDao.getAllNow()
        var tiles = sandboxDao.getAllNow()

        if (player == null || habitats.isEmpty()) {
            player = PlayerStateEntity()
            playerStateDao.save(player)

            // Humble starter shop setup: 1 starter cage (cap 2) + 1 nano tank (cap 6), 0 creatures so player builds from scratch
            habitatDao.upsert(
                HabitatEntity(
                    zone = WorldZone.SHOP,
                    type = HabitatType.CAGE_STARTER,
                    title = "Başlangıç Kafesi",
                    gridX = 3,
                    gridY = -6,
                    cleanliness = 100f,
                    foodLevel = 100f,
                    waterFreshness = 100f,
                    hasBath = false,
                    hasCuttlebone = false,
                    toysCsv = "salincak"
                )
            )
            habitatDao.upsert(
                HabitatEntity(
                    zone = WorldZone.SHOP,
                    type = HabitatType.TANK_NANO,
                    title = "Başlangıç Akvaryumu",
                    gridX = 10,
                    gridY = -6,
                    substrateType = "SILICA",
                    tempC = 24.5f,
                    targetTempC = 25.0f,
                    ph = 7.0f,
                    ammonia = 0.0f,
                    nitrite = 0.0f,
                    nitrate = 4.0f,
                    bacteriaLevel = 80f,
                    oxygen = 95f,
                    plantsCsv = "anubias"
                )
            )

            // Seed scenic props across the expanded XL neighborhood & gardens
            val starterTiles = mutableListOf(
                SandboxTileEntity("17,-14", 17, -14, WorldZone.SANDBOX, "tree_sakura"),
                SandboxTileEntity("24,-15", 24, -15, WorldZone.SANDBOX, "tree_olive"),
                SandboxTileEntity("30,-14", 30, -14, WorldZone.SANDBOX, "tree_palm"),
                SandboxTileEntity("17,-7", 17, -7, WorldZone.SANDBOX, "tree_sakura"),
                SandboxTileEntity("29,-7", 29, -7, WorldZone.SANDBOX, "tree_olive"),
                SandboxTileEntity("16,-2", 16, -2, WorldZone.SANDBOX, "decor_lantern"),
                SandboxTileEntity("22,-2", 22, -2, WorldZone.SANDBOX, "decor_lantern"),
                SandboxTileEntity("24,-1", 24, -1, WorldZone.SANDBOX, "decor_gazebo"),
                SandboxTileEntity("22,-10", 22, -10, WorldZone.SANDBOX, "decor_fountain"),
                SandboxTileEntity("-23,11", -23, 11, WorldZone.STREET, "decor_fountain"),
                SandboxTileEntity("-21,3", -21, 3, WorldZone.STREET, "tree_sakura"),
                SandboxTileEntity("1,11", 1, 11, WorldZone.STREET, "decor_gazebo"),
                SandboxTileEntity("-4,3", -4, 3, WorldZone.STREET, "tree_sakura"),
                SandboxTileEntity("12,3", 12, 3, WorldZone.STREET, "tree_olive"),
                SandboxTileEntity("36,-14", 36, -14, WorldZone.SANDBOX, "tree_sakura"),
                SandboxTileEntity("44,-14", 44, -14, WorldZone.SANDBOX, "tree_palm"),
                SandboxTileEntity("4,3", 4, 3, WorldZone.STREET, "decor_lantern"),
                SandboxTileEntity("9,3", 9, 3, WorldZone.STREET, "decor_lantern"),
                SandboxTileEntity("36,3", 36, 3, WorldZone.STREET, "decor_lantern"),
                SandboxTileEntity("45,3", 45, 3, WorldZone.STREET, "decor_lantern")
            )
            sandboxDao.upsertAll(starterTiles)

            habitats = habitatDao.getAllNow()
            creatures = creatureDao.getAllNow()
            eggs = eggFryDao.getAllNow()
            tiles = sandboxDao.getAllNow()
        }

        LoadedWorld(player, habitats, creatures, eggs, tiles)
    }

    suspend fun saveWorldSnapshot(
        player: PlayerStateEntity,
        habitats: List<HabitatEntity>,
        creatures: List<CreatureEntity>,
        eggs: List<EggFryEntity>,
        removedCreatureIds: List<Long> = emptyList()
    ) = withContext(Dispatchers.IO) {
        db.withTransaction {
            playerStateDao.save(player.copy(lastSavedMs = System.currentTimeMillis()))
            habitatDao.upsertAll(habitats)
            if (removedCreatureIds.isNotEmpty()) {
                creatureDao.deleteByIds(removedCreatureIds)
            }
            creatureDao.upsertAll(creatures)
            eggFryDao.upsertAll(eggs)
        }
    }
}
