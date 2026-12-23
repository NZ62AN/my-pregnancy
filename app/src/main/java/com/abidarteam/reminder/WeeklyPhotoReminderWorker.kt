package com.abidarteam.reminder

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.abidarteam.MainActivity
import com.abidarteam.R
import com.abidarteam.data.PhotoStorageRepository
import com.abidarteam.ui.EnglishStrings
import com.abidarteam.ui.PersianStrings
import java.util.concurrent.TimeUnit

class WeeklyPhotoReminderWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        val pref = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val userMode = pref.getString(com.abidarteam.ui.UserMode.KEY_USER_MODE, null)
        val enabled = pref.getBoolean(KEY_REMINDER_ENABLED, false)
        if (!enabled || userMode != com.abidarteam.ui.UserMode.BABY.prefValue) {
            return Result.success()
        }

        val frequency = ReminderFrequency.fromPref(pref.getString(KEY_REMINDER_FREQUENCY, null))
        val repository = PhotoStorageRepository(applicationContext)
        val latestFrame = repository.getLatestFrameSnapshot()

        val thresholdMillis = TimeUnit.DAYS.toMillis(frequency.days.toLong()) - TimeUnit.HOURS.toMillis(1)
        val elapsedMillis = if (latestFrame != null) {
            System.currentTimeMillis() - latestFrame.captureTimestamp
        } else {
            Long.MAX_VALUE
        }

        if (elapsedMillis >= thresholdMillis) {
            showReminderNotification(pref.getString("language", "fa") ?: "fa")
        }

        return Result.success()
    }

    private fun showReminderNotification(language: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        createChannelIfNeeded()

        val strings = if (language == "fa") PersianStrings else EnglishStrings
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_SCREEN, SCREEN_CAMERA)
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            REQUEST_CODE_OPEN_CAMERA,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(strings.reminderNotificationTitle)
            .setContentText(strings.reminderNotificationBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(strings.reminderNotificationBody))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        try {
            NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
            // Permission revoked between check and notify
        }
    }

    private fun createChannelIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Photo Growth Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Periodic reminders to capture pregnancy growth photos"
            }
            val manager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    companion object {
        const val PREFS_NAME = "prefs"
        const val KEY_REMINDER_ENABLED = "weekly_reminder_enabled"
        const val KEY_REMINDER_FREQUENCY = "reminder_frequency"
        const val KEY_REMINDER_HOUR = "reminder_hour"
        const val KEY_REMINDER_MINUTE = "reminder_minute"
        const val DEFAULT_REMINDER_HOUR = 10
        const val DEFAULT_REMINDER_MINUTE = 0
        const val EXTRA_OPEN_SCREEN = "extra_open_screen"
        const val SCREEN_CAMERA = "camera"
        private const val CHANNEL_ID = "pregnancy_photo_reminder_channel"
        private const val NOTIFICATION_ID = 4109
        private const val REQUEST_CODE_OPEN_CAMERA = 4110
    }
}
