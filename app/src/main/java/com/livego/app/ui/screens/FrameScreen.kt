package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.CheckIcon

// Réplica de components/FrameScreen.tsx — grade de molduras para avatar.
@Composable
fun FrameScreen(
    frames: List<WebFrame> = emptyList(),
    selectedFrameId: String = "",
    onBack: () -> Unit = {},
    onSelect: (WebFrame) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp)) {
            Box(modifier = Modifier.align(Alignment.CenterStart).clickable { onBack() }) {
                BackIcon(modifier = Modifier.size(24.dp))
            }
            Text(trRaw("Molduras"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.Center))
        }
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            frames.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    row.forEach { frame ->
                        val selected = frame.id == selectedFrameId
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF1C1C1E))
                                .border(if (selected) 2.dp else 1.dp, if (selected) Color(0xFF911EFF) else Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                                .clickable { onSelect(frame) }
                                .padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(modifier = Modifier.size(64.dp), contentAlignment = Alignment.Center) {
                                AsyncImage(model = frame.imageUrl, contentDescription = frame.name,
                                    modifier = Modifier.size(56.dp).clip(androidx.compose.foundation.shape.CircleShape),
                                    contentScale = ContentScale.Crop)
                                if (frame.frameUrl.isNotEmpty()) {
                                    AsyncImage(model = frame.frameUrl, contentDescription = null,
                                        modifier = Modifier.size(64.dp))
                                }
                                if (selected) {
                                    Box(Modifier.align(Alignment.TopEnd).size(18.dp).clip(androidx.compose.foundation.shape.CircleShape).background(Color(0xFF911EFF)), contentAlignment = Alignment.Center) {
                                        CheckIcon(modifier = Modifier.size(10.dp), tint = Color.White)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Text(frame.name, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium, maxLines = 1)
                            Text("${frame.price} 💎", color = Color(0xFFF59E0B), fontSize = 11.sp)
                        }
                    }
                    repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                }
            }
        }
    }
}

data class WebFrame(val id: String = "", val name: String = "", val imageUrl: String = "", val frameUrl: String = "", val price: Int = 0)
