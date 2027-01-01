package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import coil.compose.AsyncImage
import com.livego.app.hooks.rememberKeyboardInset
import com.livego.app.hooks.rememberImeVisible
import com.livego.app.ui.components.AvatarFrameArt
import com.livego.app.ui.screens.icons.*
import com.livego.app.ui.screens.live.limitChatText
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
    val verified: Boolean = false,
    val frameId: String? = null,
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
    val senderFrameId: String = "",
    val dayKey: String = "",
    val activeBubbleId: String = ""
)

private fun bubbleBrushFor(bubbleId: String?, isMe: Boolean): Brush {
    val id = bubbleId.orEmpty().lowercase()
    return when {
        id.contains("gold") || id.contains("ouro") ->
            Brush.linearGradient(listOf(Color(0xFFE1BA72), Color(0xFFFBBF24)))
        id.contains("pink") || id.contains("rosa") ->
            Brush.linearGradient(listOf(Color(0xFFEC4899), Color(0xFFF43F5E)))
        id.contains("blue") || id.contains("azul") ->
            Brush.linearGradient(listOf(Color(0xFF00E5FF), Color(0xFF38BDF8)))
        id.contains("purple") || id.contains("neon") || id.contains("bolha") ->
            Brush.linearGradient(listOf(Color(0xFF7A3BE9), Color(0xFF9747FF)))
        isMe ->
            Brush.linearGradient(listOf(Color(0xFF3B1F6E), Color(0xFF2A1334)))
        else ->
            Brush.linearGradient(listOf(Color(0xFF1C1C1E), Color(0xFF161618)))
    }
}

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
    val inputFocusRequester = remember { FocusRequester() }
    // Composer aberto = teclado + barra de input acima dele. Fechado = barra
    // "Diga oi..." FIXA no rodapé (nunca sobe nem desce).
    var composerOpen by remember { mutableStateOf(false) }
    // Altura efetiva do teclado: 0 quando o sistema redimensiona a janela
    // (adjustResize) e a altura real do IME quando o aparelho não redimensiona.
    // Antes ficava em 0.dp em aparelhos sem resize e a barra ficava atrás do
    // teclado.
    val imePx by rememberKeyboardInset()
    val imeHeight = with(LocalDensity.current) { imePx.toDp() }
    val keyboardOffset by animateDpAsState(
        targetValue = if (composerOpen) imeHeight else 0.dp,
        animationSpec = tween(250),
        label = "privateChatKeyboardOffset",
    )
    // Fonte confiável de "teclado aberto". Com adjustResize o WindowInsets.ime
    // pode ficar 0 mesmo com o teclado visível; por isso usamos rememberImeVisible
    // (que olha a altura real) e não o imePx para decidir fechar/abrir.
    val imeVisible by rememberImeVisible()
    var imeWasVisible by remember { mutableStateOf(false) }
    LaunchedEffect(imeVisible, composerOpen, selectedImageUri, replyTo) {
        if (imeVisible) {
            imeWasVisible = true
        } else if (composerOpen && imeWasVisible && selectedImageUri.isNullOrBlank() && replyTo == null) {
            // O teclado foi recolhido pelo sistema de verdade -> volta à barra fixa.
            composerOpen = false
            imeWasVisible = false
        }
        if (!composerOpen) imeWasVisible = false
    }
    // Mantém o compositor aberto ao selecionar uma foto ou responder uma mensagem.
    LaunchedEffect(selectedImageUri, replyTo) {
        if (!selectedImageUri.isNullOrBlank() || replyTo != null) {
            composerOpen = true
        }
    }
    // Abre o teclado e mantém a última mensagem visível acima da barra.
    LaunchedEffect(composerOpen) {
        if (composerOpen) {
            kotlinx.coroutines.delay(80)
            runCatching { inputFocusRequester.requestFocus() }
            if (messages.isNotEmpty()) {
                runCatching { listState.animateScrollToItem(messages.size - 1) }
            }
        }
    }
    // Altura real do compositor (com previews) para as mensagens não ficarem atrás.
    var composerHeightPx by remember { mutableIntStateOf(0) }
    val composerHeight = with(LocalDensity.current) { composerHeightPx.toDp() }
    val closedBarHeight = 76.dp

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF131317))) {
    Column(Modifier.fillMaxSize()) {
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
                    Box(Modifier.size(40.dp)) {
                        partner.frameId?.let { fid ->
                            AvatarFrameArt(fid, Modifier.size(44.dp), size = null)
                        }
                        AsyncImage(
                            model = partner.avatarUrl, contentDescription = partner.name,
                            modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF1B191E)).border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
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
                        if (isTyping) trRaw("digitando...") else formatPartnerStatus(partner.isOnline, partner.lastSeen),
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
                TextButton(onClick = onRetryLoad) { Text(trRaw("Tentar"), color = Color(0xFFFFB4AB)) }
            }
        }

        // área de mensagens — encolhe para a barra fixa (fechado) ou para o
        // compositor acima do teclado (aberto). Só as mensagens se movem.
        Box(
            Modifier.weight(1f).fillMaxWidth()
                .padding(bottom = if (composerOpen) keyboardOffset + composerHeight else closedBarHeight)
        ) {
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
                    Text(trRaw("Nenhuma mensagem ainda"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(trRaw("Comece a conversar com pessoas!"), color = Color(0xFF888691), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(24.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF2A1334))
                            .border(1.dp, Color(0xFF3B194A).copy(alpha = 0.3f), RoundedCornerShape(50))
                            .clickable { onSendGreeting() }
                            .padding(horizontal = 28.dp, vertical = 12.dp)
                    ) {
                        Text(trRaw("Diga oi"), color = Color(0xFFD21FFF), fontSize = 14.sp, fontWeight = FontWeight.Bold)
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

    }

    // Barra FIXA "Diga oi..." — nunca sobe nem desce; só ativa o input.
    if (!composerOpen) {
        PrivateChatClosedBar(
            modifier = Modifier.align(Alignment.BottomCenter),
            onClick = { composerOpen = true },
            onPickImage = {
                composerOpen = true
                onPickImage()
            },
        )
    }

    // Compositor — sobe colado no teclado. Só ele e as mensagens se movem.
    if (composerOpen) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .offset(y = -keyboardOffset)
                .onSizeChanged { composerHeightPx = it.height }
                .background(Color(0xFF1B191E).copy(alpha = 0.95f))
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
                        .padding(start = 0.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(4.dp).height(36.dp).background(Color(0xFFD21FFF), RoundedCornerShape(2.dp)))
                    Column(Modifier.weight(1f).padding(start = 10.dp)) {
                        Text(
                            trRaw("Respondendo a ${replyTo.replyToSenderName.ifBlank { replyTo.senderName }}"),
                            color = Color(0xFFD21FFF),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            replyTo.text.ifEmpty { trRaw("?? Foto") },
                            color = Color(0xFFD4D4D8),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Box(Modifier.clickable { onCancelReply() }.padding(4.dp)) {
                        CloseIcon(Modifier.size(16.dp), tint = Color(0xFF888691))
                    }
                }
            }

            // preview imagem selecionada
            if (!selectedImageUri.isNullOrBlank()) {
                Box(Modifier.padding(bottom = 8.dp)) {
                    AsyncImage(
                        model = selectedImageUri,
                        contentDescription = trRaw("Selecionada"),
                        modifier = Modifier.height(96.dp).clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        Modifier.align(Alignment.TopEnd).offset(x = 6.dp, y = (-6).dp)
                            .size(20.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.5f))
                            .clickable { onClearImage() },
                        contentAlignment = Alignment.Center
                    ) {
                        CloseIcon(Modifier.size(12.dp), tint = Color.White)
                    }
                }
            }
            if (error != null) {
                Text(error, color = Color(0xFFF87171), fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
            }

            // pill glass-soft rounded-[24px] p-1 (web)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White.copy(alpha = 0.04f))
                    .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(24.dp))
                    .padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // bot?o foto (GalleryIcon) ? sempre vis?vel, igual web
                Box(Modifier.size(40.dp).clickable { onPickImage() }, contentAlignment = Alignment.Center) {
                    GalleryIcon(Modifier.size(20.dp), tint = Color(0xFF888691))
                }
                Box(Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 10.dp)) {
                    if (inputText.isEmpty()) Text(trRaw("Diga oi..."), color = Color(0xFF5A5860), fontSize = 19.sp)
                    BasicTextField(
                        value = inputText,
                        onValueChange = onInputChange,
                        singleLine = true,
                        textStyle = TextStyle(color = Color.White, fontSize = 19.sp),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(Color(0xFFD75C4C)),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { if (inputText.isNotBlank() || !selectedImageUri.isNullOrBlank()) onSend() }),
                        modifier = Modifier.fillMaxWidth().focusRequester(inputFocusRequester)
                    )
                }
                val canSend = inputText.isNotBlank() || !selectedImageUri.isNullOrBlank()
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD75C4C))
                        .clickable(enabled = canSend) { onSend() },
                    contentAlignment = Alignment.Center
                ) {
                    SendIcon(
                        Modifier.size(16.dp).graphicsLayer(rotationZ = -12f, translationX = 2f),
                        tint = Color.White
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun PrivateChatClosedBar(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onPickImage: () -> Unit = onClick,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF1B191E).copy(alpha = 0.95f))
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .clickable { onClick() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Color.White.copy(alpha = 0.04f))
                .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(24.dp))
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(Modifier.size(40.dp).clickable { onPickImage() }, contentAlignment = Alignment.Center) {
                GalleryIcon(Modifier.size(20.dp), tint = Color(0xFF888691))
            }
            Box(Modifier.weight(1f).padding(horizontal = 8.dp, vertical = 10.dp)) {
                Text(trRaw("Diga oi..."), color = Color(0xFF5A5860), fontSize = 19.sp)
            }
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD75C4C)),
                contentAlignment = Alignment.Center,
            ) {
                SendIcon(
                    Modifier.size(16.dp).graphicsLayer(rotationZ = -12f, translationX = 2f),
                    tint = Color.White,
                )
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
    val isMe = msg.isMe
    val bubbleShape = if (isMe) RoundedCornerShape(16.dp, 4.dp, 16.dp, 16.dp) else RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp)
    val bubbleBrush = bubbleBrushFor(msg.activeBubbleId, isMe)
    val bubbleBorder = if (isMe) Color(0xFF8A3FFC).copy(alpha = 0.80f) else Color.White.copy(alpha = 0.06f)
    val imageOnly = msg.imageUrl.isNotEmpty() && msg.text.isBlank()

    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val bubbleMaxWidth = minOf(maxWidth * 0.8f, 260.dp)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Top,
        ) {
            if (!isMe) {
                ChatMessageAvatar(msg, onOpenProfile, isMe = false)
            }

            Column(
                modifier = Modifier.widthIn(max = bubbleMaxWidth),
                horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
            ) {
                // resposta citada (estilo web: barra lateral colorida)
                if (msg.replyToText.isNotEmpty() || msg.replyToImageUrl.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .padding(bottom = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF2A1334).copy(alpha = 0.55f))
                            .padding(start = 0.dp, end = 8.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.width(3.dp).height(28.dp)
                                .background(if (isMe) Color(0xFFD21FFF) else Color(0xFF00E5FF), RoundedCornerShape(2.dp))
                        )
                        Column(Modifier.padding(start = 8.dp)) {
                            Text(
                                trRaw("Respondendo a ${msg.replyToSenderName.ifBlank { if (isMe) trRaw("você") else msg.senderName }}"),
                                color = if (isMe) Color(0xFFD21FFF) else Color(0xFF00E5FF),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val replyLabel = when {
                                msg.replyToImageUrl.isNotEmpty() && msg.replyToText.isBlank() -> "📷 Foto"
                                else -> msg.replyToText
                            }
                            if (replyLabel.isNotBlank()) {
                                Text(replyLabel, color = Color(0xFFD4D4D8), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                // header do remetente — web mostra nome + nível em ambas as bolhas.
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(start = 2.dp, bottom = 4.dp)
                ) {
                    Text(
                        msg.senderName.ifBlank { if (isMe) trRaw("Você") else trRaw("Usuário") },
                        color = if (isMe) Color(0xFFFDE68A) else Color(0xFF67E8F9),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF64748B), RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(4.dp))
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        Text(trRaw("Lvl. ${msg.senderLevel.coerceAtLeast(1)}"), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                }

                // bolha (igual web: tempo dentro da bolha, canto inferior)
                Box(
                    modifier = Modifier
                        .clip(bubbleShape)
                        .background(bubbleBrush)
                        .border(1.dp, bubbleBorder, bubbleShape)
                        .pointerInput(msg.id) { detectTapGestures(onLongPress = { onReply() }) }
                ) {
                    val contentPad = if (imageOnly) PaddingValues(4.dp) else if (isMe) PaddingValues(start = 14.dp, end = 24.dp, top = 10.dp, bottom = 10.dp) else PaddingValues(start = 24.dp, end = 14.dp, top = 10.dp, bottom = 10.dp)
                    Column(modifier = Modifier.padding(contentPad)) {
                        if (msg.imageUrl.isNotEmpty()) {
                            AsyncImage(
                                model = msg.imageUrl,
                                contentDescription = trRaw("Imagem"),
                                modifier = Modifier
                                    .widthIn(max = bubbleMaxWidth - 8.dp)
                                    .heightIn(max = 260.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onImageClick(msg.imageUrl) },
                                contentScale = ContentScale.Crop
                            )
                            if (msg.text.isNotBlank()) Spacer(Modifier.height(6.dp))
                        }
                        if (msg.text.isNotBlank()) {
                            Text(
                                limitChatText(msg.text),
                                color = Color(0xFFF3F4F6), // gray-100 (web)
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium,
                                lineHeight = 26.sp,
                                softWrap = true,
                                modifier = Modifier.padding(end = 18.dp, bottom = 18.dp)
                            )
                        } else if (imageOnly) {
                            // espa?o para o hor?rio n?o cobrir totalmente
                            Spacer(Modifier.height(14.dp))
                        }
                    }

                    // hora + status (canto inferior, igual web)
                    Row(
                        modifier = Modifier
                            .align(if (isMe) Alignment.BottomEnd else Alignment.BottomEnd)
                            .padding(end = 6.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(msg.timestamp, color = Color(0xFF888691), fontSize = 10.sp, fontWeight = FontWeight.Medium)
                        if (isMe) {
                            val statusColor = if (msg.status == "read") Color(0xFF00E5FF) else Color(0xFF888691)
                            when (msg.status) {
                                "sending" -> Text("??", fontSize = 9.sp, color = Color(0xFF888691))
                                "failed" -> Text("!", fontSize = 10.sp, color = Color(0xFFF87171), fontWeight = FontWeight.Bold)
                                "sent" -> CheckIcon(Modifier.size(12.dp), tint = statusColor)
                                "delivered", "read" -> DoubleCheckIcon(Modifier.size(14.dp), tint = statusColor)
                                else -> CheckIcon(Modifier.size(12.dp), tint = statusColor)
                            }
                        }
                    }
                }
            }

            if (isMe) {
                Spacer(Modifier.width(6.dp))
                ChatMessageAvatar(msg, onOpenProfile, isMe = true)
            }
        }
    }
}

@Composable
private fun ChatMessageAvatar(message: PrivateMessage, onOpenProfile: (String) -> Unit, isMe: Boolean) {
    Box {
        AsyncImage(
            model = message.senderAvatar.ifEmpty { null },
            contentDescription = message.senderName,
            modifier = Modifier.size(40.dp).clip(CircleShape)
                .border(3.dp, Color(0xFF131317), CircleShape)
                .offset(x = if (isMe) (-10).dp else 10.dp)
                .clickable { onOpenProfile(message.senderId) },
            contentScale = ContentScale.Crop,
        )
        if (message.senderFrameId.isNotBlank()) {
            AvatarFrameArt(
                frameId = message.senderFrameId,
                modifier = Modifier.offset(x = if (isMe) (-10).dp else 10.dp),
                size = 52.dp,
            )
        }
    }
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
    if (isOnline) return trRaw("Online")
    val raw = lastSeen.orEmpty()
    val seenAt = raw.toLongOrNull()?.let { timestamp ->
        Date(if (timestamp < 1_000_000_000_000L) timestamp * 1_000L else timestamp)
    } ?: runCatching {
        SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSX", Locale.getDefault()).parse(raw)
            ?: SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssX", Locale.getDefault()).parse(raw)
    }.getOrNull() ?: return trRaw("Offline")
    val minutes = ((System.currentTimeMillis() - seenAt.time).coerceAtLeast(0L) / 60_000L).toInt()
    return when {
        minutes == 0 -> trRaw("Online")
        minutes < 60 -> trRaw("visto há $minutes min")
        minutes < 1_440 -> trRaw("visto há ${minutes / 60} h")
        else -> trRaw("visto em ${SimpleDateFormat("dd/MM", Locale.getDefault()).format(seenAt)}")
    }
}
