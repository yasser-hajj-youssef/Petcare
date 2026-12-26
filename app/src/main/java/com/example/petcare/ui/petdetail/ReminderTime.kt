package com.example.petcare.ui.petdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.petcare.ui.theme.PetCareButtonShape
import com.example.petcare.ui.theme.PetCareDialogShape
import java.util.Locale

fun formatReminderTime(
    hour: Int,
    minute: Int
): String = String.format(
    Locale.US,
    "%02d:%02d",
    hour,
    minute
)

fun parseReminderTime(
    time: String?
): Pair<Int, Int> {
    val parts = time?.split(":")
    val hour = parts?.getOrNull(0)?.toIntOrNull()
    val minute = parts?.getOrNull(1)?.toIntOrNull()

    return if (
        hour != null &&
        minute != null &&
        hour in 0..23 &&
        minute in 0..59
    ) {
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
    val colors = MaterialTheme.colorScheme
    val (hour, minute) = parseReminderTime(current)

    val state = rememberTimePickerState(
        initialHour = hour,
        initialMinute = minute,
        is24Hour = true
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth(0.94f),
            shape = PetCareDialogShape,
            color = colors.surface,
            contentColor = colors.onSurface
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.primaryContainer,
                    contentColor = colors.onPrimaryContainer
                ) {
                    Box(
                        modifier = Modifier.size(52.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Notifications,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Text(
                    text = "Reminder time",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                BoxWithConstraints(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (maxWidth >= 280.dp) {
                        TimePicker(
                            state = state,
                            layoutType = TimePickerLayoutType.Vertical
                        )
                    } else {
                        TimeInput(state = state)
                    }
                }

                HorizontalDivider(
                    color = colors.outlineVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }

                    Button(
                        shape = PetCareButtonShape,
                        onClick = {
                            onConfirm(
                                formatReminderTime(
                                    state.hour,
                                    state.minute
                                )
                            )
                        }
                    ) {
                        Text("Set reminder")
                    }
                }
            }
        }
    }
}