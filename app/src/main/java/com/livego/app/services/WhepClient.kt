package com.livego.app.services

import android.content.Context
import android.util.Log
import com.livego.app.core.Env
import com.livego.app.data.ApiClient
import com.livego.app.player.SdpObserverAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.webrtc.*
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// Réplica de services/WhepClient.ts — WHEP play oficial do SRS.
// Fluxo idêntico: addTransceiver recvonly → offer → POST SDP → 200/201 →
// setRemoteDescription. validate-access em PARALELO com a montagem do SDP
// (regra do web: melhor esforço — só bloqueia se allowed===false).

data class WhepResult(
    val pc: PeerConnection,
    val factory: PeerConnectionFactory,
    val tracks: List<MediaStreamTrack>,
)

object WhepClient {
    private var sharedFactory: PeerConnectionFactory? = null

    @Synchronized
    fun ensureFactory(context: Context) {
        if (sharedFactory != null) return
        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions.builder(context)
                .setEnableInternalTracer(false)
                .createInitializationOptions()
        )
        sharedFactory = PeerConnectionFactory.builder()
            .setOptions(PeerConnectionFactory.Options())
            .createPeerConnectionFactory()
    }

    fun factory(): PeerConnectionFactory =
        sharedFactory ?: throw Exception("WhepClient.ensureFactory(context) antes de connect")

    /**
     * connect — negotiate WHEP. `validateAccess` é injetado para manter a
     * mesma regra do web (melhor esforço: só bloqueia allowed===false).
     */
    suspend fun connect(
        context: Context,
        streamKey: String,
        validateAccess: suspend (String) -> Map<String, Any?>?,
        layer: Int? = null,
    ): WhepResult = withContext(Dispatchers.Main) {
        ensureFactory(context)
        val factory = sharedFactory!!

        val iceServers = Env.defaultStunUrls.map {
            PeerConnection.IceServer.builder(it).createIceServer()
        }
        val receivedTracks = mutableListOf<MediaStreamTrack>()
        val pc = factory.createPeerConnection(
            PeerConnection.RTCConfiguration(iceServers).apply {
                sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
                continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
            },
            object : PeerConnection.Observer {
                override fun onIceConnectionChange(s: PeerConnection.IceConnectionState?) {
                    Log.d("WhepClient", "ICE: $s")
                }
                override fun onIceCandidate(c: IceCandidate?) { trickleIce(c) }
                override fun onAddTrack(r: RtpReceiver?, s: Array<out MediaStream>?) {
                    r?.track()?.let { track -> receivedTracks += track }
                }
                override fun onSignalingChange(s: PeerConnection.SignalingState?) {}
                override fun onIceConnectionReceivingChange(r: Boolean) {}
                override fun onIceGatheringChange(s: PeerConnection.IceGatheringState?) {}
                override fun onIceCandidatesRemoved(c: Array<out IceCandidate>?) {}
                override fun onAddStream(s: MediaStream?) {}
                override fun onRemoveStream(s: MediaStream?) {}
                override fun onDataChannel(c: DataChannel?) {}
                override fun onRenegotiationNeeded() {}
            },
        ) ?: throw Exception("Falha ao criar PeerConnection")

        pc.addTransceiver(
            org.webrtc.MediaStreamTrack.MediaType.MEDIA_TYPE_VIDEO,
            RtpTransceiver.RtpTransceiverInit(RtpTransceiver.RtpTransceiverDirection.RECV_ONLY),
        )
        pc.addTransceiver(
            org.webrtc.MediaStreamTrack.MediaType.MEDIA_TYPE_AUDIO,
            RtpTransceiver.RtpTransceiverInit(RtpTransceiver.RtpTransceiverDirection.RECV_ONLY),
        )

        // validate-access em PARALELO com SDP (regra do web)
        val accessDeferred = async(Dispatchers.IO) {
            try { validateAccess(streamKey) } catch (e: Exception) { null }
        }

        val offer = suspendCancellableCoroutine<SessionDescription> { cont ->
            pc.createOffer(object : SdpObserverAdapter() {
                override fun onCreateSuccess(sdp: SessionDescription?) {
                    if (sdp != null) cont.resume(sdp) else cont.resumeWithException(Exception("createOffer nulo"))
                }
                override fun onCreateError(err: String) { cont.resumeWithException(Exception(err)) }
            }, MediaConstraints())
        }

        // Modify SDP to prefer H.264 and remove VP9
        val modifiedOffer = preferCodecs(offer.description)
        suspendCancellableCoroutine<Unit> { cont ->
            pc.setLocalDescription(object : SdpObserverAdapter() {
                override fun onSetSuccess() { cont.resume(Unit) }
                override fun onSetError(err: String) { cont.resumeWithException(Exception(err)) }
            }, SessionDescription(SessionDescription.Type.OFFER, modifiedOffer))
        }

        val access = accessDeferred.await()
        // 🛡️ melhor esforço — só bloqueia se backend responder allowed===false
        if (access?.get("allowed") == false) {
            val requiresPayment = access["requiresPayment"] as? Boolean ?: false
            val reason = if (requiresPayment)
                "Pagamento de ${access["entryFee"] ?: 0} diamantes necessário para assistir"
            else access["reason"]?.toString() ?: "Sem permissão para assistir esta transmissão"
            pc.close()
            throw Exception(reason)
        }
        val playToken = access?.get("playToken")?.toString() ?: ""

        val url = buildWhepUrl(streamKey, layer) + "&playToken=$playToken"
        val answerSdp = postWhep(url, offer)
        val answer = SessionDescription(SessionDescription.Type.ANSWER, answerSdp)
        suspendCancellableCoroutine<Unit> { cont ->
            pc.setRemoteDescription(object : SdpObserverAdapter() {
                override fun onSetSuccess() { cont.resume(Unit) }
                override fun onSetError(err: String) { cont.resumeWithException(Exception(err)) }
            }, answer)
        }

        WhepResult(pc, sharedFactory!!, receivedTracks.toList())
    }

    private var whepResourceUrl: String? = null

    private fun trickleIce(candidate: IceCandidate?) {
        val c = candidate ?: return
        val url = whepResourceUrl ?: return
        kotlinx.coroutines.GlobalScope.launch(Dispatchers.IO) { // lint: GlobalScope intencional — trickle ICE fire-and-forget
            try {
                val body = org.json.JSONObject().apply {
                    put("candidate", c.sdp); put("sdpMid", c.sdpMid); put("sdpMLineIndex", c.sdpMLineIndex)
                }.toString()
                val http = OkHttpClient()
                http.newCall(Request.Builder().url(url)
                    .patch(body.toRequestBody("application/trickle-ice-sdpfrag".toMediaType())).build()
                ).execute().close()
            } catch (_: Exception) {}
        }
    }

    private fun postWhep(url: String, offer: SessionDescription): String {
        val http = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS).readTimeout(20, TimeUnit.SECONDS).build()
        val reqBuilder = Request.Builder().url(url)
            .post(offer.description.toRequestBody("application/sdp".toMediaType()))
        com.livego.app.data.TokenStore.token?.takeIf { it.isNotBlank() }?.let {
            reqBuilder.header("Authorization", "Bearer $it")
        }
        val req = reqBuilder.build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) {
                throw Exception("WHEP play failed: ${resp.body?.string() ?: "HTTP ${resp.code}"}")
            }
            whepResourceUrl = resp.header("Location")
            return resp.body?.string() ?: throw Exception("WHEP sem answer")
        }
    }

    private fun buildWhepUrl(streamKey: String, layer: Int?): String {
        val normalized = if (streamKey.startsWith("stream_")) streamKey else "stream_$streamKey"
        val base = "${com.livego.app.core.Env.API_BASE_URL}/api/rtc/v1/whep/?app=live&stream=" +
            java.net.URLEncoder.encode(normalized, "UTF-8")
        return if (layer != null) "$base&layer=$layer" else base
    }

    /** Encerrar sessão WHEP (DELETE no resource). */
    fun close(result: WhepResult) {
        try { result.pc.close() } catch (_: Exception) {}
        whepResourceUrl?.let { url ->
            try {
                OkHttpClient().newCall(Request.Builder().url(url).delete().build()).execute().close()
            } catch (_: Exception) {}
        }
        whepResourceUrl = null
    }

    /**
     * Prefer H.264 over VP8 in SDP and remove VP9 for compatibility with SRS.
     * Reorders video codecs in the SDP m=video line to put H.264 first.
     */
    private fun preferCodecs(sdp: String): String {
        val lines = sdp.split("\n").toMutableList()
        val mLineIndex = lines.indexOfFirst { it.startsWith("m=video") }
        if (mLineIndex == -1) return sdp

        val mLine = lines[mLineIndex]
        val parts = mLine.split(" ")
        val port = parts[1]
        val proto = parts[2]
        val codecs = parts.drop(3)

        // Get codec payloads from rtpmap lines
        val rtpMapLines = lines.filter { it.startsWith("a=rtpmap:") }
        val codecMap = mutableMapOf<String, String>()
        for (line in rtpMapLines) {
            val payload = line.substringAfter("a=rtpmap:").substringBefore(" ")
            val name = line.substringAfter(" ").substringBefore("/").uppercase()
            codecMap[payload] = name
        }

        // Reorder codecs: H.264 first, then VP8, then others (sem VP9)
        val reorderedCodecs = mutableListOf<String>()

        // Add H264 first
        val h264Payloads = codecMap.entries.filter { it.value == "H264" }.map { it.key }
        for (payload in h264Payloads) {
            if (!reorderedCodecs.contains(payload)) {
                reorderedCodecs.add(payload)
            }
        }

        // VP9 removido: incompatível com o SRS e causava tela preta.
        val vp9Payloads = codecMap.entries.filter { it.value == "VP9" }.map { it.key }.toSet()
        val vp9RtxPayloads = codecMap.entries.filter { it.value == "RTX" }.map { it.key }.filter { p ->
            lines.any { it.startsWith("a=fmtp:$p ") && vp9Payloads.any { vp -> it.contains("apt=$vp") } }
        }.toSet()
        val banned = vp9Payloads + vp9RtxPayloads

        // Add VP8 as fallback
        val vp8Payload = codecMap.entries.find { it.value == "VP8" }?.key
        if (vp8Payload != null && vp8Payload !in banned && !reorderedCodecs.contains(vp8Payload)) reorderedCodecs.add(vp8Payload)

        // Add remaining codecs (exceto VP9/RTX do VP9)
        for (codec in codecs) {
            if (codec in banned) continue
            if (!reorderedCodecs.contains(codec)) {
                reorderedCodecs.add(codec)
            }
        }
        reorderedCodecs.removeAll { it in banned }
        if (banned.isNotEmpty()) {
            lines.removeAll { line ->
                val p = when {
                    line.startsWith("a=rtpmap:") -> line.substringAfter("a=rtpmap:").substringBefore(" ")
                    line.startsWith("a=fmtp:") -> line.substringAfter("a=fmtp:").substringBefore(" ")
                    line.startsWith("a=rtcp-fb:") -> line.substringAfter("a=rtcp-fb:").substringBefore(" ")
                    else -> ""
                }
                p.isNotEmpty() && p in banned
            }
        }

        // Rebuild m= line
        lines[mLineIndex] = "m=video $port $proto ${reorderedCodecs.size} ${reorderedCodecs.joinToString(" ")}"

        return lines.joinToString("\n")
    }
}
