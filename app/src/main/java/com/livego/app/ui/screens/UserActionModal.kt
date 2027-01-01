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
import androidx.compose.runtime.Composable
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

data class UserActionUser(
    val id: String = "",
    val name: String = "",
    val avatarUrl: String = "",
    val level: Int = 1,
    val followers: Int = 0,
    val role: String = "", // host|moderator|admin|user
    val badges: List<String> = emptyList(),
    val isOwner: Boolean = false,
    val isAdmin: Boolean = false,
    val canModerate: Boolean = false
)

// Réplica de components/UserActionModal.tsx — painel flutuante 240dp sobre a live.
@Composable
fun UserActionModal(
    user: UserActionUser?,
    viewerCanModerate: Boolean = false,
    isPkBattle: Boolean = false,
    onDismiss: () -> Unit = {},
    onViewProfile: () -> Unit = {},
    onMention: () -> Unit = {},
    onMakeAdmin: () -> Unit = {},
    onMute: () -> Unit = {},
    onKick: () -> Unit = {},
    onBlock: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (user == null) return
    Box(modifier = modifier.fillMaxSize().clickable { onDismiss() }) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .width(240.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color(0xFF1C1C1E).copy(alpha = 0.9f))
                .border(1.dp, Color.White.copy(alpha = 0.04f), RoundedCornerShape(20.dp))
                .verticalScroll(rememberScrollState())
                .clickable(enabled = false) {}
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // avatar com anel roxo
            Box(modifier = Modifier.size(64.dp)) {
                Box(
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                        .border(3.dp, Color(0xFF9333EA).copy(alpha = 0.8f), CircleShape)
                )
                AsyncImage(
                    model = user.avatarUrl, contentDescription = user.name,
                    modifier = Modifier.size(56.dp).clip(CircleShape).align(Alignment.Center).background(Color.Black).padding(1.dp).clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(user.name, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("@${user.id}", color = Color(0xFF71717A), fontSize = 10.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(8.dp))
            // stats
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(trRaw("Nível"), color = Color(0xFFA1A1AA), fontSize = 10.sp)
                    Text("${user.level}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(trRaw("Seguidores"), color = Color(0xFFA1A1AA), fontSize = 10.sp)
                    Text("${user.followers}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(trRaw("Função"), color = Color(0xFFA1A1AA), fontSize = 10.sp)
                    Text(user.role.ifEmpty { trRaw("Usuário") }, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
            if (user.badges.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    user.badges.take(4).forEach { badge ->
                        Text(badge, color = Color(0xFF34D399), fontSize = 9.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(Color(0xFF34D399).copy(alpha = 0.15f)).padding(horizontal = 4.dp, vertical = 2.dp))
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            // grid de ações
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ActionTile(trRaw("Ver perfil"), Modifier.weight(1f), onViewProfile)
                    ActionTile(trRaw("Mencionar"), Modifier.weight(1f), onMention)
                }
                if (viewerCanModerate && !user.isOwner) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ActionTile(trRaw("Tornar admin"), Modifier.weight(1f), onMakeAdmin)
                        ActionTile(trRaw("Silenciar"), Modifier.weight(1f), onMute)
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFEF4444).copy(alpha = 0.15f))
                            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                            .clickable { onKick() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (isPkBattle) trRaw("Sair da batalha") else trRaw("Expulsar"), color = Color(0xFFF87171), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.05f))
                            .clickable { onBlock() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(trRaw("Bloquear"), color = Color(0xFFA1A1AA), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.ActionTile(label: String, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .height(64.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(1.dp, Color.White.copy(alpha = 0.01f), RoundedCornerShape(12.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color(0xFFE4E4E7), fontSize = 11.sp, fontWeight = FontWeight.Medium)
    }
}
