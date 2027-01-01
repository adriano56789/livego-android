package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.ClockIcon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable

data class StreamHistoryEntry(
    val id: String = "",
    val name: String = "",
    val avatar: String = "",
    val startTime: Long = 0L,
    val endTime: Long = 0L
)

// Réplica de components/LiveHistoryScreen.tsx
@Composable
fun LiveHistoryScreen(
    isOpen: Boolean,
    history: List<StreamHistoryEntry> = emptyList(),
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp)) {
            Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onClose() }) {
                BackIcon(modifier = Modifier.size(24.dp), tint = Color(0xFFD1D5DB))
            }
            Text(trRaw("Histórico de lives"), color = Color(0xFFF3F4F6), fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }
        if (history.isEmpty()) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier.size(75.dp).clip(androidx.compose.foundation.shape.CircleShape)
                        .background(Color(0xFF131215)).border(1.dp, Color(0xFF212025), androidx.compose.foundation.shape.CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.Bottom, modifier = Modifier.height(24.dp)) {
                        Box(Modifier.width(2.5.dp).height(8.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF9CA3AF)))
                        Box(Modifier.width(2.5.dp).height(18.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFFD1D5DB)))
                        Box(Modifier.width(2.5.dp).height(12.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF9CA3AF)))
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(trRaw("Nenhuma live no histórico"), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(trRaw("Suas transmissões encerradas aparecerão aqui."), color = Color(0xFF6B7280), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(history) { item -> HistoryRow(item) }
            }
        }
    }
}

@Composable
private fun HistoryRow(item: StreamHistoryEntry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF131215).copy(alpha = 0.9f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = item.avatar.ifEmpty { "https://picsum.photos/seed/defaultlive/200/200.jpg" },
            contentDescription = item.name,
            modifier = Modifier.size(width = 84.dp, height = 64.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFF18181B)),
            contentScale = ContentScale.Crop
        )
        Spacer(Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            Spacer(Modifier.height(6.dp))
            Text(trRaw("Início: ${formatDT(item.startTime)}"), color = Color(0xFF9CA3AF), fontSize = 11.sp)
            Spacer(Modifier.height(4.dp))
            Text(trRaw("Fim: ${formatDT(item.endTime)}"), color = Color(0xFF6B7280), fontSize = 11.sp)
        }
        Column(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1A191D).copy(alpha = 0.95f))
                .border(1.dp, Color(0xFF2D2C32).copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(trRaw("DURAÇÃO"), color = Color(0xFF6B7280), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ClockIcon(modifier = Modifier.size(14.dp), tint = Color(0xFFD1D5DB))
                Spacer(Modifier.width(4.dp))
                Text(formatDuration(item.startTime, item.endTime), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

private fun formatDT(ts: Long): String {
    if (ts <= 0) return "--/--/----, --:--"
    return SimpleDateFormat(trRaw("dd/MM/yyyy, HH:mm"), Locale("pt", "BR")).format(Date(ts))
}

private fun formatDuration(start: Long, end: Long): String {
    val ms = end - start
    if (ms < 0) return "00:00:00"
    val totalSec = ms / 1000
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    return "%02d:%02d:%02d".format(h, m, s)
}
