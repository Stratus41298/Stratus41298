package com.partner.healthtracker.data.dao

import androidx.room.*
import com.partner.healthtracker.data.model.CycleEntry
import com.partner.healthtracker.data.model.CyclePhase
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface CycleDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: CycleEntry): Long

    @Update
    suspend fun update(entry: CycleEntry)

    @Delete
    suspend fun delete(entry: CycleEntry)

    @Query("SELECT * FROM cycle_entries ORDER BY date DESC, timestamp DESC")
    fun getAllEntries(): Flow<List<CycleEntry>>

    @Query("SELECT * FROM cycle_entries WHERE date = :date ORDER BY timestamp DESC")
    fun getEntriesForDate(date: LocalDate): Flow<List<CycleEntry>>

    @Query("SELECT * FROM cycle_entries WHERE date BETWEEN :startDate AND :endDate ORDER BY date ASC")
    fun getEntriesInRange(startDate: LocalDate, endDate: LocalDate): Flow<List<CycleEntry>>

    @Query("SELECT * FROM cycle_entries WHERE phase = :phase ORDER BY date DESC")
    fun getEntriesByPhase(phase: CyclePhase): Flow<List<CycleEntry>>

    @Query("SELECT * FROM cycle_entries WHERE phase = 'MENSTRUATION' AND flowLevel > 0 ORDER BY date DESC")
    suspend fun getMenstruationDays(): List<CycleEntry>

    @Query("SELECT * FROM cycle_entries WHERE phase = 'MENSTRUATION' AND flowLevel > 0 ORDER BY date DESC LIMIT 90")
    suspend fun getRecentMenstruationDays(): List<CycleEntry>

    @Query("SELECT * FROM cycle_entries WHERE id = :id")
    suspend fun getById(id: Long): CycleEntry?
}
