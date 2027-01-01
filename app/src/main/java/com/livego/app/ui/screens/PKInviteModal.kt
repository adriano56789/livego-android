package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

// Réplica de components/PKInviteModal.tsx — convite global de batalha PK / co-host.
data class PkInviteData(
    val inviteId: String = "",
    val inviterName: String = "",
    val inviterAvatar: String = "",
    val inviteType: String = "pk-battle",
    val inviteeName: String = "",
    val inviteeAvatar: String = ""
)

@Composable
fun PKInviteModal(
    invite: PkInviteData?,
    isAccepting: Boolean = false,
    isRejecting: Boolean = false,
    onAccept: (PkInviteData) -> Unit = {},
    onReject: (PkInviteData) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (invite == null) return
    val isCohost = invite.inviteType == "co-host"
    val isPk = invite.inviteType == "pk-battle" || !isCohost
    val busy = isAccepting || isRejecting

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.7f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .widthIn(max = 360.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF1C1C1E))
                .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(24.dp))
                .padding(20.dp)
        ) {
            // halo pulsante
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-40).dp)
                    .size(160.dp)
                    .blur(40.dp)
                    .background(Color(0xFFFF2D55).copy(alpha = 0.2f))
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (isCohost) trRaw("Dividir a tela?") else trRaw("Desafio de PK!"),
                    color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                val body = if (isCohost)
                    trRaw("@${invite.inviterName} aceitou seu convite de co-host. Confirmar a divisão da tela?")
                else
                    trRaw("@${invite.inviterName} te desafiou para uma batalha. Deseja aceitar?")
                Text(body, color = Color(0xFF9CA3AF), fontSize = 13.sp, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))

                if (isPk) {
                    // dois avatares com VS
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF27272A).copy(alpha = 0.8f))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            AvatarCircle(invite.inviterAvatar, "⚔️", Color(0xFFFF2D85))
                            Text(invite.inviterName, color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        Text(trRaw("VS"), color = Color(0xFFFF2D55), fontSize = 15.sp, fontWeight = FontWeight.Black, fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                            modifier = Modifier.padding(horizontal = 4.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                            AvatarCircle(invite.inviteeAvatar, "🎤", Color(0xFF38BDF8))
                            Text(invite.inviteeName.ifEmpty { trRaw("Usuário") }, color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                } else {
                    // arte única do convidante
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF27272A))
                    ) {
                        if (invite.inviterAvatar.isNotEmpty()) {
                            AsyncImage(invite.inviterAvatar, invite.inviterName, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        } else {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("🤝", fontSize = 40.sp) }
                        }
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(8.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.6f))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFFF2D55)))
                            Spacer(Modifier.width(4.dp))
                            Text(invite.inviterName, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))

                // ações
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF27272A))
                            .clickable(enabled = !busy) { onReject(invite) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (isRejecting) trRaw("Recusando...") else trRaw("Recusar"), color = Color(0xFFD1D5DB), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFF2D55))
                            .clickable(enabled = !busy) { onAccept(invite) }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isAccepting) {
                            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
                        } else {
                            Text(if (isCohost) trRaw("Confirmar") else trRaw("Aceitar Desafio"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AvatarCircle(avatar: String, fallback: String, borderColor: Color) {
    Box(
        modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .border(2.dp, borderColor.copy(alpha = 0.7f), CircleShape)
            .background(Color(0xFF18181B))
    ) {
        if (avatar.isNotEmpty()) {
            AsyncImage(avatar, null, Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(fallback, fontSize = 24.sp) }
        }
    }
}
