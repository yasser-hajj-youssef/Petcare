package com.example.petcare.data

enum class ReminderKind { TASK, VACCINE, SUPPLY }

data class DueReminder(
    val petId: String,
    val key: String,       // stable per item, e.g. "task:<id>", so a new one replaces the old
    val title: String,
    val text: String,
    val kind: ReminderKind,
    val itemId: String
)