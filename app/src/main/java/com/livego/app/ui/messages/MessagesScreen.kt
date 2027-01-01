package com.livego.app.ui.messages

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.Conversation
import com.livego.app.data.Streamer
import com.livego.app.data.User
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.supervisorScope

/**
 * Mensagens — equivalente ao MessagesScreen web:
 * header com abas "Mensagens"/"Amigos" (underline branca), fileira de
 * streamers AO VIVO com anel rosa/roxo, resumo de pedido de amizade,
 * itens de conversa (avatar 54dp + badges idade/nível + não-lidas),
 * aba de amigos e modal de apagar histórico via long-press.
 */
private val MsgBg = Color(0xFF111111)
private val MsgDivider = Color(0xFF1C1C1E)

@Composable
fun MessagesScreen(
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit,
    onOpenUser: (String) -> Unit = {},
    onOpenStream: (String) -> Unit = {},
    onOpenFriendRequests: () -> Unit = {},
    bottomBar: (@Composable () -> Unit)? = null,
) {
    var tab by remember { mutableStateOf(0) } // 0=Mensagens 1=Amigos
    var conversations by remember { mutableStateOf<List<Conversation>>(emptyList()) }
    var friends by remember { mutableStateOf<List<User>>(emptyList()) }
    var followingUsers by remember { mutableStateOf<List<User>>(emptyList()) }
    var fans by remember { mutableStateOf<List<User>>(emptyList()) }
    var liveUsers by remember { mutableStateOf<List<Streamer>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf<String?>(null) }
    var deleteTarget by remember { mutableStateOf<Conversation?>(null) }
    var deleting by remember { mutableStateOf(false) }
    var deleteError by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val user by AuthStore.user.collectAsState()

    suspend fun <T> request(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    suspend fun load() {
        loading = true
        loadError = null
        val userId = user?.id
        if (userId.isNullOrBlank()) {
            loadError = "Não foi possível identificar sua conta."
            loading = false
            return
        }

        val (conversationsResult, friendsResult, followingResult) = supervisorScope {
            val conversationsRequest = async { request { ApiClient.api.getUserMessages(userId) } }
            val friendsRequest = async { request { ApiClient.api.getFriends(userId) } }
            val followingRequest = async { request { ApiClient.api.getFollowing(userId) } }
            Triple(conversationsRequest.await(), friendsRequest.await(), followingRequest.await())
        }

        val errors = mutableListOf<String>()
        conversationsResult
            .onSuccess { conversations = it }
            .onFailure { errors += it.message ?: trRaw("Não foi possível carregar o histórico de mensagens.") }
        friendsResult
            .onSuccess { friends = it }
            .onFailure { errors += it.message ?: trRaw("Não foi possível carregar seus amigos.") }
        followingResult
            .onSuccess { followingUsers = it }
            .onFailure { errors += it.message ?: trRaw("Não foi possível carregar quem você segue.") }
        loadError = errors.firstOrNull()
        loading = false

        val (fansResult, liveResult) = supervisorScope {
            val fansRequest = async { request { ApiClient.api.getFollowers(userId) } }
            val liveRequest = async {
                request {
                    ApiClient.api.getLiveStreamers("popular", isLive = true)
                        .data?.streams?.take(15) ?: emptyList()
                }
            }
            Pair(fansRequest.await(), liveRequest.await())
        }

        fansResult
            .onSuccess { fans = it }
            .onFailure { if (loadError == null) loadError = it.message ?: trRaw("Não foi possível carregar seus fãs.") }
        liveResult
            .onSuccess { liveUsers = it }
            .onFailure {
                if (loadError == null) {
                    loadError = it.message ?: trRaw("Não foi possível carregar as transmissões ao vivo.")
                }
            }
    }
    LaunchedEffect(user?.id) { load() }

    val followingIds = followingUsers.mapNotNull { it.id }.toSet()
    val incomingRequests = fans.filter { it.id.isNotEmpty() && it.id !in followingIds }

    Column(Modifier.fillMaxSize().background(MsgBg)) {
        // ===== Botão voltar =====
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack, trRaw("Voltar"),
                    tint = TextPrimary,
                )
            }
        }

        // ===== Header com abas =====
        Column(Modifier.fillMaxWidth().border(width = 0.5.dp, color = Color(0x802C2C2E))) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                MsgTab(trRaw("Mensagens"), tab == 0, Modifier.weight(1f)) { tab = 0 }
                MsgTab(trRaw("Amigos"), tab == 1, Modifier.weight(1f)) { tab = 1 }
            }
        }

        loadError?.let {
            Text(it, color = DangerRed, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
        }

        // ===== Conteúdo =====
        Box(Modifier.weight(1f)) {
            when (tab) {
                0 -> MessagesTab(
                    conversations = conversations,
                    friends = friends,
                    liveUsers = liveUsers,
                    incomingRequests = incomingRequests,
                    loading = loading,
                    onOpenChat = { c ->
                        val p = partnerUser(c)
                        val pid = p?.id ?: c.otherUserId ?: c.userId ?: c.participantId ?: ""
                        if (pid.isNotEmpty()) onOpenChat(pid)
                    },
                    onOpenFriendChat = { friend -> onOpenChat(friend.id) },
                    onViewProfile = { u -> onOpenUser(u.id) },
                    onOpenStream = { s -> onOpenStream(s.id) },
                    onOpenFriendRequests = onOpenFriendRequests,
                    onLongPress = { deleteTarget = it },
                )
                else -> FriendsTab(
                    friends = friends,
                    liveUsers = liveUsers,
                    loading = loading,
                    onStartChat = { f -> onOpenChat(f.id) },
                    onViewProfile = { f -> onOpenUser(f.id) },
                    onOpenStream = { s -> onOpenStream(s.id) },
                )
            }
        }

        // Bottom nav (FooterNav.tsx — visível na aba /messages do web)
        bottomBar?.invoke()
    }

    // ===== Modal: apagar histórico (long-press) =====
    deleteTarget?.let { c ->
        val partner = partnerUser(c)
        Box(
            Modifier.fillMaxSize().background(Color(0x66000000))
                .clickable(enabled = !deleting) { deleteTarget = null },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                Modifier.fillMaxWidth().padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassBg)
                    .clickable(enabled = false) {}
                    .padding(20.dp),
            ) {
                Text(trRaw("Apagar conversa?"), color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Text(
                    trRaw("Todo o histórico de mensagens com ${partner?.name ?: trRaw("este usuário")} será apagado permanentemente."),
                    color = Color(0xFFA0A0A5), fontSize = 14.sp, lineHeight = 20.sp,
                )
                deleteError?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = DangerRed, fontSize = 12.sp)
                }
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { deleteTarget = null; deleteError = null },
                        enabled = !deleting,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0x0FFFFFFF)),
                    ) { Text(trRaw("Cancelar"), color = Color(0xFFE4E4E7), fontSize = 14.sp) }
                    Button(
                        onClick = {
                            val me = user?.id
                            val partnerId = partner?.id ?: c.otherUserId ?: c.userId ?: c.participantId
                            if (me != null && partnerId != null && !deleting) {
                                deleting = true
                                deleteError = null
                                scope.launch {
                                    try {
                                        val response = ApiClient.api.deleteUserMessage(me, partnerId, me)
                                        check(response["success"] == true) {
                                            response["error"]?.toString() ?: trRaw("Não foi possível apagar a conversa.")
                                        }
                                        conversations = conversations.filter { it.id != c.id }
                                        deleteTarget = null
                                    } catch (e: Exception) {
                                        deleteError = e.message ?: trRaw("Não foi possível apagar a conversa.")
                                    } finally {
                                        deleting = false
                                    }
                                }
                            } else if (partnerId.isNullOrBlank()) {
                                deleteError = trRaw("Não foi possível identificar esta conversa.")
                            }
                        },
                        enabled = !deleting,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    ) { Text(if (deleting) trRaw("Apagando...") else trRaw("Apagar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) }
                }
            }
        }
    }
}

@Composable
private fun MsgTab(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clickable(onClick = onClick)
            .padding(top = 14.dp, bottom = 0.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else Color(0xFFA0A0A5),
        )
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier.fillMaxWidth().height(2.dp)
                .background(if (selected) Color.White else Color.Transparent),
        )
    }
}

// ===== Aba Mensagens =====

@Composable
private fun MessagesTab(
    conversations: List<Conversation>,
    friends: List<User>,
    liveUsers: List<Streamer>,
    incomingRequests: List<User>,
    loading: Boolean,
    onOpenChat: (Conversation) -> Unit,
    onOpenFriendChat: (User) -> Unit,
    onViewProfile: (User) -> Unit,
    onOpenStream: (Streamer) -> Unit,
    onOpenFriendRequests: () -> Unit,
    onLongPress: (Conversation) -> Unit,
) {
    LazyColumn(Modifier.fillMaxSize()) {
        // Streamers ao vivo — anel gradiente rosa/roxo + badge AO VIVO
        if (liveUsers.isNotEmpty()) {
            item {
                LazyRow(
                    Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 16.dp)
                        .padding(horizontal = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(liveUsers) { s ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.width(56.dp)
                                .clickable { onOpenStream(s) },
                        ) {
                            Box {
                                Box(
                                    Modifier.size(56.dp).clip(CircleShape)
                                        .background(
                                            Brush.sweepGradient(
                                                listOf(
                                                    Color(0xFFEA125E), Color(0xFFF43F5E),
                                                    Color(0xFFA855F7), Color(0xFFEA125E),
                                                )
                                            )
                                        )
                                        .padding(2.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    AvatarImage(
                                        s.avatar ?: s.avatarUrl, s.name,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape)
                                            .border(2.dp, MsgBg, CircleShape),
                                    )
                                }
                                Box(
                                    Modifier.align(Alignment.TopCenter).offset(y = (-4).dp)
                                        .clip(RoundedCornerShape(999.dp))
                                        .background(Brush.horizontalGradient(listOf(Color(0xFFFF007A), Color(0xFFE11D48))))
                                        .padding(horizontal = 6.dp, vertical = 1.dp),
                                ) {
                                    Text(trRaw("AO VIVO"), color = Color.White, fontSize = 8.sp,
                                        fontWeight = FontWeight.ExtraBold)
                                }
                            }
                            Text(
                                s.name.ifBlank { "Host" }, color = Color.White, fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 8.dp).width(56.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }

        // Pedido de amizade
        if (incomingRequests.isNotEmpty()) {
            item {
                Row(
                    Modifier.fillMaxWidth().clickable(onClick = onOpenFriendRequests)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(54.dp).clip(CircleShape).background(Color(0xFF3B82F6)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("👥", fontSize = 24.sp)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(trRaw("Pedido de amizade"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            incomingRequests.lastOrNull()?.let { trRaw("@${it.name} te seguiu — siga de volta para virarem amigos.") }
                                ?: trRaw("Veja seus pedidos de amizade."),
                            color = Color(0xFF9CA3AF), fontSize = 14.sp, maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Hairline()
            }
        }

        if (loading) {
            item { LoadingBox(Modifier.fillMaxWidth().height(300.dp)) }
        } else if (conversations.isEmpty() && friends.isNotEmpty()) {
            item {
                Text(
                    trRaw("Comece uma nova conversa"),
                    color = Color(0xFF9CA3AF), fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth().background(Color(0x80000000))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
            }
            items(friends) { f ->
                val liveStream = liveUsers.firstOrNull { it.hostId == f.id }
                FriendItem(
                    friend = f,
                    liveStream = liveStream,
                    onViewProfile = { onViewProfile(f) },
                    onOpenChat = { onOpenFriendChat(f) },
                    onOpenLive = { liveStream?.let(onOpenStream) },
                )
            }
        } else {
            items(conversations, key = { it.id }) { c ->
                val friend = partnerUser(c)
                val liveStream = liveUsers.firstOrNull {
                    it.hostId == friend?.id || it.id == friend?.currentStreamId
                }
                ConversationItem(
                    c,
                    onClick = { onOpenChat(c) },
                    onViewProfile = { p -> onViewProfile(p) },
                    liveStream = liveStream,
                    onOpenLive = { liveStream?.let(onOpenStream) },
                    onLongPress = { onLongPress(c) },
                )
            }
        }

        if (!loading && conversations.isEmpty() && incomingRequests.isEmpty() && friends.isEmpty()) {
            item {
                Column(
                    Modifier.fillMaxWidth().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(trRaw("Nenhum item aqui."), color = Color(0xFF6B7280), fontSize = 15.sp)
                    Text(trRaw("Comece a conversar com pessoas!"), color = Color(0xFF6B7280), fontSize = 13.sp)
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
private fun ConversationItem(
    c: Conversation,
    onClick: () -> Unit,
    onViewProfile: (User) -> Unit,
    liveStream: Streamer?,
    onOpenLive: (String) -> Unit,
    onLongPress: () -> Unit,
) {
    val friend = partnerUser(c)
    Row(
        Modifier.fillMaxWidth()
            .combinedClickable(onClick = onClick, onLongClick = onLongPress)
            .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 14.dp),
    ) {
        // Avatar 54dp com border
        Box(Modifier.padding(bottom = 12.dp)) {
            Box(Modifier.clickable { friend?.let(onViewProfile) }) {
                AvatarImage(
                    friend?.avatar ?: friend?.avatarUrl, friend?.name ?: "U",
                    modifier = Modifier.size(54.dp).clip(CircleShape)
                        .border(1.dp, Color(0xFF4B5563), CircleShape),
                )
            }
            if (liveStream != null) {
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(x = 2.dp, y = 2.dp)
                        .size(15.dp).clip(CircleShape).background(OnlineGreen)
                        .border(2.dp, MsgBg, CircleShape)
                        .clickable { onOpenLive(liveStream.id) },
                ) {
                    Text("●", color = Color.White, fontSize = 6.sp,
                        modifier = Modifier.align(Alignment.Center))
                }
            } else if (friend?.isOnline == true) {
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(x = 2.dp, y = 2.dp)
                        .size(13.dp).clip(CircleShape).background(Color(0xFF4CAF50))
                        .border(2.5.dp, MsgBg, CircleShape),
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Row(
                    Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        friend?.name ?: "—", color = Color.White, fontSize = 15.5.sp,
                        fontWeight = FontWeight.SemiBold, maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 130.dp),
                    )
                    if (friend != null) {
                        Spacer(Modifier.width(6.dp))
                        MsgAgeBadge(friend)
                        Spacer(Modifier.width(4.dp))
                        MsgLevelBadge(friend.level)
                    }
                }
                Text(
                    formatConvoTime(c.lastMessageAt ?: c.timestamp ?: c.updatedAt),
                    color = Color(0xFFA0A0A5), fontSize = 12.sp,
                    modifier = Modifier.padding(start = 8.dp),
                )
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    c.lastMessage ?: c.lastMessageText ?: trRaw("Nenhuma mensagem ainda"),
                    color = Color(0xFFA0A0A5), fontSize = 14.sp, maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                val unread = c.unreadCount.takeIf { it > 0 } ?: c.unread.takeIf { it > 0 } ?: 0
                if (unread > 0) {
                    Box(
                        Modifier.sizeIn(minWidth = 18.dp, minHeight = 18.dp)
                            .clip(RoundedCornerShape(999.dp)).background(Color(0xFFEF4444))
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("$unread", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
    Hairline(Modifier.padding(start = 84.dp))
}

@Composable
private fun FriendItem(
    friend: User,
    liveStream: Streamer?,
    onViewProfile: () -> Unit,
    onOpenChat: () -> Unit,
    onOpenLive: (String) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onOpenChat)
            .padding(start = 16.dp, end = 12.dp, top = 12.dp, bottom = 14.dp),
    ) {
        Box(Modifier.padding(bottom = 12.dp)) {
            Box(Modifier.clickable { onViewProfile() }) {
                AvatarImage(
                    friend.avatar ?: friend.avatarUrl, friend.name,
                    modifier = Modifier.size(54.dp).clip(CircleShape)
                        .border(1.dp, Color(0xFF4B5563), CircleShape),
                )
            }
            if (liveStream != null) {
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(x = 2.dp, y = 2.dp)
                        .size(15.dp).clip(CircleShape).background(OnlineGreen)
                        .border(2.dp, MsgBg, CircleShape)
                        .clickable { onOpenLive(liveStream.id) },
                ) {
                    Text("●", color = Color.White, fontSize = 6.sp,
                        modifier = Modifier.align(Alignment.Center))
                }
            } else if (friend.isOnline == true) {
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(x = 2.dp, y = 2.dp)
                        .size(13.dp).clip(CircleShape).background(Color(0xFF4CAF50))
                        .border(2.5.dp, MsgBg, CircleShape),
                )
            }
        }
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    friend.name.ifBlank { "—" }, color = Color.White, fontSize = 15.5.sp,
                    fontWeight = FontWeight.SemiBold, maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.widthIn(max = 130.dp),
                )
                Spacer(Modifier.width(6.dp))
                MsgAgeBadge(friend)
                Spacer(Modifier.width(4.dp))
                MsgLevelBadge(friend.level)
            }
            Spacer(Modifier.height(4.dp))
            Text(trRaw("ID: ${friend.id}"), color = Color(0xFFA0A0A5), fontSize = 14.sp, maxLines = 1,
                overflow = TextOverflow.Ellipsis)
        }
    }
    Hairline(Modifier.padding(start = 84.dp))
}

// ===== Aba Amigos =====

@Composable
private fun FriendsTab(
    friends: List<User>,
    liveUsers: List<Streamer>,
    loading: Boolean,
    onStartChat: (User) -> Unit,
    onViewProfile: (User) -> Unit,
    onOpenStream: (Streamer) -> Unit,
) {
    if (loading) {
        LoadingBox(Modifier.fillMaxSize())
    } else if (friends.isEmpty()) {
        Column(
            Modifier.fillMaxSize().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Icon(Icons.Default.PersonAdd, null, tint = Color(0xFF6B7280), modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(12.dp))
            Text(trRaw("Nenhum amigo ainda."), color = Color(0xFF6B7280), fontSize = 15.sp)
            Text(trRaw("Siga pessoas para ver aqui."), color = Color(0xFF6B7280), fontSize = 13.sp)
        }
    } else {
        LazyColumn(Modifier.fillMaxSize()) {
            items(friends) { f ->
                val liveStream = liveUsers.firstOrNull { it.hostId == f.id }
                FriendItem(
                    friend = f,
                    liveStream = liveStream,
                    onViewProfile = { onViewProfile(f) },
                    onOpenChat = { onStartChat(f) },
                    onOpenLive = { id -> liveStream?.takeIf { it.id == id }?.let(onOpenStream) },
                )
            }
        }
    }
}

// ===== Badges (estilo MessagesScreen web) =====

@Composable
private fun MsgAgeBadge(user: User) {
    val isMale = user.gender == "male"
    Box(
        Modifier.height(18.dp).clip(RoundedCornerShape(999.dp))
            .background(if (isMale) Color(0xFF3B82F6) else Color(0xFFEC4899))
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text("${user.age ?: 22}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun MsgLevelBadge(level: Int?) {
    val l = level ?: 1
    val (bg, border) = when {
        l >= 41 -> Color(0xFF0284C7) to Color.White
        l >= 31 -> Color(0xFF7C3AED) to Color(0xFFD8B4FE)
        l >= 21 -> Color(0xFFCA8A04) to Color(0xFFFEF08A)
        l >= 11 -> Color(0xFFB45309) to Color(0xFFFED7AA)
        else -> Color.White to Color.White
    }
    val textColor = if (l >= 11) Color.White else Color(0xFF111827)
    Row(
        Modifier.height(16.dp).clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(999.dp))
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("★", color = textColor, fontSize = 8.sp)
        Spacer(Modifier.width(2.dp))
        Text(trRaw("Lvl. $l"), color = textColor, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun AvatarImage(url: String?, name: String?, modifier: Modifier = Modifier) {
    if (!url.isNullOrBlank()) {
        Image(
            painter = rememberAsyncImagePainter(url),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier,
        )
    } else {
        Box(modifier.background(BgCard), contentAlignment = Alignment.Center) {
            Text(name?.take(1)?.uppercase() ?: "?", color = TextPrimary, fontSize = 18.sp,
                fontWeight = FontWeight.Bold)
        }
    }
}

private fun partnerUser(c: Conversation): User? =
    c.friend ?: c.partner ?: c.otherUser ?: c.participant

private fun formatConvoTime(value: Any?): String {
    // Converte timestamp ISO/ms para "HH:mm" (hoje) ou "dd/MM"
    val s = value?.toString() ?: return ""
    return try {
        val ms = when (value) {
            is Number -> value.toLong()
            else -> {
                val iso = if (s.contains('T')) s else s.replace(' ', 'T')
                val withZone = if (iso.contains('Z') || iso.substringAfter('T').any { it == '+' || it == '-' }) iso else "${iso}Z"
                java.time.Instant.parse(withZone.take(25)).toEpochMilli()
            }
        }
        val cal = java.util.Calendar.getInstance().apply { time = java.util.Date(ms) }
        val today = java.util.Calendar.getInstance()
        if (cal.get(java.util.Calendar.YEAR) == today.get(java.util.Calendar.YEAR) &&
            cal.get(java.util.Calendar.DAY_OF_YEAR) == today.get(java.util.Calendar.DAY_OF_YEAR)) {
            "%02d:%02d".format(cal.get(java.util.Calendar.HOUR_OF_DAY), cal.get(java.util.Calendar.MINUTE))
        } else {
            java.text.SimpleDateFormat("dd/MM", java.util.Locale.getDefault())
                .format(java.util.Date(ms))
        }
    } catch (_: Exception) {
        s.take(16)
    }
}
