package com.livego.app.models

// Mirrors the beauty panel models (suavizar-pele backend) for Gson parsing.

enum class SkinPresetId { JOVEM, TEXTURA, REALISTA, CLASSICO, FOCO_SUAVE }
enum class MainPanelTabId { MODELOS, BELEZA, CORPO, FILTRO, MAQUIAGEM, EFEITOS }
enum class SubPanelId { NONE, SUAVIZAR_PELE, MAQUIAGEM_LEVE }
enum class MakeupSubCategoryId { MAQUIAGEM_LEVE, BATOM, CORAR, COR_DO_HE, SOMBRA, DELINEADO, CILIOS }
enum class FilterPresetId { NENHUM, CLAREADOR, REFRESCANTE, TOQUIO, ENCANTADOR, NATURAL }
enum class BelezaToolId { NENHUM, ILUMINAR, BRONZE, SUAVIZAR_PELE, BELEZA_IA, BRILHO_NA_PELE, PELE_CLARA }
enum class ModeloPresetId { NENHUM, NATURAL, GLAMOUR, SELFIE_HD, CINEMA }
enum class CorpoToolId { NENHUM, AFINAR, ALONGAR, OMBROS, CINTURA, CABECA }
enum class EfeitoPresetId { NENHUM, LUZ_SUAVE, HORA_DOURADA, ESTUDIO, SONHO }

data class SkinPreset(
    val id: SkinPresetId = SkinPresetId.REALISTA,
    val label: String = "",
    val description: String = "",
    val defaultIntensity: Int = 0,
)

data class BelezaTool(
    val id: BelezaToolId = BelezaToolId.NENHUM,
    val label: String = "",
    val defaultIntensity: Int = 0,
)

data class CorpoTool(
    val id: CorpoToolId = CorpoToolId.NENHUM,
    val label: String = "",
    val defaultIntensity: Int = 0,
)

data class FilterPreset(
    val id: FilterPresetId = FilterPresetId.NENHUM,
    val label: String = "",
    val type: String = "none",
    val defaultIntensity: Int = 0,
)

data class MakeupSubCategory(
    val id: MakeupSubCategoryId = MakeupSubCategoryId.MAQUIAGEM_LEVE,
    val label: String = "",
)

data class MakeupOption(
    val id: String = "nenhum",
    val label: String = "nenhum",
    val type: String = "none",
    val defaultIntensity: Int = 0,
)

data class ModeloPreset(
    val id: ModeloPresetId = ModeloPresetId.NENHUM,
    val label: String = "",
    val type: String = "none",
    val defaultIntensity: Int = 0,
)

data class EfeitoPreset(
    val id: EfeitoPresetId = EfeitoPresetId.NENHUM,
    val label: String = "",
    val defaultIntensity: Int = 0,
)

data class Tab(
    val id: MainPanelTabId = MainPanelTabId.BELEZA,
    val label: String = "",
)

data class BeautyState(
    val skinPreset: SkinPresetId? = null,
    val skinIntensity: Int = 0,
    val activeTab: MainPanelTabId = MainPanelTabId.BELEZA,
    val subPanel: SubPanelId = SubPanelId.NONE,
    val filterId: FilterPresetId = FilterPresetId.NENHUM,
    val filterIntensity: Int = 0,
    val modeloId: ModeloPresetId = ModeloPresetId.NENHUM,
    val modeloIntensity: Int = 0,
    val efeitoId: EfeitoPresetId = EfeitoPresetId.NENHUM,
    val efeitoIntensity: Int = 0,
    val age: Int = 22,
    val gender: String = "female",
    val isBefore: Boolean = false,
)

data class VisualParams(
    val brightness: Double = 1.0,
    val contrast: Double = 1.0,
    val saturate: Double = 1.0,
    val sepia: Double = 0.0,
    val hueRotate: Double = 0.0,
    val blurPx: Double = 0.0,
    val warmOverlayOpacity: Double = 0.0,
    val porcelainOverlayOpacity: Double = 0.0,
    val contourOverlayOpacity: Double = 0.0,
    val scaleX: Double = 1.0,
    val scaleY: Double = 1.0,
)