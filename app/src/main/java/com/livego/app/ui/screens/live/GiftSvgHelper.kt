package com.livego.app.ui.screens.live

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.livego.app.ui.screens.icons.*

/**
 * Réplica de components/live/GiftSvgHelper.tsx — mapa nome do presente → ícone SVG.
 * No Android os ícones já são composables; este helper resolve o componente certo.
 */
object GiftSvgHelper {
    /** Overrides de ícone por id (pacote ZEGO). */
    val ICON_OVERRIDES = mapOf(
        "caixa_de_musica" to "/gifts/caixa_de_musica.svg",
        "foguete" to "/gifts/foguete.svg",
        "coracao" to "/gifts/coracao.svg",
        "asas_de_anjo" to "/gifts/asas_de_anjo.png",
    )

    /** Nomes que possuem SVG dedicado (mesmo mapa de GiftIconFor). */
    private val SVG_NAMES = setOf(
        "Rosa", "Flor", "Rosca", "Balão", "Chocolate", "Batom", "Café",
        "Hambúrguer", "Perfume", "Pizza", "Pirulito", "Jato Privado",
        "Foguete", "Anel", "Fênix", "Leão", "Supercarro", "Dragão",
        "Castelo", "Iate", "Galáxia", "Coroa Real", "Coroa",
        "Diamante Azul", "Carro Esportivo", "Carro", "Universos",
        "Universo", "Helicóptero", "Planeta", "Ilha Privada",
    )

    /** True quando há SVG local para o nome (espelha o NAME_TO_SVG_MAP web). */
    fun hasSvg(name: String): Boolean = name in SVG_NAMES

    /** Resolve o ícone pelo nome do presente (fallback: GiftIcon). */
    @Composable
    fun GiftIconFor(name: String, modifier: Modifier = Modifier.size(40.dp)) {
        when (name) {
            "Rosa" -> RosaGiftIcon(modifier)
            "Flor" -> FlorGiftIcon(modifier)
            "Rosca" -> RoscaGiftIcon(modifier)
            "Balão" -> BalaoGiftIcon(modifier)
            "Chocolate" -> ChocolateGiftIcon(modifier)
            "Batom" -> BatomGiftIcon(modifier)
            "Café" -> CafeGiftIcon(modifier)
            "Hambúrguer" -> HamburguerGiftIcon(modifier)
            "Perfume" -> PerfumeGiftIcon(modifier)
            "Pizza" -> PizzaGiftIcon(modifier)
            "Pirulito" -> PirulitoGiftIcon(modifier)
            "Jato Privado", "Foguete" -> PrivateJetGiftIcon(modifier)
            "Anel" -> RingGiftIcon(modifier)
            "Fênix" -> PhoenixGiftIcon(modifier)
            "Leão" -> LionGiftIcon(modifier)
            "Supercarro" -> SuperCarGiftIcon(modifier)
            "Dragão" -> DragonGiftIcon(modifier)
            "Castelo" -> CastleGiftIcon(modifier)
            "Iate" -> YachtGiftIcon(modifier)
            "Galáxia" -> GalaxyGiftIcon(modifier)
            "Coroa Real", "Coroa" -> KingsCrownGiftIcon(modifier)
            "Diamante Azul" -> PremiumDiamondGiftIcon(modifier)
            "Carro Esportivo", "Carro" -> SportsCarGiftIcon(modifier)
            "Universos", "Universo" -> UniverseGiftIcon(modifier)
            "Helicóptero" -> HelicopterGiftIcon(modifier)
            "Planeta" -> PlanetGiftIcon(modifier)
            "Ilha Privada" -> PrivateIslandGiftIcon(modifier)
            else -> GiftIcon(modifier)
        }
    }
}
