package com.livego.app.ui.screens.live.retouch

/** Dados do painel de embelezamento — espelho de services/retouch/skinPresets.ts (labels/ids). */
    data class ToolItem(val id: String, val label: String, val defaultIntensity: Int = 60)
    data class PresetItem(val id: String, val label: String, val description: String = "", val defaultIntensity: Int = 70, val imageUrl: String = "")

    val TABS = listOf(
        "modelos" to "Modelos", "beleza" to "Beleza", "corpo" to "Corpo",
        "formato" to "Formato", "filtro" to "Filtro", "maquiagem" to "Maquiagem",
    )

    val BELEZA_TOOLS = listOf(
        ToolItem("nenhum", "Desativado", 0),
        ToolItem("iluminar", "Iluminar", 65),
        ToolItem("bronze", "Bronze", 55),
        ToolItem("suavizar-pele", "Suavizar pele", 75),
        ToolItem("beleza-ia", "Beleza IA", 70),
        ToolItem("brilho-na-pele", "Brilho na pele", 60),
        ToolItem("pele-clara", "Pele clara", 65),
    )

    val SKIN_PRESETS = listOf(
        PresetItem("jovem", "Jovem", "Pele clara e luminosa com acabamento porcelana.", 80),
        PresetItem("textura", "Textura", "Suaviza imperfeições preservando microtextura.", 75),
        PresetItem("realista", "Realista", "Equilíbrio fiel de luz e sombra.", 70),
        PresetItem("classico", "Clássico", "Retoque quente dourado-pêssego.", 80),
        PresetItem("foco-suave", "Foco suave", "Difusão luminosa soft-focus aveludado.", 85),
    )

    val FILTER_PRESETS = listOf(
        PresetItem("nenhum", "nenhum", "", 0),
        PresetItem("clareador", "Clareador", "", 80),
        PresetItem("refrescante", "Refrescante", "", 80),
        PresetItem("toquio", "Tóquio", "", 80),
        PresetItem("encantador", "Encantador", "", 80),
        PresetItem("natural", "Natural", "", 80),
    )

    val MODELO_PRESETS = listOf(
        PresetItem("nenhum", "nenhum", "", 0),
        PresetItem("natural", "Natural", "", 80, "/retouch/images/portrait_model_clara.jpg"),
        PresetItem("glamour", "Glamour", "", 80, "/retouch/images/portrait_model_elena.jpg"),
        PresetItem("selfie-hd", "Selfie HD", "", 80, "/retouch/images/portrait_model_maya.jpg"),
        PresetItem("cinema", "Cinema", "", 80),
    )

    val PORTRAIT_MODELS = listOf(
        PresetItem("clara", "Clara", "Oliva natural", 0, "/retouch/images/portrait_model_clara.jpg"),
        PresetItem("elena", "Elena", "Pele clara", 0, "/retouch/images/portrait_model_elena.jpg"),
        PresetItem("maya", "Maya", "Tom dourado", 0, "/retouch/images/portrait_model_maya.jpg"),
    )

    val CORPO_TOOLS = listOf(
        ToolItem("nenhum", "Desativado", 0),
        ToolItem("afinar", "Afinar", 60),
        ToolItem("alongar", "Alongar", 65),
        ToolItem("ombros", "Ombros", 55),
        ToolItem("cintura", "Cintura", 60),
        ToolItem("cabeca", "Cabeça", 50),
    )

    val FORMATO_TOOLS = listOf(
        ToolItem("nenhum", "Desativado", 0),
        ToolItem("faceSlim", "Afinar rosto", 50),
        ToolItem("eyeSize", "Olhos maiores", 50),
        ToolItem("eyeWidth", "Largura do olho", 50),
        ToolItem("eyeHeight", "Abertura do olho", 50),
        ToolItem("noseThin", "Afinar nariz", 50),
        ToolItem("noseBridge", "Ponte do nariz", 50),
        ToolItem("noseWing", "Asas do nariz", 50),
        ToolItem("mouthSize", "Tamanho da boca", 50),
        ToolItem("mouthWidth", "Largura da boca", 50),
        ToolItem("mouthHeight", "Lábios", 50),
        ToolItem("chinSize", "Queixo", 50),
        ToolItem("foreheadSize", "Testa", 50),
        ToolItem("cheekThin", "Maçãs do rosto", 50),
    )

    val MAKEUP_SUBCATEGORIES = listOf(
        "maquiagem-leve" to "Maquiagem leve", "batom" to "Batom", "corar" to "Corar",
        "cor-do-he" to "Cor do hê", "sombra" to "Sombra", "delineado" to "Delineado", "cilios" to "Cílios",
    )

    // opções por subcategoria (id → label) — rótulos extraídos do skinPresets.ts
    val MAKEUP_OPTIONS: Map<String, List<Pair<String, String>>> = mapOf(
        "maquiagem-leve" to listOf("nenhum" to "nenhum", "clareador" to "Clareador", "nivel-visual" to "Nível visual", "vermelho" to "Vermelho", "pessego" to "Pêssego", "rosa" to "Rosa", "vinho" to "Vinho"),
        "batom" to listOf("nenhum" to "nenhum", "coral-batom" to "Coral"),
        "corar" to listOf("nenhum" to "nenhum", "pessego-corar" to "Pêssego", "rosado" to "Rosado", "coral" to "Coral", "sardas-corar" to "Sardas"),
        "cor-do-he" to listOf("nenhum" to "nenhum", "natural-contorno" to "Natural", "esculpido" to "Esculpido", "luz-3d" to "Luz 3D", "v-line-contorno" to "Rosto V"),
        "sombra" to listOf("nenhum" to "nenhum", "nu" to "Nu", "centrico" to "Cêntrico", "diario" to "Diário"),
        "delineado" to listOf("nenhum" to "nenhum", "marrom" to "Marrom", "olhar-choroso" to "Olhar choroso"),
        "cilios" to listOf("nenhum" to "nenhum", "classico-delineado" to "Clássico", "gatinho" to "Gatinho", "suave-delineado" to "Suave", "palpebra-dupla" to "Pálpebra", "volume" to "Volume", "alongado" to "Alongado", "boneca-cilios" to "Boneca", "lente-iris" to "Íris & Cílios"),
    )
