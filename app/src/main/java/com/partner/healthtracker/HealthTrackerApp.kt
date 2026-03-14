package com.partner.healthtracker

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.work.*
import com.partner.healthtracker.data.database.AppDatabase
import com.partner.healthtracker.data.repository.HealthRepository
import com.partner.healthtracker.service.PatternDetectionEngine
import com.partner.healthtracker.service.PatternCheckWorker
import java.util.concurrent.TimeUnit

class HealthTrackerApp : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy {
        HealthRepository(
            database.moodDao(),
            database.cycleDao(),
            database.dailyLogDao()
        )
    }
    val patternEngine by lazy { PatternDetectionEngine(repository) }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        schedulePatternCheck()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Health Insights",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Notifications about detected health patterns and predictions"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun schedulePatternCheck() {
        val constraints = Constraints.Builder()
            .setRequiresBatteryNotLow(true)
            .build()

        val workRequest = PeriodicWorkRequestBuilder<PatternCheckWorker>(
            12, TimeUnit.HOURS
        ).setConstraints(constraints)
            .build()

        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "pattern_check",
            ExistingPeriodicWorkPolicy.KEEP,
            workRequest
        )
    }

    companion object {
        const val NOTIFICATION_CHANNEL_ID = "health_insights"
    }
}
