package com.livego.app.ui.explore

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayCircle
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
import coil.compose.AsyncImage
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.ui.components.EmptyState
import com.livego.app.ui.components.LoadingBox
import com.livego.app.ui.components.TopBar
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch

/** Feed de vídeos/fotos — equivalente ao VideoScreen web (/video). */
@Composable
fun ExploreScreen(
    onBack: () -> Unit,
    onOpenPhoto: (String) -> Unit = {},
) {
    var items by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    val scope = rememberCoroutineScope()
    val user by AuthStore.user.collectAsState()

    fun load() {
        scope.launch {
            loading = true
            try {
                val res = ApiClient.api.getFeedPhotos(user?.id)
                @Suppress("UNCHECKED_CAST")
                items = (res["photos"] as? List<Map<String, Any?>>)
                    ?: (res["data"] as? List<Map<String, Any?>>)
                    ?: (res["items"] as? List<Map<String, Any?>>)
                    ?: emptyList()
            } catch (_: Exception) {
                items = emptyList()
            } finally {
                loading = false
            }
        }
    }
    LaunchedEffect(Unit) { load() }

    Column(Modifier.fillMaxSize().background(BgDark)) {
        TopBar("Vídeos", onBack)
        if (loading) {
            LoadingBox(Modifier.fillMaxSize())
        } else if (items.isEmpty()) {
            EmptyState(Icons.Default.PlayCircle, "Nenhum vídeo por aqui ainda.")
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                items(items) { p ->
                    val url = (p["url"] ?: p["imageUrl"] ?: p["photoUrl"] ?: p["src"]) as? String
                    val id = (p["id"] ?: p["photoId"] ?: "") as? String ?: ""
                    Box(
                        Modifier.aspectRatio(0.75f).clip(RoundedCornerShape(8.dp))
                            .background(BgCard).clickable { onOpenPhoto(id) },
                    ) {
                        if (!url.isNullOrEmpty()) {
                            AsyncImage(url, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                        Text(
                            (p["userName"] ?: p["name"] ?: "") as? String ?: "",
                            color = Color.White, fontSize = 10.sp,
                            fontWeight = FontWeight.Bold, maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.align(Alignment.BottomStart).padding(4.dp)
                                .clip(RoundedCornerShape(4.dp)).background(Color(0x99000000))
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                        )
                    }
                }
            }
        }
    }
}
