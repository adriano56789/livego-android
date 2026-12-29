package com.livego.app.ui.screens.live

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.components.AvatarFrameArt
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.LinkIcon
import com.livego.app.ui.screens.icons.UserIcon

data class OnlineUserItem(
    val id: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val level: Int = 1,
    val value: Int = 0,
    val quality: Int? = null,
    val frameId: String? = null,
)

/** Réplica de components/live/OnlineUsersModal.tsx — bottom sheet de usuários online. */
@Composable
fun OnlineUsersModal(
    users: List<OnlineUserItem> = emptyList(),
    moderatorIds: List<String> = emptyList(),
    isLoading: Boolean = false,
    error: String? = null,
    onClose: () -> Unit = {},
    onSelectUser: (OnlineUserItem) -> Unit = {},
    onRetry: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    // Web: max-h-[92vh] h-auto → cresce com o conteúdo, limitado a 92% da tela.
    val maxSheetHeight = LocalConfiguration.current.screenHeightDp.dp * 0.92f
    val maxListHeight = (maxSheetHeight - 60.dp).coerceAtLeast(80.dp)

    Box(
        modifier.fillMaxSize().clickable(onClick = onClose),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            Modifier.fillMaxWidth().heightIn(max = maxSheetHeight)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color(0xF214161D))
                .border(
                    1.dp,
                    Color.White.copy(alpha = 0.06f),
                    RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                )
                .clickable { }
        ) {
            // header
            Box(Modifier.fillMaxWidth().padding(16.dp)) {
                CloseIcon(Modifier.align(Alignment.CenterStart).size(20.dp).clickable { onClose() }, tint = Color.White)
                Text("Usuários Online (${users.size})", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
                LinkIcon(Modifier.align(Alignment.CenterEnd).size(20.dp), tint = Color.White)
            }
            // lista
            when {
                isLoading -> Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(32.dp).clip(CircleShape).border(3.dp, Color(0xFF9333EA), CircleShape))
                }
                error != null -> Column(Modifier.fillMaxWidth().height(220.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    UserIcon(Modifier.size(64.dp), tint = Color(0xFF6B7280))
                    Spacer(Modifier.height(16.dp))
                    Text("Erro ao carregar", color = Color(0xFFF87171), fontWeight = FontWeight.SemiBold)
                    Text(error, color = Color(0xFF6B7280), fontSize = 12.sp)
                    Spacer(Modifier.height(16.dp))
                    Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF9333EA)).clickable { onRetry() }.padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text("Tentar novamente", color = Color.White, fontSize = 14.sp)
                    }
                }
                users.isEmpty() -> Column(Modifier.fillMaxWidth().height(220.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                    UserIcon(Modifier.size(64.dp), tint = Color(0xFF6B7280))
                    Spacer(Modifier.height(16.dp))
                    Text("Nenhum usuário online", color = Color(0xFF6B7280), fontWeight = FontWeight.SemiBold)
                    Text("Os espectadores aparecerão aqui.", color = Color(0xFF52525B), fontSize = 12.sp)
                }
                else -> LazyColumn(Modifier.fillMaxWidth().heightIn(max = maxListHeight), contentPadding = PaddingValues(bottom = 16.dp)) {
                    itemsIndexed(users) { index, user ->
                        OnlineUserRow(
                            user = user, rank = index + 1,
                            isModerator = moderatorIds.contains(user.id),
                            onClick = { onSelectUser(user) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnlineUserRow(user: OnlineUserItem, rank: Int, isModerator: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp)).background(Color(0xFF14161D))
            .border(1.dp, Color.White.copy(alpha = 0.02f), RoundedCornerShape(16.dp))
            .clickable { onClick() }.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // avatar com quadro do usuário (todos veem o mesmo frame equipado)
        Box(Modifier.size(44.dp)) {
            if (!user.frameId.isNullOrBlank()) {
                AvatarFrameArt(user.frameId, Modifier.size(48.dp), size = null)
            }
            Box(Modifier.size(44.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF9C27B0), Color(0xFFE040FB)))).padding(2.dp)) {
                Box(Modifier.fillMaxSize().clip(CircleShape).background(Color.Black).padding(2.dp)) {
                    AsyncImage(model = user.avatarUrl.ifEmpty { null }, contentDescription = user.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }
            Box(Modifier.align(Alignment.BottomEnd).size(14.dp).clip(CircleShape).background(Color(0xFF22C55E)).border(2.dp, Color(0xFF14161D), CircleShape))
        }
        Spacer(Modifier.width(12.dp))
        // rank/coroa
        Box(Modifier.width(24.dp), contentAlignment = Alignment.Center) {
            if (rank == 1) Text("👑", fontSize = 20.sp)
            else Text("$rank", color = Color(0xFF6B7280), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(12.dp))
        // avatar com anel gradiente roxo + dot verde
        Box {
            Box(Modifier.size(44.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFF9C27B0), Color(0xFFE040FB)))).padding(2.dp)) {
                Box(Modifier.fillMaxSize().clip(CircleShape).background(Color.Black).padding(2.dp)) {
                    AsyncImage(model = user.avatarUrl.ifEmpty { null }, contentDescription = user.name, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                }
            }
            Box(Modifier.align(Alignment.BottomEnd).size(14.dp).clip(CircleShape).background(Color(0xFF22C55E)).border(2.dp, Color(0xFF14161D), CircleShape))
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(user.name.ifEmpty { "Usuário" }, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                ConnectionQualityIndicator(user.quality)
                if (isModerator) {
                    Text(
                        "Adm", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Black,
                        modifier = Modifier.clip(RoundedCornerShape(4.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFF6366F1), Color(0xFF9333EA))))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (user.value > 0) {
                    Row(
                        Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF2B1F13))
                            .border(1.dp, Color(0xFFB45309).copy(alpha = 0.2f), RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💎", fontSize = 10.sp)
                        Spacer(Modifier.width(4.dp))
                        Text("${user.value}", color = Color(0xFFF59E0B), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
                Text(
                    "Lvl. ${user.level}",
                    color = Color(0xFF18181B), fontSize = 10.sp, fontWeight = FontWeight.Black,
                    modifier = Modifier.clip(RoundedCornerShape(50))
                        .background(Brush.verticalGradient(listOf(Color(0xFFE4E4E7), Color.White, Color(0xFFA1A1AA))))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}
