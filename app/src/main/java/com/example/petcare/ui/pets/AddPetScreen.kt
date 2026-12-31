package com.example.petcare.ui.pets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.petcare.data.BreedEntity
import com.example.petcare.data.PetEntity
import com.example.petcare.ui.theme.PetCareCardShape
import com.example.petcare.ui.theme.PetCareButtonShape
import com.example.petcare.ui.theme.PetCareInputShape
import kotlinx.coroutines.flow.Flow

val SPECIES = listOf("Dog", "Cat", "Bird", "Other")

// ==========================================
// ADD PET ROUTE
// ==========================================

@Composable
fun AddPetRoute(
    onDone: () -> Unit,
    viewModel: AddPetViewModel = viewModel(
        factory = AddPetViewModel.Factory
    )
) {
    val state by viewModel.uiState
        .collectAsStateWithLifecycle()

    val colors = MaterialTheme.colorScheme

    LaunchedEffect(state.saved) {
        if (state.saved) onDone()
    }

    when {
        state.isLoading -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = colors.background
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()

                    Spacer(Modifier.height(16.dp))

                    Text(
                        "Loading pet information...",
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        state.notFound -> {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = colors.background
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(48.dp)
                    )

                    Spacer(Modifier.height(16.dp))

                    Text(
                        "Pet not found",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Spacer(Modifier.height(16.dp))

                    Button(
                        onClick = onDone,
                        shape = PetCareButtonShape
                    ) {
                        Text("Back")
                    }
                }
            }
        }

        else -> {
            AddPetScreen(
                isSaving = state.isSaving,
                onSave = viewModel::save,
                onCancel = onDone,
                observeBreeds = viewModel::observeBreeds,
                filterBreeds = viewModel::filterBreeds,
                onRetry = viewModel::retryBreeds,
                existingPet = state.existingPet,
                isEditMode = viewModel.isEditMode,
                error = state.error
            )
        }
    }
}

// ==========================================
// ADD / EDIT PET SCREEN
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPetScreen(
    isSaving: Boolean,
    onSave: (String, String, Int?, String?, String?) -> Unit,
    onCancel: () -> Unit,
    observeBreeds: (String) -> Flow<List<BreedEntity>>,
    filterBreeds: (List<BreedEntity>, String) -> List<BreedEntity>,
    onRetry: () -> Unit,
    existingPet: PetEntity? = null,
    isEditMode: Boolean = false,
    error: String? = null
) {
    val colors = MaterialTheme.colorScheme

    val initialSpecies = SPECIES
        .firstOrNull {
            it != "Other" &&
                    it.equals(
                        existingPet?.species,
                        ignoreCase = true
                    )
        }
        ?: if (existingPet == null) "Dog" else "Other"

    // ==========================================
    // FORM STATE
    // ==========================================

    var name by rememberSaveable(existingPet?.id) {
        mutableStateOf(existingPet?.name ?: "")
    }

    var species by rememberSaveable(existingPet?.id) {
        mutableStateOf(initialSpecies)
    }

    var otherSpecies by rememberSaveable(existingPet?.id) {
        mutableStateOf(
            if (initialSpecies == "Other")
                existingPet?.species ?: ""
            else
                ""
        )
    }

    var birthYear by rememberSaveable(existingPet?.id) {
        mutableStateOf(
            existingPet?.birthYear?.toString() ?: ""
        )
    }

    var breedId by rememberSaveable(existingPet?.id) {
        mutableStateOf(existingPet?.breedId)
    }

    var breedName by rememberSaveable(existingPet?.id) {
        mutableStateOf(existingPet?.breedName)
    }

    var showBreedPicker by rememberSaveable {
        mutableStateOf(false)
    }

    var query by rememberSaveable {
        mutableStateOf("")
    }

    // ==========================================
    // LIVE VALIDATION STATE
    // ==========================================

    var nameTouched by rememberSaveable(existingPet?.id) {
        mutableStateOf(false)
    }

    var yearTouched by rememberSaveable(existingPet?.id) {
        mutableStateOf(false)
    }

    var otherTouched by rememberSaveable(existingPet?.id) {
        mutableStateOf(false)
    }

    val nameError = validatePetName(name)

    val yearError = validateBirthYear(birthYear)

    val otherError =
        species == "Other" && otherSpecies.isBlank()

    val supportsBreeds =
        species == "Dog" || species == "Cat"

    val isFormValid =
        nameError == null &&
                yearError == null &&
                !otherError

    // ==========================================
    // MAIN SCREEN
    // ==========================================

    Scaffold(
        containerColor = colors.background,

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (isEditMode)
                            "Edit pet"
                        else
                            "Add a pet",

                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },

                navigationIcon = {
                    IconButton(
                        onClick = onCancel,
                        enabled = !isSaving
                    ) {
                        Icon(
                            Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    navigationIconContentColor = colors.primary,
                    titleContentColor = colors.onBackground
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(
                    horizontal = 20.dp,
                    vertical = 12.dp
                ),

            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            PetFormHeader(
                isEditMode = isEditMode
            )

            // ==========================================
            // BASIC INFORMATION
            // ==========================================

            PetFormCard(
                title = "Basic information",
                subtitle = "Tell us about your companion"
            ) {

                // Pet name with live validation

                OutlinedTextField(
                    value = name,

                    onValueChange = {
                        name = it
                        nameTouched = true
                    },

                    label = {
                        Text("Pet name")
                    },

                    placeholder = {
                        Text("e.g. Bella")
                    },

                    leadingIcon = {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null
                        )
                    },

                    singleLine = true,

                    shape = PetCareInputShape,

                    isError = nameTouched && nameError != null,

                    supportingText = {
                        if (nameTouched && nameError != null) {
                            Text(
                                text = nameError,
                                color = colors.error
                            )
                        } else {
                            Text("Required")
                        }
                    },

                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Species",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )

                Text(
                    text = "Choose your pet's species",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )

                // Species selection grid

                SPECIES.chunked(2).forEach { options ->

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        options.forEach { option ->

                            SpeciesOptionCard(
                                species = option,

                                selected = species == option,

                                modifier = Modifier.weight(1f),

                                onClick = {
                                    if (species != option) {

                                        species = option

                                        breedId = null
                                        breedName = null
                                        query = ""
                                        showBreedPicker = false

                                        otherTouched = false
                                    }
                                }
                            )
                        }
                    }
                }

                // ==========================================
                // CUSTOM SPECIES
                // ==========================================

                if (species == "Other") {

                    OutlinedTextField(
                        value = otherSpecies,

                        onValueChange = {
                            otherSpecies = it
                            otherTouched = true
                        },

                        label = {
                            Text("What kind of pet?")
                        },

                        placeholder = {
                            Text("e.g. Rabbit")
                        },

                        singleLine = true,

                        shape = PetCareInputShape,

                        isError = otherTouched && otherError,

                        supportingText = {
                            if (otherTouched && otherError) {
                                Text(
                                    text = "Species is required",
                                    color = colors.error
                                )
                            } else {
                                Text("Required")
                            }
                        },

                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // ==========================================
            // ADDITIONAL INFORMATION
            // ==========================================

            PetFormCard(
                title = "Additional details",
                subtitle = "Personalize your pet's profile"
            ) {

                // Breed selection

                if (supportsBreeds) {

                    Text(
                        text = "Breed (optional)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )

                    OutlinedButton(
                        onClick = {
                            query = ""
                            showBreedPicker = true
                        },

                        shape = PetCareInputShape,

                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp),

                        contentPadding = PaddingValues(
                            horizontal = 16.dp,
                            vertical = 12.dp
                        )
                    ) {

                        Text(
                            text = breedName ?: "Select breed",

                            modifier = Modifier.weight(1f),

                            color = if (breedName == null)
                                colors.onSurfaceVariant
                            else
                                colors.onSurface
                        )

                        Icon(
                            Icons.Default.KeyboardArrowDown,
                            contentDescription = "Select breed"
                        )
                    }

                    Text(
                        text = "You can leave the breed unknown.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )

                    HorizontalDivider(
                        color = colors.outlineVariant
                    )
                }

                // Birth year with live validation

                OutlinedTextField(
                    value = birthYear,

                    onValueChange = {
                        birthYear = it
                            .filter(Char::isDigit)
                            .take(4)

                        yearTouched = true
                    },

                    label = {
                        Text("Birth year (optional)")
                    },

                    placeholder = {
                        Text("e.g. 2023")
                    },

                    leadingIcon = {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = null
                        )
                    },

                    singleLine = true,

                    shape = PetCareInputShape,

                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),

                    isError = yearTouched && yearError != null,

                    supportingText = {
                        if (yearTouched && yearError != null) {
                            Text(
                                text = yearError,
                                color = colors.error
                            )
                        } else {
                            Text("Leave empty if unknown.")
                        }
                    },

                    modifier = Modifier.fillMaxWidth()
                )
            }

            // ==========================================
            // SAVING ERROR
            // ==========================================

            if (error != null) {

                Surface(
                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(14.dp),

                    color = colors.errorContainer,

                    contentColor = colors.onErrorContainer
                ) {

                    Row(
                        modifier = Modifier.padding(16.dp),

                        horizontalArrangement =
                            Arrangement.spacedBy(10.dp),

                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Icon(
                            Icons.Default.Info,
                            contentDescription = null
                        )

                        Text(
                            text = error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }

            // ==========================================
            // SAVE BUTTON
            // ==========================================

            Button(
                enabled = !isSaving && isFormValid,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 54.dp),

                shape = PetCareButtonShape,

                onClick = {

                    if (isFormValid) {

                        val finalSpecies =
                            if (species == "Other")
                                otherSpecies.trim()
                            else
                                species

                        onSave(
                            name.trim(),
                            finalSpecies,
                            birthYear.toIntOrNull(),
                            if (supportsBreeds) breedId else null,
                            if (supportsBreeds) breedName else null
                        )
                    }
                }
            ) {

                if (isSaving) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = colors.onPrimary
                    )

                } else {

                    Icon(
                        Icons.Default.Check,
                        contentDescription = null
                    )
                }

                Spacer(Modifier.width(10.dp))

                Text(
                    text = when {
                        isSaving -> "Saving..."
                        isEditMode -> "Save changes"
                        else -> "Save pet"
                    },

                    fontWeight = FontWeight.SemiBold
                )
            }

            // Cancel button

            OutlinedButton(
                onClick = onCancel,

                enabled = !isSaving,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),

                shape = PetCareButtonShape
            ) {
                Text("Cancel")
            }

            Spacer(Modifier.height(12.dp))
        }
    }

    // ==========================================
    // BREED PICKER
    // ==========================================

    if (showBreedPicker && supportsBreeds) {

        val breedFlow = remember(species) {
            observeBreeds(species)
        }

        val breeds by breedFlow.collectAsStateWithLifecycle(
            initialValue = emptyList()
        )

        val filteredBreeds = remember(breeds, query) {
            filterBreeds(breeds, query)
        }

        BreedPicker(
            breeds = breeds,

            filteredBreeds = filteredBreeds,

            query = query,

            onQueryChange = {
                query = it
            },

            onSelect = { breed ->

                breedId = breed?.id
                breedName = breed?.name

                showBreedPicker = false
            },

            onRetry = onRetry,

            onDismiss = {
                showBreedPicker = false
            }
        )
    }
}

// ==========================================
// FORM HEADER
// ==========================================

@Composable
private fun PetFormHeader(
    isEditMode: Boolean
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = Modifier.fillMaxWidth(),

        shape = PetCareCardShape,

        color = colors.primaryContainer,

        contentColor = colors.onPrimaryContainer
    ) {

        Column(
            modifier = Modifier.padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,

            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Surface(
                shape = RoundedCornerShape(20.dp),

                color = colors.primary,

                contentColor = colors.onPrimary
            ) {

                Box(
                    modifier = Modifier.size(64.dp),

                    contentAlignment = Alignment.Center
                ) {

                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Text(
                text = if (isEditMode)
                    "Update your companion"
                else
                    "Meet your companion",

                style = MaterialTheme.typography.headlineSmall,

                fontWeight = FontWeight.Bold,

                textAlign = TextAlign.Center
            )

            Text(
                text = if (isEditMode)
                    "Keep your pet's information up to date."
                else
                    "A little information for a lifetime of care.",

                style = MaterialTheme.typography.bodyMedium,

                textAlign = TextAlign.Center
            )
        }
    }
}

// ==========================================
// REUSABLE FORM SECTION
// ==========================================

@Composable
private fun PetFormCard(
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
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

            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.onSurfaceVariant
            )

            HorizontalDivider(
                color = colors.outlineVariant
            )

            content()
        }
    }
}

// ==========================================
// SPECIES SELECTION CARD
// ==========================================

@Composable
private fun SpeciesOptionCard(
    species: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val symbol = when (species) {
        "Dog" -> "🐶"
        "Cat" -> "🐱"
        "Bird" -> "🐦"
        else -> "🐾"
    }

    OutlinedCard(
        onClick = onClick,

        modifier = modifier,

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.outlinedCardColors(
            containerColor = if (selected)
                colors.primaryContainer
            else
                colors.surface
        ),

        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,

            color = if (selected)
                colors.primary
            else
                colors.outlineVariant
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),

            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = symbol,
                    style = MaterialTheme.typography.headlineMedium
                )

                Spacer(Modifier.weight(1f))

                if (selected) {

                    Icon(
                        Icons.Default.Check,
                        contentDescription = "Selected",
                        tint = colors.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = species,

                style = MaterialTheme.typography.titleSmall,

                fontWeight = FontWeight.SemiBold,

                color = if (selected)
                    colors.onPrimaryContainer
                else
                    colors.onSurface
            )
        }
    }
}