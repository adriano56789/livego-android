package com.livego.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.BackIcon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Réplica de components/VisitorsScreen.tsx — visitantes do perfil.
data class ProfileVisitor(
    val id: String,
    val name: String,
    val avatarUrl: String = "",
    val visitTimestamp: Long = 0
)

@Composable
fun VisitorsScreen(
    visitors: List<ProfileVisitor> = emptyList(),
    isLoading: Boolean = false,
    onBack: () -> Unit = {},
    onViewProfile: (ProfileVisitor) -> Unit = {},
    onClear: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // header
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                BackIcon(modifier = Modifier.size(20.dp))
            }
            Text(
                "Visitantes", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.3f), Color.White.copy(alpha = 0.15f))))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                    .clickable { onClear() }
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Text("Limpar", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Box(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingSpinner() }
                visitors.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Ninguém visitou seu perfil recentemente.", color = Color(0xFF6B7280), fontSize = 14.sp)
                }
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxSize().padding(top = 8.dp, bottom = 32.dp)) {
                    items(visitors) { v -> VisitorItem(v) { onViewProfile(v) } }
                }
            }
        }
    }
}

@Composable
private fun VisitorItem(visitor: ProfileVisitor, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black)
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // anel prateado brilhante
            Box(
                modifier = Modifier
                    .size(78.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.6f), Color.White.copy(alpha = 0.1f))))
                    .padding(1.5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(Color.Black)
                        .border(2.5.dp, Color.White.copy(alpha = 0.55f), CircleShape)
                        .padding(2.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = visitor.avatarUrl, contentDescription = visitor.name,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Spacer(Modifier.width(20.dp))
            Column {
                Text(visitor.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Identificação: ${visitor.id.ifEmpty { visitor.name }}", color = Color(0xFFAEAEB2), fontSize = 13.sp, modifier = Modifier.padding(top = 5.dp))
            }
        }
        Text(
            formatVisitorTime(visitor.visitTimestamp),
            color = Color(0xFF8E8E93), fontSize = 12.sp, fontWeight = FontWeight.Medium,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 18.dp, end = 20.dp)
        )
    }
}

private fun formatVisitorTime(ts: Long): String {
    if (ts <= 0) return ""
    val date = Date(ts)
    val now = Date()
    val time = SimpleDateFormat("HH:mm", Locale.getDefault()).format(date)
    val sameDay = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(date) == SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(now)
    return if (sameDay) "Hoje, $time"
    else SimpleDateFormat("dd MMM, HH:mm", Locale.getDefault()).format(date)
}
