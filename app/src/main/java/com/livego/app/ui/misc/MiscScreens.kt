package com.livego.app.ui.misc

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import com.livego.app.data.User
import com.livego.app.ui.components.*
import com.livego.app.ui.profile.subs.fieldColors
import com.livego.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ══════════════════════════════════════════════════════════════════
// Busca (SearchScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun SearchScreen(
    onBack: () -> Unit,
    onOpenUser: (String) -> Unit = {},
) {
    var query by remember { mutableStateOf("") }
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var followingIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var followOverrides by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var pendingFollows by remember { mutableStateOf<Set<String>>(emptySet()) }
    val user by AuthStore.user.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(user?.id) {
        val userId = user?.id ?: return@LaunchedEffect
        try {
            followingIds = ApiClient.api.getFollowing(userId).map { it.id }.toSet()
        } catch (_: Exception) {
            error = trRaw("Não foi possível carregar quem você segue.")
        }
    }

    LaunchedEffect(query) {
        val searchTerm = query.trim()
        if (searchTerm.isEmpty()) {
            users = emptyList()
            searching = false
            error = null
            return@LaunchedEffect
        }
        delay(300)
        searching = true
        error = null
        try {
            val res = ApiClient.api.searchUsersByName(searchTerm, 20)
            users = res.users
        } catch (_: Exception) {
            users = emptyList()
            error = trRaw("Não foi possível buscar usuários.")
        } finally {
            searching = false
        }
    }

    fun toggleFollow(target: User) {
        if (target.id.isBlank() || target.id in pendingFollows) return
        val previous = followOverrides[target.id] ?: (target.isFollowed ?: (target.id in followingIds))
        pendingFollows = pendingFollows + target.id
        scope.launch {
            try {
                val response = ApiClient.api.toggleFollowById(target.id)
                check(response["success"] == true) {
                    response["error"]?.toString() ?: trRaw("Não foi possível atualizar o seguimento.")
                }
                val following = response["isFollowing"] as? Boolean
                    ?: response["following"] as? Boolean
                    ?: throw IllegalStateException("A API não informou o novo estado de seguimento.")
                followOverrides = followOverrides + (target.id to following)
                followingIds = if (following) followingIds + target.id else followingIds - target.id
            } catch (e: Exception) {
                error = e.message ?: trRaw("Não foi possível atualizar o seguimento.")
            } finally {
                pendingFollows = pendingFollows - target.id
            }
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                placeholder = { Text(trRaw("Buscar streamers e amigos..."), color = TextFaint, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = TextFaint) },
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
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, trRaw("Voltar"), tint = TextPrimary)
            }
        }

        error?.let { Text(it, color = DangerRed, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) }
        when {
            searching -> LoadingBox(Modifier.fillMaxSize())
            query.isBlank() -> Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(Icons.Default.Search, null, tint = Color(0xFFA855F7), modifier = Modifier.size(72.dp))
                Spacer(Modifier.height(20.dp))
                Text(trRaw("Pesquise por"), color = TextSecondary, fontSize = 18.sp)
                Text(trRaw("streamers e amigos"), color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Black)
            }
            error != null -> Unit
            users.isEmpty() -> Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(trRaw("Nenhum usuário encontrado."), color = TextSecondary, fontSize = 14.sp)
                Text(trRaw("Tente outra busca."), color = TextMuted, fontSize = 12.sp)
            }
            else -> LazyColumn(Modifier.fillMaxSize()) {
                items(users, key = { it.id }) { result ->
                    val isSelf = result.id == user?.id
                    val isFollowed = followOverrides[result.id]
                        ?: (result.isFollowed ?: (result.id in followingIds))
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpenUser(result.id) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatar(result, size = 56.dp)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    result.name, color = TextPrimary, fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold, maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (result.isFriend == true) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.Default.PersonAdd, null, tint = OnlineGreen, modifier = Modifier.size(14.dp))
                                }
                            }
                            Text(trRaw("ID: ${result.id}"), color = TextSecondary, fontSize = 13.sp)
                        }
                        if (!isSelf) {
                            TextButton(
                                onClick = { toggleFollow(result) },
                                enabled = result.id !in pendingFollows,
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = if (isFollowed) OnlineGreen else Color(0xFFA855F7),
                                ),
                            ) {
                                Text(
                                    when {
                                        result.id in pendingFollows -> "..."
                                        isFollowed -> trRaw("Seguindo")
                                        else -> trRaw("Seguir")
                                    },
                                    fontWeight = FontWeight.SemiBold,
                                )
                            }
                        }
                    }
                    Hairline()
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Pedidos de amizade (FriendRequestsScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun FriendRequestsScreen(
    onBack: () -> Unit,
    onOpenUser: (String) -> Unit = {},
) {
    var requests by remember { mutableStateOf<List<User>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var pendingFollows by remember { mutableStateOf<Set<String>>(emptySet()) }
    val scope = rememberCoroutineScope()
    val user by AuthStore.user.collectAsState()

    LaunchedEffect(user?.id) {
        val userId = user?.id
        if (userId.isNullOrBlank()) {
            error = trRaw("Faça login para ver seus pedidos de amizade.")
            loading = false
            return@LaunchedEffect
        }
        loading = true
        error = null
        try {
            val followers = ApiClient.api.getFollowers(userId)
            val followingIds = ApiClient.api.getFollowing(userId).map { it.id }.toSet()
            requests = followers.filter { it.id.isNotBlank() && it.id !in followingIds }
        } catch (e: Exception) {
            error = e.message ?: trRaw("Não foi possível carregar os pedidos de amizade.")
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Pedido de amizade"), onBack)
        error?.let {
            Text(it, color = DangerRed, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        }
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (requests.isEmpty()) {
            EmptyState(Icons.Default.PersonAdd, trRaw("Nenhum pedido de amizade recebido."))
        } else {
            LazyColumn {
                items(requests, key = { it.id }) { u ->
                    Row(
                        Modifier.fillMaxWidth()
                            .clickable { onOpenUser(u.id) }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatar(u, size = 56.dp)
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(u.name, color = TextPrimary, fontSize = 15.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (u.age != null && u.gender != null) {
                                    Text(
                                        "${if (u.gender == "male") "♂" else "♀"} ${u.age}",
                                        color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clip(RoundedCornerShape(6.dp))
                                            .background(if (u.gender == "male") Color(0xFF3B82F6) else Color(0xFFEC4899))
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                                Text(trRaw("Lvl. ${u.level}"), color = TextSecondary, fontSize = 11.sp)
                            }
                        }
                        TextButton(
                            enabled = u.id !in pendingFollows,
                            onClick = {
                                pendingFollows = pendingFollows + u.id
                            scope.launch {
                                try {
                                    val response = ApiClient.api.toggleFollowById(u.id)
                                    check(response["success"] == true && response["isFollowing"] == true) {
                                        response["error"]?.toString() ?: trRaw("Não foi possível seguir este usuário.")
                                    }
                                    requests = requests.filterNot { it.id == u.id }
                                } catch (e: Exception) {
                                    error = e.message ?: trRaw("Não foi possível seguir este usuário.")
                                } finally {
                                    pendingFollows = pendingFollows - u.id
                                }
                            }
                        },
                        ) {
                            Text(
                                if (u.id in pendingFollows) "..." else trRaw("Seguir"),
                                color = Color(0xFFA855F7), fontWeight = FontWeight.SemiBold,
                            )
                        }
                    }
                    Hairline()
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Histórico de lives (LiveHistoryScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun LiveHistoryScreen(onBack: () -> Unit) {
    var items by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val me by AuthStore.user.collectAsState()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val res = ApiClient.api.getLiveHistory(me?.id ?: "")
                @Suppress("UNCHECKED_CAST")
                items = (res["history"] as? List<Map<String, Any?>>)
                    ?: (res["streams"] as? List<Map<String, Any?>>)
                    ?: (res["data"] as? List<Map<String, Any?>>)
                    ?: emptyList()
            } catch (_: Exception) {}
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Histórico de Lives"), onBack)
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (items.isEmpty()) EmptyState(Icons.Default.Search, trRaw("Nenhuma live anterior."))
        else LazyColumn(Modifier.padding(horizontal = 16.dp)) {
            items(items) { s ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .background(BgCard).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UserAvatarUrl(
                        s["avatarUrl"] as? String ?: s["avatar"] as? String,
                        s["name"] as? String, size = 44.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text((s["name"] ?: "Live") as String, color = TextPrimary,
                            fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(
                            trRaw("${s["date"] ?: s["endedAt"] ?: ""} • ${(s["viewers"] ?: s["viewerCount"] ?: 0)} viewers"),
                            color = TextMuted, fontSize = 11.sp,
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Resumo do fim da live (EndStreamSummaryScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun EndStreamSummaryScreen(
    streamTitle: String,
    viewers: Int,
    likes: Int,
    duration: String,
    onClose: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize().background(BgDark).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🏁", fontSize = 48.sp)
        Spacer(Modifier.height(16.dp))
        Text(trRaw("Live encerrada!"), color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text(streamTitle, color = TextSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(32.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            SummaryStat("👁", "$viewers", trRaw("Viewers"))
            SummaryStat("❤️", "$likes", trRaw("Curtidas"))
            SummaryStat("⏱", duration, trRaw("Duração"))
        }
        Spacer(Modifier.height(40.dp))
        Button(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
        ) { Text(trRaw("Fechar"), color = Color.White, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun SummaryStat(icon: String, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(icon, fontSize = 24.sp)
        Spacer(Modifier.height(4.dp))
        Text(value, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Black)
        Text(label, color = TextMuted, fontSize = 11.sp)
    }
}

// ══════════════════════════════════════════════════════════════════
// Verificação de idade (AgeVerifyScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun AgeVerifyScreen(onVerified: () -> Unit, onBack: () -> Unit = {}) {
    var day by remember { mutableStateOf("") }
    var month by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(BgDark).padding(24.dp)) {
        Text(trRaw("Verificação de idade"), color = TextPrimary, fontSize = 22.sp,
            fontWeight = FontWeight.Black)
        Spacer(Modifier.height(8.dp))
        Text(trRaw("Confirme que você tem 18 anos ou mais para continuar."),
            color = TextSecondary, fontSize = 13.sp)
        Spacer(Modifier.height(32.dp))

        Text(trRaw("Data de nascimento"), color = TextMuted, fontSize = 12.sp,
            fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = day, onValueChange = { day = it.take(2) },
                placeholder = { Text(trRaw("DD")) }, singleLine = true,
                modifier = Modifier.weight(1f), colors = fieldColors())
            OutlinedTextField(value = month, onValueChange = { month = it.take(2) },
                placeholder = { Text(trRaw("MM")) }, singleLine = true,
                modifier = Modifier.weight(1f), colors = fieldColors())
            OutlinedTextField(value = year, onValueChange = { year = it.take(4) },
                placeholder = { Text(trRaw("AAAA")) }, singleLine = true,
                modifier = Modifier.weight(1.4f), colors = fieldColors())
        }
        error?.let {
            Text(it, color = DangerRed, fontSize = 12.sp, modifier = Modifier.padding(top = 8.dp))
        }
        Spacer(Modifier.height(32.dp))
        Button(
            onClick = {
                val d = day.toIntOrNull(); val m = month.toIntOrNull(); val y = year.toIntOrNull()
                if (d == null || m == null || y == null) {
                    error = trRaw("Preencha a data completa"); return@Button
                }
                val age = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) - y
                if (age < 18) {
                    error = trRaw("Você precisa ter 18 anos ou mais"); return@Button
                }
                loading = true
                scope.launch {
                    try {
                        ApiClient.api.updateUser(AuthStore.currentUser?.id ?: "", mapOf(
                            "birthDate" to "%04d-%02d-%02d".format(y, m, d),
                            "ageVerified" to true,
                        ))
                        onVerified()
                    } catch (_: Exception) {
                        error = trRaw("Erro ao verificar")
                        loading = false
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
        ) {
            Text(if (loading) trRaw("Verificando...") else trRaw("Confirmar"), color = Color.White,
                fontWeight = FontWeight.Bold)
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Central de notificações (NotificationCenter web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun NotificationCenter(onBack: () -> Unit) {
    var items by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                val res = ApiClient.api.getNotifications()
                @Suppress("UNCHECKED_CAST")
                items = (res["notifications"] as? List<Map<String, Any?>>)
                    ?: (res["data"] as? List<Map<String, Any?>>)
                    ?: emptyList()
            } catch (_: Exception) {}
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Notificações"), onBack)
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (items.isEmpty()) EmptyState(Icons.Default.Check, trRaw("Nenhuma notificação."))
        else LazyColumn(Modifier.padding(horizontal = 16.dp)) {
            items(items) { n ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .background(BgCard).padding(14.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text("🔔", fontSize = 20.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            (n["title"] ?: trRaw("Notificação")) as String,
                            color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        )
                        Text(
                            (n["body"] ?: n["message"] ?: "") as String,
                            color = TextSecondary, fontSize = 12.sp,
                        )
                        Text(
                            (n["createdAt"] ?: "") as String,
                            color = TextMuted, fontSize = 10.sp,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}
