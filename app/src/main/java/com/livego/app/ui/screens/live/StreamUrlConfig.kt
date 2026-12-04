package com.livego.app.ui.screens.live

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.CopyIcon

/** Réplica de components/live/StreamUrlConfig.tsx — cards de URL RTMP/SRT/WHIP + playback. */
@Composable
fun StreamUrlConfig(
    streamType: String = "WebRTC",
    isInviteMode: Boolean = false,
    isEditingUrls: Boolean = false,
    rtmpUrl: String = "",
    streamKey: String = "",
    srtUrl: String = "",
    playbackUrl: String = "",
    whipUrl: String = "",
    editRtmpUrl: String = "",
    editStreamKey: String = "",
    editSrtUrl: String = "",
    editPlaybackUrl: String = "",
    editWhipUrl: String = "",
    onToggleEditMode: () -> Unit = {},
    onSaveUrls: () -> Unit = {},
    onUrlChange: (String, String) -> Unit = { _, _ -> },
    onCopyToClipboard: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (isInviteMode) return

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (streamType == "RTMP" || streamType == "SRT" || streamType == "WebRTC") {
            UrlConfigCard(
                title = when (streamType) { "RTMP" -> "URLs RTMP"; "SRT" -> "URL SRT"; else -> "URL WHIP" },
                isEditing = isEditingUrls,
                onToggleEdit = onToggleEditMode, onSave = onSaveUrls
            ) {
                when (streamType) {
                    "RTMP" -> {
                        UrlField("Servidor RTMP", if (isEditingUrls) editRtmpUrl else rtmpUrl, isEditingUrls, { onUrlChange("editRtmpUrl", it) }, { onCopyToClipboard(if (isEditingUrls) editRtmpUrl else rtmpUrl) })
                        UrlField("Stream Key", if (isEditingUrls) editStreamKey else streamKey, isEditingUrls, { onUrlChange("editStreamKey", it) }, { onCopyToClipboard(if (isEditingUrls) editStreamKey else streamKey) })
                    }
                    "SRT" -> {
                        UrlField("URL SRT", if (isEditingUrls) editSrtUrl else srtUrl, isEditingUrls, { onUrlChange("editSrtUrl", it) }, { onCopyToClipboard(if (isEditingUrls) editSrtUrl else srtUrl) })
                    }
                    else -> {
                        UrlField("URL WHIP", if (isEditingUrls) editWhipUrl else whipUrl, isEditingUrls, { onUrlChange("editWhipUrl", it) }, { onCopyToClipboard(if (isEditingUrls) editWhipUrl else whipUrl) })
                        UrlField("Stream Key", streamKey, false, {}, { onCopyToClipboard(streamKey) })
                    }
                }
                Text("Copie as URLs para o software de transmissão (OBS, etc).", color = Color(0xFF6B7280), fontSize = 10.sp)
            }
        }
        // playback URL (sempre visível nos 3 tipos)
        UrlConfigCard(
            title = "URL de reprodução (WHEP)",
            isEditing = isEditingUrls,
            showButtons = false,
            onToggleEdit = onToggleEditMode, onSave = onSaveUrls
        ) {
            UrlField(
                "Playback URL",
                if (isEditingUrls) editPlaybackUrl else playbackUrl,
                isEditingUrls, { onUrlChange("editPlaybackUrl", it) },
                { onCopyToClipboard(if (isEditingUrls) editPlaybackUrl else playbackUrl) }
            )
        }
    }
}

@Composable
private fun UrlConfigCard(
    title: String,
    isEditing: Boolean,
    onToggleEdit: () -> Unit,
    onSave: () -> Unit,
    showButtons: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
            .background(Color.Black.copy(alpha = 0.2f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
            .padding(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            if (showButtons) {
                if (isEditing) {
                    Text("Salvar URLs", color = Color(0xFF4ADE80), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFF16A34A).copy(alpha = 0.2f)).clickable { onSave() }.padding(horizontal = 12.dp, vertical = 4.dp))
                    Spacer(Modifier.width(8.dp))
                }
                Text(
                    if (isEditing) "Cancelar" else "Editar URLs",
                    color = if (isEditing) Color(0xFFF87171) else Color(0xFF60A5FA), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.clip(RoundedCornerShape(4.dp))
                        .background(if (isEditing) Color(0xFFEF4444).copy(alpha = 0.2f) else Color(0xFF3B82F6).copy(alpha = 0.2f))
                        .clickable { onToggleEdit() }.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            } else if (!isEditing) {
                Text("Editar", color = Color(0xFF60A5FA), fontSize = 10.sp,
                    modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFF3B82F6).copy(alpha = 0.2f)).clickable { onToggleEdit() }.padding(horizontal = 8.dp, vertical = 2.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        content()
    }
}

@Composable
private fun UrlField(label: String, value: String, editing: Boolean, onChange: (String) -> Unit, onCopy: () -> Unit) {
    Column(Modifier.padding(bottom = 8.dp)) {
        Text(label, color = Color(0xFF9CA3AF), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (editing) {
                TextField(
                    value = value, onValueChange = onChange,
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFF1A1A2E), unfocusedContainerColor = Color(0xFF1A1A2E),
                        focusedIndicatorColor = Color(0xFF3B82F6).copy(alpha = 0.5f), unfocusedIndicatorColor = Color(0xFF3B82F6).copy(alpha = 0.5f),
                        cursorColor = Color.White, focusedTextColor = Color.White, unfocusedTextColor = Color.White
                    ),
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier.weight(1f)
                )
            } else {
                Box(
                    Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).background(Color(0xFF111111))
                        .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(6.dp))
                        .padding(8.dp)
                ) {
                    Text(value.ifEmpty { "Aguardando..." }, color = Color.White, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
            Spacer(Modifier.width(8.dp))
            Box(Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF333333)).clickable { onCopy() }.padding(8.dp)) {
                CopyIcon(Modifier.size(16.dp), tint = Color.White)
            }
        }
    }
}
