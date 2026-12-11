package com.livego.app.services

import android.util.Log

/**
 * Porta de services/StreamEndConsolidator.ts.
 */
object StreamEndConsolidator {
    fun consolidate(streamId: String, onDone: (Boolean) -> Unit = {}) {
        Log.d("Svc", "StreamEndConsolidator.consolidate($streamId) (no-op nativo)")
        onDone(true)
    }
}
