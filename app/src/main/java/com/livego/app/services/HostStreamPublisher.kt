package com.livego.app.services

import android.content.Context
import android.util.Log
import kotlinx.coroutines.CoroutineScope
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
    private val scope: CoroutineScope,
    private val eglContext: EglBase.Context,
) {
    private var factory: PeerConnectionFactory? = null
    private var engine: PublishEngine? = null
    private var media: PublishEngine.LocalMedia? = null

    suspend fun start(streamKey: String, renderer: SurfaceViewRenderer) {
        check(engine == null) { "A transmissão já está iniciada." }

        PeerConnectionFactory.initialize(
            PeerConnectionFactory.InitializationOptions.builder(context)
                .setEnableInternalTracer(false)
                .createInitializationOptions()
        )
        val rtcFactory = PeerConnectionFactory.builder()
            .setOptions(PeerConnectionFactory.Options().apply { networkIgnoreMask = 0 })
            .setVideoEncoderFactory(DefaultVideoEncoderFactory(eglContext, true, true))
            .setVideoDecoderFactory(DefaultVideoDecoderFactory(eglContext))
            .createPeerConnectionFactory()
        factory = rtcFactory

        val textureHelper = SurfaceTextureHelper.create("HostCameraCapture", eglContext)
            ?: throw IllegalStateException("Não foi possível iniciar a câmera.")
        val capturer = createCameraCapturer()
        val videoSource = rtcFactory.createVideoSource(capturer.isScreencast)
        var audioSource: AudioSource? = null
        var videoTrack: VideoTrack? = null
        var audioTrack: AudioTrack? = null
        val closed = AtomicBoolean(false)
        val closeMedia = {
            if (closed.compareAndSet(false, true)) {
                try { videoTrack?.removeSink(renderer) } catch (_: Exception) {}
                try { capturer.stopCapture() } catch (e: Exception) {
                    Log.w("HostPublisher", "Falha ao parar a câmera: ${e.message}")
                }
                try { capturer.dispose() } catch (_: Exception) {}
                try { textureHelper.dispose() } catch (_: Exception) {}
                try { videoTrack?.dispose() } catch (_: Exception) {}
                try { audioTrack?.dispose() } catch (_: Exception) {}
                try { videoSource.dispose() } catch (_: Exception) {}
                try { audioSource?.dispose() } catch (_: Exception) {}
            }
        }

        try {
            capturer.initialize(textureHelper, context, videoSource.capturerObserver)
            capturer.startCapture(1280, 720, 30)
            videoTrack = rtcFactory.createVideoTrack("livego_host_video", videoSource)
            videoTrack?.setEnabled(true)
            renderer.setMirror(true)
            videoTrack?.addSink(renderer)

            audioSource = rtcFactory.createAudioSource(MediaConstraints())
            audioTrack = rtcFactory.createAudioTrack("livego_host_audio", audioSource)
            audioTrack?.setEnabled(true)

            val localMedia = PublishEngine.LocalMedia(
                videoTrack = videoTrack,
                audioTrack = audioTrack,
                width = 1280,
                height = 720,
                close = closeMedia,
            )
            media = localMedia
            val publishEngine = PublishEngine(
                context = context,
                scope = scope,
                captureMedia = { localMedia },
                sharedFactory = rtcFactory,
            )
            engine = publishEngine
            publishEngine.start(streamKey, preCaptured = localMedia)
        } catch (e: Exception) {
            closeMedia()
            try { rtcFactory.dispose() } catch (_: Exception) {}
            factory = null
            media = null
            engine = null
            throw e
        }
    }

    fun stop() {
        engine?.stop()
        engine = null
        media?.close?.invoke()
        media = null
        try { factory?.dispose() } catch (_: Exception) {}
        factory = null
    }

    private fun createCameraCapturer(): CameraVideoCapturer {
        val enumerator = if (Camera2Enumerator.isSupported(context)) {
            Camera2Enumerator(context)
        } else {
            Camera1Enumerator(true)
        }
        val cameraName = enumerator.deviceNames.firstOrNull { enumerator.isFrontFacing(it) }
            ?: enumerator.deviceNames.firstOrNull()
            ?: throw IllegalStateException("Nenhuma câmera disponível.")
        return enumerator.createCapturer(cameraName, null)
            ?: throw IllegalStateException("Não foi possível abrir a câmera.")
    }
}
