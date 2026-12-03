package com.livego.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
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
import coil.compose.AsyncImage
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.Streamer
import com.livego.app.ui.components.UserAvatarUrl
import com.livego.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Abas idênticas ao MainScreen web (i18n pt-BR)
private val TABS = listOf(
    "popular" to "Popular", "followed" to "Seguindo", "nearby" to "Perto",
    "pk" to "PK", "new" to "Novo", "voiceChat" to "Voz",
    "music" to "Música", "dance" to "Dança", "private" to "Privada",
)

// Normalização país→código ISO (igual ao MainScreen.tsx)
private val COUNTRY_NAME_TO_CODE = mapOf(
    "portugal" to "pt", "brasil" to "br", "argentina" to "ar",
    "estados unidos" to "us", "espanha" to "es", "mexico" to "mx",
    "italia" to "it", "franca" to "fr", "alemanha" to "de",
    "reino unido" to "gb", "canada" to "ca", "japao" to "jp",
    "coreia do sul" to "kr", "india" to "in", "angola" to "ao",
    "mocambique" to "mz", "cabo verde" to "cv", "colombia" to "co",
    "chile" to "cl", "peru" to "pe", "venezuela" to "ve",
)

private fun countryCodeOf(raw: String?): String {
    val c = (raw ?: "").lowercase().trim()
    return if (c.length > 2) COUNTRY_NAME_TO_CODE[c] ?: "" else c
}

/**
 * Home — réplica do MainScreen.tsx web:
 * Header glass "Livenza" + sino/bandeira/busca, abas de texto,
 * grid 2 colunas de cards quadrados com prévia/gradiente/cadeado,
 * bottom nav estilo FooterNav (home, vídeo, GO LIVE roxo, mensagens, perfil).
 */
@Composable
fun HomeScreen(
    onOpenStream: (String) -> Unit,
    onGoLive: () -> Unit,
    onMessages: () -> Unit,
    onProfile: () -> Unit,
    onExplore: () -> Unit,
    onSearch: () -> Unit,
    onOpenVoiceRoom: (String) -> Unit = {},
    onOpenNotifications: () -> Unit = {},
) {
    var category by remember { mutableStateOf("popular") }
    var streams by remember { mutableStateOf<List<Streamer>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val user by AuthStore.user.collectAsState()

    fun load() {
        scope.launch {
            loading = true
            try {
                val res = ApiClient.api.getLiveStreamers(
                    category = category,
                    userId = user?.id?.ifEmpty { null },
                )
                streams = res.data?.streams?.filter {
                    it.isLive != false && it.streamStatus != "ended"
                } ?: emptyList()
            } catch (_: Exception) {
                streams = emptyList()
            } finally {
                loading = false
            }
        }
    }

    LaunchedEffect(category) { load() }
    // Auto-refresh a cada 30s (igual ao web)
    LaunchedEffect(category) {
        while (true) { delay(30_000); load() }
    }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        // ── Header (glass) — igual Header.tsx ──────────────────────
        Row(
            Modifier.fillMaxWidth().height(64.dp)
                .background(GlassSurface)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Livenza",
                fontSize = 26.sp, fontWeight = FontWeight.Bold,
                color = GoldLight,
            )
            Spacer(Modifier.weight(1f))
            // Sino de notificações
            IconButton(onClick = onOpenNotifications, modifier = Modifier.size(40.dp)) {
                Icon(
                    Icons.Outlined.Notifications, "Notificações",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(24.dp),
                )
            }
            // Bandeira do país / globo
            IconButton(onClick = onSearch, modifier = Modifier.size(40.dp)) {
                val cc = countryCodeOf(user?.country)
                if (cc.isNotEmpty()) {
                    AsyncImage(
                        model = "https://flagcdn.com/w40/$cc.png",
                        contentDescription = "País",
                        modifier = Modifier.size(24.dp).clip(RoundedCornerShape(4.dp)),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Icon(
                        Icons.Outlined.Public, "Região",
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            // Busca
            IconButton(onClick = onSearch, modifier = Modifier.size(40.dp)) {
                Icon(
                    Icons.Outlined.Search, "Buscar",
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        // ── Abas de texto (igual <nav> do MainScreen) ──────────────
        LazyRow(
            Modifier.fillMaxWidth()
                .border(width = 1.dp, color = Color.White.copy(alpha = 0.02f))
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            contentPadding = PaddingValues(vertical = 14.dp),
        ) {
            items(TABS) { (code, label) ->
                val active = category == code
                Text(
                    label,
                    fontSize = 15.sp,
                    fontWeight = if (active) FontWeight.Medium else FontWeight.Light,
                    color = if (active) Color.White else TabInactive,
                    modifier = Modifier.clickable { category = code },
                )
            }
        }

        // ── Grid de cards ─────────────────────────────────────────
        Box(Modifier.weight(1f).fillMaxWidth()) {
            if (loading && streams.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentPink)
                }
            } else if (streams.isEmpty()) {
                Column(
                    Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icon(
                        Icons.Outlined.Home, null,
                        tint = Color(0xFF3F3F46),
                        modifier = Modifier.size(72.dp),
                    )
                    Spacer(Modifier.height(20.dp))
                    Text(
                        "Nenhuma live ao vivo encontrada",
                        color = Color(0xFFE4E4E7), fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Quando alguém iniciar uma transmissão, aparecerá aqui",
                        color = Color(0xFF71717A), fontSize = 12.sp,
                        fontWeight = FontWeight.Light,
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(start = 6.dp, end = 6.dp, top = 6.dp, bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(streams, key = { it.id }) { s ->
                        StreamerCardWeb(s) {
                            val sid = s.streamId ?: s.id
                            if ((s.isVoiceRoom == true) || s.streamStatus == "voice_room") {
                                onOpenVoiceRoom(sid)
                            } else {
                                onOpenStream(sid)
                            }
                        }
                    }
                }
            }
        }

        // ── Bottom nav (FooterNav.tsx) ─────────────────────────────
        FooterNavWeb(
            user = user,
            onHome = {},
            onVideo = onExplore,
            onGoLive = onGoLive,
            onMessages = onMessages,
            onProfile = onProfile,
        )
    }
}

// ── Vidro do header/nav (tokens --glass-* do app.css) ────────────────
private val GlassSurface = Color(0x8C16191F)   // hsla(220,14%,10%,0.55)
private val GlassSurfaceStrong = Color(0xB316191F) // hsla(220,14%,8%,0.72)

// ── Card de streamer — réplica do StreamerCard do MainScreen.tsx ─────
@Composable
private fun StreamerCardWeb(s: Streamer, onClick: () -> Unit) {
    val isPrivate = s.isPrivate == true
    val isVoice = (s.isVoiceRoom == true) || s.streamStatus == "voice_room"
    val cc = countryCodeOf(s.country)
    val viewers = s.onlineTotal ?: s.viewerCount ?: s.viewers ?: 0
    val title = s.message?.takeIf { it.isNotBlank() } ?: "Acabei de chegar aqui"
    val thumb = s.coverUrl ?: s.cover ?: s.avatarUrl ?: s.avatar

    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(1f / 1.1f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x66000000))
            .clickable(onClick = onClick),
    ) {
        // Imagem de fundo (avatar/cover em tela cheia)
        AsyncImage(
            model = thumb,
            contentDescription = s.name,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop,
        )
        // Gradiente escuro (from-black via-black/30 to-black/30)
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0f to Color.Black.copy(alpha = 0.3f),
                    0.5f to Color.Black.copy(alpha = 0.3f),
                    1f to Color.Black,
                )
            )
        )

        // 🔒 Sala privada — cadeado dourado no centro
        if (isPrivate) {
            Column(
                Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier.size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .border(2.dp, GoldLight.copy(alpha = 0.8f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.Lock, "Privada",
                        tint = Color(0xFFF2D7A2), modifier = Modifier.size(22.dp),
                    )
                }
                val fee = s.entryFee ?: 0
                if (fee > 0) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        Modifier.clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.7f))
                            .border(1.dp, AccentViolet.copy(alpha = 0.5f), RoundedCornerShape(50))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text("💎", fontSize = 10.sp)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            "$fee", fontSize = 11.sp, fontWeight = FontWeight.Bold,
                            color = Color(0xFFC084FC),
                        )
                    }
                }
            }
        }

        // 🎙️ Badge sala de voz (topo esquerdo)
        if (isVoice && !isPrivate) {
            Row(
                Modifier.align(Alignment.TopStart).padding(6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xB316181D))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier.size(6.dp).clip(CircleShape).background(LiveRed)
                )
                Spacer(Modifier.width(4.dp))
                Text("AO VIVO", color = Color(0xFFEF4444), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                Box(Modifier.width(3.dp).height(10.dp).background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.Videocam, null, tint = GoldLight, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text("Voz", color = Color(0xFFF2D7A2), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Info inferior — título + país + viewers
        Column(
            Modifier.align(Alignment.BottomCenter).fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.55f to Color.Black.copy(alpha = 0.5f),
                        1f to Color.Black.copy(alpha = 0.95f),
                    )
                )
                .padding(start = 10.dp, end = 10.dp, top = 20.dp, bottom = 12.dp),
        ) {
            Text(
                title,
                color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Bandeira + país
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    if (cc.isNotEmpty()) {
                        AsyncImage(
                            model = "https://flagcdn.com/w20/$cc.png",
                            contentDescription = null,
                            modifier = Modifier.size(14.dp).clip(RoundedCornerShape(2.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Icon(
                            Icons.Outlined.Public, null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(14.dp),
                        )
                    }
                    Spacer(Modifier.width(4.dp))
                    Text(
                        countryNameOf(s.country),
                        color = CountryGold, fontSize = 11.sp, fontWeight = FontWeight.Medium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis,
                    )
                }
                // Barras de sinal + viewers
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SignalBars()
                    Spacer(Modifier.width(4.dp))
                    Text(
                        viewers.toString(),
                        color = Color(0xFFE4E4E7), fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

// Barras de sinal do card (igual ao indicador do MainScreen web)
@Composable
private fun SignalBars() {
    val heights = listOf(3f, 4.5f, 6f, 7.5f)
    val colors = listOf(SignalGold, SignalGold, SignalGold, Color(0xFF52525B))
    Row(
        Modifier.height(8.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        heights.forEachIndexed { i, h ->
            Box(
                Modifier.width(1.5.dp).height(h.dp)
                    .background(colors[i], RoundedCornerShape(0.3.dp))
            )
        }
    }
}

private val COUNTRY_NAMES = mapOf(
    "br" to "Brasil", "us" to "Estados Unidos", "pt" to "Portugal",
    "mx" to "México", "cl" to "Chile", "pe" to "Peru", "ve" to "Venezuela",
    "es" to "Espanha", "it" to "Itália", "fr" to "França", "de" to "Alemanha",
    "gb" to "Reino Unido", "ca" to "Canadá", "jp" to "Japão", "kr" to "Coreia do Sul",
    "in" to "Índia", "ao" to "Angola", "mz" to "Moçambique", "cv" to "Cabo Verde",
)

private fun countryNameOf(raw: String?): String {
    val c = (raw ?: "").lowercase().trim()
    if (c.isEmpty()) return "Global"
    val code = if (c.length > 2) COUNTRY_NAME_TO_CODE[c] ?: "" else c
    return COUNTRY_NAMES[code] ?: c.uppercase()
}

// ── Bottom nav — réplica do FooterNav.tsx ────────────────────────────
@Composable
private fun FooterNavWeb(
    user: com.livego.app.data.User?,
    onHome: () -> Unit,
    onVideo: () -> Unit,
    onGoLive: () -> Unit,
    onMessages: () -> Unit,
    onProfile: () -> Unit,
) {
    Surface(color = GlassSurfaceStrong) {
        Row(
            Modifier.fillMaxWidth().height(84.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            // AO VIVO (home — só ícone, sem label, igual ao web)
            NavSlot(Modifier.weight(1f), active = true, onClick = onHome) {
                Icon(
                    Icons.Outlined.Home, "Ao vivo",
                    tint = Color.White, modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.height(4.dp))
                Text(" ", fontSize = 10.sp) // placeholder de altura igual ao web
            }

            // VÍDEO
            NavSlot(Modifier.weight(1f), active = false, onClick = onVideo) {
                Icon(
                    Icons.Filled.PlayArrow, "Vídeo",
                    tint = Color(0xFF9CA3AF), modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.height(4.dp))
                Text("VÍDEO", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9CA3AF))
            }

            // GO LIVE (centro — gradiente roxo + AO VIVO glow + dots)
            // altura fixa do slot para o círculo não vazar sobre os vizinhos
            Column(
                Modifier.weight(1f).fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom,
            ) {
                Text(
                    "AO VIVO",
                    fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
                    color = LiveGlowRed,
                )
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier.size(56.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(GoLivePurple1, GoLivePurple2)))
                        .clickable(onClick = onGoLive),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Filled.PlayArrow, "Go Live",
                        tint = Color.White, modifier = Modifier.size(24.dp),
                    )
                }
                Spacer(Modifier.height(4.dp))
                // Pontos pulsantes abaixo do botão
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Box(Modifier.size(5.dp).clip(CircleShape).background(LiveRed))
                    Box(Modifier.size(5.dp).clip(CircleShape).background(LiveRed.copy(alpha = 0.75f)))
                    Box(Modifier.size(5.dp).clip(CircleShape).background(LiveRed.copy(alpha = 0.75f)))
                }
                Spacer(Modifier.height(2.dp))
            }

            // MENSAGEM
            NavSlot(Modifier.weight(1f), active = false, onClick = onMessages) {
                Icon(
                    Icons.Outlined.Email, "Mensagens",
                    tint = Color(0xFF9CA3AF), modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.height(4.dp))
                Text("MENSAGEM", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9CA3AF))
            }

            // PERFIL
            NavSlot(Modifier.weight(1f), active = false, onClick = onProfile) {
                UserAvatarUrl(
                    user?.avatarUrl ?: user?.avatar, user?.name,
                    size = 24.dp,
                    modifier = Modifier.border(1.dp, Color.Gray, CircleShape),
                )
                Spacer(Modifier.height(4.dp))
                Text("PERFIL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9CA3AF))
            }
        }
    }
}

@Composable
private fun NavSlot(
    modifier: Modifier,
    active: Boolean,
    onClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom,
        content = content,
    )
}
