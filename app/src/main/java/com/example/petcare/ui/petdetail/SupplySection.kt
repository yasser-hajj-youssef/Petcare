
package com.example.petcare.ui.petdetail

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.petcare.ui.theme.PetCareCardShape
import com.example.petcare.ui.theme.PetCareButtonShape


// ==========================================
// PROFESSIONAL SUPPLY CARD
// ==========================================

@Composable
fun SupplyRow(
    item: SupplyUi,
    onRefill: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val supply = item.supply


    OutlinedCard(

        modifier = Modifier.fillMaxWidth(),

        shape = PetCareCardShape,

        colors = CardDefaults.outlinedCardColors(
            containerColor = colors.surface
        ),

        border = BorderStroke(
            1.dp,
            colors.outlineVariant
        )

    ) {

        Column(

            modifier = Modifier.padding(18.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)

        ) {


            // ==========================================
            // SUPPLY HEADER
            // ==========================================

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                Surface(

                    shape = RoundedCornerShape(14.dp),

                    color = colors.primaryContainer,

                    contentColor = colors.onPrimaryContainer

                ) {

                    Box(

                        modifier = Modifier.size(48.dp),

                        contentAlignment = Alignment.Center

                    ) {

                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }


                Column(

                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)

                ) {

                    Text(
                        text = supply.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )

                    Text(
                        text = "Supply inventory",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }


            // ==========================================
            // REMAINING QUANTITY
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

                        text = "Estimated remaining",

                        style = MaterialTheme.typography.labelMedium
                    )


                    Text(

                        text = item.amountLabel
                            .removePrefix("About ")
                            .removeSuffix(" left"),

                        style = MaterialTheme.typography.headlineMedium,

                        fontWeight = FontWeight.Bold
                    )


                    Text(

                        text = "Based on your recorded consumption",

                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }


            // ==========================================
            // SUPPLY INFORMATION
            // ==========================================

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                SupplyInformation(

                    label = "Daily consumption",

                    value = if (supply.dailyUse > 0.0) {

                        "${formatAmount(supply.dailyUse)} " +
                                "${supply.unit} / day"

                    } else {

                        "Not set"
                    },

                    modifier = Modifier.weight(1f)
                )


                SupplyInformation(

                    label = "Estimated run-out",

                    value = if (supply.dailyUse > 0.0) {

                        item.runOutLabel
                            .removePrefix("Runs out around ")

                    } else {

                        "Not available"
                    },

                    modifier = Modifier.weight(1f)
                )
            }


            HorizontalDivider(
                color = colors.outlineVariant
            )


            // ==========================================
            // INVENTORY STATUS
            // ==========================================

            SupplyStatusPanel(
                item = item
            )


            // ==========================================
            // REFILL BUTTON
            // ==========================================

            Button(

                onClick = onRefill,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),

                shape = PetCareButtonShape

            ) {

                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    text = "Refill supply",
                    fontWeight = FontWeight.SemiBold
                )
            }


            // ==========================================
            // EDIT AND DELETE BUTTONS
            // ==========================================

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                OutlinedButton(

                    onClick = onEdit,

                    modifier = Modifier.weight(1f),

                    shape = RoundedCornerShape(12.dp)

                ) {

                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("Edit")
                }


                OutlinedButton(

                    onClick = onDelete,

                    modifier = Modifier.weight(1f),

                    shape = RoundedCornerShape(12.dp),

                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = colors.error
                    ),

                    border = BorderStroke(
                        1.dp,
                        colors.error.copy(alpha = 0.35f)
                    )

                ) {

                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text("Delete")
                }
            }
        }
    }
}


// ==========================================
// REUSABLE SUPPLY INFORMATION
// ==========================================

@Composable
private fun SupplyInformation(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {

    val colors = MaterialTheme.colorScheme


    Column(

        modifier = modifier,

        verticalArrangement =
            Arrangement.spacedBy(6.dp)

    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = colors.onSurfaceVariant
        )


        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            color = colors.onSurface
        )
    }
}


// ==========================================
// PROFESSIONAL INVENTORY STATUS
// ==========================================

@Composable
private fun SupplyStatusPanel(
    item: SupplyUi
) {

    val colors = MaterialTheme.colorScheme

    val consumptionKnown =
        item.supply.dailyUse > 0.0


    val background = when {

        !consumptionKnown ->
            colors.surfaceVariant

        item.level == DueLevel.OVERDUE ->
            colors.errorContainer

        item.level == DueLevel.SOON ->
            colors.tertiaryContainer

        else ->
            colors.primaryContainer
    }


    val content = when {

        !consumptionKnown ->
            colors.onSurfaceVariant

        item.level == DueLevel.OVERDUE ->
            colors.onErrorContainer

        item.level == DueLevel.SOON ->
            colors.onTertiaryContainer

        else ->
            colors.onPrimaryContainer
    }


    val title = when {

        !consumptionKnown ->
            "Consumption not tracked"

        else ->
            item.badgeLabel ?: "Stock available"
    }


    val description = when {

        !consumptionKnown ->
            "Set a daily consumption amount " +
                    "to estimate when this supply runs out."

        item.level == DueLevel.OVERDUE ->
            "This supply needs to be replenished."

        item.level == DueLevel.SOON ->
            "Consider refilling this supply soon."

        else ->
            "This supply is not expected to run out soon."
    }


    val statusIcon = when {

        !consumptionKnown ->
            Icons.Default.Info

        item.level == DueLevel.OVERDUE ->
            Icons.Default.Info

        item.level == DueLevel.SOON ->
            Icons.Default.DateRange

        else ->
            Icons.Default.Check
    }


    Surface(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(14.dp),

        color = background,

        contentColor = content

    ) {

        Row(

            modifier = Modifier.padding(14.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Icon(
                imageVector = statusIcon,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )


            Column(

                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)

            ) {

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )


                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
