package com.example.game.model

import androidx.compose.ui.graphics.Color
import kotlin.math.roundToInt

enum class CombatCategory(val title: String, val shortLabel: String, val accentColor: Color) {
    WEAPON("Silahlar & Kılıçlar", "Silah", Color(0xFFEF4444)),
    ARMOR("Zırh & Kalkanlar", "Zırh", Color(0xFF3B82F6)),
    VEHICLE("Savaş Araçları & Mechler", "Savaş Aracı", Color(0xFFF59E0B)),
    MECHANIC("Savaş Mekanikleri & Stiller", "Mekanik", Color(0xFF10B981)),
    DRONE("Dronlar & Otomatik Taretler", "Dron/Taret", Color(0xFF06B6D4)),
    MODULE("Efsun, İksir & Çipler", "Modül/Efsun", Color(0xFFA855F7))
}

enum class CombatElement(val title: String, val color: Color, val effectLabel: String) {
    PHYSICAL("Kinetik", Color(0xFFCBD5E1), "Zırh Delici Darbe"),
    FIRE("Ateş", Color(0xFFF97316), "Sürekli Yanma Hasarı"),
    ICE("Buz", Color(0xFF38BDF8), "Düşmanı Yavaşlatma"),
    LIGHTNING("Yıldırım", Color(0xFFFACC15), "Zincirleme Şok"),
    PLASMA("Plazma", Color(0xFFE040FB), "Kalkan Eritici Enerji"),
    VOID("Hiçlik", Color(0xFF7C3AED), "Yaşam Çalma & Zayıflatma"),
    NATURE("Biyo-Doğa", Color(0xFF22C55E), "Zehir & Can Yenileme"),
    SONIC("Sonik Dalga", Color(0xFF06B6D4), "Sersemletme Şoku"),
    SOLAR("Güneş Işını", Color(0xFFFFD54F), "Kritik Patlama Bonusu"),
    QUANTUM("Kuantum", Color(0xFF2DD4BF), "Çoklu Vuruş Yankısı")
}

enum class CombatRank(val title: String, val powerMul: Float, val priceMul: Float, val color: Color) {
    STANDARD("Standart", 1.0f, 1.0f, Color(0xFF94A3B8)),
    VETERAN("Kıdemli Mk-II", 1.32f, 1.45f, Color(0xFF22C55E)),
    ELITE("Elit Mk-III", 1.72f, 2.15f, Color(0xFF38BDF8)),
    MYTHIC("Efsanevi Mk-IV", 2.28f, 3.20f, Color(0xFFA855F7)),
    IMPERIAL("İmparatorluk Omega", 3.10f, 4.80f, Color(0xFFFFD54F))
}

data class CombatArchetype(
    val id: String,
    val name: String,
    val mechanicDesc: String,
    val baseAttack: Int,
    val baseDefense: Int,
    val baseSpeedBonus: Int,
    val baseCritPct: Int
)

data class CombatMaterial(
    val id: String,
    val prefix: String,
    val statMul: Float,
    val priceBase: Int
)

data class CombatItemDef(
    val globalIndex: Int,
    val id: String,
    val name: String,
    val category: CombatCategory,
    val element: CombatElement,
    val rank: CombatRank,
    val materialName: String,
    val archetypeName: String,
    val mechanicSummary: String,
    val attackPower: Int,
    val defensePower: Int,
    val speedBonus: Int,
    val critChancePct: Int,
    val priceGold: Int,
    val minLevel: Int
) {
    val totalPower: Int
        get() = attackPower + defensePower + speedBonus * 2 + critChancePct * 3
}

data class CombatSearchPage(
    val items: List<CombatItemDef>,
    val totalMatchingCount: Int,
    val page: Int,
    val totalPages: Int
)

data class ElementalReactionDef(
    val id: String,
    val title: String,
    val elemA: CombatElement,
    val elemB: CombatElement,
    val bonusDamageMul: Float,
    val bonusHealPct: Int,
    val description: String,
    val color: Color
)

data class CombatBossDef(
    val id: String,
    val name: String,
    val title: String,
    val stage: Int,
    val element: CombatElement,
    val maxHp: Int,
    val attackDamage: Int,
    val shieldHp: Int,
    val rewardGold: Int,
    val rewardXp: Int,
    val rewardCrystals: Int,
    val recommendedPower: Int,
    val specialMechanic: String,
    val accentColor: Color
)

data class BountyContractDef(
    val id: String,
    val targetName: String,
    val regionLabel: String,
    val difficultyStars: Int,
    val requiredWins: Int,
    val rewardGold: Int,
    val rewardCrystals: Int,
    val rewardXp: Int,
    val element: CombatElement
)

data class CyberPetArmorDef(
    val id: String,
    val name: String,
    val bonusAttack: Int,
    val bonusDefense: Int,
    val bonusCritPct: Int,
    val passiveSkill: String,
    val priceGold: Int,
    val accentColor: Color
)

data class ArenaRankTier(
    val tier: Int,
    val title: String,
    val minPoints: Int,
    val goldBonusPct: Int,
    val color: Color
)

enum class CombatMoveKind(val title: String, val staminaCost: Int, val cooldownDesc: String) {
    QUICK_STRIKE("Hızlı Saldırı", 0, "Kombo +1 & Enerji Doldurur"),
    HEAVY_CLEAVE("Ağır Parçalayıcı", 25, "Yüksek Hasar + Kalkan Kırma"),
    PARRY_GUARD("Kusursuz Savuşturma", 15, "Gelen Hasarı %80 Azaltır & Karşı Vuruş"),
    ELEMENTAL_BURST("Element Reaksiyonu", 35, "Silah + Mekanik Elementi Patlatır"),
    DRONE_SWARM("Dron & Pet Desteği", 20, "Dron + Zırhlı Pet Çifte Vuruş + Şifa"),
    VEHICLE_STRIKE("Savaş Aracı Saldırısı", 40, "Mech/Tank/Jet Ağır Ateş Desteği"),
    ADRENALINE_ULTIMATE("İmparatorluk Ultisi", 0, "100 Adrenalinle Yıkıcı Bitirici")
}

data class CombatLoadoutState(
    val equippedWeaponId: String = "cbt_0_0_0_1_0",
    val equippedArmorId: String = "cbt_1_0_0_0_0",
    val equippedVehicleId: String = "cbt_2_0_0_3_0",
    val equippedMechanicId: String = "cbt_3_0_0_4_0",
    val equippedDroneId: String = "cbt_4_0_0_5_0",
    val equippedModuleId: String = "cbt_5_0_0_8_0",
    val ownedItemIds: Set<String> = setOf(
        "cbt_0_0_0_1_0",
        "cbt_1_0_0_0_0",
        "cbt_2_0_0_3_0",
        "cbt_3_0_0_4_0",
        "cbt_4_0_0_5_0",
        "cbt_5_0_0_8_0"
    ),
    val forgeLevels: Map<String, Int> = emptyMap(),
    val arenaPoints: Int = 0,
    val bossesDefeated: Int = 0,
    val bountiesClaimed: Set<String> = emptySet(),
    val ownedPetArmors: Set<String> = emptySet(),
    val equippedPetArmorId: String = "",
    val lootChestsPending: Int = 1,
    val totalDamageDealt: Long = 0L
)

data class ActiveBossBattleState(
    val boss: CombatBossDef,
    val bossHp: Int,
    val bossShield: Int,
    val playerHp: Int,
    val playerMaxHp: Int,
    val playerShield: Int,
    val stamina: Int,
    val adrenaline: Int,
    val comboCount: Int,
    val turnNumber: Int,
    val lastReactionName: String? = null,
    val lastLog: String = "Savaş başladı! Hamleni seç ve komboyu büyüt.",
    val isVictory: Boolean = false,
    val isDefeat: Boolean = false
)

object CombatArsenalCatalog {

    // 6 Categories x 15 Archetypes x 24 Materials x 10 Elements x 5 Ranks = 108,000 Unique Combat Items/Mechanics!
    private val archetypesByCategory: Map<CombatCategory, List<CombatArchetype>> = mapOf(
        CombatCategory.WEAPON to listOf(
            CombatArchetype("katana", "Siber Katana", "Hızlı kesiklerle kritik şansını katlar", 42, 6, 12, 14),
            CombatArchetype("plasma_rifle", "Plazma Tüfeği", "Orta menzilden enerji kalkanlarını eritir", 48, 4, 8, 10),
            CombatArchetype("twin_daggers", "Çift Suikast Hançeri", "Çift vuruş kombosuyla zayıf noktayı vurur", 38, 4, 18, 20),
            CombatArchetype("war_hammer", "Titan Savaş Çekici", "Ağır darbeyle düşman zırhını parçalar", 58, 12, 2, 8),
            CombatArchetype("laser_bow", "Foton Enerji Yayı", "Tam odaklanmada delici kritik ok fırlatır", 45, 5, 11, 16),
            CombatArchetype("flame_spear", "Ejder Mızrağı", "Geniş menzil süpürmesiyle yanma bırakır", 47, 8, 9, 11),
            CombatArchetype("shock_scythe", "Fırtına Tırpanı", "Saldırı başına adrenalin doldurur", 50, 5, 13, 15),
            CombatArchetype("railgun", "Elektromanyetik Raylı Top", "Zırhı tamamen yok sayan hiper hız mermisi", 64, 3, 4, 14),
            CombatArchetype("thunder_staff", "Yıldırım Asası", "Element reaksiyon hasarını %25 artırır", 44, 7, 10, 13),
            CombatArchetype("neutron_axe", "Nötron Savaş Baltası", "Kalkan kırıldığında ekstra vuruş yapar", 56, 10, 5, 10),
            CombatArchetype("pulse_smg", "Nabız Tarayıcı SMG", "Çoklu seri atışla kombo sayacını hızlandırır", 39, 4, 16, 12),
            CombatArchetype("solar_glaive", "Güneş Glaive Palası", "Dönen bıçakla hem saldırı hem savunma sağlar", 46, 11, 10, 12),
            CombatArchetype("void_blade", "Hiçlik Kılıcı", "Verilen hasarın bir kısmını cana dönüştürür", 52, 6, 11, 15),
            CombatArchetype("cryo_cannon", "Kriyo Dondurucu Top", "Hedefin saldırı gücünü düşürür", 49, 9, 6, 10),
            CombatArchetype("imperial_halberd", "İmparatorluk Tebeşiri", "Dengeli yüksek hasar ve boss zırh kırıcı", 54, 12, 8, 13)
        ),
        CombatCategory.ARMOR to listOf(
            CombatArchetype("chestplate", "Ağır Göğüs Zırhı", "Doğrudan alınan fiziksel hasarı düşürür", 6, 48, 2, 2),
            CombatArchetype("aegis_shield", "Aegis Enerji Kalkanı", "Savaş başında ekstra koruma kalkanı üretir", 8, 54, 4, 4),
            CombatArchetype("exo_suit", "Nano Exo-İskelet", "Hem zırh hem saldırı çevikliği sağlar", 16, 40, 12, 6),
            CombatArchetype("dragon_scale", "Ejder Pulu Zırh", "Element saldırılarına karşı yüksek direnç", 10, 52, 5, 5),
            CombatArchetype("stealth_cloak", "Hayalet Pelerin", "Kaçınma ve savuşturma başarısını artırır", 12, 34, 16, 10),
            CombatArchetype("titan_helm", "Komuta Miğferi", "Başlangıç enerjisini ve odaklanmayı yükseltir", 9, 44, 6, 8),
            CombatArchetype("barrier_belt", "Plazma Bariyer Kemeri", "Her tur başında kalkan yeniler", 5, 49, 7, 4),
            CombatArchetype("sentinel_plate", "Nöbetçi Kalın Plaka", "Boss ağır darbelerini yumuşatır", 7, 58, 1, 3),
            CombatArchetype("cyber_greaves", "Siber Çizme Zırhı", "Hızlı hareket ve kontra hızı kazandırır", 11, 36, 18, 7),
            CombatArchetype("paladin_mantle", "Şövalye Omuzluğu", "Her savuşturmada can yenilemesi verir", 10, 46, 6, 5),
            CombatArchetype("reactive_vest", "Reaktif Patlayıcı Yelek", "Darbe alınca saldırgana karşı hasar yansıtır", 18, 42, 6, 6),
            CombatArchetype("cryo_aegis", "Buzul Kristal Zırhı", "Saldıran düşmanı dondurup yavaşlatır", 9, 50, 4, 5),
            CombatArchetype("void_shroud", "Karanlık Örtü", "Kritik darbelere karşı koruma kalkanı açar", 14, 43, 11, 9),
            CombatArchetype("mech_gauntlets", "Güç Eldivenleri", "Yakın dövüş ve savuşturma etkisini artırır", 20, 38, 8, 9),
            CombatArchetype("imperial_regalia", "İmparatorluk Kraliyet Zırhı", "Tam set dengeli elit koruma ve prestij", 15, 56, 9, 7)
        ),
        CombatCategory.VEHICLE to listOf(
            CombatArchetype("titan_mech", "Titan Savaş Mechi", "Çift füze podu ile yıkıcı mekanik darbe", 74, 44, 8, 10),
            CombatArchetype("plasma_tank", "Plazma Ağır Tankı", "Ana namludan zırh delici plazma mermisi", 82, 56, 3, 9),
            CombatArchetype("strike_jet", "Süpersonik Savaş Jeti", "Havadan süpersonik bombardıman dalışı", 78, 28, 22, 16),
            CombatArchetype("corvette_ship", "Korvet Savaş Gemisi", "Deniz ve kıyı destekli ağır topçu salvosu", 72, 48, 10, 11),
            CombatArchetype("gunship_heli", "Taarruz Helikopteri", "Çoklu roket barajı ve yüksek manevra", 68, 34, 18, 14),
            CombatArchetype("cyber_tank_bike", "Zırhlı Savaş Motoru", "Hızlı çarpma ve lazer tarama saldırısı", 56, 26, 26, 18),
            CombatArchetype("orbital_cruiser", "Yörünge Uzay Kruvazörü", "Yörüngeden odaklanmış iyon ışını indirir", 90, 42, 14, 15),
            CombatArchetype("siege_walker", "Kuşatma Yürüyen Kalesi", "Yüksek kalkan koruması ve ağır top ateşi", 70, 60, 4, 8),
            CombatArchetype("stealth_bomber", "Hayalet Bombardıman Uçağı", "Görünmez yaklaşma ile garantili ağır hasar", 84, 30, 17, 19),
            CombatArchetype("amphibious_apc", "Amfibi Zırhlı Taşıyıcı", "Kalkan dolduran taktik araç desteği", 58, 52, 12, 9),
            CombatArchetype("rail_artillery", "Mobil Raylı Topçu", "Uzak mesafeden boss kalkanını tekte kırar", 88, 32, 6, 13),
            CombatArchetype("dreadnought", "Dreadnought Zırhlısı", "Denizlerin ve uzayın en ağır ateş gücü", 86, 58, 5, 11),
            CombatArchetype("interceptor_ufo", "Galaktik Avcı Diski", "Kuantum ışınıyla tüm mekanikleri tetikler", 80, 38, 24, 17),
            CombatArchetype("hover_destroyer", "Hovercraft Muhrip", "Dalgaların üstünden plazma torpidosu atar", 71, 40, 16, 12),
            CombatArchetype("leviathan_mech", "Leviathan İmparator Mechi", "Adrenalinle birleşen süper çekirdek lazeri", 94, 54, 12, 16)
        ),
        CombatCategory.MECHANIC to listOf(
            CombatArchetype("blade_dance", "Kılıç Dansı Kombosu", "Ardışık saldırılarda her vuruş %12 daha sert vurur", 32, 8, 15, 16),
            CombatArchetype("perfect_parry", "Kusursuz Savuşturma Stili", "Savuşturma sonrası karşı darbe %220 hasar vurur", 24, 28, 10, 12),
            CombatArchetype("aerial_combo", "Hava Çarpışması Tekniği", "Rakibi havaya kaldırıp 3'lü kombo indirir", 36, 6, 18, 15),
            CombatArchetype("shadow_dash", "Gölge Sıyrılma Adımı", "Stamina maliyetini düşürür ve kaçınma sağlar", 26, 16, 24, 18),
            CombatArchetype("blood_ritual", "Vampirik Darbe Sanatı", "Her kritik vuruşta maksimum canın %6'sını yeniler", 30, 14, 12, 14),
            CombatArchetype("meteor_slam", "Meteor İniş Tekniği", "Ağır vuruşlara alan sarsıntısı ekler", 42, 12, 6, 11),
            CombatArchetype("chain_tempest", "Şimşek Zincir Akışı", "Kombo 3+ iken ekstra element kıvılcımı saçar", 34, 10, 16, 15),
            CombatArchetype("shield_breaker", "Kalkan Kıran Duruş", "Düşman kalkanlarına 2 kat hasar uygular", 38, 14, 9, 12),
            CombatArchetype("adrenaline_surge", "Adrenalin Taşkını", "Ulti barını %45 daha hızlı doldurur", 29, 12, 14, 16),
            CombatArchetype("tactical_counter", "Taktik Kontra Formu", "Savunma sırasında kalkan ve stamina yeniler", 22, 30, 11, 10),
            CombatArchetype("overdrive_stance", "Aşırı Yükleme Duruşu", "Can %50 altındayken saldırıyı %40 artırır", 44, 6, 13, 17),
            CombatArchetype("resonance_echo", "Yankı Rezonans Tekniği", "Saldırıların %25 şansla ikinci kez vurmasını sağlar", 33, 10, 15, 19),
            CombatArchetype("iron_fortress", "Demir Kale Duruşu", "Tüm savunma değerlerini ve direnci güçlendirir", 18, 38, 4, 8),
            CombatArchetype("orbital_lock", "Hedef Kilitleme Mekanizması", "Bir sonraki araç veya dron saldırısını güçlendirir", 35, 12, 14, 15),
            CombatArchetype("imperial_zen", "İmparatorluk Ustalık Akışı", "Tüm hamlelerin dengeli kombo ve kritik çarpanı", 40, 22, 16, 18)
        ),
        CombatCategory.DRONE to listOf(
            CombatArchetype("laser_turret", "Otomatik Lazer Tareti", "Her tur otomatik hedefli lazer ateşler", 34, 10, 8, 12),
            CombatArchetype("medic_drone", "Onarım & Şifa Dronu", "Her tur oyuncunun canını ve kalkanını onarır", 14, 34, 10, 6),
            CombatArchetype("missile_swarm", "Mikro Füze Sürüsü", "Çoklu mini roketlerle kalkanı aşındırır", 42, 8, 11, 13),
            CombatArchetype("shield_orb", "Koruma Küresi Dronu", "Sabit enerji bariyeri projekte eder", 16, 40, 8, 5),
            CombatArchetype("shock_coil", "Tesla Şok Bobini", "Yıldırım deşarjıyla rakibi sersemletir", 36, 14, 12, 14),
            CombatArchetype("phoenix_wing", "Anka Ateş Dronu", "Alev dalgası yayarak yanma hasarı verir", 40, 12, 14, 15),
            CombatArchetype("cryo_bot", "Buzul Soğutma Dronu", "Düşmanın vuruş hızını ve gücünü kırar", 28, 24, 10, 10),
            CombatArchetype("seeker_hawk", "Avcı Şahin Dronu", "Zayıf nokta tarayarak kritik şansı artırır", 32, 10, 18, 20),
            CombatArchetype("rail_pod", "Yörünge Ray Podu", "Yüksek delici tekli atış desteği sağlar", 46, 9, 9, 14),
            CombatArchetype("gravity_node", "Yerçekimi Çekirdek Tareti", "Hedefi yavaşlatıp kombo penceresini açar", 30, 22, 11, 11),
            CombatArchetype("nanite_cloud", "Nanit Tamir Bulutu", "Zırh ve silah verimliliğini sürekli tazeler", 22, 30, 13, 9),
            CombatArchetype("sonic_beacon", "Sonik Yankı Kulesi", "Düşmanın kalkan yenilemesini engeller", 35, 18, 12, 13),
            CombatArchetype("plasma_orbiter", "Plazma Uydu Dronu", "Sürekli dönen plazma halkaları ateşler", 39, 14, 15, 14),
            CombatArchetype("stealth_spotter", "Gizli Gözcü Dronu", "Savaş ganimet ve altın kazancını artırır", 27, 18, 19, 17),
            CombatArchetype("omega_sentinel", "Omega Muhafız Dronu", "Eş zamanlı lazer ateşi ve kalkan desteği", 44, 28, 14, 16)
        ),
        CombatCategory.MODULE to listOf(
            CombatArchetype("crit_chip", "Hassas Kritik Çipi", "Kritik vuruş ihtimalini ve çarpanını yükseltir", 26, 6, 12, 24),
            CombatArchetype("vital_elixir", "Canlılık İksiri Kapsülü", "Maksimum HP ve tur başı iyileşme ekler", 10, 32, 6, 5),
            CombatArchetype("overclock_core", "Overclock İşlemci Çekirdeği", "Tüm saldırı ve hız statlarını yukarı çeker", 34, 10, 18, 14),
            CombatArchetype("vampire_rune", "Kan Rünü Modülü", "Verilen hasardan can çalma oranı ekler", 28, 16, 10, 12),
            CombatArchetype("titan_core", "Titan Zırh Çekirdeği", "Toplam kalkan kapasitesini güçlendirir", 12, 38, 4, 6),
            CombatArchetype("chrono_coil", "Zaman Büküm Modülü", "Stamina yenilemesini her tur hızlandırır", 22, 14, 22, 15),
            CombatArchetype("element_prism", "Element Prizma Kristali", "Element reaksiyon bonusunu %30 artırır", 32, 14, 11, 16),
            CombatArchetype("bounty_scanner", "Ganimet & Altın Tarayıcı", "Savaş sonrası altın ve kristal ödülünü artırır", 20, 18, 14, 11),
            CombatArchetype("adrenaline_amp", "Adrenalin Güçlendirici", "Ulti şarjını ekstra hızlandırır", 27, 12, 16, 17),
            CombatArchetype("armor_piercer", "Tungsten Delici Çekirdek", "Boss zırhını daha hızlı eritir", 36, 8, 9, 14),
            CombatArchetype("guardian_sigil", "Muhafız Mührü", "Ölümcül darbede bir kez 1 HP ile ayakta tutar", 14, 34, 8, 8),
            CombatArchetype("berserk_serum", "Savaş Öfkesi Serumu", "Düşük HP'de büyük hasar artışı sağlar", 38, 6, 14, 16),
            CombatArchetype("mirror_matrix", "Yansıtma Matrisi", "Gelen hasarın bir kısmını geri yansıtır", 18, 30, 8, 10),
            CombatArchetype("cyber_optics", "Siber Hedefleme Merceği", "Iskalama şansını sıfırlar, kritik ekler", 29, 10, 15, 22),
            CombatArchetype("imperial_seal", "İmparatorluk Efsun Mührü", "Tüm ekipmanlara dengeli üstün bonus verir", 35, 26, 15, 18)
        )
    )

    // 24 distinct materials/grades
    private val materials: List<CombatMaterial> = listOf(
        CombatMaterial("steel", "Çelik", 1.00f, 180),
        CombatMaterial("carbon", "Karbon", 1.12f, 240),
        CombatMaterial("titanium", "Titanyum", 1.24f, 320),
        CombatMaterial("obsidian", "Obsidiyen", 1.36f, 410),
        CombatMaterial("mithril", "Mitril", 1.48f, 520),
        CombatMaterial("cobalt", "Kobalt", 1.60f, 640),
        CombatMaterial("crimson", "Yakut", 1.72f, 780),
        CombatMaterial("emerald", "Zümrüt", 1.84f, 920),
        CombatMaterial("sapphire", "Safir", 1.96f, 1080),
        CombatMaterial("tungsten", "Tungsten", 2.08f, 1260),
        CombatMaterial("nanotech", "Nanotek", 2.22f, 1460),
        CombatMaterial("cybernetic", "Sibernetik", 2.36f, 1680),
        CombatMaterial("dragonbone", "Ejder Kemiği", 2.50f, 1940),
        CombatMaterial("solarite", "Solarit", 2.66f, 2240),
        CombatMaterial("valkyrie", "Valkür", 2.82f, 2580),
        CombatMaterial("aether", "Eter", 2.98f, 2960),
        CombatMaterial("nebula", "Nebula", 3.16f, 3400),
        CombatMaterial("chrono", "Kronos", 3.35f, 3900),
        CombatMaterial("voidsteel", "Hiçlik Çeliği", 3.55f, 4480),
        CombatMaterial("starforge", "Yıldız Dövme", 3.76f, 5120),
        CombatMaterial("quantum", "Kuantum", 3.98f, 5880),
        CombatMaterial("hyperion", "Hiperyon", 4.22f, 6750),
        CombatMaterial("celestial", "Göksel", 4.48f, 7800),
        CombatMaterial("omega_24k", "24K Omega", 4.78f, 9200)
    )

    private val categories = CombatCategory.entries
    private val elements = CombatElement.entries
    private val ranks = CombatRank.entries

    const val ARCHETYPES_PER_CAT = 15
    const val MATERIALS_COUNT = 24
    const val ELEMENTS_COUNT = 10
    const val RANKS_COUNT = 5
    const val ITEMS_PER_CATEGORY = ARCHETYPES_PER_CAT * MATERIALS_COUNT * ELEMENTS_COUNT * RANKS_COUNT // 18,000
    const val TOTAL_COMBAT_ITEMS = 6 * ITEMS_PER_CATEGORY // 108,000

    fun totalEntries(): Int = TOTAL_COMBAT_ITEMS

    fun itemAt(globalIndex: Int): CombatItemDef {
        val safeIdx = ((globalIndex % TOTAL_COMBAT_ITEMS) + TOTAL_COMBAT_ITEMS) % TOTAL_COMBAT_ITEMS
        val catIdx = safeIdx / ITEMS_PER_CATEGORY
        var rem = safeIdx % ITEMS_PER_CATEGORY
        val perArch = MATERIALS_COUNT * ELEMENTS_COUNT * RANKS_COUNT
        val archIdx = rem / perArch
        rem %= perArch
        val perMat = ELEMENTS_COUNT * RANKS_COUNT
        val matIdx = rem / perMat
        rem %= perMat
        val elemIdx = rem / RANKS_COUNT
        val rankIdx = rem % RANKS_COUNT
        return buildItem(catIdx, archIdx, matIdx, elemIdx, rankIdx, safeIdx)
    }

    fun resolveById(id: String): CombatItemDef? {
        if (!id.startsWith("cbt_")) return null
        val parts = id.split("_")
        if (parts.size != 6) return null
        val catIdx = parts[1].toIntOrNull() ?: return null
        val archIdx = parts[2].toIntOrNull() ?: return null
        val matIdx = parts[3].toIntOrNull() ?: return null
        val elemIdx = parts[4].toIntOrNull() ?: return null
        val rankIdx = parts[5].toIntOrNull() ?: return null
        if (catIdx !in categories.indices ||
            archIdx !in 0 until ARCHETYPES_PER_CAT ||
            matIdx !in materials.indices ||
            elemIdx !in elements.indices ||
            rankIdx !in ranks.indices
        ) return null
        val globalIndex = (((catIdx * ARCHETYPES_PER_CAT + archIdx) * MATERIALS_COUNT + matIdx) * ELEMENTS_COUNT + elemIdx) * RANKS_COUNT + rankIdx
        return buildItem(catIdx, archIdx, matIdx, elemIdx, rankIdx, globalIndex)
    }

    private fun buildItem(
        catIdx: Int,
        archIdx: Int,
        matIdx: Int,
        elemIdx: Int,
        rankIdx: Int,
        globalIndex: Int
    ): CombatItemDef {
        val category = categories[catIdx]
        val arch = (archetypesByCategory[category] ?: error("Missing cat"))[archIdx]
        val mat = materials[matIdx]
        val elem = elements[elemIdx]
        val rank = ranks[rankIdx]

        val statScale = mat.statMul * rank.powerMul
        val attack = (arch.baseAttack * statScale).roundToInt().coerceAtLeast(4)
        val defense = (arch.baseDefense * statScale).roundToInt().coerceAtLeast(2)
        val speed = (arch.baseSpeedBonus * (0.85f + matIdx * 0.045f + rankIdx * 0.14f)).roundToInt().coerceAtLeast(1)
        val crit = (arch.baseCritPct + matIdx / 2 + rankIdx * 3).coerceIn(3, 68)
        val price = ((mat.priceBase + archIdx * 35) * rank.priceMul).roundToInt()
        val minLevel = (1 + (matIdx / 3) + rankIdx * 2).coerceIn(1, 20)
        val rankSuffix = if (rankIdx == 0) "" else " [${rank.title}]"

        return CombatItemDef(
            globalIndex = globalIndex,
            id = "cbt_${catIdx}_${archIdx}_${matIdx}_${elemIdx}_${rankIdx}",
            name = "${mat.prefix} ${elem.title} ${arch.name}$rankSuffix",
            category = category,
            element = elem,
            rank = rank,
            materialName = mat.prefix,
            archetypeName = arch.name,
            mechanicSummary = "${arch.mechanicDesc} • ${elem.effectLabel}",
            attackPower = attack,
            defensePower = defense,
            speedBonus = speed,
            critChancePct = crit,
            priceGold = price,
            minLevel = minLevel
        )
    }

    fun searchPaged(
        query: String = "",
        categoryFilter: CombatCategory? = null,
        elementFilter: CombatElement? = null,
        rankFilter: CombatRank? = null,
        page: Int = 0,
        pageSize: Int = 24
    ): CombatSearchPage {
        val q = query.trim().lowercase()
        val catIndices = if (categoryFilter != null) listOf(categoryFilter.ordinal) else categories.indices.toList()
        val elemIndices = if (elementFilter != null) listOf(elementFilter.ordinal) else elements.indices.toList()
        val rankIndices = if (rankFilter != null) listOf(rankFilter.ordinal) else ranks.indices.toList()

        val safePageSize = pageSize.coerceIn(6, 60)
        val safePage = page.coerceAtLeast(0)

        // Fast zero-allocation dimensional path when no free-text query is provided
        if (q.isEmpty()) {
            val totalCount = catIndices.size * ARCHETYPES_PER_CAT * materials.size * elemIndices.size * rankIndices.size
            val totalPages = ((totalCount + safePageSize - 1) / safePageSize).coerceAtLeast(1)
            val clampedPage = safePage.coerceAtMost(totalPages - 1)
            val startOffset = clampedPage * safePageSize
            val endOffset = (startOffset + safePageSize).coerceAtMost(totalCount)
            val eLen = elemIndices.size
            val rLen = rankIndices.size
            val mLen = materials.size
            val result = ArrayList<CombatItemDef>(endOffset - startOffset)
            for (cursor in startOffset until endOffset) {
                var t = cursor
                val rPos = t % rLen; t /= rLen
                val ePos = t % eLen; t /= eLen
                val mIdx = t % mLen; t /= mLen
                val aIdx = t % ARCHETYPES_PER_CAT; t /= ARCHETYPES_PER_CAT
                val cIdx = catIndices[t]
                val elemIdx = elemIndices[ePos]
                val rankIdx = rankIndices[rPos]
                val gIdx = (((cIdx * ARCHETYPES_PER_CAT + aIdx) * MATERIALS_COUNT + mIdx) * ELEMENTS_COUNT + elemIdx) * RANKS_COUNT + rankIdx
                result.add(buildItem(cIdx, aIdx, mIdx, elemIdx, rankIdx, gIdx))
            }
            return CombatSearchPage(result, totalCount, clampedPage, totalPages)
        }

        // Pre-filter archetypes & materials matching parts of query to avoid scanning non-matching dimensions
        val matchingResults = ArrayList<CombatItemDef>(safePageSize * 4)
        var totalMatches = 0
        val startOffset = safePage * safePageSize
        val endOffset = startOffset + safePageSize
        val tokens = q.split(' ').filter { it.isNotBlank() }

        for (cIdx in catIndices) {
            val cat = categories[cIdx]
            val archs = archetypesByCategory[cat] ?: continue
            for (aIdx in archs.indices) {
                val arch = archs[aIdx]
                for (mIdx in materials.indices) {
                    val mat = materials[mIdx]
                    for (eIdx in elemIndices) {
                        val elem = elements[eIdx]
                        for (rIdx in rankIndices) {
                            val rank = ranks[rIdx]
                            val combinedLower = "${mat.prefix} ${elem.title} ${arch.name} ${rank.title} ${cat.title}".lowercase()
                            var ok = true
                            for (tk in tokens) {
                                if (!combinedLower.contains(tk)) {
                                    ok = false
                                    break
                                }
                            }
                            if (ok) {
                                if (totalMatches in startOffset until endOffset) {
                                    val gIdx = (((cIdx * ARCHETYPES_PER_CAT + aIdx) * MATERIALS_COUNT + mIdx) * ELEMENTS_COUNT + eIdx) * RANKS_COUNT + rIdx
                                    matchingResults.add(buildItem(cIdx, aIdx, mIdx, eIdx, rIdx, gIdx))
                                }
                                totalMatches++
                            }
                        }
                    }
                }
            }
        }
        val totalPages = ((totalMatches + safePageSize - 1) / safePageSize).coerceAtLeast(1)
        return CombatSearchPage(
            items = matchingResults,
            totalMatchingCount = totalMatches,
            page = safePage.coerceAtMost(totalPages - 1),
            totalPages = totalPages
        )
    }

    val elementalReactions: List<ElementalReactionDef> = listOf(
        ElementalReactionDef("thermal_blast", "Termal Patlama", CombatElement.FIRE, CombatElement.ICE, 1.65f, 0, "Ateş ve Buz çarpışıp zırhı parçalayan buhar patlaması yaratır.", Color(0xFFF97316)),
        ElementalReactionDef("overload", "Aşırı Yüklenme", CombatElement.FIRE, CombatElement.LIGHTNING, 1.72f, 0, "Alev ve Yıldırım birleşip boss kalkanını %50 ekstra eritir.", Color(0xFFFACC15)),
        ElementalReactionDef("superconduct", "Süper İletken Şok", CombatElement.ICE, CombatElement.LIGHTNING, 1.58f, 0, "Buzul iletkenliği düşmanın savunmasını kırar.", Color(0xFF38BDF8)),
        ElementalReactionDef("quantum_collapse", "Kuantum Çöküşü", CombatElement.PLASMA, CombatElement.VOID, 1.85f, 4, "Plazma ve Hiçlik birleşip yüksek saf hasar vurur.", Color(0xFFE040FB)),
        ElementalReactionDef("solar_flare_rx", "Güneş Fırtınası", CombatElement.SOLAR, CombatElement.FIRE, 1.75f, 0, "Güneş ışını alevleri kritik süpernovaya çevirir.", Color(0xFFFFD54F)),
        ElementalReactionDef("bio_eclipse", "Biyo-Tutulma", CombatElement.NATURE, CombatElement.VOID, 1.48f, 12, "Rakibin enerjisini emip oyuncuya yüksek şifa verir.", Color(0xFF22C55E)),
        ElementalReactionDef("sonic_shatter", "Sonik Kristal Kırılımı", CombatElement.SONIC, CombatElement.ICE, 1.68f, 0, "Ses dalgası buz kristallerini parçalayıp kritik patlatır.", Color(0xFF06B6D4)),
        ElementalReactionDef("photon_cascade", "Foton Şelalesi", CombatElement.SOLAR, CombatElement.QUANTUM, 1.88f, 6, "Kuantum yankılı çift güneş darbesi!", Color(0xFF2DD4BF)),
        ElementalReactionDef("kinetic_nova", "Kinetik Süper Darbe", CombatElement.PHYSICAL, CombatElement.PLASMA, 1.55f, 0, "Saf fiziksel gücü plazma kenarıyla keskinleştirir.", Color(0xFFCBD5E1)),
        ElementalReactionDef("storm_bloom", "Fırtına Filizi", CombatElement.NATURE, CombatElement.LIGHTNING, 1.52f, 8, "Doğal enerji şimşekle şarj olup can yeniler.", Color(0xFF4ADE80))
    )

    fun resolveElementalReaction(weaponElem: CombatElement, mechanicElem: CombatElement): ElementalReactionDef? {
        if (weaponElem == mechanicElem) {
            return ElementalReactionDef(
                id = "pure_${weaponElem.name.lowercase()}",
                title = "Saf ${weaponElem.title} Rezonansı",
                elemA = weaponElem,
                elemB = mechanicElem,
                bonusDamageMul = 1.42f,
                bonusHealPct = if (weaponElem == CombatElement.NATURE || weaponElem == CombatElement.VOID) 6 else 0,
                description = "Aynı elementte tam uyum yakalanır (+%42 element hasarı).",
                color = weaponElem.color
            )
        }
        return elementalReactions.firstOrNull {
            (it.elemA == weaponElem && it.elemB == mechanicElem) ||
                (it.elemB == weaponElem && it.elemA == mechanicElem)
        }
    }

    val bosses: List<CombatBossDef> = listOf(
        CombatBossDef("boss_1", "Korsan Kaptanı Barba", "Hazine İskelesi Haydutu", 1, CombatElement.PHYSICAL, 480, 26, 80, 350, 120, 1, 140, "Ağır kanca savurur; Savuşturma ile kolay durdurulur.", Color(0xFFEF4444)),
        CombatBossDef("boss_2", "Kızıl Alev Çetesi Şefi", "Sokak Kundakçısı", 2, CombatElement.FIRE, 760, 34, 140, 560, 180, 1, 220, "Ateş kokteyliyle yakar; Buz/Doğa silahları çok etkilidir.", Color(0xFFF97316)),
        CombatBossDef("boss_3", "Mekanik Golem MK-I", "Hurdalık Devi", 3, CombatElement.LIGHTNING, 1150, 44, 240, 820, 260, 2, 320, "Kalın zırhı Raylı Top ve Ağır Parçalayıcı ile kırılır.", Color(0xFFFACC15)),
        CombatBossDef("boss_4", "Buzul Baronu Frost", "Kuzey Liman Kaçakçısı", 4, CombatElement.ICE, 1620, 56, 320, 1150, 350, 2, 440, "Kalkanını her 3 turda tazeler; Ateş reaksiyonu kırar.", Color(0xFF38BDF8)),
        CombatBossDef("boss_5", "Siber Suikastçı Viper", "Neon Gölge Ajanı", 5, CombatElement.VOID, 2150, 68, 360, 1550, 460, 3, 580, "Yüksek kritik vurur; Zamanında Savuşturma şarttır.", Color(0xFF7C3AED)),
        CombatBossDef("boss_6", "Kraken Deniz Canavarı", "Açık Deniz Hakimi", 6, CombatElement.NATURE, 2850, 82, 480, 2100, 600, 4, 740, "Dokunaç salvosu atar; Savaş Gemisi/Dron çok etkilidir.", Color(0xFF14B8A6)),
        CombatBossDef("boss_7", "Plazma Generali Rex", "Çelik Lejyon Komutanı", 7, CombatElement.PLASMA, 3700, 96, 620, 2800, 780, 5, 940, "Ağır plazma kalkanı kurar; Element Reaksiyonu kullan.", Color(0xFFE040FB)),
        CombatBossDef("boss_8", "Sonik Valkür Athena", "Gökyüzü Korsanı", 8, CombatElement.SONIC, 4700, 112, 740, 3600, 980, 6, 1180, "Sersemletici şok dalgası yollar; Dron şifası hayat kurtarır.", Color(0xFF06B6D4)),
        CombatBossDef("boss_9", "Solar Feniks Ignis", "Güneş Tapınağı Muhafızı", 9, CombatElement.SOLAR, 5900, 130, 900, 4600, 1220, 8, 1450, "Güneş patlaması öncesi Savuşturma yaparak canını koru.", Color(0xFFFFD54F)),
        CombatBossDef("boss_10", "Demir Kraken Leviathan", "Derin Deniz Zırhlısı", 10, CombatElement.ICE, 7400, 150, 1150, 5800, 1520, 10, 1780, "Buzul zırhı taşır; Plazma/Ateş Araç Saldırısı önerilir.", Color(0xFF0284C7)),
        CombatBossDef("boss_11", "Karanlık Amiral Void", "Yıldız Filosu Hain Komutanı", 11, CombatElement.VOID, 9200, 175, 1400, 7400, 1900, 12, 2180, "Enerji emer; Adrenalin Ultisini kalkan kırılınca bas!", Color(0xFF6D28D9)),
        CombatBossDef("boss_12", "Kuantum Mecha Titan", "Ay Üssü Dev Muhafızı", 12, CombatElement.QUANTUM, 11400, 205, 1750, 9400, 2350, 15, 2650, "Çift vuruş yapar; Efsun/Modül + Kuantum uyumu şart.", Color(0xFF2DD4BF)),
        CombatBossDef("boss_13", "Kozmik Ejderha Bahamut", "Galaksi Ejder Lordu", 13, CombatElement.FIRE, 14200, 240, 2100, 12000, 2900, 18, 3200, "Ateş nefesi tüm kalkanı sınar; Zırhlı Pet desteği önerilir.", Color(0xFFEF4444)),
        CombatBossDef("boss_14", "Altın Titan Kronos", "Zaman Sarayı Efendisi", 14, CombatElement.SOLAR, 17600, 280, 2600, 15500, 3600, 22, 3850, "Zaman büküp hızlanır; Kombo ve Ulti döngüsü kur.", Color(0xFFF59E0B)),
        CombatBossDef("boss_15", "Hipernova Çekirdeği", "Yıldız Limanı Anomalisi", 15, CombatElement.PLASMA, 21800, 325, 3200, 20000, 4500, 28, 4600, "Sürekli enerji patlatır; İmparatorluk rank ekipman gerekir.", Color(0xFFC026D3)),
        CombatBossDef("boss_16", "İmparator Omega Prime", "Evrenin Son Meydan Okuması", 16, CombatElement.QUANTUM, 28000, 380, 4200, 28500, 6200, 35, 5600, "Tüm elementleri kullanır; 90.000+ cephaneliğin zirve testi!", Color(0xFFFFD54F))
    )

    val bountyContracts: List<BountyContractDef> = listOf(
        BountyContractDef("bnt_pier", "İskele Kaçakçısı", "Sahil İskelesi", 1, 1, 450, 1, 140, CombatElement.PHYSICAL),
        BountyContractDef("bnt_alley", "Gece Kuşu Hırsızı", "Ana Dükkan Çevresi", 2, 2, 850, 2, 260, CombatElement.FIRE),
        BountyContractDef("bnt_port", "Liman Gümrük Korsanı", "Dış Ticaret Limanı", 3, 3, 1450, 3, 420, CombatElement.LIGHTNING),
        BountyContractDef("bnt_vault", "Kasa Delici Baron", "Şehir Bankası Meydanı", 4, 4, 2300, 5, 650, CombatElement.ICE),
        BountyContractDef("bnt_desert", "Kızıl Kum Avcısı", "Doğu Gökdelen Plaza", 5, 6, 3600, 7, 960, CombatElement.VOID),
        BountyContractDef("bnt_moon", "Ay Krateri Haydutu", "Ay & Mars Biyo-Üssü", 6, 8, 5400, 10, 1400, CombatElement.PLASMA),
        BountyContractDef("bnt_galactic", "Galaktik Kaper Filosu", "Galaktik Yıldız Limanı", 7, 11, 8200, 15, 2100, CombatElement.SOLAR),
        BountyContractDef("bnt_omega", "Omega Konseyi Lideri", "Başkent Sarayı Arena", 8, 15, 13500, 25, 3400, CombatElement.QUANTUM)
    )

    val cyberPetArmors: List<CyberPetArmorDef> = listOf(
        CyberPetArmorDef("pet_scout", "Keşifçi Titanyum Kanat", 18, 14, 4, "Her tur +12 ekstra yoldaş saldırısı", 420, Color(0xFF38BDF8)),
        CyberPetArmorDef("pet_medic", "Nano-Şifa Tüylü Zırh", 12, 24, 3, "Pet saldırısında +18 Can yeniler", 680, Color(0xFF22C55E)),
        CyberPetArmorDef("pet_pyro", "Alev Ejderi Kuş Zırhı", 32, 16, 7, "Yanma bonusu ile +22 ateş hasarı", 1150, Color(0xFFF97316)),
        CyberPetArmorDef("pet_tesla", "Tesla Fırtına Kafesi", 28, 22, 9, "Kalkan eriten şimşek kıvılcımı", 1680, Color(0xFFFACC15)),
        CyberPetArmorDef("pet_aegis", "Aegis Altın Pet Kalkanı", 24, 38, 6, "Savaş başı +65 Ekstra Kalkan verir", 2400, Color(0xFF3B82F6)),
        CyberPetArmorDef("pet_void", "Hiçlik Gölge Zırhı", 46, 26, 12, "Pet vuruşunun %35'i oyuncuyu iyileştirir", 3400, Color(0xFF7C3AED)),
        CyberPetArmorDef("pet_solar", "Güneş İmparatoru Zırhı", 58, 36, 15, "Adrenalin dolumunu her tur +8 artırır", 4900, Color(0xFFFFD54F)),
        CyberPetArmorDef("pet_quantum", "Kuantum Anka Exo-Zırhı", 78, 48, 20, "Çifte vuruş & yüksek kritik yoldaş desteği", 7200, Color(0xFF2DD4BF))
    )

    val arenaRanks: List<ArenaRankTier> = listOf(
        ArenaRankTier(1, "Çaylak Dövüşçü", 0, 0, Color(0xFF94A3B8)),
        ArenaRankTier(2, "Sokak Muhafızı", 100, 5, Color(0xFF22C55E)),
        ArenaRankTier(3, "Arena Gladyatörü", 300, 12, Color(0xFF38BDF8)),
        ArenaRankTier(4, "Gümüş Şövalye", 650, 20, Color(0xFF60A5FA)),
        ArenaRankTier(5, "Altın Komutan", 1200, 30, Color(0xFFFACC15)),
        ArenaRankTier(6, "Savaş Mareşali", 2000, 42, Color(0xFFF97316)),
        ArenaRankTier(7, "Efsanevi Şampiyon", 3200, 58, Color(0xFFA855F7)),
        ArenaRankTier(8, "Kozmik Titan", 5000, 75, Color(0xFFE040FB)),
        ArenaRankTier(9, "Ölümsüz İmparator", 8000, 100, Color(0xFFFFD54F))
    )

    fun rankForPoints(points: Int): ArenaRankTier {
        var matched = arenaRanks[0]
        for (tier in arenaRanks) {
            if (points >= tier.minPoints) matched = tier
        }
        return matched
    }

    fun computeLoadoutPower(loadout: CombatLoadoutState): Int {
        val ids = listOf(
            loadout.equippedWeaponId,
            loadout.equippedArmorId,
            loadout.equippedVehicleId,
            loadout.equippedMechanicId,
            loadout.equippedDroneId,
            loadout.equippedModuleId
        )
        var power = 0
        for (id in ids) {
            val item = resolveById(id) ?: continue
            val forgeLvl = loadout.forgeLevels[id] ?: 0
            val forgeMul = 1f + forgeLvl * 0.14f
            power += (item.totalPower * forgeMul).roundToInt()
        }
        val petArmor = cyberPetArmors.firstOrNull { it.id == loadout.equippedPetArmorId }
        if (petArmor != null) {
            power += petArmor.bonusAttack + petArmor.bonusDefense + petArmor.bonusCritPct * 3
        }
        return power.coerceAtLeast(100)
    }

    fun bossById(id: String): CombatBossDef = bosses.firstOrNull { it.id == id } ?: bosses[0]
    fun petArmorById(id: String): CyberPetArmorDef? = cyberPetArmors.firstOrNull { it.id == id }
}

object CombatStateCodec {

    fun encode(state: CombatLoadoutState): String {
        val forgeStr = state.forgeLevels.entries.joinToString(",") { "${it.key}:${it.value}" }
        val ownedStr = state.ownedItemIds.take(120).joinToString(",")
        val bountyStr = state.bountiesClaimed.joinToString(",")
        val petArmorStr = state.ownedPetArmors.joinToString(",")
        return listOf(
            "w=${state.equippedWeaponId}",
            "a=${state.equippedArmorId}",
            "v=${state.equippedVehicleId}",
            "m=${state.equippedMechanicId}",
            "d=${state.equippedDroneId}",
            "u=${state.equippedModuleId}",
            "owned=$ownedStr",
            "forge=$forgeStr",
            "ap=${state.arenaPoints}",
            "bd=${state.bossesDefeated}",
            "bc=$bountyStr",
            "pa=$petArmorStr",
            "pe=${state.equippedPetArmorId}",
            "lc=${state.lootChestsPending}",
            "td=${state.totalDamageDealt}"
        ).joinToString(";")
    }

    fun decode(raw: String): CombatLoadoutState {
        if (raw.isBlank()) return CombatLoadoutState()
        val defaults = CombatLoadoutState()
        var weaponId = defaults.equippedWeaponId
        var armorId = defaults.equippedArmorId
        var vehicleId = defaults.equippedVehicleId
        var mechId = defaults.equippedMechanicId
        var droneId = defaults.equippedDroneId
        var modId = defaults.equippedModuleId
        var owned = defaults.ownedItemIds
        var forge = emptyMap<String, Int>()
        var arenaPoints = 0
        var bossesDefeated = 0
        var bounties = emptySet<String>()
        var petArmors = emptySet<String>()
        var equippedPetArmor = ""
        var lootChests = 1
        var totalDmg = 0L

        for (seg in raw.split(";")) {
            val eq = seg.indexOf('=')
            if (eq <= 0) continue
            val k = seg.substring(0, eq)
            val v = seg.substring(eq + 1)
            when (k) {
                "w" -> if (CombatArsenalCatalog.resolveById(v) != null) weaponId = v
                "a" -> if (CombatArsenalCatalog.resolveById(v) != null) armorId = v
                "v" -> if (CombatArsenalCatalog.resolveById(v) != null) vehicleId = v
                "m" -> if (CombatArsenalCatalog.resolveById(v) != null) mechId = v
                "d" -> if (CombatArsenalCatalog.resolveById(v) != null) droneId = v
                "u" -> if (CombatArsenalCatalog.resolveById(v) != null) modId = v
                "owned" -> {
                    val parsed = v.split(",").filter { it.isNotBlank() && CombatArsenalCatalog.resolveById(it) != null }.toSet()
                    if (parsed.isNotEmpty()) owned = parsed + setOf(weaponId, armorId, vehicleId, mechId, droneId, modId)
                }
                "forge" -> {
                    val map = LinkedHashMap<String, Int>()
                    for (pair in v.split(",")) {
                        val c = pair.indexOf(':')
                        if (c > 0) {
                            val id = pair.substring(0, c)
                            val lv = pair.substring(c + 1).toIntOrNull()?.coerceIn(0, 15) ?: 0
                            if (lv > 0 && CombatArsenalCatalog.resolveById(id) != null) map[id] = lv
                        }
                    }
                    forge = map
                }
                "ap" -> arenaPoints = v.toIntOrNull()?.coerceAtLeast(0) ?: 0
                "bd" -> bossesDefeated = v.toIntOrNull()?.coerceAtLeast(0) ?: 0
                "bc" -> bounties = v.split(",").filter { it.isNotBlank() }.toSet()
                "pa" -> petArmors = v.split(",").filter { it.isNotBlank() }.toSet()
                "pe" -> equippedPetArmor = v
                "lc" -> lootChests = v.toIntOrNull()?.coerceAtLeast(0) ?: 0
                "td" -> totalDmg = v.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
            }
        }
        return CombatLoadoutState(
            equippedWeaponId = weaponId,
            equippedArmorId = armorId,
            equippedVehicleId = vehicleId,
            equippedMechanicId = mechId,
            equippedDroneId = droneId,
            equippedModuleId = modId,
            ownedItemIds = owned + setOf(weaponId, armorId, vehicleId, mechId, droneId, modId),
            forgeLevels = forge,
            arenaPoints = arenaPoints,
            bossesDefeated = bossesDefeated,
            bountiesClaimed = bounties,
            ownedPetArmors = petArmors,
            equippedPetArmorId = equippedPetArmor,
            lootChestsPending = lootChests,
            totalDamageDealt = totalDmg
        )
    }
}
