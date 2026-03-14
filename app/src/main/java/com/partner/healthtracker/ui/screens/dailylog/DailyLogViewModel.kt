package com.partner.healthtracker.ui.screens.dailylog

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.partner.healthtracker.data.model.DailyLog
import com.partner.healthtracker.data.model.LogCategory
import com.partner.healthtracker.data.repository.HealthRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class DailyLogUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val category: LogCategory = LogCategory.WORK,
    val title: String = "",
    val content: String = "",
    val rating: Int = 3,
    val recentLogs: List<DailyLog> = emptyList(),
    val isSaved: Boolean = false
)

class DailyLogViewModel(private val repository: HealthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DailyLogUiState())
    val uiState: StateFlow<DailyLogUiState> = _uiState.asStateFlow()

    init {
        loadRecentLogs()
    }

    private fun loadRecentLogs() {
        viewModelScope.launch {
            val today = LocalDate.now()
            repository.getDailyLogsInRange(today.minusDays(30), today)
                .collect { logs ->
                    _uiState.update { it.copy(recentLogs = logs) }
                }
        }
    }

    fun updateSelectedDate(date: LocalDate) = _uiState.update { it.copy(selectedDate = date, isSaved = false) }
    fun updateCategory(category: LogCategory) = _uiState.update { it.copy(category = category, isSaved = false) }
    fun updateTitle(title: String) = _uiState.update { it.copy(title = title, isSaved = false) }
    fun updateContent(content: String) = _uiState.update { it.copy(content = content, isSaved = false) }
    fun updateRating(rating: Int) = _uiState.update { it.copy(rating = rating, isSaved = false) }

    fun saveDailyLog() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.title.isBlank()) return@launch

            val log = DailyLog(
                date = state.selectedDate,
                category = state.category,
                title = state.title,
                content = state.content,
                rating = state.rating
            )
            repository.insertDailyLog(log)
            _uiState.update {
                it.copy(
                    title = "",
                    content = "",
                    rating = 3,
                    isSaved = true
                )
            }
        }
    }

    fun deleteLog(log: DailyLog) {
        viewModelScope.launch { repository.deleteDailyLog(log) }
    }

    class Factory(private val repository: HealthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = DailyLogViewModel(repository) as T
    }
}
