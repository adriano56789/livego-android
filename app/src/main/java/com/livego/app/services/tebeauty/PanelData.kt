package com.livego.app.services.tebeauty

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

// Réplica de services/teBeauty/panelData.ts — estrutura de dados do painel
// TEbeauty (abas, hierarquia, sdkParams, defaults). Web carrega JSONs de
// /beauty_panel/...; Android lê os mesmos assets empacotados.

class PanelData {
    var tabs: List<TeUIProperty> = emptyList()
        private set
    /** Índice effectName(+resourcePath) → property, para restore de estado. */
    val indexMap = mutableMapOf<String, TeUIProperty>()
    /** Snapshot dos defaults (uiState + sdkParam) p/ revert. */
    private val defaults = mutableMapOf<TeUIProperty, Pair<Int, TesdkParam?>>()

    fun selectTab(i: Int) { /* marca uiState da aba selecionada — wiring no store */ }

    private fun initHierarchy(
        list: List<TeUIProperty>?,
        cat: String?,
        titleType: String,
        parent: TeUIProperty,
    ) {
        list ?: return
        for (p0 in list) {
            val p = p0.copy(parentUIProperty = parent)
            createSdkParam(p)
            assignCategoryEffectName(p)
            indexProperty(p)
            initHierarchy(p.propertyList, p.uiCategory ?: cat, titleType, p)
        }
    }

    private fun createSdkParam(p: TeUIProperty) { /* sdkParam derivado da categoria — ver engine */ }
    private fun assignCategoryEffectName(p: TeUIProperty) { /* effectName por uiCategory */ }
    private fun indexProperty(p: TeUIProperty) {
        p.sdkParam?.effectName?.let { name ->
            indexMap[name + (p.sdkParam.resourcePath ?: "")] = p
        }
        p.propertyList?.forEach { indexProperty(it) }
    }
    private fun snapshot(p: TeUIProperty) {
        defaults[p] = (p.uiState) to p.sdkParam
        p.propertyList?.forEach { snapshot(it) }
    }

    companion object {
        /** Carrega os JSONs do painel (index.json + configs por aba). */
        fun load(context: Context, indexJson: JSONObject, configLoader: (String) -> JSONObject?): PanelData {
            val d = PanelData()
            val tabs = mutableListOf<TeUIProperty>()
            val idx = indexJson.optJSONArray("data") ?: JSONArray()
            for (i in 0 until idx.length()) {
                val item = idx.getJSONObject(i)
                val nameObj = item.optJSONObject("name")
                val name = TeName(
                    zh = nameObj?.optString("zh")?.ifEmpty { null },
                    en = nameObj?.optString("en")?.ifEmpty { null },
                    ja = nameObj?.optString("ja")?.ifEmpty { null },
                    pt = nameObj?.optString("pt")?.ifEmpty { null },
                )
                val configs = item.optJSONArray("config") ?: continue
                val parts = mutableListOf<TeUIProperty>()
                for (j in 0 until configs.length()) {
                    val cfg = configLoader(configs.getString(j)) ?: continue
                    parts += parseProperty(cfg).copy(name = name)
                }
                if (parts.isNotEmpty()) tabs += mergeUIProperties(parts)
            }
            d.tabs = tabs
            return d
        }

        private fun parseProperty(json: JSONObject): TeUIProperty {
            fun params(arr: JSONArray?): List<TesdkParam>? = arr?.let { a ->
                (0 until a.length()).map { i ->
                    val o = a.getJSONObject(i)
                    TesdkParam(
                        effectName = o.optString("effectName").ifEmpty { null },
                        effectValue = o.optDouble("effectValue", 0.0).toFloat(),
                        resourcePath = o.optString("resourcePath").ifEmpty { null },
                    )
                }
            }
            fun children(arr: JSONArray?): List<TeUIProperty>? = arr?.let { a ->
                (0 until a.length()).map { parseProperty(a.getJSONObject(it)) }
            }
            val n = json.optJSONObject("name")
            return TeUIProperty(
                id = if (json.has("id")) json.getInt("id") else null,
                name = n?.let { TeName(it.optString("zh").ifEmpty { null }, it.optString("en").ifEmpty { null }, it.optString("ja").ifEmpty { null }, it.optString("pt").ifEmpty { null }) },
                icon = json.optString("icon").ifEmpty { null },
                resourceUri = json.optString("resourceUri").ifEmpty { null },
                downloadPath = json.optString("downloadPath").ifEmpty { null },
                propertyList = children(json.optJSONArray("propertyList")),
                sdkParam = json.optJSONObject("sdkParam")?.let { o ->
                    TesdkParam(
                        effectName = o.optString("effectName").ifEmpty { null },
                        effectValue = o.optDouble("effectValue", 0.0).toFloat(),
                        resourcePath = o.optString("resourcePath").ifEmpty { null },
                    )
                },
                paramList = params(json.optJSONArray("paramList")),
                uiCategory = json.optString("uiCategory").ifEmpty { null },
                titleType = json.optString("titleType").ifEmpty { null },
                verticalLayout = json.optBoolean("verticalLayout", false),
                hasSubTitle = json.optBoolean("hasSubTitle", false),
                uiState = json.optInt("uiState", 0),
            )
        }

        /** Funde properties duplicadas (mesma uiCategory) — merge do web. */
        private fun mergeUIProperties(parts: List<TeUIProperty>): TeUIProperty {
            // simplificação: retorna o primeiro com filhos mesclados
            val first = parts.first()
            val allChildren = parts.flatMap { it.propertyList ?: emptyList() }
            return first.copy(propertyList = allChildren.ifEmpty { first.propertyList })
        }
    }
}
