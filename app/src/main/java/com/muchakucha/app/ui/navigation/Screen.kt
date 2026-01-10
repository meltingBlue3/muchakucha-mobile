package com.muchakucha.app.ui.navigation

sealed class Screen(val route: String) {
    // Root Screens
    object Splash : Screen("splash")
    object Login : Screen("login")
    object Register : Screen("register")
    object Main : Screen("main")
    
    // Main Tab Screens (nested in Main)
    object Home : Screen("home")
    object Calendar : Screen("calendar")
    object Tasks : Screen("tasks")
    object Notes : Screen("notes")
    
    // Group Screens
    object GroupList : Screen("group_list")
    object GroupDetail : Screen("group_detail/{groupId}") {
        fun createRoute(groupId: Int) = "group_detail/$groupId"
    }
    object CreateGroup : Screen("create_group")
    object EditGroup : Screen("edit_group/{groupId}") {
        fun createRoute(groupId: Int) = "edit_group/$groupId"
    }
    object MemberManagement : Screen("member_management/{groupId}") {
        fun createRoute(groupId: Int) = "member_management/$groupId"
    }
    
    // Event Screens
    object EventDetail : Screen("event_detail/{groupId}/{eventId}") {
        fun createRoute(groupId: Int, eventId: Int) = "event_detail/$groupId/$eventId"
    }
    object CreateEvent : Screen("create_event/{groupId}") {
        fun createRoute(groupId: Int) = "create_event/$groupId"
    }
    object EditEvent : Screen("edit_event/{groupId}/{eventId}") {
        fun createRoute(groupId: Int, eventId: Int) = "edit_event/$groupId/$eventId"
    }
    
    // Task Screens
    object TaskDetail : Screen("task_detail/{groupId}/{taskId}") {
        fun createRoute(groupId: Int, taskId: Int) = "task_detail/$groupId/$taskId"
    }
    object CreateTask : Screen("create_task/{groupId}") {
        fun createRoute(groupId: Int) = "create_task/$groupId"
    }
    object EditTask : Screen("edit_task/{groupId}/{taskId}") {
        fun createRoute(groupId: Int, taskId: Int) = "edit_task/$groupId/$taskId"
    }
    
    // Note Screens
    object NoteDetail : Screen("note_detail/{groupId}/{noteId}") {
        fun createRoute(groupId: Int, noteId: Int) = "note_detail/$groupId/$noteId"
    }
    object CreateNote : Screen("create_note/{groupId}") {
        fun createRoute(groupId: Int) = "create_note/$groupId"
    }
    object EditNote : Screen("edit_note/{groupId}/{noteId}") {
        fun createRoute(groupId: Int, noteId: Int) = "edit_note/$groupId/$noteId"
    }
    
    // Label Screens
    object LabelManagement : Screen("label_management")
    
    // Settings
    object Settings : Screen("settings")
    object Profile : Screen("profile")
    object About : Screen("about")
}

