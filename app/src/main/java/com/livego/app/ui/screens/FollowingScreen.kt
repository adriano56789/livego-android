package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.FriendRequestListIcon

// Réplica de components/FansScreen.tsx / FollowingScreen.tsx — lista de usuários (fans ou seguindo).
@Composable
fun UserListScreen(
    title: String = trRaw("Fans"),
    users: List<WebListedUser> = emptyList(),
    emptyText: String = trRaw("Nenhum usuário ainda."),
    isLoading: Boolean = false,
    onBack: () -> Unit = {},
    onSelect: (WebListedUser) -> Unit = {},
    onUnfollow: ((WebListedUser) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onBack() }) {
                BackIcon(modifier = Modifier.size(24.dp))
            }
            Text(title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }
        when {
            isLoading -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) { LoadingSpinner() }
            users.isEmpty() -> Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    FriendRequestListIcon(modifier = Modifier.size(48.dp), tint = Color(0xFF6B7280))
                    Text(emptyText, color = Color(0xFF6B7280), fontSize = 14.sp, modifier = Modifier.padding(top = 12.dp))
                }
            }
            else -> LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                items(users) { u ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1C1C1E)).clickable { onSelect(u) }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(model = u.avatarUrl, contentDescription = u.name,
                            modifier = Modifier.size(44.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(u.name, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(u.subtitle, color = Color(0xFF9CA3AF), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        if (onUnfollow != null) {
                            Box(Modifier.clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.1f)).clickable { onUnfollow(u) }.padding(horizontal = 14.dp, vertical = 6.dp)) {
                                Text(trRaw("Remover"), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FollowingScreen(users: List<WebListedUser> = emptyList(), isLoading: Boolean = false, onBack: () -> Unit = {}, onSelect: (WebListedUser) -> Unit = {}, onUnfollow: ((WebListedUser) -> Unit)? = null, modifier: Modifier = Modifier) =
    UserListScreen(trRaw("Seguindo"), users, trRaw("Você não está seguindo ninguém."), isLoading, onBack, onSelect, onUnfollow, modifier)

data class WebListedUser(val id: String = "", val name: String = "", val subtitle: String = "", val avatarUrl: String = "")
