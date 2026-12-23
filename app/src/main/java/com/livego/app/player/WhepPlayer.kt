package com.livego.app.player

import android.content.Context
import android.util.Log
import com.livego.app.core.Env
import com.livego.app.data.ApiClient
import com.livego.app.data.TokenStore
import com.livego.app.services.WebRtcSdp
import com.livego.app.services.applySrsDefaults
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.webrtc.*
import java.util.concurrent.TimeUnit

/**
 * WHEP playback — equivalente ao WhepPreloader/getWhepPlayUrl do web.
 * Fluxo: valida acesso → oferta recvonly → aguarda candidates ICE → POST SDP
 * com autenticação/playToken → aplica a answer do SRS.
 */
class WhepPlayer(private val context: Context) {

    private var factory: PeerConnectionFactory? = null
    private var eglBase: EglBase? = null
    @Volatile private var peerConnection: PeerConnection? = null
    private var remoteStream: MediaStream? = null
    private val remoteAudioTracks = java.util.concurrent.CopyOnWriteArrayList<AudioTrack>()
    private val remoteVideoTracks = java.util.concurrent.CopyOnWriteArrayList<VideoTrack>()
    @Volatile private var offerCall: Call? = null

    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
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
        remoteAudioTracks.forEach {
            try { it.setEnabled(!m) } catch (_: Exception) {}
        }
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
        val egl = EglBase.create()
        eglBase = egl
        val eglContext = egl.eglBaseContext
        factory = PeerConnectionFactory.builder()
            .setOptions(options)
            .setVideoEncoderFactory(DefaultVideoEncoderFactory(eglContext, true, true))
            .setVideoDecoderFactory(DefaultVideoDecoderFactory(eglContext))
            .createPeerConnectionFactory()
    }

    fun play(whepUrl: String, streamKey: String? = null) {
        init()
        stop()
        val accessDeferred = streamKey?.takeIf { it.isNotBlank() }?.let { key ->
            scope.async(Dispatchers.IO) {
                try {
                    ApiClient.api.validateStreamAccess(mapOf("streamId" to key, "action" to "play"))
                } catch (e: Exception) {
                    Log.w("WhepPlayer", "Validação de acesso indisponível; tentando WHEP sem playToken", e)
                    null
                }
            }
        }

        val iceServers = Env.defaultStunUrls.map {
            PeerConnection.IceServer.builder(it).createIceServer()
        }
        val rtcConfig = PeerConnection.RTCConfiguration(iceServers).applySrsDefaults()

        lateinit var pc: PeerConnection
        pc = factory!!.createPeerConnection(rtcConfig, object : PeerConnection.Observer {
            override fun onSignalingChange(state: PeerConnection.SignalingState?) {}
            override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {
                Log.d("WhepPlayer", "ICE state: $state")
                when (state) {
                    PeerConnection.IceConnectionState.CHECKING ->
                        Log.d("WhepPlayer", "ICE CHECKING — aguardando rota UDP/candidatos")
                    PeerConnection.IceConnectionState.CONNECTED,
                    PeerConnection.IceConnectionState.COMPLETED ->
                        Log.d("WhepPlayer", "ICE conectado — mídia remota chegando")
                    PeerConnection.IceConnectionState.DISCONNECTED ->
                        Log.w("WhepPlayer", "ICE DISCONNECTED — rede instável")
                    PeerConnection.IceConnectionState.FAILED,
                    PeerConnection.IceConnectionState.CLOSED ->
                        reportFailure("Conexão perdida ($state)", pc)
                    else -> Unit
                }
            }
            override fun onIceConnectionReceivingChange(receiving: Boolean) {}
            override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {
                Log.d("WhepPlayer", "ICE gathering: $state")
            }
            override fun onIceCandidate(candidate: IceCandidate?) {
                Log.d("WhepPlayer", "ICE candidate: ${candidate?.sdp}")
            }
            override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}
            override fun onAddStream(stream: MediaStream?) {
                stream?.let {
                    remoteStream = it
                    applyAudioMute(it)
                    it.videoTracks.firstOrNull()?.addSink(videoSink)
                    scope.launch(Dispatchers.Main) { onRemoteStream?.invoke(it) }
                }
            }
            override fun onRemoveStream(stream: MediaStream?) {}
            override fun onDataChannel(channel: DataChannel?) {}
            override fun onRenegotiationNeeded() {}
            override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {
                receiver?.track()?.let { track ->
                    streams?.firstOrNull()?.let { stream ->
                        remoteStream = stream
                        applyAudioMute(stream)
                        scope.launch(Dispatchers.Main) { onRemoteStream?.invoke(stream) }
                    }
                    if (track.kind() == "audio") {
                        (track as? AudioTrack)?.let { audioTrack ->
                            if (!remoteAudioTracks.contains(audioTrack)) remoteAudioTracks.add(audioTrack)
                            try { audioTrack.setEnabled(!audioMuted) } catch (_: Exception) {}
                        }
                    } else if (track.kind() == "video") {
                        (track as? VideoTrack)?.let { videoTrack ->
                            if (!remoteVideoTracks.contains(videoTrack)) remoteVideoTracks.add(videoTrack)
                            try { videoTrack.addSink(videoSink) } catch (_: Exception) {}
                        }
                    }
                }
            }
        }) ?: run {
            onFailed?.invoke("Falha ao criar PeerConnection")
            return
        }
        peerConnection = pc

        // WHEP é somente recepção; SEND_RECV pode produzir uma SDP incompatível
        // com o papel de player esperado pelo endpoint SRS.
        val recvInit = RtpTransceiver.RtpTransceiverInit(
            RtpTransceiver.RtpTransceiverDirection.RECV_ONLY,
        )
        pc.addTransceiver(
            org.webrtc.MediaStreamTrack.MediaType.MEDIA_TYPE_VIDEO,
            recvInit,
        )
        pc.addTransceiver(
            org.webrtc.MediaStreamTrack.MediaType.MEDIA_TYPE_AUDIO,
            recvInit,
        )

        pc.createOffer(object : SdpObserverAdapter() {
            override fun onCreateSuccess(sdp: SessionDescription?) {
                if (sdp == null) { reportFailure("createOffer: sdp nulo", pc); return }
                val offerSdp = SessionDescription(
                    SessionDescription.Type.OFFER,
                    WebRtcSdp.ensureBundle(sdp.description ?: ""),
                )
                pc.setLocalDescription(object : SdpObserverAdapter() {
                    override fun onSetSuccess() {
                        scope.launch(Dispatchers.IO) {
                            try {
                                val access = accessDeferred?.await()
                                if (peerConnection !== pc) return@launch
                                if (access?.get("allowed") == false) {
                                    val reason = if (access["requiresPayment"] == true) {
                                        "Pagamento de ${access["entryFee"] ?: 0} diamantes necessário para assistir"
                                    } else {
                                        access["reason"]?.toString()
                                            ?: "Sem permissão para assistir esta transmissão"
                                    }
                                    reportFailure(reason, pc)
                                    pc.close()
                                    return@launch
                                }
                                awaitIceGatheringComplete(pc)
                                if (peerConnection !== pc) return@launch
                                val finalSdp = WebRtcSdp.ensureBundle(
                                    pc.localDescription?.description ?: offerSdp.description
                                )
                                val playToken = access?.get("playToken")?.toString().orEmpty()
                                sendOffer(withPlayToken(whepUrl, playToken), finalSdp, pc)
                            } catch (e: Exception) {
                                reportFailure("WHEP: ${e.message ?: "falha na negociação"}", pc)
                            }
                        }
                    }
                    override fun onSetError(err: String) {
                        reportFailure("setLocalDescription: $err", pc)
                    }
                }, offerSdp)
            }
            override fun onCreateError(err: String) {
                reportFailure("createOffer: $err", pc)
            }
        }, MediaConstraints())
    }

    private var whepResourceUrl: String? = null

    private suspend fun awaitIceGatheringComplete(pc: PeerConnection) {
        withTimeoutOrNull(5_000L) {
            while (pc.iceGatheringState() != PeerConnection.IceGatheringState.COMPLETE) {
                delay(50)
            }
        }
    }

    private fun withPlayToken(whepUrl: String, playToken: String): String {
        if (playToken.isBlank()) return whepUrl
        return "$whepUrl&playToken=${java.net.URLEncoder.encode(playToken, "UTF-8")}"
    }

    private fun sendOffer(whepUrl: String, sdp: String, pc: PeerConnection) {
        var call: Call? = null
        try {
            val request = Request.Builder()
                .url(whepUrl)
                .header("Content-Type", "application/sdp")
                .post(sdp.toRequestBody("application/sdp".toMediaType()))
            TokenStore.token?.takeIf { it.isNotBlank() }?.let {
                request.header("Authorization", "Bearer $it")
            }
            val activeCall = http.newCall(request.build())
            call = activeCall
            offerCall = activeCall
            activeCall.execute().use { resp ->
                if (!resp.isSuccessful) {
                    val detail = resp.body?.string()?.takeIf { it.isNotBlank() }
                    reportFailure("WHEP HTTP ${resp.code}${detail?.let { ": $it" }.orEmpty()}", pc)
                    return
                }
                val location = resp.header("Location")
                val resourceUrl = location?.let { resp.request.url.resolve(it)?.toString() }
                if (peerConnection !== pc) {
                    resourceUrl?.let { deleteWhepResource(it) }
                    return
                }
                whepResourceUrl = resourceUrl
                val answerSdp = resp.body?.string() ?: run {
                    reportFailure("WHEP sem answer", pc)
                    return
                }
                val answer = SessionDescription(SessionDescription.Type.ANSWER, answerSdp)
                scope.launch(Dispatchers.Main) {
                    if (peerConnection !== pc) return@launch
                    pc.setRemoteDescription(object : SdpObserverAdapter() {
                        override fun onSetSuccess() {
                            Log.d("WhepPlayer", "Remote description OK — assistindo")
                        }
                        override fun onSetError(err: String) {
                            reportFailure("setRemoteDescription: $err", pc)
                        }
                    }, answer)
                }
            }
        } catch (e: Exception) {
            reportFailure("WHEP: ${e.message}", pc)
        } finally {
            if (offerCall === call) offerCall = null
        }
    }

    private fun deleteWhepResource(url: String) {
        try {
            val request = Request.Builder().url(url)
            TokenStore.token?.takeIf { it.isNotBlank() }?.let {
                request.header("Authorization", "Bearer $it")
            }
            http.newCall(request.delete().build()).execute().close()
        } catch (e: Exception) {
            Log.w("WhepPlayer", "Falha ao encerrar sessão WHEP: ${e.message}")
        }
    }

    private fun reportFailure(message: String, pc: PeerConnection? = null) {
        scope.launch(Dispatchers.Main) {
            if (pc == null || peerConnection === pc) onFailed?.invoke(message)
        }
    }

    fun stop() {
        offerCall?.cancel()
        offerCall = null
        remoteStream?.videoTracks?.forEach {
            try { it.removeSink(videoSink) } catch (_: Exception) {}
        }
        remoteVideoTracks.forEach {
            try { it.removeSink(videoSink) } catch (_: Exception) {}
        }
        try { peerConnection?.close() } catch (_: Exception) {}
        peerConnection = null
        remoteStream = null
        remoteAudioTracks.clear()
        remoteVideoTracks.clear()
        val resourceUrl = whepResourceUrl
        whepResourceUrl = null
        resourceUrl?.let { url ->
            scope.launch(Dispatchers.IO) {
                deleteWhepResource(url)
            }
        }
    }

    fun release() {
        stop()
        try { factory?.dispose() } catch (_: Exception) {}
        factory = null
        try { eglBase?.release() } catch (_: Exception) {}
        eglBase = null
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
