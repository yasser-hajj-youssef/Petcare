package com.example.petcare.ui.petdetail

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.petcare.data.VaccineEntity

private const val OTHER = "Other…"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaccineDialog(
    petId: String,
    species: String,
    existing: VaccineEntity?,
    onDismiss: () -> Unit,
    onSave: (VaccineEntity) -> Unit
) {
    val options = vaccineNamesFor(species)

    var choice by rememberSaveable {
        mutableStateOf(
            when {
                existing == null -> options.firstOrNull() ?: OTHER
                existing.name in options -> existing.name
                else -> OTHER
            }
        )
    }
    var customName by rememberSaveable {
        mutableStateOf(
            if (existing != null && existing.name !in options) existing.name else ""
        )
    }
    var givenOn by rememberSaveable { mutableStateOf(existing?.givenOn) }
    var nextDueOn by rememberSaveable { mutableStateOf(existing?.nextDueOn) }
    var pickerFor by rememberSaveable { mutableStateOf<String?>(null) } // "given" or "due"
    var expanded by remember { mutableStateOf(false) }

    val name = if (choice == OTHER) customName.trim() else choice
    val canSave = name.isNotEmpty() && nextDueOn != null

    val target = pickerFor
    if (target != null) {
        val current = if (target == "given") givenOn else nextDueOn
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = current?.let { epochDayToPickerMillis(it) }
        )
        DatePickerDialog(
            onDismissRequest = { pickerFor = null },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val day = pickerMillisToEpochDay(millis)
                        if (target == "given") givenOn = day else nextDueOn = day
                    }
                    pickerFor = null
                }) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { pickerFor = null }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "New vaccine" else "Edit vaccine") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                ExposedDropdownMenuBox(
                    expanded = expanded,
                    onExpandedChange = { expanded = it }
                ) {
                    OutlinedTextField(
                        value = choice,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Vaccine") },
                        trailingIcon = {
                            ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                        },
                        modifier = Modifier
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        (options + OTHER).forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    choice = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                if (choice == OTHER) {
                    OutlinedTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        label = { Text("Vaccine name") },
                        singleLine = true
                    )
                }

                DateRow(
                    label = "Given on (optional)",
                    epochDay = givenOn,
                    onPick = { pickerFor = "given" },
                    onClear = { givenOn = null }
                )

                DateRow(
                    label = "Next due (required, from the vet's card)",
                    epochDay = nextDueOn,
                    onPick = { pickerFor = "due" },
                    onClear = null
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    val due = nextDueOn ?: return@TextButton
                    val saved = existing?.copy(name = name, givenOn = givenOn, nextDueOn = due)
                        ?: VaccineEntity(
                            petId = petId,
                            name = name,
                            givenOn = givenOn,
                            nextDueOn = due
                        )
                    onSave(saved)
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun DateRow(
    label: String,
    epochDay: Long?,
    onPick: () -> Unit,
    onClear: (() -> Unit)?
) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text(epochDay?.let { epochDayToLabel(it) } ?: "Not set")
        }
        TextButton(onClick = onPick) { Text("Pick") }
        if (onClear != null && epochDay != null) {
            TextButton(onClick = onClear) { Text("Clear") }
        }
    }
}