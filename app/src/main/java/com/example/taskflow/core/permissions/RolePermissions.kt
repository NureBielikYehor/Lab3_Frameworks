package com.example.taskflow.core.permissions

import com.example.taskflow.core.model.Permission
import com.example.taskflow.core.model.UserRole

object RolePermissions {
    fun forRole(role: UserRole): Set<Permission> = when (role) {
        UserRole.MANAGER -> setOf(
            Permission.TASKS_READ,
            Permission.TASKS_CREATE,
            Permission.TASKS_UPDATE,
            Permission.TASKS_DELETE,
            Permission.USERS_READ,
            Permission.USERS_CREATE,
            Permission.REPORTS_READ,
            Permission.REPORTS_GENERATE,
            Permission.REMINDERS_SEND
        )
        UserRole.MEMBER -> setOf(
            Permission.TASKS_READ,
            Permission.TASKS_CREATE,
            Permission.TASKS_UPDATE,
            Permission.USERS_READ,
            Permission.REPORTS_READ,
            Permission.REMINDERS_SEND
        )
        UserRole.VIEWER -> setOf(Permission.TASKS_READ)
    }
}
