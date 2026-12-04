package com.livego.app.services

import android.content.Context
import android.hardware.camera2.CameraManager
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.webrtc.*
import kotlin.coroutines.resume

// Réplica de services/cameraService.ts — status + captura com fallbacks.
// Web: getUserMedia tiered (vídeo+áudio → vídeo → áudio → mínimo).
// Android: CameraX/Camera2 via CameraManager + WebRTC capturer injetado.

enum class CameraResolution(val label: String, val ideal: Pair<Int, Int>?) {
    P1080("1080p", 1920 to 1080),
    P720("720p", 1280 to 720),
    P480("480p", 854 to 480),
    P360("360p", 640 to 360),
    AUTO("auto", null),
}

var preferredCameraResolution: CameraResolution = CameraResolution.P720
    private set

fun setPreferredCameraResolution(r: CameraResolution) { preferredCameraResolution = r }
fun getPreferredCameraResolution(): CameraResolution = preferredCameraResolution

data class CameraStatus(
    val available: Boolean = false,
    val hasVideo: Boolean = false,
    val hasAudio: Boolean = false,
    val videoTracks: Int = 0,
    val audioTracks: Int = 0,
    val videoResolution: Pair<Int, Int>? = null,
    val error: String? = null,
)

/** CameraService — testCamera/stopTest/captureStream. */
class CameraService(
    private val context: Context?,
    /** Captura real injetada — CameraX VideoCapture + AudioRecord. */
    private val captureImpl: (suspend (String) -> CapturedMedia?)? = null,
) {
    data class CapturedMedia(
        val videoTrack: VideoTrack?,
        val audioTrack: AudioTrack?,
        val width: Int,
        val height: Int,
        val facingMode: String,
        val close: () -> Unit,
    )

    private var testMedia: CapturedMedia? = null

    /** testCamera — verifica disponibilidade (enumera cameras via CameraManager). */
    suspend fun testCamera(): CameraStatus = withContext(Dispatchers.IO) {
        val status = CameraStatus()
        val ctx = context ?: return@withContext status.copy(error = "Sem contexto")
        try {
            val cm = ctx.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
                ?: return@withContext status.copy(error = "CameraManager indisponível")
            val cameras = cm.cameraIdList
            status.copy(
                available = cameras.isNotEmpty(),
                hasVideo = cameras.isNotEmpty(),
                error = if (cameras.isEmpty()) "Câmera não encontrada" else null,
            )
        } catch (e: SecurityException) {
            status.copy(error = "Permissão negada para acessar câmera")
        } catch (e: Exception) {
            status.copy(error = e.message ?: "Erro ao acessar câmera")
        }
    }

    fun stopTest() {
        testMedia?.close?.invoke()
        testMedia = null
    }

    /**
     * captureStream — captura com validação e fallbacks (regra do web):
     * facing 'user'/'environment'. Retorna CapturedMedia ou null.
     */
    suspend fun captureStream(facingMode: String = "user"): CapturedMedia? {
        stopTest() // libera teste pendente antes de abrir (regra do web)
        val impl = captureImpl ?: return null
        val res = preferredCameraResolution.ideal
        return try {
            impl(facingMode)
        } catch (e: Exception) {
            Log.e("CameraService", "captureStream falhou: ${e.message}")
            null
        }
    }
}
