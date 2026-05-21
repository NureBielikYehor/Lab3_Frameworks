package com.example.taskflow.feature.dashboard.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskflow.core.model.AnalyticsReport
import com.example.taskflow.core.model.TaskDetails
import com.example.taskflow.feature.analytics.domain.ObserveAnalyticsUseCase
import com.example.taskflow.feature.session.domain.RefreshAllDataUseCase
import com.example.taskflow.feature.tasks.domain.ObserveTasksUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardUiState(
    val tasks: List<TaskDetails> = emptyList(),
    val analytics: AnalyticsReport? = null,
    val isRefreshing: Boolean = false
)

class DashboardViewModel(
    observeTasks: ObserveTasksUseCase,
    observeAnalytics: ObserveAnalyticsUseCase,
    private val refreshAllData: RefreshAllDataUseCase
) : ViewModel() {
    private val isRefreshing = MutableStateFlow(false)

    val uiState: StateFlow<DashboardUiState> = combine(
        observeTasks(),
        observeAnalytics(),
        isRefreshing
    ) { tasks, analytics, refreshing ->
        DashboardUiState(tasks = tasks, analytics = analytics, isRefreshing = refreshing)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DashboardUiState())

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            runCatching { refreshAllData() }
            isRefreshing.value = false
        }
    }
}
