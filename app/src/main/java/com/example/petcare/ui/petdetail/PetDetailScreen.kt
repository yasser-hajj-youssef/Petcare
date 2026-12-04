package com.example.petcare.ui.petdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.petcare.data.CareTaskEntity
import com.example.petcare.data.BreedEntity
import com.example.petcare.ui.components.PetProfileHeader
import com.example.petcare.ui.components.BreedInfoCard
import com.example.petcare.ui.components.PetNotesCard
import kotlinx.coroutines.flow.Flow
import com.example.petcare.data.PetEntity
import com.example.petcare.data.VaccineEntity
import com.example.petcare.data.SupplyEntity
@Composable
fun PetDetailRoute(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onSaveVaccine: (VaccineEntity) -> Unit,
    onDeleteVaccine: (VaccineEntity) -> Unit,
    onSaveSupply: (SupplyEntity) -> Unit,
    onDeleteSupply: (SupplyEntity) -> Unit,
    onEditTask: (CareTaskEntity, String, Int) -> Unit,
    onDeleteTask: (CareTaskEntity) -> Unit,
    viewModel: PetDetailViewModel = viewModel(
        factory = PetDetailViewModel.Factory,
    )
) {

    val state by viewModel.uiState
        .collectAsStateWithLifecycle()

    val isDeleted by viewModel.isDeleted
        .collectAsStateWithLifecycle()

    val isDeleting by viewModel.isDeleting
        .collectAsStateWithLifecycle()

    val deleteError by viewModel.deleteError
        .collectAsStateWithLifecycle()


    LaunchedEffect(isDeleted) {

        if (isDeleted) {

            onBack()
        }
    }


    PetDetailScreen(
        state = state,
        onBack = onBack,
        onEdit = onEdit,
        onAddTask = viewModel::addTask,
        onComplete = viewModel::complete,
        onSetReminder = viewModel::setReminder,
        observeBreed = viewModel::observeBreed,
        onSaveNotes = viewModel::saveNotes,
        onDelete = viewModel::deletePet,
        onSaveVaccine = viewModel::saveVaccine,
        onDeleteVaccine = viewModel::deleteVaccine,
        onSaveSupply = viewModel::saveSupply,
        onDeleteSupply = viewModel::deleteSupply,
        onEditTask = viewModel::editTask,
        onDeleteTask = viewModel::deleteTask,
        isDeleting = isDeleting,
        deleteError = deleteError
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetDetailScreen(
    state: PetDetailUiState,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    onAddTask: (String, Int) -> Unit,
    onComplete: (CareTaskEntity) -> Unit,
    onSetReminder: (CareTaskEntity, String?) -> Unit,
    observeBreed: (String) -> Flow<BreedEntity?>,
    onSaveNotes: (String) -> Unit,
    onDelete: (PetEntity) -> Unit,
    isDeleting: Boolean,
    deleteError: String?
) {

    var showAddDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }
    var showVaccineDialog by rememberSaveable { mutableStateOf(false) }
    var editingVaccineId by rememberSaveable { mutableStateOf<String?>(null) }
    var vaccineToDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    var showSupplyDialog by rememberSaveable { mutableStateOf(false) }
    var editingSupplyId by rememberSaveable { mutableStateOf<String?>(null) }
    var supplyToRefillId by rememberSaveable { mutableStateOf<String?>(null) }
    var supplyToDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    var editingTaskId by rememberSaveable { mutableStateOf<String?>(null) }
    var taskToDeleteId by rememberSaveable { mutableStateOf<String?>(null) }
    Scaffold(

        topBar = {

            TopAppBar(

                title = {
                    Text(
                        (state as? PetDetailUiState.Content)
                            ?.petName ?: "Pet"
                    )
                },

                navigationIcon = {

                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                },

                // A7.4 - Edit pet button

                actions = {

                    if (state is PetDetailUiState.Content) {

                        TextButton(
                            enabled = !isDeleting,

                            onClick = {
                                onEdit(state.pet.id)
                            }

                        ) {
                            Text("Edit")
                        }


                        TextButton(
                            enabled = !isDeleting,

                            onClick = {
                                showDeleteDialog = true
                            }

                        ) {

                            Text(
                                text = "Delete",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            )
        },


        floatingActionButton = {

            if (state is PetDetailUiState.Content) {

                ExtendedFloatingActionButton(

                    onClick = {
                        showAddDialog = true
                    }

                ) {
                    Text("Add care task")
                }
            }
        }

    ) { padding ->

        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {

            when (state) {

                PetDetailUiState.Loading ->

                    CircularProgressIndicator(
                        Modifier.align(Alignment.Center)
                    )


                PetDetailUiState.NotFound ->

                    Text(
                        "This pet no longer exists.",
                        Modifier.align(Alignment.Center)
                    )


                is PetDetailUiState.Content -> LazyColumn(

                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 16.dp,
                        bottom = 88.dp
                    ),

                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)

                ) {

                    // A7.1 - Pet profile header

                    item(key = "profile_header") {

                        PetProfileHeader(
                            pet = state.pet
                        )
                    }


                    // A7.2 - Breed information

                    val breedId = state.pet.breedId

                    if (breedId != null) {

                        item(key = "breed_information") {

                            val breedFlow = remember(breedId) {
                                observeBreed(breedId)
                            }

                            val breed by breedFlow
                                .collectAsStateWithLifecycle(
                                    initialValue = null
                                )

                            BreedInfoCard(
                                breed = breed,
                                breedName = state.pet.breedName
                            )
                        }
                    }
                    CareTaskCard(
                        taskUi = taskUi,

                        onComplete = {
                            onComplete(taskUi.task)
                        },

                        onSetReminder = { time ->
                            onSetReminder(taskUi.task, time)
                        },

                        onEdit = { editingTaskId = taskUi.task.id },

                        onDelete = { taskToDeleteId = taskUi.task.id }
                    )
                    // A7.3 - Pet notes

                    item(key = "pet_notes") {

                        PetNotesCard(
                            petId = state.pet.id,
                            savedNotes = state.pet.notes,
                            onSave = onSaveNotes
                        )
                    }


                    item(key = "profile_divider") {

                        HorizontalDivider()
                    }


                    // Care tasks

                    item(key = "care_tasks_title") {

                        SectionTitle("Care tasks")
                    }


                    if (state.tasks.isEmpty()) {

                        item(key = "empty_tasks") {

                            Text(
                                "No care tasks yet. Add one, e.g. Feed, every day."
                            )
                        }
                    }


                    items(
                        state.tasks,
                        key = { "task_${it.task.id}" }

                    ) { taskUi ->

                        CareTaskCard(
                            taskUi = taskUi,

                            onComplete = {
                                onComplete(taskUi.task)
                            },

                            onSetReminder = { time ->
                                onSetReminder(taskUi.task, time)
                            }
                        )
                    }
                    // Vaccines

                    item(key = "vaccines_title") {
                        SectionTitle("Vaccines")
                    }

                    if (state.vaccines.isEmpty()) {
                        item(key = "empty_vaccines") {
                            Text("No vaccines yet. Add the dates from your vet's card.")
                        }
                    }

                    items(
                        state.vaccines,
                        key = { "vaccine_${it.vaccine.id}" }
                    ) { vaccineUi ->
                        VaccineRow(
                            item = vaccineUi,
                            onEdit = {
                                editingVaccineId = vaccineUi.vaccine.id
                                showVaccineDialog = true
                            },
                            onDelete = { vaccineToDeleteId = vaccineUi.vaccine.id }
                        )
                    }

                    item(key = "add_vaccine") {
                        OutlinedButton(
                            onClick = {
                                editingVaccineId = null
                                showVaccineDialog = true
                            }
                        ) {
                            Text("Add vaccine")
                        }
                    }
                    // Supplies

                    item(key = "supplies_title") {
                        SectionTitle("Supplies")
                    }

                    if (state.supplies.isEmpty()) {
                        item(key = "empty_supplies") {
                            Text("No supplies yet. Track food or medication to see when it runs out.")
                        }
                    }

                    items(
                        state.supplies,
                        key = { "supply_${it.supply.id}" }
                    ) { supplyUi ->
                        SupplyRow(
                            item = supplyUi,
                            onRefill = { supplyToRefillId = supplyUi.supply.id },
                            onEdit = {
                                editingSupplyId = supplyUi.supply.id
                                showSupplyDialog = true
                            },
                            onDelete = { supplyToDeleteId = supplyUi.supply.id }
                        )
                    }

                    item(key = "add_supply") {
                        OutlinedButton(
                            onClick = {
                                editingSupplyId = null
                                showSupplyDialog = true
                            }
                        ) {
                            Text("Add supply")
                        }
                    }
                    // History

                    item(key = "history_title") {

                        SectionTitle("History")
                    }


                    if (state.history.isEmpty()) {

                        item(key = "empty_history") {

                            Text("Nothing completed yet.")
                        }
                    }


                    items(
                        state.history,
                        key = { "log_${it.id}" }

                    ) { log ->

                        Text(
                            "${log.title} - ${log.whenLabel}",

                            style =
                                MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }


    // Add care task dialog

    if (showAddDialog) {
        TaskDialog(
            existing = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { title, days ->
                onAddTask(title, days)
                showAddDialog = false
            }
        )
    }

    if (editingTaskId != null && state is PetDetailUiState.Content) {
        val editing = state.tasks
            .firstOrNull { it.task.id == editingTaskId }?.task

        if (editing != null) {
            TaskDialog(
                existing = editing,
                onDismiss = { editingTaskId = null },
                onConfirm = { title, days ->
                    onEditTask(editing, title, days)
                    editingTaskId = null
                }
            )
        }
    }

    if (taskToDeleteId != null && state is PetDetailUiState.Content) {
        val toDelete = state.tasks
            .firstOrNull { it.task.id == taskToDeleteId }?.task

        if (toDelete != null) {
            AlertDialog(
                onDismissRequest = { taskToDeleteId = null },
                title = { Text("Delete task?") },
                text = {
                    Text(
                        "Delete ${toDelete.title}? Its history lines stay in the list."
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        onDeleteTask(toDelete)
                        taskToDeleteId = null
                    }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { taskToDeleteId = null }) { Text("Cancel") }
                }
            )
        }
    }

    if (
        showDeleteDialog &&
        state is PetDetailUiState.Content
    ) {

        AlertDialog(

            onDismissRequest = {

                if (!isDeleting) {
                    showDeleteDialog = false
                }
            },

            title = {
                Text("Delete pet?")
            },

            text = {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        "Delete ${state.pet.name} and all associated " +
                                "tasks, vaccines, supplies and history?"
                    )

                    Text("This action cannot be undone.")

                    if (deleteError != null) {

                        Text(
                            text = deleteError,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },

            confirmButton = {

                TextButton(

                    enabled = !isDeleting,

                    onClick = {
                        onDelete(state.pet)
                    }

                ) {

                    Text(
                        text = if (isDeleting)
                            "Deleting..."
                        else
                            "Delete",

                        color = MaterialTheme.colorScheme.error
                    )
                }
            },

            dismissButton = {

                TextButton(

                    enabled = !isDeleting,

                    onClick = {
                        showDeleteDialog = false
                    }

                ) {
                    Text("Cancel")
                }
            }
        )
    }
    if (showVaccineDialog && state is PetDetailUiState.Content) {
        VaccineDialog(
            petId = state.pet.id,
            species = state.species,
            existing = state.vaccines
                .firstOrNull { it.vaccine.id == editingVaccineId }?.vaccine,
            onDismiss = { showVaccineDialog = false },
            onSave = { vaccine ->
                onSaveVaccine(vaccine)
                showVaccineDialog = false
            }
        )
    }

    if (vaccineToDeleteId != null && state is PetDetailUiState.Content) {
        val toDelete = state.vaccines
            .firstOrNull { it.vaccine.id == vaccineToDeleteId }?.vaccine

        if (toDelete != null) {
            AlertDialog(
                onDismissRequest = { vaccineToDeleteId = null },
                title = { Text("Delete vaccine?") },
                text = { Text("Delete ${toDelete.name} for ${state.pet.name}?") },
                confirmButton = {
                    TextButton(onClick = {
                        onDeleteVaccine(toDelete)
                        vaccineToDeleteId = null
                    }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { vaccineToDeleteId = null }) { Text("Cancel") }
                }
            )
        }
    }
    if (showSupplyDialog && state is PetDetailUiState.Content) {
        SupplyDialog(
            petId = state.pet.id,
            existing = state.supplies
                .firstOrNull { it.supply.id == editingSupplyId }?.supply,
            onDismiss = { showSupplyDialog = false },
            onSave = { supply ->
                onSaveSupply(supply)
                showSupplyDialog = false
            }
        )
    }

    if (supplyToRefillId != null && state is PetDetailUiState.Content) {
        val toRefill = state.supplies
            .firstOrNull { it.supply.id == supplyToRefillId }?.supply

        if (toRefill != null) {
            RefillDialog(
                supply = toRefill,
                onDismiss = { supplyToRefillId = null },
                onRefill = { amount ->
                    onSaveSupply(
                        toRefill.copy(
                            quantityLeft = amount,
                            updatedAt = System.currentTimeMillis(),
                            lastNotifiedAt = null
                        )
                    )
                    supplyToRefillId = null
                }
            )
        }
    }

    if (supplyToDeleteId != null && state is PetDetailUiState.Content) {
        val toDelete = state.supplies
            .firstOrNull { it.supply.id == supplyToDeleteId }?.supply

        if (toDelete != null) {
            AlertDialog(
                onDismissRequest = { supplyToDeleteId = null },
                title = { Text("Delete supply?") },
                text = { Text("Delete ${toDelete.name} for ${state.pet.name}?") },
                confirmButton = {
                    TextButton(onClick = {
                        onDeleteSupply(toDelete)
                        supplyToDeleteId = null
                    }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { supplyToDeleteId = null }) { Text("Cancel") }
                }
            )
        }
    }
}


@Composable
fun SectionTitle(text: String) {

    Text(
        text = text,

        style = MaterialTheme.typography.titleSmall,

        modifier = Modifier.padding(top = 8.dp)
    )
}


val REMINDER_OPTIONS: List<String?> =
    listOf(null, "08:00", "13:00", "20:00")


@Composable
@Composable
fun CareTaskCard(
    taskUi: CareTaskUi,
    onComplete: () -> Unit,
    onSetReminder: (String?) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    var showTimePicker by rememberSaveable {
        mutableStateOf(false)
    }

    val reminderTime = taskUi.task.reminderTime

    Card(
        Modifier.fillMaxWidth()
    ) {

        Column(
            Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(4.dp)

        ) {

            Text(
                taskUi.task.title,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                taskUi.frequencyLabel,
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                taskUi.lastDoneLabel,
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                taskUi.nextDueLabel,

                style = MaterialTheme.typography.bodySmall,

                color = if (taskUi.isDue)
                    MaterialTheme.colorScheme.error
                else
                    MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    "Reminder: ${reminderTime ?: "Off"}",
                    style = MaterialTheme.typography.labelLarge,
                    modifier = Modifier.weight(1f)
                )

                TextButton(onClick = { showTimePicker = true }) {
                    Text(if (reminderTime == null) "Set time" else "Change")
                }

                if (reminderTime != null) {
                    TextButton(onClick = { onSetReminder(null) }) {
                        Text("Off")
                    }
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                TextButton(onClick = onEdit) {
                    Text("Edit")
                }

                TextButton(onClick = onDelete) {
                    Text(
                        "Delete",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(Modifier.weight(1f))

                Button(onClick = onComplete) {
                    Text("Mark done")
                }
            }
        }
    }

    if (showTimePicker) {

        ReminderTimeDialog(
            current = reminderTime,
            onDismiss = { showTimePicker = false },
            onConfirm = { time ->
                onSetReminder(time)
                showTimePicker = false
            }
        )
    }
}