package com.muchakucha.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.muchakucha.app.ui.screens.auth.login.LoginScreen
import com.muchakucha.app.ui.screens.auth.register.RegisterScreen
import com.muchakucha.app.ui.screens.main.MainScreen
import com.muchakucha.app.ui.screens.splash.SplashScreen
import com.muchakucha.app.ui.screens.splash.SplashViewModel
import com.muchakucha.app.ui.screens.calendar.CreateEditEventScreen
import com.muchakucha.app.ui.screens.calendar.EventDetailScreen
import com.muchakucha.app.ui.screens.task.CreateEditTaskScreen
import com.muchakucha.app.ui.screens.task.TaskDetailScreen
import com.muchakucha.app.ui.screens.note.CreateNoteScreen
import com.muchakucha.app.ui.screens.note.NoteDetailScreen
import com.muchakucha.app.ui.screens.settings.SettingsScreen
import com.muchakucha.app.ui.screens.profile.ProfileScreen
import com.muchakucha.app.ui.screens.about.AboutScreen
import com.muchakucha.app.ui.screens.main.MainViewModel

@Composable
fun MuchakuchaNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        // Splash Screen
        composable(Screen.Splash.route) {
            val viewModel: SplashViewModel = hiltViewModel()
            val isLoggedIn by viewModel.isLoggedIn.collectAsState()

            LaunchedEffect(isLoggedIn) {
                when (isLoggedIn) {
                    true -> navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                    false -> navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                    null -> { /* Still checking */ }
                }
            }

            SplashScreen()
        }

        // Auth Screens
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onLoginSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    navController.navigate(Screen.Main.route) {
                        popUpTo(Screen.Register.route) { inclusive = true }
                    }
                }
            )
        }

        // Main App (with nested navigation)
        composable(Screen.Main.route) {
            MainScreen(
                onNavigateToEventDetail = { groupId, eventId ->
                    navController.navigate(Screen.EventDetail.createRoute(groupId, eventId))
                },
                onNavigateToCreateEvent = { groupId ->
                    navController.navigate(Screen.CreateEvent.createRoute(groupId))
                },
                onNavigateToTaskDetail = { groupId, taskId ->
                    navController.navigate(Screen.TaskDetail.createRoute(groupId, taskId))
                },
                onNavigateToCreateTask = { groupId ->
                    navController.navigate(Screen.CreateTask.createRoute(groupId))
                },
                onNavigateToNoteDetail = { groupId, noteId ->
                    navController.navigate(Screen.NoteDetail.createRoute(groupId, noteId))
                },
                onNavigateToCreateNote = { groupId ->
                    navController.navigate(Screen.CreateNote.createRoute(groupId))
                },
                onNavigateToGroupList = {
                    navController.navigate(Screen.GroupList.route)
                },
                onNavigateToCreateGroup = {
                    navController.navigate(Screen.CreateGroup.route)
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.Profile.route)
                },
                onNavigateToSettings = {
                    navController.navigate(Screen.Settings.route)
                },
                onNavigateToAbout = {
                    navController.navigate(Screen.About.route)
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = false }
                    }
                }
            )
        }
        
        // Group Management Screens
        composable(Screen.GroupList.route) {
            com.muchakucha.app.ui.screens.group.GroupListScreen(
                onNavigateToCreateGroup = {
                    navController.navigate(Screen.CreateGroup.route)
                },
                onNavigateToGroupDetail = { groupId ->
                    navController.navigate(Screen.GroupDetail.createRoute(groupId))
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        
        composable(Screen.CreateGroup.route) {
            com.muchakucha.app.ui.screens.group.CreateGroupScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onGroupCreated = { _ ->
                    navController.popBackStack()
                }
            )
        }
        
        composable(
            route = Screen.GroupDetail.route,
            arguments = listOf(navArgument("groupId") { type = NavType.IntType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getInt("groupId") ?: return@composable
            com.muchakucha.app.ui.screens.group.GroupDetailScreen(
                groupId = groupId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToMembers = {
                    navController.navigate(Screen.MemberManagement.createRoute(groupId))
                },
                onNavigateToEdit = {
                    navController.navigate(Screen.EditGroup.createRoute(groupId))
                }
            )
        }

        composable(
            route = Screen.EditGroup.route,
            arguments = listOf(navArgument("groupId") { type = NavType.IntType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getInt("groupId") ?: return@composable
            com.muchakucha.app.ui.screens.group.EditGroupScreen(
                groupId = groupId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.MemberManagement.route,
            arguments = listOf(navArgument("groupId") { type = NavType.IntType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getInt("groupId") ?: return@composable
            com.muchakucha.app.ui.screens.group.MemberManagementScreen(
                groupId = groupId,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Event Screens
        composable(
            route = Screen.EventDetail.route,
            arguments = listOf(
                navArgument("groupId") { type = NavType.IntType },
                navArgument("eventId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getInt("groupId") ?: return@composable
            val eventId = backStackEntry.arguments?.getInt("eventId") ?: return@composable
            EventDetailScreen(
                eventId = eventId,
                groupId = groupId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { navController.navigate(Screen.EditEvent.createRoute(groupId, eventId)) }
            )
        }

        composable(
            route = Screen.CreateEvent.route,
            arguments = listOf(navArgument("groupId") { type = NavType.IntType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getInt("groupId") ?: return@composable
            CreateEditEventScreen(
                eventId = null,
                groupId = groupId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditEvent.route,
            arguments = listOf(
                navArgument("groupId") { type = NavType.IntType },
                navArgument("eventId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getInt("groupId") ?: return@composable
            val eventId = backStackEntry.arguments?.getInt("eventId") ?: return@composable
            CreateEditEventScreen(
                eventId = eventId,
                groupId = groupId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Task Screens
        composable(
            route = Screen.TaskDetail.route,
            arguments = listOf(
                navArgument("groupId") { type = NavType.IntType },
                navArgument("taskId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getInt("groupId") ?: return@composable
            val taskId = backStackEntry.arguments?.getInt("taskId") ?: return@composable
            TaskDetailScreen(
                taskId = taskId,
                groupId = groupId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEdit = { navController.navigate(Screen.EditTask.createRoute(groupId, taskId)) }
            )
        }

        composable(
            route = Screen.CreateTask.route,
            arguments = listOf(navArgument("groupId") { type = NavType.IntType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getInt("groupId") ?: return@composable
            CreateEditTaskScreen(
                taskId = null,
                groupId = groupId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditTask.route,
            arguments = listOf(
                navArgument("groupId") { type = NavType.IntType },
                navArgument("taskId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getInt("groupId") ?: return@composable
            val taskId = backStackEntry.arguments?.getInt("taskId") ?: return@composable
            CreateEditTaskScreen(
                taskId = taskId,
                groupId = groupId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Note Screens
        composable(
            route = Screen.NoteDetail.route,
            arguments = listOf(
                navArgument("groupId") { type = NavType.IntType },
                navArgument("noteId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getInt("groupId") ?: return@composable
            val noteId = backStackEntry.arguments?.getInt("noteId") ?: return@composable
            NoteDetailScreen(
                noteId = noteId,
                groupId = groupId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.CreateNote.route,
            arguments = listOf(navArgument("groupId") { type = NavType.IntType })
        ) { backStackEntry ->
            val groupId = backStackEntry.arguments?.getInt("groupId") ?: return@composable
            CreateNoteScreen(
                groupId = groupId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        // Note: Edit note functionality not yet implemented
        // composable(
        //     route = Screen.EditNote.route,
        //     arguments = listOf(
        //         navArgument("groupId") { type = NavType.IntType },
        //         navArgument("noteId") { type = NavType.IntType }
        //     )
        // ) { backStackEntry ->
        //     val groupId = backStackEntry.arguments?.getInt("groupId") ?: return@composable
        //     val noteId = backStackEntry.arguments?.getInt("noteId") ?: return@composable
        //     // TODO: Implement EditNoteScreen
        // }

        // Profile Screen
        composable(Screen.Profile.route) {
            ProfileScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Settings Screen
        composable(Screen.Settings.route) {
            SettingsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Splash.route) { inclusive = false }
                    }
                }
            )
        }

        // About Screen
        composable(Screen.About.route) {
            AboutScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

