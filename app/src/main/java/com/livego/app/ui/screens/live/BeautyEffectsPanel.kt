package com.livego.app.ui.screens.live

import androidx.compose.foundation.background
import com.livego.app.ui.screens.live.retouch.RetouchPanelHost
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Réplica de components/live/BeautyEffectsPanel.tsx — wrapper do painel de retouch (bottom sheet). */
@Composable
fun BeautyEffectsPanel(
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier.fillMaxWidth().fillMaxHeight(0.52f)
            .background(androidx.compose.ui.graphics.Color.Transparent)
    ) {
        RetouchPanelHost(onClose = onClose, modifier = Modifier.fillMaxSize())
    }
}
