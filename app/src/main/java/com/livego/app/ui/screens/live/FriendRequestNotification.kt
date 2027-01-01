package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.UserIcon

/** Réplica de components/live/FriendRequestNotification.tsx — só design. */
@Composable
fun FriendRequestNotification(
    followerName: String = "",
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xFF9333EA).copy(alpha = 0.3f))
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UserIcon(Modifier.size(14.dp), tint = Color(0xFFD8B4FE))
        Spacer(Modifier.width(6.dp))
        Text(trRaw("Novo pedido de amizade: $followerName"), color = Color(0xFFE5E7EB), fontSize = 9.sp)
    }
}
