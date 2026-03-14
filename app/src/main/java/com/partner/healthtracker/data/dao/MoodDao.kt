package com.partner.healthtracker.data.dao

import androidx.room.*
import com.partner.healthtracker.data.model.MoodEntry
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface MoodDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: MoodEntry): Long

    @Update
    suspend fun update(entry: MoodEntry)

    @Delete
    suspend fun delete(entry: MoodEntry)

    @Query("SELECT * FROM mood_entries ORDER BY date DESC, timestamp DESC")
    fun getAllEntries(): Flow<List<MoodEntry>>

    @Query("SELECT * FROM mood_entries WHERE date = :date ORDER BY timestamp DESC")
    fun getEntriesForDate(date: LocalDate): Flow<List<MoodEntry>>

    @Query("SELECT * FROM mood_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getEntriesInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<MoodEntry>>

    @Query("SELECT * FROM mood_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    suspend fun getEntriesInRangeSync(startDate: LocalDate, endDate: LocalDate): List<MoodEntry>

    @Query("SELECT AVG(moodLevel) FROM mood_entries WHERE date BETWEEN :startDate AND :endDate")
    suspend fun getAverageMood(startDate: LocalDate, endDate: LocalDate): Float?

    @Query("SELECT * FROM mood_entries WHERE id = :id")
    suspend fun getById(id: Long): MoodEntry?
}
