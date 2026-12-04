package com.livego.app.services

// Réplica de services/updateResume.ts — retomada de transmissão após update.
// Web: módulo em memória (morre no reload). Android: mesmo comportamento —
// @Volatile em memória, marca fim intencional por 60s e retomada desiste.

private var encerradaEm = 0L

/** Marca que o host encerrou a transmissão agora (chamado pelo stopPublish). */
fun markBroadcastEnded() {
    encerradaEm = System.currentTimeMillis()
}

/** True se houve fim intencional de live nos últimos 60s (retomada desiste). */
fun broadcastJustEnded(): Boolean =
    encerradaEm != 0L && System.currentTimeMillis() - encerradaEm < 60_000
