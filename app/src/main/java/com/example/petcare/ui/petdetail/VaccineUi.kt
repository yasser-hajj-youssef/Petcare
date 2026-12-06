package com.example.petcare.ui.petdetail

import com.example.petcare.data.VaccineEntity
import java.time.LocalDate

enum class DueLevel { OVERDUE, SOON, LATER }

data class VaccineUi(
    val vaccine: VaccineEntity,
    val givenLabel: String?,
    val badgeLabel: String,
    val level: DueLevel
)

private fun dayWord(n: Long) = if (n == 1L) "1 day" else "$n days"

fun VaccineEntity.toUi(today: LocalDate = LocalDate.now()): VaccineUi {
    val days = daysUntil(nextDueOn, today)
    val badge: String
    val level: DueLevel
    when {
        days < 0 -> { badge = "Overdue by ${dayWord(-days)}"; level = DueLevel.OVERDUE }
        days == 0L -> { badge = "Due today"; level = DueLevel.SOON }
        days <= 14 -> { badge = "Due in ${dayWord(days)}"; level = DueLevel.SOON }
        else -> { badge = "Next: ${epochDayToLabel(nextDueOn)}"; level = DueLevel.LATER }
    }
    return VaccineUi(
        vaccine = this,
        givenLabel = givenOn?.let { "Given ${epochDayToLabel(it)}" },
        badgeLabel = badge,
        level = level
    )
}