package com.livego.app.services

import android.util.Log
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentLinkedDeque

// Réplica de services/pipelineLog.ts — logger embutido do pipeline de vídeo.
// Web usa ring buffer window.__lgDiag que sobrevive ao drop_console do build.
// Android: Logcat + ring buffer em memória lido via PipelineLog.dump().
// Filtros: [LIVEGO-PIPELINE] no logcat.

private const val TAG = "LIVEGO-PIPELINE"
private const val RING_MAX = 1000

private val diagBuf = ConcurrentLinkedDeque<String>()
private val seenOnce = java.util.Collections.synchronizedSet(mutableSetOf<String>())
private val lastByKey = java.util.concurrent.ConcurrentHashMap<String, String>()
private val throttledByKey = java.util.concurrent.ConcurrentHashMap<String, Long>()
@Volatile private var lastSummaryAt = 0L
private val isoFmt = SimpleDateFormat("HH:mm:ss.SSS", Locale.US).apply {
    timeZone = TimeZone.getTimeZone("UTC")
}

/** diag — espelha pro buffer (equivalente ao __lgDiag do web). */
fun diag(message: String) {
    val line = "${isoFmt.format(Date())} $message"
    diagBuf.addLast(line)
    while (diagBuf.size > RING_MAX) diagBuf.pollFirst()
}

/** diagArgs — args formatados estilo console.log. */
fun diagArgs(prefix: String, vararg args: Any?) {
    diag(prefix + " " + args.joinToString(" ") { a ->
        when (a) {
            null -> "null"
            is Map<*, *> -> a.toString()
            is List<*> -> a.toString()
            else -> a.toString()
        }
    })
}

/** Últimas entradas do buffer (equivalente a window.__lgDiag(n, filtro)). */
fun diagDump(n: Int = 80, filter: String = ""): List<String> {
    val all = diagBuf.toList()
    val sel = if (filter.isNotEmpty()) all.filter { it.contains(filter) } else all
    return sel.takeLast(n)
}

fun logOnce(key: String, message: String, level: String = "log") {
    if (!seenOnce.add(key)) return
    val line = "$TAG $message"
    diag(line)
    when (level) {
        "warn" -> Log.w(TAG, message)
        "error" -> Log.e(TAG, message)
        else -> Log.i(TAG, message)
    }
}

fun logOnChange(key: String, message: String, level: String = "log") {
    if (lastByKey[key] == message) return
    lastByKey[key] = message
    val line = "$TAG $message"
    diag(line)
    when (level) {
        "warn" -> Log.w(TAG, message)
        "error" -> Log.e(TAG, message)
        else -> Log.i(TAG, message)
    }
}

fun logSummary(message: String, minIntervalMs: Long = 10000): Boolean {
    val now = System.currentTimeMillis()
    if (now - lastSummaryAt < minIntervalMs) return false
    lastSummaryAt = now
    diag("$TAG 📊 $message")
    Log.d(TAG, "📊 $message")
    return true
}

fun logThrottled(key: String, message: String, minIntervalMs: Long = 300) {
    val now = System.currentTimeMillis()
    val last = throttledByKey[key]
    if (last != null && now - last < minIntervalMs) return
    throttledByKey[key] = now
    val line = "$TAG $message"
    diag(line)
    Log.i(TAG, message)
}

// ── DEBUG_BEAUTY ────────────────────────────────────────────────────────
// Web: window.DEBUG_BEAUTY / ?beautyDebug=1 / localStorage.
// Android: SharedPreferences "beautyDebug" + BuildConfig.DEBUG.

@Volatile private var beautyDebugOverride: Boolean? = null

fun isBeautyDebug(prefs: android.content.SharedPreferences? = null): Boolean {
    beautyDebugOverride?.let { return it }
    if (prefs != null && prefs.getBoolean("beautyDebug", false)) return true
    return false
}

fun setBeautyDebug(v: Boolean) { beautyDebugOverride = v }

/** Zera o dedupe — chamado ao iniciar sessão NOVA do pipeline. */
fun resetPipelineLog() {
    seenOnce.clear()
    lastByKey.clear()
    throttledByKey.clear()
    lastSummaryAt = 0
}
