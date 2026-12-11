package livego.services

import io.github.oshai.kotlinlogging.KotlinLogging

private val logger = KotlinLogging.logger {}

/**
 * Porta de src/services/mercadoPagoService.ts.
 * Não utilizado no backend nativo Kotlin; pagamentos via PandaBlue.
 */
object MercadoPagoService {
    fun isAvailable(): Boolean = false

    fun createPreference(amount: Double, description: String): Map<String, Any?> {
        logger.warn { "MercadoPagoService indisponível no backend nativo; use PandablueService" }
        return mapOf("error" to "MercadoPago indisponível; use PandaBlue", "available" to false)
    }
}
