package com.example.petcare.ui.pets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.petcare.data.CareTaskEntity
import com.example.petcare.data.PetEntity
import com.example.petcare.data.VaccineEntity
import com.example.petcare.ui.components.PetAvatar
import com.example.petcare.ui.theme.PetCareCardShape
import com.example.petcare.ui.theme.PetCareButtonShape
import com.example.petcare.ui.today.TodayItem
import com.example.petcare.ui.today.TodayViewModel
import com.example.petcare.ui.today.dueTodaySection


// ==========================================
// ROUTE
// ==========================================

@Composable
fun PetsRoute(
    onAddPet: () -> Unit,
    onOpenPet: (String) -> Unit,
    onOpenSettings: () -> Unit,

    viewModel: PetsViewModel = viewModel(
        factory = PetsViewModel.Factory
    ),

    todayViewModel: TodayViewModel = viewModel(
        factory = TodayViewModel.Factory
    )
) {

    val state by viewModel.uiState
        .collectAsStateWithLifecycle()

    val todayItems by todayViewModel.items
        .collectAsStateWithLifecycle()

    PetsScreen(
        state = state,
        todayItems = todayItems,
        onAddPet = onAddPet,
        onOpenPet = onOpenPet,
        onOpenSettings = onOpenSettings,
        onMarkDone = todayViewModel::markDone,
        onCompleteVaccine = todayViewModel::completeVaccine
    )
}


// ==========================================
// MAIN SCREEN
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetsScreen(
    state: PetsUiState,
    todayItems: List<TodayItem> = emptyList(),
    onAddPet: () -> Unit,
    onOpenPet: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onMarkDone: (CareTaskEntity) -> Unit,
    onCompleteVaccine: (VaccineEntity, Long) -> Unit
) {

    val colors = MaterialTheme.colorScheme

    Scaffold(

        containerColor = colors.background,

        topBar = {

            DashboardTopBar(
                onOpenSettings = onOpenSettings
            )
        },

        floatingActionButton = {

            if (state is PetsUiState.Content) {

                ExtendedFloatingActionButton(

                    onClick = onAddPet,

                    containerColor = colors.primary,

                    contentColor = colors.onPrimary,

                    shape = PetCareButtonShape,

                    icon = {

                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = null
                        )
                    },

                    text = {
                        Text("Add pet")
                    }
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

                PetsUiState.Loading -> {

                    CircularProgressIndicator(

                        modifier = Modifier.align(
                            Alignment.Center
                        ),

                        color = colors.primary
                    )
                }

                PetsUiState.Empty -> {

                    EmptyPetsContent(

                        modifier = Modifier.align(
                            Alignment.Center
                        ),

                        onAddPet = onAddPet
                    )
                }

                is PetsUiState.Content -> {

                    LazyColumn(

                        modifier = Modifier.fillMaxSize(),

                        contentPadding = PaddingValues(
                            start = 20.dp,
                            end = 20.dp,
                            top = 12.dp,
                            bottom = 100.dp
                        ),

                        verticalArrangement =
                            Arrangement.spacedBy(14.dp)

                    ) {

                        item(key = "dashboard_intro") {

                            DashboardIntroduction()
                        }

                        item(key = "dashboard_overview") {

                            CareOverviewCard(
                                petCount = state.pets.size,
                                dueCount = todayItems.size
                            )
                        }

                        dueTodaySection(
                            todayItems = todayItems,
                            onOpenPet = onOpenPet,
                            onMarkDone = onMarkDone,
                            onCompleteVaccine = onCompleteVaccine
                        )

                        item(key = "pets_section_title") {

                            PetsSectionHeader(
                                count = state.pets.size
                            )
                        }

                        items(
                            items = state.pets,
                            key = { it.id }
                        ) { pet ->

                            PetRow(
                                pet = pet,
                                onClick = {
                                    onOpenPet(pet.id)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}


// ==========================================
// TOP BAR
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardTopBar(
    onOpenSettings: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    TopAppBar(

        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = colors.background,
            titleContentColor = colors.primary
        ),

        title = {

            Row(

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)

            ) {

                Surface(

                    modifier = Modifier.size(40.dp),

                    shape = MaterialTheme.shapes.medium,

                    color = colors.primary

                ) {

                    Box(
                        contentAlignment = Alignment.Center
                    ) {

                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = null,
                            tint = colors.onPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Text(
                    text = "petcare.",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        },

        actions = {

            Surface(

                modifier = Modifier.padding(end = 16.dp),

                shape = CircleShape,

                color = colors.surface,

                border = BorderStroke(
                    1.dp,
                    colors.outlineVariant
                )

            ) {

                IconButton(
                    onClick = onOpenSettings
                ) {

                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Settings",
                        tint = colors.primary
                    )
                }
            }
        }
    )
}


// ==========================================
// INTRODUCTION
// ==========================================

@Composable
private fun DashboardIntroduction() {

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = "My companions",
            style = MaterialTheme.typography.headlineLarge,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "A little care goes a long way.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


// ==========================================
// CARE OVERVIEW
// ==========================================

@Composable
private fun CareOverviewCard(
    petCount: Int,
    dueCount: Int
) {

    val colors = MaterialTheme.colorScheme

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = MaterialTheme.shapes.extraLarge,

        colors = CardDefaults.cardColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary
        )

    ) {

        Column(

            modifier = Modifier.padding(22.dp),

            verticalArrangement =
                Arrangement.spacedBy(18.dp)

        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.SpaceBetween

            ) {

                Text(
                    text = "YOUR CARE OVERVIEW",
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onPrimary.copy(alpha = 0.85f)
                )

                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth()
            ) {

                OverviewStat(
                    modifier = Modifier.weight(1f),
                    value = petCount.toString(),
                    label = "Your pets"
                )

                Box(
                    modifier = Modifier
                        .height(60.dp)
                        .width(1.dp)
                        .background(
                            colors.onPrimary.copy(alpha = 0.25f)
                        )
                )

                OverviewStat(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 22.dp),

                    value = dueCount.toString(),

                    label = "Due today"
                )
            }

            HorizontalDivider(
                color = colors.onPrimary.copy(alpha = 0.2f)
            )

            Text(

                text = if (dueCount == 0) {
                    "You're all caught up with today's care!"
                } else {
                    "Every little moment of care matters."
                },

                style = MaterialTheme.typography.bodySmall,

                color = colors.onPrimary.copy(alpha = 0.9f)
            )
        }
    }
}


@Composable
private fun OverviewStat(
    modifier: Modifier = Modifier,
    value: String,
    label: String
) {

    Column(

        modifier = modifier,

        verticalArrangement =
            Arrangement.spacedBy(3.dp)

    ) {

        Text(
            text = value,
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onPrimary
        )

        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimary
                .copy(alpha = 0.85f)
        )
    }
}


// ==========================================
// PETS SECTION HEADER
// ==========================================

@Composable
private fun PetsSectionHeader(
    count: Int
) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.SpaceBetween

    ) {

        Text(
            text = "Your pets",
            style = MaterialTheme.typography.titleLarge
        )

        Text(

            text = if (count == 1) {
                "1 companion"
            } else {
                "$count companions"
            },

            style = MaterialTheme.typography.labelMedium,

            color = MaterialTheme.colorScheme.primary
        )
    }
}


// ==========================================
// PROFESSIONAL PET CARD
// ==========================================

@Composable
fun PetRow(
    pet: PetEntity,
    onClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    OutlinedCard(

        onClick = onClick,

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

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(14.dp)

        ) {

            PetAvatar(
                name = pet.name,
                species = pet.species,
                petId = pet.id,
                size = 68.dp
            )

            Column(

                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(5.dp)

            ) {

                Text(
                    text = pet.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                val description = buildString {

                    append(pet.species)

                    if (!pet.breedName.isNullOrBlank()) {

                        append(" · ")
                        append(pet.breedName)
                    }
                }

                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (pet.birthYear != null) {

                    Surface(

                        shape = MaterialTheme.shapes.small,

                        color = colors.primaryContainer

                    ) {

                        Text(
                            text = "Born ${pet.birthYear}",

                            modifier = Modifier.padding(
                                horizontal = 8.dp,
                                vertical = 4.dp
                            ),

                            style = MaterialTheme.typography.labelSmall,

                            color = colors.onPrimaryContainer
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.primary
            )
        }
    }
}


// ==========================================
// EMPTY STATE
// ==========================================

@Composable
private fun EmptyPetsContent(
    modifier: Modifier = Modifier,
    onAddPet: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    Column(

        modifier = modifier
            .fillMaxWidth()
            .padding(32.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.spacedBy(16.dp)

    ) {

        Surface(

            modifier = Modifier.size(112.dp),

            shape = CircleShape,

            color = colors.primaryContainer

        ) {

            Box(
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    modifier = Modifier.size(52.dp),
                    tint = colors.onPrimaryContainer
                )
            }
        }

        Text(
            text = "Every pet has a story.",
            style = MaterialTheme.typography.headlineSmall,
            color = colors.onBackground,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Add your first companion to keep all their care in one beautiful place.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.height(4.dp)
        )

        Button(

            onClick = onAddPet,

            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 54.dp),

            shape = PetCareButtonShape

        ) {

            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = null
            )

            Spacer(
                modifier = Modifier.width(8.dp)
            )

            Text("Add your first pet")
        }
    }
}