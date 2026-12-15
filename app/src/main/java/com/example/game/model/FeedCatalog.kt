package com.example.game.model

import androidx.compose.ui.graphics.Color

enum class FeedCategory(
    val title: String,
    val shortLabel: String,
    val accentColor: Color
) {
    BIRD_SEED("Kuş Tohumları & Tahıllar", "Tohum (35)", Color(0xFFF59E0B)),
    BIRD_MILLET_FRUIT("Dal Darı, Meyve & Ödül Barı", "Meyve/Darı (35)", Color(0xFFFB7185)),
    BIRD_PELLET_PROTEIN("Kuş Peletleri, Mama & Protein", "Pelet/Mama (30)", Color(0xFF10B981)),
    FISH_FLAKE_PELLET("Balık Pul, Granül & Tablet", "Pul/Granül (35)", Color(0xFF0EA5E9)),
    FISH_LIVE_FROZEN("Canlı & Dondurulmuş Su Yemleri", "Canlı Yem (35)", Color(0xFF6366F1)),
    EXOTIC_COSMIC("Veteriner, İksir & Kozmik Yemler", "Kozmik/Özel (30)", Color(0xFFA855F7))
}

data class FeedDef(
    val id: String,
    val name: String,
    val category: FeedCategory,
    val targetKind: CreatureKind?, // null = both BIRD & FISH (universal)
    val priceGold: Int,
    val packSize: Int,
    val hungerGain: Float,
    val bondGain: Float,
    val healthGain: Float,
    val funGain: Float,
    val ammoniaDelta: Float,
    val rarityTier: Int, // 1=Standart, 2=Özel, 3=Usta, 4=Efsane/Kozmik
    val flavorNote: String,
    val isFreeBasic: Boolean = false
) {
    val badgeColor: Color get() = category.accentColor
}

/**
 * 200 Çeşit Kuş, Balık ve Kozmik/Özel Yem Kataloğu:
 * - 35 Kuş Tohumları & Tahıllar
 * - 35 Dal Darı, Meyve & Papağan Ödülleri
 * - 30 Kuş Peletleri, Mama & Protein
 * - 35 Balık Pul, Granül & Tablet
 * - 35 Canlı & Dondurulmuş Su Yemleri
 * - 30 Veteriner, İksir & Kozmik Yemler
 * Toplam = 200 benzersiz yem çeşidi.
 */
object FeedCatalog {

    private data class SeedSpec(
        val id: String,
        val name: String,
        val note: String,
        val tier: Int = 1,
        val hunger: Float = 36f,
        val bond: Float = 3f,
        val health: Float = 2f,
        val funScore: Float = 8f,
        val ammonia: Float = 0f,
        val price: Int = 28,
        val pack: Int = 8,
        val freeBasic: Boolean = false
    )

    private fun buildBirdSeeds(): List<FeedDef> = listOf(
        SeedSpec("bird_seed_classic", "Klasik Karışık Kuş Yemi", "Günlük dengeli ak darı, aspur ve yulaf karışımı.", 1, 35f, 2f, 1.5f, 8f, 0f, 0, 20, freeBasic = true),
        SeedSpec("bird_yellow_millet_loose", "Tane Sarı Darı", "Muhabbet ve ispinozlar için hafif, kolay sindirilen tohum.", 1, 34f, 3f, 2f, 7f, 0f, 18, 10),
        SeedSpec("bird_red_millet_loose", "Tane Kızıl Darı", "Enerjisi yüksek kırmızı kabuklu darı taneleri.", 1, 37f, 3.5f, 2.5f, 8f, 0f, 22, 10),
        SeedSpec("bird_black_millet", "Siyah Darı Tanesi", "Tüy parlaklığı destekleyen nadir koyu kabuklu darı.", 2, 38f, 4f, 3f, 9f, 0f, 28, 9),
        SeedSpec("bird_white_millet", "Saf Ak Darı", "Hassas mideli yavrular için tertemiz soyulmuş ak darı.", 1, 36f, 3.5f, 3.5f, 8f, 0f, 24, 10),
        SeedSpec("bird_canary_aspur", "Kraliyet Aspur (Kanarya Yemi)", "Kanarya ve saka ötüşünü berraklaştıran yüksek proteinli tohum.", 2, 40f, 4.5f, 3.5f, 11f, 0f, 32, 9),
        SeedSpec("bird_oat_groats", "Soyulmuş Yulaf İçi", "Kabuksuz yumuşak yulaf; yavru besleyen ebeveynlere ideal.", 1, 39f, 4f, 3f, 9f, 0f, 25, 10),
        SeedSpec("bird_niger_seed", "Nijer (Gine) Tohumu", "Kış aylarında ısı veren yağlı, siyah ince enerji tohumu.", 2, 42f, 4f, 4f, 10f, 0f, 34, 8),
        SeedSpec("bird_hemp_seed", "Kendir Tohumu", "Üreme kondisyonunu artıran doğal E vitaminli tohum.", 2, 43f, 5f, 4f, 12f, 0f, 38, 8),
        SeedSpec("bird_flax_seed", "Altın Keten Tohumu", "Omega-3 deposu; kanat tüylerine ipeksi parlaklık kazandırır.", 2, 38f, 4f, 5.5f, 9f, 0f, 35, 8),
        SeedSpec("bird_chia_seed", "Organik Çiya Tohumu", "Su tutucu lif ve kalsiyum zengini süper mikro tohum.", 2, 39f, 4.5f, 6f, 10f, 0f, 42, 8),
        SeedSpec("bird_sesame_seed", "Kavrulmamış Susam", "Kalsiyum ve B vitamini açısından zengin çıtır tanecikler.", 2, 37f, 5f, 4.5f, 10f, 0f, 30, 9),
        SeedSpec("bird_sunflower_white", "Çizgisiz Ak Çekirdek", "Büyük papağanların sevdiği yağ oranı dengeli iri çekirdek.", 2, 46f, 6f, 2.5f, 13f, 0f, 36, 8),
        SeedSpec("bird_sunflower_striped", "Alacalı Çekirdek İçi", "Çıtlatma oyunu da sunan enerjik siyah-beyaz çekirdek.", 1, 44f, 5.5f, 2f, 14f, 0f, 29, 9),
        SeedSpec("bird_pumpkin_seed", "Doğal Kabak Çekirdeği", "Çinko ve magnezyum deposu bağırsak dostu büyük tohum.", 2, 45f, 6f, 5f, 12f, 0f, 40, 8),
        SeedSpec("bird_cracked_corn", "İnce Mısır Kırığı", "Sultan ve cennet papağanları için altın sarısı tahıl kırığı.", 1, 38f, 3f, 2.5f, 9f, 0f, 20, 10),
        SeedSpec("bird_buckwheat", "Karabuğday (Greçka)", "Glütensiz, yüksek aminoasitli sağlıklı tahıl tanesi.", 2, 40f, 4f, 5f, 10f, 0f, 34, 9),
        SeedSpec("bird_quinoa_red", "Kırmızı & Beyaz Kinoa", "Tam protein profili sunan And Dağları süper tohumu.", 3, 44f, 5.5f, 6.5f, 11f, 0f, 48, 8),
        SeedSpec("bird_mung_sprout", "Maş Fasulyesi Filizi", "Canlı enzim ve taze C vitamini dolu çimlendirilmiş filiz.", 3, 45f, 6.5f, 7.5f, 13f, 0f, 52, 7),
        SeedSpec("bird_vetch_seed", "Anadolu Burçak Tanesi", "Güçlü gaga kasları için geleneksel tarla tohumu.", 1, 35f, 3.5f, 3f, 8f, 0f, 21, 10),
        SeedSpec("bird_radish_seed", "Bahçe Turp Tohumu", "Doğal antibakteriyel etkili keskin aromalı küçük tohum.", 2, 36f, 4f, 5.5f, 9f, 0f, 32, 8),
        SeedSpec("bird_poppy_blue", "Mavi Haşhaş Tohumu", "Minik ispinozların bayıldığı sakinleştirici çıtır tohum.", 2, 37f, 5f, 4.5f, 11f, 0f, 36, 8),
        SeedSpec("bird_rape_seed", "Şalgam & Kolza Tohumu", "Ötücü kuşların ses tellerini yumuşatan yağlı tohum.", 2, 38f, 4.5f, 4f, 10f, 0f, 29, 9),
        SeedSpec("bird_fig_seed", "Kuru İncir Çekirdeği", "Çıtır yapısıyla gaga temizleyen tatlımsı lifli çekirdek.", 2, 39f, 5.5f, 4f, 12f, 0f, 37, 8),
        SeedSpec("bird_milk_thistle", "Deve Dikeni Tohumu", "Karaciğer koruyucu silimarin içeren özel şifalı tohum.", 3, 41f, 5f, 9f, 10f, 0f, 56, 7),
        SeedSpec("bird_pine_nut", "Akdeniz Çam Fıstığı", "Ara ve Kakaduların bir numaralı gurme lezzet ödülü.", 3, 48f, 8.5f, 5f, 15f, 0f, 64, 6),
        SeedSpec("bird_cashew_crush", "Kavrulmamış Kaju Kırığı", "Büyük papağanlar için kremamsı enerjik kuruyemiş kırığı.", 3, 49f, 8f, 4.5f, 14f, 0f, 60, 6),
        SeedSpec("bird_almond_flake", "Tatlı Badem Yaprağı", "E vitamini ve doğal yağlarla tüy yapısını güçlendirir.", 2, 44f, 7f, 5f, 12f, 0f, 46, 7),
        SeedSpec("bird_hazelnut_crush", "Karadeniz Fındık Kırığı", "Taze kırılmış yerli fındık parçacıkları.", 2, 46f, 7.5f, 4.5f, 13f, 0f, 44, 7),
        SeedSpec("bird_walnut_core", "Kelebek Ceviz Özü", "Zeka ve konuşma öğrenimini destekleyen beyin dostu yem.", 3, 48f, 9f, 6f, 15f, 0f, 62, 6),
        SeedSpec("bird_mulberry_dry", "Beyaz Kuru Dut Tanesi", "Doğal şeker ve demir kaynağı çıtır Anadolu dutu.", 2, 41f, 6.5f, 4.5f, 13f, 0f, 38, 8),
        SeedSpec("bird_carob_crush", "Keçiboynuzu Kırığı", "Sindirim düzenleyici mineral zengini koyu kahve kırık.", 2, 40f, 5.5f, 6f, 11f, 0f, 39, 8),
        SeedSpec("bird_barley_sprout", "Taze Arpa Çimi Tanesi", "Klorofil ve gençlik enerjisi veren yeşilimsi tahıl.", 2, 39f, 5f, 6.5f, 11f, 0f, 36, 8),
        SeedSpec("bird_sorghum_red", "Kırmızı Sorgum Tanesi", "Afrika ve Avustralya kuşlarının doğal yaşam tahılı.", 2, 42f, 4.5f, 4f, 10f, 0f, 33, 9),
        SeedSpec("bird_tropic_grain_mix", "Tropik Orman 18 Tahıl", "18 farklı egzotik tohumun dengeli özel harmanı.", 3, 47f, 7f, 6f, 14f, 0f, 58, 7)
    ).map {
        FeedDef(
            id = it.id,
            name = it.name,
            category = FeedCategory.BIRD_SEED,
            targetKind = CreatureKind.BIRD,
            priceGold = it.price,
            packSize = it.pack,
            hungerGain = it.hunger,
            bondGain = it.bond,
            healthGain = it.health,
            funGain = it.funScore,
            ammoniaDelta = it.ammonia,
            rarityTier = it.tier,
            flavorNote = it.note,
            isFreeBasic = it.freeBasic
        )
    }

    private fun buildBirdMilletAndFruit(): List<FeedDef> = listOf(
        SeedSpec("bird_golden_millet", "Altın Dal Darı (Başak)", "Kuşların elden yemeye bayıldığı klasik bütün altın başak darı.", 2, 48f, 9f, 4f, 15f, 0f, 55, 6),
        SeedSpec("bird_red_spray_millet", "Kızıl Dal Darı Başağı", "Güneşte olgunlaşmış iri kızıl başak; yüksek bağ puanı verir.", 2, 50f, 10f, 4.5f, 16f, 0f, 64, 6),
        SeedSpec("bird_french_spray_millet", "Fransız Sarı Dal Darı", "Dolgun taneli gurme başak; eğitimi hızlandırır.", 3, 52f, 11.5f, 5f, 17f, 0f, 75, 6),
        SeedSpec("bird_honey_cracker", "Ballı & Susamlı Kraker", "Kafes teline asılan çift fırınlanmış enerji çubuğu.", 2, 46f, 7.5f, 3.5f, 16f, 0f, 48, 6),
        SeedSpec("bird_apple_cracker", "Elmalı & Tarçınlı Kraker", "Kıtır elma dilimli neşeli gaga oyuncağı kraker.", 2, 45f, 7f, 4f, 17f, 0f, 49, 6),
        SeedSpec("bird_banana_bar", "Muzlu Papağan Barı", "Potasyum zengini çıtır tropik muz barı.", 2, 47f, 8f, 4.5f, 15f, 0f, 52, 6),
        SeedSpec("bird_mango_cubes", "Kurutulmuş Mango Küpleri", "Beta-karoten deposu yumuşak tropik mango parçaları.", 3, 46f, 8.5f, 6f, 16f, 0f, 62, 6),
        SeedSpec("bird_papaya_strips", "Papaya Meyve Şeritleri", "Sindirim enzimleriyle dolu parlak turuncu meyve şeritleri.", 3, 45f, 8f, 6.5f, 15f, 0f, 60, 6),
        SeedSpec("bird_pineapple_bite", "Ananas Küpü Ödülü", "Tatlı-ekşi egzotik tropik atıştırmalık.", 2, 43f, 7.5f, 5f, 15f, 0f, 50, 6),
        SeedSpec("bird_coconut_flakes", "Doğal Hindistan Cevizi", "Sağlıklı MCT yağları sunan beyaz hindistan cevizi dilimi.", 2, 44f, 7f, 5f, 14f, 0f, 48, 7),
        SeedSpec("bird_raisin_gold", "Sarı İzmir Üzümü Mix", "Doğal enerji veren çekirdeksiz kuru üzüm harmanı.", 1, 41f, 6.5f, 4f, 13f, 0f, 34, 8),
        SeedSpec("bird_apricot_dice", "Malatya Kayısı Küpü", "Güneşte kurutulmuş demir ve lif kaynağı kayısı.", 2, 44f, 7f, 5.5f, 14f, 0f, 44, 7),
        SeedSpec("bird_strawberry_freeze", "Dondurularak Kurutulmuş Çilek", "Kıtır dokulu yoğun C vitamini ve antioksidan şöleni.", 3, 45f, 9f, 6.5f, 18f, 0f, 68, 6),
        SeedSpec("bird_blueberry_wild", "Yaban Mersini Kurusu", "Zihin açan ve göz sağlığını koruyan mor meyve.", 3, 44f, 8.5f, 7.5f, 16f, 0f, 66, 6),
        SeedSpec("bird_pomegranate_aril", "Nar Tanesi Kurusu", "Bağışıklık kalkanı kuran kırmızı ekşimsi tanecikler.", 3, 43f, 8f, 7.5f, 15f, 0f, 64, 6),
        SeedSpec("bird_date_paste", "Medine Hurması Ezmesi", "Doğal mineralli yoğun enerji lokması.", 2, 48f, 7.5f, 5f, 13f, 0f, 46, 7),
        SeedSpec("bird_kiwi_slice", "Kivi Kurusu Dilimi", "C vitamini bombası zümrüt yeşili meyve diski.", 2, 42f, 7f, 6f, 14f, 0f, 45, 7),
        SeedSpec("bird_rosehip_berry", "Yabani Kuşburnu Tanesi", "Doğal C vitamini ve soğuk algınlığı koruyucusu.", 2, 40f, 6f, 8f, 12f, 0f, 42, 8),
        SeedSpec("bird_fig_bar", "Ballı İncir Çubuğu", "Kalsiyum ve potasyum dolu yoğun lezzet çubuğu.", 2, 47f, 8f, 5f, 15f, 0f, 50, 6),
        SeedSpec("bird_chili_pepper_mix", "Acı Kırmızı Biberli Papağan Mix", "Kuşlar acı hissetmez! A vitamini zengini capsaicin şöleni.", 3, 49f, 9f, 7f, 18f, 0f, 70, 6),
        SeedSpec("bird_cinnamon_apple_stick", "Tarçınlı Elma Çubuğu", "Doğal antibakteriyel tarçın aromalı kemirme çubuğu.", 2, 43f, 7.5f, 5.5f, 16f, 0f, 48, 6),
        SeedSpec("bird_oat_berry_ball", "Yulaflı Çilek Topu", "Oyun oynarken yenilen eğlenceli yuvarlak ödül topu.", 2, 44f, 8f, 4.5f, 19f, 0f, 52, 6),
        SeedSpec("bird_nut_butter_bite", "Şekersiz Fıstık Ezmeli Lokma", "Büyük papağanları anında sevindiren enerji küpü.", 3, 52f, 10.5f, 4.5f, 17f, 0f, 74, 5),
        SeedSpec("bird_lorikeet_nectar", "Lorikal Çiçek Nektarı", "Lori ve nektar kuşları için tatlı çiçek özü tozu.", 3, 50f, 9.5f, 6.5f, 16f, 0f, 72, 6),
        SeedSpec("bird_bee_pollen", "Doğal Arı Poleni Granülü", "Süper vitamin ve aminoasit deposu altın polen.", 3, 46f, 9f, 9f, 15f, 0f, 78, 6),
        SeedSpec("bird_willow_bud", "Taze Söğüt Tomurcuğu", "Ağrı kesici salisin içeren doğal dal tomurcuğu.", 2, 38f, 6f, 7f, 13f, 0f, 40, 8),
        SeedSpec("bird_chamomile_petal", "Papatya Çiçeği Yaprağı", "Stresi azaltan ve gece uykusunu rahatlatan çiçek kurusu.", 2, 36f, 7f, 7.5f, 14f, 0f, 42, 8),
        SeedSpec("bird_dandelion_leaf", "Karahindiba Yaprağı Mix", "Doğal detoks ve K vitamini sunan kır otu.", 2, 39f, 6.5f, 7f, 13f, 0f, 38, 8),
        SeedSpec("bird_basil_mint", "Taze Fesleğen & Nane Kurusu", "Ferahlık veren aromatik yaprak harmanı.", 2, 37f, 7f, 6f, 15f, 0f, 39, 8),
        SeedSpec("bird_nettle_leaf", "Isırgan Otu Tohum & Yaprak", "Kırmızı kan hücresi ve tüy parlaklığı destekçisi.", 2, 40f, 6f, 8f, 12f, 0f, 44, 7),
        SeedSpec("bird_kelp_bird_strip", "İyotlu Yosun Kuş Şeridi", "Tiroid ve mineral dengesi sağlayan deniz yosunu şeridi.", 3, 41f, 6.5f, 8.5f, 13f, 0f, 58, 7),
        SeedSpec("bird_calcium_biscuit", "Kalsiyumlu Yumuşak Bisküvi", "Yumurta kabuğu oluşumunu koruyan vanilyalı bisküvi.", 2, 44f, 7f, 7f, 14f, 0f, 46, 7),
        SeedSpec("bird_egg_food_classic", "Ballı Yumurta Maması", "Üreme ve tüy değişiminde altın standart yumurta maması.", 2, 50f, 8f, 7f, 13f, 0f, 54, 7),
        SeedSpec("bird_chick_biscuit", "Yavru Gelişim Bisküvisi", "Genç kuşların kemik ve kanat kaslarını hızla güçlendirir.", 2, 48f, 8.5f, 7.5f, 14f, 0f, 52, 7),
        SeedSpec("bird_royal_parrot_feast", "Kraliyet Papağan Meyve Ziyafeti", "Mango, çam fıstığı, biber ve altın darı bir arada!", 4, 62f, 14f, 9f, 22f, 0f, 115, 5)
    ).map {
        FeedDef(
            id = it.id,
            name = it.name,
            category = FeedCategory.BIRD_MILLET_FRUIT,
            targetKind = CreatureKind.BIRD,
            priceGold = it.price,
            packSize = it.pack,
            hungerGain = it.hunger,
            bondGain = it.bond,
            healthGain = it.health,
            funGain = it.funScore,
            ammoniaDelta = it.ammonia,
            rarityTier = it.tier,
            flavorNote = it.note
        )
    }

    private fun buildBirdPelletAndProtein(): List<FeedDef> = listOf(
        SeedSpec("bird_pellet_natural", "Doğal Ekstrüde Kuş Peleti", "Seçici beslenmeyi önleyen her tanesi tam vitaminli pelet.", 2, 52f, 5f, 7f, 10f, 0f, 48, 8),
        SeedSpec("bird_pellet_tropic", "Tropik Meyve Aromalı Pelet", "Renkli, meyve kokulu dengeli günlük tam yem.", 2, 54f, 6.5f, 7f, 13f, 0f, 56, 8),
        SeedSpec("bird_pellet_green", "Organik Yeşil Sebze Peleti", "Brokoli, ıspanak ve spirulinalı detoks pelet.", 3, 53f, 6f, 8.5f, 11f, 0f, 62, 7),
        SeedSpec("bird_pellet_energy", "Yüksek Enerji Uçuş Peleti", "Serbest uçuş yapan aktif kuşlar için yüksek kalorili pelet.", 3, 60f, 6.5f, 7f, 15f, 0f, 66, 7),
        SeedSpec("bird_breeder_mash", "Üreme Kondisyon Maması", "Çiftleşme isteğini ve yumurta verimliliğini artırır.", 3, 55f, 8f, 8f, 13f, 0f, 72, 6),
        SeedSpec("bird_handfeed_formula", "Yavru Elle Besleme Maması", "Yavru ve zayıf düşen kuşları mucizevi şekilde toparlar.", 3, 65f, 12f, 10f, 14f, 0f, 78, 6),
        SeedSpec("bird_molt_support", "Tüy Döküm Destek Maması", "Biyotin ve metiyonin ile yeni tüyleri acısız çıkartır.", 3, 50f, 7f, 9.5f, 12f, 0f, 68, 7),
        SeedSpec("bird_song_booster", "Ötüş & Ses Açıcı Mama", "Bülbül, kanarya ve sakaların melodik ötüşünü parlatır.", 3, 48f, 8.5f, 7f, 18f, 0f, 70, 6),
        SeedSpec("bird_talk_brain_pellet", "Konuşma Odaklı Ceviz Peleti", "Papağanların kelime ezberini hızlandıran özel formül.", 3, 54f, 11f, 7.5f, 18f, 0f, 82, 6),
        SeedSpec("bird_probiotic_pellet", "Zengin Probiyotik Pelet", "Sindirim florasını koruyup hastalık riskini düşürür.", 3, 50f, 6f, 11f, 11f, 0f, 74, 7),
        SeedSpec("bird_spirulina_mash", "Spirulina Kuş Maması", "Doğal mavi-yeşil alg proteiniyle bağışıklık zirvesi.", 3, 51f, 6.5f, 10f, 12f, 0f, 76, 6),
        SeedSpec("bird_calcium_d3", "Kalsiyum & D3 Takviye Yemi", "Güneşsiz iç mekan kafesleri için kemik güçlendirici yem.", 2, 46f, 5.5f, 9f, 10f, 0f, 54, 7),
        SeedSpec("bird_insect_softbill", "Böcekçil Yumuşak Kuş Yemi", "Tukan, bülbül ve egzotik böcekçil türler için ideal.", 2, 52f, 6.5f, 7f, 13f, 0f, 58, 7),
        SeedSpec("bird_mealworm_dry", "Kurutulmuş Un Kurdu", "Saf yüksek proteinli çıtır larva; bülbüller bayılır.", 2, 54f, 8f, 7f, 15f, 0f, 52, 7),
        SeedSpec("bird_dubia_powder", "Dubia Protein Tozu Maması", "Ağır tüy döneminde kas kütlesini hızla destekler.", 3, 56f, 7f, 8.5f, 12f, 0f, 68, 6),
        SeedSpec("bird_ant_egg_dry", "Karınca Yumurtası Kurusu", "Ötücü kuş yarışmacılarının gizli geleneksel sırrı.", 4, 52f, 9.5f, 9.5f, 17f, 0f, 92, 5),
        SeedSpec("bird_gammarus_bird", "Tatlı Su Karidesli Kuş Yemi", "Doğal kitin ve mineral zengini çıtır protein katkısı.", 2, 48f, 6.5f, 7f, 13f, 0f, 48, 7),
        SeedSpec("bird_bsf_larva", "Siyah Asker Sineği Larvası", "Doğal kalsiyum/fosfor dengeli modern süper larva.", 3, 55f, 7.5f, 9f, 14f, 0f, 66, 6),
        SeedSpec("bird_salmon_oil_mash", "Somon Yağlı Tüy Maması", "Parlak gökkuşağı yansımalı kanatlar için omega takviyesi.", 3, 52f, 7.5f, 8.5f, 13f, 0f, 72, 6),
        SeedSpec("bird_omega_flax_pellet", "Omega-3 Keten Peleti", "Kalp ve damar sağlığına dost bitkisel yağlı pelet.", 2, 49f, 6f, 8f, 11f, 0f, 56, 7),
        SeedSpec("bird_toucan_low_iron", "Tukan Düşük Demirli Meyve Peleti", "Tukan ve mynah türleri için özel düşük demirli formül.", 4, 58f, 9f, 11f, 16f, 0f, 98, 5),
        SeedSpec("bird_finch_micro_pellet", "İspinoz Mikro Tohum Peleti", "Zebra, gouldian ve kanaryalar için susam boyunda pelet.", 2, 47f, 6f, 7.5f, 12f, 0f, 49, 8),
        SeedSpec("bird_canary_red_factor", "Kırmızı Faktör Renk Maması", "Kızıl kanarya ve kardinal kuşlarının rengini ateşler.", 3, 50f, 7.5f, 7f, 15f, 0f, 78, 6),
        SeedSpec("bird_canary_yellow_factor", "Sarı Lutein Renk Maması", "Altın sarısı tüyleri yarışma seviyesinde parlatır.", 3, 50f, 7.5f, 7f, 15f, 0f, 76, 6),
        SeedSpec("bird_siskin_forest_mash", "Orman İskete Özel Karışımı", "Kozalak ve huş tohumlu doğal dağ kuşu maması.", 3, 51f, 7.5f, 8f, 14f, 0f, 68, 6),
        SeedSpec("bird_goldfinch_thistle", "Saka Deve Dikeni Maması", "Saka kuşlarının en sevdiği yüksek yağlı şifa maması.", 3, 53f, 8.5f, 8.5f, 15f, 0f, 74, 6),
        SeedSpec("bird_cockatoo_nut_pellet", "Kakadu Fıstıklı Çubuk Pelet", "İri gagalı kakadular için kırıp oynayacağı dev pelet.", 3, 58f, 9.5f, 7f, 18f, 0f, 80, 6),
        SeedSpec("bird_macaw_giant_pellet", "Ara Papağan Dev Tropik Pelet", "Sümbül ve Scarlet Ara'ların dev iştahına özel büyük taneli.", 4, 66f, 11f, 8.5f, 18f, 0f, 105, 5),
        SeedSpec("bird_recovery_care", "Veteriner Hasta Bakım Maması", "Hastalıktan çıkan kuşlara acil güç ve şifa verir.", 4, 60f, 10f, 16f, 12f, 0f, 110, 5),
        SeedSpec("bird_champion_show_pellet", "Şampiyon Gösteri Kuş Maması", "Yarışmalarda tüy, ötüş ve canlılık puanını uçurur!", 4, 64f, 13f, 12f, 22f, 0f, 125, 5)
    ).map {
        FeedDef(
            id = it.id,
            name = it.name,
            category = FeedCategory.BIRD_PELLET_PROTEIN,
            targetKind = CreatureKind.BIRD,
            priceGold = it.price,
            packSize = it.pack,
            hungerGain = it.hunger,
            bondGain = it.bond,
            healthGain = it.health,
            funGain = it.funScore,
            ammoniaDelta = it.ammonia,
            rarityTier = it.tier,
            flavorNote = it.note
        )
    }

    private fun buildFishFlakeAndPellet(): List<FeedDef> = listOf(
        SeedSpec("fish_flake_classic", "Klasik Tropikal Pul Yem", "Tüm tatlı su balıkları için suyu bulandırmayan temel pul yem.", 1, 42f, 2f, 2f, 6f, 0f, 0, 20, freeBasic = true),
        SeedSpec("fish_spirulina_flake", "Spirulina %40 Yeşil Pul Yem", "Otçul ve hepçil balıkların sindirimini ve rengini güçlendirir.", 2, 46f, 3.5f, 5.5f, 8f, -0.02f, 34, 9),
        SeedSpec("fish_astaxanthin_flake", "Astaksantin Kırmızı Renk Pul", "Neon, discus ve kırmızı balıkların rengini neonlaştırır.", 3, 48f, 4.5f, 6f, 10f, 0f, 54, 7),
        SeedSpec("fish_goldfish_granule", "Japon Balığı Batan Granül", "Hava kesesi sorununu önleyen özel batan altın granül.", 1, 45f, 3f, 4.5f, 7f, 0f, 26, 10),
        SeedSpec("fish_goldfish_floating", "Japon Yüzey Peleti", "Yüzeyden keyifle toplanan hafif buğday özlü pelet.", 1, 44f, 3f, 3.5f, 8f, 0f, 24, 10),
        SeedSpec("fish_fry_micro_dust", "Yavru Balık Mikro Toz Yem", "Yeni doğan balık yavruları için 50 mikron süper toz.", 2, 52f, 4f, 7.5f, 8f, 0f, 38, 9),
        SeedSpec("fish_nano_tetra_granule", "Nano Tetra Mikro Granül", "Neon, kardinal ve rasboraların ağız yapısına uygun minik taneler.", 2, 47f, 4f, 5f, 9f, 0f, 36, 9),
        SeedSpec("fish_betta_bio_pellet", "Beta Balığı Özel Biyo-Pelet", "Yüzeyde kalan, beta yüzgeçlerini uzatan yüksek proteinli pelet.", 2, 50f, 6.5f, 6.5f, 12f, 0f, 44, 8),
        SeedSpec("fish_discus_soft_granule", "Diskus Yumuşak Kalp Granülü", "Hassas diskuslar için suda yumuşayan kraliyet granülü.", 3, 54f, 6f, 8f, 11f, -0.01f, 68, 7),
        SeedSpec("fish_cichlid_protein", "Cichlid Protein Peleti", "Malawi ve Güney Amerika cikletleri için güçlü kas yemi.", 2, 52f, 4.5f, 5f, 10f, 0.02f, 46, 8),
        SeedSpec("fish_cichlid_veggie", "Otçul Cichlid Alg Peleti", "Tropheus ve otçul cikletleri şişkinlikten koruyan yeşil pelet.", 2, 49f, 4f, 6.5f, 9f, -0.02f, 45, 8),
        SeedSpec("fish_pleco_algae_wafer", "Vatoz & Otçul Dip Alg Tableti", "Cama ve köklere yapışıp yavaş çözünen alg diski.", 2, 50f, 4.5f, 6f, 10f, -0.01f, 38, 9),
        SeedSpec("fish_cory_sinking_tab", "Çöpçü & Dip Balığı Tableti", "Kum dibine hızla inen karides ve yosun karışımlı tablet.", 2, 48f, 4f, 5.5f, 9f, 0f, 36, 9),
        SeedSpec("fish_shrimp_mineral_stick", "Karides Mineral & Kalsiyum Çubuğu", "Kristal ve kiraz karideslerin kabuk değişimini kusursuz yapar.", 2, 49f, 5f, 8f, 10f, -0.02f, 44, 8),
        SeedSpec("fish_shrimp_leaf_bite", "Karides Dut & Ispanak Yemi", "Doğal bitkisel lifle karides kolonilerini hızla çoğaltır.", 2, 47f, 4.5f, 7.5f, 10f, -0.02f, 42, 8),
        SeedSpec("fish_snail_calcium_disc", "Salyangoz Kabuk Güçlendirici Disk", "Elma ve nerite salyangozlarının kabuklarını sertleştirir.", 2, 45f, 3.5f, 8.5f, 8f, 0f, 34, 9),
        SeedSpec("fish_marine_omni_flake", "Tuzlu Su Marine Pul Yem", "Deniz akvaryumu türleri için okyanus yosunlu ve karidesli pul.", 3, 50f, 5f, 6.5f, 11f, 0f, 62, 7),
        SeedSpec("fish_clown_reef_granule", "Palyaço Balığı Resif Granülü", "Anemon balıkları için sarımsaklı doğal bağışıklık granülü.", 3, 52f, 6f, 7.5f, 12f, 0f, 64, 7),
        SeedSpec("fish_mandarin_copepod_pellet", "Mandarin Egzotik Mikropelet", "Zor beslenen mandarin balıklarının bile iştahla yediği formül.", 4, 58f, 7.5f, 9f, 14f, 0f, 96, 5),
        SeedSpec("fish_tang_nori_strip", "Cerrah Balığı Deniz Yosunu Şeridi", "Mandallı klipse takılan taze okyanus yosunu şeridi.", 3, 51f, 5.5f, 8f, 12f, -0.02f, 58, 7),
        SeedSpec("fish_koi_spring_wheat", "Koi Buğday Özlü Bahar Yemi", "Serin suda kolay sindirilen Japon bahçe havuzu yemi.", 2, 52f, 5f, 6.5f, 11f, -0.01f, 48, 8),
        SeedSpec("fish_koi_summer_growth", "Koi Yaz Büyüme Peleti", "Sıcak aylarda Koi balıklarını devasa boya ulaştıran pelet.", 3, 60f, 6f, 6.5f, 13f, 0.02f, 66, 7),
        SeedSpec("fish_koi_autumn_silkworm", "Koi İpek Böcekli Sonbahar Yemi", "Kış öncesi yağ ve canlı renk depolayan geleneksel Japon yemi.", 3, 58f, 6.5f, 8f, 13f, 0f, 72, 6),
        SeedSpec("fish_monster_stick", "Yüzer Büyük Balık Çubuğu", "Oscar ve büyük avcılar için yüksek enerjili yüzer çubuk.", 2, 56f, 4.5f, 5f, 12f, 0.02f, 52, 7),
        SeedSpec("fish_arowana_pro_stick", "Arowana Gümüş Ejder Çubuğu", "Üst düzey Arowanaların pul ışıltısını artıran uzun çubuk.", 4, 64f, 7.5f, 7.5f, 15f, 0f, 98, 5),
        SeedSpec("fish_carnivore_giant_tab", "Etçil Dev Dip Tableti", "Polypterus ve büyük dip balıkları için etli batan tablet.", 3, 58f, 4.5f, 6f, 11f, 0.03f, 62, 7),
        SeedSpec("fish_flowerhorn_kok_pellet", "Flowerhorn Kafa & İnci Peleti", "Çiçek boynuzların hörgücünü ve incilerini belirginleştirir.", 4, 60f, 7f, 7.5f, 14f, 0f, 94, 5),
        SeedSpec("fish_guppy_tail_granule", "Lepistes Kuyruk & Renk Granülü", "Guppy ve endlerların yelpaze kuyruklarını ipekleştirir.", 2, 48f, 5f, 6f, 11f, 0f, 38, 9),
        SeedSpec("fish_molly_platy_veggie", "Moli & Plati Bitkisel Pul", "Canlı doğuranların üreme sağlığını koruyan yeşil pul.", 2, 47f, 4.5f, 6f, 10f, -0.01f, 35, 9),
        SeedSpec("fish_angel_soft_pellet", "Melek Balığı İnce Peleti", "Yavaş batan orta su seviyesi aromatik melek balığı yemi.", 2, 50f, 5.5f, 6f, 11f, 0f, 42, 8),
        SeedSpec("fish_axolotl_worm_pellet", "Aksolotl Yumuşak Solucan Peleti", "Paludaryumdaki sevimli aksolotllar için koku yoğunluklu pelet.", 3, 56f, 7.5f, 7.5f, 14f, 0f, 68, 6),
        SeedSpec("fish_crayfish_bottom_bite", "Mavi Kerevit Dip Lokması", "Kerevit kıskaçlarının rahat yakaladığı sert mineral lokması.", 2, 52f, 5f, 7f, 12f, 0f, 48, 7),
        SeedSpec("fish_weekend_block", "3 Günlük Hafta Sonu Yem Bloğu", "Suyu bozmadan yavaşça salınım yapan pratik beyaz blok.", 2, 65f, 3f, 4f, 7f, -0.03f, 45, 5),
        SeedSpec("fish_holiday_14day_block", "14 Günlük Uzun Tatil Bloğu", "Kalsiyum ve mikro yem katmanlı profesyonel tatil bloğu.", 3, 75f, 3.5f, 5f, 8f, -0.04f, 84, 4),
        SeedSpec("fish_koi_champion_elixir", "Şampiyon Koi Büyüme İksir Yemi", "Yarışma havuzları için özel formüllü parlak inci peleti.", 4, 68f, 9f, 10f, 17f, -0.02f, 118, 5)
    ).map {
        FeedDef(
            id = it.id,
            name = it.name,
            category = FeedCategory.FISH_FLAKE_PELLET,
            targetKind = CreatureKind.FISH,
            priceGold = it.price,
            packSize = it.pack,
            hungerGain = it.hunger,
            bondGain = it.bond,
            healthGain = it.health,
            funGain = it.funScore,
            ammoniaDelta = it.ammonia,
            rarityTier = it.tier,
            flavorNote = it.note,
            isFreeBasic = it.freeBasic
        )
    }

    private fun buildFishLiveAndFrozen(): List<FeedDef> = listOf(
        SeedSpec("fish_live_artemia", "Canlı Artemia (Tuzlu Su Karidesi)", "Tüm balıkların delicesine kovaladığı canlı altın larvalar!", 3, 58f, 8f, 8.5f, 20f, 0f, 72, 6),
        SeedSpec("fish_frozen_bloodworm", "Dondurulmuş Kırmızı Kan Kurdu", "En seçici balıkları bile iştaha getiren protein ziyafeti.", 2, 56f, 6.5f, 6f, 16f, 0.03f, 48, 7),
        SeedSpec("fish_tubifex_cube", "Kurutulmuş Tubifex Küpü", "Cama yapıştırılabilen yüksek yağlı etçil kurt küpü.", 2, 54f, 6f, 5f, 15f, 0.04f, 44, 8),
        SeedSpec("fish_live_daphnia", "Canlı Su Piresi (Daphnia)", "Balık bağırsağını tertemiz yapan doğal lifli canlı yem.", 2, 50f, 6.5f, 9f, 17f, -0.02f, 48, 7),
        SeedSpec("fish_frozen_krill", "Dondurulmuş Kutup Krilli", "Büyük deniz ve tatlı su balıkları için dev astaksantin kaynağı.", 3, 58f, 6f, 7f, 15f, 0.02f, 68, 6),
        SeedSpec("fish_marine_plankton_mix", "Okyanus Plankton Karışımı", "Resif balıkları ve mercanlar için mikroskopik canlı şöleni.", 3, 54f, 6.5f, 8.5f, 14f, 0f, 70, 6),
        SeedSpec("fish_live_white_worm", "Canlı Beyaz Kurtçuk Kültürü", "Üretim tanklarını hızla yumurtaya hazırlayan canlı yem.", 3, 56f, 7f, 7.5f, 16f, 0.02f, 64, 6),
        SeedSpec("fish_micro_worm", "Yavru Mikro Kurt Kültürü", "Yavru betalar ve tetralar için hareketli mikro canlı yem.", 2, 52f, 6f, 8f, 15f, 0f, 42, 7),
        SeedSpec("fish_vinegar_eels", "Sirke Yılanbalığı Kültürü", "Suda saatlerce yüzerek yeni yavruları besleyen minik kültür.", 3, 50f, 5.5f, 8.5f, 14f, -0.01f, 58, 7),
        SeedSpec("fish_rotifer_colony", "Canlı Rotifer Kolonisi", "Deniz balığı yavrularının ilk gün hayatta kalma mucizesi.", 3, 52f, 6f, 9.5f, 14f, -0.01f, 68, 6),
        SeedSpec("fish_green_water_chlorella", "Canlı Yeşil Su (Chlorella)", "Yavru tanklarında suyu besin cennetine çeviren mikro alg.", 2, 46f, 4.5f, 9f, 11f, -0.05f, 40, 8),
        SeedSpec("fish_frozen_mysis", "Dondurulmuş Mysis Karidesi", "Denizatı ve mandarin balıklarının vazgeçilmez tatlı avı.", 3, 57f, 7.5f, 8f, 16f, 0.01f, 72, 6),
        SeedSpec("fish_black_mosquito_larva", "Siyah Sivrisinek Larvası", "Doğal yağmur suyu avı; üreme içgüdüsünü tetikler.", 2, 54f, 6.5f, 7f, 17f, 0.02f, 50, 7),
        SeedSpec("fish_glassworm_frozen", "Şeffaf Cam Kurdu (Glassworm)", "Suda asılı kalarak avcılık neşesi sunan temiz larva.", 3, 53f, 7f, 7.5f, 18f, 0f, 60, 7),
        SeedSpec("fish_squid_mince", "Kıyılmış Taze Kalamar Eti", "Resif avcıları ve balon balıkları için yüksek protein.", 3, 60f, 6f, 6.5f, 14f, 0.03f, 66, 6),
        SeedSpec("fish_mussel_puree", "Karadeniz Midye Özü Püresi", "Zor balıkların iştahını anında açan doğal deniz kokusu.", 3, 58f, 7f, 7f, 14f, 0.03f, 64, 6),
        SeedSpec("fish_lobster_eggs", "Kırmızı Istakoz Yumurtası", "Mercan ve küçük resif balıkları için ultra lüks havyar!", 4, 62f, 8.5f, 9.5f, 17f, 0f, 98, 5),
        SeedSpec("fish_copepod_frozen", "Dondurulmuş Kopepod Küpü", "Resif akvaryumunun doğal besin zincirini yeniden kurar.", 3, 54f, 7f, 8.5f, 15f, -0.01f, 70, 6),
        SeedSpec("fish_silkworm_pupa", "Kurutulmuş İpek Böceği Pupası", "Koi ve dev balıklar için geleneksel güç bombası.", 3, 62f, 6.5f, 7.5f, 13f, 0.02f, 68, 6),
        SeedSpec("fish_earthworm_chop", "Doğranmış Bahçe Solucanı", "Aksolotl, Oscar ve büyük yayın balıklarının favorisi.", 2, 58f, 6f, 7f, 15f, 0.02f, 44, 7),
        SeedSpec("fish_gammarus_dry", "Kurutulmuş Gammarus", "Çıtır kabuklu doğal tatlı su karidesi.", 1, 46f, 4.5f, 6f, 12f, 0f, 30, 9),
        SeedSpec("fish_spirulina_ice_cube", "Spirulina Buz Küpü Yemi", "Yavaş eriyen soğuk vitaminli alg küpü.", 2, 48f, 5f, 8.5f, 11f, -0.03f, 46, 7),
        SeedSpec("fish_garlic_spinach_gel", "Ispanaklı & Sarımsaklı Jel Yem", "İç parazit koruyucu doğal sarımsak destekli yeşil jel.", 3, 52f, 6f, 11.5f, 12f, -0.02f, 74, 6),
        SeedSpec("fish_paprika_color_gel", "Kırmızı Biberli Renk Jeli", "Suda dağılmayan doğal renk pigmentli jel yem.", 3, 52f, 6.5f, 8f, 14f, -0.01f, 72, 6),
        SeedSpec("fish_nori_roll", "Organik Nori Rulo Yaprağı", "Tang ve otçul sürülerin birlikte didiklediği yosun rulosu.", 2, 49f, 5.5f, 7.5f, 14f, -0.02f, 44, 8),
        SeedSpec("fish_mulberry_boil", "Haşlanmış Dut Yaprağı", "Karideslerin üzerine üşüştüğü doğal mineral yaprağı.", 2, 46f, 5f, 8f, 13f, -0.03f, 36, 8),
        SeedSpec("fish_catappa_extract", "Hint Badem (Catappa) Özü Yemi", "Suyu doğal amber rengine çevirip beta balıklarını rahatlatır.", 3, 47f, 7f, 11f, 13f, -0.05f, 64, 7),
        SeedSpec("fish_alder_cone_bite", "Kızılağaç Kozalak Özlü Yem", "Doğal tanenlerle mantar riskini sıfıra indirir.", 3, 46f, 6f, 10.5f, 12f, -0.04f, 60, 7),
        SeedSpec("fish_liquid_artemia", "Yavru Balık Likit Artemia", "Kabuksuz hazır sıvı artemia; sıfır atık, maksimum büyüme.", 3, 56f, 6.5f, 9f, 13f, -0.02f, 68, 6),
        SeedSpec("fish_seahorse_live_pod", "Deniz Atı Canlı Çiftlik Kopepodu", "Cüce denizatlarının avladığı canlı zıplayan kopepodlar.", 4, 62f, 9.5f, 10f, 19f, -0.01f, 105, 5),
        SeedSpec("fish_puffer_snail_pack", "Puffer Diş Törpüsü Salyangoz", "Balon balıklarının dişlerini törpülediği çıtır yem paketi.", 3, 56f, 8f, 9f, 20f, 0.01f, 74, 6),
        SeedSpec("fish_cuttlefish_chunk", "Taze Mürekkep Balığı Parçası", "Vatoz ve köpekbalığı türü büyük deniz canlıları için.", 3, 61f, 6.5f, 7.5f, 15f, 0.02f, 76, 6),
        SeedSpec("fish_clam_meat_fresh", "Tatlı Su Midyesi Kıyımı", "Doğal çinko ve protein zengini iştah açıcı.", 3, 57f, 6.5f, 7.5f, 14f, 0.02f, 65, 6),
        SeedSpec("fish_arowana_cricket", "Dev Arowana Çekirgesi", "Su yüzeyine zıplatma antrenmanı yaptıran çıtır çekirge!", 4, 64f, 9f, 8f, 22f, 0f, 102, 5),
        SeedSpec("fish_coral_snow_plankton", "Resif Mercan Sıvı Planktonu", "Mercan poliplerini ve filtre besleyicileri gece ışıldatır.", 4, 60f, 8f, 11f, 16f, -0.04f, 96, 5)
    ).map {
        FeedDef(
            id = it.id,
            name = it.name,
            category = FeedCategory.FISH_LIVE_FROZEN,
            targetKind = CreatureKind.FISH,
            priceGold = it.price,
            packSize = it.pack,
            hungerGain = it.hunger,
            bondGain = it.bond,
            healthGain = it.health,
            funGain = it.funScore,
            ammoniaDelta = it.ammonia,
            rarityTier = it.tier,
            flavorNote = it.note
        )
    }

    private fun buildExoticAndCosmic(): List<FeedDef> = listOf(
        SeedSpec("exotic_moon_millet", "Ay Kolonisi Yıldız Darısı", "Düşük yerçekiminde yetişen gümüş ışıltılı kozmik darı.", 4, 62f, 11f, 9f, 18f, -0.02f, 110, 6),
        SeedSpec("exotic_mars_mineral_seed", "Mars Kızıl Mineral Tohumu", "Demir ve magnezyum zengini kızıl gezegen hasadı.", 4, 60f, 10f, 10.5f, 17f, -0.02f, 115, 6),
        SeedSpec("exotic_atlantis_plankton", "Atlantis Derin Mercan Planktonu", "Batık şehrin biyolüminesan şifalı mikro planktonu.", 4, 64f, 10.5f, 11.5f, 19f, -0.06f, 125, 6),
        SeedSpec("exotic_dino_fern_extract", "Dino Vadisi Dev Eğrelti Özü", "Tarih öncesi saf botanik vitaminlerle dolu yeşil öz.", 4, 61f, 9.5f, 12f, 16f, -0.03f, 118, 6),
        SeedSpec("exotic_emerald_nectar", "Zümrüt Kristal Nektar", "Hem kuşlar hem balıklar için parıldayan şifa damlası.", 4, 65f, 12f, 13f, 20f, -0.04f, 135, 5),
        SeedSpec("exotic_cyber_data_pellet", "Siber Neon Veri Peleti", "Elektron ışıklı yüksek verimli sentetik besin küpü.", 4, 62f, 10f, 11f, 21f, -0.03f, 120, 6),
        SeedSpec("exotic_quantum_prism", "Kuantum Prizma Yemi", "Aynı anda 7 farklı vitamin spektrumu salan kristal yem.", 4, 68f, 12.5f, 13.5f, 22f, -0.05f, 145, 5),
        SeedSpec("exotic_solar_plasma_grain", "Güneş Plazma Enerji Tanesi", "Canlıların enerjisini ve ötüşünü güneş gibi parlatır.", 4, 66f, 11.5f, 12f, 21f, -0.02f, 138, 5),
        SeedSpec("exotic_palace_banquet", "Altın Saray Ziyafet Sepeti", "Başkent saraylarının resmi tören besleme sepeti.", 4, 70f, 13f, 11f, 22f, -0.02f, 150, 5),
        SeedSpec("exotic_presidential_mix", "Başkanlık Galası Özel Karışımı", "Beyaz Saray mutfağından sertifikalı gurme karışım.", 4, 68f, 13.5f, 12f, 20f, -0.02f, 148, 5),
        SeedSpec("exotic_iso_wedding_baklava", "İso Düğünü Antep Fıstıklı Darı", "Düğün baskını ganimetinden çıkan fıstıklı özel şölen yemi!", 4, 72f, 15f, 10f, 25f, 0f, 155, 5),
        SeedSpec("exotic_blackmarket_emerald", "Karaborsa Zümrüt Çekirdeği", "Gizli yıldız kasasından çıkan ultra nadir efsane çekirdek.", 4, 74f, 14f, 12.5f, 24f, -0.03f, 165, 5),
        SeedSpec("exotic_immortal_lotus", "Ölümsüzlük Lotus Özü", "Tüm hastalık belirtilerini durdurmaya yardım eden kutsal öz.", 4, 65f, 12f, 22f, 18f, -0.06f, 175, 4),
        SeedSpec("exotic_super_bond_heart", "Kalp Kurabiyeli Süper Bağ Yemi", "Tek öğünde evcil hayvanla dostluk bağını zirveye taşır.", 4, 60f, 20f, 10f, 24f, 0f, 140, 5),
        SeedSpec("exotic_growth_vitamin", "Doğal Hızlı Gelişim Vitamini", "Yavru kuş ve balıkların sağlıklı büyümesini destekler.", 3, 58f, 9f, 13f, 15f, -0.02f, 95, 6),
        SeedSpec("exotic_lavender_calm", "Stres Giderici Lavanta Özü", "Kavgacı ve korkmuş canlıları anında sakinleştirir.", 3, 52f, 11f, 12f, 18f, -0.03f, 88, 6),
        SeedSpec("exotic_ammonia_zero", "Amonyak Düşüren Biyo-Yem", "Yararlı bakteriyi besler, akvaryum zehirlerini hızla sıfırlar!", 4, 54f, 7f, 14f, 14f, -0.35f, 115, 6),
        SeedSpec("exotic_melody_freq_seed", "Şampiyon Ötüş Frekans Tanesi", "Yarışma öncesi ses rengini ve perde kontrolünü mükemmelleştirir.", 4, 58f, 12f, 11f, 24f, 0f, 128, 5),
        SeedSpec("exotic_genetic_spark", "Genetik Mutasyon Katalizörü", "Nadir renk morflarının yavrulara geçme şansını destekler.", 4, 62f, 12f, 14f, 19f, -0.02f, 160, 5),
        SeedSpec("exotic_rainbow_gloss", "Gökkuşağı Tüy & Pul Parlatıcı", "Hem tüylere hem pullara holografik parlaklık verir.", 4, 60f, 11.5f, 13f, 21f, -0.02f, 132, 5),
        SeedSpec("exotic_abyss_glow", "Derin Deniz Parlayan Işık Yemi", "Karanlıkta parlayan biyolüminesan su ve kafes lokması.", 3, 56f, 9.5f, 10f, 22f, -0.02f, 96, 6),
        SeedSpec("exotic_monsoon_rain", "Tropik Muson Yağmur Yemi", "Yağmur sonrası tazeliği getiren nem dengeli karışım.", 3, 55f, 9f, 11f, 17f, -0.03f, 90, 6),
        SeedSpec("exotic_arctic_coldwater", "Buzul Kutbu Soğuk Su Yemi", "Soğuk iklim dayanıklılığı kazandıran omega yoğun yem.", 3, 58f, 8.5f, 12f, 15f, -0.02f, 94, 6),
        SeedSpec("exotic_oasis_date", "Çöl Vahası Altın Hurma Özü", "Sıcak günlerde su kaybını önleyen elektrolitli tatlı öz.", 3, 57f, 9.5f, 11f, 16f, -0.01f, 92, 6),
        SeedSpec("exotic_bamboo_sprout", "Bambu Ormanı Genç Filiz Yemi", "Uzak Doğu tapınak bahçelerinden taze silika ve lif özü.", 3, 54f, 9f, 12f, 16f, -0.03f, 88, 6),
        SeedSpec("exotic_volcanic_mineral", "Volkanik Mineral Granülü", "72 farklı eser mineral içeren siyah lav kumu destekli yem.", 4, 58f, 9.5f, 15f, 15f, -0.05f, 122, 6),
        SeedSpec("exotic_royal_jelly", "Kraliyet Arı Sütü Formülü", "Yaşlı ve yorgun şampiyonlara gençlik dinçliği verir.", 4, 66f, 13f, 18f, 20f, -0.02f, 152, 5),
        SeedSpec("exotic_secret_island", "Gizli Ada Egzotik Meyvesi", "Sadece dünya haritası kaşiflerinin bildiği nadir ada meyvesi.", 4, 68f, 14f, 14f, 23f, -0.03f, 158, 5),
        SeedSpec("exotic_stardust_elixir", "Yıldız Tozu Şifa İksiri", "Kozmik ticaret gemilerinin getirdiği evrensel şifa tozu.", 4, 75f, 16f, 24f, 24f, -0.10f, 185, 4),
        SeedSpec("exotic_200_emperor", "200. Efsanevi İmparator Yemi", "200 çeşit yem koleksiyonunun taç mücevheri; kusursuz şölen!", 4, 95f, 22f, 25f, 30f, -0.15f, 240, 4)
    ).map {
        FeedDef(
            id = it.id,
            name = it.name,
            category = FeedCategory.EXOTIC_COSMIC,
            targetKind = null, // Universal: works for BOTH birds and fish!
            priceGold = it.price,
            packSize = it.pack,
            hungerGain = it.hunger,
            bondGain = it.bond,
            healthGain = it.health,
            funGain = it.funScore,
            ammoniaDelta = it.ammonia,
            rarityTier = it.tier,
            flavorNote = it.note
        )
    }

    val allFeeds: List<FeedDef> = (
        buildBirdSeeds() +
            buildBirdMilletAndFruit() +
            buildBirdPelletAndProtein() +
            buildFishFlakeAndPellet() +
            buildFishLiveAndFrozen() +
            buildExoticAndCosmic()
    )

    private val byIdMap: Map<String, FeedDef> = allFeeds.associateBy { it.id }

    const val DEFAULT_BIRD_FEED_ID = "bird_seed_classic"
    const val DEFAULT_FISH_FEED_ID = "fish_flake_classic"
    const val DEFAULT_STOCK_CSV = "bird_seed_classic:20,fish_flake_classic:20,bird_golden_millet:3"

    fun byId(id: String): FeedDef? = byIdMap[id]

    fun resolveForBird(id: String): FeedDef {
        val f = byIdMap[id]
        return if (f != null && (f.targetKind == null || f.targetKind == CreatureKind.BIRD)) f
        else byIdMap.getValue(DEFAULT_BIRD_FEED_ID)
    }

    fun resolveForFish(id: String): FeedDef {
        val f = byIdMap[id]
        return if (f != null && (f.targetKind == null || f.targetKind == CreatureKind.FISH)) f
        else byIdMap.getValue(DEFAULT_FISH_FEED_ID)
    }

    fun feedsFor(kind: CreatureKind?): List<FeedDef> = when (kind) {
        null -> allFeeds
        CreatureKind.BIRD -> allFeeds.filter { it.targetKind == null || it.targetKind == CreatureKind.BIRD }
        CreatureKind.FISH -> allFeeds.filter { it.targetKind == null || it.targetKind == CreatureKind.FISH }
    }

    fun parseFeedStock(csv: String): Map<String, Int> {
        if (csv.isBlank()) return mapOf(DEFAULT_BIRD_FEED_ID to 20, DEFAULT_FISH_FEED_ID to 20, "bird_golden_millet" to 3)
        val map = LinkedHashMap<String, Int>()
        csv.split(",").forEach { token ->
            val parts = token.split(":")
            if (parts.size == 2) {
                val id = parts[0].trim()
                val count = parts[1].trim().toIntOrNull() ?: 0
                if (id.isNotBlank() && byIdMap.containsKey(id) && count >= 0) {
                    map[id] = count
                }
            }
        }
        if (!map.containsKey(DEFAULT_BIRD_FEED_ID)) map[DEFAULT_BIRD_FEED_ID] = 20
        if (!map.containsKey(DEFAULT_FISH_FEED_ID)) map[DEFAULT_FISH_FEED_ID] = 20
        return map
    }

    fun encodeFeedStock(stock: Map<String, Int>): String =
        stock.entries
            .filter { it.key.isNotBlank() && (it.value > 0 || it.key == DEFAULT_BIRD_FEED_ID || it.key == DEFAULT_FISH_FEED_ID) }
            .joinToString(",") { "${it.key}:${it.value.coerceAtLeast(0)}" }

    fun parseDiscoveredIds(csv: String): Set<String> {
        if (csv.isBlank()) return setOf(DEFAULT_BIRD_FEED_ID, DEFAULT_FISH_FEED_ID)
        return csv.split(",").map { it.trim() }.filter { byIdMap.containsKey(it) }.toSet() +
            setOf(DEFAULT_BIRD_FEED_ID, DEFAULT_FISH_FEED_ID)
    }

    fun encodeDiscoveredIds(ids: Set<String>): String =
        ids.filter { byIdMap.containsKey(it) }.distinct().joinToString(",")
}
