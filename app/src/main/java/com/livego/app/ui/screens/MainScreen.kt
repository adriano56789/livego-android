package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.*

// Modelo de design-only — espelha o tipo Streamer do web.
data class MainStreamer(
    val id: String = "",
    val hostId: String = "",
    val name: String = "",
    val hostName: String = "",
    val avatarUrl: String = "",
    val thumbnailUrl: String = "",
    val viewers: Int = 0,
    val likes: Int = 0,
    val country: String = "",
    val entryFee: Int = 0,
    val isPrivate: Boolean = false,
    val isVoice: Boolean = false,
    val isPk: Boolean = false,
    val isNew: Boolean = false,
    val verified: Boolean = false
)

private val MAIN_TABS get() = listOf(
    "popular" to "Popular", "followed" to trRaw("Seguindo"), "nearby" to trRaw("Perto"), "pk" to "PK",
    "new" to trRaw("Novo"), "voiceChat" to trRaw("Chat de Voz"), "music" to trRaw("Música"), "dance" to trRaw("Dança"),
    "private" to trRaw("Privada")
)

// Réplica de components/MainScreen.tsx — header, abas, banner de localização e grade de StreamerCard.
@Composable
fun MainScreen(
    streamers: List<MainStreamer> = emptyList(),
    isLoading: Boolean = false,
    activeTab: String = "popular",
    onTabChange: (String) -> Unit = {},
    showLocationBanner: Boolean = false,
    unreadCount: Int = 0,
    onSelectStream: (MainStreamer) -> Unit = {},
    onOpenReminderModal: () -> Unit = {},
    onOpenRegionModal: () -> Unit = {},
    onOpenSearch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Header(
            unreadCount = unreadCount,
            onOpenReminderModal = onOpenReminderModal,
            onOpenRegionModal = onOpenRegionModal,
            onOpenSearch = onOpenSearch
        )

        // barra de abas rolável
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            MAIN_TABS.forEach { (key, label) ->
                Text(
                    label,
                    color = if (activeTab == key) Color.White else Color(0xFF7D7E83),
                    fontSize = 15.sp,
                    fontWeight = if (activeTab == key) FontWeight.Medium else FontWeight.Light,
                    modifier = Modifier
                        .clickable { onTabChange(key) }
                        .padding(bottom = 2.dp)
                )
            }
        }

        // banner de localização (aba nearby)
        if (activeTab == "nearby" && showLocationBanner) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF121214))
                    .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(12.dp))
                    .clickable { onTabChange("nearby") }
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    LocationPinIcon(Modifier.size(16.dp), tint = Color(0xFFD4D4D8))
                    Text(trRaw("Ative a localização para ver lives perto de você"), color = Color(0xFFE4E4E7), fontSize = 12.sp)
                }
                ChevronRightIcon(Modifier.size(16.dp), tint = Color(0xFF71717A))
            }
        }

        // grade de cards
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                isLoading && streamers.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    LoadingSpinner()
                }
                streamers.isEmpty() -> Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // ícone TV com usuário (outline zinc-700)
                    androidx.compose.foundation.Canvas(Modifier.size(width = 80.dp, height = 64.dp)) {
                        val s = size.width / 24f
                        val c = Color(0xFF3F3F46)
                        scale(s, s, pivot = androidx.compose.ui.geometry.Offset.Zero) {
                            val tv = androidx.compose.ui.graphics.Path().apply {
                                moveTo(3f, 3f); lineTo(21f, 3f); lineTo(22f, 4f); lineTo(22f, 13f)
                                lineTo(12f, 13f); lineTo(9f, 17f); lineTo(9f, 14f); lineTo(2f, 14f)
                                lineTo(1f, 13f); lineTo(1f, 4f); lineTo(2f, 3f); close()
                            }
                            drawPath(tv, c, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                            drawCircle(c, radius = 2.5f, center = androidx.compose.ui.geometry.Offset(12f, 8.5f), style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f))
                            drawLine(c, androidx.compose.ui.geometry.Offset(6.5f, 14f), androidx.compose.ui.geometry.Offset(17.5f, 14f), strokeWidth = 1.5f)
                        }
                    }
                    Spacer(Modifier.height(20.dp))
                    Text(trRaw("Nenhuma live ao vivo encontrada"), color = Color(0xFFE4E4E7), fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(6.dp))
                    Text(trRaw("Quando alguém iniciar uma transmissão, aparecerá aqui"), color = Color(0xFF71717A), fontSize = 12.sp)
                }
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    state = rememberLazyGridState(),
                    modifier = Modifier.fillMaxSize().padding(horizontal = 6.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(streamers, key = { it.id }) { streamer ->
                        StreamerCard(streamer = streamer, onSelect = { onSelectStream(streamer) })
                    }
                }
            }
        }
    }
}

// Card de live — réplica do StreamerCard do MainScreen.tsx.
@Composable
private fun StreamerCard(streamer: MainStreamer, onSelect: () -> Unit) {
    Box(
        modifier = Modifier
            .aspectRatio(1f / 1.1f)
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF09090B).copy(alpha = 0.4f))
            .border(1.dp, Color.White.copy(alpha = 0.03f), RoundedCornerShape(16.dp))
            .clickable { onSelect() }
    ) {
        AsyncImage(
            model = streamer.thumbnailUrl,
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        // gradiente inferior
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.3f), Color.Black.copy(alpha = 0.95f)))))

        // sala privada: cadeado + taxa
        if (streamer.isPrivate) {
            Box(Modifier.align(Alignment.Center), contentAlignment = Alignment.Center) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.6f)).border(2.dp, Color(0xFFE1BA72).copy(alpha = 0.8f), CircleShape), contentAlignment = Alignment.Center) {
                    LockIcon(Modifier.size(22.dp), tint = Color(0xFFF2D7A2))
                }
            }
            if (streamer.entryFee > 0) {
                Row(
                    modifier = Modifier.align(Alignment.Center).offset(y = 30.dp)
                        .clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.7f)).border(1.dp, Color(0xFF9747FF).copy(alpha = 0.5f), RoundedCornerShape(50))
                        .padding(horizontal = 8.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("💎", fontSize = 10.sp)
                    Text("${streamer.entryFee}", color = Color(0xFFC084FC), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // badge LIVE / VOZ topo-esquerdo
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF16181D).copy(alpha = 0.7f))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                .padding(horizontal = 6.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                Text(trRaw("LIVE"), color = Color(0xFFF87171), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
            Box(Modifier.width(3.dp).height(10.dp).background(Color.White.copy(alpha = 0.2f)).clip(RoundedCornerShape(2.dp)))
            if (streamer.isVoice) {
                HeadphonesIcon(Modifier.size(12.dp), tint = Color(0xFFE1BA72))
                Text(trRaw("Voz"), color = Color(0xFFF2D7A2), fontSize = 9.sp, fontWeight = FontWeight.Bold)
            }
        }

        // rodapé: título + host + viewers
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, top = 10.dp, bottom = 12.dp)
        ) {
            Text(
                streamer.name.ifEmpty { "Live" },
                color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium,
                maxLines = 1, overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.weight(1f, fill = false)) {
                    AsyncImage(
                        model = streamer.avatarUrl,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp).clip(RoundedCornerShape(3.dp)),
                        contentScale = ContentScale.Crop
                    )
                    Text(
                        streamer.hostName.ifEmpty { "host" },
                        color = Color(0xFFF2D7A2), fontSize = 12.sp, fontWeight = FontWeight.Medium,
                        maxLines = 1, overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    // barras de sinal
                    Row(Modifier.padding(end = 4.dp), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                        listOf(3f, 4.5f, 6f, 7.5f).forEachIndexed { i, h ->
                            Box(Modifier.width(1.5.dp).height(h.dp).background(if (i < 3) Color(0xFFDFC38F) else Color(0xFF52525B), RoundedCornerShape(0.3.dp)))
                        }
                    }
                    Text("${streamer.viewers}", color = Color(0xFFE4E4E7), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
