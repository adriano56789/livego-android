package com.livego.app.hooks

import com.livego.app.ui.screens.i18n.trRaw

import org.json.JSONObject

// Réplica de hooks/useSafeData.ts — helpers de dados seguros + chamada de API segura.

/** safeGet(obj, "a.b.c", fallback) — acesso seguro a propriedade aninhada (JSON). */
fun <T> safeGet(obj: Any?, path: String, fallback: T): T {
    try {
        var current: Any? = obj
        for (key in path.split('.')) {
            current = when (current) {
                is JSONObject -> if (current.has(key)) current.get(key) else null
                is Map<*, *> -> current[key]
                else -> null
            }
            if (current == null || current == JSONObject.NULL) return fallback
        }
        @Suppress("UNCHECKED_CAST")
        return (current as? T) ?: fallback
    } catch (_: Exception) {
        return fallback
    }
}

/** validateObject(obj, requiredFields) — todos os campos presentes e não-nulos. */
fun validateObject(obj: Any?, requiredFields: List<String>): Boolean {
    if (obj == null) return false
    return requiredFields.all { safeGet<Any?>(obj, it, null) != null }
}

/** useSafeRender — retorna data se não-nula, senão fallback. */
fun <T> safeRender(data: T?, fallback: T): T = data ?: fallback

/** useSafeApi — wrapper de chamada suspend com loading/error/fallback/validate. */
class SafeApi {
    var loading: Boolean = false
        private set
    var error: Throwable? = null
        private set

    suspend fun <T> call(
        apiCall: suspend () -> T,
        fallback: T? = null,
        validate: ((T) -> Boolean)? = null,
    ): Pair<T?, Throwable?> {
        try {
            loading = true
            error = null
            val result = apiCall()
            if (validate != null && !validate(result)) {
                val e = Exception(trRaw("Dados inválidos recebidos da API"))
                error = e
                return fallback to e
            }
            return result to null
        } catch (e: Throwable) {
            error = e
            return fallback to e
        } finally {
            loading = false
        }
    }
}
