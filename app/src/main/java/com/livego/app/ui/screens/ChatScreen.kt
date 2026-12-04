package com.livego.app.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.*

// Modelos de design-only — espelham os tipos do ChatScreen.tsx.
data class ChatPartner(
    val id: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val isOnline: Boolean = false,
    val isLive: Boolean = false,
    val level: Int = 1,
    val verified: Boolean = false
)

data class PrivateMessage(
    val id: String = "",
    val text: String = "",
    val imageUrl: String = "",
    val isMe: Boolean = false,
    val timestamp: String = "",
    val status: String = "sent", // sent | delivered | read | failed
    val replyToText: String = "",
    val replyToImageUrl: String = "",
    val senderName: String = "",
    val senderAvatar: String = "",
    val dayKey: String = ""
)

// Réplica de components/ChatScreen.tsx — chat privado 1:1 (bolhas roxas do remetente).
@Composable
fun ChatScreen(
    partner: ChatPartner = ChatPartner(),
    messages: List<PrivateMessage> = emptyList(),
    isTyping: Boolean = false,
    replyTo: PrivateMessage? = null,
    inputText: String = "",
    onInputChange: (String) -> Unit = {},
    onBack: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
    onOpenActions: () -> Unit = {},
    onSend: () -> Unit = {},
    onReply: (PrivateMessage) -> Unit = {},
    onCancelReply: () -> Unit = {},
    onPickImage: () -> Unit = {},
    onSendGreeting: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) { if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1) }

    Column(modifier = modifier.fillMaxSize().background(Color(0xFF131317))) {
        // header glass 72dp
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .background(Color(0xFF1B191E).copy(alpha = 0.9f))
                .padding(horizontal = 8.dp)
        ) {
            Box(Modifier.align(Alignment.CenterStart).clickable { onBack() }.padding(8.dp)) {
                BackIcon(Modifier.size(20.dp), tint = Color.White)
            }
            Row(
                modifier = Modifier.align(Alignment.Center).clickable { onOpenProfile() },
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    AsyncImage(
                        model = partner.avatarUrl, contentDescription = partner.name,
                        modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF1B191E)).border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    if (partner.isLive) {
                        Box(Modifier.align(Alignment.BottomEnd).size(14.dp).clip(CircleShape).background(Color(0xFFDC2626)).border(2.dp, Color(0xFF131317), CircleShape))
                    }
                }
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(partner.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        CheckIcon(Modifier.size(14.dp), tint = Color(0xFFB91BFF))
                    }
                    Text(if (partner.isOnline) "Online" else "Offline", color = Color(0xFF888691), fontSize = 12.sp)
                }
            }
            Box(Modifier.align(Alignment.CenterEnd).clickable { onOpenActions() }.padding(8.dp)) {
                ThreeDotsIcon(Modifier.size(20.dp), tint = Color(0xFF888691))
            }
        }

        // área de mensagens
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (messages.isEmpty() && !isTyping) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(90.dp).clip(RoundedCornerShape(32.dp)).background(Color(0xFF1A1721)),
                        contentAlignment = Alignment.Center
                    ) {
                        ChatBubbleIcon(Modifier.size(40.dp), tint = Color(0xFF5A5860))
                    }
                    Spacer(Modifier.height(24.dp))
                    Text("Nenhuma mensagem ainda", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text("Comece a conversar com pessoas!", color = Color(0xFF888691), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(24.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF2A1334))
                            .border(1.dp, Color(0xFF3B194A).copy(alpha = 0.3f), RoundedCornerShape(50))
                            .clickable { onSendGreeting() }
                            .padding(horizontal = 28.dp, vertical = 12.dp)
                    ) {
                        Text("Diga oi", color = Color(0xFFD21FFF), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(messages, key = { it.id }) { msg ->
                        ChatBubbleItem(msg = msg, onReply = { onReply(msg) })
                    }
                    if (isTyping) {
                        item {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                AsyncImage(model = partner.avatarUrl, contentDescription = null, modifier = Modifier.size(40.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Color.White.copy(alpha = 0.04f))
                                        .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
                                        .padding(horizontal = 16.dp, vertical = 12.dp)
                                ) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        repeat(3) { i ->
                                            Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFF888691)))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // barra inferior
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1B191E).copy(alpha = 0.9f))
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // preview de resposta
            if (replyTo != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF2A1334).copy(alpha = 0.7f))
                        .border(1.dp, Color(0xFFD21FFF), RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Respondendo", color = Color(0xFFD21FFF), fontSize = 11.sp, fontWeight = FontWeight.Black)
                        Text(replyTo.text.ifEmpty { "📷 Imagem" }, color = Color(0xFFD4D4D8), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Box(Modifier.clickable { onCancelReply() }.padding(4.dp)) {
                        CloseIcon(Modifier.size(16.dp), tint = Color(0xFF888691))
                    }
                }
            }

            // input pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.06f))
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(40.dp).clip(CircleShape).clickable { onPickImage() }, contentAlignment = Alignment.Center) {
                    GalleryIcon(Modifier.size(20.dp), tint = Color(0xFF888691))
                }
                Box(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    BasicTextField(
                        value = inputText,
                        onValueChange = onInputChange,
                        textStyle = TextStyle(color = Color.White, fontSize = 17.sp),
                        singleLine = false,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { inner ->
                            Box {
                                if (inputText.isEmpty()) Text("Diga algo...", color = Color(0xFF5A5860), fontSize = 17.sp)
                                inner()
                            }
                        }
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD21FFF))
                        .clickable(enabled = inputText.isNotBlank()) { onSend() },
                    contentAlignment = Alignment.Center
                ) {
                    SendIcon(Modifier.size(18.dp), tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(msg: PrivateMessage, onReply: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.isMe) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Top
    ) {
        Row(
            modifier = Modifier.widthIn(max = 300.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            if (!msg.isMe) {
                AsyncImage(
                    model = msg.senderAvatar.ifEmpty { null }, contentDescription = null,
                    modifier = Modifier.size(40.dp).clip(CircleShape).border(3.dp, Color(0xFF131317), CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
            Column(horizontalAlignment = if (msg.isMe) Alignment.End else Alignment.Start) {
                // resposta citada
                if (msg.replyToText.isNotEmpty() || msg.replyToImageUrl.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFA855F7).copy(alpha = 0.15f))
                            .border(1.dp, Color(0xFFA855F7).copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (msg.replyToImageUrl.isNotEmpty()) {
                            AsyncImage(model = msg.replyToImageUrl, contentDescription = null, modifier = Modifier.size(40.dp).clip(RoundedCornerShape(4.dp)), contentScale = ContentScale.Crop)
                        }
                        Text(msg.replyToText, color = Color(0xFFCBD5E1).copy(alpha = 0.9f), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                // bolha
                Box(
                    modifier = Modifier
                        .clip(
                            RoundedCornerShape(
                                topStart = if (msg.isMe) 16.dp else 4.dp,
                                topEnd = if (msg.isMe) 4.dp else 16.dp,
                                bottomStart = 16.dp,
                                bottomEnd = 16.dp
                            )
                        )
                        .background(if (msg.isMe) Color(0xFF911EFF).copy(alpha = 0.2f) else Color.White.copy(alpha = 0.04f))
                        .border(
                            1.dp,
                            if (msg.isMe) Color(0xFFB91BFF).copy(alpha = 0.3f) else Color.White.copy(alpha = 0.06f),
                            RoundedCornerShape(
                                topStart = if (msg.isMe) 16.dp else 4.dp,
                                topEnd = if (msg.isMe) 4.dp else 16.dp,
                                bottomStart = 16.dp,
                                bottomEnd = 16.dp
                            )
                        )
                        .then(if (msg.imageUrl.isNotEmpty() && msg.text.isEmpty()) Modifier.padding(4.dp) else Modifier.padding(start = if (msg.isMe) 0.dp else 12.dp, end = if (msg.isMe) 12.dp else 0.dp, top = 10.dp, bottom = 10.dp))
                        .clickable { onReply() }
                ) {
                    Column {
                        if (!msg.isMe && msg.senderName.isNotEmpty()) {
                            Text(msg.senderName, color = Color(0xFFA855F7), fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 4.dp))
                        }
                        if (msg.imageUrl.isNotEmpty()) {
                            AsyncImage(model = msg.imageUrl, contentDescription = null, modifier = Modifier.widthIn(max = 220.dp).heightIn(max = 300.dp), contentScale = ContentScale.Fit)
                        }
                        if (msg.text.isNotEmpty()) {
                            Text(msg.text, color = Color(0xFFF4F4F5), fontSize = 16.sp, lineHeight = 22.sp)
                        }
                    }
                }

                // timestamp + status
                Row(Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(msg.timestamp, color = Color(0xFF6B7280).copy(alpha = 0.7f), fontSize = 10.sp)
                    if (msg.isMe) {
                        when (msg.status) {
                            "sent" -> ClockIcon(Modifier.size(14.dp), tint = Color(0xFF6B7280))
                            "delivered" -> DoubleCheckIcon(Modifier.size(14.dp), tint = Color(0xFF9CA3AF))
                            "read" -> DoubleCheckIcon(Modifier.size(14.dp), tint = Color(0xFF3B82F6))
                            "failed" -> WarningTriangleIcon(Modifier.size(14.dp), tint = Color(0xFFEF4444))
                        }
                    }
                }
            }
        }
    }
}
