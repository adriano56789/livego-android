package com.livego.app.services

import android.util.Log
import com.livego.app.core.Env
import com.livego.app.player.SdpObserverAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.webrtc.*
import java.util.concurrent.ConcurrentHashMap

// Réplica de services/VoiceAudioService.ts — voz mesh WebRTC por sala.
// Cada par tem um RTCPeerConnection; sinalização via voice_webrtc_offer/
// answer/ice no socket. Mesmos eventos e mesmo fluxo do web.

data class VoiceAudioCallbacks(
    val onRemoteAudio: ((String, List<MediaStreamTrack>) -> Unit)? = null,
    val onRemoteAudioRemoved: ((String) -> Unit)? = null,
    val onSpeakingChange: ((Boolean) -> Unit)? = null,
)

class VoiceAudioService(
    private val scope: CoroutineScope,
    private val factoryProvider: () -> PeerConnectionFactory,
) {
    private var localAudioTrack: AudioTrack? = null
    private val peerConnections = ConcurrentHashMap<String, PeerConnection>()
    private val remoteTracks = ConcurrentHashMap<String, MutableList<MediaStreamTrack>>()
    private var _isMuted = false
    val isMuted get() = _isMuted
    private var roomId = ""
    private var userId = ""
    private var emitFn: ((String, Map<String, Any?>) -> Unit)? = null
    private var onEventFn: ((String, (Map<String, Any?>) -> Unit) -> (() -> Unit))? = null
    private val cleanupFns = mutableListOf<() -> Unit>()
    private var callbacks = VoiceAudioCallbacks()

    fun setCallbacks(cb: VoiceAudioCallbacks) { callbacks = cb }

    /** start — captura mic + registra listeners de sinalização. */
    fun start(
        room: String,
        uid: String,
        emit: (String, Map<String, Any?>) -> Unit,
        onEvent: (String, (Map<String, Any?>) -> Unit) -> (() -> Unit),
        audioTrack: AudioTrack,
    ) {
        roomId = room; userId = uid
        emitFn = emit; onEventFn = onEvent
        localAudioTrack = audioTrack
        _isMuted = false
        setupSignalingListeners()
    }

    private fun createPC(peerId: String): PeerConnection {
        val factory = factoryProvider()
        val iceServers = Env.defaultStunUrls.map {
            PeerConnection.IceServer.builder(it).createIceServer()
        }
        return factory.createPeerConnection(
            PeerConnection.RTCConfiguration(iceServers).applySrsDefaults(),
            object : PeerConnection.Observer {
                override fun onIceCandidate(c: IceCandidate?) {
                    c?.let {
                        emitFn?.invoke("voice_webrtc_ice", mapOf(
                            "roomId" to roomId, "from" to userId, "to" to peerId,
                            "candidate" to it.sdp, "sdpMid" to it.sdpMid, "sdpMLineIndex" to it.sdpMLineIndex,
                        ))
                    }
                }
                override fun onAddTrack(r: RtpReceiver?, s: Array<out MediaStream>?) {
                    r?.track()?.let { track ->
                        remoteTracks.getOrPut(peerId) { mutableListOf() }.add(track)
                        callbacks.onRemoteAudio?.invoke(peerId, remoteTracks[peerId]!!)
                    }
                }
                override fun onSignalingChange(s: PeerConnection.SignalingState?) {}
                override fun onIceConnectionChange(s: PeerConnection.IceConnectionState?) {
                    Log.d("VoiceAudio", "$peerId ICE: $s")
                    when (s) {
                        PeerConnection.IceConnectionState.CHECKING ->
                            Log.d("VoiceAudio", "$peerId ICE CHECKING")
                        PeerConnection.IceConnectionState.CONNECTED,
                        PeerConnection.IceConnectionState.COMPLETED ->
                            Log.d("VoiceAudio", "$peerId ICE conectado")
                        PeerConnection.IceConnectionState.DISCONNECTED ->
                            Log.w("VoiceAudio", "$peerId ICE DISCONNECTED")
                        else -> Unit
                    }
                }
                override fun onIceConnectionReceivingChange(r: Boolean) {}
                override fun onIceGatheringChange(s: PeerConnection.IceGatheringState?) {
                    Log.d("VoiceAudio", "$peerId ICE gathering: $s")
                }
                override fun onIceCandidatesRemoved(c: Array<out IceCandidate>?) {}
                override fun onAddStream(s: MediaStream?) {}
                override fun onRemoveStream(s: MediaStream?) {}
                override fun onDataChannel(c: DataChannel?) {}
                override fun onRenegotiationNeeded() {}
            },
        )!!
    }

    /** connectToPeer — cria offer e envia (mesma regra do web). */
    fun connectToPeer(peerId: String) {
        if (peerId == userId) return
        if (peerConnections.containsKey(peerId)) return
        val local = localAudioTrack ?: return
        val emit = emitFn ?: return

        val pc = createPC(peerId)
        peerConnections[peerId] = pc
        pc.addTrack(local, listOf("local"))

        pc.createOffer(object : SdpObserverAdapter() {
            override fun onCreateSuccess(sdp: SessionDescription?) {
                sdp ?: return
                val bundleOffer = SessionDescription(
                    SessionDescription.Type.OFFER,
                    WebRtcSdp.ensureBundle(sdp.description),
                )
                pc.setLocalDescription(object : SdpObserverAdapter() {
                    override fun onSetSuccess() {
                        emit("voice_webrtc_offer", mapOf(
                            "roomId" to roomId, "from" to userId, "to" to peerId,
                            "sdp" to bundleOffer.description,
                        ))
                    }
                }, bundleOffer)
            }
        }, MediaConstraints())
    }

    fun disconnectFromPeer(peerId: String) {
        peerConnections[peerId]?.close()
        peerConnections.remove(peerId)
        remoteTracks.remove(peerId)?.forEach { it.setEnabled(false) }
        callbacks.onRemoteAudioRemoved?.invoke(peerId)
    }

    private fun setupSignalingListeners() {
        val onEvent = onEventFn ?: return
        cleanupFns += onEvent("voice_webrtc_offer") { data ->
            val from = data["from"]?.toString()
            val to = data["to"]?.toString()
            val sdp = data["sdp"]?.toString()
            if (from != null && sdp != null && (to == userId || to == null)) {
                scope.launch(Dispatchers.Main) { handleOffer(from, sdp) }
            }
        }
        cleanupFns += onEvent("voice_webrtc_answer") { data ->
            val from = data["from"]?.toString()
            val sdp = data["sdp"]?.toString()
            if (from != null && sdp != null) {
                scope.launch(Dispatchers.Main) { handleAnswer(from, sdp) }
            }
        }
        cleanupFns += onEvent("voice_webrtc_ice") { data ->
            val from = data["from"]?.toString()
            val candidate = data["candidate"]?.toString()
            if (from != null && candidate != null) {
                val mid = data["sdpMid"]?.toString()
                val idx = (data["sdpMLineIndex"] as? Number)?.toInt() ?: 0
                peerConnections[from]?.addIceCandidate(IceCandidate(mid, idx, candidate))
            }
        }
    }

    private fun handleOffer(from: String, sdp: String) {
        if (peerConnections.containsKey(from)) return
        val pc = createPC(from)
        peerConnections[from] = pc
        localAudioTrack?.let { pc.addTrack(it, listOf("local")) }
        val offer = SessionDescription(SessionDescription.Type.OFFER, WebRtcSdp.ensureBundle(sdp))
        pc.setRemoteDescription(object : SdpObserverAdapter() {
            override fun onSetSuccess() {
                pc.createAnswer(object : SdpObserverAdapter() {
                    override fun onCreateSuccess(answer: SessionDescription?) {
                        answer ?: return
                        val bundleAnswer = SessionDescription(
                            SessionDescription.Type.ANSWER,
                            WebRtcSdp.ensureBundle(answer.description),
                        )
                        pc.setLocalDescription(object : SdpObserverAdapter() {
                            override fun onSetSuccess() {
                                emitFn?.invoke("voice_webrtc_answer", mapOf(
                                    "roomId" to roomId, "from" to userId, "to" to from,
                                    "sdp" to bundleAnswer.description,
                                ))
                            }
                        }, bundleAnswer)
                    }
                }, MediaConstraints())
            }
        }, offer)
    }

    private fun handleAnswer(from: String, sdp: String) {
        peerConnections[from]?.setRemoteDescription(object : SdpObserverAdapter() {},
            SessionDescription(SessionDescription.Type.ANSWER, sdp))
    }

    fun setMuted(muted: Boolean) {
        _isMuted = muted
        localAudioTrack?.setEnabled(!muted)
    }

    fun stop() {
        peerConnections.values.forEach { it.close() }
        peerConnections.clear()
        remoteTracks.clear()
        localAudioTrack?.dispose()
        localAudioTrack = null
        cleanupFns.forEach { it() }
        cleanupFns.clear()
    }
}
