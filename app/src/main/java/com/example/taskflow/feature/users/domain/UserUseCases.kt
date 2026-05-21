package com.example.taskflow.feature.users.domain

import com.example.taskflow.core.model.UserRole

class ObserveUsersUseCase(
    private val repository: UserRepository
) {
    operator fun invoke() = repository.observeUsers()
}

class AddUserUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(name: String, email: String, role: UserRole) =
        repository.addUser(name, email, role)
}
