package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
import com.livego.app.ui.screens.icons.PlayIcon

// Réplica de components/VideoScreen.tsx — grade 3 colunas do feed de fotos/vídeos (Explorar).
data class FeedPhoto(
    val id: String,
    val mediaUrl: String = "",
    val isVideo: Boolean = false,
    val duration: Int? = null,
    val userName: String = "",
    val userAvatarUrl: String = "",
    val user: Any? = null
)

@Composable
fun VideoScreen(
    feed: List<FeedPhoto> = emptyList(),
    isLoading: Boolean = false,
    onViewProfile: (FeedPhoto) -> Unit = {},
    onOpenPhotoViewer: (List<FeedPhoto>, Int) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color(0xFF111111))) {
        // header sticky
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF121218).copy(alpha = 0.8f))
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(trRaw("Explorar"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                isLoading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingSpinner() }
                feed.isNotEmpty() -> LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    itemsIndexed(feed) { index, item ->
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .background(Color(0xFF1F2937))
                                .clickable { onOpenPhotoViewer(feed, index) }
                        ) {
                            if (item.mediaUrl.isNotEmpty()) {
                                AsyncImage(
                                    model = item.mediaUrl, contentDescription = trRaw("Post by ${item.userName}"),
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            if (item.isVideo) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.4f))
                                        .padding(4.dp)
                                ) {
                                    PlayIcon(modifier = Modifier.size(12.dp), tint = Color.White)
                                }
                                if (item.duration != null) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(4.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color.Black.copy(alpha = 0.6f))
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                    ) {
                                        Text(formatVideoDuration(item.duration), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium)
                                    }
                                }
                            }
                            // overlay hover com autor (no mobile = sempre visível sutil no canto inferior esquerdo)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(4.dp)
                                    .clickable { onViewProfile(item) }
                            ) {
                                if (item.userAvatarUrl.isNotEmpty()) {
                                    AsyncImage(
                                        model = item.userAvatarUrl, contentDescription = item.userName,
                                        modifier = Modifier.size(16.dp).clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Box(Modifier.size(16.dp).clip(CircleShape).background(Color(0xFF4B5563)))
                                }
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    item.userName, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(trRaw("Nenhuma foto para explorar ainda."), color = Color(0xFF6B7280), fontSize = 14.sp)
                }
            }
        }
    }
}

private fun formatVideoDuration(seconds: Int): String {
    val m = seconds / 60
    val s = seconds % 60
    return "%02d:%02d".format(m, s)
}
