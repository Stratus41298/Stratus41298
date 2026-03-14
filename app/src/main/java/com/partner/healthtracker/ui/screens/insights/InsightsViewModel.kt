package com.partner.healthtracker.ui.screens.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.partner.healthtracker.data.model.InsightPattern
import com.partner.healthtracker.service.PatternDetectionEngine
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class InsightsUiState(
    val patterns: List<InsightPattern> = emptyList(),
    val isLoading: Boolean = true
)

class InsightsViewModel(
    private val patternEngine: PatternDetectionEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(InsightsUiState())
    val uiState: StateFlow<InsightsUiState> = _uiState.asStateFlow()

    init {
        loadInsights()
    }

    fun loadInsights() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val patterns = patternEngine.analyzePatterns()
            _uiState.update { it.copy(patterns = patterns, isLoading = false) }
        }
    }

    class Factory(
        private val patternEngine: PatternDetectionEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            InsightsViewModel(patternEngine) as T
    }
}
