package com.livego.app.ui.messages

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.Conversation
import com.livego.app.data.Streamer
import com.livego.app.data.User
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch

/**
 * Mensagens — equivalente ao MessagesScreen web: abas "Chat"/"Amigos",
 * fileira de streamers ao vivo, lista de conversas com preview e
 * ações de apagar/bloquear, e aba de amigos com pedidos pendentes.
 */
@Composable
fun MessagesScreen(
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenUser: (String) -> Unit = {},
    onOpenStream: (String) -> Unit = {},
) {
    var tab by remember { mutableStateOf(0) } // 0=Chat 1=Amigos
    var conversations by remember { mutableStateOf<List<Conversation>>(emptyList()) }
    var friends by remember { mutableStateOf<List<User>>(emptyList()) }
    var liveUsers by remember { mutableStateOf<List<Streamer>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var search by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<Conversation?>(null) }
    val scope = rememberCoroutineScope()
    val user by AuthStore.user.collectAsState()

    fun load() {
        scope.launch {
            loading = true
            try {
                val conv = ApiClient.api.getConversations()
                conversations = conv.conversations.ifEmpty { conv.data ?: conv.items ?: emptyList() }
                val f = ApiClient.api.getFollowing(user?.id ?: "")
                friends = f.users ?: f.data ?: f.items ?: emptyList()
                val live = ApiClient.api.getLiveStreamers("popular", isLive = true)
                liveUsers = live.data?.streams?.take(10) ?: emptyList()
            } catch (_: Exception) {
            } finally {
                loading = false
            }
        }
    }
    LaunchedEffect(Unit) { load() }

    val filteredConvs = conversations.filter {
        search.isBlank() ||
            (it.lastMessage ?: it.lastMessageText ?: "").contains(search, true) ||
            partnerName(it).contains(search, true)
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Mensagens", onBack)

        // Abas Chat / Amigos
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            TabButton("Chat", tab == 0) { tab = 0 }
            Spacer(Modifier.width(24.dp))
            TabButton("Amigos", tab == 1) { tab = 1 }
        }
        Spacer(Modifier.height(8.dp))

        if (tab == 0) {
            // Streamers ao vivo (fileira horizontal)
            if (liveUsers.isNotEmpty()) {
                LazyRow(
                    Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(liveUsers) { s ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(64.dp).clickable { onOpenStream(s.id) },
                        ) {
                            UserAvatarUrl(
                                s.avatarUrl ?: s.avatar, s.name,
                                size = 52.dp,
                                modifier = Modifier.border(2.dp, LiveRed, CircleShape),
                            )
                            Text(s.name, fontSize = 10.sp, color = TextPrimary,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }

            // Busca
            OutlinedTextField(
                value = search, onValueChange = { search = it },
                placeholder = { Text("Buscar conversas", color = TextFaint, fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = TextFaint) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = BgCard,
                    unfocusedContainerColor = BgCard,
                ),
            )
            Spacer(Modifier.height(8.dp))

            if (loading) LoadingBox(Modifier.fillMaxSize())
            else if (filteredConvs.isEmpty()) {
                EmptyState(Icons.Default.ChatBubble, "Nenhuma conversa ainda.")
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(filteredConvs, key = { it.id }) { c ->
                        val partner = partnerUser(c)
                        Row(
                            Modifier.fillMaxWidth().clickable {
                                val pid = partner?.id ?: c.otherUserId ?: c.userId ?: c.participantId ?: ""
                                if (pid.isNotEmpty()) onOpenChat(pid)
                            }.padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            UserAvatar(partner, size = 48.dp, online = c.isLive || c.partnerIsLive)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        partnerName(c), color = TextPrimary,
                                        fontSize = 15.sp, fontWeight = FontWeight.Bold,
                                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f),
                                    )
                                    if (c.isLive || c.partnerIsLive) {
                                        Spacer(Modifier.width(4.dp))
                                        LiveBadge()
                                    }
                                }
                                Text(
                                    c.lastMessage ?: c.lastMessageText ?: "",
                                    color = TextSecondary, fontSize = 13.sp,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                val unread = c.unreadCount.takeIf { it > 0 } ?: c.unread.takeIf { it > 0 }
                                if (unread != null && unread > 0) {
                                    Box(
                                        Modifier.size(20.dp).clip(CircleShape)
                                            .background(AccentPink),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("$unread", color = Color.White, fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold)
                                    }
                                }
                                Spacer(Modifier.height(4.dp))
                                IconButton(
                                    onClick = { deleteTarget = c },
                                    modifier = Modifier.size(24.dp),
                                ) {
                                    Icon(Icons.Default.Delete, null, tint = TextFaint,
                                        modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Hairline(Modifier.padding(start = 76.dp))
                    }
                }
            }
        } else {
            // Aba Amigos
            if (loading) LoadingBox(Modifier.fillMaxSize())
            else if (friends.isEmpty()) {
                EmptyState(Icons.Default.PersonAdd, "Nenhum amigo ainda.\nSiga pessoas para ver aqui.")
            } else {
                LazyColumn(Modifier.fillMaxSize()) {
                    items(friends) { f ->
                        Row(
                            Modifier.fillMaxWidth().clickable { onOpenUser(f.id) }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            UserAvatar(f, size = 48.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(f.name, color = TextPrimary, fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis)
                                Text("Nível ${f.level}", color = TextSecondary, fontSize = 12.sp)
                            }
                            if (f.isOnline == true) {
                                Box(Modifier.size(8.dp).clip(CircleShape).background(OnlineGreen))
                            }
                        }
                        Hairline(Modifier.padding(start = 76.dp))
                    }
                }
            }
        }
    }

    deleteTarget?.let { c ->
        ConfirmDialog(
            title = "Apagar conversa",
            message = "Deseja apagar esta conversa?",
            confirmText = "Apagar",
            destructive = true,
            onConfirm = {
                scope.launch {
                    try { ApiClient.api.deleteConversation(c.id) } catch (_: Exception) {}
                    load()
                }
            },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
private fun TabButton(label: String, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(vertical = 8.dp),
    ) {
        Text(
            label, fontSize = 15.sp,
            color = if (selected) TextPrimary else TextSecondary,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
        )
        Spacer(Modifier.height(4.dp))
        Box(
            Modifier.width(32.dp).height(3.dp).clip(RoundedCornerShape(2.dp))
                .background(if (selected) AccentPink else Color.Transparent),
        )
    }
}

private fun partnerUser(c: Conversation): User? =
    c.partner ?: c.otherUser ?: c.participant

private fun partnerName(c: Conversation): String =
    partnerUser(c)?.name ?: c.otherUser?.name ?: "Usuário"
