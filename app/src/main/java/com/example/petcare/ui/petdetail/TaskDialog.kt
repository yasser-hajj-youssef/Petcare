package com.example.petcare.ui.petdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.petcare.data.CareTaskEntity

private val PRESETS = listOf(1 to "Daily", 7 to "Weekly", 30 to "Monthly")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskDialog(
    existing: CareTaskEntity?,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    val presetDays = PRESETS.map { it.first }

    var title by rememberSaveable { mutableStateOf(existing?.title.orEmpty()) }
    var days by rememberSaveable { mutableIntStateOf(existing?.frequencyDays ?: 1) }
    var custom by rememberSaveable {
        mutableStateOf(existing != null && existing.frequencyDays !in presetDays)
    }
    var customText by rememberSaveable {
        mutableStateOf(if (custom) days.toString() else "")
    }

    val resolvedDays: Int? = if (custom) customText.toIntOrNull() else days
    val canSave = title.isNotBlank() && resolvedDays != null && resolvedDays in 1..365

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "New care task" else "Edit care task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task, e.g. Feed") },
                    singleLine = true
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PRESETS.forEach { (value, label) ->
                        FilterChip(
                            selected = !custom && days == value,
                            onClick = {
                                custom = false
                                days = value
                            },
                            label = { Text(label) }
                        )
                    }
                    FilterChip(
                        selected = custom,
                        onClick = { custom = true },
                        label = { Text("Custom") }
                    )
                }

                if (custom) {
                    OutlinedTextField(
                        value = customText,
                        onValueChange = { customText = it.filter(Char::isDigit).take(3) },
                        label = { Text("Every how many days? (1-365)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = { resolvedDays?.let { onConfirm(title, it) } }
            ) { Text(if (existing == null) "Add" else "Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}