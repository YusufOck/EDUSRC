package com.example.edusync.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Login : Screen("login", "Login", Icons.Default.Login)
    object ActivateAccount : Screen("activate_account", "Activate Account", Icons.Default.HowToReg)
    
    // Admin Screens
    object AdminDashboard : Screen("admin_dashboard", "Dashboard", Icons.Default.Dashboard)
    object TeacherManagement : Screen("teacher_management", "Lecturers", Icons.Default.People)
    object VerificationCodes : Screen("verification_codes", "Access Codes", Icons.Default.Key)
    object ExcelImport : Screen("excel_import", "Import Data", Icons.Default.FileUpload)
    object AdminMessages : Screen("admin_messages", "Messages", Icons.Default.Chat)
    object Classrooms : Screen("classrooms", "Classrooms", Icons.Default.MeetingRoom)
    object Assignments : Screen("assignments", "Assignments", Icons.Default.Assignment)
    object GlobalSchedule : Screen("global_schedule", "Schedule", Icons.Default.DateRange)
    
    // Teacher Screens
    object TeacherSchedule : Screen("teacher_schedule/{teacherId}", "Schedule", Icons.Default.CalendarMonth) {
        fun createRoute(teacherId: Int) = "teacher_schedule/$teacherId"
    }
    object TeacherMessages : Screen("teacher_messages", "Messages", Icons.Default.Chat)
    object TeacherSettings : Screen("teacher_settings", "Settings", Icons.Default.Settings)

    // Common
    object ChatDetail : Screen("chat_detail/{targetUserId}", "Chat", Icons.Default.Chat) {
        fun createRoute(targetUserId: String) = "chat_detail/$targetUserId"
    }
}

val adminBottomNavItems = listOf(
    Screen.AdminDashboard,
    Screen.TeacherManagement,
    Screen.GlobalSchedule,
    Screen.AdminMessages
)

val teacherBottomNavItems = listOf(
    Screen.TeacherSchedule,
    Screen.TeacherMessages,
    Screen.TeacherSettings
)
