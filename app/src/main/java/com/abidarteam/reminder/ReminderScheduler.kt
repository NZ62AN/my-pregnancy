package com.abidarteam.reminder

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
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

    fun getHour(context: Context): Int {
        val pref = context.getSharedPreferences(WeeklyPhotoReminderWorker.PREFS_NAME, Context.MODE_PRIVATE)
        return pref.getInt(
            WeeklyPhotoReminderWorker.KEY_REMINDER_HOUR,
            WeeklyPhotoReminderWorker.DEFAULT_REMINDER_HOUR
        ).coerceIn(0, 23)
    }

    fun getMinute(context: Context): Int {
        val pref = context.getSharedPreferences(WeeklyPhotoReminderWorker.PREFS_NAME, Context.MODE_PRIVATE)
        return pref.getInt(
            WeeklyPhotoReminderWorker.KEY_REMINDER_MINUTE,
            WeeklyPhotoReminderWorker.DEFAULT_REMINDER_MINUTE
        ).coerceIn(0, 59)
    }

    fun updateReminder(
        context: Context,
        enabled: Boolean,
        frequency: ReminderFrequency,
        hour: Int = getHour(context),
        minute: Int = getMinute(context)
    ) {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)

        val pref = context.getSharedPreferences(WeeklyPhotoReminderWorker.PREFS_NAME, Context.MODE_PRIVATE)
        pref.edit()
            .putBoolean(WeeklyPhotoReminderWorker.KEY_REMINDER_ENABLED, enabled)
            .putString(WeeklyPhotoReminderWorker.KEY_REMINDER_FREQUENCY, frequency.prefValue)
            .putInt(WeeklyPhotoReminderWorker.KEY_REMINDER_HOUR, safeHour)
            .putInt(WeeklyPhotoReminderWorker.KEY_REMINDER_MINUTE, safeMinute)
            .apply()

        val workManager = WorkManager.getInstance(context.applicationContext)
        if (!enabled) {
            workManager.cancelUniqueWork(UNIQUE_WORK_NAME)
            return
        }

        val intervalDays = frequency.days.toLong()
        val initialDelayMillis = computeInitialDelayMillis(safeHour, safeMinute, intervalDays)

        val request = PeriodicWorkRequestBuilder<WeeklyPhotoReminderWorker>(intervalDays, TimeUnit.DAYS)
            .setInitialDelay(initialDelayMillis, TimeUnit.MILLISECONDS)
            .build()

        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    private fun computeInitialDelayMillis(hour: Int, minute: Int, intervalDays: Long): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (!target.after(now)) {
            target.add(Calendar.DAY_OF_YEAR, intervalDays.coerceAtLeast(1L).toInt())
        }
        return (target.timeInMillis - now.timeInMillis).coerceAtLeast(60_000L)
    }
}
