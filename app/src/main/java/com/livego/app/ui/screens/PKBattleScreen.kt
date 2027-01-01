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
import androidx.compose.ui.draw.rotate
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

// Réplica de components/PKBattleScreen.tsx — batalha PK 50/50 com placar, chat e barra de ações.
@Composable
fun PKBattleScreen(
    myName: String = "",
    myAvatarUrl: String = "",
    myScore: Int = 0,
    myViewers: Int = 0,
    opponentName: String = "",
    opponentAvatarUrl: String = "",
    opponentScore: Int = 0,
    opponentViewers: Int = 0,
    isPrivate: Boolean = false,
    remainingSeconds: Int = 0,
    leftPercent: Float = 50f,
    rightPercent: Float = 50f,
    chatMessages: List<PrivateMessage> = emptyList(),
    leftVideo: @Composable (Modifier) -> Unit = { Box(it.background(Color(0xFF1F2937))) },
    rightVideo: @Composable (Modifier) -> Unit = { Box(it.background(Color(0xFF1F2937))) },
    onBack: () -> Unit = {},
    onOpenProfile: (Boolean) -> Unit = {},
    onLike: () -> Unit = {},
    onSendGift: () -> Unit = {},
    onPrivateChat: () -> Unit = {},
    onRoulette: () -> Unit = {},
    onTools: () -> Unit = {},
    onBell: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val mm = remainingSeconds / 60
    val ss = remainingSeconds % 60

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Column(Modifier.fillMaxSize()) {
            // header: sino + fechar
            Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color.White).clickable { onBell() }, contentAlignment = Alignment.Center) {
                        BellIcon(Modifier.size(20.dp), tint = Color.Black)
                    }
                    Box(Modifier.size(40.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.45f)).border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape).clickable { onBack() }, contentAlignment = Alignment.Center) {
                        CloseIcon(Modifier.size(20.dp), tint = Color.White)
                    }
                }
            }

            // pills dos dois lados
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                // esquerda (rosa)
                Row(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.6f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50)).padding(6.dp).clickable { onOpenProfile(true) },
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(44.dp).clip(CircleShape).border(2.dp, Color(0xFFFF3B56), CircleShape).padding(2.dp)) {
                        AsyncImage(model = myAvatarUrl, contentDescription = null, modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                    }
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(myName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            CheckIcon(Modifier.size(14.dp), tint = Color(0xFF10B981))
                            LockIcon(Modifier.size(12.dp), tint = Color(0xFFF2D7A2))
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            GoldCoinIcon(Modifier.size(14.dp), tint = Color(0xFFFBBF24))
                            Text("$myViewers", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                        }
                    }
                }
                Spacer(Modifier.width(8.dp))
                // direita (azul)
                Row(
                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.6f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50)).padding(6.dp).clickable { onOpenProfile(false) },
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            CheckIcon(Modifier.size(14.dp), tint = Color(0xFF10B981))
                            LockIcon(Modifier.size(12.dp), tint = Color(0xFFF2D7A2))
                            Text(opponentName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("$opponentViewers", color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp)
                            GoldCoinIcon(Modifier.size(14.dp), tint = Color(0xFFFBBF24))
                        }
                    }
                    Box(Modifier.size(44.dp).clip(CircleShape).border(2.dp, Color(0xFF38BDFA), CircleShape).padding(2.dp)) {
                        AsyncImage(model = opponentAvatarUrl, contentDescription = null, modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                    }
                }
            }

            // badges PK + privada
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier.clip(RoundedCornerShape(50)).background(Color(0xFFFF3B56)).padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PKIcon(Modifier.size(14.dp))
                    Text(trRaw("PK"), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                }
                if (isPrivate) {
                    Row(
                        modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.5f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LockIcon(Modifier.size(12.dp), tint = Color(0xFFF6B432))
                        Text(trRaw("Privada"), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
            }

            // barra de placar dividida
            Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
                Row(Modifier.fillMaxWidth().height(28.dp).clip(RoundedCornerShape(50))) {
                    Box(Modifier.weight(leftPercent.coerceIn(0f, 100f)).height(28.dp).background(Brush.horizontalGradient(listOf(Color(0xFFE84393), Color(0xFFFF2D85)))), contentAlignment = Alignment.CenterStart) {
                        Text("$myScore", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black, modifier = Modifier.padding(start = 16.dp))
                    }
                    Box(Modifier.weight(rightPercent.coerceIn(0f, 100f)).height(28.dp).background(Brush.horizontalGradient(listOf(Color(0xFF0284C7), Color(0xFF38BDF8)))), contentAlignment = Alignment.CenterEnd) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("$opponentScore", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Black)
                            StarIcon(Modifier.size(14.dp), tint = Color.White)
                        }
                    }
                }
                // diamante VS
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(38.dp)
                        .rotate(45f)
                        .background(Color(0xFF111115))
                        .border(2.dp, Color(0xFF3F3F46), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(trRaw("VS"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Black, modifier = Modifier.rotate(-45f))
                }
            }
            Text(
                String.format("%d:%02d", mm, ss),
                color = Color.White.copy(alpha = 0.7f), fontSize = 11.sp, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp)
            )

            // split de vídeo 50/50
            Box(Modifier.weight(1f).fillMaxWidth()) {
            Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxHeight().border(1.dp, Color.Black.copy(alpha = 0.4f))) {
                    leftVideo(Modifier.fillMaxSize())
                }
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    rightVideo(Modifier.fillMaxSize())
                }
            }

            // chat lateral (coluna direita sobre o vídeo)
            if (chatMessages.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .fillMaxWidth(0.45f)
                        .heightIn(max = 200.dp)
                        .padding(end = 8.dp, bottom = 72.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(chatMessages.takeLast(20)) { msg ->
                        Text(
                            "${msg.senderName}: ${msg.text}",
                            color = Color.White.copy(alpha = 0.85f), fontSize = 11.sp,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color.Black.copy(alpha = 0.4f))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        )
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
                    // ícone roleta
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
    }
}
