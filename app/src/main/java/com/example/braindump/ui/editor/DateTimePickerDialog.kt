package com.example.braindump.ui.editor

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.braindump.ui.theme.Accent
import com.example.braindump.ui.theme.AccentContent
import com.example.braindump.ui.theme.DmSans
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateTimePickerDialog(
    initialMs: Long?,
    onConfirm: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    var step by remember { mutableIntStateOf(0) } // 0 = date, 1 = time

    val dateState = rememberDatePickerState(
        initialSelectedDateMillis = initialMs ?: System.currentTimeMillis()
    )

    val initCal = remember {
        Calendar.getInstance().apply {
            timeInMillis = initialMs ?: System.currentTimeMillis()
        }
    }
    val timeState = rememberTimePickerState(
        initialHour   = initCal.get(Calendar.HOUR_OF_DAY),
        initialMinute = initCal.get(Calendar.MINUTE),
        is24Hour      = true
    )

    if (step == 0) {
        DatePickerDialog(
            onDismissRequest = onDismiss,
            confirmButton = {
                TextButton(
                    onClick  = { if (dateState.selectedDateMillis != null) step = 1 },
                    enabled  = dateState.selectedDateMillis != null
                ) {
                    Text("próximo", fontFamily = DmSans, color = Accent)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) {
                    Text("cancelar", fontFamily = DmSans)
                }
            }
        ) {
            DatePicker(state = dateState)
        }
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = {
                Text("hora do lembrete", fontFamily = DmSans)
            },
            text = {
                Box(
                    modifier          = Modifier.fillMaxWidth(),
                    contentAlignment  = Alignment.Center
                ) {
                    TimePicker(
                        state  = timeState,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val selectedDate = dateState.selectedDateMillis ?: System.currentTimeMillis()
                        val cal = Calendar.getInstance()
                        cal.timeInMillis = selectedDate
                        cal.set(Calendar.HOUR_OF_DAY, timeState.hour)
                        cal.set(Calendar.MINUTE, timeState.minute)
                        cal.set(Calendar.SECOND, 0)
                        cal.set(Calendar.MILLISECOND, 0)
                        onConfirm(cal.timeInMillis)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Accent,
                        contentColor   = AccentContent
                    )
                ) {
                    Text("confirmar", fontFamily = DmSans)
                }
            },
            dismissButton = {
                TextButton(onClick = { step = 0 }) {
                    Text("voltar", fontFamily = DmSans)
                }
            }
        )
    }
}
