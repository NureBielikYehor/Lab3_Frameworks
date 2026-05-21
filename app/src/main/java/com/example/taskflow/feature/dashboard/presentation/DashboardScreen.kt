package com.example.taskflow.feature.dashboard.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskflow.core.ui.MetricCard
import com.example.taskflow.core.ui.RefreshableScreenContainer
import com.example.taskflow.core.ui.TaskListCard
import org.koin.androidx.compose.koinViewModel

@Composable
fun DashboardRoute(
    onOpenTask: (Int) -> Unit
) {
    val viewModel: DashboardViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val summary = uiState.analytics?.summary

    RefreshableScreenContainer(
        isRefreshing = uiState.isRefreshing,
        onRefresh = viewModel::refresh
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard("All tasks", "${summary?.totalTasks ?: uiState.tasks.size}", modifier = Modifier.weight(1f))
                MetricCard("Completed", "${summary?.completedTasks ?: 0}", modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                MetricCard("Completion rate", "${summary?.completionRate ?: 0}%", modifier = Modifier.weight(1f))
                MetricCard("Overdue", "${summary?.overdueTasks ?: 0}", modifier = Modifier.weight(1f))
            }
            TaskListCard(
                title = "Upcoming tasks",
                items = uiState.tasks.take(4),
                onClick = onOpenTask
            )
        }
    }
}
