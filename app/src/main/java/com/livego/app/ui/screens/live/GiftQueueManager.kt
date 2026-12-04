package com.livego.app.ui.screens.live

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.delay

/**
 * Réplica de components/live/GiftQueueManager.tsx — fila de animações de presente
 * com coalescing (mesmo remetente+presente soma quantidade) e prioridade por valor.
 */
data class QueuedGift(
    val id: Long,
    val payload: GiftPayload,
    val priority: Int,
    val queueTime: Long,
    val quantity: Int = 1,
)

@Composable
fun GiftQueueManager(
    gifts: List<GiftPayload> = emptyList(),
    maxConcurrent: Int = 3,
    maxQueueSize: Int = 50,
    onAnimationEnd: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var activeGifts by remember { mutableStateOf(listOf<QueuedGift>()) }
    var queue by remember { mutableStateOf(listOf<QueuedGift>()) }
    val processedIds = remember { mutableSetOf<Long>() }

    // 1. Processa presentes recebidos (coalescing + prioridade)
    LaunchedEffect(gifts) {
        if (gifts.isEmpty()) return@LaunchedEffect
        val newItems = mutableListOf<QueuedGift>()
        gifts.forEach { g ->
            val id = g.id?.hashCode()?.toLong() ?: (System.currentTimeMillis() + Math.random().toLong())
            if (processedIds.add(id)) {
                // coalescing: mesmo remetente+presente já ativo → soma quantidade
                val activeIdx = activeGifts.indexOfFirst { it.payload.fromUserName == g.fromUserName && it.payload.giftName == g.giftName }
                if (activeIdx != -1) {
                    val updated = activeGifts.toMutableList()
                    val cur = updated[activeIdx]
                    updated[activeIdx] = cur.copy(quantity = cur.quantity + 1)
                    activeGifts = updated
                    return@forEach
                }
                // coalescing: já na fila → soma
                val qIdx = queue.indexOfFirst { it.payload.fromUserName == g.fromUserName && it.payload.giftName == g.giftName }
                if (qIdx != -1) {
                    val updated = queue.toMutableList()
                    val cur = updated[qIdx]
                    updated[qIdx] = cur.copy(quantity = cur.quantity + 1)
                    queue = updated
                    return@forEach
                }
                val value = 0 // preço indisponível no design-only; web usa gift.price*qty
                val priority = when {
                    value >= 1000 -> 1
                    value >= 500 -> 2
                    value >= 100 -> 3
                    else -> 5
                }
                newItems.add(QueuedGift(id, g, priority, System.currentTimeMillis()))
            }
        }
        if (newItems.isNotEmpty()) {
            queue = (queue + newItems).sortedWith(compareBy({ it.priority }, { it.queueTime })).takeLast(maxQueueSize)
        }
    }

    // 2. Consome da fila p/ ativos
    LaunchedEffect(activeGifts.size, queue.size) {
        if (activeGifts.size < maxConcurrent && queue.isNotEmpty()) {
            val next = queue.first()
            queue = queue.drop(1)
            activeGifts = activeGifts + next
        }
    }

    // 3. Renderiza overlays dos ativos
    Column(modifier.fillMaxSize().background(Color.Transparent)) {
        activeGifts.forEach { gift ->
            GiftAnimationOverlay(
                giftPayload = gift.payload,
                quantity = gift.quantity,
                onAnimationEnd = {
                    activeGifts = activeGifts.filter { it.id != gift.id }
                    onAnimationEnd(gift.id)
                },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
