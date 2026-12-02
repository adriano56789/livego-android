package com.livego.app.ui.misc

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.livego.app.data.Streamer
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
    onOpenStream: (String) -> Unit = {},
) {
    var query by remember { mutableStateOf("") }
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var streams by remember { mutableStateOf<List<Streamer>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(query) {
        if (query.length < 2) { users = emptyList(); streams = emptyList(); return@LaunchedEffect }
        delay(400)
        searching = true
        scope.launch {
            try {
                val res = ApiClient.api.searchUsersByName(query)
                users = res.users.ifEmpty { res.data ?: res.items ?: emptyList() }
                val live = ApiClient.api.getLiveStreamers("popular", isLive = true)
                streams = (live.data?.streams ?: emptyList()).filter {
                    it.name.contains(query, true) || (it.title ?: "").contains(query, true)
                }
            } catch (_: Exception) {}
            searching = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = query, onValueChange = { query = it },
                placeholder = { Text("Buscar pessoas e lives...", color = TextFaint, fontSize = 14.sp) },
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
                Icon(Icons.Default.Close, "Fechar", tint = TextPrimary)
            }
        }

        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            if (streams.isNotEmpty()) {
                item {
                    Text("Lives", color = TextMuted, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
                }
                items(streams) { s ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpenStream(s.id) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatarUrl(s.avatarUrl ?: s.avatar, s.name, size = 44.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(s.name, color = TextPrimary, fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                            Text(s.title ?: "", color = TextSecondary, fontSize = 12.sp,
                                maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        LiveBadge()
                    }
                }
            }
            if (users.isNotEmpty()) {
                item {
                    Text("Pessoas", color = TextMuted, fontSize = 12.sp,
                        fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 8.dp))
                }
                items(users) { u ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpenUser(u.id) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatar(u, size = 44.dp, online = u.isOnline)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(u.name, color = TextPrimary, fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                            Text("Nível ${u.level}", color = TextSecondary, fontSize = 12.sp)
                        }
                    }
                }
            }
            if (!searching && query.length >= 2 && users.isEmpty() && streams.isEmpty()) {
                item {
                    Text("Nenhum resultado para \"$query\"",
                        color = TextSecondary, fontSize = 13.sp,
                        modifier = Modifier.padding(24.dp))
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Pedidos de amizade (FriendRequestsScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun FriendRequestsScreen(onBack: () -> Unit) {
    var requests by remember { mutableStateOf<List<User>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            try {
                val res = ApiClient.api.getFriendRequests()
                requests = res.requests.ifEmpty { res.users ?: res.data ?: emptyList() }
            } catch (_: Exception) {}
            loading = false
        }
    }
    LaunchedEffect(Unit) { load() }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Pedidos de Amizade", onBack)
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (requests.isEmpty()) {
            EmptyState(Icons.Default.PersonAdd, "Nenhum pedido pendente.")
        } else {
            LazyColumn(Modifier.padding(horizontal = 16.dp)) {
                items(requests) { u ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        UserAvatar(u, size = 48.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(u.name, color = TextPrimary, fontSize = 15.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                            Text("Nível ${u.level}", color = TextSecondary, fontSize = 12.sp)
                        }
                        IconButton(onClick = {
                            scope.launch {
                                try {
                                    ApiClient.api.respondFriendRequest(
                                        u.id, mapOf("action" to "accept"))
                                } catch (_: Exception) {}
                                requests = requests.filter { it.id != u.id }
                            }
                        }) {
                            Icon(Icons.Default.Check, "Aceitar", tint = OnlineGreen)
                        }
                        IconButton(onClick = {
                            scope.launch {
                                try {
                                    ApiClient.api.respondFriendRequest(
                                        u.id, mapOf("action" to "reject"))
                                } catch (_: Exception) {}
                                requests = requests.filter { it.id != u.id }
                            }
                        }) {
                            Icon(Icons.Default.Close, "Recusar", tint = DangerRed)
                        }
                    }
                    Hairline(Modifier.padding(start = 60.dp))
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
        TopBar("Histórico de Lives", onBack)
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (items.isEmpty()) EmptyState(Icons.Default.Search, "Nenhuma live anterior.")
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
                            "${s["date"] ?: s["endedAt"] ?: ""} • ${(s["viewers"] ?: s["viewerCount"] ?: 0)} viewers",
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
        Text("Live encerrada!", color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Black)
        Text(streamTitle, color = TextSecondary, fontSize = 14.sp)
        Spacer(Modifier.height(32.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            SummaryStat("👁", "$viewers", "Viewers")
            SummaryStat("❤️", "$likes", "Curtidas")
            SummaryStat("⏱", duration, "Duração")
        }
        Spacer(Modifier.height(40.dp))
        Button(
            onClick = onClose,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
        ) { Text("Fechar", color = Color.White, fontWeight = FontWeight.Bold) }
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
        Text("Verificação de idade", color = TextPrimary, fontSize = 22.sp,
            fontWeight = FontWeight.Black)
        Spacer(Modifier.height(8.dp))
        Text("Confirme que você tem 18 anos ou mais para continuar.",
            color = TextSecondary, fontSize = 13.sp)
        Spacer(Modifier.height(32.dp))

        Text("Data de nascimento", color = TextMuted, fontSize = 12.sp,
            fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = day, onValueChange = { day = it.take(2) },
                placeholder = { Text("DD") }, singleLine = true,
                modifier = Modifier.weight(1f), colors = fieldColors())
            OutlinedTextField(value = month, onValueChange = { month = it.take(2) },
                placeholder = { Text("MM") }, singleLine = true,
                modifier = Modifier.weight(1f), colors = fieldColors())
            OutlinedTextField(value = year, onValueChange = { year = it.take(4) },
                placeholder = { Text("AAAA") }, singleLine = true,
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
                    error = "Preencha a data completa"; return@Button
                }
                val age = java.util.Calendar.getInstance().get(java.util.Calendar.YEAR) - y
                if (age < 18) {
                    error = "Você precisa ter 18 anos ou mais"; return@Button
                }
                loading = true
                scope.launch {
                    try {
                        ApiClient.api.updateMe(mapOf(
                            "birthDate" to "%04d-%02d-%02d".format(y, m, d),
                            "ageVerified" to true,
                        ))
                        onVerified()
                    } catch (_: Exception) {
                        error = "Erro ao verificar"
                        loading = false
                    }
                }
            },
            enabled = !loading,
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(containerColor = AccentPink),
        ) {
            Text(if (loading) "Verificando..." else "Confirmar", color = Color.White,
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
        TopBar("Notificações", onBack)
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (items.isEmpty()) EmptyState(Icons.Default.Check, "Nenhuma notificação.")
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
                            (n["title"] ?: "Notificação") as String,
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
