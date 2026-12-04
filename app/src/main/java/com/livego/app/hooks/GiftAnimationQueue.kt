package com.livego.app.hooks

import com.livego.app.data.ApiClient
import com.livego.app.data.SocketManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

// Réplica de hooks/useGiftAnimationQueue.ts — fila de animações de presentes.
// Mesma lógica do web: até 3 slots, prioridade por valor, coalescing
// remetente+presente, soma de quantidade em quem já está tocando.

const val GIFT_MAX_SLOTS = 3

/** payload mínimo — mapeie GiftAnimationPayload do app para este modelo. */
data class GiftQueuePayload(
    val fromUserId: String,
    val giftName: String,
    val quantity: Int = 1,
    val giftPrice: Double = 0.0,
    val enqueuedAt: Long = System.currentTimeMillis(),
    val raw: Any? = null,
)

data class ActiveGiftSlot(val payload: GiftQueuePayload, val slot: Int)

/** giftPriority — mesma régua do web: valor = preço × quantidade. */
fun giftPriority(p: GiftQueuePayload): Int {
    val value = p.giftPrice * p.quantity
    return when {
        value >= 1000 -> 1
        value >= 500 -> 2
        value >= 100 -> 3
        else -> 5
    }
}

/** insertGiftPayload — ordena por prioridade (asc) + FIFO; coalescing de duplicados. */
fun insertGiftPayload(queue: List<GiftQueuePayload>, payload: GiftQueuePayload): List<GiftQueuePayload> {
    val dupIdx = queue.indexOfFirst {
        it.fromUserId == payload.fromUserId && it.giftName == payload.giftName
    }
    if (dupIdx != -1) {
        return queue.mapIndexed { i, item ->
            if (i == dupIdx) item.copy(quantity = item.quantity + payload.quantity) else item
        }
    }
    return (queue + payload).sortedWith(compareBy({ giftPriority(it) }, { it.enqueuedAt }))
}

class GiftAnimationQueue {
    private val _queue = MutableStateFlow<List<GiftQueuePayload>>(emptyList())
    val queue: StateFlow<List<GiftQueuePayload>> = _queue
    private val _slots = MutableStateFlow<List<GiftQueuePayload?>>(List(GIFT_MAX_SLOTS) { null })
    val slots: StateFlow<List<GiftQueuePayload?>> = _slots

    val active: List<ActiveGiftSlot>
        get() = _slots.value.mapIndexedNotNull { i, s -> s?.let { ActiveGiftSlot(it, i) } }
    val pendingCount: Int get() = _queue.value.size

    /** enqueueGift — mesma regra do web: tocando soma qtd; senão entra na fila. */
    fun enqueueGift(payload: GiftQueuePayload) {
        if (payload.fromUserId.isEmpty() || payload.giftName.isEmpty()) return
        val playingIdx = _slots.value.indexOfFirst {
            it != null && it.fromUserId == payload.fromUserId && it.giftName == payload.giftName
        }
        if (playingIdx != -1) {
            val playing = _slots.value[playingIdx]!!
            _slots.value = _slots.value.toMutableList().apply {
                this[playingIdx] = playing.copy(quantity = playing.quantity + payload.quantity)
            }
            return
        }
        _queue.value = insertGiftPayload(_queue.value, payload)
        pump()
    }

    /** Preenche slots vagos com os pendentes de maior prioridade. */
    private fun pump() {
        val freeIdx = _slots.value.indexOfFirst { it == null }
        if (freeIdx == -1 || _queue.value.isEmpty()) return
        val next = _queue.value.first()
        _queue.value = _queue.value.drop(1)
        _slots.value = _slots.value.toMutableList().apply { this[freeIdx] = next }
    }

    /** onAnimationEnd — chamado quando a animação de um slot termina. */
    fun onAnimationEnd(payload: GiftQueuePayload) {
        val idx = _slots.value.indexOfFirst { it === payload || it == payload }
        if (idx == -1) return
        _slots.value = _slots.value.toMutableList().apply { this[idx] = null }
        pump()
    }
}
