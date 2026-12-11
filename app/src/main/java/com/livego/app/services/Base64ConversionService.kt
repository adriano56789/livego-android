package com.livego.app.services

import android.util.Base64
import android.util.Log



/**
 * Porta de services/base64ConversionService.ts.
 */
object Base64ConversionService {
    fun toBase64(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.NO_WRAP)

    fun fromBase64(b64: String): ByteArray =
        Base64.decode(b64, Base64.DEFAULT)

    fun dataUrl(mime: String, b64: String): String = "data:$mime;base64,$b64"
}
