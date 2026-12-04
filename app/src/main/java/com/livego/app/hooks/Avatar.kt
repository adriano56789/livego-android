package com.livego.app.hooks

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Réplica de hooks/useAvatar.ts — avatar virtual (AR/VR) sobre AvatarService.
// O web delega ao services/AvatarService (SDK de avatar estilo Tencent AR).
// No Android o serviço equivalente será conectado depois — aqui fica a mesma
// interface/estado do hook.

enum class AvatarMode { AR, VR }
data class AvatarModel(val id: String, val name: String, val thumbnailUrl: String? = null)
data class AvatarState(
    val active: Boolean = false,
    val mode: AvatarMode? = null,
    val model: AvatarModel? = null,
    val backgroundUrl: String? = null,
)

/** AvatarService — interface fiel ao services/AvatarService do web. */
interface AvatarService {
    fun isSupported(): Boolean
    fun getState(): AvatarState
    fun onStateChange(listener: (AvatarState) -> Unit): () -> Unit
    fun setAvatar(model: AvatarModel, backgroundUrl: String? = null): Boolean
    fun setAvatarWithCallback(model: AvatarModel, callback: ((Boolean) -> Unit)? = null, backgroundUrl: String? = null)
    fun removeAvatar()
    suspend fun getAvatarList(mode: String): List<AvatarModel>
}

/** Implementação stub — conectar ao serviço nativo de avatar na fase de funções. */
object NoopAvatarService : AvatarService {
    private val _state = MutableStateFlow(AvatarState())
    val stateFlow: StateFlow<AvatarState> = _state
    override fun isSupported() = false
    override fun getState() = _state.value
    override fun onStateChange(listener: (AvatarState) -> Unit): () -> Unit {
        // sem suporte → nunca muda; retorna unsub no-op
        return {}
    }
    override fun setAvatar(model: AvatarModel, backgroundUrl: String?) = false
    override fun setAvatarWithCallback(model: AvatarModel, callback: ((Boolean) -> Unit)?, backgroundUrl: String?) {
        callback?.invoke(false)
    }
    override fun removeAvatar() {}
    override suspend fun getAvatarList(mode: String): List<AvatarModel> = emptyList()
}

/** useAvatar — estado + ações idênticas ao hook web. */
class UseAvatar(private val service: AvatarService = NoopAvatarService) {
    val isSupported: Boolean = service.isSupported()
    var state: AvatarState = service.getState()
        private set

    init {
        service.onStateChange { state = it }
    }

    val isActive get() = state.active
    val mode get() = state.mode
    val model get() = state.model
    val backgroundUrl get() = state.backgroundUrl

    fun setAvatar(model: AvatarModel, backgroundUrl: String? = null): Boolean =
        service.setAvatar(model, backgroundUrl)

    fun setAvatarWithCallback(model: AvatarModel, callback: ((Boolean) -> Unit)? = null, backgroundUrl: String? = null) =
        service.setAvatarWithCallback(model, callback, backgroundUrl)

    fun removeAvatar() = service.removeAvatar()
    suspend fun getAvatarList(mode: String) = service.getAvatarList(mode)
}
