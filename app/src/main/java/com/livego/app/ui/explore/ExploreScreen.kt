package com.livego.app.ui.explore

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.ui.screens.FullScreenPhoto
import com.livego.app.ui.screens.PhotoUser
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch

/**
 * Explorar — equivalente ao VideoScreen web:
 * header glass "Explorar", grid 3 colunas quadrado colado (gap 2px),
 * vídeos com ícone play + duração, overlay com avatar+nome do autor.
 */
@Composable
fun ExploreScreen(
    onBack: () -> Unit,
    onOpenPhoto: (FullScreenPhoto) -> Unit,
    onViewProfile: (String) -> Unit,
    bottomBar: (@Composable () -> Unit)? = null,
) {
    var items by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var loadError by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val user by AuthStore.user.collectAsState()

    fun load() {
        scope.launch {
            loading = true
            loadError = false
            try {
                items = ApiClient.api.getFeedPhotos(user?.id)
            } catch (e: Exception) {
                android.util.Log.e("ExploreScreen", "Falha ao carregar o feed de mídia", e)
                items = emptyList()
                loadError = true
            } finally {
                loading = false
            }
        }
    }
    LaunchedEffect(user?.id) { load() }

    Box(Modifier.fillMaxSize().background(Color(0xFF111111))) {
        Column(Modifier.fillMaxSize()) {
            // Header glass sticky — "Explorar"
            Row(
                Modifier.fillMaxWidth()
                    .background(GlassBg)
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextPrimary)
                }
                Text(
                    trRaw("Explorar"), color = TextPrimary, fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
                Spacer(Modifier.width(48.dp))
            }

            Box(Modifier.weight(1f)) {
            if (loading) {
                LoadingBox(Modifier.fillMaxSize())
            } else if (loadError) {
                Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        trRaw("Não foi possível carregar o conteúdo."),
                        color = TextPrimary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { load() }) {
                        Text(trRaw("Tentar novamente"))
                    }
                }
            } else if (items.isEmpty()) {
                EmptyState(Icons.Default.PlayArrow, trRaw("Nenhum conteúdo por aqui ainda."))
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    itemsIndexed(items) { _, p ->
                        val mediaUrl = (p["mediaUrl"] ?: p["url"] ?: p["imageUrl"]
                            ?: p["photoUrl"] ?: p["src"]) as? String
                        val isVideo = mediaUrl?.let {
                            it.startsWith("data:video") || it.endsWith(".mp4") ||
                                it.contains(".mp4?") || it.contains("/video")
                        } == true
                        val duration = (p["duration"] as? Number)?.toInt()
                        val userMap = p["user"] as? Map<String, Any?>
                        val authorName = (p[trRaw("userName")] ?: userMap?.get("name") ?: p["name"]) as? String ?: ""
                        val authorAvatar = (userMap?.get("avatarUrl") ?: userMap?.get("avatar")
                            ?: p["avatarUrl"]) as? String
                        val authorId = (userMap?.get("id") ?: p["userId"]) as? String ?: ""
                        val id = (p["id"] ?: p["photoId"] ?: "") as? String ?: ""
                        val photo = mediaUrl?.let {
                            FullScreenPhoto(
                                id = id,
                                mediaUrl = it,
                                isVideo = isVideo,
                                user = PhotoUser(authorId, authorName, authorAvatar.orEmpty()),
                                likes = (p["likes"] as? Number)?.toInt()
                                    ?: (p["likesCount"] as? Number)?.toInt()
                                    ?: 0,
                                isLiked = p["isLiked"] as? Boolean ?: false,
                            )
                        }

                        Box(
                            Modifier.aspectRatio(1f)
                                .clickable { photo?.let(onOpenPhoto) },
                        ) {
                            if (!mediaUrl.isNullOrEmpty()) {
                                if (isVideo) {
                                    // vídeo: thumbnail via coil não decodifica — usa placeholder escuro + play
                                    Box(Modifier.fillMaxSize().background(Color(0xFF1A1A1A)))
                                } else {
                                    androidx.compose.foundation.Image(
                                        painter = rememberAsyncImagePainter(mediaUrl),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                }
                            } else {
                                Box(Modifier.fillMaxSize().background(Color(0xFF1A1A1A)))
                            }

                            // overlay escuro sutil
                            Box(Modifier.fillMaxSize().background(Color(0x33000000)))

                            if (isVideo) {
                                // play no canto superior direito
                                Box(
                                    Modifier.align(Alignment.TopEnd).padding(4.dp)
                                        .size(20.dp).clip(CircleShape)
                                        .background(Color(0x66000000)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                                if (duration != null && duration > 0) {
                                    Text(
                                        "%02d:%02d".format(duration / 60, duration % 60),
                                        color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Medium,
                                        modifier = Modifier.align(Alignment.BottomEnd).padding(4.dp)
                                            .clip(RoundedCornerShape(4.dp)).background(Color(0x99000000))
                                            .padding(horizontal = 4.dp, vertical = 1.dp),
                                    )
                                }
                            }

                            // avatar + nome do autor (rodapé)
                            if (authorName.isNotEmpty()) {
                                Row(
                                    Modifier.align(Alignment.BottomStart).padding(4.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0x66000000))
                                        .clickable { if (authorId.isNotEmpty()) onViewProfile(authorId) }
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        Modifier.size(16.dp).clip(CircleShape).background(Color(0xFF4B5563)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (!authorAvatar.isNullOrEmpty()) {
                                            androidx.compose.foundation.Image(
                                                painter = rememberAsyncImagePainter(authorAvatar),
                                                contentDescription = null,
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                            )
                                        } else {
                                            Text(authorName.take(1).uppercase(), color = Color.White, fontSize = 8.sp)
                                        }
                                    }
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        authorName, color = Color.White, fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold, maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            }

            // Bottom nav (FooterNav.tsx — visível na aba /video do web)
            bottomBar?.invoke()
        }
    }
}
