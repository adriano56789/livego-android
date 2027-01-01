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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.BrazilFlagIcon
import com.livego.app.ui.screens.icons.FemaleIcon
import com.livego.app.ui.screens.icons.MaleIcon
import com.livego.app.ui.screens.icons.RankIcon
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Réplica de components/FriendRequestsScreen.tsx — pedidos de amizade recebidos.
data class FriendRequestUser(
    val id: String,
    val name: String,
    val avatarUrl: String = "",
    val age: Int? = null,
    val gender: String? = null,
    val level: Int = 1,
    val requestDate: Long? = null
)

@Composable
fun FriendRequestsScreen(
    users: List<FriendRequestUser> = emptyList(),
    onBack: () -> Unit = {},
    onViewProfile: (FriendRequestUser) -> Unit = {},
    onFollowUser: (FriendRequestUser) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color(0xFF111111))) {
        // header
        Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            BackIcon(modifier = Modifier.align(Alignment.CenterStart).size(24.dp).clickable { onBack() })
            Text(trRaw("Pedido de amizade"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                modifier = Modifier.align(Alignment.Center))
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF1F2937)))

        Box(modifier = Modifier.fillMaxSize()) {
            if (users.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(trRaw("Nenhum pedido de amizade recebido."), color = Color(0xFF6B7280), fontSize = 14.sp)
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(users, key = { it.id }) { user ->
                        FriendRequestRow(user, onViewProfile, onFollowUser)
                    }
                }
            }
        }
    }
}

@Composable
private fun FriendRequestRow(user: FriendRequestUser, onViewProfile: (FriendRequestUser) -> Unit, onFollow: (FriendRequestUser) -> Unit) {
    val dateStr = user.requestDate?.let {
        SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(it))
    } ?: ""
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onViewProfile(user) }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box {
                AsyncImage(
                    model = user.avatarUrl, contentDescription = user.name,
                    modifier = Modifier.size(56.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
                BrazilFlagIcon(modifier = Modifier.align(Alignment.BottomEnd).offset(x = 4.dp, y = 4.dp).size(20.dp).clip(CircleShape))
            }
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(user.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (user.age != null && user.gender != null) {
                        AgeBadge(user.gender, user.age)
                    }
                    FriendLevelBadge(user.level)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            if (dateStr.isNotEmpty()) Text(dateStr, color = Color(0xFF6B7280), fontSize = 14.sp)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(Color(0xFF374151))
                    .clickable { onFollow(user) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Text(trRaw("Seguir"), color = Color(0xFFD1D5DB), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun AgeBadge(gender: String, age: Int) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(if (gender == "male") Color(0xFF3B82F6) else Color(0xFFEC4899))
            .padding(horizontal = 8.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        if (gender == "male") MaleIcon(modifier = Modifier.size(12.dp), tint = Color.White)
        else FemaleIcon(modifier = Modifier.size(12.dp), tint = Color.White)
        Text(age.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

// LevelBadge compacto do FriendRequestsScreen (diferente do PremiumLevelBadge: tem RankIcon e gradientes próprios)
@Composable
private fun FriendLevelBadge(level: Int) {
    val colors = when {
        level >= 41 -> LevelColors(Color(0xFFFFE4E6), Color(0xFFF43F5E), Color(0xFF9F1239), Color.White, Color(0xFFFCA5A5))
        level >= 21 -> LevelColors(Color(0xFFFFFBEB), Color(0xFFF59E0B), Color(0xFF78350F), Color.White, Color(0xFFFDE047))
        level >= 11 -> LevelColors(Color(0xFFFFEDD5), Color(0xFFD97706), Color(0xFF7C2D12), Color.White, Color(0xFFFED7AA))
        else -> LevelColors(Color(0xFFF3F4F6), Color(0xFFE5E7EB), Color(0xFFD1D5DB), Color(0xFF374151), Color(0xFF9CA3AF))
    }
    Row(
        modifier = Modifier
            .height(16.dp)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(colors.c1, colors.c2, colors.c3)))
            .border(1.dp, colors.border, CircleShape)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        RankIcon(modifier = Modifier.size(8.dp), tint = if (level >= 11) Color.White else Color(0xFF64748B))
        Text(trRaw("Lvl. $level"), color = colors.text, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
    }
}

private data class LevelColors(val c1: Color, val c2: Color, val c3: Color, val text: Color, val border: Color)
