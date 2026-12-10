package com.example.audio

import android.content.Context
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.model.FullUserPreferences
import com.example.model.TtsAccent
import com.example.util.LocalizationHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale

class VoiceCoachTtsManager(context: Context) {
    private val appContext = context.applicationContext
    private var tts: TextToSpeech? = null
    private var isReady = false

    private val _isSpeaking = MutableStateFlow(false)
    val isSpeaking: StateFlow<Boolean> = _isSpeaking.asStateFlow()

    private val _statusNote = MutableStateFlow("")
    val statusNote: StateFlow<String> = _statusNote.asStateFlow()

    init {
        try {
            tts = TextToSpeech(appContext) { status ->
                isReady = (status == TextToSpeech.SUCCESS)
                if (!isReady) {
                    _statusNote.value = "موتور گفتار دستگاه در دسترس نیست."
                }
            }.apply {
                setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        _isSpeaking.value = true
                    }

                    override fun onDone(utteranceId: String?) {
                        _isSpeaking.value = false
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        _isSpeaking.value = false
                    }
                })
            }
        } catch (_: Exception) {
            isReady = false
        }
    }

    fun speakSmartWelcome(nickname: String?, prefs: FullUserPreferences) {
        if (!prefs.ttsEnabled) return
        val spokenName = normalizeNameForSpeech(nickname)
        val text = if (prefs.ttsAccent == TtsAccent.PERSIAN) {
            if (spokenName.isNotBlank()) {
                "سلام $spokenName عزیز! به برنامه لیست اهداف خوش آمدید. امروز یک گام کوچک به سوی هدف بزرگتان بردارید."
            } else {
                "سلام دوست من! به برنامه لیست اهداف خوش آمدید. امروز با انرژی گام‌های جدید را شروع کنید."
            }
        } else {
            val enName = nickname?.takeIf { it.isNotBlank() } ?: "friend"
            "Hello $enName! Welcome to Goals List. Take one meaningful step toward your goals today."
        }
        speakMultiLine(text, prefs)
    }

    fun speakMultiLine(text: String, prefs: FullUserPreferences) {
        if (!prefs.ttsEnabled || text.isBlank()) return
        val engine = tts ?: return
        if (!isReady) {
            _statusNote.value = "موتور صوتی در حال آماده‌سازی یا بدون بسته زبان است."
            return
        }

        val locale = Locale.forLanguageTag(prefs.ttsAccent.localeTag)
        val availability = engine.setLanguage(locale)
        if (availability == TextToSpeech.LANG_MISSING_DATA || availability == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.US)
            _statusNote.value = "بسته صدای ${prefs.ttsAccent.persianLabel} روی گوشی نصب نیست؛ از خروجی جایگزین استفاده شد."
        } else {
            _statusNote.value = ""
        }

        engine.setPitch(prefs.ttsGender.pitch)
        engine.setSpeechRate(prefs.ttsSpeed.coerceIn(0.6f, 1.75f))

        val lines = text.lines().map { it.trim() }.filter { it.isNotEmpty() }
        if (lines.isEmpty()) return

        if (prefs.ttsPauseBetweenLines && lines.size > 1) {
            CoroutineScope(Dispatchers.Main).launch {
                engine.stop()
                _isSpeaking.value = true
                lines.forEachIndexed { idx, line ->
                    val mode = if (idx == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
                    engine.speak(line, mode, Bundle(), "goal_line_$idx")
                    if (idx < lines.lastIndex) {
                        engine.playSilentUtterance(320L, TextToSpeech.QUEUE_ADD, "pause_$idx")
                    }
                }
                delay(400L)
            }
        } else {
            engine.speak(lines.joinToString(" "), TextToSpeech.QUEUE_FLUSH, Bundle(), "goal_full")
        }
    }

    fun stop() {
        tts?.stop()
        _isSpeaking.value = false
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
    }

    private fun normalizeNameForSpeech(raw: String?): String {
        val clean = raw?.trim().orEmpty()
        if (clean.isEmpty()) return ""
        val expanded = clean
            .replace(Regex("(?i)\\bdr\\.?\\s*"), "دکتر ")
            .replace(Regex("(?i)\\beng\\.?\\s*"), "مهندس ")
            .replace(Regex("(?i)\\bmr\\.?\\s*"), "آقای ")
            .replace(Regex("(?i)\\bmrs\\.?\\s*"), "خانم ")
        val hasLatin = expanded.any { it in 'a'..'z' || it in 'A'..'Z' }
        return if (hasLatin) {
            LocalizationHelper.convertFinglishToPersian(expanded)
        } else {
            expanded
        }
    }
}
