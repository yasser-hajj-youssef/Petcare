package com.example.petcare.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.petcare.PetCareApplication
import com.example.petcare.notify.canPostNotifications
import kotlinx.coroutines.flow.first

class ReminderWorker(appContext: Context, params: WorkerParameters) :
    CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as PetCareApplication).container

        val allowed = container.settingsRepository.remindersEnabled.first() &&
                canPostNotifications(applicationContext)

        if (!allowed) return Result.success() // nothing to do is not a failure

        val now = System.currentTimeMillis()

        for (reminder in container.careRepository.findDueReminders(now)) {
            container.notificationHelper.showReminder(
                reminder.petId,
                reminder.key,
                reminder.title,
                reminder.text
            )
            container.careRepository.markNotified(reminder, now)
        }

        return Result.success()
    }
}