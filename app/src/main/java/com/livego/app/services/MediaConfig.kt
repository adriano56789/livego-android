package com.livego.app.services

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.livego.app.core.Env
import java.net.URLEncoder

// Réplica de services/mediaConfig.ts — URLs WHEP/WHIP, quality tiers,
// simulcast layer (NetworkCapabilities no lugar de navigator.connection).

private fun trimSlash(v: String) = v.trimEnd('/')

/** Base HTTP do SRS — ferramentas/config. */
fun getVideoHttpBaseUrl(): String = "${Env.API_BASE_URL}/srs"

/**
 * SRS WHEP Playback URL — idêntico ao web: normaliza 'stream_' e passa pelo
 * proxy nginx /api/rtc/v1/whep/ → SRS:1985.
 */
fun whepPlayUrl(streamId: String): String {
    val normalized = if (streamId.startsWith("stream_")) streamId else "stream_$streamId"
    val base = "${Env.SRS_RTC_BASE_URL}/rtc/v1/whep"
    return "${trimSlash(base)}/?app=live&stream=${URLEncoder.encode(normalized, "UTF-8")}"
}

/** WHEP por QUALIDADE — ladder do transcode FFmpeg (_t360/_t240). */
fun whepPlayUrlForQuality(streamId: String, quality: String): String {
    val q = (quality.ifEmpty { "auto" }).lowercase()
    val tier = when (q) { "360p" -> "_t360"; "240p" -> "_t240"; else -> "" }
    val normalized = if (streamId.startsWith("stream_")) streamId else "stream_$streamId"
    return whepPlayUrl(if (tier.isNotEmpty()) "${normalized}${tier}" else normalized)
}

/** URL absoluta — no Android a base já é absoluta (Env.API_BASE_URL). */
fun resolveAbsoluteUrl(url: String): String = url

/**
 * SRS WHIP Publish URL — mesmo formato do web.
 */
fun whipPublishUrl(streamKey: String): String {
    val normalized = if (streamKey.startsWith("stream_")) streamKey else "stream_$streamKey"
    val base = "${Env.SRS_RTC_BASE_URL}/rtc/v1/whip"
    return "${trimSlash(base)}/?app=live&stream=${URLEncoder.encode(normalized, "UTF-8")}"
}

/**
 * pickSimulcastLayer — mesma régua do web:
 *   rede fraca/2g/saveData → 0 (low); 3g → 1 (mid); resto → null (high default).
 * Equivalente Android: NetworkCapabilities (TRANSPORT_CELLULAR + linkDownstreamBandwidthKbps).
 */
fun pickSimulcastLayer(context: Context?): Int? {
    if (context == null) return null
    return try {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return null
        val net = cm.activeNetwork ?: return null
        val caps = cm.getNetworkCapabilities(net) ?: return null
        val linkKbps = caps.linkDownstreamBandwidthKbps
        when {
            linkKbps in 1 until 1500 -> 0          // ~2g/edge
            linkKbps in 1500 until 4000 -> 1       // ~3g
            else -> null                            // 4g/wifi → camada default (high)
        }
    } catch (_: Exception) { null }
}
