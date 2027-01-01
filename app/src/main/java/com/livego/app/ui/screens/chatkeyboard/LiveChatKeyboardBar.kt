package com.livego.app.ui.screens.chatkeyboard

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Réplica de components/chat-keyboard/LiveChatKeyboardBar.tsx
 * Barra fechada + barra branca + teclado/emoji grudados num bloco só.
 */
@Composable
fun LiveChatKeyboardBar(
    onSendMessage: (String, Boolean) -> Unit = { _, _ -> },
    onOffsetChange: ((Int, Boolean) -> Unit)? = null,
    placeholder: String = trRaw("Diga oi..."),
    isOpen: Boolean? = null,
    onOpenChange: ((Boolean) -> Unit)? = null,
    keyboardHeight: Dp = 280.dp,
    keyboardTheme: String = "android",
    renderClosedActions: (@Composable () -> Unit)? = null,
    hideBackdrop: Boolean = false,
    modifier: Modifier = Modifier,
) {
    var internalOpen by remember { mutableStateOf(false) }
    val controlled = isOpen != null
    val open = isOpen ?: internalOpen
    var message by remember { mutableStateOf("") }
    var viewMode by remember { mutableStateOf("keyboard") } // 'keyboard' | 'emoji'

    fun setOpen(next: Boolean) {
        if (!controlled) internalOpen = next
        onOpenChange?.invoke(next)
    }

    // notifica altura ocupada
    LaunchedEffect(open, keyboardHeight) {
        val px = (if (open) keyboardHeight + 56.dp else 64.dp).value.toInt()
        onOffsetChange?.invoke(px, open)
    }

    // volta pro teclado ao fechar
    LaunchedEffect(open) { if (!open) viewMode = "keyboard" }

    fun send() {
        val trimmed = message.trim()
        if (trimmed.isEmpty()) return
        onSendMessage(trimmed, false)
        message = ""
    }

    Box(modifier.fillMaxSize()) {
        // 1. backdrop
        if (open && !hideBackdrop) {
            Box(
                Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)).clickable { setOpen(false) }
            )
        }

        // 2. barra fechada
        val closedAlpha by animateFloatAsState(if (open) 0f else 1f, label = "closedAlpha")
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .height(64.dp)
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.4f), Color.Black.copy(alpha = 0.8f))))
                .padding(horizontal = 12.dp)
                .alpha(closedAlpha)
                .clickable(enabled = !open) { setOpen(true) },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // pill "Diga oi..."
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("💬", fontSize = 18.sp)
                Text(placeholder, color = Color(0xFF9CA3AF), fontSize = 15.sp, maxLines = 1)
            }
            renderClosedActions?.invoke()
        }

        // 3. container grudado: barra branca + teclado
        val slide by animateFloatAsState(if (open) 0f else 1f, label = "slide")
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .offset { androidx.compose.ui.unit.IntOffset(0, (slide * 1200).toInt()) }
                .alpha(if (open) 1f else 0f)
        ) {
            // barra branca
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE5E7EB))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // input pill cinza
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF5F5F5))
                        .border(1.dp, Color(0xFFE5E7EB), CircleShape)
                        .clickable { },
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (message.isEmpty()) {
                        Text(placeholder, color = Color(0xFF6B7280), fontSize = 16.sp, modifier = Modifier.padding(start = 16.dp))
                    } else {
                        Text(message, color = Color(0xFF111827), fontSize = 16.sp, modifier = Modifier.padding(start = 16.dp, end = 40.dp), maxLines = 1)
                    }
                    if (message.isNotEmpty()) {
                        Box(
                            Modifier.align(Alignment.CenterEnd).padding(end = 8.dp).size(20.dp).clip(CircleShape).clickable { message = "" },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("✕", color = Color(0xFF9CA3AF), fontSize = 12.sp)
                        }
                    }
                }
                // emoji/teclado toggle
                Box(
                    Modifier.size(36.dp).clip(CircleShape).clickable { viewMode = if (viewMode == "keyboard") "emoji" else "keyboard" },
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (viewMode == "keyboard") "😊" else "⌨️", fontSize = 18.sp)
                }
                // send
                Box(
                    Modifier.size(36.dp).clip(CircleShape)
                        .background(if (message.trim().isNotEmpty()) Color(0xFFF43F5E) else Color(0xFFE5E7EB))
                        .clickable(enabled = message.trim().isNotEmpty()) { send() },
                    contentAlignment = Alignment.Center
                ) {
                    Text("➤", color = if (message.trim().isNotEmpty()) Color.White else Color(0xFF9CA3AF), fontSize = 16.sp)
                }
                // fechar
                Box(
                    Modifier.size(32.dp).clip(CircleShape).clickable { setOpen(false) },
                    contentAlignment = Alignment.Center
                ) {
                    Text("⌄", color = Color(0xFF6B7280), fontSize = 18.sp)
                }
            }
            // teclado / emoji
            Box(Modifier.fillMaxWidth().height(keyboardHeight).background(Color(0xFF1E1F22))) {
                if (viewMode == "keyboard") {
                    VirtualMobileKeyboard(
                        onKeyPress = { message += it },
                        onBackspace = { if (message.isNotEmpty()) message = message.dropLast(1) },
                        onEnter = { send() },
                        onToggleEmoji = { viewMode = "emoji" },
                        theme = keyboardTheme,
                        height = keyboardHeight,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    EmojiPickerMini(
                        onSelectEmoji = { message += it },
                        height = keyboardHeight,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}
