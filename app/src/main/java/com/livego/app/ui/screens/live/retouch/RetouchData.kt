package com.livego.app.ui.screens.live.retouch

import com.livego.app.ui.screens.i18n.trRaw

/** Dados do painel de embelezamento — espelho de services/retouch/skinPresets.ts (labels/ids). */
    data class ToolItem(val id: String, val label: String, val defaultIntensity: Int = 60)
    data class PresetItem(val id: String, val label: String, val description: String = "", val defaultIntensity: Int = 70, val imageUrl: String = "")

    val TABS get() = listOf(
        "modelos" to trRaw("Modelos"), "beleza" to trRaw("Beleza"), "corpo" to trRaw("Corpo"),
        "formato" to trRaw("Formato"), "filtro" to trRaw("Filtro"), "maquiagem" to trRaw("Maquiagem"),
    )

    val BELEZA_TOOLS get() = listOf(
        ToolItem("nenhum", trRaw("Desativado"), 0),
        ToolItem("iluminar", trRaw("Iluminar"), 65),
        ToolItem("bronze", trRaw("Bronze"), 55),
        ToolItem("suavizar-pele", trRaw("Suavizar pele"), 75),
        ToolItem("beleza-ia", trRaw("Beleza IA"), 70),
        ToolItem("brilho-na-pele", trRaw("Brilho na pele"), 60),
        ToolItem("pele-clara", trRaw("Pele clara"), 65),
    )

    val SKIN_PRESETS get() = listOf(
        PresetItem("jovem", trRaw("Jovem"), trRaw("Pele clara e luminosa com acabamento porcelana."), 80),
        PresetItem("textura", trRaw("Textura"), trRaw("Suaviza imperfeições preservando microtextura."), 75),
        PresetItem("realista", trRaw("Realista"), trRaw("Equilíbrio fiel de luz e sombra."), 70),
        PresetItem("classico", trRaw("Clássico"), trRaw("Retoque quente dourado-pêssego."), 80),
        PresetItem("foco-suave", trRaw("Foco suave"), trRaw("Difusão luminosa soft-focus aveludado."), 85),
    )

    val FILTER_PRESETS get() = listOf(
        PresetItem("nenhum", trRaw("Nenhum"), "", 0),
        PresetItem("clareador", trRaw("Clareador"), "", 80),
        PresetItem("refrescante", trRaw("Refrescante"), "", 80),
        PresetItem("toquio", trRaw("Tóquio"), "", 80),
        PresetItem("encantador", trRaw("Encantador"), "", 80),
        PresetItem("natural", trRaw("Natural"), "", 80),
    )

    val MODELO_PRESETS get() = listOf(
        PresetItem("nenhum", trRaw("Nenhum"), "", 0),
        PresetItem("natural", trRaw("Natural"), "", 80, "/retouch/images/portrait_model_clara.jpg"),
        PresetItem("glamour", trRaw("Glamour"), "", 80, "/retouch/images/portrait_model_elena.jpg"),
        PresetItem("selfie-hd", trRaw("Selfie HD"), "", 80, "/retouch/images/portrait_model_maya.jpg"),
        PresetItem("cinema", trRaw("Cinema"), "", 80),
    )

    val PORTRAIT_MODELS get() = listOf(
        PresetItem("clara", trRaw("Clara"), trRaw("Oliva natural"), 0, "/retouch/images/portrait_model_clara.jpg"),
        PresetItem("elena", trRaw("Elena"), trRaw("Pele clara"), 0, "/retouch/images/portrait_model_elena.jpg"),
        PresetItem("maya", trRaw("Maya"), trRaw("Tom dourado"), 0, "/retouch/images/portrait_model_maya.jpg"),
    )

    val CORPO_TOOLS get() = listOf(
        ToolItem("nenhum", trRaw("Desativado"), 0),
        ToolItem("afinar", trRaw("Afinar"), 60),
        ToolItem("alongar", trRaw("Alongar"), 65),
        ToolItem("ombros", trRaw("Ombros"), 55),
        ToolItem("cintura", trRaw("Cintura"), 60),
        ToolItem("cabeca", trRaw("Cabeça"), 50),
    )

    val FORMATO_TOOLS get() = listOf(
        ToolItem("nenhum", trRaw("Desativado"), 0),
        ToolItem("faceSlim", trRaw("Afinar rosto"), 50),
        ToolItem("eyeSize", trRaw("Olhos maiores"), 50),
        ToolItem("eyeWidth", trRaw("Largura do olho"), 50),
        ToolItem("eyeHeight", trRaw("Abertura do olho"), 50),
        ToolItem("noseThin", trRaw("Afinar nariz"), 50),
        ToolItem("noseBridge", trRaw("Ponte do nariz"), 50),
        ToolItem("noseWing", trRaw("Asas do nariz"), 50),
        ToolItem("mouthSize", trRaw("Tamanho da boca"), 50),
        ToolItem("mouthWidth", trRaw("Largura da boca"), 50),
        ToolItem("mouthHeight", trRaw("Lábios"), 50),
        ToolItem("chinSize", trRaw("Queixo"), 50),
        ToolItem("foreheadSize", trRaw("Testa"), 50),
        ToolItem("cheekThin", trRaw("Maçãs do rosto"), 50),
    )

    val MAKEUP_SUBCATEGORIES get() = listOf(
        "maquiagem-leve" to trRaw("Maquiagem leve"), "batom" to trRaw("Batom"), "corar" to trRaw("Corar"),
        "cor-do-he" to trRaw("Cor do hê"), "sombra" to trRaw("Sombra"), "delineado" to trRaw("Delineado"), "cilios" to trRaw("Cílios"),
    )

    // opções por subcategoria (id → label) — rótulos extraídos do skinPresets.ts
    val MAKEUP_OPTIONS: Map<String, List<Pair<String, String>>>  get() = mapOf(
        "maquiagem-leve" to listOf("nenhum" to trRaw("Nenhum"), "clareador" to trRaw("Clareador"), "nivel-visual" to trRaw("Nível visual"), "vermelho" to trRaw("Vermelho"), "pessego" to trRaw("Pêssego"), "rosa" to trRaw("Rosa"), "vinho" to trRaw("Vinho")),
        "batom" to listOf("nenhum" to trRaw("Nenhum"), "coral-batom" to trRaw("Coral")),
        "corar" to listOf("nenhum" to trRaw("Nenhum"), "pessego-corar" to trRaw("Pêssego"), "rosado" to trRaw("Rosado"), "coral" to trRaw("Coral"), "sardas-corar" to trRaw("Sardas")),
        "cor-do-he" to listOf("nenhum" to trRaw("Nenhum"), "natural-contorno" to trRaw("Natural"), "esculpido" to trRaw("Esculpido"), "luz-3d" to trRaw("Luz 3D"), "v-line-contorno" to trRaw("Rosto V")),
        "sombra" to listOf("nenhum" to trRaw("Nenhum"), "nu" to trRaw("Nu"), "centrico" to trRaw("Cêntrico"), "diario" to trRaw("Diário")),
        "delineado" to listOf("nenhum" to trRaw("Nenhum"), "marrom" to trRaw("Marrom"), "olhar-choroso" to trRaw("Olhar choroso")),
        "cilios" to listOf("nenhum" to trRaw("Nenhum"), "classico-delineado" to trRaw("Clássico"), "gatinho" to trRaw("Gatinho"), "suave-delineado" to trRaw("Suave"), "palpebra-dupla" to trRaw("Pálpebra"), "volume" to trRaw("Volume"), "alongado" to trRaw("Alongado"), "boneca-cilios" to trRaw("Boneca"), "lente-iris" to trRaw("Íris & Cílios")),
    )
