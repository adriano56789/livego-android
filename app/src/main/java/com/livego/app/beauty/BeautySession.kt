package com.livego.app.beauty

import android.content.Context
import android.content.ContextWrapper
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import com.tencent.demo.opengl.view.CameraSize
import com.tencent.demo.opengl.view.CustomTextureProcessor
import com.tencent.demo.opengl.view.GLCameraXView
import com.tencent.effect.beautykit.TEBeautyKit
import com.tencent.effect.beautykit.config.EffectPlan
import com.tencent.effect.beautykit.config.TEUIConfig
import com.tencent.effect.beautykit.model.TEUIProperty
import com.tencent.effect.beautykit.view.panelview.TEPanelView
import com.tencent.effect.beautykit.view.panelview.TEPanelViewCallback
import com.tencent.xmagic.XmagicConstant

/**
 * Sessão de beleza: câmera GL + XMagic (TEBeautyKit) + painel de efeitos.
 * Equivalente ao TECameraBaseActivity do TEBeautyDemo, adaptado para Compose
 * (o preview é embutido via AndroidView e o painel fica na base da tela).
 *
 * Sem licença XMagic válida, cai no modo "raw": PreviewView do CameraX mostra
 * a câmera direto (mesmo comportamento do web, que nunca trava sem licença).
 */
class BeautySession(context: Context) : TEPanelViewCallback, CustomTextureProcessor {

    private val viewCtx: Context = context

    val root: LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }

    private val cameraView = GLCameraXView(context)
    private val previewView = PreviewView(context).apply {
        layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        )
        scaleType = PreviewView.ScaleType.FILL_CENTER
        visibility = View.GONE
    }
    private var panelView: TEPanelView? = null
    private var beautyKit: TEBeautyKit? = null

    // Modo raw (sem licença): PreviewView + CameraX no lugar do pipeline GL.
    @Volatile private var rawMode = false
    private var cameraProvider: ProcessCameraProvider? = null
    private var rawBound = false
    private var lensFacing = CameraSelector.LENS_FACING_FRONT

    @Volatile var ready = false
        private set
    @Volatile var error: String? = null
        private set

    /** Callbacks invocados na main thread quando a licença resolve ou a câmera falha. */
    var onReady: (() -> Unit)? = null
    var onLicenseError: ((String) -> Unit)? = null
    var onCameraError: (() -> Unit)? = null

    private val mainHandler = android.os.Handler(android.os.Looper.getMainLooper())

    private fun postMain(block: () -> Unit) = mainHandler.post(block)

    private val licenseListener = object : com.tencent.xmagic.telicense.TELicenseCheck.TELicenseCheckListener {
        override fun onLicenseCheckFinish(result: Int, reason: String?) {
            if (result == 0) {
                TEBeautyKit.create(context.applicationContext, XmagicConstant.EffectMode.PRO) { kit ->
                    beautyKit = kit
                    initPanel(context, kit)
                    ready = true
                    postMain { onReady?.invoke() }
                }
            } else {
                // Sem licença válida: câmera crua via CameraX PreviewView —
                // a prévia nunca pode ficar preta/verde (igual ao web).
                error = "Efeitos de beleza indisponíveis — câmera sem efeitos"
                val msg = error
                postMain {
                    onLicenseError?.invoke(msg ?: "Licença XMagic indisponível")
                    enterRawMode()
                    ready = true
                    onReady?.invoke()
                }
            }
        }
    }

    init {
        cameraView.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        )
        cameraView.setCameraSize(CameraSize.size1080)
        cameraView.setCustomTextureProcessor(this)
        cameraView.setGlCameraXViewErrorListener {
            postMain { onCameraError?.invoke() }
        }
        root.addView(cameraView)
        root.addView(previewView)

        TEBeautyKit.setTELicense(
            context.applicationContext,
            LicenseConstant.XMAGIC_LICENSE_URL,
            LicenseConstant.XMAGIC_LICENSE_KEY,
            licenseListener
        )
    }

    private fun enterRawMode() {
        if (rawMode) return
        rawMode = true
        cameraView.visibility = View.GONE
        previewView.visibility = View.VISIBLE
    }

    private fun findLifecycleOwner(ctx: Context): LifecycleOwner? {
        var c: Context? = ctx
        while (c is ContextWrapper) {
            if (c is LifecycleOwner) return c
            c = c.baseContext
        }
        return null
    }

    /** Liga o preview cru do CameraX (câmera frontal, fallback traseira). */
    private fun bindRawPreview() {
        if (rawBound) return
        val owner = findLifecycleOwner(viewCtx) ?: return
        val future = ProcessCameraProvider.getInstance(viewCtx)
        future.addListener({
            try {
                val provider = future.get()
                cameraProvider = provider
                val selector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing).build()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }
                provider.unbindAll()
                provider.bindToLifecycle(owner, selector, preview)
                rawBound = true
            } catch (e: Exception) {
                if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                    lensFacing = CameraSelector.LENS_FACING_BACK
                    bindRawPreview()
                } else {
                    android.util.Log.e("BeautySession", "bindRawPreview falhou", e)
                    postMain { onCameraError?.invoke() }
                }
            }
        }, ContextCompat.getMainExecutor(viewCtx))
    }

    private fun initPanel(context: Context, kit: TEBeautyKit) {
        TEUIConfig.getInstance().setPanelViewResAndEffectPlanName(
            "beauty_panel/index.json", EffectPlan.S1_07
        )
        val panel = TEPanelView(context)
        panel.setTEPanelViewCallback(this)
        panel.setupWithTEBeautyKit(kit)
        panel.showView(this)
        panel.layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        root.addView(panel)
        panelView = panel
    }

    fun start() {
        if (rawMode) bindRawPreview() else cameraView.startPreview()
        beautyKit?.onResume()
    }

    fun stop() {
        if (rawMode) {
            cameraProvider?.unbindAll()
            rawBound = false
        } else {
            cameraView.stopPreview()
        }
        beautyKit?.onPause()
    }

    fun release() {
        cameraProvider?.unbindAll()
        cameraProvider = null
        rawBound = false
        cameraView.release()
        beautyKit?.onDestroy()
        beautyKit = null
        panelView = null
        ready = false
    }

    fun switchCamera() {
        if (rawMode) {
            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_FRONT)
                CameraSelector.LENS_FACING_BACK else CameraSelector.LENS_FACING_FRONT
            cameraProvider?.unbindAll()
            rawBound = false
            bindRawPreview()
        } else {
            cameraView.switchCamera()
        }
    }

    /** Mostra/oculta o painel de efeitos (TEPanelView) sem destruir a sessão.
     *  Equivalente ao botão "Efeitos de Beleza" do StreamToolsPanel web. */
    fun setPanelVisible(visible: Boolean) {
        panelView?.visibility = if (visible) android.view.View.VISIBLE else android.view.View.GONE
    }

    fun isPanelVisible(): Boolean = panelView?.visibility == android.view.View.VISIBLE

    // ---- CustomTextureProcessor ----
    override fun onGLContextCreated() {}
    override fun onCustomProcessTexture(textureId: Int, textureWidth: Int, textureHeight: Int): Int =
        beautyKit?.process(textureId, textureWidth, textureHeight) ?: textureId
    override fun onGLContextDestroy() {
        beautyKit?.onDestroy()
    }

    // ---- TEPanelViewCallback ----
    override fun onClickCustomSeg(uiProperty: TEUIProperty) {}
    override fun onCameraClick() {}
    override fun onUpdateEffected(sdkParams: MutableList<TEUIProperty.TESDKParam>?) {}
    override fun onEffectStateChange(effectState: TEBeautyKit.EffectState?) {}
    override fun onTitleClick(uiProperty: TEUIProperty) {}
}
