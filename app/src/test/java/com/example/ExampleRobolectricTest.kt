package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Kuş ve Akva Dünyası", appName)
  }

  @Test
  fun `starter repository seeds humble balance with zero creatures`() = kotlinx.coroutines.runBlocking {
    val context = ApplicationProvider.getApplicationContext<Context>()
    context.deleteDatabase("kus_akva_world.db")
    val repo = com.example.game.data.WorldRepository(context)
    val loaded = repo.loadOrSeedWorld()
    assertEquals(220, loaded.player.gold)
    assertEquals(2, loaded.habitats.size)
    assertEquals(0, loaded.creatures.size)
    assertEquals(0, loaded.eggs.size)
  }

  @Test
  fun `appUpdater parses GitHub release json`() {
    val sampleJson = """
      {
        "tag_name": "v1.2-b8",
        "name": "Kuş & Akvaryum Dünyası v1.2",
        "body": "Sürüm: v1.2 (versionCode: 2)\nYeni tekne ve harita iyileştirmeleri",
        "draft": false,
        "prerelease": false,
        "published_at": "2026-12-11T10:00:00Z",
        "assets": [
          {
            "name": "version.json",
            "browser_download_url": "https://github.com/mustafakaanozcelik449-stack/Ayaz/releases/download/v1.2-b8/version.json",
            "size": 120,
            "updated_at": "2026-12-11T10:01:00Z"
          },
          {
            "name": "KusAkvaDunyasi-latest.apk",
            "browser_download_url": "https://github.com/mustafakaanozcelik449-stack/Ayaz/releases/download/v1.2-b8/KusAkvaDunyasi-latest.apk",
            "size": 45000000,
            "updated_at": "2026-12-11T10:02:00Z"
          }
        ]
      }
    """.trimIndent()

    val parsed = com.example.game.update.AppUpdater.parseReleaseJson(sampleJson, fallbackVersionCode = 1)
    org.junit.Assert.assertNotNull(parsed)
    assertEquals(2, parsed!!.versionCode)
    assertEquals("1.2", parsed.versionName)
    org.junit.Assert.assertTrue(parsed.apkDownloadUrl.endsWith("KusAkvaDunyasi-latest.apk"))
    org.junit.Assert.assertNotNull(parsed.versionJsonUrl)
  }

  @Test
  fun `megaCatalog auction json round-trip and Room v8 persistence work locally`() = kotlinx.coroutines.runBlocking {
    val mega = com.example.game.model.MegaContentCatalog
    val lots = mega.generateDailyAuctionLots(day = 4)
    val encoded = mega.encodeAuctionLots(lots)
    val decoded = mega.decodeAuctionLots(encoded)
    assertEquals(lots.size, decoded.size)
    assertEquals(lots.first().id, decoded.first().id)

    val context = ApplicationProvider.getApplicationContext<Context>()
    context.deleteDatabase("kus_akva_world.db")
    val repo = com.example.game.data.WorldRepository(context)
    val loaded = repo.loadOrSeedWorld()
    val updated = loaded.player.copy(
      graphicsPreset = "ECO",
      targetFps = 45,
      tiltSteering = true,
      weather = "STORM",
      collectedRelicsCsv = "relic_merkez_0,relic_merkez_1",
      trophiesCsv = "trophy_0_song",
      auctionLotsJson = encoded
    )
    repo.playerStateDao.save(updated)
    val reloaded = repo.playerStateDao.getNow()
    assertEquals("ECO", reloaded?.graphicsPreset)
    assertEquals(45, reloaded?.targetFps)
    assertEquals(true, reloaded?.tiltSteering)
    assertEquals("STORM", reloaded?.weather)
    assertEquals("relic_merkez_0,relic_merkez_1", reloaded?.collectedRelicsCsv)
    assertEquals("trophy_0_song", reloaded?.trophiesCsv)
  }
}
