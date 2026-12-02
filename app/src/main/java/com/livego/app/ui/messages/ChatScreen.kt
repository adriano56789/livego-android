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
                val res = ApiClient.api.getDirectMessages(partnerId)
                messages = (res.messages.ifEmpty { res.data ?: emptyList() })
                    .sortedBy { it.timestamp?.toString() ?: "" }
                if (scrollToEnd) {
                    if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
                }
                ApiClient.api.markMessagesRead(mapOf("userId" to partnerId))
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

    // Tenta resolver o parceiro via busca
    LaunchedEffect(partnerId) {
        try {
            val res = ApiClient.api.searchUsersByName(partnerId)
            partner = (res.users.ifEmpty { res.data ?: res.items ?: emptyList() })
                .firstOrNull { it.id == partnerId }
        } catch (_: Exception) {}
    }

    fun send() {
        val text = input.trim()
        if (text.isEmpty()) return
        input = ""
        scope.launch {
            try {
                ApiClient.api.sendDirectMessage(
                    partnerId,
                    mapOf("text" to text, "message" to text, "senderId" to (me?.id ?: "")),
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
                    val mine = m.userId == me?.id || m.user == me?.name
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = if (mine) Arrangement.End else Arrangement.Start,
                    ) {
                        if (!mine) {
                            UserAvatarUrl2(m.avatar ?: m.avatarUrl, m.user, 28.dp)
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
                                    m.user ?: "", color = AccentGold,
                                    fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                )
                                Spacer(Modifier.height(2.dp))
                            }
                            Text(
                                m.message ?: m.text ?: "", color = Color.White,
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
