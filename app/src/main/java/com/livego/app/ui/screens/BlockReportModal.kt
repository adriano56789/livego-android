package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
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
import com.livego.app.ui.screens.icons.TrashIcon
import androidx.compose.foundation.border

data class BlockStatus(
    val canBlock: Boolean = true,
    val message: String = "",
    val reason: String = "",
    val restrictions: List<String> = emptyList(),
    val isLoading: Boolean = false
)

// Réplica de components/BlockReportModal.tsx — action sheet de bloqueio/relatório.
@Composable
fun BlockReportModal(
    isOpen: Boolean,
    blockStatus: BlockStatus? = null,
    onClose: () -> Unit = {},
    onDeleteMessages: (() -> Unit)? = null,
    onUnfriend: (() -> Unit)? = null,
    onBlock: () -> Unit = {},
    onReport: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!isOpen) return
    Box(modifier = modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.4f)).clickable { onClose() })
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .widthIn(max = 448.dp)
                .padding(horizontal = 8.dp)
                .padding(bottom = 24.dp)
        ) {
            // alerta anti-golpe
            if (blockStatus != null && !blockStatus.canBlock) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF78350F).copy(alpha = 0.8f))
                        .border(1.dp, Color(0xFFD97706), RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("⚠️", fontSize = 18.sp)
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(trRaw("Proteção anti-golpe"), color = Color(0xFFFCD34D), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(blockStatus.message, color = Color(0xFFFDE68A), fontSize = 12.sp)
                        Text(trRaw("Esta medida previne golpes e bloqueios abusivos após transações financeiras."), color = Color(0xFFFEF3C7).copy(alpha = 0.75f), fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF1C1C1E).copy(alpha = 0.9f))
            ) {
                if (onDeleteMessages != null) {
                    ActionRow(trRaw("Apagar Mensagens"), tint = Color(0xFFFD8B1F), icon = {
                        TrashIcon(modifier = Modifier.size(20.dp), tint = Color(0xFFFD8B1F))
                    }) { onDeleteMessages() }
                    Divider()
                }
                if (onUnfriend != null) {
                    ActionRow(trRaw("Remover amigo"), tint = Color.White) { onUnfriend() }
                    Divider()
                }
                val canBlock = blockStatus?.canBlock ?: true
                val loading = blockStatus?.isLoading ?: false
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = canBlock && !loading) { onBlock() }
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        loading -> Text(trRaw("Verificando..."), color = Color.Gray, fontSize = 18.sp)
                        !canBlock -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(trRaw("Bloquear"), color = Color(0xFFFF3B30), fontSize = 18.sp)
                            if (blockStatus?.reason?.isNotEmpty() == true) {
                                Text(blockStatus.reason, color = Color(0xFF9CA3AF), fontSize = 10.sp)
                            }
                        }
                        else -> Text(trRaw("Bloquear"), color = Color(0xFFFF3B30), fontSize = 18.sp)
                    }
                }
                Divider()
                ActionRow(trRaw("Relatório"), tint = Color.White) { onReport() }
                Divider()
                ActionRow(trRaw("Cancelar"), tint = Color.White, bold = true) { onClose() }
            }
        }
    }
}

@Composable
private fun ActionRow(label: String, tint: Color, bold: Boolean = false, icon: (@Composable () -> Unit)? = null, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 16.dp, horizontal = 16.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon?.invoke()
        if (icon != null) Spacer(Modifier.width(8.dp))
        Text(label, color = tint, fontSize = 18.sp, fontWeight = if (bold) FontWeight.Medium else FontWeight.Normal)
    }
}

@Composable
private fun Divider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF38383A)))
}
