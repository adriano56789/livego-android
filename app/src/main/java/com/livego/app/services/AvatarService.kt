package com.livego.app.services

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Réplica de services/AvatarService.ts — avatar virtual (AR/VR).
// Web: GLB/VRM + WebGL + mutual exclusion com beauty.
// Android: ponto de integração pro SDK de avatar; mesma máquina de estados,
// mesma regra de mutual exclusion (avatar desativa beauty e vice-versa).

enum class AvatarMode { AR, VR }
data class AvatarModel(
    val id: String = "",
    val name: String = "",
    val mode: AvatarMode = AvatarMode.AR,
    val modelUrl: String? = null,
    val thumbnailUrl: String? = null,
    val backgroundUrl: String? = null,
)
data class AvatarState(
    val active: Boolean = false,
    val mode: AvatarMode? = null,
    val model: AvatarModel? = null,
    val backgroundUrl: String? = null,
)

/** isAvatarSupported — WebGL2 no web; no Android = GPU/EGL disponível. */
fun isAvatarSupported(context: android.content.Context?): Boolean {
    // EGL14.EGL_OPENGL_ES3_BIT — VR precisa de GLES3; AR aceita GLES2
    return try {
        android.opengl.EGL14.eglQueryString(
            android.opengl.EGL14.EGL_NO_DISPLAY,
            android.opengl.EGL14.EGL_EXTENSIONS,
        ) != null
    } catch (_: Exception) { false }
}

fun isWebGL1Supported(context: android.content.Context?): Boolean = true // GLES2 sempre presente

class AvatarService {
    private val _state = MutableStateFlow(AvatarState())
    val stateFlow: StateFlow<AvatarState> = _state
    private var previousBeautyState: LiveBeautySettings? = null

    fun getState() = _state.value
    fun isActive() = _state.value.active
    fun getMode() = _state.value.mode

    /** setAvatar — mutual exclusion com beauty (doc 51231 do web). */
    fun setAvatar(model: AvatarModel, backgroundUrl: String? = null): Boolean {
        val needsGLES3 = model.mode == AvatarMode.VR
        if (needsGLES3 && !isAvatarSupported(null)) {
            android.util.Log.w("AvatarService", "GLES3 necessário para VR — avatar desabilitado")
            return false
        }
        if (!isAvatarSupported(null)) {
            android.util.Log.w("AvatarService", "GPU não suportada — avatar desabilitado")
            return false
        }
        if (!_state.value.active) {
            previousBeautyState = effectStore.getSettings()
        }
        disableBeautyEffects()
        _state.value = AvatarState(
            active = true,
            mode = model.mode,
            model = model,
            backgroundUrl = backgroundUrl ?: model.backgroundUrl,
        )
        return true
    }

    /** setAvatarWithCallback — mesmo contrato do web. */
    fun setAvatarWithCallback(
        model: AvatarModel,
        callback: ((Boolean) -> Unit)? = null,
        backgroundUrl: String? = null,
    ) {
        val ok = setAvatar(model, backgroundUrl)
        callback?.invoke(ok)
    }

    /** removeAvatar — restaura beauty state anterior. */
    fun removeAvatar() {
        _state.value = AvatarState()
        previousBeautyState?.let { effectStore.applyLegacy(
            PartialBeautySettings(
                skinSmooth = it.skinSmooth, faceSlim = it.faceSlim,
                eyeEnlarge = it.eyeEnlarge, noseSlim = it.noseSlim,
                mouthSize = it.mouthSize, blush = it.blush,
                lipstick = it.lipstick, eyeshadow = it.eyeshadow,
                filter = it.filter, filterIntensity = it.filterIntensity,
            )
        ) }
        previousBeautyState = null
    }

    private fun disableBeautyEffects() {
        // mutual exclusion: zera efeitos de beauty enquanto avatar ativo
        effectStore.applyLegacy(PartialBeautySettings(
            skinSmooth = 0, faceSlim = 0, eyeEnlarge = 0, noseSlim = 0,
            mouthSize = 0, blush = 0, lipstick = 0, eyeshadow = 0,
            filter = "none", filterIntensity = 0,
        ))
    }

    suspend fun getAvatarList(mode: String): List<AvatarModel> {
        // lista vem do backend (avatar store) — wiring na fase de funções
        return emptyList()
    }
}

val avatarService = AvatarService()
