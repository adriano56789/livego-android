package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Réplica de components/VirtualKeyboard.tsx + chat-keyboard/VirtualMobileKeyboard.tsx
// Teclado virtual estilo Gboard: 4 linhas (q-p / a-l / z-m / números+shift+espaço+enter).
@Composable
fun VirtualKeyboard(
    isOpen: Boolean,
    onKeyPress: (String) -> Unit = {},
    onBackspace: () -> Unit = {},
    onClose: () -> Unit = {},
    onSend: () -> Unit = {},
    canSend: Boolean = true,
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    var numericMode by remember { mutableStateOf(false) }
    var shiftOn by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .background(Color(0xFF2C2C2E))
                .padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (numericMode) {
                    listOf("1234567890", "-/:;()$&@\"", "+=,.").forEach { row ->
                        KeyRow(row.toList(), onKey = { c -> onKeyPress(c.toString()); shiftOn = false })
                    }
                } else {
                    listOf("qwertyuiop", "asdfghjkl", "zxcvbnm").forEach { row ->
                        KeyRow(row.map { if (shiftOn) it.uppercaseChar() else it }, onKey = { c -> onKeyPress(c.toString()); shiftOn = false })
                    }
                }
                // linha inferior: ?123 / shift / espaço / backspace / enter
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
                    KeyButton(
                        label = if (numericMode) trRaw("ABC") else "?123",
                        weight = 1.4f,
                        onClick = { numericMode = !numericMode }
                    )
                    if (!numericMode) {
                        KeyButton(
                            label = "⇧",
                            weight = 1.4f,
                            active = shiftOn,
                            onClick = { shiftOn = !shiftOn }
                        )
                    }
                    KeyButton(
                        label = trRaw("espaço"),
                        weight = 5f,
                        onClick = { onKeyPress(" ") }
                    )
                    KeyButton(label = "⌫", weight = 1.6f, onClick = onBackspace)
                    KeyButton(
                        label = trRaw("enviar"),
                        weight = 1.8f,
                        accent = true,
                        enabled = canSend,
                        onClick = onSend
                    )
                }
            }
        }
        // botão × fechar (canto inferior direito, como o web)
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 6.dp, bottom = 8.dp)
                .size(28.dp)
                .clip(androidx.compose.foundation.shape.CircleShape)
                .background(Color.Black.copy(alpha = 0.6f))
                .clickable { onClose() },
            contentAlignment = Alignment.Center
        ) {
            Text("×", color = Color.White, fontSize = 15.sp, textAlign = TextAlign.Center)
        }
    }
}

@Composable
private fun KeyRow(chars: List<Char>, onKey: (Char) -> Unit) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.fillMaxWidth()) {
        chars.forEach { c ->
            KeyButton(label = c.toString(), weight = 1f, onClick = { onKey(c) })
        }
    }
    }
}

@Composable
private fun RowScope.KeyButton(
    label: String,
    weight: Float,
    onClick: () -> Unit,
    active: Boolean = false,
    accent: Boolean = false,
    enabled: Boolean = true
) {
    Box(
        modifier = Modifier
            .weight(weight)
            .height(44.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(
                when {
                    accent -> Color(0xFF911EFF).copy(alpha = if (enabled) 1f else 0.4f)
                    active -> Color(0xFF48484A)
                    else -> Color(0xFF636366)
                }
            )
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(
            label, color = Color.White, fontSize = if (label.length == 1) 18.sp else 13.sp,
            fontWeight = FontWeight.Medium, maxLines = 1
        )
    }
}
