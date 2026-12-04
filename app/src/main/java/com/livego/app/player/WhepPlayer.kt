package com.livego.app.player

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import org.webrtc.*
import java.util.concurrent.TimeUnit

/**
 * WHEP playback — equivalente ao WhepPreloader/getWhepPlayUrl do web.
 * Fluxo: createOffer → POST SDP offer em /api/rtc/v1/whep/?app=live&stream=...
 * → answer no body, trickle ICE via PATCH na URL do header Location.
 */
class WhepPlayer(private val context: Context) {

    private var factory: PeerConnectionFactory? = null
    private var peerConnection: PeerConnection? = null
    private var remoteStream: MediaStream? = null

    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private var videoSink: VideoSink? = null
    private var onRemoteStream: ((MediaStream) -> Unit)? = null
    private var onFailed: ((String) -> Unit)? = null
    private var scope = CoroutineScope(Dispatchers.Main)
    @Volatile private var audioMuted = false

    /** Mute do áudio remoto (toggle de som da live/PK — igual web). */
    fun setAudioMuted(m: Boolean) {
        audioMuted = m
        try {
            remoteStream?.audioTracks?.forEach { it.setEnabled(!m) }
        } catch (_: Exception) {}
    }

    private fun applyAudioMute(stream: MediaStream) {
        try {
            stream.audioTracks.forEach { it.setEnabled(!audioMuted) }
        } catch (_: Exception) {}
    }

    fun setCallbacks(
        scope: CoroutineScope,
        videoSink: VideoSink,
        onRemoteStream: (MediaStream) -> Unit,
        onFailed: (String) -> Unit,
    ) {
        this.scope = scope
        this.videoSink = videoSink
        this.onRemoteStream = onRemoteStream
        this.onFailed = onFailed
    }

    fun init() {
        if (factory != null) return
        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions.builder(context)
                .setEnableInternalTracer(false)
                .createInitializationOptions()
        )
        val options = PeerConnectionFactory.Options().apply {
            networkIgnoreMask = 0
        }
        factory = PeerConnectionFactory.builder()
            .setOptions(options)
            .createPeerConnectionFactory()
    }

    fun play(whepUrl: String) {
        init()
        stop()

        val iceServers = listOf(
            PeerConnection.IceServer.builder("stun:stun.l.google.com:19302").createIceServer(),
            PeerConnection.IceServer.builder("stun:stun1.l.google.com:19302").createIceServer(),
        )
        val rtcConfig = PeerConnection.RTCConfiguration(iceServers).apply {
            sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
        }

        val pc = factory!!.createPeerConnection(rtcConfig, object : PeerConnection.Observer {
            override fun onSignalingChange(state: PeerConnection.SignalingState?) {}
            override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {
                Log.d("WhepPlayer", "ICE state: $state")
                if (state == PeerConnection.IceConnectionState.FAILED ||
                    state == PeerConnection.IceConnectionState.DISCONNECTED) {
                    onFailed?.invoke("Conexão perdida ($state)")
                }
            }
            override fun onIceConnectionReceivingChange(receiving: Boolean) {}
            override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {}
            override fun onIceCandidate(candidate: IceCandidate?) {
                // Trickle ICE via PATCH no recurso WHEP (Location header da resposta 201)
                candidate?.let { trickleIce(it) }
            }
            override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}
            override fun onAddStream(stream: MediaStream?) {
                stream?.let {
                    remoteStream = it
                    applyAudioMute(it)
                    it.videoTracks.firstOrNull()?.addSink(videoSink)
                    onRemoteStream?.invoke(it)
                }
            }
            override fun onRemoveStream(stream: MediaStream?) {}
            override fun onDataChannel(channel: DataChannel?) {}
            override fun onRenegotiationNeeded() {}
            override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {
                // Unified Plan: áudio/vídeo chegam por track, não por stream.
                receiver?.track()?.let { track ->
                    if (track.kind() == "audio") {
                        try { track.setEnabled(!audioMuted) } catch (_: Exception) {}
                    } else if (track.kind() == "video") {
                        try { (track as? VideoTrack)?.addSink(videoSink) } catch (_: Exception) {}
                    }
                }
            }
        }) ?: run {
            onFailed?.invoke("Falha ao criar PeerConnection")
            return
        }
        peerConnection = pc

        // WHEP: o offer pede recvonly — o SRS empurra o stream do publicador.
        val recvInit = RtpTransceiver.RtpTransceiverInit()
        pc.addTransceiver(
            org.webrtc.MediaStreamTrack.MediaType.MEDIA_TYPE_VIDEO,
            recvInit,
        )
        pc.addTransceiver(
            org.webrtc.MediaStreamTrack.MediaType.MEDIA_TYPE_AUDIO,
            recvInit,
        )

        val constraints = MediaConstraints().apply {
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
            mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "true"))
        }

        pc.createOffer(object : SdpObserverAdapter() {
            override fun onCreateSuccess(sdp: SessionDescription?) {
                if (sdp == null) { onFailed?.invoke("createOffer: sdp nulo"); return }
                pc.setLocalDescription(object : SdpObserverAdapter() {
                    override fun onSetSuccess() {
                        scope.launch(Dispatchers.IO) { sendOffer(whepUrl, sdp) }
                    }
                    override fun onSetError(err: String) {
                        onFailed?.invoke("setLocalDescription: $err")
                    }
                }, sdp)
            }
            override fun onCreateError(err: String) {
                onFailed?.invoke("createOffer: $err")
            }
        }, constraints)
    }

    private var whepResourceUrl: String? = null

    private fun trickleIce(candidate: IceCandidate) {
        val url = whepResourceUrl ?: return
        scope.launch(Dispatchers.IO) {
            try {
                val body = JSONObject().apply {
                    put("candidate", candidate.sdp)
                    put("sdpMid", candidate.sdpMid)
                    put("sdpMLineIndex", candidate.sdpMLineIndex)
                }.toString()
                val req = Request.Builder()
                    .url(url)
                    .patch(body.toRequestBody("application/trickle-ice-sdpfrag".toMediaType()))
                    .build()
                http.newCall(req).execute().close()
            } catch (e: Exception) {
                Log.w("WhepPlayer", "trickle ICE falhou: ${e.message}")
            }
        }
    }

    private fun sendOffer(whepUrl: String, offer: SessionDescription) {
        try {
            val req = Request.Builder()
                .url(whepUrl)
                .post(offer.description.toRequestBody("application/sdp".toMediaType()))
                .build()
            http.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    scope.launch(Dispatchers.Main) {
                        onFailed?.invoke("WHEP HTTP ${resp.code}")
                    }
                    return
                }
                whepResourceUrl = resp.header("Location")
                val answerSdp = resp.body?.string() ?: run {
                    scope.launch(Dispatchers.Main) { onFailed?.invoke("WHEP sem answer") }
                    return
                }
                val answer = SessionDescription(SessionDescription.Type.ANSWER, answerSdp)
                scope.launch(Dispatchers.Main) {
                    peerConnection?.setRemoteDescription(object : SdpObserverAdapter() {
                        override fun onSetSuccess() {
                            Log.d("WhepPlayer", "Remote description OK — assistindo")
                        }
                        override fun onSetError(err: String) {
                            onFailed?.invoke("setRemoteDescription: $err")
                        }
                    }, answer)
                }
            }
        } catch (e: Exception) {
            scope.launch(Dispatchers.Main) { onFailed?.invoke("WHEP: ${e.message}") }
        }
    }

    fun stop() {
        try {
            remoteStream?.videoTracks?.firstOrNull()?.removeSink(videoSink)
        } catch (_: Exception) {}
        try { peerConnection?.close() } catch (_: Exception) {}
        peerConnection = null
        remoteStream = null
        // DELETE no recurso WHEP encerra a sessão no SRS
        val resourceUrl = whepResourceUrl
        whepResourceUrl = null
        resourceUrl?.let { url ->
            scope.launch(Dispatchers.IO) {
                try {
                    http.newCall(Request.Builder().url(url).delete().build()).execute().close()
                } catch (_: Exception) {}
            }
        }
    }

    fun release() {
        stop()
        try { factory?.dispose() } catch (_: Exception) {}
        factory = null
    }
}

/** Adapter mínimo de SdpObserver — só os callbacks que usamos. */
open class SdpObserverAdapter : SdpObserver {
    override fun onCreateSuccess(sdp: SessionDescription?) {}
    override fun onSetSuccess() {}
    override fun onCreateFailure(err: String?) { onCreateError(err ?: "unknown") }
    override fun onSetFailure(err: String?) { onSetError(err ?: "unknown") }
    open fun onCreateError(err: String) {}
    open fun onSetError(err: String) {}
}
