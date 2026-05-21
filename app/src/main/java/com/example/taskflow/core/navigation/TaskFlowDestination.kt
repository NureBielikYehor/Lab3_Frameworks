package com.example.taskflow.core.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Task
import androidx.compose.ui.graphics.vector.ImageVector

sealed class TaskFlowDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Dashboard : TaskFlowDestination("dashboard", "Dashboard", Icons.Outlined.Dashboard)
    data object Tasks : TaskFlowDestination("tasks", "Tasks", Icons.Outlined.Task)
    data object Users : TaskFlowDestination("users", "Users", Icons.Outlined.Group)
    data object Analytics : TaskFlowDestination("analytics", "Analytics", Icons.Outlined.Analytics)
    data object TaskDetails : TaskFlowDestination("task/{taskId}", "Details", Icons.Outlined.Task)

    companion object {
        fun taskDetails(taskId: Int) = "task/$taskId"
    }
}
