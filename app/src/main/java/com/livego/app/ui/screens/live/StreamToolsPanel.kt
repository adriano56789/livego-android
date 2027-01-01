package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.*

/** Réplica de components/live/StreamToolsPanel.tsx — card "Ferramentas" do GoLive. */
@Composable
fun StreamToolsPanel(
    isPrivate: Boolean = false,
    entryFee: Int = 0,
    isVoiceRoom: Boolean = false,
    isInviteMode: Boolean = false,
    hasCameraResolution: Boolean = true,
    currentResolution: String = "720p",
    onOpenManual: () -> Unit = {},
    onOpenBeautyPanel: () -> Unit = {},
    onTogglePrivate: () -> Unit = {},
    onEntryFeeChange: (Int) -> Unit = {},
    onSaveEntryFee: () -> Unit = {},
    onToggleVoiceRoom: () -> Unit = {},
    onSelectCameraResolution: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var resOpen by remember { mutableStateOf(false) }
    var feeText by remember { mutableStateOf(if (entryFee > 0) entryFee.toString() else "") }
    val resOptions = listOf("1080p" to "1080p", "720p" to "720p", "480p" to "480p", "360p" to "360p", "auto" to trRaw("Automática"))

    Column(
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1C1C1E).copy(alpha = 0.9f)).padding(16.dp)
    ) {
        Text(trRaw("Ferramentas"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        Spacer(Modifier.height(8.dp))

        // Manual
        ToolsRow({ BookOpenIcon(Modifier.size(20.dp), tint = Color(0xFF9CA3AF)) }, trRaw("Manual da live"), onOpenManual)
        // Beleza
        ToolsRow({ SparklesIcon(Modifier.size(20.dp), tint = Color(0xFF9CA3AF)) }, trRaw("Efeitos de beleza"), onOpenBeautyPanel)
        // Resolução da câmera
        if (hasCameraResolution) {
            Row(Modifier.fillMaxWidth().clickable { resOpen = !resOpen }.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                CameraIcon(Modifier.size(20.dp), tint = Color(0xFF9CA3AF))
                Spacer(Modifier.width(12.dp))
                Text(trRaw("Resolução da câmera"), color = Color(0xFFE2E2E2), fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                Text(resOptions.firstOrNull { it.first == currentResolution }?.second ?: currentResolution, color = Color(0xFF00E5FF), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            if (resOpen) {
                resOptions.forEach { (key, label) ->
                    val selected = currentResolution == key
                    Box(
                        Modifier.fillMaxWidth().padding(bottom = 4.dp).clip(RoundedCornerShape(12.dp))
                            .background(if (selected) Color(0xFFBD00FF).copy(alpha = 0.25f) else Color.Transparent)
                            .clickable { onSelectCameraResolution(key); resOpen = false }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(label, color = if (selected) Color.White else Color(0xFFD1D5DB), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }

        if (!isInviteMode) {
            // PK battle toggle (sempre ligado no web)
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.clip(RoundedCornerShape(4.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFF9333EA)))).padding(horizontal = 4.dp, vertical = 2.dp)) {
                    Text(trRaw("PK"), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(12.dp))
                Text(trRaw("Batalha PK"), color = Color(0xFFE2E2E2), fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                PanelSwitch(true, tint = Color(0xFF9747FF)) {}
            }
            // Sala privada
            Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                LockIcon(Modifier.size(20.dp), tint = Color(0xFF9CA3AF))
                Spacer(Modifier.width(12.dp))
                Text(trRaw("Sala privada"), color = Color(0xFFE2E2E2), fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                PanelSwitch(isPrivate, tint = Color(0xFF9747FF), onToggle = onTogglePrivate)
            }
            // Taxa de entrada (só se privada)
            if (isPrivate) {
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("💎", fontSize = 18.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(trRaw("Taxa de entrada"), color = Color(0xFFE2E2E2), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(trRaw("Diamantes cobrados para entrar"), color = Color(0xFF6B7280), fontSize = 11.sp)
                    }
                    TextField(
                        value = feeText, onValueChange = { feeText = it.filter(Char::isDigit).take(5); onEntryFeeChange(it.toIntOrNull() ?: 0) },
                        placeholder = { Text("0", color = Color(0xFF6B7280)) },
                        singleLine = true,
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF2A2A2E), unfocusedContainerColor = Color(0xFF2A2A2E),
                            focusedIndicatorColor = Color(0xFF9747FF), unfocusedIndicatorColor = Color(0xFF9747FF).copy(alpha = 0.1f),
                            cursorColor = Color.White, focusedTextColor = Color(0xFFE2E2E2), unfocusedTextColor = Color(0xFFE2E2E2)
                        ),
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.End),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.width(64.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("💎", fontSize = 12.sp)
                    Spacer(Modifier.width(6.dp))
                    Box(
                        Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF9747FF).copy(alpha = 0.2f))
                            .clickable { onSaveEntryFee() },
                        contentAlignment = Alignment.Center
                    ) { Text("💾", fontSize = 14.sp) }
                }
            }
            // Sala de voz
            if (hasCameraResolution.not() || true) {
                Row(Modifier.fillMaxWidth().padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                    MicrophoneIcon(Modifier.size(20.dp), tint = Color(0xFF9CA3AF))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(trRaw("Sala de voz"), color = Color(0xFFE2E2E2), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text(trRaw("Permite espectadores falarem no mic"), color = Color(0xFF6B7280), fontSize = 11.sp)
                    }
                    PanelSwitch(isVoiceRoom, tint = Color(0xFF00E5FF), onToggle = onToggleVoiceRoom)
                }
            }
        }
    }
}

@Composable
private fun ToolsRow(icon: @Composable () -> Unit, label: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(20.dp)) { icon() }
        Spacer(Modifier.width(12.dp))
        Text(label, color = Color(0xFFE2E2E2), fontSize = 14.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
        ChevronRightIcon(Modifier.size(16.dp), tint = Color(0xFF6B7280))
    }
}

/** Switch 44x24 estilo peer-checked do web (track #9747FF / #00e5ff). */
@Composable
private fun PanelSwitch(checked: Boolean, tint: Color, onToggle: () -> Unit = {}) {
    Box(
        Modifier.width(44.dp).height(24.dp).clip(RoundedCornerShape(50))
            .background(if (checked) tint else Color(0xFF2A2A2E))
            .clickable { onToggle() }
    ) {
        Box(
            Modifier.align(if (checked) Alignment.CenterEnd else Alignment.CenterStart)
                .padding(2.dp).size(20.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color.White)
        )
    }
}
