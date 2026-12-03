package com.livego.app.ui.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.ChatMessage
import com.livego.app.data.User
import com.livego.app.ui.components.UserAvatar
import com.livego.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Chat privado 1:1 — equivalente ao ChatScreen web. */
@Composable
fun ChatScreen(
    partnerId: String,
    onBack: () -> Unit,
    onOpenProfile: (String) -> Unit = {},
) {
    val me by AuthStore.user.collectAsState()
    var partner by remember { mutableStateOf<User?>(null) }
    var messages by remember { mutableStateOf<List<ChatMessage>>(emptyList()) }
    var input by remember { mutableStateOf("") }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    fun load(scrollToEnd: Boolean = false) {
        scope.launch {
            try {
                // Mesma rota do web: GET /api/messages/chats/{partnerId}/messages?currentUserId={me}
                val res = ApiClient.api.getDirectMessages(partnerId, me?.id ?: "")
                messages = (res.messages.ifEmpty { res.data ?: emptyList() })
                    .sortedBy { it.timestamp?.toString() ?: "" }
                if (scrollToEnd) {
                    if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
                }
                // PUT /api/messages/read {messageIds, userId} — marca como lidas as
                // mensagens recebidas do parceiro (o GET já marca no backend também)
                val unreadIds = messages
                    .filter { it.from == partnerId && it.status != "read" }
                    .mapNotNull { it.id.takeIf(String::isNotEmpty) }
                if (unreadIds.isNotEmpty() && me?.id != null) {
                    ApiClient.api.markMessagesRead(
                        mapOf("messageIds" to unreadIds, "userId" to me!!.id)
                    )
                }
            } catch (_: Exception) {
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(partnerId) {
        load(scrollToEnd = true)
        // Polling de novas mensagens
        while (true) { delay(4000); load() }
    }

    // Resolve o parceiro via GET /api/users/{id} (mesma fonte do web)
    LaunchedEffect(partnerId) {
        try {
            val res = ApiClient.api.getUser(partnerId)
            val json = com.google.gson.Gson().toJson(res)
            partner = try {
                com.google.gson.Gson().fromJson(json, User::class.java)
            } catch (_: Exception) { null }
            if (partner?.id.isNullOrEmpty()) partner = null
        } catch (_: Exception) {}
    }

    fun send() {
        val text = input.trim()
        if (text.isEmpty()) return
        input = ""
        scope.launch {
            try {
                // POST /api/chats/send {from,to,text} — mesma rota do web
                ApiClient.api.sendChatMessage(
                    mapOf(
                        "from" to (me?.id ?: ""),
                        "to" to partnerId,
                        "text" to text,
                    ),
                )
                load(scrollToEnd = true)
            } catch (_: Exception) {}
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        // Header
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = TextPrimary)
            }
            UserAvatar(partner, size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f).padding(8.dp)) {
                Text(partner?.name ?: "Usuário", color = TextPrimary,
                    fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                Text("Nível ${partner?.level ?: 1}", color = TextSecondary, fontSize = 11.sp)
            }
        }

        // Mensagens
        if (loading) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = AccentPink)
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                contentPadding = PaddingValues(vertical = 8.dp),
            ) {
                items(messages) { m ->
                    // Campos reais da API: from/to/senderName/senderAvatar/text
                    val mine = m.from == me?.id || m.userId == me?.id
                    val senderName = m.senderName ?: m.user
                    val senderAvatar = m.senderAvatar ?: m.avatarUrl ?: m.avatar
                    val body = m.text ?: m.message ?: ""
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
                    ) {
                        if (!mine) {
                            UserAvatarUrl2(senderAvatar, senderName, 28.dp)
                            Spacer(Modifier.width(6.dp))
                        }
                        Column(
                            Modifier
                                .widthIn(max = 280.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (mine) AccentPink else BgCard)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                        ) {
                            if (!mine) {
                                Text(
                                    senderName ?: "", color = AccentGold,
                                    fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.height(2.dp))
                            }
                            Text(
                                body, color = Color.White,
                                fontSize = 14.sp,
                            )
                        }
                    }
                }
            }
        }

        // Input
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                placeholder = { Text("Mensagem...", color = TextFaint, fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = BgCard,
                    unfocusedContainerColor = BgCard,
                ),
            )
            Spacer(Modifier.width(8.dp))
            FloatingActionButton(
                onClick = ::send,
                containerColor = AccentPink,
                contentColor = Color.White,
                modifier = Modifier.size(44.dp),
                shape = RoundedCornerShape(22.dp),
            ) {
                Icon(Icons.AutoMirrored.Filled.Send, "Enviar", modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun UserAvatarUrl2(url: String?, name: String?, size: androidx.compose.ui.unit.Dp) {
    com.livego.app.ui.components.UserAvatarUrl(url, name, size = size)
}
