package com.livego.app.ui.voiceroom

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * Sala de voz — equivalente ao VoiceRoom.tsx web: grade circular de
 * participantes com assentos, microfone liga/desliga, chat de texto.
 */
@Composable
fun VoiceRoomScreen(roomId: String, onBack: () -> Unit) {
    val me by AuthStore.user.collectAsState()
    var room by remember { mutableStateOf<Map<String, Any?>?>(null) }
    var participants by remember { mutableStateOf<List<Map<String, Any?>>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var micOn by remember { mutableStateOf(true) }
    var input by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            try {
                val res = ApiClient.api.getVoiceRoom(roomId)
                @Suppress("UNCHECKED_CAST")
                room = res["data"] as? Map<String, Any?> ?: res
                @Suppress("UNCHECKED_CAST")
                participants = (room?.get("participants") as? List<Map<String, Any?>>)
                    ?: (res["participants"] as? List<Map<String, Any?>>)
                    ?: emptyList()
            } catch (_: Exception) {}
            loading = false
        }
    }
    LaunchedEffect(roomId) {
        load()
        ApiClient.api.joinVoiceRoom(roomId)
    }

    Column(Modifier.fillMaxSize().background(BgDeep)) {
        // Header
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = TextPrimary)
            }
            Column {
                Text(
                    (room?.get("name") as? String) ?: "Sala de Voz",
                    color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold,
                )
                Text("${participants.size} participantes", color = TextSecondary, fontSize = 12.sp)
            }
        }

        if (loading) {
            LoadingBox(Modifier.weight(1f))
        } else {
            // Grade de participantes
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.weight(1f).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(participants) { p ->
                    val speaking = p["speaking"] as? Boolean ?: false
                    val muted = p["muted"] as? Boolean ?: false
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box {
                            UserAvatarUrl(
                                p["avatarUrl"] as? String ?: p["avatar"] as? String,
                                p["name"] as? String,
                                size = 64.dp,
                                modifier = Modifier.then(
                                    if (speaking) Modifier.clip(CircleShape)
                                        .background(Color(0x403B82F6))
                                        .padding(3.dp)
                                    else Modifier
                                ),
                            )
                            if (!muted && speaking) {
                                Box(
                                    Modifier.align(Alignment.BottomEnd).size(14.dp)
                                        .clip(CircleShape).background(OnlineGreen),
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            (p["name"] as? String) ?: "?",
                            color = TextPrimary, fontSize = 11.sp,
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Input de chat
        Row(
            Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = input, onValueChange = { input = it },
                placeholder = { Text("Mensagem...", color = TextFaint, fontSize = 13.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    focusedContainerColor = BgCard,
                    unfocusedContainerColor = BgCard,
                ),
            )
            Spacer(Modifier.width(8.dp))
            // Mic
            FloatingActionButton(
                onClick = { micOn = !micOn },
                containerColor = if (micOn) AccentPink else BgCard2,
                contentColor = Color.White,
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
            ) {
                Icon(
                    if (micOn) Icons.Default.Mic else Icons.Default.MicOff,
                    "Mic", modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
