package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.*

// Modelo de design-only — espelha o tipo User do BroadcasterProfileScreen/UserProfileScreen.
data class BroadcasterUser(
    val id: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val coverUrl: String = "",
    val country: String = "br",
    val gender: String = "",
    val age: Int = 0,
    val level: Int = 1,
    val isVIP: Boolean = false,
    val isOnline: Boolean = false,
    val isLive: Boolean = false,
    val fans: Int = 0,
    val following: Int = 0,
    val receptores: Int = 0,
    val enviados: Int = 0,
    val city: String = "",
    val state: String = "",
    val location: String = "",
    val bio: String = "",
    val profession: String = "",
    val residence: String = "",
    val birthday: String = "",
    val emotionalStatus: String = "",
    val tags: String = "",
    val verified: Boolean = false
)

data class ProfilePhoto(
    val id: String = "",
    val photoUrl: String = "",
    val likes: Int = 0,
    val isLiked: Boolean = false,
    val isVideo: Boolean = false
)

data class ProfileDetail(val label: String = "", val value: String = "")

private fun formatCompactP(n: Int): String = when {
    n >= 1_000_000 -> "${n / 1_000_000}.${(n % 1_000_000) / 100_000}M".replace(".0M", "M")
    n >= 1_000 -> "${n / 1_000}.${(n % 1_000) / 100}K".replace(".0K", "K")
    else -> n.toString()
}

// Réplica de components/BroadcasterProfileScreen.tsx — perfil com capa, abas Obras/Curtidas/Detalhes.
@Composable
fun BroadcasterProfileScreen(
    user: BroadcasterUser = BroadcasterUser(),
    isCurrentUser: Boolean = false,
    isBlockedByOwner: Boolean = false,
    followed: Boolean = false,
    obras: List<ProfilePhoto> = emptyList(),
    likedPhotos: List<ProfilePhoto> = emptyList(),
    detailItems: List<ProfileDetail> = emptyList(),
    topFans: List<String> = emptyList(), // avatarUrls
    onBack: () -> Unit = {},
    onEdit: () -> Unit = {},
    onOpenTopFans: () -> Unit = {},
    onOpenFollowing: () -> Unit = {},
    onOpenFans: () -> Unit = {},
    onFollow: () -> Unit = {},
    onStartChat: () -> Unit = {},
    onBlock: () -> Unit = {},
    onReport: () -> Unit = {},
    onUnfriend: () -> Unit = {},
    onOpenPhotoViewer: (List<ProfilePhoto>, Int) -> Unit = { _, _ -> },
    onRemovePhoto: (String) -> Unit = {},
    onOpenLive: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(trRaw("Obras")) }
    var isModalOpen by remember { mutableStateOf(false) }

    // estado bloqueado
    if (isBlockedByOwner) {
        Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
            Column(Modifier.align(Alignment.Center), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(80.dp).clip(CircleShape).background(Color(0xFFEF4444).copy(alpha = 0.1f)).border(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f), CircleShape), contentAlignment = Alignment.Center) {
                    ShieldIcon(Modifier.size(40.dp), tint = Color(0xFFF87171))
                }
                Spacer(Modifier.height(20.dp))
                Text(trRaw("Você foi bloqueado"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text(trRaw("Este usuário não está disponível"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
            }
            Box(Modifier.align(Alignment.TopStart).padding(16.dp).size(36.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.4f)).clickable { onBack() }, contentAlignment = Alignment.Center) {
                BackIcon(Modifier.size(20.dp), tint = Color.White)
            }
        }
        return
    }

    Box(modifier = modifier.fillMaxSize().background(Color(0xFF0A0A0A))) {
        Column(Modifier.fillMaxSize()) {
            // capa 520dp
            Box(modifier = Modifier.fillMaxWidth().height(520.dp).background(Color(0xFF121214))) {
                AsyncImage(model = user.coverUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.7f)))))

                // botões topo
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Box(Modifier.size(36.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.4f)).clickable { onBack() }, contentAlignment = Alignment.Center) {
                        BackIcon(Modifier.size(20.dp), tint = Color.White)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (isCurrentUser) {
                            Box(Modifier.size(36.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.4f)).clickable { onEdit() }, contentAlignment = Alignment.Center) {
                                PencilIcon(Modifier.size(20.dp), tint = Color.White)
                            }
                        }
                        Box(Modifier.size(36.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.4f)).clickable { isModalOpen = true }, contentAlignment = Alignment.Center) {
                            MoreVerticalIcon(Modifier.size(20.dp), tint = Color.White)
                        }
                    }
                }

                // avatar com anel dourado/ciano
                Column(Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(Modifier.size(112.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFFFFD700), Color(0xFF00F0FF), Color(0xFFFFD700))))) {
                            Box(Modifier.padding(3.dp).clip(CircleShape).background(Color(0xFF121214)).padding(2.dp)) {
                                AsyncImage(model = user.avatarUrl, contentDescription = null, modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                            }
                        }
                        // badge verificado ciano
                        Box(Modifier.align(Alignment.TopEnd).offset(x = 4.dp, y = (-4).dp).size(24.dp).clip(CircleShape).background(Color(0xFF1A233D).copy(alpha = 0.9f)).border(1.dp, Color(0xFF00F0FF), CircleShape), contentAlignment = Alignment.Center) {
                            CheckIcon(Modifier.size(14.dp), tint = Color(0xFF00F0FF))
                        }
                        // bandeira
                        Box(Modifier.align(Alignment.BottomEnd).size(24.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.6f)).border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.2f), CircleShape)) {
                            BrazilFlagIcon(Modifier.fillMaxSize())
                        }
                    }
                }
            }

            // conteúdo rolável
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp).padding(top = 24.dp, bottom = 96.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // nome dourado + VIP + status online
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(user.name, color = Color(0xFFE1CA7A), fontSize = 24.sp, fontWeight = FontWeight.Black)
                    if (user.isVIP) VIPIcon(Modifier.size(24.dp))
                    OnlinePill(online = user.isOnline)
                }

                // ID + copiar
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                    Text(trRaw("ID: ${user.id}"), color = Color(0xFF9CA3AF), fontSize = 14.sp)
                    CopyIcon(Modifier.size(16.dp), tint = Color(0xFF6B7280))
                }

                // badges idade + nível
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 12.dp)) {
                    ProfileAgeBadge(gender = user.gender, age = user.age)
                    ProfileLevelBadge(level = user.level)
                }

                // divisor + localização
                Box(Modifier.padding(vertical = 16.dp).width(1.dp).height(12.dp).background(Color(0xFF1F2937)))
                Text(
                    if (user.city.isNotEmpty() && user.state.isNotEmpty()) "${user.city}, ${user.state}"
                    else if (user.location.isNotEmpty() && user.location != "desconhecido") user.location else trRaw("Brasil"),
                    color = Color(0xFF9CA3AF), fontSize = 12.sp
                )

                // stats 4 colunas
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF1C1C1E).copy(alpha = 0.2f))
                        .border(1.dp, Color.White.copy(alpha = 0.02f), RoundedCornerShape(16.dp))
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    BroadcasterStat(formatCompactP(user.fans), trRaw("Fãs")) { onOpenFans() }
                    BroadcasterStat(formatCompactP(maxOf(0, user.following)), trRaw("Seguindo")) { onOpenFollowing() }
                    BroadcasterStat(formatCompactP(user.receptores), trRaw("Receptores"))
                    BroadcasterStat(formatCompactP(user.enviados), trRaw("Enviados"))
                }

                // barra principais fãs
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF1C1C1E), Color(0xFF161618), Color.Black.copy(alpha = 0.3f))))
                        .border(1.dp, Color(0xFFE1CA7A).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .clickable { onOpenTopFans() }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        if (topFans.isNotEmpty()) {
                            Row {
                                topFans.take(3).forEach { url ->
                                    AsyncImage(
                                        model = url, contentDescription = null,
                                        modifier = Modifier.size(40.dp).clip(CircleShape).border(2.dp, Color(0xFFE1CA7A), CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Spacer(Modifier.width((-10).dp))
                                }
                            }
                        }
                        Text(trRaw("Principais Fãs"), color = Color(0xFFE1CA7A), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                    ChevronRightIcon(Modifier.size(20.dp), tint = Color(0xFFE1CA7A).copy(alpha = 0.6f))
                }

                Spacer(Modifier.height(20.dp))

                // abas
                Row(Modifier.fillMaxWidth().border(1.dp, Color.Transparent).padding(bottom = 0.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    BroadcasterTab(trRaw("Obras"), { PlayIcon(Modifier.size(16.dp)) }, activeTab == "Obras") { activeTab = trRaw("Obras") }
                    BroadcasterTab(trRaw("Curtidas"), { HeartIcon(Modifier.size(16.dp)) }, activeTab == "Curtidas") { activeTab = trRaw("Curtidas") }
                    BroadcasterTab(trRaw("Detalhes"), { DetailsIcon(Modifier.size(16.dp)) }, activeTab == "Detalhes") { activeTab = trRaw("Detalhes") }
                }
                Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF111827)))
                Spacer(Modifier.height(8.dp))

                // conteúdo das abas
                when (activeTab) {
                    "Obras" -> {
                        if (obras.isEmpty()) {
                            Box(Modifier.fillMaxWidth().height(192.dp), contentAlignment = Alignment.Center) {
                                Text(trRaw("Nenhuma obra publicada"), color = Color(0xFF6B7280), fontSize = 14.sp)
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                modifier = Modifier.heightIn(max = 600.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(obras, key = { it.id }) { obra ->
                                    Box(
                                        modifier = Modifier
                                            .aspectRatio(3f / 4f)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFF2C2C2E))
                                            .clickable { onOpenPhotoViewer(obras, obras.indexOf(obra)) }
                                    ) {
                                        AsyncImage(model = obra.photoUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                        Box(Modifier.align(Alignment.TopEnd).padding(4.dp).size(20.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.4f)), contentAlignment = Alignment.Center) {
                                            PlayIcon(Modifier.size(12.dp), tint = Color.White)
                                        }
                                        if (obra.likes > 0) {
                                            Row(Modifier.align(Alignment.BottomStart).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                                HeartIcon(Modifier.size(12.dp), tint = if (obra.isLiked) Color(0xFFEF4444) else Color.White)
                                                Text("${obra.likes}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        if (isCurrentUser) {
                                            Box(
                                                modifier = Modifier.align(Alignment.TopStart).padding(4.dp).size(24.dp).clip(CircleShape).background(Color(0xFFEF4444)).clickable { onRemovePhoto(obra.id) },
                                                contentAlignment = Alignment.Center
                                            ) { TrashIcon(Modifier.size(14.dp), tint = Color.White) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    "Curtidas" -> {
                        if (likedPhotos.isEmpty()) {
                            Box(Modifier.fillMaxWidth().height(192.dp), contentAlignment = Alignment.Center) {
                                Text(trRaw("Nenhuma curtida"), color = Color(0xFF6B7280), fontSize = 14.sp)
                            }
                        } else {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(3),
                                modifier = Modifier.heightIn(max = 600.dp),
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(likedPhotos, key = { it.id }) { photo ->
                                    Box(
                                        modifier = Modifier
                                            .aspectRatio(3f / 4f)
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(Color(0xFF2C2C2E))
                                            .clickable { onOpenPhotoViewer(likedPhotos, likedPhotos.indexOf(photo)) }
                                    ) {
                                        AsyncImage(model = photo.photoUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                                        Row(Modifier.align(Alignment.BottomStart).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                                            HeartIcon(Modifier.size(12.dp), tint = if (photo.isLiked) Color(0xFFEF4444) else Color.White)
                                            if (photo.likes > 0) Text("${photo.likes}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    else -> { // Detalhes
                        if (detailItems.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF1C1C1E))
                                    .padding(16.dp)
                            ) {
                                Text(trRaw("Informações do perfil"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(16.dp))
                                detailItems.forEach { item ->
                                    Row(Modifier.padding(vertical = 8.dp)) {
                                        Text(item.label, color = Color(0xFF9CA3AF), fontSize = 14.sp, modifier = Modifier.width(112.dp))
                                        Text(item.value, color = Color.White, fontSize = 14.sp)
                                    }
                                }
                            }
                        } else {
                            Box(Modifier.fillMaxWidth().height(192.dp), contentAlignment = Alignment.Center) {
                                Text(trRaw("Sem detalhes"), color = Color(0xFF6B7280), fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

        }

        // badge AO VIVO flutuante
        if (user.isLive) {
            Box(Modifier.align(Alignment.BottomEnd).padding(end = 16.dp, bottom = 84.dp)) {
                LiveBadge(label = trRaw("AO VIVO"), onClick = { onOpenLive() })
            }
        }

        // footer seguir/conversar
        if (!isCurrentUser) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black)
                    .border(1.dp, Color(0xFF1F2937).copy(alpha = 0.5f))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(if (followed) Color(0xFF2F2F36) else Color(0xFF9333EA))
                        .border(if (followed) 1.dp else 0.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50))
                        .clickable { onFollow() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (followed) trRaw("Seguindo") else trRaw("Seguir"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFF9333EA))
                        .clickable { onStartChat() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(trRaw("Conversar"), color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // modal bloquear/relatório
        BlockReportModal(
            isOpen = isModalOpen,
            onClose = { isModalOpen = false },
            onBlock = { isModalOpen = false; onBlock() },
            onReport = { isModalOpen = false; onReport() },
            onUnfriend = if (followed) ({ isModalOpen = false; onUnfriend() }) else null
        )
    }
}

@Composable
private fun OnlinePill(online: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (online) Color(0xFF22C55E).copy(alpha = 0.1f) else Color(0xFF6B7280).copy(alpha = 0.1f))
            .border(1.dp, if (online) Color(0xFF22C55E).copy(alpha = 0.2f) else Color(0xFF6B7280).copy(alpha = 0.2f), RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(6.dp).clip(CircleShape).background(if (online) Color(0xFF22C55E) else Color(0xFF9CA3AF)))
        Text(if (online) trRaw("Online agora") else trRaw("Offline"), color = if (online) Color(0xFF22C55E) else Color(0xFF9CA3AF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun BroadcasterStat(value: String, label: String, onClick: (() -> Unit)? = null) {
    Column(
        modifier = Modifier.clickable(enabled = onClick != null) { onClick?.invoke() },
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        Text(label, color = Color(0xFF9CA3AF), fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
private fun BroadcasterTab(label: String, icon: @Composable () -> Unit, isActive: Boolean, onClick: () -> Unit) {
    Box {
        Row(
            modifier = Modifier.clickable { onClick() }.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Text(label, color = if (isActive) Color.White else Color(0xFF6B7280), fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
        if (isActive) {
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(Color(0xFF9333EA)))
        }
    }
}
