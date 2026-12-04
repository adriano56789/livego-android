package com.livego.app.services

import android.content.Context
import com.livego.app.core.Env
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

// Helper genérico equivalente ao callApi() do web (services/api.ts) para os
// services que precisam de GET/POST JSON fora dos endpoints Retrofit.
// Usa ApiClient.httpClient → mesmo OkHttp + interceptor de auth.

suspend fun callApi(method: String, path: String, body: Any? = null): JSONObject =
    withContext(Dispatchers.IO) {
        val url = if (path.startsWith("http")) path else Env.API_BASE_URL + path
        val reqBuilder = Request.Builder().url(url)
        when (method.uppercase()) {
            "GET" -> reqBuilder.get()
            "DELETE" -> reqBuilder.delete()
            else -> {
                val json = when (body) {
                    is JSONObject -> body.toString()
                    is String -> body
                    null -> "{}"
                    else -> JSONObject(body as Map<*, *>).toString()
                }
                reqBuilder.method(method, json.toRequestBody("application/json".toMediaTypeOrNull()))
            }
        }
        ApiClientHolder.client.newCall(reqBuilder.build()).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            val parsed = try { JSONObject(text) } catch (_: Exception) { JSONObject() }
            if (!resp.isSuccessful) {
                parsed.put("__httpStatus", resp.code)
                parsed.put("__httpError", true)
            }
            parsed
        }
    }

object ApiClientHolder {
    val client get() = com.livego.app.data.ApiClient.httpClient
}
