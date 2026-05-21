package com.example.taskflow.feature.analytics.presentation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskflow.core.ui.MetricCard
import com.example.taskflow.core.ui.RefreshableScreenContainer
import com.example.taskflow.core.util.toUiString
import org.koin.androidx.compose.koinViewModel

@Composable
fun AnalyticsRoute() {
    val viewModel: AnalyticsViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val report = uiState.report

    RefreshableScreenContainer(
        isRefreshing = uiState.isRefreshing,
        onRefresh = viewModel::refresh
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            if (report == null) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Text("Analytics unavailable.", modifier = Modifier.padding(18.dp))
                }
            } else {
                MetricCard("Generated", report.generatedAt.toUiString(), modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard("Completion", "${report.summary.completionRate}%", modifier = Modifier.weight(1f))
                    MetricCard("Overdue", "${report.summary.overdueTasks}", modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard("Reminders", "${report.scheduledReminders}", modifier = Modifier.weight(1f))
                    MetricCard("Total tasks", "${report.summary.totalTasks}", modifier = Modifier.weight(1f))
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Tasks by user", style = MaterialTheme.typography.titleMedium)
                        report.tasksPerUser.forEachIndexed { index, item ->
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(item.name, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${item.activeTasks} active, ${item.completedTasks} completed, ${item.role.name.lowercase()}",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (index < report.tasksPerUser.lastIndex) {
                                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            }
                        }
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("Breakdown", style = MaterialTheme.typography.titleMedium)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("By status", style = MaterialTheme.typography.titleSmall)
                            report.byStatus.forEach { (status, count) ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(status.name.lowercase().replace('_', ' '))
                                    Text("$count", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                        Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("By priority", style = MaterialTheme.typography.titleSmall)
                            report.byPriority.forEach { (priority, count) ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(priority.name.lowercase())
                                    Text("$count", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
