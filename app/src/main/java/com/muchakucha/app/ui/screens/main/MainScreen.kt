package com.muchakucha.app.ui.screens.main

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.muchakucha.app.domain.model.Group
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
    onNavigateToEventDetail: (Int, Int) -> Unit = { _, _ -> },
    onNavigateToCreateEvent: (Int) -> Unit = {},
    onNavigateToTaskDetail: (Int, Int) -> Unit = { _, _ -> },
    onNavigateToCreateTask: (Int) -> Unit = {},
    onNavigateToNoteDetail: (Int, Int) -> Unit = { _, _ -> },
    onNavigateToCreateNote: (Int) -> Unit = {},
    onNavigateToGroupList: () -> Unit = {},
    onNavigateToCreateGroup: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToSettings: () -> Unit = {},
    onNavigateToAbout: () -> Unit = {},
    onLogout: () -> Unit = {},
    viewModel: MainViewModel = hiltViewModel()
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val uiState by viewModel.uiState.collectAsState()
    var showMenu by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    
    val bottomNavItems = listOf(
        BottomNavItem.Home,
        BottomNavItem.Calendar,
        BottomNavItem.Tasks,
        BottomNavItem.Notes
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    GroupSelector(
                        currentGroupName = uiState.currentGroupName,
                        onClick = { viewModel.showGroupPicker() }
                    )
                },
                actions = {
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "菜单")
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            // 个人资料
                            DropdownMenuItem(
                                text = { Text("个人资料") },
                                onClick = {
                                    showMenu = false
                                    onNavigateToProfile()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.AccountCircle, contentDescription = null)
                                }
                            )
                            
                            // 设置
                            DropdownMenuItem(
                                text = { Text("设置") },
                                onClick = {
                                    showMenu = false
                                    onNavigateToSettings()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Settings, contentDescription = null)
                                }
                            )
                            
                            // 关于
                            DropdownMenuItem(
                                text = { Text("关于") },
                                onClick = {
                                    showMenu = false
                                    onNavigateToAbout()
                                },
                                leadingIcon = {
                                    Icon(Icons.Default.Info, contentDescription = null)
                                }
                            )
                            
                            Divider()
                            
                            // 退出登录
                            DropdownMenuItem(
                                text = { 
                                    Text(
                                        "退出登录",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                },
                                onClick = {
                                    showMenu = false
                                    showLogoutDialog = true
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.Logout,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            )
                        }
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
        },
        floatingActionButton = {
            when (currentDestination?.route) {
                Screen.Calendar.route -> {
                    FloatingActionButton(onClick = {
                        uiState.currentGroupId?.let { groupId ->
                            onNavigateToCreateEvent(groupId)
                        }
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "创建事件")
                    }
                }
                Screen.Tasks.route -> {
                    FloatingActionButton(onClick = {
                        uiState.currentGroupId?.let { groupId ->
                            onNavigateToCreateTask(groupId)
                        }
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "创建任务")
                    }
                }
                Screen.Notes.route -> {
                    FloatingActionButton(onClick = {
                        uiState.currentGroupId?.let { groupId ->
                            onNavigateToCreateNote(groupId)
                        }
                    }) {
                        Icon(Icons.Default.Add, contentDescription = "创建笔记")
                    }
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
                    onNavigateToEventDetail = { eventId ->
                        uiState.currentGroupId?.let { groupId ->
                            onNavigateToEventDetail(groupId, eventId)
                        }
                    }
                )
            }
            composable(Screen.Tasks.route) {
                TaskListScreen(
                    currentGroupId = uiState.currentGroupId,
                    onNavigateToTaskDetail = { taskId ->
                        uiState.currentGroupId?.let { groupId ->
                            onNavigateToTaskDetail(groupId, taskId)
                        }
                    }
                )
            }
            composable(Screen.Notes.route) {
                NoteListScreen(
                    currentGroupId = uiState.currentGroupId,
                    onNavigateToNoteDetail = { noteId ->
                        uiState.currentGroupId?.let { groupId ->
                            onNavigateToNoteDetail(groupId, noteId)
                        }
                    }
                )
            }
        }
        
        // 群组选择器对话框
        if (uiState.showGroupPicker) {
            GroupPickerDialog(
                groups = uiState.groups,
                currentGroupId = uiState.currentGroupId,
                onGroupSelected = { group ->
                    viewModel.selectGroup(group.id, group.name)
                },
                onCreateGroup = {
                    viewModel.hideGroupPicker()
                    onNavigateToCreateGroup()
                },
                onManageGroups = {
                    viewModel.hideGroupPicker()
                    onNavigateToGroupList()
                },
                onDismiss = { viewModel.hideGroupPicker() }
            )
        }

        // 退出登录确认对话框
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = { Text("确认退出") },
                text = { Text("确定要退出登录吗？") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showLogoutDialog = false
                            viewModel.logout()
                            onLogout()
                        }
                    ) {
                        Text("确定", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showLogoutDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }
    }
}

@Composable
fun GroupSelector(
    currentGroupName: String?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Group,
            contentDescription = null,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = currentGroupName ?: "未选择群组",
            style = MaterialTheme.typography.titleMedium
        )
        Icon(
            imageVector = Icons.Default.ArrowDropDown,
            contentDescription = "选择群组"
        )
    }
}

@Composable
fun GroupPickerDialog(
    groups: List<Group>,
    currentGroupId: Int?,
    onGroupSelected: (Group) -> Unit,
    onCreateGroup: () -> Unit,
    onManageGroups: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("选择群组") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (groups.isEmpty()) {
                    Text(
                        text = "暂无群组，请先创建一个",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    groups.forEach { group ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onGroupSelected(group) }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            RadioButton(
                                selected = group.id == currentGroupId,
                                onClick = { onGroupSelected(group) }
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = group.name,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                if (group.description != null) {
                                    Text(
                                        text = group.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
                
                Divider(modifier = Modifier.padding(vertical = 8.dp))
                
                // 创建群组
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onCreateGroup)
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "创建新群组",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                // 管理群组
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onManageGroups)
                        .padding(vertical = 12.dp, horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "管理群组",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("关闭")
            }
        }
    )
}
