package com.example.taskflow.feature.tasks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskflow.core.model.TaskDetails
import com.example.taskflow.feature.session.domain.RefreshAllDataUseCase
import com.example.taskflow.feature.tasks.domain.DeleteTaskUseCase
import com.example.taskflow.feature.tasks.domain.ObserveTaskUseCase
import com.example.taskflow.feature.tasks.domain.SendReminderUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TaskDetailsUiState(
    val task: TaskDetails? = null,
    val isRefreshing: Boolean = false,
    val message: String? = null
)

class TaskDetailsViewModel(
    taskId: Int,
    observeTask: ObserveTaskUseCase,
    private val refreshAllData: RefreshAllDataUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase,
    private val sendReminderUseCase: SendReminderUseCase
) : ViewModel() {
    private val isRefreshing = MutableStateFlow(false)

    val uiState: StateFlow<TaskDetailsUiState> = combine(
        observeTask(taskId),
        isRefreshing
    ) { task, refreshing ->
        TaskDetailsUiState(task = task, isRefreshing = refreshing)
    }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TaskDetailsUiState())

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            runCatching { refreshAllData() }
            isRefreshing.value = false
        }
    }

    fun deleteTask(taskId: Int, onDone: () -> Unit) {
        viewModelScope.launch {
            deleteTaskUseCase(taskId)
            onDone()
        }
    }

    fun sendReminder(taskId: Int) {
        viewModelScope.launch {
            sendReminderUseCase(taskId)
        }
    }
}
