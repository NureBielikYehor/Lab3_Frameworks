package com.example.taskflow.feature.tasks.domain

import com.example.taskflow.core.model.TaskDetails
import com.example.taskflow.core.model.TaskInput
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeTasks(): Flow<List<TaskDetails>>
    fun observeTask(taskId: Int): Flow<TaskDetails?>
    suspend fun upsertTask(taskId: Int?, input: TaskInput, currentUserId: Int)
    suspend fun deleteTask(taskId: Int)
    suspend fun sendReminder(taskId: Int): String
}
