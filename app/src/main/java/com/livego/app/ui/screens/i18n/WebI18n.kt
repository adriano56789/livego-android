package com.livego.app.ui.screens.i18n

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import org.json.JSONObject
import java.util.Locale

/**
 * Réplica de components/i18n/index.tsx — dicionários pt/en/es + t(key, options).
 * JSONs ficam em assets/i18n/{pt,en,es}.json (extraídos do index.tsx com merge do i18nExtra).
 */

object WebI18n {
    @Volatile private var cache: MutableMap<String, JSONObject> = mutableMapOf()

    fun language(): String = cache.keys.firstOrNull() ?: "pt"

    /** Locale ativo para formatação de números/datas — equivalente a getActiveLocale(). */
    fun activeLocale(lang: String = "pt"): Locale = when (lang) {
        "pt" -> Locale("pt", "BR")
        "es" -> Locale("es", "ES")
        else -> Locale.US
    }

    private fun dict(context: Context, lang: String): JSONObject {
        cache[lang]?.let { return it }
        val json = context.assets.open("i18n/$lang.json").bufferedReader().use { it.readText() }
        val obj = JSONObject(json)
        cache[lang] = obj
        return obj
    }

    /** Equivalente ao getNestedValue + t() do web: dot-path, fallback = key, {param} interpolation. */
    fun t(context: Context, lang: String, key: String, options: Map<String, Any>? = null): String {
        var node: Any? = dict(context, lang)
        for (part in key.split('.')) {
            node = (node as? JSONObject)?.opt(part) ?: run { node = null; return key }
        }
        var text = node as? String ?: return key
        options?.forEach { (k, v) ->
            text = text.replace("{$k}", v.toString())
        }
        return text
    }
}

/** Retorna uma função t(key, params) presa ao idioma atual. */
@Composable
fun rememberWebT(lang: String = "pt"): (String, Map<String, Any>?) -> String {
    val context = LocalContext.current
    return remember(lang) { { key, params -> WebI18n.t(context, lang, key, params) } }
}
