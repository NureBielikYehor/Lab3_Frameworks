package com.example.taskflow.feature.tasks.data

import com.example.taskflow.core.model.TaskDetails
import com.example.taskflow.core.model.TaskInput
import com.example.taskflow.core.util.RequestLogger
import com.example.taskflow.feature.session.data.TaskFlowRemoteStore
import com.example.taskflow.feature.tasks.domain.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepositoryImpl(
    private val store: TaskFlowRemoteStore
) : TaskRepository {
    override fun observeTasks(): Flow<List<TaskDetails>> {
        RequestLogger.log("TaskRepository.observeTasks")
        return store.tasks.map { tasks -> tasks.sortedBy { it.task.dueDate } }
    }

    override fun observeTask(taskId: Int): Flow<TaskDetails?> {
        RequestLogger.log("TaskRepository.observeTask", "taskId=$taskId")
        return observeTasks().map { tasks -> tasks.firstOrNull { it.task.id == taskId } }
    }

    override suspend fun upsertTask(taskId: Int?, input: TaskInput, currentUserId: Int) {
        RequestLogger.log(
            "TaskRepository.upsertTask",
            "taskId=$taskId, title=${input.title}, assignedUserId=${input.assignedUserId}, currentUserId=$currentUserId"
        )
        store.upsertTask(taskId, input)
    }

    override suspend fun deleteTask(taskId: Int) {
        RequestLogger.log("TaskRepository.deleteTask", "taskId=$taskId")
        store.deleteTask(taskId)
    }

    override suspend fun sendReminder(taskId: Int): String {
        RequestLogger.log("TaskRepository.sendReminder", "taskId=$taskId")
        return store.sendReminder(taskId)
    }
}
