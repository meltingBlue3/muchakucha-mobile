package com.muchakucha.app.ui.screens.main

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.muchakucha.app.ui.navigation.Screen
import com.muchakucha.app.ui.screens.home.HomeScreen
import com.muchakucha.app.ui.screens.calendar.CalendarScreen
import com.muchakucha.app.ui.screens.task.TaskListScreen
import com.muchakucha.app.ui.screens.note.NoteListScreen

sealed class BottomNavItem(
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String
) {
    object Home : BottomNavItem(Screen.Home.route, Icons.Default.Home, "首页")
    object Calendar : BottomNavItem(Screen.Calendar.route, Icons.Default.CalendarToday, "日历")
    object Tasks : BottomNavItem(Screen.Tasks.route, Icons.Default.CheckCircle, "任务")
    object Notes : BottomNavItem(Screen.Notes.route, Icons.Default.Description, "笔记")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onLogout: () -> Unit,
    viewModel: MainViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val uiState by viewModel.uiState.collectAsState()
    
    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Calendar,
        BottomNavItem.Tasks,
        BottomNavItem.Notes
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Muchakucha") },
                actions = {
                    IconButton(onClick = { /* TODO: Open drawer */ }) {
                        Icon(Icons.Default.Menu, contentDescription = "菜单")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                bottomNavItems.forEach { item ->
                    NavigationBarItem(
                        icon = { Icon(item.icon, contentDescription = null) },
                        label = { Text(item.label) },
                        selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(currentGroupId = uiState.currentGroupId)
            }
            composable(Screen.Calendar.route) {
                CalendarScreen(
                    currentGroupId = uiState.currentGroupId,
                    onNavigateToEventDetail = { /* TODO: 导航到事件详情 */ },
                    onNavigateToCreateEvent = { /* TODO: 导航到创建事件 */ }
                )
            }
            composable(Screen.Tasks.route) {
                TaskListScreen(
                    currentGroupId = uiState.currentGroupId,
                    onNavigateToTaskDetail = { /* TODO: 导航到任务详情 */ },
                    onNavigateToCreateTask = { /* TODO: 导航到创建任务 */ }
                )
            }
            composable(Screen.Notes.route) {
                NoteListScreen(
                    currentGroupId = uiState.currentGroupId,
                    onNavigateToNoteDetail = { /* TODO: 导航到笔记详情 */ },
                    onNavigateToCreateNote = { /* TODO: 导航到创建笔记 */ }
                )
            }
        }
    }
}
