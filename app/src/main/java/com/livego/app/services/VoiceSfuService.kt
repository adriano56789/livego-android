package com.livego.app.services

import android.util.Log



/**
 * Porta de services/VoiceSfuService.ts.
 * SFU de voz no app nativo é tratado por LiveKitVoiceService.
 */
object VoiceSfuService {
    fun connect(roomId: String) { Log.d("Svc", "VoiceSfuService.connect($roomId)") }
    fun disconnect() { Log.d("Svc", "VoiceSfuService.disconnect()") }
}
