package com.livego.app.ui.profile

import com.livego.app.ui.screens.i18n.trRaw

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
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import com.livego.app.data.ApiClient
import com.livego.app.data.AuthStore
import com.livego.app.data.User
import com.livego.app.ui.components.AvatarFrameArt
import com.livego.app.ui.components.LiveBadge
import com.livego.app.ui.theme.*
import com.google.gson.Gson
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

/**
 * Perfil — réplica fiel do ProfileScreen web (livego.lat/profile):
 * avatar XL com moldura/badges, nome + VIP, idade + nível,
 * Identificação + cidade, stats, Ganhos/Carteira em glass,
 * menu Loja VIP → Configurações.
 */

private val ProfileBg = Color(0xFF111111)
private val GlassCardBg = Color(0x8C1A1D1F)   // --glass-bg hsla(220,14%,10%,.55)
private val GlassCardBorder = Color(0x14FFFFFF) // --glass-border rgba(255,255,255,.08)
private val MenuDivider = Color(0x801F2937)      // border-gray-800/50

@Composable
fun ProfileScreen(
    onBack: () -> Unit = {},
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
    onOpenProfile: () -> Unit,
    onEnterMyStream: () -> Unit = {},
    visitorsCount: Int = 0,
    bottomBar: (@Composable () -> Unit)? = null,
) {
    val user by AuthStore.user.collectAsState()
    val u = user ?: return

    // Quem eu sigo vem da lista real, não do campo "following".
    var followingUsers by remember { mutableStateOf<List<User>>(emptyList()) }
    var followingLoading by remember { mutableStateOf(true) }

    LaunchedEffect(u.id) {
        try {
            followingUsers = ApiClient.api.getFollowing(u.id)
                .filter { it.id.isNotBlank() && it.name.isNotBlank() }
        } catch (_: Exception) {
            // Mantém o campo do perfil.
        } finally {
            followingLoading = false
        }
    }

    val followingCount = if (followingLoading) u.following else followingUsers.size

    // Fãs: a lista de fãs é a verdade; o campo "fans" do perfil pode estar atrasado.
    var fansCount by remember { mutableIntStateOf(u.fans) }
    LaunchedEffect(u.id) {
        try { fansCount = ApiClient.api.getFollowers(u.id).size } catch (_: Exception) {}
    }

    // Dados frescos — igual ao web (api.getUser + visitors no mount)
    var freshUser by remember { mutableStateOf<User?>(null) }
    val d = freshUser ?: u
    var visitors by remember { mutableStateOf(visitorsCount) }
    var flagError by remember { mutableStateOf(false) }

    LaunchedEffect(u.id) {
        try { visitors = ApiClient.api.getVisitorsList(u.id).size } catch (_: Exception) {}
        try {
            val fresh = ApiClient.api.getUser(u.id)
            val parsed = Gson().fromJson(Gson().toJson(fresh), User::class.java)
            if (parsed?.id == u.id && parsed.name.isNotEmpty()) freshUser = parsed
        } catch (_: Exception) {}
    }

    val isLiveNow = d.isLive == true ||
        (d.streamStatus == "active" && !d.currentStreamId.isNullOrBlank())

    // Moldura do avatar — web: adriano ganha FrameNeonFeathers por padrão.
    // A fonte principal é o inventário /api/users/{id}/frames: o campo
    // activeFrameId do perfil pode não voltar o quadro equipado.
    val ownerKey = "${d.name} ${d.id}".lowercase()
    var frameId by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(u.id) {
        runCatching {
            val uf = ApiClient.api.getUserFrames(u.id)
            val id = (uf["activeFrameId"] ?: uf["currentFrameId"])?.toString()
            if (!id.isNullOrBlank()) frameId = id
        }
    }
    val effectiveFrameId = frameId
        ?: d.activeFrameId
        ?: if (ownerKey.contains("adriano")) "FrameNeonFeathers" else null
    val hasFrame = effectiveFrameId != null

    Column(Modifier.fillMaxSize().background(ProfileBg)) {
    Column(
        Modifier.weight(1f)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
    ) {
        // ===== Header do perfil (pt-8 pb-4 px-4, centralizado) =====
        Column(
            Modifier.fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 32.dp, bottom = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Avatar XL (96px) — web: moldura z-2 ACIMA do avatar, badges z-20 no topo
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.clickable {
                    onOpenProfile()
                    onBack()
                },
            ) {
                // 1) Foto do avatar
                Box(
                    Modifier.size(96.dp).clip(CircleShape)
                        .background(Color(0xFF111111)),
                ) {
                    val avatarUrl = d.avatarUrl.ifBlank { d.avatar }
                    if (!avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = avatarUrl, contentDescription = d.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                d.name.take(1).uppercase(),
                                color = TextPrimary, fontSize = 40.sp,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }

                // 2) Arte da moldura (SVG idêntico ao web) — por cima do avatar
                if (hasFrame) {
                    AvatarFrameArt(effectiveFrameId, Modifier.size(112.dp))
                }

                // 3) Badges por cima de tudo (alinhados ao avatar de 96dp)
                Box(Modifier.size(96.dp)) {
                    // Escudo — avatar protegido
                    if (d.isAvatarProtected == true) {
                        Box(
                            Modifier.align(Alignment.TopEnd).padding(2.dp)
                                .size(24.dp).clip(CircleShape)
                                .background(Color(0x80000000)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Default.Shield, null, tint = Color(0xFF60A5FA), modifier = Modifier.size(18.dp))
                        }
                    }

                    // Live badge ou bolinha online
                    if (isLiveNow) {
                        Box(Modifier.align(Alignment.BottomCenter).offset(y = 10.dp)) {
                            LiveBadge(Modifier.clickable { onEnterMyStream() })
                        }
                    } else if (d.isOnline == true) {
                        Box(
                            Modifier.align(Alignment.BottomEnd).padding(4.dp)
                                .size(16.dp).clip(CircleShape)
                                .background(Color(0xFF4CAF50))
                                .border(2.dp, Color.Black, CircleShape),
                        )
                    }

                    // Bandeira do país (-bottom-1 -right-1 → 24px cinza)
                    val cc = d.country.trim().lowercase()
                    Box(
                        Modifier.align(Alignment.BottomEnd).offset(x = 6.dp, y = 6.dp)
                            .size(24.dp).clip(CircleShape)
                            .background(Color(0xFF1F2937))
                            .border(1.dp, Color(0x14FFFFFF), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (!flagError && cc.isNotEmpty() && cc != "global" && cc.length == 2) {
                            SubcomposeAsyncImage(
                                model = "https://flagcdn.com/w80/$cc.png",
                                contentDescription = d.country,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                                loading = { Text("🇧🇷", fontSize = 12.sp) },
                                error = {
                                    flagError = true
                                    Text("🇧🇷", fontSize = 12.sp)
                                },
                            )
                        } else {
                            Text("🇧🇷", fontSize = 12.sp)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Nome + VIP (text-2xl bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    d.name, color = Color.White, fontSize = 24.sp,
                    fontWeight = FontWeight.Bold, maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (d.isVIP == true) {
                    Spacer(Modifier.width(8.dp))
                    Text("👑", fontSize = 22.sp)
                }
            }

            Spacer(Modifier.height(8.dp))

            // Badges: idade + nível
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AgeBadge(d.gender, d.age)
                LevelPill(d.level)
            }

            Spacer(Modifier.height(8.dp))

            // Identificação + cidade abrem a visualização do perfil, como na web.
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onOpenProfile() },
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        trRaw("Identificação: ${d.id}"), color = Color(0xFF9CA3AF),
                        fontSize = 14.sp,
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Default.ContentCopy, null, tint = Color(0xFF6B7280), modifier = Modifier.size(16.dp))
                }
                val location = when {
                    !d.city.isNullOrBlank() && !d.state.isNullOrBlank() -> "${d.city}, ${d.state}"
                    !d.location.isNullOrBlank() && d.location != "desconhecido" -> d.location
                    else -> trRaw("Brasil")
                }
                Text(location, color = Color(0xFF9CA3AF), fontSize = 14.sp)
            }

            Spacer(Modifier.height(24.dp))

            // Stats: Seguindo / Fãs / Visitantes
            Row(Modifier.fillMaxWidth()) {
                StatButton(formatCount(followingCount), trRaw("Seguindo"), Modifier.weight(1f)) { onOpenFollowing() }
                StatButton(formatCount(fansCount), trRaw("Fãs"), Modifier.weight(1f)) { onOpenFans() }
                StatButton(formatCount(visitors), trRaw("Visitantes"), Modifier.weight(1f)) { onOpenVisitors() }
            }
        }

        // ===== Conteúdo (px-4 py-4 space-y-3) =====
        Column(
            Modifier.padding(horizontal = 16.dp)
                .padding(top = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Ganhos — apenas broadcasters
            if (d.isBroadcaster == true) {
                ProfileGlassCard(onClick = onOpenEarnings) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Default.Paid, null,
                            tint = Color(0xFFF59E0B), modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            trRaw("Ganhos"), color = Color.White, fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f),
                        )
                        Text(
                            trRaw("R$ ${String.format("%.2f", d.earnings).replace('.', ',')}"),
                            color = Color(0xFFFB923C), fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                            tint = Color(0xFF6B7280), modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            // Carteira — diamantes + ganhos
            ProfileGlassCard {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onOpenWallet() },
                    ) {
                        Icon(
                            Icons.Default.AccountBalanceWallet, null,
                            tint = Color(0xFFF59E0B), modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            trRaw("Carteira"), color = Color.White, fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    Spacer(Modifier.weight(1f))
                    // Diamantes → aba Diamante
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onOpenWallet() },
                    ) {
                        Icon(
                            Icons.Default.Diamond, null,
                            tint = Color(0xFFEAB308), modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            fmtLocale(d.diamonds.toDouble()),
                            color = Color(0xFFEAB308), fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    // Ganhos → aba Ganhos
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable { onOpenEarnings() },
                    ) {
                        Icon(
                            Icons.Default.Paid, null,
                            tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            fmtLocale(d.earnings),
                            color = Color(0xFFFB923C), fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Icon(
                        Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                        tint = Color(0xFF6B7280), modifier = Modifier.size(20.dp)
                            .clickable { onOpenWallet() },
                    )
                }
            }

            // Menu glass — 8 itens do web
            Column(
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassCardBg)
                    .border(1.dp, GlassCardBorder, RoundedCornerShape(16.dp)),
            ) {
                val items = listOf(
                    ProfileMenuEntry(Icons.Default.Storefront, Color(0xFF38BDF8), trRaw("Loja VIP"), onOpenMarket),
                    ProfileMenuEntry(Icons.Default.Star, Color(0xFFF59E0B), trRaw("Minha Patente"), onOpenMyLevel),
                    ProfileMenuEntry(Icons.Default.Groups, Color(0xFF34D399), trRaw("Meus Fãs"), onOpenTopFans),
                    ProfileMenuEntry(Icons.Default.Block, Color(0xFFEF4444), trRaw("Lista de Bloqueio"), onOpenBlockList),
                    ProfileMenuEntry(Icons.Default.Shield, Color(0xFFA78BFA), trRaw("Proteção de Avatar"), onOpenAvatarProtection),
                    ProfileMenuEntry(Icons.Default.WorkspacePremium, Color(0xFFEC4899), trRaw("Nível"), onOpenUserLevels),
                    ProfileMenuEntry(Icons.Default.Info, Color(0xFF60A5FA), trRaw("Perguntas Frequentes"), onOpenFAQ),
                    ProfileMenuEntry(Icons.Default.Settings, Color(0xFF94A3B8), trRaw("Configurações"), onOpenSettings),
                )
                items.forEachIndexed { i, item ->
                    Row(
                        Modifier.fillMaxWidth().clickable(onClick = item.action)
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(item.icon, null, tint = item.color, modifier = Modifier.size(24.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            item.label, color = Color(0xFFE5E7EB), fontSize = 15.sp,
                            modifier = Modifier.weight(1f),
                            maxLines = 1, overflow = TextOverflow.Ellipsis,
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                            tint = Color(0xFF6B7280), modifier = Modifier.size(20.dp),
                        )
                    }
                    if (i < items.lastIndex) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(MenuDivider))
                    }
                }
            }
        }
        }

        // Bottom nav (FooterNav.tsx — visível na aba /profile do web)
        bottomBar?.invoke()
    }
}

private data class ProfileMenuEntry(
    val icon: ImageVector,
    val color: Color,
    val label: String,
    val action: () -> Unit,
)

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
        Icon(
            if (isMale) Icons.Default.Male else Icons.Default.Female,
            null, tint = Color.White, modifier = Modifier.size(12.dp),
        )
        Spacer(Modifier.width(4.dp))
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
    val starColor = when {
        level >= 41 -> Color(0xFFFECDD3)
        level >= 21 -> Color(0xFFFDE68A)
        level >= 11 -> Color(0xFFFED7AA)
        else -> Color(0xFF64748B)
    }
    Row(
        Modifier.height(18.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(Brush.linearGradient(listOf(start, mid, end)))
            .border(1.dp, border, RoundedCornerShape(9.dp))
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("★", color = starColor, fontSize = 9.sp)
        Spacer(Modifier.width(3.dp))
        Text(
            trRaw("Lvl. $level"),
            color = if (level >= 11) Color.White else Color(0xFF374151),
            fontSize = 9.sp, fontWeight = FontWeight.ExtraBold,
        )
    }
}

// ===== Componentes =====

private fun formatCount(num: Any?): String {
    val n = (num as? Number)?.toDouble() ?: (num?.toString()?.toDoubleOrNull() ?: 0.0)
    return when {
        n >= 1_000_000 -> "${"%.1f".format(n / 1_000_000).removeSuffix(".0")}M"
        n >= 1_000 -> trRaw("${"%.1f".format(n / 1_000).removeSuffix(".0")}K")
        else -> n.toLong().toString()
    }
}

private val localeFormat = DecimalFormat("#,##0.##", DecimalFormatSymbols(Locale.forLanguageTag("pt-BR")))
private fun fmtLocale(v: Double): String = localeFormat.format(v)

@Composable
private fun StatButton(value: String, label: String, modifier: Modifier, onClick: () -> Unit) {
    Column(
        modifier.clickable(onClick = onClick).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color(0xFF9CA3AF), fontSize = 14.sp)
    }
}

/** Card .glass do web: bg translúcido + borda sutil + sombra difusa + rounded-2xl */
@Composable
private fun ProfileGlassCard(onClick: (() -> Unit)? = null, content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxWidth()
            .shadow(8.dp, RoundedCornerShape(16.dp), spotColor = Color.Black)
            .clip(RoundedCornerShape(16.dp))
            .background(GlassCardBg)
            .border(1.dp, GlassCardBorder, RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(16.dp),
    ) { content() }
}
