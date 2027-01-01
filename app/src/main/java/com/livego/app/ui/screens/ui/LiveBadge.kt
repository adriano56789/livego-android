package com.livego.app.ui.screens.ui

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.LiveIndicatorIcon

/** Réplica de components/ui/LiveBadge.tsx — badge "AO VIVO" unificado para todo o app. */
@Composable
fun LiveBadge(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    label: String? = null,
    showLabel: Boolean = true,
    color: Color = Color(0xFFFF3B56),
    asSpan: Boolean = false,
) {
    val displayLabel = label ?: trRaw("AO VIVO")
    val clickable = onClick != null && !asSpan
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color)
            .then(if (clickable && onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        LiveIndicatorIcon(Modifier.size(12.dp), tint = Color.White)
        if (showLabel && displayLabel.isNotEmpty()) {
            Text(
                displayLabel,
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1
            )
        }
    }
}
