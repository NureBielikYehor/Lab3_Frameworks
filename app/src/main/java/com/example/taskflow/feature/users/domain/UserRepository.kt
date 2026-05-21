package com.example.taskflow.feature.users.domain

import com.example.taskflow.core.model.AppUser
import com.example.taskflow.core.model.UserRole
import kotlinx.coroutines.flow.Flow

interface UserRepository {
    fun observeUsers(): Flow<List<AppUser>>
    suspend fun addUser(name: String, email: String, role: UserRole)
}
