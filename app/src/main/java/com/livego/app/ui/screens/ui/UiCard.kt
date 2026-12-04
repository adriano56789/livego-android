package com.livego.app.ui.screens.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable 
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Réplica de components/ui/Card.tsx — card glass + Header/Content/Footer. */

enum class CardPadding { None, Sm, Md, Lg }
enum class CardShadow { None, Sm, Md, Lg }
enum class CardRounded { None, Sm, Md, Lg, Full }

@Composable
fun UiCard(
    modifier: Modifier = Modifier,
    padding: CardPadding = CardPadding.Md,
    shadow: CardShadow = CardShadow.Md,
    rounded: CardRounded = CardRounded.Lg,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val pad = when (padding) { CardPadding.None -> 0.dp; CardPadding.Sm -> 12.dp; CardPadding.Md -> 16.dp; CardPadding.Lg -> 24.dp }
    val elev = when (shadow) { CardShadow.None -> 0.dp; CardShadow.Sm -> 2.dp; CardShadow.Md -> 6.dp; CardShadow.Lg -> 12.dp }
    val rad = when (rounded) {
        CardRounded.None -> 0.dp; CardRounded.Sm -> 2.dp; CardRounded.Md -> 6.dp; CardRounded.Lg -> 8.dp; CardRounded.Full -> 999.dp
    }
    val shape = RoundedCornerShape(rad)
    Box(
        modifier = modifier
            .shadow(elev, shape)
            .clip(shape)
            .background(Color(0xFF111827).copy(alpha = 0.85f))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(pad)
    ) {
        content()
    }
}

@Composable
fun CardHeader(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier.padding(bottom = 16.dp)) { content() }
}

@Composable
fun CardContent(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(modifier) { content() }
}

@Composable
fun CardFooter(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Column(modifier.fillMaxWidth().padding(top = 16.dp)) {
        HorizontalDivider(color = Color(0xFF1F2937))
        Spacer(Modifier.height(16.dp))
        content()
    }
}
