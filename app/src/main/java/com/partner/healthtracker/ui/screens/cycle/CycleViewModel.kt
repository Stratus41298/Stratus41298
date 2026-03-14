package com.partner.healthtracker.ui.screens.cycle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.partner.healthtracker.data.model.CycleEntry
import com.partner.healthtracker.data.model.CyclePhase
import com.partner.healthtracker.data.repository.HealthRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate

data class CycleUiState(
    val selectedDate: LocalDate = LocalDate.now(),
    val phase: CyclePhase = CyclePhase.MENSTRUATION,
    val flowLevel: Int = 2,
    val selectedSymptoms: List<String> = emptyList(),
    val notes: String = "",
    val recentEntries: List<CycleEntry> = emptyList(),
    val isSaved: Boolean = false
)

class CycleViewModel(private val repository: HealthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CycleUiState())
    val uiState: StateFlow<CycleUiState> = _uiState.asStateFlow()

    init {
        loadRecentEntries()
    }

    private fun loadRecentEntries() {
        viewModelScope.launch {
            val today = LocalDate.now()
            repository.getCycleEntriesInRange(today.minusDays(90), today)
                .collect { entries ->
                    _uiState.update { it.copy(recentEntries = entries) }
                }
        }
    }

    fun updateSelectedDate(date: LocalDate) = _uiState.update { it.copy(selectedDate = date, isSaved = false) }
    fun updatePhase(phase: CyclePhase) = _uiState.update { it.copy(phase = phase, isSaved = false) }
    fun updateFlowLevel(level: Int) = _uiState.update { it.copy(flowLevel = level, isSaved = false) }
    fun updateNotes(notes: String) = _uiState.update { it.copy(notes = notes, isSaved = false) }

    fun toggleSymptom(symptom: String) {
        _uiState.update { state ->
            val updated = if (symptom in state.selectedSymptoms) {
                state.selectedSymptoms - symptom
            } else {
                state.selectedSymptoms + symptom
            }
            state.copy(selectedSymptoms = updated, isSaved = false)
        }
    }

    fun saveCycleEntry() {
        viewModelScope.launch {
            val state = _uiState.value
            val entry = CycleEntry(
                date = state.selectedDate,
                phase = state.phase,
                flowLevel = state.flowLevel,
                symptoms = state.selectedSymptoms.joinToString(","),
                notes = state.notes
            )
            repository.insertCycle(entry)
            _uiState.update {
                it.copy(
                    selectedSymptoms = emptyList(),
                    notes = "",
                    isSaved = true
                )
            }
        }
    }

    fun deleteEntry(entry: CycleEntry) {
        viewModelScope.launch { repository.deleteCycle(entry) }
    }

    class Factory(private val repository: HealthRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = CycleViewModel(repository) as T
    }
}
