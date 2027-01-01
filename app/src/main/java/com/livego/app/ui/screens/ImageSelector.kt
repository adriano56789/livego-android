package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.CameraIcon
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.GalleryIcon
import com.livego.app.ui.screens.icons.CheckIcon
import com.livego.app.ui.screens.icons.InfoIcon
import com.livego.app.ui.screens.icons.DownloadIcon
import androidx.compose.ui.graphics.graphicsLayer

/** Réplica de components/upload/ImageSelector.tsx — só design. */
data class SelectedImageFile(
    val name: String = "",
    val size: Long = 0,
    val type: String = "",
    val lastModified: String = "",
)

@Composable
fun ImageSelector(
    previewUrl: String = "",
    file: SelectedImageFile? = null,
    error: String? = null,
    maxSize: Long = 10L * 1024 * 1024,
    onBack: () -> Unit = {},
    onSelectFile: () -> Unit = {},
    onCapturePhoto: () -> Unit = {},
    onConfirm: () -> Unit = {},
    onClear: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0) return trRaw("0 Bytes")
        val sizes = arrayOf(trRaw("Bytes"), "KB", "MB", "GB")
        var value = bytes.toDouble()
        var i = 0
        while (value >= 1024 && i < sizes.size - 1) { value /= 1024; i++ }
        return "%.2f %s".format(value, sizes[i])
    }

    Column(modifier = modifier.fillMaxSize().background(Color(0xFF030712))) {
        // header sticky
        Row(Modifier.fillMaxWidth().height(64.dp).background(Color(0xFF111827).copy(alpha = 0.95f)).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.clickable { onBack() }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BackIcon(Modifier.size(20.dp), tint = Color.White)
                Text(trRaw("Voltar"), color = Color.White, fontSize = 16.sp)
            }
            Spacer(Modifier.weight(1f))
            Text(trRaw("Selecionar Imagem"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Spacer(Modifier.width(80.dp))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))

        Column(Modifier.fillMaxSize().verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            if (file == null) {
                // drag & drop area (no mobile: toque abre galeria/câmera)
                Column(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF111827))
                        .border(2.dp, Color(0xFF374151), RoundedCornerShape(12.dp))
                        .padding(vertical = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(Modifier.size(64.dp).clip(CircleShape).background(Color(0xFF1F2937)), contentAlignment = Alignment.Center) {
                        DownloadIcon(Modifier.size(32.dp).graphicsLayer { rotationZ = 180f }, tint = Color(0xFF9CA3AF))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(trRaw("Arraste uma imagem ou clique para selecionar"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    Spacer(Modifier.height(8.dp))
                    Text(trRaw("Solte a imagem aqui ou use as opções abaixo"), color = Color(0xFF9CA3AF))
                    Spacer(Modifier.height(24.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Box(
                            Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF9333EA)).clickable { onSelectFile() }.padding(horizontal = 20.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GalleryIcon(Modifier.size(20.dp), tint = Color.White)
                                Text(trRaw("Galeria"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                        Box(
                            Modifier.clip(RoundedCornerShape(8.dp)).background(Color.Transparent).border(1.dp, Color(0xFF4B5563), RoundedCornerShape(8.dp)).clickable { onCapturePhoto() }.padding(horizontal = 20.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CameraIcon(Modifier.size(20.dp), tint = Color.White)
                                Text(trRaw("Câmera"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }

                // file info card
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111827)).border(1.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp)).padding(16.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Row {
                                Text(trRaw("Formatos aceitos:"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                                Spacer(Modifier.width(4.dp))
                                Text(trRaw("JPEG, PNG, WebP, GIF"), color = Color.White, fontSize = 14.sp)
                            }
                            Spacer(Modifier.height(4.dp))
                            Row {
                                Text(trRaw("Tamanho máx.:"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                                Spacer(Modifier.width(4.dp))
                                Text(formatFileSize(maxSize), color = Color.White, fontSize = 14.sp)
                            }
                        }
                        InfoIcon(Modifier.size(20.dp), tint = Color(0xFF6B7280))
                    }
                }

                // error
                if (!error.isNullOrEmpty()) {
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFDC2626).copy(alpha = 0.1f))
                            .border(1.dp, Color(0xFFDC2626), RoundedCornerShape(12.dp))
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        InfoIcon(Modifier.size(20.dp), tint = Color(0xFFF87171))
                        Text(error, color = Color(0xFFF87171), fontSize = 14.sp)
                    }
                }
            } else {
                // preview
                Column(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111827)).border(1.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp)).padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(Modifier.fillMaxWidth()) {
                        if (previewUrl.isNotEmpty()) {
                            AsyncImage(model = previewUrl, contentDescription = trRaw("Preview"), modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF1F2937)), contentScale = ContentScale.Fit)
                        } else {
                            Box(Modifier.fillMaxWidth().height(384.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF1F2937)), contentAlignment = Alignment.Center) {
                                Text(trRaw("Sem preview"), color = Color(0xFF9CA3AF))
                            }
                        }
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(8.dp).size(32.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.5f)).clickable { onClear() },
                            contentAlignment = Alignment.Center
                        ) { CloseIcon(Modifier.size(16.dp), tint = Color.White) }
                    }

                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF1F2937).copy(alpha = 0.5f)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(file.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text(trRaw("Tamanho: ${formatFileSize(file.size)}"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                        Text(trRaw("Tipo: ${file.type}"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                        Text(trRaw("Modificado: ${file.lastModified}"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                    }

                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF9333EA)).clickable { onConfirm() }.padding(horizontal = 32.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CheckIcon(Modifier.size(20.dp), tint = Color.White)
                                Text(trRaw("Confirmar seleção"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}
