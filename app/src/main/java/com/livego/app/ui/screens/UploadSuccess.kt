package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.CheckIcon
import com.livego.app.ui.screens.icons.CheckCircleIcon
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.DownloadIcon
import com.livego.app.ui.screens.icons.GalleryIcon
import com.livego.app.ui.screens.icons.PlusIcon
import com.livego.app.ui.screens.icons.ShareIcon
import androidx.compose.ui.graphics.graphicsLayer

/** Réplica de components/upload/UploadSuccess.tsx — só design. */
@Composable
fun UploadSuccess(
    imageUrl: String = "",
    fileId: String = "",
    title: String = "",
    description: String = "",
    tags: List<String> = emptyList(),
    onUploadNew: () -> Unit = {},
    onViewGallery: () -> Unit = {},
    onShare: (String) -> Unit = {},
    onDownload: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var copiedUrl by remember { mutableStateOf(false) }
    var copiedEmbed by remember { mutableStateOf(false) }
    var activeTab by remember { mutableStateOf("url") } // url | embed
    val clipboard = LocalClipboardManager.current

    val embedCode = trRaw("<img src=\"$imageUrl\" alt=\"${title.ifEmpty { trRaw("Imagem") }}\" />")
    val markdownCode = "![${title.ifEmpty { trRaw("Imagem") }}]($imageUrl)"

    fun copy(text: String, isUrl: Boolean) {
        clipboard.setText(AnnotatedString(text))
        if (isUrl) { copiedUrl = true } else { copiedEmbed = true }
    }

    Column(modifier = modifier.fillMaxSize().background(Color(0xFF030712))) {
        // header sticky
        Row(Modifier.fillMaxWidth().height(64.dp).background(Color(0xFF111827).copy(alpha = 0.95f)).padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF16A34A).copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    CheckIcon(Modifier.size(20.dp), tint = Color(0xFF16A34A))
                }
                Column {
                    Text(trRaw("Upload Concluído"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(trRaw("Sua imagem foi enviada com sucesso"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                }
            }
            Spacer(Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    Modifier.clip(RoundedCornerShape(8.dp)).background(Color.Transparent).border(1.dp, Color(0xFF4B5563), RoundedCornerShape(8.dp)).clickable { onUploadNew() }.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PlusIcon(Modifier.size(20.dp), tint = Color.White)
                    Text(trRaw("Nova Imagem"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                Box(
                    Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF9333EA)).clickable { onViewGallery() }.padding(horizontal = 16.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GalleryIcon(Modifier.size(20.dp), tint = Color.White)
                        Text(trRaw("Galeria"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))

        Row(Modifier.fillMaxSize().padding(16.dp)) {
            // imagem principal
            Column(Modifier.weight(2f)) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111827)).border(1.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp)).padding(24.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                    Box(Modifier.fillMaxWidth()) {
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF1F2937))) {
                            if (imageUrl.isNotEmpty()) {
                                AsyncImage(model = imageUrl, contentDescription = title.ifEmpty { trRaw("Imagem") }, modifier = Modifier.fillMaxWidth(), contentScale = ContentScale.Fit)
                            } else {
                                Box(Modifier.fillMaxWidth().height(384.dp), contentAlignment = Alignment.Center) {
                                    Text(trRaw("Sem imagem"), color = Color(0xFF9CA3AF))
                                }
                            }
                        }
                        Row(
                            Modifier.align(Alignment.TopEnd).padding(16.dp)
                                .clip(RoundedCornerShape(50)).background(Color(0xFF16A34A))
                                .padding(horizontal = 12.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CheckIcon(Modifier.size(16.dp), tint = Color.White)
                            Text(trRaw("Enviado"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }

                    // metadata
                    if (title.isNotEmpty()) Text(title, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    if (description.isNotEmpty()) Text(description, color = Color(0xFFD1D5DB), fontSize = 16.sp)
                    if (tags.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            tags.forEach { tag ->
                                Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF9333EA).copy(alpha = 0.2f)).padding(horizontal = 12.dp, vertical = 4.dp)) {
                                    Text("#$tag", color = Color(0xFFC084FC), fontSize = 14.sp)
                                }
                            }
                        }
                    }

                    // ações
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF9333EA)).clickable { onShare(imageUrl) }.padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ShareIcon(Modifier.size(20.dp), tint = Color.White)
                            Text(trRaw("Compartilhar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                        Row(
                            Modifier.clip(RoundedCornerShape(8.dp)).background(Color.Transparent).border(1.dp, Color(0xFF4B5563), RoundedCornerShape(8.dp)).clickable { onDownload() }.padding(horizontal = 20.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DownloadIcon(Modifier.size(20.dp), tint = Color.White)
                            Text(trRaw("Baixar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Spacer(Modifier.width(32.dp))

            // sidebar
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                // share options
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111827)).border(1.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(trRaw("Compartilhar"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)

                    // tabs
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF1F2937)).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("url" to "URL", "embed" to "Embed").forEach { (key, label) ->
                            Box(
                                Modifier.weight(1f).clip(RoundedCornerShape(6.dp))
                                    .background(if (activeTab == key) Color(0xFF9333EA) else Color.Transparent)
                                    .clickable { activeTab = key }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (activeTab == key) Color.White else Color(0xFF9CA3AF), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }

                    if (activeTab == "url") {
                        // URL + markdown
                        listOf(imageUrl to copiedUrl, markdownCode to false).forEachIndexed { i, (code, _) ->
                            Row(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF1F2937)).border(1.dp, Color(0xFF374151), RoundedCornerShape(8.dp)).padding(start = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(code, color = Color.White, fontSize = 12.sp, maxLines = 1, modifier = Modifier.weight(1f))
                                Box(
                                    Modifier.clip(RoundedCornerShape(6.dp)).background(Color.Transparent).border(1.dp, Color(0xFF4B5563), RoundedCornerShape(6.dp))
                                        .clickable { copy(code, i == 0) }
                                        .padding(horizontal = 8.dp, vertical = 6.dp)
                                ) {
                                    Text(if (i == 0 && copiedUrl) trRaw("Copiado!") else if (i == 1) trRaw("Markdown") else trRaw("Copiar"), color = Color.White, fontSize = 12.sp)
                                }
                            }
                            if (i == 0) Spacer(Modifier.height(8.dp))
                        }
                    } else {
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF1F2937)).border(1.dp, Color(0xFF374151), RoundedCornerShape(8.dp)).padding(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(embedCode, color = Color.White, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Box(
                                Modifier.clip(RoundedCornerShape(6.dp)).background(Color.Transparent).border(1.dp, Color(0xFF4B5563), RoundedCornerShape(6.dp))
                                    .clickable { copy(embedCode, false) }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(if (copiedEmbed) trRaw("Copiado!") else trRaw("Copiar"), color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }

                    // quick share
                    Column {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))
                        Spacer(Modifier.height(16.dp))
                        Text(trRaw("Compartilhamento rápido:"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                        Spacer(Modifier.height(12.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                "𝕏" to Color(0xFF60A5FA),
                                "f" to Color(0xFF2563EB),
                                "✆" to Color(0xFF22C55E),
                            ).forEach { (label, tint) ->
                                Box(
                                    Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(8.dp)).background(Color(0xFF1F2937)).clickable { onShare(imageUrl) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(label, color = tint, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // file info
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111827)).border(1.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(trRaw("Informações"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    InfoRow("ID", fileId)
                    InfoRow("Status", trRaw("Publicado"))
                    InfoRow(trRaw("Data"), java.text.SimpleDateFormat(trRaw("dd/MM/yyyy"), java.util.Locale("pt", "BR")).format(java.util.Date()))
                }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("$label:", color = Color(0xFF9CA3AF), fontSize = 14.sp)
        Text(value, color = Color.White, fontSize = 14.sp)
    }
}
