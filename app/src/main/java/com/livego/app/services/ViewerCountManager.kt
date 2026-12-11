package com.livego.app.services

import android.util.Log



/**
 * Porta de services/ViewerCountManager.ts.
 * Contagem de viewers é recebida via eventos de socket do backend.
 */
object ViewerCountManager {
    fun update(streamId: String, count: Int) { Log.d("Svc", "ViewerCountManager.update($streamId,$count)") }
    fun get(streamId: String): Int = 0
}
