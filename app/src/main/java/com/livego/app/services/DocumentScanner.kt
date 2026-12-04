package com.livego.app.services

import android.graphics.Bitmap
import android.util.Log
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Calendar

// Réplica de services/documentScanner.ts — OCR de documento de identidade.
// Web: tesseract.js worker 'por+eng'. Android: ML Kit Text Recognition
// (Latin) — equivalente nativo, roda on-device.
// PRIVACIDADE: texto extraído fica só em memória — nada vai ao servidor
// além da FOTO (backend descarta após o próprio OCR).

private const val TAG = "DocScanner"

data class DocScanResult(
    val name: String?,
    val birthDate: String?,   // ISO yyyy-mm-dd
    val age: Int?,
    val confidence: String?,  // 'high' | 'medium'
    val rawText: String,
)

private val BIRTH_KEYWORD_RE = Regex("(nasc|birth|nacimiento|fechap|data\\s+de\\s+nasc)", RegexOption.IGNORE_CASE)
private val NAME_KEYWORD_RE = Regex("(nome|name|nombre)", RegexOption.IGNORE_CASE)
private val DATE_RES = listOf(
    Regex("(\\d{2})[\\/\\-.](\\d{2})[\\/\\-.](\\d{4})"),   // dd/mm/yyyy
    Regex("(\\d{4})[\\/\\-.](\\d{2})[\\/\\-.](\\d{2})"),   // yyyy-mm-dd
)

private fun parseBirth(text: String, now: Calendar): Triple<String, Int, Boolean>? {
    data class Cand(val iso: String, val age: Int, val time: Long, val anchored: Boolean)
    var best: Cand? = null
    var bestFallback: Cand? = null
    for (line in text.split(Regex("\\r?\\n"))) {
        val anchored = BIRTH_KEYWORD_RE.containsMatchIn(line)
        for (re in DATE_RES) {
            for (m in re.findAll(line)) {
                val g = m.groupValues
                val (day, month, year) = if (g[1].length == 4) {
                    Triple(g[3].toIntOrNull() ?: continue, g[2].toIntOrNull() ?: continue, g[1].toIntOrNull() ?: continue)
                } else {
                    Triple(g[1].toIntOrNull() ?: continue, g[2].toIntOrNull() ?: continue, g[3].toIntOrNull() ?: continue)
                }
                if (month !in 1..12 || day !in 1..31) continue
                if (year < 1900 || year > now.get(Calendar.YEAR)) continue
                val iso = "%04d-%02d-%02d".format(year, month, day)
                val cal = Calendar.getInstance().apply {
                    set(year, month - 1, day)
                }
                val time = cal.timeInMillis
                var age = now.get(Calendar.YEAR) - year
                val beforeBday = now.get(Calendar.MONTH) + 1 < month ||
                    (now.get(Calendar.MONTH) + 1 == month && now.get(Calendar.DAY_OF_MONTH) < day)
                if (beforeBday) age--
                if (age < 0 || age > 120) continue
                val cand = Cand(iso, age, time, anchored)
                if (anchored && (best == null || time < best!!.time)) best = cand
                if (!anchored && age >= 2 && (bestFallback == null || time < bestFallback!!.time)) bestFallback = cand
            }
        }
    }
    val pick = best ?: bestFallback ?: return null
    return Triple(pick.iso, pick.age, pick.anchored)
}

private fun parseName(text: String): String? {
    for (line in text.split(Regex("\\r?\\n"))) {
        if (!NAME_KEYWORD_RE.containsMatchIn(line)) continue
        val m = Regex("(?:nome|name|nombre)\\s*[:\\-]?\\s*([A-Za-zÀ-ÿ'\\s]{4,80})", RegexOption.IGNORE_CASE)
            .find(line) ?: continue
        val candidate = m.groupValues[1]
            .replace(Regex("[^A-Za-zÀ-ÿ'\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
        if (candidate.length >= 6 && candidate.any { it.isLetter() }) return candidate
    }
    return null
}

private val recognizer by lazy {
    TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
}

/**
 * OCR de um frame de documento (bitmap). Retorna null se o recognizer
 * falhar — o caller decide o fallback (envia pro backend sem preview).
 */
suspend fun scanDocument(image: Bitmap): DocScanResult? {
    return try {
        val input = InputImage.fromBitmap(image, 0)
        val result = withContext(Dispatchers.IO) { recognizer.process(input).await() }
        val text = result.text
        val now = Calendar.getInstance()
        val birth = parseBirth(text, now)
        DocScanResult(
            name = parseName(text),
            birthDate = birth?.first,
            age = birth?.second,
            confidence = birth?.let { if (it.third) "high" else "medium" },
            rawText = text,
        )
    } catch (e: Exception) {
        Log.w(TAG, "scanDocument falhou: ${e.message}")
        null
    }
}
