package com.example.petcare.ui.today

import com.example.petcare.data.CareTaskEntity
import com.example.petcare.data.SupplyReminderRow
import com.example.petcare.data.TaskReminderRow
import com.example.petcare.data.VaccineReminderRow
import com.example.petcare.ui.petdetail.DueLevel
import com.example.petcare.ui.petdetail.daysUntil
import com.example.petcare.ui.petdetail.epochDayToLabel
import com.example.petcare.ui.petdetail.runOutDay
import com.example.petcare.ui.petdetail.toUi
import java.time.Instant
import java.time.ZoneId

data class TodayItem(
    val key: String,
    val petId: String,
    val petName: String,
    val title: String,
    val detail: String,
    val badge: String,
    val level: DueLevel,
    val task: CareTaskEntity? = null   // only set for tasks: needed for Mark done
)

fun buildTodayItems(
    tasks: List<TaskReminderRow>,
    vaccines: List<VaccineReminderRow>,
    supplies: List<SupplyReminderRow>,
    now: Long,
    zone: ZoneId = ZoneId.systemDefault()
): List<TodayItem> {
    val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
    val result = mutableListOf<TodayItem>()

    // Tasks: nextDue <= now (a never-done task is due)
    for (row in tasks) {
        val ui = row.task.toUi(now)
        if (ui.isDue) {
            result += TodayItem(
                key = "task:${row.task.id}",
                petId = row.task.petId,
                petName = row.petName,
                title = row.task.title,
                detail = ui.lastDoneLabel,
                badge = "Due",
                level = DueLevel.SOON,
                task = row.task
            )
        }
    }

    // Vaccines: daysLeft <= 0 (due today or overdue)
    for (row in vaccines) {
        if (daysUntil(row.vaccine.nextDueOn, today) <= 0) {
            val ui = row.vaccine.toUi(today)
            result += TodayItem(
                key = "vaccine:${row.vaccine.id}",
                petId = row.vaccine.petId,
                petName = row.petName,
                title = "${row.vaccine.name} vaccine",
                detail = "Next due ${epochDayToLabel(row.vaccine.nextDueOn)}",
                badge = ui.badgeLabel,
                level = ui.level
            )
        }
    }

    // Supplies: daysLeft <= 0 (runs out today, or already ran out)
    for (row in supplies) {
        val runOut = row.supply.runOutDay(now, zone) ?: continue
        if (daysUntil(runOut.toEpochDay(), today) <= 0) {
            val ui = row.supply.toUi(now, today)
            result += TodayItem(
                key = "supply:${row.supply.id}",
                petId = row.supply.petId,
                petName = row.petName,
                title = row.supply.name,
                detail = ui.amountLabel,
                badge = ui.badgeLabel ?: "Running low",
                level = ui.level
            )
        }
    }

    return result
}