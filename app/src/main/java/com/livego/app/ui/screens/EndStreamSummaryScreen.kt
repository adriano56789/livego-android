package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.LiveGoLogo

data class StreamSummaryUser(val name: String = "", val avatarUrl: String = "", val country: String = "")
data class StreamSummaryData(
    val user: StreamSummaryUser = StreamSummaryUser(),
    val viewers: Int = 0,
    val duration: Int = 0,
    val coins: Int = 0,
    val followers: Int = 0,
    val members: Int = 0,
    val fans: Int = 0
)

// Réplica de components/EndStreamSummaryScreen.tsx
@Composable
fun EndStreamSummaryScreen(
    data: StreamSummaryData,
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF111111))
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceAround
    ) {
        Text(trRaw("Transmissão encerrada"), color = Color.White, fontSize = 36.sp, fontWeight = FontWeight.Bold)

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box {
                AsyncImage(
                    model = data.user.avatarUrl, contentDescription = data.user.name,
                    modifier = Modifier.size(112.dp).clip(CircleShape).border(4.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                    contentScale = ContentScale.Crop
                )
                if (data.user.country.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF27272A))
                            .border(2.dp, Color(0xFF111111), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = "https://flagcdn.com/${data.user.country.lowercase()}.svg",
                            contentDescription = data.user.country,
                            modifier = Modifier.size(24.dp).clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(data.user.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
        }

        Column(modifier = Modifier.fillMaxWidth().widthIn(max = 384.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatItem("${data.viewers}", trRaw("Visualizações"))
                StatItem(formatDuration(data.duration), trRaw("Duração"))
            }
            Spacer(Modifier.height(32.dp))
            StatItem("${data.coins}", trRaw("Moedas"), primary = true, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(32.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                StatItem("+${data.followers}", trRaw("Seguidores"))
                StatItem("+${data.members}", trRaw("Membros"))
                StatItem("+${data.fans}", trRaw("Fãs"))
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 384.dp)
                .clip(CircleShape)
                .background(Color(0xFF9333EA))
                .clickable { onClose() }
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(trRaw("Voltar ao início"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun StatItem(value: String, label: String, primary: Boolean = false, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, color = Color.White, fontSize = if (primary) 48.sp else 24.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color(0xFF9CA3AF), fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

private fun formatDuration(totalSeconds: Int): String {
    if (totalSeconds <= 0) return "00:00:00"
    val h = totalSeconds / 3600
    val m = (totalSeconds % 3600) / 60
    val s = totalSeconds % 60
    return "%02d:%02d:%02d".format(h, m, s)
}
