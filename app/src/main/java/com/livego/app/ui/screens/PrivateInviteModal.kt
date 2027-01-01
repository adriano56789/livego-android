package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.CloseIcon
import com.livego.app.ui.screens.icons.GiftIcon
import com.livego.app.ui.screens.icons.PlusIcon
import androidx.compose.ui.graphics.Brush

data class PrivateInviteUser(
    val id: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val topGiftName: String = "",
    val topGiftQuantity: Int = 1,
    val otherGiftsCount: Int = 0,
    val isFollowed: Boolean = false,
    val inviteState: String = "idle" // idle|invited|inviting
)

// Réplica de components/PrivateInviteModal.tsx — sheet branco "Convidar espectadores".
@Composable
fun PrivateInviteModal(
    isOpen: Boolean,
    users: List<PrivateInviteUser> = emptyList(),
    isLoading: Boolean = false,
    isFollowingAll: Boolean = false,
    isInvitingAll: Boolean = false,
    hasUnfollowedUsers: Boolean = false,
    onClose: () -> Unit = {},
    onFollowAll: () -> Unit = {},
    onInviteAll: () -> Unit = {},
    onFollowUser: (PrivateInviteUser) -> Unit = {},
    onInvite: (PrivateInviteUser) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    Box(modifier = modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.25f)).clickable { onClose() })
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Color.White)
                .shadow(24.dp)
        ) {
            // header
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onClose() }.padding(4.dp)) {
                    CloseIcon(modifier = Modifier.size(20.dp), tint = Color(0xFF1F2937))
                }
                Text(trRaw("Convidar"), color = Color(0xFF111827), fontSize = 16.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
                Spacer(Modifier.align(Alignment.CenterEnd).size(20.dp))
            }
            // botões seguir/invitar todos
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFF6D28D9).copy(alpha = if (isFollowingAll || !hasUnfollowedUsers) 0.4f else 1f))
                        .clickable(enabled = !isFollowingAll && hasUnfollowedUsers) { onFollowAll() }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (isFollowingAll) trRaw("Seguindo...") else trRaw("Seguir todos"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                if (isInvitingAll || users.isEmpty())
                                    listOf(Color(0xFFE11D48).copy(alpha = 0.4f), Color(0xFFF43F5E).copy(alpha = 0.4f))
                                else listOf(Color(0xFFE11D48), Color(0xFFF43F5E))
                            )
                        )
                        .clickable(enabled = !isInvitingAll && users.isNotEmpty()) { onInviteAll() }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (isInvitingAll) trRaw("Convidando...") else trRaw("Convidar todos"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }
            // lista
            if (isLoading) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { LoadingSpinner() }
            } else if (users.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(users) { user ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFFF9FAFB))
                                .border(1.dp, Color(0xFFF3F4F6), RoundedCornerShape(16.dp))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                Box {
                                    AsyncImage(
                                        model = user.avatarUrl.ifEmpty { "https://ui-avatars.com/api/?name=${user.name}&background=random" },
                                        contentDescription = user.name,
                                        modifier = Modifier.size(44.dp).clip(CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF22C55E))
                                            .border(2.dp, Color.White, CircleShape)
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(user.name, color = Color(0xFF111827), fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Row(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(Color(0xFFFFFBEB))
                                                .border(1.dp, Color(0xFFFDE68A), CircleShape)
                                                .padding(horizontal = 8.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text("🌭", fontSize = 10.sp)
                                            Spacer(Modifier.width(4.dp))
                                            Text(trRaw("x${user.topGiftQuantity}"), color = Color(0xFFB45309), fontSize = 10.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                        if (user.otherGiftsCount > 0) {
                                            Spacer(Modifier.width(8.dp))
                                            Text(trRaw("+${user.otherGiftsCount} outros"), color = Color(0xFF6B7280), fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            if (!user.isFollowed) {
                                Box(modifier = Modifier.clickable { onFollowUser(user) }.padding(4.dp)) {
                                    PlusIcon(modifier = Modifier.size(20.dp), tint = Color(0xFF8B5CF6))
                                }
                                Spacer(Modifier.width(8.dp))
                            }
                            val invited = user.inviteState == "invited"
                            val inviting = user.inviteState == "inviting"
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (invited || inviting) Color(0xFFF3F4F6) else Color(0xFFEC4899))
                                    .clickable(enabled = !invited && !inviting) { onInvite(user) }
                                    .padding(horizontal = 20.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    when { invited -> trRaw("Convidado"); inviting -> "..."; else -> trRaw("Convidar") },
                                    color = if (invited || inviting) Color(0xFF9CA3AF) else Color.White,
                                    fontSize = 14.sp, fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                Column(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier.size(56.dp).clip(CircleShape).background(Color(0xFFF3F4F6)),
                        contentAlignment = Alignment.Center
                    ) {
                        GiftIcon(modifier = Modifier.size(28.dp), tint = Color(0xFF9CA3AF))
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(trRaw("Nenhum espectador elegível"), color = Color(0xFF4B5563), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(trRaw("Apenas usuários que já interagiram na live podem ser convidados."), color = Color(0xFF9CA3AF), fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
                }
            }
            // footer
            Box(Modifier.fillMaxWidth().background(Color(0xFFF9FAFB)).padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
                Text(trRaw("LUMINA STREAM DESIGN SYSTEM"), color = Color(0xFFD1D5DB), fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            }
        }
    }
}
