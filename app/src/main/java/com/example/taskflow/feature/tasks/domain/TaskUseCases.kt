package com.example.taskflow.feature.tasks.domain

import com.example.taskflow.core.model.TaskInput

class ObserveTasksUseCase(
    private val repository: TaskRepository
) {
    operator fun invoke() = repository.observeTasks()
}

class ObserveTaskUseCase(
    private val repository: TaskRepository
) {
    operator fun invoke(taskId: Int) = repository.observeTask(taskId)
}

class UpsertTaskUseCase(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(taskId: Int?, input: TaskInput, currentUserId: Int) =
        repository.upsertTask(taskId, input, currentUserId)
}

class DeleteTaskUseCase(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(taskId: Int) = repository.deleteTask(taskId)
}

class SendReminderUseCase(
    private val repository: TaskRepository
) {
    suspend operator fun invoke(taskId: Int) = repository.sendReminder(taskId)
}
