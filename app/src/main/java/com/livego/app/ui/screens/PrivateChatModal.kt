package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.CloseIcon

data class PrivateChatFriend(val id: String = "", val name: String = "", val avatarUrl: String = "", val level: Int = 1)
data class PrivateChatConversation(
    val id: String = "",
    val friend: PrivateChatFriend = PrivateChatFriend(),
    val lastMessage: String = "",
    val timestamp: String = "",
    val unreadCount: Int = 0
)

// Réplica de components/PrivateChatModal.tsx — bottom-sheet com lista de conversas privadas.
@Composable
fun PrivateChatModal(
    isOpen: Boolean,
    conversations: List<PrivateChatConversation> = emptyList(),
    onClose: () -> Unit = {},
    onStartChat: (PrivateChatFriend) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    Box(modifier = modifier.fillMaxSize()) {
        // backdrop transparente (a live continua visível)
        Box(Modifier.fillMaxSize().clickable { onClose() })
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color(0xFF18181B).copy(alpha = 0.85f))
                .shadow(24.dp)
        ) {
            // drag handle
            Box(
                modifier = Modifier
                    .padding(top = 14.dp, bottom = 6.dp)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFF27272A))
                    .align(Alignment.CenterHorizontally)
            )
            // header
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 12.dp, top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(trRaw("Mensagens Privadas"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black, letterSpacing = (-0.5).sp)
                Box(modifier = Modifier.clickable { onClose() }.padding(4.dp)) {
                    CloseIcon(modifier = Modifier.size(24.dp), tint = Color(0xFFA1A1AA))
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF18181B)))
            // lista
            if (conversations.isEmpty()) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0xFF09090B)).border(1.dp, Color(0xFF27272A), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("💬", fontSize = 28.sp)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(trRaw("Nenhuma conversa"), color = Color(0xFF9CA3AF), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(trRaw("Suas conversas privadas aparecerão aqui."), color = Color(0xFF52525B), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.Black)) {
                    items(conversations) { convo ->
                        PrivateChatItem(convo) { onStartChat(convo.friend) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PrivateChatItem(conversation: PrivateChatConversation, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFF6B21A8), Color(0xFF4F46E5))))
                .padding(2.dp)
        ) {
            AsyncImage(
                model = conversation.friend.avatarUrl.ifEmpty { "https://placehold.co/150" },
                contentDescription = conversation.friend.name,
                modifier = Modifier.fillMaxSize().clip(CircleShape).border(1.dp, Color(0xFF0D0D12), CircleShape),
                contentScale = ContentScale.Crop
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    conversation.friend.name,
                    color = Color(0xFFF8B600), fontSize = 16.sp, fontWeight = FontWeight.ExtraBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                )
                PrivateChatLevelBadge(conversation.friend.level)
            }
            Text(
                conversation.lastMessage.ifEmpty { trRaw("mensagem de mídia") },
                color = Color(0xFFA1A1AA), fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(conversation.timestamp, color = Color(0xFF71717A), fontSize = 11.sp)
            if (conversation.unreadCount > 0) {
                Box(
                    modifier = Modifier
                        .height(18.dp)
                        .widthIn(min = 18.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFDC2626))
                        .padding(horizontal = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${conversation.unreadCount}", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

// LevelBadge do web (metallic pill)
@Composable
private fun PrivateChatLevelBadge(level: Int) {
    val (brush, border, text) = when {
        level >= 41 -> Triple(
            Brush.verticalGradient(listOf(Color(0xFFFFE4E6), Color(0xFFF43F5E), Color(0xFF9F1239))),
            Color(0xFFFDA4AF), Color.White)
        level >= 21 -> Triple(
            Brush.verticalGradient(listOf(Color(0xFFFFFBEB), Color(0xFFF59E0B), Color(0xFF78350F))),
            Color(0xFFFDE047), Color.White)
        else -> Triple(
            Brush.verticalGradient(listOf(Color.White, Color(0xFFE2E8F0), Color(0xFFCBD5E1))),
            Color.White, Color(0xFF111111))
    }
    Box(
        modifier = Modifier
            .height(18.dp)
            .widthIn(min = 28.dp)
            .clip(CircleShape)
            .background(brush)
            .border(1.dp, border, CircleShape)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(trRaw("Lvl. $level"), color = text, fontSize = 10.sp, fontWeight = FontWeight.Black, maxLines = 1)
    }
}
