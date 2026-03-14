package com.partner.healthtracker.data.dao

import androidx.room.*
import com.partner.healthtracker.data.model.DailyLog
import com.partner.healthtracker.data.model.LogCategory
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface DailyLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: DailyLog): Long

    @Update
    suspend fun update(log: DailyLog)

    @Delete
    suspend fun delete(log: DailyLog)

    @Query("SELECT * FROM daily_logs ORDER BY date DESC, timestamp DESC")
    fun getAllLogs(): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE date = :date ORDER BY timestamp DESC")
    fun getLogsForDate(date: LocalDate): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getLogsInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE category = :category ORDER BY date DESC")
    fun getLogsByCategory(category: LogCategory): Flow<List<DailyLog>>

    @Query("SELECT * FROM daily_logs WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    suspend fun getLogsInRangeSync(startDate: LocalDate, endDate: LocalDate): List<DailyLog>

    @Query("SELECT AVG(rating) FROM daily_logs WHERE category = :category AND date BETWEEN :startDate AND :endDate")
    suspend fun getAverageRating(category: LogCategory, startDate: LocalDate, endDate: LocalDate): Float?

    @Query("SELECT * FROM daily_logs WHERE id = :id")
    suspend fun getById(id: Long): DailyLog?
}
