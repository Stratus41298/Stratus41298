package com.partner.healthtracker.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.partner.healthtracker.data.model.CycleEntry
import com.partner.healthtracker.data.model.DailyLog
import com.partner.healthtracker.data.model.MoodEntry
import com.partner.healthtracker.data.repository.HealthRepository
import com.partner.healthtracker.data.model.InsightPattern
import com.partner.healthtracker.service.PatternDetectionEngine
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DashboardUiState(
    val todayMoods: List<MoodEntry> = emptyList(),
    val todayCycleEntries: List<CycleEntry> = emptyList(),
    val todayLogs: List<DailyLog> = emptyList(),
    val averageMoodWeek: Float? = null,
    val insights: List<InsightPattern> = emptyList(),
    val isLoading: Boolean = true
)

class DashboardViewModel(
    private val repository: HealthRepository,
    private val patternEngine: PatternDetectionEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val today = LocalDate.now()
            val weekAgo = today.minusDays(7)

            // Load today's data
            launch {
                repository.getMoodEntriesForDate(today).collect { moods ->
                    _uiState.update { it.copy(todayMoods = moods) }
                }
            }

            launch {
                repository.getCycleEntriesForDate(today).collect { entries ->
                    _uiState.update { it.copy(todayCycleEntries = entries) }
                }
            }

            launch {
                repository.getDailyLogsForDate(today).collect { logs ->
                    _uiState.update { it.copy(todayLogs = logs) }
                }
            }

            // Load weekly average
            val avgMood = repository.getAverageMood(weekAgo, today)
            _uiState.update { it.copy(averageMoodWeek = avgMood) }

            // Run pattern detection
            val insights = patternEngine.analyzePatterns()
            _uiState.update { it.copy(insights = insights, isLoading = false) }
        }
    }

    class Factory(
        private val repository: HealthRepository,
        private val patternEngine: PatternDetectionEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            DashboardViewModel(repository, patternEngine) as T
    }
}
