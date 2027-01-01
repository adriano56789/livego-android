package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.LiveGoLogo

// Réplica de components/CreateAccountScreen.tsx — "Criar uma Conta do Google" (nome/sobrenome).
@Composable
fun CreateAccountScreen(
    onBack: () -> Unit = {},
    onNext: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }

    Box(modifier = modifier.fillMaxSize().background(Color.Black)) {
        // voltar
        BackIcon(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .size(24.dp)
                .clickable { onBack() },
            tint = Color(0xFFD1D5DB)
        )

        Column(
            modifier = Modifier.fillMaxSize().padding(24.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Spacer(Modifier.weight(0.4f))
            Column(modifier = Modifier.fillMaxWidth().widthIn(max = 384.dp)) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    LiveGoLogo(modifier = Modifier.size(width = 64.dp, height = 38.dp))
                }
                Spacer(Modifier.height(40.dp))
                Text(trRaw("Criar uma Conta do Google"), color = Color.White, fontSize = 30.sp)
                Spacer(Modifier.height(8.dp))
                Text(trRaw("Insira seu nome"), color = Color(0xFFD1D5DB), fontSize = 16.sp)
                Spacer(Modifier.height(40.dp))

                FloatingLabelField(trRaw("Nome"), firstName) { firstName = it }
                Spacer(Modifier.height(24.dp))
                FloatingLabelField(trRaw("Sobrenome (opcional)"), lastName) { lastName = it }
            }
            Spacer(Modifier.weight(0.6f))
            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 384.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onNext,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                    shape = RoundedCornerShape(6.dp),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Text(trRaw("Avançar"), color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun FloatingLabelField(label: String, value: String, onChange: (String) -> Unit) {
    val filled = value.isNotEmpty()
    Box {
        BasicTextField(
            value = value,
            onValueChange = onChange,
            singleLine = true,
            textStyle = LocalTextStyle.current.copy(color = Color.White, fontSize = 16.sp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 14.dp, bottom = 14.dp)
                .border(1.dp, Color(0xFF6B7280), RoundedCornerShape(4.dp))
                .padding(horizontal = 12.dp)
        )
        Text(
            label,
            color = if (filled) Color(0xFF60A5FA) else Color(0xFF9CA3AF),
            fontSize = if (filled) 12.sp else 16.sp,
            modifier = Modifier
                .align(if (filled) Alignment.TopStart else Alignment.CenterStart)
                .offset(x = 12.dp, y = if (filled) (-8).dp else 0.dp)
                .background(Color.Black)
                .padding(horizontal = 4.dp)
        )
    }
}
