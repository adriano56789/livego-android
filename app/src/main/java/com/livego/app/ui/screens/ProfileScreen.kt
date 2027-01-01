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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.*

// Modelo de design-only — espelha o tipo User do web.
data class ProfileUser(
    val id: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val frameUrl: String = "",
    val country: String = "",
    val gender: String = "",
    val age: Int = 0,
    val level: Int = 1,
    val isVIP: Boolean = false,
    val isOnline: Boolean = false,
    val isLive: Boolean = false,
    val isAvatarProtected: Boolean = false,
    val following: Int = 0,
    val fans: Int = 0,
    val city: String = "",
    val state: String = "",
    val location: String = "",
    val diamonds: Int = 0,
    val earnings: Double = 0.0,
    val isBroadcaster: Boolean = false
)

private fun formatCompact(n: Int): String = when {
    n >= 1_000_000 -> "${n / 1_000_000}.${(n % 1_000_000) / 100_000}M".replace(".0M", "M")
    n >= 1_000 -> "${n / 1_000}.${(n % 1_000) / 100}K".replace(".0K", "K")
    else -> n.toString()
}

// Réplica de components/ProfileScreen.tsx.
@Composable
fun ProfileScreen(
    user: ProfileUser = ProfileUser(),
    visitorsCount: Int = 0,
    onAvatarClick: () -> Unit = {},
    onEdit: () -> Unit = {},
    onOpenFollowing: () -> Unit = {},
    onOpenFans: () -> Unit = {},
    onOpenVisitors: () -> Unit = {},
    onOpenWallet: (String) -> Unit = {},
    onOpenEarnings: () -> Unit = {},
    onOpenMarket: () -> Unit = {},
    onOpenMyLevel: () -> Unit = {},
    onOpenTopFans: () -> Unit = {},
    onOpenBlockList: () -> Unit = {},
    onOpenAvatarProtection: () -> Unit = {},
    onOpenUserLevels: () -> Unit = {},
    onOpenFAQ: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onEnterMyStream: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF111111))
            .verticalScroll(rememberScrollState())
            .padding(bottom = 96.dp)
    ) {
        // header do perfil
        Column(
            modifier = Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 16.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // avatar + moldura + badges
            Box(modifier = Modifier.clickable { onAvatarClick() }) {
                Box(contentAlignment = Alignment.Center) {
                    AsyncImage(
                        model = user.avatarUrl,
                        contentDescription = null,
                        modifier = Modifier.size(96.dp).clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    if (user.frameUrl.isNotEmpty()) {
                        AsyncImage(
                            model = user.frameUrl,
                            contentDescription = null,
                            modifier = Modifier.size(110.dp),
                            contentScale = ContentScale.Fit
                        )
                    }
                }
                if (user.isAvatarProtected) {
                    Box(
                        modifier = Modifier.align(Alignment.TopEnd).size(24.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) { ShieldIcon(Modifier.size(16.dp), tint = Color(0xFF60A5FA)) }
                }
                if (user.isLive) {
                    Box(Modifier.align(Alignment.BottomCenter).offset(y = (-8).dp)) {
                        LiveBadge(label = trRaw("AO VIVO"), onClick = { onEnterMyStream() })
                    }
                } else if (user.isOnline) {
                    Box(Modifier.align(Alignment.BottomEnd).size(16.dp).clip(CircleShape).background(Color(0xFF22C55E)).border(2.dp, Color.Black, CircleShape))
                }
                // bandeira do país
                Box(
                    modifier = Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp)
                        .size(24.dp).clip(CircleShape).background(Color.Gray.copy(alpha = 0.3f)),
                    contentAlignment = Alignment.Center
                ) {
                    BrazilFlagIcon(Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(16.dp))

            // nome + VIP
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(user.name, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                if (user.isVIP) VIPIcon(Modifier.size(24.dp), tint = Color(0xFFFBBF24))
            }

            Spacer(Modifier.height(8.dp))

            // badges idade + nível
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileAgeBadge(gender = user.gender, age = user.age)
                ProfileLevelBadge(level = user.level)
            }

            Spacer(Modifier.height(8.dp))

            // ID + localização
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(trRaw("ID: ${user.id}"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                    CopyIcon(Modifier.size(16.dp), tint = Color(0xFF6B7280))
                }
                Text(
                    if (user.city.isNotEmpty() && user.state.isNotEmpty()) "${user.city}, ${user.state}"
                    else if (user.location.isNotEmpty() && user.location != "desconhecido") user.location else trRaw("Brasil"),
                    color = Color(0xFF9CA3AF), fontSize = 14.sp
                )
            }

            Spacer(Modifier.height(24.dp))

            // stats: seguindo / fãs / visitantes
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                ProfileStatButton(value = formatCompact(user.following), label = trRaw("Seguindo"), onClick = onOpenFollowing)
                ProfileStatButton(value = formatCompact(user.fans), label = trRaw("Fãs"), onClick = onOpenFans)
                ProfileStatButton(value = formatCompact(visitorsCount), label = trRaw("Visitantes"), onClick = onOpenVisitors)
            }
        }

        // conteúdo
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

            // ganhos (só broadcaster)
            if (user.isBroadcaster) {
                ProfileCardRow(onClick = onOpenEarnings) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GoldCoinWithGIcon(Modifier.size(28.dp))
                        Text(trRaw("Ganhos"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(trRaw("R$ ${String.format("%.2f", user.earnings).replace('.', ',')}"), color = Color(0xFFFB923C), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        ChevronRightIcon(Modifier.size(20.dp), tint = Color(0xFF6B7280))
                    }
                }
            }

            // carteira
            ProfileCardRow {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    NeonWalletIcon(Modifier.size(24.dp), tint = Color.White)
                    Text(trRaw("Carteira"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(Modifier.clickable { onOpenWallet(trRaw("Diamante")) }, horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        YellowDiamondIcon(Modifier.size(16.dp), tint = Color(0xFFFACC15))
                        Text("${user.diamonds}", color = Color(0xFFFACC15), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Row(Modifier.clickable { onOpenWallet(trRaw("Ganhos")) }, horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        GoldCoinIcon(Modifier.size(16.dp), tint = Color(0xFFFB923C))
                        Text("${user.earnings.toInt()}", color = Color(0xFFFB923C), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(Modifier.clickable { onOpenWallet("") }) {
                        ChevronRightIcon(Modifier.size(20.dp), tint = Color(0xFF6B7280))
                    }
                }
            }

            // menu
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1C1C1E).copy(alpha = 0.6f))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            ) {
                val items: List<Triple<@Composable () -> Unit, String, () -> Unit>> = listOf(
                    Triple({ MarketIcon(Modifier.size(22.dp), tint = Color.White) }, trRaw("Mercado"), onOpenMarket),
                    Triple({ RankIcon(Modifier.size(22.dp), tint = Color.White) }, trRaw("Meu Nível"), onOpenMyLevel),
                    Triple({ FansIcon(Modifier.size(22.dp), tint = Color.White) }, trRaw("Meus Fãs"), onOpenTopFans),
                    Triple({ BlockIcon(Modifier.size(22.dp), tint = Color.White) }, trRaw("Lista de Bloqueados"), onOpenBlockList),
                    Triple({ AvatarProtectIcon(Modifier.size(22.dp), tint = Color.White) }, trRaw("Proteção de Avatar"), onOpenAvatarProtection),
                    Triple({ IdBadgeIcon(Modifier.size(22.dp), tint = Color.White) }, trRaw("Nível"), onOpenUserLevels),
                    Triple({ FAQIcon(Modifier.size(22.dp), tint = Color.White) }, "FAQ", onOpenFAQ),
                    Triple({ SettingsIcon(Modifier.size(22.dp), tint = Color.White) }, trRaw("Configurações"), onOpenSettings)
                )
                items.forEachIndexed { index, (icon, label, action) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { action() }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            icon()
                            Text(label, color = Color(0xFFE5E7EB), fontSize = 16.sp)
                        }
                        ChevronRightIcon(Modifier.size(20.dp), tint = Color(0xFF6B7280))
                    }
                    if (index < items.lastIndex) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color.Gray.copy(alpha = 0.2f)))
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatButton(value: String, label: String, onClick: () -> Unit) {
    Column(
        modifier = Modifier.clickable { onClick() }.padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color(0xFF9CA3AF), fontSize = 14.sp)
    }
}

@Composable
private fun ProfileCardRow(onClick: (() -> Unit)? = null, content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1C1C1E).copy(alpha = 0.6f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

// Badge de idade — réplica do AgeBadge (azul ♂ / rosa ♀, h=18dp).
@Composable
fun ProfileAgeBadge(gender: String = "", age: Int = 0, modifier: Modifier = Modifier) {
    val isMale = gender == "male"
    val displayAge = if (age > 0) age else 18
    Row(
        modifier = modifier
            .height(18.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (isMale) Color(0xFF3B82F6) else Color(0xFFEC4899))
            .padding(horizontal = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isMale) MaleIcon(Modifier.size(12.dp), tint = Color.White) else FemaleIcon(Modifier.size(12.dp), tint = Color.White)
        Text("$displayAge", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
    }
}

// Badge de nível — réplica do LevelBadge (prata <11, bronze ≥11, ouro ≥21, rosa ≥41).
@Composable
fun ProfileLevelBadge(level: Int = 1, modifier: Modifier = Modifier) {
    val (grad, border, text, glow) = when {
        level >= 41 -> LevelBadgeStyle(
            Brush.linearGradient(listOf(Color(0xFFFFE4E6), Color(0xFFF43F5E), Color(0xFF9F1239))),
            Color(0xFFFCA5A5), Color.White, 10
        )
        level >= 21 -> LevelBadgeStyle(
            Brush.linearGradient(listOf(Color(0xFFFFFBEB), Color(0xFFF59E0B), Color(0xFF78350F))),
            Color(0xFFFDE047), Color.White, 10
        )
        level >= 11 -> LevelBadgeStyle(
            Brush.linearGradient(listOf(Color(0xFFFFEDD5), Color(0xFFD97706), Color(0xFF7C2D12))),
            Color(0xFFFED7AA), Color.White, 8
        )
        else -> LevelBadgeStyle(
            Brush.linearGradient(listOf(Color(0xFFF3F4F6), Color(0xFFE5E7EB), Color(0xFFD1D5DB))),
            Color(0xFF9CA3AF), Color(0xFF374151), 6
        )
    }
    Row(
        modifier = modifier
            .height(18.dp)
            .clip(RoundedCornerShape(50))
            .background(grad)
            .border(1.dp, border, RoundedCornerShape(50))
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RankIcon(Modifier.size(10.dp), tint = if (level >= 11) Color.White.copy(alpha = 0.8f) else Color(0xFF64748B))
        Text(trRaw("Lvl. $level"), color = text, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
    }
}

private data class LevelBadgeStyle(val brush: Brush, val border: Color, val text: Color, val glow: Int)

// LiveBadge flutuante — réplica do LiveBadge do web (pill vermelho pulsante).
@Composable
fun LiveBadge(label: String = "AO VIVO", onClick: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFDC2626))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(Color.White))
        Text(label, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
    }
}
