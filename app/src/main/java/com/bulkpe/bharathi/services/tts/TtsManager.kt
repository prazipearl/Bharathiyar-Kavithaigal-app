package com.bulkpe.bharathi.services.tts

import android.content.Context
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Locale

enum class TtsState {
    IDLE, PLAYING, PAUSED, ERROR
}

data class TtsStatus(
    val state: TtsState = TtsState.IDLE,
    val currentSegment: String = "",
    val tamilAvailable: Boolean = false,
    val englishAvailable: Boolean = false,
    val errorMessage: String? = null
)

class TtsManager(context: Context) {

    private var tts: TextToSpeech? = null
    private var isInitialized = false

    private val _status = MutableStateFlow(TtsStatus())
    val status: StateFlow<TtsStatus> = _status.asStateFlow()

    private var pendingSegments: MutableList<Pair<String, Locale>> = mutableListOf()
    private var currentSegmentIndex = 0
    private var pausedAtSegment = -1

    private val tamilLocale = Locale("ta", "IN")
    private val englishLocale = Locale("en", "IN")
    private var speechRate = 1.0f

    fun setSpeechRate(rate: Float) {
        speechRate = rate
        tts?.setSpeechRate(rate)
    }

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                isInitialized = true
                val tamilResult = tts?.isLanguageAvailable(tamilLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                val englishResult = tts?.isLanguageAvailable(englishLocale) ?: TextToSpeech.LANG_NOT_SUPPORTED
                _status.value = _status.value.copy(
                    tamilAvailable = tamilResult >= TextToSpeech.LANG_AVAILABLE,
                    englishAvailable = englishResult >= TextToSpeech.LANG_AVAILABLE
                )
            } else {
                _status.value = _status.value.copy(
                    state = TtsState.ERROR,
                    errorMessage = "Text-to-Speech initialization failed. Please check your device TTS settings."
                )
            }
        }

        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                _status.value = _status.value.copy(state = TtsState.PLAYING)
            }

            override fun onDone(utteranceId: String?) {
                currentSegmentIndex++
                playNextSegment()
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                _status.value = _status.value.copy(
                    state = TtsState.ERROR,
                    errorMessage = "Playback error occurred."
                )
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                _status.value = _status.value.copy(
                    state = TtsState.ERROR,
                    errorMessage = "Playback error (code: $errorCode)."
                )
            }
        })
    }

    fun speakTamil(text: String) {
        speak(listOf(text to tamilLocale), "Tamil poem")
    }

    fun speakEnglish(text: String) {
        speak(listOf(text to englishLocale), "English text")
    }

    fun speakTamilExplanation(text: String) {
        speak(listOf(text to tamilLocale), "Tamil explanation")
    }

    fun speakAll(tamilPoem: String, tamilExplanation: String, englishExplanation: String) {
        val segments = mutableListOf<Pair<String, Locale>>()
        segments.add(tamilPoem to tamilLocale)
        segments.add(tamilExplanation to tamilLocale)
        segments.add(englishExplanation to englishLocale)
        speak(segments, "Read Everything")
    }

    private fun speak(segments: List<Pair<String, Locale>>, label: String) {
        if (!isInitialized) {
            _status.value = _status.value.copy(
                state = TtsState.ERROR,
                errorMessage = "Text-to-Speech is not ready. Please wait or check device settings."
            )
            return
        }

        stop()
        pendingSegments = segments.toMutableList()
        currentSegmentIndex = 0
        _status.value = _status.value.copy(
            currentSegment = label,
            errorMessage = null
        )
        playNextSegment()
    }

    private fun playNextSegment() {
        if (currentSegmentIndex >= pendingSegments.size) {
            _status.value = _status.value.copy(state = TtsState.IDLE, currentSegment = "")
            return
        }

        val (text, locale) = pendingSegments[currentSegmentIndex]
        val langAvailable = tts?.isLanguageAvailable(locale) ?: TextToSpeech.LANG_NOT_SUPPORTED

        if (langAvailable < TextToSpeech.LANG_AVAILABLE) {
            val langName = if (locale.language == "ta") "Tamil" else "English"
            _status.value = _status.value.copy(
                state = TtsState.ERROR,
                errorMessage = "$langName voice is not installed. Go to Settings → System → Languages → Text-to-Speech to install it."
            )
            return
        }

        tts?.language = locale
        tts?.setSpeechRate(speechRate)

        val chunks = splitIntoChunks(text)
        chunks.forEachIndexed { index, chunk ->
            val queueMode = if (index == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
            val utteranceId = "segment_${currentSegmentIndex}_chunk_$index"
            val params = android.os.Bundle()
            if (index == chunks.lastIndex) {
                tts?.speak(chunk, queueMode, params, utteranceId)
            } else {
                tts?.speak(chunk, queueMode, params, "${utteranceId}_intermediate")
            }
        }
    }

    private fun splitIntoChunks(text: String, maxLength: Int = 3500): List<String> {
        if (text.length <= maxLength) return listOf(text)
        val chunks = mutableListOf<String>()
        var remaining = text
        while (remaining.isNotEmpty()) {
            if (remaining.length <= maxLength) {
                chunks.add(remaining)
                break
            }
            var splitAt = remaining.lastIndexOf('\n', maxLength)
            if (splitAt <= 0) splitAt = remaining.lastIndexOf(' ', maxLength)
            if (splitAt <= 0) splitAt = maxLength
            chunks.add(remaining.substring(0, splitAt))
            remaining = remaining.substring(splitAt).trimStart()
        }
        return chunks
    }

    fun pause() {
        if (_status.value.state == TtsState.PLAYING) {
            pausedAtSegment = currentSegmentIndex
            tts?.stop()
            _status.value = _status.value.copy(state = TtsState.PAUSED)
        }
    }

    fun resume() {
        if (_status.value.state == TtsState.PAUSED && pausedAtSegment >= 0) {
            currentSegmentIndex = pausedAtSegment
            _status.value = _status.value.copy(state = TtsState.PLAYING)
            playNextSegment()
        }
    }

    fun stop() {
        tts?.stop()
        pendingSegments.clear()
        currentSegmentIndex = 0
        pausedAtSegment = -1
        _status.value = _status.value.copy(state = TtsState.IDLE, currentSegment = "", errorMessage = null)
    }

    fun shutdown() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        isInitialized = false
    }
}
