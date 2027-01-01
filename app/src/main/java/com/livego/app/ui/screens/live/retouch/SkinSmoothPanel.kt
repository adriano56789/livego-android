package com.livego.app.ui.screens.live.retouch

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Réplica de components/live/retouch/SkinSmoothPanel.tsx — painel de embelezamento. */
@Composable
fun SkinSmoothPanel(
    activeTab: String = "beleza",
    subPanel: String = "none",
    selectedPreset: String? = "realista",
    selectedBelezaTool: String = "suavizar-pele",
    belezaLevels: Map<String, Int> = emptyMap(),
    selectedFilter: String = "nenhum",
    selectedMakeupSubCat: String = "maquiagem-leve",
    selectedMakeupOptionId: String = "nenhum",
    selectedModelo: String = "nenhum",
    selectedCorpoTool: String = "nenhum",
    corpoLevels: Map<String, Int> = emptyMap(),
    selectedFormatoTool: String = "nenhum",
    formatoLevels: Map<String, Int> = emptyMap(),
    currentModelImageUrl: String = "",
    onSelectTab: (String) -> Unit = {},
    onChangeSubPanel: (String) -> Unit = {},
    onSelectPreset: (String) -> Unit = {},
    onSelectBelezaTool: (String) -> Unit = {},
    onSelectFilter: (String) -> Unit = {},
    onSelectMakeupSubCat: (String) -> Unit = {},
    onSelectMakeupOption: (String) -> Unit = {},
    onSelectModelo: (String) -> Unit = {},
    onSelectCorpoTool: (String) -> Unit = {},
    onSelectFormatoTool: (String) -> Unit = {},
    onRevertAll: () -> Unit = {},
    onCloseClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val visibleTabs = TABS.filter { it.first != "efeitos" }
    val makeupOptions = MAKEUP_OPTIONS[selectedMakeupSubCat] ?: MAKEUP_OPTIONS["maquiagem-leve"]!!

    Column(
        modifier
            .fillMaxWidth()
            .background(
                Brush.radialGradient(
                    listOf(Color(0xFF584939), Color(0xFF3A3127), Color(0xFF211F17), Color(0xFF4A3F31)),
                    center = Offset(0.18f, 0.24f), radius = 1200f
                )
            )
    ) {
        // ── TOP BAR ──
        if (subPanel != "none") {
            Row(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clickable { onChangeSubPanel("none") }, contentAlignment = Alignment.Center) {
                    RetouchIcon.Back(Modifier.size(22.dp), tint = Color.White.copy(alpha = 0.85f))
                }
                Text(
                    if (subPanel == "suavizar-pele") trRaw("Suavizar pele") else trRaw("Maquiagem leve"),
                    color = Color.White, fontSize = 19.sp, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f), textAlign = TextAlign.Center
                )
                Box(Modifier.size(44.dp).clickable { onCloseClick() }, contentAlignment = Alignment.Center) {
                    RetouchIcon.CloseDock(Modifier.size(20.dp), tint = Color.White.copy(alpha = 0.85f))
                }
            }
        } else {
            Row(Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.SpaceBetween) {
                    visibleTabs.forEach { (id, label) ->
                        Text(
                            label,
                            color = if (activeTab == id) Color.White else Color(0xFFB5B0AA),
                            fontSize = 16.sp,
                            fontWeight = if (activeTab == id) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier.clickable { onSelectTab(id) }.padding(horizontal = 6.dp, vertical = 8.dp)
                        )
                    }
                }
                Box(Modifier.width(1.5.dp).height(22.dp).background(Color.White.copy(alpha = 0.8f)))
                Spacer(Modifier.width(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onRevertAll() }) {
                    RetouchIcon.Reset(Modifier.size(13.dp), tint = Color(0xFFB5B0AA))
                    Spacer(Modifier.width(4.dp))
                    Text(trRaw("Reverter"), color = Color(0xFFB5B0AA), fontSize = 15.5.sp)
                }
                Spacer(Modifier.width(10.dp))
                Box(Modifier.size(44.dp).clickable { onCloseClick() }, contentAlignment = Alignment.Center) {
                    RetouchIcon.CloseDock(Modifier.size(20.dp), tint = Color.White.copy(alpha = 0.85f))
                }
            }
        }

        // ── CONTEÚDO ──
        Column(Modifier.fillMaxWidth().weight(1f).padding(bottom = 8.dp)) {
            when {
                subPanel == "suavizar-pele" -> SkinPresetGrid(selectedPreset, onSelectPreset)
                subPanel == "maquiagem-leve" || (subPanel == "none" && activeTab == "maquiagem") -> MakeupContent(
                    selectedMakeupSubCat, selectedMakeupOptionId, onSelectMakeupSubCat, onSelectMakeupOption, makeupOptions
                )
                activeTab == "beleza" -> BelezaToolsGrid(selectedBelezaTool, belezaLevels, onSelectBelezaTool, onChangeSubPanel)
                activeTab == "filtro" -> FilterGrid(selectedFilter, onSelectFilter)
                activeTab == "modelos" -> ModeloGrid(selectedModelo, onSelectModelo, currentModelImageUrl)
                activeTab == "corpo" -> CorpoToolsGrid(selectedCorpoTool, corpoLevels, onSelectCorpoTool)
                activeTab == "formato" -> FormatoToolsGrid(selectedFormatoTool, formatoLevels, onSelectFormatoTool)
                else -> BelezaToolsGrid(selectedBelezaTool, belezaLevels, onSelectBelezaTool, onChangeSubPanel)
            }
        }
    }
}

// ── Sub-painéis ──────────────────────────────────────────────────────────────

@Composable
private fun SkinPresetGrid(selected: String?, onSelect: (String) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(SKIN_PRESETS) { preset ->
            val sel = selected == preset.id
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(if (sel) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.25f))
                    .border(1.dp, if (sel) Color.White.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                    .clickable { onSelect(preset.id) }
            ) {
                PortraitThumb(
                    imageUrl = "", alt = preset.label, presetId = preset.id,
                    modifier = Modifier.fillMaxWidth().aspectRatio(3f / 4f).clip(RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp))
                )
                Column(Modifier.padding(8.dp)) {
                    Text(preset.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text(preset.description, color = Color.White.copy(alpha = 0.55f), fontSize = 9.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun MakeupContent(
    subCat: String, selectedOption: String,
    onSelectSubCat: (String) -> Unit, onSelectOption: (String) -> Unit,
    options: List<Pair<String, String>>
) {
    Column(Modifier.fillMaxSize()) {
        // subcategorias
        LazyRow(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            items(MAKEUP_SUBCATEGORIES) { (id, label) ->
                val sel = subCat == id
                Text(
                    label, color = if (sel) Color.White else Color(0xFFB5B0AA),
                    fontSize = 13.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                    modifier = Modifier.clickable { onSelectSubCat(id) }.padding(vertical = 6.dp)
                )
            }
        }
        // opções em grade
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(options) { (id, label) ->
                val sel = selectedOption == id
                Column(
                    Modifier.fillMaxWidth().aspectRatio(0.85f).clip(RoundedCornerShape(14.dp))
                        .background(if (sel) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.3f))
                        .border(1.dp, if (sel) Color(0xFFF59E0B).copy(alpha = 0.8f) else Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                        .clickable { onSelectOption(id) },
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                ) {
                    Text(if (id == "nenhum") "⊘" else "💄", fontSize = 22.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
private fun BelezaToolsGrid(selected: String, levels: Map<String, Int>, onSelect: (String) -> Unit, onSubPanel: (String) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        LazyRow(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            items(BELEZA_TOOLS) { tool ->
                val sel = selected == tool.id
                Column(
                    Modifier.width(72.dp).clickable {
                        if (tool.id == "suavizar-pele") onSubPanel("suavizar-pele") else onSelect(tool.id)
                    },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        Modifier.size(56.dp).clip(CircleShape)
                            .background(if (sel) Color.White.copy(alpha = 0.18f) else Color.Black.copy(alpha = 0.3f))
                            .border(1.dp, if (sel) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.1f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        RetouchIcon.BeautyTool(tool.id, Modifier.size(34.dp), tint = if (sel) Color.White else Color.White.copy(alpha = 0.85f))
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(tool.label, color = if (sel) Color.White else Color(0xFFB5B0AA), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        // nível do tool selecionado
        val level = levels[selected] ?: BELEZA_TOOLS.firstOrNull { it.id == selected }?.defaultIntensity ?: 0
        if (level > 0) {
            Text(
                trRaw("Intensidade: $level"),
                color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun FilterGrid(selected: String, onSelect: (String) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(FILTER_PRESETS) { preset ->
            val sel = selected == preset.id
            Column(
                Modifier.fillMaxWidth().aspectRatio(0.85f).clip(RoundedCornerShape(14.dp))
                    .background(if (sel) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.3f))
                    .border(1.dp, if (sel) Color(0xFFF59E0B).copy(alpha = 0.8f) else Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                    .clickable { onSelect(preset.id) },
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
            ) {
                PortraitThumb(imageUrl = "", alt = preset.label, presetId = preset.id, modifier = Modifier.size(64.dp).clip(RoundedCornerShape(10.dp)))
                Spacer(Modifier.height(6.dp))
                Text(preset.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun ModeloGrid(selected: String, onSelect: (String) -> Unit, currentModelUrl: String) {
    Column(Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            contentPadding = PaddingValues(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            items(MODELO_PRESETS) { preset ->
                val sel = selected == preset.id
                Column(
                    Modifier.fillMaxWidth().aspectRatio(0.85f).clip(RoundedCornerShape(14.dp))
                        .background(if (sel) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.3f))
                        .border(1.dp, if (sel) Color(0xFFF59E0B).copy(alpha = 0.8f) else Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                        .clickable { onSelect(preset.id) },
                    horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center
                ) {
                    PortraitThumb(imageUrl = preset.imageUrl.ifEmpty { currentModelUrl }, alt = preset.label, presetId = "", modifier = Modifier.size(72.dp).clip(RoundedCornerShape(10.dp)))
                    Spacer(Modifier.height(6.dp))
                    Text(preset.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun CorpoToolsGrid(selected: String, levels: Map<String, Int>, onSelect: (String) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(CORPO_TOOLS) { tool ->
            val sel = selected == tool.id
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(if (sel) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.3f))
                    .border(1.dp, if (sel) Color.White.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                    .clickable { onSelect(tool.id) }
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RetouchIcon.BodyTool(tool.id, Modifier.size(34.dp), tint = if (sel) Color.White else Color.White.copy(alpha = 0.85f))
                Spacer(Modifier.height(6.dp))
                Text(tool.label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                val lvl = levels[tool.id] ?: tool.defaultIntensity
                if (lvl > 0) Text("$lvl", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun FormatoToolsGrid(selected: String, levels: Map<String, Int>, onSelect: (String) -> Unit) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(3),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        items(FORMATO_TOOLS) { tool ->
            val sel = selected == tool.id
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(if (sel) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.3f))
                    .border(1.dp, if (sel) Color.White.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.08f), RoundedCornerShape(14.dp))
                    .clickable { onSelect(tool.id) }
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                RetouchIcon.FaceDiagram(Modifier.size(34.dp), tint = if (sel) Color.White else Color.White.copy(alpha = 0.85f))
                Spacer(Modifier.height(6.dp))
                Text(tool.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 2, textAlign = TextAlign.Center)
                val lvl = levels[tool.id] ?: tool.defaultIntensity
                if (lvl > 0) Text("$lvl", color = Color.White.copy(alpha = 0.5f), fontSize = 10.sp)
            }
        }
    }
}

/** Ícones vetoriais simplificados no estilo dos SVGs originais do painel. */
object RetouchIcon {
    @Composable
    fun Back(modifier: Modifier = Modifier, tint: Color = Color.White) {
        Canvas(modifier) {
            val s = size.width
            val p = Path()
            p.moveTo(s * 0.25f, s * 0.5f); p.lineTo(s * 0.5f, s * 0.29f); p.lineTo(s * 0.42f, s * 0.5f); p.lineTo(s * 0.5f, s * 0.71f); p.close()
            drawPath(p, tint)
            drawLine(tint, Offset(s * 0.52f, s * 0.5f), Offset(s * 0.77f, s * 0.5f), strokeWidth = s * 0.07f, cap = StrokeCap.Round)
            drawCircle(tint, s * 0.06f, Offset(s * 0.77f, s * 0.5f))
        }
    }

    @Composable
    fun CloseDock(modifier: Modifier = Modifier, tint: Color = Color.White) {
        Canvas(modifier) {
            val s = size.width
            val p = Path()
            p.moveTo(s * 0.5f, s * 0.23f); p.lineTo(s * 0.73f, s * 0.46f); p.lineTo(s * 0.5f, s * 0.69f); p.lineTo(s * 0.27f, s * 0.46f); p.close()
            drawPath(p, tint, style = Stroke(width = s * 0.06f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
            drawPath(Path().apply { moveTo(s * 0.4f, s * 0.42f); lineTo(s * 0.5f, s * 0.54f); lineTo(s * 0.6f, s * 0.42f) }, tint, style = Stroke(width = s * 0.07f, cap = StrokeCap.Round))
            drawLine(tint, Offset(s * 0.31f, s * 0.79f), Offset(s * 0.69f, s * 0.79f), strokeWidth = s * 0.06f, cap = StrokeCap.Round)
        }
    }

    @Composable
    fun Reset(modifier: Modifier = Modifier, tint: Color = Color.White) {
        Canvas(modifier) {
            val s = size.width
            drawArc(tint, startAngle = -40f, sweepAngle = 160f, useCenter = false, topLeft = Offset(s * 0.1f, s * 0.15f), size = androidx.compose.ui.geometry.Size(s * 0.8f, s * 0.7f), style = Stroke(width = s * 0.08f, cap = StrokeCap.Round))
            drawArc(tint, startAngle = 140f, sweepAngle = 160f, useCenter = false, topLeft = Offset(s * 0.1f, s * 0.15f), size = androidx.compose.ui.geometry.Size(s * 0.8f, s * 0.7f), style = Stroke(width = s * 0.08f, cap = StrokeCap.Round))
            drawCircle(tint, s * 0.08f, Offset(s * 0.5f, s * 0.5f))
        }
    }

    @Composable
    fun BeautyTool(id: String, modifier: Modifier = Modifier, tint: Color = Color.White) {
        Canvas(modifier) {
            val s = size.width
            when (id) {
                "nenhum" -> { // hexágono tracejado + traço
                    val p = hexPath(s, 0.5f, 0.5f, 0.42f)
                    drawPath(p, tint, style = Stroke(width = s * 0.045f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                    drawLine(tint, Offset(s * 0.33f, s * 0.5f), Offset(s * 0.67f, s * 0.5f), strokeWidth = s * 0.05f, cap = StrokeCap.Round)
                }
                "iluminar" -> {
                    val p = Path().apply { moveTo(s * 0.5f, s * 0.18f); lineTo(s * 0.8f, s * 0.5f); lineTo(s * 0.5f, s * 0.82f); lineTo(s * 0.2f, s * 0.5f); close() }
                    drawPath(p, tint, style = Stroke(width = s * 0.045f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                    drawPath(Path().apply { moveTo(s * 0.5f, s * 0.32f); lineTo(s * 0.62f, s * 0.5f); lineTo(s * 0.5f, s * 0.68f); lineTo(s * 0.38f, s * 0.5f); close() }, tint.copy(alpha = 0.75f))
                }
                "bronze" -> {
                    drawArc(tint, -180f, 180f, false, Offset(s * 0.25f, s * 0.35f), androidx.compose.ui.geometry.Size(s * 0.5f, s * 0.5f), style = Stroke(width = s * 0.045f, cap = StrokeCap.Round))
                    drawCircle(tint, s * 0.09f, Offset(s * 0.5f, s * 0.42f))
                }
                "suavizar-pele" -> {
                    val p = hexPath(s, 0.5f, 0.5f, 0.42f)
                    drawPath(p, tint, style = Stroke(width = s * 0.045f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                    drawPath(Path().apply { moveTo(s * 0.32f, s * 0.42f); cubicTo(s * 0.4f, s * 0.36f, s * 0.5f, s * 0.49f, s * 0.58f, s * 0.42f) }, tint, style = Stroke(width = s * 0.04f, cap = StrokeCap.Round))
                }
                "beleza-ia" -> {
                    val p = Path().apply { moveTo(s * 0.5f, s * 0.21f); lineTo(s * 0.76f, s * 0.68f); lineTo(s * 0.24f, s * 0.68f); close() }
                    drawPath(p, tint, style = Stroke(width = s * 0.04f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                    drawCircle(tint, s * 0.06f, Offset(s * 0.5f, s * 0.21f))
                    drawCircle(tint, s * 0.06f, Offset(s * 0.76f, s * 0.68f))
                    drawCircle(tint, s * 0.06f, Offset(s * 0.24f, s * 0.68f))
                }
                "brilho-na-pele" -> {
                    val p = Path().apply {
                        moveTo(s * 0.5f, s * 0.18f); cubicTo(s * 0.74f, s * 0.44f, s * 0.74f, s * 0.59f, s * 0.5f, s * 0.82f)
                        cubicTo(s * 0.26f, s * 0.59f, s * 0.26f, s * 0.44f, s * 0.5f, s * 0.18f); close()
                    }
                    drawPath(p, tint, style = Stroke(width = s * 0.045f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                    drawPath(Path().apply { moveTo(s * 0.38f, s * 0.59f); cubicTo(s * 0.44f, s * 0.66f, s * 0.5f, s * 0.72f, s * 0.5f, s * 0.72f) }, tint, style = Stroke(width = s * 0.04f, cap = StrokeCap.Round))
                }
                else -> { // pele-clara
                    val p = Path().apply {
                        moveTo(s * 0.5f, s * 0.22f); cubicTo(s * 0.59f, s * 0.36f, s * 0.62f, s * 0.51f, s * 0.5f, s * 0.72f)
                        cubicTo(s * 0.38f, s * 0.51f, s * 0.41f, s * 0.36f, s * 0.5f, s * 0.22f); close()
                    }
                    drawPath(p, tint, style = Stroke(width = s * 0.045f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                    drawCircle(tint, s * 0.05f, Offset(s * 0.5f, s * 0.48f))
                }
            }
        }
    }

    @Composable
    fun BodyTool(id: String, modifier: Modifier = Modifier, tint: Color = Color.White) {
        Canvas(modifier) {
            val s = size.width
            when (id) {
                "nenhum" -> {
                    val p = hexPath(s, 0.5f, 0.5f, 0.42f)
                    drawPath(p, tint, style = Stroke(width = s * 0.045f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                    drawLine(tint, Offset(s * 0.33f, s * 0.5f), Offset(s * 0.67f, s * 0.5f), strokeWidth = s * 0.05f, cap = StrokeCap.Round)
                }
                "afinar" -> {
                    val p = Path().apply {
                        moveTo(s * 0.29f, s * 0.22f); lineTo(s * 0.71f, s * 0.22f); lineTo(s * 0.57f, s * 0.5f); lineTo(s * 0.71f, s * 0.78f); lineTo(s * 0.29f, s * 0.78f); lineTo(s * 0.43f, s * 0.5f); close()
                    }
                    drawPath(p, tint, style = Stroke(width = s * 0.04f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                    drawCircle(tint, s * 0.05f, Offset(s * 0.5f, s * 0.5f))
                }
                "alongar" -> {
                    val p1 = Path().apply { moveTo(s * 0.5f, s * 0.17f); lineTo(s * 0.6f, s * 0.3f); lineTo(s * 0.5f, s * 0.37f); lineTo(s * 0.4f, s * 0.3f); close() }
                    val p2 = Path().apply { moveTo(s * 0.5f, s * 0.83f); lineTo(s * 0.6f, s * 0.7f); lineTo(s * 0.5f, s * 0.63f); lineTo(s * 0.4f, s * 0.7f); close() }
                    drawPath(p1, tint); drawPath(p2, tint)
                    drawLine(tint, Offset(s * 0.5f, s * 0.34f), Offset(s * 0.5f, s * 0.66f), strokeWidth = s * 0.045f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(s * 0.05f, s * 0.05f)), cap = StrokeCap.Round)
                }
                "ombros" -> {
                    val p = Path().apply { moveTo(s * 0.5f, s * 0.21f); lineTo(s * 0.59f, s * 0.3f); lineTo(s * 0.5f, s * 0.39f); lineTo(s * 0.41f, s * 0.3f); close() }
                    drawPath(p, tint, style = Stroke(width = s * 0.04f))
                    val q = Path().apply { moveTo(s * 0.2f, s * 0.71f); lineTo(s * 0.3f, s * 0.51f); lineTo(s * 0.7f, s * 0.51f); lineTo(s * 0.8f, s * 0.71f) }
                    drawPath(q, tint, style = Stroke(width = s * 0.045f, cap = StrokeCap.Round, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                }
                "cintura" -> {
                    drawPath(Path().apply { moveTo(s * 0.28f, s * 0.25f); quadraticTo(s * 0.45f, s * 0.5f, s * 0.28f, s * 0.75f) }, tint, style = Stroke(width = s * 0.05f, cap = StrokeCap.Round))
                    drawPath(Path().apply { moveTo(s * 0.72f, s * 0.25f); quadraticTo(s * 0.55f, s * 0.5f, s * 0.72f, s * 0.75f) }, tint, style = Stroke(width = s * 0.05f, cap = StrokeCap.Round))
                    drawPath(Path().apply { moveTo(s * 0.5f, s * 0.41f); lineTo(s * 0.59f, s * 0.5f); lineTo(s * 0.5f, s * 0.59f); lineTo(s * 0.41f, s * 0.5f); close() }, tint)
                }
                else -> { // cabeca
                    val p = Path().apply {
                        moveTo(s * 0.39f, s * 0.22f); lineTo(s * 0.61f, s * 0.22f); lineTo(s * 0.75f, s * 0.37f); lineTo(s * 0.75f, s * 0.72f)
                        lineTo(s * 0.61f, s * 0.78f); lineTo(s * 0.39f, s * 0.78f); lineTo(s * 0.25f, s * 0.72f); lineTo(s * 0.25f, s * 0.37f); close()
                    }
                    drawPath(p, tint, style = Stroke(width = s * 0.045f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
                    drawCircle(tint, s * 0.07f, Offset(s * 0.5f, s * 0.47f))
                }
            }
        }
    }

    @Composable
    fun FaceDiagram(modifier: Modifier = Modifier, tint: Color = Color.White) {
        Canvas(modifier) {
            val s = size.width
            drawOval(tint, topLeft = Offset(s * 0.22f, s * 0.21f), size = androidx.compose.ui.geometry.Size(s * 0.56f, s * 0.58f), style = Stroke(width = s * 0.045f))
            drawLine(tint, Offset(s * 0.5f, s * 0.21f), Offset(s * 0.5f, s * 0.79f), strokeWidth = s * 0.03f, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(s * 0.05f, s * 0.05f)))
            drawLine(tint, Offset(s * 0.28f, s * 0.5f), Offset(s * 0.17f, s * 0.5f), strokeWidth = s * 0.04f, cap = StrokeCap.Round)
            drawLine(tint, Offset(s * 0.72f, s * 0.5f), Offset(s * 0.83f, s * 0.5f), strokeWidth = s * 0.04f, cap = StrokeCap.Round)
            drawCircle(tint, s * 0.03f, Offset(s * 0.5f, s * 0.37f))
            drawCircle(tint, s * 0.03f, Offset(s * 0.42f, s * 0.57f))
            drawCircle(tint, s * 0.03f, Offset(s * 0.58f, s * 0.57f))
        }
    }

    @Composable
    fun Compare(modifier: Modifier = Modifier, tint: Color = Color.White) {
        Canvas(modifier) {
            val s = size.width
            val p1 = Path().apply { moveTo(s * 0.5f, s * 0.19f); lineTo(s * 0.81f, s * 0.5f); lineTo(s * 0.5f, s * 0.81f) }
            drawPath(p1, tint, style = Stroke(width = s * 0.065f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
            val p2 = Path().apply { moveTo(s * 0.5f, s * 0.19f); lineTo(s * 0.19f, s * 0.5f); lineTo(s * 0.5f, s * 0.81f) }
            drawPath(p2, tint.copy(alpha = 0.42f), style = Stroke(width = s * 0.065f, join = androidx.compose.ui.graphics.StrokeJoin.Round))
            drawLine(tint, Offset(s * 0.5f, s * 0.08f), Offset(s * 0.5f, s * 0.92f), strokeWidth = s * 0.06f, cap = StrokeCap.Round)
        }
    }

    private fun hexPath(s: Float, cx: Float, cy: Float, r: Float): Path {
        val p = Path()
        for (i in 0 until 6) {
            val a = Math.PI / 180.0 * (60.0 * i - 90.0)
            val x = cx * s + r * s * kotlin.math.cos(a).toFloat()
            val y = cy * s + r * s * kotlin.math.sin(a).toFloat()
            if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
        }
        p.close()
        return p
    }
}
