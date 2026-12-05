package com.livego.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Modelos de design-only — espelham os tipos do ChatScreen.tsx.
data class ChatPartner(
    val id: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val isOnline: Boolean = false,
    val lastSeen: String? = null,
    val isLive: Boolean = false,
    val level: Int = 1,
    val verified: Boolean = false
)

data class PrivateMessage(
    val id: String = "",
    val senderId: String = "",
    val text: String = "",
    val imageUrl: String = "",
    val isMe: Boolean = false,
    val timestamp: String = "",
    val status: String = "sent", // sent | delivered | read | failed
    val replyToText: String = "",
    val replyToImageUrl: String = "",
    val replyToSenderName: String = "",
    val senderName: String = "",
    val senderAvatar: String = "",
    val senderLevel: Int = 1,
    val dayKey: String = ""
)

// Réplica de components/ChatScreen.tsx — chat privado 1:1 (bolhas roxas do remetente).
@Composable
fun ChatScreen(
    partner: ChatPartner = ChatPartner(),
    messages: List<PrivateMessage> = emptyList(),
    isLoading: Boolean = false,
    isTyping: Boolean = false,
    replyTo: PrivateMessage? = null,
    inputText: String = "",
    selectedImageUri: String? = null,
    onInputChange: (String) -> Unit = {},
    onBack: () -> Unit = {},
    onOpenProfile: (String) -> Unit = {},
    onOpenActions: () -> Unit = {},
    onOpenLive: () -> Unit = {},
    onSend: () -> Unit = {},
    onReply: (PrivateMessage) -> Unit = {},
    onCancelReply: () -> Unit = {},
    onPickImage: () -> Unit = {},
    onClearImage: () -> Unit = {},
    onSendGreeting: () -> Unit = {},
    onImageClick: (String) -> Unit = {},
    error: String? = null,
    onRetryLoad: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    LaunchedEffect(messages.size) { if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1) }
    val keyboardInset by com.livego.app.hooks.rememberKeyboardInset()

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
                modifier = Modifier.align(Alignment.Center).clickable { onOpenProfile(partner.id) },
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
                        Box(
                            Modifier.align(Alignment.BottomEnd)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDC2626))
                                .border(2.dp, Color(0xFF131317), CircleShape)
                                .clickable(onClick = onOpenLive),
                            contentAlignment = Alignment.Center,
                        ) {
                            LiveIndicatorIcon(Modifier.size(10.dp), tint = Color.White)
                        }
                    }
                }
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(partner.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        CheckIcon(Modifier.size(14.dp), tint = Color(0xFFB91BFF))
                    }
                    Text(
                        if (isTyping) "digitando..." else formatPartnerStatus(partner.isOnline, partner.lastSeen),
                        color = if (isTyping) Color(0xFFB91BFF) else Color(0xFF00E5FF),
                        fontSize = 12.sp,
                    )
                }
            }
            Box(Modifier.align(Alignment.CenterEnd).clickable { onOpenActions() }.padding(8.dp)) {
                ThreeDotsIcon(Modifier.size(20.dp), tint = Color(0xFF888691))
            }
        }

        error?.let {
            Row(
                Modifier.fillMaxWidth().background(Color(0xFF2A1318)).padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(it, color = Color(0xFFFFB4AB), fontSize = 12.sp, modifier = Modifier.weight(1f))
                TextButton(onClick = onRetryLoad) { Text("Tentar", color = Color(0xFFFFB4AB)) }
            }
        }

        // área de mensagens
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (isLoading && messages.isEmpty()) {
                androidx.compose.material3.CircularProgressIndicator(
                    color = Color(0xFFD21FFF),
                    modifier = Modifier.align(Alignment.Center),
                )
            } else if (messages.isEmpty() && !isTyping && !isLoading) {
                Column(
                    modifier = Modifier.align(Alignment.Center).padding(horizontal = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(90.dp).clip(RoundedCornerShape(32.dp)).background(Color(0xFF1A1721)),
                        contentAlignment = Alignment.Center
                    ) {
                            ChatBubbleIcon(Modifier.size(46.dp), tint = Color(0xFFD21FFF))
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
                    itemsIndexed(messages, key = { _, message -> message.id }) { index, msg ->
                        if (msg.dayKey.isNotBlank() &&
                            (index == 0 || msg.dayKey != messages[index - 1].dayKey)
                        ) {
                            Text(
                                msg.dayKey,
                                color = Color(0xFFA09CAE),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                textAlign = TextAlign.Center,
                            )
                        }
                        ChatBubbleItem(
                            msg = msg,
                            onReply = { onReply(msg) },
                            onOpenProfile = onOpenProfile,
                            onImageClick = onImageClick,
                        )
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
            if (!selectedImageUri.isNullOrBlank()) {
                Row(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = "Imagem selecionada",
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Imagem selecionada", color = Color(0xFF888691), fontSize = 12.sp, modifier = Modifier.weight(1f))
                    Box(Modifier.clickable(onClick = onClearImage).padding(8.dp)) {
                        CloseIcon(Modifier.size(16.dp), tint = Color(0xFF888691))
                    }
                }
            }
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
                        Text(
                            "Respondendo a ${replyTo.replyToSenderName.ifBlank { replyTo.senderName }}",
                            color = Color(0xFFD21FFF),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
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
                if (keyboardInset > 0) {
                    Box(Modifier.size(40.dp).clip(CircleShape).clickable { onPickImage() }, contentAlignment = Alignment.Center) {
                        GalleryIcon(Modifier.size(20.dp), tint = Color(0xFF888691))
                    }
                }
                Box(Modifier.weight(1f).padding(horizontal = 8.dp)) {
                    BasicTextField(
                        value = inputText,
                        onValueChange = onInputChange,
                        textStyle = TextStyle(color = Color.White, fontSize = 19.sp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { inner ->
                            Box {
                                if (inputText.isEmpty()) Text("Diga oi...", color = Color(0xFF5A5860), fontSize = 19.sp)
                                inner()
                            }
                        }
                    )
                }
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD75C4C))
                        .clickable(enabled = inputText.isNotBlank() || !selectedImageUri.isNullOrBlank()) {
                            onSend()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    SendIcon(Modifier.size(18.dp), tint = Color.White)
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleItem(
    msg: PrivateMessage,
    onReply: () -> Unit,
    onOpenProfile: (String) -> Unit = {},
    onImageClick: (String) -> Unit = {},
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val bubbleMaxWidth = maxWidth * 0.8f
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (msg.isMe) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Top,
        ) {
            if (!msg.isMe) {
                ChatMessageAvatar(msg, onOpenProfile, isMe = false)
            }
            Column(
                modifier = Modifier.widthIn(max = bubbleMaxWidth),
                horizontalAlignment = if (msg.isMe) Alignment.End else Alignment.Start,
            ) {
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
                        .shadow(4.dp, RoundedCornerShape(16.dp))
                        .then(if (msg.imageUrl.isNotEmpty() && msg.text.isEmpty()) Modifier.padding(4.dp) else Modifier.padding(start = if (msg.isMe) 12.dp else 12.dp, end = if (msg.isMe) 12.dp else 12.dp, top = 10.dp, bottom = 10.dp))
                        .pointerInput(msg.id) {
                            detectTapGestures(onLongPress = { onReply() })
                        }
                ) {
                    Column {
                        if (msg.senderName.isNotEmpty()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(bottom = 4.dp),
                            ) {
                                Text(
                                    msg.senderName,
                                    color = if (msg.isMe) Color(0xFFFFE082) else Color(0xFF00E5FF),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { onOpenProfile(msg.senderId) },
                                )
                                Text(
                                    "Lvl. ${msg.senderLevel}",
                                    color = Color(0xFFE2E8F0),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Black,
                                )
                            }
                        }
                        if (msg.imageUrl.isNotEmpty()) {
                            AsyncImage(
                                model = msg.imageUrl,
                                contentDescription = "Imagem da mensagem",
                                modifier = Modifier.widthIn(max = 220.dp)
                                    .heightIn(max = 300.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onImageClick(msg.imageUrl) },
                                contentScale = ContentScale.Fit,
                            )
                        }
                        if (msg.text.isNotEmpty()) {
                            Box(Modifier.fillMaxWidth()) {
                                Text(
                                    msg.text,
                                    color = Color(0xFFF4F4F5),
                                    fontSize = 18.sp,
                                    lineHeight = 24.sp,
                                    modifier = Modifier.padding(end = 44.dp, bottom = 4.dp),
                                )
                                MessageTimestamp(msg, Modifier.align(Alignment.BottomEnd))
                            }
                        } else if (msg.imageUrl.isNotEmpty()) {
                            MessageTimestamp(msg, Modifier.align(Alignment.End).padding(top = 4.dp, end = 2.dp))
                        }
                    }
                }

            }
            if (msg.isMe) {
                ChatMessageAvatar(msg, onOpenProfile, isMe = true)
            }
        }
    }
}

@Composable
private fun ChatMessageAvatar(message: PrivateMessage, onOpenProfile: (String) -> Unit, isMe: Boolean) {
    AsyncImage(
        model = message.senderAvatar.ifEmpty { null },
        contentDescription = message.senderName,
        modifier = Modifier.size(40.dp).clip(CircleShape)
            .border(3.dp, Color(0xFF131317), CircleShape)
            .offset(x = if (isMe) (-10).dp else 10.dp)
            .clickable { onOpenProfile(message.senderId) },
        contentScale = ContentScale.Crop,
    )
}

@Composable
private fun MessageTimestamp(message: PrivateMessage, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(message.timestamp, color = Color(0xFF9CA3AF).copy(alpha = 0.7f), fontSize = 10.sp)
        if (message.isMe) {
            when (message.status) {
                "sending" -> ClockIcon(Modifier.size(14.dp), tint = Color(0xFF6B7280))
                "sent" -> CheckIcon(Modifier.size(14.dp), tint = Color(0xFF9CA3AF))
                "delivered" -> DoubleCheckIcon(Modifier.size(14.dp), tint = Color(0xFF9CA3AF))
                "read" -> DoubleCheckIcon(Modifier.size(14.dp), tint = Color(0xFF3B82F6))
                "failed" -> WarningTriangleIcon(Modifier.size(14.dp), tint = Color(0xFFEF4444))
            }
        }
    }
}

private fun formatPartnerStatus(isOnline: Boolean, lastSeen: String?): String {
    if (isOnline) return "Online"
    val raw = lastSeen.orEmpty()
    val seenAt = raw.toLongOrNull()?.let { timestamp ->
        Date(if (timestamp < 1_000_000_000_000L) timestamp * 1_000L else timestamp)
    } ?: runCatching {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.getDefault()).parse(raw)
            ?: SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssX", Locale.getDefault()).parse(raw)
    }.getOrNull() ?: return "Offline"
    val minutes = ((System.currentTimeMillis() - seenAt.time).coerceAtLeast(0L) / 60_000L).toInt()
    return when {
        minutes == 0 -> "Online"
        minutes < 60 -> "visto há $minutes min"
        minutes < 1_440 -> "visto há ${minutes / 60} h"
        else -> "visto em ${SimpleDateFormat("dd/MM", Locale.getDefault()).format(seenAt)}"
    }
}
