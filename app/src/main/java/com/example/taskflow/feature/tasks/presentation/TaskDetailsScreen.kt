package com.example.taskflow.feature.tasks.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskflow.core.model.Permission
import com.example.taskflow.core.ui.PriorityBadge
import com.example.taskflow.core.ui.RefreshableScreenContainer
import com.example.taskflow.core.ui.StatusBadge
import com.example.taskflow.core.util.toUiString
import com.example.taskflow.feature.session.presentation.SessionUiState
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

@Composable
fun TaskDetailsRoute(
    taskId: Int,
    sessionState: SessionUiState,
    onBack: () -> Unit
) {
    val viewModel: TaskDetailsViewModel = koinViewModel(parameters = { parametersOf(taskId) })
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val task = uiState.task

    RefreshableScreenContainer(
        isRefreshing = uiState.isRefreshing,
        onRefresh = viewModel::refresh
    ) {
        if (task == null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Text("Task not found.", modifier = Modifier.padding(18.dp))
            }
        } else {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusBadge(task.task.status)
                        PriorityBadge(task.task.priority)
                    }
                    Text(task.task.title, style = MaterialTheme.typography.titleLarge)
                    Text(task.task.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Assignee: ${task.assignedUser?.name ?: "No assignee"}", fontWeight = FontWeight.SemiBold)
                    Text("Created by: ${task.creator?.name ?: "Unknown"}")
                    Text("Due date: ${task.task.dueDate.toUiString()}")
                    Text("Reminder: ${task.task.reminderDate?.toUiString() ?: "Not scheduled"}")
                    Text("Reminder sent: ${task.task.reminderSentAt?.toUiString() ?: "Not yet"}")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (sessionState.permissions.contains(Permission.REMINDERS_SEND)) {
                            OutlinedButton(onClick = { viewModel.sendReminder(task.task.id) }) {
                                Text("Send reminder")
                            }
                        }
                        if (sessionState.permissions.contains(Permission.TASKS_DELETE)) {
                            Button(onClick = { viewModel.deleteTask(task.task.id, onBack) }) {
                                Text("Delete")
                            }
                        }
                    }
                }
            }
        }
    }
}
