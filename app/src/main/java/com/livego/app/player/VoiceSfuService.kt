package com.livego.app.player

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.util.Log
import com.livego.app.core.Env
import com.livego.app.services.WebRtcSdp
import com.livego.app.services.applySrsDefaults
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import org.webrtc.*
import org.webrtc.audio.JavaAudioDeviceModule
import java.util.concurrent.TimeUnit
import kotlin.math.sqrt

/**
 * Voz da sala — equivalente ao VoiceSfuService.ts do web:
 *  - Quem está no palco (host + co-hosts): publica o microfone via WHIP
 *    como `stream_voice_{roomId}_{userId}`.
 *  - Todos: reproduz o áudio dos falantes via WHEP (1 PC por speaker).
 *  - JavaAudioDeviceModule cuida de captura (mic) e playback (speaker).
 */
class VoiceSfuService(private val context: Context) {

    interface Callbacks {
        fun onSpeakingChange(speaking: Boolean) {}
        fun onPeerState(peerId: String, state: PeerConnection.IceConnectionState) {}
        fun onError(msg: String) {}
    }

    var callbacks: Callbacks? = null

    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private var scope = CoroutineScope(Dispatchers.Main)
    fun setScope(s: CoroutineScope) { scope = s }

    // ── Estado ────────────────────────────────────────────────────
    private var whipPc: PeerConnection? = null
    private var localAudioTrack: AudioTrack? = null
    private var localAudioSource: AudioSource? = null
    private var streamKey = ""
    private var whipSessionId = ""
    private var whipResourceUrl = ""
    private var muted = false
    private var roomId = ""
    private var userId = ""

    private val whepMap = mutableMapOf<String, PeerConnection>()

    // Detecção de fala local (equivalente ao AnalyserNode do web)
    private var speakingRecord: AudioRecord? = null
    private var speakingJob: kotlinx.coroutines.Job? = null
    @Volatile private var wasSpeaking = false
    @Volatile private var lastFlipAt = 0L

    // ── PeerConnectionFactory compartilhada (com ADM de áudio) ────
    companion object {
        @Volatile private var sharedFactory: PeerConnectionFactory? = null
        @Volatile private var sharedAdm: JavaAudioDeviceModule? = null

        @Synchronized
        fun factory(context: Context): PeerConnectionFactory {
            sharedFactory?.let { return it }
            PeerConnectionFactory.initialize(
                PeerConnectionFactory.InitializationOptions.builder(context)
                    .setEnableInternalTracer(false)
                    .createInitializationOptions()
            )
            val options = PeerConnectionFactory.Options().apply { networkIgnoreMask = 0 }
            val adm = try {
                org.webrtc.audio.JavaAudioDeviceModule.builder(context)
                    .setUseHardwareAcousticEchoCanceler(true)
                    .setUseHardwareNoiseSuppressor(true)
                    .createAudioDeviceModule()
            } catch (e: Exception) {
                Log.w("VoiceSFU", "ADM falhou: ${e.message}")
                null
            }
            sharedAdm = adm
            sharedFactory = PeerConnectionFactory.builder()
                .setOptions(options)
                .apply { if (adm != null) setAudioDeviceModule(adm) }
                .createPeerConnectionFactory()
            return sharedFactory!!
        }
    }

    private fun rtcConfig() = PeerConnection.RTCConfiguration(
        Env.defaultStunUrls.map { PeerConnection.IceServer.builder(it).createIceServer() }
    ).applySrsDefaults()

    private fun observer(tag: String, onRemoteAudio: ((MediaStream) -> Unit)? = null) =
        object : PeerConnection.Observer {
            override fun onSignalingChange(state: PeerConnection.SignalingState?) {}
            override fun onIceConnectionChange(state: PeerConnection.IceConnectionState?) {
                Log.d("VoiceSFU", "$tag ICE state: $state")
                when (state) {
                    PeerConnection.IceConnectionState.CHECKING ->
                        Log.d("VoiceSFU", "$tag ICE CHECKING — aguardando rota UDP/candidatos")
                    PeerConnection.IceConnectionState.DISCONNECTED ->
                        Log.w("VoiceSFU", "$tag ICE DISCONNECTED")
                    PeerConnection.IceConnectionState.CONNECTED,
                    PeerConnection.IceConnectionState.COMPLETED ->
                        Log.d("VoiceSFU", "$tag ICE conectado")
                    else -> Unit
                }
                state?.let { callbacks?.onPeerState(tag, it) }
                if (state == PeerConnection.IceConnectionState.FAILED) {
                    callbacks?.onError("Conexão de voz perdida")
                }
            }
            override fun onIceConnectionReceivingChange(receiving: Boolean) {}
            override fun onIceGatheringChange(state: PeerConnection.IceGatheringState?) {
                Log.d("VoiceSFU", "$tag ICE gathering: $state")
            }
            override fun onIceCandidate(candidate: IceCandidate?) {
                candidate?.let {
                    Log.d("VoiceSFU", "$tag ICE candidate: ${it.sdp}")
                    trickle(tag, it)
                }
            }
            override fun onIceCandidatesRemoved(candidates: Array<out IceCandidate>?) {}
            override fun onAddStream(stream: MediaStream?) {
                stream?.audioTracks?.firstOrNull()?.let { onRemoteAudio?.invoke(stream) }
            }
            override fun onRemoveStream(stream: MediaStream?) {}
            override fun onDataChannel(channel: DataChannel?) {}
            override fun onRenegotiationNeeded() {}
            override fun onAddTrack(receiver: RtpReceiver?, streams: Array<out MediaStream>?) {}
        }

    // ── Start ─────────────────────────────────────────────────────
    /** publish=true → WHIP publica o mic; publish=false → só WHEP dos outros. */
    suspend fun start(roomId: String, userId: String, publish: Boolean) {
        stop()
        this.roomId = roomId
        this.userId = userId
        streamKey = "voice_${roomId}_${userId}"
        configureAudioMode()
        if (publish) {
            try {
                publishMic()
                startSpeakingDetection()
            } catch (e: Exception) {
                Log.e("VoiceSFU", "publish falhou", e)
                callbacks?.onError("Microfone indisponível")
            }
        }
    }

    private fun configureAudioMode() {
        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            am.mode = AudioManager.MODE_IN_COMMUNICATION
            @Suppress("DEPRECATION")
            am.isSpeakerphoneOn = true
        } catch (_: Exception) {}
    }

    // ── WHIP publish ──────────────────────────────────────────────
    private suspend fun publishMic() {
        val f = factory(context)
        val source = f.createAudioSource(MediaConstraints()).also {
            // Perfil de fala: processamento de voz do WebRTC (AEC/NS/AGC via ADM)
        }
        val track = f.createAudioTrack("audio", source)
        localAudioSource = source
        localAudioTrack = track

        val pc = f.createPeerConnection(rtcConfig(), observer("whip"))
            ?: throw IllegalStateException("PeerConnection nula")
        whipPc = pc
        pc.addTrack(track, listOf("stream"))

        // Offer → espera ICE gathering → POST WHIP (com retry p/ RtcStreamBusy)
        val offer = createOffer(pc)
        val bundleOffer = SessionDescription(
            SessionDescription.Type.OFFER,
            WebRtcSdp.ensureBundle(offer.description),
        )
        pc.setLocalDescription(SimpleSdpObserver(), bundleOffer)
        waitIceGathering(pc)

        val localSdp = WebRtcSdp.ensureBundle(pc.localDescription?.description ?: offer.description)
        val munged = WebRtcSdp.ensureBundle(mungeSpeechSdp(localSdp))
        val whipUrl = com.livego.app.core.Env.whipPublishUrl(streamKey)

        var lastErr: Exception? = null
        for (attempt in 1..4) {
            try {
                val result = postWhip(whipUrl, munged)
                pc.setRemoteDescription(SimpleSdpObserver(),
                    SessionDescription(SessionDescription.Type.ANSWER, result.sdp))
                whipSessionId = result.sessionId
                whipResourceUrl = result.resourceUrl
                // Não loga a chave da transmissão (CWE-532): só tentativa.
                Log.d("VoiceSFU", "WHIP publicado tentativa=$attempt")
                return
            } catch (e: Exception) {
                lastErr = e
                val busy = Regex("502|busy|timeout", RegexOption.IGNORE_CASE)
                    .containsMatchIn(e.message ?: "")
                Log.w("VoiceSFU", "WHIP tentativa $attempt falhou: ${e.message}")
                if (!busy || attempt == 4) break
                delay(1200L * attempt)
            }
        }
        throw lastErr ?: Exception("WHIP falhou")
    }

    private suspend fun createOffer(
        pc: PeerConnection,
        constraints: MediaConstraints = MediaConstraints(),
    ): SessionDescription {
        return kotlinx.coroutines.suspendCancellableCoroutine { cont ->
            pc.createOffer(object : SdpObserverAdapter() {
                override fun onCreateSuccess(sdp: SessionDescription?) {
                    if (sdp != null) cont.resume(sdp)
                    else cont.resumeWith(Result.failure(Exception("createOffer nulo")))
                }
                override fun onCreateError(err: String) {
                    cont.resumeWith(Result.failure(Exception(err)))
                }
            }, constraints)
        }
    }

    private suspend fun waitIceGathering(pc: PeerConnection, timeoutMs: Long = 4000) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline) {
            if (pc.iceGatheringState() == PeerConnection.IceGatheringState.COMPLETE) return
            delay(100)
        }
    }

    /** Perfil de fala Opus — igual ao mungeSpeechSdp do web. */
    private fun mungeSpeechSdp(sdp: String): String {
        return try {
            val rtpmap = Regex("a=rtpmap:(\\d+)\\s+opus/48000", RegexOption.IGNORE_CASE)
                .find(sdp) ?: return sdp
            val pt = rtpmap.groupValues[1]
            val params = "maxaveragebitrate=40000;usedtx=1;stereo=0;sprop-stereo=0"
            val fmtpRe = Regex("a=fmtp:$pt([^\\r\\n]*)", RegexOption.IGNORE_CASE)
            val m = fmtpRe.find(sdp)
            if (m != null) {
                var line = m.value
                for (p in params.split(";")) {
                    val key = p.substringBefore("=")
                    if (!line.contains("$key=")) line += ";$p"
                }
                sdp.replace(fmtpRe, line)
            } else {
                val rtpmapRe = Regex("(a=rtpmap:$pt[^\\r\\n]*\\r?\\n)", RegexOption.IGNORE_CASE)
                sdp.replace(rtpmapRe, "$1a=fmtp:$pt $params\r\n")
            }
        } catch (_: Exception) { sdp }
    }

    private data class WhipResult(val code: Int, val sdp: String, val sessionId: String, val resourceUrl: String)

    private suspend fun postWhip(url: String, sdp: String): WhipResult = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(url)
            .post(sdp.toRequestBody("application/sdp".toMediaType()))
            .build()
        http.newCall(req).execute().use { resp ->
            val body = resp.body?.string() ?: ""
            if (!resp.isSuccessful) {
                throw Exception("WHIP HTTP ${resp.code}: ${body.take(200)}")
            }
            var sessionId = ""
            var resourceUrl = ""
            resp.header("Location")?.let { loc ->
                // Location do SRS: "/rtc/v1/whip/?action=delete&...&session=..."
                // → recurso público é /api/rtc/v1/whip/?action=delete&...
                resourceUrl = if (loc.startsWith("http")) loc
                    else com.livego.app.core.Env.API_BASE_URL +
                        if (loc.startsWith("/api")) loc else "/api" + loc
                sessionId = Regex("[?&]session=([^&]+)").find(loc)
                    ?.groupValues?.get(1) ?: ""
                if (sessionId.isEmpty()) {
                    sessionId = loc.substringAfterLast('/')
                }
            }
            WhipResult(resp.code, body, sessionId, resourceUrl)
        }
    }

    // ── WHEP play (um PC por falante) ─────────────────────────────
    fun play(peerId: String) {
        if (whepMap.containsKey(peerId)) return
        scope.launch {
            try {
                val f = factory(context)
                val pc = f.createPeerConnection(rtcConfig(), observer(peerId))
                    ?: throw IllegalStateException("PeerConnection nula")
                whepMap[peerId] = pc

                // WHEP: offer recvonly — o SRS empurra o áudio do publicador.
                pc.addTransceiver(
                    org.webrtc.MediaStreamTrack.MediaType.MEDIA_TYPE_AUDIO,
                    RtpTransceiver.RtpTransceiverInit(
                        RtpTransceiver.RtpTransceiverDirection.RECV_ONLY
                    ),
                )

                val offer = createOffer(pc, MediaConstraints().apply {
                    mandatory.add(MediaConstraints.KeyValuePair("OfferToReceiveAudio", "true"))
                })
                val bundleOffer = SessionDescription(
                    SessionDescription.Type.OFFER,
                    WebRtcSdp.ensureBundle(offer.description),
                )
                pc.setLocalDescription(SimpleSdpObserver(), bundleOffer)
                waitIceGathering(pc)

                val url = com.livego.app.core.Env.whepPlayUrl("voice_${roomId}_$peerId")
                val sdp = WebRtcSdp.ensureBundle(pc.localDescription?.description ?: offer.description)
                val result = postWhep(url, sdp)
                result.resourceUrl?.let { whepResourceMap[peerId] = it }
                pc.setRemoteDescription(SimpleSdpObserver(),
                    SessionDescription(SessionDescription.Type.ANSWER, result.sdp))
                Log.d("VoiceSFU", "WHEP play $peerId OK")
            } catch (e: Exception) {
                Log.w("VoiceSFU", "WHEP $peerId falhou: ${e.message}")
                whepMap.remove(peerId)?.close()
            }
        }
    }

    fun stopPeer(peerId: String) {
        whepResourceMap.remove(peerId)
        whepMap.remove(peerId)?.close()
    }

    private data class WhepResult(val sdp: String, val resourceUrl: String?)

    private suspend fun postWhep(url: String, sdp: String): WhepResult = withContext(Dispatchers.IO) {
        val req = Request.Builder()
            .url(url)
            .post(sdp.toRequestBody("application/sdp".toMediaType()))
            .build()
        http.newCall(req).execute().use { resp ->
            val body = resp.body?.string() ?: ""
            if (!resp.isSuccessful) throw Exception("WHEP HTTP ${resp.code}")
            var resourceUrl: String? = null
            resp.header("Location")?.let { loc ->
                resourceUrl = if (loc.startsWith("http")) loc
                    else com.livego.app.core.Env.API_BASE_URL +
                        if (loc.startsWith("/api")) loc else "/api" + loc
            }
            WhepResult(body, resourceUrl)
        }
    }

    // ── Trickle ICE (PATCH no recurso WHIP/WHEP) ──────────────────
    private val whepResourceMap = mutableMapOf<String, String>()

    private fun trickle(tag: String, candidate: IceCandidate) {
        val url = if (tag == "whip") whipResourceUrl.ifEmpty { null }
            else whepResourceMap[tag]
        if (url.isNullOrEmpty()) return
        scope.launch(Dispatchers.IO) {
            try {
                val body = JSONObject().apply {
                    put("candidate", candidate.sdp)
                    put("sdpMid", candidate.sdpMid ?: JSONObject.NULL)
                    put("sdpMLineIndex", candidate.sdpMLineIndex)
                }.toString()
                val req = Request.Builder()
                    .url(url)
                    .patch(body.toRequestBody("application/trickle-ice-sdpfrag".toMediaType()))
                    .build()
                http.newCall(req).execute().close()
            } catch (e: Exception) {
                Log.w("VoiceSFU", "trickle $tag falhou: ${e.message}")
            }
        }
    }

    // ── Mute / speaking ───────────────────────────────────────────
    fun setMuted(m: Boolean) {
        muted = m
        try { localAudioTrack?.setEnabled(!m) } catch (_: Exception) {}
        if (m) {
            wasSpeaking = false
            callbacks?.onSpeakingChange(false)
        }
    }

    fun isMuted() = muted

    private fun startSpeakingDetection() {
        speakingJob?.cancel()
        speakingJob = scope.launch(Dispatchers.IO) {
            val sampleRate = 16000
            val bufSize = AudioRecord.getMinBufferSize(
                sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
            val rec = try {
                if (Build.VERSION.SDK_INT >= 31) {
                    val format = AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .build()
                    AudioRecord.Builder()
                        .setAudioFormat(format)
                        .setBufferSizeInBytes(bufSize * 2)
                        .setAudioSource(MediaRecorder.AudioSource.VOICE_COMMUNICATION)
                        .build()
                } else {
                    @Suppress("DEPRECATION")
                    AudioRecord(MediaRecorder.AudioSource.VOICE_COMMUNICATION,
                        sampleRate, AudioFormat.CHANNEL_IN_MONO,
                        AudioFormat.ENCODING_PCM_16BIT, bufSize * 2)
                }
            } catch (e: Exception) {
                Log.w("VoiceSFU", "AudioRecord falhou: ${e.message}")
                null
            } ?: return@launch

            try {
                rec.startRecording()
                speakingRecord = rec
                val buf = ShortArray(bufSize)
                while (isActive) {
                    val n = rec.read(buf, 0, buf.size)
                    if (n <= 0) { delay(200); continue }
                    var sum = 0.0
                    for (i in 0 until n) sum += buf[i] * buf[i]
                    val rms = sqrt(sum / n)
                    // Histérese igual ao web: liga >18, desliga <10, 500ms hold
                    val speaking = if (wasSpeaking) rms > 10 else rms > 18
                    val now = System.currentTimeMillis()
                    if (speaking != wasSpeaking && now - lastFlipAt >= 500) {
                        wasSpeaking = speaking
                        lastFlipAt = now
                        withContext(Dispatchers.Main) {
                            callbacks?.onSpeakingChange(speaking)
                        }
                    }
                }
            } catch (_: Exception) {
            } finally {
                try { rec.stop() } catch (_: Exception) {}
                try { rec.release() } catch (_: Exception) {}
            }
        }
    }

    // ── Stop / cleanup ────────────────────────────────────────────
    fun stop() {
        speakingJob?.cancel()
        speakingJob = null
        speakingRecord?.let {
            try { it.stop() } catch (_: Exception) {}
            try { it.release() } catch (_: Exception) {}
        }
        speakingRecord = null
        wasSpeaking = false

        // WHEP plays
        whepMap.values.forEach { try { it.close() } catch (_: Exception) {} }
        whepMap.clear()

        // WHIP publish — DELETE no resource (encerra a sessão no SRS)
        val pc = whipPc
        whipPc = null
        localAudioTrack?.dispose()
        localAudioTrack = null
        localAudioSource?.dispose()
        localAudioSource = null
        try { pc?.close() } catch (_: Exception) {}

        val resUrl = whipResourceUrl
        whipResourceUrl = ""
        val sid = whipSessionId
        whipSessionId = ""
        scope.launch(Dispatchers.IO) {
            try {
                val url = resUrl.ifBlank {
                    "${com.livego.app.core.Env.SRS_RTC_BASE_URL}/rtc/v1/whip/?action=delete&session=${java.net.URLEncoder.encode(sid, "UTF-8")}"
                }
                http.newCall(Request.Builder().url(url).delete().build()).execute().close()
            } catch (_: Exception) {}
        }
        try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            am.mode = AudioManager.MODE_NORMAL
            @Suppress("DEPRECATION")
            am.isSpeakerphoneOn = false
        } catch (_: Exception) {}
    }
}

/** SdpObserver mínimo para setLocal/RemoteDescription. */
private class SimpleSdpObserver : SdpObserver {
    override fun onCreateSuccess(sdp: SessionDescription?) {}
    override fun onSetSuccess() {}
    override fun onCreateFailure(err: String?) {}
    override fun onSetFailure(err: String?) {}
}
