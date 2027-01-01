package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.CheckIcon
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.DownloadIcon
import com.livego.app.ui.screens.icons.InfoIcon
import androidx.compose.ui.graphics.graphicsLayer

/** Réplica de components/upload/UploadStatus.tsx — só design. */
enum class UploadStepStatus { PENDING, UPLOADING, PROCESSING, COMPLETED, ERROR }

data class UploadStepUi(
    val id: String = "",
    val name: String = "",
    val status: UploadStepStatus = UploadStepStatus.PENDING,
    val progress: Int = 0,
    val error: String? = null,
)

data class UploadMetadataUi(
    val title: String = "",
    val description: String = "",
    val tags: List<String> = emptyList(),
    val category: String = "",
)

@Composable
fun UploadStatus(
    fileName: String = "",
    fileSize: Long = 0,
    fileType: String = "",
    previewUrl: String = "",
    steps: List<UploadStepUi> = emptyList(),
    overallProgress: Float = 0f,
    isUploading: Boolean = false,
    estimatedTime: String = "",
    metadata: UploadMetadataUi? = null,
    canCancel: Boolean = true,
    onCancel: () -> Unit = {},
    onComplete: () -> Unit = {},
    onError: (String) -> Unit = {},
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
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF9333EA).copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    DownloadIcon(Modifier.size(20.dp).graphicsLayer { rotationZ = 180f }, tint = Color(0xFF9333EA))
                }
                Column {
                    Text(trRaw("Upload de Imagem"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        if (isUploading) trRaw("Processando...") else if (overallProgress >= 100f) trRaw("Concluído") else trRaw("Aguardando"),
                        color = Color(0xFF9CA3AF), fontSize = 14.sp
                    )
                }
            }
            Spacer(Modifier.weight(1f))
            if (canCancel) {
                Row(Modifier.clickable { onCancel() }, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CloseIcon(Modifier.size(20.dp), tint = Color.White)
                    Text(trRaw("Cancelar"), color = Color.White, fontSize = 16.sp)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))

        Row(Modifier.fillMaxSize().padding(16.dp)) {
            // coluna principal
            Column(Modifier.weight(2f), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                // progresso geral
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111827)).border(1.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp)).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(trRaw("Progresso geral"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        Spacer(Modifier.weight(1f))
                        Text("${overallProgress.toInt()}%", color = Color(0xFF9333EA), fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { (overallProgress / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF9333EA), trackColor = Color(0xFF374151)
                    )
                    if (isUploading && estimatedTime.isNotEmpty()) {
                        Text(trRaw("Tempo estimado: $estimatedTime"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                    }
                }

                // steps
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111827)).border(1.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp)).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(trRaw("Etapas"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                    steps.forEach { step ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                            Box(Modifier.size(20.dp), contentAlignment = Alignment.Center) {
                                when (step.status) {
                                    UploadStepStatus.COMPLETED -> CheckIcon(Modifier.size(20.dp), tint = Color(0xFF22C55E))
                                    UploadStepStatus.ERROR -> CloseIcon(Modifier.size(20.dp), tint = Color(0xFFEF4444))
                                    UploadStepStatus.UPLOADING, UploadStepStatus.PROCESSING ->
                                        Box(Modifier.size(16.dp).clip(CircleShape).border(2.dp, Color(0xFF9333EA), CircleShape))
                                    UploadStepStatus.PENDING ->
                                        Box(Modifier.size(20.dp).clip(CircleShape).border(2.dp, Color(0xFF4B5563), CircleShape))
                                }
                            }
                            Column(Modifier.weight(1f)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        step.name,
                                        color = when (step.status) {
                                            UploadStepStatus.ERROR -> Color(0xFFF87171)
                                            UploadStepStatus.COMPLETED -> Color(0xFF4ADE80)
                                            UploadStepStatus.UPLOADING, UploadStepStatus.PROCESSING -> Color.White
                                            UploadStepStatus.PENDING -> Color(0xFF9CA3AF)
                                        },
                                        fontSize = 16.sp, fontWeight = FontWeight.Medium
                                    )
                                    if (step.status == UploadStepStatus.UPLOADING || step.status == UploadStepStatus.PROCESSING) {
                                        Text("${step.progress}%", color = Color(0xFF9CA3AF), fontSize = 14.sp)
                                    }
                                }
                                if (!step.error.isNullOrEmpty()) {
                                    Text(step.error, color = Color(0xFFF87171), fontSize = 14.sp)
                                }
                                if (step.status == UploadStepStatus.UPLOADING || step.status == UploadStepStatus.PROCESSING) {
                                    Spacer(Modifier.height(8.dp))
                                    LinearProgressIndicator(
                                        progress = { (step.progress / 100f).coerceIn(0f, 1f) },
                                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                        color = Color(0xFF9333EA), trackColor = Color(0xFF374151)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.width(32.dp))

            // sidebar
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(24.dp)) {
                // file preview
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111827)).border(1.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(trRaw("Arquivo"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                    Box(Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(8.dp)).background(Color(0xFF1F2937))) {
                        if (previewUrl.isNotEmpty()) {
                            AsyncImage(model = previewUrl, contentDescription = trRaw("Preview"), modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        }
                    }
                    InfoRow(trRaw("Nome"), fileName)
                    InfoRow(trRaw("Tamanho"), formatFileSize(fileSize))
                    InfoRow(trRaw("Tipo"), fileType)
                }

                // metadata
                if (metadata != null) {
                    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF111827)).border(1.dp, Color(0xFF1F2937), RoundedCornerShape(12.dp)).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(trRaw("Metadados"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        if (metadata.title.isNotEmpty()) {
                            Column {
                                Text(trRaw("Título"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                                Text(metadata.title, color = Color.White, fontSize = 14.sp)
                            }
                        }
                        if (metadata.description.isNotEmpty()) {
                            Column {
                                Text(trRaw("Descrição"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                                Text(metadata.description, color = Color.White, fontSize = 14.sp)
                            }
                        }
                        if (metadata.tags.isNotEmpty()) {
                            Column {
                                Text(trRaw("Tags"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                                Spacer(Modifier.height(4.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    metadata.tags.take(4).forEach { tag ->
                                        Box(Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFF9333EA).copy(alpha = 0.2f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                            Text(tag, color = Color(0xFFC084FC), fontSize = 12.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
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
