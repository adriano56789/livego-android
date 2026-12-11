package com.livego.app.services.vap

import android.content.Context
import android.graphics.SurfaceTexture
import android.opengl.GLES11Ext
import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.util.Log
import android.view.Surface
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import java.util.concurrent.atomic.AtomicBoolean
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10

private const val TAG = "VapGlRenderer"

/**
 * Porta Android (OpenGL ES 2.0) do renderer WebGL do VAP (Tencent/vap/web).
 * Compõe o mp4 VAP (RGB à esquerda + máscara alfa à direita) com transparência
 * real, sem SDK pago. ExoPlayer decodifica o mp4 para uma SurfaceTexture (OES);
 * a cada frame o shader amostra a região RGB e a região de alfa e emite
 * vec4(rgb, alpha) num SurfaceView transparente.
 */
class VapGlRenderer(
    private val context: Context,
    private val spec: VapGiftSpec,
    private val videoUrl: String,
    private val onDuration: (Long) -> Unit = {},
    private val onVideoEnd: () -> Unit = {},
    private val onLoadError: () -> Unit = {},
) : GLSurfaceView.Renderer {

    private var glSurfaceView: GLSurfaceView? = null
    private var surfaceTexture: SurfaceTexture? = null
    private var oesTextureId: Int = 0
    private val frameAvailable = AtomicBoolean(false)
    private val transformMatrix = FloatArray(16)

    private var program: Int = 0
    private var vertexBuffer: FloatBuffer? = null
    private var aPositionLoc: Int = 0
    private var aTexCoordLoc: Int = 0
    private var aAlphaTexCoordLoc: Int = 0
    private var uVideoLoc: Int = 0
    private var uTransformLoc: Int = 0

    private var exoPlayer: ExoPlayer? = null
    private var released = false

    fun attach(view: GLSurfaceView) {
        glSurfaceView = view
        view.setEGLContextClientVersion(2)
        // config EGL com canal alfa para transparência real
        view.setEGLConfigChooser(8, 8, 8, 8, 16, 0)
        view.setZOrderOnTop(true)
        view.holder.setFormat(android.graphics.PixelFormat.TRANSLUCENT)
        view.setRenderer(this)
        view.renderMode = GLSurfaceView.RENDERMODE_WHEN_DIRTY
    }

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glClearColor(0f, 0f, 0f, 0f)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        // textura OES para o vídeo
        val tex = IntArray(1)
        GLES20.glGenTextures(1, tex, 0)
        oesTextureId = tex[0]
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, oesTextureId)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
        GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)

        surfaceTexture = SurfaceTexture(oesTextureId).apply {
            setOnFrameAvailableListener {
                frameAvailable.set(true)
                glSurfaceView?.requestRender()
            }
        }

        // shaders
        val vs = """
            attribute vec2 a_position;
            attribute vec2 a_texCoord;
            attribute vec2 a_alpha_texCoord;
            uniform mat4 u_transform;
            varying vec2 v_texcoord;
            varying vec2 v_alpha_texCoord;
            void main(void) {
                gl_Position = vec4(a_position, 0.0, 1.0);
                vec4 t1 = u_transform * vec4(a_texCoord, 0.0, 1.0);
                vec4 t2 = u_transform * vec4(a_alpha_texCoord, 0.0, 1.0);
                v_texcoord = t1.xy;
                v_alpha_texCoord = t2.xy;
            }
        """.trimIndent()
        val fs = """
            #extension GL_OES_EGL_image_external : require
            precision mediump float;
            varying vec2 v_texcoord;
            varying vec2 v_alpha_texCoord;
            uniform samplerExternalOES u_image_video;
            void main(void) {
                vec3 rgb = texture2D(u_image_video, v_texcoord).rgb;
                float alpha = texture2D(u_image_video, v_alpha_texCoord).r;
                gl_FragColor = vec4(rgb, alpha);
            }
        """.trimIndent()

        val vsh = compileShader(GLES20.GL_VERTEX_SHADER, vs)
        val fsh = compileShader(GLES20.GL_FRAGMENT_SHADER, fs)
        program = GLES20.glCreateProgram()
        GLES20.glAttachShader(program, vsh)
        GLES20.glAttachShader(program, fsh)
        GLES20.glLinkProgram(program)

        aPositionLoc = GLES20.glGetAttribLocation(program, "a_position")
        aTexCoordLoc = GLES20.glGetAttribLocation(program, "a_texCoord")
        aAlphaTexCoordLoc = GLES20.glGetAttribLocation(program, "a_alpha_texCoord")
        uVideoLoc = GLES20.glGetUniformLocation(program, "u_image_video")
        uTransformLoc = GLES20.glGetUniformLocation(program, "u_transform")

        // vertex buffer (quad) com texcoords das regiões RGB/alfa do spec
        val rgb = computeCoord(spec.rgbFrame[0], spec.rgbFrame[1], spec.rgbFrame[2], spec.rgbFrame[3], spec.videoW.toFloat(), spec.videoH.toFloat())
        val a = computeCoord(spec.aFrame[0], spec.aFrame[1], spec.aFrame[2], spec.aFrame[3], spec.videoW.toFloat(), spec.videoH.toFloat())
        val verts = floatArrayOf(
            -1f, 1f,  rgb[0], rgb[3], a[0], a[3],
             1f, 1f,  rgb[1], rgb[3], a[1], a[3],
            -1f,-1f,  rgb[0], rgb[2], a[0], a[2],
             1f,-1f,  rgb[1], rgb[2], a[1], a[2],
        )
        val bb = ByteBuffer.allocateDirect(verts.size * 4).order(ByteOrder.nativeOrder())
        vertexBuffer = bb.asFloatBuffer().apply { put(verts); position(0) }

        // ExoPlayer → Surface(surfaceTexture)
        exoPlayer = ExoPlayer.Builder(context).setLooper(android.os.Looper.getMainLooper()).build().apply {
            setVideoSurface(Surface(surfaceTexture))
            if (videoUrl.isNotBlank()) {
                setMediaItem(MediaItem.fromUri(videoUrl))
                prepare()
                playWhenReady = true
            }
            addListener(object : Player.Listener {
                override fun onPlaybackStateChanged(state: Int) {
                    if (state == Player.STATE_READY) {
                        val dur = duration
                        if (dur > 0) onDuration(dur)
                    }
                    if (state == Player.STATE_ENDED) onVideoEnd()
                }
                override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                    onLoadError()
                }
            })
        }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
    }

    override fun onDrawFrame(gl: GL10?) {
        if (frameAvailable.compareAndSet(true, false)) {
            try { surfaceTexture?.updateTexImage() } catch (_: Exception) {}
            surfaceTexture?.getTransformMatrix(transformMatrix)
        }

        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT)
        if (program == 0) return

        GLES20.glUseProgram(program)
        GLES20.glUniformMatrix4fv(uTransformLoc, 1, false, transformMatrix, 0)

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0)
        GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, oesTextureId)
        GLES20.glUniform1i(uVideoLoc, 0)

        vertexBuffer?.let { vb ->
            vb.position(0)
            GLES20.glEnableVertexAttribArray(aPositionLoc)
            GLES20.glVertexAttribPointer(aPositionLoc, 2, GLES20.GL_FLOAT, false, 6 * 4, vb)
            vb.position(2)
            GLES20.glEnableVertexAttribArray(aTexCoordLoc)
            GLES20.glVertexAttribPointer(aTexCoordLoc, 2, GLES20.GL_FLOAT, false, 6 * 4, vb)
            vb.position(4)
            GLES20.glEnableVertexAttribArray(aAlphaTexCoordLoc)
            GLES20.glVertexAttribPointer(aAlphaTexCoordLoc, 2, GLES20.GL_FLOAT, false, 6 * 4, vb)
        }
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4)
    }

    fun release() {
        if (released) return
        released = true
        try { exoPlayer?.release() } catch (_: Exception) {}
        exoPlayer = null
        try { surfaceTexture?.release() } catch (_: Exception) {}
        surfaceTexture = null
    }

    private fun computeCoord(x: Float, y: Float, w: Float, h: Float, vw: Float, vh: Float): FloatArray {
        // port of web computeCoord: [x/vw, (x+w)/vw, (vh-y-h)/vh, (vh-y)/vh]
        return floatArrayOf(x / vw, (x + w) / vw, (vh - y - h) / vh, (vh - y) / vh)
    }

    private fun compileShader(type: Int, src: String): Int {
        val s = GLES20.glCreateShader(type)
        GLES20.glShaderSource(s, src)
        GLES20.glCompileShader(s)
        val status = IntArray(1)
        GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, status, 0)
        if (status[0] == 0) {
            Log.e(TAG, "shader compile error: ${GLES20.glGetShaderInfoLog(s)}")
            GLES20.glDeleteShader(s)
            return 0
        }
        return s
    }
}
