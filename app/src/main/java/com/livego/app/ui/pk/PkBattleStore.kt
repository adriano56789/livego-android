package com.livego.app.ui.pk

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.livego.app.data.SocketManager
import io.socket.emitter.Emitter
import org.json.JSONObject

/**
 * Estado global da Batalha PK — equivalente ao App.tsx do web:
 * `isPKBattleActive` + `pkOpponent` + `pkBattleId` + `pkBattleResult`.
 *
 * O backend emite `pk_battle_start` apenas para as rooms `user_<id>` dos
 * DOIS hosts — viewers nunca recebem (eles veem só o banner na StreamRoom).
 * `pk_battle_end` traz vencedor/placar → overlay de resultado.
 */
object PkBattleStore {

    class Side(
        val userId: String,
        val name: String,
        val avatar: String?,
        val streamKeyHint: String?,
    )

    class Battle(
        val battleId: String,
        /** Sala de chat — stream do lado A (challenger), igual web. */
        val streamId: String,
        val durationSeconds: Int,
        val startedAtMs: Long,
        val sideA: Side,
        val sideB: Side,
        /** true → eu sou o lado A (meu score = scoreA). */
        val mySideIsA: Boolean,
    ) {
        var scoreA by mutableIntStateOf(0)
        var scoreB by mutableIntStateOf(0)
        var heartsA by mutableIntStateOf(0)
        var heartsB by mutableIntStateOf(0)
        /** Preenchido quando chega pk_battle_end — overlay de resultado. */
        var result by mutableStateOf<Map<String, Any?>?>(null)
        /** true depois que o usuário fecha o overlay de resultado. */
        var dismissed by mutableStateOf(false)
    }

    /** Batalha ativa — null = tela de PK fechada. */
    var battle by mutableStateOf<Battle?>(null)
        private set

    private var listening = false

    /** Registra os listeners globais de PK (idempotente). Chamar 1x no NavHost. */
    @Synchronized
    fun ensureListening() {
        if (listening) return
        listening = true

        SocketManager.on("pk_battle_start", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            val bid = json.optString("battleId").ifBlank { json.optString("id") }
            if (bid.isBlank()) return@Listener
            // Se já existe essa batalha, não recria (preserva placar/resultado)
            if (battle?.battleId == bid) return@Listener

            val aId = json.optString("streamerAId").ifBlank { json.optString("streamerA") }
            val bId = json.optString("streamerBId").ifBlank { json.optString("streamerB") }
            val myId = com.livego.app.data.AuthStore.user.value?.id ?: ""
            val mySideIsA = when {
                myId.isBlank() -> true
                aId.isNotBlank() && myId == aId -> true
                bId.isNotBlank() && myId == bId -> false
                else -> true // payload sem ids → assume A (comportamento seguro)
            }
            val streamId = json.optString("streamId")
            val durSec = json.optInt("durationSeconds", 0)
                .takeIf { it > 0 } ?: json.optInt("duration", 0) * 60
            val startedAt = json.optString("startedAt")
            val startedAtMs = try {
                java.time.Instant.parse(startedAt).toEpochMilli()
            } catch (_: Exception) {
                System.currentTimeMillis()
            }
            battle = Battle(
                battleId = bid,
                streamId = streamId,
                durationSeconds = durSec,
                startedAtMs = startedAtMs,
                sideA = Side(
                    userId = aId,
                    name = json.optString("streamerAName").ifBlank { trRaw("Streamer A") },
                    avatar = json.optString("streamerAAvatar").ifBlank { null },
                    streamKeyHint = null,
                ),
                sideB = Side(
                    userId = bId,
                    name = json.optString("streamerBName").ifBlank { trRaw("Streamer B") },
                    avatar = json.optString("streamerBAvatar").ifBlank { null },
                    streamKeyHint = null,
                ),
                mySideIsA = mySideIsA,
            )
        })

        SocketManager.on("pk_battle_end", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            val bid = json.optString("battleId").ifBlank { json.optString("id") }
            val b = battle ?: return@Listener
            if (bid.isNotBlank() && bid != b.battleId) return@Listener
            b.result = itToPkMap(json)
        })

        SocketManager.on("pk_score_update", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            val bid = json.optString("battleId")
            val b = battle ?: return@Listener
            if (bid.isNotBlank() && bid != b.battleId) return@Listener
            val sa = json.optInt("scoreA", json.optInt("teamAScore", -1))
            val sb = json.optInt("scoreB", json.optInt("teamBScore", -1))
            if (sa >= 0) b.scoreA = sa
            if (sb >= 0) b.scoreB = sb
        })

        SocketManager.on("pk_heart_update", Emitter.Listener { args ->
            val json = args?.firstOrNull() as? JSONObject ?: return@Listener
            val bid = json.optString("battleId")
            val b = battle ?: return@Listener
            if (bid.isNotBlank() && bid != b.battleId) return@Listener
            json.optInt("heartsA", -1).takeIf { it >= 0 }?.let { b.heartsA = it }
            json.optInt("heartsB", -1).takeIf { it >= 0 }?.let { b.heartsB = it }
        })
    }

    /** Fecha a tela de PK (após dismiss do overlay de resultado ou saída). */
    fun dismiss() {
        battle = null
    }
}

private fun itToPkMap(obj: JSONObject): Map<String, Any?> {
    val map = mutableMapOf<String, Any?>()
    val keys = obj.keys()
    while (keys.hasNext()) {
        val k = keys.next().toString()
        map[k] = when (val v = obj.opt(k)) {
            is JSONObject -> itToPkMap(v)
            is org.json.JSONArray -> (0 until v.length()).map { v.opt(it) }
            JSONObject.NULL -> null
            else -> v
        }
    }
    return map
}
