package com.livego.app.services

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.livego.app.services.LiveGoDebug
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

data class TurnServer(
    val urls: List<String>,
    val username: String,
    val credential: String,
)

data class IceConfig(
    val stunUrls: List<String>,
    val turnServers: List<TurnServer>,
)

/**
 * Monta a lista de URLs no formato aceito pelo HaishinKit/libdatachannel.
 * O TURN precisa de `user:password@host` embutido; username/credential vão
 * URL-encoded porque o username HMAC do coturn tem o formato `<expiração>:<userId>`.
 */
fun IceConfig?.iceServerUrls(): List<String> {
    val result = mutableListOf<String>()
    if (this != null) {
        result += stunUrls.filter { it.isNotBlank() }
        turnServers.forEach { server ->
            val expanded = server.urls.flatMap { raw ->
                if (raw.contains("transport=udp", ignoreCase = true)) {
                    listOf(raw, raw.replace("transport=udp", "transport=tcp", ignoreCase = true))
                } else {
                    listOf(raw)
                }
            }
            result += TurnServer(expanded, server.username, server.credential).urlsWithCredentials()
        }
    }
    if (result.isEmpty()) result += com.livego.app.core.Env.defaultStunUrls
    return result.distinct()
}

private fun TurnServer.urlsWithCredentials(): List<String> {
    if (username.isBlank() || credential.isBlank()) return emptyList()
    val encUser = java.net.URLEncoder.encode(username, "UTF-8")
    val encCred = java.net.URLEncoder.encode(credential, "UTF-8")
    return urls.mapNotNull { raw ->
        val url = raw.trim()
        if (url.isEmpty()) return@mapNotNull null
        val schemeEnd = url.indexOf(':')
        if (schemeEnd <= 0) return@mapNotNull url
        val scheme = url.substring(0, schemeEnd)
        val rest = url.substring(schemeEnd + 1).removePrefix("//")
        if (rest.contains("@")) url else "$scheme:$encUser:$encCred@$rest"
    }
}

/**
 * Cliente WHIP via OkHttp — equivalente ao fetch() do web.
 */
class WhipClient(private val httpClient: OkHttpClient) {
    data class WhipSession(
        val answerSdp: String,
        val resourceUrl: String?,
    )

    suspend fun publish(
        endpoint: String,
        offerSdp: String,
        bearerToken: String? = null,
    ): WhipSession = withContext(Dispatchers.IO) {
        android.util.Log.d("WhipClient", "POST $endpoint (sdp ${offerSdp.length} chars)")
        val body = offerSdp.toRequestBody("application/sdp".toMediaType())
        val requestBuilder = Request.Builder()
            .url(endpoint)
            .post(body)
            .header("Accept", "application/sdp")
        bearerToken?.takeIf { it.isNotBlank() }?.let {
            requestBuilder.header("Authorization", "Bearer $it")
        }
        val startedAt = System.currentTimeMillis()
        LiveGoDebug.log("WHIP", "POST $endpoint (offer ${offerSdp.length} chars, token=${if (bearerToken.isNullOrBlank()) "none" else "yes"})")
        httpClient.newCall(requestBuilder.build()).execute().use { response ->
            val respBody = response.body?.string().orEmpty()
            android.util.Log.d("WhipClient", "resposta HTTP ${response.code} body=${respBody.length} chars location=${response.header("Location")}")
            LiveGoDebug.log("WHIP", "resposta HTTP ${response.code} em ${System.currentTimeMillis() - startedAt}ms, ${respBody.length} chars, location=${response.header("Location")}")
            if (!response.isSuccessful) {
                LiveGoDebug.error("WHIP", "SRS recusou: ${response.code} | ${respBody.take(2000)}")
                error("WHIP falhou: ${response.code} " + respBody)
            }
            LiveGoDebug.log("WHIP", "SRS aceitou, answer ${respBody.length} chars")
            LiveGoDebug.log("WHIP", "answer headers: ${respBody.lines().take(40).joinToString(" | ").take(1500)}")
            if (respBody.isBlank()) error("SRS retornou SDP vazio")
            WhipSession(
                answerSdp = respBody,
                resourceUrl = response.header("Location"),
            )
        }
    }

    suspend fun delete(resourceUrl: String) {
        withContext(Dispatchers.IO) {
            LiveGoDebug.log("WHIP", "DELETE $resourceUrl")
            val request = Request.Builder().url(resourceUrl).delete().build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful && response.code != 404) {
                    LiveGoDebug.error("WHIP", "fechar falhou: ${response.code}")
                    error("Falha ao fechar WHIP: ${response.code}")
                }
            }
        }
    }
}
