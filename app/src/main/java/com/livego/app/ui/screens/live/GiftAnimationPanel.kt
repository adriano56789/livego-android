package com.livego.app.ui.screens.live

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/** Réplica de components/live/GiftAnimationPanel.tsx — camada transparente p/ animações de presente. */
data class GiftPayload(
    val id: String? = null,
    val giftName: String = "",
    val fromUserName: String = "",
    val animationUrl: String = "",
)

@Composable
fun GiftAnimationPanel(
    activeGifts: List<Pair<GiftPayload, Int>> = emptyList(),
    onGiftStarted: (GiftPayload) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxSize().background(Color.Transparent)) {
        // Cada presente ativo renderiza um FullScreenGiftAnimation no seu slot
        activeGifts.forEach { (payload, slot) ->
            FullScreenGiftAnimation(
                payload = GiftAnimationPayload(
                    id = payload.id ?: "",
                    gift = GiftAnimationGift(name = payload.giftName, animationUrl = payload.animationUrl),
                    fromUser = GiftAnimationUser(name = payload.fromUserName),
                    quantity = 1,
                ),
                slot = slot,
                onEnd = {},
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}
