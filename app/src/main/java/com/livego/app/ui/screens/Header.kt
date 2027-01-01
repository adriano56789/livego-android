package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.GlobeIcon
import com.livego.app.ui.screens.icons.SearchIcon

// Réplica de components/Header.tsx — header glass com logo Livenza, sino, bandeira e busca.
@Composable
fun Header(
    unreadCount: Int = 0,
    currentCountry: String? = null,
    onOpenReminderModal: () -> Unit = {},
    onOpenRegionModal: () -> Unit = {},
    onOpenSearch: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var flagError by remember { mutableStateOf(false) }
    val hasCountry = !currentCountry.isNullOrEmpty() && currentCountry != "global" && currentCountry != "ICON_GLOBE" && !flagError

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .background(Color(0xFF121218).copy(alpha = 0.8f))
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(trRaw("Livenza"), color = Color(0xFFECD199), fontSize = 26.sp, fontWeight = FontWeight.Bold)

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            // sino com badge
            Box(modifier = Modifier.clickable { onOpenReminderModal() }) {
                // sino outline — path exato do SVG do web
                androidx.compose.foundation.Canvas(Modifier.size(24.dp)) {
                    val s = size.width / 24f
                    val stroke = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.75f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
                    scale(s, s, pivot = androidx.compose.ui.geometry.Offset.Zero) {
                        val bell = androidx.compose.ui.graphics.Path().apply {
                            moveTo(18f, 8f)
                            cubicTo(18f, 4f, 15f, 2f, 12f, 2f)
                            cubicTo(9f, 2f, 6f, 4f, 6f, 8f)
                            cubicTo(6f, 11f, 4f, 14f, 3f, 17f)
                            lineTo(21f, 17f)
                            cubicTo(20f, 14f, 18f, 11f, 18f, 8f)
                            close()
                        }
                        drawPath(bell, color = Color.White.copy(alpha = 0.9f), style = stroke)
                        val clapper = androidx.compose.ui.graphics.Path().apply {
                            moveTo(13.73f, 21f)
                            cubicTo(13.73f, 22.6f, 10.27f, 22.6f, 10.27f, 21f)
                        }
                        drawPath(clapper, color = Color.White.copy(alpha = 0.9f), style = stroke)
                    }
                }
                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = 6.dp, y = (-4).dp)
                            .size(16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFE1593C)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (unreadCount > 9) "9+" else unreadCount.toString(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // bandeira / globo
            Box(modifier = Modifier.clickable { onOpenRegionModal() }) {
                if (hasCountry && currentCountry != null) {
                    AsyncImage(
                        model = "https://flagcdn.com/w40/${currentCountry.lowercase()}.png",
                        contentDescription = currentCountry.uppercase(),
                        modifier = Modifier.size(24.dp).clip(RoundedCornerShape(2.dp)),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    GlobeIcon(modifier = Modifier.size(24.dp), tint = Color.White.copy(alpha = 0.9f))
                }
            }

            // busca
            Box(modifier = Modifier.clickable { onOpenSearch() }) {
                SearchIcon(modifier = Modifier.size(20.dp), tint = Color.White.copy(alpha = 0.9f))
            }
        }
    }
}
