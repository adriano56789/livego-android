package com.livego.app.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.CloseIcon
import kotlin.math.cos
import kotlin.math.sin

data class RouletteItem(
    val id: String = "",
    val label: String = "",
    val icon: String = "🎁",
    val color: String = "#8b5cf6",
    val textColor: String = "#ffffff",
    val type: String = "action",
    val amount: Int = 0
)

private fun hexColor(hex: String, fallback: Color): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (e: Exception) { fallback }

// Réplica de components/RouletteModal.tsx — roleta âmbar/roxa com setores, ponteiro e botão GO.
@Composable
fun RouletteModal(
    isOpen: Boolean,
    items: List<RouletteItem> = emptyList(),
    canEdit: Boolean = false,
    isHost: Boolean = false,
    spinCost: Int = 0,
    isSpinning: Boolean = false,
    itemsLoaded: Boolean = true,
    onClose: () -> Unit = {},
    onSpin: () -> Unit = {},
    onSaveItem: (String) -> Unit = {},
    onUpdateItem: (String, String) -> Unit = { _, _ -> },
    onSaveCost: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    var editing by remember { mutableStateOf(false) }
    var newLabel by remember { mutableStateOf("") }
    var editingItemId by remember { mutableStateOf<String?>(null) }
    var editLabel by remember { mutableStateOf("") }
    var spinCostInput by remember { mutableStateOf("") }
    var editingCostInline by remember { mutableStateOf(false) }

    val displayItems = if (items.isNotEmpty()) items else if (itemsLoaded) listOf(
        RouletteItem(id = "p1", label = "Cadastrar", icon = "🎁", color = "#8b5cf6"),
        RouletteItem(id = "p2", label = "Dançar", icon = "💃", color = "#f59e0b", textColor = "#1f2937"),
        RouletteItem(id = "p3", label = "Música", icon = "🎵", color = "#7c3aed"),
        RouletteItem(id = "p4", label = "Cantar", icon = "🎤", color = "#06b6d4"),
        RouletteItem(id = "p5", label = "Conversar", icon = "🗣️", color = "#ef4444"),
        RouletteItem(id = "p6", label = "Surpresa", icon = "✨", color = "#10b981")
    ) else List(6) { RouletteItem(id = "l$it", icon = "🎲", color = "#374151", textColor = "#9ca3af") }

    val typedCost = spinCostInput.toIntOrNull()?.coerceAtLeast(0) ?: 0
    val displayCost = if (editingCostInline && spinCostInput.isNotEmpty()) typedCost else spinCost
    val sliceAngle = 360f / displayItems.size.coerceAtLeast(1)

    // rotação animada (design-only: gira 360+ aleatório quando isSpinning muda)
    var rotationDeg by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isSpinning) {
        if (isSpinning) {
            rotationDeg += 360f * 5 + (kotlin.random.Random.nextInt(0, 360))
        }
    }
    val animatedRotation by animateFloatAsState(rotationDeg, animationSpec = tween(3500, easing = CubicBezierEasing(0.15f, 0.85f, 0.20f, 1.00f)), label = "wheel")

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .width(280.dp)
                .heightIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // header
            if (!isSpinning) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.clip(RoundedCornerShape(50)).background(Color(0xFF6D28D9).copy(alpha = 0.6f)).border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.4f), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 4.dp)) {
                        Text("ROLETA", color = Color(0xFFFBBF24), fontSize = 12.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    }
                    Box(Modifier.size(36.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.1f)).border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape).clickable { onClose() }, contentAlignment = Alignment.Center) {
                        Text("✕", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.5f)).border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 6.dp)) {
                        Text("${items.size} itens", color = Color(0xFFD1D5DB), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    if (canEdit) {
                        Text(
                            if (editing) "Concluir" else "✏️ Editar",
                            color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp,
                            modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.1f)).border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(50)).clickable { editing = !editing }.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
                if (editing && canEdit) {
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        BasicTextField(
                            value = newLabel, onValueChange = { newLabel = it },
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.1f)).border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 8.dp),
                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp),
                            singleLine = true,
                            decorationBox = { inner -> Box { if (newLabel.isEmpty()) Text("Nome do novo item...", color = Color(0xFF9CA3AF), fontSize = 14.sp); inner() } }
                        )
                        Box(Modifier.clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(Color(0xFFFBBF24), Color(0xFFD97706)))).clickable(enabled = newLabel.isNotBlank()) { onSaveItem(newLabel); newLabel = "" }.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text("OK", color = Color(0xFF1F2937), fontSize = 14.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
                if (canEdit && !editing && items.isNotEmpty()) {
                    Text("💡 Toque num setor para editar o nome", color = Color(0xFF9CA3AF), fontSize = 10.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 4.dp))
                }
            }

            // roda
            Box(modifier = Modifier.size(240.dp).padding(top = 8.dp)) {
                // aro externo âmbar
                Box(Modifier.fillMaxSize().padding(12.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Color(0xFFD97706), Color(0xFFFCD34D), Color(0xFFB45309)))).border(2.dp, Color(0xFFFDE68A), CircleShape))
                // 12 luzes ao redor
                repeat(12) { i ->
                    val angle = Math.toRadians((i * 30).toDouble())
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .offset(x = (105 * cos(angle)).dp, y = (105 * sin(angle)).dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFDE68A))
                            .border(1.dp, Color(0xFFD97706), CircleShape)
                    )
                }
                // ponteiro
                Canvas(modifier = Modifier.align(Alignment.TopCenter).offset(y = (-12).dp).size(width = 24.dp, height = 29.dp)) {
                    val path = Path().apply {
                        moveTo(size.width / 2, size.height)
                        lineTo(size.width, 0f)
                        lineTo(0f, 0f)
                        close()
                    }
                    drawPath(path, Color(0xFFFBBF24))
                }
                // disco giratório
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(217.dp)
                        .clip(CircleShape)
                        .border(4.dp, Color(0xFFFCD34D), CircleShape)
                        .rotate(animatedRotation)
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        drawWheel(displayItems, sliceAngle)
                    }
                    // rótulos dos setores (não giram com Canvas — posicionados por ângulo)
                    displayItems.forEachIndexed { index, item ->
                        val midAngle = index * sliceAngle + sliceAngle / 2
                        val rad = Math.toRadians(midAngle.toDouble())
                        val radiusDp = 76.dp // ~35% de 217dp, igual ao web
                        Box(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .offset(
                                    x = (radiusDp.value * cos(rad)).dp,
                                    y = (radiusDp.value * sin(rad)).dp
                                )
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(item.icon, fontSize = 18.sp)
                                Text(
                                    item.label.take(12),
                                    color = hexColor(item.textColor, Color.White),
                                    fontSize = 9.sp, fontWeight = FontWeight.Black,
                                    textAlign = TextAlign.Center, maxLines = 2
                                )
                            }
                        }
                    }
                }
                // botão GO central
                if (!isSpinning) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFFFCD34D), Color(0xFFF59E0B), Color(0xFFB45309))))
                            .border(2.dp, Color(0xFFFDE68A), CircleShape)
                            .clickable { onSpin() },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("IR", color = Color(0xFF4C1D95), fontSize = 18.sp, fontWeight = FontWeight.Black)
                            if (displayCost > 0) {
                                Box(Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.6f)).border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.5f), RoundedCornerShape(50)).padding(horizontal = 6.dp, vertical = 1.dp)) {
                                    Text("${displayCost} 💎", color = Color(0xFFFBBF24), fontSize = 7.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }
            }

            // painel de edição do setor
            if (!isSpinning && editingItemId != null) {
                Spacer(Modifier.height(8.dp))
                Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.Black.copy(alpha = 0.6f)).border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.4f), RoundedCornerShape(16.dp)).padding(12.dp)) {
                    Text("✏️ Editando setor", color = Color(0xFFFBBF24), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        BasicTextField(
                            value = editLabel, onValueChange = { editLabel = it },
                            modifier = Modifier.weight(1f).clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.1f)).border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(50)).padding(horizontal = 12.dp, vertical = 8.dp),
                            textStyle = TextStyle(color = Color.White, fontSize = 14.sp), singleLine = true
                        )
                        Box(Modifier.clip(RoundedCornerShape(50)).background(Brush.horizontalGradient(listOf(Color(0xFFFBBF24), Color(0xFFD97706)))).clickable { editingItemId?.let { id -> onUpdateItem(id, editLabel) }; editingItemId = null }.padding(horizontal = 16.dp, vertical = 8.dp)) {
                            Text("Salvar", color = Color(0xFF1F2937), fontSize = 14.sp, fontWeight = FontWeight.Black)
                        }
                        Box(Modifier.clip(RoundedCornerShape(50)).background(Color.White.copy(alpha = 0.1f)).clickable { editingItemId = null; editLabel = "" }.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text("Cancelar", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // barra inferior
            if (!isSpinning) {
                Spacer(Modifier.height(12.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        Modifier.clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF6D28D9), Color(0xFF4C1D95))))
                            .border(1.dp, Color(0xFFFBBF24).copy(alpha = 0.5f), RoundedCornerShape(50))
                            .clickable(enabled = canEdit) { spinCostInput = spinCost.toString(); editingCostInline = true }
                            .padding(horizontal = 20.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (canEdit && editingCostInline) {
                            BasicTextField(
                                value = spinCostInput, onValueChange = { spinCostInput = it.filter { c -> c.isDigit() } },
                                modifier = Modifier.width(80.dp),
                                textStyle = TextStyle(color = Color(0xFFFBBF24), fontSize = 13.sp, fontWeight = FontWeight.Black, textAlign = TextAlign.Center), singleLine = true
                            )
                        } else {
                            Text(
                                "${displayCost} 💎 DIAMANTES PRA RODAR",
                                color = Color(0xFFFBBF24), fontSize = 13.sp, fontWeight = FontWeight.Black
                            )
                        }
                    }
                    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(50)).background(Color(0xFF451A03).copy(alpha = 0.4f)).border(1.dp, Color(0xFFF59E0B).copy(alpha = 0.3f), RoundedCornerShape(50)).padding(horizontal = 16.dp, vertical = 8.dp)) {
                        Text(
                            if (isHost) "Cada rodada custa ${displayCost}💎 (definido por você). Você pode girar para testar." else "Custa ${displayCost}💎 para girar",
                            color = Color(0xFFFDE68A), fontSize = 11.sp, textAlign = TextAlign.Center
                        )
                    }
                    Box(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(50))
                            .background(Brush.horizontalGradient(listOf(Color(0xFFFBBF24), Color(0xFFF59E0B), Color(0xFFD97706))))
                            .clickable(enabled = !isSpinning) { onSpin() }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(if (isSpinning) "Girando..." else "GIRAR ROLETA", color = Color(0xFF4C1D95), fontSize = 16.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawWheel(items: List<RouletteItem>, sliceAngle: Float) {
    val center = Offset(size.width / 2, size.height / 2)
    val radius = size.width / 2
    val sweep = sliceAngle
    items.forEachIndexed { index, item ->
        val startAngle = index * sliceAngle
        val path = Path().apply {
            moveTo(center.x, center.y)
            arcTo(
                rect = androidx.compose.ui.geometry.Rect(center - Offset(radius, radius), center + Offset(radius, radius)),
                startAngleDegrees = startAngle,
                sweepAngleDegrees = sweep,
                forceMoveTo = false
            )
            close()
        }
        drawPath(path, hexColor(item.color, Color(0xFF8B5CF6)))
        // borda do setor
        drawArc(
            color = Color(0xFFFDE047),
            startAngle = startAngle,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = center - Offset(radius, radius),
            size = Size(radius * 2, radius * 2),
            style = Stroke(width = 1.5f * density)
        )
    }
}
