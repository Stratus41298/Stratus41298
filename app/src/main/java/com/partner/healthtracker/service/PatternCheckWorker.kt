package com.partner.healthtracker.service

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.partner.healthtracker.HealthTrackerApp
import com.partner.healthtracker.MainActivity
import com.partner.healthtracker.R
import com.partner.healthtracker.data.model.PatternType

/**
 * Background worker that runs pattern detection periodically
 * and sends notifications for important predictions.
 */
class PatternCheckWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as HealthTrackerApp
        val engine = app.patternEngine

        val patterns = engine.analyzePatterns()

        // Notify for high-confidence cycle predictions and PMS warnings
        val notifiablePatterns = patterns.filter {
            it.confidence >= 0.5f && (
                it.type == PatternType.CYCLE_PREDICTION ||
                it.type == PatternType.PMS_WARNING
            )
        }

        notifiablePatterns.forEachIndexed { index, pattern ->
            sendNotification(
                id = 1000 + index,
                title = pattern.title,
                message = pattern.description
            )
        }

        return Result.success()
    }

    private fun sendNotification(id: Int, title: String, message: String) {
        if (ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(
            applicationContext,
            HealthTrackerApp.NOTIFICATION_CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(id, notification)
    }
}
