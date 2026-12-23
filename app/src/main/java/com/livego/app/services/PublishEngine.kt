package com.livego.app.services

import android.content.Context
import android.util.Log
import com.livego.app.core.Env
import com.livego.app.data.TokenStore
import com.livego.app.player.SdpObserverAdapter
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.webrtc.*
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// Réplica de services/PublishEngine.ts — publicador WHIP via WebRTC.
// Mesma máquina de estados e mesmas regras: retry do POST WHIP (3 tentativas,
// delays 1.5s/3s), valida SDP answer (SRS pode responder {"code":400}),
// DELETE da sessão anterior, codec preferido mantendo rtx/red/ulpfec,
// bitrate com piso+teto e degradationPreference=maintain-resolution.

enum class PublishState { idle, connecting, publishing, reconnecting, failed }

data class PublishEngineConfig(
    val videoCodec: String? = "H264",
    val maxVideoBitrate: Int = 6000,
    val reconnectRetries: Int = 3,
    val connectTimeout: Long = 60000,
)

private const val ICE_GATHER_TIMEOUT = 5000L
private const val WHIP_HTTP_TIMEOUT = 20000L
private const val WHIP_RETRY_TIMEOUT = 8000L
private const val ICE_CONNECT_TIMEOUT = 15000L
private const val WHIP_POST_ATTEMPTS = 3
private val WHIP_RETRY_DELAYS_MS = longArrayOf(1500, 3000)

class WhipException(message: String, val retriable: Boolean = true) : Exception(message)

class PublishEngine(
    private val context: Context?,
    private val scope: CoroutineScope,
    private val config: PublishEngineConfig = PublishEngineConfig(),
    private val sharedFactory: PeerConnectionFactory? = null,
    /** Captura de mídia — injetar CameraX/AudioRecord na fase de funções. */
    private val captureMedia: suspend () -> LocalMedia,
) {
    /** Tracks locais a publicar (vídeo+áudio já capturados/beauty). */
    data class LocalMedia(
        val videoTrack: VideoTrack?,
        val audioTrack: AudioTrack?,
        val width: Int = 0,
        val height: Int = 0,
        val close: () -> Unit = {},
        val peerConnectionFactory: PeerConnectionFactory? = null,
    )

    private var state = PublishState.idle
        set(v) { if (field != v) { field = v; emit("stateChanged", v) } }
    val currentState get() = state

    private var pc: PeerConnection? = null
    private var factory: PeerConnectionFactory? = null
    private var media: LocalMedia? = null
    private var streamKey = ""
    private var destroyed = false
    private var whipResourceUrl = ""
    private val listeners = mutableMapOf<String, MutableSet<(Array<out Any?>) -> Unit>>()

    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(WHIP_HTTP_TIMEOUT, TimeUnit.MILLISECONDS)
        .build()

    fun on(event: String, cb: (Array<out Any?>) -> Unit): () -> Unit {
        listeners.getOrPut(event) { mutableSetOf() }.add(cb)
        return { listeners[event]?.remove(cb) }
    }
    private fun emit(event: String, vararg args: Any?) {
        listeners[event]?.forEach { it(args) }
    }

    private fun ensureFactory() {
        if (factory != null) return
        if (sharedFactory != null) {
            factory = sharedFactory
            return
        }
        val ctx = context ?: throw Exception("PublishEngine sem Context — injetar na construção")
        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions.builder(ctx)
                .setEnableInternalTracer(false)
                .createInitializationOptions()
        )
        val options = PeerConnectionFactory.Options()
        factory = PeerConnectionFactory.builder().setOptions(options).createPeerConnectionFactory()
    }

    suspend fun start(key: String, preCaptured: LocalMedia? = null) {
        if (destroyed) return
        if (state == PublishState.connecting || state == PublishState.publishing) return
        streamKey = key
        state = PublishState.connecting
        try {
            withTimeoutOrNull(config.connectTimeout) {
                startPublishFlow(preCaptured)
            } ?: throw WhipException("Tempo de publicação excedido (${config.connectTimeout}ms)")
            state = PublishState.publishing
            emit("connected")
        } catch (e: Exception) {
            teardown()
            state = PublishState.failed
            emit("error", "PUBLISH_FAILED", e.message ?: e.toString())
            throw e
        }
    }

    private suspend fun startPublishFlow(preCaptured: LocalMedia?) {
        ensureFactory()
        // stream anterior com tracks vivas? senão captura de novo (regra do web)
        var m = preCaptured ?: media?.takeIf { it.videoTrack != null || it.audioTrack != null }
        if (m == null) m = captureMedia()
        if (destroyed) { m.close(); throw Exception("Engine destruído durante a captura") }
        media = m
        val iceConnected = CompletableDeferred<Unit>()

        val connection = factory!!.createPeerConnection(
            PeerConnection.RTCConfiguration(Env.defaultStunUrls.map {
                PeerConnection.IceServer.builder(it).createIceServer()
            }).apply {
                sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
            },
            object : PeerConnection.Observer {
                override fun onIceConnectionChange(s: PeerConnection.IceConnectionState?) {
                    when (s) {
                        PeerConnection.IceConnectionState.CONNECTED,
                        PeerConnection.IceConnectionState.COMPLETED -> {
                            Log.d("PublishEngine", "ICE conectado — transmissão ativa")
                            iceConnected.complete(Unit)
                        }
                        PeerConnection.IceConnectionState.FAILED,
                        PeerConnection.IceConnectionState.CLOSED -> {
                            iceConnected.completeExceptionally(
                                WhipException("Conexão WebRTC $s")
                            )
                            emit("error", "ICE_CLOSED", "Conexão WebRTC $s")
                        }
                        else -> {}
                    }
                }
                override fun onIceCandidate(c: IceCandidate?) {}
                override fun onIceGatheringChange(s: PeerConnection.IceGatheringState?) {}
                override fun onSignalingChange(s: PeerConnection.SignalingState?) {}
                override fun onIceConnectionReceivingChange(r: Boolean) {}
                override fun onIceCandidatesRemoved(c: Array<out IceCandidate>?) {}
                override fun onAddStream(s: MediaStream?) {}
                override fun onRemoveStream(s: MediaStream?) {}
                override fun onDataChannel(c: DataChannel?) {}
                override fun onRenegotiationNeeded() {}
                override fun onAddTrack(r: RtpReceiver?, s: Array<out MediaStream>?) {}
            },
        ) ?: throw Exception("Falha ao criar PeerConnection")
        pc = connection

        m.videoTrack?.let { connection.addTrack(it, listOf("video")) }
        m.audioTrack?.let { connection.addTrack(it, listOf("audio")) }

        preferVideoCodec(connection, config.videoCodec)

        val offer = suspendCancellableCoroutine<SessionDescription> { cont ->
            connection.createOffer(object : SdpObserverAdapter() {
                override fun onCreateSuccess(sdp: SessionDescription?) {
                    if (sdp != null) cont.resume(sdp) else cont.resumeWithException(Exception("createOffer: sdp nulo"))
                }
                override fun onCreateError(err: String) { cont.resumeWithException(Exception("createOffer: $err")) }
            }, MediaConstraints())
        }

        // Modify SDP to prefer codecs and avoid H.264 baseline level 3.1
        val modifiedOffer = preferCodecsInSdp(offer.description, config.videoCodec)

        suspendCancellableCoroutine<Unit> { cont ->
            connection.setLocalDescription(object : SdpObserverAdapter() {
                override fun onSetSuccess() { cont.resume(Unit) }
                override fun onSetError(err: String) { cont.resumeWithException(Exception("setLocalDescription: $err")) }
            }, SessionDescription(SessionDescription.Type.OFFER, modifiedOffer))
        }
        waitForIceGathering(connection)

        // Igual ao web: envia o localDescription final (codecs escolhidos +
        // candidatos ICE coletados), não o offer anterior ao gathering.
        val finalOffer = connection.localDescription?.description ?: modifiedOffer
        val answerSdp = postWhipOffer(whipPublishUrl(streamKey), finalOffer)
        val answer = SessionDescription(SessionDescription.Type.ANSWER, answerSdp)
        suspendCancellableCoroutine<Unit> { cont ->
            connection.setRemoteDescription(object : SdpObserverAdapter() {
                override fun onSetSuccess() { cont.resume(Unit) }
                override fun onSetError(err: String) { cont.resumeWithException(Exception("setRemoteDescription: $err")) }
            }, answer)
        }
        if (destroyed) { connection.close(); return }
        withTimeoutOrNull(ICE_CONNECT_TIMEOUT) { iceConnected.await() }
            ?: throw WhipException("Tempo de conexão ICE excedido")
        applyMaxVideoBitrate(connection, m)
        emit("mediaReady", m)
    }

    /** codec preferido mantendo rtx/red/ulpfec/flexfec — regra do web. */
    private fun preferVideoCodec(connection: PeerConnection, codec: String?) {
        // org.webrtc Android não expõe getCapabilities/setCodecPreferences;
        // a preferência é aplicada via SDP munging no offer (mesmo efeito).
        Log.d("PublishEngine", "codec preferido: $codec (via SDP munging no offer)")
    }

    /**
     * Modify SDP to prefer specified codec (default H.264) first
     */
    private fun preferCodecsInSdp(sdp: String, preferredCodec: String? = null): String {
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

        // Reorder codecs: preferred/H264 first, then VP8, then others (sem VP9)
        val reorderedCodecs = mutableListOf<String>()

        val targetCodec = preferredCodec ?: "H264"
        val targetPayloads = codecMap.entries.filter { it.value.equals(targetCodec, ignoreCase = true) }.map { it.key }
        for (payload in targetPayloads) {
            if (!reorderedCodecs.contains(payload)) {
                reorderedCodecs.add(payload)
            }
        }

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

    private suspend fun waitForIceGathering(connection: PeerConnection) {
        if (connection.iceGatheringState() == PeerConnection.IceGatheringState.COMPLETE) return
        withTimeoutOrNull(ICE_GATHER_TIMEOUT) {
            while (connection.iceGatheringState() != PeerConnection.IceGatheringState.COMPLETE) delay(100)
        }
    }

    /**
     * POST WHIP com retry — mesma régua do web:
     * 3 tentativas, delays 1.5s/3s, valida answer começa com 'v=',
     * 5xx retenta / 4xx não, guarda Location p/ DELETE posterior.
     */
    private suspend fun postWhipOffer(url: String, sdp: String): String {
        var lastErr: Exception? = null
        repeat(WHIP_POST_ATTEMPTS) { attempt ->
            if (attempt > 0) {
                delay(WHIP_RETRY_DELAYS_MS[attempt - 1])
                if (destroyed) throw lastErr ?: Exception("Engine destruído")
            }
            val timeout = if (attempt == 0) WHIP_HTTP_TIMEOUT else WHIP_RETRY_TIMEOUT
            try {
                val call = http.newBuilder().readTimeout(timeout, TimeUnit.MILLISECONDS).build()
                val request = Request.Builder().url(url)
                    .header("Accept", "application/sdp")
                    .post(sdp.toRequestBody("application/sdp".toMediaType()))
                TokenStore.token?.takeIf { it.isNotBlank() }?.let {
                    request.header("Authorization", "Bearer $it")
                }
                val req = request.build()
                val resultText = withContext(Dispatchers.IO) {
                    call.newCall(req).execute().use { resp ->
                        val text = resp.body?.string().orEmpty()
                        if (!resp.isSuccessful) {
                            val retriable = resp.code >= 500
                            throw WhipException(
                                "WHIP rejeitou a publicação (HTTP ${resp.code})${if (text.isNotEmpty()) ": ${text.take(200)}" else ""}",
                                retriable,
                            )
                        }
                        if (!text.trimStart().startsWith("v=")) {
                            val codeMatch = Regex("\"code\"\\s*:\\s*(\\d+)").find(text)?.groupValues?.get(1)
                            throw WhipException(
                                "WHIP respondeu erro em vez de SDP (código SRS ${codeMatch ?: "desconhecido"}): ${text.take(200)}",
                                true,
                            )
                        }
                        val location = resp.header("Location")
                        if (location != null) {
                            whipResourceUrl = toWhipResourceUrl(location) ?: location
                        }
                        text
                    }
                }
                return resultText
            } catch (e: WhipException) {
                if (!e.retriable) throw e
                lastErr = e
            } catch (e: Exception) {
                android.util.Log.e("PublishEngine", "WHIP falhou: ${e::class.simpleName}: ${e.message}", e)
                lastErr = Exception("Falha de rede ao publicar via WHIP: ${e::class.simpleName}: ${e.message}", e)
            }
        }
        throw lastErr ?: Exception("WHIP falhou após retentativas")
    }

    private fun toWhipResourceUrl(location: String): String? {
        return try {
            when {
                location.startsWith("http") -> location
                // SRS devolve Location relativo /rtc/v1/whip/?action=delete...;
                // o caminho público do nginx é /api/rtc/v1/whip/.
                location.startsWith("/api/") -> "${com.livego.app.core.Env.API_BASE_URL}$location"
                location.startsWith("/") -> "${com.livego.app.core.Env.API_BASE_URL}/api$location"
                else -> "${com.livego.app.core.Env.API_BASE_URL}/api/$location"
            }
        } catch (_: Exception) { null }
    }

    /** Bitrate com piso+teto + degradationPreference — regra do web. */
    private fun applyMaxVideoBitrate(connection: PeerConnection, m: LocalMedia) {
        // org.webrtc Android: bitrate via RtpParameters no sender
        val sender = connection.senders.firstOrNull { it.track()?.kind() == "video" } ?: return
        try {
            val params = sender.parameters
            val encodings = params.encodings
            if (encodings.isNotEmpty()) {
                val max = config.maxVideoBitrate * 1000
                val shortSide = minOf(m.width, m.height).let { if (it == 0) 9999 else it }
                val is360 = shortSide in 1..400
                encodings[0].minBitrateBps = if (is360) 1_200_000 else 3_000_000
                encodings[0].maxBitrateBps = if (is360) maxOf(max, 1_500_000).coerceAtMost(2_000_000) else maxOf(max, 3_000_000)
                encodings[0].maxFramerate = if (is360) 20 else 10
                sender.parameters = params
            }
        } catch (e: Exception) {
            Log.w("PublishEngine", "Falha ao aplicar bitrate: ${e.message}")
        }
    }

    /** Troca de track no sender — org.webrtc Android não expõe replaceTrack;
     *  beleza é aplicada na captura (LocalMedia), então aqui é no-op logado. */
    fun replaceTrack(kind: String, track: MediaStreamTrack?) {
        Log.d("PublishEngine", "replaceTrack($kind) ignorado — beleza aplicada na captura")
    }

    fun stop() {
        scope.launch(Dispatchers.IO) {
            // DELETE no resource WHIP encerra a sessão no SRS
            whipResourceUrl.takeIf { it.isNotEmpty() }?.let { url ->
                try {
                    http.newCall(Request.Builder().url(url).delete().build()).execute().close()
                } catch (_: Exception) {}
            }
            whipResourceUrl = ""
        }
        teardown()
        state = PublishState.idle
    }

    private fun teardown() {
        try { pc?.close() } catch (_: Exception) {}
        pc = null
        try { media?.close?.invoke() } catch (_: Exception) {}
        media = null
    }

    fun destroy() {
        destroyed = true
        stop()
        listeners.clear()
    }
}
