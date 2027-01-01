package com.livego.app.ui.screens.settings

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.livego.app.ui.screens.icons.GoldCoinWithGIcon

/** Réplica de components/settings/GiftNotificationSettingsScreen.tsx — só design. */
data class GiftNotificationItem(
    val name: String = "",
    val price: Int? = null,
    val icon: String = "",
    val iconUrl: String = "",
    val isEffect: Boolean = false,
)

@Composable
fun GiftNotificationSettingsScreen(
    isVip: Boolean = false,
    gifts: List<GiftNotificationItem> = emptyList(),
    enabledGifts: Map<String, Boolean> = emptyMap(),
    enabledCount: Int = 0,
    isLoading: Boolean = false,
    onBack: () -> Unit = {},
    onToggleGift: (String) -> Unit = {},
    onSubscribeVip: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().background(SettingsBg)) {
        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 16.dp)) {
            Box(Modifier.align(Alignment.CenterStart).size(40.dp).clickable(onClick = onBack), contentAlignment = androidx.compose.ui.Alignment.Center) {
                BackIcon(Modifier.size(24.dp), tint = Color(0xFFD1D5DB))
            }
            Text(trRaw("Notificações de presentes"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center), maxLines = 1)
        }
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Text(trRaw("Escolha quais presentes disparam notificações."), color = Color(0xFF9CA3AF), fontSize = 14.sp)

            if (!isVip) {
                Row(
                    Modifier.fillMaxWidth().background(Color(0xFF854D0E).copy(alpha = 0.5f)).border(1.dp, Color(0xFFA16207), RoundedCornerShapeAdapter).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(trRaw("Receba todos os presentes como notificação"), color = Color(0xFFFCD34D), fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Box(Modifier.clip(RoundedCornerShapeAdapter).background(Color(0xFFF59E0B)).clickable { onSubscribeVip() }.padding(horizontal = 16.dp, vertical = 4.dp)) {
                        Text(trRaw("Assinar VIP"), color = Color.Black, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth().background(Color(0xFF14532D).copy(alpha = 0.5f)).border(1.dp, Color(0xFF166534), RoundedCornerShapeAdapter).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(trRaw("✅ $enabledCount de ${gifts.size} presentes ativados"), color = Color(0xFF86EFAC), fontSize = 14.sp)
            }

            if (isLoading) {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(32.dp).clip(androidx.compose.foundation.shape.CircleShape).border(3.dp, Color(0xFF9333EA), androidx.compose.foundation.shape.CircleShape))
                }
            } else {
                Column {
                    gifts.forEach { gift ->
                        val enabled = enabledGifts[gift.name] != false
                        val disabled = gift.isEffect && !isVip
                        Row(
                            Modifier.fillMaxWidth().background(Color(0xFF1C1C1E)).padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.width(40.dp).height(40.dp), contentAlignment = Alignment.Center) {
                                if (gift.iconUrl.isNotEmpty()) {
                                    coil.compose.AsyncImage(model = gift.iconUrl, contentDescription = gift.name, modifier = Modifier.size(40.dp))
                                } else {
                                    Text(gift.icon.ifEmpty { "🎁" }, fontSize = 30.sp)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(gift.name, color = Color.White, fontSize = 16.sp)
                                    if (gift.isEffect) Text(trRaw("VIP"), color = Color(0xFFFBBF24), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                if (gift.price != null) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        GoldCoinWithGIcon(Modifier.size(16.dp))
                                        Text("${gift.price}", color = Color(0xFF9CA3AF), fontSize = 14.sp)
                                    }
                                }
                            }
                            // switch azul do web
                            Box(
                                Modifier.width(44.dp).height(24.dp).clip(RoundedCornerShapeAdapter)
                                    .background(if (enabled) Color(0xFF2563EB) else Color(0xFF4B5563))
                                    .clickable(enabled = !disabled) { onToggleGift(gift.name) }
                            ) {
                                Box(
                                    Modifier.align(if (enabled) Alignment.CenterEnd else Alignment.CenterStart)
                                        .padding(horizontal = 2.dp).size(20.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color.White)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val RoundedCornerShapeAdapter = RoundedCornerShape(999.dp)
