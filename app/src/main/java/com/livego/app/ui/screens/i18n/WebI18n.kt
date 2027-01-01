package com.livego.app.ui.screens.i18n

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Motor de tradução do app (pt/en/es/fr).
 *
 * - `WebI18n.t(context, lang, key, options)`: chaves com caminho pontilhado
 *   exatamente como o `t(key, options)` do frontend web.
 * - `tr(key)`: mesma tradução por chave sem precisar do Context (usa o
 *   contexto global inicializado em [LiveGoApp]).
 * - `trRaw(texto)`: traduz um texto literal exibido na UI usando o catálogo
 *   reverso (pt/en/es/fr -> idioma ativo), inclusive templates com `{0}`.
 *
 * O idioma é um `mutableStateOf`, então qualquer composable que chame
 * `tr`/`trRaw`/`rememberWebT` recompõe imediatamente ao trocar o idioma.
 */
object WebI18n {
    private const val PREFS = "livego_i18n"
    private const val LANGUAGE_KEY = "language"
    val supportedLanguages = listOf("pt", "en", "es", "fr")

    @Volatile private var appContext: Context? = null
    @Volatile private var cache: MutableMap<String, JSONObject> = ConcurrentHashMap()
    @Volatile private var indexes: MutableMap<String, LangIndex> = ConcurrentHashMap()

    var language by mutableStateOf("pt")
        private set

    /** Inicializa o contexto global e o idioma salvo/perfil. */
    fun init(context: Context) {
        appContext = context.applicationContext
        initialize(context, AuthStore.currentUser?.language)
    }

    fun initialize(context: Context, profileLanguage: String? = null) {
        appContext = context.applicationContext
        val prefs = context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val prefsLanguage = prefs.getString(LANGUAGE_KEY, null)
        val selected = sequenceOf(profileLanguage, prefsLanguage, "pt")
            .filterNotNull()
            .firstOrNull { it in supportedLanguages } ?: "pt"
        if (language != selected) language = selected
        if (profileLanguage != null && profileLanguage in supportedLanguages &&
            prefsLanguage != profileLanguage
        ) {
            prefs.edit().putString(LANGUAGE_KEY, profileLanguage).apply()
        } else if (prefsLanguage == null && selected != "pt") {
            prefs.edit().putString(LANGUAGE_KEY, selected).apply()
        }
    }

    /** Atualiza imediatamente o app e persiste localmente e no perfil, como no web. */
    suspend fun setLanguage(context: Context, code: String, userId: String? = AuthStore.currentUser?.id) {
        if (code !in supportedLanguages) return
        appContext = context.applicationContext
        language = code
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(LANGUAGE_KEY, code).apply()
        val id = userId?.takeIf(String::isNotBlank)
        if (id != null) {
            try {
                ApiClient.api.updateAppLanguage(id, mapOf("language" to code))
                AuthStore.currentUser?.let { AuthStore.updateUser(it.copy(language = code)) }
            } catch (_: Exception) {
                // Mantém a seleção local se o perfil estiver temporariamente indisponível.
            }
        }
    }

    fun contextOrNull(): Context? = appContext

    fun activeLocale(lang: String = language): Locale = when (lang) {
        "pt" -> Locale("pt", "BR")
        "es" -> Locale("es", "ES")
        "fr" -> Locale.FRANCE
        else -> Locale.US
    }

    private fun dict(context: Context, lang: String): JSONObject {
        val selected = lang.takeIf { it in supportedLanguages } ?: "pt"
        cache[selected]?.let { return it }
        val json = context.assets.open("i18n/$selected.json").bufferedReader().use { it.readText() }
        val obj = JSONObject(json)
        cache[selected] = obj
        return obj
    }

    /** Tradução por caminho separado por pontos, com fallback e interpolação do web. */
    fun t(context: Context, lang: String, key: String, options: Map<String, Any?>? = null): String {
        var node: Any? = dict(context, lang)
        for (part in key.split('.')) {
            node = (node as? JSONObject)?.opt(part) ?: return key
        }
        var text = node as? String ?: return key
        options?.forEach { (k, v) -> text = text.replace("{$k}", v.toString()) }
        return text
    }

    /** Traduz um texto literal da UI (catálogo reverso) para o idioma ativo. */
    fun raw(text: String): String {
        if (text.isBlank()) return text
        val context = appContext ?: return text
        return rawTranslate(context, language, text)
    }

    fun rawTranslate(context: Context, lang: String, text: String): String {
        val target = lang.takeIf { it in supportedLanguages } ?: "pt"
        val index = index(context, target)
        val norm = normalize(text)
        if (norm.isEmpty()) return text
        index.exact[norm]?.let { return it }
        index.hits[norm]?.let { return it }
        val trimmed = text.trim()
        for (rule in index.patterns) {
            val match = rule.regex.matchEntire(trimmed) ?: continue
            val translated = applyPattern(rule.target, match)
            if (index.hits.size > 4096) index.hits.clear()
            index.hits[norm] = translated
            return translated
        }
        return text
    }

    private fun applyPattern(target: String, match: MatchResult): String {
        var out = target
        val groups = match.groupValues
        for (i in 1 until groups.size) {
            out = out.replace("{${i - 1}}", groups[i])
        }
        return out
    }

    private fun normalize(text: String): String {
        val fixed = fixMojibake(text)
        return fixed.trim()
            .replace(Regex("\\s+"), " ")
            .lowercase(Locale.ROOT)
    }

    private fun fixMojibake(s: String): String {
        if (!s.contains('\u00C3') && !s.contains('\u00C2') && !s.contains('\u00E2')) return s
        return try {
            val fixed = String(s.toByteArray(Charsets.ISO_8859_1), Charsets.UTF_8)
            if (fixed.contains('\uFFFD')) s else fixed
        } catch (_: Exception) {
            s
        }
    }

    private data class PatternRule(val regex: Regex, val target: String)

    private class LangIndex(
        val exact: Map<String, String>,
        val patterns: List<PatternRule>,
        val hits: ConcurrentHashMap<String, String> = ConcurrentHashMap(),
    )

    private fun index(context: Context, lang: String): LangIndex {
        indexes[lang]?.let { return it }
        synchronized(this) {
            indexes[lang]?.let { return it }
            val built = buildIndex(context, lang)
            indexes[lang] = built
            return built
        }
    }

    private fun buildIndex(context: Context, lang: String): LangIndex {
        // Mapa caminho -> valores em todos os idiomas para montar o catálogo reverso.
        val perKey = LinkedHashMap<String, MutableMap<String, String>>()
        val languages = supportedLanguages
        for (l in languages) {
            collectLeaves(dict(context, l), "", perKey, l)
        }
        val exact = HashMap<String, String>(4096)
        val patterns = ArrayList<PatternRule>(256)
        for ((_, values) in perKey) {
            val target = values[lang] ?: values["en"] ?: values["pt"] ?: continue
            // Fontes em qualquer idioma suportado (texto atual e traduções do web).
            for (l in languages) {
                val source = values[l] ?: continue
                if (source.isBlank()) continue
                if (Regex("\\{\\d+\\}").containsMatchIn(source)) continue
                val norm = normalize(source)
                if (norm.isNotEmpty()) exact.putIfAbsent(norm, target)
            }
            if (Regex("\\{\\d+\\}").containsMatchIn(target)) {
                for (l in listOf("pt", "en", "es", "fr")) {
                    val source = values[l] ?: continue
                    if (!Regex("\\{\\d+\\}").containsMatchIn(source)) continue
                    val regex = patternToRegex(source) ?: continue
                    patterns.add(PatternRule(regex, target))
                }
            }
        }
        return LangIndex(exact, patterns)
    }

    private fun collectLeaves(
        obj: JSONObject,
        prefix: String,
        out: MutableMap<String, MutableMap<String, String>>,
        lang: String,
    ) {
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next() as String
            val path = if (prefix.isEmpty()) key else "$prefix.$key"
            when (val value = obj.opt(key)) {
                is JSONObject -> collectLeaves(value, path, out, lang)
                is String -> out.getOrPut(path) { LinkedHashMap() }[lang] = value
            }
        }
    }

    private fun patternToRegex(pattern: String): Regex? {
        val sb = StringBuilder("^")
        val placeholder = Regex("\\{(\\d+)\\}")
        var maxGroup = -1
        // Garante que os grupos apareçam na ordem 0..n e captura cada um.
        val tokens = ArrayList<String>()
        var cursor = 0
        while (cursor < pattern.length) {
            val m = placeholder.find(pattern, cursor)
            if (m == null) {
                tokens.add(pattern.substring(cursor))
                break
            }
            if (m.range.first > cursor) tokens.add(pattern.substring(cursor, m.range.first))
            tokens.add(m.value)
            cursor = m.range.last + 1
            maxGroup = maxOf(maxGroup, m.groupValues[1].toInt())
        }
        if (maxGroup < 0) return null
        for (token in tokens) {
            val pm = placeholder.matchEntire(token)
            if (pm != null) {
                sb.append("(.+?)")
            } else {
                sb.append(Regex.escape(token))
            }
        }
        sb.append("$")
        return try {
            Regex(sb.toString(), setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        } catch (_: Exception) {
            null
        }
    }
}

/** Traduz por chave usando o contexto global (funciona fora de composables). */
fun tr(key: String, params: Map<String, Any?>? = null): String {
    val context = WebI18n.contextOrNull() ?: return key
    return WebI18n.t(context, WebI18n.language, key, params)
}

/** Traduz um texto literal da UI pelo catálogo reverso no idioma ativo. */
fun trRaw(text: String): String = WebI18n.raw(text)

/** Traduz um template `{0}`, `{1}`... e interpola os argumentos. */
fun trf(template: String, vararg args: Any?): String {
    val translated = WebI18n.raw(template)
    var out = translated
    args.forEachIndexed { index, value ->
        out = out.replace("{$index}", value?.toString() ?: "")
    }
    return out
}

/** Tradutor por chave ligado ao idioma global atual. */
@Composable
fun rememberWebT(lang: String = WebI18n.language): (String, Map<String, Any?>?) -> String {
    val context = LocalContext.current
    return remember(lang) { { key, params -> WebI18n.t(context, lang, key, params) } }
}
