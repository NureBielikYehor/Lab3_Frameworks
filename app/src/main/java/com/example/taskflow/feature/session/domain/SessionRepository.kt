package com.example.taskflow.feature.session.domain

import com.example.taskflow.core.model.AppUser
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun observeActiveUser(): Flow<AppUser?>
    suspend fun setActiveUser(userId: Int)
}
