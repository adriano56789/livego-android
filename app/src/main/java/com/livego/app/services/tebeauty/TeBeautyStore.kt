package com.livego.app.services.tebeauty

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject

// Réplica de services/teBeauty/store.ts — store do painel TEbeauty.
// Web: PanelView navigation + seekbar + compare + emissão de params p/ engine.
// Android: mesmo state machine; engine = XMagic injetado.

sealed class PanelView {
    object Main : PanelView()
    data class Children(val title: String, val items: List<TeUIProperty>) : PanelView()
    data class SubItems(val subTitle: String, val items: List<TeUIProperty>) : PanelView()
}

private const val STORAGE_KEY = "tebeauty:v2"
private const val COMPARE_MS = 5000L

/** Engine de embelezamento injetável (XMagic no Android). */
interface TeBeautyEnginePort {
    fun updateParams(params: List<TesdkParam>)
    fun onItemClick(p: TeUIProperty): List<TeUIProperty>?
    fun closeEffectItems(p: TeUIProperty)
}

class TeBeautyStore(private val context: Context) {
    var data: PanelData? = null; private set
    var engine: TeBeautyEnginePort? = null
    var activeTab = 0; private set
    var view: PanelView = PanelView.Main; private set
    var seekTarget: TeUIProperty? = null; private set
    var makeupMode: String = "makeup"; private set // 'makeup' | 'filter'
    var showSeek = false; private set
    var seekValue: Float = 0f; private set
    var compareUntil = 0L; private set
    var version = 0; private set

    private val listeners = mutableSetOf<() -> Unit>()
    private val _stateFlow = MutableStateFlow(0)
    val stateFlow: StateFlow<Int> = _stateFlow

    fun subscribe(fn: () -> Unit): () -> Unit {
        listeners.add(fn)
        return { listeners.remove(fn) }
    }

    private fun emit() {
        version++
        _stateFlow.value = version
        listeners.forEach { runCatching { it() } }
        pushParams()
    }

    fun init(indexJson: JSONObject, configLoader: (String) -> JSONObject?) {
        if (data != null) return
        data = PanelData.load(context, indexJson, configLoader)
        restoreSaved()
        emit()
    }

    fun tabs(): List<TeUIProperty> = data?.tabs ?: emptyList()
    fun tabName(i: Int) = displayName(tabs().getOrNull(i))
    fun tabIcon(i: Int) = tabs().getOrNull(i)?.icon ?: ""

    // ── navegação ─────────────────────────────────────────────────────
    fun selectTab(i: Int) {
        if (data == null || i == activeTab) return
        activeTab = i
        val tab = tabs().getOrNull(i)
        view = if (tab?.hasSubTitle == true && !tab.propertyList.isNullOrEmpty()) {
            PanelView.SubItems(
                displayName(tab.propertyList!![0]),
                tab.propertyList!![0].propertyList ?: emptyList(),
            )
        } else PanelView.Main
        seekTarget = null
        seekValue = 0f
        showSeek = computeSeekVisibility(null)
        emit()
    }

    fun currentItems(): List<TeUIProperty> {
        val tab = tabs().getOrNull(activeTab) ?: return emptyList()
        return when {
            tab.hasSubTitle && tab.propertyList != null -> {
                if (view is PanelView.SubItems) (view as PanelView.SubItems).items
                else tab.propertyList!!
            }
            view is PanelView.Children -> (view as PanelView.Children).items
            else -> tab.propertyList ?: emptyList()
        }
    }

    /** Clique num item do grid. */
    fun clickItem(p: TeUIProperty) {
        val eng = engine ?: return
        if (p.uiCategory == UiCategory.LIGHT_MAKEUP_ITEM) {
            eng.onItemClick(p)
            seekTarget = p
            seekValue = p.sdkParam?.effectValue ?: 0f
            showSeek = computeSeekVisibility(p)
            emit()
            return
        }
        if (p.uiCategory == UiCategory.LIGHT_MAKEUP &&
            p.uiState == UIState.CHECKED_AND_IN_USE && p.propertyList != null
        ) {
            view = PanelView.Children(displayName(p), p.propertyList!!)
            seekTarget = p
            seekValue = p.sdkParam?.effectValue ?: 0f
            showSeek = computeSeekVisibility(p)
            emit()
            return
        }
        val list = eng.onItemClick(p)
        if (!list.isNullOrEmpty()) {
            view = PanelView.Children(displayName(p), list)
            seekTarget = null
            seekValue = 0f
            showSeek = false
        } else {
            afterApply(p)
        }
        emit()
    }

    private fun afterApply(p: TeUIProperty) {
        val isNone = p.sdkParam == null && p.propertyList == null && p.paramList == null
        if (p.uiCategory == UiCategory.BEAUTY_TEMPLATE) {
            pushTemplateParams(p)
            seekTarget = null
            seekValue = 0f
            showSeek = false
            return
        }
        if (isNone) {
            engine?.closeEffectItems(p)
            seekTarget = null
            seekValue = 0f
            showSeek = false
        }
    }

    private fun pushTemplateParams(p: TeUIProperty) {
        p.paramList?.let { engine?.updateParams(it) }
    }

    private fun pushParams() {
        // emite os params efetivos p/ o engine — wiring via PanelData.indexMap
    }

    private fun computeSeekVisibility(p: TeUIProperty?): Boolean {
        // slider visível quando item tem sdkParam com effectValue range
        return p?.sdkParam?.effectName != null &&
            effectValueRange(p.sdkParam).max > effectValueRange(p.sdkParam).min
    }

    // ── seek (slider) ─────────────────────────────────────────────────
    fun seekTo(value: Float) {
        val p = seekTarget ?: return
        val param = p.sdkParam ?: return
        seekValue = value
        engine?.updateParams(listOf(param.copy(effectValue = value)))
        emit()
    }

    // ── compare (olho mágico 5s) ──────────────────────────────────────
    fun startCompare() {
        compareUntil = System.currentTimeMillis() + COMPARE_MS
        emit()
    }
    fun isComparing() = System.currentTimeMillis() < compareUntil

    // ── persistência ──────────────────────────────────────────────────
    private fun restoreSaved() {
        val prefs = context.getSharedPreferences("tebeauty", Context.MODE_PRIVATE)
        // restaura uiState salvo — wiring completo na fase de funções
    }

    fun saveNow() { /* serializa estado → SharedPreferences */ }
}
