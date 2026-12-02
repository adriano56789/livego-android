package com.livego.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Paleta extraída do front-end web (TiLive glass — app "Livenza"):
// fundo preto profundo, superfícies zinc escuras, acentos dourados #e1ba72/#ecd199
// e gradientes roxo→rosa (#d900ff → #f60172, #9747FF → #bd00ff).
val BgDark = Color(0xFF000000)
val BgDeep = Color(0xFF0A0A0C)
val BgSurface = Color(0xFF111111)
val BgCard = Color(0xFF1C1C1E)
val BgCard2 = Color(0xFF2C2C2E)
val BgInput = Color(0xFF1B191E)

val Gold = Color(0xFFE1BA72)
val GoldLight = Color(0xFFECD199)
val GoldBright = Color(0xFFDFD3A0)
val GoldDark = Color(0xFFAB873C)

val AccentPink = Color(0xFFF60172)
val AccentPurple = Color(0xFFD900FF)
val AccentViolet = Color(0xFF9747FF)
val AccentViolet2 = Color(0xFFBD00FF)
val AccentBlue = Color(0xFF3B82F6)
val AccentCyan = Color(0xFF22D3EE)
val AccentGold = Color(0xFFF59E0B)

val TextPrimary = Color(0xFFF5F5F7)
val TextSecondary = Color(0xFF9CA3AF)
val TextMuted = Color(0xFF8A8894)
val TextFaint = Color(0xFF5C5966)
val GlassWhite = Color(0x14FFFFFF)
val DividerColor = Color(0x1AFFFFFF)

val LiveRed = Color(0xFFEF4444)
val OnlineGreen = Color(0xFF4CAF50)
val DangerRed = Color(0xFFEA334D)

private val DarkColors = darkColorScheme(
    primary = AccentPink,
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
