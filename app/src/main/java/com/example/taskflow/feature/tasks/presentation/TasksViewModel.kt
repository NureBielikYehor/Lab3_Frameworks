package com.example.taskflow.feature.tasks.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskflow.core.model.AppUser
import com.example.taskflow.core.model.TaskDetails
import com.example.taskflow.core.model.TaskInput
import com.example.taskflow.core.model.TaskPriority
import com.example.taskflow.core.model.TaskStatus
import com.example.taskflow.core.util.toInputString
import com.example.taskflow.core.util.toLocalDateTimeOrNull
import com.example.taskflow.feature.session.domain.RefreshAllDataUseCase
import com.example.taskflow.feature.session.domain.ObserveActiveUserUseCase
import com.example.taskflow.feature.tasks.domain.DeleteTaskUseCase
import com.example.taskflow.feature.tasks.domain.ObserveTasksUseCase
import com.example.taskflow.feature.tasks.domain.SendReminderUseCase
import com.example.taskflow.feature.tasks.domain.UpsertTaskUseCase
import com.example.taskflow.feature.users.domain.ObserveUsersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime

data class TaskFormState(
    val editingTaskId: Int? = null,
    val title: String = "",
    val description: String = "",
    val status: TaskStatus = TaskStatus.TODO,
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: String = "",
    val reminderDate: String = "",
    val assignedUserId: Int? = null
)

data class TasksUiState(
    val tasks: List<TaskDetails> = emptyList(),
    val users: List<AppUser> = emptyList(),
    val form: TaskFormState = TaskFormState(),
    val currentUserId: Int? = null,
    val isRefreshing: Boolean = false,
    val message: String? = null
)

class TasksViewModel(
    observeTasks: ObserveTasksUseCase,
    observeUsers: ObserveUsersUseCase,
    observeActiveUser: ObserveActiveUserUseCase,
    private val refreshAllData: RefreshAllDataUseCase,
    private val upsertTask: UpsertTaskUseCase,
    private val deleteTask: DeleteTaskUseCase,
    private val sendReminder: SendReminderUseCase
) : ViewModel() {
    private val formState = MutableStateFlow(TaskFormState())
    private val message = MutableStateFlow<String?>(null)
    private val isRefreshing = MutableStateFlow(false)
    private val uiSignals = combine(formState, isRefreshing, message) { form, refreshing, message ->
        Triple(form, refreshing, message)
    }

    val uiState: StateFlow<TasksUiState> = combine(
        observeTasks(),
        observeUsers(),
        observeActiveUser(),
        uiSignals
    ) { tasks, users, activeUser, signals ->
        val (form, refreshing, message) = signals
        TasksUiState(
            tasks = tasks,
            users = users,
            form = if (form.assignedUserId == null && users.isNotEmpty()) form.copy(assignedUserId = activeUser?.id ?: users.first().id) else form,
            currentUserId = activeUser?.id,
            isRefreshing = refreshing,
            message = message
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TasksUiState())

    fun updateTitle(value: String) = formState.update { it.copy(title = value) }
    fun updateDescription(value: String) = formState.update { it.copy(description = value) }
    fun updateStatus(value: TaskStatus) = formState.update { it.copy(status = value) }
    fun updatePriority(value: TaskPriority) = formState.update { it.copy(priority = value) }
    fun updateDueDate(value: String) = formState.update { it.copy(dueDate = value) }
    fun updateReminderDate(value: String) = formState.update { it.copy(reminderDate = value) }
    fun updateAssignedUser(value: Int) = formState.update { it.copy(assignedUserId = value) }
    fun clearMessage() { message.value = null }

    fun startEditing(taskDetails: TaskDetails) {
        formState.value = TaskFormState(
            editingTaskId = taskDetails.task.id,
            title = taskDetails.task.title,
            description = taskDetails.task.description,
            status = taskDetails.task.status,
            priority = taskDetails.task.priority,
            dueDate = taskDetails.task.dueDate.toInputString(),
            reminderDate = taskDetails.task.reminderDate?.toInputString().orEmpty(),
            assignedUserId = taskDetails.task.assignedUserId
        )
    }

    fun resetForm() {
        formState.value = TaskFormState()
    }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            runCatching { refreshAllData() }
                .onFailure { message.value = it.message ?: "Refresh failed." }
            isRefreshing.value = false
        }
    }

    fun saveTask(onSuccess: () -> Unit) {
        val current = uiState.value.form
        val dueDate = current.dueDate.toLocalDateTimeOrNull()
        val reminderDate = current.reminderDate.takeIf { it.isNotBlank() }?.toLocalDateTimeOrNull()
        val assignedUserId = current.assignedUserId
        val now = LocalDateTime.now()
        if (current.title.isBlank() || current.description.isBlank() || dueDate == null || assignedUserId == null) {
            message.value = "Fill title, description, due date and assignee. Use yyyy-MM-dd HH:mm."
            return
        }
        if (dueDate.isBefore(now)) {
            message.value = "Due date cannot be in the past."
            return
        }
        if (reminderDate != null && reminderDate.isBefore(now)) {
            message.value = "Reminder date cannot be in the past."
            return
        }
        if (reminderDate != null && reminderDate.isAfter(dueDate)) {
            message.value = "Reminder date must be earlier than or equal to due date."
            return
        }

        viewModelScope.launch {
            runCatching {
                upsertTask(
                    current.editingTaskId,
                    TaskInput(
                        title = current.title,
                        description = current.description,
                        status = current.status,
                        priority = current.priority,
                        dueDate = dueDate,
                        reminderDate = reminderDate,
                        assignedUserId = assignedUserId
                    ),
                    currentUserId = uiState.value.currentUserId ?: 1
                )
            }.onSuccess {
                message.value = if (current.editingTaskId == null) "Task created." else "Task updated."
                resetForm()
                onSuccess()
            }.onFailure {
                message.value = it.message ?: "Task save failed."
            }
        }
    }

    fun deleteTask(taskId: Int) {
        viewModelScope.launch {
            deleteTask.invoke(taskId)
            message.value = "Task deleted."
        }
    }

    fun sendReminder(taskId: Int) {
        viewModelScope.launch {
            message.value = sendReminder.invoke(taskId)
        }
    }
}
