package com.livego.app.ui.screens.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Réplica de components/ui/FrameVapPlayer.tsx — container do player VAP em loop
 * para molduras animadas (ex.: Frame20275). No Android o VAP é substituído pelo
 * asset MP4/placeholder — este composable é o container fiel (absolute inset 0).
 */
@Composable
fun FrameVapPlayer(
    modifier: Modifier = Modifier,
    frameId: String = "",
    src: String = "",
    content: (@Composable () -> Unit)? = null,
) {
    Box(modifier.fillMaxSize()) {
        content?.invoke()
    }
}
