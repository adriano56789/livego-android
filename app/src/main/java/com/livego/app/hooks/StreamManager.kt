package com.livego.app.hooks

import com.livego.app.core.Env
import com.livego.app.data.ApiClient
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import org.json.JSONObject

// Réplica de hooks/useStreamManager.ts — ciclo de vida do draft stream.
// Mesma lógica: createDraftStream com dedupe + retryOnce + teto 8s + fallback
// local; whenStreamRegistered (pendingRegistration) para o publish esperar;
// initiateStream re-aplica isPrivate/entryFee; persistPrivacySettings.

/** Modelo espelho do `Streamer` do web (campos que o hook usa). */
data class DraftStreamer(
    val id: String = "",
    val hostId: String = "",
    val name: String = "",
    val avatar: String = "",
    val location: String = "",
    val time: String = "",
    val message: String = "",
    val tags: List<String> = emptyList(),
    val isLive: Boolean = false,
    val isPrivate: Boolean = false,
    val entryFee: Int = 0,
    val streamStatus: String = "draft",
    val streamKey: String = "",
    val viewers: Int = 0,
    val country: String = "global",
    val playbackUrl: String? = null,
    val webrtcUrl: String? = null,
    val startTime: Long? = null,
)

/** whenStreamRegistered — publishStream ESPERA o registro terminar (módulo, não instância). */
object StreamRegistration {
    @Volatile private var pending: CompletableDeferred<Unit>? = null

    /** Registra uma criação em voo; retorna o deferred para await. */
    fun begin(): CompletableDeferred<Unit> {
        val d = CompletableDeferred<Unit>()
        pending = d
        return d
    }
    fun finish(d: CompletableDeferred<Unit>) {
        if (pending === d) pending = null
        d.complete(Unit)
    }
    suspend fun await(): Unit = pending?.await() ?: Unit
}

class StreamManager(
    private val scope: CoroutineScope,
    private val currentUserId: String,
    private val currentUserName: String,
    private val currentUserAvatar: String,
    private val currentUserCountry: String,
    private val addToast: (ToastType, String) -> Unit,
) {
    private val _state = MutableStateFlow(StreamManagerState())
    val state: StateFlow<StreamManagerState> = _state

    /** draftCreationRef — dedupe da criação em voo. */
    private var draftCreation: CompletableDeferred<DraftStreamer?>? = null

    // ── retryOnce — 1 repetição após 1,2s (idêntico ao web) ──────────
    private suspend fun <T> retryOnce(fn: suspend () -> T): T {
        try {
            return fn()
        } catch (first: Exception) {
            delay(1200)
            return fn()
        }
    }

    // ── createDraftStream — POST /api/streams com teto 8s + fallback local ──
    suspend fun createDraftStream(): DraftStreamer? {
        draftCreation?.let { return it.await() }

        val d = CompletableDeferred<DraftStreamer?>()
        draftCreation = d
        val registration = StreamRegistration.begin()

        scope.launch(Dispatchers.IO) {
            var result: DraftStreamer? = null
            try {
                val s = _state.value
                // teto 8s — mesmo Promise.race do web
                val newStream = withTimeoutOrNull(8000) {
                    retryOnce {
                        val body = JSONObject().apply {
                            put("userId", currentUserId)
                            put("name", s.streamTitle)
                            put("message", s.streamDescription)
                            put("category", s.selectedCategoryKey)
                            put("tags", org.json.JSONArray().put(s.selectedCategoryKey))
                            put("isPrivate", s.isPrivate)
                            put("entryFee", s.entryFee)
                        }
                        ApiClient.api.createStream(body)
                    }
                } ?: throw Exception("createStream: timeout 8s")

                val id = (newStream["id"] ?: newStream["_id"] ?: newStream["streamId"])?.toString()
                if (!id.isNullOrEmpty()) {
                    // 🔒 força isPrivate/entryFee enviados — backend pode não ecoar
                    val merged = draftFromMap(newStream).copy(
                        id = id,
                        isPrivate = newStream["isPrivate"] as? Boolean ?: s.isPrivate,
                        entryFee = (newStream["entryFee"] as? Number)?.toInt() ?: s.entryFee,
                    )
                    result = merged
                } else {
                    addToast(ToastType.Error, "Servidor não confirmou a criação da live — verifique sua internet.")
                }
            } catch (e: Exception) {
                addToast(ToastType.Error, "Sem resposta do servidor — a live pode não aparecer para os outros (verifique sua internet).")
            }

            // Fallback local — NUNCA erro nem null (mesma regra do web)
            if (result == null) {
                val s = _state.value
                result = DraftStreamer(
                    id = currentUserId,
                    hostId = currentUserId,
                    name = s.streamTitle.ifEmpty { "Live de $currentUserName" },
                    avatar = currentUserAvatar,
                    location = currentUserCountry.ifEmpty { "Global" },
                    time = "Preparando",
                    message = s.streamDescription,
                    tags = listOf(s.selectedCategoryKey),
                    isPrivate = s.isPrivate,
                    entryFee = s.entryFee,
                    streamStatus = "draft",
                    streamKey = "stream_$currentUserId",
                    country = currentUserCountry.ifEmpty { "global" },
                )
            }

            _state.value = _state.value.copy(draftStream = result)
            d.complete(result)
            StreamRegistration.finish(registration)
            if (draftCreation === d) draftCreation = null
        }

        return d.await()
    }

    // ── updateStreamDetails — salva local + retryOnce no backend ─────
    suspend fun updateStreamDetails(data: Map<String, Any?>) {
        val s = _state.value
        val target = s.draftStream ?: DraftStreamer(
            id = currentUserId.ifEmpty { System.currentTimeMillis().toString() },
            hostId = currentUserId,
            name = currentUserName.ifEmpty { "Streamer" },
            avatar = currentUserAvatar,
            location = currentUserCountry.ifEmpty { "Global" },
            time = "Preparando",
            message = s.streamDescription,
            tags = listOf(s.selectedCategoryKey.ifEmpty { "popular" }),
            isPrivate = s.isPrivate,
            entryFee = s.entryFee,
            streamStatus = "draft",
            streamKey = "stream_${currentUserId.ifEmpty { System.currentTimeMillis() }}",
            country = currentUserCountry.ifEmpty { "global" },
        )

        val localData = mutableMapOf<String, Any?>(
            "name" to (data["name"] ?: s.streamTitle),
            "message" to (data["message"] ?: s.streamDescription),
            "tags" to (data["tags"] ?: listOf(s.selectedCategoryKey)),
        )
        localData.putAll(data)

        // salva local sempre
        val updated = target.copy(
            name = localData["name"]?.toString() ?: target.name,
            message = localData["message"]?.toString() ?: target.message,
            tags = (localData["tags"] as? List<*>)?.map { it.toString() } ?: target.tags,
        )
        _state.value = _state.value.copy(draftStream = updated)

        // persiste com retryOnce; se falhar avisa (web: toast de erro)
        if (target.id.isNotEmpty()) {
            var persisted = false
            try {
                val res = retryOnce {
                    ApiClient.api.saveStream(target.id, localData)
                }
                if (res["success"] as? Boolean == true) {
                    val stream = res["stream"] as? Map<*, *>
                    if (stream != null) {
                        _state.value = _state.value.copy(
                            draftStream = draftFromMap(stream as Map<String, Any?>)
                        )
                        persisted = true
                    }
                }
            } catch (_: Exception) {}
            if (!persisted) {
                addToast(ToastType.Error, "Detalhes mantidos só no aparelho — o servidor não respondeu (verifique sua internet).")
                return
            }
        }
        addToast(ToastType.Success, "Detalhes da live salvos!")
    }

    // ── uploadCover ──────────────────────────────────────────────────
    suspend fun uploadCover(file: java.io.File) {
        var streamId = _state.value.draftStream?.id
        if (streamId.isNullOrEmpty()) {
            val created = createDraftStream() ?: return
            streamId = created.id
        }
        if (streamId.isNullOrEmpty() || streamId == "undefined" || streamId == "null") {
            addToast(ToastType.Error, "ID de stream inválido.")
            return
        }
        try {
            val part = okhttp3.MultipartBody.Part.createFormData(
                "cover", file.name,
                okhttp3.RequestBody.create("image/*".toMediaTypeOrNull(), file),
            )
            val res = ApiClient.api.uploadStreamCoverFile(streamId, part)
            val stream = res["stream"] as? Map<*, *>
            if (res["success"] as? Boolean == true && stream != null) {
                @Suppress("UNCHECKED_CAST")
                _state.value = _state.value.copy(draftStream = draftFromMap(stream as Map<String, Any?>))
                addToast(ToastType.Success, "Capa da live atualizada!")
            } else throw Exception("API failed to upload cover")
        } catch (e: Exception) {
            addToast(ToastType.Error, "Falha ao alterar a capa.")
        }
    }

    // ── initiateStream — abre a sala; anúncio público espera publish ──
    suspend fun initiateStream(
        onStartStream: (DraftStreamer) -> Unit,
        onJoinStream: ((DraftStreamer) -> Unit)? = null,
        inviteData: Map<String, Any?>? = null,
    ) {
        // convite de sala privada — entra direto (mesma regra do web)
        if (inviteData != null && onJoinStream != null) {
            onJoinStream(DraftStreamer(
                id = inviteData["streamId"]?.toString() ?: "",
                hostId = inviteData["hostId"]?.toString() ?: "",
                location = "Privada",
                time = "Ao Vivo",
                message = "Sala Privada",
                tags = listOf("private"),
                isPrivate = true,
            ))
            return
        }

        try {
            val registered = _state.value.draftStream
                ?: throw Exception("Nenhum rascunho de stream encontrado. Salve os detalhes primeiro.")
            val s = _state.value

            val streamer: DraftStreamer = if (registered.playbackUrl != null || registered.webrtcUrl != null) {
                // draft do backend — já tem URLs; só marcar live + re-aplicar privacidade
                registered.copy(
                    isLive = true,
                    streamStatus = "active",
                    isPrivate = s.isPrivate,
                    entryFee = s.entryFee,
                    startTime = System.currentTimeMillis(),
                )
            } else {
                // criar no backend (mesmo teto 8s)
                var created: DraftStreamer? = null
                try {
                    created = withTimeoutOrNull(8000) {
                        retryOnce {
                            val body = JSONObject().apply {
                                put("userId", currentUserId)
                                put("name", s.streamTitle.ifEmpty { registered.name.ifEmpty { "Live de $currentUserName" } })
                                put("message", s.streamDescription.ifEmpty { registered.message })
                                put("category", s.selectedCategoryKey)
                                put("tags", org.json.JSONArray().put(s.selectedCategoryKey))
                                put("isPrivate", s.isPrivate)
                                put("entryFee", s.entryFee)
                            }
                            ApiClient.api.createStream(body)
                        }.let { draftFromMap(it) }
                    }
                } catch (_: Exception) {}

                if (created != null && created.id.isNotEmpty()) {
                    created.copy(
                        name = s.streamTitle.ifEmpty { created.name.ifEmpty { registered.name } },
                        avatar = currentUserAvatar.ifEmpty { created.avatar.ifEmpty { registered.avatar } },
                        location = currentUserCountry.ifEmpty { created.location.ifEmpty { registered.location.ifEmpty { "Global" } } },
                        time = "Ao Vivo",
                        isLive = true,
                        streamStatus = "active",
                        startTime = System.currentTimeMillis(),
                    )
                } else {
                    // último fallback local
                    addToast(ToastType.Error, "Servidor não respondeu — live aberta só localmente (pode não aparecer na lista).")
                    val key = "stream_$currentUserId"
                    DraftStreamer(
                        id = currentUserId,
                        hostId = currentUserId,
                        name = s.streamTitle.ifEmpty { "Live de $currentUserName" },
                        avatar = currentUserAvatar,
                        location = currentUserCountry.ifEmpty { "Global" },
                        time = "Ao Vivo",
                        message = s.streamDescription,
                        tags = listOf(s.selectedCategoryKey.ifEmpty { "popular" }),
                        isLive = true,
                        streamStatus = "active",
                        streamKey = key,
                        startTime = System.currentTimeMillis(),
                        webrtcUrl = Env.whepPlayUrl(key),
                        playbackUrl = Env.whepPlayUrl(key),
                        country = currentUserCountry.ifEmpty { "global" },
                    )
                }
            }

            // sala abre imediatamente; anúncio público só quando WHIP conectar
            _state.value = _state.value.copy(draftStream = streamer)
            onStartStream(streamer)
        } catch (e: Exception) {
            // fluxo de entrada silencioso — abre com draft/fallback local
            val s = _state.value
            onStartStream(s.draftStream ?: DraftStreamer(
                id = currentUserId,
                hostId = currentUserId,
                name = s.streamTitle.ifEmpty { "Live de $currentUserName" },
                avatar = currentUserAvatar,
                isLive = true,
                streamStatus = "active",
                streamKey = "stream_$currentUserId",
            ))
        }
    }

    // ── persistPrivacySettings — 💾 botão do painel ──────────────────
    suspend fun persistPrivacySettings(
        overridesPrivate: Boolean? = null,
        overridesFee: Int? = null,
    ): Boolean {
        return try {
            val s = _state.value
            val nextPrivate = overridesPrivate ?: s.isPrivate
            val nextFee = overridesFee ?: s.entryFee
            var target = s.draftStream
            if (target == null) {
                target = createDraftStream()
            }
            if (target?.id.isNullOrEmpty()) return false

            val res = ApiClient.api.saveStream(target!!.id, mapOf(
                "isPrivate" to nextPrivate,
                "entryFee" to nextFee,
            ))
            if (res["success"] as? Boolean == true) {
                _state.value = _state.value.copy(
                    draftStream = target.copy(isPrivate = nextPrivate, entryFee = nextFee),
                    isPrivate = nextPrivate,
                    entryFee = nextFee,
                )
                true
            } else false
        } catch (e: Exception) {
            false
        }
    }

    // ── helpers ─────────────────────────────────────────────────────
    private fun draftFromMap(m: Map<String, Any?>): DraftStreamer {
        @Suppress("UNCHECKED_CAST")
        fun str(k: String) = (m[k] ?: m["_${k}"])?.toString() ?: ""
        fun int(k: String) = (m[k] as? Number)?.toInt() ?: 0
        fun bool(k: String) = m[k] as? Boolean ?: false
        return DraftStreamer(
            id = str("id").ifEmpty { str("streamId") },
            hostId = str("hostId").ifEmpty { str("userId") },
            name = str("name").ifEmpty { str("title") },
            avatar = str("avatar").ifEmpty { str("avatarUrl") },
            location = str("location"),
            time = str("time"),
            message = str("message").ifEmpty { str("description") },
            tags = (m["tags"] as? List<*>)?.map { it.toString() } ?: emptyList(),
            isLive = (m["isLive"] as? Boolean) ?: false,
            isPrivate = bool("isPrivate"),
            entryFee = int("entryFee"),
            streamStatus = str("streamStatus").ifEmpty { "draft" },
            streamKey = str("streamKey"),
            viewers = int("viewers").ifEmptyZero(int("viewerCount")),
            country = str("country").ifEmpty { "global" },
            playbackUrl = (m["playbackUrl"] ?: m["playback_url"])?.toString(),
            webrtcUrl = (m["webrtcUrl"] ?: m["webrtc_url"])?.toString(),
        )
    }

    private fun Int.ifEmptyZero(other: Int) = if (this != 0) this else other
}

data class StreamManagerState(
    val draftStream: DraftStreamer? = null,
    val isStartingStream: Boolean = false,
    val streamTitle: String = "",
    val streamDescription: String = "",
    val selectedCategoryKey: String = "popular",
    val isPrivate: Boolean = false,
    val entryFee: Int = 0,
    val isVoiceRoom: Boolean = false,
    val selectedRegion: String = "global",
)
