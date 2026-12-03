package com.livego.app.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.*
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
import coil.compose.rememberAsyncImagePainter
import com.livego.app.data.AuthStore
import com.livego.app.ui.components.*
import com.livego.app.ui.theme.*

/**
 * Perfil — equivalente ao ProfileScreen web:
 * avatar XL com frame/online/live/flag, nome + VIP, badges idade+nível,
 * ID + cidade, stats (seguindo/fans/visitantes), ganhos (broadcaster),
 * carteira (diamantes + ganhos) e lista de menu em card glass.
 */

private val ProfileBg = Color(0xFF111111)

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
    visitorsCount: Int = 0,
) {
    val user by AuthStore.user.collectAsState()
    val u = user ?: return

    val isLiveNow = u.isLive == true ||
        (u.streamStatus == "active" && !u.currentStreamId.isNullOrBlank())

    Column(
        Modifier.fillMaxSize().background(ProfileBg)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 96.dp),
    ) {
        // ===== Header do perfil =====
        Column(
            Modifier.fillMaxWidth().padding(top = 32.dp, bottom = 8.dp)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Avatar XL com badges
            Box(
                Modifier.size(112.dp)
                    .clip(CircleShape)
                    .border(3.dp, Brush.linearGradient(listOf(AccentGold, Color(0xFF8A6D3B))), CircleShape)
                    .background(BgCard)
                    .clickable { onEditProfile() },
            ) {
                if (!u.avatar.isNullOrBlank()) {
                    Image(
                        painter = rememberAsyncImagePainter(u.avatar),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                    )
                } else {
                    Text(
                        u.name.take(1).uppercase(),
                        color = TextPrimary, fontSize = 44.sp, fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
                // escudo avatar protegido
                if (u.isAvatarProtected == true) {
                    Icon(
                        Icons.Default.Shield, null,
                        tint = Color(0xFF60A5FA),
                        modifier = Modifier.align(Alignment.TopEnd).size(22.dp)
                            .background(Color(0x80000000), CircleShape).padding(2.dp),
                    )
                }
                // Live badge ou online dot
                if (isLiveNow) {
                    Box(
                        Modifier.align(Alignment.BottomCenter).offset(y = 8.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFEF4444))
                            .clickable { onEnterMyStream() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Text("AO VIVO", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black)
                    }
                } else if (u.isOnline == true) {
                    Box(
                        Modifier.align(Alignment.BottomEnd).size(16.dp)
                            .background(OnlineGreen, CircleShape)
                            .border(2.dp, ProfileBg, CircleShape),
                    )
                }
                // bandeira do país
                Box(
                    Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp)
                        .size(26.dp).clip(CircleShape)
                        .background(Color(0xFF1F2624))
                        .border(1.dp, Color(0x33FFFFFF), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    val code = u.country?.lowercase()
                    if (!code.isNullOrBlank() && code != "global") {
                        Text(flagEmoji(code), fontSize = 14.sp)
                    } else {
                        Text("🇧🇷", fontSize = 14.sp)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Nome + VIP
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(u.name, color = TextPrimary, fontSize = 24.sp, fontWeight = FontWeight.Bold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                if (u.isVIP == true) {
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.WorkspacePremium, null, tint = AccentGold, modifier = Modifier.size(24.dp))
                }
            }

            Spacer(Modifier.height(8.dp))

            // Badges: idade + nível
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AgeBadge(u.gender, u.age)
                LevelPill(u.level)
            }

            Spacer(Modifier.height(8.dp))

            // ID + cidade
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("ID: ${u.id}", color = TextMuted, fontSize = 13.sp)
                Spacer(Modifier.width(6.dp))
                Icon(Icons.Default.ContentCopy, null, tint = TextFaint, modifier = Modifier.size(14.dp))
            }
            val location = when {
                !u.city.isNullOrBlank() && !u.state.isNullOrBlank() -> "${u.city}, ${u.state}"
                !u.location.isNullOrBlank() && u.location != "desconhecido" -> u.location
                else -> "Brasil"
            }
            Text(location, color = TextMuted, fontSize = 12.sp)

            Spacer(Modifier.height(20.dp))

            // Stats: Seguindo / Fans / Visitantes
            Row(Modifier.fillMaxWidth()) {
                StatButton(formatCount(u.following), "Seguindo", Modifier.weight(1f)) { onOpenFollowing() }
                StatButton(formatCount(u.fans), "Fans", Modifier.weight(1f)) { onOpenFans() }
                StatButton(formatCount(visitorsCount), "Visitantes", Modifier.weight(1f)) { onOpenVisitors() }
            }
        }

        // ===== Conteúdo =====
        Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {

            // Ganhos — apenas streamers
            if (u.isBroadcaster == true) {
                GlassRow(onClick = onOpenEarnings) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkspacePremium, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Text("Ganhos", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f))
                        Text(
                            "R$ ${String.format("%.2f", u.earnings).replace('.', ',')}",
                            color = Color(0xFFF97316), fontSize = 14.sp, fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextFaint, modifier = Modifier.size(20.dp))
                    }
                }
            }

            // Carteira — diamantes + ganhos
            GlassRow(onClick = onOpenWallet) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WorkspacePremium, null, tint = Color(0xFFFBBF24), modifier = Modifier.size(24.dp))
                    Spacer(Modifier.width(12.dp))
                    Text("Carteira", color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f))
                    // diamantes
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💎", fontSize = 13.sp)
                        Spacer(Modifier.width(4.dp))
                        Text(formatCount(u.diamonds), color = Color(0xFFFBBF24), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(14.dp))
                    // ganhos
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🪙", fontSize = 13.sp)
                        Spacer(Modifier.width(4.dp))
                        Text(formatCount(u.earnings), color = Color(0xFFF97316), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextFaint, modifier = Modifier.size(20.dp))
                }
            }

            // Menu
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(GlassBg),
            ) {
                ProfileMenuItem(Color(0xFF38BDF8), "Mercado", onOpenMarket)
                ProfileMenuItem(Color(0xFFF59E0B), "Meu Nível", onOpenMyLevel)
                ProfileMenuItem(Color(0xFF34D399), "Meus Fans", onOpenTopFans)
                ProfileMenuItem(Color(0xFFEF4444), "Lista de Bloqueio", onOpenBlockList)
                ProfileMenuItem(Color(0xFFA78BFA), "Proteção de Avatar", onOpenAvatarProtection)
                ProfileMenuItem(Color(0xFFEC4899), "Nível", onOpenUserLevels)
                ProfileMenuItem(Color(0xFF60A5FA), "FAQ", onOpenFAQ)
                ProfileMenuItem(Color(0xFF94A3B8), "Configurações", onOpenSettings, showDivider = false)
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

// ===== Badges =====

@Composable
private fun AgeBadge(gender: String?, age: Int?) {
    val isMale = gender == "male"
    val displayAge = if (age != null && age > 0) age else 18
    Row(
        Modifier.height(18.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (isMale) Color(0xFF3B82F6) else Color(0xFFEC4899))
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(if (isMale) "♂" else "♀", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Black)
        Spacer(Modifier.width(3.dp))
        Text("$displayAge", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun LevelPill(level: Int) {
    val (start, mid, end, border) = when {
        level >= 41 -> listOf(Color(0xFFFFE4E6), Color(0xFFF43F5E), Color(0xFF9F1239), Color(0xFFFCA5A5))
        level >= 21 -> listOf(Color(0xFFFFFBEB), Color(0xFFF59E0B), Color(0xFF78350F), Color(0xFFFDE047))
        level >= 11 -> listOf(Color(0xFFFFEDD5), Color(0xFFD97706), Color(0xFF7C2D12), Color(0xFFFED7AA))
        else -> listOf(Color(0xFFF3F4F6), Color(0xFFE5E7EB), Color(0xFFD1D5DB), Color(0xFF9CA3AF))
    }
    Row(
        Modifier.height(18.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(Brush.linearGradient(listOf(start, mid, end)))
            .border(1.dp, border, RoundedCornerShape(9.dp))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("★", color = if (level >= 11) Color.White else Color(0xFF64748B), fontSize = 8.sp)
        Spacer(Modifier.width(3.dp))
        Text("Lvl. $level", color = Color.White.takeIf { level >= 11 } ?: Color(0xFF374151),
            fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
    }
}

// ===== Componentes =====

private fun flagEmoji(countryCode: String): String {
    val cc = countryCode.uppercase().take(2)
    if (cc.length != 2 || cc.any { it !in 'A'..'Z' }) return "🇧🇷"
    return String(Character.toChars(0x1F1E6 + (cc[0] - 'A'))) +
        String(Character.toChars(0x1F1E6 + (cc[1] - 'A')))
}

private fun formatCount(num: Any?): String {
    val n = (num as? Number)?.toDouble() ?: (num?.toString()?.toDoubleOrNull() ?: 0.0)
    return when {
        n >= 1_000_000 -> "${"%.1f".format(n / 1_000_000).removeSuffix(".0")}M"
        n >= 1_000 -> "${"%.1f".format(n / 1_000).removeSuffix(".0")}K"
        else -> n.toLong().toString()
    }
}

@Composable
private fun StatButton(value: String, label: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clickable(onClick = onClick).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, color = TextPrimary, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(label, color = TextSecondary, fontSize = 13.sp)
    }
}

@Composable
private fun GlassRow(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(GlassBg)
            .clickable(onClick = onClick)
            .padding(14.dp),
    ) { content() }
}

@Composable
private fun ProfileMenuItem(color: Color, label: String, onClick: () -> Unit, showDivider: Boolean = true) {
    Column {
        Row(
            Modifier.fillMaxWidth().clickable(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(26.dp).clip(RoundedCornerShape(8.dp))
                    .background(color.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center,
            ) {
                Text("•", color = color, fontSize = 16.sp, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.width(12.dp))
            Text(label, color = TextPrimary, fontSize = 14.sp, modifier = Modifier.weight(1f),
                maxLines = 1, overflow = TextOverflow.Ellipsis)
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = TextFaint,
                modifier = Modifier.size(20.dp))
        }
        if (showDivider) Hairline(Modifier.padding(start = 52.dp))
    }
}
