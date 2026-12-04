package com.livego.app.ui.screens.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.frames.Frame20275
import com.livego.app.ui.screens.icons.frames.FrameBaroqueElegance
import com.livego.app.ui.screens.icons.frames.FrameBlueCrystal
import com.livego.app.ui.screens.icons.frames.FrameCelestialCrown
import com.livego.app.ui.screens.icons.frames.FrameCopperPearls
import com.livego.app.ui.screens.icons.frames.FrameCosmicFire
import com.livego.app.ui.screens.icons.frames.FrameMysticalWings
import com.livego.app.ui.screens.icons.frames.FrameNeonFeathers
import com.livego.app.ui.screens.icons.frames.FrameOrnateMagenta
import com.livego.app.ui.screens.icons.frames.FrameRoseGarden

/** Réplica de components/ui/AvatarWithFrame.tsx — avatar circular + moldura animada. */

enum class FrameAvatarSize(val dp: Dp) { Sm(48.dp), Md(64.dp), Lg(80.dp), Xl(96.dp) }

private fun frameFor(frameId: String?): (@Composable (Modifier, Dp) -> Unit)? = when (frameId) {
    "FrameBlueCrystal" -> { m, s -> FrameBlueCrystal(m, s) }
    "FrameRoseGarden" -> { m, s -> FrameRoseGarden(m, s) }
    "FrameCopperPearls" -> { m, s -> FrameCopperPearls(m, s) }
    "FrameOrnateMagenta" -> { m, s -> FrameOrnateMagenta(m, s) }
    "FrameNeonFeathers" -> { m, s -> FrameNeonFeathers(m, s) }
    "FrameBaroqueElegance" -> { m, s -> FrameBaroqueElegance(m, s) }
    "FrameMysticalWings" -> { m, s -> FrameMysticalWings(m, s) }
    "FrameCosmicFire" -> { m, s -> FrameCosmicFire(m, s) }
    "FrameCelestialCrown" -> { m, s -> FrameCelestialCrown(m, s) }
    "Frame20275" -> { m, s -> Frame20275(m, s) }
    else -> null
}

@Composable
fun AvatarWithFrame(
    modifier: Modifier = Modifier,
    avatarUrl: String? = null,
    name: String = "?",
    activeFrameId: String? = null,
    showFrame: Boolean = true,
    size: FrameAvatarSize = FrameAvatarSize.Md,
    sizeDp: Dp? = null,
    onClick: (() -> Unit)? = null,
) {
    val dim = sizeDp ?: size.dp
    val frame = if (showFrame) frameFor(activeFrameId) else null

    Box(modifier.size(dim)) {
        // avatar (zIndex 1)
        Box(
            Modifier
                .size(dim)
                .clip(CircleShape)
                .background(Color(0xFF111111))
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            if (!avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = name,
                    modifier = Modifier.size(dim).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                // placeholder SVG "?" do web
                Text("?", color = Color.White)
            }
        }
        // frame por cima (zIndex 2)
        if (frame != null) {
            Box(Modifier.size(dim)) {
                frame(Modifier.size(dim), dim)
            }
        }
    }
}
