package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.data.ApiClient
import com.livego.app.data.User
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.FemaleIcon
import com.livego.app.ui.screens.icons.GoldCoinWithGIcon
import com.livego.app.ui.screens.icons.MaleIcon
import com.livego.app.ui.screens.icons.RankIcon
import com.livego.app.ui.screens.icons.RealisticRank2CrownIcon
import com.livego.app.ui.screens.icons.RealisticRank3CrownIcon
import com.livego.app.ui.screens.icons.RealisticTop1CrownIcon
import com.livego.app.ui.screens.icons.UserIcon
import kotlin.math.roundToInt

private val RANKING_TABS = listOf("Live", "Diária", "Semanal", "Mensal")

private data class RankEntry(
    val id: String,
    val name: String,
    val avatarUrl: String,
    val contribution: Long,
    val gender: String,
    val age: Int,
    val level: Int,
)

private fun Map<String, Any?>.toRankEntry(): RankEntry? {
    val nested = this["user"] as? Map<*, *>
    fun pick(vararg keys: String): Any? {
        for (k in keys) this[k]?.let { return it }
        if (nested != null) for (k in keys) nested[k]?.let { return it }
        return null
    }
    val id = pick("id", "userId", "user_id", "_id")?.toString()?.trim().orEmpty()
    val name = pick("name", "username", trRaw("userName"), "nickname")?.toString()?.trim().orEmpty()
    if (id.isBlank() || name.isBlank() || !id.all { it.isDigit() }) return null
    val contribution = (pick("contribution", "value", "diamonds", "coins") as? Number)?.toLong() ?: 0L
    val avatar = pick("avatarUrl", "avatar", "profileImage")?.toString().orEmpty()
    val gender = pick("gender")?.toString() ?: "not_specified"
    val age = (pick("age") as? Number)?.toInt() ?: 0
    val level = (pick("level") as? Number)?.toInt()?.takeIf { it > 0 } ?: 1
    return RankEntry(id, name, avatar, contribution, gender, age, level)
}

private fun formatContribution(num: Long): String = when {
    num >= 1_000_000 -> "%.1f".format(num / 1_000_000.0).replace('.', ',') + "M"
    num >= 1000 -> (num / 1000.0).toInt().toString() + "K"
    else -> num.toString()
}

private fun periodKey(tab: String): String? = when (tab) {
    "Diária" -> "daily"
    "Semanal" -> "weekly"
    "Mensal" -> "monthly"
    else -> null
}

@Composable
fun ContributionRankingModal(
    visible: Boolean,
    onClose: () -> Unit,
    liveRanking: List<Map<String, Any?>> = emptyList(),
    currentUser: User? = null,
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    var activeTab by remember { mutableStateOf(RANKING_TABS[0]) }
    var data by remember { mutableStateOf<List<RankEntry>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var reloadKey by remember { mutableStateOf(0) }

    val liveRankingRef = remember { mutableStateOf(liveRanking) }
    liveRankingRef.value = liveRanking

    fun processLiveRanking() {
        data = liveRankingRef.value
            .mapNotNull { it.toRankEntry() }
            .filter { it.contribution > 0 }
            .sortedByDescending { it.contribution }
    }

    LaunchedEffect(activeTab, reloadKey) {
        val period = periodKey(activeTab)
        if (period == null) {
            isLoading = false
            error = null
            processLiveRanking()
            return@LaunchedEffect
        }
        isLoading = true
        error = null
        try {
            val result = ApiClient.api.getRankingForPeriod(
                period = period,
                userId = currentUser?.id,
                scope = null,
                cacheBuster = System.currentTimeMillis(),
            )
            data = result
                .mapNotNull { it.toRankEntry() }
                .sortedByDescending { it.contribution }
        } catch (e: Exception) {
            data = emptyList()
            error = e.message ?: trRaw("Não foi possível carregar o ranking")
        } finally {
            isLoading = false
        }
    }

    // Re-process live ranking when it changes
    LaunchedEffect(liveRanking, activeTab) {
        if (activeTab == "Live") {
            processLiveRanking()
        }
    }

    val maxSheetHeight = LocalConfiguration.current.screenHeightDp.dp * 0.88f

    val topUser = data.firstOrNull()
    val otherUsers = if (data.size > 1) data.drop(1) else emptyList()

    Box(
        modifier = modifier
            .fillMaxSize()
            .clickable(onClick = onClose),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .heightIn(max = maxSheetHeight)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color(0xF20A0A0C))
                .clickable { /* consome clique */ },
        ) {
            Box(Modifier.fillMaxWidth().weight(1f)) {
                // Decorative gradient
                Box(
                    Modifier
                        .matchParentSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xCC1A103C),
                                    Color(0xCC0F0A20),
                                    Color(0xE6000000),
                                )
                            )
                        )
                )

                Column(Modifier.fillMaxWidth()) {
                    // Header
                    Column(Modifier.fillMaxWidth().padding(top = 16.dp, start = 16.dp, end = 16.dp, bottom = 8.dp)) {
                        Box(Modifier.fillMaxWidth().height(24.dp)) {
                            Box(
                                Modifier
                                    .align(Alignment.Center)
                                    .width(48.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(Color(0x809CA3AF))
                            )
                            Box(
                                Modifier
                                    .align(Alignment.CenterEnd)
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.05f))
                                    .clickable { onClose() },
                                contentAlignment = Alignment.Center,
                            ) {
                                CloseIcon(Modifier.size(20.dp), tint = Color.White.copy(alpha = 0.7f))
                            }
                        }

                        Text(
                            trRaw("Ranking de Contribuição"),
                            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                        )

                        // Tabs
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 16.dp),
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            RANKING_TABS.forEach { tab ->
                                val active = tab == activeTab
                                Column(
                                    Modifier
                                        .clickable { activeTab = tab }
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        trRaw(tab),
                                        color = if (active) Color.White else Color(0xFF6B7280),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Box(
                                        Modifier
                                            .width(24.dp)
                                            .height(2.dp)
                                            .clip(RoundedCornerShape(topStart = 999.dp, topEnd = 999.dp))
                                            .background(
                                                if (active) Brush.horizontalGradient(
                                                    listOf(Color(0xFFEC4899), Color(0xFFA855F7))
                                                ) else Brush.horizontalGradient(
                                                    listOf(Color.Transparent, Color.Transparent)
                                                )
                                            )
                                    )
                                }
                            }
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .height(1.dp)
                                .background(Color.White.copy(alpha = 0.05f))
                        )
                    }

                    // Main scrollable area
                    Box(Modifier.fillMaxWidth().weight(1f)) {
                        when {
                            isLoading -> Box(
                                Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) { LoadingSpinner() }

                            error != null -> Column(
                                Modifier.fillMaxSize().padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Box(
                                    Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x1AEF4444)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    RankIcon(Modifier.size(32.dp), tint = Color(0xFFF87171))
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(trRaw("Erro ao carregar"), color = Color(0xFFF87171), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Spacer(Modifier.height(4.dp))
                                Text(error.orEmpty(), color = Color(0xFF6B7280), fontSize = 12.sp, textAlign = TextAlign.Center)
                                Spacer(Modifier.height(16.dp))
                                Box(
                                    Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF9333EA))
                                        .clickable { reloadKey++ }
                                        .padding(horizontal = 16.dp, vertical = 8.dp),
                                ) {
                                    Text(trRaw("Tentar novamente"), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                }
                            }

                            topUser == null -> Column(
                                Modifier.fillMaxSize().padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                Box(
                                    Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(Color(0x1A6B7280)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    RankIcon(Modifier.size(32.dp), tint = Color(0xFF9CA3AF))
                                }
                                Spacer(Modifier.height(12.dp))
                                Text(trRaw("Nenhum dado disponível"), color = Color(0xFF6B7280), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Spacer(Modifier.height(4.dp))
                                Text(trRaw("Tente novamente mais tarde"), color = Color(0xFF4B5563), fontSize = 12.sp)
                            }

                            else -> LazyColumn(
                                Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                contentPadding = PaddingValues(bottom = 24.dp),
                            ) {
                                item(key = "top1") {
                                    // Top 1
                                    Column(
                                        Modifier.fillMaxWidth().padding(top = 48.dp, bottom = 24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Box(Modifier.size(80.dp)) {
                                            // Crown
                                            RealisticTop1CrownIcon(
                                                Modifier
                                                    .align(Alignment.TopCenter)
                                                    .offset(y = (-54).dp)
                                                    .size(80.dp)
                                                    .scale(1.25f)
                                            )
                                            // Avatar ring
                                            Box(
                                                Modifier
                                                    .size(80.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.verticalGradient(
                                                            listOf(Color(0xFFFDE047), Color(0xFFEAB308), Color(0xFF854D0E))
                                                        )
                                                    )
                                                    .align(Alignment.Center)
                                            )
                                            Box(
                                                Modifier
                                                    .size(76.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFF0A0A0C))
                                                    .border(2.dp, Color(0xFF0A0A0C), CircleShape)
                                                    .align(Alignment.Center)
                                            ) {
                                                if (topUser.avatarUrl.isNotBlank()) {
                                                    AsyncImage(
                                                        model = topUser.avatarUrl,
                                                        contentDescription = topUser.name,
                                                        modifier = Modifier.fillMaxSize(),
                                                        contentScale = ContentScale.Crop,
                                                    )
                                                } else {
                                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                                        UserIcon(Modifier.fillMaxSize(0.55f), tint = Color(0xFFA1A1AA))
                                                    }
                                                }
                                            }
                                            // TOP 1 badge
                                            Box(
                                                Modifier
                                                    .align(Alignment.BottomCenter)
                                                    .offset(y = 8.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(Color(0xFFEAB308))
                                                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 8.dp, vertical = 1.dp),
                                            ) {
                                                Text(trRaw("TOP 1"), color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                            }
                                        }
                                        Spacer(Modifier.height(18.dp))
                                        Text(
                                            topUser.name,
                                            color = Color.White,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 24.dp),
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            if (activeTab != "Live") GenderAgeBadge(topUser)
                                            LevelBadge(topUser)
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Row(
                                            Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(Color(0x1AEAB308))
                                                .border(1.dp, Color(0x33EAB308), RoundedCornerShape(999.dp))
                                                .padding(horizontal = 12.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                formatContribution(topUser.contribution),
                                                color = Color(0xFFFACC15),
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Black,
                                                fontStyle = FontStyle.Italic,
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            GoldCoinWithGIcon(Modifier.size(14.dp))
                                        }
                                    }
                                }
                                itemsIndexed(otherUsers, key = { i, u -> "${u.id}_$i" }) { index, user ->
                                    RankRow(index, user, activeTab != "Live")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GenderAgeBadge(user: RankEntry) {
    val isMale = user.gender == "male"
    val bg = if (isMale) Color(0xCC1E3A8A) else Color(0xCC831843)
    val border = if (isMale) Color(0xFF3B82F6) else Color(0xFFEC4899)
    val textColor = if (isMale) Color(0xFFDBEAFE) else Color(0xFFFCE7F3)
    Row(
        Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bg)
            .border(1.dp, border, RoundedCornerShape(999.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isMale) MaleIcon(Modifier.size(10.dp), tint = textColor) else FemaleIcon(Modifier.size(10.dp), tint = textColor)
        Spacer(Modifier.width(3.dp))
        Text("${user.age}", color = textColor, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun LevelBadge(user: RankEntry) {
    Row(
        Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xCC3B0764))
            .border(1.dp, Color(0xFFA855F7), RoundedCornerShape(999.dp))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RankIcon(Modifier.size(10.dp), tint = Color(0xFFE9D5FF))
        Spacer(Modifier.width(3.dp))
        Text("${user.level}", color = Color(0xFFE9D5FF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun RankRow(index: Int, user: RankEntry, showGenderAge: Boolean) {
    val cardModifier = when (index) {
        0 -> Modifier.border(1.dp, Color(0x80EC4899), RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF0F172A), Color(0x33831843))))
        1 -> Modifier.border(1.dp, Color(0x803B82F6), RoundedCornerShape(12.dp))
            .background(Brush.horizontalGradient(listOf(Color(0xFF0F172A), Color(0x331E3A8A))))
        else -> Modifier.border(1.dp, Color(0x4DA855F7), RoundedCornerShape(12.dp))
            .background(Color(0xFF161618))
    }
    val rankNumberColor = when (index) {
        0 -> Color(0xFFF472B6)
        1 -> Color(0xFF60A5FA)
        else -> Color.White.copy(alpha = 0.7f)
    }
    val rankNumberSize = if (index < 2) 24.sp else 18.sp
    val avatarRingColor = when (index) {
        0 -> Color(0xFFF472B6)
        1 -> Color(0xFF60A5FA)
        else -> Color(0xFF6B7280)
    }

    Row(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(RoundedCornerShape(12.dp))
            .then(cardModifier)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            "${index + 2}",
            modifier = Modifier.width(32.dp),
            color = rankNumberColor,
            fontSize = rankNumberSize,
            fontWeight = FontWeight.Black,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center,
        )

        Box(Modifier.size(40.dp).padding(top = 8.dp)) {
            if (index == 0) {
                RealisticRank2CrownIcon(
                    Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-35).dp)
                        .size(56.dp)
                )
            } else if (index == 1) {
                RealisticRank3CrownIcon(
                    Modifier
                        .align(Alignment.TopCenter)
                        .offset(y = (-35).dp)
                        .size(56.dp)
                )
            }
            Box(
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(avatarRingColor)
                    .align(Alignment.Center)
            ) {
                Box(
                    Modifier
                        .size(37.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0A0A0C))
                        .align(Alignment.Center)
                ) {
                    if (user.avatarUrl.isNotBlank()) {
                        AsyncImage(
                            model = user.avatarUrl,
                            contentDescription = user.name,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                        )
                    } else {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            UserIcon(Modifier.fillMaxSize(0.55f), tint = Color(0xFFA1A1AA))
                        }
                    }
                }
            }
        }

        Column(Modifier.weight(1f).padding(start = 12.dp)) {
            Text(
                user.name,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(3.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.scale(0.9f),
            ) {
                if (showGenderAge) GenderAgeBadge(user)
                LevelBadge(user)
            }
        }

        Spacer(Modifier.width(8.dp))
        Row(
            Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color.Black.copy(alpha = 0.3f))
                .padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                formatContribution(user.contribution),
                color = Color(0xFFFACC15),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.width(3.dp))
            GoldCoinWithGIcon(Modifier.size(12.dp))
        }
    }
}