package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.LockIcon

// Réplica de components/PrivateRoomEntryModal.tsx — modal de entrada em sala privada.
@Composable
fun PrivateRoomEntryModal(
    isOpen: Boolean,
    streamerName: String = "",
    streamerAvatar: String = "",
    entryFee: Int = 0,
    userDiamonds: Int = 0,
    isHost: Boolean = false,
    isPaying: Boolean = false,
    onPay: () -> Unit = {},
    onCancel: () -> Unit = {},
    onOpenWallet: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    val canAfford = isHost || userDiamonds >= entryFee
    val diamondsNeeded = maxOf(entryFee - userDiamonds.coerceAtLeast(0), 0)

    Box(modifier = modifier.fillMaxSize()) {
        // backdrop com foto do streamer
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.45f))
                .clickable { onCancel() }
        ) {
            if (streamerAvatar.isNotEmpty()) {
                AsyncImage(
                    model = streamerAvatar, contentDescription = streamerName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.3f), Color.Black.copy(alpha = 0.2f), Color.Black.copy(alpha = 0.6f))))
            )
        }

        // painel inferior
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 384.dp)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 24.dp, bottomEnd = 24.dp))
                .background(Color.Black)
        ) {
            Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color(0xFF1A0A2E), Color(0xFF12082A), Color(0xFF0A0612)))))
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-150).dp)
                    .size(300.dp)
                    .background(Color(0xFF9747FF).copy(alpha = 0.15f))
            )
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).padding(top = 32.dp, bottom = 24.dp)) {
                // cadeado
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(Color(0xFF9747FF).copy(alpha = 0.3f), Color(0xFFBD00FF).copy(alpha = 0.2f))))
                            .border(1.dp, Color(0xFF9747FF).copy(alpha = 0.4f), CircleShape)
                            .shadow(40.dp, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        LockIcon(modifier = Modifier.size(32.dp), tint = Color(0xFFE1BA72))
                    }
                }
                Spacer(Modifier.height(20.dp))
                Text(trRaw("Sala Privada"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.align(Alignment.CenterHorizontally))
                Text(trRaw("Esta transmissão cobra taxa de entrada"), color = Color(0xFF8B8B9E), fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 4.dp, bottom = 24.dp))

                // card do streamer
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.04f))
                        .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (streamerAvatar.isNotEmpty()) {
                        AsyncImage(model = streamerAvatar, contentDescription = streamerName,
                            modifier = Modifier.size(40.dp).clip(CircleShape).border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                            contentScale = ContentScale.Crop)
                    } else {
                        Box(Modifier.size(40.dp).clip(CircleShape).background(Color(0xFF9747FF).copy(alpha = 0.3f)), contentAlignment = Alignment.Center) {
                            LockIcon(modifier = Modifier.size(20.dp), tint = Color(0xFFE1BA72))
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(streamerName, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Text(trRaw("Sala Privada"), color = Color(0xFF8B8B9E), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Spacer(Modifier.height(24.dp))

                // card de preço
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF18181B).copy(alpha = 0.5f))
                        .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                ) {
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(trRaw("Taxa de entrada"), color = Color(0xFF8B8B9E), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("💎", fontSize = 22.sp)
                            Spacer(Modifier.width(8.dp))
                            Text("$entryFee", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = 0.06f)))
                    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text(trRaw("Seu saldo"), color = Color(0xFF6B6B80), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("💎", fontSize = 14.sp)
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "%,d".format(userDiamonds),
                                color = if (canAfford) Color(0xFFA78BFA) else Color(0xFFF87171),
                                fontSize = 14.sp, fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))

                if (!canAfford) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEF4444).copy(alpha = 0.1f))
                            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.2f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Text(trRaw("Diamantes insuficientes — você precisa de mais $diamondsNeeded 💎"), color = Color(0xFFF87171), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(16.dp))
                }

                // botões
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color.White.copy(alpha = 0.06f))
                            .border(1.dp, Color.White.copy(alpha = 0.06f), RoundedCornerShape(16.dp))
                            .clickable(enabled = !isPaying) { onCancel() }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(trRaw("Sair"), color = Color(0xFF8B8B9E), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF9747FF), Color(0xFFBD00FF))))
                            .clickable(enabled = !isPaying) { if (canAfford) onPay() else onOpenWallet() }
                            .padding(vertical = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (isPaying) trRaw("Pagando...") else if (canAfford) trRaw("💎 Pagar & Entrar") else trRaw("Comprar diamantes"),
                            color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
