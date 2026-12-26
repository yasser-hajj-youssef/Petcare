package com.example.petcare.ui.petdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.petcare.data.CareTaskEntity
import com.example.petcare.ui.theme.PetCareButtonShape
import com.example.petcare.ui.theme.PetCareInputShape
import com.example.petcare.ui.theme.PetCareDialogShape

private val PRESETS = listOf(
    1 to "Daily",
    7 to "Weekly",
    30 to "Monthly"
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TaskDialog(
    existing: CareTaskEntity?,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val presetDays = PRESETS.map { it.first }

    var title by rememberSaveable {
        mutableStateOf(existing?.title.orEmpty())
    }

    var days by rememberSaveable {
        mutableIntStateOf(existing?.frequencyDays ?: 1)
    }

    var custom by rememberSaveable {
        mutableStateOf(
            existing != null &&
                    existing.frequencyDays !in presetDays
        )
    }

    var customText by rememberSaveable {
        mutableStateOf(
            if (custom) days.toString() else ""
        )
    }

    val resolvedDays =
        if (custom) customText.toIntOrNull() else days

    val validDays =
        resolvedDays != null && resolvedDays in 1..365

    val canSave = title.isNotBlank() && validDays

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = PetCareDialogShape,
        containerColor = colors.surface,

        icon = {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer
            ) {
                Box(
                    modifier = Modifier.size(56.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },

        title = {
            Text(
                text = if (existing == null)
                    "New care task"
                else
                    "Edit care task",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },

        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task name") },
                    placeholder = { Text("e.g. Feed, walk, groom") },
                    singleLine = true,
                    shape = PetCareInputShape,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(
                    color = colors.outlineVariant
                )

                Text(
                    text = "Frequency",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Choose how often this task repeats.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )

                FlowRow(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {
                    PRESETS.forEach { (value, label) ->
                        FilterChip(
                            selected = !custom && days == value,
                            onClick = {
                                custom = false
                                days = value
                            },
                            label = { Text(label) },
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    FilterChip(
                        selected = custom,
                        onClick = { custom = true },
                        label = { Text("Custom") },
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                if (custom) {
                    OutlinedTextField(
                        value = customText,
                        onValueChange = {
                            customText = it
                                .filter(Char::isDigit)
                                .take(3)
                        },
                        label = { Text("Repeat every") },
                        suffix = { Text("days") },
                        singleLine = true,
                        isError = customText.isNotBlank() &&
                                !validDays,
                        supportingText = {
                            Text("Enter a value from 1 to 365.")
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
                        shape = PetCareInputShape,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (validDays) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = colors.primaryContainer,
                        contentColor = colors.onPrimaryContainer
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )

                            Text(
                                text = if (resolvedDays == 1)
                                    "Repeats every day."
                                else
                                    "Repeats every $resolvedDays days.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }
        },

        confirmButton = {
            Button(
                enabled = canSave,
                shape = PetCareButtonShape,
                onClick = {
                    resolvedDays?.let {
                        onConfirm(title, it)
                    }
                }
            ) {
                Text(
                    if (existing == null)
                        "Add task"
                    else
                        "Save changes"
                )
            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}