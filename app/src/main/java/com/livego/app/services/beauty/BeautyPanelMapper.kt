package com.livego.app.services.beauty

/**
 * Converte o estado do painel de retouch (abas Beleza, Corpo, Formato,
 * Filtro e Maquiagem) nos valores usados pelo shader do HaishinKit.
 */
object BeautyPanelMapper {
    private const val PRESET_JOVEM = 0.85f
    private const val PRESET_TEXTURA = 0.7f
    private const val PRESET_REALISTA = 0.62f
    private const val PRESET_CLASSICO = 0.68f
    private const val PRESET_FOCO_SUAVE = 0.95f

    private fun Int.norm(): Float = (coerceIn(0, 100)) / 100f

    fun map(
        preset: String?,
        skinIntensity: Int,
        belezaLevels: Map<String, Int>,
        filter: String,
        filterIntensity: Int,
        makeupSelections: Map<String, String>,
        makeupIntensities: Map<String, Int>,
        corpoLevels: Map<String, Int>,
        formatoLevels: Map<String, Int>,
        isBefore: Boolean,
    ): BeautyParams {
        if (isBefore) return BeautyParams()

        val skin = skinIntensity.norm()
        val presetBase = when (preset) {
            "jovem" -> PRESET_JOVEM
            "textura" -> PRESET_TEXTURA
            "realista" -> PRESET_REALISTA
            "classico" -> PRESET_CLASSICO
            "foco-suave" -> PRESET_FOCO_SUAVE
            else -> 0f
        }

        val iluminar = (belezaLevels["iluminar"] ?: 0).norm()
        val bronze = (belezaLevels["bronze"] ?: 0).norm()
        val belezaIa = (belezaLevels["beleza-ia"] ?: 0).norm()
        val brilho = (belezaLevels["brilho-na-pele"] ?: 0).norm()
        val peleClara = (belezaLevels["pele-clara"] ?: 0).norm()

        val filterIndex = when (filter) {
            "clareador" -> 1
            "refrescante" -> 2
            "toquio" -> 3
            "encantador" -> 4
            "natural" -> 5
            else -> 0
        }
        val filterAmount = if (filterIndex == 0) 0f else filterIntensity.norm() * 0.8f

        val batom = makeupIntensities["batom"]?.norm() ?: 0f
        val maquiagemLeve = makeupIntensities["maquiagem-leve"]?.norm() ?: 0f
        val corar = makeupIntensities["corar"]?.norm() ?: 0f
        val contorno = makeupIntensities["cor-do-he"]?.norm() ?: 0f

        val hasBatom = (makeupSelections["batom"] ?: "nenhum") != "nenhum"
        val hasMakeup = (makeupSelections["maquiagem-leve"] ?: "nenhum") != "nenhum"
        val hasBlush = (makeupSelections["corar"] ?: "nenhum") != "nenhum"
        val hasContour = (makeupSelections["cor-do-he"] ?: "nenhum") != "nenhum"

        val afinar = (corpoLevels["afinar"] ?: 0).norm()
        val alongar = (corpoLevels["alongar"] ?: 0).norm()
        val ombros = (corpoLevels["ombros"] ?: 0).norm()
        val cintura = (corpoLevels["cintura"] ?: 0).norm()
        val cabeca = (corpoLevels["cabeca"] ?: 0).norm()

        val faceSlim = (formatoLevels["faceSlim"] ?: 0).norm()
        val chin = (formatoLevels["chinSize"] ?: 0).norm()
        val mouth = (formatoLevels["mouthSize"] ?: 0).norm()

        val smooth = (
            presetBase * skin +
                belezaIa * 0.45f +
                (belezaLevels["suavizar-pele"]?.let { it.norm() * 0.5f } ?: 0f)
            ).coerceIn(0f, 1f)

        val whiten = (iluminar * 0.45f + peleClara * 0.6f).coerceIn(0f, 1f)
        val warm = (bronze * 0.65f).coerceIn(0f, 1f)
        val rosy = (
            brilho * 0.35f +
                if (preset == "jovem") 0.2f else 0f +
                if (preset == "foco-suave") 0.15f else 0f
            ).coerceIn(0f, 1f)
        val highlight = (brilho * 0.5f + belezaIa * 0.2f).coerceIn(0f, 1f)

        val brightness = (whiten * 0.12f + if (filterIndex == 1) filterAmount * 0.1f else 0f)
            .coerceIn(-0.3f, 0.3f)
        val contrast = when (filterIndex) {
            2 -> filterAmount * 0.12f
            3 -> filterAmount * 0.08f
            5 -> -filterAmount * 0.06f
            else -> 0f
        }.coerceIn(-0.3f, 0.3f)
        val saturation = when (filterIndex) {
            2 -> filterAmount * 0.22f
            3 -> -filterAmount * 0.1f
            4 -> filterAmount * 0.15f
            5 -> -filterAmount * 0.05f
            else -> 0f
        }.coerceIn(-0.5f, 0.5f)

        val lip = if (hasBatom || hasMakeup) {
            (batom * 0.75f + maquiagemLeve * 0.5f).coerceIn(0f, 1f)
        } else {
            0f
        }
        val blush = if (hasBlush) corar * 0.7f else if (hasContour) contorno * 0.25f else 0f

        val slimX = (1f - afinar * 0.09f - ombros * 0.05f - cintura * 0.06f -
            cabeca * 0.03f - faceSlim * 0.05f).coerceIn(0.7f, 1f)
        val slimY = (1f + alongar * 0.07f + chin * 0.02f - mouth * 0.01f).coerceIn(1f, 1.15f)

        return BeautyParams(
            smooth = smooth,
            whiten = whiten,
            rosy = rosy,
            warm = warm,
            highlight = highlight,
            brightness = brightness,
            contrast = contrast,
            saturation = saturation,
            filterIndex = filterIndex,
            filterAmount = filterAmount,
            lip = lip,
            blush = blush,
            slimX = slimX,
            slimY = slimY,
        )
    }
}
