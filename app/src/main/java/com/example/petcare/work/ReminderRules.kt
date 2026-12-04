package com.example.petcare.work

import com.example.petcare.data.CareTaskEntity
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

private const val DAY_MS = 24L * 60 * 60 * 1000

private fun localDate(now: Long, zone: ZoneId): LocalDate =
    Instant.ofEpochMilli(now).atZone(zone).toLocalDate()

/** "07:30" becomes (7, 30). Returns null when the text is not a valid time. */
private fun parseTime(time: String): Pair<Int, Int>? {
    val parts = time.split(":")
    val hour = parts.getOrNull(0)?.toIntOrNull() ?: return null
    val minute = parts.getOrNull(1)?.toIntOrNull() ?: return null
    return if (hour in 0..23 && minute in 0..59) hour to minute else null
}

/**
 * A task reminder is due once per day: after today's reminder time,
 * while the task is due, if not already notified today.
 */
fun isTaskReminderDue(
    task: CareTaskEntity,
    now: Long,
    zone: ZoneId = ZoneId.systemDefault()
): Boolean {
    val time = task.reminderTime ?: return false
    val (hour, minute) = parseTime(time) ?: return false

    val todayAt = localDate(now, zone)
        .atTime(hour, minute).atZone(zone).toInstant().toEpochMilli()

    val lastDone = task.lastCompletedAt
    val taskIsDue = lastDone == null || now >= lastDone + task.frequencyDays * DAY_MS

    val lastNotified = task.lastNotifiedAt
    val notNotifiedToday = lastNotified == null || lastNotified < todayAt

    return now >= todayAt && taskIsDue && notNotifiedToday
}

/** Vaccines and supplies: remind from 3 days before, at most once per day. */
fun isDayReminderDue(
    daysLeft: Long,
    lastNotifiedAt: Long?,
    now: Long,
    zone: ZoneId = ZoneId.systemDefault()
): Boolean {
    val startOfToday = localDate(now, zone)
        .atStartOfDay(zone).toInstant().toEpochMilli()
    return daysLeft <= 3 && (lastNotifiedAt == null || lastNotifiedAt < startOfToday)
}