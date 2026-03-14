package com.partner.healthtracker.data.model

import java.time.LocalDate

/**
 * Represents a detected pattern from logged data.
 */
data class InsightPattern(
    val type: PatternType,
    val title: String,
    val description: String,
    val confidence: Float, // 0.0 - 1.0
    val predictedDate: LocalDate? = null
)

enum class PatternType {
    CYCLE_PREDICTION,
    PMS_WARNING,
    MOOD_TREND,
    ENERGY_PATTERN,
    WORK_STRESS_CORRELATION,
    RECURRING_SYMPTOM
}
