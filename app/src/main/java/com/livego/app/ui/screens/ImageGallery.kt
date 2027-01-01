package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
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
import com.livego.app.ui.screens.icons.GalleryIcon
import com.livego.app.ui.screens.icons.PencilIcon
import com.livego.app.ui.screens.icons.PlusIcon
import com.livego.app.ui.screens.icons.TrashIcon
import com.livego.app.ui.screens.icons.DownloadIcon
import androidx.compose.ui.graphics.graphicsLayer

/** Réplica de components/upload/ImageGallery.tsx — só design. */
data class GalleryImage(
    val id: String = "",
    val url: String = "",
    val filename: String = "",
    val size: Long = 0,
    val uploadedAt: String = "",
    val type: String = "",
)

@Composable
fun ImageGallery(
    images: List<GalleryImage> = emptyList(),
    loading: Boolean = false,
    onUploadNew: () -> Unit = {},
    onViewImage: (GalleryImage) -> Unit = {},
    onEditImage: (GalleryImage) -> Unit = {},
    onDeleteImage: (GalleryImage) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedImages by remember { mutableStateOf(setOf<String>()) }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return trRaw("0 Bytes")
        val sizes = arrayOf(trRaw("Bytes"), "KB", "MB", "GB")
        var value = bytes.toDouble()
        var i = 0
        while (value >= 1024 && i < sizes.size - 1) { value /= 1024; i++ }
        return "%.2f %s".format(value, sizes[i])
    }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF030712))) {
        Column(Modifier.fillMaxSize()) {
            // header sticky
            Box(Modifier.fillMaxWidth().background(Color(0xFF111827).copy(alpha = 0.95f)).border(width = 0.dp, color = Color.Transparent)) {
                Row(Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(trRaw("Minhas Imagens"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(trRaw("${images.size} imagens"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    if (selectedImages.isNotEmpty()) {
                        Box(
                            Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF374151)).clickable { selectedImages = emptySet() }.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) { Text(trRaw("Excluir (${selectedImages.size})"), color = Color.White, fontSize = 14.sp) }
                        Spacer(Modifier.width(12.dp))
                    }
                    Box(
                        Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF9333EA)).clickable { onUploadNew() }.padding(horizontal = 16.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            PlusIcon(Modifier.size(20.dp), tint = Color.White)
                            Text(trRaw("Nova Imagem"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))

            when {
                loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(48.dp).clip(CircleShape).border(4.dp, Color(0xFF9333EA).copy(alpha = 0.3f), CircleShape).border(4.dp, Color.Transparent, CircleShape))
                        Spacer(Modifier.height(16.dp))
                        Text(trRaw("Carregando imagens..."), color = Color(0xFF9CA3AF))
                    }
                }
                images.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Box(Modifier.size(96.dp).clip(CircleShape).background(Color(0xFF1F2937)), contentAlignment = Alignment.Center) {
                            GalleryIcon(Modifier.size(48.dp), tint = Color(0xFF4B5563))
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(trRaw("Nenhuma imagem ainda"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(8.dp))
                        Text(trRaw("Comece enviando sua primeira imagem"), color = Color(0xFF9CA3AF))
                        Spacer(Modifier.height(24.dp))
                        Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF9333EA)).clickable { onUploadNew() }.padding(horizontal = 24.dp, vertical = 12.dp)) {
                            Text(trRaw("Enviar Primeira Imagem"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
                else -> LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    items(images, key = { it.id }) { image ->
                        val selected = image.id in selectedImages
                        Column(
                            Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF111827))
                                .then(if (selected) Modifier.border(2.dp, Color(0xFF9333EA), RoundedCornerShape(12.dp)) else Modifier.border(1.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp)))
                                .clickable { onViewImage(image) }
                        ) {
                            Box(Modifier.fillMaxWidth().aspectRatio(1f)) {
                                AsyncImage(model = image.url, contentDescription = image.filename, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                // checkbox (no web aparece no hover — no mobile sempre que selecionado)
                                Checkbox(
                                    checked = selected,
                                    onCheckedChange = { checked ->
                                        selectedImages = if (checked) selectedImages + image.id else selectedImages - image.id
                                    },
                                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp).size(20.dp),
                                    colors = CheckboxDefaults.colors(checkedColor = Color(0xFF9333EA), uncheckedColor = Color(0xFF4B5563))
                                )
                                // overlay de ações (no web: hover — aqui: ao selecionar)
                                if (selected) Row(
                                    Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f)).clickable { onEditImage(image) }, contentAlignment = Alignment.Center) {
                                        PencilIcon(Modifier.size(16.dp), tint = Color.White)
                                    }
                                    Spacer(Modifier.width(16.dp))
                                    Box(Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f)).clickable { onDeleteImage(image) }, contentAlignment = Alignment.Center) {
                                        TrashIcon(Modifier.size(16.dp), tint = Color.White)
                                    }
                                }
                            }
                            Column(Modifier.padding(12.dp)) {
                                Text(image.filename, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(Modifier.height(4.dp))
                                Text(formatFileSize(image.size), color = Color(0xFF9CA3AF), fontSize = 12.sp)
                                Text(image.uploadedAt, color = Color(0xFF9CA3AF), fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        // FAB
        Box(
            Modifier.align(Alignment.BottomEnd).padding(24.dp).size(56.dp)
                .clip(CircleShape).background(Color(0xFF9333EA)).clickable { onUploadNew() },
            contentAlignment = Alignment.Center
        ) {
            PlusIcon(Modifier.size(24.dp), tint = Color.White)
        }
    }
}
