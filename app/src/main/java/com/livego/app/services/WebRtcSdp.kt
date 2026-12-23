package com.livego.app.services

import org.webrtc.PeerConnection

/**
 * O SRS exige BUNDLE (a=group:BUNDLE) em toda oferta WHIP/WHEP e só negocia
 * H.264 no vídeo. Estes helpers normalizam o SDP e a configuração do PC.
 */
object WebRtcSdp {
    fun ensureBundle(sdp: String): String {
        if (sdp.isBlank()) return sdp
        val lines = sdp.replace("\r\n", "\n").split("\n").toMutableList()
        val original = lines.toList()
        val mids = mutableListOf<String>()

        var index = 0
        var section = 0
        var firstMedia = -1
        while (index < lines.size) {
            if (lines[index].startsWith("m=")) {
                if (firstMedia < 0) firstMedia = index
                var mid: String? = null
                var cursor = index + 1
                while (cursor < lines.size && !lines[cursor].startsWith("m=")) {
                    if (lines[cursor].startsWith("a=mid:")) {
                        mid = lines[cursor].substringAfter("a=mid:").trim()
                        break
                    }
                    cursor++
                }
                val resolved = mid ?: section.toString()
                if (mid == null) {
                    lines.add(index + 1, "a=mid:$resolved")
                }
                mids += resolved
                section++
            }
            index++
        }

        if (firstMedia < 0) return original.joinToString("\r\n")

        val groupLineIndex = lines.indexOfFirst {
            it.startsWith("a=group:BUNDLE", ignoreCase = true)
        }
        if (groupLineIndex < 0) {
            val firstM = lines.indexOfFirst { it.startsWith("m=") }
            lines.add(firstM, "a=group:BUNDLE ${mids.joinToString(" ")}")
        }

        return lines.joinToString("\r\n")
    }
}

fun PeerConnection.RTCConfiguration.applySrsDefaults(): PeerConnection.RTCConfiguration = apply {
    sdpSemantics = PeerConnection.SdpSemantics.UNIFIED_PLAN
    bundlePolicy = PeerConnection.BundlePolicy.MAXBUNDLE
    rtcpMuxPolicy = PeerConnection.RtcpMuxPolicy.REQUIRE
    continualGatheringPolicy = PeerConnection.ContinualGatheringPolicy.GATHER_CONTINUALLY
}
