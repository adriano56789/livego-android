package com.livego.app.ui.screens.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Réplica de components/ui/Button.tsx — variantes primary/secondary/outline/ghost. */

enum class UiButtonVariant { Primary, Secondary, Outline, Ghost }
enum class UiButtonSize { Sm, Md, Lg }

@Composable
fun UiButton(
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    variant: UiButtonVariant = UiButtonVariant.Primary,
    size: UiButtonSize = UiButtonSize.Md,
    enabled: Boolean = true,
    loading: Boolean = false,
    content: @Composable () -> Unit,
) {
    val (bg, fg, borderColor) = when (variant) {
        UiButtonVariant.Primary -> Triple(Color(0xFF9333EA), Color.White, Color.Transparent)
        UiButtonVariant.Secondary -> Triple(Color(0xFF4B5563), Color.White, Color.Transparent)
        UiButtonVariant.Outline -> Triple(Color.Transparent, Color(0xFF9333EA), Color(0xFF9333EA))
        UiButtonVariant.Ghost -> Triple(Color.Transparent, Color(0xFFD1D5DB), Color.Transparent)
    }
    val paddingV = when (size) { UiButtonSize.Sm -> 6.dp; UiButtonSize.Md -> 8.dp; UiButtonSize.Lg -> 12.dp }
    val paddingH = when (size) { UiButtonSize.Sm -> 12.dp; UiButtonSize.Md -> 16.dp; UiButtonSize.Lg -> 24.dp }
    val fontSize = when (size) { UiButtonSize.Sm -> 14.sp; UiButtonSize.Md -> 16.sp; UiButtonSize.Lg -> 18.sp }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .then(if (borderColor != Color.Transparent) Modifier.border(2.dp, borderColor, RoundedCornerShape(8.dp)) else Modifier)
            .clickable(enabled = enabled && !loading, onClick = onClick)
            .padding(horizontal = paddingH, vertical = paddingV),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(16.dp), color = fg, strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
        }
        androidx.compose.runtime.CompositionLocalProvider(
            androidx.compose.material3.LocalContentColor provides fg
        ) {
            content()
        }
    }
}
