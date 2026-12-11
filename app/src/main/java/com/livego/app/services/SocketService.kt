package com.livego.app.services

import android.util.Log



/**
 * Porta de services/socketService.ts.
 * Conexão socket no app nativo é gerenciada por WebApi/SocketBridge do backend.
 */
object SocketService {
    fun connect(url: String) { Log.d("Svc", "SocketService.connect($url)") }
    fun disconnect() { Log.d("Svc", "SocketService.disconnect()") }
    fun emit(event: String, payload: Any? = null) { Log.d("Svc", "SocketService.emit($event)") }
    fun on(event: String, handler: (Any?) -> Unit) { Log.d("Svc", "SocketService.on($event)") }
}
