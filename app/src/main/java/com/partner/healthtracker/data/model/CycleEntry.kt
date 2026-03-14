package com.partner.healthtracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalDateTime

@Entity(tableName = "cycle_entries")
data class CycleEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: LocalDate,
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val phase: CyclePhase,
    val flowLevel: Int = 0, // 0=none, 1=light, 2=medium, 3=heavy
    val symptoms: String = "", // comma-separated symptoms
    val notes: String = ""
)

enum class CyclePhase(val label: String) {
    MENSTRUATION("Menstruation"),
    FOLLICULAR("Follicular"),
    OVULATION("Ovulation"),
    LUTEAL("Luteal"),
    PMS("PMS");

    companion object {
        fun fromString(value: String): CyclePhase =
            entries.find { it.name == value } ?: FOLLICULAR
    }
}

enum class FlowLevel(val label: String) {
    NONE("None"),
    SPOTTING("Spotting"),
    LIGHT("Light"),
    MEDIUM("Medium"),
    HEAVY("Heavy")
}

object CycleSymptoms {
    val all = listOf(
        "Cramps", "Bloating", "Headache", "Fatigue",
        "Breast tenderness", "Acne", "Back pain", "Nausea",
        "Cravings", "Insomnia", "Hot flashes", "Mood swings"
    )
}
