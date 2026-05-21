package com.example.taskflow.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.taskflow.core.model.Permission
import com.example.taskflow.feature.session.presentation.SessionUiState
import com.example.taskflow.feature.analytics.presentation.AnalyticsRoute
import com.example.taskflow.feature.dashboard.presentation.DashboardRoute
import com.example.taskflow.feature.session.presentation.SessionViewModel
import com.example.taskflow.feature.tasks.presentation.TaskDetailsRoute
import com.example.taskflow.feature.tasks.presentation.TasksRoute
import com.example.taskflow.feature.users.presentation.UsersRoute
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskFlowApp() {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val sessionViewModel: SessionViewModel = koinViewModel()
    val sessionState by sessionViewModel.uiState.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val topLevelDestinations = listOf(
        TaskFlowDestination.Dashboard,
        TaskFlowDestination.Tasks,
        TaskFlowDestination.Users,
        TaskFlowDestination.Analytics
    )
    val visibleDestinations = topLevelDestinations.filter { destination ->
        sessionState.canAccess(destination)
    }
    val currentTopLevel = topLevelDestinations.firstOrNull { destination ->
        currentDestination?.hierarchy?.any { it.route == destination.route } == true
    }
    val currentTitle = currentTopLevel?.label ?: TaskFlowDestination.TaskDetails.label

    LaunchedEffect(currentDestination?.route, sessionState.permissions) {
        val route = currentDestination?.route ?: return@LaunchedEffect
        val destination = topLevelDestinations.firstOrNull { it.route == route }
        if (destination != null && !sessionState.canAccess(destination)) {
            navController.navigate(TaskFlowDestination.Dashboard.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    inclusive = false
                }
                launchSingleTop = true
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(currentTitle) },
                navigationIcon = {
                    if (currentTopLevel == null) {
                        IconButton(onClick = navController::popBackStack) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                        }
                    }
                },
                actions = {
                    SessionMenu(
                        sessionState = sessionState,
                        onUserSelected = sessionViewModel::onUserSelected
                    )
                }
            )
        },
        bottomBar = {
            NavigationBar {
                visibleDestinations.forEach { destination ->
                    val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(destination.icon, contentDescription = destination.label) },
                        label = { Text(destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = TaskFlowDestination.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(TaskFlowDestination.Dashboard.route) {
                DashboardRoute(
                    onOpenTask = { taskId -> navController.navigate(TaskFlowDestination.taskDetails(taskId)) }
                )
            }
            composable(TaskFlowDestination.Tasks.route) {
                TasksRoute(
                    sessionState = sessionState,
                    onOpenTask = { taskId -> navController.navigate(TaskFlowDestination.taskDetails(taskId)) }
                )
            }
            composable(
                route = TaskFlowDestination.TaskDetails.route,
                arguments = listOf(navArgument("taskId") {
                    type = NavType.IntType
                    defaultValue = -1
                })
            ) { backStackEntry ->
                val taskId = backStackEntry.arguments?.getInt("taskId") ?: -1
                TaskDetailsRoute(
                    taskId = taskId,
                    sessionState = sessionState,
                    onBack = navController::popBackStack
                )
            }
            composable(TaskFlowDestination.Users.route) {
                UsersRoute(
                    sessionState = sessionState
                )
            }
            composable(TaskFlowDestination.Analytics.route) {
                AnalyticsRoute()
            }
        }
    }
}

private fun SessionUiState.canAccess(destination: TaskFlowDestination): Boolean = when (destination) {
    TaskFlowDestination.Analytics -> permissions.contains(Permission.REPORTS_READ)
    TaskFlowDestination.Users -> permissions.contains(Permission.USERS_READ)
    else -> true
}

@Composable
private fun SessionMenu(
    sessionState: SessionUiState,
    onUserSelected: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { expanded = true }) {
            Icon(Icons.Outlined.AccountCircle, contentDescription = "Switch user")
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            sessionState.users.forEach { user ->
                DropdownMenuItem(
                    text = { Text("${user.name} (${user.role.name.lowercase()})") },
                    onClick = {
                        expanded = false
                        onUserSelected(user.id)
                    }
                )
            }
        }
    }
}
