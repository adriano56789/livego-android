package com.livego.app.ui.screens.icons

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.dp

@Composable
fun ActionIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = ActionIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val ActionIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "ActionIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M13.19 8.688a4.5 4.5 0 011.242 7.244l-4.5 4.5a4.5 4.5 0 01-6.364-6.364l1.757-1.757m13.35-.622l1.757-1.757a4.5 4.5 0 00-6.364-6.364l-4.5 4.5a4.5 4.5 0 001.242 7.244").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun AvatarProtectIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = AvatarProtectIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val AvatarProtectIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "AvatarProtectIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M9 12.75L11.25 15 15 9.75m-3-7.036A11.959 11.959 0 013.598 6 11.99 11.99 0 003 9.749c0 5.592 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.31-.21-2.571-.598-3.751h-.152c-3.196 0-6.1-1.248-8.25-3.286zm0 13.036h.008v.008h-.008v-.008z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun BackIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = BackIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val BackIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "BackIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M15.75 19.5L8.25 12l7.5-7.5").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun BankIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = BankIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val BankIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "BankIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 21v-8.25M15.75 21v-8.25M8.25 21v-8.25M3 9l9-6 9 6m-1.5 12V10.332A48.36 48.36 0 0012 9.75c-2.551 0-5.056.2-7.5.582V21M3 21h18").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun BattleIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = BattleIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val BattleIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "BattleIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M6.75 21L3 17.25V3h14.25L21 6.75V21H6.75z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M9 21V3").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M15 21V3").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M3 17.25h18").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M3 6.75h18").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun BellIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = BellIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val BellIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "BellIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M14.857 17.082a23.848 23.848 0 005.454-1.31A8.967 8.967 0 0118 9.75v-.7V9A6 6 0 006 9v.75a8.967 8.967 0 01-2.312 6.022c1.733.64 3.56 1.085 5.455 1.31m5.714 0a24.255 24.255 0 01-5.714 0m5.714 0a3 3 0 11-5.714 0").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun BellOffIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = BellOffIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val BellOffIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "BellOffIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M9.143 5.902a6.002 6.002 0 018.046 5.344v.75a8.967 8.967 0 01-2.312 6.022c1.733.64 3.56 1.085 5.455 1.31m-15.352-2.175a24.255 24.255 0 0111.439 2.175 3 3 0 00-5.717-2.175m-5.722 0A24.255 24.255 0 0112 17.082M6 9v.75a8.967 8.967 0 01-2.312 6.022A23.848 23.848 0 006.45 17.5m.206-12.016a6 6 0 00-6 8.266M3 3l18 18").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun BlockIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = BlockIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val BlockIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "BlockIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M18.364 18.364A9 9 0 005.636 5.636m12.728 12.728A9 9 0 015.636 5.636m12.728 12.728L5.636 5.636").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun BookOpenIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = BookOpenIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val BookOpenIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "BookOpenIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 6.253v13m0-13C10.832 5.477 9.246 5 7.5 5S4.168 5.477 3 6.253v13C4.168 18.477 5.754 18 7.5 18s3.332.477 4.5 1.253m0-13C13.168 5.477 14.754 5 16.5 5c1.747 0 3.332.477 4.5 1.253v13C19.832 18.477 18.246 18 16.5 18c-1.746 0-3.332.477-4.5 1.253").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun BuzzCastLogoIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = BuzzCastLogoIconVector,
        contentDescription = null,
        modifier = modifier.size(48.dp),
        tint = Color.Unspecified
    )
}

private val BuzzCastLogoIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "BuzzCastLogoIcon",
        defaultWidth = 48.0f.dp,
        defaultHeight = 48.0f.dp,
        viewportWidth = 48.0f,
        viewportHeight = 48.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M 12.0 0.0 h 24.0 a 12.0 12.0 0 0 1 12.0 12.0 v 24.0 a 12.0 12.0 0 0 1 -12.0 12.0 h -24.0 a 12.0 12.0 0 0 1 -12.0 -12.0 v -24.0 a 12.0 12.0 0 0 1 12.0 -12.0 Z").toNodes(),
            fill = SolidColor(Color(0xFF3C82F6)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M22.5 16C19.1863 16 16.5 18.6863 16.5 22V26C16.5 29.3137 19.1863 32 22.5 32").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 3.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M31 19.5H32C32.8284 19.5 33.5 20.1716 33.5 21V21C33.5 21.8284 32.8284 22.5 32 22.5H31V19.5Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M19 24H27").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 3.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun CameraIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = CameraIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val CameraIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "CameraIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M15.75 10.5l4.72-4.72a.75.75 0 011.28.53v11.38a.75.75 0 01-1.28.53l-4.72-4.72M4.5 18.75h9a2.25 2.25 0 002.25-2.25v-9A2.25 2.25 0 0013.5 5.25h-9a2.25 2.25 0 00-2.25 2.25v9A2.25 2.25 0 004.5 18.75z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun CastleGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = CastleGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val CastleGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "CastleGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12,24 L12,56 L52,56 L52,24 L44,24 L44,16 L36,8 L28,16 L28,24 Z").toNodes(),
            fill = SolidColor(Color(0xFFC084FC)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M16,28 L16,52 L48,52 L48,28 L40,28 L40,20 L32,12 L24,20 L24,28 Z").toNodes(),
            fill = SolidColor(Color(0xFFC084FC)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 28.0 40.0 h 8.0 v 12.0 h -8.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFC084FC)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun ChatBubbleIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = ChatBubbleIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val ChatBubbleIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "ChatBubbleIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M20.25 8.511c.884.284 1.5 1.128 1.5 2.097v4.286c0 1.136-.847 2.1-1.98 2.193l-3.72 3.72a.75.75 0 01-1.06 0l-3.72-3.72H6.31c-1.136 0-1.98-.967-1.98-2.193v-4.286c0-.97.616-1.813 1.5-2.097M16.5 5.25h-9a.75.75 0 000 1.5h9a.75.75 0 000-1.5z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun CheckCircleIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = CheckCircleIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val CheckCircleIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "CheckCircleIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M9 12.75L11.25 15 15 9.75M21 12a9 9 0 11-18 0 9 9 0 0118 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun CheckIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = CheckIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val CheckIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "CheckIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M4.5 12.75l6 6 9-13.5").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun ChevronRightIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = ChevronRightIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val ChevronRightIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "ChevronRightIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M8.25 4.5l7.5 7.5-7.5 7.5").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun ClockIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = ClockIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val ClockIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "ClockIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 6v6h4.5m4.5 0a9 9 0 11-18 0 9 9 0 0118 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun CloseIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = CloseIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val CloseIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "CloseIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M6 18L18 6M6 6l12 12").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun CopyIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = CopyIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val CopyIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "CopyIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M15.666 3.888A2.25 2.25 0 0013.5 2.25h-3c-1.03 0-1.9.693-2.166 1.638m7.332 0c.055.194.084.4.084.612v0a2.25 2.25 0 01-2.25 2.25h-1.5a2.25 2.25 0 01-2.25-2.25v0c0-.212.03-.418.084-.612m7.332 0c.646.049 1.288.11 1.927.184 1.1.128 1.907 1.077 1.907 2.185V19.5a2.25 2.25 0 01-2.25 2.25H6.75A2.25 2.25 0 014.5 19.5V6.257c0-1.108.806-2.057 1.907-2.185a48.208 48.208 0 011.927-.184").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun CreditCardIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = CreditCardIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val CreditCardIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "CreditCardIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M2.25 8.25h19.5M2.25 9h19.5m-16.5 5.25h6m-6 2.25h3m-3.75 3h15a2.25 2.25 0 002.25-2.25V6.75A2.25 2.25 0 0019.5 4.5h-15a2.25 2.25 0 00-2.25 2.25v10.5A2.25 2.25 0 004.5 19.5z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun CrownIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = CrownIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val CrownIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "CrownIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M5 16L3 5L8.5 10L12 4L15.5 10L21 5L19 16H5ZM19 19C19 19.5523 18.5523 20 18 20H6C5.44772 20 5 19.5523 5 19V17H19V19Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M2 6C2 5.44772 2.44772 5 3 5C3.55228 5 4 5.44772 4 6V6.17071L6.6857 11.2335L11.1213 4.12132C11.3106 3.81829 11.6429 3.63461 12 3.63461C12.3571 3.63461 12.6894 3.81829 12.8787 4.12132L17.3143 11.2335L20 6.17071V6C20 5.44772 20.4477 5 21 5C21.5523 5 22 5.44772 22 6C22 6.36706 21.8016 6.68925 21.5034 6.86877L19 17H5L2.49662 6.86877C2.19842 6.68925 2 6.36706 2 6Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M5 18C5 17.4477 5.44772 17 6 17H18C18.5523 17 19 17.4477 19 18V19C19 19.5523 18.5523 20 18 20H6C5.44772 20 5 19.5523 5 19V18Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun DetailsIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = DetailsIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val DetailsIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "DetailsIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M3.75 6.75h16.5M3.75 12h16.5m-16.5 5.25h16.5").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun DiamondIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = DiamondIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val DiamondIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "DiamondIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 2L6 8l6 14 6-14L12 2z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M6 8h12").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M12 2v6").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M12 22v-8").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M6 8l6 6 6-6").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun DocumentTextIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = DocumentTextIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val DocumentTextIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "DocumentTextIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M19.5 14.25v-2.625a3.375 3.375 0 00-3.375-3.375h-1.5A1.125 1.125 0 0113.5 7.125v-1.5a3.375 3.375 0 00-3.375-3.375H8.25m0 12.75h7.5m-7.5 3H12M10.5 2.25H5.625c-.621 0-1.125.504-1.125 1.125v17.25c0 .621.504 1.125 1.125 1.125h12.75c.621 0 1.125-.504 1.125-1.125V11.25a9 9 0 00-9-9z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun DollarCircleIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = DollarCircleIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val DollarCircleIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "DollarCircleIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 6v12m-3-2.818l.879.659c1.171.879 3.07.879 4.242 0 1.172-.879 1.172-2.303 0-3.182C13.536 12.219 12.768 12 12 12c-.725 0-1.45-.22-2.003-.659-1.106-.879-1.106-2.303 0-3.182.577-.437 1.28-.659 2.003-.659c.725 0 1.45.22 2.003.659l.879.659m0-3.356a9 9 0 100 12.728").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun DoubleCheckIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = DoubleCheckIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val DoubleCheckIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "DoubleCheckIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M4.5 12.75l6 6 9-13.5").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M19.5 12.75l-6 6").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun DownloadIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = DownloadIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val DownloadIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "DownloadIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M3 16.5v2.25A2.25 2.25 0 005.25 21h13.5A2.25 2.25 0 0021 18.75V16.5M12 12.75l-3-3m3 3l3-3m-3 3V3").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun DragonEntryIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = DragonEntryIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val DragonEntryIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "DragonEntryIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12,32 C 12,16 32,8 44,16 C 52,20 52,28 48,32 C 52,36 52,44 44,48 C 32,56 12,48 12,32 Z").toNodes(),
            fill = SolidColor(Color(0xFF22D3EE)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M20,32 C 20,22 32,18 40,22 C 44,24 44,28 42,32 C 44,36 44,40 40,42 C 32,46 20,42 20,32 Z").toNodes(),
            fill = SolidColor(Color(0xFFA5F3FC)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 33.0 28.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF083344)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M12,32 C 16,30 20,28 24,28 M14,36 C 18,34 22,32 26,32 M14,28 C 18,26 22,24 26,24").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF0E7490)),
            strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun DragonGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = DragonGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val DragonGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "DragonGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M48,8 C52,4 56,4 56,8 C56,12 52,16 48,12 M40,4 C48,0 52,4 52,12 C52,20 44,24 40,20").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF4ADE80)),
            strokeLineWidth = 4.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M12,20 C4,28 4,36 12,44 C20,52 28,52 36,44 C44,36 48,28 48,20 C48,12 40,8 32,8 C24,8 16,12 12,20 Z").toNodes(),
            fill = SolidColor(Color(0xFF4ADE80)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M16,24 C12,30 12,36 16,40 C20,44 26,44 30,40 C34,36 36,30 36,24 C36,18 30,14 24,14 C18,14 16,18 16,24 Z").toNodes(),
            fill = SolidColor(Color(0xFFBBF7D0)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 21.0 24.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF052E16)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun EnvelopeIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = EnvelopeIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val EnvelopeIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "EnvelopeIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M21.75 6.75v10.5a2.25 2.25 0 01-2.25 2.25h-15a2.25 2.25 0 01-2.25-2.25V6.75m19.5 0A2.25 2.25 0 0019.5 4.5h-15a2.25 2.25 0 00-2.25 2.25m19.5 0v.243a2.25 2.25 0 01-1.07 1.916l-7.5 4.615a2.25 2.25 0 01-2.36 0L3.32 8.91a2.25 2.25 0 01-1.07-1.916V6.75").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun ExpandIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = ExpandIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val ExpandIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "ExpandIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M3.75 3.75v4.5m0-4.5h4.5m-4.5 0L9 9M3.75 20.25v-4.5m0 4.5h4.5m-4.5 0L9 15M20.25 3.75v4.5m0-4.5h-4.5m4.5 0L15 9m5.25 11.25v-4.5m0 4.5h-4.5m4.5 0L15 15").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun EyeIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = EyeIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val EyeIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "EyeIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M2.036 12.322a1.012 1.012 0 010-.639C3.423 7.51 7.36 4.5 12 4.5c4.638 0 8.573 3.007 9.963 7.178.07.207.07.431 0 .639C20.577 16.49 16.64 19.5 12 19.5c-4.638 0-8.573-3.007-9.963-7.178z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M15 12a3 3 0 11-6 0 3 3 0 016 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun FAQIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = FAQIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val FAQIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "FAQIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M9.879 7.519c1.171-1.025 3.071-1.025 4.242 0 1.172 1.025 1.172 2.687 0 3.712-.203.179-.43.326-.67.442-.745.361-1.45.999-1.45 1.827v.75M21 12a9 9 0 11-18 0 9 9 0 0118 0zm-9 5.25h.008v.008H12v-.008z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun FacebookIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = FacebookIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val FacebookIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "FacebookIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M22 12c0-5.523-4.477-10-10-10S2 6.477 2 12c0 4.991 3.657 9.128 8.438 9.879V14.89h-2.54V12h2.54V9.797c0-2.506 1.492-3.89 3.777-3.89 1.094 0 2.238.195 2.238.195v2.46h-1.26c-1.243 0-1.63.771-1.63 1.562V12h2.773l-.443 2.89h-2.33v6.989C18.343 21.128 22 16.991 22 12z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun FansIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = FansIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val FansIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "FansIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M18 18.72a9.094 9.094 0 003.741-.479 3 3 0 00-4.682-2.72m-7.5-2.28a4.5 4.5 0 00-1.88-3.762A4.5 4.5 0 0012 6c1.248 0 2.39.62 3.146 1.581M15 18.72a9.094 9.094 0 01-3.741-.479 3 3 0 01-4.682-2.72m-7.5-2.28a4.5 4.5 0 011.88-3.762A4.5 4.5 0 0112 6c-1.248 0-2.39.62-3.146 1.581").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun FemaleIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = FemaleIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val FemaleIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "FemaleIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 12a5 5 0 100-10 5 5 0 000 10zm0 0v8m-4-4h8").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun FilterIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = FilterIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val FilterIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "FilterIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 3c2.755 0 5.455.232 8.083.678.533.09.917.556.917 1.096v1.044a2.25 2.25 0 01-.659 1.591l-5.432 5.432a2.25 2.25 0 00-.659 1.591v2.927a2.25 2.25 0 01-1.244 2.013L9.75 21v-6.572a2.25 2.25 0 00-.659-1.591L3.659 7.409A2.25 2.25 0 013 5.818V4.774c0-.54.384-1.006.917-1.096A48.32 48.32 0 0112 3z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun FirePhoenixEntryIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = FirePhoenixEntryIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val FirePhoenixEntryIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "FirePhoenixEntryIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M32,10 C 50,20 52,40 46,54 C 40,40 36,32 32,30 C 28,32 24,40 18,54 C 12,40 14,20 32,10 Z").toNodes(),
            fill = SolidColor(Color(0xFFFEF08A)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32,18 C 40,26 42,40 38,50 C 36,40 34,35 32,34 C 30,35 28,40 26,50 C 22,40 24,26 32,18 Z").toNodes(),
            fill = SolidColor(Color(0xFFFDE047)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun FriendRequestListIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = FriendRequestListIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = Color.Unspecified
    )
}

private val FriendRequestListIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "FriendRequestListIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M19 7.5v3m0 0v3m0-3h3m-3 0h-3m-2.25-4.125a3.375 3.375 0 11-6.75 0 3.375 3.375 0 016.75 0zM4 19.235v-.11a6.375 6.375 0 0112.75 0v.109A12.318 12.318 0 018.624 21c-2.331 0-4.512-.645-6.374-1.766z").toNodes(),
            fill = null,
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun GalaxyGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = GalaxyGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val GalaxyGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "GalaxyGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M 12.0 0.0 h 40.0 a 12.0 12.0 0 0 1 12.0 12.0 v 40.0 a 12.0 12.0 0 0 1 -12.0 12.0 h -40.0 a 12.0 12.0 0 0 1 -12.0 -12.0 v -40.0 a 12.0 12.0 0 0 1 12.0 -12.0 Z").toNodes(),
            fill = SolidColor(Color(0xFF1E1B4B)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 20.0 32.0 a 12.0 12.0 0 1 0 24.0 0 a 12.0 12.0 0 1 0 -24.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFEF08A)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32,32 C 48,24 48,40 32,48").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFA855F7)),
            strokeLineWidth = 3.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32,32 C 16,40 16,24 32,16").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFC084FC)),
            strokeLineWidth = 3.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 10.0 18.0 a 2.0 2.0 0 1 0 4.0 0 a 2.0 2.0 0 1 0 -4.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 49.0 46.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 46.5 12.0 a 1.5 1.5 0 1 0 3.0 0 a 1.5 1.5 0 1 0 -3.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun GalleryIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = GalleryIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val GalleryIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "GalleryIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M2.25 15.75l5.159-5.159a2.25 2.25 0 013.182 0l5.159 5.159m-1.5-1.5l1.409-1.409a2.25 2.25 0 013.182 0l2.909 2.909m-18 3.75h16.5a1.5 1.5 0 001.5-1.5V6a1.5 1.5 0 00-1.5-1.5H3.75A1.5 1.5 0 002.25 6v12a1.5 1.5 0 001.5 1.5zm10.5-11.25h.008v.008h-.008V8.25z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun GiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = GiftIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val GiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "GiftIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M21 11.25v8.25a1.5 1.5 0 01-1.5 1.5H5.25a1.5 1.5 0 01-1.5-1.5v-8.25M12 4.875A3.375 3.375 0 006.375 8.25h11.25A3.375 3.375 0 0012 4.875z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M12 4.875v16.125").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun GlobeIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = GlobeIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val GlobeIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "GlobeIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M21 12a9 9 0 11-18 0 9 9 0 0118 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M3.25 9.167h17.5M3.25 14.833h17.5M12 21a9.002 9.002 0 004.95-1.488A9 9 0 0012 3a9.002 9.002 0 00-4.95 1.488A9 9 0 0012 21z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun GoldCoinIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = GoldCoinIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val GoldCoinIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "GoldCoinIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M2.25 18.75a60.07 60.07 0 0115.797 2.101c.727.198 1.453-.342 1.453-1.096V18.75M3.75 4.5v.75A.75.75 0 013 6V5.25M3.75 4.5A.75.75 0 014.5 3.75h1.5a.75.75 0 010 1.5h-1.5A.75.75 0 013.75 4.5M3.75 9h1.5a.75.75 0 010 1.5h-1.5A.75.75 0 013 9.75v-.75A.75.75 0 013.75 9m0 4.5h1.5a.75.75 0 010 1.5h-1.5a.75.75 0 01-.75-.75v-.75a.75.75 0 01.75-.75m1.5 4.5a.75.75 0 01.75.75v.75a.75.75 0 01-1.5 0v-.75a.75.75 0 01.75-.75M6 12a.75.75 0 01.75-.75h.75a.75.75 0 010 1.5h-.75A.75.75 0 016 12m3 4.5a.75.75 0 01.75-.75h.75a.75.75 0 010 1.5h-.75a.75.75 0 01-.75-.75m3-1.5a.75.75 0 01.75-.75h.75a.75.75 0 010 1.5h-.75a.75.75 0 01-.75-.75m3-4.5a.75.75 0 01.75-.75h.75a.75.75 0 010 1.5h-.75a.75.75 0 01-.75-.75m1.5 4.5a.75.75 0 01.75-.75h.75a.75.75 0 010 1.5h-.75a.75.75 0 01-.75-.75m-3-1.5a.75.75 0 01.75-.75h.75a.75.75 0 010 1.5h-.75a.75.75 0 01-.75-.75m3-4.5a.75.75 0 01.75-.75h.75a.75.75 0 010 1.5h-.75A.75.75 0 0115 9m-4.5-4.5a.75.75 0 01.75-.75h.75a.75.75 0 010 1.5h-.75a.75.75 0 01-.75-.75").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun GoogleIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = GoogleIconVector,
        contentDescription = null,
        modifier = modifier.size(48.dp),
        tint = Color.Unspecified
    )
}

private val GoogleIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "GoogleIcon",
        defaultWidth = 48.0f.dp,
        defaultHeight = 48.0f.dp,
        viewportWidth = 48.0f,
        viewportHeight = 48.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M43.611 20.083H42V20H24v8h11.303c-1.649 4.657-6.08 8-11.303 8c-6.627 0-12-5.373-12-12s5.373-12 12-12c3.059 0 5.842 1.154 7.961 3.039l5.657-5.657C34.046 6.053 29.268 4 24 4C12.955 4 4 12.955 4 24s8.955 20 20 20s20-8.955 20-20c0-1.341-.138-2.65-.389-3.917z").toNodes(),
            fill = SolidColor(Color(0xFFFFC107)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M6.306 14.691l6.571 4.819C14.655 15.108 18.961 12 24 12c3.059 0 5.842 1.154 7.961 3.039l5.657-5.657C34.046 6.053 29.268 4 24 4C16.318 4 9.656 8.337 6.306 14.691z").toNodes(),
            fill = SolidColor(Color(0xFFFF3D00)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M24 44c5.166 0 9.86-1.977 13.409-5.192l-6.19-5.238C29.211 35.091 26.715 36 24 36c-5.223 0-9.657-3.344-11.303-7.918l-6.522 5.025C9.505 39.556 16.227 44 24 44z").toNodes(),
            fill = SolidColor(Color(0xFF4CAF50)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M43.611 20.083H42V20H24v8h11.303c-.792 2.237-2.231 4.166-4.087 5.571l6.19 5.238C44.272 34.806 46 30.028 46 24c0-1.341-.138-2.65-.389-3.917z").toNodes(),
            fill = SolidColor(Color(0xFF1976D2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun HeadphonesIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = HeadphonesIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val HeadphonesIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "HeadphonesIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M3 18v-6a9 9 0 0 1 18 0v6").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M21 19a2 2 0 0 1-2 2h-1a2 2 0 0 1-2-2v-3a2 2 0 0 1 2-2h3zM3 19a2 2 0 0 0 2 2h1a2 2 0 0 0 2-2v-3a2 2 0 0 0-2-2H3z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun HeartIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = HeartIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val HeartIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "HeartIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M21 8.25c0-2.485-2.099-4.5-4.688-4.5-1.935 0-3.597 1.126-4.312 2.733-.715-1.607-2.377-2.733-4.313-2.733C5.1 3.75 3 5.765 3 8.25c0 7.22 9 12 9 12s9-4.78 9-12z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun HelicopterGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = HelicopterGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val HelicopterGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "HelicopterGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M 12.0 20.0 h 40.0 a 2.0 2.0 0 0 1 2.0 2.0 v 0.0 a 2.0 2.0 0 0 1 -2.0 2.0 h -40.0 a 2.0 2.0 0 0 1 -2.0 -2.0 v -0.0 a 2.0 2.0 0 0 1 2.0 -2.0 Z").toNodes(),
            fill = SolidColor(Color(0xFF9CA3AF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M16,28 C16,24 20,22 32,22 C44,22 48,24 48,28 L56,36 L52,44 L12,44 L8,36 Z").toNodes(),
            fill = SolidColor(Color(0xFF4B5563)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M20,28 L44,28 C46,28 48,30 48,32 L48,36 L16,36 L16,32 C16,30 18,28 20,28 Z").toNodes(),
            fill = SolidColor(Color(0xFF4B5563)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M52,44 L56,52 L48,52").toNodes(),
            fill = SolidColor(Color(0xFF4B5563)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 22.0 44.0 h 20.0 a 2.0 2.0 0 0 1 2.0 2.0 v 0.0 a 2.0 2.0 0 0 1 -2.0 2.0 h -20.0 a 2.0 2.0 0 0 1 -2.0 -2.0 v -0.0 a 2.0 2.0 0 0 1 2.0 -2.0 Z").toNodes(),
            fill = SolidColor(Color(0xFF4B5563)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun HomeIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = HomeIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val HomeIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "HomeIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M2.25 12l8.954-8.955a.75.75 0 011.06 0l8.955 8.955V21a.75.75 0 01-.75.75H3a.75.75 0 01-.75-.75V12z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M9 21V12h6v9").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun IdBadgeIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = IdBadgeIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val IdBadgeIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "IdBadgeIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M15 9h3.75M15 12h3.75M15 15h3.75M4.5 19.5h15a2.25 2.25 0 002.25-2.25V6.75A2.25 2.25 0 0019.5 4.5h-15a2.25 2.25 0 00-2.25 2.25v10.5A2.25 2.25 0 004.5 19.5z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M9 10.5a.75.75 0 11-1.5 0 .75.75 0 011.5 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M6 15a2.25 2.25 0 104.5 0 2.25 2.25 0 00-4.5 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun InfoIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = InfoIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val InfoIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "InfoIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M11.25 11.25l.041-.02a.75.75 0 011.063.852l-.708 2.836a.75.75 0 001.063.853l.041-.021M21 12a9 9 0 11-18 0 9 9 0 0118 0zm-9-3.75h.008v.008H12V8.25z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun KingsCrownGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = KingsCrownGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val KingsCrownGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "KingsCrownGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M8,24 L56,24 L52,48 L12,48 Z").toNodes(),
            fill = SolidColor(Color(0xFFFEF08A)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M8,24 L16,12 L32,20 L48,12 L56,24").toNodes(),
            fill = SolidColor(Color(0xFFFEF08A)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 12.0 12.0 a 4.0 4.0 0 1 0 8.0 0 a 4.0 4.0 0 1 0 -8.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFEF08A)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 28.0 20.0 a 4.0 4.0 0 1 0 8.0 0 a 4.0 4.0 0 1 0 -8.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFEF08A)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 44.0 12.0 a 4.0 4.0 0 1 0 8.0 0 a 4.0 4.0 0 1 0 -8.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFEF08A)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun LionGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = LionGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val LionGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "LionGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 20 L 20 12 L 44 12 L 52 20 L 52 44 L 44 52 L 20 52 L 12 44 Z").toNodes(),
            fill = SolidColor(Color(0xFFFACC15)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M16 22 L 22 16 L 42 16 L 48 22 L 48 42 L 42 48 L 22 48 L 16 42 Z").toNodes(),
            fill = SolidColor(Color(0xFFFACC15)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32 24 L 36 28 L 32 32 L 28 28 Z").toNodes(),
            fill = SolidColor(Color(0xFFFACC15)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M24 34 L 28 38 L 24 42").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFACC15)),
            strokeLineWidth = 3.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M40 34 L 36 38 L 40 42").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFACC15)),
            strokeLineWidth = 3.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M32 38 L 32 44").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFACC15)),
            strokeLineWidth = 3.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun LiveIndicatorIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = LiveIndicatorIconVector,
        contentDescription = null,
        modifier = modifier.size(20.dp),
        tint = tint
    )
}

private val LiveIndicatorIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "LiveIndicatorIcon",
        defaultWidth = 20.0f.dp,
        defaultHeight = 16.0f.dp,
        viewportWidth = 20.0f,
        viewportHeight = 16.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M 2.5 4.0 h 0.0 a 1.5 1.5 0 0 1 1.5 1.5 v 9.0 a 1.5 1.5 0 0 1 -1.5 1.5 h -0.0 a 1.5 1.5 0 0 1 -1.5 -1.5 v -9.0 a 1.5 1.5 0 0 1 1.5 -1.5 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 7.5 0.0 h 0.0 a 1.5 1.5 0 0 1 1.5 1.5 v 13.0 a 1.5 1.5 0 0 1 -1.5 1.5 h -0.0 a 1.5 1.5 0 0 1 -1.5 -1.5 v -13.0 a 1.5 1.5 0 0 1 1.5 -1.5 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 12.5 0.0 h 0.0 a 1.5 1.5 0 0 1 1.5 1.5 v 13.0 a 1.5 1.5 0 0 1 -1.5 1.5 h -0.0 a 1.5 1.5 0 0 1 -1.5 -1.5 v -13.0 a 1.5 1.5 0 0 1 1.5 -1.5 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 17.5 4.0 h 0.0 a 1.5 1.5 0 0 1 1.5 1.5 v 9.0 a 1.5 1.5 0 0 1 -1.5 1.5 h -0.0 a 1.5 1.5 0 0 1 -1.5 -1.5 v -9.0 a 1.5 1.5 0 0 1 1.5 -1.5 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun LocationPinIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = LocationPinIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val LocationPinIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "LocationPinIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M15 10.5a3 3 0 11-6 0 3 3 0 016 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M19.5 10.5c0 7.142-7.5 11.25-7.5 11.25S4.5 17.642 4.5 10.5a7.5 7.5 0 1115 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun LockIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = LockIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val LockIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "LockIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M16.5 10.5V6.75a4.5 4.5 0 00-9 0v3.75m-.75 11.25h10.5a2.25 2.25 0 002.25-2.25v-6.75a2.25 2.25 0 00-2.25-2.25H4.5a2.25 2.25 0 00-2.25 2.25v6.75a2.25 2.25 0 002.25 2.25z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun LuxuryCarEntryIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = LuxuryCarEntryIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val LuxuryCarEntryIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "LuxuryCarEntryIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M10 38 L 16 30 L 22 30 L 28 22 L 50 22 L 58 34 L 54 44 L 10 44 Z").toNodes(),
            fill = SolidColor(Color(0xFFD8B4FE)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M18 30 L 24 30 L 30 24 L 48 24 L 54 32 L 50 38 L 18 38 Z").toNodes(),
            fill = SolidColor(Color(0xFFD8B4FE)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 12.0 44.0 a 6.0 6.0 0 1 0 12.0 0 a 6.0 6.0 0 1 0 -12.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF1F2937)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 42.0 44.0 a 6.0 6.0 0 1 0 12.0 0 a 6.0 6.0 0 1 0 -12.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF1F2937)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 15.0 44.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF94A3B8)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 45.0 44.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF94A3B8)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun MaleIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = MaleIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val MaleIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "MaleIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M15 12a5 5 0 11-10 0 5 5 0 0110 0zm0 0l4.5 4.5M6.5 6.5l4.5 4.5").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun MarketIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = MarketIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val MarketIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "MarketIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M13.5 21v-7.5A2.25 2.25 0 0011.25 12H4.5A2.25 2.25 0 002.25 14.25v7.5m11.25 0H4.5m11.25 0l-4.25-4.25M4.5 21l4.25-4.25M19.5 12c0-3.314-2.686-6-6-6s-6 2.686-6 6").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M19.5 12v7.5a2.25 2.25 0 01-2.25 2.25H15").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun MenuIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = MenuIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val MenuIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "MenuIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M3.75 6.75h16.5M3.75 12h16.5m-16.5 5.25h16.5").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun MercadoPagoIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = MercadoPagoIconVector,
        contentDescription = null,
        modifier = modifier.size(40.dp),
        tint = Color.Unspecified
    )
}

private val MercadoPagoIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "MercadoPagoIcon",
        defaultWidth = 40.0f.dp,
        defaultHeight = 40.0f.dp,
        viewportWidth = 40.0f,
        viewportHeight = 40.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M 20.0 0.0 h 0.0 a 20.0 20.0 0 0 1 20.0 20.0 v 0.0 a 20.0 20.0 0 0 1 -20.0 20.0 h -0.0 a 20.0 20.0 0 0 1 -20.0 -20.0 v -0.0 a 20.0 20.0 0 0 1 20.0 -20.0 Z").toNodes(),
            fill = SolidColor(Color(0xFF009EE3)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M22.0833 13.5135C21.464 12.8286 20.2227 12.8286 19.6034 13.5135L15.3526 18.214C14.8821 18.7342 14.8821 19.5779 15.3526 20.0982L19.5445 24.7336C20.1638 25.4185 21.4051 25.4185 22.0244 24.7336L26.2752 20.0331C26.7457 19.5129 26.7457 18.6692 26.2752 18.149L22.0833 13.5135Z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M22.0833 13.5135C21.464 12.8286 20.2227 12.8286 19.6034 13.5135L11.5135 22.4593C11.0429 22.9796 11.0429 23.8232 11.5135 24.3435C11.984 24.8637 12.7468 24.8637 13.2174 24.3435L22.0833 14.5424").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M19.6033 13.5135C20.2227 12.8286 21.464 12.8286 22.0833 13.5135L30.1731 22.4593C30.6437 22.9796 30.6437 23.8232 30.1731 24.3435C29.7026 24.8637 28.9398 24.8637 28.4692 24.3435L19.6033 14.5424").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun MessageIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = MessageIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val MessageIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "MessageIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M8 11.5h8").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M8 15h5").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun MicrophoneIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = MicrophoneIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val MicrophoneIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "MicrophoneIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 18.75a6 6 0 006-6v-1.5m-6 7.5a6 6 0 01-6-6v-1.5m6 7.5v3.75m-3.75 0h7.5M12 15.75a3 3 0 01-3-3V4.5a3 3 0 016 0v8.25a3 3 0 01-3 3z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun MicrophoneOffIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = MicrophoneOffIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val MicrophoneOffIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "MicrophoneOffIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 18.75a6 6 0 006-6v-1.5m-6 7.5a6 6 0 01-6-6v-1.5m6 7.5v3.75m-3.75 0h7.5M12 15.75a3 3 0 01-3-3V4.5a3 3 0 016 0v8.25a3 3 0 01-3 3z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M3 3l18 18").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun MinusCircleIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = MinusCircleIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val MinusCircleIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "MinusCircleIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M15 12H9m12 0a9 9 0 11-18 0 9 9 0 0118 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun MoreIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = MoreIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val MoreIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "MoreIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M6.75 12a.75.75 0 11-1.5 0 .75.75 0 011.5 0zm5.25 0a.75.75 0 11-1.5 0 .75.75 0 011.5 0zm5.25 0a.75.75 0 11-1.5 0 .75.75 0 011.5 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun MoreVerticalIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = MoreVerticalIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val MoreVerticalIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "MoreVerticalIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 6.75a.75.75 0 110-1.5.75.75 0 010 1.5zM12 12.75a.75.75 0 110-1.5.75.75 0 010 1.5zM12 18.75a.75.75 0 110-1.5.75.75 0 010 1.5z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun NeonWalletIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = NeonWalletIconVector,
        contentDescription = null,
        modifier = modifier.size(48.dp),
        tint = Color.Unspecified
    )
}

private val NeonWalletIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "NeonWalletIcon",
        defaultWidth = 48.0f.dp,
        defaultHeight = 48.0f.dp,
        viewportWidth = 48.0f,
        viewportHeight = 48.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M 16.0 6.0 h 16.0 a 10.0 10.0 0 0 1 10.0 10.0 v 16.0 a 10.0 10.0 0 0 1 -10.0 10.0 h -16.0 a 10.0 10.0 0 0 1 -10.0 -10.0 v -16.0 a 10.0 10.0 0 0 1 10.0 -10.0 Z").toNodes(),
            fill = null,
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 14.0 4.0 h 20.0 a 10.0 10.0 0 0 1 10.0 10.0 v 20.0 a 10.0 10.0 0 0 1 -10.0 10.0 h -20.0 a 10.0 10.0 0 0 1 -10.0 -10.0 v -20.0 a 10.0 10.0 0 0 1 10.0 -10.0 Z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF888888)),
            strokeLineWidth = 1.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun PencilIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = PencilIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val PencilIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "PencilIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M16.862 4.487l1.687-1.688a1.875 1.875 0 112.652 2.652L6.832 19.82a4.5 4.5 0 01-1.897 1.13l-2.685.8.8-2.685a4.5 4.5 0 011.13-1.897L16.863 4.487zm0 0L19.5 7.125").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun PhoenixGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = PhoenixGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val PhoenixGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "PhoenixGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M32,20 C40,12 48,12 56,20 C52,28 48,36 48,44 C48,52 40,60 32,60 C24,60 16,52 16,44 C16,36 12,28 8,20 C16,12 24,12 32,20 Z").toNodes(),
            fill = SolidColor(Color(0xFFFBBF24)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32,24 C38,18 44,18 50,24 C47,30 44,36 44,42 C44,48 38,54 32,54 C26,54 20,48 20,42 C20,36 17,30 14,24 C20,18 26,18 32,24 Z").toNodes(),
            fill = SolidColor(Color(0xFFFBBF24)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32,4 C32,4 40,12 40,20 C40,28 32,32 32,32 C32,32 24,28 24,20 C24,12 32,4 32,4 Z").toNodes(),
            fill = SolidColor(Color(0xFFFEF08A)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun PlanetGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = PlanetGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val PlanetGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "PlanetGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M 12.0 32.0 a 20.0 8.0 0 1 0 40.0 0 a 20.0 8.0 0 1 0 -40.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFF9A8D4)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 16.0 32.0 a 16.0 16.0 0 1 0 32.0 0 a 16.0 16.0 0 1 0 -32.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFF9A8D4)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M24,24 C28,20 36,20 40,24").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFDB2777)),
            strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M22,32 C28,28 36,28 42,32").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFDB2777)),
            strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun PlayIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = PlayIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val PlayIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "PlayIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M4.5 5.653c0-1.426 1.529-2.33 2.779-1.643l11.54 6.648c1.295.742 1.295 2.545 0 3.286L7.279 20.99c-1.25.72-2.779-.217-2.779-1.643V5.653z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun PlusCircleIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = PlusCircleIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val PlusCircleIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "PlusCircleIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 9v6m3-3H9m12 0a9 9 0 11-18 0 9 9 0 0118 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun PlusIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = PlusIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val PlusIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "PlusIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 4.5v15m7.5-7.5h-15").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun CoracaoGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = CoracaoGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(120.dp),
        tint = Color.Unspecified
    )
}

private val CoracaoGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "CoracaoGiftIcon",
        defaultWidth = 120.0f.dp,
        defaultHeight = 120.0f.dp,
        viewportWidth = 120.0f,
        viewportHeight = 120.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M60,103 C40,85 14,60 14,39 C14,21 28,8 45,8 C55,8 60,18 60,18 C60,18 65,8 75,8 C92,8 106,21 106,39 C106,60 80,85 60,103 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFF2F2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,102 C38,83 12,57 12,36 C12,18 26.5,5 44,5 C54.5,5 60,15 60,15 C60,15 65.5,5 76,5 C93.5,5 108,18 108,36 C108,57 82,83 60,102 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFF2F2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 24.0 24.0 a 14.0 7.0 0 1 0 28.0 0 a 14.0 7.0 0 1 0 -28.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 24.0 30.0 a 4.0 4.0 0 1 0 8.0 0 a 4.0 4.0 0 1 0 -8.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun RosaGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = RosaGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(120.dp),
        tint = Color.Unspecified
    )
}

private val RosaGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "RosaGiftIcon",
        defaultWidth = 120.0f.dp,
        defaultHeight = 120.0f.dp,
        viewportWidth = 120.0f,
        viewportHeight = 120.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M60,50 Q60,95 55,108").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF4E9F3D)),
            strokeLineWidth = 6.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M55,108 Q52,112 50,115").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF4E9F3D)),
            strokeLineWidth = 5.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M59,65 Q65,65 67,61").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF4E9F3D)),
            strokeLineWidth = 4.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M59,75 Q30,75 38,60 C46,62 55,70 58,74 Z").toNodes(),
            fill = SolidColor(Color(0xFF4E9F3D)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M38,60 Q48,68 58,74").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF1B5E20)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M59,88 Q88,84 82,70 C72,72 64,80 60,86 Z").toNodes(),
            fill = SolidColor(Color(0xFF4E9F3D)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M82,70 Q72,78 60,86").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF1B5E20)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M42,42 C45,55 75,55 78,42 C82,30 38,30 42,42 Z").toNodes(),
            fill = SolidColor(Color(0xFF2E7D32)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M47,48 C51,56 69,56 73,48 L60,58 Z").toNodes(),
            fill = SolidColor(Color(0xFF1B5E20)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32,38 C20,20 40,5 60,18 C80,5 100,20 88,38 C75,52 45,52 32,38 Z").toNodes(),
            fill = SolidColor(Color(0xFF4E9F3D)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M38,32 C30,18 45,14 60,25 C75,14 90,18 82,32 C74,44 46,44 38,32 Z").toNodes(),
            fill = SolidColor(Color(0xFF4E9F3D)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M44,28 C40,18 50,16 60,24 C70,16 80,18 76,28 C70,36 50,36 44,28 Z").toNodes(),
            fill = SolidColor(Color(0xFF4E9F3D)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M40,24 C42,17 52,15 58,19 L52,27 C46,24 42,27 40,24 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M64,20 C70,18 76,22 74,27 C72,31 67,30 64,27 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M52,24 C50,20 54,16 60,20 C66,16 70,20 68,24 C64,28 56,28 52,24 Z").toNodes(),
            fill = SolidColor(Color(0xFFDCE9FF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M57,22 C56,21 58,19 60,20 C62,19 64,21 63,22 C61,24 59,24 57,22 Z").toNodes(),
            fill = SolidColor(Color(0xFF2B4FC8)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun FlorGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = FlorGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(120.dp),
        tint = Color.Unspecified
    )
}

private val FlorGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "FlorGiftIcon",
        defaultWidth = 120.0f.dp,
        defaultHeight = 120.0f.dp,
        viewportWidth = 120.0f,
        viewportHeight = 120.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M55,60 L45,110 M60,60 L60,115 M65,60 L75,110").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFE0B2)),
            strokeLineWidth = 4.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M30,55 C15,75 50,105 60,105 C70,105 105,75 90,55 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE0B2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M40,42 Q30,25 45,28 Z").toNodes(),
            fill = SolidColor(Color(0xFF4CAF50)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M80,42 Q90,25 75,28 Z").toNodes(),
            fill = SolidColor(Color(0xFF4CAF50)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,35 Q60,15 50,22 Z").toNodes(),
            fill = SolidColor(Color(0xFF388E3C)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M -10.0 -10.0 a 10.0 10.0 0 1 0 20.0 0 a 10.0 10.0 0 1 0 -20.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE0B2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M -20.0 0.0 a 10.0 10.0 0 1 0 20.0 0 a 10.0 10.0 0 1 0 -20.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE0B2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 0.0 0.0 a 10.0 10.0 0 1 0 20.0 0 a 10.0 10.0 0 1 0 -20.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE0B2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M -10.0 10.0 a 10.0 10.0 0 1 0 20.0 0 a 10.0 10.0 0 1 0 -20.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE0B2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M -10.0 0.0 a 10.0 10.0 0 1 0 20.0 0 a 10.0 10.0 0 1 0 -20.0 0 Z").toNodes(),
            fill = null,
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M -6.0 0.0 a 6.0 6.0 0 1 0 12.0 0 a 6.0 6.0 0 1 0 -12.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFEB3B)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M -8.0 -8.0 a 8.0 8.0 0 1 0 16.0 0 a 8.0 8.0 0 1 0 -16.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE0B2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M -16.0 0.0 a 8.0 8.0 0 1 0 16.0 0 a 8.0 8.0 0 1 0 -16.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE0B2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 0.0 0.0 a 8.0 8.0 0 1 0 16.0 0 a 8.0 8.0 0 1 0 -16.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE0B2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M -8.0 8.0 a 8.0 8.0 0 1 0 16.0 0 a 8.0 8.0 0 1 0 -16.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE0B2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M -5.0 0.0 a 5.0 5.0 0 1 0 10.0 0 a 5.0 5.0 0 1 0 -10.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFEB3B)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M -8.0 -8.0 a 8.0 8.0 0 1 0 16.0 0 a 8.0 8.0 0 1 0 -16.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE0B2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M -16.0 0.0 a 8.0 8.0 0 1 0 16.0 0 a 8.0 8.0 0 1 0 -16.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE0B2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 0.0 0.0 a 8.0 8.0 0 1 0 16.0 0 a 8.0 8.0 0 1 0 -16.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE0B2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M -8.0 8.0 a 8.0 8.0 0 1 0 16.0 0 a 8.0 8.0 0 1 0 -16.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE0B2)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M -5.0 0.0 a 5.0 5.0 0 1 0 10.0 0 a 5.0 5.0 0 1 0 -10.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFEB3B)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M38,62 L60,105 L30,55 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFA726)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M82,62 L60,105 L90,55 Z").toNodes(),
            fill = SolidColor(Color(0xFFFB8C00)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M48,82 Q60,86 72,82").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFE91E63)),
            strokeLineWidth = 6.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 55.0 84.0 a 5.0 5.0 0 1 0 10.0 0 a 5.0 5.0 0 1 0 -10.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFC2185B)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,84 Q50,75 48,82 Z").toNodes(),
            fill = SolidColor(Color(0xFFE91E63)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,84 Q70,75 72,82 Z").toNodes(),
            fill = SolidColor(Color(0xFFE91E63)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun RoscaGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = RoscaGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(120.dp),
        tint = Color.Unspecified
    )
}

private val RoscaGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "RoscaGiftIcon",
        defaultWidth = 120.0f.dp,
        defaultHeight = 120.0f.dp,
        viewportWidth = 120.0f,
        viewportHeight = 120.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M60,12 C30.2,12 6,36.2 6,66 C6,95.8 30.2,120 60,120 C89.8,120 114,95.8 114,66 C114,36.2 89.8,12 60,12 Z M60,82 C51.2,82 44,74.8 44,66 C44,57.2 51.2,50 60,50 C68.8,50 76,57.2 76,66 C76,74.8 68.8,82 60,82 Z").toNodes(),
            fill = SolidColor(Color(0xFFF5D3A1)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,18 C33.4,18 12,39.4 12,66 C12,74 15,80 18,84 Q22,88 28,82 Q34,76 38,83 Q42,90 48,84 Q54,78 60,84 Q66,90 72,83 Q78,76 84,81 Q90,86 96,82 C104,74 108,70 108,66 C108,39.4 86.6,18 60,18 Z M60,76 C54.5,76 50,71.5 50,66 C50,60.5 54.5,56 60,56 C65.5,56 70,60.5 70,66 C70,71.5 65.5,76 60,76 Z").toNodes(),
            fill = SolidColor(Color(0xFFF5D3A1)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M22,46 Q28,26 48,22").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 4.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M18,58 A 40,40 0 0,1 46,24").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 35.5 38.0 h 5.0 a 1.5 1.5 0 0 1 1.5 1.5 v 0.0 a 1.5 1.5 0 0 1 -1.5 1.5 h -5.0 a 1.5 1.5 0 0 1 -1.5 -1.5 v -0.0 a 1.5 1.5 0 0 1 1.5 -1.5 Z").toNodes(),
            fill = SolidColor(Color(0xFF00E5FF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 85.5 44.0 h 5.0 a 1.5 1.5 0 0 1 1.5 1.5 v 0.0 a 1.5 1.5 0 0 1 -1.5 1.5 h -5.0 a 1.5 1.5 0 0 1 -1.5 -1.5 v -0.0 a 1.5 1.5 0 0 1 1.5 -1.5 Z").toNodes(),
            fill = SolidColor(Color(0xFF00E5FF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 53.5 30.0 h 5.0 a 1.5 1.5 0 0 1 1.5 1.5 v 0.0 a 1.5 1.5 0 0 1 -1.5 1.5 h -5.0 a 1.5 1.5 0 0 1 -1.5 -1.5 v -0.0 a 1.5 1.5 0 0 1 1.5 -1.5 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFEB3B)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 81.5 80.0 h 5.0 a 1.5 1.5 0 0 1 1.5 1.5 v 0.0 a 1.5 1.5 0 0 1 -1.5 1.5 h -5.0 a 1.5 1.5 0 0 1 -1.5 -1.5 v -0.0 a 1.5 1.5 0 0 1 1.5 -1.5 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFEB3B)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 26.5 72.0 h 5.0 a 1.5 1.5 0 0 1 1.5 1.5 v 0.0 a 1.5 1.5 0 0 1 -1.5 1.5 h -5.0 a 1.5 1.5 0 0 1 -1.5 -1.5 v -0.0 a 1.5 1.5 0 0 1 1.5 -1.5 Z").toNodes(),
            fill = SolidColor(Color(0xFFD500F9)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 95.5 60.0 h 5.0 a 1.5 1.5 0 0 1 1.5 1.5 v 0.0 a 1.5 1.5 0 0 1 -1.5 1.5 h -5.0 a 1.5 1.5 0 0 1 -1.5 -1.5 v -0.0 a 1.5 1.5 0 0 1 1.5 -1.5 Z").toNodes(),
            fill = SolidColor(Color(0xFFD500F9)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 43.5 90.0 h 5.0 a 1.5 1.5 0 0 1 1.5 1.5 v 0.0 a 1.5 1.5 0 0 1 -1.5 1.5 h -5.0 a 1.5 1.5 0 0 1 -1.5 -1.5 v -0.0 a 1.5 1.5 0 0 1 1.5 -1.5 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 69.5 28.0 h 5.0 a 1.5 1.5 0 0 1 1.5 1.5 v 0.0 a 1.5 1.5 0 0 1 -1.5 1.5 h -5.0 a 1.5 1.5 0 0 1 -1.5 -1.5 v -0.0 a 1.5 1.5 0 0 1 1.5 -1.5 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun BalaoGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = BalaoGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(120.dp),
        tint = Color.Unspecified
    )
}

private val BalaoGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "BalaoGiftIcon",
        defaultWidth = 120.0f.dp,
        defaultHeight = 120.0f.dp,
        viewportWidth = 120.0f,
        viewportHeight = 120.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M60,94 Q50,105 64,115 T60,125").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF90A4AE)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 60 94 L 53 101 L 67 101 Z").toNodes(),
            fill = SolidColor(Color(0xFFC50033)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 55.0 98.0 a 5.0 2.5 0 1 0 10.0 0 a 5.0 2.5 0 1 0 -10.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFF235B)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 18.0 52.0 a 42.0 46.0 0 1 0 84.0 0 a 42.0 46.0 0 1 0 -84.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFF94B8)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M36,28 A 30,34 0 0,1 74,18").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 4.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 29.5 46.0 a 4.5 4.5 0 1 0 9.0 0 a 4.5 4.5 0 1 0 -9.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun ChocolateGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = ChocolateGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(120.dp),
        tint = Color.Unspecified
    )
}

private val ChocolateGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "ChocolateGiftIcon",
        defaultWidth = 120.0f.dp,
        defaultHeight = 120.0f.dp,
        viewportWidth = 120.0f,
        viewportHeight = 120.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M 39.0 15.0 h 42.0 a 4.0 4.0 0 0 1 4.0 4.0 v 77.0 a 4.0 4.0 0 0 1 -4.0 4.0 h -42.0 a 4.0 4.0 0 0 1 -4.0 -4.0 v -77.0 a 4.0 4.0 0 0 1 4.0 -4.0 Z").toNodes(),
            fill = SolidColor(Color(0xFF7B3F00)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 60 18 L 60 60").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = SolidColor(Color(0xFF3D1C00)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 38 32 L 82 32").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = SolidColor(Color(0xFF3D1C00)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 38 48 L 82 48").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = SolidColor(Color(0xFF3D1C00)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 40.0 21.0 h 16.0 v 8.0 h -16.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 64.0 21.0 h 16.0 v 8.0 h -16.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 40.0 35.0 h 16.0 v 10.0 h -16.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 64.0 35.0 h 16.0 v 10.0 h -16.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M33,52 L87,48 L85,58 L35,62 Z").toNodes(),
            fill = SolidColor(Color(0xFF7B3F00)),
            stroke = SolidColor(Color(0xFFB0BEC5)),
            strokeLineWidth = 1.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M35,62 L85,58 L82,100 L38,100 Z").toNodes(),
            fill = SolidColor(Color(0xFF7B3F00)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 37.0 70.0 h 46.0 v 15.0 h -46.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFC107)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 45.5 75.0 h 29.0 a 2.5 2.5 0 0 1 2.5 2.5 v 0.0 a 2.5 2.5 0 0 1 -2.5 2.5 h -29.0 a 2.5 2.5 0 0 1 -2.5 -2.5 v -0.0 a 2.5 2.5 0 0 1 2.5 -2.5 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun BatomGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = BatomGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(120.dp),
        tint = Color.Unspecified
    )
}

private val BatomGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "BatomGiftIcon",
        defaultWidth = 120.0f.dp,
        defaultHeight = 120.0f.dp,
        viewportWidth = 120.0f,
        viewportHeight = 120.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M 46.0 65.0 h 28.0 a 4.0 4.0 0 0 1 4.0 4.0 v 34.0 a 4.0 4.0 0 0 1 -4.0 4.0 h -28.0 a 4.0 4.0 0 0 1 -4.0 -4.0 v -34.0 a 4.0 4.0 0 0 1 4.0 -4.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE082)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 42.0 75.0 h 36.0 v 6.0 h -36.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE082)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 47.0 40.0 h 26.0 a 2.0 2.0 0 0 1 2.0 2.0 v 21.0 a 2.0 2.0 0 0 1 -2.0 2.0 h -26.0 a 2.0 2.0 0 0 1 -2.0 -2.0 v -21.0 a 2.0 2.0 0 0 1 2.0 -2.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE082)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 45 46 L 75 46").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = SolidColor(Color(0xFFFFA000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M48,40 L48,16 C48,16 52,10 63,6 L72,18 L72,40 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE082)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M51,18 L51,36").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M46,68 L46,102").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun CafeGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = CafeGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(120.dp),
        tint = Color.Unspecified
    )
}

private val CafeGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "CafeGiftIcon",
        defaultWidth = 120.0f.dp,
        defaultHeight = 120.0f.dp,
        viewportWidth = 120.0f,
        viewportHeight = 120.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M46,20 Q41,12 48,5 T44,-2").toNodes(),
            fill = null,
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,22 Q55,10 64,3 T58,-5").toNodes(),
            fill = null,
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M74,20 Q69,12 76,5 T72,-2").toNodes(),
            fill = null,
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M80,48 C98,48 98,78 80,78").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFB388FF)),
            strokeLineWidth = 12.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M80,51 C93,51 93,75 80,75").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF4A148C)),
            strokeLineWidth = 4.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M26,38 C26,38 23,84 60,84 C97,84 94,38 94,38 Z").toNodes(),
            fill = SolidColor(Color(0xFFB388FF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 26.0 38.0 a 34.0 10.0 0 1 0 68.0 0 a 34.0 10.0 0 1 0 -68.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF7C4DFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 30.0 40.0 a 30.0 7.0 0 1 0 60.0 0 a 30.0 7.0 0 1 0 -60.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFB388FF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,44 C57,41 53,41 53,44 C53,47 60,50 60,50 C60,50 67,47 67,44 C67,41 63,41 60,44 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 15.0 85.0 a 45.0 8.0 0 1 0 90.0 0 a 45.0 8.0 0 1 0 -90.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFB388FF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 19.0 87.0 a 41.0 5.0 0 1 0 82.0 0 a 41.0 5.0 0 1 0 -82.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF4A148C)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M33,48 Q30,68 45,78").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 3.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun HamburguerGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = HamburguerGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(120.dp),
        tint = Color.Unspecified
    )
}

private val HamburguerGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "HamburguerGiftIcon",
        defaultWidth = 120.0f.dp,
        defaultHeight = 120.0f.dp,
        viewportWidth = 120.0f,
        viewportHeight = 120.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M18,45 C18,18 102,18 102,45 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFA726)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 38.0 30.0 a 2.0 4.0 0 1 0 4.0 0 a 2.0 4.0 0 1 0 -4.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 58.0 24.0 a 2.0 4.0 0 1 0 4.0 0 a 2.0 4.0 0 1 0 -4.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 78.0 32.0 a 2.0 4.0 0 1 0 4.0 0 a 2.0 4.0 0 1 0 -4.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 48.0 36.0 a 2.0 4.0 0 1 0 4.0 0 a 2.0 4.0 0 1 0 -4.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 68.0 34.0 a 2.0 4.0 0 1 0 4.0 0 a 2.0 4.0 0 1 0 -4.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M14,44 Q22,40 30,44 T46,44 T62,44 T78,44 T94,44 T106,44 C110,48 106,53 102,51 C90,51 24,51 14,51 Z").toNodes(),
            fill = SolidColor(Color(0xFF4CAF50)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 28.0 49.0 h 24.0 a 3.0 3.0 0 0 1 3.0 3.0 v 1.0 a 3.0 3.0 0 0 1 -3.0 3.0 h -24.0 a 3.0 3.0 0 0 1 -3.0 -3.0 v -1.0 a 3.0 3.0 0 0 1 3.0 -3.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFE53935)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 68.0 49.0 h 24.0 a 3.0 3.0 0 0 1 3.0 3.0 v 1.0 a 3.0 3.0 0 0 1 -3.0 3.0 h -24.0 a 3.0 3.0 0 0 1 -3.0 -3.0 v -1.0 a 3.0 3.0 0 0 1 3.0 -3.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFE53935)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M20,53 L35,62 L48,53 L68,66 L82,53 L96,62 L100,53 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFC107)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 23.5 55.0 h 73.0 a 7.5 7.5 0 0 1 7.5 7.5 v 0.0 a 7.5 7.5 0 0 1 -7.5 7.5 h -73.0 a 7.5 7.5 0 0 1 -7.5 -7.5 v -0.0 a 7.5 7.5 0 0 1 7.5 -7.5 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFA726)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 28 58 L 34 67").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = SolidColor(Color(0xFF27150F)),
            strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 48 58 L 54 67").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = SolidColor(Color(0xFF27150F)),
            strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 68 58 L 74 67").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = SolidColor(Color(0xFF27150F)),
            strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 88 58 L 94 67").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = SolidColor(Color(0xFF27150F)),
            strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M18,68 C18,78 102,78 102,68 C102,68 100,88 60,88 C20,88 18,68 18,68 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFA726)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun PerfumeGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = PerfumeGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(120.dp),
        tint = Color.Unspecified
    )
}

private val PerfumeGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "PerfumeGiftIcon",
        defaultWidth = 120.0f.dp,
        defaultHeight = 120.0f.dp,
        viewportWidth = 120.0f,
        viewportHeight = 120.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M 60 36 L 60 90").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = SolidColor(Color(0xFFFF4081)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M34,55 C34,55 35,95 60,95 C85,95 86,55 86,55 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFF2F7)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 34.0 55.0 a 26.0 6.0 0 1 0 52.0 0 a 26.0 6.0 0 1 0 -52.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFF50057)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 44.0 32.0 h 32.0 a 14.0 14.0 0 0 1 14.0 14.0 v 37.0 a 14.0 14.0 0 0 1 -14.0 14.0 h -32.0 a 14.0 14.0 0 0 1 -14.0 -14.0 v -37.0 a 14.0 14.0 0 0 1 14.0 -14.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFF2F7)),
            stroke = SolidColor(Color(0xFFF50057)),
            strokeLineWidth = 2.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M36,44 Q34,74 44,88").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 3.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M84,40 L84,70").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 52.0 24.0 h 16.0 v 10.0 h -16.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFF2F7)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M48,12 C48,12 50,6 60,6 C70,6 72,12 72,12 L72,24 L48,24 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFF2F7)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 56.5 29.0 a 3.5 3.5 0 1 0 7.0 0 a 3.5 3.5 0 1 0 -7.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFC51162)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,29 Q52,22 47,27 Z").toNodes(),
            fill = SolidColor(Color(0xFFFF4081)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,29 Q68,22 73,27 Z").toNodes(),
            fill = SolidColor(Color(0xFFFF4081)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 48.0 60.0 h 24.0 a 2.0 2.0 0 0 1 2.0 2.0 v 14.0 a 2.0 2.0 0 0 1 -2.0 2.0 h -24.0 a 2.0 2.0 0 0 1 -2.0 -2.0 v -14.0 a 2.0 2.0 0 0 1 2.0 -2.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE082)),
            stroke = SolidColor(Color(0xFFFF8F00)),
            strokeLineWidth = 1.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun PizzaGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = PizzaGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(120.dp),
        tint = Color.Unspecified
    )
}

private val PizzaGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "PizzaGiftIcon",
        defaultWidth = 120.0f.dp,
        defaultHeight = 120.0f.dp,
        viewportWidth = 120.0f,
        viewportHeight = 120.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M96,30 C90,20 30,20 24,30 L60,113 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFA726)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M90,34 C80,26 40,26 30,34 L60,105 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFA726)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M21,28 Q60,18 99,28 C104,33 94,37 88,34 Q60,26 32,34 C26,37 16,33 21,28 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFB74D)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 39.0 44.0 a 6.0 6.0 0 1 0 12.0 0 a 6.0 6.0 0 1 0 -12.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 41.0 43.0 a 2.0 2.0 0 1 0 4.0 0 a 2.0 2.0 0 1 0 -4.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFF5252)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 68.5 44.0 a 6.5 6.5 0 1 0 13.0 0 a 6.5 6.5 0 1 0 -13.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 71.0 43.0 a 2.0 2.0 0 1 0 4.0 0 a 2.0 2.0 0 1 0 -4.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFF5252)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 53.0 62.0 a 7.0 7.0 0 1 0 14.0 0 a 7.0 7.0 0 1 0 -14.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 56.0 60.0 a 2.0 2.0 0 1 0 4.0 0 a 2.0 2.0 0 1 0 -4.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFF5252)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 55.0 85.0 a 5.0 5.0 0 1 0 10.0 0 a 5.0 5.0 0 1 0 -10.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 56.5 84.0 a 1.5 1.5 0 1 0 3.0 0 a 1.5 1.5 0 1 0 -3.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFF5252)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 37.0 55.0 h 0.0 a 1.0 1.0 0 0 1 1.0 1.0 v 2.0 a 1.0 1.0 0 0 1 -1.0 1.0 h -0.0 a 1.0 1.0 0 0 1 -1.0 -1.0 v -2.0 a 1.0 1.0 0 0 1 1.0 -1.0 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 81.0 58.0 h 0.5 a 1.0 1.0 0 0 1 1.0 1.0 v 2.5 a 1.0 1.0 0 0 1 -1.0 1.0 h -0.5 a 1.0 1.0 0 0 1 -1.0 -1.0 v -2.5 a 1.0 1.0 0 0 1 1.0 -1.0 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 53.0 74.0 h 0.0 a 1.0 1.0 0 0 1 1.0 1.0 v 1.5 a 1.0 1.0 0 0 1 -1.0 1.0 h -0.0 a 1.0 1.0 0 0 1 -1.0 -1.0 v -1.5 a 1.0 1.0 0 0 1 1.0 -1.0 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 66.0 48.0 h 0.0 a 1.0 1.0 0 0 1 1.0 1.0 v 2.0 a 1.0 1.0 0 0 1 -1.0 1.0 h -0.0 a 1.0 1.0 0 0 1 -1.0 -1.0 v -2.0 a 1.0 1.0 0 0 1 1.0 -1.0 Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M57,105 Q60,111 60,115 Q60,111 63,105 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFE082)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun PirulitoGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = PirulitoGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(120.dp),
        tint = Color.Unspecified
    )
}

private val PirulitoGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "PirulitoGiftIcon",
        defaultWidth = 120.0f.dp,
        defaultHeight = 120.0f.dp,
        viewportWidth = 120.0f,
        viewportHeight = 120.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M 16.0 46.0 a 44.0 44.0 0 1 0 88.0 0 a 44.0 44.0 0 1 0 -88.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 60.0 80.0 h 0.0 a 4.0 4.0 0 0 1 4.0 4.0 v 32.0 a 4.0 4.0 0 0 1 -4.0 4.0 h -0.0 a 4.0 4.0 0 0 1 -4.0 -4.0 v -32.0 a 4.0 4.0 0 0 1 4.0 -4.0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M56,80 L64,80 L64,83 L56,83 Z").toNodes(),
            fill = SolidColor(Color(0xFFE0E0E0)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 24.0 46.0 a 36.0 36.0 0 1 0 72.0 0 a 36.0 36.0 0 1 0 -72.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,46 L60,10 A36,36 0 0,1 91,28 Z").toNodes(),
            fill = SolidColor(Color(0xFFFF1744)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,46 L91,28 A36,36 0 0,1 96,46 Z").toNodes(),
            fill = SolidColor(Color(0xFFFF9100)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,46 L96,46 A36,36 0 0,1 78,75 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFD600)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,46 L78,75 A36,36 0 0,1 60,82 Z").toNodes(),
            fill = SolidColor(Color(0xFF00E676)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,46 L60,82 A36,36 0 0,1 29,64 Z").toNodes(),
            fill = SolidColor(Color(0xFF00E5FF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,46 L29,64 A36,36 0 0,1 24,46 Z").toNodes(),
            fill = SolidColor(Color(0xFFD500F9)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,46 L24,46 A36,36 0 0,1 60,10 Z").toNodes(),
            fill = SolidColor(Color(0xFFE040FB)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,46 Q70,30 65,18 Q55,24 60,46").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 3.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,46 Q78,50 82,34 Q70,36 60,46").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 3.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M60,46 Q45,62 39,50 Q50,46 60,46").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 3.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M30,26 A36,36 0 0,1 86,22").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 4.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 45.0 30.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun PremiumDiamondGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = PremiumDiamondGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val PremiumDiamondGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "PremiumDiamondGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M8,24 L32,56 L56,24 L32,8 Z").toNodes(),
            fill = SolidColor(Color(0xFF67E8F9)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M8,24 L32,24 L32,8 Z").toNodes(),
            fill = SolidColor(Color(0xFF0E7490)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M56,24 L32,24 L32,8 Z").toNodes(),
            fill = SolidColor(Color(0xFF0E7490)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32,56 L16,24 L48,24 Z").toNodes(),
            fill = SolidColor(Color(0xFF0E7490)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M16,24 L32,32 L48,24 L32,8 Z").toNodes(),
            fill = SolidColor(Color(0xFF67E8F9)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun PrivateIslandGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = PrivateIslandGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val PrivateIslandGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "PrivateIslandGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M 4.0 32.0 a 28.0 28.0 0 1 0 56.0 0 a 28.0 28.0 0 1 0 -56.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF60A5FA)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 16.0 36.0 a 16.0 10.0 0 1 0 32.0 0 a 16.0 10.0 0 1 0 -32.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF60A5FA)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32,20 L34,36 L30,36 Z").toNodes(),
            fill = SolidColor(Color(0xFF854D0E)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32,20 C 24,12 40,12 32,20 M28,24 C 20,16 36,16 28,24 M36,24 C 28,16 44,16 36,24").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF16A34A)),
            strokeLineWidth = 4.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun PrivateJetGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = PrivateJetGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val PrivateJetGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "PrivateJetGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M32 10 L 52 28 L 50 38 L 36 32 L 28 48 L 22 46 L 28 30 L 14 36 L 12 26 L 32 10 Z").toNodes(),
            fill = SolidColor(Color(0xFFE5E7EB)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32 12 L 48 27 L 46 35 L 34 30 L 32 12 Z").toNodes(),
            fill = SolidColor(Color(0xFFD1D5DB)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32 20 L 16 28 L 14 26 L 32 20 Z").toNodes(),
            fill = SolidColor(Color(0xFFD1D5DB)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M30 46 L 24 44 L 28 32 L 30 34 L 30 46 Z").toNodes(),
            fill = SolidColor(Color(0xFFE5E7EB)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 34.0 23.0 h 2.0 a 1.0 1.0 0 0 1 1.0 1.0 v 4.0 a 1.0 1.0 0 0 1 -1.0 1.0 h -2.0 a 1.0 1.0 0 0 1 -1.0 -1.0 v -4.0 a 1.0 1.0 0 0 1 1.0 -1.0 Z").toNodes(),
            fill = SolidColor(Color(0xFF0EA5E9)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun QuestionMarkIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = QuestionMarkIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val QuestionMarkIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "QuestionMarkIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M9.879 7.519c1.171-1.025 3.071-1.025 4.242 0 1.172 1.025 1.172 2.687 0 3.712-.203.179-.43.326-.67.442-.745.361-1.45.999-1.45 1.827v.75M21 12a9 9 0 11-18 0 9 9 0 0118 0zm-9 5.25h.008v.008H12v-.008z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun RankIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = RankIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val RankIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "RankIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M10.788 3.21c.448-1.077 1.976-1.077 2.424 0l2.082 5.007 5.404.434c1.164.093 1.636 1.545.749 2.305l-4.117 3.527 1.257 5.273c.271 1.136-.964 2.033-1.96 1.425L12 18.354 7.373 21.18c-.996.608-2.231-.29-1.96-1.425l1.257-5.273-4.117-3.527c-.887-.76-.415-2.212.749-2.305l5.404-.434 2.082-5.005Z").toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun RealisticRank2CrownIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = RealisticRank2CrownIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val RealisticRank2CrownIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "RealisticRank2CrownIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 48 H52 V54 H12 Z").toNodes(),
            fill = SolidColor(Color(0xFFE2E8F0)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M10 44 L12 48 H52 L54 44 L56 30 L44 38 L32 20 L20 38 L8 30 L10 44Z").toNodes(),
            fill = SolidColor(Color(0xFFE2E8F0)),
            stroke = SolidColor(Color(0xFF64748B)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M12 48 H52").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF64748B)),
            strokeLineWidth = 1.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 5.0 30.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFE2E8F0)),
            stroke = SolidColor(Color(0xFF64748B)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 17.5 38.0 a 2.5 2.5 0 1 0 5.0 0 a 2.5 2.5 0 1 0 -5.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFE2E8F0)),
            stroke = SolidColor(Color(0xFF64748B)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 28.0 20.0 a 4.0 4.0 0 1 0 8.0 0 a 4.0 4.0 0 1 0 -8.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFE2E8F0)),
            stroke = SolidColor(Color(0xFF64748B)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 41.5 38.0 a 2.5 2.5 0 1 0 5.0 0 a 2.5 2.5 0 1 0 -5.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFE2E8F0)),
            stroke = SolidColor(Color(0xFF64748B)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 53.0 30.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFE2E8F0)),
            stroke = SolidColor(Color(0xFF64748B)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32 36 L35 42 L32 46 L29 42 Z").toNodes(),
            fill = SolidColor(Color(0xFFE2E8F0)),
            stroke = SolidColor(Color(0xFF1E40AF)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 18.5 51.0 a 1.5 1.5 0 1 0 3.0 0 a 1.5 1.5 0 1 0 -3.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFDB2777)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 30.0 51.0 a 2.0 2.0 0 1 0 4.0 0 a 2.0 2.0 0 1 0 -4.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF2563EB)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 42.5 51.0 a 1.5 1.5 0 1 0 3.0 0 a 1.5 1.5 0 1 0 -3.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFDB2777)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun RealisticRank3CrownIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = RealisticRank3CrownIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val RealisticRank3CrownIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "RealisticRank3CrownIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 48 H52 V54 H12 Z").toNodes(),
            fill = SolidColor(Color(0xFFFDBA74)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M10 44 L12 48 H52 L54 44 L56 30 L44 38 L32 20 L20 38 L8 30 L10 44Z").toNodes(),
            fill = SolidColor(Color(0xFFFDBA74)),
            stroke = SolidColor(Color(0xFF7C2D12)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M12 48 H52").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF7C2D12)),
            strokeLineWidth = 1.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 5.0 30.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFDBA74)),
            stroke = SolidColor(Color(0xFF7C2D12)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 17.5 38.0 a 2.5 2.5 0 1 0 5.0 0 a 2.5 2.5 0 1 0 -5.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFDBA74)),
            stroke = SolidColor(Color(0xFF7C2D12)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 28.0 20.0 a 4.0 4.0 0 1 0 8.0 0 a 4.0 4.0 0 1 0 -8.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFDBA74)),
            stroke = SolidColor(Color(0xFF7C2D12)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 41.5 38.0 a 2.5 2.5 0 1 0 5.0 0 a 2.5 2.5 0 1 0 -5.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFDBA74)),
            stroke = SolidColor(Color(0xFF7C2D12)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 53.0 30.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFDBA74)),
            stroke = SolidColor(Color(0xFF7C2D12)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32 36 L35 42 L32 46 L29 42 Z").toNodes(),
            fill = SolidColor(Color(0xFFFDBA74)),
            stroke = SolidColor(Color(0xFF14532D)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 18.5 51.0 a 1.5 1.5 0 1 0 3.0 0 a 1.5 1.5 0 1 0 -3.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF60A5FA)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 30.0 51.0 a 2.0 2.0 0 1 0 4.0 0 a 2.0 2.0 0 1 0 -4.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF15803D)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 42.5 51.0 a 1.5 1.5 0 1 0 3.0 0 a 1.5 1.5 0 1 0 -3.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF60A5FA)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun RealisticTop1CrownIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = RealisticTop1CrownIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val RealisticTop1CrownIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "RealisticTop1CrownIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 48 H52 V54 H12 Z").toNodes(),
            fill = SolidColor(Color(0xFFF59E0B)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M10 44 L12 48 H52 L54 44 L56 30 L44 38 L32 20 L20 38 L8 30 L10 44Z").toNodes(),
            fill = SolidColor(Color(0xFFF59E0B)),
            stroke = SolidColor(Color(0xFFB45309)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M12 48 H52").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFB45309)),
            strokeLineWidth = 1.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 5.0 30.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFF59E0B)),
            stroke = SolidColor(Color(0xFFB45309)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 17.5 38.0 a 2.5 2.5 0 1 0 5.0 0 a 2.5 2.5 0 1 0 -5.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFF59E0B)),
            stroke = SolidColor(Color(0xFFB45309)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 28.0 20.0 a 4.0 4.0 0 1 0 8.0 0 a 4.0 4.0 0 1 0 -8.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFF59E0B)),
            stroke = SolidColor(Color(0xFFB45309)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 41.5 38.0 a 2.5 2.5 0 1 0 5.0 0 a 2.5 2.5 0 1 0 -5.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFF59E0B)),
            stroke = SolidColor(Color(0xFFB45309)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 53.0 30.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFF59E0B)),
            stroke = SolidColor(Color(0xFFB45309)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32 36 L35 42 L32 46 L29 42 Z").toNodes(),
            fill = SolidColor(Color(0xFFF59E0B)),
            stroke = SolidColor(Color(0xFF7F1D1D)),
            strokeLineWidth = 0.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 18.5 51.0 a 1.5 1.5 0 1 0 3.0 0 a 1.5 1.5 0 1 0 -3.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF3B82F6)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 30.0 51.0 a 2.0 2.0 0 1 0 4.0 0 a 2.0 2.0 0 1 0 -4.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFEF4444)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 42.5 51.0 a 1.5 1.5 0 1 0 3.0 0 a 1.5 1.5 0 1 0 -3.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF3B82F6)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun RefreshIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = RefreshIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val RefreshIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "RefreshIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M16.023 9.348h4.992v-.001M2.985 19.644v-4.992m0 0h4.992m-4.993 0l3.181 3.183a8.25 8.25 0 0011.664 0l3.181-3.183m-11.664 0l3.181-3.183a8.25 8.25 0 00-11.664 0l3.181 3.183").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun RingGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = RingGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val RingGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "RingGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M32 40 C 20 40 16 52 16 56 C 16 60 20 62 32 62 C 44 62 48 60 48 56 C 48 52 44 40 32 40 Z").toNodes(),
            fill = SolidColor(Color(0xFFFEF08A)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M32 42 C 22 42 18 52 18 55 C 18 58 22 60 32 60 C 42 60 46 58 46 55 C 46 52 42 42 32 42 Z").toNodes(),
            fill = SolidColor(Color(0xFFFEF3C7)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M24 24 L 40 24 L 48 36 L 16 36 L 24 24 Z").toNodes(),
            fill = SolidColor(Color(0xFF9CA3AF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M22 8 L 42 8 L 36 24 L 28 24 L 22 8 Z").toNodes(),
            fill = SolidColor(Color(0xFFFEF08A)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M22 8 L 28 24 L 32 16 L 22 8 Z").toNodes(),
            fill = SolidColor(Color(0xFFE0F2FE)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M42 8 L 36 24 L 32 16 L 42 8 Z").toNodes(),
            fill = SolidColor(Color(0xFF0C4A6E)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun SearchIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = SearchIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val SearchIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "SearchIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 2.0f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun SendIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = SendIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val SendIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "SendIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M6 12L3.269 3.126A59.768 59.768 0 0121.485 12 59.77 59.77 0 013.27 20.876L5.999 12zm0 0h7.5").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun SettingsIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = SettingsIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val SettingsIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "SettingsIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M10.343 3.94c.09-.542.56-1.008 1.11-1.233.55-.224 1.149-.224 1.699 0 .55.225 1.02.69 1.11 1.233l.09.546c.343.203.67.436.983.693l.455-.226c.502-.25.995-.25 1.498 0 .445.22.82.61 1.034 1.07l.215.464c.204.34.34.69.464.995.25.503.25.995 0 1.498l-.226.455a6.003 6.003 0 01-.983.693l-.09.546c-.09.542-.56 1.008-1.11 1.233-.55.224-1.149.224-1.699 0-.55-.225-1.02-.69-1.11-1.233l-.09-.546a6.003 6.003 0 01-.983-.693l-.455.226c-.502.25-.995.25-1.498 0-.445-.22-.82-.61-1.034-1.07l-.215-.464a6.003 6.003 0 01-.464-.995c-.25-.503-.25-.995 0-1.498l.226-.455c.343-.203.67-.436.983-.693l.09-.546c.09-.542.56-1.008 1.11-1.233z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M12 9.75a2.25 2.25 0 100 4.5 2.25 2.25 0 000-4.5z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun ShareIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = ShareIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val ShareIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "ShareIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M7.217 10.907a2.25 2.25 0 100 2.186m0-2.186c.18.324.283.696.283 1.093s-.103.77-.283 1.093m0-2.186l9.566-5.314m-9.566 7.5l9.566 5.314m0 0a2.25 2.25 0 103.935 2.186 2.25 2.25 0 00-3.935-2.186zm0-12.814a2.25 2.25 0 103.933-2.186 2.25 2.25 0 00-3.933 2.186z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun ShieldIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = ShieldIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val ShieldIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "ShieldIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M9 12.75L11.25 15 15 9.75m-3-7.036A11.959 11.959 0 013.598 6 11.99 11.99 0 003 9.749c0 5.592 3.824 10.29 9 11.622 5.176-1.332 9-6.03 9-11.622 0-1.31-.21-2.571-.598-3.751h-.152c-3.196 0-6.1-1.248-8.25-3.286zm0 13.036h.008v.008h-.008v-.008z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun SoundOffIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = SoundOffIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val SoundOffIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "SoundOffIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M17.25 9.75L19.5 12m0 0l2.25 2.25M19.5 12l2.25-2.25M19.5 12l-2.25 2.25m-10.5-6l4.72-4.72a.75.75 0 011.28.53v15.88a.75.75 0 01-1.28.53l-4.72-4.72H4.51c-.88 0-1.704-.507-1.938-1.354A9.01 9.01 0 012.25 12c0-.83.112-1.633.322-2.396C2.806 8.756 3.63 8.25 4.51 8.25H6.75z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun SoundOnIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = SoundOnIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val SoundOnIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "SoundOnIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M19.114 5.636a9 9 0 010 12.728M16.463 8.288a5.25 5.25 0 010 7.424M6.75 8.25l4.72-4.72a.75.75 0 011.28.53v15.88a.75.75 0 01-1.28.53l-4.72-4.72H4.51c-.88 0-1.704-.507-1.938-1.354A9.01 9.01 0 012.25 12c0-.83.112-1.633.322-2.396C2.806 8.756 3.63 8.25 4.51 8.25H6.75z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun SoundWaveIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = SoundWaveIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val SoundWaveIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "SoundWaveIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M8.25 7.5V16.5m2.25-12v15m2.25-12v15m2.25-12v15m2.25-12v15M3 10.5h1.5m1.5 0h1.5m1.5 0h1.5m1.5 0h1.5m1.5 0h1.5").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun SparklesIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = SparklesIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val SparklesIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "SparklesIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M9.813 15.904L9 18.75l-.813-2.846a4.5 4.5 0 00-3.09-3.09L2.25 12l2.846-.813a4.5 4.5 0 003.09-3.09L9 5.25l.813 2.846a4.5 4.5 0 003.09 3.09L15.75 12l-2.846.813a4.5 4.5 0 00-3.09 3.09zM18.259 8.715L18 9.75l-.259-1.035a3.375 3.375 0 00-2.455-2.456L14.25 6l1.036-.259a3.375 3.375 0 002.455-2.456L18 2.25l.259 1.035a3.375 3.375 0 002.456 2.456L21.75 6l-1.035.259a3.375 3.375 0 00-2.456 2.456zM16.898 20.562L16.5 21.75l-.398-1.188a2.25 2.25 0 00-1.423-1.423L13.5 18.75l1.188-.398a2.25 2.25 0 001.423-1.423L16.5 15.75l.398 1.188a2.25 2.25 0 001.423 1.423L19.5 18.75l-1.188.398a2.25 2.25 0 00-1.423 1.423z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun SportsCarGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = SportsCarGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val SportsCarGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "SportsCarGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M8 38 L 12 30 L 24 30 L 30 24 L 50 24 L 56 32 L 56 42 L 52 42 L 50 46 L 14 46 L 12 42 L 8 42 Z").toNodes(),
            fill = SolidColor(Color(0xFFEF4444)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M14 30 L 24 30 L 28 26 L 48 26 L 52 32 L 52 36 L 16 36 L 14 30 Z").toNodes(),
            fill = SolidColor(Color(0xFFFCA5A5)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 12.0 46.0 a 6.0 6.0 0 1 0 12.0 0 a 6.0 6.0 0 1 0 -12.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF1F2937)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 40.0 46.0 a 6.0 6.0 0 1 0 12.0 0 a 6.0 6.0 0 1 0 -12.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF1F2937)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 15.0 46.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFD1D5DB)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 43.0 46.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFD1D5DB)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun StarIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = StarIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val StarIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "StarIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M11.48 3.499a.562.562 0 011.04 0l2.125 5.111a.563.563 0 00.475.31h5.414c.495 0 .703.659.336 1.003l-4.38 3.185a.563.563 0 00-.203.557l1.636 5.013c.144.441-.362.812-.746.523l-4.38-3.185a.563.563 0 00-.65 0l-4.38 3.185c-.384.289-.89.018-.746-.523l1.636-5.013a.563.563 0 00-.203-.557l-4.38-3.185c-.367-.344-.159-1.003.336-1.003h5.414a.563.563 0 00.475-.31l2.125-5.111z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun SunIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = SunIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val SunIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "SunIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 3v2.25m6.364.386l-1.591 1.591M21 12h-2.25m-.386 6.364l-1.591-1.591M12 18.75V21m-4.773-4.227l-1.591 1.591M5.25 12H3m4.227-4.773L5.636 5.636M15.75 12a3.75 3.75 0 11-7.5 0 3.75 3.75 0 017.5 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun SuperCarGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = SuperCarGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val SuperCarGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "SuperCarGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M4 36 L 16 24 L 48 24 L 60 36 L 56 42 L 8 42 Z").toNodes(),
            fill = SolidColor(Color(0xFF2563EB)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M18 24 L 24 20 L 40 20 L 46 24").toNodes(),
            fill = SolidColor(Color(0xFF60A5FA)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M8 42 L 56 42 L 54 48 L 10 48 Z").toNodes(),
            fill = SolidColor(Color(0xFF1E293B)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 10.0 48.0 a 6.0 6.0 0 1 0 12.0 0 a 6.0 6.0 0 1 0 -12.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF0F172A)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 42.0 48.0 a 6.0 6.0 0 1 0 12.0 0 a 6.0 6.0 0 1 0 -12.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF0F172A)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 13.0 48.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF64748B)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 45.0 48.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFF64748B)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun SwitchCameraIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = SwitchCameraIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val SwitchCameraIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "SwitchCameraIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M19.5 12c0-1.232-.046-2.453-.138-3.662a4.006 4.006 0 00-3.7-3.7 48.656 48.656 0 00-7.324 0 4.006 4.006 0 00-3.7 3.7c-.017.22-.032.441-.046.662M19.5 12l3-3m-3 3l-3-3M3 12c0 1.232.046 2.453.138 3.662a4.006 4.006 0 003.7 3.7 48.656 48.656 0 007.324 0 4.006 4.006 0 003.7-3.7c.017-.22.032-.441.046-.662M3 12l3 3m-3-3l-3 3").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M9 10a3 3 0 116 0 3 3 0 01-6 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun ThreeDotsIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = ThreeDotsIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val ThreeDotsIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "ThreeDotsIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M6.75 12a.75.75 0 11-1.5 0 .75.75 0 011.5 0zm5.25 0a.75.75 0 11-1.5 0 .75.75 0 011.5 0zm5.25 0a.75.75 0 11-1.5 0 .75.75 0 011.5 0z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun TrashIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = TrashIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val TrashIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "TrashIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M14.74 9l-.346 9m-4.788 0L9.26 9m9.968-3.21c.342.052.682.107 1.022.166m-1.022-.165L18.16 19.673a2.25 2.25 0 01-2.244 2.077H8.084a2.25 2.25 0 01-2.244-2.077L4.772 5.79m14.456 0a48.108 48.108 0 00-3.478-.397m-12 .562c.34-.059.68-.114 1.022-.165m0 0a48.11 48.11 0 013.478-.397m7.5 0v-.916c0-1.18-.91-2.134-2.09-2.134H8.09c-1.18 0-2.09.954-2.09 2.134v.916m7.5 0a48.667 48.667 0 00-7.5 0").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun TrophyIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = TrophyIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val TrophyIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "TrophyIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M16.5 18.75h-9a9.75 9.75 0 01-4.875-1.933m18.75 0A9.75 9.75 0 0016.5 18.75m-9-9.75a4.5 4.5 0 014.125-4.433m0 0A4.5 4.5 0 0112 4.5c1.25 0 2.413.404 3.375 1.083m-6.75 0c.091.22.19.435.292.65m6.166 0c.102-.215.201-.43.292-.65m-6.75 0a4.5 4.5 0 00-4.125 4.433m0 0V18.75m12.75-9.75V18.75").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun UniverseGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = UniverseGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val UniverseGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "UniverseGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M 4.0 32.0 a 28.0 28.0 0 1 0 56.0 0 a 28.0 28.0 0 1 0 -56.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFF0ABFC)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 18.0 20.0 a 2.0 2.0 0 1 0 4.0 0 a 2.0 2.0 0 1 0 -4.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 42.0 45.0 a 3.0 3.0 0 1 0 6.0 0 a 3.0 3.0 0 1 0 -6.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 48.5 25.0 a 1.5 1.5 0 1 0 3.0 0 a 1.5 1.5 0 1 0 -3.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M 12.5 40.0 a 2.5 2.5 0 1 0 5.0 0 a 2.5 2.5 0 1 0 -5.0 0 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M20 40 Q 32 32, 44 42").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 1.0f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M18 22 Q 32 28, 46 20").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun UserIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = UserIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val UserIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "UserIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M15.75 6a3.75 3.75 0 11-7.5 0 3.75 3.75 0 017.5 0zM4.501 20.118a7.5 7.5 0 0114.998 0A17.933 17.933 0 0112 21.75c-2.676 0-5.216-.584-7.499-1.632z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun UserPlusIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = UserPlusIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val UserPlusIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "UserPlusIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M19 7.5v3m0 0v3m0-3h3m-3 0h-3m-2.25-4.125a3.375 3.375 0 11-6.75 0 3.375 3.375 0 016.75 0zM4 19.235v-.11a6.375 6.375 0 0112.75 0v.109A12.318 12.318 0 018.624 21c-2.331 0-4.512-.645-6.374-1.766z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun VIPBadgeIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = VIPBadgeIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = Color.Unspecified
    )
}

private val VIPBadgeIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "VIPBadgeIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 21.75c-3.13 0-6.06-1.25-8.19-3.37a.75.75 0 011.06-1.06A8.25 8.25 0 0012 19.5a8.25 8.25 0 007.13-4.18.75.75 0 111.3.76C18.61 19.84 15.45 21.75 12 21.75z").toNodes(),
            fill = SolidColor(Color(0xFFFBBF24)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M12 2.25c3.1 0 5.62 2.15 5.62 4.8 0 1.58-1.01 3.5-2.22 5.09a.75.75 0 01-1.11-.09L12.7 9.94a.75.75 0 00-1.4 0l-1.59 2.11a.75.75 0 01-1.11.09c-1.2-1.6-2.22-3.51-2.22-5.1 0-2.65 2.52-4.8 5.62-4.8z").toNodes(),
            fill = SolidColor(Color(0xFFFBBF24)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M12 2.25C8.9 2.25 6.38 4.4 6.38 7.05c0 1.58 1.01 3.5 2.22 5.09a.75.75 0 001.11.09l1.59-2.11a.75.75 0 011.4 0l1.59 2.11a.75.75 0 001.11-.09c1.2-1.6 2.22-3.51 2.22-5.1C17.62 4.4 15.1 2.25 12 2.25zm0 1.5c-2.1 0-3.9 1.6-3.9 3.3 0 .75.4 2.05 1.25 3.32L12 7.74l2.65 2.63c.85-1.27 1.25-2.57 1.25-3.32 0-1.7-1.8-3.3-3.9-3.3z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun VIPIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = VIPIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val VIPIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "VIPIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M16.5 18.75h-9a9.75 9.75 0 01-4.875-1.933m18.75 0A9.75 9.75 0 0016.5 18.75m-9-9.75a4.5 4.5 0 014.125-4.433m0 0A4.5 4.5 0 0112 4.5c1.25 0 2.413.404 3.375 1.083m-6.75 0c.091.22.19.435.292.65m6.166 0c.102-.215.201-.43.292-.65m-6.75 0a4.5 4.5 0 00-4.125 4.433m0 0V18.75m12.75-9.75V18.75").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun VideoIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = VideoIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val VideoIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "VideoIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M15.75 10.5l4.72-4.72a.75.75 0 011.28.53v11.38a.75.75 0 01-1.28.53l-4.72-4.72M4.5 18.75h9a2.25 2.25 0 002.25-2.25v-9A2.25 2.25 0 0013.5 5.25h-9a2.25 2.25 0 00-2.25 2.25v9A2.25 2.25 0 004.5 18.75z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun ViewerIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = ViewerIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val ViewerIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "ViewerIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M18 18.72a9.094 9.094 0 003.741-.479 3 3 0 00-4.682-2.72m-7.5-2.28a4.5 4.5 0 00-1.88-3.762A4.5 4.5 0 0012 6c1.248 0 2.39.62 3.146 1.581M15 18.72a9.094 9.094 0 01-3.741-.479 3 3 0 01-4.682-2.72m-7.5-2.28a4.5 4.5 0 011.88-3.762A4.5 4.5 0 0112 6c-1.248 0-2.39.62-3.146 1.581").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun WalletIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = WalletIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val WalletIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "WalletIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M21 12a2.25 2.25 0 00-2.25-2.25H15a3 3 0 11-6 0H5.25A2.25 2.25 0 003 12m18 0v6a2.25 2.25 0 01-2.25 2.25H5.25A2.25 2.25 0 013 18v-6m18 0V9M3 12V9m18 3a2.25 2.25 0 00-2.25-2.25H5.25A2.25 2.25 0 003 12m15 0a2.25 2.25 0 012.25 2.25v3.75a2.25 2.25 0 01-2.25 2.25H5.25a2.25 2.25 0 01-2.25-2.25V15a2.25 2.25 0 012.25-2.25h.008c.017 0 .033-.001.049-.002l.008-.001z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun WarningTriangleIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = WarningTriangleIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val WarningTriangleIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "WarningTriangleIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M12 9v3.75m-9.303 3.376c-.866 1.5.217 3.374 1.948 3.374h14.71c1.73 0 2.813-1.874 1.948-3.374L13.949 3.378c-.866-1.5-3.032-1.5-3.898 0L2.697 16.126z").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun YachtGiftIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = YachtGiftIconVector,
        contentDescription = null,
        modifier = modifier.size(64.dp),
        tint = Color.Unspecified
    )
}

private val YachtGiftIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "YachtGiftIcon",
        defaultWidth = 64.0f.dp,
        defaultHeight = 64.0f.dp,
        viewportWidth = 64.0f,
        viewportHeight = 64.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M4 44 L 60 44 L 52 52 L 12 52 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M8 44 L 56 44 L 52 36 L 12 36 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M16 36 L 48 36 L 44 28 L 20 28 Z").toNodes(),
            fill = SolidColor(Color(0xFFE5E7EB)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M24 28 L 40 28 L 38 22 L 26 22 Z").toNodes(),
            fill = SolidColor(Color(0xFF9CA3AF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .addPath(
            pathData = PathParser().parsePathString("M4 52 C 12 56, 20 50, 32 52 C 44 54, 52 48, 60 52 L 60 60 L 4 60 Z").toNodes(),
            fill = SolidColor(Color(0xFFFFFFFF)),
            stroke = null,
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Miter
        )
        .build()
}

@Composable
fun YellowDiamondIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = YellowDiamondIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = Color.Unspecified
    )
}

private val YellowDiamondIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "YellowDiamondIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M6 4L2 9L12 21L22 9L18 4H6Z").toNodes(),
            fill = SolidColor(Color(0xFFFBBF24)),
            stroke = SolidColor(Color(0xFFB45309)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M2 9H22").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFB45309)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M12 21L7 9").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFB45309)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M12 21L17 9").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFB45309)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Round
        )
        .addPath(
            pathData = PathParser().parsePathString("M6 4L12 9L18 4").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFFB45309)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

@Composable
fun ZoomInIcon(modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
    Icon(
        imageVector = ZoomInIconVector,
        contentDescription = null,
        modifier = modifier.size(24.dp),
        tint = tint
    )
}

private val ZoomInIconVector: ImageVector by lazy {
    ImageVector.Builder(
        name = "ZoomInIcon",
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f
    )
        .addPath(
            pathData = PathParser().parsePathString("M21 21l-5.197-5.197m0 0A7.5 7.5 0 105.196 5.196a7.5 7.5 0 0010.607 10.607zM10.5 7.5v6m3-3h-6").toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        )
        .build()
}

// ════════════════════════════════════════════════════════════════════
// Ícones do ToolsModal (components/ToolsModal.tsx do web) — mesmos SVGs
// customizados do painel "Ferramentas de Interação"/"Ferramentas de Âncora".
// ════════════════════════════════════════════════════════════════════
private fun toolVector(
    name: String,
    strokePaths: List<String>,
    filledPaths: List<String> = emptyList(),
): ImageVector {
    val builder = ImageVector.Builder(
        name = name,
        defaultWidth = 24.0f.dp,
        defaultHeight = 24.0f.dp,
        viewportWidth = 24.0f,
        viewportHeight = 24.0f,
    )
    strokePaths.forEach { d ->
        builder.addPath(
            pathData = PathParser().parsePathString(d).toNodes(),
            fill = null,
            stroke = SolidColor(Color(0xFF000000)),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    filledPaths.forEach { d ->
        builder.addPath(
            pathData = PathParser().parsePathString(d).toNodes(),
            fill = SolidColor(Color(0xFF000000)),
            stroke = null,
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
        )
    }
    return builder.build()
}

object ToolIcons {
    /** CoHostIcon — dois usuários. */
    val CoHost: ImageVector by lazy {
        toolVector(
            "ToolCoHost",
            listOf(
                "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2",
                "M13 7a4 4 0 11-8 0 4 4 0 018 0z",
                "M22 21v-2a4 4 0 0 0-3-3.87",
                "M16 3.13a4 4 0 0 1 0 7.75",
            ),
        )
    }

    /** ConvidarIcon — usuário + plus. */
    val Invite: ImageVector by lazy {
        toolVector(
            "ToolInvite",
            listOf(
                "M16 21v-2a4 4 0 0 0-4-4H6a4 4 0 0 0-4 4v2",
                "M13 7a4 4 0 11-8 0 4 4 0 018 0z",
                "M19 8v6",
                "M16 11h6",
            ),
        )
    }

    /** ChamadaIcon — telefone. */
    val Call: ImageVector by lazy {
        toolVector(
            "ToolCall",
            listOf(
                "M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z",
            ),
        )
    }

    /** BatalhaIcon — espadas cruzadas. */
    val Battle: ImageVector by lazy {
        toolVector(
            "ToolBattle",
            listOf(
                "M4 20L20 4",
                "M20 20L4 4",
                "M6 14L10 18",
                "M14 18L18 14",
            ),
        )
    }

    /** ChatBubbleIconCustom — balão quadrado. */
    val ChatBubble: ImageVector by lazy {
        toolVector(
            "ToolChatBubble",
            listOf("M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"),
        )
    }

    /** PlaquinhaIcon — plaquinha retangular presa em um poste. */
    val Sign: ImageVector by lazy {
        toolVector(
            "ToolSign",
            listOf(
                "M4 9.5V5.5A1.5 1.5 0 0 1 5.5 4h13A1.5 1.5 0 0 1 20 5.5v4",
                "M3 9.5h18",
                "M11.5 9.5V21",
            ),
        )
    }

    /** EmbelezarIcon — varinha com brilhos. */
    val Beautify: ImageVector by lazy {
        toolVector(
            "ToolBeautify",
            listOf(
                "m15 4-2-2",
                "M17 7l2-2",
                "M12 2h2",
                "M19 9l2-2",
                "M19 2l-2 2",
                "M2.27 21.73a2.38 2.38 0 0 0 3.36 0l16.1-16.1a2.38 2.38 0 0 0-3.36-3.36l-16.1 16.1a2.38 2.38 0 0 0 0 3.36Z",
                "m18 10 2 2",
            ),
        )
    }

    /** MicrophoneIconCustom — microfone ligado. */
    val Mic: ImageVector by lazy {
        toolVector(
            "ToolMic",
            listOf(
                "M12 1a3 3 0 0 0-3 3v8a3 3 0 0 0 6 0V4a3 3 0 0 0-3-3z",
                "M19 10v2a7 7 0 0 1-14 0v-2",
                "M12 19v4",
                "M8 23h8",
            ),
        )
    }

    /** MicrophoneOffIconCustom — microfone mutado. */
    val MicOff: ImageVector by lazy {
        toolVector(
            "ToolMicOff",
            listOf(
                "M1 1l22 22",
                "M9 9v3a3 3 0 0 0 5.12 2.12M15 9.34V4a3 3 0 0 0-5.94-.6",
                "M17 11a6.97 6.97 0 0 1-1.5 4.5M12 19V23M8 23h8",
                "M19 10v2a7 7 0 0 1-8.5 6.5M5 10v2",
            ),
        )
    }

    /** SoundOnIconCustom — alto-falante com ondas. */
    val SoundOn: ImageVector by lazy {
        toolVector(
            "ToolSoundOn",
            listOf(
                "M11 5L6 9H2v6h4l5 4V5z",
                "M19.07 4.93a10 10 0 0 1 0 14.14M15.54 8.46a5 5 0 0 1 0 7.07",
            ),
        )
    }

    /** SoundOffIconCustom — alto-falante mutado. */
    val SoundOff: ImageVector by lazy {
        toolVector(
            "ToolSoundOff",
            listOf(
                "M11 5L6 9H2v6h4l5 4V5z",
                "M23 9l-6 6M17 9l6 6",
            ),
        )
    }

    /** TrocarCamIcon — câmera. */
    val SwitchCamera: ImageVector by lazy {
        toolVector(
            "ToolSwitchCamera",
            listOf(
                "M23 19a2 2 0 0 1-2 2H3a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h4l2-3h6l2 3h4a2 2 0 0 1 2 2z",
                "M16 13a4 4 0 11-8 0 4 4 0 018 0z",
            ),
        )
    }

    /** ModerarIcon — círculo com metade preenchida. */
    val Moderate: ImageVector by lazy {
        toolVector(
            "ToolModerate",
            listOf("M22 12a10 10 0 11-20 0 10 10 0 0120 0z"),
            listOf("M12 2v20a10 10 0 0 1 0-20z"),
        )
    }

    /** ClarezaIcon — círculo com a outra metade preenchida. */
    val Clarity: ImageVector by lazy {
        toolVector(
            "ToolClarity",
            listOf("M22 12a10 10 0 11-20 0 10 10 0 0120 0z"),
            listOf("M12 2v20a10 10 0 0 0 0-20z"),
        )
    }

    /** TraducaoIcon — linhas + "A" estilizado. */
    val Translate: ImageVector by lazy {
        toolVector(
            "ToolTranslate",
            listOf(
                "M4 5h9",
                "M4 10h7",
                "M4 15h5",
                "M13 4l6 16",
                "M16.5 11l3.5-4",
                "M19.5 15l1.5-2",
            ),
        )
    }

    /** ShareIcon — compartilhar (nós). */
    val Share: ImageVector by lazy {
        toolVector(
            "ToolShare",
            listOf(
                "M7.217 10.907a2.25 2.25 0 1 0 0 2.186m0-2.186l5.572 3.142m-5.572-3.142l5.572-3.142m0 0a2.25 2.25 0 1 0 3.933-2.185 2.25 2.25 0 0 0-3.933 2.185zm0 8.411a2.25 2.25 0 1 0 3.933 2.185 2.25 2.25 0 0 0-3.933-2.185z",
            ),
        )
    }

    /** DenunciarIcon — bandeira. */
    val Report: ImageVector by lazy {
        toolVector(
            "ToolReport",
            listOf(
                "M3 3v1.5M3 21v-6m0 0l2.77-.693a9 9 0 0 1 6.208.682l.108.054a9 9 0 0 0 6.086.71l3.114-.732a1.125 1.125 0 0 0 .818-1.088V5.008c0-.6-.441-1.112-1.037-1.18l-3.166-.363a9 9 0 0 0-5.68 1.256l-.161.098a9 9 0 0 1-5.11 1.285L3 6v9z",
            ),
        )
    }

    /** HelpIcon — interrogação em círculo. */
    val Help: ImageVector by lazy {
        toolVector(
            "ToolHelp",
            listOf(
                "M9.879 7.519c1.171-1.025 3.071-1.025 4.242 0 1.172 1.025 1.172 2.687 0 3.712-.203.179-.43.326-.67.442-.745.361-1.45.999-1.45 1.827v.75M21 12a9 9 0 11-18 0 9 9 0 0118 0zm-9 5.25h.008v.008H12v-.008z",
            ),
        )
    }
}
