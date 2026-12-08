package com.example.petcare.data

import com.example.petcare.ui.petdetail.epochDayToLabel
import com.example.petcare.ui.petdetail.leftNow
import com.example.petcare.ui.petdetail.runOutDay
import com.example.petcare.work.isDayReminderDue
import com.example.petcare.work.isTaskReminderDue
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.time.ZoneId

class CareRepository(
    private val dao: CareDao,
    private val vaccineDao: VaccineDao,
    private val supplyDao: SupplyDao
) {

    // Tasks and history

    fun observeTasks(petId: String): Flow<List<CareTaskEntity>> = dao.observeTasks(petId)

    fun observeLogs(petId: String): Flow<List<CareLogEntity>> = dao.observeLogs(petId)

    suspend fun addTask(petId: String, title: String, frequencyDays: Int) {
        dao.upsertTask(
            CareTaskEntity(petId = petId, title = title.trim(), frequencyDays = frequencyDays)
        )
    }

    suspend fun completeTask(task: CareTaskEntity, now: Long = System.currentTimeMillis()) {
        dao.completeTask(task, now)
    }

    suspend fun setReminder(taskId: String, time: String?) {
        dao.setReminder(taskId, time)
    }

    suspend fun updateTask(task: CareTaskEntity, title: String, frequencyDays: Int) {
        dao.upsertTask(task.copy(title = title.trim(), frequencyDays = frequencyDays))
    }

    suspend fun deleteTask(task: CareTaskEntity) {
        dao.deleteTask(task)
    }

    // Vaccines

    fun observeVaccines(petId: String): Flow<List<VaccineEntity>> = vaccineDao.observeForPet(petId)

    suspend fun saveVaccine(vaccine: VaccineEntity) = vaccineDao.upsert(vaccine)

    suspend fun deleteVaccine(vaccine: VaccineEntity) = vaccineDao.delete(vaccine)

    // Supplies

    fun observeSupplies(petId: String): Flow<List<SupplyEntity>> = supplyDao.observeForPet(petId)

    suspend fun saveSupply(supply: SupplyEntity) = supplyDao.upsert(supply)

    suspend fun deleteSupply(supply: SupplyEntity) = supplyDao.delete(supply)

    // Reminders (used by ReminderWorker)

    suspend fun findDueReminders(
        now: Long,
        zone: ZoneId = ZoneId.systemDefault()
    ): List<DueReminder> {
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate().toEpochDay()
        val result = mutableListOf<DueReminder>()

        // Tasks with a reminder time
        for (row in dao.tasksWithReminders()) {
            val task = row.task
            if (isTaskReminderDue(task, now, zone)) {
                result += DueReminder(
                    petId = task.petId,
                    key = "task:${task.id}",
                    title = "${row.petName}: ${task.title}",
                    text = "Due now · ${everyText(task.frequencyDays)}",
                    kind = ReminderKind.TASK,
                    itemId = task.id
                )
            }
        }

        // Vaccines due within 3 days (or already overdue)
        for (row in vaccineDao.dueWithPet(today + 3)) {
            val vaccine = row.vaccine
            val daysLeft = vaccine.nextDueOn - today
            if (isDayReminderDue(daysLeft, vaccine.lastNotifiedAt, now, zone)) {
                val title = when {
                    daysLeft < 0 -> "${vaccine.name} is overdue"
                    daysLeft == 0L -> "${vaccine.name} is due today"
                    else -> "${vaccine.name} due in ${daysText(daysLeft)}"
                }
                result += DueReminder(
                    petId = vaccine.petId,
                    key = "vaccine:${vaccine.id}",
                    title = title,
                    text = "${row.petName} · next due ${epochDayToLabel(vaccine.nextDueOn)}",
                    kind = ReminderKind.VACCINE,
                    itemId = vaccine.id
                )
            }
        }

        // Supplies running out within 3 days
        for (row in supplyDao.allWithPet()) {
            val supply = row.supply
            val runOut = supply.runOutDay(now, zone) ?: continue
            val daysLeft = runOut.toEpochDay() - today
            if (isDayReminderDue(daysLeft, supply.lastNotifiedAt, now, zone)) {
                val empty = supply.leftNow(now) <= 0.0
                result += DueReminder(
                    petId = supply.petId,
                    key = "supply:${supply.id}",
                    title = if (empty) "${supply.name} ran out" else "${supply.name} running low",
                    text = if (empty) {
                        "${row.petName} · update or refill the amount"
                    } else {
                        "${row.petName} · runs out around ${epochDayToLabel(runOut.toEpochDay())}"
                    },
                    kind = ReminderKind.SUPPLY,
                    itemId = supply.id
                )
            }
        }

        return result
    }

    suspend fun markNotified(reminder: DueReminder, now: Long) {
        when (reminder.kind) {
            ReminderKind.TASK -> dao.markTaskNotified(reminder.itemId, now)
            ReminderKind.VACCINE -> vaccineDao.markNotified(reminder.itemId, now)
            ReminderKind.SUPPLY -> supplyDao.markNotified(reminder.itemId, now)
        }
    }

    // Due today view

    fun observeTasksWithPet(): Flow<List<TaskReminderRow>> = dao.observeTasksWithPet()

    fun observeVaccinesWithPet(): Flow<List<VaccineReminderRow>> = vaccineDao.observeAllWithPet()

    fun observeSuppliesWithPet(): Flow<List<SupplyReminderRow>> = supplyDao.observeAllWithPet()
}

private fun everyText(days: Int) = when (days) {
    1 -> "every day"
    7 -> "every week"
    30 -> "every month"
    else -> "every $days days"
}

private fun daysText(days: Long) = if (days == 1L) "1 day" else "$days days"