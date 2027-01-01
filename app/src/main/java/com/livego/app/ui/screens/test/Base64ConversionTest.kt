package com.livego.app.ui.screens.test

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.ui.CardContent
import com.livego.app.ui.screens.ui.UiButton
import com.livego.app.ui.screens.ui.UiButtonSize
import com.livego.app.ui.screens.ui.UiButtonVariant
import com.livego.app.ui.screens.ui.UiCard

/** Réplica de components/test/Base64ConversionTest.tsx — tela de testes dev (design-only). */

data class TestCard(val title: String, val description: String, val onRun: () -> Unit = {})
data class TestResult(val test: String, val status: String, val message: String)

private val TEST_CARDS = listOf(
    TestCard("Detecção Base64", "Verifica detecção de imagens Base64"),
    TestCard("Conversão Individual", "Testa conversão de uma imagem"),
    TestCard("Processamento Usuário", "Processa usuário completo"),
    TestCard("Cache/Invalidação", "Testa sistema de cache"),
    TestCard("Suporte AVIF", "Testa conversão de arquivos AVIF"),
    TestCard("Processamento Hook", "Testa hook useImageCache"),
)

@Composable
fun Base64ConversionTest(
    modifier: Modifier = Modifier,
    isRunning: Boolean = false,
    results: List<TestResult> = emptyList(),
    onRunAll: () -> Unit = {},
    onClear: () -> Unit = {},
    onRunCard: (Int) -> Unit = {},
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF030712))
            .verticalScroll(rememberScrollState())
            .padding(24.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(trRaw("Teste: Sistema Base64 → URL"), color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                UiButton(onClick = onClear, variant = UiButtonVariant.Ghost, enabled = !isRunning) { Text(trRaw("Limpar")) }
                UiButton(onClick = onRunAll, enabled = !isRunning) { Text(if (isRunning) trRaw("Executando...") else trRaw("Executar Todos")) }
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxWidth().padding(top = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            userScrollEnabled = false
        ) {
            items(TEST_CARDS.size) { i ->
                val card = TEST_CARDS[i]
                UiCard {
                    CardContent(Modifier.padding(vertical = 8.dp)) {
                        Column {
                            Text(card.title, color = Color.White, fontWeight = FontWeight.Medium)
                            Text(card.description, color = Color(0xFF9CA3AF), fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp, bottom = 12.dp))
                            UiButton(onClick = { onRunCard(i) }, size = UiButtonSize.Sm, enabled = !isRunning) { Text(trRaw("Executar")) }
                        }
                    }
                }
            }
        }

        if (results.isNotEmpty()) {
            Text(trRaw("Resultados"), color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 32.dp))
            results.forEach { r ->
                UiCard(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text(r.test, color = Color.White, fontWeight = FontWeight.Medium)
                        Text("${r.status}: ${r.message}", color = Color(0xFF9CA3AF), fontSize = 14.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        }
    }
}
