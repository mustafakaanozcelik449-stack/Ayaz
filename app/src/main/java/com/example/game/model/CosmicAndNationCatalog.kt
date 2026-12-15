package com.example.game.model

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt
import kotlin.random.Random

/**
 * Dünyalar Arası Ticaret, Ülke Sarayı Baskını & Yönetimi, Düğün Baskını (İso Düğünü dahil) ve Karaborsa Kataloğu
 */
data class CosmicWorldDef(
    val id: String,
    val name: String,
    val dimensionLabel: String,
    val accentColor: Color,
    val exportResource: String,
    val importItemTitle: String,
    val launchCostGold: Int,
    val basePayoutGold: Int,
    val transitSec: Float,
    val minLevel: Int,
    val ufoBonusMultiplier: Float,
    val grantsRelicChancePct: Int,
    val description: String
)

data class ActiveInterworldShipment(
    val id: String,
    val worldId: String,
    val worldName: String,
    val cargoLabel: String,
    val progress: Float,
    val totalSec: Float,
    val payoutGold: Int,
    val bonusXp: Int,
    val completed: Boolean = false
)

data class InterworldStockTicker(
    val symbol: String,
    val name: String,
    val worldTag: String,
    val price: Int,
    val prevPrice: Int,
    val ownedShares: Int
)

enum class PresidentialDecree(
    val title: String,
    val costGold: Int,
    val summary: String,
    val accentColor: Color
) {
    ZERO_CUSTOMS(
        "Gümrük Sıfırlama Emri",
        350,
        "Dış ve dünyalar arası ticarette gümrük kesintisini %0 yapar.",
        Color(0xFF00E5FF)
    ),
    GOLDEN_MINT(
        "Altın Darphane Kararnamesi",
        650,
        "Yönetilen tüm ülkelerin pasif vergi hazinesini %50 artırır.",
        Color(0xFFFFD54F)
    ),
    VIP_SUBSIDY(
        "Kuş & Akvaryum Sübvansiyonu",
        480,
        "Dükkan ve şehir kargo gelirlerine +%35 devlet desteği ekler.",
        Color(0xFF26D07C)
    ),
    WARP_FLEET(
        "Hipersürücü Filo Yetkisi",
        560,
        "Dünyalar arası ve uluslararası sevkiyatları 2x hızlandırır.",
        Color(0xFFCE93D8)
    ),
    IMMUNITY_SHIELD(
        "Başkanlık Dokunulmazlığı",
        420,
        "Aranma yıldızını ve bekleyen vergi cezasını anında siler.",
        Color(0xFF64B5F6)
    ),
    TREASURY_FESTIVAL(
        "Milli Bayram İlanı",
        520,
        "Zincir market şubelerinden gelen pasif altını +%40 coşturur.",
        Color(0xFFFF8A65)
    )
}

data class CountryPalaceDef(
    val cityId: String,
    val countryName: String,
    val palaceName: String,
    val presidentTitle: String,
    val flagTag: String,
    val securityTier: Int,          // 1..5
    val raidGoldLoot: Int,
    val passiveTaxPerMin: Int,
    val roofTint: Color,
    val pillarTint: Color,
    val bannerTint: Color,
    val description: String
)

data class GovernedCountryState(
    val cityId: String,
    val controlLevel: Int = 1,       // 1..3 (1: Ele Geçirildi, 2: Tahkim Edildi, 3: Mutlak İmparatorluk)
    val taxRatePct: Int = 15,        // 10, 15, 25
    val totalCollectedGold: Int = 0
)

data class WeddingRaidDef(
    val id: String,
    val title: String,
    val hostName: String,
    val venueSubtitle: String,
    val difficultyLabel: String,
    val securityGuards: Int,
    val baseLootGold: Int,
    val wantedStarsAdd: Int,
    val minLevel: Int,
    val accentColor: Color,
    val phases: List<String>,
    val description: String
)

data class ActiveWeddingRaidState(
    val raidId: String,
    val title: String,
    val hostName: String,
    val currentPhaseIndex: Int,
    val totalPhases: Int,
    val chestLootCollected: Boolean,
    val alertTimeLeftSec: Float,
    val accumulatedGold: Int
)

data class BlackMarketDeal(
    val id: String,
    val title: String,
    val tag: String,
    val costGold: Int,
    val accentColor: Color,
    val description: String
)

object CosmicAndNationCatalog {

    val cosmicWorlds: List<CosmicWorldDef> = listOf(
        CosmicWorldDef(
            id = "AY_KOLONI",
            name = "Ay Maden & Cam Kubbe Üssü",
            dimensionLabel = "Yörünge • 384.000 km",
            accentColor = Color(0xFFB0BEC5),
            exportResource = "Helyum-3 Kafes Isıtıcısı & Ay Tozu Kumu",
            importItemTitle = "Ay Kristal Akvaryumu & Gümüş Tüy",
            launchCostGold = 320,
            basePayoutGold = 690,
            transitSec = 18f,
            minLevel = 1,
            ufoBonusMultiplier = 1.45f,
            grantsRelicChancePct = 20,
            description = "Düşük yerçekiminde süzülen cam küre akvaryumlar ve ay kristalleri."
        ),
        CosmicWorldDef(
            id = "MARS_BIYO",
            name = "Mars Kızıl Biyo-Kubbesi",
            dimensionLabel = "Kızıl Gezegen • 225M km",
            accentColor = Color(0xFFFF7043),
            exportResource = "Kızıl Mineral Gübresi & Oksijen Bitkisi",
            importItemTitle = "Mars Oksijen Kuş Evi & Nadir Gen",
            launchCostGold = 540,
            basePayoutGold = 1240,
            transitSec = 22f,
            minLevel = 2,
            ufoBonusMultiplier = 1.65f,
            grantsRelicChancePct = 30,
            description = "Kızıl kum seralarında yetiştirilen yüksek oksijenli bitkiler ve tüyler."
        ),
        CosmicWorldDef(
            id = "ATLANTIS",
            name = "Atlantis Derin Okyanus Krallığı",
            dimensionLabel = "Batık Boyut • -4.000m",
            accentColor = Color(0xFF00E5FF),
            exportResource = "Işıldayan Mercan & Mavi İnci Tacı",
            importItemTitle = "Atlantis Kraliyet Koi & İnci Kasası",
            launchCostGold = 720,
            basePayoutGold = 1680,
            transitSec = 25f,
            minLevel = 3,
            ufoBonusMultiplier = 1.75f,
            grantsRelicChancePct = 40,
            description = "Su altı kubbelerinden çıkarılan dev inciler ve biyolüminesan balıklar."
        ),
        CosmicWorldDef(
            id = "DINO_VADISI",
            name = "Kayıp Dinozor & Tropik Vadi",
            dimensionLabel = "Zaman Geçidi • -65M Yıl",
            accentColor = Color(0xFF66BB6A),
            exportResource = "Kehribar Fosil & Dev Eğrelti Otu",
            importItemTitle = "Antik Kuş Atası Tüyü & Kehribar Yumurta",
            launchCostGold = 940,
            basePayoutGold = 2280,
            transitSec = 28f,
            minLevel = 4,
            ufoBonusMultiplier = 1.85f,
            grantsRelicChancePct = 45,
            description = "Zaman portalından gelen tarih öncesi kehribarlar ve egzotik tüyler."
        ),
        CosmicWorldDef(
            id = "ZUMRUT_GEZEGEN",
            name = "Zümrüt Bulut Gezegeni",
            dimensionLabel = "Bulut Nebulası • 12 Işık Yılı",
            accentColor = Color(0xFF26D07C),
            exportResource = "Gökyüzü Nektarı & Zümrüt Tüy Tozu",
            importItemTitle = "Uçan Adalar Zümrüt Papağan Lotu",
            launchCostGold = 1280,
            basePayoutGold = 3150,
            transitSec = 31f,
            minLevel = 5,
            ufoBonusMultiplier = 2.05f,
            grantsRelicChancePct = 55,
            description = "Yüzen zümrüt adalarda uçan nadir gökkuşağı papağan kolonileri."
        ),
        CosmicWorldDef(
            id = "SIBER_EVREN",
            name = "Siber-Neon Paralel Evreni",
            dimensionLabel = "Boyut C-137 • Dijital Çağ",
            accentColor = Color(0xFFE040FB),
            exportResource = "Hologram Tünek & Kuantum Filtre Çipi",
            importItemTitle = "Neon Siber Akvaryum & Plazma Kafes",
            launchCostGold = 1650,
            basePayoutGold = 4200,
            transitSec = 34f,
            minLevel = 6,
            ufoBonusMultiplier = 2.25f,
            grantsRelicChancePct = 65,
            description = "Geleceğin siber şehrinden lazer filtreli hologram kafes ithalatı."
        ),
        CosmicWorldDef(
            id = "KUANTUM_PAZAR",
            name = "Kuantum Kristal Çarşısı",
            dimensionLabel = "Çoklu Evren Kavşağı",
            accentColor = Color(0xFF00F5D4),
            exportResource = "Saf Kuantum Prizması & Sonsuz Dal Darı",
            importItemTitle = "Kuantum Mutasyon Özü & Yıldız Kasası",
            launchCostGold = 2200,
            basePayoutGold = 5800,
            transitSec = 36f,
            minLevel = 8,
            ufoBonusMultiplier = 2.50f,
            grantsRelicChancePct = 75,
            description = "Tüm paralel evrenlerin tüccarlarının buluştuğu dev boyut çarşısı!"
        ),
        CosmicWorldDef(
            id = "GUNES_ISTASYONU",
            name = "Altın Güneş Dyson İstasyonu",
            dimensionLabel = "Yıldız Çekirdeği • Seviye Ω",
            accentColor = Color(0xFFFFD54F),
            exportResource = "Saf Güneş Plazması & Altın Yumurta Özü",
            importItemTitle = "Güneş İmparatorluğu Altın Hazinesi",
            launchCostGold = 3100,
            basePayoutGold = 8600,
            transitSec = 40f,
            minLevel = 10,
            ufoBonusMultiplier = 2.85f,
            grantsRelicChancePct = 90,
            description = "UFO Yıldız Gemisiyle yıldız çekirdeğinden altın ve efsanevi ödül getirir!"
        )
    )

    val countryPalaces: List<CountryPalaceDef> = listOf(
        CountryPalaceDef(
            cityId = "WASHINGTON",
            countryName = "ABD (Amerika Birleşik Devletleri)",
            palaceName = "Beyaz Saray (White House)",
            presidentTitle = "ABD Başkanı",
            flagTag = "ABD",
            securityTier = 5,
            raidGoldLoot = 4200,
            passiveTaxPerMin = 420,
            roofTint = Color(0xFFFDFBF7),
            pillarTint = Color(0xFFFFFFFF),
            bannerTint = Color(0xFF1565C0),
            description = "Oval Ofis, dev beyaz kolonlar ve gizli lazer kasası! Basıp ABD yönetimini devral!"
        ),
        CountryPalaceDef(
            cityId = "MERKEZ",
            countryName = "Türkiye (Marmara Başkent)",
            palaceName = "Başkent Büyük Devlet Sarayı",
            presidentTitle = "Başkent Valisi",
            flagTag = "TR",
            securityTier = 2,
            raidGoldLoot = 1400,
            passiveTaxPerMin = 150,
            roofTint = Color(0xFFC62828),
            pillarTint = Color(0xFFFDFBF7),
            bannerTint = Color(0xFFD32F2F),
            description = "Ana başkent sarayı! Yönetimi devralıp vergi ve kararname yetkilerini aç."
        ),
        CountryPalaceDef(
            cityId = "IZMIR",
            countryName = "Türkiye (Ege Bölgesi)",
            palaceName = "Ege Kordon Hükümet Konağı",
            presidentTitle = "Ege Beyi",
            flagTag = "EGE",
            securityTier = 2,
            raidGoldLoot = 1650,
            passiveTaxPerMin = 175,
            roofTint = Color(0xFF00838F),
            pillarTint = Color(0xFFFFF8E1),
            bannerTint = Color(0xFF00ACC1),
            description = "Kordon kıyısındaki tarihi konak ve gümrük hazinesi."
        ),
        CountryPalaceDef(
            cityId = "ANTALYA",
            countryName = "Türkiye (Akdeniz)",
            palaceName = "Akdeniz Tropik Valilik Sarayı",
            presidentTitle = "Akdeniz Hakimi",
            flagTag = "AKD",
            securityTier = 3,
            raidGoldLoot = 1950,
            passiveTaxPerMin = 210,
            roofTint = Color(0xFFE65100),
            pillarTint = Color(0xFFFFF3E0),
            bannerTint = Color(0xFFFF8F00),
            description = "Mermer kemerli Akdeniz sarayı ve turizm vergi kasası."
        ),
        CountryPalaceDef(
            cityId = "PARIS",
            countryName = "Fransa",
            palaceName = "Élysée Sarayı",
            presidentTitle = "Fransa Cumhurbaşkanı",
            flagTag = "FR",
            securityTier = 3,
            raidGoldLoot = 2400,
            passiveTaxPerMin = 250,
            roofTint = Color(0xFF3949AB),
            pillarTint = Color(0xFFFAF6EE),
            bannerTint = Color(0xFF1E88E5),
            description = "Şanzelize'nin kalbinde altın varaklı Fransız başkanlık sarayı."
        ),
        CountryPalaceDef(
            cityId = "LONDON",
            countryName = "İngiltere",
            palaceName = "Buckingham & Downing Sarayı",
            presidentTitle = "Kraliyet Başbakanı",
            flagTag = "UK",
            securityTier = 4,
            raidGoldLoot = 2650,
            passiveTaxPerMin = 275,
            roofTint = Color(0xFFB71C1C),
            pillarTint = Color(0xFFF5EFE6),
            bannerTint = Color(0xFFC62828),
            description = "Kraliyet muhafızlarını geçip Thames hazinesini yönet!"
        ),
        CountryPalaceDef(
            cityId = "BERLIN",
            countryName = "Almanya",
            palaceName = "Berlin Şansölyelik Sarayı",
            presidentTitle = "Federal Şansölye",
            flagTag = "DE",
            securityTier = 3,
            raidGoldLoot = 2300,
            passiveTaxPerMin = 240,
            roofTint = Color(0xFF37474F),
            pillarTint = Color(0xFFECEFF1),
            bannerTint = Color(0xFFFFB300),
            description = "Modern cam ve taş mimarili Avrupa finans merkezi."
        ),
        CountryPalaceDef(
            cityId = "ROME",
            countryName = "İtalya",
            palaceName = "Quirinale İmparatorluk Sarayı",
            presidentTitle = "Roma Konsülü",
            flagTag = "IT",
            securityTier = 3,
            raidGoldLoot = 2350,
            passiveTaxPerMin = 245,
            roofTint = Color(0xFF2E7D32),
            pillarTint = Color(0xFFFFF8E7),
            bannerTint = Color(0xFFD84315),
            description = "Tarihi sütunlar ve mermer avlu arkasındaki İtalyan hazinesi."
        ),
        CountryPalaceDef(
            cityId = "MOSCOW",
            countryName = "Rusya",
            palaceName = "Büyük Kremlin Sarayı",
            presidentTitle = "Kremlin Lideri",
            flagTag = "RU",
            securityTier = 4,
            raidGoldLoot = 3100,
            passiveTaxPerMin = 320,
            roofTint = Color(0xFFC62828),
            pillarTint = Color(0xFFFFF8E1),
            bannerTint = Color(0xFFD32F2F),
            description = "Kızıl surlar ve altın kubbelerin ardındaki dev kış hazinesi."
        ),
        CountryPalaceDef(
            cityId = "CAIRO",
            countryName = "Mısır",
            palaceName = "Nil & Piramit Sarayı",
            presidentTitle = "Nil Hükümdarı",
            flagTag = "EG",
            securityTier = 3,
            raidGoldLoot = 2850,
            passiveTaxPerMin = 295,
            roofTint = Color(0xFFFFB300),
            pillarTint = Color(0xFFFFF3CD),
            bannerTint = Color(0xFFF9A825),
            description = "Sfenks korumalı altın hazine ve Nil ticaret kontrolü."
        ),
        CountryPalaceDef(
            cityId = "RIO",
            countryName = "Brezilya",
            palaceName = "Palácio do Planalto",
            presidentTitle = "Amazon Başkanı",
            flagTag = "BR",
            securityTier = 4,
            raidGoldLoot = 3000,
            passiveTaxPerMin = 310,
            roofTint = Color(0xFF2E7D32),
            pillarTint = Color(0xFFFFFFFF),
            bannerTint = Color(0xFFFBC02D),
            description = "Modern beyaz kolonlu Güney Amerika başkanlık sarayı."
        ),
        CountryPalaceDef(
            cityId = "TOKYO",
            countryName = "Japonya",
            palaceName = "Tokyo Kantei & İmparatorluk Köşkü",
            presidentTitle = "Tokyo Şogunu",
            flagTag = "JP",
            securityTier = 4,
            raidGoldLoot = 3300,
            passiveTaxPerMin = 340,
            roofTint = Color(0xFF1E88E5),
            pillarTint = Color(0xFFFAF6EE),
            bannerTint = Color(0xFFE53935),
            description = "Lazer savunmalı Zen sarayı ve Koi borsası merkezi."
        ),
        CountryPalaceDef(
            cityId = "SEOUL",
            countryName = "Güney Kore",
            palaceName = "Mavi Köşk (Cheong Wa Dae)",
            presidentTitle = "Seul Başkanı",
            flagTag = "KR",
            securityTier = 4,
            raidGoldLoot = 3450,
            passiveTaxPerMin = 355,
            roofTint = Color(0xFF0277BD),
            pillarTint = Color(0xFFFDFBF7),
            bannerTint = Color(0xFF00ACC1),
            description = "Turkuaz çinili çatısıyla Seul'ün siber komuta sarayı."
        ),
        CountryPalaceDef(
            cityId = "SHANGHAI",
            countryName = "Çin",
            palaceName = "Ejderha Gökdelen Köşkü",
            presidentTitle = "Doğu İmparatoru",
            flagTag = "CN",
            securityTier = 5,
            raidGoldLoot = 3850,
            passiveTaxPerMin = 390,
            roofTint = Color(0xFFD32F2F),
            pillarTint = Color(0xFFFFF8E1),
            bannerTint = Color(0xFFFFCA28),
            description = "Kızıl sütunlar ve altın ejder mührüyle korunan süper ekonomi üssü."
        ),
        CountryPalaceDef(
            cityId = "MIAMI",
            countryName = "ABD (Miami Eyaleti)",
            palaceName = "Miami Resif Valilik Malikanesi",
            presidentTitle = "Miami Valisi",
            flagTag = "MIA",
            securityTier = 4,
            raidGoldLoot = 2900,
            passiveTaxPerMin = 300,
            roofTint = Color(0xFF00ACC1),
            pillarTint = Color(0xFFFFFFFF),
            bannerTint = Color(0xFFFF7043),
            description = "Art-deco beyaz mermer valilik ve sahil gümrük kontrolü."
        ),
        CountryPalaceDef(
            cityId = "DUBAI",
            countryName = "BAE (Birleşik Arap Emirlikleri)",
            palaceName = "Dubai Altın Emirlik Sarayı",
            presidentTitle = "Altın Emir",
            flagTag = "AE",
            securityTier = 5,
            raidGoldLoot = 4500,
            passiveTaxPerMin = 460,
            roofTint = Color(0xFFFFD54F),
            pillarTint = Color(0xFFFFFBF0),
            bannerTint = Color(0xFFD4AF37),
            description = "Saf altın kubbeli saray! Ele geçirince dev vergi hazinesi akar."
        )
    )

    val weddingRaids: List<WeddingRaidDef> = listOf(
        WeddingRaidDef(
            id = "iso_kir_dugunu",
            title = "İso'nun Mafya Kır Düğünü Baskını",
            hostName = "Patron İso & Gelin Müge",
            venueSubtitle = "Altın Kır Düğünü Bahçesi (-61.5, -223)",
            difficultyLabel = "Efsanevi Baskın",
            securityGuards = 4,
            baseLootGold = 1850,
            wantedStarsAdd = 2,
            minLevel = 1,
            accentColor = Color(0xFFFF4081),
            phases = listOf(
                "1. Sahte Davetiye & Davul-Zurna Sızması: Orkestra ritmine karışıp korumaları atlat!",
                "2. 3 Katlı Pasta Masası Oyalaması: Konfeti patlatıp Patron İso'nun dikkatini dağıt!",
                "3. Altın Takı Sandığı Baskını: Kırmızı halıdaki takı sandığını ve çeyrek altınları kap!"
            ),
            description = "Patron İso'nun şaşaalı kır düğününe baskın yap! Davul-zurna eşliğinde takı sandığını kapıp kaç!"
        ),
        WeddingRaidDef(
            id = "rakip_patron",
            title = "Rakip Koleksiyonerin VIP Düğünü",
            hostName = "Lord Kuzey & Leydi Asya",
            venueSubtitle = "VIP Çiçek Tagı & Balo Bahçesi",
            difficultyLabel = "Orta Risk",
            securityGuards = 3,
            baseLootGold = 1280,
            wantedStarsAdd = 1,
            minLevel = 1,
            accentColor = Color(0xFFFFB300),
            phases = listOf(
                "1. Garson Kılığıyla Sızma: İkram tepsisiyle masaların arasından geç!",
                "2. DJ Kabini Şarkı Değişimi: Yüksek basla lazer sensörlerini şaşırt!",
                "3. Nişan Yüzüğü & Altın Zarf Kasası: Hediyelik altın sandığını topla!"
            ),
            description = "Rakip petshop patronunun düğününde dağıtılan VIP takı zarflarını ele geçir."
        ),
        WeddingRaidDef(
            id = "sahte_orkestra",
            title = "Sahte Orkestra & Halay Operasyonu",
            hostName = "Dayı Kemal'in Dev Düğünü",
            venueSubtitle = "Sahne & Dans Pisti",
            difficultyLabel = "Eğlenceli Kaos",
            securityGuards = 3,
            baseLootGold = 1520,
            wantedStarsAdd = 1,
            minLevel = 2,
            accentColor = Color(0xFF00E5FF),
            phases = listOf(
                "1. Halay Başı Sızması: Tüm korumaları halaya kaldırıp kapıyı aç!",
                "2. Havai Fişek & Konfeti Dumanı: Duman perdesi içinde masaya süzül!",
                "3. Takı Kurdelesi & Çeyrek Kasa: Altın kurdeleyi toplayıp limuzine koş!"
            ),
            description = "Bütün korumaları halaya kaldırıp sahne arkasındaki takı kasasını boşalt!"
        ),
        WeddingRaidDef(
            id = "yali_kuyumcu",
            title = "Kuyumcu Ailesinin Pırlanta Düğünü",
            hostName = "Sarraf Timur Düğünü",
            venueSubtitle = "VIP Şeref Masası",
            difficultyLabel = "Yüksek Ödül",
            securityGuards = 5,
            baseLootGold = 2650,
            wantedStarsAdd = 2,
            minLevel = 4,
            accentColor = Color(0xFFCE93D8),
            phases = listOf(
                "1. Drone Konfeti Yağmuru: Güvenlik kameralarını parıltıyla kör et!",
                "2. Şef Korumayı Oyala: Sahte kargo paketiyle kapıdaki korumayı uzaklaştır!",
                "3. Zırhlı Pırlanta Takı Sandığı: Tam altın ve nadir eser kasasını patlat!"
            ),
            description = "Şehrin en zengin kuyumcu düğünündeki pırlanta takı kasasına yıldırım baskın!"
        ),
        WeddingRaidDef(
            id = "baskan_dugun_konvoy",
            title = "İso & Baron İttifak Düğünü",
            hostName = "İso + Kuzey Ortak Düğünü",
            venueSubtitle = "Büyük Kır Düğünü Arenası",
            difficultyLabel = "Süper Operasyon",
            securityGuards = 6,
            baseLootGold = 3800,
            wantedStarsAdd = 3,
            minLevel = 6,
            accentColor = Color(0xFFFF5252),
            phases = listOf(
                "1. Elektrik Kesintisi & Neon Mod: Spotları kapatıp VIP locaya sız!",
                "2. Lazer Pasta Korumasını Aş: Dev 3 katlı pastanın altındaki kilitli bölmeyi çöz!",
                "3. Helikopter Takı Tahliyesi: Dev takı sandığını ve bonus gizli kasayı alıp fırlat!"
            ),
            description = "Patron İso'nun dev ittifak düğünü! En büyük takı ganimeti ve ekstra bonus eser ödülü!"
        )
    )

    val blackMarketDeals: List<BlackMarketDeal> = listOf(
        BlackMarketDeal(
            id = "bm_cosmic_egg",
            title = "Boyutlar Arası Nadir Mutasyon Sandığı",
            tag = "GALAKTİK",
            costGold = 1450,
            accentColor = Color(0xFF00F5D4),
            description = "Kuantum ve Zümrüt dünyalarından rastgele nadir mutasyonlu efsane kuş/balık veya büyük XP/Altın sürprizi!"
        ),
        BlackMarketDeal(
            id = "bm_palace_key",
            title = "Başkanlık Zırhlı Güvenlik Kartı",
            tag = "SARAY",
            costGold = 980,
            accentColor = Color(0xFFFFD54F),
            description = "Aranma yıldızını sıfırlar, 5 Dal Darı + 3 İlaç + +220 İtibar XP kazandırır!"
        ),
        BlackMarketDeal(
            id = "bm_wedding_vip",
            title = "Patron İso VIP Sahte Davetiye Paketi",
            tag = "DÜĞÜN",
            costGold = 720,
            accentColor = Color(0xFFFF4081),
            description = "Anında düğün baskını ganimet çarpanı + rastgele 1200-2400 Altın karaborsa cirosu!"
        ),
        BlackMarketDeal(
            id = "bm_tax_clean",
            title = "İsviçre & Mars Vergi Muafiyet Belgesi",
            tag = "FİNANS",
            costGold = 860,
            accentColor = Color(0xFF7C4DFF),
            description = "Tüm gecikmiş vergi ve polis cezalarını siler, borsa portföyüne nakit primi ekler!"
        )
    )

    private val palaceByCityMap: Map<String, CountryPalaceDef> by lazy {
        countryPalaces.associateBy { it.cityId }
    }

    fun palaceForCity(cityId: String): CountryPalaceDef =
        palaceByCityMap[cityId] ?: countryPalaces.first()

    fun worldById(id: String): CosmicWorldDef =
        cosmicWorlds.firstOrNull { it.id == id } ?: cosmicWorlds.first()

    fun parseCosmicStocks(raw: String): List<InterworldStockTicker> {
        val defaults = listOf(
            InterworldStockTicker("LUNR", "Ay Maden A.Ş.", "AY", 220, 220, 0),
            InterworldStockTicker("MARS", "Mars Biyo-Kubbe", "MARS", 380, 380, 0),
            InterworldStockTicker("ATLN", "Atlantis İnci", "ATLANTİS", 540, 540, 0),
            InterworldStockTicker("QNTX", "Kuantum Portal", "KUANTUM", 860, 860, 0)
        )
        if (raw.isBlank()) return defaults
        val map = raw.split(",").mapNotNull { token ->
            val p = token.split(":")
            if (p.size < 4) return@mapNotNull null
            p[0] to Triple(
                (p[1].toIntOrNull() ?: 220).coerceAtLeast(50),
                (p[2].toIntOrNull() ?: 220).coerceAtLeast(50),
                (p[3].toIntOrNull() ?: 0).coerceAtLeast(0)
            )
        }.toMap()
        return defaults.map { d ->
            val saved = map[d.symbol]
            if (saved != null) d.copy(price = saved.first, prevPrice = saved.second, ownedShares = saved.third) else d
        }
    }

    fun encodeCosmicStocks(list: List<InterworldStockTicker>): String =
        list.joinToString(",") { "${it.symbol}:${it.price}:${it.prevPrice}:${it.ownedShares}" }

    fun fluctuateCosmicStocks(list: List<InterworldStockTicker>, rng: Random): List<InterworldStockTicker> =
        list.map { s ->
            val pct = (rng.nextFloat() * 0.28f) - 0.12f
            val next = (s.price * (1f + pct)).roundToInt().coerceIn(80, 2900)
            s.copy(prevPrice = s.price, price = next)
        }

    private fun sanitizeToken(raw: String): String =
        raw.replace("|", " ").replace(";", " ").trim()

    fun encodeGovernedCountries(list: List<GovernedCountryState>): String {
        if (list.isEmpty()) return ""
        return list.joinToString(";;") { g ->
            "${sanitizeToken(g.cityId)}|${g.controlLevel}|${g.taxRatePct}|${g.totalCollectedGold}"
        }
    }

    fun decodeGovernedCountries(raw: String): List<GovernedCountryState> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";;").mapNotNull { row ->
            val p = row.split("|")
            if (p.size < 4) return@mapNotNull null
            GovernedCountryState(
                cityId = p[0].ifBlank { "WASHINGTON" },
                controlLevel = (p[1].toIntOrNull() ?: 1).coerceIn(1, 3),
                taxRatePct = (p[2].toIntOrNull() ?: 15).coerceIn(10, 25),
                totalCollectedGold = (p[3].toIntOrNull() ?: 0).coerceAtLeast(0)
            )
        }
    }

    fun encodeInterworldShipments(list: List<ActiveInterworldShipment>): String {
        if (list.isEmpty()) return ""
        return list.joinToString(";;") { s ->
            listOf(
                sanitizeToken(s.id),
                sanitizeToken(s.worldId),
                sanitizeToken(s.worldName),
                sanitizeToken(s.cargoLabel),
                s.progress.toString(),
                s.totalSec.toString(),
                s.payoutGold.toString(),
                s.bonusXp.toString(),
                s.completed.toString()
            ).joinToString("|")
        }
    }

    fun decodeInterworldShipments(raw: String): List<ActiveInterworldShipment> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";;").mapNotNull { row ->
            val p = row.split("|")
            if (p.size < 9) return@mapNotNull null
            ActiveInterworldShipment(
                id = p[0],
                worldId = p[1],
                worldName = p[2],
                cargoLabel = p[3],
                progress = p[4].toFloatOrNull() ?: 0f,
                totalSec = (p[5].toFloatOrNull() ?: 20f).coerceAtLeast(1f),
                payoutGold = (p[6].toIntOrNull() ?: 500).coerceAtLeast(0),
                bonusXp = (p[7].toIntOrNull() ?: 50).coerceAtLeast(0),
                completed = p[8].toBooleanStrictOrNull() ?: false
            )
        }
    }
}
