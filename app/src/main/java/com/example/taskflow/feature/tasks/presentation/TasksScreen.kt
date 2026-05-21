package com.example.taskflow.feature.tasks.presentation

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.taskflow.core.model.Permission
import com.example.taskflow.core.model.TaskPriority
import com.example.taskflow.core.model.TaskStatus
import com.example.taskflow.core.ui.PriorityBadge
import com.example.taskflow.core.ui.RefreshableScreenContainer
import com.example.taskflow.core.ui.StatusBadge
import com.example.taskflow.core.util.toInputString
import com.example.taskflow.core.util.toLocalDateTimeOrNull
import com.example.taskflow.core.util.toUiString
import com.example.taskflow.feature.session.presentation.SessionUiState
import org.koin.androidx.compose.koinViewModel
import java.time.LocalDateTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksRoute(
    sessionState: SessionUiState,
    onOpenTask: (Int) -> Unit
) {
    val viewModel: TasksViewModel = koinViewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showFormSheet by remember { mutableStateOf(false) }
    val canCreate = sessionState.permissions.contains(Permission.TASKS_CREATE)
    val canUpdate = sessionState.permissions.contains(Permission.TASKS_UPDATE)

    Box(modifier = Modifier.fillMaxSize()) {
        RefreshableScreenContainer(
            isRefreshing = uiState.isRefreshing,
            onRefresh = viewModel::refresh
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                if (uiState.message != null) {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            uiState.message.orEmpty(),
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LaunchedEffect(uiState.message) {
                        viewModel.clearMessage()
                    }
                }
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("Task list", style = MaterialTheme.typography.titleMedium)
                        uiState.tasks.forEachIndexed { index, task ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                tonalElevation = 3.dp,
                                onClick = { onOpenTask(task.task.id) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        StatusBadge(task.task.status)
                                        PriorityBadge(task.task.priority)
                                    }
                                    Text(task.task.title, fontWeight = FontWeight.SemiBold)
                                    Text(task.task.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Assigned to: ${task.assignedUser?.name ?: "No assignee"}")
                                    Text("Due: ${task.task.dueDate.toUiString()}")
                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (canUpdate) {
                                            IconButton(onClick = {
                                                viewModel.startEditing(task)
                                                showFormSheet = true
                                            }) {
                                                Icon(Icons.Outlined.Edit, contentDescription = "Edit task")
                                            }
                                        }
                                        if (sessionState.permissions.contains(Permission.REMINDERS_SEND)) {
                                            IconButton(onClick = { viewModel.sendReminder(task.task.id) }) {
                                                Icon(Icons.Outlined.Notifications, contentDescription = "Send reminder")
                                            }
                                        }
                                        if (sessionState.permissions.contains(Permission.TASKS_DELETE)) {
                                            IconButton(onClick = { viewModel.deleteTask(task.task.id) }) {
                                                Icon(Icons.Outlined.Delete, contentDescription = "Delete task")
                                            }
                                        }
                                    }
                                }
                            }
                            if (index < uiState.tasks.lastIndex) {
                                Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            }
                        }
                    }
                }
            }
        }
        if (canCreate) {
            FloatingActionButton(
                onClick = {
                    viewModel.resetForm()
                    showFormSheet = true
                },
                modifier = Modifier
                    .align(androidx.compose.ui.Alignment.BottomEnd)
                    .padding(16.dp)
            ) {
                Icon(Icons.Outlined.Add, contentDescription = "Create task")
            }
        }
    }

    if (showFormSheet) {
        ModalBottomSheet(
            onDismissRequest = {
                showFormSheet = false
                viewModel.resetForm()
            }
        ) {
            TaskFormCard(
                uiState = uiState,
                canCreate = canCreate,
                onTitleChange = viewModel::updateTitle,
                onDescriptionChange = viewModel::updateDescription,
                onStatusChange = viewModel::updateStatus,
                onPriorityChange = viewModel::updatePriority,
                onDueDateChange = viewModel::updateDueDate,
                onReminderDateChange = viewModel::updateReminderDate,
                onAssignedUserChange = viewModel::updateAssignedUser,
                onSave = { viewModel.saveTask { showFormSheet = false } },
                onCancel = {
                    viewModel.resetForm()
                    showFormSheet = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskFormCard(
    uiState: TasksUiState,
    canCreate: Boolean,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onStatusChange: (TaskStatus) -> Unit,
    onPriorityChange: (TaskPriority) -> Unit,
    onDueDateChange: (String) -> Unit,
    onReminderDateChange: (String) -> Unit,
    onAssignedUserChange: (Int) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val dueDateValue = uiState.form.dueDate.toLocalDateTimeOrNull()
    val reminderDateValue = uiState.form.reminderDate.takeIf { it.isNotBlank() }?.toLocalDateTimeOrNull()

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                if (uiState.form.editingTaskId == null) "Create task" else "Edit task",
                style = MaterialTheme.typography.titleMedium
            )
            OutlinedTextField(
                value = uiState.form.title,
                onValueChange = onTitleChange,
                label = { Text("Title") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = uiState.form.description,
                onValueChange = onDescriptionChange,
                label = { Text("Description") },
                modifier = Modifier.fillMaxWidth()
            )
            EnumField("Status", uiState.form.status, TaskStatus.entries, onStatusChange)
            EnumField("Priority", uiState.form.priority, TaskPriority.entries, onPriorityChange)
            DateTimePickerField(
                label = "Due date",
                value = uiState.form.dueDate,
                initialValue = dueDateValue,
                onValueChange = onDueDateChange
            )
            DateTimePickerField(
                label = "Reminder date",
                value = uiState.form.reminderDate,
                initialValue = reminderDateValue,
                onValueChange = onReminderDateChange,
                optional = true
            )
            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                val selectedUser = uiState.users.firstOrNull { it.id == uiState.form.assignedUserId }
                OutlinedTextField(
                    value = selectedUser?.name.orEmpty(),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Assignee") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    uiState.users.forEach { user ->
                        DropdownMenuItem(
                            text = { Text("${user.name} (${user.role.name.lowercase()})") },
                            onClick = {
                                onAssignedUserChange(user.id)
                                expanded = false
                            }
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSave, enabled = canCreate || uiState.form.editingTaskId != null) {
                    Text(if (uiState.form.editingTaskId == null) "Save task" else "Update task")
                }
                if (uiState.form.editingTaskId != null) {
                    OutlinedButton(onClick = onCancel) {
                        Text("Cancel")
                    }
                }
            }
        }
    }
}

@Composable
private fun DateTimePickerField(
    label: String,
    value: String,
    initialValue: LocalDateTime?,
    onValueChange: (String) -> Unit,
    optional: Boolean = false
) {
    val context = androidx.compose.ui.platform.LocalContext.current

    OutlinedTextField(
        value = value,
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        placeholder = { Text("yyyy-MM-dd HH:mm") },
        modifier = Modifier.fillMaxWidth(),
        trailingIcon = {
            Row {
                if (optional && value.isNotBlank()) {
                    TextButton(onClick = { onValueChange("") }) {
                        Text("Clear")
                    }
                }
                TextButton(
                    onClick = {
                        val now = LocalDateTime.now()
                        val dateTime = initialValue?.takeIf { it.isAfter(now) } ?: now
                        DatePickerDialog(
                            context,
                            { _, year, month, dayOfMonth ->
                                TimePickerDialog(
                                    context,
                                    { _, hourOfDay, minute ->
                                        onValueChange(
                                            LocalDateTime.of(year, month + 1, dayOfMonth, hourOfDay, minute)
                                                .toInputString()
                                        )
                                    },
                                    dateTime.hour,
                                    dateTime.minute,
                                    true
                                ).show()
                            },
                            dateTime.year,
                            dateTime.monthValue - 1,
                            dateTime.dayOfMonth
                        ).apply {
                            datePicker.minDate = System.currentTimeMillis()
                        }.show()
                    }
                ) {
                    Text("Pick")
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T : Enum<T>> EnumField(
    label: String,
    selected: T,
    values: List<T>,
    onSelected: (T) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selected.name.lowercase().replace('_', ' '),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            values.forEach { value ->
                DropdownMenuItem(
                    text = { Text(value.name.lowercase().replace('_', ' ')) },
                    onClick = {
                        onSelected(value)
                        expanded = false
                    }
                )
            }
        }
    }
}
