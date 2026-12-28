package com.livego.app.services

import android.content.Context
import android.os.Build
import android.os.Environment
import android.util.Log

/**
 * Log completo da publicação LiveKit (a transmissão é 100% LiveKit/SFU).
 *
 * Duas saídas:
 * 1) logcat com a tag "LiveGoDebug" (capturar com: adb logcat -s LiveGoDebug *:V)
 * 2) um arquivo LiveGoDebug.log no Android/data/com.livego.app/files, para enviar ao PC
 *    (adb pull /sdcard/Android/data/com.livego.app/files/LiveGoDebug.log)
 *
 * Nunca logar o bearer token nem cookies.
 */
object LiveGoDebug {
    private const val TAG = "LiveGoDebug"
    private const val FILE_NAME = "LiveGoDebug.log"

    private var fileContext: Context? = null

    fun init(context: Context) {
        fileContext = context
    }

    fun log(tag: String, message: String) {
        Log.d(TAG, "$tag: $message")
        append("$tag: $message")
    }

    fun error(tag: String, message: String, e: Throwable? = null) {
        Log.e(TAG, "$tag: $message${e?.let { " | ${it.javaClass.simpleName}: ${it.message}" } ?: ""}")
        e?.stackTrace?.forEach { append("    at $it") }
        append("$tag: ERRO $message${e?.let { " | ${it.javaClass.simpleName}: ${it.message}" } ?: ""}")
        e?.stackTrace?.forEach { append("    at $it") }
    }

    private fun append(line: String) {
        val ctx = fileContext ?: return
        try {
            val root = ctx.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: ctx.filesDir
            val file = java.io.File(root, FILE_NAME)
            val header = if (file.exists()) "" else buildString {
                appendLine("=== LiveGoDebug ===")
                appendLine("device=${Build.MODEL} sdk=${Build.VERSION.SDK_INT}")
                appendLine("start=${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.US).format(java.util.Date())}")
                appendLine()
            }
            java.io.FileWriter(file, true).use { w ->
                w.append(header)
                w.appendLine("[${java.text.SimpleDateFormat("HH:mm:ss.SSS", java.util.Locale.US).format(java.util.Date())}] $line")
            }
        } catch (_: Exception) {
            // Sem disco ou sem permissão: logcat continua funcionando.
        }
    }
}