package com.livego.app.services

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import com.livego.app.data.SocketManager
import org.json.JSONObject

// Réplica de services/captionService.ts — legendas ao vivo (STT).
// Web: Web Speech API SpeechRecognition (continuous+interim).
// Android: SpeechRecognizer nativo — mesma semântica (final→socket, interim→
// visual local, reinício após silêncio). Opt-in via "Traduzir legendas".

object CaptionService {
    fun isCaptionSupported(context: Context): Boolean =
        SpeechRecognizer.isRecognitionAvailable(context)

    interface Handlers {
        fun onFinal(text: String)
        fun onInterim(text: String) {}
        fun onError(error: String) {}
    }

    /** startCaptionRecognition — inicia STT contínuo; retorna stop(). */
    fun start(
        context: Context,
        lang: String,
        streamId: String,
        userId: String,
        handlers: Handlers,
    ): () -> Unit {
        if (!isCaptionSupported(context)) {
            handlers.onError("unsupported")
            return {}
        }
        var stopped = false
        val recognizer = SpeechRecognizer.createSpeechRecognizer(context)

        val listener = object : RecognitionListener {
            override fun onResults(results: Bundle?) {
                val text = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()?.trim().orEmpty()
                if (text.isNotEmpty()) {
                    handlers.onFinal(text)
                    // emite live_caption no socket (mesmo evento do web)
                    try {
                        SocketManager.emit("live_caption", JSONObject().apply {
                            put("streamId", streamId)
                            put("userId", userId)
                            put("text", text)
                        })
                    } catch (_: Exception) {}
                }
            }
            override fun onPartialResults(partialResults: Bundle?) {
                val text = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                    ?.firstOrNull()?.trim().orEmpty()
                if (text.isNotEmpty()) handlers.onInterim(text)
            }
            override fun onError(error: Int) {
                val err = when (error) {
                    SpeechRecognizer.ERROR_NO_MATCH, SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "no-speech"
                    SpeechRecognizer.ERROR_AUDIO -> "audio"
                    SpeechRecognizer.ERROR_CLIENT -> "client"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "permissions"
                    SpeechRecognizer.ERROR_NETWORK, SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "network"
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "busy"
                    SpeechRecognizer.ERROR_SERVER -> "server"
                    SpeechRecognizer.ERROR_LANGUAGE_NOT_SUPPORTED, SpeechRecognizer.ERROR_LANGUAGE_UNAVAILABLE -> "language"
                    else -> "unknown"
                }
                // no-speech/aborted são normais — não propagar (regra do web)
                if (err != "no-speech" && err != "aborted") handlers.onError(err)
            }
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        }
        recognizer.setRecognitionListener(listener)

        fun startOnce() {
            if (stopped) return
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, SPEECH_LANG[lang] ?: "pt-BR")
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_MINIMUM_LENGTH_MILLIS, 1500L)
            }
            try { recognizer.startListening(intent) } catch (_: Exception) {
                handlers.onError("start-failed")
            }
        }
        startOnce()

        // reinício automático após onEndOfSpeech/onError via listener wrapper
        val restartListener = object : RecognitionListener by listener {
            override fun onEndOfSpeech() {
                listener.onEndOfSpeech()
                if (!stopped) {
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ startOnce() }, 300)
                }
            }
            override fun onError(error: Int) {
                listener.onError(error)
                if (!stopped) {
                    android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ startOnce() }, 300)
                }
            }
        }
        recognizer.setRecognitionListener(restartListener)

        return {
            stopped = true
            try { recognizer.stopListening() } catch (_: Exception) {}
            try { recognizer.destroy() } catch (_: Exception) {}
        }
    }
}
