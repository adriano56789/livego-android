package com.livego.app.ui.screens.icons

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.compose.foundation.shape.RoundedCornerShape

// Ícones que o conversor automático não cobriu: export default, <img> de bandeiras,
// e SVGs com <text>/gradientes que precisam de composição manual.

private fun singlePathIcon(name: String, w: Float, h: Float, vararg paths: Pair<String, String>): ImageVector {
    var b = ImageVector.Builder(
        name = name,
        defaultWidth = w.dp,
        defaultHeight = h.dp,
        viewportWidth = w,
        viewportHeight = h
    )
    for ((d, fill) in paths) {
        b = b.addPath(
            pathData = PathParser().parsePathString(d).toNodes(),
            fill = SolidColor(Color(0xFF000000))
        )
    }
    return b.build()
}

@Composable
fun FriendIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(imageVector = FriendIconVector, contentDescription = null, modifier = modifier.size(24.dp), tint = tint)
}

private val FriendIconVector: ImageVector by lazy {
    ImageVector.Builder("FriendIcon", 24.dp, 24.dp, 24f, 24f)
        .addPath(
            pathData = PathParser().parsePathString("M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 3c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm0 14.2c-2.5 0-4.71-1.28-6-3.22.03-1.99 4-3.08 6-3.08 1.99 0 5.97 1.09 6 3.08-1.29 1.94-3.5 3.22-6 3.22z").toNodes(),
            fill = SolidColor(Color(0xFF000000))
        )
        .build()
}

@Composable
fun FullscreenIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(imageVector = FullscreenIconVector, contentDescription = null, modifier = modifier.size(24.dp), tint = tint)
}

private val FullscreenIconVector: ImageVector by lazy {
    ImageVector.Builder("FullscreenIcon", 24.dp, 24.dp, 24f, 24f)
        .addPath(
            pathData = PathParser().parsePathString("M7 14H5a5 5 0 005 5v2a5 5 0 005-5h2a5 5 0 005 5v2a5 5 0 005-5H7zm0 0h2a5 5 0 005 5v2a5 5 0 005-5H2zm0 4h2a5 5 0 005 5v2a5 5 0 005-5H2zm0 8h2a5 5 0 005 5v2a5 5 0 005-5H2z").toNodes(),
            fill = SolidColor(Color(0xFF000000))
        )
        .build()
}

@Composable
fun VolumeUpIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(imageVector = VolumeUpIconVector, contentDescription = null, modifier = modifier.size(24.dp), tint = tint)
}

private val VolumeUpIconVector: ImageVector by lazy {
    ImageVector.Builder("VolumeUpIcon", 24.dp, 24.dp, 24f, 24f)
        .addPath(
            pathData = PathParser().parsePathString("M3 9v6h4l5 4v-6H3zm7.5 0a1 1 0 011 1v6a1 1 0 01-1h4a1 1 0 011-1V9a1 1 0 011-1z").toNodes(),
            fill = SolidColor(Color(0xFF000000))
        )
        .addPath(
            pathData = PathParser().parsePathString("M14.5 0a1 1 0 011 1v6a1 1 0 01-1h4a1 1 0 011-1V9a1 1 0 011-1z").toNodes(),
            fill = SolidColor(Color(0xFF000000))
        )
        .build()
}

@Composable
fun VolumeDownIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(imageVector = VolumeDownIconVector, contentDescription = null, modifier = modifier.size(24.dp), tint = tint)
}

private val VolumeDownIconVector: ImageVector by lazy {
    ImageVector.Builder("VolumeDownIcon", 24.dp, 24.dp, 24f, 24f)
        .addPath(
            pathData = PathParser().parsePathString("M3 15v-6h4l5-4v6H3zm7.5 0a1 1 0 011-1v6a1 1 0 01-1h4a1 1 0 011-1V15a1 1 0 011-1z").toNodes(),
            fill = SolidColor(Color(0xFF000000))
        )
        .addPath(
            pathData = PathParser().parsePathString("M14.5 0a1 1 0 011-1v6a1 1 0 01-1h4a1 1 0 011-1V15a1 1 0 011-1z").toNodes(),
            fill = SolidColor(Color(0xFF000000))
        )
        .build()
}

@Composable
fun VolumeOffIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(imageVector = VolumeOffIconVector, contentDescription = null, modifier = modifier.size(24.dp), tint = tint)
}

private val VolumeOffIconVector: ImageVector by lazy {
    ImageVector.Builder("VolumeOffIcon", 24.dp, 24.dp, 24f, 24f)
        .addPath(
            pathData = PathParser().parsePathString("M5.889 16H3a4 4 0 004 4v6a4 4 0 004-4h1.172l-3.172-3.172z").toNodes(),
            fill = SolidColor(Color(0xFF000000))
        )
        .addPath(
            pathData = PathParser().parsePathString("M1 9a1 1 0 011-1v6a1 1 0 01-1h5a1 1 0 011 1v6a1 1 0 01-1H1z").toNodes(),
            fill = SolidColor(Color(0xFF000000))
        )
        .addPath(
            pathData = PathParser().parsePathString("M10 9a1 1 0 011-1v6a1 1 0 01-1h5a1 1 0 011 1v6a1 1 0 01-1h-5a1 1 0 01-1z").toNodes(),
            fill = SolidColor(Color(0xFF000000))
        )
        .addPath(
            pathData = PathParser().parsePathString("M18 9a1 1 0 011-1v6a1 1 0 01-1h5a1 1 0 011 1v6a1 1 0 01-1h-5a1 1 0 01-1z").toNodes(),
            fill = SolidColor(Color(0xFF000000))
        )
        .build()
}

// Bandeiras — no web são <img src="https://flagcdn.com/xx.svg">. Aqui usamos AsyncImage igual.
@Composable
fun ArgentinaFlagIcon(modifier: Modifier = Modifier) {
    AsyncImage(model = "https://flagcdn.com/ar.svg", contentDescription = trRaw("Argentina"),
        modifier = modifier.size(24.dp), contentScale = ContentScale.Crop)
}

@Composable
fun BrazilFlagIcon(modifier: Modifier = Modifier) {
    AsyncImage(model = "https://flagcdn.com/br.svg", contentDescription = trRaw("Brasil"),
        modifier = modifier.size(24.dp), contentScale = ContentScale.Crop)
}

@Composable
fun ColombiaFlagIcon(modifier: Modifier = Modifier) {
    AsyncImage(model = "https://flagcdn.com/co.svg", contentDescription = trRaw("Colombia"),
        modifier = modifier.size(24.dp), contentScale = ContentScale.Crop)
}

@Composable
fun EcuadorFlagIcon(modifier: Modifier = Modifier) {
    AsyncImage(model = "https://flagcdn.com/ec.svg", contentDescription = trRaw("Equador"),
        modifier = modifier.size(24.dp), contentScale = ContentScale.Crop)
}

@Composable
fun PhilippinesFlagIcon(modifier: Modifier = Modifier) {
    AsyncImage(model = "https://flagcdn.com/ph.svg", contentDescription = trRaw("Filipinas"),
        modifier = modifier.size(24.dp), contentScale = ContentScale.Crop)
}

@Composable
fun PortugalFlagIcon(modifier: Modifier = Modifier) {
    AsyncImage(model = "https://flagcdn.com/pt.svg", contentDescription = trRaw("Portugal"),
        modifier = modifier.size(24.dp), contentScale = ContentScale.Crop)
}

@Composable
fun USAFlagIcon(modifier: Modifier = Modifier) {
    AsyncImage(model = "https://flagcdn.com/us.svg", contentDescription = trRaw("EUA"),
        modifier = modifier.size(24.dp), contentScale = ContentScale.Crop)
}

// Moeda de ouro com "G" — círculo #FBBF24 + anel #FDE047 + texto G branco.
@Composable
fun GoldCoinWithGIcon(modifier: Modifier = Modifier.size(24.dp)) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .drawBehind {
                    drawCircle(color = Color(0xFFFBBF24))
                    drawCircle(color = Color(0xFFFDE047), radius = size.minDimension * 0.4f, style = androidx.compose.ui.graphics.drawscope.Stroke(width = size.minDimension * 0.0625f))
                }
        )
        Text(
            "G",
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            // O "G" do SVG web fica centralizado na moeda; no Compose o
            // line-box do texto empurra o glifo para baixo, então zera o
            // font padding e sobe 0,5dp para alinhar no centro exato.
            modifier = Modifier.offset(y = (-0.5).dp),
            style = androidx.compose.ui.text.TextStyle(
                platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                    includeFontPadding = false,
                ),
            ),
        )
    }
}

// PK — retângulo arredondado com gradiente magenta→ciano + texto "PK".
@Composable
fun PKIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(20.dp))
            .drawBehind {
                drawRect(brush = Brush.linearGradient(listOf(Color(0xFFFF00FF), Color(0xFF00FFFF)), start = Offset.Zero, end = Offset(size.width, size.height)))
            },
        contentAlignment = Alignment.Center
    ) {
        Text(trRaw("PK"), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
    }
}

// Pix — retângulo #32BCAD rx=8 + texto "P".
@Composable
fun PixIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .drawBehind { drawRect(color = Color(0xFF32BCAD)) },
        contentAlignment = Alignment.Center
    ) {
        Text("P", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
    }
}

// LiveGoLogo — play + wordmark "livenza" (gradiente roxo #A04D9C→#4F266A).
@Composable
fun LiveGoLogo(modifier: Modifier = Modifier) {
    val grad = Brush.linearGradient(listOf(Color(0xFFA04D9C), Color(0xFF4F266A)))
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.Canvas(Modifier.size(width = 34.dp, height = 26.dp)) {
            val s = size.width / 24f
            val path = androidx.compose.ui.graphics.Path().apply {
                moveTo(6f * s, 3f * s)
                lineTo(20f * s, 12f * s)
                lineTo(6f * s, 21f * s)
                close()
            }
            drawPath(path, grad)
        }
        Spacer(Modifier.size(4.dp))
        Text(
            trRaw("livenza"),
            style = androidx.compose.ui.text.TextStyle(brush = grad),
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// LinkIcon — dois elos entrelaçados (estilo Heroicons "link").
@Composable
fun LinkIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    androidx.compose.foundation.Canvas(modifier.size(24.dp)) {
        val s = size.minDimension / 24f
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
            width = 1.7f * s,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        withTransform({
            rotate(45f, pivot = androidx.compose.ui.geometry.Offset(size.width / 2, size.height / 2))
        }) {
            drawRoundRect(
                color = tint,
                topLeft = androidx.compose.ui.geometry.Offset(5.5f * s, 6.5f * s),
                size = androidx.compose.ui.geometry.Size(5.5f * s, 11f * s),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.75f * s),
                style = stroke
            )
            drawRoundRect(
                color = tint,
                topLeft = androidx.compose.ui.geometry.Offset(13f * s, 6.5f * s),
                size = androidx.compose.ui.geometry.Size(5.5f * s, 11f * s),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.75f * s),
                style = stroke
            )
        }
    }
}

// SmartphoneIcon — retângulo de celular com traço inferior (estilo Heroicons "device-phone-mobile").
@Composable
fun SmartphoneIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    androidx.compose.foundation.Canvas(modifier.size(24.dp)) {
        val s = size.minDimension / 24f
        val stroke = androidx.compose.ui.graphics.drawscope.Stroke(
            width = 1.7f * s,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
        drawRoundRect(
            color = tint,
            topLeft = androidx.compose.ui.geometry.Offset(6f * s, 2f * s),
            size = androidx.compose.ui.geometry.Size(12f * s, 20f * s),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f * s),
            style = stroke
        )
        drawLine(
            color = tint,
            start = androidx.compose.ui.geometry.Offset(10.5f * s, 18.5f * s),
            end = androidx.compose.ui.geometry.Offset(13.5f * s, 18.5f * s),
            strokeWidth = 1.7f * s,
            cap = androidx.compose.ui.graphics.StrokeCap.Round
        )
    }
}
