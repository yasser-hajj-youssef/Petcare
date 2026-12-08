package com.example.petcare.ui.petdetail

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

// DatePicker gives the selected day as milliseconds at midnight UTC.
// Convert with UTC, otherwise a phone in Beirut (UTC+2) can land on the wrong day.
fun pickerMillisToEpochDay(millis: Long): Long =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()

fun epochDayToPickerMillis(epochDay: Long): Long = epochDay * 86_400_000L

fun epochDayToLabel(epochDay: Long): String =
    LocalDate.ofEpochDay(epochDay).format(DateTimeFormatter.ofPattern("d MMM yyyy"))

fun daysUntil(epochDay: Long, today: LocalDate = LocalDate.now()): Long =
    epochDay - today.toEpochDay()