package com.example.game.model

enum class GraphicsPreset(
    val id: String,
    val title: String,
    val drawDistScale: Float,
    val trafficScale: Float,
    val crowdScale: Float,
    val detailDistSqScale: Float,
    val weatherParticleCap: Int,
    val maxRenderLongSidePx: Int,
    val description: String
) {
    TURBO(
        id = "TURBO",
        title = "Süper Performans",
        drawDistScale = 0.56f,
        trafficScale = 0.30f,
        crowdScale = 0.28f,
        detailDistSqScale = 0.36f,
        weatherParticleCap = 12,
        maxRenderLongSidePx = 600,
        description = "Sıfır takılma, maksimum FPS ve minimum GPU yükü."
    ),
    ECO(
        id = "ECO",
        title = "Pil Dostu",
        drawDistScale = 0.65f,
        trafficScale = 0.40f,
        crowdScale = 0.38f,
        detailDistSqScale = 0.48f,
        weatherParticleCap = 20,
        maxRenderLongSidePx = 680,
        description = "Isınmayı azaltır, pil ömrünü uzatır (yüksek akıcılık)."
    ),
    BALANCED(
        id = "BALANCED",
        title = "Dengeli",
        drawDistScale = 0.85f,
        trafficScale = 0.60f,
        crowdScale = 0.58f,
        detailDistSqScale = 0.68f,
        weatherParticleCap = 32,
        maxRenderLongSidePx = 820,
        description = "Akıcı kare hızı ile net 3D şehir ve animasyon dengesi."
    ),
    ULTRA(
        id = "ULTRA",
        title = "Ultra",
        drawDistScale = 1.25f,
        trafficScale = 1.0f,
        crowdScale = 1.0f,
        detailDistSqScale = 1.25f,
        weatherParticleCap = 60,
        maxRenderLongSidePx = 1152,
        description = "Geniş görüş mesafesi, tam trafik ve tüm hava efektleri."
    );

    companion object {
        fun fromId(raw: String): GraphicsPreset =
            entries.firstOrNull { it.id == raw } ?: BALANCED
    }
}

enum class TargetFpsOption(val fps: Int, val label: String) {
    FPS_30(30, "30 FPS"),
    FPS_45(45, "45 FPS"),
    FPS_60(60, "60 FPS");

    companion object {
        fun fromInt(v: Int): TargetFpsOption =
            entries.firstOrNull { it.fps == v } ?: FPS_60
    }
}

enum class DynamicWeatherType(
    val id: String,
    val title: String,
    val roadGripMul: Float,
    val waveAmpMul: Float,
    val windStrength: Float,
    val fogDensity: Float,
    val skyDarken: Float,
    val tempDeltaC: Int,
    val description: String
) {
    SUNNY("SUNNY", "Güneşli", 1.00f, 1.00f, 0.35f, 0.0f, 1.00f, 3, "Tam lastik tutuşu ve açık görüş."),
    BREEZY("BREEZY", "Rüzgarlı", 0.95f, 1.38f, 1.45f, 0.05f, 0.96f, 0, "Ağaçlar sallanır, uçuşta hafif yan rüzgar olur."),
    RAIN("RAIN", "Yağmurlu", 0.72f, 1.75f, 1.65f, 0.24f, 0.78f, -4, "Islak asfaltta kayma ve denizde dalga artar."),
    STORM("STORM", "Fırtınalı", 0.56f, 2.45f, 2.85f, 0.42f, 0.60f, -6, "Şiddetli yan rüzgar, yüksek dalga ve şimşek!"),
    FOG("FOG", "Sisli", 0.88f, 1.12f, 0.45f, 0.62f, 0.84f, -2, "Yoğun sahil sisi görüş mesafesini kısaltır."),
    SNOW("SNOW", "Karlı", 0.48f, 1.35f, 1.25f, 0.34f, 0.92f, -9, "Kış kar yağışı: araçlar buzlu zeminde kayar!");

    companion object {
        fun fromId(raw: String): DynamicWeatherType =
            entries.firstOrNull { it.id == raw } ?: SUNNY
    }
}

data class PerfControlSettings(
    val graphicsPreset: GraphicsPreset = GraphicsPreset.BALANCED,
    val targetFps: Int = 60,
    val drawDistanceMul: Float = 1.0f,
    val steerSensitivity: Float = 1.0f,
    val tiltSteering: Boolean = false,
    val weatherAutoCycle: Boolean = true
)

object WeatherPhysicsCatalog {
    fun pickNextWeather(
        cityId: String,
        season: TurkeySeason,
        seedStep: Int
    ): DynamicWeatherType {
        val roll = kotlin.math.abs((cityId.hashCode() * 31 + season.ordinal * 17 + seedStep * 53) % 100)
        return when (season) {
            TurkeySeason.KIS -> when {
                cityId == "ANTALYA" || cityId == "MIAMI" || cityId == "DUBAI" -> when {
                    roll < 45 -> DynamicWeatherType.SUNNY
                    roll < 70 -> DynamicWeatherType.BREEZY
                    roll < 90 -> DynamicWeatherType.RAIN
                    else -> DynamicWeatherType.STORM
                }
                roll < 26 -> DynamicWeatherType.SNOW
                roll < 52 -> DynamicWeatherType.RAIN
                roll < 68 -> DynamicWeatherType.STORM
                roll < 84 -> DynamicWeatherType.FOG
                else -> DynamicWeatherType.BREEZY
            }
            TurkeySeason.YAZ -> when {
                cityId == "TOKYO" && roll in 55..74 -> DynamicWeatherType.RAIN
                roll < 62 -> DynamicWeatherType.SUNNY
                roll < 84 -> DynamicWeatherType.BREEZY
                roll < 94 -> DynamicWeatherType.RAIN
                else -> DynamicWeatherType.STORM
            }
            TurkeySeason.ILKBAHAR -> when {
                roll < 42 -> DynamicWeatherType.SUNNY
                roll < 68 -> DynamicWeatherType.BREEZY
                roll < 88 -> DynamicWeatherType.RAIN
                else -> DynamicWeatherType.FOG
            }
            TurkeySeason.SONBAHAR -> when {
                roll < 30 -> DynamicWeatherType.SUNNY
                roll < 55 -> DynamicWeatherType.BREEZY
                roll < 78 -> DynamicWeatherType.RAIN
                roll < 90 -> DynamicWeatherType.FOG
                else -> DynamicWeatherType.STORM
            }
        }
    }
}
