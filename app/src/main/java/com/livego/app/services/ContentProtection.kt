package com.livego.app.services

import android.app.Activity
import android.view.WindowManager
import org.json.JSONObject

// Réplica de services/contentProtection.ts — proteção contra captura.
// Regra de ouro: NUNCA bloqueia ENVIO de mídia; bloqueia CAPTURA
// (screenshot, gravação, download, compartilhamento) — reforçado p/ +18.
//
// Web: bloqueia contextmenu/print/screen capture API + marca d'água.
// Android: FLAG_SECURE na janela (bloqueia screenshot/screen record do
// SISTEMA — mais forte que a web) + denúncia de tentativa de captura via
// WindowManager + callback de segurança.
// Limite honesto: root/magisk screenshots ainda capturam — mitigado por
// FLAG_SECURE + denúncia. Não há como impedir 100%.

object ContentProtection {
    data class ProtectionContext(
        val userId: String? = null,
        val userName: String? = null,
        val streamId: String? = null,
        val hostId: String? = null,
    )

    private var context: ProtectionContext = ProtectionContext()
    private var armed = false
    private var activity: Activity? = null
    private var secureFlagSet = false

    var onCaptureAttempt: ((ProtectionContext) -> Unit)? = null

    /** setProtectionContext — chamado pela StreamRoom ao montar. */
    fun setProtectionContext(ctx: ProtectionContext) {
        context = ctx
        armed = ctx.streamId != null
        if (armed) activity?.let { applySecureFlag(it, true) }
    }

    fun attach(activity: Activity) {
        this.activity = activity
        if (armed) applySecureFlag(activity, true)
    }

    fun detach(activity: Activity) {
        if (this.activity === activity) {
            applySecureFlag(activity, false)
            this.activity = null
        }
    }

    /** Aplica/remove FLAG_SECURE — bloqueia screenshot + screen record. */
    private fun applySecureFlag(act: Activity, enable: Boolean) {
        try {
            if (enable) {
                act.window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
                secureFlagSet = true
            } else {
                act.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
                secureFlagSet = false
            }
        } catch (e: Exception) {
            android.util.Log.w("ContentProtection", "FLAG_SECURE falhou: ${e.message}")
        }
    }

    /** reportCaptureAttempt — equivalente ao POST de denúncia do web. */
    suspend fun reportCaptureAttempt() {
        if (!armed) return
        try {
            val body = JSONObject().apply {
                put("type", "capture_attempt")
                put("userId", context.userId)
                put("userName", context.userName)
                put("streamId", context.streamId)
                put("hostId", context.hostId)
                put("platform", "android")
            }
            callApi("POST", "/api/streams/${context.streamId}/capture-attempt", body)
        } catch (_: Exception) {}
        onCaptureAttempt?.invoke(context)
    }
}
