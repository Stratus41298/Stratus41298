package com.partner.healthtracker.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.partner.healthtracker.data.dao.CycleDao
import com.partner.healthtracker.data.dao.DailyLogDao
import com.partner.healthtracker.data.dao.MoodDao
import com.partner.healthtracker.data.model.CycleEntry
import com.partner.healthtracker.data.model.DailyLog
import com.partner.healthtracker.data.model.MoodEntry

@Database(
    entities = [MoodEntry::class, CycleEntry::class, DailyLog::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun moodDao(): MoodDao
    abstract fun cycleDao(): CycleDao
    abstract fun dailyLogDao(): DailyLogDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "partner_health_tracker_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
