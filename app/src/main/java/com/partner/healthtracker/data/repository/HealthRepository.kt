package com.partner.healthtracker.data.repository

import com.partner.healthtracker.data.dao.CycleDao
import com.partner.healthtracker.data.dao.DailyLogDao
import com.partner.healthtracker.data.dao.MoodDao
import com.partner.healthtracker.data.model.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class HealthRepository(
    private val moodDao: MoodDao,
    private val cycleDao: CycleDao,
    private val dailyLogDao: DailyLogDao
) {
    // Mood operations
    fun getAllMoodEntries(): Flow<List<MoodEntry>> = moodDao.getAllEntries()
    fun getMoodEntriesForDate(date: LocalDate): Flow<List<MoodEntry>> = moodDao.getEntriesForDate(date)
    fun getMoodEntriesInRange(start: LocalDate, end: LocalDate): Flow<List<MoodEntry>> = moodDao.getEntriesInRange(start, end)
    suspend fun getMoodEntriesInRangeSync(start: LocalDate, end: LocalDate): List<MoodEntry> = moodDao.getEntriesInRangeSync(start, end)
    suspend fun getAverageMood(start: LocalDate, end: LocalDate): Float? = moodDao.getAverageMood(start, end)
    suspend fun insertMood(entry: MoodEntry): Long = moodDao.insert(entry)
    suspend fun updateMood(entry: MoodEntry) = moodDao.update(entry)
    suspend fun deleteMood(entry: MoodEntry) = moodDao.delete(entry)
    suspend fun getMoodById(id: Long): MoodEntry? = moodDao.getById(id)

    // Cycle operations
    fun getAllCycleEntries(): Flow<List<CycleEntry>> = cycleDao.getAllEntries()
    fun getCycleEntriesForDate(date: LocalDate): Flow<List<CycleEntry>> = cycleDao.getEntriesForDate(date)
    fun getCycleEntriesInRange(start: LocalDate, end: LocalDate): Flow<List<CycleEntry>> = cycleDao.getEntriesInRange(start, end)
    fun getCycleEntriesByPhase(phase: CyclePhase): Flow<List<CycleEntry>> = cycleDao.getEntriesByPhase(phase)
    suspend fun getMenstruationDays(): List<CycleEntry> = cycleDao.getMenstruationDays()
    suspend fun getRecentMenstruationDays(): List<CycleEntry> = cycleDao.getRecentMenstruationDays()
    suspend fun insertCycle(entry: CycleEntry): Long = cycleDao.insert(entry)
    suspend fun updateCycle(entry: CycleEntry) = cycleDao.update(entry)
    suspend fun deleteCycle(entry: CycleEntry) = cycleDao.delete(entry)
    suspend fun getCycleById(id: Long): CycleEntry? = cycleDao.getById(id)

    // Daily log operations
    fun getAllDailyLogs(): Flow<List<DailyLog>> = dailyLogDao.getAllLogs()
    fun getDailyLogsForDate(date: LocalDate): Flow<List<DailyLog>> = dailyLogDao.getLogsForDate(date)
    fun getDailyLogsInRange(start: LocalDate, end: LocalDate): Flow<List<DailyLog>> = dailyLogDao.getLogsInRange(start, end)
    fun getDailyLogsByCategory(category: LogCategory): Flow<List<DailyLog>> = dailyLogDao.getLogsByCategory(category)
    suspend fun getDailyLogsInRangeSync(start: LocalDate, end: LocalDate): List<DailyLog> = dailyLogDao.getLogsInRangeSync(start, end)
    suspend fun getAverageRating(category: LogCategory, start: LocalDate, end: LocalDate): Float? = dailyLogDao.getAverageRating(category, start, end)
    suspend fun insertDailyLog(log: DailyLog): Long = dailyLogDao.insert(log)
    suspend fun updateDailyLog(log: DailyLog) = dailyLogDao.update(log)
    suspend fun deleteDailyLog(log: DailyLog) = dailyLogDao.delete(log)
    suspend fun getDailyLogById(id: Long): DailyLog? = dailyLogDao.getById(id)
}
