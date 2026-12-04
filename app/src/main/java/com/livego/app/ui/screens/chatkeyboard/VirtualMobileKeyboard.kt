package com.livego.app.ui.screens.chatkeyboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope

/** Réplica de components/chat-keyboard/VirtualMobileKeyboard.tsx — teclado Gboard. */

private data class Key(val char: String, val alt: String? = null)

private val ROW_1 = listOf(
    Key("q", "1"), Key("w", "2"), Key("e", "3"), Key("r", "4"), Key("t", "5"),
    Key("y", "6"), Key("u", "7"), Key("i", "8"), Key("o", "9"), Key("p", "0"),
)
private val ROW_2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
private val ROW_3 = listOf("z", "x", "c", "v", "b", "n", "m")

private val NUM_ROW_1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
private val NUM_ROW_2 = listOf("@", "#", "$", "%", "&", "-", "+", "(", ")", "/")
private val NUM_ROW_3 = listOf("*", "\"", "'", ":", ";", "!", "?")

private val KEY_BG = Color(0xFF36353D)
private val KEY_BG_ACTIVE = Color(0xFF4A4953)
private val KEY_BG_DARK = Color(0xFF2A2A33)
private val KEY_BG_DARK_ACTIVE = Color(0xFF3D3D49)
private val KEY_CAPS_BG = Color(0xFF454556)

@Composable
private fun KbdKey(
    label: String,
    modifier: Modifier = Modifier,
    altLabel: String? = null,
    dark: Boolean = false,
    active: Boolean = false,
    capsActive: Boolean = false,
    fontSize: Int = 31,
    icon: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    val bg = when {
        capsActive -> KEY_CAPS_BG
        dark -> if (active) KEY_BG_DARK_ACTIVE else KEY_BG_DARK
        else -> if (active) KEY_BG_ACTIVE else KEY_BG
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(7.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            icon()
        } else if (altLabel != null) {
            // número pequeno no canto superior direito + letra principal
            Box(Modifier.fillMaxSize()) {
                Text(
                    altLabel,
                    color = Color(0xFF9CA3AF),
                    fontSize = 11.sp,
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 4.dp)
                )
                Text(label, color = Color.White, fontSize = fontSize.sp, modifier = Modifier.align(Alignment.Center).padding(top = 4.dp))
            }
        } else {
            Text(label, color = Color.White, fontSize = fontSize.sp, fontWeight = FontWeight.Normal)
        }
    }
}

private fun DrawScope.drawShiftIcon(active: Boolean) {
    val w = size.width; val h = size.height
    val p = Path().apply {
        moveTo(w * 0.5f, h * 0.15f)
        lineTo(w * 0.16f, h * 0.6f)
        lineTo(w * 0.36f, h * 0.6f)
        lineTo(w * 0.36f, h * 0.9f)
        lineTo(w * 0.64f, h * 0.9f)
        lineTo(w * 0.64f, h * 0.6f)
        lineTo(w * 0.84f, h * 0.6f)
        close()
    }
    drawPath(p, Color.White)
}

private fun DrawScope.drawBackspaceIcon() {
    val w = size.width; val h = size.height
    val p = Path().apply {
        moveTo(w * 0.88f, h * 0.17f); lineTo(w * 0.33f, h * 0.17f)
        lineTo(w * 0.05f, h * 0.5f); lineTo(w * 0.33f, h * 0.83f); lineTo(w * 0.88f, h * 0.83f)
        cubicTo(w * 0.95f, h * 0.83f, w, h * 0.78f, w, h * 0.7f)
        lineTo(w, h * 0.3f); cubicTo(w, h * 0.22f, w * 0.95f, h * 0.17f, w * 0.88f, h * 0.17f)
        close()
    }
    drawPath(p, Color.White, style = Stroke(width = w * 0.08f, cap = StrokeCap.Round))
    drawLine(Color.White, Offset(w * 0.7f, h * 0.38f), Offset(w * 0.45f, h * 0.62f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.45f, h * 0.38f), Offset(w * 0.7f, h * 0.62f), strokeWidth = w * 0.08f, cap = StrokeCap.Round)
}

private fun DrawScope.drawEnterIcon() {
    val w = size.width; val h = size.height
    drawLine(Color.White, Offset(w * 0.9f, h * 0.3f), Offset(w * 0.3f, h * 0.3f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.3f, h * 0.3f), Offset(w * 0.55f, h * 0.55f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(w * 0.55f, h * 0.55f), Offset(w * 0.3f, h * 0.8f), strokeWidth = w * 0.09f, cap = StrokeCap.Round)
}

private fun DrawScope.drawSmileIcon() {
    val w = size.width; val h = size.height
    drawCircle(Color.White, radius = w * 0.4f, center = Offset(w / 2, h / 2), style = Stroke(width = w * 0.07f))
    drawArc(Color.White, 20f, 140f, false, Offset(w * 0.35f, h * 0.55f), Size(w * 0.3f, w * 0.3f), style = Stroke(width = w * 0.07f, cap = StrokeCap.Round))
    drawCircle(Color.White, radius = w * 0.05f, center = Offset(w * 0.38f, h * 0.4f))
    drawCircle(Color.White, radius = w * 0.05f, center = Offset(w * 0.62f, h * 0.4f))
}

@Composable
fun VirtualMobileKeyboard(
    onKeyPress: (String) -> Unit = {},
    onBackspace: () -> Unit = {},
    onEnter: () -> Unit = {},
    onToggleEmoji: (() -> Unit)? = null,
    theme: String = "android",
    height: Dp = 195.dp,
    modifier: Modifier = Modifier,
) {
    var isCaps by remember { mutableStateOf(false) }
    var isNumeric by remember { mutableStateOf(false) }
    var activeKey by remember { mutableStateOf<String?>(null) }

    fun press(key: String) {
        activeKey = key
        when (key) {
            "shift" -> isCaps = !isCaps
            "?123" -> isNumeric = true
            "ABC" -> isNumeric = false
            "backspace" -> onBackspace()
            "enter" -> onEnter()
            "space" -> onKeyPress(" ")
            "comma_emoji" -> onKeyPress(",")
            "dot" -> onKeyPress(".")
            else -> onKeyPress(if (isCaps) key.uppercase() else key.lowercase())
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(Color(0xFF1D1C21))
            .padding(6.dp)
    ) {
        // LINHA 1
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (isNumeric) {
                NUM_ROW_1.forEach { n ->
                    KbdKey(n, Modifier.weight(1f).fillMaxSize(), active = activeKey == n) { press(n) }
                }
            } else {
                ROW_1.forEach { k ->
                    KbdKey(
                        if (isCaps) k.char.uppercase() else k.char,
                        Modifier.weight(1f).fillMaxSize(),
                        altLabel = k.alt,
                        active = activeKey == k.char
                    ) { press(k.char) }
                }
            }
        }
        // LINHA 2 (indentação lateral)
        Row(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            if (isNumeric) {
                NUM_ROW_2.forEach { n ->
                    KbdKey(n, Modifier.weight(1f).fillMaxSize(), fontSize = 22, active = activeKey == n) { press(n) }
                }
            } else {
                ROW_2.forEach { c ->
                    KbdKey(if (isCaps) c.uppercase() else c, Modifier.weight(1f).fillMaxSize(), fontSize = 32, active = activeKey == c) { press(c) }
                }
            }
        }
        // LINHA 3: shift + letras + backspace
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            KbdKey(
                "", Modifier.width(52.dp).fillMaxSize(), dark = true, capsActive = isCaps,
                icon = { Canvas(Modifier.fillMaxSize().padding(12.dp)) { drawShiftIcon(isCaps) } },
                onClick = { press("shift") }
            )
            Row(Modifier.weight(1f).fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (isNumeric) {
                    NUM_ROW_3.forEach { n ->
                        KbdKey(n, Modifier.weight(1f).fillMaxSize(), fontSize = 22, active = activeKey == n) { press(n) }
                    }
                } else {
                    ROW_3.forEach { c ->
                        KbdKey(if (isCaps) c.uppercase() else c, Modifier.weight(1f).fillMaxSize(), fontSize = 32, active = activeKey == c) { press(c) }
                    }
                }
            }
            KbdKey("", Modifier.width(52.dp).fillMaxSize(), dark = true,
                icon = { Canvas(Modifier.fillMaxSize().padding(12.dp)) { drawBackspaceIcon() } },
                onClick = { press("backspace") })
        }
        // LINHA 4: ?123, emoji/vírgula, espaço, ponto, enter
        Row(Modifier.fillMaxWidth().weight(1f), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            KbdKey(if (isNumeric) "ABC" else "?123", Modifier.width(56.dp).fillMaxSize(), dark = true, fontSize = 20) {
                press(if (isNumeric) "ABC" else "?123")
            }
            // emoji + vírgula
            Box(
                Modifier.width(42.dp).fillMaxSize().clip(RoundedCornerShape(7.dp)).background(KEY_BG_DARK).clickable {
                    if (onToggleEmoji != null) onToggleEmoji() else press("comma_emoji")
                },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Canvas(Modifier.size(16.dp)) { drawSmileIcon() }
                    Text(",", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
            }
            // espaço
            Box(
                Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(7.dp))
                    .background(if (activeKey == "space") KEY_BG_ACTIVE else KEY_BG)
                    .clickable { press("space") }
            )
            KbdKey(".", Modifier.width(42.dp).fillMaxSize(), dark = true, fontSize = 26) { press("dot") }
            KbdKey("", Modifier.width(56.dp).fillMaxSize(), dark = true,
                icon = { Canvas(Modifier.fillMaxSize().padding(12.dp)) { drawEnterIcon() } },
                onClick = { press("enter") })
        }
    }
}
