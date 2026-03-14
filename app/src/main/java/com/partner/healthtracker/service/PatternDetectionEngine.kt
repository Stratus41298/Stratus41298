package com.partner.healthtracker.service

import com.partner.healthtracker.data.model.*
import com.partner.healthtracker.data.repository.HealthRepository
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Analyzes logged data to detect patterns and predict upcoming events.
 */
class PatternDetectionEngine(private val repository: HealthRepository) {

    /**
     * Analyzes all available data and returns detected patterns/predictions.
     */
    suspend fun analyzePatterns(): List<InsightPattern> {
        val patterns = mutableListOf<InsightPattern>()

        patterns.addAll(predictNextCycle())
        patterns.addAll(detectPMSWindow())
        patterns.addAll(analyzeMoodTrends())
        patterns.addAll(analyzeWorkStress())

        return patterns.sortedByDescending { it.confidence }
    }

    /**
     * Predicts the next menstrual cycle start date based on historical data.
     * Uses average cycle length calculated from past period start dates.
     */
    suspend fun predictNextCycle(): List<InsightPattern> {
        val menstruationDays = repository.getMenstruationDays()
        if (menstruationDays.size < 2) return emptyList()

        // Find cycle start dates (first day of each period)
        val periodStarts = findPeriodStartDates(menstruationDays)
        if (periodStarts.size < 2) return emptyList()

        // Calculate average cycle length
        val cycleLengths = periodStarts.zipWithNext { a, b ->
            ChronoUnit.DAYS.between(b, a).toInt() // dates are descending
        }
        val avgCycleLength = cycleLengths.average()
        val lastPeriodStart = periodStarts.first()

        val predictedDate = lastPeriodStart.plusDays(avgCycleLength.toLong())
        val confidence = calculateCycleConfidence(cycleLengths)

        val daysUntil = ChronoUnit.DAYS.between(LocalDate.now(), predictedDate)

        return listOf(
            InsightPattern(
                type = PatternType.CYCLE_PREDICTION,
                title = "Next Period Predicted",
                description = if (daysUntil > 0) {
                    "Based on ${periodStarts.size} tracked cycles (avg ${avgCycleLength.toInt()} days), " +
                        "the next period is expected in approximately $daysUntil days (${predictedDate})."
                } else {
                    "The predicted period date was ${predictedDate}. It may have started or be starting soon."
                },
                confidence = confidence,
                predictedDate = predictedDate
            )
        )
    }

    /**
     * Detects the PMS window (typically 7-10 days before predicted period).
     */
    suspend fun detectPMSWindow(): List<InsightPattern> {
        val cyclePredictions = predictNextCycle()
        if (cyclePredictions.isEmpty()) return emptyList()

        val predictedPeriod = cyclePredictions.first().predictedDate ?: return emptyList()
        val pmsStart = predictedPeriod.minusDays(10)
        val pmsEnd = predictedPeriod.minusDays(1)
        val today = LocalDate.now()

        if (today.isBefore(pmsStart) || today.isAfter(pmsEnd)) return emptyList()

        val daysIntoPMS = ChronoUnit.DAYS.between(pmsStart, today)

        return listOf(
            InsightPattern(
                type = PatternType.PMS_WARNING,
                title = "PMS Window Active",
                description = "Currently ${daysIntoPMS} day(s) into the estimated PMS window. " +
                    "Period expected around ${predictedPeriod}. " +
                    "Common symptoms may include mood changes, bloating, and fatigue.",
                confidence = cyclePredictions.first().confidence * 0.8f,
                predictedDate = predictedPeriod
            )
        )
    }

    /**
     * Analyzes mood trends over the past 2 weeks.
     */
    suspend fun analyzeMoodTrends(): List<InsightPattern> {
        val today = LocalDate.now()
        val twoWeeksAgo = today.minusDays(14)
        val moods = repository.getMoodEntriesInRangeSync(twoWeeksAgo, today)

        if (moods.size < 5) return emptyList()

        val avgMood = moods.map { it.moodLevel }.average()
        val avgEnergy = moods.map { it.energyLevel }.average()
        val avgIrritability = moods.map { it.irritabilityLevel }.average()

        val patterns = mutableListOf<InsightPattern>()

        // Detect declining mood trend
        val recentMoods = moods.sortedBy { it.date }
        val firstHalf = recentMoods.take(recentMoods.size / 2).map { it.moodLevel }.average()
        val secondHalf = recentMoods.drop(recentMoods.size / 2).map { it.moodLevel }.average()

        if (secondHalf < firstHalf - 0.5) {
            patterns.add(
                InsightPattern(
                    type = PatternType.MOOD_TREND,
                    title = "Declining Mood Trend",
                    description = "Mood has been trending downward over the past 2 weeks. " +
                        "Average dropped from ${String.format("%.1f", firstHalf)} to ${String.format("%.1f", secondHalf)} " +
                        "(out of 5). Consider extra support and understanding.",
                    confidence = 0.7f
                )
            )
        } else if (secondHalf > firstHalf + 0.5) {
            patterns.add(
                InsightPattern(
                    type = PatternType.MOOD_TREND,
                    title = "Improving Mood Trend",
                    description = "Mood has been improving over the past 2 weeks! " +
                        "Average rose from ${String.format("%.1f", firstHalf)} to ${String.format("%.1f", secondHalf)} (out of 5).",
                    confidence = 0.7f
                )
            )
        }

        // Detect high irritability
        if (avgIrritability > 3.5) {
            patterns.add(
                InsightPattern(
                    type = PatternType.MOOD_TREND,
                    title = "Elevated Irritability",
                    description = "Irritability has been elevated recently (avg ${String.format("%.1f", avgIrritability)}/5). " +
                        "This may correlate with cycle phase, stress, or fatigue.",
                    confidence = 0.65f
                )
            )
        }

        // Low energy pattern
        if (avgEnergy < 2.5) {
            patterns.add(
                InsightPattern(
                    type = PatternType.ENERGY_PATTERN,
                    title = "Low Energy Detected",
                    description = "Energy levels have been low (avg ${String.format("%.1f", avgEnergy)}/5) over the past 2 weeks.",
                    confidence = 0.6f
                )
            )
        }

        return patterns
    }

    /**
     * Analyzes work-related daily logs for stress patterns.
     */
    suspend fun analyzeWorkStress(): List<InsightPattern> {
        val today = LocalDate.now()
        val twoWeeksAgo = today.minusDays(14)
        val workLogs = repository.getDailyLogsInRangeSync(twoWeeksAgo, today)
            .filter { it.category == LogCategory.WORK }

        if (workLogs.size < 3) return emptyList()

        val avgWorkRating = workLogs.map { it.rating }.average()

        if (avgWorkRating < 2.5) {
            return listOf(
                InsightPattern(
                    type = PatternType.WORK_STRESS_CORRELATION,
                    title = "Work Stress Pattern",
                    description = "Work days have been rated poorly lately (avg ${String.format("%.1f", avgWorkRating)}/5). " +
                        "This may be contributing to overall mood. Consider checking in about work.",
                    confidence = 0.6f
                )
            )
        }

        return emptyList()
    }

    /**
     * Identifies the start dates of each period from a list of menstruation day entries.
     * A new period starts if there's a gap of more than 3 days between menstruation entries.
     */
    private fun findPeriodStartDates(menstruationDays: List<CycleEntry>): List<LocalDate> {
        val sortedDates = menstruationDays.map { it.date }.distinct().sortedDescending()
        if (sortedDates.isEmpty()) return emptyList()

        val periodStarts = mutableListOf(sortedDates.first())
        for (i in 1 until sortedDates.size) {
            val daysBetween = ChronoUnit.DAYS.between(sortedDates[i], sortedDates[i - 1])
            if (daysBetween > 3) {
                periodStarts.add(sortedDates[i])
            } else {
                // Part of same period, update start to earlier date
                periodStarts[periodStarts.lastIndex] = sortedDates[i]
            }
        }

        return periodStarts
    }

    /**
     * Calculates confidence based on cycle length consistency.
     * More consistent cycles = higher confidence.
     */
    private fun calculateCycleConfidence(cycleLengths: List<Int>): Float {
        if (cycleLengths.isEmpty()) return 0f

        val avg = cycleLengths.average()
        val variance = cycleLengths.map { (it - avg) * (it - avg) }.average()
        val stdDev = Math.sqrt(variance)

        // Base confidence on number of data points and consistency
        val dataConfidence = (cycleLengths.size.coerceAtMost(6) / 6.0f) * 0.5f
        val consistencyConfidence = (1.0f - (stdDev / avg).toFloat().coerceIn(0f, 1f)) * 0.5f

        return (dataConfidence + consistencyConfidence).coerceIn(0.1f, 0.95f)
    }
}
