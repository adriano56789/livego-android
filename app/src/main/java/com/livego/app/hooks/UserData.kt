package com.livego.app.hooks

import com.livego.app.data.ApiClient

// Réplica de hooks/useUserData.ts — dados do usuário via API (fonte oficial).

/** Mascara dados sensíveis em logs — port fiel do maskSensitiveData do web. */
object SensitiveMask {
    fun mask(data: Any?): Any? {
        if (data == null) return null
        if (data is String) {
            if (data.contains('@')) {
                val m = Regex("([a-zA-Z0-9._-]+)@([a-zA-Z0-9.-]+)").find(data)
                if (m != null) return "*********@${m.groupValues[2]}"
            }
            val idMatch = Regex("\\b(\\d{8,})\\b").find(data)
            if (idMatch != null) {
                val id = idMatch.value
                return data.replace(id, id.take(2) + "*".repeat(id.length - 2))
            }
            return data
        }
        if (data is Map<*, *>) {
            val masked = data.toMutableMap()
            val id = (masked["userId"] ?: masked["id"]) as? String
            if (!id.isNullOrEmpty() && id.length > 2) {
                val maskedId = id.take(2) + "*".repeat(id.length - 2)
                if (masked.containsKey("userId")) masked["userId"] = maskedId
                if (masked.containsKey("id")) masked["id"] = maskedId
            }
            (masked["email"] as? String)?.let { email ->
                val m = Regex("([a-zA-Z0-9._-]+)@([a-zA-Z0-9.-]+)").find(email)
                if (m != null) masked["email"] = "*********@${m.groupValues[2]}"
            }
            (masked["withdrawal_method"] as? Map<*, *>)?.let { wm ->
                @Suppress("UNCHECKED_CAST")
                val details = (wm["details"] as? MutableMap<String, Any?>)?.toMutableMap()
                    ?: (wm["details"] as? Map<*, *>)?.entries?.associate { it.key.toString() to it.value }?.toMutableMap()
                details?.let { d ->
                    (d["pixKey"] as? String)?.let { pix ->
                        val m = Regex("([a-zA-Z0-9._-]+)@([a-zA-Z0-9.-]+)").find(pix)
                        if (m != null) d["pixKey"] = "*********@${m.groupValues[2]}"
                    }
                    (d["iban"] as? String)?.let { iban ->
                        if (iban.length > 6) d["iban"] = iban.take(4) + "*".repeat(iban.length - 6) + iban.takeLast(2)
                    }
                    (d["accountNumber"] as? String)?.let { acc ->
                        if (acc.length > 4) d["accountNumber"] = acc.take(2) + "*".repeat(acc.length - 4) + acc.takeLast(2)
                    }
                    (d["routingNumber"] as? String)?.let { rt ->
                        if (rt.length > 4) d["routingNumber"] = rt.take(3) + "*".repeat(rt.length - 5) + rt.takeLast(2)
                    }
                    masked["withdrawal_method"] = wm.toMutableMap().apply { put("details", d) }
                }
            }
            return masked
        }
        return data
    }
}

/** Estado do hook useUserData. */
class UserData(
    private val userId: String?,
) {
    var userData: Map<String, Any?>? = null
        private set
    var loading: Boolean = userId != null
        private set
    var error: String? = null
        private set

    suspend fun fetch() {
        if (userId.isNullOrEmpty()) { loading = false; return }
        try {
            loading = true
            error = null
            val response = ApiClient.api.getUser(userId)
            if (response != null) {
                userData = response
            } else {
                throw Exception("Falha ao carregar dados do usuário")
            }
        } catch (e: Exception) {
            error = e.message ?: "Erro ao carregar dados"
            userData = null
        } finally {
            loading = false
        }
    }

    /** refetch — web retorna api.getUser(userId) diretamente. */
    suspend fun refetch(): Map<String, Any?>? {
        if (userId.isNullOrEmpty()) return null
        loading = true
        return try {
            ApiClient.api.getUser(userId)
        } finally {
            loading = false
        }
    }
}
