package com.livego.app.services

import android.content.Context
import android.util.Log
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await

// Réplica de services/webPushService.ts — push nativo.
// Web: Web Push protocol + VAPID + Service Worker. Android: FCM —
// FirebaseMessaging token registrado no MESMO endpoint do backend
// (/api/notifications/register-token com platform='android').

private const val TAG = "WebPush"

object WebPushService {
    /** isWebPushSupported — FCM sempre disponível em devices com Play Services. */
    fun isPushSupported(context: Context): Boolean =
        com.google.android.gms.common.GoogleApiAvailability
            .getInstance().isGooglePlayServicesAvailable(context) ==
            com.google.android.gms.common.ConnectionResult.SUCCESS

    /** Garante subscription ativa — retorna o token FCM (endpoint). */
    suspend fun ensurePushSubscription(context: Context): String? {
        if (!isPushSupported(context)) return null
        return try {
            val token = FirebaseMessaging.getInstance().token.await()
            if (token.isNullOrEmpty()) {
                Log.w(TAG, "FCM token vazio")
                return null
            }
            // registra no backend (mesmo endpoint do web, platform='android')
            val body = org.json.JSONObject().apply {
                put("subscription", org.json.JSONObject().apply {
                    put("endpoint", token)
                    put("keys", org.json.JSONObject())
                })
                put("platform", "android")
                put("token", token)
            }
            val res = callApi("POST", "/api/notifications/register-token", body)
            if (res.optBoolean("success", true) || res.length() > 0) token else null
        } catch (e: Exception) {
            Log.e(TAG, "ensurePushSubscription falhou: ${e.message}")
            null
        }
    }

    /** Remove subscription no backend. */
    suspend fun unsubscribePush(context: Context) {
        try {
            val token = FirebaseMessaging.getInstance().token.await()
            token?.let {
                callApi("DELETE", "/api/notifications/unregister-token?endpoint=" +
                    java.net.URLEncoder.encode(it, "UTF-8"))
            }
        } catch (e: Exception) {
            Log.w(TAG, "unsubscribePush: ${e.message}")
        }
    }

    /** Push ID do dispositivo (equivalente ao RegistrationID da Tencent). */
    suspend fun getPushRegistrationId(context: Context): String? =
        try { FirebaseMessaging.getInstance().token.await() } catch (_: Exception) { null }
}
