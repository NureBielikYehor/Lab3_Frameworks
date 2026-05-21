package com.example.taskflow.feature.analytics.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskflow.core.model.AnalyticsReport
import com.example.taskflow.feature.analytics.domain.ObserveAnalyticsUseCase
import com.example.taskflow.feature.session.domain.RefreshAllDataUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AnalyticsUiState(
    val report: AnalyticsReport? = null,
    val isRefreshing: Boolean = false
)

class AnalyticsViewModel(
    observeAnalytics: ObserveAnalyticsUseCase,
    private val refreshAllData: RefreshAllDataUseCase
) : ViewModel() {
    private val isRefreshing = MutableStateFlow(false)

    val uiState: StateFlow<AnalyticsUiState> = combine(
        observeAnalytics(),
        isRefreshing
    ) { report, refreshing ->
        AnalyticsUiState(report = report, isRefreshing = refreshing)
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AnalyticsUiState())

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            runCatching { refreshAllData() }
            isRefreshing.value = false
        }
    }
}
