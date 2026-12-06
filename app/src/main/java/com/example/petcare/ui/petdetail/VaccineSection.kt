package com.example.petcare.ui.petdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun VaccineRow(
    item: VaccineUi,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(item.vaccine.name, style = MaterialTheme.typography.titleMedium)

            item.givenLabel?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }

            DueBadge(item.badgeLabel, item.level)

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onDelete) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@Composable
fun DueBadge(text: String, level: DueLevel) {
    val colors = MaterialTheme.colorScheme
    val (background, content) = when (level) {
        DueLevel.OVERDUE -> colors.error to colors.onError
        DueLevel.SOON -> colors.tertiary to colors.onTertiary
        DueLevel.LATER -> colors.surfaceVariant to colors.onSurfaceVariant
    }
    Surface(color = background, contentColor = content, shape = RoundedCornerShape(50)) {
        Text(
            text,
            Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}