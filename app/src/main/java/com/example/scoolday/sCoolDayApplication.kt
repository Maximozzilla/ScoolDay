package com.example.scoolday

import android.app.Application
import android.speech.tts.TextToSpeech
import android.speech.tts.Voice
import android.util.Log
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.example.scoolday.data.SessionManager
import java.util.Locale

/** One selectable voice-over option, always exactly 4 of these: 2 female, 2 male. */
data class VoiceOption(
    val id: String,
    val label: String,
    val gender: String,
    val voice: Voice?,
    val pitch: Float,
    val rateMultiplier: Float
)

private data class VoicePreset(val id: String, val gender: String, val pitch: Float, val rateMultiplier: Float)

// Fallback pitch/rate presets used whenever the device's TTS engine doesn't expose enough
// distinctly-named male/female voices -- guarantees there are always 4 audibly different
// options, even on a device with only one installed voice. Kept close to natural human
// pitch range (roughly 0.8-1.15) rather than extreme chipmunk/monster shifts, so every
// option still sounds like a real, pleasant voice rather than a novelty effect.
private val FALLBACK_PRESETS = listOf(
    VoicePreset(id = "voice1", gender = "Female", pitch = 1.06f, rateMultiplier = 1.0f),
    VoicePreset(id = "voice2", gender = "Female", pitch = 1.14f, rateMultiplier = 0.97f),
    VoicePreset(id = "voice3", gender = "Male", pitch = 0.92f, rateMultiplier = 1.0f),
    VoicePreset(id = "voice4", gender = "Male", pitch = 0.82f, rateMultiplier = 0.97f)
)

/** Slowed down from the engine default (1.0) so young readers can follow along, but not
 *  so slow that it starts to sound stilted or robotic. */
private const val BASE_SPEECH_RATE = 0.78f

// Varied, warm phrasing for answer feedback -- cycling through a few options instead of
// repeating the exact same line every time keeps the voice-over feeling like an engaged
// companion rather than a scripted robot.
private val CORRECT_PHRASES = listOf(
    "That's right! Great job.",
    "Excellent! You got it.",
    "Well done, nice work!",
    "Correct! You're doing great.",
    "Awesome, that's the one!",
    "Fantastic! Keep it up."
)

private val WRONG_PHRASES = listOf(
    "Not quite. Let's try the next one.",
    "Close, but not this time. Keep going!",
    "Almost there. Let's try again.",
    "Good try! Let's move on.",
    "That's okay, you'll get the next one."
)

class sCoolDayApplication : Application(), SingletonImageLoader.Factory {

    lateinit var sessionManager: SessionManager
        private set

    private var textToSpeech: TextToSpeech? = null
    private var ttsReady = false
    private var voiceOptions: List<VoiceOption> = emptyList()

    override fun onCreate() {
        super.onCreate()
        sessionManager = SessionManager(this)
        textToSpeech = TextToSpeech(this) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                textToSpeech?.language = Locale.US
                textToSpeech?.setSpeechRate(BASE_SPEECH_RATE)
                voiceOptions = buildVoiceOptions()
            } else {
                Log.w("sCoolDayApplication", "Text-to-speech engine failed to initialize (status=$status)")
            }
        }
    }

    /**
     * The 4 voice-over choices to show in Settings (2 female, 2 male). Tries to use real,
     * distinctly-named voices from the device's TTS engine where it can tell gender from
     * the voice name; any slot it can't fill that way falls back to a pitch-shifted take
     * on the default voice, so there are always exactly 4 usable, different-sounding
     * options regardless of what's installed on the device.
     */
    fun availableVoiceOptions(): List<VoiceOption> = voiceOptions

    private fun buildVoiceOptions(): List<VoiceOption> {
        val tts = textToSpeech ?: return emptyList()
        val allVoices = try { tts.voices } catch (e: Exception) { null } ?: emptySet()
        val englishVoices = allVoices.filter { v ->
            v.locale.language == "en" &&
                !v.isNetworkConnectionRequired &&
                !v.features.orEmpty().contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)
        }
        val femaleReal = englishVoices.filter { it.name.contains("female", ignoreCase = true) }
            .sortedBy { it.name }
        val maleReal = englishVoices.filter {
            it.name.contains("male", ignoreCase = true) && !it.name.contains("female", ignoreCase = true)
        }.sortedBy { it.name }

        val femaleLabels = listOf("Voice 1", "Voice 2")
        val maleLabels = listOf("Voice 3", "Voice 4")

        val options = mutableListOf<VoiceOption>()
        for (i in 0..1) {
            val real = femaleReal.getOrNull(i)
            val fallback = FALLBACK_PRESETS[i]
            options += VoiceOption(
                id = fallback.id,
                label = femaleLabels[i],
                gender = "Female",
                voice = real,
                pitch = if (real != null) 1.0f else fallback.pitch,
                rateMultiplier = fallback.rateMultiplier
            )
        }
        for (i in 0..1) {
            val real = maleReal.getOrNull(i)
            val fallback = FALLBACK_PRESETS[i + 2]
            options += VoiceOption(
                id = fallback.id,
                label = maleLabels[i],
                gender = "Male",
                voice = real,
                pitch = if (real != null) 1.0f else fallback.pitch,
                rateMultiplier = fallback.rateMultiplier
            )
        }
        return options
    }

    /**
     * Speaks [text] aloud using the voice-over option [voiceId] refers to (see
     * SessionManager.voiceId), replacing whatever it might already be saying. Callers are
     * expected to check session.soundEnabled before calling this.
     */
    fun speak(text: String, voiceId: String? = null) {
        val tts = textToSpeech ?: return
        if (!ttsReady) return

        val option = voiceOptions.find { it.id == voiceId } ?: voiceOptions.firstOrNull()
        if (option != null) {
            if (option.voice != null) {
                tts.voice = option.voice
            }
            tts.setPitch(option.pitch)
            tts.setSpeechRate(BASE_SPEECH_RATE * option.rateMultiplier)
        } else {
            tts.setPitch(1.0f)
            tts.setSpeechRate(BASE_SPEECH_RATE)
        }
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "scoolday_utterance")
    }

    /** Speaks a varied, warm "correct" line instead of always repeating the same phrase. */
    fun speakCorrectFeedback(voiceId: String? = null) = speak(CORRECT_PHRASES.random(), voiceId)

    /** Speaks a varied, encouraging "try again" line instead of always repeating the same phrase. */
    fun speakWrongFeedback(voiceId: String? = null) = speak(WRONG_PHRASES.random(), voiceId)

    fun stopSpeaking() {
        textToSpeech?.stop()
    }

    override fun onTerminate() {
        textToSpeech?.shutdown()
        super.onTerminate()
    }

    override fun newImageLoader(context: coil3.PlatformContext): ImageLoader {
        return ImageLoader.Builder(context)
            .components {
                add(OkHttpNetworkFetcherFactory())
            }
            .build()
    }
}
