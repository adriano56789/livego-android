package com.livego.app.ui.home

import com.livego.app.ui.screens.i18n.trRaw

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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.SocketManager
import com.livego.app.data.Streamer
import com.livego.app.data.TokenStore
import io.socket.emitter.Emitter
import org.json.JSONObject
import com.livego.app.ui.components.LiveGoFooterNav
import com.livego.app.ui.components.UserAvatarUrl
import com.livego.app.ui.screens.RegionModal
import com.livego.app.ui.screens.WebCountry
import com.livego.app.ui.theme.*
import com.livego.app.core.Env
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Abas idênticas ao MainScreen web (i18n pt-BR)
private val TABS get() = listOf(
    "popular" to "Popular", "followed" to trRaw("Seguindo"), "nearby" to trRaw("Perto"),
    "pk" to "PK", "new" to trRaw("Novo"), "voiceChat" to trRaw("Chat de Voz"),
    "music" to trRaw("Música"), "dance" to trRaw("Dança"), "private" to trRaw("Privada"),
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
    onOpenStream: (Streamer) -> Unit,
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
    var showRegionModal by remember { mutableStateOf(false) }
    var countries by remember { mutableStateOf<List<WebCountry>>(emptyList()) }
    val scope = rememberCoroutineScope()
    val user by AuthStore.user.collectAsState()
    var selectedCountry by remember(user?.country) {
        mutableStateOf(countryCodeOf(user?.country).ifEmpty { "ICON_GLOBE" })
    }

    fun load() {
        scope.launch {
            loading = true
            try {
                val res = ApiClient.api.getLiveStreamers(
                    category = category,
                    userId = user?.id?.ifEmpty { null },
                    country = selectedCountry.takeUnless { it == "ICON_GLOBE" },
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

    LaunchedEffect(category, selectedCountry, user?.id) { load() }
    LaunchedEffect(Unit) {
        try {
            countries = ApiClient.api.getRegions().mapNotNull { item ->
                val code = item["code"]?.toString()?.takeIf { it.isNotBlank() }
                    ?: return@mapNotNull null
                val name = item["name"]?.toString()?.takeIf { it.isNotBlank() }
                    ?: code.uppercase()
                WebCountry(code, name)
            }
        } catch (e: Exception) {
            android.util.Log.e("HomeScreen", "Falha ao carregar regiões", e)
        }
    }
    // Auto-refresh a cada 30s (igual ao web)
    LaunchedEffect(category, selectedCountry, user?.id) {
        while (true) { delay(30_000); load() }
    }

    val currentCategory by rememberUpdatedState(category)
    val currentCountry by rememberUpdatedState(selectedCountry)

    // Cards ao vivo em tempo real (web: App.tsx escuta new_live/stream_started/
    // stream_ended). Sem isto a sala só aparece na aba Popular no próximo polling.
    DisposableEffect(user?.id) {
        val uid = user?.id
        if (uid.isNullOrBlank()) {
            onDispose { }
        } else {
            if (SocketManager.socket() == null && !TokenStore.token.isNullOrBlank()) {
                SocketManager.connect(TokenStore.token, uid)
            }
            fun jStr(json: JSONObject, key: String): String =
                if (!json.has(key) || json.isNull(key)) "" else json.optString(key)

            fun cardFrom(json: JSONObject): Streamer? {
                val id = jStr(json, "id").ifBlank { jStr(json, "streamId") }
                    .ifBlank { jStr(json, "streamKey") }.ifBlank { jStr(json, "hostId") }
                val hostId = jStr(json, "hostId").ifBlank { jStr(json, "userId") }.ifBlank { id }
                if (id.isBlank() && hostId.isBlank()) return null
                val cardId = id.ifBlank { hostId }
                val cardHostId = hostId.ifBlank { cardId }
                return Streamer(
                    id = cardId,
                    streamId = jStr(json, "streamId"),
                    streamKey = jStr(json, "streamKey").ifBlank { cardId },
                    name = jStr(json, "name").ifBlank { jStr(json, trRaw("userName")) }
                        .ifBlank { trRaw("Transmissão ao vivo") },
                    avatar = jStr(json, "avatar").ifBlank { jStr(json, "userAvatar") },
                    hostId = cardHostId,
                    viewers = json.optInt("viewers", 0),
                    isLive = true,
                    streamStatus = jStr(json, "streamStatus").ifBlank { "active" },
                    category = jStr(json, "category").ifBlank { "popular" },
                    country = jStr(json, "country"),
                    isPrivate = json.optBoolean("isPrivate", false),
                    entryFee = json.optInt("entryFee", 0),
                )
            }

            fun matchesCurrentView(card: Streamer): Boolean {
                val tabOk = when (currentCategory) {
                    "popular", "all", "new" -> true
                    "private" -> card.isPrivate == true
                    "followed", "nearby" -> false // exige relação/geo: deixa o polling
                    else -> card.category == currentCategory
                }
                if (!tabOk) return false
                val sel = currentCountry.lowercase()
                if (sel.isBlank() || sel == "icon_globe") return true
                val c = (card.country ?: "").lowercase().trim()
                return c.isNotEmpty() && (c == sel || COUNTRY_NAME_TO_CODE[c] == sel)
            }

            fun matchesCard(card: Streamer, data: JSONObject): Boolean {
                val streamId = jStr(data, "streamId").ifBlank { jStr(data, "id") }
                    .ifBlank { jStr(data, "streamKey") }
                val hostId = jStr(data, "hostId").ifBlank { jStr(data, "userId") }
                val sidNorm = streamId.removePrefix("stream_")
                return (streamId.isNotEmpty() &&
                    (card.id == streamId || card.streamKey == streamId || card.streamId == streamId)) ||
                    (sidNorm.isNotEmpty() && (card.id == sidNorm || card.hostId == sidNorm)) ||
                    (hostId.isNotEmpty() && (card.hostId == hostId || card.id == hostId))
            }

            val onNewLive = Emitter.Listener { args ->
                val json = args?.firstOrNull() as? JSONObject ?: return@Listener
                val card = cardFrom(json) ?: return@Listener
                scope.launch {
                    if (!matchesCurrentView(card)) return@launch
                    val list = streams.toMutableList()
                    val idx = list.indexOfFirst { c ->
                        (c.id.isNotBlank() && c.id == card.id) ||
                            (c.streamKey != null && c.streamKey == card.streamKey) ||
                            (c.hostId != null && c.hostId == card.hostId)
                    }
                    if (idx >= 0) {
                        val old = list[idx]
                        list[idx] = old.copy(
                            name = card.name.ifBlank { old.name },
                            avatar = card.avatar ?: old.avatar,
                            streamKey = old.streamKey ?: card.streamKey,
                            streamId = old.streamId ?: card.streamId,
                            isLive = true,
                            streamStatus = "active",
                            viewers = if ((card.viewers ?: 0) > 0) card.viewers else old.viewers,
                            category = card.category ?: old.category,
                            country = card.country ?: old.country,
                            isPrivate = card.isPrivate ?: old.isPrivate,
                            entryFee = card.entryFee ?: old.entryFee,
                        )
                    } else {
                        list.add(0, card)
                    }
                    streams = list
                }
            }

            val onRemoveLive = Emitter.Listener { args ->
                val json = args?.firstOrNull() as? JSONObject ?: return@Listener
                scope.launch { streams = streams.filterNot { matchesCard(it, json) } }
            }

            val onStreamUpdated = Emitter.Listener { args ->
                val json = args?.firstOrNull() as? JSONObject ?: return@Listener
                scope.launch {
                    streams = streams.map { card ->
                        if (!matchesCard(card, json)) card
                        else card.copy(
                            isPrivate = if (json.has("isPrivate") && !json.isNull("isPrivate")) json.optBoolean("isPrivate") else card.isPrivate,
                            entryFee = if (json.has("entryFee") && !json.isNull("entryFee")) json.optInt("entryFee") else card.entryFee,
                        )
                    }
                }
            }

            SocketManager.on("new_live", onNewLive)
            SocketManager.on("stream_started", onNewLive)
            SocketManager.on("stream_updated", onStreamUpdated)
            SocketManager.on("stream_ended", onRemoveLive)
            SocketManager.on("stream_stopped", onRemoveLive)
            SocketManager.on("card_removed", onRemoveLive)

            onDispose {
                SocketManager.off("new_live", onNewLive)
                SocketManager.off("stream_started", onNewLive)
                SocketManager.off("stream_updated", onStreamUpdated)
                SocketManager.off("stream_ended", onRemoveLive)
                SocketManager.off("stream_stopped", onRemoveLive)
                SocketManager.off("card_removed", onRemoveLive)
            }
        }
    }

    Box(Modifier.fillMaxSize().background(BgDark)) {
      Column(Modifier.fillMaxSize()) {
        // ── Header (glass) — igual Header.tsx ──────────────────────
        Row(
            Modifier.fillMaxWidth().height(64.dp)
                .background(GlassSurface)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                trRaw("Livenza"),
                fontSize = 26.sp, fontWeight = FontWeight.Bold,
                color = GoldLight,
            )
            Spacer(Modifier.weight(1f))
            // Sino de notificações
            IconButton(onClick = onOpenNotifications, modifier = Modifier.size(48.dp)) {
                Icon(
                    Icons.Outlined.Notifications, trRaw("Notificações"),
                    tint = Color.White.copy(alpha = 0.9f),
                    modifier = Modifier.size(24.dp),
                )
            }
            // Bandeira do país / globo
            IconButton(onClick = { showRegionModal = true }, modifier = Modifier.size(48.dp)) {
                val cc = countryCodeOf(selectedCountry)
                if (cc.isNotEmpty()) {
                    AsyncImage(
                        model = "https://flagcdn.com/w40/$cc.png",
                        contentDescription = trRaw("País"),
                        modifier = Modifier.size(24.dp).clip(RoundedCornerShape(4.dp)),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Icon(
                        Icons.Outlined.Public, trRaw("Região"),
                        tint = Color.White.copy(alpha = 0.9f),
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
            // Busca
            IconButton(onClick = onSearch, modifier = Modifier.size(48.dp)) {
                Icon(
                    Icons.Outlined.Search, trRaw("Buscar"),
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
            horizontalArrangement = Arrangement.spacedBy(20.dp),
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
                        trRaw("Nenhuma live ao vivo encontrada"),
                        color = Color(0xFFE4E4E7), fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        trRaw("Quando alguém iniciar uma transmissão, aparecerá aqui"),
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
                                onOpenStream(s)
                            }
                        }
                    }
                }
            }
        }

        // ── Bottom nav (FooterNav.tsx — componente compartilhado) ──
        LiveGoFooterNav(
            activeTab = "home",
            user = user,
            onHome = {},
            onVideo = onExplore,
            onGoLive = onGoLive,
            onMessages = onMessages,
            onProfile = onProfile,
        )
      }

      RegionModal(
          isOpen = showRegionModal,
          countries = countries,
          selectedCountryCode = selectedCountry,
          onClose = { showRegionModal = false },
          onSelectRegion = { code ->
              selectedCountry = code
              showRegionModal = false
              if (code != "ICON_GLOBE") {
                  val countryCode = code.lowercase()
                  AuthStore.currentUser?.let { current ->
                      AuthStore.updateUser(current.copy(country = countryCode))
                      scope.launch {
                          try {
                              ApiClient.api.updateUser(current.id, mapOf("country" to countryCode))
                          } catch (_: Exception) {
                              // Mantém a seleção local se não houver conexão, como no web.
                          }
                      }
                  }
              }
          },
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
    val title = s.message?.takeIf { it.isNotBlank() } ?: trRaw("Acabei de chegar aqui")
    val thumb = s.coverUrl.ifBlank { s.cover }.ifBlank { s.avatarUrl }.ifBlank { s.avatar }

    // Preview ao vivo (web: StreamPreviewVideo — máx 4 simultâneas,
    // streamPreviewEnabled, admin vê privadas)
    val user by AuthStore.user.collectAsState()
    val isAdmin = isPlatformAdmin(user)
    val previewEnabled = user?.streamPreviewEnabled == true
    val previewKey = s.streamKey?.takeIf { it.isNotBlank() }
        ?: s.id.takeIf { it.isNotBlank() }
    val canPreview = !isVoice && previewKey != null &&
        (isAdmin || (previewEnabled && !isPrivate))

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
        // Vídeo ao vivo por cima da thumb (web: <video> entre img e gradient)
        if (canPreview && previewKey != null) {
            LiveCardPreview(previewKey)
        }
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

        // 🔒 Sala privada — cadeado dourado no centro (admin bypassa, igual web)
        if (isPrivate && !isAdmin) {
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
                        Icons.Filled.Lock, trRaw("Privada"),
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
                Text(trRaw("AO VIVO"), color = Color(0xFFEF4444), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(6.dp))
                Box(Modifier.width(3.dp).height(10.dp).background(Color.White.copy(alpha = 0.2f), RoundedCornerShape(2.dp)))
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.Videocam, null, tint = GoldLight, modifier = Modifier.size(12.dp))
                Spacer(Modifier.width(4.dp))
                Text(trRaw("Voz"), color = Color(0xFFF2D7A2), fontSize = 9.sp, fontWeight = FontWeight.Bold)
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

private val COUNTRY_NAMES get() = mapOf(
    "br" to trRaw("Brasil"), "us" to trRaw("Estados Unidos"), "pt" to trRaw("Portugal"),
    "mx" to trRaw("México"), "cl" to trRaw("Chile"), "pe" to trRaw("Peru"), "ve" to trRaw("Venezuela"),
    "es" to trRaw("Espanha"), "it" to trRaw("Itália"), "fr" to trRaw("França"), "de" to trRaw("Alemanha"),
    "gb" to trRaw("Reino Unido"), "ca" to trRaw("Canadá"), "jp" to trRaw("Japão"), "kr" to trRaw("Coreia do Sul"),
    "in" to trRaw("Índia"), "ao" to trRaw("Angola"), "mz" to trRaw("Moçambique"), "cv" to trRaw("Cabo Verde"),
)

private fun countryNameOf(raw: String?): String {
    val c = (raw ?: "").lowercase().trim()
    if (c.isEmpty()) return trRaw("Global")
    val code = if (c.length > 2) COUNTRY_NAME_TO_CODE[c] ?: "" else c
    return COUNTRY_NAMES[code] ?: c.uppercase()
}

// ═══════════════════════════════════════════════════════════════════
// Preview ao vivo nos cards — equivalente ao StreamPreviewVideo.tsx
// do web: preview LiveKit, no max MAX_PREVIEWS simultâneas, fila de espera.
// ═══════════════════════════════════════════════════════════════════

private object StreamPreviewPool {
    private var active = 0
    private const val MAX = 4
    @Synchronized fun tryAcquire(): Boolean =
        if (active < MAX) { active++; true } else false
    @Synchronized fun release() { if (active > 0) active-- }
}

// OWNER_IDS do utils/platformAdmin.ts do web
private val PLATFORM_OWNER_IDS =
    setOf("adriano", "98501723", "65384127", ":98501723", "6771613")

private fun isPlatformAdmin(user: com.livego.app.data.User?): Boolean {
    if (user == null) return false
    if (user.isAdmin == true) return true
    val role = (user.role ?: user.userRole ?: "").lowercase()
    if (role == "admin" || role == "owner") return true
    return PLATFORM_OWNER_IDS.contains(user.id)
}

@Composable
private fun LiveCardPreview(streamKey: String) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    // Preview LiveKit (SFU): entra mudo na sala `live_<streamKey>` e desenha.
    val renderer = remember { livekit.org.webrtc.SurfaceViewRenderer(context) }
    val eglBase = remember { livekit.org.webrtc.EglBase.create() }
    var room by remember { mutableStateOf<io.livekit.android.room.Room?>(null) }
    var held by remember { mutableStateOf(false) }

    LaunchedEffect(streamKey) {
        // Fila de vagas (web: fila de MAX_PREVIEWS)
        var tries = 0
        while (!held) {
            if (StreamPreviewPool.tryAcquire()) { held = true; break }
            if (++tries > 60) return@LaunchedEffect // ~30s esperando vaga
            delay(500)
        }
        val uid = com.livego.app.data.AuthStore.user.value?.id ?: return@LaunchedEffect
        val roomId = "live_${if (streamKey.startsWith("stream_")) streamKey.removePrefix("stream_") else streamKey}"
        try {
            val token = com.livego.app.services.LiveKitTokenClient.join(uid, roomId)
            val lk = com.livego.app.services.LiveKitLiveService()
            lk.onRemoteVideo = { remote -> runCatching { remote.addRenderer(renderer) } }
            val r = lk.subscribeAsViewer(
                context = context,
                url = token.url,
                token = token.token,
                roomId = token.roomId,
            )
            room = r
        } catch (_: Exception) {
            // Sem LiveKit não há preview; a área fica em fundo (sem erro visível).
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { room?.disconnect() }
            room = null
            if (held) StreamPreviewPool.release()
            runCatching { eglBase.release() }
        }
    }

    AndroidView(
        factory = { ctx ->
            runCatching { renderer.init(eglBase.eglBaseContext, null) }
            renderer
        },
        modifier = Modifier.fillMaxSize(),
    )
}
