package com.example.edusync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.edusync.data.ScheduleStatus
import com.example.edusync.data.Teacher
import com.example.edusync.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherManagementScreen(
    onNavigateBack: (() -> Unit)? = null,
    onTeacherClick: (Int) -> Unit,
    viewModel: TeacherViewModel = hiltViewModel()
) {
    val teachers by viewModel.teachers.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var teacherToDelete by remember { mutableStateOf<Teacher?>(null) }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = { Text("Lecturers", fontWeight = FontWeight.Bold, color = TextDark) },
                navigationIcon = { if (onNavigateBack != null) IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextDark) } },
                actions = { IconButton(onClick = { showAddDialog = true }) { Icon(Icons.Default.PersonAdd, "Add", tint = PrimaryBlue) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)
            )
        }
    ) { padding ->
        if (teachers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.People, null, modifier = Modifier.size(56.dp), tint = TextLight)
                    Spacer(Modifier.height(12.dp))
                    Text("No lecturers added yet.", color = TextLight)
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2), modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(teachers) { teacher -> TeacherGridCard(teacher, onClick = { onTeacherClick(teacher.id) }, onDelete = { teacherToDelete = teacher }) }
            }
        }

        if (showAddDialog) { AddTeacherDialog(onDismiss = { showAddDialog = false }, onConfirm = { name, surname -> viewModel.addTeacher(name, surname); showAddDialog = false }) }

        teacherToDelete?.let { teacher ->
            AlertDialog(
                onDismissRequest = { teacherToDelete = null }, containerColor = SurfaceLight, shape = RoundedCornerShape(16.dp),
                title = { Text("Remove Lecturer", fontWeight = FontWeight.Bold, color = TextDark) },
                text = { Text("${teacher.name} ${teacher.surname} will be removed. Are you sure?", color = TextLight) },
                confirmButton = { TextButton(onClick = { viewModel.deleteTeacher(teacher); teacherToDelete = null }, colors = ButtonDefaults.textButtonColors(contentColor = ErrorRed)) { Text("REMOVE") } },
                dismissButton = { TextButton(onClick = { teacherToDelete = null }) { Text("CANCEL", color = TextLight) } }
            )
        }
    }
}

@Composable
fun TeacherGridCard(teacher: Teacher, onClick: () -> Unit, onDelete: () -> Unit) {
    val statusColor = when (teacher.scheduleStatus) { ScheduleStatus.PENDING -> WarningOrange; ScheduleStatus.APPROVED -> SuccessGreen; ScheduleStatus.REJECTED -> ErrorRed; ScheduleStatus.ADMIN_PROPOSAL -> AccentPurple }
    val statusText = when (teacher.scheduleStatus) { ScheduleStatus.PENDING -> "Pending"; ScheduleStatus.APPROVED -> "Approved"; ScheduleStatus.REJECTED -> "Revision"; ScheduleStatus.ADMIN_PROPOSAL -> "Proposed" }

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = SurfaceLight), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) { Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusColor)) }
            Spacer(Modifier.height(4.dp))
            Box(modifier = Modifier.size(56.dp).clip(CircleShape).background(Brush.linearGradient(listOf(PrimaryBlue, Color(0xFF00897B)))), contentAlignment = Alignment.Center) {
                Text("${teacher.name.firstOrNull() ?: ""}${teacher.surname.firstOrNull() ?: ""}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
            }
            Spacer(Modifier.height(10.dp))
            Text("${teacher.name} ${teacher.surname}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark, textAlign = TextAlign.Center, maxLines = 1)
            Text(teacher.title, fontSize = 11.sp, color = TextLight, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(statusColor.copy(alpha = 0.08f)).padding(horizontal = 10.dp, vertical = 3.dp)) { Text(statusText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = statusColor) }
            Spacer(Modifier.height(8.dp))
            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.Delete, "Remove", tint = ErrorRed.copy(alpha = 0.4f), modifier = Modifier.size(16.dp)) }
        }
    }
}

@Composable
fun AddTeacherDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }; var surname by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss, containerColor = SurfaceLight, shape = RoundedCornerShape(16.dp),
        title = { Text("Add New Lecturer", fontWeight = FontWeight.Bold, color = TextDark) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("First Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, focusedLabelColor = PrimaryBlue))
                OutlinedTextField(value = surname, onValueChange = { surname = it }, label = { Text("Last Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, focusedLabelColor = PrimaryBlue))
            }
        },
        confirmButton = { Button(onClick = { if (name.isNotBlank() && surname.isNotBlank()) onConfirm(name, surname) }, enabled = name.isNotBlank() && surname.isNotBlank(), shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextLight) } }
    )
}
