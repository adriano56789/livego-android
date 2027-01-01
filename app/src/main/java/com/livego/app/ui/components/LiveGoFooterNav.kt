package com.livego.app.ui.components

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.data.User

// Cores do FooterNav.tsx web: glass-strong + cinzas tailwind
private val NavGlass = Color(0xB316191F)          // glass-strong
private val NavActive = Color.White               // text-white (aba ativa)
private val NavInactive = Color(0xFF9CA3AF)       // text-gray-400
private val GoLivePurple1 = Color(0xFF9C27B0)
private val GoLivePurple2 = Color(0xFFE040FB)
private val LiveRed = Color(0xFFEF4444)
private val LiveGlowRed = Color(0xFFF87171)

/**
 * Barra de navegação inferior — réplica fiel do FooterNav.tsx web.
 * Aparece nas 4 abas principais: home ("/"), vídeo ("/video"),
 * mensagens ("/messages") e perfil ("/profile").
 *
 * Ordem e conteúdo idênticos ao web:
 *   [casa] [vídeo] [GO LIVE roxo] [chat] [avatar]
 */
@Composable
fun LiveGoFooterNav(
    activeTab: String, // "home" | "video" | "messages" | "profile"
    user: User?,
    unreadCount: Int = 0,
    onHome: () -> Unit,
    onVideo: () -> Unit,
    onGoLive: () -> Unit,
    onMessages: () -> Unit,
    onProfile: () -> Unit,
) {
    Surface(color = NavGlass) {
        Row(
            Modifier.fillMaxWidth().height(76.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            // AO VIVO (home — só ícone, sem label, igual ao web)
            NavSlot(Modifier.weight(1f), active = activeTab == "home", onClick = onHome) {
                Icon(
                    Icons.Outlined.Home, trRaw("Ao vivo"),
                    tint = if (activeTab == "home") NavActive else NavInactive,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.height(4.dp))
                Text(" ", fontSize = 10.sp) // placeholder de altura igual ao web
            }

            // VÍDEO
            NavSlot(Modifier.weight(1f), active = activeTab == "video", onClick = onVideo) {
                Icon(
                    Icons.Outlined.Videocam, trRaw("Vídeo"),
                    tint = if (activeTab == "video") NavActive else NavInactive,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    trRaw("VÍDEO"), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    color = if (activeTab == "video") NavActive else NavInactive,
                )
            }

            // GO LIVE (centro — gradiente roxo + AO VIVO glow + dots)
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                Text(
                    trRaw("AO VIVO"),
                    fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
                    color = LiveGlowRed,
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier.size(56.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(GoLivePurple1, GoLivePurple2)))
                        .clickable(onClick = onGoLive),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.PlayArrow, trRaw("Go Live"),
                        tint = Color.White, modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.height(4.dp))
                // Pontos pulsantes abaixo do botão
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.size(5.dp).clip(CircleShape).background(LiveRed))
                    Box(Modifier.size(5.dp).clip(CircleShape).background(LiveRed.copy(alpha = 0.75f)))
                    Box(Modifier.size(5.dp).clip(CircleShape).background(LiveRed.copy(alpha = 0.75f)))
                }
                Spacer(Modifier.height(8.dp))
            }

            // CHAT (mensagens — bolha de chat + badge de não-lidas)
            NavSlot(Modifier.weight(1f), active = activeTab == "messages", onClick = onMessages) {
                Box {
                    Icon(
                        Icons.Outlined.ChatBubbleOutline, "Chat",
                        tint = if (activeTab == "messages") NavActive else NavInactive,
                        modifier = Modifier.size(24.dp),
                    )
                    if (unreadCount > 0) {
                        Box(
                            Modifier.align(Alignment.TopEnd).offset(x = 8.dp, y = (-2).dp)
                                .size(8.dp).clip(CircleShape)
                                .background(LiveRed)
                                .border(1.dp, Color.Black, CircleShape),
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    trRaw("CHAT"), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    color = if (activeTab == "messages") NavActive else NavInactive,
                )
            }

            // PERFIL (avatar circular com borda)
            NavSlot(Modifier.weight(1f), active = activeTab == "profile", onClick = onProfile) {
                UserAvatarUrl(
                    user?.let { it.avatarUrl.ifBlank { it.avatar } }, user?.name,
                    size = 24.dp,
                    modifier = Modifier.border(
                        1.dp,
                        if (activeTab == "profile") Color.White else Color(0xFF6B7280),
                        CircleShape,
                    ),
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    trRaw("PERFIL"), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    color = if (activeTab == "profile") NavActive else NavInactive,
                )
            }
        }
    }
}

@Composable
private fun NavSlot(
    modifier: Modifier,
    active: Boolean,
    onClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        content = content,
    )
}
