package com.example.petcare.ui.today

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.petcare.data.CareTaskEntity
import com.example.petcare.data.VaccineEntity
import com.example.petcare.ui.petdetail.DueBadge
import com.example.petcare.ui.theme.PetCareCardShape
import com.example.petcare.ui.theme.PetCareButtonShape
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset


// ==========================================
// DUE TODAY SECTION
// ==========================================

fun LazyListScope.dueTodaySection(
    todayItems: List<TodayItem>,
    onOpenPet: (String) -> Unit,
    onMarkDone: (CareTaskEntity) -> Unit,
    onCompleteVaccine: (VaccineEntity, Long) -> Unit
) {

    if (todayItems.isEmpty()) return

    item(key = "due_today_title") {

        DueTodayHeader(
            count = todayItems.size
        )
    }

    items(
        items = todayItems,
        key = { "today_${it.key}" }
    ) { item ->

        TodayRow(
            item = item,
            onOpenPet = onOpenPet,
            onMarkDone = onMarkDone,
            onCompleteVaccine = onCompleteVaccine
        )
    }
}


// ==========================================
// SECTION HEADER
// ==========================================

@Composable
private fun DueTodayHeader(
    count: Int
) {

    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Text(
            text = "Due today",
            style = MaterialTheme.typography.titleLarge
        )

        Surface(
            shape = MaterialTheme.shapes.small,
            color = colors.tertiaryContainer
        ) {

            Text(
                text = if (count == 1) {
                    "1 item"
                } else {
                    "$count items"
                },

                modifier = Modifier.padding(
                    horizontal = 10.dp,
                    vertical = 5.dp
                ),

                style = MaterialTheme.typography.labelMedium,

                color = colors.onTertiaryContainer
            )
        }
    }
}


// ==========================================
// INDIVIDUAL CARE CARD
// ==========================================

@Composable
private fun TodayRow(
    item: TodayItem,
    onOpenPet: (String) -> Unit,
    onMarkDone: (CareTaskEntity) -> Unit,
    onCompleteVaccine: (VaccineEntity, Long) -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val task = item.task
    val vaccine = item.vaccine

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    if (showDatePicker && vaccine != null) {

        CompleteVaccineDialog(
            vaccine = vaccine,

            onDismiss = {
                showDatePicker = false
            },

            onConfirm = { nextDueOn ->

                onCompleteVaccine(
                    vaccine,
                    nextDueOn
                )

                showDatePicker = false
            }
        )
    }

    OutlinedCard(

        onClick = {
            onOpenPet(item.petId)
        },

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

            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)

        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)

            ) {

                Surface(

                    modifier = Modifier.size(46.dp),

                    shape = MaterialTheme.shapes.medium,

                    color = if (task != null) {
                        colors.primaryContainer
                    } else {
                        colors.tertiaryContainer
                    }

                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(

                            imageVector = if (task != null) {
                                Icons.Filled.Check
                            } else {
                                Icons.Filled.DateRange
                            },

                            contentDescription = null,

                            tint = if (task != null) {
                                colors.onPrimaryContainer
                            } else {
                                colors.onTertiaryContainer
                            }
                        )
                    }
                }

                Column(

                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)

                ) {

                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.onSurface
                    )

                    Text(
                        text = "${item.petName} · ${item.detail}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }

                Icon(
                    imageVector = Icons.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = colors.onSurfaceVariant
                )
            }


            // ==========================================
            // CARE TASK COMPLETION
            // ==========================================

            if (task != null) {

                HorizontalDivider(
                    color = colors.outlineVariant
                )

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.SpaceBetween

                ) {

                    Text(
                        text = "Care task",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant
                    )

                    Button(

                        onClick = {
                            onMarkDone(task)
                        },

                        shape = PetCareButtonShape,

                        contentPadding = PaddingValues(
                            horizontal = 14.dp,
                            vertical = 10.dp
                        )

                    ) {

                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )

                        Spacer(
                            modifier = Modifier.width(6.dp)
                        )

                        Text("Mark done")
                    }
                }


                // ==========================================
                // VACCINE COMPLETION
                // ==========================================

            } else if (vaccine != null) {

                HorizontalDivider(
                    color = colors.outlineVariant
                )

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.SpaceBetween

                ) {

                    DueBadge(
                        item.badge,
                        item.level
                    )

                    Button(

                        onClick = {
                            showDatePicker = true
                        },

                        shape = PetCareButtonShape,

                        contentPadding = PaddingValues(
                            horizontal = 14.dp,
                            vertical = 10.dp
                        )

                    ) {

                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )

                        Spacer(
                            modifier = Modifier.width(6.dp)
                        )

                        Text("Mark done")
                    }
                }


                // ==========================================
                // SUPPLIES
                // ==========================================

            } else {

                DueBadge(
                    item.badge,
                    item.level
                )
            }
        }
    }
}


// ==========================================
// COMPLETE VACCINE DATE PICKER
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CompleteVaccineDialog(
    vaccine: VaccineEntity,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {

    val today = LocalDate.now().toEpochDay()

    val datePickerState = rememberDatePickerState(

        selectableDates = object : SelectableDates {

            override fun isSelectableDate(
                utcTimeMillis: Long
            ): Boolean {

                val selectedDay = Instant
                    .ofEpochMilli(utcTimeMillis)
                    .atZone(ZoneOffset.UTC)
                    .toLocalDate()
                    .toEpochDay()

                return selectedDay > today
            }
        }
    )

    val selectedDay = datePickerState.selectedDateMillis
        ?.let {

            Instant.ofEpochMilli(it)
                .atZone(ZoneOffset.UTC)
                .toLocalDate()
                .toEpochDay()
        }

    DatePickerDialog(

        onDismissRequest = onDismiss,

        confirmButton = {

            TextButton(

                enabled = selectedDay != null &&
                        selectedDay > today,

                onClick = {

                    selectedDay?.let {
                        onConfirm(it)
                    }
                }

            ) {

                Text("Confirm")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {

                Text("Cancel")
            }
        }

    ) {

        DatePicker(

            state = datePickerState,

            title = {

                Column(
                    modifier = Modifier.padding(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        text = "Complete ${vaccine.name}",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = "Confirm today's vaccination by selecting the next due date provided by your veterinarian.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        )
    }
}