package com.livego.app.services

import com.livego.app.ui.screens.i18n.trRaw

import android.graphics.Bitmap
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.net.URLEncoder

// Réplica de services/documentVerifier.ts — envia a foto do documento ao
// SERVIDOR, que lê a data de nascimento via OCR e devolve attestation
// assinada. Imagem nunca é armazenada. Menor de idade → 403 underage.

private const val TAG = "DocVerifier"

data class DocumentVerification(
    val age: Int,
    val confidence: String, // 'high' | 'medium'
    val attestation: String,
    val side: String? = null,
)

sealed class DocumentVerifyOutcome {
    data class Ok(val data: DocumentVerification) : DocumentVerifyOutcome()
    data class Fail(val reason: String, val message: String, val side: String? = null) : DocumentVerifyOutcome()
    // reason: 'underage' | 'unreadable' | 'error'
}

suspend fun verifyDocumentPhoto(image: Bitmap, guestId: String): DocumentVerifyOutcome {
    return withContext(Dispatchers.IO) {
        try {
            val stream = ByteArrayOutputStream()
            image.compress(Bitmap.CompressFormat.JPEG, 92, stream)
            val bytes = stream.toByteArray()

            val boundary = "----LiveGoBoundary" + System.currentTimeMillis()
            val bos = ByteArrayOutputStream()
            bos.write(("--$boundary\r\nContent-Disposition: form-data; name=\"document\"; filename=\"document.jpg\"\r\nContent-Type: image/jpeg\r\n\r\n").toByteArray(Charsets.UTF_8))
            bos.write(bytes)
            bos.write("\r\n".toByteArray(Charsets.UTF_8))
            bos.write(("--$boundary\r\nContent-Disposition: form-data; name=\"guest_id\"\r\n\r\n$guestId\r\n").toByteArray(Charsets.UTF_8))
            bos.write(("--$boundary--\r\n").toByteArray(Charsets.UTF_8))

            val req = Request.Builder()
                .url(com.livego.app.core.Env.API_BASE_URL + "/api/age-verification/document")
                .post(bos.toByteArray().toRequestBody("multipart/form-data; boundary=$boundary".toMediaTypeOrNull()))
                .build()
            val resp = ApiClientHolder.client.newCall(req).execute()
            val text = resp.body?.string().orEmpty()
            val res = try { JSONObject(text) } catch (_: Exception) { JSONObject() }
            val status = resp.code

            if (res.optBoolean("underage") || status == 403) {
                DocumentVerifyOutcome.Fail(
                    reason = "underage",
                    message = res.optString("error", trRaw("Documento indica menor de idade. O acesso é permitido apenas para maiores de 18 anos.")),
                )
            } else {
                val attestation = res.optString("attestation", "")
                if (res.optBoolean("readable") && attestation.length > 20) {
                    DocumentVerifyOutcome.Ok(
                        DocumentVerification(
                            age = res.optInt("document_age", 0),
                            confidence = if (res.optString("document_confidence") == "high") "high" else "medium",
                            attestation = attestation,
                            side = res.optString("document_side", "").ifEmpty { null },
                        )
                    )
                } else if (status == 422 || res.optBoolean("readable").not() && res.has("readable")) {
                    DocumentVerifyOutcome.Fail(
                        reason = "unreadable",
                        message = res.optString("error", trRaw("Não foi possível ler a data de nascimento do documento. Tente uma foto mais nítida.")),
                        side = res.optString("document_side", "").ifEmpty { null },
                    )
                } else {
                    DocumentVerifyOutcome.Fail(
                        reason = "unreadable",
                        message = res.optString("error", trRaw("Não foi possível ler a data de nascimento do documento. Tente uma foto mais nítida.")),
                        side = res.optString("document_side", "").ifEmpty { null },
                    )
                }
            }
        } catch (e: Exception) {
            Log.w(TAG, "Falha ao verificar documento: ${e.message}")
            DocumentVerifyOutcome.Fail(
                reason = "error",
                message = trRaw("Falha de conexão ao analisar o documento. Tente novamente."),
            )
        }
    }
}
