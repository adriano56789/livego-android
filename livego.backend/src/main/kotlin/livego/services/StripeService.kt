package livego.services

import io.github.oshai.kotlinlogging.KotlinLogging

private val logger = KotlinLogging.logger {}

/**
 * Porta de src/services/stripeService.ts.
 *
 * No backend nativo Kotlin, pagamentos são processados pelo PandaBlue
 * (PandablueService). Este service é mantido apenas para compatibilidade
 * de nome e retorna indisponível, espelhando o comportamento do web
 * quando Stripe não está configurado.
 */
object StripeService {
    fun isAvailable(): Boolean = false

    fun createPaymentIntent(amount: Long, currency: String = "brl"): Map<String, Any?> {
        logger.warn { "StripeService indisponível no backend nativo; use PandablueService" }
        return mapOf("error" to "Stripe indisponível; use PandaBlue", "available" to false)
    }

    fun handleWebhook(payload: String, signature: String?): Map<String, Any?> {
        logger.warn { "Stripe webhook não processado no backend nativo" }
        return mapOf("received" to false, "reason" to "stripe not available")
    }
}
