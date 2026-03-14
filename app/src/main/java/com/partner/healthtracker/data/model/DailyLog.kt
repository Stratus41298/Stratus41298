package com.partner.healthtracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime

@Entity(tableName = "daily_logs")
data class DailyLog(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: LocalDate,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val category: LogCategory,
    val title: String,
    val content: String,
    val rating: Int = 3 // 1-5 how the day/event went
)

enum class LogCategory(val label: String) {
    WORK("Work"),
    RELATIONSHIP("Relationship"),
    HEALTH("Health"),
    SOCIAL("Social"),
    FAMILY("Family"),
    PERSONAL("Personal"),
    OTHER("Other");

    companion object {
        fun fromString(value: String): LogCategory =
            entries.find { it.name == value } ?: OTHER
    }
}
