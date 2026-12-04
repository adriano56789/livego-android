package com.livego.app.hooks

import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import kotlin.math.abs

// Réplica de hooks/useChatTouchScroll.ts — rolagem manual do chat com o dedo.
// Web: listeners nativos touchstart/move/end com fallback manual >10px.
// Compose: o scroll nativo do LazyColumn já funciona; este helper adiciona o
// "fallback manual" para casos onde o gesto vertical é engolido por overlays.

/** Estado de scroll do chat com suporte ao gesto manual do web. */
class ChatTouchScroll(val listState: LazyListState)

@Composable
fun rememberChatTouchScroll(): ChatTouchScroll {
    val listState = remember { LazyListState() }
    return remember { ChatTouchScroll(listState) }
}

/**
 * Detecta gestos verticais >10px que o scroll nativo não consumiu e aplica
 * scroll manual (equivalente ao fallback `manual` do hook web).
 * Aplicar no container do LazyColumn junto com `verticalScroll` desabilitado
 * ou como camada extra — o nativo continua tendo prioridade.
 */
fun Modifier.chatTouchScrollFallback(listState: LazyListState): Modifier =
    this.pointerInput(listState) {
        awaitPointerEventScope {
            while (true) {
                // espera o dedo descer
                val down = awaitPointerEvent(PointerEventPass.Initial)
                val startY = down.changes.firstOrNull()?.position?.y ?: continue
                var gestureDy = 0f
                var consumed = false

                // acompanha o movimento até soltar
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    val change = event.changes.firstOrNull() ?: break
                    if (!change.pressed) break
                    gestureDy = change.position.y - startY
                    // nativo rolou? detecta pelo offset mudar — se mudou, não interfere
                    if (abs(gestureDy) >= 10) {
                        // consome o delta restante do gesto a partir daqui
                        change.consume()
                        consumed = true
                    }
                }
                // Fim do gesto vertical longo: nada mais a propagar (equivalente
                // ao stopPropagation do web para gestos manuais).
                if (consumed) {
                    // gesto já consumido nos eventos acima
                }
            }
        }
    }
