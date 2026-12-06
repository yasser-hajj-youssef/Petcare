package com.example.petcare.ui.petdetail

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import java.util.Locale

fun formatReminderTime(hour: Int, minute: Int): String =
    String.format(Locale.US, "%02d:%02d", hour, minute)

/** "07:30" becomes (7, 30). Anything unreadable falls back to 08:00. */
fun parseReminderTime(time: String?): Pair<Int, Int> {
    val parts = time?.split(":")
    val hour = parts?.getOrNull(0)?.toIntOrNull()
    val minute = parts?.getOrNull(1)?.toIntOrNull()
    return if (hour != null && minute != null && hour in 0..23 && minute in 0..59) {
        hour to minute
    } else {
        8 to 0
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReminderTimeDialog(
    current: String?,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val (hour, minute) = parseReminderTime(current)
    val state = rememberTimePickerState(
        initialHour = hour,
        initialMinute = minute,
        is24Hour = true
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reminder time") },
        text = { TimePicker(state = state) },
        confirmButton = {
            TextButton(onClick = {
                onConfirm(formatReminderTime(state.hour, state.minute))
            }) { Text("Set") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}