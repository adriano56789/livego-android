package com.livego.app.services

import android.util.Log

/**
 * Porta de services/SRSReconciler.ts.
 */
object SRSReconciler {
    fun reconcile(streamId: String, onDone: (Boolean) -> Unit = {}) {
        Log.d("Svc", "SRSReconciler.reconcile($streamId) (no-op nativo)")
        onDone(true)
    }
}
