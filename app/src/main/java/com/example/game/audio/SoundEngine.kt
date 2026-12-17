package com.example.game.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.speech.tts.TextToSpeech
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Multi-layered procedural PCM acoustic synthesizer (22.05 kHz / 32 kHz PCM-16).
 * Uses harmonic synthesis, filtered pink/bandpass noise bursts, transient clicks,
 * soft saturation limiting, and lazy PCM caching for hot footstep/UI SFX.
 */
class SoundEngine(context: Context) : TextToSpeech.OnInitListener {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    @Volatile var enabled: Boolean = true
    @Volatile private var lastBirdAudioMs: Long = 0L
    @Volatile private var lastFootstepMs: Long = 0L
    @Volatile private var lastReelTickMs: Long = 0L

    private val cachedPcm = ConcurrentHashMap<String, ShortArray>()

    private data class SyrinxNote(
        val offsetMs: Int,
        val durationMs: Int,
        val startHz: Float,
        val peakHz: Float,
        val endHz: Float,
        val fmDepthHz: Float,
        val fmRateHz: Float,
        val harmonic2Weight: Float,
        val harmonic3Weight: Float,
        val breathNoise: Float,
        val gain: Float
    )

    init {
        runCatching {
            tts = TextToSpeech(context.applicationContext, this)
        }
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val res = tts?.setLanguage(Locale("tr", "TR"))
            ttsReady = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
            if (!ttsReady) {
                tts?.setLanguage(Locale.getDefault())
                ttsReady = true
            }
            tts?.setPitch(1.42f)
            tts?.setSpeechRate(1.04f)
        }
    }

    fun speakParrotPhrase(phrase: String, pitch: Float = 1.42f) {
        if (!enabled || phrase.isBlank()) return
        if (ttsReady) {
            tts?.setPitch(pitch)
            tts?.speak(phrase, TextToSpeech.QUEUE_FLUSH, null, "parrot_${System.currentTimeMillis()}")
        }
        scope.launch {
            val syllables = phrase.trim().split(" ").filter { it.isNotBlank() }.take(4)
            var offset = 0
            val notes = mutableListOf<SyrinxNote>()
            for (word in syllables) {
                val base = 1150f + (word.length.coerceIn(2, 8) * 85f)
                val isVowel = word.firstOrNull()?.lowercaseChar() in listOf('a', 'e', 'i', 'o', 'u')
                val dur = (78 + word.length * 11).coerceIn(85, 175)
                notes.add(
                    SyrinxNote(
                        offsetMs = offset,
                        durationMs = dur,
                        startHz = base,
                        peakHz = if (isVowel) base * 1.24f else base * 1.08f,
                        endHz = if (isVowel) base * 1.15f else base * 0.86f,
                        fmDepthHz = 42f,
                        fmRateHz = 22f,
                        harmonic2Weight = 0.24f,
                        harmonic3Weight = 0.10f,
                        breathNoise = 0.03f,
                        gain = 0.16f
                    )
                )
                offset += dur + 38
            }
            playSyrinxSequence(notes, totalMs = offset + 30)
        }
    }

    fun playBirdChirp(baseHz: Float = 1900f) {
        playRealisticBirdCall(speciesId = "", baseHz = baseHz)
    }

    fun playRealisticBirdCall(speciesId: String, baseHz: Float = 2200f, ambient: Boolean = false) {
        if (!enabled) return
        val now = System.currentTimeMillis()
        val cooldown = if (ambient) 2200L else 140L
        if (now - lastBirdAudioMs < cooldown) return
        lastBirdAudioMs = now

        val gainScale = if (ambient) 0.58f else 1.0f
        scope.launch {
            val f = baseHz.coerceIn(480f, 3900f)
            val notes: List<SyrinxNote> = when (speciesId) {
                "diamond_dove" -> listOf(
                    SyrinxNote(0, 170, 440f, 540f, 470f, 10f, 9f, 0.08f, 0.02f, 0.01f, 0.16f * gainScale),
                    SyrinxNote(210, 220, 460f, 595f, 430f, 12f, 8f, 0.09f, 0.02f, 0.01f, 0.17f * gainScale),
                    SyrinxNote(475, 250, 450f, 575f, 415f, 14f, 8f, 0.08f, 0.02f, 0.01f, 0.15f * gainScale)
                )
                "canary", "goldfinch", "siskin", "red_factor_canary" -> listOf(
                    SyrinxNote(0, 95, f * 0.90f, f * 1.28f, f * 1.05f, 140f, 34f, 0.18f, 0.06f, 0.02f, 0.15f * gainScale),
                    SyrinxNote(115, 110, f * 1.02f, f * 1.38f, f * 1.18f, 195f, 42f, 0.20f, 0.07f, 0.02f, 0.16f * gainScale),
                    SyrinxNote(245, 130, f * 1.15f, f * 1.46f, f * 0.98f, 220f, 46f, 0.22f, 0.08f, 0.02f, 0.16f * gainScale),
                    SyrinxNote(400, 90, f * 1.10f, f * 1.35f, f * 1.26f, 110f, 30f, 0.17f, 0.05f, 0.01f, 0.14f * gainScale)
                )
                "zebra_finch", "gouldian_finch", "java_sparrow" -> listOf(
                    SyrinxNote(0, 62, f * 0.92f, f * 1.22f, f * 0.85f, 55f, 24f, 0.26f, 0.12f, 0.03f, 0.15f * gainScale),
                    SyrinxNote(88, 68, f * 0.95f, f * 1.28f, f * 0.88f, 65f, 26f, 0.26f, 0.12f, 0.03f, 0.16f * gainScale),
                    SyrinxNote(185, 85, f * 1.05f, f * 1.35f, f * 1.15f, 80f, 28f, 0.22f, 0.09f, 0.02f, 0.15f * gainScale)
                )
                "budgie", "lovebird", "parrotlets" -> listOf(
                    SyrinxNote(0, 68, f * 0.82f, f * 1.18f, f * 1.02f, 95f, 28f, 0.20f, 0.08f, 0.03f, 0.16f * gainScale),
                    SyrinxNote(90, 58, f * 1.04f, f * 1.30f, f * 0.94f, 110f, 32f, 0.20f, 0.08f, 0.03f, 0.15f * gainScale),
                    SyrinxNote(170, 95, f * 0.90f, f * 1.34f, f * 1.18f, 135f, 36f, 0.18f, 0.07f, 0.02f, 0.16f * gainScale),
                    SyrinxNote(290, 64, f * 1.12f, f * 1.40f, f * 1.08f, 85f, 26f, 0.18f, 0.06f, 0.02f, 0.14f * gainScale)
                )
                "cockatiel", "rosella", "quaker_parrot" -> listOf(
                    SyrinxNote(0, 145, f * 0.78f, f * 1.25f, f * 1.22f, 36f, 12f, 0.14f, 0.04f, 0.02f, 0.17f * gainScale),
                    SyrinxNote(175, 165, f * 1.12f, f * 1.38f, f * 0.92f, 45f, 14f, 0.15f, 0.04f, 0.02f, 0.17f * gainScale),
                    SyrinxNote(365, 95, f * 0.98f, f * 1.32f, f * 1.28f, 30f, 16f, 0.12f, 0.03f, 0.02f, 0.15f * gainScale)
                )
                "african_grey", "amazon_parrot", "scarlet_macaw", "hyacinth_macaw",
                "umbrella_cockatoo", "eclectus", "toucan" -> listOf(
                    SyrinxNote(0, 145, f * 0.72f, f * 1.06f, f * 0.68f, 65f, 24f, 0.34f, 0.18f, 0.06f, 0.17f * gainScale),
                    SyrinxNote(185, 120, f * 0.88f, f * 1.22f, f * 0.96f, 52f, 18f, 0.30f, 0.14f, 0.04f, 0.16f * gainScale)
                )
                else -> {
                    val v = 0.94f + Random.nextFloat() * 0.12f
                    listOf(
                        SyrinxNote(0, 82, f * 0.88f * v, f * 1.26f * v, f * 1.04f * v, 110f, 30f, 0.20f, 0.07f, 0.02f, 0.16f * gainScale),
                        SyrinxNote(105, 96, f * 1.02f * v, f * 1.38f * v, f * 1.12f * v, 130f, 34f, 0.22f, 0.08f, 0.02f, 0.15f * gainScale),
                        SyrinxNote(225, 74, f * 1.10f * v, f * 1.34f * v, f * 0.96f * v, 85f, 26f, 0.18f, 0.06f, 0.02f, 0.13f * gainScale)
                    )
                }
            }
            val totalMs = (notes.maxOfOrNull { it.offsetMs + it.durationMs } ?: 200) + 40
            playSyrinxSequence(notes, totalMs)
        }
    }

    private fun playSyrinxSequence(notes: List<SyrinxNote>, totalMs: Int) {
        if (notes.isEmpty() || totalMs <= 0) return
        runCatching {
            val sampleRate = 22050
            val totalSamples = (sampleRate * totalMs) / 1000
            val mix = FloatArray(totalSamples)
            for (note in notes) {
                val startSample = (sampleRate * note.offsetMs) / 1000
                val nSamples = ((sampleRate * note.durationMs) / 1000).coerceAtLeast(16)
                var phase = 0.0
                for (i in 0 until nSamples) {
                    val idx = startSample + i
                    if (idx >= totalSamples) break
                    val u = i.toFloat() / nSamples
                    val contour = if (u < 0.38f) {
                        val k = u / 0.38f
                        note.startHz + (note.peakHz - note.startHz) * sin(k * PI * 0.5).toFloat()
                    } else {
                        val k = (u - 0.38f) / 0.62f
                        note.peakHz + (note.endHz - note.peakHz) * (k * k)
                    }
                    val fm = note.fmDepthHz * sin(2.0 * PI * note.fmRateHz * (i.toDouble() / sampleRate)).toFloat()
                    val instHz = (contour + fm).coerceIn(180f, 7500f)
                    phase += (2.0 * PI * instHz) / sampleRate
                    val attack = (u / 0.12f).coerceIn(0f, 1f)
                    val release = exp((-u * 2.1f).toDouble()).toFloat()
                    val taper = if (u > 0.88f) ((1f - u) / 0.12f).coerceIn(0f, 1f) else 1f
                    val env = attack * release * taper
                    val fund = sin(phase)
                    val h2 = sin(phase * 2.0) * note.harmonic2Weight
                    val h3 = sin(phase * 3.0) * note.harmonic3Weight
                    val breath = if (u < 0.25f) ((Random.nextFloat() * 2f - 1f) * note.breathNoise * (1f - u * 4f)) else 0f
                    mix[idx] += ((fund + h2 + h3).toFloat() + breath) * env * note.gain
                }
            }
            val buffer = ShortArray(totalSamples)
            for (i in 0 until totalSamples) {
                val s = tanh((mix[i] * 1.15f).toDouble()).toFloat()
                buffer[i] = (s * Short.MAX_VALUE * 0.92f).toInt().toShort()
            }
            playPcmBuffer(buffer, sampleRate)
        }
    }

    // =========================================================================
    // LAYERED ACOUSTIC WORLD & UI SOUND EFFECTS
    // =========================================================================

    fun playThiefAlarm() {
        if (!enabled) return
        scope.launch {
            val sr = 22050
            val durMs = 460
            val count = (sr * durMs) / 1000
            val buf = ShortArray(count)
            var p1 = 0.0
            var p2 = 0.0
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val pulse = ((t * 4f) % 1f)
                val f = 760f + sin(t * 26.0).toFloat() * 220f
                p1 += 2.0 * PI * f / sr
                p2 += 2.0 * PI * (f * 1.498f) / sr
                val env = sin(pulse * PI).toFloat() * exp(-t * 0.7f)
                val s = (sin(p1) * 0.65 + sin(p2) * 0.35) * env * 0.24
                buf[i] = (tanh(s) * Short.MAX_VALUE).toInt().toShort()
            }
            playPcmBuffer(buf, sr)
        }
    }

    fun playPoliceSiren() {
        if (!enabled) return
        scope.launch {
            val sr = 22050
            val durMs = 740
            val count = (sr * durMs) / 1000
            val buf = ShortArray(count)
            var ph = 0.0
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val sweep = sin(t * PI * 2.0).toFloat()
                val freq = 820f + sweep * 260f
                ph += 2.0 * PI * freq / sr
                val env = (t / 0.08f).coerceIn(0f, 1f) * ((1f - t) / 0.14f).coerceIn(0f, 1f)
                val raw = (sin(ph) * 0.72 + sin(ph * 2.0) * 0.22 + sin(ph * 3.0) * 0.10) * env * 0.26
                buf[i] = (tanh(raw) * Short.MAX_VALUE).toInt().toShort()
            }
            playPcmBuffer(buf, sr)
        }
    }

    fun playWaterSplash() {
        if (!enabled) return
        scope.launch {
            val buf = cachedPcm.getOrPut("water_splash") {
                val sr = 22050
                val count = (sr * 360) / 1000
                val out = ShortArray(count)
                var lp = 0f
                var lp2 = 0f
                var dropPh = 0.0
                for (i in 0 until count) {
                    val t = i.toFloat() / count
                    val noise = Random.nextFloat() * 2f - 1f
                    lp += 0.24f * (noise - lp)
                    lp2 += 0.045f * (lp - lp2)
                    val foam = (lp - lp2) * exp(-t * 4.5f)
                    // Plop bubble rising in frequency
                    val dropFreq = 260f + t * t * 620f
                    dropPh += 2.0 * PI * dropFreq / sr
                    val bubble = sin(dropPh).toFloat() * exp(-t * 9f) * 0.42f
                    val env = (t / 0.04f).coerceIn(0f, 1f)
                    val s = (foam * 0.48f + bubble * 0.30f) * env
                    out[i] = (tanh(s.toDouble()) * Short.MAX_VALUE * 0.85f).toInt().toShort()
                }
                out
            }
            playPcmBuffer(buf, 22050)
        }
    }

    fun playCoinChime() {
        if (!enabled) return
        scope.launch {
            val buf = cachedPcm.getOrPut("coin_chime") {
                val sr = 22050
                val count = (sr * 260) / 1000
                val out = ShortArray(count)
                var p1 = 0.0
                var p2 = 0.0
                var p3 = 0.0
                for (i in 0 until count) {
                    val t = i.toFloat() / count
                    p1 += 2.0 * PI * 1318.5 / sr // E6
                    p2 += 2.0 * PI * 1975.5 / sr // B6
                    p3 += 2.0 * PI * 2637.0 / sr // E7 shimmer
                    val env1 = exp(-t * 10f)
                    val env2 = if (t > 0.22f) exp(-(t - 0.22f) * 8f) else 0f
                    val s = (sin(p1) * env1 * 0.14 + sin(p2) * env2 * 0.15 + sin(p3) * env2 * 0.07)
                    out[i] = (tanh(s) * Short.MAX_VALUE).toInt().toShort()
                }
                out
            }
            playPcmBuffer(buf, 22050)
        }
    }

    fun playUiPop() {
        if (!enabled) return
        scope.launch {
            val buf = cachedPcm.getOrPut("ui_pop") {
                val sr = 22050
                val count = (sr * 48) / 1000
                val out = ShortArray(count)
                var p = 0.0
                for (i in 0 until count) {
                    val t = i.toFloat() / count
                    val freq = 540f + sin(t * PI * 0.6f).toFloat() * 320f
                    p += 2.0 * PI * freq / sr
                    val env = sin(t * PI).toFloat() * exp(-t * 4.5f)
                    val s = (sin(p) * 0.7 + sin(p * 2.0) * 0.2) * env * 0.14
                    out[i] = (s * Short.MAX_VALUE).toInt().toShort()
                }
                out
            }
            playPcmBuffer(buf, 22050)
        }
    }

    /**
     * Multi-surface acoustic footsteps (wood indoors, asphalt street, grass/earth, or water splash).
     */
    fun playFootstep(outdoor: Boolean = false, surfaceKind: String = "") {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastFootstepMs < 185L) return
        lastFootstepMs = now

        val surface = when {
            surfaceKind.isNotBlank() -> surfaceKind
            outdoor -> "ASPHALT"
            else -> "WOOD"
        }
        val variant = (now % 3L).toInt()
        scope.launch {
            val key = "step_${surface}_$variant"
            val buf = cachedPcm.getOrPut(key) {
                val sr = 22050
                val durMs = if (surface == "WATER") 110 else 68
                val count = (sr * durMs) / 1000
                val out = ShortArray(count)
                var lp = 0f
                var thudPh = 0.0
                val pitchJitter = 0.92f + variant * 0.07f
                for (i in 0 until count) {
                    val t = i.toFloat() / count
                    val n = Random.nextFloat() * 2f - 1f
                    val cutoff = when (surface) {
                        "WATER" -> 0.26f
                        "GRASS" -> 0.16f
                        "WOOD" -> 0.11f
                        else -> 0.20f
                    }
                    lp += cutoff * (n - lp)
                    val bodyHz = when (surface) {
                        "WOOD" -> 125f * pitchJitter * (1f - t * 0.45f)
                        "GRASS" -> 95f * pitchJitter * (1f - t * 0.3f)
                        "WATER" -> 240f * pitchJitter * (1f + t * 0.8f)
                        else -> 155f * pitchJitter * (1f - t * 0.55f)
                    }
                    thudPh += 2.0 * PI * bodyHz / sr
                    val attack = (t / 0.08f).coerceIn(0f, 1f)
                    val decay = exp(-t * (if (surface == "WATER") 6f else 11f))
                    val textureMix = when (surface) {
                        "WATER" -> lp * 0.16f + sin(thudPh).toFloat() * 0.06f
                        "GRASS" -> lp * 0.13f + sin(thudPh).toFloat() * 0.03f
                        "WOOD" -> lp * 0.07f + sin(thudPh).toFloat() * 0.09f
                        else -> lp * 0.10f + sin(thudPh).toFloat() * 0.075f
                    }
                    val s = textureMix * attack * decay
                    out[i] = (tanh(s.toDouble()) * Short.MAX_VALUE).toInt().toShort()
                }
                out
            }
            playPcmBuffer(buf, 22050)
        }
    }

    fun playVehicleHorn(isAircraft: Boolean = false, isBoat: Boolean = false) {
        if (!enabled) return
        scope.launch {
            val sr = 22050
            val durMs = when {
                isBoat -> 480
                isAircraft -> 240
                else -> 320
            }
            val count = (sr * durMs) / 1000
            val buf = ShortArray(count)
            var p1 = 0.0
            var p2 = 0.0
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val env = (t / 0.06f).coerceIn(0f, 1f) * ((1f - t) / 0.12f).coerceIn(0f, 1f)
                when {
                    isBoat -> {
                        p1 += 2.0 * PI * 138.0 / sr
                        p2 += 2.0 * PI * 174.0 / sr
                        val fog = (sin(p1) * 0.55 + sin(p2) * 0.45 + sin(p1 * 2.0) * 0.18) * env * 0.28
                        buf[i] = (tanh(fog) * Short.MAX_VALUE).toInt().toShort()
                    }
                    isAircraft -> {
                        p1 += 2.0 * PI * 680.0 / sr
                        p2 += 2.0 * PI * 860.0 / sr
                        val chirp = (sin(p1) * 0.5 + sin(p2) * 0.5) * env * 0.18
                        buf[i] = (tanh(chirp) * Short.MAX_VALUE).toInt().toShort()
                    }
                    else -> {
                        val pulse = if (t < 0.34f || t > 0.46f) 1f else 0.06f
                        p1 += 2.0 * PI * 415.0 / sr
                        p2 += 2.0 * PI * 523.25 / sr
                        val horn = (sin(p1) * 0.48 + sin(p2) * 0.46 + sin(p1 * 2.0) * 0.14) * env * pulse * 0.24
                        buf[i] = (tanh(horn) * Short.MAX_VALUE).toInt().toShort()
                    }
                }
            }
            playPcmBuffer(buf, sr)
        }
    }

    /**
     * Realistic tire screech + metallic chassis impact crunch when struck by moving traffic.
     */
    fun playCarCrashAndScreech() {
        if (!enabled) return
        scope.launch {
            val sr = 22050
            val durMs = 520
            val count = (sr * durMs) / 1000
            val buf = ShortArray(count)
            var screechPh = 0.0
            var thudPh = 0.0
            var lpNoise = 0f
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val noise = Random.nextFloat() * 2f - 1f
                lpNoise += 0.28f * (noise - lpNoise)
                // Tire squeal in first 38%
                val screechFreq = 1850f + sin(t * 48f) * 180f - t * 400f
                screechPh += 2.0 * PI * screechFreq / sr
                val screechEnv = if (t < 0.42f) (1f - t / 0.42f) * 0.22f else 0f
                // Heavy impact crunch starting at t = 0.18
                val impT = (t - 0.16f).coerceAtLeast(0f)
                val isImpact = t >= 0.16f
                thudPh += 2.0 * PI * (92f - impT * 52f).coerceAtLeast(36f) / sr
                val crashEnv = if (isImpact) exp(-impT * 7.5f) else 0f
                val crashMix = (sin(thudPh).toFloat() * 0.36f + lpNoise * 0.48f) * crashEnv
                val s = sin(screechPh).toFloat() * screechEnv + crashMix
                buf[i] = (tanh(s * 1.4).toFloat() * Short.MAX_VALUE * 0.90f).toInt().toShort()
            }
            playPcmBuffer(buf, sr)
        }
    }

    fun playFishingCast() {
        if (!enabled) return
        scope.launch {
            val sr = 22050
            val durMs = 420
            val count = (sr * durMs) / 1000
            val buf = ShortArray(count)
            var lp = 0f
            var dropPh = 0.0
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val n = Random.nextFloat() * 2f - 1f
                lp += (0.08f + t * 0.22f) * (n - lp)
                val whooshEnv = if (t < 0.45f) sin((t / 0.45f) * PI).toFloat() * 0.22f else 0f
                var plop = 0f
                if (t > 0.56f) {
                    val u = (t - 0.56f) / 0.44f
                    dropPh += 2.0 * PI * (310f + u * u * 720f) / sr
                    plop = sin(dropPh).toFloat() * exp(-u * 8f) * 0.24f
                }
                buf[i] = (tanh((lp * whooshEnv + plop).toDouble()) * Short.MAX_VALUE).toInt().toShort()
            }
            playPcmBuffer(buf, sr)
        }
    }

    fun playFishingReelTick(tension: Float = 0.5f) {
        if (!enabled) return
        val now = System.currentTimeMillis()
        if (now - lastReelTickMs < 95L) return
        lastReelTickMs = now
        val bucket = (tension.coerceIn(0f, 1f) * 4).toInt()
        scope.launch {
            val buf = cachedPcm.getOrPut("reel_$bucket") {
                val sr = 22050
                val count = (sr * 26) / 1000
                val out = ShortArray(count)
                var ph = 0.0
                val hz = 1250f + bucket * 240f
                for (i in 0 until count) {
                    val t = i.toFloat() / count
                    ph += 2.0 * PI * hz / sr
                    val env = exp(-t * 14f)
                    val s = (sin(ph) * 0.65 + (Random.nextFloat() * 2f - 1f) * 0.25) * env * 0.14
                    out[i] = (s * Short.MAX_VALUE).toInt().toShort()
                }
                out
            }
            playPcmBuffer(buf, 22050)
        }
    }

    fun playFishingCatchFanfare(isRecord: Boolean = false) {
        if (!enabled) return
        scope.launch {
            val sr = 22050
            val durMs = if (isRecord) 780 else 480
            val count = (sr * durMs) / 1000
            val buf = ShortArray(count)
            val freqs = if (isRecord) floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f) else floatArrayOf(523.25f, 659.25f, 783.99f)
            val phases = DoubleArray(freqs.size)
            for (i in 0 until count) {
                val t = i.toFloat() / count
                var mix = 0.0
                for (nIdx in freqs.indices) {
                    val start = nIdx * 0.14f
                    if (t >= start) {
                        val u = t - start
                        phases[nIdx] += 2.0 * PI * freqs[nIdx] / sr
                        val env = exp(-u * 5.2f)
                        mix += (sin(phases[nIdx]) + sin(phases[nIdx] * 2.0) * 0.22) * env * 0.13
                    }
                }
                buf[i] = (tanh(mix) * Short.MAX_VALUE).toInt().toShort()
            }
            playPcmBuffer(buf, sr)
        }
    }

    fun playVaultDrill() {
        if (!enabled) return
        scope.launch {
            val sr = 22050
            val count = (sr * 180) / 1000
            val buf = ShortArray(count)
            var p = 0.0
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val hz = 320f + sin(t * 60f) * 45f
                p += 2.0 * PI * hz / sr
                val grit = (Random.nextFloat() * 2f - 1f) * 0.08f
                val env = sin(t * PI).toFloat()
                val s = (sin(p) * 0.10 + sin(p * 3.0) * 0.06 + grit) * env
                buf[i] = (tanh(s.toDouble()) * Short.MAX_VALUE).toInt().toShort()
            }
            playPcmBuffer(buf, sr)
        }
    }

    fun playCutsceneChord() {
        if (!enabled) return
        scope.launch {
            val sr = 22050
            val durMs = 1400
            val count = (sr * durMs) / 1000
            val buf = ShortArray(count)
            val freqs = floatArrayOf(130.81f, 196.00f, 293.66f, 329.63f, 493.88f)
            val ph = DoubleArray(freqs.size)
            for (i in 0 until count) {
                val t = i.toFloat() / count
                val env = (t / 0.25f).coerceIn(0f, 1f) * exp(-t * 1.4f)
                var mix = 0.0
                for (k in freqs.indices) {
                    ph[k] += 2.0 * PI * freqs[k] / sr
                    mix += sin(ph[k]) * 0.075
                }
                buf[i] = (tanh(mix * env) * Short.MAX_VALUE).toInt().toShort()
            }
            playPcmBuffer(buf, sr)
        }
    }

    fun playZoneAmbientTick(zoneName: String, isNight: Boolean) {
        if (!enabled) return
        scope.launch {
            val sr = 22050
            when (zoneName) {
                "OPEN_SEA", "PIER" -> {
                    // Rolling surf wave wash (filtered pink noise swell)
                    val count = (sr * 760) / 1000
                    val buf = ShortArray(count)
                    var lp = 0f
                    for (i in 0 until count) {
                        val t = i.toFloat() / count
                        val swell = sin(t * PI).toFloat()
                        lp += (0.04f + swell * 0.06f) * ((Random.nextFloat() * 2f - 1f) - lp)
                        buf[i] = (lp * swell * 0.14f * Short.MAX_VALUE).toInt().toShort()
                    }
                    playPcmBuffer(buf, sr)
                }
                "GARDEN", "VET_CLINIC" -> {
                    if (isNight) {
                        // Gentle night cricket trill
                        val notes = listOf(
                            SyrinxNote(0, 75, 2900f, 3100f, 2850f, 120f, 42f, 0.1f, 0f, 0f, 0.04f),
                            SyrinxNote(110, 75, 2920f, 3120f, 2860f, 120f, 42f, 0.1f, 0f, 0f, 0.04f)
                        )
                        playSyrinxSequence(notes, 220)
                    } else {
                        playRealisticBirdCall("canary", baseHz = 2400f, ambient = true)
                    }
                }
                else -> {
                    if (!isNight) {
                        // Soft breeze rustle
                        val count = (sr * 320) / 1000
                        val buf = ShortArray(count)
                        var lp = 0f
                        for (i in 0 until count) {
                            val t = i.toFloat() / count
                            val env = sin(t * PI).toFloat()
                            lp += 0.05f * ((Random.nextFloat() * 2f - 1f) - lp)
                            buf[i] = (lp * env * 0.07f * Short.MAX_VALUE).toInt().toShort()
                        }
                        playPcmBuffer(buf, sr)
                    }
                }
            }
        }
    }

    private fun playPcmBuffer(buffer: ShortArray, sampleRate: Int) {
        if (buffer.isEmpty()) return
        runCatching {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(buffer.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(buffer, 0, buffer.size)
            track.play()
            val sleepMs = ((buffer.size * 1000L) / sampleRate) + 28L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        }
    }

    fun shutdown() {
        runCatching {
            tts?.stop()
            tts?.shutdown()
        }
    }
}
