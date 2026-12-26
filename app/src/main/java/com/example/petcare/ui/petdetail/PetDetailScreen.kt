package com.example.petcare.ui.petdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.petcare.data.BreedEntity
import com.example.petcare.data.CareTaskEntity
import com.example.petcare.data.PetEntity
import com.example.petcare.data.SupplyEntity
import com.example.petcare.data.VaccineEntity
import com.example.petcare.ui.components.BreedInfoCard
import com.example.petcare.ui.components.PetNotesCard
import com.example.petcare.ui.components.PetProfileHeader
import com.example.petcare.ui.theme.PetCareButtonShape
import com.example.petcare.ui.theme.PetCareDialogShape
import kotlinx.coroutines.flow.Flow

// PET DETAIL ROUTE

@Composable
fun PetDetailRoute(
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    viewModel: PetDetailViewModel = viewModel(
        factory = PetDetailViewModel.Factory
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val isDeleted by viewModel.isDeleted.collectAsStateWithLifecycle()
    val isDeleting by viewModel.isDeleting.collectAsStateWithLifecycle()
    val deleteError by viewModel.deleteError.collectAsStateWithLifecycle()

    LaunchedEffect(isDeleted) {
        if (isDeleted) onBack()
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

// MAIN PET DETAIL SCREEN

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
    onSaveVaccine: (VaccineEntity) -> Unit,
    onDeleteVaccine: (VaccineEntity) -> Unit,
    onSaveSupply: (SupplyEntity) -> Unit,
    onDeleteSupply: (SupplyEntity) -> Unit,
    onEditTask: (CareTaskEntity, String, Int) -> Unit,
    onDeleteTask: (CareTaskEntity) -> Unit,
    isDeleting: Boolean,
    deleteError: String?
) {
    val colors = MaterialTheme.colorScheme

    // Dialog states

    var showAddDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var showDeleteDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var showVaccineDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var editingVaccineId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var vaccineToDeleteId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var showSupplyDialog by rememberSaveable {
        mutableStateOf(false)
    }

    var editingSupplyId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var supplyToRefillId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var supplyToDeleteId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var editingTaskId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var taskToDeleteId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    Scaffold(
        containerColor = colors.background,

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Pet profile",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },

                actions = {
                    if (state is PetDetailUiState.Content) {

                        IconButton(
                            enabled = !isDeleting,
                            onClick = {
                                onEdit(state.pet.id)
                            }
                        ) {
                            Icon(
                                Icons.Default.Edit,
                                contentDescription = "Edit pet"
                            )
                        }

                        IconButton(
                            enabled = !isDeleting,
                            onClick = {
                                showDeleteDialog = true
                            }
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete pet",
                                tint = if (isDeleting)
                                    colors.onSurface.copy(alpha = 0.38f)
                                else
                                    colors.error
                            )
                        }
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.onBackground,
                    navigationIconContentColor = colors.primary,
                    actionIconContentColor = colors.primary
                )
            )
        },

        floatingActionButton = {
            if (state is PetDetailUiState.Content) {

                ExtendedFloatingActionButton(
                    onClick = {
                        showAddDialog = true
                    },

                    icon = {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = null
                        )
                    },

                    text = {
                        Text(
                            "Add care task",
                            fontWeight = FontWeight.SemiBold
                        )
                    },

                    shape = PetCareButtonShape,
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                )
            }
        }

    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (state) {

                // LOADING STATE

                PetDetailUiState.Loading -> {

                    ProfileLoadingState(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // PET NOT FOUND

                PetDetailUiState.NotFound -> {

                    ProfileNotFoundState(
                        onBack = onBack,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // PROFILE CONTENT

                is PetDetailUiState.Content -> {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),

                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 12.dp,
                            bottom = 104.dp
                        ),

                        verticalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {

                        // D3 - PET PROFILE

                        item(key = "profile_header") {
                            PetProfileHeader(
                                pet = state.pet
                            )
                        }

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

                        item(key = "pet_notes") {
                            PetNotesCard(
                                petId = state.pet.id,
                                savedNotes = state.pet.notes,
                                onSave = onSaveNotes
                            )
                        }

                        item(key = "profile_divider") {
                            HorizontalDivider(
                                color = colors.outlineVariant
                            )
                        }

                        // D4 - CARE TASKS

                        item(key = "care_tasks_title") {

                            CareSectionHeader(
                                title = "Care tasks",
                                subtitle = "Manage your pet's daily routine",
                                count = state.tasks.size
                            )
                        }

                        if (state.tasks.isEmpty()) {

                            item(key = "empty_tasks") {

                                CareEmptyState(
                                    title = "No care tasks yet",

                                    description =
                                        "Create a routine for feeding, " +
                                                "grooming and other care activities.",

                                    actionLabel = "Add care task",

                                    onAction = {
                                        showAddDialog = true
                                    }
                                )
                            }
                        }

                        items(
                            items = state.tasks,
                            key = { "task_${it.task.id}" }
                        ) { taskUi ->

                            CareTaskCard(
                                taskUi = taskUi,

                                onComplete = {
                                    onComplete(taskUi.task)
                                },

                                onSetReminder = { time ->
                                    onSetReminder(taskUi.task, time)
                                },

                                onEdit = {
                                    editingTaskId = taskUi.task.id
                                },

                                onDelete = {
                                    taskToDeleteId = taskUi.task.id
                                }
                            )
                        }

                        // D5 - VACCINES

                        item(key = "vaccines_title") {

                            CareSectionHeader(
                                title = "Vaccines",
                                subtitle = "Manage vaccination records",
                                count = state.vaccines.size
                            )
                        }

                        if (state.vaccines.isEmpty()) {

                            item(key = "empty_vaccines") {

                                CareEmptyState(
                                    title = "No vaccines recorded",

                                    description =
                                        "Add vaccination dates from " +
                                                "your veterinarian's records."
                                )
                            }
                        }

                        items(
                            items = state.vaccines,
                            key = { "vaccine_${it.vaccine.id}" }
                        ) { vaccineUi ->

                            VaccineRow(
                                item = vaccineUi,

                                onEdit = {
                                    editingVaccineId =
                                        vaccineUi.vaccine.id

                                    showVaccineDialog = true
                                },

                                onDelete = {
                                    vaccineToDeleteId =
                                        vaccineUi.vaccine.id
                                }
                            )
                        }

                        item(key = "add_vaccine") {

                            ProfileAddButton(
                                text = "Add vaccine",

                                onClick = {
                                    editingVaccineId = null
                                    showVaccineDialog = true
                                }
                            )
                        }

                        // D6 - SUPPLIES

                        item(key = "supplies_title") {

                            CareSectionHeader(
                                title = "Supplies",
                                subtitle = "Manage food and other essentials",
                                count = state.supplies.size
                            )
                        }

                        if (state.supplies.isEmpty()) {

                            item(key = "empty_supplies") {

                                CareEmptyState(
                                    title = "No supplies tracked",

                                    description =
                                        "Track your supplies to estimate " +
                                                "when they need replenishing."
                                )
                            }
                        }

                        items(
                            items = state.supplies,
                            key = { "supply_${it.supply.id}" }
                        ) { supplyUi ->

                            SupplyRow(
                                item = supplyUi,

                                onRefill = {
                                    supplyToRefillId =
                                        supplyUi.supply.id
                                },

                                onEdit = {
                                    editingSupplyId =
                                        supplyUi.supply.id

                                    showSupplyDialog = true
                                },

                                onDelete = {
                                    supplyToDeleteId =
                                        supplyUi.supply.id
                                }
                            )
                        }

                        item(key = "add_supply") {

                            ProfileAddButton(
                                text = "Add supply",

                                onClick = {
                                    editingSupplyId = null
                                    showSupplyDialog = true
                                }
                            )
                        }

                        // D4 - CARE HISTORY

                        item(key = "history_title") {

                            CareSectionHeader(
                                title = "Care history",
                                subtitle = "Keep track of completed activities",
                                count = state.history.size
                            )
                        }

                        if (state.history.isEmpty()) {

                            item(key = "empty_history") {

                                CareEmptyState(
                                    title = "No activity yet",

                                    description =
                                        "Completed care tasks will " +
                                                "appear here automatically."
                                )
                            }
                        }

                        items(
                            items = state.history,
                            key = { "log_${it.id}" }
                        ) { log ->

                            CareHistoryCard(
                                title = log.title,
                                whenLabel = log.whenLabel
                            )
                        }
                    }
                }
            }
        }
    }

    // ADD CARE TASK DIALOG

    if (showAddDialog) {

        TaskDialog(
            existing = null,

            onDismiss = {
                showAddDialog = false
            },

            onConfirm = { title, days ->
                onAddTask(title, days)
                showAddDialog = false
            }
        )
    }

    // EDIT CARE TASK DIALOG

    if (
        editingTaskId != null &&
        state is PetDetailUiState.Content
    ) {
        val editing = state.tasks
            .firstOrNull {
                it.task.id == editingTaskId
            }?.task

        if (editing != null) {

            TaskDialog(
                existing = editing,

                onDismiss = {
                    editingTaskId = null
                },

                onConfirm = { title, days ->
                    onEditTask(editing, title, days)
                    editingTaskId = null
                }
            )
        }
    }

    // DELETE CARE TASK DIALOG

    if (
        taskToDeleteId != null &&
        state is PetDetailUiState.Content
    ) {
        val toDelete = state.tasks
            .firstOrNull {
                it.task.id == taskToDeleteId
            }?.task

        if (toDelete != null) {

            DeleteConfirmationDialog(
                title = "Delete task?",

                message =
                    "Delete ${toDelete.title}?",

                detail =
                    "Its completed history records will be kept.",

                onDismiss = {
                    taskToDeleteId = null
                },

                onConfirm = {
                    onDeleteTask(toDelete)
                    taskToDeleteId = null
                }
            )
        }
    }

    // DELETE PET DIALOG

    if (
        showDeleteDialog &&
        state is PetDetailUiState.Content
    ) {
        DeleteConfirmationDialog(
            title = "Delete pet?",

            message =
                "Delete ${state.pet.name} and all associated " +
                        "tasks, vaccines, supplies and history?",

            detail = "This action cannot be undone.",

            isDeleting = isDeleting,

            error = deleteError,

            onDismiss = {
                if (!isDeleting) {
                    showDeleteDialog = false
                }
            },

            onConfirm = {
                onDelete(state.pet)
            }
        )
    }

    // ADD / EDIT VACCINE DIALOG

    if (
        showVaccineDialog &&
        state is PetDetailUiState.Content
    ) {
        VaccineDialog(
            petId = state.pet.id,
            species = state.species,

            existing = state.vaccines
                .firstOrNull {
                    it.vaccine.id == editingVaccineId
                }?.vaccine,

            onDismiss = {
                showVaccineDialog = false
            },

            onSave = { vaccine ->
                onSaveVaccine(vaccine)
                showVaccineDialog = false
            }
        )
    }

    // DELETE VACCINE DIALOG

    if (
        vaccineToDeleteId != null &&
        state is PetDetailUiState.Content
    ) {
        val toDelete = state.vaccines
            .firstOrNull {
                it.vaccine.id == vaccineToDeleteId
            }?.vaccine

        if (toDelete != null) {

            DeleteConfirmationDialog(
                title = "Delete vaccine?",

                message =
                    "Delete ${toDelete.name} for ${state.pet.name}?",

                detail =
                    "This vaccination record will be removed.",

                onDismiss = {
                    vaccineToDeleteId = null
                },

                onConfirm = {
                    onDeleteVaccine(toDelete)
                    vaccineToDeleteId = null
                }
            )
        }
    }

    // ADD / EDIT SUPPLY DIALOG

    if (
        showSupplyDialog &&
        state is PetDetailUiState.Content
    ) {
        SupplyDialog(
            petId = state.pet.id,

            existing = state.supplies
                .firstOrNull {
                    it.supply.id == editingSupplyId
                }?.supply,

            onDismiss = {
                showSupplyDialog = false
            },

            onSave = { supply ->
                onSaveSupply(supply)
                showSupplyDialog = false
            }
        )
    }

    // REFILL SUPPLY DIALOG

    if (
        supplyToRefillId != null &&
        state is PetDetailUiState.Content
    ) {
        val toRefill = state.supplies
            .firstOrNull {
                it.supply.id == supplyToRefillId
            }?.supply

        if (toRefill != null) {

            RefillDialog(
                supply = toRefill,

                onDismiss = {
                    supplyToRefillId = null
                },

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

    // DELETE SUPPLY DIALOG

    if (
        supplyToDeleteId != null &&
        state is PetDetailUiState.Content
    ) {
        val toDelete = state.supplies
            .firstOrNull {
                it.supply.id == supplyToDeleteId
            }?.supply

        if (toDelete != null) {

            DeleteConfirmationDialog(
                title = "Delete supply?",

                message =
                    "Delete ${toDelete.name} for ${state.pet.name}?",

                detail =
                    "This supply will no longer be tracked.",

                onDismiss = {
                    supplyToDeleteId = null
                },

                onConfirm = {
                    onDeleteSupply(toDelete)
                    supplyToDeleteId = null
                }
            )
        }
    }
}

// D9 - REUSABLE DELETE CONFIRMATION DIALOG

@Composable
private fun DeleteConfirmationDialog(
    title: String,
    message: String,
    detail: String,
    isDeleting: Boolean = false,
    error: String? = null,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    AlertDialog(
        onDismissRequest = {
            if (!isDeleting) onDismiss()
        },

        shape = PetCareDialogShape,
        containerColor = colors.surface,

        icon = {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.errorContainer,
                contentColor = colors.onErrorContainer
            ) {
                Box(
                    modifier = Modifier.size(58.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },

        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },

        text = {
            Column(
                verticalArrangement =
                    Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.onSurface
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = colors.errorContainer,
                    contentColor = colors.onErrorContainer
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )

                        Text(
                            text = detail,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (error != null) {
                    Text(
                        text = error,
                        color = colors.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },

        confirmButton = {
            Button(
                enabled = !isDeleting,
                onClick = onConfirm,
                shape = PetCareButtonShape,

                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.error,
                    contentColor = colors.onError
                )
            ) {
                if (isDeleting) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = colors.onSurfaceVariant
                    )

                    Spacer(Modifier.width(8.dp))
                }

                Text(
                    if (isDeleting) "Deleting..." else "Delete"
                )
            }
        },

        dismissButton = {
            TextButton(
                enabled = !isDeleting,
                onClick = onDismiss
            ) {
                Text("Cancel")
            }
        }
    )
}

// D9 - PROFILE LOADING STATE

@Composable
private fun ProfileLoadingState(
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(42.dp),
            color = colors.primary,
            strokeWidth = 4.dp
        )

        Text(
            text = "Loading pet profile...",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// D9 - PET NOT FOUND STATE

@Composable
private fun ProfileNotFoundState(
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer
        ) {
            Box(
                modifier = Modifier.size(76.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Text(
            text = "Pet not found",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "This pet no longer exists.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Button(
            onClick = onBack,
            shape = PetCareButtonShape
        ) {
            Text("Back to my pets")
        }
    }
}

// REUSABLE ADD BUTTON

@Composable
private fun ProfileAddButton(
    text: String,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp),
        shape = PetCareButtonShape
    ) {
        Icon(
            Icons.Default.Add,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )

        Spacer(Modifier.width(8.dp))

        Text(text)
    }
}

// EXISTING SECTION TITLE HELPER

@Composable
fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(
            top = 12.dp,
            bottom = 4.dp
        )
    )
}