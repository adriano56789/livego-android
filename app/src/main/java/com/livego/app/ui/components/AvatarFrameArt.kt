package com.livego.app.ui.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.caverock.androidsvg.SVG

/**
 * Arte das molduras de avatar — mesmos SVGs do front-end web
 * (components/icons/frames → assets/frames).
 * Frame20275 no web é vídeo VAP; aqui usa o PNG estático de placeholder.
 */
@Composable
fun AvatarFrameArt(frameId: String?, modifier: Modifier = Modifier, size: Dp? = 104.dp) {
    val context = LocalContext.current
    if (frameId.isNullOrBlank()) return
    val m = if (size != null) modifier.size(size) else modifier

    if (frameId == "Frame20275") {
        val bmp = remember {
            runCatching {
                context.assets.open("frames/frame20275.png").use { BitmapFactory.decodeStream(it) }
            }.getOrNull()?.asImageBitmap()
        }
        if (bmp != null) {
            Image(
                bitmap = bmp, contentDescription = null,
                modifier = m, contentScale = ContentScale.Fit,
            )
        }
        return
    }

    val bmp = remember(frameId) {
        runCatching {
            val pic = SVG.getFromAsset(context.assets, "frames/$frameId.svg")
                .renderToPicture(512, 512)
            Bitmap.createBitmap(512, 512, Bitmap.Config.ARGB_8888).also { bmp ->
                android.graphics.Canvas(bmp).drawPicture(pic)
            }
        }.getOrNull()
    } ?: return

    Image(
        bitmap = bmp.asImageBitmap(), contentDescription = null,
        modifier = m, contentScale = ContentScale.Fit,
    )
}
