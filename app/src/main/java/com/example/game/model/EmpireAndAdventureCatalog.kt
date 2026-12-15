package com.example.game.model

import androidx.compose.ui.graphics.Color

data class ReptileSpeciesDef(
    val id: String,
    val name: String,
    val basePrice: Int,
    val unlockLevel: Int,
    val rarityTag: String,
    val habitatHint: String,
    val description: String
)

data class ReptileMorphDef(
    val id: String,
    val name: String,
    val primaryColor: Color,
    val accentColor: Color,
    val rarityMultiplier: Float
)

data class MythicCompanionDef(
    val id: String,
    val name: String,
    val speciesLabel: String,
    val priceGold: Int,
    val unlockLevel: Int,
    val bodyColor: Color,
    val wingColor: Color,
    val glowColor: Color,
    val luckBonusPct: Int,
    val autoCollectRadiusM: Float,
    val squawksAtThieves: Boolean,
    val description: String
) {
    val primaryColor: Color get() = bodyColor
    val accentColor: Color get() = wingColor
}

enum class EmpireRank(
    val title: String,
    val minRep: Int,
    val minCountries: Int,
    val passiveBonusPct: Int,
    val badgeColor: Color
) {
    APPRENTICE("Çırak Tüccar", 0, 0, 0, Color(0xFF90A4AE)),
    MERCHANT_BOSS("Şehir Patronu", 18, 0, 10, Color(0xFF26A69A)),
    TYCOON("Kuş & Resif Milyarderi", 45, 1, 22, Color(0xFFFFB300)),
    PRESIDENT("Dünya Devlet Başkanı", 85, 3, 38, Color(0xFF42A5F5)),
    EMPEROR("Kıtalararası İmparator", 140, 7, 58, Color(0xFFAB47BC)),
    COSMIC_SOVEREIGN("Galaktik İmparator", 210, 12, 85, Color(0xFFFFD54F))
}

data class EmpireFlagDef(
    val id: String,
    val title: String,
    val primaryColor: Color,
    val secondaryColor: Color,
    val symbolTag: String
)

data class VehicleTuningPartDef(
    val id: String,
    val title: String,
    val category: String,
    val costGold: Int,
    val speedBonusPct: Int,
    val cargoBonusPct: Int,
    val stealthBonusPct: Int,
    val accentColor: Color,
    val description: String
)

data class NeonUnderglowDef(
    val id: String,
    val title: String,
    val color: Color,
    val costGold: Int
)

enum class TacticalGadgetType(
    val title: String,
    val priceGold: Int,
    val cooldownSec: Float,
    val accentColor: Color,
    val description: String
) {
    JETPACK(
        "Kozmik Sırt Jetpack'i",
        1800,
        0f,
        Color(0xFF00E5FF),
        "İstediğin an havalanıp şehir, deniz ve Ay üssünde süzül!"
    ),
    NET_LAUNCHER(
        "Elektrikli Ağ Fırlatıcı",
        740,
        8f,
        Color(0xFFFFB300),
        "14 metre menzilden kaçan hırsızı anında ağla yakalar!"
    ),
    SMOKE_BOMB(
        "Taktik Sis Bombası",
        520,
        14f,
        Color(0xFFCE93D8),
        "Baskınlarda korumaları kör eder, aranma yıldızını 1 düşürür."
    ),
    TREASURE_SONAR(
        "Antik Eser & Hazine Sonarı",
        650,
        10f,
        Color(0xFF26D07C),
        "Yakındaki tüm eserleri ve Hazine Adası sandıklarını tespit eder."
    )
}

data class VillaUpgradeDef(
    val id: String,
    val title: String,
    val costGold: Int,
    val prestigeBonus: Int,
    val passiveGoldPerMin: Int,
    val accentColor: Color,
    val description: String
)

data class VipCelebrityDef(
    val id: String,
    val name: String,
    val title: String,
    val requestedKind: CreatureKind,
    val requestedSpeciesId: String,
    val tipMultiplier: Float,
    val bonusRep: Int,
    val accentColor: Color,
    val quote: String
)

data class StoryMissionDef(
    val index: Int,
    val id: String,
    val chapterTitle: String,
    val title: String,
    val objectiveHint: String,
    val targetGoal: Int,
    val rewardGold: Int,
    val rewardXp: Int,
    val rewardMoonCrystals: Int
)

data class AquascapeThemeDef(
    val id: String,
    val title: String,
    val idealPlantId: String,
    val idealSubstrate: String,
    val rewardGold: Int,
    val accentColor: Color,
    val description: String
)

data class ParrotRhythmTrackDef(
    val id: String,
    val title: String,
    val bpmLabel: String,
    val entryRewardGold: Int,
    val sequence: List<String>
)

data class BillboardPlacement(
    val slotId: String,
    val label: String,
    val worldX: Float,
    val worldZ: Float,
    val yawDeg: Float = 0f
) {
    val id: String get() = slotId
}

object EmpireAndAdventureCatalog {

    // 24 Exotic Terrarium Reptiles & Amphibians
    val reptileSpecies: List<ReptileSpeciesDef> = listOf(
        ReptileSpeciesDef("chameleon_veiled", "Yemen Bukalemunu", 380, 1, "Tropik", "Cam Teraryum", "Gözlerini bağımsız döndüren renk ustası bukalemun."),
        ReptileSpeciesDef("leopard_gecko", "Leopar Gecko", 260, 1, "Çöl", "Kuru Teraryum", "Gülümseyen yüzlü, uysal ve bakımı keyifli gece geckosu."),
        ReptileSpeciesDef("bearded_dragon", "Sakallı Ejder", 420, 2, "Çöl", "Sıcak Teraryum", "El sallayan sosyal ve dost canlısı Avustralya kertenkelesi."),
        ReptileSpeciesDef("green_iguana", "Zümrüt Yeşil İguana", 680, 3, "Yağmur Ormanı", "Dev Teraryum", "Uzun kuyruklu ve sırt dikenli görkemli tropik dev."),
        ReptileSpeciesDef("blue_dart_frog", "Mavi Ok Kurbağası", 310, 2, "Biyo-Nemli", "Nemli Paludaryum", "Safir mavisi derisiyle botanik teraryumların yıldızı."),
        ReptileSpeciesDef("redeye_treefrog", "Kızıl Gözlü Ağaç Kurbağası", 290, 2, "Tropik", "Bitkili Teraryum", "Parlak yakut gözlü ve zümrüt gövdeli minik akrobat."),
        ReptileSpeciesDef("crested_gecko", "Tepeli Gecko", 340, 2, "Orman", "Dikey Teraryum", "Kirpikli kaşlarıyla camlara tırmanan sevimli tür."),
        ReptileSpeciesDef("ball_python", "Kraliyet Pitonu", 590, 4, "Savan", "Geniş Teraryum", "Top gibi kıvrılan sakin mizaçlı egzotik yılan."),
        ReptileSpeciesDef("corn_snake", "Mısır Yılanı", 410, 3, "Orman", "Cam Teraryum", "Turuncu mozaik desenli barışçıl başlangıç yılanı."),
        ReptileSpeciesDef("sulcata_tortoise", "Afrika Mahmuzlu Kaplumbağa", 540, 3, "Bozkır", "Açık Bahçe", "Uzun ömürlü, marul seven zırhlı kara kaplumbağası."),
        ReptileSpeciesDef("aldabra_tortoise", "Dev Aldabra Kaplumbağası", 1450, 7, "Ada", "Botanik Avlu", "Yüzyıllık bilge bakışlı devasa ada kaplumbağası."),
        ReptileSpeciesDef("tokay_gecko", "Tokay Geckosu", 390, 3, "Tropik", "Cam Teraryum", "Turkuaz üstü turuncu benekli sesli orman geckosu."),
        ReptileSpeciesDef("day_gecko", "Madagaskar Gündüz Geckosu", 440, 4, "Bambu", "Bitkili Teraryum", "Neon zümrüt rengiyle gündüzleri parlayan nektar geckosu."),
        ReptileSpeciesDef("fire_salamander", "Ateş Semenderi", 360, 3, "Orman", "Yosunlu Paludaryum", "Siyah üstüne sarı alev lekeli orman semenderi."),
        ReptileSpeciesDef("pacman_frog", "Altın Boynuzlu Kurbağa", 330, 2, "Bataklık", "Nemli Teraryum", "Yuvarlak iştahlı ve sevimli masaüstü kurbağası."),
        ReptileSpeciesDef("green_anole", "Yeşil Anole Kertenkelesi", 210, 1, "Bahçe", "Mini Teraryum", "Pembe gıdısını şişiren hızlı bahçe kertenkelesi."),
        ReptileSpeciesDef("panther_chameleon", "Panter Bukalemun", 820, 5, "Madagaskar", "Lüks Teraryum", "Gökkuşağı gibi anlık renk değiştiren koleksiyon harikası."),
        ReptileSpeciesDef("water_dragon", "Çin Su Ejderhası", 760, 5, "Nehir", "Paludaryum", "Hem yüzen hem dallara tırmanan zümrüt ejder kertenkele."),
        ReptileSpeciesDef("emerald_boa", "Zümrüt Ağaç Boası", 1180, 6, "Amazon", "Sıcak Orman", "Kıvrılmış yeşil gövdesiyle dallarda dinlenen tropik güzellik."),
        ReptileSpeciesDef("monitor_ackie", "Cüce Ackie Monitörü", 960, 6, "Kaya", "Çöl Teraryumu", "Meraklı, zeki ve aktif tırmanıcı çöl monitörü."),
        ReptileSpeciesDef("marine_iguana", "Galápagos Deniz İguanası", 1640, 8, "Okyanus", "Ada Teraryumu", "Dalgalara dalabilen nadir siyah zırhlı ejder."),
        ReptileSpeciesDef("black_dragon", "Siyah Ejder Kertenkele", 2100, 9, "Efsane", "VIP Teraryum", "Kömür siyahı pullarıyla koleksiyoncuların gözbebeği."),
        ReptileSpeciesDef("crystal_newt", "Kristal Su Semenderi", 720, 5, "Berrak", "Soğuk Paludaryum", "Yarı saydam gövdeli nadir serin su amfibisi."),
        ReptileSpeciesDef("solar_dragon", "Güneş Pullu Agamalar", 1850, 8, "Kozmik", "Ay Biyo-Teraryumu", "Altın pullarıyla ışık saçan egzotik ejder türü.")
    )

    // 24 Genetic Reptile Morphs -> 24 * 24 = 576 Terrarium Combos
    val reptileMorphs: List<ReptileMorphDef> = listOf(
        ReptileMorphDef("wild_emerald", "Doğal Zümrüt", Color(0xFF2E7D32), Color(0xFF81C784), 1.0f),
        ReptileMorphDef("sun_tangerine", "Mandalina Güneşi", Color(0xFFFF6D00), Color(0xFFFFD54F), 1.4f),
        ReptileMorphDef("snow_blizzard", "Kar Tipisi Albino", Color(0xFFFDFBF7), Color(0xFFE0F7FA), 1.9f),
        ReptileMorphDef("piebald", "Alacalı Piebald", Color(0xFFFAFAFA), Color(0xFF795548), 1.8f),
        ReptileMorphDef("nosy_be_blue", "Nosy Be Safir", Color(0xFF0288D1), Color(0xFF00E5FF), 2.1f),
        ReptileMorphDef("ambanja_rainbow", "Ambanja Gökkuşağı", Color(0xFF00BFA5), Color(0xFFFF4081), 2.5f),
        ReptileMorphDef("black_night", "Kara Şövalye", Color(0xFF18181B), Color(0xFF52525B), 2.6f),
        ReptileMorphDef("lavender_ghost", "Lavanta Hayalet", Color(0xFFB39DDB), Color(0xFFEDE7F6), 2.0f),
        ReptileMorphDef("blood_crimson", "Yakut Kızıl", Color(0xFFD32F2F), Color(0xFFFF8A65), 1.85f),
        ReptileMorphDef("lemon_frost", "Limon Kırağı", Color(0xFFFDD835), Color(0xFFFFF9C4), 2.2f),
        ReptileMorphDef("galaxy_speckle", "Galaksi Benekli", Color(0xFF1A237E), Color(0xFF64FFDA), 2.4f),
        ReptileMorphDef("coral_glow", "Mercan Parıltısı", Color(0xFFFF7043), Color(0xFFF8BBD0), 1.95f),
        ReptileMorphDef("jade_moss", "Yeşim Yosun", Color(0xFF00695C), Color(0xFFA7FFEB), 1.65f),
        ReptileMorphDef("desert_amber", "Çöl Kehribarı", Color(0xFFD97706), Color(0xFFFDE68A), 1.55f),
        ReptileMorphDef("hypo_zero", "Sıfır Gümüş", Color(0xFFCFD8DC), Color(0xFFFFFFFF), 2.3f),
        ReptileMorphDef("axanthic", "Aksantik Karbon", Color(0xFF455A64), Color(0xFFB0BEC5), 2.05f),
        ReptileMorphDef("turquoise_mist", "Turkuaz Sis", Color(0xFF00ACC1), Color(0xFF84FFFF), 1.85f),
        ReptileMorphDef("copper_metallic", "Metalik Bakır", Color(0xFFBF360C), Color(0xFFFFAB91), 1.9f),
        ReptileMorphDef("tiger_flare", "Kaplan Şerit", Color(0xFFF57C00), Color(0xFF212121), 1.75f),
        ReptileMorphDef("orchid_pastel", "Orkide Pastel", Color(0xFFCE93D8), Color(0xFFFFF176), 2.15f),
        ReptileMorphDef("neon_biolum", "Biyo-Neon", Color(0xFF00E676), Color(0xFF1DE9B6), 2.45f),
        ReptileMorphDef("royal_gold", "Kraliyet Altını", Color(0xFFFFCA28), Color(0xFF795548), 2.35f),
        ReptileMorphDef("aurora_prism", "Kutup Prizması", Color(0xFF7C4DFF), Color(0xFF00E5FF), 2.7f),
        ReptileMorphDef("phoenix_ember", "Anka Koru", Color(0xFFE53935), Color(0xFFFFEA00), 2.9f)
    )

    // 16 Active 3D Companions (hovering beside the player in 3D!)
    val mythicCompanions: List<MythicCompanionDef> = listOf(
        MythicCompanionDef("comp_budgie_sky", "Maviş Yoldaş", "Konuşkan Muhabbet", 280, 1, Color(0xFF42A5F5), Color(0xFF1565C0), Color(0xFF90CAF9), 5, 4.5f, true, "Omzunun yanında uçar, yakındaki eserleri toplar!"),
        MythicCompanionDef("comp_cockatiel_sun", "Islıkçı Sultan", "Altın Sultan Papağanı", 520, 2, Color(0xFFFFD54F), Color(0xFFFAFAFA), Color(0xFFFFEE58), 8, 5.5f, true, "Hırsız dükkana girince çığlık atıp seni uyarır."),
        MythicCompanionDef("comp_pirate_macaw", "Kaptan Kanca Ara", "Korsan Ara Papağanı", 980, 3, Color(0xFFE53935), Color(0xFF1E88E5), Color(0xFFFFCA28), 14, 7.0f, true, "Hazine Adası şansını ve korsan ganimetini artırır."),
        MythicCompanionDef("comp_phoenix", "Altın Zümrüdüanka", "Efsanevi Anka Kuşu", 2400, 5, Color(0xFFFF6D00), Color(0xFFFFD54F), Color(0xFFFFEA00), 24, 9.0f, true, "Alev izi bırakarak yanından uçar, altını %24 artırır!"),
        MythicCompanionDef("comp_crystal_jelly", "Kristal Denizanası", "Süzülen Akva Ruhu", 1150, 3, Color(0xFF00E5FF), Color(0xFF84FFFF), Color(0xFF4DD0E1), 15, 7.2f, false, "Su altında ve denizde inci bulma şansını katlar."),
        MythicCompanionDef("comp_cyber_owl", "Siber Neon Baykuş", "Gece Teknoloji Dostu", 1680, 4, Color(0xFF7C4DFF), Color(0xFF00E5FF), Color(0xFFE040FB), 19, 8.2f, true, "Gece görüşü ve polis radarı uyarısı verir!"),
        MythicCompanionDef("comp_lunar_falcon", "Ay Tozu Şahini", "Uzay Kaşifi Kuşu", 2200, 6, Color(0xFFE0E7FF), Color(0xFF60A5FA), Color(0xFF38BDF8), 22, 9.5f, true, "Ay Üssü'nde kristal toplama hızını ikiye katlar."),
        MythicCompanionDef("comp_emerald_dragon", "Zümrüt Minyatür Ejder", "Botanik Ejderhası", 2650, 6, Color(0xFF10B981), Color(0xFF047857), Color(0xFF6EE7B7), 26, 9.2f, true, "Bahçe ve şube gelirlerine efsanevi şans katar."),
        MythicCompanionDef("comp_golden_canary", "Şanslı Altın Kanarya", "Melodi Dostu", 440, 1, Color(0xFFFFCA28), Color(0xFFF59E0B), Color(0xFFFFF176), 9, 5.2f, true, "Müşterilerin sabrını ve bahşiş oranını yükseltir."),
        MythicCompanionDef("comp_aurora_hummingbird", "Aurora Sinekkuşu", "Işık Hızı Yoldaşı", 1320, 4, Color(0xFF14B8A6), Color(0xFFF472B6), Color(0xFF22D3EE), 17, 8.0f, true, "10m yarıçapındaki eserleri otomatik kapar!"),
        MythicCompanionDef("comp_axolotl_fly", "Uçan Aksolotl Meleği", "Nadir Amfibi Ruhu", 1480, 4, Color(0xFFF48FB1), Color(0xFFFCE4EC), Color(0xFFFF80AB), 18, 7.6f, false, "Akvaryum ve Aqua Zoo ziyaretçilerini büyüler."),
        MythicCompanionDef("comp_royal_eagle", "Başkanlık Altın Kartalı", "Devlet Mührü Yoldaşı", 2900, 7, Color(0xFFD4AF37), Color(0xFF3E2723), Color(0xFFFFD54F), 28, 10.0f, true, "Saray baskınları ve imparatorluk vergisini güçlendirir."),
        MythicCompanionDef("comp_sakura_finch", "Sakura İspinoz Ruhu", "Bahar Müjdecisi", 680, 2, Color(0xFFF9A8D4), Color(0xFFFDF2F8), Color(0xFFF472B6), 11, 6.0f, true, "Pembe çiçek parıltısı saçar, üreme hızını artırır."),
        MythicCompanionDef("comp_shadow_raven", "Gölge Kuzgunu", "Gece Baskın Ortağı", 1750, 5, Color(0xFF27272A), Color(0xFF71717A), Color(0xFFEF4444), 20, 8.5f, true, "Soygun ve düğün baskınlarında gizlilik sağlar."),
        MythicCompanionDef("comp_coral_seahorse", "Mercan Peri Denizatlısı", "Resif Koruyucusu", 920, 3, Color(0xFFFB7185), Color(0xFFFDBA74), Color(0xFFFFE4E6), 13, 6.8f, false, "Mercan dalışı ve açık deniz ödüllerini artırır."),
        MythicCompanionDef("comp_starlight_phoenix", "Yıldıztozu Zümrüdü", "Kozmik Galaksi Yoldaşı", 3800, 9, Color(0xFF312E81), Color(0xFF38BDF8), Color(0xFFFACC15), 35, 12.0f, true, "En üst düzey yoldaş: 12m oto-eser & +%35 şans!")
    )

    val empireFlags: List<EmpireFlagDef> = listOf(
        EmpireFlagDef("flag_crescent_gold", "Altın Hilal", Color(0xFFD32F2F), Color(0xFFFFD54F), "★"),
        EmpireFlagDef("flag_turquoise_eagle", "Turkuaz Kartal", Color(0xFF00838F), Color(0xFFE0F7FA), "✦"),
        EmpireFlagDef("flag_royal_crown", "Kraliyet Tacı", Color(0xFF4A148C), Color(0xFFFFCA28), "♛"),
        EmpireFlagDef("flag_emerald_wing", "Zümrüt Kanat", Color(0xFF1B5E20), Color(0xFFA7F3D0), "🪶"),
        EmpireFlagDef("flag_ocean_trident", "Okyanus Üçgeni", Color(0xFF0D47A1), Color(0xFF00E5FF), "🔱"),
        EmpireFlagDef("flag_phoenix_sun", "Anka Güneşi", Color(0xFFBF360C), Color(0xFFFFEA00), "☀"),
        EmpireFlagDef("flag_cyber_prism", "Siber Prizma", Color(0xFF1E1B4B), Color(0xFFE040FB), "◆"),
        EmpireFlagDef("flag_sakura_crest", "Sakura Mührü", Color(0xFFAD1457), Color(0xFFFCE4EC), "✿"),
        EmpireFlagDef("flag_pirate_gold", "Korsan Hazinesi", Color(0xFF212121), Color(0xFFFFAB00), "⚓"),
        EmpireFlagDef("flag_lunar_star", "Ay Üssü Yıldızı", Color(0xFF263238), Color(0xFF38BDF8), "☾"),
        EmpireFlagDef("flag_coral_wave", "Mercan Dalgası", Color(0xFF00695C), Color(0xFFFF7043), "〰"),
        EmpireFlagDef("flag_diamond_apex", "Apex Elmas", Color(0xFF111827), Color(0xFF00F5D4), "❖")
    )

    val tuningParts: List<VehicleTuningPartDef> = listOf(
        VehicleTuningPartDef("tune_turbo", "Çift Turbo Şarj", "Motor", 450, 18, 0, 0, Color(0xFFFF5252), "Tüm araçların son hızını +%18 artırır."),
        VehicleTuningPartDef("tune_nitro", "Plazma Nitro Enjeksiyon", "Motor", 880, 26, 0, 0, Color(0xFF00E5FF), "Yarış ve şehir sürüşünde +%26 hız patlaması sağlar."),
        VehicleTuningPartDef("tune_cargo_rack", "Geniş Kargo Modülü", "Kasa", 520, 0, 25, 0, Color(0xFFFFB300), "Tüm kargo ve dış ticaret ödüllerini +%25 büyütür."),
        VehicleTuningPartDef("tune_titanium_vault", "Titanyum Zırh Kasası", "Kasa", 960, 0, 35, 10, Color(0xFF90A4AE), "Kargo kapasitesini +%35 artırır, soygun hasarını azaltır."),
        VehicleTuningPartDef("tune_radar_jammer", "Polis Radar Bozucu", "Elektronik", 780, 4, 0, 45, Color(0xFF7C4DFF), "Polis takibi ve ceza riskini %45 düşürür."),
        VehicleTuningPartDef("tune_aero_wings", "Aktif Karbon Rüzgarlık", "Şasi", 620, 12, 5, 0, Color(0xFF26D07C), "Viraj tutuşu ve +%12 aerodinamik hız katar."),
        VehicleTuningPartDef("tune_gold_plate", "24 Ayar Altın Kaplama", "Görünüm", 1450, 5, 20, 0, Color(0xFFFFD54F), "Aracını 3D dünyada altın yansımayla parlatır!"),
        VehicleTuningPartDef("tune_hydro_prop", "Türbin Su Jeti", "Deniz", 690, 20, 15, 0, Color(0xFF00ACC1), "Tekne, Denizaltı ve Jet-Ski hızını +%20 artırır."),
        VehicleTuningPartDef("tune_lunar_thruster", "İyon Uzay İticisi", "Hava/Uzay", 1250, 28, 25, 15, Color(0xFFE040FB), "Jetpack, uçak ve Ay Rover performansını uçurur!"),
        VehicleTuningPartDef("tune_custom_horn", "Kraliyet Melodi Kornası", "Görünüm", 320, 2, 10, 0, Color(0xFFF472B6), "Müşteri ve kargo bonusuna +%10 prestij katar.")
    )

    val neonColors: List<NeonUnderglowDef> = listOf(
        NeonUnderglowDef("none", "Neon Yok", Color(0xFF37474F), 0),
        NeonUnderglowDef("neon_cyan", "Buz Turkuazı", Color(0xFF00E5FF), 220),
        NeonUnderglowDef("neon_magenta", "Siber Pembe", Color(0xFFE040FB), 260),
        NeonUnderglowDef("neon_gold", "İmparator Altını", Color(0xFFFFD54F), 320),
        NeonUnderglowDef("neon_lime", "Radyoaktif Yeşil", Color(0xFF76FF03), 240),
        NeonUnderglowDef("neon_crimson", "Yakut Kızıl", Color(0xFFFF1744), 260),
        NeonUnderglowDef("neon_royal", "Kraliyet Moru", Color(0xFF7C4DFF), 280),
        NeonUnderglowDef("neon_sunset", "Gün Batımı Turuncu", Color(0xFFFF6D00), 250),
        NeonUnderglowDef("neon_ice", "Ay Beyazı LED", Color(0xFFE0F7FA), 240),
        NeonUnderglowDef("neon_aurora", "Kutup Zümrütü", Color(0xFF00E676), 340)
    )

    val villaUpgrades: List<VillaUpgradeDef> = listOf(
        VillaUpgradeDef("villa_pool", "Sonsuzluk Yüzme Havuzu", 950, 8, 45, Color(0xFF00E5FF), "Villa bahçesinde ışıldayan turkuaz yüzme havuzu ve teras."),
        VillaUpgradeDef("villa_shark_wall", "Dev Köpekbalığı Duvar Akvaryumu", 1450, 12, 75, Color(0xFF0288D1), "Salon duvarını boydan boya kaplayan cam okyanus akvaryumu!"),
        VillaUpgradeDef("villa_trophy_hall", "Altın Kupa & Eser Salonu", 1100, 14, 65, Color(0xFFFFD54F), "Kazandığın kupaları ve nadir eserleri sergileyen lüks galeri."),
        VillaUpgradeDef("villa_helipad", "Özel Çatı Helikopter Pisti", 1600, 10, 90, Color(0xFFFF7043), "Uçak ve helikopterinle doğrudan villanın çatısına in!"),
        VillaUpgradeDef("villa_vault", "Lazerli Yeraltı Altın Kasası", 1350, 9, 85, Color(0xFF26D07C), "Hırsızlardan %100 korunan özel pasif yatırım kasası."),
        VillaUpgradeDef("villa_koi_stream", "Cam Tabanlı Koi Deresi", 880, 7, 40, Color(0xFF4DD0E1), "Giriş köprüsünün altından akan aydınlatmalı Koi havuzu."),
        VillaUpgradeDef("villa_zen_garden", "Sakura VIP Konuk Terası", 1050, 10, 60, Color(0xFFF48FB1), "VIP ünlü konukların ağırlanıp ekstra bahşiş bıraktığı teras."),
        VillaUpgradeDef("villa_solar_spire", "Kristal Güneş Enerji Kulesi", 1250, 11, 80, Color(0xFFCE93D8), "Tüm villa ve dükkan bakım masraflarını azaltan temiz enerji!")
    )

    val vipCelebrities: List<VipCelebrityDef> = listOf(
        VipCelebrityDef("vip_aria", "Pop Yıldızı Aria", "Küresel Müzik İkonu", CreatureKind.BIRD, "cockatoo", 2.1f, 4, Color(0xFFFF4081), "Klibimde dans eden beyaz bir Kakadu istiyorum!"),
        VipCelebrityDef("vip_kaptan", "Amiral Denizhan", "Yat Filosu Sahibi", CreatureKind.FISH, "arowana", 2.3f, 5, Color(0xFF00E5FF), "Dev yatımın salonuna zırhlı bir Gümüş Arowana arıyorum."),
        VipCelebrityDef("vip_chef", "Şef Emre", "3 Yıldızlı Gurme", CreatureKind.BIRD, "toucan", 1.9f, 3, Color(0xFFFFB300), "Restoran bahçemin maskotu olacak bir Tukan var mı?"),
        VipCelebrityDef("vip_astronaut", "Kozmonot Selin", "Ay Üssü Komutanı", CreatureKind.BIRD, "hyacinth_macaw", 2.4f, 6, Color(0xFF7C4DFF), "Ay kubbemizin ilk evcil efsanesi Sümbül Ara olacak!"),
        VipCelebrityDef("vip_sultan", "Prenses Yasemin", "Dubai Koleksiyoneri", CreatureKind.FISH, "discus", 2.2f, 5, Color(0xFFFFD54F), "En parlak renkli Discus balığını koleksiyonuma katar mısın?"),
        VipCelebrityDef("vip_gamer", "Yayıncı Kaan", "10M Abone Fenomen", CreatureKind.BIRD, "african_grey", 1.85f, 3, Color(0xFF26D07C), "Canlı yayında benimle konuşacak zeki bir Jako papağanı lazım!"),
        VipCelebrityDef("vip_prof", "Prof. Dr. İlker", "Deniz Biyoloğu", CreatureKind.FISH, "axolotl", 1.95f, 4, Color(0xFFF48FB1), "Araştırma akvaryumum için sağlıklı bir Aksolotl arıyorum."),
        VipCelebrityDef("vip_dj", "DJ Volkan", "Festival Yıldızı", CreatureKind.BIRD, "sun_conure", 1.8f, 3, Color(0xFFFF6D00), "Sahne ışıkları gibi parlayan bir Güneş Konuru harika olur!"),
        VipCelebrityDef("vip_architect", "Mimar Elif", "Lüks Villa Tasarımcısı", CreatureKind.FISH, "koi", 2.0f, 4, Color(0xFF42A5F5), "Yeni villanın zen göleti için şampiyon bir Koi arıyorum."),
        VipCelebrityDef("vip_director", "Yönetmen Tarık", "Sinema Ustası", CreatureKind.BIRD, "scarlet_macaw", 2.25f, 5, Color(0xFFE53935), "Yeni macera filmimizin başrolüne görkemli Kırmızı Ara gerek!"),
        VipCelebrityDef("vip_baron", "Yatırımcı Kenan", "Borsa Lideri", CreatureKind.FISH, "flowerhorn", 2.15f, 4, Color(0xFFAB47BC), "Ofisimde şans getirmesi için Flowerhorn alacağım."),
        VipCelebrityDef("vip_botanist", "Kontes Vera", "Botanik Sanatçısı", CreatureKind.BIRD, "gouldian", 1.9f, 3, Color(0xFF66BB6A), "Kış bahçem için gökkuşağı gibi Gould İspinozu bakıyorum.")
    )

    val storyMissions: List<StoryMissionDef> = listOf(
        StoryMissionDef(0, "story_01_shop", "Bölüm 1: İlk Kanatlar", "Dükkana Canlılık Kat", "Dükkanında en az 4 sağlıklı kuş veya balık barındır.", 4, 320, 45, 2),
        StoryMissionDef(1, "story_02_feed", "Bölüm 2: Gurme Bakım", "Özel Yem Ustası", "200 yem kataloğundan en az 5 farklı yem çeşidini hayvanlarına ver.", 5, 420, 60, 3),
        StoryMissionDef(2, "story_03_cargo", "Bölüm 3: Bulvar Kuryesi", "Hızlı Teslimat Ağı", "Şehir kargo teslimatlarından en az 3 sözleşme tamamla.", 3, 550, 80, 4),
        StoryMissionDef(3, "story_04_security", "Bölüm 4: Güvenli Mağaza", "Hırsız Avcısı", "Ağ Fırlatıcı veya elinle en az 1 dükkan hırsızını yakala (veya ihbar et).", 1, 680, 95, 5),
        StoryMissionDef(4, "story_05_companion", "Bölüm 5: Sadık Yoldaş", "Omuz Dostu Edin", "Yoldaşlar & Teraryum panelinden 1 aktif 3D yoldaş kuş seç.", 1, 750, 110, 6),
        StoryMissionDef(5, "story_06_island", "Bölüm 6: Korsan Koyuna Yelken", "Hazine Adası Keşfi", "Açık Denizdeki Hazine Adası'na (85, 195) gidip 1 gizli sandık kaz.", 1, 950, 140, 8),
        StoryMissionDef(6, "story_07_zoo", "Bölüm 7: Denizaltı Tüneli", "Akva Hayvanat Bahçesi", "Aqua Zoo bilet gişesini en az Seviye 2'ye çıkarıp turist çek.", 2, 1150, 160, 9),
        StoryMissionDef(7, "story_08_villa", "Bölüm 8: Kuzey Malikanesi", "Lüks Villa Sahibi", "Kuzey Villalar'da özel malikaneyi satın al ve ilk yükseltmeni kur.", 1, 1600, 210, 12),
        StoryMissionDef(8, "story_09_wedding", "Bölüm 9: Efsanevi Baskın", "İso'nun Düğünü Operasyonu", "Altın Kır Düğünü alanında en az 1 düğün baskınını tamamla.", 1, 2100, 260, 15),
        StoryMissionDef(9, "story_10_moon", "Bölüm 10: Yerçekimsiz Uçuş", "Ay Üssü Çıkarması", "3D Ay Üssü'ne ışınlanıp Ay kristali topla!", 1, 2600, 320, 20),
        StoryMissionDef(10, "story_11_palace", "Bölüm 11: Küresel Hakimiyet", "Saray Yönetimi", "En az 2 ülkenin sarayını basıp yönetimini devral.", 2, 3400, 420, 28),
        StoryMissionDef(11, "story_12_empire", "Bölüm 12: Galaktik İmparator", "İmparatorluğu İlan Et", "Kendi imparatorluk adını seç, araç modifiye et ve 15+ esere ulaş!", 15, 5500, 750, 50)
    )

    val aquascapeThemes: List<AquascapeThemeDef> = listOf(
        AquascapeThemeDef("iwagumi", "Zen Iwagumi Kayalık", "monte_carlo", "AQUASOIL", 380, Color(0xFF4CAF50), "Halı bitkili minimalist taş peyzajı."),
        AquascapeThemeDef("amazon_jungle", "Amazon Yağmur Ormanı", "amazon_sword", "SAND", 440, Color(0xFF2E7D32), "Dev kılıç yaprakları ve kızıl köklerin uyumu."),
        AquascapeThemeDef("dutch_garden", "Hollanda Renkli Bahçe", "rotala_red", "AQUASOIL", 520, Color(0xFFE91E63), "Kızıl ve yeşil bitkilerin katmanlı şöleni."),
        AquascapeThemeDef("coral_lagoon", "Tropik Mercan Lagünü", "bucephalandra", "CORAL_SAND", 610, Color(0xFF00BCD4), "Berrak resif kumu ve koyu zümrüt yapraklar."),
        AquascapeThemeDef("sakura_pond", "Sakura Lotus Göleti", "red_lotus", "SILICA", 560, Color(0xFFF48FB1), "Yüzen nilüferler ve sakin Koi uyumu."),
        AquascapeThemeDef("paludarium_mist", "Sisli Paludaryum", "java_moss", "LAVA_ROCK", 490, Color(0xFF00897B), "Lav kayaları üstünde yosun halısı."),
        AquascapeThemeDef("moon_crystal_tank", "Ay Kristali Biyo-Tank", "biolum_anemone", "MOON_QUARTZ", 780, Color(0xFF7C4DFF), "Işıldayan biyo-anemonlar ve ay kuvarsı."),
        AquascapeThemeDef("emperor_reef", "İmparatorluk Dev Resifi", "sea_fan_purple", "CORAL_SAND", 920, Color(0xFFFFD54F), "Jüri rekoru kıran altın taçlı okyanus tasarımı!")
    )

    val parrotRhythmTracks: List<ParrotRhythmTrackDef> = listOf(
        ParrotRhythmTrackDef("track_kordon", "Ege Kordon Neşesi", "110 BPM", 220, listOf("Cik", "Pır", "Cik", "Islık")),
        ParrotRhythmTrackDef("track_pirate", "Korsan Papağan Şarkısı", "124 BPM", 310, listOf("Hey!", "Ahoi", "Kanat", "Cik")),
        ParrotRhythmTrackDef("track_rap", "Jako Beatbox Düellosu", "136 BPM", 420, listOf("Boom", "Tık", "Şak", "Boom")),
        ParrotRhythmTrackDef("track_samba", "Rio Karnavalı Dansı", "142 BPM", 490, listOf("La", "Çırp", "Islık", "Şampiyon")),
        ParrotRhythmTrackDef("track_sakura", "Tokyo Zen Melodisi", "105 BPM", 340, listOf("Ding", "Şak", "Melodi", "Huzur")),
        ParrotRhythmTrackDef("track_wedding", "Davul-Zurna Halay Ritim", "148 BPM", 560, listOf("Düm", "Tek", "Halay", "Hey!")),
        ParrotRhythmTrackDef("track_moon", "Galaktik Synthwave", "130 BPM", 620, listOf("Bip", "Lazer", "Uzay", "Işık")),
        ParrotRhythmTrackDef("track_emperor", "İmparatorluk Final Konseri", "156 BPM", 850, listOf("Taç", "Kanat", "Altın", "Zafer!"))
    )

    val billboardSlots: List<BillboardPlacement> = listOf(
        BillboardPlacement("bb_street_main", "Ana Dükkan Bulvar Panosu", 12.0f, 3.8f, 0f),
        BillboardPlacement("bb_pier_entry", "Sahil İskelesi Giriş Panosu", 1.5f, 16.5f, 20f),
        BillboardPlacement("bb_park_plaza", "Merkez Park Meydan Panosu", 24.0f, -38.0f, -15f),
        BillboardPlacement("bb_east_sky", "Doğu Gökdelen Neon Panosu", 118.0f, -29.0f, -35f),
        BillboardPlacement("bb_airport", "Havalimanı VIP Karşılama Panosu", -92.0f, -52.0f, 40f),
        BillboardPlacement("bb_white_house", "Başkent Saray Bulvar Panosu", 68.0f, -135.0f, 15f),
        BillboardPlacement("bb_aqua_zoo", "Aqua Zoo Giriş Kemer Panosu", -115.0f, -12.0f, -10f),
        BillboardPlacement("bb_cosmic_port", "Galaktik Yıldız Limanı Panosu", 126.0f, 12.5f, 25f)
    )

    val billboardPlacements: List<BillboardPlacement>
        get() = billboardSlots

    fun reptileComboCount(): Int = reptileSpecies.size * reptileMorphs.size // 576

    fun reptileById(id: String): ReptileSpeciesDef =
        reptileSpecies.firstOrNull { it.id == id } ?: reptileSpecies.first()

    fun reptileMorphById(id: String): ReptileMorphDef =
        reptileMorphs.firstOrNull { it.id == id } ?: reptileMorphs.first()

    fun companionById(id: String): MythicCompanionDef? =
        mythicCompanions.firstOrNull { it.id == id }

    fun empireRankFor(reputation: Int, governedCountriesCount: Int): EmpireRank {
        var best = EmpireRank.APPRENTICE
        for (rank in EmpireRank.entries) {
            if (reputation >= rank.minRep && governedCountriesCount >= rank.minCountries) {
                best = rank
            }
        }
        return best
    }

    fun tuningPartById(id: String): VehicleTuningPartDef? =
        tuningParts.firstOrNull { it.id == id }

    fun neonById(id: String): NeonUnderglowDef =
        neonColors.firstOrNull { it.id == id } ?: neonColors.first()

    fun neonColorForId(id: String): Color? =
        if (id.isBlank() || id == "none") null else neonColors.firstOrNull { it.id == id }?.color

    fun flagById(id: String): EmpireFlagDef =
        empireFlags.firstOrNull { it.id == id } ?: empireFlags.first()

    fun parseCsvSet(raw: String): Set<String> {
        if (raw.isBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.trim().takeIf(String::isNotEmpty) }.toSet()
    }

    fun encodeCsvSet(set: Set<String>): String =
        set.filter { it.isNotBlank() }.sorted().joinToString(",")

    /** Counts unique empire, reptile, companion, tuning, gadget, villa, story, VIP & mini-game entries. */
    fun totalFeatureCatalogEntries(): Int =
        reptileComboCount() +
            mythicCompanions.size +
            empireFlags.size +
            EmpireRank.entries.size +
            tuningParts.size +
            neonColors.size +
            TacticalGadgetType.entries.size +
            villaUpgrades.size +
            vipCelebrities.size +
            storyMissions.size +
            aquascapeThemes.size +
            parrotRhythmTracks.size +
            billboardSlots.size +
            CosmicAndNationCatalog.cosmicWorlds.size +
            CosmicAndNationCatalog.countryPalaces.size +
            CosmicAndNationCatalog.weddingRaids.size +
            CosmicAndNationCatalog.blackMarketDeals.size +
            PresidentialDecree.entries.size
}
