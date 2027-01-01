package com.livego.app.services

import com.livego.app.ui.screens.i18n.trRaw

import android.util.Log
import org.json.JSONArray
import org.json.JSONObject
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap

// Réplica de services/kbDebug.ts — instrumentação TEMPORÁRIA do teclado
// (somente observação). Web: visualViewport/VirtualKeyboard API/bridge.
// Android: WindowInsets IME + ViewTreeObserver — mesma ideia de ring buffer.
// NÃO altera layout/comportamento. Dump: KbDebug.dump().
// Ativa via SharedPreferences "kbdebug"=true ou KbDebug.setActive(true).

private const val TAG = "KB-DEBUG"
private const val RING_MAX = 300
private const val THROTTLE_MS = 60L

object KbDebug {
    @Volatile private var active = false
    private val ring = Collections.synchronizedList(mutableListOf<JSONObject>())
    private val lastAt = ConcurrentHashMap<String, Long>()

    @Volatile var lastKeyboardReport: JSONObject? = null
        private set

    fun isActive() = active
    fun setActive(v: Boolean) { active = v }

    /** Amostra uma entrada. Silencioso quando desligado. */
    fun debug(tag: String, extra: JSONObject? = null) {
        if (!active) return
        try {
            val now = System.currentTimeMillis()
            val last = lastAt[tag] ?: 0
            if (now - last < THROTTLE_MS) return
            lastAt[tag] = now

            val entry = JSONObject().apply {
                put("t", now)
                put("tag", tag)
                // métricas de janela preenchidas pelo caller via extra
                extra?.let { ex ->
                    val keys = ex.keys()
                    while (keys.hasNext()) {
                        val k = keys.next() as String
                        put(k, ex.opt(k))
                    }
                }
            }
            synchronized(ring) {
                ring.add(entry)
                while (ring.size > RING_MAX) ring.removeAt(0)
            }
            Log.d(TAG, "$tag $entry")
        } catch (_: Exception) {}
    }

    /** Leitura do teclado — altura + fonte + quanto a barra sobe. */
    fun keyboard(report: JSONObject) {
        if (!active) return
        try {
            lastKeyboardReport = report
            val key = "${report.optString("source")}|${report.optInt("height")}|" +
                "${report.optInt("occluded")}|${report.optInt("lift")}|${report.opt("bar") ?: ""}"
            val prevKey = lastAt["__kbd_key"]?.toString()
            if (prevKey == key) return
            lastAt["__kbd_key"] = key.hashCode().toLong()

            val line = "📏 teclado=${report.optInt("height")}px" +
                trRaw(" | fonte=${report.optString("source")}") +
                trRaw(" | barra sobe=${report.optInt("lift")}px") +
                trRaw(" | barra.top=${report.optInt("bar")}") +
                trRaw(" | oculto=${report.optInt("occluded")}px")
            Log.d(TAG, line)
        } catch (_: Exception) {}
    }

    fun dump(): JSONArray {
        synchronized(ring) {
            val arr = JSONArray()
            ring.forEach { arr.put(it) }
            return arr
        }
    }
}
