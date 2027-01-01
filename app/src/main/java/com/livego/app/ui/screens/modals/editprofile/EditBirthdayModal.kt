package com.livego.app.ui.screens.modals.editprofile

import com.livego.app.ui.screens.i18n.trRaw

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Calendar

/** Réplica de components/modals/edit-profile/EditBirthdayModal.tsx — só design. */
@Composable
fun EditBirthdayModal(
    isOpen: Boolean,
    initialValue: String = "",
    onClose: () -> Unit = {},
    onSave: (String) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var day by remember { mutableStateOf(1) }
    var month by remember { mutableStateOf(1) }
    var year by remember { mutableStateOf(Calendar.getInstance().get(Calendar.YEAR) - 18) }

    LaunchedEffect(isOpen, initialValue) {
        if (isOpen) {
            val parts = initialValue.split("/")
            if (parts.size == 3) {
                day = parts[0].toIntOrNull() ?: 1
                month = parts[1].toIntOrNull() ?: 1
                year = parts[2].toIntOrNull() ?: (Calendar.getInstance().get(Calendar.YEAR) - 18)
            } else {
                day = 1; month = 1
                year = Calendar.getInstance().get(Calendar.YEAR) - 18
            }
        }
    }
    if (!isOpen) return

    val maxDay = daysInMonth(year, month)
    if (day > maxDay) day = maxDay

    val monthNames = listOf(trRaw("Jan"), trRaw("Fev"), trRaw("Mar"), trRaw("Abr"), trRaw("Mai"), trRaw("Jun"), trRaw("Jul"), trRaw("Ago"), trRaw("Set"), trRaw("Out"), trRaw("Nov"), trRaw("Dez"))
    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
    val dayOptions = (1..maxDay).map { it.toString() to it.toString() }
    val monthOptions = (1..12).map { it.toString() to monthNames[it - 1] }
    val yearOptions = (0 until 100).map { (currentYear - 18 - it).toString() to (currentYear - 18 - it).toString() }

    EditProfileModalShell(title = trRaw("Data de nascimento"), onClose = onClose, modifier = modifier) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(trRaw("Dia"), color = Color(0xFF9CA3AF), fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                EditProfileDropdown(day.toString(), dayOptions, { day = it.toInt() })
            }
            Column(Modifier.weight(1f)) {
                Text(trRaw("Mês"), color = Color(0xFF9CA3AF), fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                EditProfileDropdown(month.toString(), monthOptions, { month = it.toInt() })
            }
            Column(Modifier.weight(1f)) {
                Text(trRaw("Ano"), color = Color(0xFF9CA3AF), fontSize = 12.sp)
                Spacer(Modifier.height(4.dp))
                EditProfileDropdown(year.toString(), yearOptions, { year = it.toInt() })
            }
        }
        Spacer(Modifier.height(24.dp))
        ModalCancelSaveButtons(onCancel = onClose, onSave = {
            onSave("${day.toString().padStart(2, '0')}/${month.toString().padStart(2, '0')}/$year")
        })
    }
}

private fun daysInMonth(year: Int, month: Int): Int {
    val leap = (year % 4 == 0 && year % 100 != 0) || year % 400 == 0
    return when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (leap) 29 else 28
        else -> 31
    }
}
