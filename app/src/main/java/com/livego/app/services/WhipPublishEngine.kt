package com.livego.app.services

import android.content.Context
import android.os.SystemClock
import android.util.Log
import com.livego.app.core.Env
import com.livego.app.data.TokenStore
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import okhttp3.OkHttpClient
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.IceCandidate
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnection
import org.webrtc.PeerConnectionFactory
import org.webrtc.RtpReceiver
import org.webrtc.SdpObserver
import org.webrtc.SessionDescription
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoTrack
import java.util.concurrent.TimeUnit

private const val ICE_GATHER_TIMEOUT = 5000L
private const val ICE_CONNECT_TIMEOUT = 15000L

class WhipPublishEngine(
    private val context: Context,
    private val eglBase: EglBase,
    private val renderer: SurfaceViewRenderer? = null,
    private val httpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build(),
) {
    private var cameraService: NativeCameraService? = null
    private var peerConnection: PeerConnection? = null
    private var whipResource: String? = null
    private var mediaStream: MediaStream? = null
    private var factory: PeerConnectionFactory? = null
    private var facingMode: FacingMode = FacingMode.USER
    private var audioDeviceModule: org.webrtc.audio.AudioDeviceModule? = null
    private val statsHandler = android.os.Handler(android.os.Looper.getMainLooper())
    private var statsRunnable: Runnable? = null

    suspend fun start(
        endpoint: String,
        iceConfig: IceConfig,
        bearerToken: String? = TokenStore.token,
        initialFacing: FacingMode = FacingMode.USER,
    ) {
        Log.d("WhipEngine", "start() endpoint=$endpoint facing=$initialFacing")
        facingMode = initialFacing
        // Inicializa factory.
        try {
            PeerConnectionFactory.initialize(
                PeerConnectionFactory.InitializationOptions.builder(context)
                    .setEnableInternalTracer(false)
                    .createInitializationOptions()
            )
        } catch (_: Exception) { /* já inicializado */ }

        val eglContext = eglBase.eglBaseContext
        val audioAdm = try {
            org.webrtc.audio.JavaAudioDeviceModule.builder(context)
                .setUseHardwareAcousticEchoCanceler(true)
                .setUseHardwareNoiseSuppressor(true)
                .createAudioDeviceModule()
        } catch (e: Exception) {
            Log.w("WhipEngine", "ADM falhou: ${e.message}")
            null
        }
        audioDeviceModule = audioAdm

        val rtcFactory = PeerConnectionFactory.builder()
            .setVideoEncoderFactory(DefaultVideoEncoderFactory(eglContext, true, true))
            .setVideoDecoderFactory(DefaultVideoDecoderFactory(eglContext))
            .apply { if (audioAdm != null) setAudioDeviceModule(audioAdm) }
            .createPeerConnectionFactory()
        factory = rtcFactory

        // Captura.
        val camService = NativeCameraService(context, rtcFactory, eglBase)
        cameraService = camService
        val media = camService.capture(facingMode = initialFacing, renderer = renderer)
        mediaStream = media
        Log.d("WhipEngine", "captura concluida videoTrack=${camService.videoTrack != null} audioTrack=${camService.audioTrack != null}")

        // ICE config.
        val iceServers = mutableListOf<PeerConnection.IceServer>()
        iceConfig.stunUrls.forEach { iceServers += PeerConnection.IceServer.builder(it).createIceServer() }
        iceConfig.turnServers.forEach { t ->
            iceServers += PeerConnection.IceServer.builder(t.urls)
                .setUsername(t.username).setPassword(t.credential).createIceServer()
        }
        val rtcConfig = PeerConnection.RTCConfiguration(iceServers).applySrsDefaults()

        val iceConnected = CompletableDeferred<Unit>()
        val observer = object : PeerConnection.Observer {
            override fun onIceConnectionChange(newState: PeerConnection.IceConnectionState?) {
                Log.d("WhipEngine", "ICE state: $newState")
                when (newState) {
                    PeerConnection.IceConnectionState.CHECKING -> {
                        Log.d("WhipEngine", "ICE CHECKING — aguardando rota UDP/candidatos")
                    }
                    PeerConnection.IceConnectionState.DISCONNECTED -> {
                        Log.w("WhipEngine", "ICE DISCONNECTED — rede instável")
                    }
                    PeerConnection.IceConnectionState.CONNECTED,
                    PeerConnection.IceConnectionState.COMPLETED -> {
                        Log.d("WhipEngine", "ICE conectado — transmissão ativa")
                        iceConnected.complete(Unit)
                    }
                    PeerConnection.IceConnectionState.FAILED,
                    PeerConnection.IceConnectionState.CLOSED -> {
                        Log.e("WhipEngine", "ICE $newState")
                        iceConnected.completeExceptionally(
                            Exception("Conexão WebRTC $newState")
                        )
                    }
                    else -> Unit
                }
            }
            override fun onSignalingChange(state: PeerConnection.SignalingState?) {}
            override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {
                Log.d("WhipEngine", "ICE gathering: $state")
            }
            override fun onIceCandidate(candidate: IceCandidate?) {
                Log.d("WhipEngine", "ICE candidate: ${candidate?.sdp}")
            }
            override fun onAddStream(stream: MediaStream?) {}
            override fun onRemoveStream(stream: MediaStream?) {}
            override fun onDataChannel(dataChannel: org.webrtc.DataChannel?) {}
            override fun onRenegotiationNeeded() {}
            override fun onAddTrack(receiver: RtpReceiver?, mediaStreams: Array<out MediaStream>?) {}
            override fun onIceConnectionReceivingChange(receiving: Boolean) {}
            override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}
        }

        val pc = rtcFactory.createPeerConnection(rtcConfig, observer)
            ?: error("Não foi possível criar PeerConnection")
        peerConnection = pc
        Log.d("WhipEngine", "PeerConnection criado")

        camService.videoTrack?.let { t -> pc.addTrack(t, listOf("livego-stream")); Log.d("WhipEngine", "video track adicionado ao PC") }
        camService.audioTrack?.let { t -> pc.addTrack(t, listOf("livego-stream")); Log.d("WhipEngine", "audio track adicionado ao PC") }
        Log.d("WhipEngine", "senders=${pc.senders.size} (video=${pc.senders.count{it.track()?.kind()=="video"}} audio=${pc.senders.count{it.track()?.kind()=="audio"}})")

        configureSender(pc)

        val offer = createOfferAndWaitForIce(pc)
        Log.d("WhipEngine", "offer criado, sdp length=${offer.description.length}")
        val session = WhipClient(httpClient).publish(endpoint, offer.description, bearerToken)
        whipResource = session.resourceUrl
        Log.d("WhipEngine", "WHIP publicado, resource=${session.resourceUrl} answer length=${session.answerSdp.length}")
        applyAnswer(pc, session.answerSdp)
        Log.d("WhipEngine", "answer aplicada")

        try {
            withTimeout(ICE_CONNECT_TIMEOUT) { iceConnected.await() }
            Log.d("WhipEngine", "ICE conectado — transmissao ativa para SRS")
            startStatsLogging(pc)
        } catch (e: Exception) {
            Log.e("WhipEngine", "ICE timeout: ${e.message}")
            throw Exception("Tempo de conexão ICE excedido")
        }
    }

    private fun startStatsLogging(pc: PeerConnection) {
        val r = object : Runnable {
            override fun run() {
                try {
                    val senders = pc.senders
                    Log.d("WhipEngine", "stats: senders=${senders.size} " + senders.joinToString { s -> "${s.track()?.kind()} enabled=${s.track()?.enabled()}" })
                    pc.getStats { report ->
                        try {
                            report?.statsMap?.values?.forEach { s ->
                                if (s.type == "outbound-rtp") {
                                    val m = s.members
                                    val kind = m["kind"]?.toString() ?: m["mediaType"]?.toString()
                                    val bytes = m["bytesSent"]
                                    val packets = m["packetsSent"]
                                    val frames = m["framesSent"] ?: m["framesEncoded"]
                                    Log.d("WhipEngine", "outbound-rtp $kind bytesSent=$bytes packetsSent=$packets framesSent=$frames")
                                }
                            }
                        } catch (e: Exception) {
                            Log.w("WhipEngine", "stats parse erro: ${e.message}")
                        }
                    }
                } catch (e: Exception) {
                    Log.w("WhipEngine", "stats erro: ${e.message}")
                }
                statsHandler.postDelayed(this, 5000)
            }
        }
        statsRunnable = r
        statsHandler.postDelayed(r, 5000)
    }

    fun stop() {
        statsRunnable?.let { statsHandler.removeCallbacks(it) }
        statsRunnable = null
        try {
            whipResource?.let { url ->
                try {
                    // blocking delete
                    val req = okhttp3.Request.Builder().url(url).delete().build()
                    httpClient.newCall(req).execute().close()
                } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
        whipResource = null
        try { mediaStream?.videoTracks?.forEach { it.dispose() } } catch (_: Exception) {}
        try { mediaStream?.audioTracks?.forEach { it.dispose() } } catch (_: Exception) {}
        try { peerConnection?.close() } catch (_: Exception) {}
        try { peerConnection?.dispose() } catch (_: Exception) {}
        peerConnection = null
        try { cameraService?.stop() } catch (_: Exception) {}
        cameraService = null
        mediaStream = null
        try { audioDeviceModule?.release() } catch (_: Exception) {}
        audioDeviceModule = null
        try { factory?.dispose() } catch (_: Exception) {}
        factory = null
    }

    fun switchCamera(): Boolean {
        val pc = peerConnection ?: return false
        val rtcFactory = factory ?: return false
        val newFacing = if (facingMode == FacingMode.USER) FacingMode.ENVIRONMENT else FacingMode.USER
        return try {
            val oldCamService = cameraService
            val oldVideoTrack = oldCamService?.videoTrack
            val oldAudioTrack = oldCamService?.audioTrack
            // remove preview sink antes de parar
            try { oldVideoTrack?.let { vt -> renderer?.let { r -> vt.removeSink(r) } } } catch (_: Exception) {}
            // para câmera antiga
            oldCamService?.stop()
            val newCamService = NativeCameraService(context, rtcFactory, eglBase)
            cameraService = newCamService
            val newMedia = newCamService.capture(facingMode = newFacing, renderer = renderer)
            val newVideoTrack = newCamService.videoTrack
            val newAudioTrack = newCamService.audioTrack
            // preview sink
            newVideoTrack?.let { vt -> renderer?.let { r -> vt.addSink(r) } }
            // troca track no sender
            val videoSender = pc.senders.firstOrNull { it.track()?.kind() == "video" }
            videoSender?.setTrack(newVideoTrack, false)
            val audioSender = pc.senders.firstOrNull { it.track()?.kind() == "audio" }
            audioSender?.setTrack(newAudioTrack, false)
            mediaStream = newMedia
            facingMode = newFacing
            true
        } catch (e: Exception) {
            Log.e("WhipEngine", "switchCamera falhou: ${e.message}", e)
            false
        }
    }

    private fun configureSender(peerConnection: PeerConnection) {
        peerConnection.senders.forEach { sender ->
            val track = sender.track()
            if (track is VideoTrack) {
                val parameters = sender.parameters
                parameters.encodings.forEach { encoding ->
                    encoding.maxBitrateBps = 2_500_000
                    encoding.maxFramerate = 30
                    encoding.minBitrateBps = 300_000
                    encoding.active = true
                }
                sender.parameters = parameters
            }
        }
    }

    private suspend fun createOfferAndWaitForIce(peerConnection: PeerConnection): SessionDescription =
        suspendCancellableCoroutine { continuation ->
            val constraints = MediaConstraints().apply {
                mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "false"))
                mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveVideo", "false"))
            }
            peerConnection.createOffer(object : SdpObserver {
                override fun onCreateSuccess(offer: SessionDescription) {
                    val bundleOffer = SessionDescription(
                        SessionDescription.Type.OFFER,
                        WebRtcSdp.ensureBundle(offer.description),
                    )
                    peerConnection.setLocalDescription(object : SdpObserver {
                        override fun onSetSuccess() {
                            waitForIceGathering(peerConnection) {
                                val local = peerConnection.localDescription
                                if (local != null) {
                                    continuation.resume(
                                        SessionDescription(
                                            SessionDescription.Type.OFFER,
                                            WebRtcSdp.ensureBundle(local.description),
                                        )
                                    )
                                } else {
                                    continuation.resumeWithException(IllegalStateException("SDP local inexistente"))
                                }
                            }
                        }
                        override fun onSetFailure(error: String) {
                            continuation.resumeWithException(IllegalStateException(error))
                        }
                        override fun onCreateSuccess(ignored: SessionDescription) {}
                        override fun onCreateFailure(error: String) {}
                    }, bundleOffer)
                }
                override fun onCreateFailure(error: String) {
                    continuation.resumeWithException(IllegalStateException(error))
                }
                override fun onSetSuccess() {}
                override fun onSetFailure(error: String) {}
            }, constraints)
        }

    private fun waitForIceGathering(peerConnection: PeerConnection, onComplete: () -> Unit) {
        val deadline = SystemClock.elapsedRealtime() + ICE_GATHER_TIMEOUT
        fun check() {
            val state = peerConnection.iceGatheringState()
            if (state == PeerConnection.IceGatheringState.COMPLETE ||
                SystemClock.elapsedRealtime() >= deadline
            ) {
                onComplete()
            } else {
                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({ check() }, 50)
            }
        }
        check()
    }

    private suspend fun applyAnswer(peerConnection: PeerConnection, answerSdp: String) =
        suspendCancellableCoroutine<Unit> { continuation ->
            val answer = SessionDescription(SessionDescription.Type.ANSWER, answerSdp)
            peerConnection.setRemoteDescription(object : SdpObserver {
                override fun onSetSuccess() { continuation.resume(Unit) }
                override fun onSetFailure(error: String) {
                    continuation.resumeWithException(IllegalStateException(error))
                }
                override fun onCreateSuccess(ignored: SessionDescription) {}
                override fun onCreateFailure(error: String) {}
            }, answer)
        }
}
