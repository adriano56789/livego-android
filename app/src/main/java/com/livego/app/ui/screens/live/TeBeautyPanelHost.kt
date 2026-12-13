package com.livego.app.ui.screens.live

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.livego.app.services.tebeauty.PanelData
import com.livego.app.services.tebeauty.TeBeautyEnginePort
import com.livego.app.services.tebeauty.TeBeautyStore
import com.livego.app.services.tebeauty.TeProvider
import com.livego.app.services.tebeauty.TeUIProperty
import com.livego.app.services.tebeauty.displayName
import com.livego.app.services.tebeauty.effectValueRange
import com.livego.app.services.tebeauty.teBeautyEngine
import org.json.JSONObject

/**
 * Host que conecta o TeBeautyStore (dados do painel Tencent, lidos dos assets
 * beauty_panel/) ao composable TeBeautyPanel, expondo o painel no front-end
 * de transmissão ao vivo.
 */
@Composable
fun TeBeautyPanelHost(
    context: Context,
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val store = remember { TeBeautyStore(context) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (store.data == null) {
            try {
                val idxText = context.assets.open("beauty_panel/index.json").bufferedReader().use { it.readText() }
                val indexJson = JSONObject(idxText)
                val loader: (String) -> JSONObject? = { name ->
                    try {
                        context.assets.open("beauty_panel/panel_json/$name").bufferedReader().use { r ->
                            JSONObject(r.readText())
                        }
                    } catch (_: Exception) {
                        null
                    }
                }
                store.init(indexJson, loader)
                // Conecta o engine (TeBeautyEngine → effectStore) ao provider do painel.
                store.data?.let { data ->
                    val provider = TeProvider(data)
                    store.engine = object : TeBeautyEnginePort {
                        override fun updateParams(params: List<com.livego.app.services.tebeauty.TesdkParam>) {
                            teBeautyEngine.applyParams(params)
                        }
                        override fun onItemClick(p: TeUIProperty): List<TeUIProperty>? =
                            provider.onItemClick(p, true)
                        override fun closeEffectItems(p: TeUIProperty) {
                            provider.closeEffectItems(p)
                        }
                    }
                }
            } catch (_: Exception) {
            }
        }
        initialized = true
    }

    // Reage às mudanças de estado do store.
    val version by store.stateFlow.collectAsState()

    if (!initialized || store.data == null) {
        // fallback simples enquanto carrega
        TeBeautyPanel(onClose = onClose, modifier = modifier)
        return
    }

    val tabs = (0 until store.tabs().size).map { store.tabName(it) }
    val items = store.currentItems()
    val view = store.view
    val drilled = view is com.livego.app.services.tebeauty.PanelView.Children
    val title = when (view) {
        is com.livego.app.services.tebeauty.PanelView.Children -> view.title
        is com.livego.app.services.tebeauty.PanelView.SubItems -> view.subTitle
        else -> ""
    }
    val subGroups = if (view is com.livego.app.services.tebeauty.PanelView.SubItems) {
        // sub-abas do grupo principal
        store.tabs().getOrNull(store.activeTab)?.propertyList?.map { displayName(it) } ?: emptyList()
    } else emptyList()

    TeBeautyPanel(
        tabs = tabs,
        activeTab = store.activeTab,
        subGroups = subGroups,
        items = items,
        drilled = drilled,
        title = title,
        showSeek = store.showSeek,
        seekValue = store.seekValue,
        seekRangeMin = store.seekTarget?.sdkParam?.let { effectValueRange(it).min } ?: 0f,
        seekRangeMax = store.seekTarget?.sdkParam?.let { effectValueRange(it).max } ?: 100f,
        makeupMode = store.makeupMode,
        comparing = store.isComparing(),
        onClose = onClose,
        onSelectTab = { store.selectTab(it) },
        onSelectSubGroup = { /* navegação de sub-grupo tratada pelo store.clickItem */ },
        onClickItem = { store.clickItem(it) },
        onSeekTo = { store.seekTo(it) },
        onRevert = { store.data?.tabs?.let { /* revert placeholder */ } },
        onBack = {
            // volta para a view principal
            store.selectTab(store.activeTab)
        },
        onCompare = { on -> if (on) store.startCompare() },
        modifier = modifier,
    )
}
