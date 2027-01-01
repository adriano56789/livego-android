package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.*

// Réplica de components/GoLiveScreen.tsx — prévia da câmera + formulário + ferramentas + botão iniciar.
@Composable
fun GoLiveScreen(
    streamTitle: String = "",
    streamDescription: String = "",
    coverUrl: String = "",
    selectedCategory: String = "",
    selectedRegionName: String = "",
    selectedRegionFlagUrl: String = "",
    isPrivate: Boolean = false,
    entryFee: Int = 0,
    isVoiceRoom: Boolean = false,
    isInviteMode: Boolean = false,
    cameraPreview: @Composable (Modifier) -> Unit = { Box(it.background(Color.Black)) },
    isBeautyPanelOpen: Boolean = false,
    onTitleChange: (String) -> Unit = {},
    onDescriptionChange: (String) -> Unit = {},
    onSave: () -> Unit = {},
    onAddCover: () -> Unit = {},
    onCategoryClick: () -> Unit = {},
    onRegionClick: () -> Unit = {},
    onRegionChange: () -> Unit = {},
    onTogglePrivate: () -> Unit = {},
    onEntryFeeChange: (Int) -> Unit = {},
    onSaveEntryFee: () -> Unit = {},
    onToggleVoiceRoom: () -> Unit = {},
    onTogglePk: () -> Unit = {},
    onOpenManual: () -> Unit = {},
    onOpenBeauty: () -> Unit = {},
    onSelectResolution: () -> Unit = {},
    onSwitchCamera: () -> Unit = {},
    onToggleUi: () -> Unit = {},
    onClose: () -> Unit = {},
    onStartStream: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // prévia da câmera
        cameraPreview(Modifier.fillMaxSize())

        // overlay fecha painel de beleza ao tocar fora
        Box(Modifier.fillMaxSize().clickable { onToggleUi() })

        // header superior direito
        Row(
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f)).clickable { onSwitchCamera() }, contentAlignment = Alignment.Center) {
                SwitchCameraIcon(Modifier.size(20.dp), tint = Color.White)
            }
            Box(Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f)).clickable { onToggleUi() }, contentAlignment = Alignment.Center) {
                ExpandIcon(Modifier.size(20.dp), tint = Color.White)
            }
            Box(Modifier.size(32.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.15f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
                CloseIcon(Modifier.size(20.dp), tint = Color.White)
            }
        }

        // formulário + ferramentas (parte inferior)
        if (!isBeautyPanelOpen) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                // formulário de configuração
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1C1C1E).copy(alpha = 0.8f))
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // capa
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF27272A).copy(alpha = 0.8f))
                            .clickable { onAddCover() },
                        contentAlignment = Alignment.Center
                    ) {
                        if (coverUrl.isNotEmpty()) {
                            AsyncImage(model = coverUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("+", color = Color(0xFFD4D4D8), fontSize = 24.sp, fontWeight = FontWeight.Light)
                                Text(trRaw("Adicionar\nCapa"), color = Color(0xFFD4D4D8), fontSize = 10.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                            }
                        }
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BasicTextField(
                            value = streamTitle, onValueChange = onTitleChange,
                            textStyle = TextStyle(color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.Bold),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            decorationBox = { inner -> Box { if (streamTitle.isEmpty()) Text(trRaw("Adicione um título"), color = Color.Gray, fontSize = 18.sp, fontWeight = FontWeight.Bold); inner() } }
                        )
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.DarkGray.copy(alpha = 0.6f)))
                        BasicTextField(
                            value = streamDescription, onValueChange = onDescriptionChange,
                            textStyle = TextStyle(color = Color.Black, fontSize = 14.sp),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                            decorationBox = { inner -> Box { if (streamDescription.isEmpty()) Text(trRaw("Adicione uma descrição"), color = Color.Gray, fontSize = 14.sp); inner() } }
                        )
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.DarkGray.copy(alpha = 0.6f)))
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF3F3F46).copy(alpha = 0.8f))
                            .clickable { onSave() }
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(trRaw("Salvar"), color = Color.Black, fontSize = 14.sp)
                    }
                }

                Spacer(Modifier.height(16.dp))

                // categoria + região
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF2A2A2E).copy(alpha = 0.8f))
                            .clickable { onCategoryClick() }
                            .padding(horizontal = 16.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(selectedCategory.ifEmpty { trRaw("Categoria") }, color = Color(0xFFE2E2E2), fontSize = 13.sp)
                        ChevronRightIcon(Modifier.size(12.dp), tint = Color(0xFFD4D4D8))
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFF2A2A2E).copy(alpha = 0.8f))
                            .clickable { onRegionClick() }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (selectedRegionFlagUrl.isNotEmpty()) {
                            AsyncImage(model = selectedRegionFlagUrl, contentDescription = null, modifier = Modifier.size(16.dp).clip(RoundedCornerShape(3.dp)), contentScale = ContentScale.Crop)
                        } else {
                            Text("🌍", fontSize = 12.sp)
                        }
                        Text(selectedRegionName.ifEmpty { trRaw("Região") }, color = Color(0xFFE2E2E2), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(Modifier.height(16.dp))

                // painel de ferramentas
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1C1C1E).copy(alpha = 0.9f))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                        .padding(16.dp)
                ) {
                    Text(trRaw("Configurações da Live"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    Spacer(Modifier.height(8.dp))

                    GoLiveToolRow({ BookOpenIcon(Modifier.size(20.dp), tint = Color(0xFF9CA3AF)) }, trRaw("Manual de Transmissão ao Vivo"), onClick = onOpenManual)
                    GoLiveToolRow({ SparklesIcon(Modifier.size(20.dp), tint = Color(0xFF9CA3AF)) }, trRaw("Efeitos de Beleza"), onClick = onOpenBeauty)
                    GoLiveToolRow({ CameraIcon(Modifier.size(20.dp), tint = Color(0xFF9CA3AF)) }, trRaw("Resolução da Câmera"), trailing = "1080p", onClick = onSelectResolution)
                    GoLiveToolRow({ Box(Modifier.clip(RoundedCornerShape(3.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFF9333EA)))).padding(horizontal = 4.dp, vertical = 2.dp)) {
                        Text(trRaw("PK"), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    } }, trRaw("Batalha PK"), toggle = true) { onTogglePk() }
                    GoLiveToolRow({ LockIcon(Modifier.size(20.dp), tint = Color(0xFF9CA3AF)) }, trRaw("Sala Privada"), toggle = isPrivate) { onTogglePrivate() }

                    // taxa de entrada
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("💎", fontSize = 18.sp)
                            Column {
                                Text(trRaw("Taxa de Entrada"), color = Color(0xFFE2E2E2), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text(trRaw("Cobrar diamantes para entrar"), color = Color(0xFF71717A), fontSize = 11.sp)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            BasicTextField(
                                value = if (entryFee > 0) entryFee.toString() else "",
                                onValueChange = { v -> onEntryFeeChange(v.filter { it.isDigit() }.toIntOrNull() ?: 0) },
                                textStyle = TextStyle(color = Color(0xFFE2E2E2), fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
                                singleLine = true,
                                modifier = Modifier.width(64.dp).clip(RoundedCornerShape(8.dp)).background(Color(0xFF2A2A2E)).border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(8.dp)).padding(horizontal = 8.dp, vertical = 6.dp),
                                decorationBox = { inner -> Box(contentAlignment = Alignment.CenterEnd) { inner() } }
                            )
                            Text("💎", color = Color(0xFF9747FF), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.06f)))

                    GoLiveToolRow({ MicrophoneIcon(Modifier.size(20.dp), tint = Color(0xFF9CA3AF)) }, trRaw("Sala de Voz"), subtitle = trRaw("Converse por voz com avatar"), toggle = isVoiceRoom, toggleColor = Color(0xFF00E5FF)) { onToggleVoiceRoom() }
                }

                Spacer(Modifier.height(16.dp))

                // botão iniciar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(
                            when {
                                isInviteMode -> Color(0xFF2563EB)
                                isVoiceRoom -> Color(0xFF0891B2)
                                else -> Color(0xFF22C55E)
                            }
                        )
                        .clickable { onStartStream() }
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        when {
                            isInviteMode -> trRaw("Entrar na Sala")
                            isVoiceRoom -> trRaw("Iniciar Sala de Voz")
                            else -> trRaw("Iniciar Transmissão")
                        },
                        color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun GoLiveToolRow(
    icon: @Composable () -> Unit,
    label: String,
    subtitle: String? = null,
    trailing: String? = null,
    toggle: Boolean? = null,
    toggleColor: Color = Color(0xFF9747FF),
    onClick: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = toggle == null) { onClick() }
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
            icon()
            if (subtitle != null) {
                Column {
                    Text(label, color = Color(0xFFE2E2E2), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(subtitle, color = Color(0xFF71717A), fontSize = 11.sp)
                }
            } else {
                Text(label, color = Color(0xFFE2E2E2), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
        }
        when {
            toggle != null -> Box(
                modifier = Modifier
                    .width(44.dp).height(24.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (toggle) toggleColor else Color(0xFF2A2A2E)),
                contentAlignment = if (toggle) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                Box(Modifier.padding(2.dp).size(20.dp).clip(CircleShape).background(Color.White))
            }
            trailing != null -> Text(trailing, color = Color(0xFF00E5FF), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            else -> ChevronRightIcon(Modifier.size(16.dp), tint = Color(0xFF6B7280))
        }
    }
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.06f)))
}
