package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.livego.app.ui.screens.icons.PlayIcon
import com.livego.app.ui.screens.icons.PlusIcon

data class ReminderStreamer(
    val id: String = "",
    val streamId: String = "",
    val hostId: String = "",
    val isVoiceRoom: Boolean = false,
    val name: String = "",
    val avatar: String = "",
    val avatarUrl: String = "",
    val location: String = "",
    val time: String = "",
    val message: String = "",
    val isLive: Boolean = false,
    val isHot: Boolean = false
)

// Réplica de components/ReminderModal.tsx — drawer lateral "Lembrete" com lives recomendadas.
@Composable
fun ReminderModal(
    isOpen: Boolean,
    streamers: List<ReminderStreamer> = emptyList(),
    followedIds: Set<String> = emptySet(),
    isLoading: Boolean = false,
    error: String? = null,
    onClose: () -> Unit = {},
    onSelectStream: (ReminderStreamer) -> Unit = {},
    onFollow: (String) -> Unit = {},
    onRetry: () -> Unit = {},
    onOpenLiveHistory: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    Box(modifier = modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.5f)).clickable { onClose() })
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxHeight()
                .widthIn(max = 380.dp)
                .fillMaxWidth(0.85f)
                .clip(RoundedCornerShape(topStart = 0.dp))
                .background(Color(0xFF18181B).copy(alpha = 0.85f))
        ) {
            // header
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(top = 48.dp, bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(trRaw("Lembrete"), color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.5).sp)
                // ícone de alarme (relógio)
                Box(modifier = Modifier.clickable { onOpenLiveHistory() }.padding(4.dp)) {
                    Text("⏰", fontSize = 28.sp)
                }
            }
            LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth().background(Color.Black)) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(trRaw("RECOMENDADO"), color = Color(0xFF52525B), fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Text(trRaw("${streamers.size} Online"), color = Color(0xFFA1A1AA), fontSize = 11.sp,
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF18181B)).padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                }
                if (error != null && streamers.isNotEmpty()) {
                    item {
                        Text(
                            trRaw("$error Tentar novamente"),
                            color = Color(0xFFFCA5A5),
                            fontSize = 13.sp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onRetry)
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                        )
                    }
                }
                items(streamers) { streamer ->
                    ReminderRow(streamer, followedIds.contains(streamer.hostId), onSelectStream, onFollow)
                }
                if (isLoading && streamers.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                color = Color(0xFFD6C7FF),
                            )
                        }
                    }
                } else if (error != null && streamers.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(error, color = Color(0xFFFCA5A5), fontSize = 14.sp)
                            Text(
                                trRaw("Tentar novamente"),
                                color = Color(0xFFD6C7FF),
                                fontSize = 14.sp,
                                modifier = Modifier
                                    .clickable(onClick = onRetry)
                                    .padding(12.dp),
                            )
                        }
                    }
                } else if (streamers.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // equalizador
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom, modifier = Modifier.height(40.dp)) {
                                listOf(8 to 24, 18 to 40, 12 to 30).forEach { (w, h) ->
                                    Box(Modifier.width(w.dp).height(h.dp).clip(RoundedCornerShape(2.dp))
                                        .background(Brush.verticalGradient(listOf(Color(0xFFD6C7FF), Color(0xFFFFF3ED)))))
                                }
                            }
                            Spacer(Modifier.height(20.dp))
                            Text(trRaw("Nenhuma transmissão encontrada"), color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold)
                            Text(trRaw("As lives que você segue aparecerão aqui."), color = Color(0xFF71717A), fontSize = 14.sp, modifier = Modifier.padding(top = 10.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReminderRow(
    streamer: ReminderStreamer,
    isFollowed: Boolean,
    onSelect: (ReminderStreamer) -> Unit,
    onFollow: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onSelect(streamer) }
            .padding(horizontal = 8.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF27272A))) {
            AsyncImage(
                model = streamer.avatar.ifEmpty { streamer.avatarUrl },
                contentDescription = streamer.name,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            if (streamer.isLive) {
                if (streamer.isHot) {
                    Text(trRaw("HOT"), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (-4).dp, y = (-4).dp)
                            .clip(RoundedCornerShape(bottomEnd = 8.dp, topStart = 12.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFDC2626), Color(0xFFF43F5E))))
                            .padding(horizontal = 8.dp, vertical = 2.dp))
                } else {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(x = (-4).dp, y = (-4).dp)
                            .clip(RoundedCornerShape(bottomEnd = 8.dp, topStart = 12.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF22C55E), Color(0xFF059669))))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(6.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color.White))
                        Spacer(Modifier.width(4.dp))
                        Text(trRaw("AO VIVO"), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f).height(64.dp), verticalArrangement = Arrangement.Center) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(streamer.name, color = Color(0xFFF3F4F6), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(streamer.location.ifEmpty { trRaw("Em algum lugar") }, color = Color(0xFF6B7280), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(" • ", color = Color(0xFF6B7280), fontSize = 12.sp)
                        Text(streamer.time.ifEmpty { "agora" }, color = Color(0xFF6B7280), fontSize = 12.sp)
                    }
                }
                if (!isFollowed) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(Color(0xFF29B6F6))
                            .clickable { onFollow(streamer.id) },
                        contentAlignment = Alignment.Center
                    ) {
                        PlusIcon(modifier = Modifier.size(20.dp), tint = Color.White)
                    }
                }
            }
            if (streamer.message.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFF2B2B2D))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    PlayIcon(modifier = Modifier.size(10.dp), tint = Color(0xFF9CA3AF))
                    Spacer(Modifier.width(6.dp))
                    Text(streamer.message, color = Color(0xFF9CA3AF), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}
