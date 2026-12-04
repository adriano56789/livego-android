package com.livego.app.hooks

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

// Réplica de hooks/useCameraPreview.ts — preview da câmera.
// Web: getUserMedia + streamPublishService + cameraService.
// Android: o equivalente usa CameraX — aqui fica a mesma máquina de estados
// e as mesmas regras (init in-flight, skip cleanup com stream ativo).

data class CameraPreviewState(
    val isUiVisible: Boolean = true,
)

/** Controlador de câmera — implementar com CameraX na fase de funções. */
interface CameraPreviewController {
    suspend fun captureStream(facingMode: String): Any?
    fun registerStream(stream: Any?)
    fun isPublishing(): Boolean
    fun currentStream(): Any?
    fun releaseStream()
}

class CameraPreview(
    private val isOpen: () -> Boolean,
    private val controller: CameraPreviewController,
    private val addToast: (ToastType, String) -> Unit,
) {
    private val _state = MutableStateFlow(CameraPreviewState())
    val state: StateFlow<CameraPreviewState> = _state
    var videoSink: Any? = null  // equivalente ao videoRef (Surface/Preview)
        private set

    private var initInFlight = false

    fun hideUi() { _state.value = _state.value.copy(isUiVisible = false) }
    fun showUi() { if (!_state.value.isUiVisible) _state.value = _state.value.copy(isUiVisible = true) }

    suspend fun initializeCamera() {
        if (initInFlight) return
        // já tem stream ativo → skip (regra do web)
        if (videoSink != null && controller.currentStream() != null) return
        initInFlight = true
        try {
            val stream = controller.captureStream("user") ?: return
            videoSink = stream
            controller.registerStream(stream)
        } catch (e: Exception) {
            addToast(ToastType.Error, "Não foi possível acessar câmera/microfone.")
        } finally {
            initInFlight = false
        }
    }

    fun cleanupCamera() {
        // Critical fix do web: skip cleanup se o stream foi capturado pro publish.
        if (controller.isPublishing() || controller.currentStream() != null) return
        videoSink = null
        controller.registerStream(null)
        controller.releaseStream()
    }
}
