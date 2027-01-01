package com.livego.app.services

import com.livego.app.ui.screens.i18n.trRaw

import android.util.Log
import org.json.JSONObject

// Réplica de services/snipe.ts — monitor de POSIÇÃO da barra × ALTURA do
// teclado. Web: getBoundingClientRect × visualViewport/VirtualKeyboard.
// Android: mede o gap entre a posição real da barra (em pixels) e onde ela
// DEVERIA estar (altura da tela − IME inset). Responde "a barra está no
// lugar certo?" que o kbDebug não responde.
// Ativa: SharedPreferences "snipe"=true ou Snipe.setActive(true).

private const val TAG = "SNIPE"
private const val THROTTLE_MS = 80L

object Snipe {
    @Volatile private var active = false
    private val hits = mutableMapOf<String, Int>()
    private val lastH = mutableMapOf<String, Int>()
    private var lastReport: JSONObject? = null
    private var lastAt = 0L

    // getters registrados pela UI (barra/composer em pixels)
    var barBottomProvider: (() -> Int?)? = null
    var composerTopProvider: (() -> Int?)? = null

    fun isActive() = active
    fun setActive(v: Boolean) {
        active = v
        if (v) Log.i(TAG, "ATIVO — último relatório: Snipe.report() | contadores: Snipe.hits()")
    }

    /** bump — chamado pelos listeners de insets/foco da Activity. */
    fun bump(source: String, height: Int? = null) {
        if (!active) return
        hits[source] = (hits[source] ?: 0) + 1
        height?.let { lastH[source] = it }
        report(source)
    }

    /** keyboardHeight — mesma precedência do app, só para leitura. */
    fun keyboardHeight(imeInset: Int, layoutHeight: Int, visualViewportGap: Int = 0): Pair<Int, String> {
        if (imeInset > 0) return imeInset to "ime-insets"
        if (visualViewportGap > 0) return visualViewportGap to "visualViewport"
        return 0 to "nenhuma"
    }

    /** report — onde a barra ESTÁ × onde DEVERIA estar × gap em px. */
    fun report(trigger: String, imeInset: Int = 0, layoutHeight: Int = 0) {
        if (!active) return
        val now = System.currentTimeMillis()
        if (now - lastAt < THROTTLE_MS) return
        lastAt = now
        try {
            val (kbH, fonte) = keyboardHeight(imeInset, layoutHeight)
            val vpH = layoutHeight
            val actualBottom = barBottomProvider?.invoke()
            val expectedBottom = vpH - kbH
            val gap = actualBottom?.let { it - expectedBottom }

            lastReport = JSONObject().apply {
                put("gatilho", trigger)
                put("teclado", kbH)
                put("fonte", fonte)
                put("viewport", vpH)
                put("barraBottomReal", actualBottom ?: JSONObject.NULL)
                put("barraBottomEsperado", expectedBottom)
                put("gap", gap ?: JSONObject.NULL)
                put("eventos", JSONObject(hits))
                put("fontesComAltura", JSONObject(lastH))
            }

            val situacao = when {
                kbH == 0 -> trRaw("SEM TECLADO DETECTADO")
                gap == null -> trRaw("SEM BARRA ENCONTRADA")
                kotlin.math.abs(gap) <= 4 -> trRaw("✅ BARRA NO LUGAR CERTO")
                else -> trRaw("❌ BARRA ATRÁS DO TECLADO")
            }
            Log.i(TAG, "$situacao teclado=$kbH($fonte) barra=$actualBottom esperado=$expectedBottom gap=$gap")
        } catch (_: Exception) {}
    }

    fun lastReport(): JSONObject? = lastReport
    fun hits(): Map<String, Int> = hits.toMap()
}
