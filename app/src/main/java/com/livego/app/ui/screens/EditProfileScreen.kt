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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.*

data class EditProfilePhoto(val id: String = "", val url: String = "", val isVideo: Boolean = false)

// Réplica de components/EditProfileScreen.tsx — edição de perfil com grade de fotos e linhas editáveis.
@Composable
fun EditProfileScreen(
    photos: List<EditProfilePhoto> = emptyList(),
    values: Map<String, String> = emptyMap(),
    country: String = "br",
    isSaving: Boolean = false,
    onBack: () -> Unit = {},
    onSave: () -> Unit = {},
    onFieldChange: (String, String) -> Unit = { _, _ -> },
    onAddPhoto: () -> Unit = {},
    onRemovePhoto: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var editingField by remember { mutableStateOf<String?>(null) }
    val fields = listOf(
        "name" to trRaw("Apelido"), "gender" to trRaw("Gênero"), "birthday" to trRaw("Aniversário"),
        "bio" to trRaw("Apresentar-se"), "residence" to trRaw("Residência atual"),
        "emotional_status" to trRaw("Estado emocional"), "tags" to trRaw("Tags"), "profession" to trRaw("Profissão")
    )

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Column(Modifier.fillMaxSize()) {
            // header
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.clickable { onBack() }.padding(4.dp)) {
                    BackIcon(Modifier.size(24.dp), tint = Color.White)
                }
                Text(trRaw("Editar o perfil"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                Text(
                    if (isSaving) trRaw("Salvando...") else trRaw("Concluir"),
                    color = Color(0xFF9333EA),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(enabled = !isSaving) { onSave() },
                )
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF18181B)))

            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)) {
                // aviso de upload
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF27272A).copy(alpha = 0.6f))
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    InfoIcon(Modifier.size(20.dp), tint = Color(0xFF9333EA))
                    Text(trRaw("Faça upload de fotos reais e nítidas, deixe o destino começar no avatar da beleza"), color = Color(0xFFD4D4D8), fontSize = 13.sp)
                }

                // grade de fotos 4 colunas
                val gridItems = photos.take(7) + listOf(null) // + tile de adicionar (máx 8)
                Column {
                    for (row in gridItems.chunked(4)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { photo ->
                                if (photo == null) {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF18181B))
                                            .clickable { onAddPhoto() },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        PlusIcon(Modifier.size(24.dp), tint = Color(0xFF52525B))
                                    }
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF2C2C2E))
                                    ) {
                                        AsyncImage(model = photo.url, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                        if (photo.isVideo) {
                                            Box(Modifier.align(Alignment.Center)) {
                                                PlayIcon(Modifier.size(24.dp), tint = Color.White.copy(alpha = 0.8f))
                                            }
                                        }
                                        Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(Color.Black.copy(alpha = 0.6f)).padding(vertical = 2.dp)) {
                                            Text(trRaw("Retrato"), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                                        }
                                        Box(Modifier.align(Alignment.TopEnd).padding(4.dp).size(16.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.4f))) {
                                            BrazilFlagIcon(Modifier.fillMaxSize().padding(2.dp))
                                        }
                                        Box(
                                            modifier = Modifier.align(Alignment.TopStart).padding(4.dp).size(16.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.2f)).clickable { onRemovePhoto(photo.id) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            TrashIcon(Modifier.size(12.dp), tint = Color.White)
                                        }
                                    }
                                }
                            }
                            repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                Text(trRaw("${photos.size}/8 Clique para ver e apagar imagens"), color = Color(0xFF71717A), fontSize = 11.sp, modifier = Modifier.padding(bottom = 16.dp))

                // linhas editáveis
                Column(Modifier.padding(bottom = 32.dp)) {
                    fields.forEach { (key, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { editingField = key }
                                .padding(vertical = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    values[key]?.ifEmpty { null } ?: trRaw("Não especificado"),
                                    color = Color(0xFF71717A), fontSize = 14.sp,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.widthIn(max = 180.dp)
                                )
                                ChevronRightIcon(Modifier.size(16.dp), tint = Color(0xFF3F3F46))
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF18181B)))
                    }
                }
            }
        }

        // modal de edição do campo
        editingField?.let { field ->
            val isArea = field == "bio"
            val isGender = field == "gender"
            val title = fields.firstOrNull { it.first == field }?.second ?: ""
            EditFieldModal(
                title = title,
                isOpen = true,
                isArea = isArea,
                isGender = isGender,
                initialValue = values[field] ?: "",
                onClose = { editingField = null },
                onSave = { editingField = null; onFieldChange(field, it) }
            )
        }
    }
}

@Composable
private fun EditFieldModal(
    title: String,
    isOpen: Boolean,
    isArea: Boolean = false,
    isGender: Boolean = false,
    initialValue: String = "",
    onClose: () -> Unit,
    onSave: (String) -> Unit
) {
    if (!isOpen) return
    var value by remember { mutableStateOf(initialValue) }
    var gender by remember { mutableStateOf(if (isGender) initialValue.ifEmpty { "not_specified" } else "") }
    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)).clickable { onClose() }, contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1C1C1E))
                .padding(16.dp)
                .clickable(enabled = false) {},
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Box(Modifier.clickable { onClose() }.padding(4.dp)) {
                    CloseIcon(Modifier.size(24.dp), tint = Color(0xFF9CA3AF))
                }
            }
            Spacer(Modifier.height(16.dp))

            when {
                isGender -> {
                    listOf("male" to "Masculino", "female" to "Feminino", "not_specified" to "Prefiro não dizer").forEach { (v, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF2C2C2E))
                                .clickable { gender = v }
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(label, color = Color.White, fontSize = 16.sp)
                            if (gender == v) CheckIcon(Modifier.size(24.dp), tint = Color(0xFFA855F7))
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
                isArea -> {
                    BasicTextField(
                        value = value, onValueChange = { value = it },
                        modifier = Modifier.fillMaxWidth().height(128.dp).clip(RoundedCornerShape(6.dp)).background(Color(0xFF2C2C2E)).border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(6.dp)).padding(12.dp),
                        textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                        decorationBox = { inner -> Box { if (value.isEmpty()) Text(trRaw("Digite..."), color = Color(0xFF6B7280), fontSize = 16.sp); inner() } }
                    )
                }
                else -> {
                    BasicTextField(
                        value = value, onValueChange = { value = it },
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(6.dp)).background(Color(0xFF2C2C2E)).border(1.dp, Color.Gray.copy(alpha = 0.4f), RoundedCornerShape(6.dp)).padding(horizontal = 12.dp, vertical = 10.dp),
                        textStyle = TextStyle(color = Color.White, fontSize = 16.sp),
                        singleLine = true,
                        decorationBox = { inner -> Box { if (value.isEmpty()) Text(trRaw("Digite..."), color = Color(0xFF6B7280), fontSize = 16.sp); inner() } }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF4B5563)).clickable { onClose() }.padding(horizontal = 24.dp, vertical = 8.dp)) {
                    Text(trRaw("Cancelar"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.width(12.dp))
                Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF9333EA)).clickable { onSave(if (isGender) gender else value) }.padding(horizontal = 24.dp, vertical = 8.dp)) {
                    Text(trRaw("Salvar"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
