package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.CheckCircleIcon
import com.livego.app.ui.screens.icons.VIPBadgeIcon
import com.livego.app.ui.screens.icons.VIPIcon

// Réplica de components/VIPCenterScreen.tsx — centro VIP com privilégios e planos.
data class VipUser(
    val name: String = "",
    val avatarUrl: String = "",
    val avatarFrame: String? = null,
    val isVIP: Boolean = false,
    val vipExpirationDate: String? = null,
    val vipSubscriptionDate: String? = null
)

@Composable
fun VIPCenterScreen(
    isOpen: Boolean,
    user: VipUser,
    onClose: () -> Unit = {},
    onSubscribe: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF3A2558), Color(0xFF111111)))
            )
    ) {
        // header
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 16.dp)) {
            BackIcon(modifier = Modifier.align(Alignment.CenterStart).size(24.dp).clickable { onClose() })
            Text(trRaw("Centro VIP"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center))
        }

        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // card do usuário
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.2f))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // AvatarWithFrame — avatar com moldura (frame art fica p/ camada de design)
                Box(modifier = Modifier.size(64.dp)) {
                    AsyncImage(
                        model = user.avatarUrl, contentDescription = user.name,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(user.name, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        if (user.isVIP) VIPBadgeIcon(modifier = Modifier.size(24.dp))
                    }
                    Text(
                        trRaw("Status VIP: ") + (if (user.isVIP) trRaw("Membro até ${user.vipExpirationDate ?: ""}") else trRaw("Não é Membro VIP")),
                        color = Color(0xFF9CA3AF), fontSize = 14.sp
                    )
                    if (user.isVIP && user.vipSubscriptionDate != null) {
                        Text(trRaw("Assinatura em ${user.vipSubscriptionDate}"), color = Color(0xFF6B7280), fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }

            // privilégios
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.2f))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VIPIcon(modifier = Modifier.size(16.dp), tint = Color(0xFFFBBF24))
                    Text(trRaw("Privilégios Exclusivos"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(16.dp))
                listOf("Emblema VIP Exclusivo", "Efeito de Entrada Exclusivo", "Acesso à Loja VIP", "Efeitos Especiais de Sala").forEach { p ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CheckCircleIcon(modifier = Modifier.size(24.dp), tint = Color(0xFFFBBF24))
                        Text(p, color = Color(0xFFD1D5DB), fontSize = 14.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            // planos
            VipPlanCard(trRaw("Mensal"), trRaw("R$ 29,99"), user.isVIP, onSubscribe)
            VipPlanCard(trRaw("Trimestral"), trRaw("R$ 79,99"), user.isVIP, onSubscribe)
            VipPlanCard(trRaw("Anual"), trRaw("R$ 299,99"), user.isVIP, onSubscribe)
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun VipPlanCard(title: String, price: String, isVIP: Boolean, onSubscribe: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF2C2C2E))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(price, color = Color(0xFFFBBF24), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        Box(
            modifier = Modifier
                .clip(CircleShape)
                .background(Color(0xFFFBBF24))
                .clickable { onSubscribe() }
                .padding(horizontal = 32.dp, vertical = 8.dp)
        ) {
            Text(if (isVIP) trRaw("Renovar") else trRaw("Assinar"), color = Color.Black, fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
    }
}
