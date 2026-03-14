package com.partner.healthtracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime

@Entity(tableName = "mood_entries")
data class MoodEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: LocalDate,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val moodLevel: Int, // 1-5 scale (1=very low, 5=great)
    val energyLevel: Int, // 1-5 scale
    val irritabilityLevel: Int, // 1-5 scale
    val anxietyLevel: Int, // 1-5 scale
    val notes: String = ""
)

enum class MoodLevel(val label: String, val emoji: String) {
    VERY_LOW("Very Low", "😢"),
    LOW("Low", "😕"),
    NEUTRAL("Neutral", "😐"),
    GOOD("Good", "🙂"),
    GREAT("Great", "😊");

    companion object {
        fun fromInt(value: Int): MoodLevel = entries[value.coerceIn(1, 5) - 1]
    }
}
