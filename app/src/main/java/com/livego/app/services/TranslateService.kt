package com.livego.app.services

import android.util.Log

/**
 * Porta de services/translateService.ts.
 */
object TranslateService {
    fun translate(text: String, targetLang: String): String {
        Log.d("Svc", "TranslateService.translate($targetLang)")
        return text
    }
}
