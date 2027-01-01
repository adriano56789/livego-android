package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.CheckIcon
import com.livego.app.ui.screens.icons.CloseIcon

// Réplica de components/BasicInfoScreen.tsx — informações básicas (data de nascimento + gênero)

private val monthLabels get() = listOf(
    "1" to trRaw("Janeiro"), "2" to trRaw("Fevereiro"), "3" to trRaw("Março"), "4" to trRaw("Abril"),
    "5" to trRaw("Maio"), "6" to trRaw("Junho"), "7" to trRaw("Julho"), "8" to trRaw("Agosto"),
    "9" to trRaw("Setembro"), "10" to trRaw("Outubro"), "11" to trRaw("Novembro"), "12" to trRaw("Dezembro")
)
private val genderLabels get() = listOf(
    "female" to trRaw("Feminino"), "male" to trRaw("Masculino"),
    "not_specified" to trRaw("Prefiro não dizer"), "custom" to trRaw("Personalizado")
)

@Composable
fun BasicInfoScreen(onBack: () -> Unit = {}, onNext: () -> Unit = {}, modifier: Modifier = Modifier) {
    var day by remember { mutableStateOf("") }
    var month by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var gender by remember { mutableStateOf("") }
    var monthModal by remember { mutableStateOf(false) }
    var genderModal by remember { mutableStateOf(false) }

    val isFormValid = day.isNotBlank() && month.isNotEmpty() && year.isNotBlank() && gender.isNotEmpty()

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .padding(top = 64.dp, bottom = 32.dp)
        ) {
            Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                Column(modifier = Modifier.fillMaxWidth().widthIn(max = 448.dp)) {
                    Text(trRaw("Google"), color = Color.White, fontSize = 24.sp)
                    Spacer(Modifier.height(32.dp))
                    Text(trRaw("Informações básicas"), color = Color.White, fontSize = 30.sp)
                    Spacer(Modifier.height(8.dp))
                    Text(trRaw("Digite sua data de nascimento e gênero"), color = Color(0xFF9CA3AF), fontSize = 16.sp)
                    Spacer(Modifier.height(32.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        WebInput(value = day, onValueChange = { day = it }, placeholder = trRaw("Dia"), modifier = Modifier.weight(1f))
                        // select Mês
                        Box(modifier = Modifier.weight(1f)) {
                            SelectButton(
                                label = monthLabels.firstOrNull { it.first == month }?.second ?: trRaw("Mês"),
                                filled = month.isNotEmpty(),
                                onClick = { monthModal = true }
                            )
                        }
                        WebInput(value = year, onValueChange = { year = it }, placeholder = trRaw("Ano"), modifier = Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(16.dp))
                    SelectButton(
                        label = genderLabels.firstOrNull { it.first == gender }?.second ?: trRaw("Gênero"),
                        filled = gender.isNotEmpty(),
                        onClick = { genderModal = true }
                    )
                    Spacer(Modifier.height(24.dp))
                    Text(
                        trRaw("Por que pedimos informações de data de nascimento e gênero"),
                        color = Color(0xFF60A5FA), fontSize = 14.sp, fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { }.padding(4.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 448.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onNext,
                    enabled = isFormValid,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF8AB4F8),
                        disabledContainerColor = Color(0xFF3C4043)
                    ),
                    shape = RoundedCornerShape(4.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Text(trRaw("Avançar"), color = if (isFormValid) Color.Black else Color(0xFF6B7280), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (monthModal) {
            WebSelectionModal(
                title = trRaw("Selecionar mês"),
                options = monthLabels,
                current = month,
                onSelect = { month = it; monthModal = false },
                onClose = { monthModal = false }
            )
        }
        if (genderModal) {
            WebSelectionModal(
                title = trRaw("Selecione seu gênero"),
                options = genderLabels,
                current = gender,
                onSelect = { gender = it; genderModal = false },
                onClose = { genderModal = false }
            )
        }
    }
}

@Composable
private fun WebInput(value: String, onValueChange: (String) -> Unit, placeholder: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier) {
        androidx.compose.foundation.text.BasicTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 16.sp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp)
                .border(1.dp, Color(0xFF4B5563), RoundedCornerShape(4.dp))
                .padding(horizontal = 16.dp)
        )
        if (value.isEmpty()) {
            Text(placeholder, color = Color(0xFF9CA3AF), fontSize = 16.sp,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 16.dp))
        }
    }
}

@Composable
private fun SelectButton(label: String, filled: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, Color(0xFF4B5563), RoundedCornerShape(4.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Text(label, color = if (filled) Color.White else Color(0xFF9CA3AF), fontSize = 16.sp)
        // seta do select (svg M6 8l4 4 4-4)
        CanvasArrow(modifier = Modifier.align(Alignment.CenterEnd))
    }
}

@Composable
private fun CanvasArrow(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier.size(20.dp)) {
        val p = androidx.compose.ui.graphics.Path().apply {
            moveTo(size.width * 0.25f, size.height * 0.35f)
            lineTo(size.width * 0.5f, size.height * 0.65f)
            lineTo(size.width * 0.75f, size.height * 0.35f)
        }
        drawPath(p, color = Color(0xFF9CA3AF), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round))
    }
}

// Bottom sheet de seleção — réplica do SelectionModal interno do BasicInfoScreen.tsx
@Composable
fun WebSelectionModal(
    title: String,
    options: List<Pair<String, String>>,
    current: String,
    onSelect: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.6f))
            .clickable { onClose() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 448.dp)
                .heightIn(max = 560.dp)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(Color(0xFF1C1C1E))
                .clickable(enabled = false) {}
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                CloseIcon(modifier = Modifier.size(24.dp).clickable { onClose() }, tint = Color(0xFFD1D5DB))
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.1f))
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                options.forEach { (value, label) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(value) }
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(label, color = Color.White, fontSize = 16.sp)
                        if (current == value) {
                            CheckIcon(modifier = Modifier.size(20.dp), tint = Color(0xFF60A5FA))
                        }
                    }
                }
            }
        }
    }
}
