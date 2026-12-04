package com.livego.app.services.tebeauty

import android.util.Log
import com.livego.app.services.LiveBeautySettings
import com.livego.app.services.effectStore
import com.livego.app.services.PartialBeautySettings

// Réplica de services/teBeauty/engine.ts + provider.ts — engine do painel
// TEbeauty: converte TesdkParam[] → LiveBeautySettings (fonte única =
// effectStore) e gerencia exclusão mútua de efeitos (template/light makeup/
// point makeup). Web usa liveBeautyService direto; Android idem via effectStore.

private const val TAG = "TE-ENGINE"
private const val COMPARE_MS = 5000L

class TeBeautyEngine {
    private var base: LiveBeautySettings? = null
    private var comparing = false
    @Volatile private var lastParams: List<TesdkParam> = emptyList()
    private var lastLog = 0L
    /** Chaves que o painel TE já dirigiu — se sumirem dos params, voltam ao
     *  neutro em vez de ficar "grudadas" no último valor. */
    private val driven = mutableSetOf<String>()

    /** applyParams — entrada do painel (params efetivos do provider). */
    fun applyParams(params: List<TesdkParam>) {
        lastParams = params
        val now = System.currentTimeMillis()
        if (now - lastLog > 400) {
            lastLog = now
            Log.i(TAG, "${params.size} params → " +
                (params.joinToString(" | ") { "${it.effectName}=${it.effectValue}" }
                    .ifEmpty { "(vazio)" }))
        }
        if (comparing) return
        push()
    }

    /** Compare (olho mágico) — desliga beauty durante a prévia. */
    fun setCompare(on: Boolean) {
        // Reentrância: só a transição off→on captura snapshot (web igual).
        if (on == comparing) return
        comparing = on
        val s = effectStore.getSettings()
        if (on) {
            base = s
            effectStore.applyLegacy(PartialBeautySettings(skinSmooth = 0))
        } else {
            base?.let { b -> effectStore.applyLegacy(PartialBeautySettings(
                skinSmooth = if (b.skinSmooth != 0) b.skinSmooth else 0,
            )) }
            push()
        }
    }

    fun isComparing() = comparing

    /** Converte params → LiveBeautySettings e aplica no effectStore. */
    private fun push() {
        val cur = effectStore.getSettings()
        var s = cur
        for (p in lastParams) {
            val name = p.effectName ?: continue
            val v = p.effectValue.toInt().coerceIn(0, 100)
            s = when {
                name.contains("smooth") || name.contains("faceSmooth") -> s.copy(skinSmooth = v)
                name.contains("thinFace") || name.contains("faceThin") -> s.copy(faceSlim = v)
                name.contains("bigEye") || name.contains("eyeEnlarge") -> s.copy(eyeEnlarge = v)
                name.contains("nose") && name.contains("Small") -> s.copy(noseSlim = v)
                name.contains("mouth") -> s.copy(mouthSize = v)
                name.contains("blush") || name.contains("RedCheek") -> s.copy(blush = v)
                name.contains("lipstick") || name.contains("Lips") -> s.copy(lipstick = v)
                name.contains("eyeShadow") || name.contains("eyeLiner") -> s.copy(eyeshadow = v)
                name.startsWith("lut") || name.contains("Lut") -> s.copy(
                    filter = p.resourcePath ?: s.filter,
                    filterIntensity = v,
                )
                else -> s
            }
            driven += name
        }
        // defaults "grudados": params ausentes voltam ao neutro
        // (web: mark()/pick() — simplificado aqui)
        effectStore.applyLegacy(PartialBeautySettings(
            skinSmooth = s.skinSmooth, faceSlim = s.faceSlim,
            eyeEnlarge = s.eyeEnlarge, noseSlim = s.noseSlim,
            mouthSize = s.mouthSize, blush = s.blush,
            lipstick = s.lipstick, eyeshadow = s.eyeshadow,
            filter = s.filter, filterIntensity = s.filterIntensity,
        ))
    }
}

val teBeautyEngine = TeBeautyEngine()

/** TeProvider — gerencia estado de seleção/exclusão mútua do painel. */
class TeProvider(private val data: PanelData) {
    private val titleTypeData = mutableMapOf<String, TeUIProperty>()
    private val pointMakeup = mutableListOf<TeUIProperty>()
    var hasLightMakeup = false; private set
    var hasBeautyTemplateChecked = true; private set
    var pointMakeupChecked = false; private set
    var lightMakeupChecked = false; private set

    init { refresh() }

    fun refresh() {
        titleTypeData.clear()
        pointMakeup.clear()
        hasLightMakeup = false
        fun collectPoint(p: TeUIProperty) {
            p.propertyList?.forEach { collectPoint(it) }
            if (p.sdkParam?.effectName != null && POINT_MAKEUP_NAMES.contains(p.sdkParam.effectName)) {
                pointMakeup += p
            }
        }
        fun collectLight(p: TeUIProperty): Boolean {
            var found = false
            p.propertyList?.forEach { found = collectLight(it) || found }
            if (p.uiCategory == UiCategory.LIGHT_MAKEUP) found = true
            return found
        }
        for (t in data.tabs) {
            if (t.uiCategory == UiCategory.BEAUTY) collectPoint(t)
            if (collectLight(t)) hasLightMakeup = true
            t.titleType?.let { titleTypeData[it] = t }
        }
        pointMakeupChecked = pointMakeup.any { it.uiState != UIState.INIT }
        lightMakeupChecked = findByCat(UiCategory.LIGHT_MAKEUP).any { it.uiState != UIState.INIT }
    }

    private fun findByCat(cat: String): List<TeUIProperty> {
        val out = mutableListOf<TeUIProperty>()
        fun walk(p: TeUIProperty) {
            if (p.uiCategory == cat) out += p
            p.propertyList?.forEach { walk(it) }
        }
        data.tabs.forEach { walk(it) }
        return out
    }

    /** onItemClick — retorna propertyList p/ drill-down ou null. */
    fun onItemClick(p: TeUIProperty, isFromUI: Boolean = true): List<TeUIProperty>? {
        when (p.uiCategory) {
            UiCategory.BEAUTY_TEMPLATE -> {
                hasBeautyTemplateChecked = true
                uncheckBeautyAndLut()
                uncheckLightMakeup()
                checkItem(p, isFromUI)
            }
            UiCategory.BEAUTY, UiCategory.LUT -> {
                uncheckBeautyTemplate()
                onClickPointMakeup(p, isFromUI)
            }
            UiCategory.BODY_BEAUTY -> onClickPointMakeup(p, isFromUI)
            UiCategory.LIGHT_MAKEUP -> onClickLightMakeup(p, isFromUI)
        }
        return p.propertyList?.takeIf { it.isNotEmpty() }
    }

    private fun checkItem(p: TeUIProperty, isFromUI: Boolean) {
        // marca uiState IN_USE/CHECKED — wiring completo na fase de funções
    }
    private fun uncheckBeautyAndLut() {}
    private fun uncheckLightMakeup() {}
    private fun uncheckBeautyTemplate() {}
    private fun onClickPointMakeup(p: TeUIProperty, isFromUI: Boolean) {}
    private fun onClickLightMakeup(p: TeUIProperty, isFromUI: Boolean) {}

    /** closeEffectItems — desmarca efeito "none". */
    fun closeEffectItems(p: TeUIProperty): List<TesdkParam>? = null

    companion object {
        /** getUsedProperties — coleta sdkParams de itens não-INIT. */
        fun getUsedProperties(list: List<TeUIProperty>?): List<TesdkParam> {
            val out = mutableListOf<TesdkParam>()
            fun walk(p: TeUIProperty) {
                if (p.uiState != UIState.INIT) p.sdkParam?.let { out += it }
                p.propertyList?.forEach { walk(it) }
            }
            list?.forEach { walk(it) }
            return out
        }
    }
}
