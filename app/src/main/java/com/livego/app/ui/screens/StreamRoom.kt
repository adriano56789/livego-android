package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.*
import com.livego.app.ui.screens.live.limitChatText

// Modelo de design-only — espelha o tipo Streamer do StreamRoom.tsx.
data class WebStreamer(
    val id: String = "",
    val hostId: String = "",
    val name: String = "",
    val hostName: String = "",
    val avatarUrl: String = "",
    val coverUrl: String = "",
    val thumbnailUrl: String = "",
    val viewers: Int = 0,
    val likes: Int = 0,
    val coins: Int = 0,
    val country: String = "",
    val category: String = "",
    val entryFee: Int = 0,
    val isPrivate: Boolean = false,
    val isVoice: Boolean = false,
    val isPk: Boolean = false,
    val verified: Boolean = false,
    val level: Int = 1,
    val isLive: Boolean = true
)

data class StreamChatMsg(
    val id: String = "",
    val text: String = "",
    val senderName: String = "",
    val senderAvatar: String = "",
    val senderLevel: Int = 1,
    val isSystem: Boolean = false,
    val isHost: Boolean = false,
    val isAdmin: Boolean = false,
    val isMe: Boolean = false,
    val timestamp: String = "",
    val giftName: String = "",
    val giftIcon: String = ""
)

// Réplica de components/StreamRoom.tsx — sala de transmissão ao vivo.
@Composable
fun StreamRoom(
    streamer: WebStreamer? = null,
    chatMessages: List<StreamChatMsg> = emptyList(),
    isChatOpen: Boolean = false,
    chatInput: String = "",
    onChatInputChange: (String) -> Unit = {},
    isUiVisible: Boolean = true,
    isLiked: Boolean = false,
    hasNewMessages: Boolean = false,
    onNewMessagesClick: () -> Unit = {},
    isPrivateLocked: Boolean = false,
    pkActive: Boolean = false,
    pkMyScore: Int = 0,
    pkOpponentScore: Int = 0,
    pkRemainingSeconds: Int = 0,
    hostNotice: String = "",
    videoContent: @Composable (Modifier) -> Unit = { Box(it.background(Color.Black)) },
    onEndStream: () -> Unit = {},
    onLeaveStream: () -> Unit = {},
    onBack: () -> Unit = {},
    onFollow: () -> Unit = {},
    onLike: () -> Unit = {},
    onSendGift: () -> Unit = {},
    onPrivateChat: () -> Unit = {},
    onRoulette: () -> Unit = {},
    onTools: () -> Unit = {},
    onViewers: () -> Unit = {},
    onQuality: () -> Unit = {},
    onPayEntry: () -> Unit = {},
    onTogglePrivate: () -> Unit = {},
    onChatSend: () -> Unit = {},
    onToggleChat: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val name = streamer?.hostName?.ifEmpty { null } ?: streamer?.name ?: "Host"
    val avatar = streamer?.avatarUrl ?: ""
    val listState = rememberLazyListState()

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // vídeo
        videoContent(Modifier.fillMaxSize())

        // gradiente escuro
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.55f)))))

        Column(Modifier.fillMaxSize()) {
            // ===== HEADER (pill de vidro) =====
            if (isUiVisible) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // pill esquerda: avatar + nome + nível
                    Row(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.45f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50)).padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(40.dp).clip(CircleShape).border(2.dp, Color(0xFFEF4444), CircleShape).padding(2.dp)) {
                            AsyncImage(model = avatar, contentDescription = null, modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                        }
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                if (streamer?.verified == true) CheckIcon(Modifier.size(14.dp), tint = Color(0xFF3B82F6))
                                if (streamer?.isPrivate == true) LockIcon(Modifier.size(12.dp), tint = Color(0xFFF2D7A2))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    EyeIcon(Modifier.size(12.dp), tint = Color.White.copy(alpha = 0.7f))
                                    Text("${streamer?.viewers ?: 0}", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                                }
                                Text("·", color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                                ProfileLevelBadge(level = streamer?.level ?: 1)
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    // pill direita: seguir + viewers + qualidade + fechar
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.45f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50)).padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(if (streamer?.id == "self") Color.Transparent else Color(0xFF9333EA))
                                .clickable { onFollow() }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(trRaw("Seguir"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(Modifier.size(32.dp).clip(CircleShape).clickable { onViewers() }, contentAlignment = Alignment.Center) {
                            ViewerIcon(Modifier.size(18.dp), tint = Color.White)
                        }
                        Box(Modifier.size(32.dp).clip(CircleShape).clickable { onQuality() }, contentAlignment = Alignment.Center) {
                            SettingsIcon(Modifier.size(18.dp), tint = Color.White)
                        }
                        Box(Modifier.size(32.dp).clip(CircleShape).border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape).clickable { onBack() }, contentAlignment = Alignment.Center) {
                            CloseIcon(Modifier.size(16.dp), tint = Color.White)
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            // ===== CHAT =====
            if (isUiVisible) {
                Box(Modifier.fillMaxWidth().height(190.dp)) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Bottom)
                    ) {
                        // aviso do host fixado no topo do chat
                        if (hostNotice.isNotEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF1C1C1E).copy(alpha = 0.9f))
                                        .border(1.dp, Color(0xFF9333EA).copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(hostNotice, color = Color(0xFFE9D5FF), fontSize = 12.sp)
                                }
                            }
                        }
                        items(chatMessages) { msg -> StreamChatItem(msg) }
                    }
                    // botão novas mensagens
                    if (hasNewMessages) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF9333EA))
                                .clickable { onNewMessagesClick() }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                        ) {
                            Text(trRaw("↓ Novas mensagens"), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(Modifier.weight(0.3f))

            // ===== BADGES + STATS =====
            if (isUiVisible) {
                Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        // AO VIVO
                        Row(
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFDC2626)).padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(Color.White))
                            Text(trRaw("AO VIVO"), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                        }
                        // privada/pública
                        Row(
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.5f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50)).clickable { onTogglePrivate() }.padding(horizontal = 10.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (streamer?.isPrivate == true) LockIcon(Modifier.size(12.dp), tint = Color(0xFFF6B432))
                            Text(if (streamer?.isPrivate == true) trRaw("Privada") else trRaw("Pública"), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                        // PK badge
                        if (pkActive) {
                            Row(
                                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFFF3B56)).padding(horizontal = 10.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                PKIcon(Modifier.size(12.dp))
                                Text(trRaw("PK ${pkMyScore}×${pkOpponentScore}"), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                    // stats G / likes / @user
                    Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            GoldCoinWithGIcon(Modifier.size(16.dp))
                            Text(formatCompact(streamer?.coins ?: 0), color = Color(0xFFFBBF24), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            HeartIcon(Modifier.size(14.dp), tint = if (isLiked) Color(0xFFEF4444) else Color.White)
                            Text(formatCompact(streamer?.likes ?: 0), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Text("@${name}", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            // ===== BARRA INFERIOR =====
            if (isUiVisible) {
                if (isChatOpen) {
                    // input aberto
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .imePadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(Color(0xFFF5F5F5))
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(36.dp).clip(CircleShape), contentAlignment = Alignment.Center) {
                            Text("😊", fontSize = 20.sp)
                        }
                        BasicTextField(
                            value = chatInput, onValueChange = onChatInputChange,
                            textStyle = TextStyle(color = Color(0xFF1F2937), fontSize = 15.sp),
                            singleLine = false, maxLines = 3,
                            modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                            decorationBox = { inner -> Box { if (chatInput.isEmpty()) Text(trRaw("Diga algo..."), color = Color(0xFF9CA3AF), fontSize = 15.sp); inner() } }
                        )
                        Box(Modifier.size(36.dp).clip(CircleShape).background(Color(0xFFF43F5E)).clickable(enabled = chatInput.isNotBlank()) { onChatSend() }, contentAlignment = Alignment.Center) {
                            SendIcon(Modifier.size(18.dp), tint = Color.White)
                        }
                        Box(Modifier.size(36.dp).clip(CircleShape).clickable { onToggleChat() }, contentAlignment = Alignment.Center) {
                            ChevronRightIcon(Modifier.size(18.dp), tint = Color(0xFF6B7280))
                        }
                    }
                } else {
                    // pill fechada
                    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(50))
                                .background(Color.Black.copy(alpha = 0.5f))
                                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50))
                                .clickable { onToggleChat() }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(trRaw("Diga oi..."), color = Color(0xFF9CA3AF), fontSize = 14.sp, modifier = Modifier.weight(1f))
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.clickable { onLike() }) {
                                HeartIcon(Modifier.size(22.dp), tint = Color(0xFFF87171))
                            }
                            Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE85D68)).border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape).clickable { onSendGift() }, contentAlignment = Alignment.Center) {
                                GiftIcon(Modifier.size(20.dp), tint = Color.White)
                            }
                            Box(Modifier.clickable { onPrivateChat() }) {
                                MessageIcon(Modifier.size(20.dp), tint = Color.White.copy(alpha = 0.8f))
                            }
                            Box(Modifier.clickable { onRoulette() }) {
                                androidx.compose.foundation.Canvas(Modifier.size(20.dp)) {
                                    val c = Color(0xFFFBBF24)
                                    drawCircle(c, radius = size.minDimension / 2, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
                                    drawCircle(c, radius = size.minDimension / 5)
                                }
                            }
                            Box(Modifier.clickable { onTools() }) {
                                MoreVerticalIcon(Modifier.size(20.dp), tint = Color.White.copy(alpha = 0.7f))
                            }
                        }
                    }
                }
            }
        }

        // ===== SALA PRIVADA — overlay =====
        if (isPrivateLocked && streamer != null) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.85f)), contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.fillMaxWidth(0.85f).clip(RoundedCornerShape(20.dp)).background(Color(0xFF1C1C1E)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(20.dp)).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(Modifier.size(64.dp).clip(CircleShape).background(Color(0xFFF6B432).copy(alpha = 0.15f)).border(1.dp, Color(0xFFF6B432).copy(alpha = 0.3f), CircleShape), contentAlignment = Alignment.Center) {
                        LockIcon(Modifier.size(32.dp), tint = Color(0xFFF6B432))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(trRaw("Sala Privada"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(trRaw("Esta transmissão cobra taxa de entrada"), color = Color(0xFF9CA3AF), fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("💎", fontSize = 22.sp)
                        Text("${streamer.entryFee}", color = Color(0xFFFBBF24), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(trRaw("Seu saldo: 0 💎"), color = Color(0xFF9CA3AF), fontSize = 12.sp)
                    Spacer(Modifier.height(20.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF7C3AED), Color(0xFF4F46E5))))
                            .clickable { onPayEntry() }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(trRaw("Pagar e assistir"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(trRaw("Sair da live"), color = Color(0xFF9CA3AF), fontSize = 13.sp, modifier = Modifier.clickable { onLeaveStream() })
                }
            }
        }

        // ===== BANNER PK =====
        if (pkActive && isUiVisible) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 64.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .border(1.dp, Color(0xFFFF3B56).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                AsyncImage(model = avatar, contentDescription = null, modifier = Modifier.size(24.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                Text("$pkMyScore", color = Color(0xFFFF2D85), fontSize = 16.sp, fontWeight = FontWeight.Black)
                Text("×", color = Color.White.copy(alpha = 0.4f), fontSize = 16.sp, fontWeight = FontWeight.Black)
                Text("$pkOpponentScore", color = Color(0xFF38BDF8), fontSize = 16.sp, fontWeight = FontWeight.Black)
                Text("${pkRemainingSeconds / 60}:${"%02d".format(pkRemainingSeconds % 60)}", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
            }
        }
    }
}

private fun formatCompact(n: Int): String = when {
    n >= 1_000_000 -> "${n / 1_000_000}.${(n % 1_000_000) / 100_000}M".replace(".0M", "M")
    n >= 1_000 -> "${n / 1_000}.${(n % 1_000) / 100}K".replace(".0K", "K")
    else -> n.toString()
}

// Item de chat da live — réplica do ChatMessage.tsx (balão escuro, nome dourado, badges).
@Composable
private fun StreamChatItem(msg: StreamChatMsg) {
    if (msg.isSystem) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(msg.text, color = Color(0xFFA78BFA), fontSize = 11.sp, textAlign = TextAlign.Center)
        }
        return
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
        AsyncImage(
            model = msg.senderAvatar.ifEmpty { null }, contentDescription = null,
            modifier = Modifier.size(32.dp).clip(CircleShape).border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
            contentScale = ContentScale.Crop
        )
        Column(Modifier.widthIn(max = 260.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(msg.senderName, color = Color(0xFFFBBF24), fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                ProfileLevelBadge(level = msg.senderLevel)
                if (msg.isAdmin) {
                    Box(Modifier.clip(RoundedCornerShape(3.dp)).background(Brush.horizontalGradient(listOf(Color(0xFFEF4444), Color(0xFFF59E0B)))).padding(horizontal = 4.dp, vertical = 1.dp)) {
                        Text(trRaw("Adm"), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                }
                if (msg.isHost) {
                    Box(Modifier.clip(RoundedCornerShape(3.dp)).background(Color(0xFF3B82F6).copy(alpha = 0.8f)).padding(horizontal = 4.dp, vertical = 1.dp)) {
                        Text(trRaw("HOST"), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Black)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.Top) {
                Box(
                    modifier = Modifier
                        .widthIn(max = 260.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(limitChatText(msg.text), color = Color.White, fontSize = 14.sp, lineHeight = 19.sp, softWrap = true)
                }
            }
        }
    }
}
