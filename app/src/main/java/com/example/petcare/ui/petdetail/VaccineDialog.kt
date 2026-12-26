
package com.example.petcare.ui.petdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.petcare.data.VaccineEntity
import com.example.petcare.ui.theme.PetCareButtonShape
import com.example.petcare.ui.theme.PetCareInputShape
import com.example.petcare.ui.theme.PetCareDialogShape


private const val OTHER = "Other…"


// ==========================================
// PROFESSIONAL VACCINE DIALOG
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VaccineDialog(
    petId: String,
    species: String,
    existing: VaccineEntity?,
    onDismiss: () -> Unit,
    onSave: (VaccineEntity) -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val options = vaccineNamesFor(species)


    // ==========================================
    // EXISTING FORM STATE
    // ==========================================

    var choice by rememberSaveable {

        mutableStateOf(

            when {

                existing == null ->
                    options.firstOrNull() ?: OTHER

                existing.name in options ->
                    existing.name

                else -> OTHER
            }
        )
    }


    var customName by rememberSaveable {

        mutableStateOf(

            if (
                existing != null &&
                existing.name !in options
            ) {
                existing.name
            } else {
                ""
            }
        )
    }


    var givenOn by rememberSaveable {
        mutableStateOf(existing?.givenOn)
    }


    var nextDueOn by rememberSaveable {
        mutableStateOf(existing?.nextDueOn)
    }


    var pickerFor by rememberSaveable {
        mutableStateOf<String?>(null)
    }


    var expanded by remember {
        mutableStateOf(false)
    }


    // ==========================================
    // EXISTING VALIDATION
    // ==========================================

    val name = if (choice == OTHER) {
        customName.trim()
    } else {
        choice
    }

    val canSave =
        name.isNotEmpty() && nextDueOn != null


    // ==========================================
    // DATE PICKER
    // ==========================================

    val target = pickerFor

    if (target != null) {

        val current = if (target == "given") {
            givenOn
        } else {
            nextDueOn
        }

        val pickerState = rememberDatePickerState(

            initialSelectedDateMillis =
                current?.let {
                    epochDayToPickerMillis(it)
                }
        )


        DatePickerDialog(

            onDismissRequest = {
                pickerFor = null
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        pickerState.selectedDateMillis
                            ?.let { millis ->

                                val day =
                                    pickerMillisToEpochDay(millis)

                                if (target == "given") {
                                    givenOn = day
                                } else {
                                    nextDueOn = day
                                }
                            }

                        pickerFor = null
                    }

                ) {

                    Text("Confirm date")
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        pickerFor = null
                    }
                ) {

                    Text("Cancel")
                }
            }

        ) {

            DatePicker(
                state = pickerState
            )
        }
    }


    // ==========================================
    // MAIN DIALOG
    // ==========================================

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
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        },


        title = {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(6.dp)

            ) {

                Text(

                    text = if (existing == null) {
                        "New vaccine"
                    } else {
                        "Edit vaccine"
                    },

                    style = MaterialTheme.typography.headlineSmall,

                    fontWeight = FontWeight.Bold
                )

                Text(

                    text = "Keep your pet's vaccination " +
                            "record up to date.",

                    style = MaterialTheme.typography.bodyMedium,

                    color = colors.onSurfaceVariant
                )
            }
        },


        text = {

            Column(

                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),

                verticalArrangement =
                    Arrangement.spacedBy(16.dp)

            ) {


                // ==========================================
                // VACCINE TYPE
                // ==========================================

                Text(
                    text = "Vaccine details",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface
                )


                ExposedDropdownMenuBox(

                    expanded = expanded,

                    onExpandedChange = {
                        expanded = it
                    }

                ) {

                    OutlinedTextField(

                        value = choice,

                        onValueChange = {},

                        readOnly = true,

                        singleLine = true,

                        label = {
                            Text("Vaccine type")
                        },

                        trailingIcon = {

                            ExposedDropdownMenuDefaults
                                .TrailingIcon(
                                    expanded = expanded
                                )
                        },

                        shape = PetCareInputShape,

                        modifier = Modifier

                            .menuAnchor(
                                ExposedDropdownMenuAnchorType
                                    .PrimaryNotEditable
                            )

                            .fillMaxWidth()
                    )


                    ExposedDropdownMenu(

                        expanded = expanded,

                        onDismissRequest = {
                            expanded = false
                        }

                    ) {

                        (options + OTHER).forEach { option ->

                            DropdownMenuItem(

                                text = {
                                    Text(option)
                                },

                                onClick = {

                                    choice = option

                                    expanded = false
                                }
                            )
                        }
                    }
                }


                // ==========================================
                // CUSTOM VACCINE NAME
                // ==========================================

                if (choice == OTHER) {

                    OutlinedTextField(

                        value = customName,

                        onValueChange = {
                            customName = it
                        },

                        label = {
                            Text("Vaccine name")
                        },

                        placeholder = {
                            Text("Enter vaccine name")
                        },

                        singleLine = true,

                        shape = PetCareInputShape,

                        modifier = Modifier.fillMaxWidth()
                    )
                }


                HorizontalDivider(
                    color = colors.outlineVariant
                )


                // ==========================================
                // VACCINATION DATES
                // ==========================================

                Text(
                    text = "Vaccination dates",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface
                )


                VaccineDateField(

                    label = "Vaccination date",

                    subtitle = "Optional",

                    epochDay = givenOn,

                    onPick = {
                        pickerFor = "given"
                    },

                    onClear = {
                        givenOn = null
                    }
                )


                VaccineDateField(

                    label = "Next dose",

                    subtitle = "Required · From your vet's card",

                    epochDay = nextDueOn,

                    onPick = {
                        pickerFor = "due"
                    },

                    onClear = null
                )


                // ==========================================
                // INFORMATION PANEL
                // ==========================================

                Surface(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(12.dp),

                    color = colors.primaryContainer,

                    contentColor = colors.onPrimaryContainer

                ) {

                    Row(

                        modifier = Modifier.padding(12.dp),

                        verticalAlignment = Alignment.Top,

                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)

                    ) {

                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )

                        Text(

                            text = "Use the vaccination dates " +
                                    "recommended by your veterinarian.",

                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        },


        // ==========================================
        // SAVE BUTTON
        // ==========================================

        confirmButton = {

            Button(

                enabled = canSave,

                shape = PetCareButtonShape,

                onClick = {

                    val due =
                        nextDueOn ?: return@Button


                    val saved = existing?.copy(

                        name = name,

                        givenOn = givenOn,

                        nextDueOn = due

                    ) ?: VaccineEntity(

                        petId = petId,

                        name = name,

                        givenOn = givenOn,

                        nextDueOn = due
                    )


                    onSave(saved)
                }

            ) {

                Text(

                    text = if (existing == null) {
                        "Save vaccine"
                    } else {
                        "Save changes"
                    }
                )
            }
        },


        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text("Cancel")
            }
        }
    )
}


// ==========================================
// REUSABLE VACCINATION DATE FIELD
// ==========================================

@Composable
private fun VaccineDateField(
    label: String,
    subtitle: String,
    epochDay: Long?,
    onPick: () -> Unit,
    onClear: (() -> Unit)?
) {

    val colors = MaterialTheme.colorScheme


    Surface(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(14.dp),

        color = colors.surfaceVariant.copy(
            alpha = 0.5f
        )

    ) {

        Column(

            modifier = Modifier.padding(14.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            Row(

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                Icon(

                    imageVector = Icons.Default.DateRange,

                    contentDescription = null,

                    tint = colors.primary,

                    modifier = Modifier.size(24.dp)
                )


                Column(

                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(3.dp)

                ) {

                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }


            HorizontalDivider(
                color = colors.outlineVariant
            )


            Text(

                text = epochDay?.let {
                    epochDayToLabel(it)
                } ?: "Not selected",

                style = MaterialTheme.typography.bodyMedium,

                fontWeight = FontWeight.Medium,

                color = if (epochDay == null) {
                    colors.onSurfaceVariant
                } else {
                    colors.onSurface
                }
            )


            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement = Arrangement.End,

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                if (
                    onClear != null &&
                    epochDay != null
                ) {

                    TextButton(
                        onClick = onClear
                    ) {

                        Text(
                            text = "Clear",
                            color = colors.onSurfaceVariant
                        )
                    }
                }


                OutlinedButton(

                    onClick = onPick,

                    shape = RoundedCornerShape(10.dp)

                ) {

                    Text(

                        if (epochDay == null) {
                            "Select date"
                        } else {
                            "Change date"
                        }
                    )
                }
            }
        }
    }
}
