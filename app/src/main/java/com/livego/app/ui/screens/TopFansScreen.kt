package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.FansIcon

// Réplica de components/TopFansScreen.tsx — ranking de maiores gastadores.
@Composable
fun TopFansScreen(
    fans: List<WebTopFan> = emptyList(),
    isLoading: Boolean = false,
    error: String = "",
    onBack: () -> Unit = {},
    onSelect: (WebTopFan) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onBack() }) {
                BackIcon(modifier = Modifier.size(24.dp))
            }
            Text(trRaw("Top Fãs"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }
        when {
            isLoading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { LoadingSpinner() }
            error.isNotEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Text(error, color = Color(0xFFEF4444), fontSize = 13.sp)
            }
            fans.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FansIcon(modifier = Modifier.size(48.dp), tint = Color(0xFF6B7280))
                    Text(trRaw("Nenhum fã ainda."), color = Color(0xFF6B7280), fontSize = 14.sp, modifier = Modifier.padding(top = 12.dp))
                }
            }
            else -> LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                items(fans) { fan ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1C1C1E)).clickable { onSelect(fan) }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            AsyncImage(model = fan.avatarUrl, contentDescription = fan.name,
                                modifier = Modifier.size(44.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                            val medal = when (fan.rank) { 1 -> "🥇"; 2 -> "🥈"; 3 -> "🥉"; else -> "${fan.rank}" }
                            Text(medal, fontSize = if (fan.rank <= 3) 18.sp else 12.sp, fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.TopStart).offset(x = (-4).dp, y = (-4).dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fan.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(trRaw("${fan.giftsCount} presentes · ${fan.totalSpent} 💎"), color = Color(0xFF9CA3AF), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

data class WebTopFan(val id: String = "", val name: String = "", val avatarUrl: String = "", val rank: Int = 0, val giftsCount: Int = 0, val totalSpent: Int = 0)
