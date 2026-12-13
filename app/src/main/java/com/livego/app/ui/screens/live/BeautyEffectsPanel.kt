package com.livego.app.ui.screens.live

import androidx.compose.foundation.background
import com.livego.app.services.beauty.BeautyParams
import com.livego.app.ui.screens.live.retouch.RetouchPanelHost
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/** Réplica de components/live/BeautyEffectsPanel.tsx — wrapper do painel de retouch (bottom sheet). */
@Composable
fun BeautyEffectsPanel(
    onClose: () -> Unit = {},
    onParamsChange: (BeautyParams) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // O painel sempre fica ancorado na parte de baixo da tela, nunca no topo:
    // o Box externo ocupa a área disponível e centraliza o painel embaixo.
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.52f)
                .background(androidx.compose.ui.graphics.Color.Transparent)
        ) {
            RetouchPanelHost(
                onClose = onClose,
                onParamsChange = onParamsChange,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
