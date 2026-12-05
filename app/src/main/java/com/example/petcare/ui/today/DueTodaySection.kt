package com.example.petcare.ui.today

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.petcare.data.CareTaskEntity
import com.example.petcare.ui.petdetail.DueBadge

/** Adds the "Due today" block to a LazyColumn. Adds nothing when nothing is due. */
fun LazyListScope.dueTodaySection(
    todayItems: List<TodayItem>,
    onOpenPet: (String) -> Unit,
    onMarkDone: (CareTaskEntity) -> Unit
) {
    if (todayItems.isEmpty()) return

    item(key = "due_today_title") {
        Text("Due today", style = MaterialTheme.typography.titleMedium)
    }

    items(todayItems, key = { "today_${it.key}" }) { item ->
        TodayRow(item, onOpenPet, onMarkDone)
    }

    item(key = "your_pets_title") {
        Text("Your pets", style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun TodayRow(
    item: TodayItem,
    onOpenPet: (String) -> Unit,
    onMarkDone: (CareTaskEntity) -> Unit
) {
    Card(
        Modifier
            .fillMaxWidth()
            .clickable { onOpenPet(item.petId) }
    ) {
        Row(
            Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(item.title, style = MaterialTheme.typography.titleSmall)
                Text(
                    "${item.petName} · ${item.detail}",
                    style = MaterialTheme.typography.bodySmall
                )
                if (item.task == null) {
                    DueBadge(item.badge, item.level)
                }
            }

            val task = item.task
            if (task != null) {
                Button(onClick = { onMarkDone(task) }) {
                    Text("Mark done")
                }
            }
        }
    }
}