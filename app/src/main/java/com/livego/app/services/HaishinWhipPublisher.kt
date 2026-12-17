package com.livego.app.services

import android.content.Context

import android.hardware.camera2.CameraCharacteristics

import android.hardware.camera2.CameraManager

import android.net.Uri

import android.util.Log

import com.livego.app.data.TokenStore

import com.livego.app.services.beauty.BeautyParams

import com.livego.app.services.beauty.BeautyVideoEffect

import com.haishinkit.device.CameraDeviceManager

import com.haishinkit.media.MediaMixer

import com.haishinkit.media.audio.AudioProcessor

import com.haishinkit.media.source.AudioRecordSource

import com.haishinkit.media.source.Camera2Source

import com.haishinkit.rnnoise.RnnoiseAudioProcessor

import com.haishinkit.rnnoise.RnnoiseMicrophoneSource

import com.haishinkit.rtc.RtcConfiguration

import com.haishinkit.rtc.RtcSession

import com.haishinkit.view.HkSurfaceView

import kotlinx.coroutines.runBlocking

import java.lang.ref.WeakReference

import java.util.concurrent.atomic.AtomicBoolean

class HaishinWhipPublisher(

    private val context: Context,

    private var previewView: HkSurfaceView? = null,

) {

    fun setPreviewView(view: HkSurfaceView?) {

        previewView = view

        val m = mixer

        if (m != null && view != null) {

            view.dataSource = WeakReference(m)

        }

    }

    private var session: RtcSession? = null

    private var mixer: MediaMixer? = null

    private var cameraSource: Camera2Source? = null

    private var audioSource: RnnoiseMicrophoneSource? = null

    private var facingMode: FacingMode = FacingMode.USER

    // Efeito de embelezamento do painel de retouch (shader do HaishinKit).

    private val beautyEffect = BeautyVideoEffect()

    private var beautyParams: BeautyParams = BeautyParams()

    /** Aplica os parâmetros do painel no preview e no vídeo publicado. */

    fun applyBeauty(params: BeautyParams) {

        beautyParams = params

        beautyEffect.apply(params)

        try {

            mixer?.setVideoEffect(0, beautyEffect)

        } catch (e: Exception) {

            Log.w("HaishinWhip", "applyBeauty falhou: ${e.message}")

        }

    }

    suspend fun start(

        endpoint: String,

        iceConfig: IceConfig? = null,

        initialFacing: FacingMode = FacingMode.USER,

    ) {

        Log.d("HaishinWhip", "start() endpoint=$endpoint facing=$initialFacing")

        facingMode = initialFacing

        val iceServers = mutableListOf<String>()

        iceConfig?.stunUrls?.let { iceServers += it }

        iceConfig?.turnServers?.forEach { t ->

            t.urls.forEach { u ->

                if (t.username.isNotBlank() && t.credential.isNotBlank() && !u.contains("@")) {

                    val withCreds = u.replaceFirst(Regex("^(turns?):"), "$1:${t.username}:${t.credential}@")

                    iceServers += withCreds

                } else {

                    iceServers += u

                }

            }

        }

        if (iceServers.isEmpty()) {

            iceServers += listOf("stun:stun.l.google.com:19302", "stun:stun1.l.google.com:19302")

        }

        val config = RtcConfiguration(

            iceServers = iceServers,

            bearerToken = TokenStore.token,

            connectionTimeoutMillis = 15_000L,

            httpTimeoutMillis = 15_000,

        )

        val factory = com.haishinkit.rtc.HttpStreamSessionFactory(config)

        com.haishinkit.stream.StreamSession.Builder.Companion.registerFactory(factory)

        val s = com.haishinkit.stream.StreamSession.Builder(context, Uri.parse(endpoint))

            .setMode(com.haishinkit.stream.StreamSession.Mode.PUBLISH)

            .build() as com.haishinkit.rtc.RtcSession

        session = s

        // VP9 não é aceito pelo SRS na publicação WHIP (responde "unsupported").

        // SRS fala H264/VP8 nesse fluxo, então publicamos em H264.

        s.stream.videoSetting.profileLevel =

            com.haishinkit.codec.VideoCodecProfileLevel.H264_HIGH_3_2

        // 48 kHz mono PCM for Opus.

        s.stream.audioSetting.sampleRate = 48000

        val m = MediaMixer(context)

        mixer = m

        val mic = RnnoiseMicrophoneSource(AudioRecordSource(context).apply { sampleRate = 48000 }).apply {

            // osNoiseSuppression é private set na 0.21.2 → set via reflexão.

            runCatching {

                val f = this::class.java.getDeclaredField("osNoiseSuppression")

                f.isAccessible = true

                f.set(this, RnnoiseMicrophoneSource.OsNoiseSuppression.DISABLED)

            }

        }

        audioSource = mic

        m.attachAudio(0, mic, AudioProcessor.Factory { format ->

            RnnoiseAudioProcessor(format)

        }).getOrThrow()

        val camId = pickCameraId(initialFacing)

        val cam = if (camId.isBlank()) Camera2Source(context) else Camera2Source(context, camId)
        // Começar sempre no menor zoom suportado evita enquadramento fechado
        // reaproveitado pelo Camera2Source, sem reduzir a resolução capturada.
        cam.zoomRatio = cam.zoomRatioRange.lower

        cameraSource = cam

        m.attachVideo(0, cam).getOrThrow()

        beautyEffect.apply(beautyParams)

        m.setVideoEffect(0, beautyEffect)

        previewView?.dataSource = WeakReference(m)

        m.registerOutput(s.stream)

        m.startRunning()

        Log.d("HaishinWhip", "sessao criada, modo=PUBLISH")
        val codec = try { s.stream.videoSetting.profileLevel.toString() } catch (e: Exception) { "erro: ${e.message}" }
        Log.d("HaishinWhip", "codec=$codec sampleRate=${s.stream.audioSetting.sampleRate} iceCount=${config.iceServers.size}")
        Log.d("HaishinWhip", "SDP/ICE: ok")

        s.connect().getOrThrow()

        Log.d("HaishinWhip", "conectado — transmissao ativa")

    }

    fun stop() {

        runBlocking(kotlinx.coroutines.Dispatchers.IO) {

            try { mixer?.stopRunning() } catch (_: Exception) {}

            try { session?.close()?.getOrNull() } catch (_: Exception) {}

            try { session?.stream?.let { mixer?.unregisterOutput(it) } } catch (_: Exception) {}

            try { session?.stream?.dispose() } catch (_: Exception) {}

            try { cameraSource?.close()?.getOrNull() } catch (_: Exception) {}

            try { audioSource?.close()?.getOrNull() } catch (_: Exception) {}

            try { mixer?.dispose() } catch (_: Exception) {}

        }

        session = null

        mixer = null

        cameraSource = null

        audioSource = null

    }

    suspend fun switchCamera(): Boolean {

        val m = mixer ?: return false

        val newFacing = if (facingMode == FacingMode.USER) FacingMode.ENVIRONMENT else FacingMode.USER

        return try {

            val old = cameraSource

            val newCamId = pickCameraId(newFacing)

            val newCam = if (newCamId.isBlank()) Camera2Source(context) else Camera2Source(context, newCamId)
            newCam.zoomRatio = newCam.zoomRatioRange.lower

            m.attachVideo(0, newCam).getOrThrow()

            cameraSource = newCam

            old?.close()?.getOrNull()

            facingMode = newFacing

            true

        } catch (e: Exception) {

            Log.e("HaishinWhip", "switchCamera falhou: ${e.message}", e)

            false

        }

    }

    private fun pickCameraId(facing: FacingMode): String {

        return try {

            val cm = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager

            val want = if (facing == FacingMode.USER)

                CameraCharacteristics.LENS_FACING_FRONT

            else

                CameraCharacteristics.LENS_FACING_BACK

            for (id in cm.cameraIdList) {

                val chars = cm.getCameraCharacteristics(id)

                if (chars.get(CameraCharacteristics.LENS_FACING) == want) return id

            }

            cm.cameraIdList.firstOrNull() ?: ""

        } catch (e: Exception) {

            Log.w("HaishinWhip", "pickCameraId falhou: ${e.message}")

            ""

        }

    }

}
