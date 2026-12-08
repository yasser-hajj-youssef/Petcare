package com.example.petcare.ui.petdetail

import com.example.petcare.data.SupplyEntity
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class SupplyUi(
    val supply: SupplyEntity,
    val amountLabel: String,
    val runOutLabel: String,
    val badgeLabel: String?,
    val level: DueLevel
)

private val runOutFormatter = DateTimeFormatter.ofPattern("d MMM")

fun SupplyEntity.toUi(
    now: Long = System.currentTimeMillis(),
    today: LocalDate = LocalDate.now()
): SupplyUi {
    val left = leftNow(now)
    val runOut = runOutDay(now)
    val daysLeft = runOut?.let { daysUntil(it.toEpochDay(), today) }

    val badge: String?
    val level: DueLevel
    when {
        dailyUse > 0.0 && left <= 0.0 -> { badge = "Ran out"; level = DueLevel.OVERDUE }
        daysLeft != null && daysLeft <= 3 -> { badge = "Running low"; level = DueLevel.SOON }
        else -> { badge = null; level = DueLevel.LATER }
    }

    return SupplyUi(
        supply = this,
        amountLabel = "About ${formatAmount(left)} $unit left",
        runOutLabel = runOut?.let { "Runs out around ${it.format(runOutFormatter)}" }
            ?: "No daily use set",
        badgeLabel = badge,
        level = level
    )
}