package com.livego.app.ui.profile.subs

import com.livego.app.ui.screens.i18n.trRaw
import com.livego.app.ui.screens.i18n.trf

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Copyright
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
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
import com.livego.app.data.User
import com.livego.app.ui.components.*
import com.livego.app.ui.components.AvatarFrameArt
import com.livego.app.ui.screens.AppShellBridge
import com.livego.app.ui.screens.BlockReportModal
import com.livego.app.ui.screens.BlockStatus
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch

// ══════════════════════════════════════════════════════════════════
// Perfil público de outro usuário — réplica fiel do
// BroadcasterProfileScreen.tsx do web (/profile/view).
// Capa full-bleed, avatar com anel dourado/ciano, stats 4 colunas,
// barra de top fans, abas Obras/Curtidas/Detalhes e footer Seguir/Chat.
// ══════════════════════════════════════════════════════════════════

private data class ProfilePhoto(
    val id: String,
    val url: String,
    val likes: Int = 0,
    val isLiked: Boolean = false,
    val isVideo: Boolean = false,
)

private fun isVideoUrlLocal(url: String): Boolean {
    val l = url.lowercase()
    return l.contains("data:video") || l.endsWith(".mp4") || l.endsWith(".webm") ||
        l.endsWith(".mov") || l.contains("video")
}

private fun fmtCount(n: Int): String = when {
    n >= 1_000_000 -> "${n / 1_000_000}.${(n % 1_000_000) / 100_000}M".replace(".0M", "M")
    n >= 1_000 -> "${n / 1_000}.${(n % 1_000) / 100}K".replace(".0K", "K")
    else -> "$n"
}

private fun mStr(v: Any?): String = v?.toString() ?: ""
private fun mNum(v: Any?): Int = (v as? Number)?.toInt() ?: 0
private fun mBool(v: Any?): Boolean = v == true || v == "true" || v == 1

@Composable
fun BroadcasterProfileScreen(
    userId: String,
    onBack: () -> Unit,
    onOpenChat: (String) -> Unit = {},
    onOpenStream: (String) -> Unit = {},
    onOpenFans: (String) -> Unit = {},
    onOpenFollowing: (String) -> Unit = {},
    onOpenTopFans: (String) -> Unit = {},
    onEditProfile: () -> Unit = {},
) {
    val me by AuthStore.user.collectAsState()
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current
    val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE)
        as android.content.ClipboardManager

    var u by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var status by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var topFans by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var obras by remember { mutableStateOf<List<ProfilePhoto>>(emptyList()) }
    var curtidas by remember { mutableStateOf<List<ProfilePhoto>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var profileError by remember { mutableStateOf<String?>(null) }
    var profileActionError by remember { mutableStateOf<String?>(null) }
    var blockedByOwner by remember { mutableStateOf(false) }
    var loadingObras by remember { mutableStateOf(false) }
    var loadingCurtidas by remember { mutableStateOf(false) }
    var isFollowing by remember { mutableStateOf(false) }
    var followPending by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf(0) } // 0=Obras 1=Curtidas 2=Detalhes
    var showMenu by remember { mutableStateOf(false) }
    var blockStatus by remember { mutableStateOf<BlockStatus?>(null) }
    var viewerPhotos by remember { mutableStateOf<Pair<List<String>, Int>?>(null) }

    val isSelf = me?.id == userId
    val currentUserId = me?.id

    fun parsePhotos(res: Map<String, Any?>?): List<ProfilePhoto> {
        @Suppress("UNCHECKED_CAST")
        val arr = (res?.get("data") as? List<*>)
            ?: (res?.get("photos") as? List<*>)
            ?: (res?.get("obras") as? List<*>)
            ?: emptyList<Any?>()
        return arr.mapNotNull { it ->
            val m = it as? Map<*, *> ?: return@mapNotNull null
            val url = mStr(m["url"]).ifBlank { mStr(m["photoUrl"]) }
            if (url.isBlank()) return@mapNotNull null
            ProfilePhoto(
                id = mStr(m["id"]).ifBlank { mStr(m["obraId"]) },
                url = url,
                likes = mNum(m["likes"]),
                isLiked = mBool(m["isLiked"]),
                isVideo = isVideoUrlLocal(url),
            )
        }
    }

    fun toggleFollow() {
        if (followPending) return
        followPending = true
        profileActionError = null
        scope.launch {
            try {
                val response = ApiClient.api.toggleFollowById(userId)
                check(response["success"] == true) {
                    response["error"]?.toString() ?: trRaw("Não foi possível atualizar o seguimento.")
                }
                val state = response["isFollowing"] ?: response["following"]
                    ?: throw IllegalStateException("A API não informou o novo estado de seguimento.")
                isFollowing = mBool(state)
            } catch (e: Exception) {
                profileActionError = e.message ?: "Não foi possível atualizar o seguimento."
            } finally {
                followPending = false
            }
        }
    }

    LaunchedEffect(userId, currentUserId) {
        scope.launch {
            try {
                val res = ApiClient.api.getUser(userId)
                @Suppress("UNCHECKED_CAST")
                u = (res["user"] as? Map<String, Any?>)
                    ?: (res["data"] as? Map<String, Any?>) ?: res
                isFollowing = mBool(u?.get("isFollowed")) || mBool(u?.get("isFollowing"))
                profileError = null
            } catch (e: Exception) {
                profileError = e.message ?: trRaw("Não foi possível carregar o perfil.")
            }
            try {
                status = ApiClient.api.getUserStatus(userId)
            } catch (_: Exception) {}
            try {
                topFans = ApiClient.api.getRankingForPeriod(
                    period = "monthly",
                    userId = userId,
                    scope = "fans",
                    cacheBuster = System.currentTimeMillis(),
                )
            } catch (_: Exception) {}
            try {
                if (!isSelf && !currentUserId.isNullOrBlank()) {
                    ApiClient.api.visitUser(userId, mapOf("userId" to currentUserId))
                }
            } catch (_: Exception) {}
            try {
                if (!isSelf && !currentUserId.isNullOrBlank()) {
                    blockedByOwner = mBool(
                        ApiClient.api.checkUserBlocked(userId, currentUserId)["isBlocked"],
                    )
                }
            } catch (_: Exception) {}
            loading = false
        }
    }

    // Obras: do mapa do usuário ou endpoint de fotos
    LaunchedEffect(activeTab, u) {
        if (activeTab != 0) return@LaunchedEffect
        loadingObras = true
        val embedded = parsePhotos(mapOf("obras" to (u?.get("obras") ?: emptyList<Any?>())))
        if (embedded.isNotEmpty()) {
            obras = embedded; loadingObras = false
        } else {
            try {
                obras = parsePhotos(ApiClient.api.getUserPhotos(userId))
                if (obras.isEmpty()) {
                    obras = parsePhotos(ApiClient.api.getUserPhotoGallery(userId))
                }
            } catch (_: Exception) { obras = emptyList() }
            loadingObras = false
        }
    }

    LaunchedEffect(activeTab) {
        if (activeTab != 1) return@LaunchedEffect
        loadingCurtidas = true
        try {
            curtidas = parsePhotos(ApiClient.api.getLikedPhotos(userId))
        } catch (_: Exception) { curtidas = emptyList() }
        loadingCurtidas = false
    }

    // Status anti-golpe do bloqueio — web BlockReportModal chama
    // api.checkBlockStatus(currentUser.id, targetUser.id) ao abrir.
    LaunchedEffect(showMenu) {
        if (!showMenu) { blockStatus = null; return@LaunchedEffect }
        val meId = currentUserId
        if (isSelf || meId.isNullOrBlank()) { blockStatus = BlockStatus(canBlock = false); return@LaunchedEffect }
        blockStatus = BlockStatus(isLoading = true)
        try {
            val res = ApiClient.api.checkBlockStatus(meId, userId)
            @Suppress("UNCHECKED_CAST")
            val restrictions = (res["restrictions"] as? List<*>)?.mapNotNull { it?.toString() }
                ?: emptyList()
            blockStatus = BlockStatus(
                canBlock = mBool(res["canBlock"]),
                reason = mStr(res["reason"]),
                restrictions = restrictions,
                message = mStr(res["message"]),
            )
        } catch (_: Exception) {
            // Web: em erro, permite bloqueio por segurança
            blockStatus = BlockStatus(canBlock = true)
        }
    }

    fun blockUser() {
        val meId = currentUserId ?: return
        profileActionError = null
        scope.launch {
            try {
                // Web registra a tentativa antes de bloquear (auditoria anti-golpe)
                try {
                    ApiClient.api.registerBlockAttempt(
                        mapOf(
                            "userId" to meId,
                            "targetUserId" to userId,
                            "reason" to trRaw("Bloqueio via perfil"),
                            "success" to true,
                        ),
                    )
                } catch (_: Exception) {}
                val response = ApiClient.api.blockUserById(userId)
                check(response["success"] == true) {
                    response["error"]?.toString() ?: trRaw("Não foi possível bloquear este usuário.")
                }
                showMenu = false
                AppShellBridge.addToast(trRaw("Usuário bloqueado"), ToastType.SUCCESS)
                onBack()
            } catch (e: Exception) {
                profileActionError = e.message ?: trRaw("Não foi possível bloquear este usuário.")
            }
        }
    }

    fun reportUser() {
        // Web handleReportUser: apenas toast de confirmação (não persiste)
        showMenu = false
        AppShellBridge.addToast(trRaw("Denúncia enviada"), ToastType.SUCCESS)
    }

    // Quadro de avatar: mostra o frame equipado, mesmo que o campo
    // activeFrameId não venha na resposta do perfil.
    val targetUserId = userId
    var displayFrameId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(targetUserId) {
        if (targetUserId.isBlank()) return@LaunchedEffect
        runCatching {
            val uf = ApiClient.api.getUserFrames(targetUserId)
            val id = (uf["activeFrameId"] ?: uf["currentFrameId"])?.toString()
            if (!id.isNullOrBlank()) displayFrameId = id
        }
    }
    val user = u
    val frameId = displayFrameId ?: user?.get("activeFrameId")?.toString()?.takeIf { it.isNotBlank() }
    val avatarUrl = user?.let { mStr(it["avatarUrl"]).ifBlank { mStr(it["avatar"]) } }
    val coverUrl = user?.let { mStr(it["coverUrl"]).ifBlank { mStr(it["cover"]) } }
        ?.ifBlank { avatarUrl }
    val isLive = mBool(user?.get("isLive")) || mBool(user?.get("is_live")) ||
        mStr(user?.get("streamStatus")) == "active" ||
        !mStr(user?.get("currentStreamId")).isNullOrBlank()
    val streamIdLive = mStr(user?.get("currentStreamId")).ifBlank {
        mStr(user?.get("streamId"))
    }
    val isOnline = status?.let { mBool(it["is_online"]) || mBool(it["isOnline"]) }
        ?: mBool(user?.get("isOnline")) ?: mBool(user?.get("is_online"))
    val lastSeen = mStr(status?.get("last_seen") ?: status?.get("lastSeen"))
    val locationText = run {
        val city = mStr(user?.get("city")); val st = mStr(user?.get("state"))
        if (city.isNotBlank() && st.isNotBlank()) "$city, $st"
        else mStr(user?.get("location")).takeIf { it.isNotBlank() && it != "desconhecido" }
            ?: trRaw("Brasil")
    }

    // Detalhes (aba 3) — mesmos campos do web detailItems
    val detailItems = listOfNotNull(
        (trRaw("Apelido") to mStr(user?.get("name"))).takeIf { it.second.isNotBlank() },
        (trRaw("Gênero") to when (mStr(user?.get("gender"))) {
            "male" -> trRaw("Masculino"); "female" -> trRaw("Feminino"); else -> ""
        }).takeIf { it.second.isNotBlank() },
        (trRaw("Aniversário") to mStr(user?.get("birthday"))).takeIf { it.second.isNotBlank() },
        (trRaw("Bio") to mStr(user?.get("bio"))).takeIf { it.second.isNotBlank() },
        (trRaw("Residência") to mStr(user?.get("residence") ?: user?.get("location")))
            .takeIf { it.second.isNotBlank() && it.second != "desconhecido" },
        (trRaw("Estado emocional") to mStr(user?.get("emotional_status")))
            .takeIf { it.second.isNotBlank() },
        (trRaw("Tags") to mStr(user?.get("tags"))).takeIf { it.second.isNotBlank() },
        (trRaw("Profissão") to mStr(user?.get("profession"))).takeIf { it.second.isNotBlank() },
    )

    if (loading && user == null) {
        Box(Modifier.fillMaxSize().background(Color.Black), contentAlignment = Alignment.Center) {
            LoadingBox(Modifier.fillMaxSize())
        }
        return
    }
    if (user == null && profileError != null) {
        Column(
            Modifier.fillMaxSize().background(Color.Black).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(profileError.orEmpty(), color = Color(0xFFEF4444), fontSize = 14.sp)
            Spacer(Modifier.height(16.dp))
            TextButton(onClick = onBack) { Text(trRaw("Voltar"), color = Color.White) }
        }
        return
    }
    if (blockedByOwner) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            GlassCircleButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    trRaw("Voltar"), tint = Color.White, modifier = Modifier.size(18.dp),
                )
            }
            Column(
                Modifier.align(Alignment.Center).padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Default.Shield, null, tint = Color(0xFFF87171), modifier = Modifier.size(56.dp))
                Spacer(Modifier.height(16.dp))
                Text(trRaw("Você foi bloqueado"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(
                    trRaw("${user?.get("name") ?: trRaw("Este usuário")} bloqueou você."),
                    color = Color(0xFF9CA3AF), fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                )
            }
        }
        return
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        Column(Modifier.fillMaxSize()) {
            // ══ Scroll principal ════════════════════════════════════
            Column(
                Modifier.weight(1f).verticalScroll(rememberScrollState()),
            ) {
                // ── Header: capa + botões + avatar ──────────────────
                Box(
                    Modifier.fillMaxWidth().height(520.dp)
                        .background(Color(0xFF121214)),
                ) {
                    coil.compose.AsyncImage(
                        model = coverUrl, contentDescription = trRaw("Capa"),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                    )
                    // Botões topo
                    Row(
                        Modifier.fillMaxWidth().statusBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GlassCircleButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                trRaw("Voltar"), tint = Color.White, modifier = Modifier.size(18.dp),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (isSelf) {
                                // Editar perfil → tela de edição do app
                                GlassCircleButton(onClick = onEditProfile) {
                                    Icon(Icons.Default.Edit, trRaw("Editar"), tint = Color.White,
                                        modifier = Modifier.size(16.dp))
                                }
                            }
                            GlassCircleButton(onClick = { showMenu = true }) {
                                Icon(Icons.Default.MoreVert, trRaw("Mais"), tint = Color.White,
                                    modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    // Avatar central na base da capa — anel dourado→ciano
                    Box(
                        Modifier.align(Alignment.BottomCenter)
                            .offset(y = 56.dp)
                            .size(112.dp),
                    ) {
                        Box(
                            Modifier.fillMaxSize().padding(3.dp)
                                .clip(CircleShape)
                                .background(
                                    androidx.compose.ui.graphics.Brush.sweepGradient(
                                        listOf(
                                            Color(0xFFFFD700), Color(0xFF00F0FF),
                                            Color(0xFFFFD700),
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                Modifier.fillMaxSize().border(
                                    2.dp, Color.Black, CircleShape,
                                ).clip(CircleShape).background(Color(0xFF121214)),
                                contentAlignment = Alignment.Center,
                            ) {
                                coil.compose.AsyncImage(
                                    model = avatarUrl, contentDescription = userId,
                                    modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                )
                            }
                        }
                        // Quadro do avatar, por cima da foto
                        frameId?.let { fid ->
                            AvatarFrameArt(fid, Modifier.align(Alignment.Center).size(124.dp), size = null)
                        }
                        // Badge escudo verificado (canto sup. dir.)
                        Box(
                            Modifier.align(Alignment.TopEnd).size(22.dp)
                                .clip(CircleShape)
                                .background(Color(0x991A233D))
                                .border(1.dp, Color(0xFF00F0FF), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Shield, null, tint = Color(0xFF00F0FF),
                                modifier = Modifier.size(12.dp))
                        }
                        // Bandeira do país (canto inf. dir.)
                        val countryCode = (mStr(user?.get("country")).ifBlank { "br" })
                            .lowercase().take(2)
                        Box(
                            Modifier.align(Alignment.BottomEnd).size(24.dp)
                                .clip(CircleShape)
                                .background(Color(0x99000000))
                                .border(1.dp, Color(0x33FFD700), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            coil.compose.AsyncImage(
                                model = "https://flagcdn.com/$countryCode.svg",
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            )
                        }
                    }
                }

                // ── Corpo: nome, id, badges, stats, top fans, abas ──
                Column(
                    Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                        .padding(top = 64.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Nome dourado + VIP + status online
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            user?.let { mStr(it["name"]) } ?: userId,
                            color = Color(0xFFE1CA7A), fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                        )
                        if (mBool(user?.get("isVIP"))) {
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.Default.Star, "VIP", tint = Color(0xFFE1CA7A),
                                modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(8.dp))
                        // Pill online / última vez
                        val onlinePill = if (isOnline == true) {
                            trRaw("Online agora") to true
                        } else if (lastSeen.isNotBlank()) {
                            trf("Visto {0}", lastSeen.take(10)) to false
                        } else trRaw("Offline") to false
                        Row(
                            Modifier.clip(RoundedCornerShape(999.dp))
                                .background(
                                    if (onlinePill.second) Color(0x1A22C55E)
                                    else Color(0x1A6B7280)
                                )
                                .border(
                                    1.dp,
                                    if (onlinePill.second) Color(0x3322C55E)
                                    else Color(0x336B7280),
                                    RoundedCornerShape(999.dp),
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(6.dp).clip(CircleShape)
                                    .background(
                                        if (onlinePill.second) Color(0xFF4ADE80)
                                        else Color(0xFF9CA3AF)
                                    ),
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                onlinePill.first, fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (onlinePill.second) Color(0xFF4ADE80)
                                else Color(0xFF9CA3AF),
                            )
                        }
                    }

                    // ID + copiar
                    Row(
                        Modifier.padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            trRaw("ID: $userId"), color = Color(0xFF9CA3AF), fontSize = 14.sp,
                        )
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Default.Link, trRaw("Copiar ID"),
                            tint = Color(0xFF6B7280), modifier = Modifier.size(14.dp)
                                .clickable {
                                    clipboard.setPrimaryClip(
                                        android.content.ClipData.newPlainText(trRaw("id"), userId)
                                    )
                                },
                        )
                    }

                    // Badges: idade/gênero + nível
                    Row(
                        Modifier.padding(top = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val gender = mStr(user?.get("gender"))
                        val age = mNum(user?.get("age"))
                        if (gender.isNotBlank() || age > 0) {
                            val isMale = gender == "male"
                            Row(
                                Modifier.clip(RoundedCornerShape(6.dp))
                                    .background(if (isMale) Color(0xFF3B82F6) else Color(0xFFEC4899))
                                    .padding(horizontal = 8.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    if (isMale) "♂" else "♀",
                                    color = Color.White, fontSize = 11.sp,
                                )
                                if (age > 0) {
                                    Spacer(Modifier.width(3.dp))
                                    Text("$age", color = Color.White,
                                        fontSize = 11.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                        LevelBadgeCompose(mNum(user?.get("level")).coerceAtLeast(1))
                    }

                    // Divisor + localização
                    Box(
                        Modifier.padding(vertical = 14.dp).width(1.dp).height(12.dp)
                            .background(Color(0xFF1F2937)),
                    )
                    Text(
                        locationText, color = Color(0xFF9CA3AF), fontSize = 12.sp,
                    )
                }

                // ── Stats 4 colunas ─────────────────────────────────
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0x331C1C1E))
                        .border(1.dp, Color(0x05FFFFFF), RoundedCornerShape(16.dp))
                        .padding(vertical = 12.dp),
                ) {
                    StatCell(Modifier.weight(1f), fmtCount(mNum(user?.get("fans"))), trRaw("Fans")) {
                        onOpenFans(userId)
                    }
                    StatCell(Modifier.weight(1f),
                        fmtCount(mNum(user?.get("following")).coerceAtLeast(0)), trRaw("Seguindo")) {
                        onOpenFollowing(userId)
                    }
                    StatCell(Modifier.weight(1f), fmtCount(mNum(user?.get("receptores"))), trRaw("Receptores"))
                    StatCell(Modifier.weight(1f), fmtCount(mNum(user?.get("enviados"))), trRaw("Enviados"))
                }

                // ── Barra Principais fãs ─────────────────────────────
                Row(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                listOf(Color(0xFF1C1C1E), Color(0xFF161618), Color(0x4D000000))
                            )
                        )
                        .border(1.dp, Color(0x4DE1CA7A), RoundedCornerShape(12.dp))
                        .clickable { onOpenTopFans(userId) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (topFans.isNotEmpty()) {
                            Row {
                                topFans.take(3).forEachIndexed { i, fan ->
                                    coil.compose.AsyncImage(
                                        model = mStr(fan["avatarUrl"]).ifBlank {
                                            mStr(fan["avatar"])
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp)
                                            .offset(x = (-i * 14).dp)
                                            .border(2.dp, Color(0xFFE1CA7A), CircleShape)
                                            .clip(CircleShape)
                                            .background(Color.Black),
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                    )
                                }
                            }
                            Spacer(Modifier.width(14.dp))
                        }
                        Text(
                            trRaw("Principais fãs"), color = Color(0xFFE1CA7A),
                            fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        )
                    }
                    Icon(Icons.Default.ChevronRight, null,
                        tint = Color(0x99E1CA7A), modifier = Modifier.size(20.dp))
                }

                // ── Abas Obras / Curtidas / Detalhes ─────────────────
                Row(
                    Modifier.fillMaxWidth().padding(top = 16.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    ProfileTab(trRaw("Obras"), Icons.Default.PlayCircle, activeTab == 0) { activeTab = 0 }
                    ProfileTab(trRaw("Curtidas"), Icons.Default.Favorite, activeTab == 1) { activeTab = 1 }
                    ProfileTab(trRaw("Detalhes"), Icons.Default.Info, activeTab == 2) { activeTab = 2 }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF111827)))

                // ── Conteúdo da aba ─────────────────────────────────
                when (activeTab) {
                    0 -> PhotoGrid(obras, loadingObras, trRaw("Nenhuma obra ainda.")) { list, idx ->
                        viewerPhotos = list.map { it.url } to idx
                    }
                    1 -> PhotoGrid(curtidas, loadingCurtidas, trRaw("Nenhuma curtida ainda.")) { list, idx ->
                        viewerPhotos = list.map { it.url } to idx
                    }
                    else -> {
                        if (detailItems.isEmpty()) {
                            Box(Modifier.fillMaxWidth().height(160.dp),
                                contentAlignment = Alignment.Center) {
                                Text(trRaw("Nenhum detalhe informado."), color = Color(0xFF6B7280),
                                    fontSize = 14.sp)
                            }
                        } else {
                            Column(
                                Modifier.fillMaxWidth().padding(vertical = 16.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1C1C1E))
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Text(trRaw("Informações do perfil"), color = Color.White,
                                    fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                detailItems.forEach { (label, value) ->
                                    Row {
                                        Text(label, color = Color(0xFF9CA3AF),
                                            fontSize = 14.sp,
                                            modifier = Modifier.width(110.dp))
                                        Text(value, color = Color.White, fontSize = 14.sp,
                                            modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(110.dp))
            }

            // ══ Footer fixo: Seguir + Conversar (só se NÃO for o próprio) ══
            if (!isSelf) {
                Row(
                    Modifier.fillMaxWidth()
                        .background(Color.Black)
                        .border(width = 1.dp, color = Color(0x801F2937))
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Button(
                        onClick = { toggleFollow() },
                        enabled = !followPending,
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isFollowing) Color(0xFF2F2F36)
                            else Color(0xFF9333EA),
                        ),
                    ) {
                        Text(
                            when {
                                followPending -> "..."
                                isFollowing -> trRaw("Seguindo")
                                else -> trRaw("Seguir")
                            },
                            color = if (isFollowing) Color(0xFFC9C7D4) else Color.White,
                            fontWeight = FontWeight.Bold, fontSize = 15.sp,
                        )
                    }
                    Button(
                        onClick = { onOpenChat(userId) },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9333EA)),
                    ) {
                        Text(trRaw("Conversar"), color = Color.White,
                            fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
        }

        // ══ Modal de ações — MESMO BlockReportModal do web
        // (3-pontinhos do BroadcasterProfileScreen.tsx) ══
        BlockReportModal(
            isOpen = showMenu,
            blockStatus = blockStatus,
            onClose = { showMenu = false },
            onUnfriend = if (!isSelf && isFollowing) {
                { showMenu = false; toggleFollow() }
            } else null,
            onBlock = ::blockUser,
            onReport = ::reportUser,
        )

        profileActionError?.let {
            Text(
                it, color = Color(0xFFF87171), fontSize = 12.sp,
                modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 20.dp, vertical = 96.dp),
            )
        }

        // ══ Badge AO VIVO (canto inferior direito — clicável) ══
        if (isLive && streamIdLive.isNotBlank()) {
            Row(
                Modifier.align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = if (isSelf) 24.dp else 90.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFF22C55E))
                    .clickable { onOpenStream(streamIdLive) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(7.dp).clip(CircleShape).background(Color.White))
                Spacer(Modifier.width(6.dp))
                Text(trRaw("AO VIVO"), color = Color.White, fontSize = 11.sp,
                    fontWeight = FontWeight.Black)
            }
        }
    }

    // Viewer de fotos em tela cheia
    viewerPhotos?.let { (photos, idx) ->
        FullScreenPhotoViewer(
            photos = photos, initialIndex = idx, onClose = { viewerPhotos = null },
        )
    }
}

@Composable
private fun GlassCircleButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier.size(36.dp).clip(CircleShape)
            .background(Color(0x66000000))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun StatCell(
    modifier: Modifier,
    value: String,
    label: String,
    onClick: (() -> Unit)? = null,
) {
    Column(
        modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = Color(0xFF9CA3AF), fontSize = 12.sp)
    }
}

@Composable
private fun LevelBadgeCompose(level: Int) {
    val (bg, border, text) = when {
        level >= 41 -> Triple(
            androidx.compose.ui.graphics.Brush.linearGradient(
                listOf(Color(0xFFFFE4E6), Color(0xFFF43F5E), Color(0xFF9F1239))),
            Color(0xFFFCA5A5), Color.White)
        level >= 21 -> Triple(
            androidx.compose.ui.graphics.Brush.linearGradient(
                listOf(Color(0xFFFFFBEB), Color(0xFFF59E0B), Color(0xFF78350F))),
            Color(0xFFFDE047), Color.White)
        level >= 11 -> Triple(
            androidx.compose.ui.graphics.Brush.linearGradient(
                listOf(Color(0xFFFFEDD5), Color(0xFFD97706), Color(0xFF7C2D12))),
            Color(0xFFFED7AA), Color.White)
        else -> Triple(
            androidx.compose.ui.graphics.Brush.linearGradient(
                listOf(Color(0xFFF3F4F6), Color(0xFFE5E7EB), Color(0xFFD1D5DB))),
            Color(0xFF9CA3AF), Color(0xFF374151))
    }
    Row(
        Modifier.clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(999.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Default.Star, null, tint = text.copy(alpha = 0.8f),
            modifier = Modifier.size(11.dp))
        Spacer(Modifier.width(3.dp))
        Text(trRaw("Lvl. $level"), color = text, fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun ProfileTab(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.clickable(onClick = onClick).padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = if (isActive) Color.White else Color(0xFF6B7280),
                modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, color = if (isActive) Color.White else Color(0xFF6B7280),
                fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        Spacer(Modifier.height(6.dp))
        Box(
            Modifier.width(32.dp).height(3.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(if (isActive) Color(0xFFD900FF) else Color.Transparent),
        )
    }
}

@Composable
private fun PhotoGrid(
    photos: List<ProfilePhoto>,
    loading: Boolean,
    emptyText: String,
    onOpen: (List<ProfilePhoto>, Int) -> Unit,
) {
    if (loading) {
        Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF8A3FFC), modifier = Modifier.size(28.dp))
        }
        return
    }
    if (photos.isEmpty()) {
        Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
            Text(emptyText, color = Color(0xFF6B7280), fontSize = 14.sp)
        }
        return
    }
    val cols = 3
    Column(Modifier.fillMaxWidth().padding(top = 12.dp)) {
        photos.chunked(cols).forEach { row ->
            Row(Modifier.fillMaxWidth()) {
                row.forEach { p ->
                    val idx = photos.indexOf(p)
                    Box(
                        Modifier.weight(1f).aspectRatio(3f / 4f)
                            .padding(1.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color(0xFF2C2C2E))
                            .clickable { onOpen(photos, idx) },
                        contentAlignment = Alignment.Center,
                    ) {
                        coil.compose.AsyncImage(
                            model = p.url, contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        )
                        // gradiente inferior + likes
                        Box(
                            Modifier.fillMaxWidth().fillMaxHeight(0.35f)
                                .align(Alignment.BottomCenter)
                                .background(
                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                        listOf(Color.Transparent, Color(0x99000000))
                                    )
                                ),
                        )
                        Row(
                            Modifier.align(Alignment.BottomStart).padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                Icons.Default.Favorite, null,
                                tint = if (p.isLiked) Color(0xFFEF4444) else Color.White,
                                modifier = Modifier.size(12.dp),
                            )
                            Spacer(Modifier.width(3.dp))
                            Text(fmtCount(p.likes), color = Color.White,
                                fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        if (p.isVideo) {
                            Icon(Icons.Default.PlayCircle, trRaw("Vídeo"), tint = Color.White,
                                modifier = Modifier.size(22.dp).align(Alignment.Center))
                        }
                    }
                }
                repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Editar perfil (EditProfileScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun EditProfileScreen(onBack: () -> Unit) {
    val me by AuthStore.user.collectAsState()
    var name by remember { mutableStateOf(me?.name ?: "") }
    var bio by remember { mutableStateOf(me?.bio ?: "") }
    var saving by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Editar Perfil"), onBack) {
            TextButton(onClick = {
                saving = true
                scope.launch {
                    try {
                        ApiClient.api.updateUser(me?.id ?: "", mapOf("name" to name, "bio" to bio))
                        msg = trRaw("Perfil atualizado!")
                    } catch (_: Exception) {
                        msg = trRaw("Erro ao salvar")
                    }
                    saving = false
                }
            }, enabled = !saving) {
                Text(if (saving) "..." else trRaw("Salvar"), color = AccentPink, fontWeight = FontWeight.Bold)
            }
        }
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text(trRaw("Nome")) }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                colors = fieldColors(),
            )
            OutlinedTextField(
                value = bio, onValueChange = { bio = it },
                label = { Text(trRaw("Bio")) }, modifier = Modifier.fillMaxWidth().height(100.dp),
                colors = fieldColors(),
            )
            msg?.let { Text(it, color = AccentCyan, fontSize = 13.sp) }
        }
    }
}

@Composable
internal fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = AccentPink,
    unfocusedBorderColor = Color(0x1AFFFFFF),
    focusedLabelColor = AccentPink,
    unfocusedLabelColor = TextMuted,
    cursorColor = AccentPink,
)

// ══════════════════════════════════════════════════════════════════
// Configurações (SettingsScreen web — lista plana igual ao site)
// ══════════════════════════════════════════════════════════════════
@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onLogout: () -> Unit,
    onOpenRoute: (String) -> Unit = {},
) {
    val me by AuthStore.user.collectAsState()
    val scope = rememberCoroutineScope()

    fun togglePref(key: String, newVal: Boolean, apply: (User) -> User) {
        val original = me ?: return
        AuthStore.updateUser(apply(original))
        scope.launch {
            try {
                val res = ApiClient.api.updateUser(original.id, mapOf(key to newVal))
                val fresh = res["user"] ?: res["data"]
                if (fresh != null) {
                    AuthStore.updateUser(
                        com.google.gson.Gson().fromJson(
                            com.google.gson.Gson().toJson(fresh), User::class.java,
                        ),
                    )
                }
            } catch (_: Exception) {
                AuthStore.updateUser(original)
            }
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Configurações"), onBack)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            // ── Toggle: prévia das transmissões (igual ao topo do web) ──
            SettingsToggleRow(
                icon = Icons.Default.PlayCircle,
                title = trRaw("Mostrar prévia das transmissões"),
                desc = trRaw("Ative para ver a transmissão passando direto nos cards, sem precisar entrar na live."),
                checked = me?.streamPreviewEnabled == true,
                onToggle = { v ->
                    togglePref("streamPreviewEnabled", v) { u -> u.copy(streamPreviewEnabled = v) }
                },
            )

            // ── Itens de menu (mesma ordem do web) ──
            SettingsNavRow(Icons.Default.Link, trRaw("Contas Conectadas")) { onOpenRoute("connected-accounts") }
            SettingsNavRow(Icons.Default.Notifications, trRaw("Configurações de notificação")) { onOpenRoute("notification-settings") }
            SettingsNavRow(Icons.Default.CardGiftcard, trRaw("Notificações de Presente")) { onOpenRoute("gift-notifications") }
            SettingsNavRow(Icons.Default.Email, trRaw("Convite privado ao vivo")) { onOpenRoute("private-live-settings") }
            SettingsNavRow(Icons.Default.Lock, trRaw("Configurações de privacidade")) { onOpenRoute("privacy-settings") }
            SettingsNavRow(Icons.Default.CreditCard, trRaw("Informações de Ganhos")) { onOpenRoute("earnings-info") }
            SettingsNavRow(Icons.Default.Language, trRaw("Idioma")) { onOpenRoute("language") }
            SettingsNavRow(Icons.Default.Copyright, trRaw("Direitos Autorais")) { onOpenRoute("copyright") }
            SettingsNavRow(Icons.Default.Smartphone, trRaw("Versão do aplicativo")) { onOpenRoute("app-version") }
            SettingsNavRow(Icons.Default.Search, trRaw("Ajuste de Zoom")) { onOpenRoute("zoom-settings") }
            SettingsNavRow(Icons.Default.Delete, trRaw("Excluir Conta"), destructive = true) { onOpenRoute("delete-account") }

            // ── Toggle: proteção de tela (igual ao fim da lista do web) ──
            SettingsToggleRow(
                icon = Icons.Default.Lock,
                title = trRaw("Bloquear prints e gravação de tela"),
                desc = trRaw("Ao marcar, quem tentar tirar print ou gravar a tela verá tudo preto (no app Android). Também bloqueia salvar, copiar, baixar ou compartilhar sua foto e seus vídeos — inclusive por bot do Telegram. A live continua podendo ser compartilhada."),
                checked = me?.screenSecurityEnabled == true,
                onToggle = { v ->
                    togglePref("screenSecurityEnabled", v) { u -> u.copy(screenSecurityEnabled = v) }
                },
            )
        }

        // ── Footer: botão Sair (vermelho #EA334D, rounded-full) ──
        Box(Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 32.dp)) {
            Button(
                onClick = onLogout,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(26.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA334D)),
            ) {
                Text(trRaw("Sair"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private val SettingsIconGray = Color(0xFFD1D5DB)
private val SettingsChevronGray = Color(0xFF52525B)
private val SettingsDescGray = Color(0xFF71717A)
private val SettingsRed = Color(0xFFEF4444)

@Composable
private fun SettingsNavRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    destructive: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon, null,
            tint = if (destructive) SettingsRed else SettingsIconGray,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(16.dp))
        Text(
            label,
            color = if (destructive) SettingsRed else Color.White,
            fontSize = 15.sp,
            modifier = Modifier.weight(1f),
        )
        if (!destructive) {
            Icon(Icons.Default.ChevronRight, null, tint = SettingsChevronGray, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    desc: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Row(Modifier.weight(1f)) {
            Icon(icon, null, tint = SettingsIconGray, modifier = Modifier.size(20.dp).padding(top = 1.dp))
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, color = Color.White, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Text(desc, color = SettingsDescGray, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.width(16.dp))
        LiveSwitch(checked = checked, onCheckedChange = onToggle)
    }
}

// Switch custom igual ao CustomSwitch do web: 46x26, trilho teal #00DADE,
// bolinha branca 18dp.
@Composable
private fun LiveSwitch(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Box(
        Modifier.size(width = 46.dp, height = 26.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(if (checked) Color(0xFF00DADE) else Color(0xFF3E4146))
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .size(18.dp)
                .align(
                    androidx.compose.ui.BiasAlignment(
                        horizontalBias = if (checked) 1f else -1f,
                        verticalBias = 0f,
                    ),
                )
                .padding(horizontal = 4.dp)
                .clip(CircleShape)
                .background(Color.White),
        )
    }
}

// ══════════════════════════════════════════════════════════════════
// Lista de bloqueados (BlockListScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun BlockListScreen(
    onBack: () -> Unit,
    onOpenUser: (String) -> Unit = {},
) {
    var users by remember { mutableStateOf<List<User>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var pendingUnblocks by remember { mutableStateOf<Set<String>>(emptySet()) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            users = ApiClient.api.getBlockList()
            error = null
        } catch (e: Exception) {
            error = e.message ?: trRaw("Não foi possível carregar a lista de bloqueio.")
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Lista de Bloqueio"), onBack)
        error?.let {
            Text(it, color = DangerRed, fontSize = 13.sp, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
        }
        if (loading) LoadingBox(Modifier.fillMaxSize())
        else if (users.isEmpty()) {
            EmptyState(Icons.Default.Block, trRaw("Você não bloqueou ninguém."))
        } else {
            LazyColumn {
                items(users, key = { it.id }) { u ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            Modifier.weight(1f).clickable { onOpenUser(u.id) },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            UserAvatar(u, size = 56.dp)
                            Spacer(Modifier.width(16.dp))
                            Column {
                            Text(u.name, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                Text(trRaw("ID: ${u.id}"), color = TextSecondary, fontSize = 13.sp)
                            }
                        }
                        TextButton(
                            enabled = u.id !in pendingUnblocks,
                            onClick = {
                            error = null
                            pendingUnblocks = pendingUnblocks + u.id
                            scope.launch {
                                try {
                                    val response = ApiClient.api.unblockUser(u.id)
                                    check(response["success"] == true) {
                                        response["error"]?.toString() ?: trRaw("Não foi possível desbloquear este usuário.")
                                    }
                                    users = users.filterNot { it.id == u.id }
                                } catch (e: Exception) {
                                    error = e.message ?: trRaw("Não foi possível desbloquear este usuário.")
                                } finally {
                                    pendingUnblocks = pendingUnblocks - u.id
                                }
                            }
                        },
                        ) {
                            Text(
                                if (u.id in pendingUnblocks) "..." else trRaw("Desbloquear"),
                                color = AccentPink, fontSize = 13.sp,
                            )
                        }
                    }
                    Hairline(Modifier.padding(start = 72.dp))
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// Proteção de avatar (AvatarProtectionScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun AvatarProtectionScreen(onBack: () -> Unit) {
    var enabled by remember { mutableStateOf(false) }
    var savedEnabled by remember { mutableStateOf(false) }
    var loading by remember { mutableStateOf(true) }
    var saving by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val me by AuthStore.user.collectAsState()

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
            val response = ApiClient.api.getAvatarProtection(userId)
            val isEnabled = response["isEnabled"] as? Boolean
                ?: throw IllegalStateException("A API não informou o estado da proteção.")
            enabled = isEnabled
            savedEnabled = isEnabled
        } catch (e: Exception) {
            error = e.message ?: "Não foi possível carregar a proteção de avatar."
        } finally {
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, trRaw("Voltar"), tint = TextPrimary)
            }
            Text(trRaw("Proteção de avatar"), color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            TextButton(
                enabled = !loading && !saving && error == null && enabled != savedEnabled,
                onClick = {
                    val userId = me?.id ?: return@TextButton
                    saving = true
                    error = null
                    scope.launch {
                        try {
                            val response = ApiClient.api.setAvatarProtection(
                                userId, mapOf("isEnabled" to enabled),
                            )
                            check(response["success"] == true) {
                                response["error"]?.toString() ?: trRaw("Falha ao salvar a configuração.")
                            }
                            val userData = response["user"]
                                ?: throw IllegalStateException("A API não retornou o usuário atualizado.")
                            val updatedUser = com.google.gson.Gson().fromJson(
                                com.google.gson.Gson().toJson(userData), User::class.java,
                            )
                            AuthStore.updateUser(updatedUser)
                            savedEnabled = enabled
                            onBack()
                        } catch (e: Exception) {
                            error = e.message ?: trRaw("Não foi possível salvar a proteção de avatar.")
                        } finally {
                            saving = false
                        }
                    }
                }
            ) {
                Text(if (saving) trRaw("Salvando...") else trRaw("Salvar"), color = TextPrimary, fontSize = 16.sp)
            }
        }
        Box(
            Modifier.fillMaxSize().background(Color(0xFF111111)),
            contentAlignment = Alignment.Center,
        ) {
            if (loading) {
                LoadingBox(Modifier.fillMaxSize())
            } else {
                Column(
                    Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        Modifier.padding(top = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier.size(160.dp).clip(CircleShape)
                                .background(Brush.sweepGradient(listOf(AccentPink, AccentBlue, AccentPink))),
                            contentAlignment = Alignment.Center,
                        ) {
                            UserAvatarUrl(
                                me?.avatarUrl ?: me?.avatar, me?.name,
                                modifier = Modifier.size(152.dp).border(4.dp, Color.Black, CircleShape),
                                size = 152.dp,
                            )
                        }
                        Spacer(Modifier.height(24.dp))
                        Text(trRaw("Proteja seu avatar"), color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            trRaw("Ative a proteção para evitar que outras pessoas usem sua foto de perfil, prevenindo golpes e perfis falsos."),
                            color = TextSecondary, fontSize = 14.sp,
                        )
                    }
                    error?.let {
                        Text(it, color = DangerRed, fontSize = 13.sp)
                    }
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .background(BgCard).padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(trRaw("Ativar proteção de avatar"), color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = enabled,
                            onCheckedChange = { enabled = it },
                            enabled = error == null && !saving,
                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF9333EA)),
                        )
                    }
                }
            }
        }
    }
}

// ══════════════════════════════════════════════════════════════════
// FAQ (FAQScreen web)
// ══════════════════════════════════════════════════════════════════
@Composable
fun FAQScreen(onBack: () -> Unit) {
    val faqs = listOf(
        trRaw("Como ganho diamantes?") to trRaw("Você ganha diamantes quando viewers enviam presentes durante suas lives."),
        trRaw("Como funciona o saque?") to trRaw("Acesse Carteira → Ganhos e solicite o saque via Pix ou transferência bancária."),
        trRaw("O que é o nível VIP?") to trRaw("O VIP dá benefícios como badge exclusivo, mais visibilidade e gifts especiais."),
        trRaw("Como funcionam os presentes?") to trRaw("Durante uma live, viewers podem enviar presentes que viram diamantes para o streamer."),
        trRaw("Posso transmitir pelo celular?") to trRaw("Sim! Use o app nativo ou o site para iniciar sua live com câmera e efeitos."),
    )
    var openIdx by remember { mutableStateOf<Int?>(null) }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar(trRaw("Perguntas Frequentes"), onBack)
        LazyColumn(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(faqs.size) { i ->
                val (q, a) = faqs[i]
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(BgCard)
                        .clickable { openIdx = if (openIdx == i) null else i }
                        .padding(14.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(q, color = TextPrimary, fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
                        Icon(
                            if (openIdx == i) Icons.Default.Check else Icons.Default.Person,
                            null, tint = TextFaint, modifier = Modifier.size(16.dp),
                        )
                    }
                    if (openIdx == i) {
                        Spacer(Modifier.height(8.dp))
                        Text(a, color = TextSecondary, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
