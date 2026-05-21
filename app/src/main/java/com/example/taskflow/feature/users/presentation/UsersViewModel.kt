package com.example.taskflow.feature.users.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.taskflow.core.model.AppUser
import com.example.taskflow.core.model.UserRole
import com.example.taskflow.feature.session.domain.RefreshAllDataUseCase
import com.example.taskflow.feature.users.domain.AddUserUseCase
import com.example.taskflow.feature.users.domain.ObserveUsersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UserFormState(
    val name: String = "",
    val email: String = "",
    val role: UserRole = UserRole.MEMBER
)

data class UsersUiState(
    val users: List<AppUser> = emptyList(),
    val form: UserFormState = UserFormState(),
    val isRefreshing: Boolean = false,
    val message: String? = null
)

class UsersViewModel(
    observeUsers: ObserveUsersUseCase,
    private val refreshAllData: RefreshAllDataUseCase,
    private val addUser: AddUserUseCase
) : ViewModel() {
    private val formState = MutableStateFlow(UserFormState())
    private val message = MutableStateFlow<String?>(null)
    private val isRefreshing = MutableStateFlow(false)

    val uiState: StateFlow<UsersUiState> = combine(
        observeUsers(),
        formState,
        isRefreshing,
        message
    ) { users, form, refreshing, message ->
        UsersUiState(users = users, form = form, isRefreshing = refreshing, message = message)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UsersUiState())

    fun updateName(value: String) = formState.update { it.copy(name = value) }
    fun updateEmail(value: String) = formState.update { it.copy(email = value) }
    fun updateRole(value: UserRole) = formState.update { it.copy(role = value) }
    fun clearMessage() { message.value = null }

    fun refresh() {
        viewModelScope.launch {
            isRefreshing.value = true
            runCatching { refreshAllData() }
                .onFailure { message.value = it.message ?: "Refresh failed." }
            isRefreshing.value = false
        }
    }

    fun addUser() {
        val form = formState.value
        if (form.name.isBlank() || form.email.isBlank()) {
            message.value = "Name and email are required."
            return
        }
        viewModelScope.launch {
            addUser(form.name, form.email, form.role)
            message.value = "User added."
            formState.value = UserFormState()
        }
    }
}
