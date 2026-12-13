package com.livego.app.services

import android.content.Context
import android.content.SharedPreferences
import com.livego.app.data.ApiClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.json.JSONObject

// Réplica de services/translationPrefs.ts — prefs de tradução da live.
// localStorage → SharedPreferences; sync com backend
// (GET/POST /api/translation-settings/:userId) com debounce 800ms.

data class TranslationPrefs(
    val subtitles: Boolean = false,
    val chat: Boolean = false,
    val lang: String = "pt",
    val sourceLang: String = "pt",
)

private const val STORAGE_KEY = "livego_translation"
private const val CHANGE_EVENT = "livego:translation-changed"

/** Mapa idioma → BCP-47 (SpeechRecognizer do Android). */
val SPEECH_LANG: Map<String, String> = mapOf(
    "pt" to "pt-BR", "en" to "en-US", "es" to "es-ES", "fr" to "fr-FR",
    "de" to "de-DE", "it" to "it-IT", "ja" to "ja-JP", "ar" to "ar-SA",
    "id" to "id-ID", "fil" to "fil-PH",
)

/** Mapa idioma do seletor → código LibreTranslate. */
val LT_LANG: Map<String, String> = mapOf(
    "pt" to "pt", "en" to "en", "es" to "es", "fr" to "fr", "de" to "de",
    "it" to "it", "ja" to "ja", "ar" to "ar", "id" to "id", "fil" to "tl",
)

object TranslationPrefsStore {
    private var prefs: SharedPreferences? = null
    private val listeners = mutableListOf<(TranslationPrefs) -> Unit>()
    private var syncedUserId: String? = null
    private var saveJob: Job? = null
    private var syncInFlight = false

    fun init(context: Context) {
        if (prefs == null) {
            prefs = context.applicationContext.getSharedPreferences("livego", Context.MODE_PRIVATE)
        }
    }

    fun getTranslationPrefs(): TranslationPrefs {
        val p = prefs ?: return TranslationPrefs()
        val raw = p.getString(STORAGE_KEY, null) ?: return TranslationPrefs()
        return try {
            val o = JSONObject(raw)
            TranslationPrefs(
                subtitles = o.optBoolean("subtitles"),
                chat = o.optBoolean("chat"),
                lang = o.optString("lang", "pt").ifEmpty { "pt" },
                sourceLang = o.optString("sourceLang", "pt").ifEmpty { "pt" },
            )
        } catch (_: Exception) { TranslationPrefs() }
    }

    private fun writeLocal(p: TranslationPrefs) {
        prefs?.edit()?.putString(STORAGE_KEY, JSONObject().apply {
            put("subtitles", p.subtitles); put("chat", p.chat)
            put("lang", p.lang); put("sourceLang", p.sourceLang)
        }.toString())?.apply()
        listeners.forEach { it(p) }
    }

    /** initTranslationSync — baixa prefs do servidor; não sobrescreve se never saved. */
    suspend fun initTranslationSync(userId: String?) {
        if (userId.isNullOrEmpty() || syncedUserId == userId) return
        syncedUserId = userId
        try {
            val res = ApiClient.api.getTranslationSettings(userId)
            if (res["exists"] != true || res["settings"] == null) return
            @Suppress("UNCHECKED_CAST")
            val remote = res["settings"] as? Map<String, Any?> ?: return
            val local = getTranslationPrefs()
            val merged = TranslationPrefs(
                subtitles = remote["subtitles"] as? Boolean ?: false,
                chat = remote["chat"] as? Boolean ?: false,
                lang = (remote["lang"] as? String)?.ifEmpty { local.lang } ?: local.lang,
                sourceLang = (remote["sourceLang"] as? String)?.ifEmpty { local.sourceLang } ?: local.sourceLang,
            )
            writeLocal(merged)
        } catch (_: Exception) {}
    }

    /** setTranslationPrefs — merge + write local + debounce 800ms pro backend. */
    fun patch(subtitles: Boolean? = null, chat: Boolean? = null, lang: String? = null, sourceLang: String? = null): TranslationPrefs {
        val cur = getTranslationPrefs()
        val next = cur.copy(
            subtitles = subtitles ?: cur.subtitles,
            chat = chat ?: cur.chat,
            lang = lang ?: cur.lang,
            sourceLang = sourceLang ?: cur.sourceLang,
        )
        writeLocal(next)
        val uid = syncedUserId
        if (uid != null && !syncInFlight) {
            saveJob?.cancel()
            saveJob = kotlinx.coroutines.GlobalScope.launch(Dispatchers.IO) {
                delay(800)
                try {
                    ApiClient.api.updateTranslationSettings(uid, mapOf(
                        "settings" to mapOf(
                            "subtitles" to next.subtitles,
                            "chat" to next.chat,
                            "lang" to next.lang,
                            "sourceLang" to next.sourceLang,
                        )
                    ))
                } catch (_: Exception) {}
            }
        }
        return next
    }

    fun onTranslationPrefsChanged(handler: (TranslationPrefs) -> Unit): () -> Unit {
        listeners += handler
        return { listeners.remove(handler) }
    }
}
