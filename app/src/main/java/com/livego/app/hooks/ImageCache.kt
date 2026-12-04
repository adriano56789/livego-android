package com.livego.app.hooks

import com.livego.app.data.ApiClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.File

// Réplica de hooks/useImageCache.ts + services/base64ConversionService.ts.
// Web: tudo no banco (POST /convert/base64, /convert/batch, /convert/detect).
// Aqui: mesmos endpoints via ApiClient (Retrofit não cobre esses paths — usa
// chamada HTTP direta no mesmo client).

object ImageApi {
    private val json = "application/json; charset=utf-8".toMediaTypeOrNull()

    private suspend fun post(path: String, body: JSONObject): JSONObject {
        val url = com.livego.app.core.Env.API_BASE_URL + path
        val req = okhttp3.Request.Builder().url(url)
            .post(body.toString().toRequestBody(json))
            .header("Content-Type", "application/json")
            .apply { com.livego.app.data.TokenStore.token?.let { header("Authorization", "Bearer $it") } }
            .build()
        ApiClient.httpClient.newCall(req).execute().use { resp ->
            val text = resp.body?.string().orEmpty()
            return if (text.isNotEmpty()) JSONObject(text) else JSONObject()
        }
    }

    suspend fun convertBase64(data: String): JSONObject = post("/convert/base64", JSONObject().put("data", data))
    suspend fun convertBatch(items: org.json.JSONArray): JSONObject = post("/convert/batch", JSONObject().put("items", items))
    suspend fun detectBase64(data: String): JSONObject = post("/convert/detect", JSONObject().put("data", data))
    suspend fun processObject(obj: JSONObject): JSONObject = post("/api/images/process", obj)
}

class ImageCache {
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    /** getImageUrl — data: URIs passam direto (web retorna o original até converter). */
    fun getImageUrl(url: String): String = url

    suspend fun processObject(data: JSONObject): JSONObject {
        _isLoading.value = true
        return try {
            ImageApi.processObject(data)
        } catch (e: Exception) {
            data
        } finally { _isLoading.value = false }
    }

    suspend fun uploadImage(file: File): String? {
        _isLoading.value = true
        return try {
            val body = MultipartBody.Builder().setType(MultipartBody.FORM)
                .addFormDataPart("image", file.name, file.asRequestBody("image/*".toMediaTypeOrNull()))
                .build()
            val url = com.livego.app.core.Env.API_BASE_URL + "/api/images/upload"
            val req = okhttp3.Request.Builder().url(url).post(body)
                .header("Content-Type", "multipart/form-data")
                .apply { com.livego.app.data.TokenStore.token?.let { header("Authorization", "Bearer $it") } }
                .build()
            ApiClient.httpClient.newCall(req).execute().use { resp ->
                val text = resp.body?.string().orEmpty()
                if (resp.isSuccessful && text.isNotEmpty()) {
                    JSONObject(text).optString("url").takeIf { it.isNotEmpty() }
                } else null
            }
        } catch (e: Exception) {
            null
        } finally { _isLoading.value = false }
    }
}
