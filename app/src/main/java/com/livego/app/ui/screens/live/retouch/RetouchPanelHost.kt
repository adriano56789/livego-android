package com.livego.app.ui.screens.live.retouch

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.services.beauty.BeautyPanelMapper
import com.livego.app.services.beauty.BeautyParams

/**
 * Réplica de components/live/retouch/RetouchPanelHost.tsx — hospedeiro do painel
 * de embelezamento com barra flutuante de intensidade + comparar antes/depois.
 */
@Composable
fun RetouchPanelHost(
    portraitImageUrl: String = "",
    onClose: () -> Unit = {},
    onParamsChange: (BeautyParams) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var activeTab by remember { mutableStateOf("beleza") }
    var subPanel by remember { mutableStateOf("none") }

    var selectedPreset by remember { mutableStateOf<String?>("realista") }
    var skinIntensity by remember { mutableStateOf(75) }
    var selectedBelezaTool by remember { mutableStateOf("suavizar-pele") }
    var belezaLevels by remember { mutableStateOf(mapOf<String, Int>()) }
    var selectedFilter by remember { mutableStateOf("nenhum") }
    var filterIntensity by remember { mutableStateOf(80) }
    var selectedMakeupSubCat by remember { mutableStateOf("maquiagem-leve") }
    var makeupSelections by remember { mutableStateOf(mapOf<String, String>()) }
    var makeupIntensities by remember { mutableStateOf(mapOf<String, Int>()) }
    var selectedModelo by remember { mutableStateOf("nenhum") }
    var modeloIntensity by remember { mutableStateOf(80) }
    var selectedCorpoTool by remember { mutableStateOf("nenhum") }
    var corpoLevels by remember { mutableStateOf(mapOf<String, Int>()) }
    var selectedFormatoTool by remember { mutableStateOf("nenhum") }
    var formatoLevels by remember { mutableStateOf(mapOf<String, Int>()) }
    var isComparingBefore by remember { mutableStateOf(false) }

    // metadados do slider ativo (mesma lógica getActiveSliderMeta do web)
    val sliderMeta: Pair<String, Int> = when {
        subPanel == "suavizar-pele" -> {
            val p = SKIN_PRESETS.firstOrNull { it.id == selectedPreset } ?: SKIN_PRESETS.first { it.id == "realista" }
            (if (selectedPreset != null) p.label else trRaw("Suavizar pele")) to (if (selectedPreset != null) skinIntensity else 0)
        }
        subPanel == "maquiagem-leve" || (subPanel == "none" && activeTab == "maquiagem") -> {
            val sub = MAKEUP_SUBCATEGORIES.firstOrNull { it.first == selectedMakeupSubCat }?.second ?: trRaw("Maquiagem")
            val optId = makeupSelections[selectedMakeupSubCat] ?: "nenhum"
            val opt = MAKEUP_OPTIONS[selectedMakeupSubCat]?.firstOrNull { it.first == optId }?.second
            if (optId != "nenhum" && opt != null) "$sub · $opt" to (makeupIntensities[selectedMakeupSubCat] ?: 75)
            else sub to 0
        }
        activeTab == "beleza" -> when (selectedBelezaTool) {
            "nenhum" -> trRaw("Beleza") to 0
            "suavizar-pele" -> {
                val p = SKIN_PRESETS.firstOrNull { it.id == selectedPreset } ?: SKIN_PRESETS.first { it.id == "realista" }
                (trRaw("Suavizar") + " · " + p.label) to (if (selectedPreset != null) skinIntensity else 0)
            }
            else -> {
                val t = BELEZA_TOOLS.firstOrNull { it.id == selectedBelezaTool }
                (t?.label ?: trRaw("Beleza")) to (belezaLevels[selectedBelezaTool] ?: 0)
            }
        }
        activeTab == "filtro" -> {
            val f = FILTER_PRESETS.firstOrNull { it.id == selectedFilter }
            (if (selectedFilter != "nenhum" && f != null) trRaw("Filtro") + " · " + f.label else trRaw("Filtro")) to
                (if (selectedFilter != "nenhum") filterIntensity else 0)
        }
        activeTab == "modelos" -> {
            val m = MODELO_PRESETS.firstOrNull { it.id == selectedModelo }
            (if (selectedModelo != "nenhum" && m != null) trRaw("Modelo") + " · " + m.label else trRaw("Modelos")) to
                (if (selectedModelo != "nenhum") modeloIntensity else 0)
        }
        activeTab == "corpo" -> {
            if (selectedCorpoTool == "nenhum") trRaw("Corpo") to 0
            else {
                val c = CORPO_TOOLS.firstOrNull { it.id == selectedCorpoTool }
                (c?.label ?: trRaw("Corpo")) to (corpoLevels[selectedCorpoTool] ?: 0)
            }
        }
        activeTab == "formato" -> {
            if (selectedFormatoTool == "nenhum") "Formato" to 0
            else {
                val f = FORMATO_TOOLS.firstOrNull { it.id == selectedFormatoTool }
                (f?.label ?: trRaw("Formato")) to (formatoLevels[selectedFormatoTool] ?: 0)
            }
        }
        else -> (TABS.firstOrNull { it.first == activeTab }?.second ?: trRaw("Beleza")) to skinIntensity
    }
    val displaySliderVal = if (isComparingBefore) 0 else sliderMeta.second

    // Estado do painel → parâmetros do shader do HaishinKit.
    val beautyParams = BeautyPanelMapper.map(
        preset = selectedPreset,
        skinIntensity = skinIntensity,
        belezaLevels = belezaLevels,
        filter = selectedFilter,
        filterIntensity = filterIntensity,
        makeupSelections = makeupSelections,
        makeupIntensities = makeupIntensities,
        corpoLevels = corpoLevels,
        formatoLevels = formatoLevels,
        isBefore = isComparingBefore,
    )
    LaunchedEffect(beautyParams) { onParamsChange(beautyParams) }

    // handler do slider (mesma lógica handleSliderChange do web)
    val handleSlider: (Int) -> Unit = { raw ->
        val val_ = raw.coerceIn(0, 100)
        isComparingBefore = false
        when {
            subPanel == "suavizar-pele" -> {
                if (selectedPreset == null) selectedPreset = "realista"
                skinIntensity = val_
            }
            subPanel == "maquiagem-leve" || (subPanel == "none" && activeTab == "maquiagem") -> {
                val cur = makeupSelections[selectedMakeupSubCat] ?: "nenhum"
                if (cur == "nenhum") {
                    val first = MAKEUP_OPTIONS[selectedMakeupSubCat]?.getOrNull(1)?.first
                    if (first != null) makeupSelections = makeupSelections + (selectedMakeupSubCat to first)
                }
                makeupIntensities = makeupIntensities + (selectedMakeupSubCat to val_)
            }
            activeTab == "beleza" -> when (selectedBelezaTool) {
                "nenhum" -> { selectedBelezaTool = "suavizar-pele"; selectedPreset = "realista"; skinIntensity = val_ }
                "suavizar-pele" -> { if (selectedPreset == null) selectedPreset = "realista"; skinIntensity = val_ }
                else -> belezaLevels = belezaLevels + (selectedBelezaTool to val_)
            }
            activeTab == "filtro" -> {
                if (selectedFilter == "nenhum") selectedFilter = "clareador"
                filterIntensity = val_
            }
            activeTab == "modelos" -> {
                if (selectedModelo == "nenhum") { selectedModelo = "natural"; selectedPreset = "realista"; selectedFilter = "natural" }
                modeloIntensity = val_; skinIntensity = val_; filterIntensity = val_
            }
            activeTab == "corpo" -> {
                val target = if (selectedCorpoTool == "nenhum") "afinar" else selectedCorpoTool
                if (selectedCorpoTool == "nenhum") selectedCorpoTool = "afinar"
                corpoLevels = corpoLevels + (target to val_)
            }
            activeTab == "formato" -> {
                val target = if (selectedFormatoTool == "nenhum") "faceSlim" else selectedFormatoTool
                if (selectedFormatoTool == "nenhum") selectedFormatoTool = "faceSlim"
                formatoLevels = formatoLevels + (target to val_)
            }
        }
    }

    val handleRevertAll = {
        selectedPreset = null; skinIntensity = 0; selectedBelezaTool = "nenhum"; belezaLevels = emptyMap()
        selectedFilter = "nenhum"; filterIntensity = 0; makeupSelections = emptyMap()
        selectedModelo = "nenhum"; modeloIntensity = 0; selectedCorpoTool = "nenhum"; corpoLevels = emptyMap()
        selectedFormatoTool = "nenhum"; formatoLevels = emptyMap(); isComparingBefore = false
    }

    val handleSelectPreset: (String) -> Unit = { id ->
        selectedPreset = id
        val p = SKIN_PRESETS.firstOrNull { it.id == id }
        if (p != null) skinIntensity = p.defaultIntensity
        isComparingBefore = false
    }
    val handleSelectBelezaTool: (String) -> Unit = belezaTool@{ id ->
        selectedBelezaTool = id; isComparingBefore = false
        if (id == "nenhum") { selectedPreset = null; skinIntensity = 0; belezaLevels = emptyMap(); return@belezaTool }
        if (id == "suavizar-pele") { if (selectedPreset == null) { selectedPreset = "realista"; skinIntensity = 75 } }
        else {
            val def = BELEZA_TOOLS.firstOrNull { it.id == id }?.defaultIntensity ?: 65
            if ((belezaLevels[id] ?: 0) == 0) belezaLevels = belezaLevels + (id to def)
        }
    }
    val handleSelectFilter: (String) -> Unit = { id ->
        selectedFilter = id; isComparingBefore = false
        if (id != "nenhum") filterIntensity = FILTER_PRESETS.firstOrNull { it.id == id }?.defaultIntensity ?: 80
    }
    val handleSelectMakeupOption: (String) -> Unit = { id ->
        isComparingBefore = false
        val hasNone = MAKEUP_OPTIONS[selectedMakeupSubCat]?.any { it.first == "nenhum" } == true
        val cur = makeupSelections[selectedMakeupSubCat] ?: "nenhum"
        val next = if (!hasNone && cur == id) "nenhum" else id
        makeupSelections = makeupSelections + (selectedMakeupSubCat to next)
        if (next != "nenhum") makeupIntensities = makeupIntensities + (selectedMakeupSubCat to 75)
    }
    val handleSelectModelo: (String) -> Unit = modelo@{ id ->
        selectedModelo = id; isComparingBefore = false
        if (id == "nenhum") { modeloIntensity = 0; return@modelo }
        val def = MODELO_PRESETS.firstOrNull { it.id == id }?.defaultIntensity ?: 80
        modeloIntensity = def; selectedPreset = "realista"; skinIntensity = def; selectedFilter = "natural"; filterIntensity = def
    }
    val handleSelectCorpoTool: (String) -> Unit = corpo@{ id ->
        selectedCorpoTool = id; isComparingBefore = false
        if (id == "nenhum") { corpoLevels = emptyMap(); return@corpo }
        val def = CORPO_TOOLS.firstOrNull { it.id == id }?.defaultIntensity ?: 60
        if ((corpoLevels[id] ?: 0) == 0) corpoLevels = corpoLevels + (id to def)
    }
    val handleSelectFormatoTool: (String) -> Unit = formato@{ id ->
        selectedFormatoTool = id; isComparingBefore = false
        if (id == "nenhum") { formatoLevels = emptyMap(); return@formato }
        val def = FORMATO_TOOLS.firstOrNull { it.id == id }?.defaultIntensity ?: 50
        if ((formatoLevels[id] ?: 0) == 0) formatoLevels = formatoLevels + (id to def)
    }

    Column(modifier.fillMaxWidth()) {
        // barra flutuante de intensidade
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                sliderMeta.first,
                color = Color.White.copy(alpha = 0.95f), fontSize = 12.sp,
                modifier = Modifier.clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.45f)).border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(50)).padding(horizontal = 10.dp, vertical = 4.dp),
                maxLines = 1
            )
            Spacer(Modifier.width(10.dp))
            Slider(
                value = displaySliderVal.toFloat(),
                onValueChange = { handleSlider(it.toInt()) },
                valueRange = 0f..100f,
                colors = SliderDefaults.colors(
                    thumbColor = Color.White, activeTrackColor = Color.White, inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                ),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text("$displaySliderVal", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(32.dp))
            Spacer(Modifier.width(6.dp))
            // comparar antes/depois
            Box(
                Modifier.size(32.dp).clip(CircleShape)
                    .background(if (isComparingBefore) Color.White else Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                    .clickable { isComparingBefore = !isComparingBefore },
                contentAlignment = Alignment.Center
            ) {
                RetouchIcon.Compare(Modifier.size(17.dp), tint = if (isComparingBefore) Color(0xFF181512) else Color.White.copy(alpha = 0.9f))
            }
        }

        SkinSmoothPanel(
            activeTab = activeTab, subPanel = subPanel,
            selectedPreset = selectedPreset,
            selectedBelezaTool = selectedBelezaTool, belezaLevels = belezaLevels,
            selectedFilter = selectedFilter,
            selectedMakeupSubCat = selectedMakeupSubCat, selectedMakeupOptionId = makeupSelections[selectedMakeupSubCat] ?: "nenhum",
            selectedModelo = selectedModelo, selectedCorpoTool = selectedCorpoTool, corpoLevels = corpoLevels,
            selectedFormatoTool = selectedFormatoTool, formatoLevels = formatoLevels,
            currentModelImageUrl = PORTRAIT_MODELS.firstOrNull()?.imageUrl ?: "",
            onSelectTab = { activeTab = it; subPanel = "none" },
            onChangeSubPanel = { subPanel = it },
            onSelectPreset = handleSelectPreset,
            onSelectBelezaTool = handleSelectBelezaTool,
            onSelectFilter = handleSelectFilter,
            onSelectMakeupSubCat = { selectedMakeupSubCat = it },
            onSelectMakeupOption = handleSelectMakeupOption,
            onSelectModelo = handleSelectModelo,
            onSelectCorpoTool = handleSelectCorpoTool,
            onSelectFormatoTool = handleSelectFormatoTool,
            onRevertAll = handleRevertAll,
            onCloseClick = onClose,
            modifier = Modifier.weight(1f)
        )
    }
}
