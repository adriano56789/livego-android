package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.HeartIcon
import androidx.compose.foundation.border

data class FullScreenPhoto(
    val id: String = "",
    val mediaUrl: String = "",
    val isVideo: Boolean = false,
    val user: PhotoUser? = null,
    val likes: Int = 0,
    val isLiked: Boolean = false
)
data class PhotoUser(val id: String = "", val name: String = "", val avatarUrl: String = "")

// Réplica de components/FullScreenPhotoViewer.tsx — viewer fullscreen de foto/vídeo com overlay inferior.
@Composable
fun FullScreenPhotoViewer(
    photo: FullScreenPhoto?,
    isLiking: Boolean = false,
    onClose: () -> Unit = {},
    onLike: () -> Unit = {},
    onViewProfile: (PhotoUser) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (photo == null) return
    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // mídia (imagem; vídeo usa player real na fase de lógica)
        if (photo.isVideo) {
            Box(Modifier.fillMaxSize().background(Color.Black))
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                Text("▶", color = Color.White.copy(alpha = 0.8f), fontSize = 80.sp)
            }
        } else {
            AsyncImage(
                model = photo.mediaUrl, contentDescription = null,
                modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Fit
            )
        }
        ContentWatermark(userId = photo.user?.id ?: "")

        // botão fechar
        Box(modifier = Modifier.align(Alignment.TopStart).padding(16.dp).clickable { onClose() }.padding(8.dp)) {
            CloseIcon(modifier = Modifier.size(28.dp), tint = Color.White.copy(alpha = 0.8f))
        }

        // overlay inferior
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.4f), Color.Black.copy(alpha = 0.8f))))
                .padding(24.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                photo.user?.let { user ->
                    Row(
                        modifier = Modifier.clickable { onViewProfile(user) },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = user.avatarUrl, contentDescription = user.name,
                            modifier = Modifier.size(40.dp).clip(CircleShape).border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(user.name.ifEmpty { trRaw("Usuário") }, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier.clickable(enabled = !isLiking) { onLike() }.padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isLiking) {
                            androidx.compose.material3.CircularProgressIndicator(color = Color.White, modifier = Modifier.size(32.dp), strokeWidth = 2.dp)
                        } else {
                            HeartIcon(
                                modifier = Modifier.size(32.dp),
                                tint = if (photo.isLiked) Color(0xFFEF4444) else Color.White
                            )
                        }
                    }
                    Text("${photo.likes}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
