package com.example.taskflow.core.model

import java.time.LocalDateTime

enum class UserRole { MANAGER, MEMBER, VIEWER }

enum class Permission {
    TASKS_READ,
    TASKS_CREATE,
    TASKS_UPDATE,
    TASKS_DELETE,
    USERS_READ,
    USERS_CREATE,
    REPORTS_READ,
    REPORTS_GENERATE,
    REMINDERS_SEND
}

data class AppUser(
    val id: Int,
    val name: String,
    val email: String,
    val role: UserRole
)

enum class TaskStatus { TODO, IN_PROGRESS, DONE }

enum class TaskPriority { HIGH, MEDIUM, LOW }

data class TaskItem(
    val id: Int,
    val title: String,
    val description: String,
    val status: TaskStatus,
    val priority: TaskPriority,
    val dueDate: LocalDateTime,
    val reminderDate: LocalDateTime?,
    val assignedUserId: Int,
    val createdBy: Int,
    val reminderSentAt: LocalDateTime?
)

data class TaskDetails(
    val task: TaskItem,
    val assignedUser: AppUser?,
    val creator: AppUser?
)

data class TaskUserStats(
    val userId: Int,
    val name: String,
    val role: UserRole,
    val activeTasks: Int,
    val completedTasks: Int
)

data class AnalyticsSummary(
    val totalTasks: Int,
    val completedTasks: Int,
    val completionRate: Int,
    val overdueTasks: Int
)

data class AnalyticsReport(
    val generatedAt: LocalDateTime,
    val summary: AnalyticsSummary,
    val byStatus: Map<TaskStatus, Int>,
    val byPriority: Map<TaskPriority, Int>,
    val tasksPerUser: List<TaskUserStats>,
    val scheduledReminders: Int
)

data class TaskInput(
    val title: String,
    val description: String,
    val status: TaskStatus,
    val priority: TaskPriority,
    val dueDate: LocalDateTime,
    val reminderDate: LocalDateTime?,
    val assignedUserId: Int
)
