package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Réplica de components/live/EndStreamConfirmationModal.tsx.
 *
 * Título/descrição/botões mudam quando é uma batalha PK (isPK) e o botão de
 * confirmar fica desabilitado/"Encerrando..." enquanto o encerramento roda.
 */
@Composable
fun EndStreamConfirmationModal(
    visible: Boolean = true,
    isPK: Boolean = false,
    disabled: Boolean = false,
    onCancel: () -> Unit = {},
    onConfirm: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (!visible) return

    Box(
        modifier = modifier.fillMaxSize().clickable { onCancel() },
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp).clip(RoundedCornerShape(16.dp))
                .background(Color(0xE6131124))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp))
                .padding(32.dp)
                .clickable {},
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                if (isPK) trRaw("Sair da Batalha?") else trRaw("Encerrar Transmissão?"),
                color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            Text(
                if (isPK) trRaw("Tem certeza que quer sair da batalha de PK?")
                else trRaw("Tem certeza que deseja encerrar a transmissão? Esta ação não pode ser desfeita."),
                color = Color(0xFFD1D5DB), fontSize = 14.sp
            )
            Spacer(Modifier.height(32.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(if (disabled) Color(0xFFDC2626).copy(alpha = 0.6f) else Color(0xFFDC2626))
                    .clickable(enabled = !disabled) { onConfirm() }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    if (disabled) trRaw("Encerrando...") else if (isPK) trRaw("Sair") else trRaw("Encerrar"),
                    color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(Modifier.height(12.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF3C3C3E))
                    .clickable { onCancel() }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(trRaw("Cancelar"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
