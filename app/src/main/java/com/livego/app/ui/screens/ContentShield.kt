package com.livego.app.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// Réplica de components/ContentShield.tsx — é o mesmo componente ContentWatermark
// (marca d'água dinâmica com ID do usuário). Delega para a implementação existente.
@Composable
fun ContentShield(
    userId: String = "",
    intervalMs: Long = 25000,
    modifier: Modifier = Modifier
) {
    ContentWatermark(userId = userId, modifier = modifier)
}
