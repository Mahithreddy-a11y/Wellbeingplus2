package com.example.wellbeingplus.notifications

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

private const val REMINDER_WORK_NAME = "daily_reminder_work"

fun scheduleDailyReminder(context: Context) {
    val workRequest =
        PeriodicWorkRequestBuilder<DailyReminderWorker>(1, TimeUnit.DAYS).build()

    WorkManager.getInstance(context).enqueueUniquePeriodicWork(
        REMINDER_WORK_NAME,
        ExistingPeriodicWorkPolicy.UPDATE,
        workRequest
    )
}

fun cancelDailyReminder(context: Context) {
    WorkManager.getInstance(context).cancelUniqueWork(REMINDER_WORK_NAME)
}
