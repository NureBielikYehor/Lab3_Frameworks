package com.example.taskflow.feature.session.data

import com.example.taskflow.core.model.AnalyticsReport
import com.example.taskflow.core.model.AppUser
import com.example.taskflow.core.model.UserRole
import com.example.taskflow.core.model.TaskDetails
import com.example.taskflow.core.model.TaskInput
import com.example.taskflow.core.network.ApiException
import com.example.taskflow.core.network.TaskFlowApi
import com.example.taskflow.core.util.RequestLogger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class TaskFlowRemoteStore(
    private val api: TaskFlowApi
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val refreshMutex = Mutex()

    private val _users = MutableStateFlow<List<AppUser>>(emptyList())
    val users = _users.asStateFlow()

    private val _tasks = MutableStateFlow<List<TaskDetails>>(emptyList())
    val tasks = _tasks.asStateFlow()

    private val _analytics = MutableStateFlow<AnalyticsReport?>(null)
    val analytics = _analytics.asStateFlow()

    val activeUserId = MutableStateFlow(1)

    init {
        scope.launch {
            runCatching { refreshAll() }
                .onFailure { RequestLogger.log("TaskFlowRemoteStore.init", it.message.orEmpty()) }
        }
    }

    suspend fun refreshAll() {
        withContext(Dispatchers.IO) {
            refreshMutex.withLock {
                RequestLogger.log("TaskFlowRemoteStore.refreshAll", "activeUserId=${activeUserId.value}")
                runCatching { api.getTasks(activeUserId.value) }
                    .onSuccess { _tasks.value = it }
                    .onFailure { error ->
                        if (error.isForbidden()) {
                            _tasks.value = emptyList()
                        } else {
                            RequestLogger.log("TaskFlowRemoteStore.refreshTasks", error.message.orEmpty())
                        }
                    }
                runCatching { api.getUsers(activeUserId.value) }
                    .onSuccess { _users.value = it }
                    .onFailure { error ->
                        if (!error.isForbidden()) {
                            RequestLogger.log("TaskFlowRemoteStore.refreshUsers", error.message.orEmpty())
                        }
                    }
                runCatching { api.getAnalytics(activeUserId.value) }
                    .onSuccess { _analytics.value = it }
                    .onFailure { error ->
                        if (error.isForbidden()) {
                            _analytics.value = null
                        } else {
                            _analytics.value = null
                            RequestLogger.log("TaskFlowRemoteStore.refreshAnalytics", error.message.orEmpty())
                        }
                    }
            }
        }
    }

    suspend fun refreshUsers() {
        withContext(Dispatchers.IO) {
            refreshMutex.withLock {
                runCatching { api.getUsers(activeUserId.value) }
                    .onSuccess { _users.value = it }
                    .onFailure { error ->
                        if (!error.isForbidden()) {
                            RequestLogger.log("TaskFlowRemoteStore.refreshUsers", error.message.orEmpty())
                        }
                    }
            }
        }
    }

    suspend fun refreshTasks() {
        withContext(Dispatchers.IO) {
            refreshMutex.withLock {
                runCatching { api.getTasks(activeUserId.value) }
                    .onSuccess { _tasks.value = it }
                    .onFailure { error ->
                        if (error.isForbidden()) {
                            _tasks.value = emptyList()
                        } else {
                            RequestLogger.log("TaskFlowRemoteStore.refreshTasks", error.message.orEmpty())
                        }
                    }
            }
        }
    }

    suspend fun refreshAnalytics() {
        withContext(Dispatchers.IO) {
            refreshMutex.withLock {
                runCatching { api.getAnalytics(activeUserId.value) }
                    .onSuccess { _analytics.value = it }
                    .onFailure { error ->
                        if (error.isForbidden()) {
                            _analytics.value = null
                        } else {
                            _analytics.value = null
                            RequestLogger.log("TaskFlowRemoteStore.refreshAnalytics", error.message.orEmpty())
                        }
                    }
            }
        }
    }

    suspend fun addUser(name: String, email: String, role: UserRole) {
        withContext(Dispatchers.IO) {
            api.addUser(name, email, role, activeUserId.value)
        }
        refreshUsers()
        refreshAnalytics()
    }

    suspend fun upsertTask(taskId: Int?, input: TaskInput) {
        withContext(Dispatchers.IO) {
            api.upsertTask(taskId, input, activeUserId.value)
        }
        refreshTasks()
        refreshAnalytics()
    }

    suspend fun deleteTask(taskId: Int) {
        withContext(Dispatchers.IO) {
            api.deleteTask(taskId, activeUserId.value)
        }
        refreshTasks()
        refreshAnalytics()
    }

    suspend fun sendReminder(taskId: Int): String {
        val message = withContext(Dispatchers.IO) {
            api.sendReminder(taskId, activeUserId.value)
        }
        refreshTasks()
        refreshAnalytics()
        return message
    }

    suspend fun setActiveUser(userId: Int) {
        activeUserId.value = userId
        refreshAll()
    }

    private fun Throwable.isForbidden(): Boolean =
        this is ApiException && statusCode == 403
}
