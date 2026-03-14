package com.partner.healthtracker.ui.screens.mood

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.partner.healthtracker.data.model.MoodEntry
import com.partner.healthtracker.data.repository.HealthRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class MoodUiState(
    val moodLevel: Int = 3,
    val energyLevel: Int = 3,
    val irritabilityLevel: Int = 1,
    val anxietyLevel: Int = 1,
    val notes: String = "",
    val selectedDate: LocalDate = LocalDate.now(),
    val recentEntries: List<MoodEntry> = emptyList(),
    val isSaved: Boolean = false
)

class MoodViewModel(private val repository: HealthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MoodUiState())
    val uiState: StateFlow<MoodUiState> = _uiState.asStateFlow()

    init {
        loadRecentEntries()
    }

    private fun loadRecentEntries() {
        viewModelScope.launch {
            val today = LocalDate.now()
            repository.getMoodEntriesInRange(today.minusDays(30), today)
                .collect { entries ->
                    _uiState.update { it.copy(recentEntries = entries) }
                }
        }
    }

    fun updateMoodLevel(level: Int) = _uiState.update { it.copy(moodLevel = level, isSaved = false) }
    fun updateEnergyLevel(level: Int) = _uiState.update { it.copy(energyLevel = level, isSaved = false) }
    fun updateIrritabilityLevel(level: Int) = _uiState.update { it.copy(irritabilityLevel = level, isSaved = false) }
    fun updateAnxietyLevel(level: Int) = _uiState.update { it.copy(anxietyLevel = level, isSaved = false) }
    fun updateNotes(notes: String) = _uiState.update { it.copy(notes = notes, isSaved = false) }
    fun updateSelectedDate(date: LocalDate) = _uiState.update { it.copy(selectedDate = date, isSaved = false) }

    fun saveMoodEntry() {
        viewModelScope.launch {
            val state = _uiState.value
            val entry = MoodEntry(
                date = state.selectedDate,
                moodLevel = state.moodLevel,
                energyLevel = state.energyLevel,
                irritabilityLevel = state.irritabilityLevel,
                anxietyLevel = state.anxietyLevel,
                notes = state.notes
            )
            repository.insertMood(entry)
            _uiState.update {
                it.copy(
                    moodLevel = 3,
                    energyLevel = 3,
                    irritabilityLevel = 1,
                    anxietyLevel = 1,
                    notes = "",
                    isSaved = true
                )
            }
        }
    }

    fun deleteEntry(entry: MoodEntry) {
        viewModelScope.launch { repository.deleteMood(entry) }
    }

    class Factory(private val repository: HealthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = MoodViewModel(repository) as T
    }
}
