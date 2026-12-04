package com.livego.app.services

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import com.livego.app.core.Env

// Réplica de services/notificationSound.ts — "ding" estilo WhatsApp.
// Web usa Web Audio API (2 osciladores); Android toca um tom curto via
// ToneGenerator — mesmo resultado auditivo, zero assets externos.

object NotificationSound {
    private var toneGen: android.media.ToneGenerator? = null
    private var soundPool: SoundPool? = null
    private var loadedId = 0
    private var context: Context? = null

    fun init(context: Context) {
        this.context = context.applicationContext
        try {
            toneGen = android.media.ToneGenerator(
                android.media.AudioManager.STREAM_NOTIFICATION,
                80,
            )
        } catch (_: Exception) {}
    }

    /** playMessageNotificationSound — dois tons (ping→dong). */
    fun playMessageNotificationSound() {
        // ping (880→660) depois dong (660→523) — ToneGenerator suporta sequências
        Thread {
            try {
                toneGen?.startTone(android.media.ToneGenerator.TONE_CDMA_PIP, 120)
                Thread.sleep(70)
                toneGen?.startTone(android.media.ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 140)
            } catch (_: Exception) {}
        }.start()
    }

    fun stopNotificationSounds() {
        try { toneGen?.release(); toneGen = null } catch (_: Exception) {}
    }
}
