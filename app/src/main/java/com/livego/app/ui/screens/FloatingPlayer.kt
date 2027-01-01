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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.CloseIcon

data class FloatingPlayerStreamer(
    val id: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val streamKey: String = ""
)

// Réplica de components/FloatingPlayer.tsx — mini-player flutuante 9:16 arrastável.
@Composable
fun FloatingPlayer(
    streamer: FloatingPlayerStreamer,
    visible: Boolean = true,
    onClose: () -> Unit = {},
    onRestore: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!visible) return
    // posição inicial: canto inferior direito (web: innerWidth-190, innerHeight-290)
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 80.dp)
                .width(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .border(2.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                .background(Color.Black)
                .clickable { onRestore() }
        ) {
            Box(modifier = Modifier.fillMaxWidth().aspectRatio(9f / 16f).heightIn(max = 300.dp)) {
                // superfície de vídeo (player real entra aqui na fase de lógica)
                Box(modifier = Modifier.fillMaxSize().background(Color.Black))
                // gradientes
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.8f), Color.Transparent, Color.Black.copy(alpha = 0.4f)))))
                Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.4f), Color.Transparent, Color.Transparent))))
                // topo: avatar + nome + AO VIVO + fechar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = streamer.avatarUrl, contentDescription = streamer.name,
                        modifier = Modifier.size(24.dp).clip(CircleShape).border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape).background(Color(0xFF6B21A9)),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        streamer.name, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFEF4444))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(trRaw("AO VIVO"), color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(4.dp))
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f))
                            .clickable { onClose() },
                        contentAlignment = Alignment.Center
                    ) {
                        CloseIcon(modifier = Modifier.size(10.dp), tint = Color.White)
                    }
                }
                // rodapé: dica "Toque para expandir"
                Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp)) {
                    Text(
                        trRaw("Toque para expandir"), color = Color.White.copy(alpha = 0.7f), fontSize = 8.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.4f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
