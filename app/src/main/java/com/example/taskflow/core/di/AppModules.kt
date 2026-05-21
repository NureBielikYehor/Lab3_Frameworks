package com.example.taskflow.core.di

import com.example.taskflow.core.network.TaskFlowApi
import com.example.taskflow.feature.analytics.data.AnalyticsRepositoryImpl
import com.example.taskflow.feature.analytics.domain.AnalyticsRepository
import com.example.taskflow.feature.analytics.domain.ObserveAnalyticsUseCase
import com.example.taskflow.feature.analytics.presentation.AnalyticsViewModel
import com.example.taskflow.feature.dashboard.presentation.DashboardViewModel
import com.example.taskflow.feature.session.data.SessionRepositoryImpl
import com.example.taskflow.feature.session.data.TaskFlowRemoteStore
import com.example.taskflow.feature.session.domain.ObserveActiveUserUseCase
import com.example.taskflow.feature.session.domain.RefreshAllDataUseCase
import com.example.taskflow.feature.session.domain.SessionRepository
import com.example.taskflow.feature.session.domain.SetActiveUserUseCase
import com.example.taskflow.feature.session.presentation.SessionViewModel
import com.example.taskflow.feature.tasks.data.TaskRepositoryImpl
import com.example.taskflow.feature.tasks.domain.DeleteTaskUseCase
import com.example.taskflow.feature.tasks.domain.ObserveTaskUseCase
import com.example.taskflow.feature.tasks.domain.ObserveTasksUseCase
import com.example.taskflow.feature.tasks.domain.SendReminderUseCase
import com.example.taskflow.feature.tasks.domain.TaskRepository
import com.example.taskflow.feature.tasks.domain.UpsertTaskUseCase
import com.example.taskflow.feature.tasks.presentation.TaskDetailsViewModel
import com.example.taskflow.feature.tasks.presentation.TasksViewModel
import com.example.taskflow.feature.users.data.UserRepositoryImpl
import com.example.taskflow.feature.users.domain.AddUserUseCase
import com.example.taskflow.feature.users.domain.ObserveUsersUseCase
import com.example.taskflow.feature.users.domain.UserRepository
import com.example.taskflow.feature.users.presentation.UsersViewModel
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val sessionModule = module {
    single { TaskFlowApi() }
    single { TaskFlowRemoteStore(get()) }
    single<SessionRepository> { SessionRepositoryImpl(get()) }
    factory { ObserveActiveUserUseCase(get()) }
    factory { RefreshAllDataUseCase(get()) }
    factory { SetActiveUserUseCase(get()) }
    viewModel { SessionViewModel(get(), get(), get()) }
}

val usersModule = module {
    single<UserRepository> { UserRepositoryImpl(get()) }
    factory { ObserveUsersUseCase(get()) }
    factory { AddUserUseCase(get()) }
    viewModel { UsersViewModel(get(), get(), get()) }
}

val tasksModule = module {
    single<TaskRepository> { TaskRepositoryImpl(get()) }
    factory { ObserveTasksUseCase(get()) }
    factory { ObserveTaskUseCase(get()) }
    factory { UpsertTaskUseCase(get()) }
    factory { DeleteTaskUseCase(get()) }
    factory { SendReminderUseCase(get()) }
    viewModel { TasksViewModel(get(), get(), get(), get(), get(), get(), get()) }
    viewModel { parameters -> TaskDetailsViewModel(parameters.get(), get(), get(), get(), get()) }
    viewModel { DashboardViewModel(get(), get(), get()) }
}

val analyticsModule = module {
    single<AnalyticsRepository> { AnalyticsRepositoryImpl(get()) }
    factory { ObserveAnalyticsUseCase(get()) }
    viewModel { AnalyticsViewModel(get(), get()) }
}
