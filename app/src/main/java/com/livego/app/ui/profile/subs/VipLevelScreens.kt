package com.livego.app.ui.profile.subs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.ShopItem
import com.livego.app.data.User
import com.livego.app.data.VipPlan
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch

// ══════════════════════════════════════════════════════════════════
// Central VIP (VIPCenterScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun VipCenterScreen(onBack: () -> Unit, onSubscribed: () -> Unit = {}) {
    // Planos fixos — iguais ao VIPCenterScreen web (Mensal/Trimestral/Anual)
    val me by AuthStore.user.collectAsState()
    var subscribing by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val plans = listOf(
        Triple("Mensal", "R$ 29,99", 30),
        Triple("Trimestral", "R$ 79,99", 90),
        Triple("Anual", "R$ 299,99", 365),
    )
    val privileges = listOf(
        "Badge VIP exclusiva",
        "Efeito exclusivo de entrada na sala",
        "Acesso à loja VIP",
        "Efeitos especiais de sala",
    )

    Column(
        Modifier.fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(
                    listOf(Color(0xFF3A2558), Color(0xFF111111))
                )
            ),
    ) {
        // Header — título centrado, voltar à esquerda
        Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 16.dp)) {
            IconButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterStart)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Color.White)
            }
            Text(
                "Central VIP", color = Color.White, fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center),
            )
        }

        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Card do usuário — avatar + nome + status VIP
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Color(0x33000000))
                    .border(1.dp, Color(0x0DFFFFFF), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                com.livego.app.ui.components.UserAvatarUrl(
                    me?.avatarUrl ?: me?.avatar, me?.name, size = 64.dp,
                )
                Spacer(Modifier.width(16.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(me?.name ?: "Usuário", color = Color.White,
                            fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        if (me?.isVIP == true) {
                            Spacer(Modifier.width(6.dp))
                            Text("👑", fontSize = 18.sp)
                        }
                    }
                    val vipUntil = me?.vipExpirationDate?.take(10)
                    Text(
                        "Status VIP: " +
                            if (me?.isVIP == true && !vipUntil.isNullOrBlank())
                                "membro até $vipUntil"
                            else "não é membro VIP",
                        color = Color(0xFF9CA3AF), fontSize = 14.sp,
                    )
                    if (me?.isVIP == true && !me?.vipSubscriptionDate.isNullOrBlank()) {
                        Text(
                            "Inscrito em ${me?.vipSubscriptionDate?.take(10)}",
                            color = Color(0xFF6B7280), fontSize = 12.sp,
                        )
                    }
                }
            }

            // Card de privilégios
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(Color(0x33000000))
                    .border(1.dp, Color(0x0DFFFFFF), RoundedCornerShape(16.dp))
                    .padding(16.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("👑", fontSize = 16.sp)
                    Spacer(Modifier.width(8.dp))
                    Text("Privilégios exclusivos", color = Color.White,
                        fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(12.dp))
                privileges.forEach { p ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("✓", color = Color(0xFFFBBF24), fontSize = 13.sp,
                            fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(8.dp))
                        Text(p, color = Color(0xFFD1D5DB), fontSize = 13.sp)
                    }
                }
            }

            // Planos de assinatura
            plans.forEach { (title, price, _) ->
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(Color(0x33000000))
                        .border(1.dp, Color(0x0DFFFFFF), RoundedCornerShape(16.dp))
                        .padding(16.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(title, color = Color.White, fontSize = 16.sp,
                                fontWeight = FontWeight.Bold)
                            Text(price, color = Color(0xFFFBBF24), fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = {
                                if (subscribing) return@Button
                                subscribing = true
                                scope.launch {
                                    try {
                                        // POST /api/interactions/vip/subscribe/{userId}
                                        ApiClient.api.subscribeVip(me?.id ?: "")
                                        onSubscribed()
                                    } catch (_: Exception) {}
                                    subscribing = false
                                }
                            },
                            enabled = !subscribing,
                            shape = RoundedCornerShape(999.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFBBF24)),
                        ) {
                            Text(
                                if (subscribing) "..." else if (me?.isVIP == true) "Renovar" else "Assinar",
                                color = Color.Black, fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Meu Nível (MyLevelScreen web — hexágonos + barra XP)
// ══════════════════════════════════════════════════════════════════
@Composable
fun MyLevelScreen(onBack: () -> Unit) {
    val me by AuthStore.user.collectAsState()
    var levelData by remember { mutableStateOf<Map<String, Any?>?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(me?.id) {
        if (me?.id != null) {
            scope.launch {
                try {
                    val res = ApiClient.api.getLevel(me!!.id)
                    levelData = res["data"] as? Map<String, Any?> ?: res
                } catch (_: Exception) {}
            }
        }
    }

    val level = (levelData?.get("level") as? Number)?.toInt() ?: me?.level ?: 1
    val xp = (levelData?.get("xp") as? Number)?.toInt() ?: 0
    val xpNext = (levelData?.get("xpNext") as? Number)?.toInt() ?: 1000
    val progress = (xp.toFloat() / xpNext.coerceAtLeast(1)).coerceIn(0f, 1f)

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Meu Nível", onBack)
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Hexágono do nível
            Box(
                Modifier.size(120.dp).clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(AccentGold, AccentPink))),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("NÍVEL", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp,
                        fontWeight = FontWeight.Bold)
                    Text("$level", color = Color.White, fontSize = 40.sp, fontWeight = FontWeight.Black)
                }
            }
            Spacer(Modifier.height(24.dp))
            Text("$xp / $xpNext XP", color = TextSecondary, fontSize = 13.sp)
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(RoundedCornerShape(5.dp)),
                color = AccentGold,
                trackColor = BgCard,
            )
            Spacer(Modifier.height(24.dp))
            Text("Complete missões e receba presentes para subir de nível!",
                color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Níveis de usuário (UserLevelsScreen web — grid 1-50)
// ══════════════════════════════════════════════════════════════════
@Composable
fun UserLevelsScreen(onBack: () -> Unit) {
    val me by AuthStore.user.collectAsState()
    val myLevel = me?.level ?: 1

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Níveis", onBack)
        LazyVerticalGridCompat(levels = (1..50).toList(), myLevel = myLevel)
    }
}

@Composable
private fun LazyVerticalGridCompat(levels: List<Int>, myLevel: Int) {
    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
        columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(5),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(levels) { lvl ->
            val reached = lvl <= myLevel
            Column(
                Modifier.aspectRatio(0.85f).clip(RoundedCornerShape(12.dp))
                    .background(if (reached) Color(0xFF2A1A4A) else BgCard),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(
                    "$lvl",
                    color = if (reached) Color(0xFFFBBF24) else TextFaint,
                    fontSize = 18.sp, fontWeight = FontWeight.Black,
                )
                Text("Nível", color = TextMuted, fontSize = 8.sp)
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Top Fans (TopFansScreen web — pódio + lista)
// ══════════════════════════════════════════════════════════════════
@Composable
fun TopFansScreen(onBack: () -> Unit, onOpenUser: (String) -> Unit = {}) {
    var fans by remember { mutableStateOf<List<User>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val me by AuthStore.user.collectAsState()

    LaunchedEffect(me?.id) {
        scope.launch {
            try {
                fans = ApiClient.api.getFollowers(me?.id ?: "")
            } catch (_: Exception) {}
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Top Fans", onBack)
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (fans.isEmpty()) {
            EmptyState(Icons.Default.Favorite, "Nenhum fan ainda.")
        } else {
            // Pódio top 3
            if (fans.size >= 3) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    PodiumUser(fans[1], "2º", 64.dp, Modifier.weight(1f), onOpenUser)
                    PodiumUser(fans[0], "1º", 84.dp, Modifier.weight(1.2f), onOpenUser)
                    PodiumUser(fans[2], "3º", 56.dp, Modifier.weight(1f), onOpenUser)
                }
                Hairline()
            }
            LazyColumn(Modifier.padding(horizontal = 16.dp)) {
                items(fans.drop(3)) { f ->
                    Row(
                        Modifier.fillMaxWidth().clickable { onOpenUser(f.id) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("#${fans.indexOf(f) + 1}", color = AccentGold,
                            fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.width(36.dp))
                        UserAvatar(f, size = 42.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(f.name, color = TextPrimary, fontSize = 14.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1,
                                overflow = TextOverflow.Ellipsis)
                            Text("Nível ${f.level}", color = TextSecondary, fontSize = 11.sp)
                        }
                        Text("${f.fans} fans", color = TextMuted, fontSize = 11.sp)
                    }
                }
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
private fun PodiumUser(u: User, place: String, avatarSize: androidx.compose.ui.unit.Dp,
                       modifier: Modifier, onOpenUser: (String) -> Unit) {
    Column(
        modifier.clickable { onOpenUser(u.id) },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(place, color = if (place == "1º") AccentGold else TextSecondary,
            fontSize = 13.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.height(6.dp))
        UserAvatar(u, size = avatarSize)
        Spacer(Modifier.height(6.dp))
        Text(u.name, color = TextPrimary, fontSize = 12.sp,
            fontWeight = FontWeight.Bold, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}

// ══════════════════════════════════════════════════════════════════
// Fans / Seguindo / Visitantes — listas genéricas
// ══════════════════════════════════════════════════════════════════
@Composable
fun FansScreen(onBack: () -> Unit, userId: String, onOpenUser: (String) -> Unit = {}) {
    UserListScreen(onBack, "Fans", userId, followers = true, onOpenUser = onOpenUser)
}

@Composable
fun FollowingScreen(onBack: () -> Unit, userId: String, onOpenUser: (String) -> Unit = {}) {
    UserListScreen(onBack, "Seguindo", userId, followers = false, onOpenUser = onOpenUser)
}

@Composable
fun VisitorsScreen(onBack: () -> Unit, userId: String, onOpenUser: (String) -> Unit = {}) {
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(userId) {
        scope.launch {
            try {
                // Mesma rota do web: GET /api/interactions/visitors/list/{userId}
                users = ApiClient.api.getVisitorsList(userId)
                    .filter { it.id.isNotEmpty() }
            } catch (_: Exception) {}
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Visitantes", onBack)
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (users.isEmpty()) EmptyState(Icons.Default.Person, "Ninguém visitou seu perfil ainda.")
        else LazyColumn(Modifier.padding(horizontal = 16.dp)) {
            items(users) { u ->
                Row(
                    Modifier.fillMaxWidth().clickable { onOpenUser(u.id) }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UserAvatar(u, size = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(u.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text("Nível ${u.level}", color = TextSecondary, fontSize = 11.sp)
                    }
                }
                Hairline(Modifier.padding(start = 56.dp))
            }
        }
    }
}

@Composable
private fun UserListScreen(
    onBack: () -> Unit,
    title: String,
    userId: String,
    followers: Boolean,
    onOpenUser: (String) -> Unit,
) {
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(userId) {
        scope.launch {
            try {
                users = if (followers) ApiClient.api.getFollowers(userId)
                else ApiClient.api.getFollowing(userId)
            } catch (_: Exception) {}
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(title, onBack)
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (users.isEmpty()) EmptyState(Icons.Default.Person, "Nenhum usuário.")
        else LazyColumn(Modifier.padding(horizontal = 16.dp)) {
            items(users) { u ->
                Row(
                    Modifier.fillMaxWidth().clickable { onOpenUser(u.id) }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UserAvatar(u, size = 44.dp, online = u.isOnline)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(u.name, color = TextPrimary, fontSize = 14.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                        Text("Nível ${u.level}", color = TextSecondary, fontSize = 11.sp)
                    }
                }
                Hairline(Modifier.padding(start = 56.dp))
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Mercado de molduras (MarketScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun MarketScreen(onBack: () -> Unit) {
    var items by remember { mutableStateOf<List<ShopItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        scope.launch {
            try {
                items = ApiClient.api.getFrames()
            } catch (_: Exception) {}
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Mercado", onBack)
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (items.isEmpty()) EmptyState(Icons.Default.CardGiftcard, "Nenhum item no mercado.")
        else LazyVerticalGridCompat(items)
    }
}

@Composable
private fun LazyVerticalGridCompat(items: List<ShopItem>) {
    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
        columns = androidx.compose.foundation.lazy.grid.GridCells.Fixed(3),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        items(items) { item ->
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(BgCard).padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(item.icon ?: "🖼️", fontSize = 32.sp)
                Spacer(Modifier.height(6.dp))
                Text(item.name, color = TextPrimary, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1,
                    overflow = TextOverflow.Ellipsis)
                Text("💎 ${item.price}", color = Color(0xFFFBBF24), fontSize = 11.sp,
                    fontWeight = FontWeight.Bold)
            }
        }
    }
}
