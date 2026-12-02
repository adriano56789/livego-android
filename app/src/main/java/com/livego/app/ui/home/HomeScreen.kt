package com.livego.app.ui.home

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.Streamer
import com.livego.app.ui.components.CategoryChip
import com.livego.app.ui.components.LiveBadge
import com.livego.app.ui.components.UserAvatarUrl
import com.livego.app.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val TABS = listOf(
    "popular" to "Popular", "followed" to "Seguindo", "nearby" to "Perto",
    "pk" to "PK", "new" to "Novo", "voiceChat" to "Voz", "music" to "Música",
    "dance" to "Dança", "private" to "Privada",
)

/**
 * Home — equivalente ao MainScreen web: header "Livenza", abas de
 * categoria, grid de cards de live com viewers, pull de dados a cada
 * mudança de aba e refresh automático.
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

    Scaffold(
        bottomBar = {
            BottomNav(
                onLive = {}, onVideo = onExplore, onMessages = onMessages,
                onProfile = onProfile,
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onGoLive,
                containerColor = AccentPink,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
            ) { Icon(Icons.Default.Videocam, "Iniciar live") }
        },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize().background(BgDark)) {
            // Header — "Livenza" dourado + ações
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    "Livenza",
                    fontSize = 24.sp, fontWeight = FontWeight.Black,
                    style = TextStyle(brush = Brush.linearGradient(listOf(GoldLight, Gold))),
                )
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onSearch) {
                    Icon(Icons.Default.Search, "Buscar", tint = TextPrimary)
                }
                Spacer(Modifier.width(4.dp))
                UserAvatarUrl(
                    user?.avatarUrl ?: user?.avatar, user?.name,
                    size = 34.dp,
                    modifier = Modifier.clip(CircleShape).clickable(onClick = onProfile),
                )
            }

            // Abas de categoria
            LazyRow(
                Modifier.fillMaxWidth().padding(horizontal = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
            ) {
                items(TABS) { (code, label) ->
                    CategoryChip(label, category == code) { category = code }
                }
            }
            Spacer(Modifier.height(10.dp))

            if (loading && streams.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = AccentPink)
                }
            } else if (streams.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (loading) "Carregando..." else "Nenhuma live no momento",
                        color = TextSecondary, fontSize = 14.sp,
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(streams, key = { it.id }) { s ->
                        LiveCard(s) { onOpenStream(s.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveCard(s: Streamer, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clickable(onClick = onClick)
            .clip(RoundedCornerShape(16.dp)).background(BgSurface),
    ) {
        Box(Modifier.fillMaxWidth().height(180.dp)) {
            AsyncImage(
                model = s.coverUrl ?: s.cover ?: s.avatarUrl ?: s.avatar,
                contentDescription = s.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
            )
            Box(
                Modifier.align(Alignment.TopStart).padding(8.dp),
            ) { LiveBadge() }
            // viewers
            Row(
                Modifier.align(Alignment.BottomEnd).padding(8.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xAA000000))
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("👁 ${(s.viewerCount ?: s.viewers ?: 0)}",
                    color = Color.White, fontSize = 11.sp)
            }
            // nome do streamer sobre a thumb
            Row(
                Modifier.align(Alignment.BottomStart).padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UserAvatarUrl(s.avatarUrl ?: s.avatar, s.name, size = 22.dp)
                Spacer(Modifier.width(6.dp))
                Text(
                    s.name, color = Color.White, fontSize = 11.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
            }
        }
        Column(Modifier.padding(10.dp)) {
            Text(
                s.title ?: s.message ?: "",
                color = TextSecondary, fontSize = 11.sp,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun BottomNav(
    onLive: () -> Unit,
    onVideo: () -> Unit,
    onMessages: () -> Unit,
    onProfile: () -> Unit,
) {
    NavigationBar(containerColor = BgSurface) {
        NavItem(Icons.Default.Videocam, "Ao vivo", onLive)
        NavItem(Icons.Default.PlayCircle, "Vídeo", onVideo)
        NavItem(Icons.Default.ChatBubble, "Chat", onMessages)
        NavItem(Icons.Default.Person, "Perfil", onProfile)
    }
}

@Composable
private fun RowScope.NavItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .weight(1f)
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
    ) {
        Icon(icon, label, tint = TextSecondary, modifier = Modifier.size(22.dp))
        Text(label, fontSize = 10.sp, color = TextSecondary)
    }
}
