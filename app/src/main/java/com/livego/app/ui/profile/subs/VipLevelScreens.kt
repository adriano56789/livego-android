package com.livego.app.ui.profile.subs

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.GenericShape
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.User
import com.livego.app.data.VipPlan
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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
        Triple(trRaw("Mensal"), trRaw("R$ 29,99"), 30),
        Triple(trRaw("Trimestral"), trRaw("R$ 79,99"), 90),
        Triple(trRaw("Anual"), trRaw("R$ 299,99"), 365),
    )
    val privileges = listOf(
        trRaw("Badge VIP exclusiva"),
        trRaw("Efeito exclusivo de entrada na sala"),
        trRaw("Acesso à loja VIP"),
        trRaw("Efeitos especiais de sala"),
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
                Icon(Icons.AutoMirrored.Filled.ArrowBack, trRaw("Voltar"), tint = Color.White)
            }
            Text(
                trRaw("Central VIP"), color = Color.White, fontSize = 20.sp,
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
                        Text(me?.name ?: trRaw("Usuário"), color = Color.White,
                            fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        if (me?.isVIP == true) {
                            Spacer(Modifier.width(6.dp))
                            Text("👑", fontSize = 18.sp)
                        }
                    }
                    val vipUntil = me?.vipExpirationDate?.take(10)
                    Text(
                        trRaw("Status VIP: ") +
                            if (me?.isVIP == true && !vipUntil.isNullOrBlank())
                                trRaw("membro até $vipUntil")
                            else trRaw("não é membro VIP"),
                        color = Color(0xFF9CA3AF), fontSize = 14.sp,
                    )
                    if (me?.isVIP == true && !me?.vipSubscriptionDate.isNullOrBlank()) {
                        Text(
                            trRaw("Inscrito em ${me?.vipSubscriptionDate?.take(10)}"),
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
                    Text(trRaw("Privilégios exclusivos"), color = Color.White,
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
                                if (subscribing) "..." else if (me?.isVIP == true) trRaw("Renovar") else trRaw("Assinar"),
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
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(me?.id) {
        val userId = me?.id
        if (userId.isNullOrBlank()) {
            error = trRaw("Não foi possível identificar sua conta.")
            loading = false
            return@LaunchedEffect
        }
        loading = true
        error = null
        try {
            val res = ApiClient.api.getLevel(userId)
            levelData = res["data"] as? Map<String, Any?> ?: res
        } catch (e: Exception) {
            error = e.message ?: trRaw("Não foi possível carregar seu nível.")
        } finally {
            loading = false
        }
    }

    val level = (levelData?.get("level") as? Number)?.toInt() ?: me?.level ?: 1
    val xp = (levelData?.get("currentExp") as? Number)?.toInt()
        ?: (levelData?.get("xp") as? Number)?.toInt() ?: 0
    val xpNext = (levelData?.get("expForNextLevel") as? Number)?.toInt()
        ?: (levelData?.get("xpNext") as? Number)?.toInt() ?: 1000
    val rawProgress = (levelData?.get("progress") as? Number)?.toFloat()
        ?: (xp.toFloat() / xpNext.coerceAtLeast(1) * 100f)
    val progressPercent = if (rawProgress <= 1f) rawProgress * 100f else rawProgress
    val progress = (progressPercent / 100f).coerceIn(0f, 1f)

    Column(Modifier.fillMaxSize().background(Color(0xFF060608))) {
        TopBar(trRaw("Meu Nível"), onBack)
        when {
            loading -> LoadingBox(Modifier.fillMaxSize())
            error != null && levelData == null -> {
                Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(error.orEmpty(), color = DangerRed, fontSize = 14.sp, textAlign = TextAlign.Center)
                }
            }
            else -> Column(
                Modifier.fillMaxSize().padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LevelHexagon(level, 142.dp, current = true)
                    Spacer(Modifier.width(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        LevelHexagon(level + 1, 76.dp, current = false)
                        LevelHexagon(level + 2, 76.dp, current = false)
                    }
                }
                Spacer(Modifier.height(28.dp))
                Text(trRaw("Nível Atual"), color = Color(0xFFE8E8EB), fontSize = 22.sp, fontWeight = FontWeight.Medium)
                Text("$level", color = Color(0xFFEC4899), fontSize = 64.sp, fontWeight = FontWeight.Black)
                Spacer(Modifier.height(18.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth().height(18.dp).clip(RoundedCornerShape(999.dp)),
                    color = Color(0xFF00D5FF),
                    trackColor = Color(0xFF1A1A2E),
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    trRaw("${xp.toString().formatLevelNumber()}/${xpNext.toString().formatLevelNumber()} EXP"),
                    color = Color(0xFF8E8E93), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                )
                error?.let {
                    Spacer(Modifier.height(12.dp))
                    Text(it, color = DangerRed, fontSize = 12.sp, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun LevelHexagon(level: Int, size: androidx.compose.ui.unit.Dp, current: Boolean) {
    val hexagon = GenericShape { bounds, _ ->
        moveTo(bounds.width * 0.5f, 0f)
        lineTo(bounds.width * 0.95f, bounds.height * 0.25f)
        lineTo(bounds.width * 0.95f, bounds.height * 0.75f)
        lineTo(bounds.width * 0.5f, bounds.height)
        lineTo(bounds.width * 0.05f, bounds.height * 0.75f)
        lineTo(bounds.width * 0.05f, bounds.height * 0.25f)
        close()
    }
    val fill = if (current) {
        Brush.radialGradient(listOf(Color(0xFFFFB347), Color(0xFFC27C00), Color(0xFF593A00)))
    } else {
        Brush.verticalGradient(listOf(Color(0x33FFFFFF), Color(0x08FFFFFF)))
    }
    Box(
        Modifier.size(size).clip(hexagon).background(fill)
            .border(2.dp, if (current) Color(0xFFFFD700) else Color(0x66FFFFFF), hexagon),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "$level",
            color = if (current) Color(0xFFFFFDF0) else Color(0xFFBBEDFF),
            fontSize = if (current) 42.sp else 28.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

private fun String.formatLevelNumber(): String =
    toIntOrNull()?.let { "%,d".format(it) } ?: this

// ══════════════════════════════════════════════════════════════════
// Níveis de usuário (UserLevelsScreen web — grid 1-50)
// ══════════════════════════════════════════════════════════════════
@Composable
fun UserLevelsScreen(onBack: () -> Unit) {
    val me by AuthStore.user.collectAsState()
    var levelData by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var activeCategory by remember { mutableStateOf("all") }
    var selectedLevel by remember { mutableStateOf<Int?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(true) }
    var levelRequest by remember { mutableStateOf(0) }

    LaunchedEffect(me?.id, levelRequest) {
        val userId = me?.id
        if (userId.isNullOrBlank()) {
            error = trRaw("Não foi possível identificar sua conta.")
            loading = false
            return@LaunchedEffect
        }
        loading = true
        error = null
        try {
            val response = ApiClient.api.getLevel(userId)
            levelData = response["data"] as? Map<String, Any?> ?: response
        } catch (e: Exception) {
            error = e.message ?: trRaw("Não foi possível carregar as informações dos níveis.")
        } finally {
            loading = false
        }
    }

    val currentLevel = (levelData?.get("level") as? Number)?.toInt() ?: me?.level ?: 1
    val currentXp = (levelData?.get("currentExp") as? Number)?.toInt()
        ?: (levelData?.get("xp") as? Number)?.toInt() ?: 0
    val nextXp = (levelData?.get("expForNextLevel") as? Number)?.toInt()
        ?: (levelData?.get("xpNext") as? Number)?.toInt() ?: 100
    val rawProgress = (levelData?.get("progress") as? Number)?.toFloat()
        ?: currentXp.toFloat() / nextXp.coerceAtLeast(1) * 100f
    val progressPercent = if (rawProgress <= 1f) rawProgress * 100f else rawProgress
    val allLevels = (1..50).toList()
    val visibleLevels = when (activeCategory) {
        "silver" -> allLevels.filter { it in 1..10 }
        "bronze" -> allLevels.filter { it in 11..20 }
        "gold" -> allLevels.filter { it in 21..30 }
        "purple" -> allLevels.filter { it in 31..40 }
        "diamond" -> allLevels.filter { it in 41..50 }
        else -> allLevels
    }

    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        contentPadding = PaddingValues(bottom = 24.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize().background(Color(0xFF060608)),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, trRaw("Voltar"), tint = Color.White)
                }
                Text(
                    trRaw("Níveis"), color = Color.White, fontSize = 17.sp,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.width(48.dp))
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            Column(
                Modifier.fillMaxWidth().background(Color(0x14FFFFFF))
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(trRaw("NÍVEL ATUAL"), color = Color(0xFF9CA3AF), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(10.dp))
                com.livego.app.ui.screens.PremiumLevelBadge(currentLevel)
                Spacer(Modifier.height(12.dp))
                Text(
                    trRaw("Você está no Nível $currentLevel. Ganhe mais EXP comentando nas transmissões ou enviando presentes!"),
                    color = Color(0xFFD1D5DB), fontSize = 13.sp, textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { (progressPercent / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(999.dp)),
                    color = Color(0xFFA855F7), trackColor = Color(0xFF111827),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    trRaw("${currentXp.toString().formatLevelNumber()} / ${nextXp.toString().formatLevelNumber()} EXP (${progressPercent.toInt()}%)"),
                    color = Color(0xFF8E8E93), fontSize = 11.sp, fontWeight = FontWeight.Bold,
                )
                if (loading) {
                    Spacer(Modifier.height(10.dp))
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color(0xFFA855F7),
                        strokeWidth = 2.dp,
                    )
                } else if (error != null) {
                    Spacer(Modifier.height(10.dp))
                    TextButton(onClick = { levelRequest++ }) {
                        Text(trRaw("Tentar novamente"), color = Color(0xFFF87171), fontSize = 12.sp)
                    }
                }
            }
        }
        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                val categories = listOf(
                    "all" to trRaw("Todos"),
                    "silver" to "1 - 10",
                    "bronze" to "11 - 20",
                    "gold" to "21 - 30",
                    "purple" to "31 - 40",
                    "diamond" to "41 - 50",
                )
                items(categories) { (key, label) ->
                    val selected = activeCategory == key
                    Text(
                        label,
                        color = if (selected) Color.White else Color(0xFF9CA3AF),
                        fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(999.dp))
                            .background(if (selected) Color(0xFFA855F7) else Color(0x0DFFFFFF))
                            .clickable { activeCategory = key }
                            .padding(horizontal = 14.dp, vertical = 8.dp),
                    )
                }
            }
        }
        if (activeCategory == "all") {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    trRaw("💫  Seu nível no LiveGo possui brilho néon e aura exclusiva que muda conforme você evolui. Toque em qualquer insígnia para ver seus privilégios."),
                    color = Color(0xFFE9D5FF), fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(12.dp)).background(Color(0x33911EFF))
                        .padding(14.dp),
                )
            }
        }
        items(visibleLevels) { level ->
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(if (level == currentLevel) Color(0x26911EFF) else Color.Transparent)
                    .border(
                        if (level == currentLevel) 1.dp else 0.dp,
                        Color(0x66911EFF), RoundedCornerShape(12.dp),
                    )
                    .clickable { selectedLevel = level }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (level == currentLevel) {
                    Text(trRaw("VOCÊ"), color = Color(0xFFC084FC), fontSize = 8.sp, fontWeight = FontWeight.Black)
                } else {
                    Spacer(Modifier.height(10.dp))
                }
                com.livego.app.ui.screens.PremiumLevelBadge(level)
            }
        }
    }

    selectedLevel?.let { level ->
        val perk = when {
            level >= 41 -> trRaw("Auréola do Infinito Diamond: entrada em salas com notificação, badge de diamante e suporte VIP prioritário.")
            level >= 31 -> trRaw("Aura de Estrela Violeta: entrada VIP, badge néon roxo e presente exclusivo mensal.")
            level >= 21 -> trRaw("Brilho de Ouro Divino: moldura dourada, efeito de entrada e badge premium.")
            level >= 11 -> trRaw("Fronteiras de Bronze: badge animado, mais tipos de presentes e status preferencial.")
            else -> trRaw("Insígnia de Platina/Prata: entrada simples na sala de chat e badge padrão.")
        }
        AlertDialog(
            onDismissRequest = { selectedLevel = null },
            title = { Text(trRaw("Nível $level"), color = Color.White) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    com.livego.app.ui.screens.PremiumLevelBadge(level)
                    Spacer(Modifier.height(16.dp))
                    Text(trRaw("Prêmios:"), color = Color(0xFFC084FC), fontWeight = FontWeight.Bold)
                    Text(perk, color = Color(0xFFD1D5DB), textAlign = TextAlign.Center, fontSize = 13.sp)
                    Spacer(Modifier.height(12.dp))
                    Text(trRaw("EXP estimada: ${(level * 1000 - 500).coerceAtLeast(0)}"), color = Color(0xFF6B7280), fontSize = 10.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedLevel = null }) {
                    Text(trRaw("Fechar"), color = Color(0xFFA855F7))
                }
            },
            containerColor = Color(0xFF111116),
        )
    }
}

// ══════════════════════════════════════════════════════════════════
// Top Fans (TopFansScreen web — pódio + lista)
// ══════════════════════════════════════════════════════════════════
private data class TopFanEntry(
    val user: User,
    val contribution: Long,
    val rank: Int,
)

@Composable
fun TopFansScreen(
    onBack: () -> Unit,
    onOpenUser: (String) -> Unit = {},
    userId: String? = null,
) {
    var fans by remember { mutableStateOf<List<TopFanEntry>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableStateOf(0) }
    val me by AuthStore.user.collectAsState()
    val targetUserId = userId?.takeIf { it.isNotBlank() } ?: me?.id

    LaunchedEffect(targetUserId, reloadKey) {
        val targetId = targetUserId
        if (targetId.isNullOrBlank()) {
            error = trRaw("Não foi possível identificar este perfil.")
            loading = false
            return@LaunchedEffect
        }
        loading = true
        error = null
        try {
            val rankedFans = ApiClient.api.getRankingForPeriod(
                period = "monthly",
                userId = targetId,
                scope = "fans",
                cacheBuster = System.currentTimeMillis(),
            )
            val gson = com.google.gson.Gson()
            fans = rankedFans.mapIndexedNotNull { index, item ->
                val data = item["user"] as? Map<*, *> ?: item
                val parsed = gson.fromJson(gson.toJson(data), User::class.java)
                val id = (data["id"] ?: item["userId"] ?: item["id"])
                    ?.toString()?.takeIf { it.isNotBlank() }
                    ?: parsed.id.takeIf { it.isNotBlank() }
                    ?: return@mapIndexedNotNull null
                val contribution = ((item["contribution"] ?: data["contribution"]) as? Number)
                    ?.toLong() ?: 0L
                val rank = (item["rank"] as? Number)?.toInt() ?: index + 1
                TopFanEntry(
                    user = parsed.copy(
                        id = id,
                        name = parsed.name.ifBlank { data["name"]?.toString().orEmpty() },
                        avatarUrl = (parsed.avatarUrl?.takeIf { it.isNotBlank() }
                            ?: data["avatarUrl"]?.toString()?.takeIf { it.isNotBlank() }
                            ?: data["avatar"]?.toString()) ?: "",
                    ),
                    contribution = contribution,
                    rank = rank,
                )
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            error = e.message ?: "Não foi possível carregar os principais fãs."
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(Color.Black)) {
        TopBar(trRaw("Top Fãs"), onBack)
        if (loading) {
            LoadingBox(Modifier.fillMaxSize())
        } else if (error != null) {
            Column(
                Modifier.fillMaxSize().padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text(error.orEmpty(), color = DangerRed, fontSize = 13.sp, textAlign = TextAlign.Center)
                TextButton(onClick = { reloadKey++ }) { Text(trRaw("Tentar novamente")) }
            }
        } else if (fans.isEmpty()) {
            EmptyState(Icons.Default.Favorite, trRaw("Nenhum fã ainda."))
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 40.dp, bottom = 24.dp),
            ) {
                items(fans.take(3)) { fan ->
                    TopFanRankCard(fan, onOpenUser)
                }
                if (fans.size > 3) {
                    item { Spacer(Modifier.height(4.dp)) }
                    items(fans.drop(3)) { fan ->
                        Row(
                            Modifier.fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenUser(fan.user.id) }
                                .padding(vertical = 10.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                fan.rank.toString(),
                                color = Color(0xFF71717A),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(32.dp),
                                textAlign = TextAlign.Center,
                            )
                            UserAvatar(fan.user, size = 44.dp)
                            Spacer(Modifier.width(14.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    fan.user.name.ifBlank { trRaw("Usuário") },
                                    color = Color(0xFFF4F4F5),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    "@${fan.user.id}",
                                    color = Color(0xFF71717A),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Text(
                                formatFanContribution(fan.contribution),
                                color = Color(0xFFD4D4D8),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Black,
                            )
                            Spacer(Modifier.width(4.dp))
                            Text("💎", fontSize = 16.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopFanRankCard(fan: TopFanEntry, onOpenUser: (String) -> Unit) {
    val rankColor = when (fan.rank) {
        1 -> Color(0xFFFACC15)
        2 -> Color(0xFFCBD5E1)
        else -> Color(0xFFB45309)
    }
    val avatarSize = if (fan.rank == 1) 76.dp else 64.dp
    Column(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(rankColor.copy(alpha = 0.18f), Color.Black, rankColor.copy(alpha = 0.12f)),
                ),
            )
            .border(1.5.dp, rankColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
            .clickable { onOpenUser(fan.user.id) }
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                fan.rank.toString(),
                color = rankColor,
                fontSize = if (fan.rank == 1) 30.sp else 25.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.width(32.dp),
                textAlign = TextAlign.Center,
            )
            Box(
                Modifier.size(avatarSize + 8.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(rankColor, rankColor.copy(alpha = 0.35f))))
                    .padding(3.dp),
                contentAlignment = Alignment.Center,
            ) {
                UserAvatar(fan.user, size = avatarSize)
                Text(
                    "👑",
                    fontSize = if (fan.rank == 1) 22.sp else 17.sp,
                    modifier = Modifier.align(Alignment.TopCenter).offset(y = (-16).dp),
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    fan.user.name.ifBlank { trRaw("Usuário") },
                    color = Color.White,
                    fontSize = if (fan.rank == 1) 16.sp else 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    "@${fan.user.name.ifBlank { trRaw("usuario") }}",
                    color = rankColor.copy(alpha = 0.7f),
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                formatFanContribution(fan.contribution),
                color = rankColor,
                fontSize = if (fan.rank == 1) 18.sp else 16.sp,
                fontWeight = FontWeight.Black,
            )
            Spacer(Modifier.width(3.dp))
            Text("💎", fontSize = 17.sp)
        }
    }
}

private fun formatFanContribution(value: Long): String = when {
    value >= 1_000_000 -> String.format(Locale.getDefault(), "%.1fM", value / 1_000_000.0)
        .replace('.', ',')
    value >= 1_000 -> trRaw("${value / 1_000}K")
    else -> value.toString()
}

// ══════════════════════════════════════════════════════════════════
// Fans / Seguindo / Visitantes — listas genéricas
// ══════════════════════════════════════════════════════════════════
@Composable
fun FansScreen(
    onBack: () -> Unit,
    userId: String,
    onOpenUser: (String) -> Unit = {},
    onOpenLive: (String) -> Unit = {},
) {
    UserListScreen(
        onBack = onBack,
        title = trRaw("Fans"),
        userId = userId,
        followers = true,
        onOpenUser = onOpenUser,
        onOpenLive = onOpenLive,
    )
}

@Composable
fun FollowingScreen(
    onBack: () -> Unit,
    userId: String,
    onOpenUser: (String) -> Unit = {},
    onOpenLive: (String) -> Unit = {},
) {
    UserListScreen(
        onBack = onBack,
        title = trRaw("Seguindo"),
        userId = userId,
        followers = false,
        onOpenUser = onOpenUser,
        onOpenLive = onOpenLive,
    )
}

@Composable
fun VisitorsScreen(onBack: () -> Unit, userId: String, onOpenUser: (String) -> Unit = {}) {
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var clearing by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(userId) {
        try {
            users = ApiClient.api.getVisitorsList(userId)
                .filter { it.id.isNotEmpty() && it.name.isNotBlank() }
            error = null
        } catch (e: Exception) {
            error = e.message ?: trRaw("Não foi possível carregar os visitantes.")
        } finally {
            loading = false
        }
    }

    fun clearVisitors() {
        if (clearing) return
        clearing = true
        error = null
        scope.launch {
            try {
                val response = ApiClient.api.clearVisitors(userId)
                check(response["success"] == true) {
                    response["error"]?.toString() ?: trRaw("Não foi possível limpar os visitantes.")
                }
                users = emptyList()
            } catch (e: Exception) {
                error = e.message ?: trRaw("Não foi possível limpar os visitantes.")
            } finally {
                clearing = false
            }
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, trRaw("Voltar"), tint = TextPrimary)
            }
            Text(
                trRaw("Visitantes"),
                color = TextPrimary,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
            )
            TextButton(onClick = ::clearVisitors, enabled = !clearing && users.isNotEmpty()) {
                Text(if (clearing) trRaw("Limpando...") else trRaw("Limpar"), color = TextPrimary)
            }
        }
        error?.let {
            Text(it, color = DangerRed, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        }
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (users.isEmpty()) EmptyState(Icons.Default.Person, trRaw("Ninguém visitou seu perfil ainda."))
        else LazyColumn(Modifier.padding(horizontal = 16.dp)) {
            items(users) { u ->
                Row(
                    Modifier.fillMaxWidth().clickable { onOpenUser(u.id) }.padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UserAvatar(u, size = 44.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(u.name, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        Text(
                            trRaw("Identificação: ${u.identification.ifBlank { u.id }}"),
                            color = TextSecondary,
                            fontSize = 11.sp,
                        )
                    }
                    Text(formatVisitorTimestamp(u.visitTimestamp), color = TextMuted, fontSize = 11.sp)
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
    onOpenLive: (String) -> Unit,
) {
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var followOverrides by remember(userId, followers) { mutableStateOf<Map<String, Boolean>>(emptyMap()) }
    var pendingFollows by remember(userId, followers) { mutableStateOf<Set<String>>(emptySet()) }
    var error by remember(userId, followers) { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(userId) {
        try {
            users = if (followers) ApiClient.api.getFollowers(userId)
            else ApiClient.api.getFollowing(userId)
            error = null
        } catch (e: Exception) {
            error = e.message ?: trRaw("Não foi possível carregar a lista.")
        } finally {
            loading = false
        }
    }

    fun toggleFollow(user: User) {
        val isFollowing = followOverrides[user.id] ?: (user.isFollowed ?: !followers)
        val previous = followOverrides
        val optimistic = !isFollowing
        followOverrides = followOverrides + (user.id to optimistic)
        pendingFollows = pendingFollows + user.id
        error = null
        scope.launch {
            try {
                val response = ApiClient.api.toggleFollow(user.id)
                check(response["success"] == true) {
                    response["error"]?.toString() ?: trRaw("Não foi possível atualizar o seguimento.")
                }
                followOverrides = followOverrides + (
                    user.id to (response["isFollowing"] as? Boolean ?: optimistic)
                )
            } catch (e: Exception) {
                followOverrides = previous
                error = e.message ?: trRaw("Não foi possível atualizar o seguimento.")
            } finally {
                pendingFollows = pendingFollows - user.id
            }
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(title, onBack)
        error?.let {
            Text(it, color = DangerRed, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        }
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (users.isEmpty()) EmptyState(Icons.Default.Person, trRaw("Nenhum usuário."))
        else LazyColumn(Modifier.padding(horizontal = 16.dp)) {
            items(users) { u ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.clickable { onOpenUser(u.id) }) {
                        UserAvatar(u, size = 48.dp, online = u.isOnline)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f).clickable { onOpenUser(u.id) }) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                u.name.ifBlank { trRaw("Usuário") },
                                color = AccentGold,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (u.isVIP == true) {
                                Text(trRaw("VIP"), color = Color(0xFFFBBF24), fontSize = 9.sp, fontWeight = FontWeight.Black)
                            }
                        }
                        Text(
                            "@${u.name.lowercase().replace(Regex("\\s+"), "")}",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    if (u.isLive == true) {
                        TextButton(onClick = { onOpenLive(u.id) }) {
                            Text(trRaw("AO VIVO"), color = DangerRed, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    val isFollowing = followOverrides[u.id] ?: (u.isFollowed ?: !followers)
                    TextButton(
                        onClick = { toggleFollow(u) },
                        enabled = u.id !in pendingFollows,
                    ) {
                        Text(
                            if (isFollowing) trRaw("Seguindo") else trRaw("Seguir"),
                            color = if (isFollowing) TextSecondary else Color(0xFFA855F7),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
                Hairline(Modifier.padding(start = 56.dp))
            }
        }
    }
}

private fun formatVisitorTimestamp(rawValue: String?): String {
    val raw = rawValue?.trim().orEmpty()
    if (raw.isEmpty()) return ""
    val patterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSX",
        "yyyy-MM-dd'T'HH:mm:ssX",
        trRaw("yyyy-MM-dd HH:mm:ss"),
    )
    val date = patterns.firstNotNullOfOrNull { pattern ->
        runCatching { SimpleDateFormat(pattern, Locale.getDefault()).parse(raw) }.getOrNull()
    } ?: return ""
    val today = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
    val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    val yesterdayKey = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(yesterday.time)
    val dateKey = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(date)
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
    return when (dateKey) {
        today -> trRaw("Hoje, $time")
        yesterdayKey -> trRaw("Ontem, $time")
        else -> SimpleDateFormat(trRaw("dd MMM, HH:mm"), Locale.getDefault()).format(date)
    }
}

// ══════════════════════════════════════════════════════════════════
// Mercado de molduras — movido para ui/shop/MarketScreen.kt (réplica
// fiel do MarketScreen web: abas, bolhas, modais, footer).
// ══════════════════════════════════════════════════════════════════
