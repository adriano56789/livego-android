package com.livego.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.data.AuthStore
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*

/**
 * Perfil — equivalente ao ProfileScreen web: avatar grande com frame,
 * nome + badges, ID, stats (seguindo/fans/visitantes), ganhos (streamer),
 * carteira e lista de menu (market, nível, top fans, blocklist,
 * avatar protection, níveis, FAQ, configurações).
 */
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onOpenWallet: () -> Unit,
    onOpenEarnings: () -> Unit,
    onOpenMarket: () -> Unit,
    onOpenMyLevel: () -> Unit,
    onOpenTopFans: () -> Unit,
    onOpenBlockList: () -> Unit,
    onOpenAvatarProtection: () -> Unit,
    onOpenUserLevels: () -> Unit,
    onOpenFAQ: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenFollowing: () -> Unit,
    onOpenFans: () -> Unit,
    onOpenVisitors: () -> Unit,
    onEditProfile: () -> Unit = {},
    onEnterMyStream: () -> Unit = {},
) {
    val user by AuthStore.user.collectAsState()
    val u = user ?: return

    Column(
        Modifier.fillMaxSize().background(BgDark)
            .verticalScroll(rememberScrollState()),
    ) {
        // Header do perfil
        Column(
            Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box {
                UserAvatar(u, size = 96.dp)
                if (u.isOnline == true) {
                    Box(
                        Modifier.align(Alignment.BottomEnd).size(16.dp)
                            .clip(CircleShape).background(OnlineGreen)
                            .padding(2.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(u.name, color = TextPrimary, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                // badge de nível
                LevelBadge(u.level, size = 26.dp)
                Text("Nível ${u.level}", color = Gold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Text("ID: ${u.id}", color = TextMuted, fontSize = 12.sp, textAlign = TextAlign.Center)
            u.bio?.let {
                Text(it, color = TextSecondary, fontSize = 12.sp, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp))
            }

            // Stats
            Row(Modifier.fillMaxWidth().padding(top = 20.dp, bottom = 8.dp)) {
                StatButton("${u.following}", "Seguindo", Modifier.weight(1f), onOpenFollowing)
                StatButton("${u.fans}", "Fans", Modifier.weight(1f), onOpenFans)
                StatButton("0", "Visitantes", Modifier.weight(1f), onOpenVisitors)
            }
        }

        // Conteúdo
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Ganhos (streamer)
            GlassRow(
                icon = { Icon(Icons.Default.MonetizationOn, null, tint = AccentGold, modifier = Modifier.size(22.dp)) },
                label = "Ganhos",
                trailing = {
                    Text(
                        "R$ ${String.format("%.2f", u.earnings).replace('.', ',')}",
                        color = Color(0xFFF59E0B), fontSize = 14.sp, fontWeight = FontWeight.Bold,
                    )
                },
                onClick = onOpenEarnings,
            )

            // Carteira
            GlassRow(
                icon = { Icon(Icons.Default.CardGiftcard, null, tint = AccentGold, modifier = Modifier.size(22.dp)) },
                label = "Carteira",
                trailing = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💎 ${u.diamonds}", color = Color(0xFFFBBF24), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(10.dp))
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextFaint)
                    }
                },
                onClick = onOpenWallet,
            )

            // Menu
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(BgCard),
            ) {
                MenuItem(Icons.Default.Category, "Mercado", onOpenMarket)
                MenuItem(Icons.Default.Leaderboard, "Meu Nível", onOpenMyLevel)
                MenuItem(Icons.Default.People, "Meus Fans", onOpenTopFans)
                MenuItem(Icons.Default.Block, "Lista de Bloqueio", onOpenBlockList)
                MenuItem(Icons.Default.Shield, "Proteção de Avatar", onOpenAvatarProtection)
                MenuItem(Icons.Default.WorkspacePremium, "Níveis de Usuário", onOpenUserLevels)
                MenuItem(Icons.Default.Help, "FAQ", onOpenFAQ)
                MenuItem(Icons.Default.Settings, "Configurações", onOpenSettings)
            }

            Spacer(Modifier.height(24.dp))

            // Sair
            Button(
                onClick = { AuthStore.logout() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0x33EF4444)),
            ) { Text("Sair", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold) }

            Spacer(Modifier.height(32.dp))
        }
    }
}

@Composable
private fun StatButton(value: String, label: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clickable(onClick = onClick).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        Text(label, color = TextSecondary, fontSize = 12.sp)
    }
}

@Composable
private fun GlassRow(
    icon: @Composable () -> Unit,
    label: String,
    trailing: @Composable () -> Unit,
    onClick: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(BgCard)
            .clickable(onClick = onClick).padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        Spacer(Modifier.width(12.dp))
        Text(label, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f))
        trailing()
    }
}

@Composable
private fun ColumnScope.MenuItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = TextSecondary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(label, color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f),
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextFaint,
            modifier = Modifier.size(18.dp))
    }
    Hairline(Modifier.padding(start = 46.dp))
}
