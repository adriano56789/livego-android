package com.livego.app.ui.components

import com.livego.app.ui.screens.i18n.trRaw

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.theme.*
import java.io.File

// ════════════════════════════════════════════════════════════════════
// UploadComponents.kt — componentes de upload de fotos
// (web components/upload/*.tsx)
// ════════════════════════════════════════════════════════════════════

data class PickedImage(val uri: Uri, val path: String? = null, val name: String? = null)

// ── ImageSelector — grade de fotos do usuário + adicionar ────────────
@Composable
fun ImageSelector(
    images: List<PickedImage>,
    onAdd: (List<PickedImage>) -> Unit,
    onRemove: (Int) -> Unit,
    onPreview: (Int) -> Unit,
    maxImages: Int = 9,
    columns: Int = 3,
    cellSize: Dp = 110.dp,
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        onAdd(uris.map { PickedImage(it) }.take((maxImages - images.size).coerceAtLeast(0)))
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        items(images.withIndex().toList(), key = { it.value.uri.toString() }) { (index, img) ->
            Box(Modifier.size(cellSize).clip(RoundedCornerShape(10.dp)).clickable { onPreview(index) }) {
                AsyncImage(img.uri.toString(), null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(
                    Modifier.align(Alignment.TopEnd).padding(4.dp).size(22.dp).clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f)).clickable { onRemove(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Filled.Close, trRaw("Remover"), tint = Color.White, modifier = Modifier.size(14.dp))
                }
            }
        }
        if (images.size < maxImages) {
            item {
                Box(
                    Modifier.size(cellSize).clip(RoundedCornerShape(10.dp))
                        .background(BgCard).border(1.dp, DividerColor, RoundedCornerShape(10.dp))
                        .clickable { launcher.launch("image/*") },
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Filled.Add, null, tint = TextFaint, modifier = Modifier.size(28.dp))
                        Text(trRaw("Adicionar"), color = TextFaint, fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// ── ImageGallery — galeria simples de imagens remotas ────────────────
@Composable
fun ImageGallery(
    urls: List<String>,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 3,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(columns),
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items(urls.withIndex().toList(), key = { it.value }) { (index, url) ->
            AsyncImage(
                url, null,
                Modifier.aspectRatio(1f).clickable { onClick(index) },
                contentScale = ContentScale.Crop,
            )
        }
    }
}

// ── ImagePreview — preview de uma imagem com ações ───────────────────
@Composable
fun ImagePreview(
    uri: String?,
    onConfirm: () -> Unit,
    onRetake: () -> Unit,
    onCancel: () -> Unit,
) {
    androidx.compose.ui.window.Dialog(onDismissRequest = onCancel) {
        Column(
            Modifier.fillMaxSize().background(Color.Black).padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                if (uri != null) {
                    AsyncImage(uri, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                TextButton(onClick = onCancel) { Text(trRaw("Cancelar"), color = TextSecondary) }
                TextButton(onClick = onRetake) { Text(trRaw("Refazer"), color = AccentGold) }
                Button(onClick = onConfirm, colors = ButtonDefaults.buttonColors(containerColor = AccentPink)) {
                    Text(trRaw("Usar foto"), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ── UploadStatus — status de upload ──────────────────────────────────
@Composable
fun UploadStatus(
    uploading: Boolean,
    progress: Float = 0f,
    error: String? = null,
    modifier: Modifier = Modifier,
) {
    if (!uploading && error == null) return
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
            .background(BgCard).padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (error != null) {
            Text("❌ $error", color = DangerRed, fontSize = 12.sp)
        } else {
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
                color = AccentPink,
                trackColor = BgCard2,
            )
            Spacer(Modifier.height(6.dp))
            Text(trRaw("Enviando... ${(progress * 100).toInt()}%"), color = TextSecondary, fontSize = 11.sp)
        }
    }
}

// ── UploadSuccess — confirmação de upload ────────────────────────────
@Composable
fun UploadSuccess(message: String = "Upload concluído!", onDismiss: () -> Unit) {
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(2000)
        onDismiss()
    }
    Row(
        Modifier.fillMaxWidth().padding(8.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF166534))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(Icons.Filled.CheckCircle, null, tint = OnlineGreen)
        Spacer(Modifier.width(10.dp))
        Text(message, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}
