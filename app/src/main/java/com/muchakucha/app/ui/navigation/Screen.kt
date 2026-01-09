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
    object EventDetail : Screen("event_detail/{eventId}") {
        fun createRoute(eventId: Int) = "event_detail/$eventId"
    }
    object CreateEvent : Screen("create_event")
    object EditEvent : Screen("edit_event/{eventId}") {
        fun createRoute(eventId: Int) = "edit_event/$eventId"
    }
    
    // Task Screens
    object TaskDetail : Screen("task_detail/{taskId}") {
        fun createRoute(taskId: Int) = "task_detail/$taskId"
    }
    object CreateTask : Screen("create_task")
    object EditTask : Screen("edit_task/{taskId}") {
        fun createRoute(taskId: Int) = "edit_task/$taskId"
    }
    
    // Note Screens
    object NoteDetail : Screen("note_detail/{noteId}") {
        fun createRoute(noteId: Int) = "note_detail/$noteId"
    }
    object CreateNote : Screen("create_note")
    object EditNote : Screen("edit_note/{noteId}") {
        fun createRoute(noteId: Int) = "edit_note/$noteId"
    }
    
    // Label Screens
    object LabelManagement : Screen("label_management")
    
    // Settings
    object Settings : Screen("settings")
}

