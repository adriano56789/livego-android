package com.livego.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta extraída do front-end web (tokens de public/assets/app.css):
// --bg-room #090C0B, --bg-surface #151A18, --bg-surface-elevated #1F2624,
// --color-primary #008C76 (teal), --color-gold #BD934F / #ECD199 (header),
// acentos vivos #bd00ff/#9747ff/#ec4899/#f87171 e GoLive #9c27b0→#e040fb.
val BgDark = Color(0xFF000000)
val BgDeep = Color(0xFF090C0B)
val BgSurface = Color(0xFF151A18)
val BgCard = Color(0xFF1F2624)
val BgCard2 = Color(0xFF2C2C2E)
val BgInput = Color(0xFF1B191E)

val PrimaryTeal = Color(0xFF008C76)
val PrimaryTealHover = Color(0xFF00A88E)

val Gold = Color(0xFFBD934F)
val GoldLight = Color(0xFFECD199)
val GoldBright = Color(0xFFDFD3A0)
val GoldDark = Color(0xFFAB873C)
val CountryGold = Color(0xFFF2D7A2)
val SignalGold = Color(0xFFDFC38F)

val AccentPink = Color(0xFFF60172)
val AccentPurple = Color(0xFFD900FF)
val AccentViolet = Color(0xFF9747FF)
val AccentViolet2 = Color(0xFFBD00FF)
val AccentBlue = Color(0xFF3B82F6)
val AccentCyan = Color(0xFF22D3EE)
val AccentGold = Color(0xFFF59E0B)
val GoLivePurple1 = Color(0xFF9C27B0)
val GoLivePurple2 = Color(0xFFE040FB)
val LiveGlowRed = Color(0xFFF87171)

val TextPrimary = Color(0xFFF5F5F5)
val TextSecondary = Color(0xFF9CA3AF)
val TextMuted = Color(0xFFA0A6A4)
val TextFaint = Color(0xFF7D7E83)
val TabInactive = Color(0xFF7D7E83)
val GlassWhite = Color(0x14FFFFFF)
val GlassBorder = Color(0x14FFFFFF)
val DividerColor = Color(0x0DFFFFFF)
val GlassBg = Color(0x8C1A1D1F) // --glass-bg: hsla(220,14%,10%,0.55)

val LiveRed = Color(0xFFEF4444)
val OnlineGreen = Color(0xFF4CAF50)
val DangerRed = Color(0xFFEA334D)

private val DarkColors = darkColorScheme(
    primary = PrimaryTeal,
    secondary = AccentPurple,
    tertiary = AccentCyan,
    background = BgDark,
    surface = BgSurface,
    surfaceVariant = BgCard,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    onSurfaceVariant = TextSecondary,
)

@Composable
fun LiveGoTheme(content: @Composable () -> Unit) {
    // O app é dark-only, igual ao PWA.
    MaterialTheme(
        colorScheme = DarkColors,
        typography = MaterialTheme.typography,
        content = content,
    )
}
