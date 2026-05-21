package com.example.taskflow.feature.session.data

import com.example.taskflow.core.model.AppUser
import com.example.taskflow.core.util.RequestLogger
import com.example.taskflow.feature.session.domain.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

class SessionRepositoryImpl(
    private val store: TaskFlowRemoteStore
) : SessionRepository {
    override fun observeActiveUser(): Flow<AppUser?> {
        RequestLogger.log("SessionRepository.observeActiveUser")
        return combine(store.users, store.activeUserId) { users, activeUserId ->
            users.firstOrNull { it.id == activeUserId }
        }
    }

    override suspend fun setActiveUser(userId: Int) {
        RequestLogger.log("SessionRepository.setActiveUser", "userId=$userId")
        store.setActiveUser(userId)
    }
}
