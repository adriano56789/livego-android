package com.livego.app.services

import android.util.Log



/**
 * Porta de services/StreamLifecycleManager.ts.
 * Gerenciamento de ciclo de vida de stream é feito por StreamService/StreamPublishService.
 */
object StreamLifecycleManager {
    fun start(streamId: String) { Log.d("Svc", "StreamLifecycleManager.start($streamId)") }
    fun stop(streamId: String) { Log.d("Svc", "StreamLifecycleManager.stop($streamId)") }
    fun pause(streamId: String) { Log.d("Svc", "StreamLifecycleManager.pause($streamId)") }
    fun resume(streamId: String) { Log.d("Svc", "StreamLifecycleManager.resume($streamId)") }
}
