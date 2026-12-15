package com.example.game.model

import kotlin.math.roundToInt

object CityAndChainCatalog {

    val playableCities: List<PlayableCityDef> = listOf(
        PlayableCityDef(
            id = "MERKEZ",
            name = "Marmara Merkez",
            countryLabel = "Türkiye",
            climateLabel = "Mevsimsel Sahil",
            marketBonusPct = 0,
            cargoBonusMultiplier = 1.0f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 1.0f,
            skyTintG = 1.0f,
            skyTintB = 1.0f,
            groundTintR = 1.0f,
            groundTintG = 1.0f,
            groundTintB = 1.0f,
            description = "Ana dükkanının, polis karakolunun ve uluslararası havalimanının yer aldığı başkent bölgesi.",
            seaWorldX = 0f,
            seaWorldZ = 0f
        ),
        PlayableCityDef(
            id = "IZMIR",
            name = "İzmir Kordon",
            countryLabel = "Türkiye (Ege)",
            climateLabel = "Ilıman Ege Esintisi",
            marketBonusPct = 22,
            cargoBonusMultiplier = 1.22f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 0.96f,
            skyTintG = 1.04f,
            skyTintB = 1.08f,
            groundTintR = 1.04f,
            groundTintG = 1.01f,
            groundTintB = 0.92f,
            description = "Ege'nin kuş pazarı merkezi. Ötücü kuş ve kargo sözleşmelerinde +%22 ekstra kazanç.",
            seaWorldX = -380f,
            seaWorldZ = 340f
        ),
        PlayableCityDef(
            id = "ANTALYA",
            name = "Antalya Tropik",
            countryLabel = "Türkiye (Akdeniz)",
            climateLabel = "Güneşli Tropikal",
            marketBonusPct = 35,
            cargoBonusMultiplier = 1.35f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 1.06f,
            skyTintG = 1.02f,
            skyTintB = 0.94f,
            groundTintR = 1.08f,
            groundTintG = 1.02f,
            groundTintB = 0.85f,
            description = "Tropikal papağan ve mercan akvaryumu turistlerinin akın ettiği güney kıyı kenti.",
            seaWorldX = 380f,
            seaWorldZ = 340f
        ),
        PlayableCityDef(
            id = "TOKYO",
            name = "Tokyo Akua-Körfez",
            countryLabel = "Japonya",
            climateLabel = "Zen Sahil Sisli",
            marketBonusPct = 55,
            cargoBonusMultiplier = 1.55f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 0.94f,
            skyTintG = 0.98f,
            skyTintB = 1.12f,
            groundTintR = 0.92f,
            groundTintG = 0.96f,
            groundTintB = 1.05f,
            description = "Dünyanın en yüksek bütçeli Koi, Oranda ve Aksolotl koleksiyonerleri (+%55 gelir).",
            seaWorldX = 760f,
            seaWorldZ = 520f
        ),
        PlayableCityDef(
            id = "MIAMI",
            name = "Miami Resif",
            countryLabel = "ABD",
            climateLabel = "Palmiye Turkuazı",
            marketBonusPct = 68,
            cargoBonusMultiplier = 1.68f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 0.92f,
            skyTintG = 1.06f,
            skyTintB = 1.10f,
            groundTintR = 1.06f,
            groundTintG = 1.04f,
            groundTintB = 0.90f,
            description = "Resif mercanları ve büyük Ara papağanı ticaretinde dev kargo ödülleri (+%68).",
            seaWorldX = -760f,
            seaWorldZ = 520f
        ),
        PlayableCityDef(
            id = "DUBAI",
            name = "Dubai Altın Körfez",
            countryLabel = "BAE",
            climateLabel = "Altın Çöl Güneşi",
            marketBonusPct = 90,
            cargoBonusMultiplier = 1.90f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 1.12f,
            skyTintG = 1.00f,
            skyTintB = 0.84f,
            groundTintR = 1.16f,
            groundTintG = 1.02f,
            groundTintB = 0.78f,
            description = "VIP altın kafes ve nadir mutasyon koleksiyonerlerinin başkenti (+%90 gelir).",
            seaWorldX = 0f,
            seaWorldZ = 720f
        ),
        PlayableCityDef(
            id = "WASHINGTON",
            name = "Washington • Beyaz Saray",
            countryLabel = "ABD (Başkent)",
            climateLabel = "Anıtsal Başkent",
            marketBonusPct = 105,
            cargoBonusMultiplier = 2.05f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 0.96f,
            skyTintG = 0.99f,
            skyTintB = 1.08f,
            groundTintR = 0.95f,
            groundTintG = 1.02f,
            groundTintB = 0.96f,
            description = "Amerika'nın başkenti ve Beyaz Saray! Sarayı basıp ABD yönetimini ele al (+%105 gelir).",
            seaWorldX = -680f,
            seaWorldZ = 180f
        ),
        PlayableCityDef(
            id = "PARIS",
            name = "Paris • Şanzelize",
            countryLabel = "Fransa",
            climateLabel = "Romantik Bahar",
            marketBonusPct = 48,
            cargoBonusMultiplier = 1.48f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 1.02f,
            skyTintG = 0.96f,
            skyTintB = 1.06f,
            groundTintR = 1.02f,
            groundTintG = 0.99f,
            groundTintB = 0.94f,
            description = "Élysée Sarayı, lüks butikler ve nadir süs kuşları pazarı (+%48 gelir).",
            seaWorldX = -460f,
            seaWorldZ = 60f
        ),
        PlayableCityDef(
            id = "LONDON",
            name = "Londra • Thames",
            countryLabel = "İngiltere",
            climateLabel = "Kraliyet Sisli",
            marketBonusPct = 52,
            cargoBonusMultiplier = 1.52f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 0.90f,
            skyTintG = 0.95f,
            skyTintB = 1.04f,
            groundTintR = 0.88f,
            groundTintG = 0.98f,
            groundTintB = 0.90f,
            description = "Buckingham Sarayı, Gloster kanarya kulüpleri ve nehir ticareti (+%52 gelir).",
            seaWorldX = -560f,
            seaWorldZ = -80f
        ),
        PlayableCityDef(
            id = "BERLIN",
            name = "Berlin • Brandenburg",
            countryLabel = "Almanya",
            climateLabel = "Serin Kuzey",
            marketBonusPct = 44,
            cargoBonusMultiplier = 1.44f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 0.94f,
            skyTintG = 0.98f,
            skyTintB = 1.03f,
            groundTintR = 0.94f,
            groundTintG = 0.97f,
            groundTintB = 0.94f,
            description = "Akvaryum mühendisliği ve Şansölyelik Sarayı başkenti (+%44 gelir).",
            seaWorldX = -260f,
            seaWorldZ = -120f
        ),
        PlayableCityDef(
            id = "ROME",
            name = "Roma • İmparatorluk",
            countryLabel = "İtalya",
            climateLabel = "Altın Akdeniz",
            marketBonusPct = 46,
            cargoBonusMultiplier = 1.46f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 1.07f,
            skyTintG = 1.01f,
            skyTintB = 0.92f,
            groundTintR = 1.08f,
            groundTintG = 1.00f,
            groundTintB = 0.88f,
            description = "Quirinale Sarayı ve tarihi taş meydanlarda yüksek turistik ticaret (+%46).",
            seaWorldX = -140f,
            seaWorldZ = 160f
        ),
        PlayableCityDef(
            id = "MOSCOW",
            name = "Moskova • Kızıl Meydan",
            countryLabel = "Rusya",
            climateLabel = "Kuzey Kristali",
            marketBonusPct = 62,
            cargoBonusMultiplier = 1.62f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 0.92f,
            skyTintG = 0.96f,
            skyTintB = 1.12f,
            groundTintR = 0.94f,
            groundTintG = 0.96f,
            groundTintB = 1.04f,
            description = "Kremlin Sarayı ve nadir soğuk su koleksiyoncularının karargahı (+%62).",
            seaWorldX = 480f,
            seaWorldZ = -120f
        ),
        PlayableCityDef(
            id = "CAIRO",
            name = "Kahire • Nil & Piramit",
            countryLabel = "Mısır",
            climateLabel = "Antik Güneş",
            marketBonusPct = 58,
            cargoBonusMultiplier = 1.58f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 1.14f,
            skyTintG = 1.02f,
            skyTintB = 0.82f,
            groundTintR = 1.18f,
            groundTintG = 1.04f,
            groundTintB = 0.74f,
            description = "Nil kıyı sarayları, antik altın eserler ve egzotik kuş pazarı (+%58).",
            seaWorldX = 240f,
            seaWorldZ = 560f
        ),
        PlayableCityDef(
            id = "RIO",
            name = "Rio • Amazon Limanı",
            countryLabel = "Brezilya",
            climateLabel = "Karnaval Yağmuru",
            marketBonusPct = 66,
            cargoBonusMultiplier = 1.66f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 0.98f,
            skyTintG = 1.07f,
            skyTintB = 0.95f,
            groundTintR = 0.92f,
            groundTintG = 1.10f,
            groundTintB = 0.88f,
            description = "Ara papağanları ve Amazon Discus balıklarının anavatanı (+%66).",
            seaWorldX = -480f,
            seaWorldZ = 680f
        ),
        PlayableCityDef(
            id = "SHANGHAI",
            name = "Şanghay • Ejderha Körfezi",
            countryLabel = "Çin",
            climateLabel = "Neon Liman",
            marketBonusPct = 74,
            cargoBonusMultiplier = 1.74f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 1.04f,
            skyTintG = 0.94f,
            skyTintB = 1.06f,
            groundTintR = 0.96f,
            groundTintG = 0.98f,
            groundTintB = 1.04f,
            description = "Devasa gökdelenler, Altın Ejder Arowana borsası ve Uzak Doğu sarayı (+%74).",
            seaWorldX = 680f,
            seaWorldZ = 240f
        ),
        PlayableCityDef(
            id = "SEOUL",
            name = "Seul • Mavi Köşk",
            countryLabel = "Güney Kore",
            climateLabel = "Siber Bahar",
            marketBonusPct = 70,
            cargoBonusMultiplier = 1.70f,
            arrivalX = 6.5f,
            arrivalZ = 38.0f,
            skyTintR = 0.95f,
            skyTintG = 1.01f,
            skyTintB = 1.12f,
            groundTintR = 0.95f,
            groundTintG = 1.00f,
            groundTintB = 1.06f,
            description = "Teknoloji üssü, Mavi Köşk ve yüksek hızlı VIP kargo merkezi (+%70).",
            seaWorldX = 820f,
            seaWorldZ = 80f
        )
    )

    val chainBranches: List<ChainBranchDef> = listOf(
        ChainBranchDef(
            id = "branch_park_kiosk",
            name = "Merkez Park Kuş Evi Şubesi",
            cityId = "MERKEZ",
            districtLabel = "Merkez Göl Parkı (-22, -56)",
            purchasePrice = 950,
            baseGoldPerMin = 42,
            worldX = -22.0f,
            worldZ = -56.0f,
            accentHex = 0xFF26A69A,
            description = "Göl kenarı yürüyüşçülerine yem ve yavru kuş sunan 2 katlı şirin şube."
        ),
        ChainBranchDef(
            id = "branch_villa_corner",
            name = "Kuzey Villalar Akvaryum Butiği",
            cityId = "MERKEZ",
            districtLabel = "Kuzey Villa Mahallesi (14, -104)",
            purchasePrice = 1450,
            baseGoldPerMin = 62,
            worldX = 14.0f,
            worldZ = -104.0f,
            accentHex = 0xFFFFB300,
            description = "Villa sahiplerine tasarım akvaryum ve el beslemesi papağan satan VIP şube."
        ),
        ChainBranchDef(
            id = "branch_logistics_hub",
            name = "Lojistik Merkezi Toptan Şubesi",
            cityId = "MERKEZ",
            districtLabel = "Kargo & Lojistik Merkezi (78, -56)",
            purchasePrice = 2100,
            baseGoldPerMin = 90,
            worldX = 78.0f,
            worldZ = -56.0f,
            accentHex = 0xFFE65100,
            description = "Şehirler arası kargoların toplandığı büyük toptan dağıtım marketi."
        ),
        ChainBranchDef(
            id = "branch_east_plaza",
            name = "Doğu Gökdelen Flagship Market",
            cityId = "MERKEZ",
            districtLabel = "Doğu Sahil Bulvarı (126, -1)",
            purchasePrice = 3200,
            baseGoldPerMin = 135,
            worldX = 126.0f,
            worldZ = -1.2f,
            accentHex = 0xFF5E35B1,
            description = "İş kulelerinin önündeki bulvarda parlayan cam cepheli amiral şubesi."
        ),
        ChainBranchDef(
            id = "branch_izmir_kordon",
            name = "İzmir Kordon Pet & Kuş Marketi",
            cityId = "IZMIR",
            districtLabel = "İzmir Kordon Parkı (-22, -56)",
            purchasePrice = 3800,
            baseGoldPerMin = 165,
            worldX = -22.0f,
            worldZ = -56.0f,
            accentHex = 0xFF00897B,
            description = "Ege bölgesinin kuş merkezi! İstersen Kordon'da hemen şube aç."
        ),
        ChainBranchDef(
            id = "branch_antalya_marina",
            name = "Antalya Tropikal Voliyer Marketi",
            cityId = "ANTALYA",
            districtLabel = "Antalya Sahil Meydanı (78, -56)",
            purchasePrice = 4600,
            baseGoldPerMin = 205,
            worldX = 78.0f,
            worldZ = -56.0f,
            accentHex = 0xFFFB8C00,
            description = "Akdeniz güneşinde turistlere tropikal papağan sergileyen büyük şube."
        ),
        ChainBranchDef(
            id = "branch_tokyo_koi",
            name = "Tokyo Koi & Zen Akua Galerisi",
            cityId = "TOKYO",
            districtLabel = "Tokyo Sahil Bulvarı (126, -1)",
            purchasePrice = 6200,
            baseGoldPerMin = 280,
            worldX = 126.0f,
            worldZ = -1.2f,
            accentHex = 0xFF1E88E5,
            description = "Şampiyon Koi ve nadir su bitkileri ihraç eden uluslararası Japon şubesi."
        ),
        ChainBranchDef(
            id = "branch_miami_reef",
            name = "Miami Resif & Ara Tropik Şubesi",
            cityId = "MIAMI",
            districtLabel = "Miami Palmiye Bulvarı (126, -1)",
            purchasePrice = 7400,
            baseGoldPerMin = 340,
            worldX = 126.0f,
            worldZ = -1.2f,
            accentHex = 0xFF00BFA5,
            description = "Turkuaz sahilde mercan akvaryumu ve dev Ara papağanları satan Miami şubesi."
        ),
        ChainBranchDef(
            id = "branch_dubai_vip",
            name = "Dubai Altın Kafes VIP Plaza",
            cityId = "DUBAI",
            districtLabel = "Dubai VIP Sahil Bulvarı (126, -1)",
            purchasePrice = 8900,
            baseGoldPerMin = 420,
            worldX = 126.0f,
            worldZ = -1.2f,
            accentHex = 0xFFD4AF37,
            description = "Küresel zincir imparatorluğunun zirvesindeki ultra lüks Dubai şubesi!"
        ),
        ChainBranchDef(
            id = "branch_washington_capitol",
            name = "Washington Beyaz Saray VIP Şubesi",
            cityId = "WASHINGTON",
            districtLabel = "Başkent Bulvarı (126, -1)",
            purchasePrice = 10400,
            baseGoldPerMin = 510,
            worldX = 126.0f,
            worldZ = -1.2f,
            accentHex = 0xFF1565C0,
            description = "Beyaz Saray protokolüne ve VIP konuklara nadir türler sağlayan ABD şubesi."
        ),
        ChainBranchDef(
            id = "branch_paris_champs",
            name = "Paris Champs-Élysées Butiği",
            cityId = "PARIS",
            districtLabel = "Paris Bulvarı (-22, -56)",
            purchasePrice = 5200,
            baseGoldPerMin = 235,
            worldX = -22.0f,
            worldZ = -56.0f,
            accentHex = 0xFF8E24AA,
            description = "Fransız modasına uygun tasarım kafes ve nadir mutasyon galerisi."
        ),
        ChainBranchDef(
            id = "branch_london_thames",
            name = "Londra Kraliyet Kuş Kulübü",
            cityId = "LONDON",
            districtLabel = "Thames Meydanı (14, -104)",
            purchasePrice = 5600,
            baseGoldPerMin = 250,
            worldX = 14.0f,
            worldZ = -104.0f,
            accentHex = 0xFFC62828,
            description = "İngiltere'nin köklü Gloster ve kanarya yetiştiricileri için lüks şube."
        ),
        ChainBranchDef(
            id = "branch_berlin_tech",
            name = "Berlin Pro-Akvaryum Merkezi",
            cityId = "BERLIN",
            districtLabel = "Berlin Lojistik (78, -56)",
            purchasePrice = 4900,
            baseGoldPerMin = 220,
            worldX = 78.0f,
            worldZ = -56.0f,
            accentHex = 0xFF455A64,
            description = "Yüksek teknoloji Alman filtre ve bitkili akvaryum merkezi."
        ),
        ChainBranchDef(
            id = "branch_rome_imperial",
            name = "Roma İmparatorluk Avlu Şubesi",
            cityId = "ROME",
            districtLabel = "Roma Merkez Parkı (-22, -56)",
            purchasePrice = 5100,
            baseGoldPerMin = 230,
            worldX = -22.0f,
            worldZ = -56.0f,
            accentHex = 0xFFD84315,
            description = "Tarihi kemerler arasında Akdeniz ötücü kuşları sunan zarif şube."
        ),
        ChainBranchDef(
            id = "branch_moscow_kremlin",
            name = "Moskova Kızıl Meydan Şubesi",
            cityId = "MOSCOW",
            districtLabel = "Moskova Doğu Bulvarı (126, -1)",
            purchasePrice = 6900,
            baseGoldPerMin = 315,
            worldX = 126.0f,
            worldZ = -1.2f,
            accentHex = 0xFFB71C1C,
            description = "Kremlin yakınında yüksek kârlı VIP koleksiyon şubesi."
        ),
        ChainBranchDef(
            id = "branch_cairo_nile",
            name = "Kahire Nil Altın Kuş Pazarı",
            cityId = "CAIRO",
            districtLabel = "Nil Bulvarı (78, -56)",
            purchasePrice = 6400,
            baseGoldPerMin = 290,
            worldX = 78.0f,
            worldZ = -56.0f,
            accentHex = 0xFFF9A825,
            description = "Piramit manzaralı antik altın ve tropikal kuş şubesi."
        ),
        ChainBranchDef(
            id = "branch_rio_amazon",
            name = "Rio Amazon Tropik Merkezi",
            cityId = "RIO",
            districtLabel = "Copacabana (126, -1)",
            purchasePrice = 7100,
            baseGoldPerMin = 330,
            worldX = 126.0f,
            worldZ = -1.2f,
            accentHex = 0xFF2E7D32,
            description = "Amazon Discus ve dev Ara papağanı ihracat şubesi."
        ),
        ChainBranchDef(
            id = "branch_shanghai_dragon",
            name = "Şanghay Ejderha Gökdelen Şubesi",
            cityId = "SHANGHAI",
            districtLabel = "Pudong Sahili (126, -1)",
            purchasePrice = 8200,
            baseGoldPerMin = 385,
            worldX = 126.0f,
            worldZ = -1.2f,
            accentHex = 0xFFE53935,
            description = "Altın Arowana ve dev Koi açık artırma galerisi."
        ),
        ChainBranchDef(
            id = "branch_seoul_han",
            name = "Seul Mavi Köşk Akua-Lab",
            cityId = "SEOUL",
            districtLabel = "Han Bulvarı (78, -56)",
            purchasePrice = 7700,
            baseGoldPerMin = 360,
            worldX = 78.0f,
            worldZ = -56.0f,
            accentHex = 0xFF00ACC1,
            description = "Yüksek hızlı neon akvaryum ve akıllı kafes şubesi."
        )
    )

    val branchInteriorThemes: List<String> = listOf("Klasik", "Deniz Mercanı", "Altın Saray", "Botanik")

    private val cityByIdMap: Map<String, PlayableCityDef> by lazy { playableCities.associateBy { it.id } }
    private val branchByIdMap: Map<String, ChainBranchDef> by lazy { chainBranches.associateBy { it.id } }
    private val branchesByCityMap: Map<String, List<ChainBranchDef>> by lazy { chainBranches.groupBy { it.cityId } }

    fun cityById(id: String): PlayableCityDef =
        cityByIdMap[id] ?: playableCities.first()

    fun branchById(id: String): ChainBranchDef? =
        branchByIdMap[id]

    fun branchesForCity(cityId: String): List<ChainBranchDef> =
        branchesByCityMap[cityId] ?: emptyList()

    fun branchGoldPerMinute(def: ChainBranchDef, state: ChainBranchState): Int {
        val levelMult = 1f + (state.level - 1) * 0.35f
        val workerGold = state.workers.entries.sumOf { (role, count) ->
            role.passiveGoldPerMin * count
        }
        return ((def.baseGoldPerMin + workerGold) * levelMult).roundToInt()
    }

    fun branchUpgradeCost(def: ChainBranchDef, currentLevel: Int): Int =
        (def.purchasePrice * (0.55f + currentLevel * 0.35f)).roundToInt()

    fun encodeBranches(list: List<ChainBranchState>): String {
        if (list.isEmpty()) return ""
        return list.joinToString(";;") { st ->
            val wCsv = st.workers.entries
                .filter { it.value > 0 }
                .joinToString(",") { "${it.key.name}:${it.value}" }
            val safeTheme = st.interiorTheme.replace("|", "").replace(";", "").ifBlank { "Klasik" }
            "${st.id}|${st.level}|${st.totalEarnedGold}|$wCsv|$safeTheme"
        }
    }

    fun decodeBranches(raw: String): List<ChainBranchState> {
        if (raw.isBlank()) return emptyList()
        return raw.split(";;").mapNotNull { row ->
            val parts = row.split("|")
            if (parts.size < 3) return@mapNotNull null
            val id = parts[0].trim()
            if (branchById(id) == null) return@mapNotNull null
            val lv = (parts[1].toIntOrNull() ?: 1).coerceIn(1, 5)
            val earned = (parts[2].toIntOrNull() ?: 0).coerceAtLeast(0)
            val workers = mutableMapOf<BranchWorkerRole, Int>()
            if (parts.size >= 4 && parts[3].isNotBlank()) {
                parts[3].split(",").forEach { token ->
                    val kv = token.split(":")
                    if (kv.size == 2) {
                        val role = runCatching { BranchWorkerRole.valueOf(kv[0].trim()) }.getOrNull()
                        val count = (kv[1].toIntOrNull() ?: 0).coerceIn(0, 6)
                        if (role != null && count > 0) workers[role] = count
                    }
                }
            }
            val theme = parts.getOrNull(4)?.trim()?.ifBlank { null } ?: "Klasik"
            ChainBranchState(id = id, level = lv, workers = workers, totalEarnedGold = earned, interiorTheme = theme)
        }
    }
}
