package com.ganitdost.app.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.ganitdost.app.MainActivity
import com.ganitdost.app.R
import com.ganitdost.app.data.prefs.ReminderSlot
import com.ganitdost.app.data.prefs.UserPrefsState
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class StudyReminderWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): Result {
        val title = inputData.getString("title") ?: "GanitDost Study Reminder"
        val body = inputData.getString("body") ?: "Time for your daily Math & Reasoning practice!"

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pi = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, StudyReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setContentIntent(pi)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        if (NotificationManagerCompat.from(applicationContext).areNotificationsEnabled()) {
            runCatching {
                val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                nm.notify(inputData.getInt("slotId", 1), notification)
            }
        }
        return Result.success()
    }
}

object StudyReminderScheduler {
    const val CHANNEL_ID = "ganitdost_study_reminders"

    fun createNotificationChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Daily Study Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Scheduled daily Math & Reasoning practice reminders"
        }
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    fun rescheduleAll(context: Context, prefs: UserPrefsState) {
        val wm = WorkManager.getInstance(context)
        val slots = listOf(
            Triple(
                prefs.morningReminder,
                "Morning Speed Math Warmup",
                "Start your day with 10 quick Math & Reasoning questions!"
            ),
            Triple(
                prefs.afternoonReminder,
                "Afternoon Daily Quiz & PYQ",
                "34,000+ offline questions ready for your afternoon session."
            ),
            Triple(
                prefs.nightReminder,
                "Night Revision & Mistake Vault",
                "Review your Mistake Vault before sleep to lock in formulas!"
            )
        )

        slots.forEach { (slot, title, body) ->
            val workName = "ganitdost_reminder_${slot.id}"
            if (!prefs.remindersMasterEnabled || !slot.enabled) {
                wm.cancelUniqueWork(workName)
            } else {
                scheduleSlot(wm, workName, slot, title, body)
            }
        }
    }

    private fun scheduleSlot(
        wm: WorkManager,
        workName: String,
        slot: ReminderSlot,
        title: String,
        body: String
    ) {
        val now = LocalDateTime.now()
        var target = now.withHour(slot.hour).withMinute(slot.minute).withSecond(0)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        val initialDelayMinutes = Duration.between(now, target).toMinutes().coerceAtLeast(1)

        val req = PeriodicWorkRequestBuilder<StudyReminderWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelayMinutes, TimeUnit.MINUTES)
            .setInputData(
                workDataOf(
                    "slotId" to slot.id,
                    "title" to title,
                    "body" to body
                )
            )
            .build()

        wm.enqueueUniquePeriodicWork(workName, ExistingPeriodicWorkPolicy.UPDATE, req)
    }
}
