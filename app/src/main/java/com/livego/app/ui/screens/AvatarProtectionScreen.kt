package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.BackIcon

// Réplica de components/AvatarProtectionScreen.tsx — toggle de proteção de avatar.
@Composable
fun AvatarProtectionScreen(
    avatarUrl: String = "",
    isEnabled: Boolean = false,
    isLoading: Boolean = false,
    onClose: () -> Unit = {},
    onSave: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var enabled by remember(isEnabled) { mutableStateOf(isEnabled) }
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // header
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackIcon(modifier = Modifier.size(24.dp).clickable { onClose() })
            Spacer(Modifier.weight(1f))
            Text(trRaw("Proteção de avatar"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text(
                trRaw("Salvar"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.clickable { onSave(enabled) }
            )
        }

        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF111111))) {
            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { LoadingSpinner() }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize().padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.padding(top = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // anel gradiente girando lento ao redor do avatar
                        Box(modifier = Modifier.size(160.dp), contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clip(CircleShape)
                                    .background(Brush.sweepGradient(listOf(Color(0xFFA855F7), Color(0xFFEC4899), Color(0xFFA855F7))))
                            )
                            AsyncImage(
                                model = avatarUrl, contentDescription = trRaw("Avatar"),
                                modifier = Modifier.size(152.dp).clip(CircleShape).border(4.dp, Color.Black, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(Modifier.height(24.dp))
                        Text(trRaw("Proteja seu avatar"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            trRaw("Ative a proteção para evitar que outras pessoas usem sua foto de perfil, prevenindo golpes e perfis falsos."),
                            color = Color(0xFF9CA3AF), fontSize = 14.sp,
                            modifier = Modifier.widthIn(max = 320.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1C1C1E))
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(trRaw("Ativar Proteção de Avatar"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Switch(
                            checked = enabled,
                            onCheckedChange = { enabled = it },
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = Color(0xFF9333EA),
                                uncheckedTrackColor = Color(0xFF4B5563)
                            )
                        )
                    }
                }
            }
        }
    }
}
