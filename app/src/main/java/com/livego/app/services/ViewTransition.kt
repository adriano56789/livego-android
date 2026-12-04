package com.livego.app.services

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

// Réplica de services/viewTransition.ts — no Android a navegação Compose já
// é instantânea com SharedElement/transitions; aqui fica o prefetchScreen
// (baixa o "chunk" da próxima tela = warm-up de dados/imagens) com a mesma
// semântica idempotente do web.

private val prefetched = mutableSetOf<String>()
private val loaders = mutableMapOf<String, suspend () -> Unit>()

/** Registra o loader de uma tela (equivalente ao import() lazy do web). */
fun registerScreenLoader(key: String, loader: suspend () -> Unit) {
    loaders[key] = loader
}

/** Prefetch no ponteiro — idempotente, sem efeito colateral. */
fun prefetchScreen(key: String, scope: kotlinx.coroutines.CoroutineScope) {
    if (!prefetched.add(key)) return
    val load = loaders[key] ?: run { prefetched.remove(key); return }
    scope.launch(Dispatchers.IO) {
        try { load() } catch (_: Exception) { prefetched.remove(key) }
    }
}
