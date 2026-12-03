package com.livego.app.beauty

import android.content.Context
import android.util.AttributeSet
import android.view.ViewGroup
import android.widget.LinearLayout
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
 */
class BeautySession(context: Context) : TEPanelViewCallback, CustomTextureProcessor {

    val root: LinearLayout = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        layoutParams = ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
    }

    private val cameraView = GLCameraXView(context)
    private var panelView: TEPanelView? = null
    private var beautyKit: TEBeautyKit? = null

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
                error = "Licença XMagic inválida ($result): $reason"
                val msg = error
                postMain { onLicenseError?.invoke(msg ?: "Licença XMagic inválida") }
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

        TEBeautyKit.setTELicense(
            context.applicationContext,
            LicenseConstant.XMAGIC_LICENSE_URL,
            LicenseConstant.XMAGIC_LICENSE_KEY,
            licenseListener
        )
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
        cameraView.startPreview()
        beautyKit?.onResume()
    }

    fun stop() {
        cameraView.stopPreview()
        beautyKit?.onPause()
    }

    fun release() {
        cameraView.release()
        beautyKit?.onDestroy()
        beautyKit = null
        panelView = null
        ready = false
    }

    fun switchCamera() = cameraView.switchCamera()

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
