package com.livego.app.services.beauty

import com.haishinkit.graphics.effect.VideoEffect
import com.haishinkit.graphics.glsl.ShaderStage
import com.haishinkit.graphics.glsl.Uniform

/**
 * Efeito de embelezamento aplicado no pipeline OpenGL do HaishinKit
 * (MediaMixer/VideoEffect). Um único shader cobre os controles do painel
 * de retouch do app: pele, filtro, maquiagem, corpo e formato.
 *
 * O shader está em assets/shaders/livego-beauty.frag. Cada propriedade
 * @Uniform vira um uniform do GLSL com o mesmo nome.
 */
class BeautyVideoEffect : VideoEffect {
    override val name: String = "livego-beauty"

    /** Suavização da pele (mistura de desfoque). 0 = desligado. */
    @Uniform(binding = 0, shaderStage = ShaderStage.FRAGMENT)
    var smooth: Float = 0f

    /** Clareamento porcelana (Iluminar / Pele clara). */
    @Uniform(binding = 1, shaderStage = ShaderStage.FRAGMENT)
    var whiten: Float = 0f

    /** Tom rosado (Brilho na pele). */
    @Uniform(binding = 2, shaderStage = ShaderStage.FRAGMENT)
    var rosy: Float = 0f

    /** Bronzeado dourado (Bronze / Clássico). */
    @Uniform(binding = 3, shaderStage = ShaderStage.FRAGMENT)
    var warm: Float = 0f

    /** Realce de luz (Beleza IA / Brilho na pele). */
    @Uniform(binding = 4, shaderStage = ShaderStage.FRAGMENT)
    var highlight: Float = 0f

    /** Brilho global (-0,3 a 0,3). */
    @Uniform(binding = 5, shaderStage = ShaderStage.FRAGMENT)
    var brightness: Float = 0f

    /** Contraste global (-0,3 a 0,3). */
    @Uniform(binding = 6, shaderStage = ShaderStage.FRAGMENT)
    var contrast: Float = 0f

    /** Saturação global (-0,5 a 0,5). */
    @Uniform(binding = 7, shaderStage = ShaderStage.FRAGMENT)
    var saturation: Float = 0f

    /** 0 = nenhum, 1 = clareador, 2 = refrescante, 3 = tóquio, 4 = encantador, 5 = natural. */
    @Uniform(binding = 8, shaderStage = ShaderStage.FRAGMENT)
    var filterIndex: Int = 0

    /** Intensidade do filtro (0 a 1). */
    @Uniform(binding = 9, shaderStage = ShaderStage.FRAGMENT)
    var filterAmount: Float = 0f

    /** Batom (0 a 1). */
    @Uniform(binding = 10, shaderStage = ShaderStage.FRAGMENT)
    var lip: Float = 0f

    /** Corar (0 a 1). */
    @Uniform(binding = 11, shaderStage = ShaderStage.FRAGMENT)
    var blush: Float = 0f

    /** Encolhimento horizontal (Afinar / Cintura). 1 = neutro. */
    @Uniform(binding = 12, shaderStage = ShaderStage.FRAGMENT)
    var slimX: Float = 1f

    /** Alongamento vertical (Alongar). 1 = neutro. */
    @Uniform(binding = 13, shaderStage = ShaderStage.FRAGMENT)
    var slimY: Float = 1f

    fun apply(params: BeautyParams) {
        smooth = params.smooth
        whiten = params.whiten
        rosy = params.rosy
        warm = params.warm
        highlight = params.highlight
        brightness = params.brightness
        contrast = params.contrast
        saturation = params.saturation
        filterIndex = params.filterIndex
        filterAmount = params.filterAmount
        lip = params.lip
        blush = params.blush
        slimX = params.slimX
        slimY = params.slimY
    }

    fun reset() = apply(BeautyParams())

    val isNeutral: Boolean
        get() =
            smooth == 0f && whiten == 0f && rosy == 0f && warm == 0f && highlight == 0f &&
                brightness == 0f && contrast == 0f && saturation == 0f && filterIndex == 0 &&
                lip == 0f && blush == 0f && slimX == 1f && slimY == 1f
}
