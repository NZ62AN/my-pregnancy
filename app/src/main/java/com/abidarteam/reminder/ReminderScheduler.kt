package com.abidarteam.reminder

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object ReminderScheduler {
    private const val UNIQUE_WORK_NAME = "pregnancy_periodic_photo_reminder"

    fun isEnabled(context: Context): Boolean {
        val pref = context.getSharedPreferences(WeeklyPhotoReminderWorker.PREFS_NAME, Context.MODE_PRIVATE)
        return pref.getBoolean(WeeklyPhotoReminderWorker.KEY_REMINDER_ENABLED, false)
    }

    fun getFrequency(context: Context): ReminderFrequency {
        val pref = context.getSharedPreferences(WeeklyPhotoReminderWorker.PREFS_NAME, Context.MODE_PRIVATE)
        return ReminderFrequency.fromPref(
            pref.getString(WeeklyPhotoReminderWorker.KEY_REMINDER_FREQUENCY, ReminderFrequency.WEEKLY.prefValue)
        )
    }

    fun updateReminder(
        context: Context,
        enabled: Boolean,
        frequency: ReminderFrequency
    ) {
        val pref = context.getSharedPreferences(WeeklyPhotoReminderWorker.PREFS_NAME, Context.MODE_PRIVATE)
        pref.edit()
            .putBoolean(WeeklyPhotoReminderWorker.KEY_REMINDER_ENABLED, enabled)
            .putString(WeeklyPhotoReminderWorker.KEY_REMINDER_FREQUENCY, frequency.prefValue)
            .apply()

        val workManager = WorkManager.getInstance(context.applicationContext)
        if (!enabled) {
            workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
            return
        }

        val intervalDays = frequency.days.toLong()
        val request = PeriodicWorkRequestBuilder<WeeklyPhotoReminderWorker>(intervalDays, TimeUnit.DAYS)
            .setInitialDelay(intervalDays, TimeUnit.DAYS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }
}
