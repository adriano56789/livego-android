package com.livego.app.ui.screens.live

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class AgeGatePhase { LOADING, CHALLENGE, ANALYZING, DOCUMENT, DOCUMENT_ANALYZING, SUBMITTING, FAILED, DENIED, ERROR, AUTH_REQUIRED }

/**
 * Réplica de components/live/AgeVerificationGate.tsx — overlay de verificação
 * de idade (desafio de vivacidade fullscreen + etapas documentais).
 * Design-only: a fase vem por parâmetro; a lógica de câmera/serviço fica no chamador.
 */
@Composable
fun AgeVerificationGate(
    open: Boolean,
    phase: AgeGatePhase = AgeGatePhase.LOADING,
    direction: String = "left",
    faceVisible: Boolean = false,
    progress: Float = 0f,
    flash: Boolean = false,
    failMessage: String = "",
    onVerified: () -> Unit = {},
    onExit: () -> Unit = {},
    onRequireAuth: () -> Unit = {},
    onRetry: () -> Unit = {},
    onDocumentPhoto: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    if (!open) return

    // ── Fase CHALLENGE: tela cheia estilo gov.br ──
    if (phase == AgeGatePhase.CHALLENGE) {
        Box(modifier.fillMaxSize().background(Color.Black)) {
            // vídeo (placeholder — câmera real vem do chamador)
            Box(Modifier.fillMaxSize().background(Color(0xFF111111)))
            // flash branco (prova de reflexo)
            if (flash) Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = 0.9f)))

            // oval + anel de progresso
            Box(Modifier.fillMaxWidth().padding(top = 110.dp), contentAlignment = Alignment.Center) {
                val ringColor = if (faceVisible) Color(0xFF34D399) else Color.White.copy(alpha = 0.5f)
                Box(Modifier.size(300.dp, 400.dp)) {
                    Box(Modifier.fillMaxSize().clip(androidx.compose.foundation.shape.RoundedCornerShape(50)).background(Color.Transparent).border(3.dp, ringColor, androidx.compose.foundation.shape.RoundedCornerShape(50)))
                    Canvas(Modifier.fillMaxSize()) {
                        val w = size.width; val h = size.height
                        drawOval(color = Color.White.copy(alpha = 0.18f), style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
                        drawArc(
                            color = if (faceVisible) Color(0xFF34D399) else Color(0xFF38BDF8),
                            startAngle = -90f, sweepAngle = progress * 360f,
                            useCenter = false, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }
            }
            // topo: label + botão sair
            Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(trRaw("Verificação de idade"), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                Spacer(Modifier.weight(1f))
                Box(Modifier.size(36.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.4f)).border(1.dp, Color.White.copy(alpha = 0.15f), CircleShape).clickable { onExit() }, contentAlignment = Alignment.Center) {
                    Text("✕", color = Color.White.copy(alpha = 0.8f), fontSize = 18.sp)
                }
            }
            // instrução embaixo
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(bottom = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                val text = when {
                    !faceVisible -> trRaw("Centralize o rosto no oval")
                    direction == "forward" -> trRaw("Aproxime o rosto")
                    direction == "back" -> trRaw("Afaste o rosto")
                    direction == "right" -> trRaw("Vire o rosto para a direita")
                    else -> trRaw("Vire o rosto para a esquerda")
                }
                Text(text, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(12.dp))
                Text(trRaw("Siga as instruções na tela"), color = Color.White.copy(alpha = 0.45f), fontSize = 12.sp)
            }
        }
        return
    }

    // ── Demais fases: card central ──
    Box(modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.85f)), contentAlignment = Alignment.Center) {
        Column(
            Modifier.fillMaxWidth(0.9f).clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF14141C).copy(alpha = 0.95f))
                .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(24.dp))
                .padding(bottom = 20.dp)
        ) {
            // header
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🔞", fontSize = 30.sp)
                Spacer(Modifier.height(4.dp))
                Text(trRaw("Verificação de idade"), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(4.dp))
                Text(trRaw("Confirme que você tem 18 anos ou mais para assistir."), color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp, textAlign = TextAlign.Center)
            }

            // conteúdo por fase
            when (phase) {
                AgeGatePhase.LOADING, AgeGatePhase.ANALYZING, AgeGatePhase.SUBMITTING -> {
                    Box(Modifier.fillMaxWidth().padding(20.dp).aspectRatio(4f / 3f).clip(RoundedCornerShape(16.dp)).background(Color.Black)) {
                        Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                            Box(Modifier.size(32.dp).clip(CircleShape).border(2.dp, Color.White.copy(alpha = 0.25f), CircleShape))
                            Spacer(Modifier.height(12.dp))
                            Text(
                                when (phase) {
                                    AgeGatePhase.LOADING -> trRaw("Preparando câmera...")
                                    AgeGatePhase.ANALYZING -> trRaw("Analisando idade...")
                                    else -> trRaw("Confirmando...")
                                },
                                color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp
                            )
                        }
                    }
                }
                AgeGatePhase.DOCUMENT -> {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🪪", fontSize = 30.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(trRaw("Foto do documento"), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(trRaw("Envie uma foto do RG, CNH ou passaporte."), color = Color.White.copy(alpha = 0.5f), fontSize = 11.sp, textAlign = TextAlign.Center)
                        if (failMessage.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Text(failMessage, color = Color(0xFFFCD34D), fontSize = 11.sp, textAlign = TextAlign.Center)
                        }
                        Spacer(Modifier.height(12.dp))
                        Box(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                .background(Brush.horizontalGradient(listOf(Color(0xFF9747FF), Color(0xFFBD00FF))))
                                .clickable { onDocumentPhoto() }.padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(trRaw("Tirar foto do documento"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                AgeGatePhase.DOCUMENT_ANALYZING -> {
                    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(36.dp).clip(CircleShape).border(2.dp, Color(0xFF38BDF8), CircleShape))
                        Spacer(Modifier.height(12.dp))
                        Text(trRaw("Lendo documento..."), color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                    }
                }
                AgeGatePhase.DENIED -> {
                    Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⛔", fontSize = 30.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(trRaw("Acesso bloqueado"), color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text(failMessage.ifEmpty { trRaw("Menor de idade confirmado.") }, color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
                AgeGatePhase.FAILED, AgeGatePhase.ERROR, AgeGatePhase.AUTH_REQUIRED -> {
                    Column(Modifier.fillMaxWidth().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (phase == AgeGatePhase.AUTH_REQUIRED) "👤" else "😕", fontSize = 30.sp)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            if (phase == AgeGatePhase.AUTH_REQUIRED) trRaw("Faça login para verificar sua idade")
                            else failMessage.ifEmpty { trRaw("Não foi possível concluir a verificação.") },
                            color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, textAlign = TextAlign.Center
                        )
                    }
                }
                else -> Unit
            }

            // ações
            Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (phase) {
                    AgeGatePhase.FAILED, AgeGatePhase.ERROR, AgeGatePhase.DENIED -> {
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF9747FF), Color(0xFFBD00FF)))).clickable { onRetry() }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                            Text(if (phase == AgeGatePhase.DENIED) trRaw("Tentar outro documento") else trRaw("Tentar novamente"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.1f)).clickable { onExit() }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                            Text(trRaw("Sair da live"), color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    AgeGatePhase.AUTH_REQUIRED -> {
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF9747FF), Color(0xFFBD00FF)))).clickable { onRequireAuth() }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                            Text(trRaw("Fazer login"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.1f)).clickable { onExit() }.padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
                            Text(trRaw("Sair da live"), color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    else -> {
                        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { onExit() }.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                            Text(trRaw("Cancelar e sair"), color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}
