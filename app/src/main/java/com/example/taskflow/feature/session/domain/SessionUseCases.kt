package com.example.taskflow.feature.session.domain

class ObserveActiveUserUseCase(
    private val repository: SessionRepository
) {
    operator fun invoke() = repository.observeActiveUser()
}

class SetActiveUserUseCase(
    private val repository: SessionRepository
) {
    suspend operator fun invoke(userId: Int) = repository.setActiveUser(userId)
}

class RefreshAllDataUseCase(
    private val store: com.example.taskflow.feature.session.data.TaskFlowRemoteStore
) {
    suspend operator fun invoke() = store.refreshAll()
}
