package com.livego.app.services

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

// Réplica de services/notificationService.ts — wrapper de permissão +
// registro de token. Web: Notification.requestPermission + Web Push.
// Android: POST_NOTIFICATIONS (API 33+) + FCM via WebPushService.

typealias NotifPermissionStatus = String // 'granted' | 'denied' | 'default' | 'unsupported' | 'error'

object NotificationService {
    fun permissionStatus(context: Context): NotifPermissionStatus {
        if (!WebPushService.isPushSupported(context)) return "unsupported"
        return if (Build.VERSION.SDK_INT >= 33) {
            val granted = ContextCompat.checkSelfPermission(
                context, android.Manifest.permission.POST_NOTIFICATIONS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            if (granted) "granted"
            else if (shouldShowRequest(context)) "default" else "denied"
        } else "granted" // pré-33 sempre concedida
    }

    private fun shouldShowRequest(context: Context): Boolean = true // simplificação

    /** initNotifications — boot do app; registra token se já permitido. */
    suspend fun initNotifications(context: Context, userId: String): NotifPermissionStatus {
        val status = permissionStatus(context)
        if (status == "granted") {
            WebPushService.ensurePushSubscription(context)
        }
        return status
    }

    /** requestNotificationPermission — DEVE ser chamado dentro de gesto
     *  do usuário (toque em botão/toggle) — igual ao web. */
    suspend fun requestNotificationPermission(context: Context, userId: String): NotifPermissionStatus {
        val status = permissionStatus(context)
        if (status == "granted") {
            WebPushService.ensurePushSubscription(context)
            return "granted"
        }
        if (status == "denied" || status == "unsupported") return status
        // 'default' → o caller deve disparar o pedido de permissão do SO
        // (ActivityResultContracts.RequestPermission) e chamar de novo.
        return "default"
    }

    /** Chamado após o usuário responder o prompt do SO. */
    suspend fun onPermissionResult(context: Context, granted: Boolean, userId: String): NotifPermissionStatus {
        return if (granted) {
            val endpoint = WebPushService.ensurePushSubscription(context)
            if (endpoint != null) "granted" else "error"
        } else "denied"
    }

    suspend fun unregisterToken(context: Context) {
        WebPushService.unsubscribePush(context)
    }

    suspend fun getRegistrationId(context: Context): String? =
        WebPushService.getPushRegistrationId(context)

    /** revokeNotification — envia push de revogação (equivalente MESSAGE_REVOKED). */
    suspend fun revokeNotification(tag: String, userId: String) {
        try {
            callApi("POST", "/api/notifications/revoke",
                org.json.JSONObject().put("tag", tag).put("userId", userId))
        } catch (_: Exception) {}
    }
}
