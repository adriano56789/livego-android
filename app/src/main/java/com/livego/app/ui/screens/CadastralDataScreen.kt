package com.livego.app.ui.screens

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.livego.app.ui.screens.icons.BackIcon
import com.livego.app.ui.screens.icons.BrazilFlagIcon

// Réplica de components/CadastralDataScreen.tsx — dados cadastrais (nome + CPF/CNPJ).
@Composable
fun CadastralDataScreen(
    existingName: String = "",
    existingDocType: String = "cpf", // cpf|cnpj
    existingDoc: String = "",
    isSaving: Boolean = false,
    onClose: () -> Unit = {},
    onSave: (name: String, docType: String, document: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf(existingName) }
    var docType by remember { mutableStateOf(existingDocType) }
    var document by remember { mutableStateOf(existingDoc) }

    Column(modifier = modifier.fillMaxSize().background(Color(0xFF0F1015))) {
        // header
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).padding(vertical = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.clickable { onClose() }.padding(4.dp)) {
                BackIcon(modifier = Modifier.size(20.dp), tint = Color(0xFFD1D5DB))
            }
            Text(trRaw("Dados cadastrais"), color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 8.dp))
        }

        Column(modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(24.dp)) {
            // card informativo
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color(0xFF1B1C21)).border(1.dp, Color(0xFF1CB15F).copy(alpha = 0.2f), RoundedCornerShape(12.dp)).padding(16.dp)
            ) {
                Text(trRaw("Identificação"), color = Color(0xFF1CB15F), fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(trRaw("Informe seus dados para verificação. Essas informações são usadas apenas para segurança da conta."), color = Color(0xFF8E9196), fontSize = 13.sp, modifier = Modifier.padding(top = 4.dp))
            }

            // nome completo
            Column {
                FieldLabel(trRaw("Nome completo"), required = true)
                Spacer(Modifier.height(8.dp))
                WebInput(name, { name = it }, trRaw("Seu nome completo"), KeyboardType.Text)
            }

            // tipo de documento
            Column {
                FieldLabel(trRaw("Documento"), required = true)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    DocTypeButton(trRaw("CPF"), "🇧🇷", docType == trRaw("cpf"), Modifier.weight(1f)) { docType = "cpf"; document = "" }
                    DocTypeButton(trRaw("CNPJ"), "🇧🇷", docType == trRaw("cnpj"), Modifier.weight(1f)) { docType = "cnpj"; document = "" }
                }
                Spacer(Modifier.height(12.dp))
                WebInput(
                    document, { v -> document = maskDocument(v, docType) },
                    if (docType == "cpf") "000.000.000-00" else "00.000.000/0000-00",
                    KeyboardType.Number
                )
            }
        }

        // footer
        Box(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(if (isSaving) Color(0xFF4B5563) else Color(0xFF1CB15F))
                    .clickable(enabled = !isSaving) { onSave(name, docType, document) },
                contentAlignment = Alignment.Center
            ) {
                Text(if (isSaving) trRaw("Salvando...") else trRaw("Salvar e continuar"), color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun FieldLabel(text: String, required: Boolean = false) {
    Text(text + if (required) " *" else "", color = Color(0xFF8E9196), fontSize = 12.sp, fontWeight = FontWeight.Bold)
}

@Composable
private fun DocTypeButton(label: String, flag: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) Color(0xFF1CB15F) else Color(0xFF18191E))
            .then(if (!selected) Modifier.border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)) else Modifier)
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(flag, fontSize = 14.sp)
        Spacer(Modifier.width(8.dp))
        Text(label, color = if (selected) Color.White else Color(0xFF8E9196), fontSize = 13.sp, fontWeight = FontWeight.Bold)
    }
}

private fun maskDocument(value: String, type: String): String {
    val digits = value.filter { it.isDigit() }.take(if (type == "cpf") 11 else 14)
    return if (type == "cpf") {
        digits
            .replace(Regex("^(\\d{3})(\\d)"), "$1.$2")
            .replace(Regex("^(\\d{3})\\.(\\d{3})(\\d)"), "$1.$2.$3")
            .replace(Regex("^(\\d{3})\\.(\\d{3})\\.(\\d{3})(\\d)"), "$1.$2.$3-$4")
    } else {
        digits
            .replace(Regex("^(\\d{2})(\\d)"), "$1.$2")
            .replace(Regex("^(\\d{2})\\.(\\d{3})(\\d)"), "$1.$2.$3")
            .replace(Regex("^(\\d{2})\\.(\\d{3})\\.(\\d{3})(\\d)"), "$1.$2.$3/$4")
            .replace(Regex("^(\\d{2})\\.(\\d{3})\\.(\\d{3})/(\\d{4})(\\d)"), "$1.$2.$3/$4-$5")
    }
}

@Composable
private fun WebInput(value: String, onChange: (String) -> Unit, placeholder: String, keyboardType: KeyboardType) {
    androidx.compose.foundation.text.BasicTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1B1C21))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
            .padding(16.dp),
        textStyle = androidx.compose.ui.text.TextStyle(color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        decorationBox = { inner ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (value.isEmpty()) Text(placeholder, color = Color(0xFF5A5C63), fontSize = 14.sp)
                inner()
            }
        }
    )
}
