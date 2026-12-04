package com.livego.app.services

import android.content.Context
import android.graphics.Bitmap
import android.media.Image
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

// Réplica de services/ageEstimator.ts — envia o crop do rosto ao SERVIDOR
// para estimativa de idade (ONNX no backend). A attestation JWT assinada é
// exigida pelo /verify — o client não pode declarar idade falsa.
// Imagem NUNCA é armazenada no servidor (buffer descartado pós-inferência).

private const val TAG = "AgeEstimator"

data class AgeEstimate(
    val age: Int,
    val confidence: Double,
    val attestation: String,
)

/**
 * Envia o crop quadrado do rosto (bitmap 224×224) para o servidor estimar
 * a idade. Retorna null em falha — o caller falha fechado.
 */
suspend fun estimateAge(crop: Bitmap, guestId: String): AgeEstimate? {
    return try {
        val stream = java.io.ByteArrayOutputStream()
        crop.compress(Bitmap.CompressFormat.JPEG, 92, stream)
        val bytes = stream.toByteArray()
        // multipart com 'image' + 'guest_id'
        val boundary = "----LiveGoBoundary" + System.currentTimeMillis()
        val bos = java.io.ByteArrayOutputStream()
        bos.write(("--$boundary\r\nContent-Disposition: form-data; name=\"image\"; filename=\"face.jpg\"\r\nContent-Type: image/jpeg\r\n\r\n").toByteArray(Charsets.UTF_8))
        bos.write(bytes)
        bos.write("\r\n".toByteArray(Charsets.UTF_8))
        bos.write(("--$boundary\r\nContent-Disposition: form-data; name=\"guest_id\"\r\n\r\n$guestId\r\n").toByteArray(Charsets.UTF_8))
        bos.write(("--$boundary--\r\n").toByteArray(Charsets.UTF_8))

        val req = okhttp3.Request.Builder()
            .url(com.livego.app.core.Env.API_BASE_URL + "/api/age-verification/estimate-age")
            .post(bos.toByteArray().toRequestBody("multipart/form-data; boundary=$boundary".toMediaTypeOrNull()))
            .build()
        val res = kotlinx.coroutines.withContext(Dispatchers.IO) {
            ApiClientHolder.client.newCall(req).execute().use { resp ->
                try { JSONObject(resp.body?.string().orEmpty()) } catch (_: Exception) { JSONObject() }
            }
        }
        val attestation = res.optString("attestation", "")
        val estAge = res.optDouble("estimated_age", Double.NaN)
        if (!estAge.isNaN() && attestation.length > 20) {
            AgeEstimate(
                age = estAge.toInt(),
                confidence = res.optDouble("age_confidence", 0.0),
                attestation = attestation,
            )
        } else null
    } catch (e: Exception) {
        Log.w(TAG, "Falha ao estimar idade no servidor: ${e.message}")
        null
    }
}
