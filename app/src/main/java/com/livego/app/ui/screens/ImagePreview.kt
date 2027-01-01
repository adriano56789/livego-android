package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.CheckIcon
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.DownloadIcon
import com.livego.app.ui.screens.icons.RefreshIcon
import androidx.compose.ui.graphics.graphicsLayer

/** Réplica de components/upload/ImagePreview.tsx — só design. */
data class ImagePreviewFile(
    val name: String = "",
    val size: Long = 0,
    val type: String = "",
)

@Composable
fun ImagePreview(
    previewUrl: String = "",
    file: ImagePreviewFile = ImagePreviewFile(),
    initialTitle: String = "",
    initialDescription: String = "",
    initialTags: List<String> = emptyList(),
    onBack: () -> Unit = {},
    onUpload: (title: String, description: String, tags: List<String>) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier,
) {
    var rotation by remember { mutableFloatStateOf(0f) }
    var brightness by remember { mutableFloatStateOf(100f) }
    var contrast by remember { mutableFloatStateOf(100f) }
    var saturation by remember { mutableFloatStateOf(100f) }
    var title by remember { mutableStateOf(initialTitle) }
    var description by remember { mutableStateOf(initialDescription) }
    var tags by remember { mutableStateOf(initialTags) }
    var tagInput by remember { mutableStateOf("") }

    val colorFilter = remember(brightness, contrast, saturation) {
        val b = brightness / 100f
        val c = (contrast / 100f).let { (it - 1f) * 255f }
        val s = saturation / 100f
        ColorFilter.colorMatrix(
            ColorMatrix(
                floatArrayOf(
                    s, 0f, 0f, 0f, b * 255f,
                    0f, s, 0f, 0f, b * 255f,
                    0f, 0f, s, 0f, b * 255f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
        )
    }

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
            Text(trRaw("Pré-visualizar Imagem"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Box(
                Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF9333EA)).clickable(enabled = previewUrl.isNotEmpty()) { onUpload(title, description, tags) }.padding(horizontal = 16.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DownloadIcon(Modifier.size(20.dp).graphicsLayer { rotationZ = 180f }, tint = Color.White)
                    Text(trRaw("Enviar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))

        Row(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp)) {
            // coluna principal (2/3)
            Column(Modifier.weight(2f)) {
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111827)).border(1.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp)).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // preview
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF1F2937))) {
                        if (previewUrl.isNotEmpty()) {
                            AsyncImage(
                                model = previewUrl, contentDescription = trRaw("Preview"),
                                modifier = Modifier.fillMaxWidth().graphicsLayer { rotationZ = rotation },
                                contentScale = ContentScale.Fit,
                                colorFilter = colorFilter
                            )
                        } else {
                            Box(Modifier.fillMaxWidth().height(384.dp), contentAlignment = Alignment.Center) {
                                Text(trRaw("Sem preview"), color = Color(0xFF9CA3AF))
                            }
                        }
                    }

                    // ajustes
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(trRaw("Ajustes"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.weight(1f))
                        Row(Modifier.clickable {
                            rotation = 0f; brightness = 100f; contrast = 100f; saturation = 100f
                        }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            RefreshIcon(Modifier.size(16.dp), tint = Color(0xFF9CA3AF))
                            Text(trRaw("Redefinir"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                        }
                    }

                    // rotação
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(trRaw("Rotação:"), color = Color(0xFF9CA3AF), fontSize = 14.sp, modifier = Modifier.width(80.dp))
                        Box(Modifier.size(32.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF1F2937)).border(1.dp, Color(0xFF374151), RoundedCornerShape(6.dp)).clickable { rotation -= 90f }, contentAlignment = Alignment.Center) {
                            RefreshIcon(Modifier.size(16.dp).graphicsLayer { rotationZ = 180f }, tint = Color.White)
                        }
                        Box(Modifier.size(32.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF1F2937)).border(1.dp, Color(0xFF374151), RoundedCornerShape(6.dp)).clickable { rotation += 90f }, contentAlignment = Alignment.Center) {
                            RefreshIcon(Modifier.size(16.dp), tint = Color.White)
                        }
                        Text("${rotation.toInt()}°", color = Color(0xFF9CA3AF), fontSize = 14.sp)
                    }

                    FilterSlider(trRaw("Brilho"), brightness) { brightness = it }
                    FilterSlider(trRaw("Contraste"), contrast) { contrast = it }
                    FilterSlider(trRaw("Saturação"), saturation) { saturation = it }
                }
            }

            Spacer(Modifier.width(32.dp))

            // painel lateral (1/3)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                // file info
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111827)).border(1.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(trRaw("Informações do arquivo"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    InfoRow(trRaw("Nome"), file.name)
                    InfoRow(trRaw("Tamanho"), formatFileSize(file.size))
                    InfoRow(trRaw("Tipo"), file.type)
                }

                // metadata
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111827)).border(1.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(trRaw("Metadados"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)

                    Column {
                        Text(trRaw("Título"), color = Color(0xFFD1D5DB), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(4.dp))
                        WebTextField(value = title, onValueChange = { title = it }, placeholder = trRaw("Digite um título"))
                    }
                    Column {
                        Text(trRaw("Descrição"), color = Color(0xFFD1D5DB), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(4.dp))
                        WebTextField(value = description, onValueChange = { description = it }, placeholder = trRaw("Descreva a imagem"), singleLine = false)
                    }
                    Column {
                        Text(trRaw("Tags"), color = Color(0xFFD1D5DB), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.height(8.dp))
                        if (tags.isNotEmpty()) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                tags.take(4).forEach { tag ->
                                    Row(
                                        Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF9333EA).copy(alpha = 0.2f)).padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(tag, color = Color(0xFFC084FC), fontSize = 12.sp)
                                        Box(Modifier.size(12.dp).clickable { tags = tags - tag }, contentAlignment = Alignment.Center) {
                                            CloseIcon(Modifier.size(10.dp), tint = Color(0xFFC084FC))
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(Modifier.weight(1f)) {
                                WebTextField(value = tagInput, onValueChange = { tagInput = it }, placeholder = trRaw("Adicionar tag"))
                            }
                            Box(
                                Modifier.clip(RoundedCornerShape(8.dp)).background(Color.Transparent).border(1.dp, Color(0xFF4B5563), RoundedCornerShape(8.dp)).clickable {
                                    val t = tagInput.trim()
                                    if (t.isNotEmpty() && t !in tags) { tags = tags + t; tagInput = "" }
                                }.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) { Text(trRaw("Adicionar"), color = Color.White, fontSize = 14.sp) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterSlider(label: String, value: Float, onChange: (Float) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("$label:", color = Color(0xFF9CA3AF), fontSize = 14.sp)
            Text("${value.toInt()}%", color = Color(0xFF9CA3AF), fontSize = 14.sp)
        }
        Slider(
            value = value, onValueChange = onChange, valueRange = 0f..200f,
            colors = SliderDefaults.colors(thumbColor = Color(0xFF9333EA), activeTrackColor = Color(0xFF9333EA), inactiveTrackColor = Color(0xFF374151))
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("$label:", color = Color(0xFF9CA3AF), fontSize = 14.sp)
        Text(value, color = Color.White, fontSize = 14.sp)
    }
}

@Composable
private fun WebTextField(value: String, onValueChange: (String) -> Unit, placeholder: String, singleLine: Boolean = true) {
    TextField(
        value = value, onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = Color(0xFF6B7280), fontSize = 14.sp) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color(0xFF1F2937), unfocusedContainerColor = Color(0xFF1F2937),
            focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent,
            cursorColor = Color(0xFF9333EA), focusedTextColor = Color.White, unfocusedTextColor = Color.White
        ),
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth()
    )
}
