package com.livego.app.hooks

import com.livego.app.ui.screens.i18n.trRaw

import com.livego.app.data.ApiClient
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Réplica de hooks/useUserStatus.ts — status online/offline via REST API.

data class UserStatus(
    val userId: String,
    val isOnline: Boolean,
    val lastSeen: String,
    val updatedAt: String,
)

private fun parseIso(iso: String): Long = try {
    val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
    f.timeZone = TimeZone.getTimeZone("UTC")
    f.parse(iso.take(19))?.time ?: 0L
} catch (_: Exception) { 0L }

suspend fun loadUserStatus(userId: String?): UserStatus? {
    if (userId.isNullOrEmpty()) return null
    return try {
        val r = ApiClient.api.getUserStatus(userId)
        UserStatus(
            userId = (r["user_id"] ?: r["userId"] ?: userId).toString(),
            isOnline = (r["isOnline"] ?: r["is_online"] ?: false) as? Boolean ?: false,
            lastSeen = (r["last_seen"] ?: "").toString(),
            updatedAt = (r["updated_at"] ?: "").toString(),
        )
    } catch (e: Exception) {
        // Web: em erro, status padrão offline com timestamp agora
        UserStatus(userId, false, isoNow(), isoNow())
    }
}

suspend fun setUserOnline(userId: String?) {
    if (userId.isNullOrEmpty()) return
    try { ApiClient.api.setUserOnline(userId) } catch (_: Exception) {}
}

suspend fun setUserOffline(userId: String?) {
    if (userId.isNullOrEmpty()) return
    try { ApiClient.api.setUserOffline(userId) } catch (_: Exception) {}
}

suspend fun updateUserStatus(userId: String?, isOnline: Boolean) {
    if (userId.isNullOrEmpty()) return
    try { ApiClient.api.setUserStatus(userId, mapOf("isOnline" to isOnline)) } catch (_: Exception) {}
}

/** getBatchUserStatus — POST /api/batch-status { user_ids } → Map<userId, UserStatus>. */
suspend fun loadBatchUserStatus(userIds: List<String>): Map<String, UserStatus> {
    if (userIds.isEmpty()) return emptyMap()
    return try {
        val r = ApiClient.api.getBatchUserStatus(mapOf("user_ids" to userIds))
        @Suppress("UNCHECKED_CAST")
        val users = (r["users"] as? List<Map<String, Any?>>) ?: emptyList()
        users.associate { u ->
            val id = (u["user_id"] ?: u["userId"] ?: "").toString()
            id to UserStatus(
                userId = id,
                isOnline = (u["isOnline"] ?: u["is_online"] ?: false) as? Boolean ?: false,
                lastSeen = (u["last_seen"] ?: "").toString(),
                updatedAt = (u["updated_at"] ?: "").toString(),
            )
        }
    } catch (_: Exception) { emptyMap() }
}

private fun isoNow(): String {
    val f = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
    f.timeZone = TimeZone.getTimeZone("UTC")
    return f.format(Date())
}

/** formatLastSeen — port fiel do web. */
fun formatLastSeen(lastSeen: String): String {
    val diffMs = System.currentTimeMillis() - parseIso(lastSeen)
    val diffMinutes = diffMs / 60000
    if (diffMinutes < 1) return trRaw("Online agora")
    if (diffMinutes < 60) return trRaw("Online há $diffMinutes minuto${if (diffMinutes > 1) "s" else ""}")
    val diffHours = diffMinutes / 60
    if (diffHours < 24) return trRaw("Online há $diffHours hora${if (diffHours > 1) "s" else ""}")
    val diffDays = diffHours / 24
    return trRaw("Online há $diffDays dia${if (diffDays > 1) "s" else ""}")
}
