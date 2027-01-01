package com.livego.app.hooks

import com.livego.app.ui.screens.i18n.trRaw

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.atomic.AtomicInteger
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

// Réplica de hooks/useCameraPreview.ts — preview da câmera.
// Web: getUserMedia + streamPublishService + cameraService.
// Android: usa CameraX (ProcessCameraProvider + Preview + ImageAnalysis).

data class CameraPreviewState(
    val isUiVisible: Boolean = true,
)

/** Controlador de câmera — implementação real com CameraX: [CameraXPreviewController]. */
interface CameraPreviewController {
    suspend fun captureStream(facingMode: String): Any?
    fun registerStream(stream: Any?)
    fun isPublishing(): Boolean
    fun currentStream(): Any?
    fun releaseStream()
}

/**
 * Stream devolvido por [CameraXPreviewController.captureStream].
 * Guarda o binding do CameraX e o contador de frames recebidos.
 */
data class CameraXStream(
    val camera: Camera,
    val preview: Preview,
    val analysis: ImageAnalysis,
    val facingMode: String,
    val frameCount: AtomicInteger,
)

/**
 * Controlador real de câmera com CameraX.
 *
 * - Liga a câmera ao [LifecycleOwner] com Preview (se houver [PreviewView])
 *   e ImageAnalysis (conta frames para diagnóstico).
 * - facingMode: "user" -> câmera frontal; qualquer outro valor -> traseira.
 * - Precisa da permissão CAMERA já concedida.
 */
class CameraXPreviewController(
    private val context: Context,
    private val lifecycleOwner: LifecycleOwner,
    private val previewView: PreviewView? = null,
    private val onFrame: ((CameraXStream) -> Unit)? = null,
) : CameraPreviewController {

    private var stream: CameraXStream? = null
    private var publishing = false

    override suspend fun captureStream(facingMode: String): Any? {
        val provider = awaitProvider()
        val selector = if (facingMode.equals("user", ignoreCase = true)) {
            CameraSelector.DEFAULT_FRONT_CAMERA
        } else {
            CameraSelector.DEFAULT_BACK_CAMERA
        }
        if (!provider.hasCamera(selector)) {
            Log.w("CameraXPreview", "Câmera indisponível para facing=$facingMode")
            return null
        }

        val frames = AtomicInteger(0)
        val preview = Preview.Builder().build().also { p ->
            previewView?.let { p.setSurfaceProvider(it.surfaceProvider) }
        }
        val analysis = ImageAnalysis.Builder()
            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
            .build()
            .also { a ->
                a.setAnalyzer(ContextCompat.getMainExecutor(context)) { image ->
                    try {
                        frames.incrementAndGet()
                        stream?.let { s -> onFrame?.invoke(s) }
                    } finally {
                        image.close()
                    }
                }
            }

        return suspendCancellableCoroutine { cont ->
            val bind = Runnable {
                try {
                    provider.unbindAll()
                    val camera = provider.bindToLifecycle(
                        lifecycleOwner,
                        selector,
                        preview,
                        analysis,
                    )
                    val s = CameraXStream(
                        camera = camera,
                        preview = preview,
                        analysis = analysis,
                        facingMode = facingMode,
                        frameCount = frames,
                    )
                    stream = s
                    Log.d("CameraXPreview", "CameraX ligado facing=$facingMode")
                    if (cont.isActive) cont.resume(s)
                } catch (e: Exception) {
                    Log.e("CameraXPreview", "Falha ao ligar CameraX: ${e.message}", e)
                    stream = null
                    runCatching { provider.unbindAll() }
                    if (cont.isActive) cont.resumeWithException(e)
                }
            }
            if (Looper.myLooper() == Looper.getMainLooper()) bind.run()
            else Handler(Looper.getMainLooper()).post(bind)
        }
    }

    private suspend fun awaitProvider(): ProcessCameraProvider =
        suspendCancellableCoroutine { cont ->
            val future = ProcessCameraProvider.getInstance(context)
            future.addListener(
                {
                    try {
                        val provider = future.get()
                        if (cont.isActive) cont.resume(provider)
                    } catch (e: Exception) {
                        if (cont.isActive) cont.resumeWithException(e)
                    }
                },
                ContextCompat.getMainExecutor(context),
            )
        }

    override fun registerStream(stream: Any?) {
        this.stream = stream as? CameraXStream
    }

    override fun isPublishing(): Boolean = publishing

    fun setPublishing(value: Boolean) {
        publishing = value
    }

    override fun currentStream(): Any? = stream

    override fun releaseStream() {
        val current = stream ?: return
        stream = null
        val unbind = Runnable {
            runCatching { current.analysis.clearAnalyzer() }
            runCatching { ProcessCameraProvider.getInstance(context).get().unbindAll() }
            Log.d("CameraXPreview", "CameraX liberado")
        }
        if (Looper.myLooper() == Looper.getMainLooper()) unbind.run()
        else Handler(Looper.getMainLooper()).post(unbind)
    }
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
            addToast(ToastType.Error, trRaw("Não foi possível acessar câmera/microfone."))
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
