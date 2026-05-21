package com.example.taskflow.core.network

import com.example.taskflow.core.model.AnalyticsReport
import com.example.taskflow.core.model.AnalyticsSummary
import com.example.taskflow.core.model.AppUser
import com.example.taskflow.core.model.TaskDetails
import com.example.taskflow.core.model.TaskInput
import com.example.taskflow.core.model.TaskItem
import com.example.taskflow.core.model.TaskPriority
import com.example.taskflow.core.model.TaskStatus
import com.example.taskflow.core.model.TaskUserStats
import com.example.taskflow.core.model.UserRole
import com.example.taskflow.core.util.RequestLogger
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId

class TaskFlowApi(
    private val baseUrl: String = BASE_URL
) {
    fun getUsers(activeUserId: Int?): List<AppUser> =
        request("GET", "/api/users", activeUserId = activeUserId).let(::JSONArray).let { users ->
            List(users.length()) { index ->
                users.getJSONObject(index).toAppUser()
            }
        }

    fun addUser(name: String, email: String, role: UserRole, activeUserId: Int?): AppUser =
        request(
            method = "POST",
            path = "/api/users",
            activeUserId = activeUserId,
            body = JSONObject()
                .put("name", name)
                .put("email", email)
                .put("role", role.toApiValue())
        ).let(::JSONObject).toAppUser()

    fun getTasks(activeUserId: Int?): List<TaskDetails> =
        request("GET", "/api/tasks", activeUserId = activeUserId).let(::JSONArray).let { tasks ->
            List(tasks.length()) { index ->
                tasks.getJSONObject(index).toTaskDetails()
            }
        }

    fun upsertTask(taskId: Int?, input: TaskInput, activeUserId: Int?): TaskDetails {
        val payload = JSONObject()
            .put("title", input.title)
            .put("description", input.description)
            .put("status", input.status.toApiValue())
            .put("priority", input.priority.toApiValue())
            .put("dueDate", input.dueDate.toApiValue())
            .put("assignedUserId", input.assignedUserId)

        if (input.reminderDate != null) {
            payload.put("reminderDate", input.reminderDate.toApiValue())
        } else {
            payload.put("reminderDate", JSONObject.NULL)
        }

        val method = if (taskId == null) "POST" else "PUT"
        val path = if (taskId == null) "/api/tasks" else "/api/tasks/$taskId"
        return request(method, path, activeUserId = activeUserId, body = payload)
            .let(::JSONObject)
            .toTaskDetails()
    }

    fun deleteTask(taskId: Int, activeUserId: Int?) {
        request("DELETE", "/api/tasks/$taskId", activeUserId = activeUserId)
    }

    fun sendReminder(taskId: Int, activeUserId: Int?): String =
        request("POST", "/api/tasks/$taskId/remind", activeUserId = activeUserId)
            .let(::JSONObject)
            .getString("message")

    fun getAnalytics(activeUserId: Int?): AnalyticsReport =
        request("GET", "/api/analytics", activeUserId = activeUserId).let(::JSONObject).toAnalyticsReport()

    private fun request(
        method: String,
        path: String,
        activeUserId: Int?,
        body: JSONObject? = null
    ): String {
        val connection = (URL(baseUrl.trimEnd('/') + path).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 10_000
            readTimeout = 10_000
            setRequestProperty("Accept", "application/json")
            setRequestProperty("Content-Type", "application/json")
            activeUserId?.let { setRequestProperty("x-user-id", it.toString()) }
            doInput = true
            doOutput = body != null
        }

        return try {
            if (body != null) {
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(body.toString())
                }
            }

            val statusCode = connection.responseCode
            val stream = if (statusCode in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).readText()
            }.orEmpty()

            RequestLogger.log("HTTP $method", "$path -> $statusCode")
            if (statusCode !in 200..299) {
                val errorMessage = runCatching { JSONObject(response).optString("error") }.getOrNull()
                throw ApiException(
                    statusCode = statusCode,
                    message = errorMessage?.takeIf { it.isNotBlank() } ?: "Request failed with HTTP $statusCode."
                )
            }
            response
        } finally {
            connection.disconnect()
        }
    }

    private fun JSONObject.toAppUser(): AppUser = AppUser(
        id = getInt("id"),
        name = getString("name"),
        email = getString("email"),
        role = getString("role").toUserRole()
    )

    private fun JSONObject.toTaskDetails(): TaskDetails = TaskDetails(
        task = toTaskItem(),
        assignedUser = optJSONObject("assignedUser")?.toAppUser(),
        creator = optJSONObject("creator")?.toAppUser()
    )

    private fun JSONObject.toTaskItem(): TaskItem = TaskItem(
        id = getInt("id"),
        title = getString("title"),
        description = getString("description"),
        status = getString("status").toTaskStatus(),
        priority = getString("priority").toTaskPriority(),
        dueDate = getString("dueDate").toServerDateTime(),
        reminderDate = optNullableString("reminderDate")?.toServerDateTime(),
        assignedUserId = getInt("assignedUserId"),
        createdBy = optInt("createdBy", 1),
        reminderSentAt = optNullableString("reminderSentAt")?.toServerDateTime()
    )

    private fun JSONObject.toAnalyticsReport(): AnalyticsReport {
        val byStatusJson = getJSONObject("byStatus")
        val byPriorityJson = getJSONObject("byPriority")
        val tasksPerUserJson = getJSONArray("tasksPerUser")

        return AnalyticsReport(
            generatedAt = getString("generatedAt").toServerDateTime(),
            summary = getJSONObject("summary").toAnalyticsSummary(),
            byStatus = TaskStatus.entries.associateWith { status ->
                byStatusJson.optInt(status.toApiValue(), 0)
            },
            byPriority = TaskPriority.entries.associateWith { priority ->
                byPriorityJson.optInt(priority.toApiValue(), 0)
            },
            tasksPerUser = List(tasksPerUserJson.length()) { index ->
                tasksPerUserJson.getJSONObject(index).toTaskUserStats()
            },
            scheduledReminders = getInt("scheduledReminders")
        )
    }

    private fun JSONObject.toAnalyticsSummary(): AnalyticsSummary = AnalyticsSummary(
        totalTasks = getInt("totalTasks"),
        completedTasks = getInt("completedTasks"),
        completionRate = getInt("completionRate"),
        overdueTasks = getInt("overdueTasks")
    )

    private fun JSONObject.toTaskUserStats(): TaskUserStats = TaskUserStats(
        userId = getInt("userId"),
        name = getString("name"),
        role = getString("role").toUserRole(),
        activeTasks = getInt("activeTasks"),
        completedTasks = getInt("completedTasks")
    )

    private fun JSONObject.optNullableString(name: String): String? =
        if (isNull(name)) null else optString(name).takeIf { it.isNotBlank() }

    private fun String.toUserRole(): UserRole = when (lowercase()) {
        "manager" -> UserRole.MANAGER
        "member" -> UserRole.MEMBER
        else -> UserRole.VIEWER
    }

    private fun String.toTaskStatus(): TaskStatus = when (lowercase()) {
        "todo" -> TaskStatus.TODO
        "in_progress" -> TaskStatus.IN_PROGRESS
        else -> TaskStatus.DONE
    }

    private fun String.toTaskPriority(): TaskPriority = when (lowercase()) {
        "high" -> TaskPriority.HIGH
        "low" -> TaskPriority.LOW
        else -> TaskPriority.MEDIUM
    }

    private fun UserRole.toApiValue(): String = name.lowercase()

    private fun TaskStatus.toApiValue(): String = when (this) {
        TaskStatus.TODO -> "todo"
        TaskStatus.IN_PROGRESS -> "in_progress"
        TaskStatus.DONE -> "done"
    }

    private fun TaskPriority.toApiValue(): String = name.lowercase()

    private fun LocalDateTime.toApiValue(): String = toString()

    private fun String.toServerDateTime(): LocalDateTime = runCatching {
        OffsetDateTime.parse(this).atZoneSameInstant(ZoneId.systemDefault()).toLocalDateTime()
    }.recoverCatching {
        LocalDateTime.parse(this)
    }.getOrElse {
        throw IllegalStateException("Unsupported datetime format: $this")
    }

    companion object {
        const val BASE_URL = "http://192.168.1.57:3000"
    }
}

class ApiException(
    val statusCode: Int,
    message: String
) : IllegalStateException(message)
