
package com.example.petcare.ui.pets

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.petcare.data.BreedEntity
import com.example.petcare.ui.theme.PetCareInputShape
import com.example.petcare.ui.theme.PetCareButtonShape


// ==========================================
// PROFESSIONAL BREED PICKER
// ==========================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreedPicker(
    breeds: List<BreedEntity>,
    filteredBreeds: List<BreedEntity>,
    query: String,
    onQueryChange: (String) -> Unit,
    onSelect: (BreedEntity?) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {

    val colors = MaterialTheme.colorScheme


    ModalBottomSheet(

        onDismissRequest = onDismiss,

        containerColor = colors.surface,

        contentColor = colors.onSurface,

        shape = RoundedCornerShape(
            topStart = 28.dp,
            topEnd = 28.dp
        )

    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),

            verticalArrangement = Arrangement.spacedBy(16.dp)

        ) {


            // ==========================================
            // SHEET HEADER
            // ==========================================

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically

            ) {

                Column(

                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)

                ) {

                    Text(
                        text = "Select breed",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "Find the right breed for your pet",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }


                IconButton(
                    onClick = onDismiss
                ) {

                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Close breed picker"
                    )
                }
            }


            // ==========================================
            // SEARCH FIELD
            // ==========================================

            OutlinedTextField(

                value = query,

                onValueChange = onQueryChange,

                label = {
                    Text("Search breeds")
                },

                placeholder = {
                    Text("Enter breed name")
                },

                leadingIcon = {

                    Icon(
                        Icons.Default.Search,
                        contentDescription = null
                    )
                },

                trailingIcon = {

                    if (query.isNotEmpty()) {

                        IconButton(
                            onClick = {
                                onQueryChange("")
                            }
                        ) {

                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Clear search"
                            )
                        }
                    }
                },

                singleLine = true,

                shape = PetCareInputShape,

                modifier = Modifier.fillMaxWidth()
            )


            // ==========================================
            // BREED LIST
            // ==========================================

            LazyColumn(

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp),

                verticalArrangement =
                    Arrangement.spacedBy(8.dp),

                contentPadding = PaddingValues(
                    bottom = 20.dp
                )

            ) {


                // Unknown or mixed breed

                item(key = "unknown_breed") {

                    UnknownBreedCard(
                        onClick = {
                            onSelect(null)
                        }
                    )
                }


                // ==========================================
                // OFFLINE OR EMPTY CACHE
                // ==========================================

                if (breeds.isEmpty()) {

                    item(key = "offline_breeds") {

                        BreedEmptyState(

                            title = "Breeds need internet the first time",

                            description = "Connect to the internet " +
                                    "to download the available breeds.",

                            actionLabel = "Retry",

                            onAction = onRetry
                        )
                    }


                    // ==========================================
                    // NO SEARCH RESULTS
                    // ==========================================

                } else if (filteredBreeds.isEmpty()) {

                    item(key = "no_matching_breeds") {

                        BreedEmptyState(

                            title = "No matching breeds",

                            description = "Try searching with a " +
                                    "different breed name.",

                            actionLabel = "Clear search",

                            onAction = {
                                onQueryChange("")
                            }
                        )
                    }


                    // ==========================================
                    // AVAILABLE BREEDS
                    // ==========================================

                } else {

                    item(key = "breed_count") {

                        Row(

                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    top = 8.dp,
                                    bottom = 4.dp
                                ),

                            verticalAlignment =
                                Alignment.CenterVertically

                        ) {

                            Text(

                                text = if (query.isBlank())
                                    "Available breeds"
                                else
                                    "Search results",

                                style = MaterialTheme.typography.titleSmall,

                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(Modifier.weight(1f))

                            Text(
                                text = "${filteredBreeds.size} breeds",
                                style = MaterialTheme.typography.labelMedium,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }


                    items(

                        items = filteredBreeds,

                        key = { "breed_${it.id}" }

                    ) { breed ->

                        BreedOptionRow(

                            breed = breed,

                            onClick = {
                                onSelect(breed)
                            }
                        )
                    }
                }
            }
        }
    }
}


// ==========================================
// UNKNOWN / MIXED BREED OPTION
// ==========================================

@Composable
private fun UnknownBreedCard(
    onClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    Surface(

        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),

        shape = RoundedCornerShape(16.dp),

        color = colors.primaryContainer,

        contentColor = colors.onPrimaryContainer

    ) {

        Row(

            modifier = Modifier.padding(16.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.spacedBy(12.dp)

        ) {

            Surface(

                shape = RoundedCornerShape(12.dp),

                color = colors.primary,

                contentColor = colors.onPrimary

            ) {

                Box(

                    modifier = Modifier.size(44.dp),

                    contentAlignment = Alignment.Center

                ) {

                    Text(
                        text = "?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }


            Column(

                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)

            ) {

                Text(
                    text = "Unknown / mixed",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Continue without a specific breed",
                    style = MaterialTheme.typography.bodySmall
                )
            }


            Icon(
                Icons.Default.KeyboardArrowRight,
                contentDescription = null
            )
        }
    }
}


// ==========================================
// PROFESSIONAL BREED ROW
// ==========================================

@Composable
private fun BreedOptionRow(
    breed: BreedEntity,
    onClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    OutlinedCard(

        onClick = onClick,

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(14.dp),

        colors = CardDefaults.outlinedCardColors(
            containerColor = colors.surface
        ),

        border = BorderStroke(
            1.dp,
            colors.outlineVariant
        )

    ) {

        Row(

            modifier = Modifier.padding(12.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.spacedBy(12.dp)

        ) {

            Surface(

                shape = RoundedCornerShape(12.dp),

                color = colors.primaryContainer,

                contentColor = colors.onPrimaryContainer

            ) {

                Box(

                    modifier = Modifier.size(44.dp),

                    contentAlignment = Alignment.Center

                ) {

                    Text(

                        text = breed.name
                            .trim()
                            .take(1)
                            .uppercase()
                            .ifEmpty { "?" },

                        style = MaterialTheme.typography.titleMedium,

                        fontWeight = FontWeight.Bold
                    )
                }
            }


            Text(

                text = breed.name,

                modifier = Modifier.weight(1f),

                style = MaterialTheme.typography.bodyLarge,

                fontWeight = FontWeight.Medium
            )


            Icon(
                Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant
            )
        }
    }
}


// ==========================================
// BREED EMPTY / OFFLINE STATE
// ==========================================

@Composable
private fun BreedEmptyState(
    title: String,
    description: String,
    actionLabel: String,
    onAction: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    OutlinedCard(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.outlinedCardColors(
            containerColor = colors.surface
        ),

        border = BorderStroke(
            1.dp,
            colors.outlineVariant
        )

    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),

            horizontalAlignment = Alignment.CenterHorizontally,

            verticalArrangement = Arrangement.spacedBy(12.dp)

        ) {

            Surface(

                shape = RoundedCornerShape(18.dp),

                color = colors.primaryContainer,

                contentColor = colors.onPrimaryContainer

            ) {

                Box(

                    modifier = Modifier.size(56.dp),

                    contentAlignment = Alignment.Center

                ) {

                    Icon(
                        Icons.Default.Info,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }


            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )


            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )


            Button(

                onClick = onAction,

                shape = PetCareButtonShape

            ) {

                Icon(
                    Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(actionLabel)
            }
        }
    }
}
