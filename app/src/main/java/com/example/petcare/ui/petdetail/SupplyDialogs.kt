
package com.example.petcare.ui.petdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.petcare.data.SupplyEntity
import com.example.petcare.ui.theme.PetCareButtonShape
import com.example.petcare.ui.theme.PetCareInputShape
import com.example.petcare.ui.theme.PetCareDialogShape


// ==========================================
// ADD / EDIT SUPPLY DIALOG
// ==========================================

@Composable
fun SupplyDialog(
    petId: String,
    existing: SupplyEntity?,
    onDismiss: () -> Unit,
    onSave: (SupplyEntity) -> Unit
) {

    val colors = MaterialTheme.colorScheme


    // ==========================================
    // EXISTING FORM STATE
    // ==========================================

    var name by rememberSaveable {

        mutableStateOf(
            existing?.name.orEmpty()
        )
    }


    var unit by rememberSaveable {

        mutableStateOf(
            existing?.unit.orEmpty()
        )
    }


    var amountText by rememberSaveable {

        mutableStateOf(

            existing?.let {
                formatAmount(it.leftNow())
            }.orEmpty()
        )
    }


    var useText by rememberSaveable {

        mutableStateOf(

            existing?.let {
                formatAmount(it.dailyUse)
            }.orEmpty()
        )
    }


    // ==========================================
    // EXISTING VALIDATION
    // ==========================================

    val amount = parseAmount(amountText)

    val use = parseAmount(useText)


    val canSave =

        name.isNotBlank() &&

                unit.isNotBlank() &&

                amount != null &&

                use != null


    // ==========================================
    // MAIN DIALOG
    // ==========================================

    AlertDialog(

        onDismissRequest = onDismiss,

        shape = PetCareDialogShape,

        containerColor = colors.surface,


        icon = {

            SupplyDialogIcon(
                imageVector = Icons.Default.ShoppingCart
            )
        },


        title = {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(6.dp)

            ) {

                Text(

                    text = if (existing == null) {
                        "New supply"
                    } else {
                        "Edit supply"
                    },

                    style = MaterialTheme.typography.headlineSmall,

                    fontWeight = FontWeight.Bold
                )


                Text(

                    text = "Keep track of your pet's " +
                            "everyday essentials.",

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
                // SUPPLY DETAILS
                // ==========================================

                Text(

                    text = "Supply details",

                    style = MaterialTheme.typography.titleSmall,

                    fontWeight = FontWeight.SemiBold,

                    color = colors.onSurface
                )


                OutlinedTextField(

                    value = name,

                    onValueChange = {
                        name = it
                    },

                    label = {
                        Text("Supply name")
                    },

                    placeholder = {
                        Text("e.g. Dry food")
                    },

                    singleLine = true,

                    shape = PetCareInputShape,

                    modifier = Modifier.fillMaxWidth()
                )


                OutlinedTextField(

                    value = unit,

                    onValueChange = {
                        unit = it
                    },

                    label = {
                        Text("Measurement unit")
                    },

                    placeholder = {
                        Text("g, kg, pills, bags")
                    },

                    singleLine = true,

                    shape = PetCareInputShape,

                    modifier = Modifier.fillMaxWidth()
                )


                HorizontalDivider(
                    color = colors.outlineVariant
                )


                // ==========================================
                // INVENTORY AND CONSUMPTION
                // ==========================================

                Text(

                    text = "Inventory and consumption",

                    style = MaterialTheme.typography.titleSmall,

                    fontWeight = FontWeight.SemiBold,

                    color = colors.onSurface
                )


                OutlinedTextField(

                    value = amountText,

                    onValueChange = {
                        amountText = it
                    },

                    label = {
                        Text("Current quantity")
                    },

                    placeholder = {
                        Text("e.g. 10000")
                    },

                    suffix = {

                        if (unit.isNotBlank()) {
                            Text(unit.trim())
                        }
                    },

                    singleLine = true,

                    isError = amountText.isNotBlank() &&
                            amount == null,

                    supportingText = {

                        if (
                            amountText.isNotBlank() &&
                            amount == null
                        ) {

                            Text("Enter a valid non-negative amount.")

                        } else {

                            Text("The amount currently available.")
                        }
                    },

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),

                    shape = PetCareInputShape,

                    modifier = Modifier.fillMaxWidth()
                )


                OutlinedTextField(

                    value = useText,

                    onValueChange = {
                        useText = it
                    },

                    label = {
                        Text("Daily consumption")
                    },

                    placeholder = {
                        Text("e.g. 300")
                    },

                    suffix = {

                        if (unit.isNotBlank()) {

                            Text("${unit.trim()}/day")
                        }
                    },

                    singleLine = true,

                    isError = useText.isNotBlank() &&
                            use == null,

                    supportingText = {

                        if (
                            useText.isNotBlank() &&
                            use == null
                        ) {

                            Text("Enter a valid non-negative amount.")

                        } else {

                            Text("Enter 0 if consumption is unknown.")
                        }
                    },

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),

                    shape = PetCareInputShape,

                    modifier = Modifier.fillMaxWidth()
                )


                // ==========================================
                // INFORMATION PANEL
                // ==========================================

                SupplyInformationPanel(

                    message = "Daily consumption helps PetCare " +
                            "estimate when your supply will run out."
                )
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

                    val left =
                        amount ?: return@Button

                    val daily =
                        use ?: return@Button

                    val now =
                        System.currentTimeMillis()


                    val saved = existing?.copy(

                        name = name.trim(),

                        unit = unit.trim(),

                        quantityLeft = left,

                        dailyUse = daily,

                        updatedAt = now,

                        lastNotifiedAt = null

                    ) ?: SupplyEntity(

                        petId = petId,

                        name = name.trim(),

                        unit = unit.trim(),

                        quantityLeft = left,

                        dailyUse = daily,

                        updatedAt = now
                    )


                    onSave(saved)
                }

            ) {

                Text(

                    text = if (existing == null) {
                        "Save supply"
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
// PROFESSIONAL REFILL DIALOG
// ==========================================

@Composable
fun RefillDialog(
    supply: SupplyEntity,
    onDismiss: () -> Unit,
    onRefill: (Double) -> Unit
) {

    val colors = MaterialTheme.colorScheme


    var amountText by rememberSaveable {

        mutableStateOf("")
    }


    val amount = parseAmount(amountText)


    AlertDialog(

        onDismissRequest = onDismiss,

        shape = PetCareDialogShape,

        containerColor = colors.surface,


        icon = {

            SupplyDialogIcon(
                imageVector = Icons.Default.Refresh
            )
        },


        title = {

            Column(

                verticalArrangement =
                    Arrangement.spacedBy(6.dp)

            ) {

                Text(

                    text = "Refill supply",

                    style = MaterialTheme.typography.headlineSmall,

                    fontWeight = FontWeight.Bold
                )


                Text(

                    text = "Update your inventory after " +
                            "replenishing it.",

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
                // CURRENT SUPPLY INFORMATION
                // ==========================================

                Surface(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(16.dp),

                    color = colors.primaryContainer,

                    contentColor = colors.onPrimaryContainer

                ) {

                    Column(

                        modifier = Modifier.padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)

                    ) {

                        Text(

                            text = supply.name,

                            style = MaterialTheme.typography.titleMedium,

                            fontWeight = FontWeight.Bold
                        )


                        Text(

                            text = "Estimated current quantity",

                            style = MaterialTheme.typography.labelMedium
                        )


                        Text(

                            text = "${formatAmount(supply.leftNow())} " +
                                    supply.unit,

                            style = MaterialTheme.typography.headlineSmall,

                            fontWeight = FontWeight.Bold
                        )
                    }
                }


                // ==========================================
                // NEW QUANTITY
                // ==========================================

                OutlinedTextField(

                    value = amountText,

                    onValueChange = {
                        amountText = it
                    },

                    label = {
                        Text("New total quantity")
                    },

                    placeholder = {
                        Text("Enter amount")
                    },

                    suffix = {
                        Text(supply.unit)
                    },

                    singleLine = true,

                    isError = amountText.isNotBlank() &&
                            amount == null,

                    supportingText = {

                        if (
                            amountText.isNotBlank() &&
                            amount == null
                        ) {

                            Text("Enter a valid non-negative amount.")

                        } else {

                            Text("Total quantity after refilling.")
                        }
                    },

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),

                    shape = PetCareInputShape,

                    modifier = Modifier.fillMaxWidth()
                )


                SupplyInformationPanel(

                    message = "Enter the new total amount " +
                            "available, not just the amount added."
                )
            }
        },


        // ==========================================
        // CONFIRM REFILL
        // ==========================================

        confirmButton = {

            Button(

                enabled = amount != null,

                shape = PetCareButtonShape,

                onClick = {

                    amount?.let {
                        onRefill(it)
                    }
                }

            ) {

                Text("Confirm refill")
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
// REUSABLE DIALOG ICON
// ==========================================

@Composable
private fun SupplyDialogIcon(
    imageVector: ImageVector
) {

    val colors = MaterialTheme.colorScheme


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
                imageVector = imageVector,
                contentDescription = null,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}


// ==========================================
// REUSABLE INFORMATION PANEL
// ==========================================

@Composable
private fun SupplyInformationPanel(
    message: String
) {

    val colors = MaterialTheme.colorScheme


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
                text = message,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
