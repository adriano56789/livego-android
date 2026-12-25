package com.livego.app.services

object SdpBundleFixer {
    fun ensureBundle(sdp: String): String {
        if (sdp.contains("a=group:BUNDLE")) return sdp
        val mids = sdp.lines()
            .filter { it.trim().startsWith("a=mid:") }
            .map { it.trim().removePrefix("a=mid:").trim() }
            .filter { it.isNotBlank() }
        if (mids.isEmpty()) return sdp
        val groupLine = "a=group:BUNDLE " + mids.joinToString(" ")
        val idx = sdp.indexOf("\nm=")
        if (idx < 0) return sdp
        return sdp.substring(0, idx + 1) + groupLine + "\r\n" + sdp.substring(idx + 1)
    }
}
