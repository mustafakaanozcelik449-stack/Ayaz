package com.example.game.model

import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.roundToInt
import kotlin.random.Random

object WorldActivitiesCatalog {

    val internationalPartners: List<InternationalTradePartner> = listOf(
        InternationalTradePartner(
            code = "TR",
            flag = "TR",
            countryName = "Türkiye (Anadolu & Ege)",
            hubCity = "İzmir & Ankara Lojistik",
            exportTitle = "Ötücü Kuş & Kafes İhracatı",
            importItemTitle = "Yerli Dal Darı & Zeytin Tüneği Sandığı",
            preferredKind = CreatureKind.BIRD,
            importCostGold = 180,
            baseExportGold = 310,
            baseTransitSec = 16f,
            customsRate = 0.05f,
            airBonusMultiplier = 1.25f,
            description = "Düşük gümrük vergisiyle hızlı yurt içi & bölgesel sevkiyat."
        ),
        InternationalTradePartner(
            code = "DE",
            flag = "DE",
            countryName = "Almanya (Frankfurt Fuarı)",
            hubCity = "Frankfurt Pet Expo",
            exportTitle = "Jako, Kanarya & Alman Filtre Ticareti",
            importItemTitle = "Alman Pro-UV Filtre & Genetik Kit",
            preferredKind = CreatureKind.BIRD,
            importCostGold = 320,
            baseExportGold = 540,
            baseTransitSec = 24f,
            customsRate = 0.08f,
            airBonusMultiplier = 1.40f,
            description = "Yüksek kaliteli papağan ve akvaryum teknolojisi ticareti."
        ),
        InternationalTradePartner(
            code = "NL",
            flag = "NL",
            countryName = "Hollanda (Rotterdam Limanı)",
            hubCity = "Rotterdam Flora Hub",
            exportTitle = "Bitkili Akvaryum & Karides Sevkiyatı",
            importItemTitle = "Hollanda Aquascape Bitki & CO2 Seti",
            preferredKind = CreatureKind.FISH,
            importCostGold = 280,
            baseExportGold = 490,
            baseTransitSec = 22f,
            customsRate = 0.07f,
            airBonusMultiplier = 1.35f,
            description = "Avrupa'nın en büyük su bitkisi ve barışçıl sürü balığı borsası."
        ),
        InternationalTradePartner(
            code = "GB",
            flag = "GB",
            countryName = "İngiltere (Londra Kulübü)",
            hubCity = "Londra Heathrow & Thames",
            exportTitle = "Gloster Kanarya & Soğuk Su Balığı",
            importItemTitle = "İngiliz Şov Kafesi & Soğuk Su Kiti",
            preferredKind = CreatureKind.BIRD,
            importCostGold = 380,
            baseExportGold = 640,
            baseTransitSec = 26f,
            customsRate = 0.09f,
            airBonusMultiplier = 1.45f,
            description = "Özel ırk kanarya ve süs havuzu koleksiyoncuları."
        ),
        InternationalTradePartner(
            code = "JP",
            flag = "JP",
            countryName = "Japonya (Tokyo & Niigata)",
            hubCity = "Tokyo Narita & Niigata",
            exportTitle = "Tancho Koi, Oranda & Aksolotl Borsası",
            importItemTitle = "Niigata Şampiyon Koi & Zen Taş Seti",
            preferredKind = CreatureKind.FISH,
            importCostGold = 520,
            baseExportGold = 920,
            baseTransitSec = 32f,
            customsRate = 0.10f,
            airBonusMultiplier = 1.65f,
            description = "Hava kargosuyla devasa kâr getiren prestijli Koi & Aksolotl pazarı!"
        ),
        InternationalTradePartner(
            code = "BR",
            flag = "BR",
            countryName = "Brezilya (Amazon Ekspres)",
            hubCity = "Manaus Tropikal Terminal",
            exportTitle = "Discus, Ara Papağanı & Amazon Flora",
            importItemTitle = "Amazon Tropikal Yumurta & Discus Lotu",
            preferredKind = CreatureKind.BIRD,
            importCostGold = 580,
            baseExportGold = 1040,
            baseTransitSec = 34f,
            customsRate = 0.11f,
            airBonusMultiplier = 1.75f,
            description = "Kıtalararası jet ve helikopter taşımacılığında ekstra prim!"
        ),
        InternationalTradePartner(
            code = "US",
            flag = "US",
            countryName = "ABD (Miami Resif Limanı)",
            hubCity = "Miami Cargo Hub",
            exportTitle = "Mercan Resifi, Palyaço & Şemsiye Kakadu",
            importItemTitle = "Resif Mercanı & VIP Papağan Kutusu",
            preferredKind = CreatureKind.FISH,
            importCostGold = 680,
            baseExportGold = 1220,
            baseTransitSec = 36f,
            customsRate = 0.12f,
            airBonusMultiplier = 1.85f,
            description = "Büyük okyanus akvaryumları ve tropikal papağan ithalatı."
        ),
        InternationalTradePartner(
            code = "AE",
            flag = "AE",
            countryName = "BAE (Dubai VIP Koleksiyon)",
            hubCity = "Dubai Al Maktoum VIP",
            exportTitle = "Altın Mutasyon, Sümbül Ara & Arowana",
            importItemTitle = "Dubai Altın Kafes & Nadir Mutasyon Sandığı",
            preferredKind = CreatureKind.BIRD,
            importCostGold = 920,
            baseExportGold = 1780,
            baseTransitSec = 38f,
            customsRate = 0.14f,
            airBonusMultiplier = 2.05f,
            description = "Jet veya Süper Tır ile gönderilen VIP koleksiyonlara dev ödeme!"
        ),
        InternationalTradePartner(
            code = "FR",
            flag = "FR",
            countryName = "Fransa (Paris Şanzelize)",
            hubCity = "Paris Charles de Gaulle",
            exportTitle = "Butik Kafes, Saka & Fransız Tasarım Seti",
            importItemTitle = "Paris Altın Varak Kafes & Nadir Saka",
            preferredKind = CreatureKind.BIRD,
            importCostGold = 460,
            baseExportGold = 820,
            baseTransitSec = 25f,
            customsRate = 0.09f,
            airBonusMultiplier = 1.55f,
            description = "Élysée ve lüks Paris koleksiyonerlerine özel ticaret hattı."
        ),
        InternationalTradePartner(
            code = "IT",
            flag = "IT",
            countryName = "İtalya (Roma & Venedik)",
            hubCity = "Roma Fiumicino Limanı",
            exportTitle = "Akdeniz Resifi & İtalyan Tasarım Akvaryumu",
            importItemTitle = "Venedik Cam Akvaryum & Mercan Paketi",
            preferredKind = CreatureKind.FISH,
            importCostGold = 440,
            baseExportGold = 780,
            baseTransitSec = 24f,
            customsRate = 0.08f,
            airBonusMultiplier = 1.50f,
            description = "El işçiliği Venedik cam akvaryumları ve Akdeniz mercanı."
        ),
        InternationalTradePartner(
            code = "RU",
            flag = "RU",
            countryName = "Rusya (Moskova & St. Petersburg)",
            hubCity = "Moskova Vnukovo Kargo",
            exportTitle = "Soğuk Su Mersini, İmparator Kuş & Kürk Yemi",
            importItemTitle = "Kremlin Kristal Kafes & Soğuk Su Lotu",
            preferredKind = CreatureKind.FISH,
            importCostGold = 610,
            baseExportGold = 1120,
            baseTransitSec = 30f,
            customsRate = 0.11f,
            airBonusMultiplier = 1.72f,
            description = "Yüksek hacimli dev soğuk su akvaryumu sevkiyatları."
        ),
        InternationalTradePartner(
            code = "EG",
            flag = "EG",
            countryName = "Mısır (Kahire & İskenderiye)",
            hubCity = "Kahire Nil Kargo Üssü",
            exportTitle = "Nil Balığı, Çöl Kuşu & Antik Süs Taşı",
            importItemTitle = "Firavun Altın Kafesi & Nil Akvaryum Seti",
            preferredKind = CreatureKind.BIRD,
            importCostGold = 540,
            baseExportGold = 990,
            baseTransitSec = 28f,
            customsRate = 0.10f,
            airBonusMultiplier = 1.62f,
            description = "Süveyş & Nil ticaretinden yüksek kârlı egzotik lotlar."
        ),
        InternationalTradePartner(
            code = "CN",
            flag = "CN",
            countryName = "Çin (Şanghay & Pekin)",
            hubCity = "Şanghay Pudong Mega Hub",
            exportTitle = "Altın Arowana, Şampiyon Koi & Bambu Voliyer",
            importItemTitle = "İmparatorluk Ejder Arowana & Jade Taş Seti",
            preferredKind = CreatureKind.FISH,
            importCostGold = 840,
            baseExportGold = 1620,
            baseTransitSec = 36f,
            customsRate = 0.12f,
            airBonusMultiplier = 1.95f,
            description = "Uzak Doğu'nun en büyük egzotik balık ve koleksiyon pazarı."
        ),
        InternationalTradePartner(
            code = "KR",
            flag = "KR",
            countryName = "Güney Kore (Seul Incheon)",
            hubCity = "Seul Incheon Smart Terminal",
            exportTitle = "Akıllı Kafes Sensörü & Neon Tetra Sürüsü",
            importItemTitle = "Kore Akıllı Termostat & Neon Mutasyon Kutusu",
            preferredKind = CreatureKind.FISH,
            importCostGold = 760,
            baseExportGold = 1440,
            baseTransitSec = 33f,
            customsRate = 0.11f,
            airBonusMultiplier = 1.88f,
            description = "Yüksek teknoloji akvaryum otomasyonu ve hızlı hava lojistiği."
        ),
        InternationalTradePartner(
            code = "US_DC",
            flag = "US",
            countryName = "ABD (Washington Beyaz Saray)",
            hubCity = "Andrews VIP Hava Üssü",
            exportTitle = "Başkanlık Kartal Kafesi & Diplomatik Kuş Lotu",
            importItemTitle = "Beyaz Saray Özel Protokol Sandığı",
            preferredKind = CreatureKind.BIRD,
            importCostGold = 1080,
            baseExportGold = 2150,
            baseTransitSec = 40f,
            customsRate = 0.13f,
            airBonusMultiplier = 2.15f,
            description = "Beyaz Saray yönetimine özel devasa ihracat ve diplomatik prim!"
        )
    )

    val heistTargets: List<HeistTarget> = listOf(
        HeistTarget(
            id = "kuyumcu",
            title = "Sahil Kuyumcu & Döviz Vitrini",
            locationLabel = "Batı Bulvar Kuyumcusu",
            riskLabel = "Düşük Risk",
            pinsRequired = 2,
            sweetSpotWidth = 0.30f,
            minLootGold = 380,
            maxLootGold = 640,
            wantedStarsAdd = 1,
            grantsExoticCrate = false,
            minLevel = 1,
            description = "Gece vitrini kırarak hızlı nakit ve döviz kasasını boşalt."
        ),
        HeistTarget(
            id = "banka",
            title = "Merkez Şehir Bankası Kasası",
            locationLabel = "Şehir Bankası (-32, 0)",
            riskLabel = "Orta Risk",
            pinsRequired = 3,
            sweetSpotWidth = 0.24f,
            minLootGold = 880,
            maxLootGold = 1520,
            wantedStarsAdd = 2,
            grantsExoticCrate = false,
            minLevel = 2,
            description = "3 pimli çelik banka kasasını aç; hızlı araban veya helikopterin kaçışta şart!"
        ),
        HeistTarget(
            id = "liman_depo",
            title = "Liman Gümrük Konteyner Deposu",
            locationLabel = "Doğu Ticaret Limanı (49, 12)",
            riskLabel = "Yüksek Risk",
            pinsRequired = 3,
            sweetSpotWidth = 0.21f,
            minLootGold = 1280,
            maxLootGold = 2150,
            wantedStarsAdd = 2,
            grantsExoticCrate = true,
            minLevel = 4,
            description = "Nakit ganimete ek olarak dükkana 1 adet kaçak egzotik hayvan kutusu düşürür!"
        ),
        HeistTarget(
            id = "vip_muze",
            title = "VIP Altın Kafes & Müze Hazinesi",
            locationLabel = "Doğu Gökdelen Zirve Kasası",
            riskLabel = "Çok Yüksek Risk",
            pinsRequired = 4,
            sweetSpotWidth = 0.17f,
            minLootGold = 2400,
            maxLootGold = 3900,
            wantedStarsAdd = 3,
            grantsExoticCrate = true,
            minLevel = 6,
            description = "Efsanevi büyük vurgun! Helikopter veya süper spor araçla polisten sıyrıl!"
        )
    )

    val raceCourses: List<RaceCourse> = listOf(
        RaceCourse(
            id = "street_sprint",
            title = "Bulvar Hız Parkuru (Kara)",
            requiresAircraft = false,
            timeLimitSec = 52f,
            rewardGold = 340,
            xpReward = 45,
            waypoints = listOf(
                RaceWaypoint(18.0f, 1.4f, 7.6f),
                RaceWaypoint(42.0f, 1.4f, 7.6f),
                RaceWaypoint(68.0f, 1.4f, 7.6f),
                RaceWaypoint(84.0f, 1.4f, -10.0f),
                RaceWaypoint(60.0f, 1.4f, -21.2f),
                RaceWaypoint(10.0f, 1.4f, -21.2f),
                RaceWaypoint(-38.0f, 1.4f, -21.2f),
                RaceWaypoint(-40.0f, 1.4f, 7.6f)
            ),
            description = "Şehrin ana bulvarından çevre yoluna uzanan 8 kapılı sürüş zamana karşı yarışı!"
        ),
        RaceCourse(
            id = "coastal_rally",
            title = "Büyük Şehir & Sahil Rallisi (Kara)",
            requiresAircraft = false,
            timeLimitSec = 68f,
            rewardGold = 580,
            xpReward = 70,
            waypoints = listOf(
                RaceWaypoint(-24.0f, 1.4f, 8.0f),
                RaceWaypoint(-55.0f, 1.4f, 8.0f),
                RaceWaypoint(-55.0f, 1.4f, -21.0f),
                RaceWaypoint(-10.0f, 1.4f, -21.2f),
                RaceWaypoint(35.0f, 1.4f, -21.2f),
                RaceWaypoint(84.0f, 1.4f, -21.0f),
                RaceWaypoint(86.0f, 1.4f, 8.0f),
                RaceWaypoint(50.0f, 1.4f, 9.0f),
                RaceWaypoint(6.5f, 1.4f, 9.0f)
            ),
            description = "Batı kulelerinden Doğu iş merkezine tüm şehri dolaşan ralli etabı!"
        ),
        RaceCourse(
            id = "sky_rings",
            title = "Gökyüzü Hava Halkaları (Hava Aracı)",
            requiresAircraft = true,
            timeLimitSec = 58f,
            rewardGold = 820,
            xpReward = 95,
            waypoints = listOf(
                RaceWaypoint(-16.0f, 8.0f, 6.0f),
                RaceWaypoint(16.0f, 9.5f, 4.0f),
                RaceWaypoint(48.0f, 11.0f, -6.0f),
                RaceWaypoint(78.0f, 10.5f, 4.0f),
                RaceWaypoint(62.0f, 11.5f, -18.0f),
                RaceWaypoint(12.0f, 12.0f, -16.0f),
                RaceWaypoint(-38.0f, 10.0f, -14.0f),
                RaceWaypoint(-32.0f, 8.5f, 8.0f)
            ),
            description = "Helikopter, uçak veya jet ile binaların üzerinden 8 ışıklı gökyüzü halkasından geç!"
        )
    )

    fun defaultStocksCsv(): String = "AKVA:100:100:0,TROP:145:145:0,JETK:230:230:0,EGZO:185:185:0"

    fun stockDisplayName(symbol: String): String = when (symbol) {
        "AKVA" -> "AkvaTek Sistemleri"
        "TROP" -> "TropikKuş Holding"
        "JETK" -> "HavaKargo Jet A.Ş."
        "EGZO" -> "Egzotik Genetik A.Ş."
        else -> symbol
    }

    fun parseStocks(csv: String): List<StockTicker> {
        val raw = csv.ifBlank { defaultStocksCsv() }
        return raw.split(",").mapNotNull { entry ->
            val p = entry.split(":")
            if (p.size < 4) return@mapNotNull null
            val sym = p[0]
            val price = p[1].toIntOrNull() ?: return@mapNotNull null
            val prev = p[2].toIntOrNull() ?: price
            val owned = p[3].toIntOrNull() ?: 0
            StockTicker(sym, stockDisplayName(sym), price, prev, owned)
        }.ifEmpty { parseStocks(defaultStocksCsv()) }
    }

    fun encodeStocks(list: List<StockTicker>): String =
        list.joinToString(",") { "${it.symbol}:${it.price}:${it.prevPrice}:${it.ownedShares}" }

    fun rollDailyStocksCsv(csv: String, day: Int): String {
        val list = parseStocks(csv)
        val next = list.mapIndexed { idx, st ->
            val factor = 0.84f + Random(day * 97 + idx * 31).nextFloat() * 0.36f
            val newPrice = (st.price * factor).roundToInt().coerceIn(45, 780)
            st.copy(prevPrice = st.price, price = newPrice)
        }
        return encodeStocks(next)
    }

    fun countryMarketMultiplier(countryCode: String, day: Int): Float {
        val seed = countryCode.hashCode() + day * 53
        val swing = ((seed and 0x1F) - 14) * 0.015f
        return (1.0f + swing).coerceIn(0.82f, 1.32f)
    }

    fun computeIntlProfit(
        partner: InternationalTradePartner,
        vehicle: VehicleType,
        day: Int
    ): Int {
        val market = countryMarketMultiplier(partner.code, day)
        val vehMult = when {
            vehicle.isAircraft -> (1.0f + (vehicle.cargoBonus - 1f) * 0.52f) * partner.airBonusMultiplier
            vehicle != VehicleType.NONE -> 1.0f + (vehicle.cargoBonus - 1f) * 0.45f
            else -> 1.0f
        }
        val gross = partner.baseExportGold * market * vehMult
        val afterCustoms = gross * (1f - partner.customsRate)
        return afterCustoms.roundToInt().coerceAtLeast(partner.importCostGold + 45)
    }

    fun computeIntlDurationSec(partner: InternationalTradePartner, vehicle: VehicleType): Float {
        val speedFactor = when {
            vehicle.isAircraft -> (2.2f + vehicle.speedMps / 22f)
            vehicle != VehicleType.NONE -> (1.0f + vehicle.speedMps / 24f)
            else -> 1.0f
        }
        return (partner.baseTransitSec / speedFactor).coerceIn(4.5f, 38f)
    }

    fun encodeShipments(list: List<ActiveIntlShipment>): String {
        if (list.isEmpty()) return ""
        val arr = JSONArray()
        for (s in list) {
            arr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("countryCode", s.countryCode)
                    put("title", s.title)
                    put("investedGold", s.investedGold)
                    put("expectedPayoutGold", s.expectedPayoutGold)
                    put("vehicleUsedTitle", s.vehicleUsedTitle)
                    put("progressSec", s.progressSec.toDouble())
                    put("totalDurationSec", s.totalDurationSec.toDouble())
                    put("xpReward", s.xpReward)
                }
            )
        }
        return arr.toString()
    }

    fun decodeShipments(json: String): List<ActiveIntlShipment> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.getJSONObject(i)
                    add(
                        ActiveIntlShipment(
                            id = o.optString("id"),
                            countryCode = o.optString("countryCode"),
                            title = o.optString("title"),
                            investedGold = o.optInt("investedGold", 0),
                            expectedPayoutGold = o.optInt("expectedPayoutGold", 100),
                            vehicleUsedTitle = o.optString("vehicleUsedTitle", "Gemi Kargosu"),
                            progressSec = o.optDouble("progressSec", 0.0).toFloat(),
                            totalDurationSec = o.optDouble("totalDurationSec", 20.0).toFloat().coerceAtLeast(1f),
                            xpReward = o.optInt("xpReward", 25)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}
