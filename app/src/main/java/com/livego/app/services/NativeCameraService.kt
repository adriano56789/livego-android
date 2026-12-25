package com.livego.app.services

import android.content.Context
import android.util.Log
import org.webrtc.AudioSource
import org.webrtc.AudioTrack
import org.webrtc.Camera1Enumerator
import org.webrtc.Camera2Enumerator
import org.webrtc.CameraVideoCapturer
import org.webrtc.DefaultVideoDecoderFactory
import org.webrtc.DefaultVideoEncoderFactory
import org.webrtc.EglBase
import org.webrtc.MediaConstraints
import org.webrtc.MediaStream
import org.webrtc.PeerConnectionFactory
import org.webrtc.SurfaceTextureHelper
import org.webrtc.VideoSource
import org.webrtc.VideoTrack


/** Orientação da câmera usada na captura. */
enum class FacingMode { USER, ENVIRONMENT }

/**
 * Captura nativa de câmera + microfone via libwebrtc, equivalente ao
 * cameraService.captureStream() do web. Usa Camera2Enumerator com fallback
 * Camera1Enumerator e tenta resoluções decrescentes.
 */
class NativeCameraService(
    private val context: Context,
    private val factory: PeerConnectionFactory,
    private val eglBase: EglBase,
) {
    private var cameraCapturer: CameraVideoCapturer? = null
    private var surfaceTextureHelper: SurfaceTextureHelper? = null
    private var videoSource: VideoSource? = null
    private var audioSource: AudioSource? = null

    var videoTrack: VideoTrack? = null
        private set
    var audioTrack: AudioTrack? = null
        private set

    data class CaptureProfile(val width: Int, val height: Int, val fps: Int)

    private val profiles = listOf(
        CaptureProfile(1280, 720, 30),
        CaptureProfile(1280, 720, 24),
        CaptureProfile(640, 480, 20),
        CaptureProfile(640, 480, 15),
    )

    fun capture(
        width: Int = 1280,
        height: Int = 720,
        fps: Int = 30,
        facingMode: FacingMode = FacingMode.USER,
        renderer: org.webrtc.SurfaceViewRenderer? = null,
    ): MediaStream {
        Log.d("NativeCamera", "capture() inicio facing=$facingMode ${width}x${height}@$fps")
        val eglContext = eglBase.eglBaseContext

        // Escolhe enumerator (Camera2 preferencial, fallback Camera1).
        val enumerators = mutableListOf<org.webrtc.CameraEnumerator>()
        if (Camera2Enumerator.isSupported(context)) enumerators += Camera2Enumerator(context)
        enumerators += Camera1Enumerator(true)

        var lastError: Exception? = null
        for (enumerator in enumerators) {
            val cameraName = enumerator.deviceNames.firstOrNull {
                if (facingMode == FacingMode.USER) enumerator.isFrontFacing(it)
                else enumerator.isBackFacing(it)
            } ?: enumerator.deviceNames.firstOrNull()
            if (cameraName == null) continue
            Log.d("NativeCamera", "enumerator=${enumerator.javaClass.simpleName} camera=$cameraName")
            val capturer = try {
                enumerator.createCapturer(cameraName, null)
            } catch (e: Exception) {
                lastError = e
                Log.e("NativeCamera", "falha createCapturer: ${e.message}", e)
                null
            } ?: continue

            try {
                val helper = SurfaceTextureHelper.create("LiveGoCameraThread", eglContext)
                    ?: throw IllegalStateException("Não foi possível criar SurfaceTextureHelper")
                surfaceTextureHelper = helper
                cameraCapturer = capturer

                val source = factory.createVideoSource(capturer.isScreencast)
                videoSource = source
                capturer.initialize(helper, context, source.capturerObserver)

                // Tenta perfis do mais alto ao mais baixo.
                var started = false
                val orderedProfiles = profiles.sortedByDescending { it.width * it.height }
                for (p in orderedProfiles) {
                    try {
                        capturer.startCapture(p.width, p.height, p.fps)
                        started = true
                        Log.d("NativeCamera", "startCapture OK ${p.width}x${p.height}@${p.fps}")
                        break
                    } catch (e: Exception) {
                        Log.w("NativeCamera", "Falha ao iniciar captura ${p.width}x${p.height}@${p.fps}: ${e.message}")
                    }
                }
                if (!started) {
                    try { capturer.startCapture(width, height, fps) } catch (e: Exception) {
                        throw e
                    }
                }

                val vt = factory.createVideoTrack("livego-video", source)
                vt.setEnabled(true)
                videoTrack = vt
                Log.d("NativeCamera", "videoTrack criado enabled=${vt.enabled()} id=${vt.id()}")
                if (renderer != null) {
                    renderer.setMirror(facingMode == FacingMode.USER)
                    vt.addSink(renderer)
                }

                val audioConstraints = MediaConstraints().apply {
                    mandatory.add(MediaConstraints.KeyValuePair("googEchoCancellation", "true"))
                    mandatory.add(MediaConstraints.KeyValuePair("googNoiseSuppression", "true"))
                }
                val asrc = factory.createAudioSource(audioConstraints)
                audioSource = asrc
                val at = factory.createAudioTrack("livego-audio", asrc)
                at.setEnabled(true)
                audioTrack = at
                Log.d("NativeCamera", "audioTrack criado enabled=${at.enabled()} id=${at.id()}")

                Log.d("NativeCamera", "MediaStream criado com video+audio")
                return factory.createLocalMediaStream("livego-stream").apply {
                    addTrack(vt)
                    addTrack(at)
                }
            } catch (e: Exception) {
                lastError = e
                // limpa parcial
                try { capturer.stopCapture() } catch (_: Exception) {}
                try { capturer.dispose() } catch (_: Exception) {}
                cameraCapturer = null
                try { surfaceTextureHelper?.dispose() } catch (_: Exception) {}
                surfaceTextureHelper = null
                try { videoSource?.dispose() } catch (_: Exception) {}
                videoSource = null
                // tenta próximo enumerator
            }
        }
        throw lastError ?: IllegalStateException("Nenhuma câmera disponível.")
    }

    fun stop() {
        try { videoTrack?.dispose() } catch (_: Exception) {}
        try { audioTrack?.dispose() } catch (_: Exception) {}
        try { cameraCapturer?.stopCapture() } catch (_: Exception) {}
        try { cameraCapturer?.dispose() } catch (_: Exception) {}
        try { surfaceTextureHelper?.dispose() } catch (_: Exception) {}
        try { videoSource?.dispose() } catch (_: Exception) {}
        try { audioSource?.dispose() } catch (_: Exception) {}
        cameraCapturer = null
        surfaceTextureHelper = null
        videoSource = null
        audioSource = null
        videoTrack = null
        audioTrack = null
    }
}
