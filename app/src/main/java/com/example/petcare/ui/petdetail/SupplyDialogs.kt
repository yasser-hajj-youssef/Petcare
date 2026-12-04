package com.example.petcare.ui.petdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.input.KeyboardType
import com.example.petcare.data.SupplyEntity

@Composable
fun SupplyDialog(
    petId: String,
    existing: SupplyEntity?,
    onDismiss: () -> Unit,
    onSave: (SupplyEntity) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(existing?.name.orEmpty()) }
    var unit by rememberSaveable { mutableStateOf(existing?.unit.orEmpty()) }
    var amountText by rememberSaveable {
        mutableStateOf(existing?.let { formatAmount(it.leftNow()) }.orEmpty())
    }
    var useText by rememberSaveable {
        mutableStateOf(existing?.let { formatAmount(it.dailyUse) }.orEmpty())
    }

    val amount = parseAmount(amountText)
    val use = parseAmount(useText)
    val canSave = name.isNotBlank() && unit.isNotBlank() && amount != null && use != null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "New supply" else "Edit supply") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name, e.g. Dry food") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unit: g, kg, pills, bags") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Amount left") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = useText,
                    onValueChange = { useText = it },
                    label = { Text("Used per day (0 if unknown)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = canSave,
                onClick = {
                    val left = amount ?: return@TextButton
                    val daily = use ?: return@TextButton
                    val now = System.currentTimeMillis()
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
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun RefillDialog(
    supply: SupplyEntity,
    onDismiss: () -> Unit,
    onRefill: (Double) -> Unit
) {
    var amountText by rememberSaveable { mutableStateOf("") }
    val amount = parseAmount(amountText)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Refill ${supply.name}") },
        text = {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("New amount (${supply.unit})") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
            )
        },
        confirmButton = {
            TextButton(
                enabled = amount != null,
                onClick = { amount?.let { onRefill(it) } }
            ) { Text("Refill") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}