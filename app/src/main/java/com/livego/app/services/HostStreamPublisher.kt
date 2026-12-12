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
import org.webrtc.PeerConnectionFactory
import org.webrtc.SurfaceTextureHelper
import org.webrtc.SurfaceViewRenderer
import org.webrtc.VideoSource
import org.webrtc.VideoTrack
import java.util.concurrent.atomic.AtomicBoolean

class HostStreamPublisher(
    private val context: Context,
    private val eglContext: EglBase.Context,
) {
    suspend fun capture(
        renderer: SurfaceViewRenderer,
        facingMode: FacingMode,
    ): PublishEngine.LocalMedia {
        try {
            PeerConnectionFactory.initialize(
                PeerConnectionFactory.InitializationOptions.builder(context)
                    .setEnableInternalTracer(false)
                    .createInitializationOptions()
            )
        } catch (_: Exception) {
            // Já inicializado em captura anterior — seguir com a factory existente.
        }
        val audioDeviceModule = try {
            org.webrtc.audio.JavaAudioDeviceModule.builder(context)
                .setUseHardwareAcousticEchoCanceler(true)
                .setUseHardwareNoiseSuppressor(true)
                .createAudioDeviceModule()
        } catch (e: Exception) {
            Log.w("HostPublisher", "ADM falhou: ${e.message}")
            null
        }
        val rtcFactory = PeerConnectionFactory.builder()
            .setOptions(PeerConnectionFactory.Options().apply { networkIgnoreMask = 0 })
            .setVideoEncoderFactory(DefaultVideoEncoderFactory(eglContext, true, true))
            .setVideoDecoderFactory(DefaultVideoDecoderFactory(eglContext))
            .apply { if (audioDeviceModule != null) setAudioDeviceModule(audioDeviceModule) }
            .createPeerConnectionFactory()

        var textureHelper: SurfaceTextureHelper? = null
        var capturer: CameraVideoCapturer? = null
        var videoSource: VideoSource? = null
        var audioSource: AudioSource? = null
        var videoTrack: VideoTrack? = null
        var audioTrack: AudioTrack? = null
        val closed = AtomicBoolean(false)
        val closeMedia = {
            if (closed.compareAndSet(false, true)) {
                try { videoTrack?.removeSink(renderer) } catch (_: Exception) {}
                try { capturer?.stopCapture() } catch (e: Exception) {
                    Log.w("HostPublisher", "Falha ao parar a câmera: ${e.message}")
                }
                try { capturer?.dispose() } catch (_: Exception) {}
                try { textureHelper?.dispose() } catch (_: Exception) {}
                try { videoTrack?.dispose() } catch (_: Exception) {}
                try { audioTrack?.dispose() } catch (_: Exception) {}
                try { videoSource?.dispose() } catch (_: Exception) {}
                try { audioSource?.dispose() } catch (_: Exception) {}
                try { audioDeviceModule?.release() } catch (_: Exception) {}
                try { rtcFactory.dispose() } catch (_: Exception) {}
            }
        }

        try {
            val surfaceHelper = SurfaceTextureHelper.create("HostCameraCapture", eglContext)
                ?: throw IllegalStateException("Não foi possível iniciar a câmera.")
            textureHelper = surfaceHelper
            val cameraCapturer = createCameraCapturer(facingMode)
            capturer = cameraCapturer
            val source = rtcFactory.createVideoSource(cameraCapturer.isScreencast)
            videoSource = source

            cameraCapturer.initialize(surfaceHelper, context, source.capturerObserver)
            cameraCapturer.startCapture(1280, 720, 30)
            videoTrack = rtcFactory.createVideoTrack("livego_host_video", source)
            videoTrack?.setEnabled(true)
            renderer.setMirror(facingMode == FacingMode.USER)
            videoTrack?.addSink(renderer)

            audioSource = rtcFactory.createAudioSource(MediaConstraints())
            audioTrack = rtcFactory.createAudioTrack("livego_host_audio", audioSource)
            audioTrack?.setEnabled(true)

            return PublishEngine.LocalMedia(
                videoTrack = videoTrack,
                audioTrack = audioTrack,
                width = 1280,
                height = 720,
                close = closeMedia,
                peerConnectionFactory = rtcFactory,
            )
        } catch (e: Exception) {
            closeMedia()
            throw e
        }
    }

    private fun createCameraCapturer(facingMode: FacingMode): CameraVideoCapturer {
        val enumerator = if (Camera2Enumerator.isSupported(context)) {
            Camera2Enumerator(context)
        } else {
            Camera1Enumerator(true)
        }
        val cameraName = enumerator.deviceNames.firstOrNull {
            if (facingMode == FacingMode.USER) enumerator.isFrontFacing(it)
            else enumerator.isBackFacing(it)
        }
            ?: enumerator.deviceNames.firstOrNull()
            ?: throw IllegalStateException("Nenhuma câmera disponível.")
        return enumerator.createCapturer(cameraName, null)
            ?: throw IllegalStateException("Não foi possível abrir a câmera.")
    }
}
