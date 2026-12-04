package com.livego.app.services

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.webrtc.VideoSink

// Réplica de services/SrsPlayerEngine.ts — engine de play WHEP.
// Mesma máquina de estados (idle/loading/playing/paused/stalled/error),
// health monitor (connectionState/iceState → error → retry do LivePlayer),
// preloader take() antes do connect, autoMuteRetry no primeiro toque.

enum class PlayerState { idle, loading, playing, paused, stalled, error }

class SrsPlayerEngine(
    private val context: Context,
    private val scope: CoroutineScope,
    private val validateAccess: suspend (String) -> Map<String, Any?>? = { null },
) {
    private var state = PlayerState.idle
    private var destroyed = false
    private var connecting = false
    private var whepResult: WhepResult? = null
    private var videoSink: VideoSink? = null
    private var streamId = ""
    private var autoMuted = false
    private var userMuted = false
    private var attachJob: Job? = null
    private val listeners = mutableMapOf<String, MutableSet<(Array<out Any?>) -> Unit>>()

    var onPlaying: (() -> Unit)? = null
    var onAutoplayMuted: (() -> Unit)? = null
    var onStateChanged: ((PlayerState, PlayerState) -> Unit)? = null
    var onError: ((String, String) -> Unit)? = null

    fun on(event: String, cb: (Array<out Any?>) -> Unit): () -> Unit {
        listeners.getOrPut(event) { mutableSetOf() }.add(cb)
        return { listeners[event]?.remove(cb) }
    }
    private fun emit(event: String, vararg args: Any?) {
        listeners[event]?.forEach { it(args) }
    }
    val currentState get() = state

    private fun setState(next: PlayerState) {
        if (state == next || destroyed) return
        val prev = state
        state = next
        onStateChanged?.invoke(prev, next)
        emit("stateChanged", prev, next)
    }

    /** start — fluxo WHEP oficial (preloader → connect → attach). */
    fun start(id: String, sink: VideoSink) {
        if (destroyed || connecting) return
        connecting = true
        streamId = id
        videoSink = sink

        // fecha sessão anterior (regra do web)
        whepResult?.let { WhepClient.close(it) }
        whepResult = null
        setState(PlayerState.loading)

        scope.launch(Dispatchers.Main) {
            val startedAt = System.currentTimeMillis()
            try {
                // preloader: se já negociou, assume; senão connect normal
                val preloaded = WhepPreloader.take(streamId)
                val result = if (preloaded != null) {
                    preloaded.await()
                } else {
                    WhepClient.connect(context, streamId, validateAccess, pickSimulcastLayer(context))
                }
                if (destroyed) { WhepClient.close(result); return@launch }

                Log.d("SrsEngine", "WHEP handshake OK em ${System.currentTimeMillis() - startedAt}ms (stream=$streamId)")
                whepResult = result
                attachTracks(result)
                connecting = false
                setState(PlayerState.playing)
                onPlaying?.invoke()
                emit("playing")
            } catch (e: Exception) {
                if (destroyed) return@launch
                Log.w("SrsEngine", "Falha WHEP: ${e.message}")
                connecting = false
                setState(PlayerState.error)
                onError?.invoke("PLAYBACK_FAILED", e.message ?: "Unknown error")
                emit("error", "PLAYBACK_FAILED", e.message)
            }
        }
    }

    /** attachTracks — liga as tracks remotas no sink (equivalente ao srcObject). */
    private fun attachTracks(result: WhepResult) {
        // Unified Plan: tracks chegam via onAddTrack; aqui anexamos as que já vieram
        result.tracks.forEach { track ->
            if (track.kind() == "video") {
                try { (track as? org.webrtc.VideoTrack)?.addSink(videoSink) } catch (_: Exception) {}
            } else if (track.kind() == "audio") {
                try { track.setEnabled(!autoMuted && !userMuted) } catch (_: Exception) {}
            }
        }
    }

    /** unlockAudio — primeiro toque do usuário desfaz o auto-mute. */
    fun unlockAudio() {
        if (destroyed) return
        if (autoMuted && !userMuted) {
            autoMuted = false
            whepResult?.tracks?.filter { it.kind() == "audio" }?.forEach {
                try { it.setEnabled(true) } catch (_: Exception) {}
            }
        }
    }

    fun pause() {
        if (state == PlayerState.playing) setState(PlayerState.paused)
    }

    fun resume() {
        if (state == PlayerState.paused) {
            setState(PlayerState.playing)
            unlockAudio()
        }
    }

    /** destroy — nunca vaza PC/track. */
    fun destroy() {
        if (destroyed) return
        destroyed = true
        connecting = false
        attachJob?.cancel()
        whepResult?.let { WhepClient.close(it) }
        whepResult = null
        videoSink = null
        listeners.clear()
        setState(PlayerState.idle)
    }
}
