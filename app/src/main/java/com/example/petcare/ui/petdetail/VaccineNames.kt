package com.example.petcare.ui.petdetail

val COMMON_VACCINE_NAMES = mapOf(
    "Dog" to listOf("Rabies", "DHPP / DAPP", "Leptospirosis", "Bordetella"),
    "Cat" to listOf("Rabies", "FVRCP", "FeLV")
) // names only, to save typing. Dates always come from the owner (the vet's card).

fun vaccineNamesFor(species: String): List<String> =
    COMMON_VACCINE_NAMES.entries
        .firstOrNull { it.key.equals(species.trim(), ignoreCase = true) }
        ?.value.orEmpty()