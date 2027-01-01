package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.MessageIcon

enum class WebNavTab { MAIN, VIDEO, MESSAGES, PROFILE }

// Réplica de components/FooterNav.tsx — navegação inferior com botão central AO VIVO.
@Composable
fun FooterNav(
    activeTab: WebNavTab = WebNavTab.MAIN,
    avatarUrl: String = "",
    userInitial: String = "U",
    unreadCount: Int = 0,
    onOpenGoLive: () -> Unit = {},
    onNavigate: (WebNavTab) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // pulso "AO VIVO" — animação contínua
    val infinite = rememberInfiniteTransition(label = "live")
    val dotScale by infinite.animateFloat(1f, 1.6f, infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "d")
    val haloScale by infinite.animateFloat(0.6f, 1f, infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "h")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(Color(0xFF121218).copy(alpha = 0.95f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.Bottom
        ) {
            // AO VIVO (home)
            NavTab(
                icon = { HomeOutlineIcon(active = activeTab == WebNavTab.MAIN) },
                label = null,
                active = activeTab == WebNavTab.MAIN,
                onClick = { onNavigate(WebNavTab.MAIN) },
                modifier = Modifier.weight(1f)
            )
            // VÍDEO
            NavTab(
                icon = { VideoOutlineIcon(active = activeTab == WebNavTab.VIDEO) },
                label = trRaw("VÍDEO"),
                active = activeTab == WebNavTab.VIDEO,
                onClick = { onNavigate(WebNavTab.VIDEO) },
                modifier = Modifier.weight(1f)
            )
            // GO LIVE central
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    trRaw("AO VIVO"),
                    color = Color.Transparent,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.4.sp,
                    style = androidx.compose.ui.text.TextStyle(
                        brush = Brush.horizontalGradient(listOf(Color(0xFFF87171), Color(0xFFFDA4AF), Color(0xFFF87171)))
                    )
                )
                Box(
                    modifier = Modifier
                        .offset(y = (-8).dp)
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(listOf(Color(0xFF9C27B0), Color(0xFFE040FB))))
                        .clickable { onOpenGoLive() },
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.foundation.Canvas(Modifier.size(24.dp)) {
                        val p = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width * 0.33f, size.height * 0.2f)
                            lineTo(size.width * 0.85f, size.height * 0.5f)
                            lineTo(size.width * 0.33f, size.height * 0.8f)
                            close()
                        }
                        drawPath(p, color = Color.White)
                    }
                }
                // bolinha pulsante
                Box(modifier = Modifier.height(10.dp).offset(y = (-14).dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size((28 * haloScale).dp).clip(CircleShape).background(Color(0xFFEF4444).copy(alpha = 0.3f)))
                    Box(Modifier.size((7 * dotScale).dp).clip(CircleShape).background(Color(0xFFEF4444).copy(alpha = 0.75f)))
                }
            }
            // CHAT
            NavTab(
                icon = {
                    Box {
                        MessageIcon(modifier = Modifier.size(24.dp), tint = if (activeTab == WebNavTab.MESSAGES) Color.White else Color(0xFF9CA3AF))
                        if (unreadCount > 0) {
                            Box(
                                Modifier
                                    .align(Alignment.TopEnd)
                                    .offset(x = 6.dp, y = (-2).dp)
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFEF4444))
                                    .border(1.dp, Color.Black, CircleShape)
                            )
                        }
                    }
                },
                label = trRaw("CHAT"),
                active = activeTab == WebNavTab.MESSAGES,
                onClick = { onNavigate(WebNavTab.MESSAGES) },
                modifier = Modifier.weight(1f)
            )
            // PERFIL
            NavTab(
                icon = {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .border(1.dp, if (activeTab == WebNavTab.PROFILE) Color.White else Color(0xFF6B7280), CircleShape)
                            .padding(1.dp)
                            .clip(CircleShape)
                    ) {
                        if (avatarUrl.isNotEmpty()) {
                            AsyncImage(avatarUrl, "profile", Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
                        } else {
                            Box(Modifier.fillMaxSize().clip(CircleShape).background(Color(0xFF4B5563)), contentAlignment = Alignment.Center) {
                                Text(userInitial.take(1).uppercase(), color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                },
                label = trRaw("PERFIL"),
                active = activeTab == WebNavTab.PROFILE,
                onClick = { onNavigate(WebNavTab.PROFILE) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun NavTab(
    icon: @Composable () -> Unit,
    label: String?,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.clickable { onClick() }.padding(bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        icon()
        if (label != null) {
            Spacer(Modifier.height(2.dp))
            Text(label, color = if (active) Color.White else Color(0xFF9CA3AF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        } else {
            // espaçador invisível p/ alinhar (como no web)
            Text(".", color = Color.Transparent, fontSize = 10.sp)
        }
    }
}

@Composable
private fun HomeOutlineIcon(active: Boolean) {
    val color = if (active) Color.White else Color(0xFF9CA3AF)
    androidx.compose.foundation.Canvas(Modifier.size(24.dp)) {
        val s = size.width / 24f
        scale(s, s, pivot = Offset.Zero) {
            val stroke = Stroke(width = 1.8f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
            // casa: M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z + polyline 9 22 9 12 15 12 15 22
            val p1 = androidx.compose.ui.graphics.Path().apply {
                moveTo(3f, 9f); lineTo(12f, 2f); lineTo(21f, 9f); lineTo(21f, 20f)
                lineTo(19f, 22f); lineTo(5f, 22f)
                lineTo(3f, 20f); close()
            }
            drawPath(p1, color = color, style = stroke)
            drawLine(color, Offset(9f, 22f), Offset(9f, 12f), strokeWidth = 1.8f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(color, Offset(9f, 12f), Offset(15f, 12f), strokeWidth = 1.8f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
            drawLine(color, Offset(15f, 12f), Offset(15f, 22f), strokeWidth = 1.8f, cap = androidx.compose.ui.graphics.StrokeCap.Round)
        }
    }
}

@Composable
private fun VideoOutlineIcon(active: Boolean) {
    val color = if (active) Color.White else Color(0xFF9CA3AF)
    androidx.compose.foundation.Canvas(Modifier.size(24.dp)) {
        val s = size.width / 24f
        scale(s, s, pivot = Offset.Zero) {
            val stroke = Stroke(width = 1.8f, cap = androidx.compose.ui.graphics.StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round)
            // play triangle M23 7l-7 5 7 5V7z
            val tri = androidx.compose.ui.graphics.Path().apply {
                moveTo(23f, 7f); lineTo(16f, 12f); lineTo(23f, 17f); close()
            }
            drawPath(tri, color = color, style = stroke)
            // rect x1 y5 w15 h14 rx2
            drawRoundRect(color = color, topLeft = Offset(1f, 5f), size = Size(15f, 14f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(2f), style = stroke)
        }
    }
}
