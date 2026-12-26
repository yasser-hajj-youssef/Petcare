package com.example.petcare.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.petcare.data.PetEntity
import java.time.Year

@Composable
fun PetProfileHeader(pet: PetEntity) {

    val colors = MaterialTheme.colorScheme

    val age = pet.birthYear?.let {
        (Year.now().value - it).coerceAtLeast(0)
    }

    val ageLabel = when (age) {
        null -> "Not specified"
        0 -> "Less than 1 year"
        1 -> "About 1 year"
        else -> "About $age years"
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = colors.primary,
        contentColor = colors.onPrimary
    ) {
        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Box(
                    modifier = Modifier
                        .background(
                            color = colors.onPrimary.copy(alpha = 0.18f),
                            shape = CircleShape
                        )
                        .padding(6.dp)
                ) {
                    PetAvatar(
                        name = pet.name,
                        species = pet.species,
                        petId = pet.id,
                        size = 76.dp
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = pet.name,
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold
                    )

                    Surface(
                        color = colors.onPrimary.copy(alpha = 0.14f),
                        contentColor = colors.onPrimary,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = pet.species,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 5.dp
                            ),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            HorizontalDivider(
                color = colors.onPrimary.copy(alpha = 0.24f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileInfo(
                    label = "Breed",
                    value = pet.breedName
                        ?.takeIf { it.isNotBlank() }
                        ?: "Not specified",
                    modifier = Modifier.weight(1f)
                )

                ProfileInfo(
                    label = "Estimated age",
                    value = ageLabel,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ProfileInfo(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme

    Surface(
        modifier = modifier,
        color = colors.onPrimary.copy(alpha = 0.10f),
        contentColor = colors.onPrimary,
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onPrimary.copy(alpha = 0.85f)
            )

            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}