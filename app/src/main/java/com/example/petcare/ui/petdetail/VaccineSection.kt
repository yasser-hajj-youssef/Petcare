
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
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.petcare.ui.theme.PetCareCardShape


// ==========================================
// PROFESSIONAL VACCINATION CARD
// ==========================================

@Composable
fun VaccineRow(
    item: VaccineUi,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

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
            // VACCINE HEADER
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
                            imageVector = Icons.Default.Check,
                            contentDescription = null,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }

                Column(

                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)

                ) {

                    Text(
                        text = item.vaccine.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSurface
                    )

                    Text(
                        text = "Vaccination record",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }


            HorizontalDivider(
                color = colors.outlineVariant
            )


            // ==========================================
            // VACCINATION DATES
            // ==========================================

            Row(

                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                VaccineDateInformation(

                    label = "Last vaccination",

                    value = item.vaccine.givenOn
                        ?.let { epochDayToLabel(it) }
                        ?: "Not recorded",

                    modifier = Modifier.weight(1f)
                )

                VaccineDateInformation(

                    label = "Next dose",

                    value = epochDayToLabel(
                        item.vaccine.nextDueOn
                    ),

                    modifier = Modifier.weight(1f)
                )
            }


            // ==========================================
            // VACCINATION STATUS
            // ==========================================

            VaccineStatusPanel(
                text = item.badgeLabel,
                level = item.level
            )


            // ==========================================
            // EDIT AND DELETE ACTIONS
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
// VACCINATION DATE INFORMATION
// ==========================================

@Composable
private fun VaccineDateInformation(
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
// PROFESSIONAL VACCINATION STATUS PANEL
// ==========================================

@Composable
private fun VaccineStatusPanel(
    text: String,
    level: DueLevel
) {

    val colors = MaterialTheme.colorScheme

    val background = when (level) {

        DueLevel.OVERDUE ->
            colors.errorContainer

        DueLevel.SOON ->
            colors.tertiaryContainer

        DueLevel.LATER ->
            colors.primaryContainer
    }

    val content = when (level) {

        DueLevel.OVERDUE ->
            colors.onErrorContainer

        DueLevel.SOON ->
            colors.onTertiaryContainer

        DueLevel.LATER ->
            colors.onPrimaryContainer
    }

    val statusTitle = when (level) {

        DueLevel.OVERDUE -> "Overdue"

        DueLevel.SOON -> "Due soon"

        DueLevel.LATER -> "Up to date"
    }

    val statusIcon = when (level) {

        DueLevel.OVERDUE ->
            Icons.Default.Info

        DueLevel.SOON ->
            Icons.Default.DateRange

        DueLevel.LATER ->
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
                    Arrangement.spacedBy(3.dp)

            ) {

                Text(
                    text = statusTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                if (!text.equals(
                        statusTitle,
                        ignoreCase = true
                    )
                ) {

                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}


// ==========================================
// SHARED DUE BADGE
// Used by Vaccines, Supplies and Due Today
// ==========================================

@Composable
fun DueBadge(
    text: String,
    level: DueLevel
) {

    val colors = MaterialTheme.colorScheme

    val (background, content) = when (level) {

        DueLevel.OVERDUE ->
            colors.errorContainer to
                    colors.onErrorContainer

        DueLevel.SOON ->
            colors.tertiaryContainer to
                    colors.onTertiaryContainer

        DueLevel.LATER ->
            colors.primaryContainer to
                    colors.onPrimaryContainer
    }


    Surface(

        color = background,

        contentColor = content,

        shape = RoundedCornerShape(50)

    ) {

        Text(

            text = text,

            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 6.dp
            ),

            style = MaterialTheme.typography.labelMedium,

            fontWeight = FontWeight.SemiBold
        )
    }
}
