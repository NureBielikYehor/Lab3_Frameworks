package com.example.taskflow.feature.session.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskflow.core.model.AppUser
import com.example.taskflow.core.model.Permission
import com.example.taskflow.core.permissions.RolePermissions
import com.example.taskflow.feature.session.domain.ObserveActiveUserUseCase
import com.example.taskflow.feature.session.domain.SetActiveUserUseCase
import com.example.taskflow.feature.users.domain.ObserveUsersUseCase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class SessionUiState(
    val activeUser: AppUser? = null,
    val users: List<AppUser> = emptyList(),
    val permissions: Set<Permission> = emptySet()
)

class SessionViewModel(
    observeActiveUser: ObserveActiveUserUseCase,
    observeUsers: ObserveUsersUseCase,
    private val setActiveUser: SetActiveUserUseCase
) : ViewModel() {
    val uiState: StateFlow<SessionUiState> = combine(
        observeActiveUser(),
        observeUsers()
    ) { activeUser, users ->
        SessionUiState(
            activeUser = activeUser,
            users = users,
            permissions = activeUser?.let { RolePermissions.forRole(it.role) }.orEmpty()
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SessionUiState())

    fun onUserSelected(userId: Int) {
        viewModelScope.launch {
            runCatching { setActiveUser(userId) }
        }
    }
}
