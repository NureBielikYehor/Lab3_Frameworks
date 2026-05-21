package com.example.taskflow.feature.users.data

import com.example.taskflow.core.model.AppUser
import com.example.taskflow.core.model.UserRole
import com.example.taskflow.core.util.RequestLogger
import com.example.taskflow.feature.session.data.TaskFlowRemoteStore
import com.example.taskflow.feature.users.domain.UserRepository
import kotlinx.coroutines.flow.Flow

class UserRepositoryImpl(
    private val store: TaskFlowRemoteStore
) : UserRepository {
    override fun observeUsers(): Flow<List<AppUser>> {
        RequestLogger.log("UserRepository.observeUsers")
        return store.users
    }

    override suspend fun addUser(name: String, email: String, role: UserRole) {
        RequestLogger.log("UserRepository.addUser", "name=$name, email=$email, role=$role")
        store.addUser(name, email, role)
    }
}
