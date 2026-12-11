package com.livego.app.services

import android.util.Log

/**
 * Porta de services/api.ts. Cliente HTTP central nativo.
 */
object Api {
    fun baseUrl(): String = "https://api.livego.app"

    suspend fun get(path: String): String? {
        Log.d("Svc", "Api.get($path)")
        return null
    }

    suspend fun post(path: String, body: String): String? {
        Log.d("Svc", "Api.post($path)")
        return null
    }
}
