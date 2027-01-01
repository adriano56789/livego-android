package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.*

// Modelos de design-only — espelham os tipos do VoiceRoom.tsx.
data class VoiceRoomData(
    val id: String = "",
    val name: String = "",
    val hostName: String = "",
    val hostAvatarUrl: String = "",
    val hostLevel: Int = 1,
    val category: String = "",
    val viewers: Int = 0,
    val coins: Int = 0,
    val likes: Int = 0,
    val isPrivate: Boolean = false,
    val entryFee: Int = 0,
    val maxSlots: Int = 8
)

data class VoiceSlot(
    val index: Int = 0,
    val userId: String = "",
    val userName: String = "",
    val avatarUrl: String = "",
    val level: Int = 1,
    val isHost: Boolean = false,
    val isMuted: Boolean = false,
    val isSpeaking: Boolean = false,
    val isCurrentUser: Boolean = false
)

// Réplica de components/VoiceRoom.tsx — sala de voz com palco de slots, chat e controles de mic.
@Composable
fun VoiceRoom(
    room: VoiceRoomData = VoiceRoomData(),
    hostSlot: VoiceSlot = VoiceSlot(),
    participantSlots: List<VoiceSlot> = emptyList(),
    chatMessages: List<PrivateMessage> = emptyList(),
    pinnedGifts: List<Pair<String, String>> = emptyList(), // (label, icon)
    isLocked: Boolean = false,
    mySlot: VoiceSlot? = null,
    isMuted: Boolean = false,
    canSpeak: Boolean = false,
    onClose: () -> Unit = {},
    onBack: () -> Unit = {},
    onBell: () -> Unit = {},
    onLike: () -> Unit = {},
    onSendGift: () -> Unit = {},
    onPrivateChat: () -> Unit = {},
    onRoulette: () -> Unit = {},
    onTools: () -> Unit = {},
    onToggleMute: () -> Unit = {},
    onReleaseSlot: () -> Unit = {},
    onEmptySlotClick: (Int) -> Unit = {},
    onPayEntry: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize().background(Color(0xFF0E0F13))) {
        Column(Modifier.fillMaxSize()) {
            // header
            Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                    // pill do host
                    Row(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.6f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50)).padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(44.dp).clip(CircleShape).border(2.dp, Color(0xFFFF3B56), CircleShape).padding(2.dp)) {
                            AsyncImage(model = room.hostAvatarUrl, contentDescription = null, modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                        }
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(room.hostName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                CheckIcon(Modifier.size(14.dp), tint = Color(0xFF10B981))
                                LockIcon(Modifier.size(12.dp), tint = Color(0xFFF2D7A2))
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                EyeIcon(Modifier.size(12.dp), tint = Color.White.copy(alpha = 0.7f))
                                Text("${room.viewers}", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                                Text("·", color = Color.White.copy(alpha = 0.4f), fontSize = 11.sp)
                                Text(trRaw("Nível ${room.hostLevel}"), color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                            }
                        }
                        Box(Modifier.size(28.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFFBD00FF), Color(0xFFE7006E)))).clickable { }, contentAlignment = Alignment.Center) {
                            PlusIcon(Modifier.size(14.dp), tint = Color.White)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    // direita: sino + fechar
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Row(
                                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White).clickable { onBell() }.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BellIcon(Modifier.size(18.dp), tint = Color.Black)
                                Text("${room.viewers}", color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Box(Modifier.size(40.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)).border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape).clickable { onClose() }, contentAlignment = Alignment.Center) {
                                CloseIcon(Modifier.size(20.dp), tint = Color.White)
                            }
                        }
                    }
                }

                // badges
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFFF3B56)).padding(horizontal = 10.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        LiveIndicatorIcon(Modifier.size(14.dp), tint = Color.White)
                        Text(trRaw("AO VIVO"), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                    Row(Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.5f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (room.isPrivate) LockIcon(Modifier.size(12.dp), tint = Color(0xFFF6B432))
                        Text(if (room.isPrivate) trRaw("Privada") else trRaw("Pública"), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }

                // stats
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier, horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(12.dp).clip(CircleShape).background(Color(0xFFFBBF24)), contentAlignment = Alignment.Center) {
                                Text("G", color = Color.Black, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            Text("${room.coins}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                        Row(Modifier.clickable { onLike() }, horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                            HeartIcon(Modifier.size(14.dp), tint = Color(0xFFF87171))
                            Text(if (room.likes >= 1000) trRaw("${room.likes / 1000f}K") else "${room.likes}", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                    Text("@${room.hostName}", color = Color(0xFF9CA3AF), fontSize = 10.sp)
                }
            }

            // palco
            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // etiqueta da sala
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.05f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(4.dp).clip(CircleShape).background(Color(0xFFEF4444)))
                        Text(trRaw("AO VIVO"), color = Color.White.copy(alpha = 0.5f), fontSize = 8.sp, letterSpacing = 2.sp)
                    }
                    Text(room.name, color = Color.White.copy(alpha = 0.4f), fontSize = 8.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 150.dp))
                }

                Spacer(Modifier.height(8.dp))

                // host central
                VoiceSlotAvatar(slot = hostSlot.copy(isHost = true), size = 58, onClick = null)
                Box(Modifier.padding(top = 6.dp).clip(RoundedCornerShape(50)).background(Color(0xFF0891B2).copy(alpha = 0.1f)).border(1.dp, Color(0xFF22D3EE).copy(alpha = 0.2f), RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                    Text(trRaw("HOST"), color = Color(0xFF22D3EE), fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                }

                Spacer(Modifier.height(16.dp))

                // grid de participantes
                val cols = 4
                participantSlots.chunked(cols).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { slot ->
                            VoiceSlotAvatar(
                                slot = slot, size = 46,
                                canTap = slot.userId.isEmpty(),
                                onClick = if (slot.userId.isEmpty()) ({ onEmptySlotClick(slot.index) }) else null
                            )
                        }
                        repeat(cols - row.size) { Spacer(Modifier.width(72.dp)) }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                Text(trRaw("${participantSlots.count { it.userId.isNotEmpty() } + 1} no palco · ${room.maxSlots + 1} máx · ${room.viewers} assistindo"), color = Color.White.copy(alpha = 0.35f), fontSize = 9.sp)
                Text(trRaw("Toque num espaço vazio para subir"), color = Color.White.copy(alpha = 0.25f), fontSize = 8.sp, modifier = Modifier.padding(top = 2.dp))
            }

            // chat (metade direita, sobre o palco)
            if (chatMessages.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .fillMaxWidth(0.42f)
                        .heightIn(max = 220.dp)
                        .padding(end = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(chatMessages.takeLast(30)) { msg ->
                        Text(
                            "${msg.senderName}: ${msg.text}",
                            color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.4f))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // presentes fixados
            if (pinnedGifts.isNotEmpty()) {
                Column(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 12.dp, bottom = 170.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    pinnedGifts.forEach { (label, icon) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.clip(RoundedCornerShape(16.dp)).background(Color.Black.copy(alpha = 0.55f)).border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(16.dp)).padding(horizontal = 12.dp, vertical = 8.dp)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(icon, fontSize = 28.sp)
                                }
                            }
                            Box(Modifier.size(24.dp).clip(CircleShape).background(Color(0xFFFC10B8)), contentAlignment = Alignment.Center) {
                                Text("♥", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // controles de voz (quando no palco)
            if (canSpeak && mySlot != null) {
                Row(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 90.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onToggleMute() }) {
                        Box(
                            modifier = Modifier.size(48.dp).clip(CircleShape)
                                .background(if (isMuted) Color(0xFFEF4444).copy(alpha = 0.25f) else Color(0xFF06B6D4).copy(alpha = 0.25f))
                                .border(1.dp, if (isMuted) Color(0xFFF87171).copy(alpha = 0.4f) else Color(0xFF22D3EE).copy(alpha = 0.4f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isMuted) MicrophoneOffIcon(Modifier.size(20.dp), tint = Color(0xFFF87171))
                            else MicrophoneIcon(Modifier.size(20.dp), tint = Color(0xFF22D3EE))
                        }
                        Text(if (isMuted) trRaw("Mudo") else trRaw("Falando"), color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp, modifier = Modifier.padding(top = 2.dp))
                    }
                    if (mySlot.index > 0) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onReleaseSlot() }) {
                            Box(Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.1f)).border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape), contentAlignment = Alignment.Center) {
                                Text("↓", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(trRaw("Descer"), color = Color.White.copy(alpha = 0.5f), fontSize = 9.sp, modifier = Modifier.padding(top = 2.dp))
                        }
                    }
                }
            }

            }

            // barra inferior de ações
            Row(
                modifier = Modifier.fillMaxWidth().background(Color.Black).padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(room.category, color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp, maxLines = 1)
                }
                Box(Modifier.clickable { onLike() }) {
                    HeartIcon(Modifier.size(22.dp), tint = Color(0xFFF87171))
                }
                Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE85D68)).border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape).clickable { onSendGift() }, contentAlignment = Alignment.Center) {
                    GiftIcon(Modifier.size(20.dp), tint = Color.White)
                }
                Box(Modifier.clickable { onPrivateChat() }) {
                    MessageIcon(Modifier.size(20.dp), tint = Color.White.copy(alpha = 0.8f))
                }
                Box(Modifier.clickable { onRoulette() }) {
                    androidx.compose.foundation.Canvas(Modifier.size(20.dp)) {
                        val c = Color(0xFFFBBF24)
                        drawCircle(c, radius = size.minDimension / 2, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f))
                        drawCircle(c, radius = size.minDimension / 5)
                    }
                }
                Box(Modifier.clickable { onTools() }) {
                    MoreVerticalIcon(Modifier.size(20.dp), tint = Color.White.copy(alpha = 0.7f))
                }
            }
        }

        // overlay sala trancada
        if (isLocked) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.8f)), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 40.dp)) {
                    Box(Modifier.size(96.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF9747FF).copy(alpha = 0.3f), Color(0xFFBD00FF).copy(alpha = 0.2f)))).border(1.dp, Color(0xFF9747FF).copy(alpha = 0.4f), CircleShape), contentAlignment = Alignment.Center) {
                        LockIcon(Modifier.size(48.dp), tint = Color(0xFFE1BA72))
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(trRaw("Sala Trancada"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                    Spacer(Modifier.height(8.dp))
                    Text(trRaw("Esta sala é privada. Pague a taxa de entrada para participar."), color = Color(0xFF8B8B9E), fontSize = 14.sp, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(24.dp))
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.06f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp)).padding(horizontal = 32.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💎", fontSize = 28.sp)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${room.entryFee}", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
                            Text(trRaw("taxa de entrada"), color = Color(0xFF8B8B9E), fontSize = 12.sp)
                        }
                    }
                    Spacer(Modifier.height(24.dp))
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Color(0xFF0891B2)).clickable { onPayEntry() }.padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(trRaw("Pagar e entrar"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// SlotAvatar — réplica do SlotAvatar do VoiceRoom.tsx (host 58dp / mic 46dp, anel de fala, badges de mic).
@Composable
private fun VoiceSlotAvatar(slot: VoiceSlot, size: Int, canTap: Boolean = false, onClick: (() -> Unit)? = null) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(72.dp).clickable(enabled = onClick != null) { onClick?.invoke() }
    ) {
        Box(contentAlignment = Alignment.Center) {
            val dim = size.dp
            Box(
                modifier = Modifier
                    .size(dim)
                    .clip(CircleShape)
                    .background(if (slot.userId.isEmpty()) Color.Transparent else Color(0xFF161A23))
                    .then(if (slot.isSpeaking) Modifier.border(3.dp, Color(0xFF22D3EE), CircleShape) else Modifier)
                    .then(if (slot.userId.isEmpty()) Modifier.border(2.dp, Color(0xFF22D3EE).copy(alpha = 0.4f), CircleShape) else Modifier)
            ) {
                if (slot.userId.isEmpty()) {
                    Box(Modifier.fillMaxSize().padding(5.dp).clip(CircleShape).background(Color(0xFF0891B2).copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                        PlusIcon(Modifier.size(24.dp), tint = Color(0xFF22D3EE).copy(alpha = 0.7f))
                    }
                } else {
                    AsyncImage(model = slot.avatarUrl, contentDescription = null, modifier = Modifier.fillMaxSize().clip(CircleShape).background(Color(0xFF1A1F2B)), contentScale = ContentScale.Crop)
                }
            }
            // badge de microfone
            if (slot.userId.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(if (size > 50) 20.dp else 16.dp)
                        .clip(CircleShape)
                        .background(if (slot.isMuted) Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFE11D48))) else Brush.linearGradient(listOf(Color(0xFF22D3EE), Color(0xFF2563EB))))
                        .border(2.dp, Color(0xFF0E0F13), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (slot.isMuted) MicrophoneOffIcon(Modifier.size(10.dp), tint = Color.White)
                    else MicrophoneIcon(Modifier.size(10.dp), tint = Color.White)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        if (slot.userId.isNotEmpty()) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(slot.userName, color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.widthIn(max = 68.dp))
                PremiumLevelBadge(level = slot.level)
            }
            if (slot.isCurrentUser) {
                Text(trRaw("VOCÊ"), color = Color(0xFF22D3EE), fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 1.dp))
            }
        } else {
            Text(trRaw("Vazio"), color = Color.White.copy(alpha = 0.25f), fontSize = 9.sp)
            Text(trRaw("Subir"), color = Color(0xFF22D3EE).copy(alpha = 0.6f), fontSize = 8.sp)
        }
    }
}
