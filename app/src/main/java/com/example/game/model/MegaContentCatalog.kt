package com.example.game.model

import androidx.compose.ui.graphics.Color
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.roundToInt

enum class WorldRelicKind(val label: String, val color: Color) {
    GOLDEN_FEATHER("Altın Tüy", Color(0xFFFFD54F)),
    SEA_PEARL("Deniz İncisi", Color(0xFF4DD0E1)),
    RARE_FOSSIL("Antik Kuş Halkası", Color(0xFFFF8A65)),
    ZEN_CRYSTAL("Koleksiyon Kristali", Color(0xFFCE93D8))
}

data class WorldRelicDef(
    val id: String,
    val cityId: String,
    val title: String,
    val districtHint: String,
    val kind: WorldRelicKind,
    val worldX: Float,
    val worldY: Float,
    val worldZ: Float,
    val rewardGold: Int,
    val xpReward: Int
)

data class ContestDivisionDef(
    val id: String,
    val title: String,
    val kind: CreatureKind,
    val focusStat: String,
    val entryFee: Int,
    val firstPrizeGold: Int,
    val trophyId: String,
    val trophyTitle: String,
    val minLevel: Int,
    val description: String
)

data class ContestEntryResult(
    val divisionTitle: String,
    val creatureName: String,
    val score: Int,
    val placement: Int, // 1 = 1st, 2 = 2nd, 3 = 3rd, 4 = participant
    val rewardGold: Int,
    val trophyUnlocked: String?,
    val breakdown: String
)

data class RivalTycoonDef(
    val id: String,
    val name: String,
    val cityId: String,
    val title: String,
    val shopName: String,
    val netWorthGold: Int,
    val shopRating: Float,
    val specialtyKind: CreatureKind,
    val signatureSpeciesId: String,
    val signatureVariantId: String,
    val signaturePrice: Int,
    val accentColor: Color,
    val motto: String
)

data class AuctionLot(
    val id: String,
    val sellerName: String,
    val kind: CreatureKind,
    val speciesId: String,
    val morphOrVariantId: String,
    val petName: String,
    val currentBid: Int,
    val buyoutPrice: Int,
    val bondLevel: Int,
    val rareTag: String,
    val isPlayerListing: Boolean = false
)

object MegaContentCatalog {

    // 120 Unique Teachable Parrot Phrases & Songs
    val parrotMasterPhrases: List<String> = listOf(
        "Günaydın!", "Hoş geldiniz!", "İndirim var!", "Cici kuş!", "Aşkım!",
        "Taze dal darı!", "Akvaryuma bak!", "Kral dükkan!", "Maşallah!", "Fıstık gibi!",
        "Kahve ister misin?", "Güzelim benim!", "Şampiyon!", "Pazarlık yapılır!", "İyi akşamlar!",
        "Gülümse!", "Öpücük ver!", "Cicikuş şarkı söyler!", "Kanat aç!", "Yıldızlı vitrin!",
        "Altın kafes!", "Koi göleti harika!", "Mercanlar parlıyor!", "VIP müşteri geldi!", "Buyurun efendim!",
        "Harika bir gün!", "Saka gibi öterim!", "Dans zamanı!", "Çaylar benden!", "Uçmaya hazır!",
        "İzmir rüzgarı!", "Antalya güneşi!", "Tokyo incisi!", "Miami palmiyesi!", "Dubai altını!",
        "Maviş selam yollar!", "Taze su lütfen!", "Bana darı getir!", "Alkış!", "Süper yıldız!",
        "Islık çal!", "Neşeli sabahlar!", "Korsan papağan!", "Kaptan selamı!", "Gökkuşağı tüyü!",
        "Mutasyon harikası!", "Birinci olduk!", "Kupa bizim!", "Huzurlu dükkan!", "Müşteri kraldır!",
        "Bakımlı kuş mutlu kuş!", "Tertemiz su!", "Sümbül Ara dostum!", "Jako düşünüyor...", "Kakadu dansı!",
        "Güvenli dükkan!", "Hırsız giremez!", "Yolun açık olsun!", "Denizler bizim!", "Gökyüzü özgürlük!",
        "Tukan gagası şık!", "Bülbül sesi şifa!", "Koi şans getirir!", "Altın kural: Sevgi!", "Yeni yavru geliyor!",
        "Yumurta sıcak!", "Kargo yolda!", "Kod 4 haneli!", "Kaptan dümeni tut!", "Rüzgar arkamızda!",
        "Okyanus ötesi!", "Zirveye uçuyoruz!", "Taze marul zamanı!", "Elma dilimi ver!", "Güneş doğuyor!",
        "İyi geceler yıldızlar!", "Uyku örtüsü vakti!", "Sabah melodisi!", "Şube açıldı!", "Zincir büyüyor!",
        "Müdür iş başında!", "Kasa bereketli!", "Hızlı teslimat!", "Süper kurye geldi!", "Müzayede başlıyor!",
        "Son teklif kimde?", "Nadir gen bulundu!", "Albino incisi!", "Lutino güneşi!", "Opalin rüyası!",
        "Denizatı dansı!", "Puffer şişti!", "Mandarin renkleri!", "Sakura yağıyor!", "Botanik bahçe cennet!",
        "Çeşme başında serinlik!", "Salıncak sallanıyor!", "Zil çaldı yem vakti!", "Selam komşu!", "Biletler hazır!",
        "Uçuş izni tamam!", "Pist açık kaptan!", "Deniz feneri yanıyor!", "Yıldızlar parlıyor!", "Koleksiyon tamam!",
        "Eser bulundu!", "Jüri alkışlıyor!", "Büyük ödül bizim!", "Usta yetiştirici!", "Sağlıklı yaşam!",
        "Veteriner kontrolü tam!", "Tertemiz filtre!", "Oksijen baloncukları!", "Bitkili cennet!", "Karides çalışıyor!",
        "Salyangoz parlatıyor!", "Sevimli bıldırcın!", "Zıpzıp Kakariki!", "Gülen Kookaburra!", "Efsane Mağaza!"
    )

    // 60 Distinct Contest Divisions & Exhibition Trophies
    val contestDivisions: List<ContestDivisionDef> = run {
        val prefixes = listOf(
            "Anadolu", "Ege Kordon", "Akdeniz", "Tokyo İmparatorluk", "Miami Resif",
            "Dubai Altın", "Bahar Festivali", "Kraliyet Kupası", "Büyük Usta", "Şampiyonlar",
            "Karadeniz Yıldızı", "Botanik Bahçe", "Okyanus Ötesi", "Elit Yetiştirici", "Efsaneler"
        )
        val categories = listOf(
            Quad("song", "Ötüş ve Ses Güzelliği", CreatureKind.BIRD, "Ses & Mutluluk", 40, 220, 1),
            Quad("talk", "Konuşkan Papağan Gösterisi", CreatureKind.BIRD, "Öğrenilen Kelime", 60, 320, 2),
            Quad("morph", "Nadir Mutasyon & Tüy Güzelliği", CreatureKind.BIRD, "Genetik Nadirlik", 80, 420, 3),
            Quad("aqua", "Şampiyon Akvaryum & Koi Kupası", CreatureKind.FISH, "Sağlık & Varyant", 55, 340, 1)
        )
        buildList {
            prefixes.forEachIndexed { pIdx, pName ->
                categories.forEachIndexed { cIdx, cat ->
                    val id = "contest_${pIdx}_${cat.a}"
                    val entryFee = cat.e + pIdx * 25
                    val prize = cat.f + pIdx * 110
                    add(
                        ContestDivisionDef(
                            id = id,
                            title = "$pName • ${cat.b}",
                            kind = cat.c,
                            focusStat = cat.d,
                            entryFee = entryFee,
                            firstPrizeGold = prize,
                            trophyId = "trophy_${pIdx}_${cat.a}",
                            trophyTitle = "$pName ${cat.b} Kupası",
                            minLevel = (cat.g + pIdx / 2).coerceAtMost(14),
                            description = "${cat.d} odaklı büyük jüri yarışması. 1. olana kupa plaketi ve altın ödülü!"
                        )
                    )
                }
            }
        }
    }

    private data class Quad(
        val a: String,
        val b: String,
        val c: CreatureKind,
        val d: String,
        val e: Int,
        val f: Int,
        val g: Int
    )

    // 180 Collectible 3D World Relics (30 per city across all 6 cities!)
    val worldRelics: List<WorldRelicDef> = run {
        val spots = listOf(
            Triple("Sahil İskelesi Fener Yanı", -22.5f to 0.85f, 30.0f),
            Triple("İskele Rıhtım Ucu", 11.8f to 0.85f, 26.2f),
            Triple("Botanik Bahçe Çardak", 24.0f to 0.85f, -3.5f),
            Triple("Veteriner Kliniği Ön Bahçe", 45.2f to 0.85f, 2.5f),
            Triple("Oto Galeri Arka Avlu", 68.5f to 0.85f, 2.8f),
            Triple("Polis Karakolu Önü", -46.5f to 0.85f, 3.0f),
            Triple("Banka Meydanı Kolonları", -32.0f to 0.85f, 2.2f),
            Triple("Ticaret Limanı Konteyner", 52.0f to 0.85f, 15.0f),
            Triple("Helipad Pisti Kenarı", -28.0f to 0.85f, 13.5f),
            Triple("Merkez Göl Parkı Kıyısı", -6.0f to 0.85f, -44.5f),
            Triple("Merkez Park Çardak Bankı", 24.0f to 0.85f, -44.5f),
            Triple("Kuzey Villa Bulvarı", 12.0f to 0.85f, -88.0f),
            Triple("Lojistik Merkezi Kavşağı", 84.0f to 0.85f, -46.0f),
            Triple("Havalimanı Pist Sonu", -104.0f to 0.85f, -57.0f),
            Triple("Doğu Gökdelen Meydanı", 136.0f to 0.85f, -34.0f),
            Triple("Stadyum Orta Saha", -152.0f to 0.85f, -222.0f),
            Triple("Doğu Marina Rıhtımı", 262.0f to 0.85f, 6.0f),
            Triple("Batı Sahil Yürüyüş Yolu", -142.0f to 0.85f, 4.0f),
            Triple("Üniversite Kampüs Parkı", -22.0f to 0.85f, -150.0f),
            Triple("2. Kat Balkon Terası", 5.0f to 4.95f, 3.2f),
            Triple("Sahil Çay Çardağı Yanı", 1.0f to 0.85f, 11.4f),
            Triple("Ana Dükkan Çatı Terası", -4.5f to 4.95f, -4.5f),
            Triple("Kuzey Orman Yürüyüş Yolu", -48.0f to 0.85f, -104.0f),
            Triple("Havalimanı Hangar Kapısı", -124.0f to 0.85f, -56.0f),
            Triple("Merkez Göl Kuzey Adacığı", 10.0f to 0.85f, -70.0f),
            Triple("Doğu Finans Kuleleri Bahçesi", 158.0f to 0.85f, -72.0f),
            Triple("Stadyum Güney Tribün Girişi", -152.0f to 0.85f, -198.0f),
            Triple("Lojistik Rampa Üstü", 78.0f to 0.85f, -64.0f),
            Triple("Batı Palmiye Kavşağı", -84.0f to 0.85f, 5.5f),
            Triple("Üniversite Kütüphane Avlusu", -16.0f to 0.85f, -162.0f)
        )
        val kinds = WorldRelicKind.entries
        buildList {
            for (city in CityAndChainCatalog.playableCities) {
                spots.forEachIndexed { idx, (label, xy, z) ->
                    val kind = kinds[(idx + city.id.hashCode().let { abs(it) }) % kinds.size]
                    val bonus = 65 + city.marketBonusPct + (idx * 6)
                    add(
                        WorldRelicDef(
                            id = "relic_${city.id.lowercase()}_$idx",
                            cityId = city.id,
                            title = "${city.name} ${kind.label} #${idx + 1}",
                            districtHint = label,
                            kind = kind,
                            worldX = xy.first,
                            worldY = xy.second,
                            worldZ = z,
                            rewardGold = bonus,
                            xpReward = 22 + idx * 2
                        )
                    )
                }
            }
        }
    }

    // 12 Rival Master Tycoons (2 per City — World Champions & Visitable Showrooms)
    val rivalTycoons: List<RivalTycoonDef> = listOf(
        RivalTycoonDef(
            id = "rival_ayaz",
            name = "Usta Ayaz",
            cityId = "MERKEZ",
            title = "Marmara Yetiştirici Şampiyonu",
            shopName = "Ayaz Kanat & Resif Atölyesi",
            netWorthGold = 4200,
            shopRating = 4.6f,
            specialtyKind = CreatureKind.BIRD,
            signatureSpeciesId = "cockatiel",
            signatureVariantId = "lutino",
            signaturePrice = 620,
            accentColor = Color(0xFF26A69A),
            motto = "Sabırlı bakım her zaman nadide yavru getirir."
        ),
        RivalTycoonDef(
            id = "rival_selim",
            name = "Kaptan Selim",
            cityId = "MERKEZ",
            title = "Boğaz Akvaryum Mimarı",
            shopName = "Haliç Kristal Akvaryum",
            netWorthGold = 6400,
            shopRating = 4.6f,
            specialtyKind = CreatureKind.FISH,
            signatureSpeciesId = "electric_blue_acara",
            signatureVariantId = "sapphire_fin",
            signaturePrice = 780,
            accentColor = Color(0xFF0284C7),
            motto = "Doğal bitki ve temiz akıntı akvaryumun kalbidir."
        ),
        RivalTycoonDef(
            id = "rival_kemal",
            name = "Kordon Üstadı Kemal",
            cityId = "IZMIR",
            title = "Ege Ötücü Kuş Duayeni",
            shopName = "Kordon Melodi Kuş Evi",
            netWorthGold = 8900,
            shopRating = 4.7f,
            specialtyKind = CreatureKind.BIRD,
            signatureSpeciesId = "nightingale",
            signatureVariantId = "sunburst_gold",
            signaturePrice = 940,
            accentColor = Color(0xFF00897B),
            motto = "İzmir rüzgarında öten bülbülün sesi paha biçilmez."
        ),
        RivalTycoonDef(
            id = "rival_leyla",
            name = "Biyolog Leyla",
            cityId = "IZMIR",
            title = "Ege Karides & Bitki Uzmanı",
            shopName = "Alsancak Nano Resif",
            netWorthGold = 11500,
            shopRating = 4.8f,
            specialtyKind = CreatureKind.FISH,
            signatureSpeciesId = "redtail_shrimp",
            signatureVariantId = "sakura_blush",
            signaturePrice = 860,
            accentColor = Color(0xFFE11D48),
            motto = "Küçük karidesler büyük bir ekosistem kurar."
        ),
        RivalTycoonDef(
            id = "rival_defne",
            name = "Kraliçe Defne",
            cityId = "ANTALYA",
            title = "Akdeniz Tropikal Papağan Ustası",
            shopName = "Tropik Kaleiçi Voliyeri",
            netWorthGold = 14800,
            shopRating = 4.8f,
            specialtyKind = CreatureKind.BIRD,
            signatureSpeciesId = "sun_conure",
            signatureVariantId = "rainbow",
            signaturePrice = 1380,
            accentColor = Color(0xFFFB8C00),
            motto = "Güneşin renkleri tüylerde yaşar!"
        ),
        RivalTycoonDef(
            id = "rival_burak",
            name = "Usta Burak",
            cityId = "ANTALYA",
            title = "Akdeniz Tukan & Konur Koleksiyoneri",
            shopName = "Konyaaltı Palmiye Bahçesi",
            netWorthGold = 18600,
            shopRating = 4.8f,
            specialtyKind = CreatureKind.BIRD,
            signatureSpeciesId = "toucan",
            signatureVariantId = "saffron_blaze",
            signaturePrice = 2450,
            accentColor = Color(0xFFF59E0B),
            motto = "Tropikal bahçenin neşesi egzotik kanatlardır."
        ),
        RivalTycoonDef(
            id = "rival_kenji",
            name = "Sensei Kenji",
            cityId = "TOKYO",
            title = "Niigata Şampiyon Koi Ustası",
            shopName = "Sakura Zen Aquascape",
            netWorthGold = 24500,
            shopRating = 4.9f,
            specialtyKind = CreatureKind.FISH,
            signatureSpeciesId = "koi",
            signatureVariantId = "koi_tancho",
            signaturePrice = 1750,
            accentColor = Color(0xFF1E88E5),
            motto = "Su ne kadar berraksa Koi o kadar asil yüzer."
        ),
        RivalTycoonDef(
            id = "rival_hana",
            name = "Sakura Hanım Hana",
            cityId = "TOKYO",
            title = "Shibuya Mini Papağan Stilisti",
            shopName = "Harajuku Renkli Kanat",
            netWorthGold = 29400,
            shopRating = 4.9f,
            specialtyKind = CreatureKind.BIRD,
            signatureSpeciesId = "kakariki",
            signatureVariantId = "glacier_frost",
            signaturePrice = 1620,
            accentColor = Color(0xFFEC4899),
            motto = "Her nadir mutasyon yaşayan bir sanat eseridir."
        ),
        RivalTycoonDef(
            id = "rival_elena",
            name = "Kaptan Elena",
            cityId = "MIAMI",
            title = "Atlas Resif Koleksiyoneri",
            shopName = "Miami Turkuaz Resif Galerisi",
            netWorthGold = 34200,
            shopRating = 4.9f,
            specialtyKind = CreatureKind.FISH,
            signatureSpeciesId = "discus",
            signatureVariantId = "turquoise_disc",
            signaturePrice = 2150,
            accentColor = Color(0xFF00BFA5),
            motto = "Mercan resiflerinin parlaklığı tüm okyanusa bedel."
        ),
        RivalTycoonDef(
            id = "rival_mateo",
            name = "Denizci Mateo",
            cityId = "MIAMI",
            title = "Mercan Denizatı & Ejder Ustası",
            shopName = "Biscayne Denizatı Kulübü",
            netWorthGold = 41500,
            shopRating = 4.9f,
            specialtyKind = CreatureKind.FISH,
            signatureSpeciesId = "mandarin_dragonet",
            signatureVariantId = "biolum_teal",
            signaturePrice = 2680,
            accentColor = Color(0xFF06B6D4),
            motto = "Derin suların renkleri karanlıkta bile parlar."
        ),
        RivalTycoonDef(
            id = "rival_tarik",
            name = "İmparator Tarık",
            cityId = "DUBAI",
            title = "Küresel VIP Mutasyon Lideri",
            shopName = "Al-Qasr Altın Kuş Sarayı",
            netWorthGold = 52000,
            shopRating = 5.0f,
            specialtyKind = CreatureKind.BIRD,
            signatureSpeciesId = "hyacinth_macaw",
            signatureVariantId = "obsidian_flare",
            signaturePrice = 6900,
            accentColor = Color(0xFFD4AF37),
            motto = "Yalnızca en nadir genetik mutasyonlar zirveye yakışır."
        ),
        RivalTycoonDef(
            id = "rival_zeynep",
            name = "Sultan Zeynep",
            cityId = "DUBAI",
            title = "Dünya Arowana & Ejder Şampiyonu",
            shopName = "Burj Safir Akvaryum Sarayı",
            netWorthGold = 61000,
            shopRating = 5.0f,
            specialtyKind = CreatureKind.FISH,
            signatureSpeciesId = "arowana",
            signatureVariantId = "obsidian_gold",
            signaturePrice = 7400,
            accentColor = Color(0xFFF59E0B),
            motto = "Altın zırhlı Arowana, gerçek bir koleksiyon tacının incisi."
        )
    )

    fun generateDailyAuctionLots(day: Int): List<AuctionLot> {
        val birds = SpeciesCatalog.birdSpecies
        val morphs = SpeciesCatalog.birdMorphs
        val fish = SpeciesCatalog.fishSpecies
        val variants = SpeciesCatalog.fishVariants
        val sellers = rivalTycoons.map { it.name } + listOf("Dünya Kuş Vakfı", "Akva Koleksiyon Kulübü")
        return buildList {
            for (i in 0 until 6) {
                val seed = abs(day * 137 + i * 79 + 19)
                val isBird = i % 2 == 0
                if (isBird) {
                    val sp = birds[(seed % birds.size)]
                    val mo = morphs[((seed / 3) % morphs.size)]
                    val base = (sp.basePrice * mo.rarityMultiplier * 1.15f).roundToInt().coerceAtLeast(160)
                    add(
                        AuctionLot(
                            id = "auc_${day}_$i",
                            sellerName = sellers[seed % sellers.size],
                            kind = CreatureKind.BIRD,
                            speciesId = sp.id,
                            morphOrVariantId = mo.id,
                            petName = "Şampiyon ${sp.name.substringBefore(" ")} #${10 + (seed % 89)}",
                            currentBid = (base * 0.78f).roundToInt(),
                            buyoutPrice = (base * 1.25f).roundToInt(),
                            bondLevel = 45 + (seed % 50),
                            rareTag = if (mo.isMutation) "Nadir Mutasyon" else "Seçkin Soy"
                        )
                    )
                } else {
                    val sp = fish[(seed % fish.size)]
                    val va = variants[((seed / 5) % variants.size)]
                    val base = (sp.basePrice * va.rarityMultiplier * 1.20f).roundToInt().coerceAtLeast(140)
                    add(
                        AuctionLot(
                            id = "auc_${day}_$i",
                            sellerName = sellers[seed % sellers.size],
                            kind = CreatureKind.FISH,
                            speciesId = sp.id,
                            morphOrVariantId = va.id,
                            petName = "Özel ${sp.name.substringBefore(" ")} #${10 + (seed % 89)}",
                            currentBid = (base * 0.78f).roundToInt(),
                            buyoutPrice = (base * 1.25f).roundToInt(),
                            bondLevel = 40 + (seed % 55),
                            rareTag = if (va.hasMetallicGlow) "Metalik Parıltı" else "Sergi Formu"
                        )
                    )
                }
            }
        }
    }

    fun encodeAuctionLots(list: List<AuctionLot>): String {
        if (list.isEmpty()) return ""
        val arr = JSONArray()
        for (l in list) {
            arr.put(
                JSONObject().apply {
                    put("id", l.id)
                    put("sellerName", l.sellerName)
                    put("kind", l.kind.name)
                    put("speciesId", l.speciesId)
                    put("morphOrVariantId", l.morphOrVariantId)
                    put("petName", l.petName)
                    put("currentBid", l.currentBid)
                    put("buyoutPrice", l.buyoutPrice)
                    put("bondLevel", l.bondLevel)
                    put("rareTag", l.rareTag)
                    put("isPlayerListing", l.isPlayerListing)
                }
            )
        }
        return arr.toString()
    }

    fun decodeAuctionLots(json: String): List<AuctionLot> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    val kind = runCatching { CreatureKind.valueOf(o.optString("kind", "BIRD")) }.getOrDefault(CreatureKind.BIRD)
                    add(
                        AuctionLot(
                            id = o.optString("id"),
                            sellerName = o.optString("sellerName", "Koleksiyoner"),
                            kind = kind,
                            speciesId = o.optString("speciesId", "budgie"),
                            morphOrVariantId = o.optString("morphOrVariantId", "classic_green"),
                            petName = o.optString("petName", "Nadir Canlı"),
                            currentBid = o.optInt("currentBid", 200),
                            buyoutPrice = o.optInt("buyoutPrice", 350),
                            bondLevel = o.optInt("bondLevel", 50),
                            rareTag = o.optString("rareTag", "Özel"),
                            isPlayerListing = o.optBoolean("isPlayerListing", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun birdComboCount(): Int = SpeciesCatalog.birdSpecies.size * SpeciesCatalog.birdMorphs.size
    fun fishComboCount(): Int = SpeciesCatalog.fishSpecies.size * SpeciesCatalog.fishVariants.size

    /**
     * Total creative tracked encyclopedia, collectible, vehicle, habitat, song, trophy & decor entries across local game files.
     */
    fun totalCreativeCatalogEntries(): Int {
        return birdComboCount() +
            fishComboCount() +
            worldRelics.size +
            contestDivisions.size +
            parrotMasterPhrases.size +
            VehicleType.entries.count { it != VehicleType.NONE } +
            HabitatType.entries.size +
            SpeciesCatalog.sandboxItems.size +
            SpeciesCatalog.aquaticPlants.size +
            CityAndChainCatalog.chainBranches.size +
            CityAndChainCatalog.playableCities.size +
            rivalTycoons.size
    }
}
