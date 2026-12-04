package com.livego.app.services

// Réplica de services/rouletteSound.ts — sons da roleta.
// Web sintetiza via Web Audio; Android usa ToneGenerator (mesmo padrão do
// NotificationSound). Sons: spin (loop curto) e win (arpejo).

object RouletteSound {
    private var toneGen: android.media.ToneGenerator? = null

    fun init() {
        if (toneGen == null) {
            try {
                toneGen = android.media.ToneGenerator(
                    android.media.AudioManager.STREAM_MUSIC, 70,
                )
            } catch (_: Exception) {}
        }
    }

    /** playRouletteSpinSound — tick de roleta em rotação. */
    fun playRouletteSpinSound() {
        init()
        Thread {
            try {
                repeat(6) {
                    toneGen?.startTone(android.media.ToneGenerator.TONE_PROP_BEEP, 60)
                    Thread.sleep(90)
                }
            } catch (_: Exception) {}
        }.start()
    }

    /** playRouletteWinSound — fanfarra curta de vitória. */
    fun playRouletteWinSound() {
        init()
        Thread {
            try {
                val tones = intArrayOf(
                    android.media.ToneGenerator.TONE_CDMA_HIGH_L,
                    android.media.ToneGenerator.TONE_CDMA_MED_L,
                    android.media.ToneGenerator.TONE_CDMA_LOW_L,
                )
                tones.forEach { t ->
                    toneGen?.startTone(t, 140)
                    Thread.sleep(110)
                }
            } catch (_: Exception) {}
        }.start()
    }
}
