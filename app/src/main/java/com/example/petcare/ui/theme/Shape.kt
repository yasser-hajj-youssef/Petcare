
package com.example.petcare.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp


val PetCareShapes = Shapes(

    extraSmall = RoundedCornerShape(8.dp),

    small = RoundedCornerShape(12.dp),

    medium = RoundedCornerShape(16.dp),

    large = RoundedCornerShape(20.dp),

    extraLarge = RoundedCornerShape(28.dp)
)


// Reusable shapes for custom components

val PetCareCardShape = RoundedCornerShape(20.dp)

val PetCareButtonShape = RoundedCornerShape(16.dp)

val PetCareInputShape = RoundedCornerShape(16.dp)

val PetCareDialogShape = RoundedCornerShape(28.dp)

val PetCareChipShape = RoundedCornerShape(50)

val PetCareAvatarShape = RoundedCornerShape(20.dp)
