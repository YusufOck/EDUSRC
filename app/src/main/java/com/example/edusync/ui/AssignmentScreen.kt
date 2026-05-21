package com.example.edusync.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.edusync.data.Classroom
import com.example.edusync.data.Course
import com.example.edusync.data.Teacher
import com.example.edusync.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentScreen(
    onNavigateBack: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val scheduleEntries by viewModel.scheduleEntries.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val courses by viewModel.allCourses.collectAsState()
    val classrooms by viewModel.classrooms.collectAsState()
    val error by viewModel.assignmentError.collectAsState()
    val success by viewModel.assignmentSuccess.collectAsState()
    val isAssigning by viewModel.isAssigning.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<String?>(null) }

    val dayShorts = listOf("Pzt", "Sal", "Çar", "Per", "Cum")
    val days = listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma")
    val timeSlots = listOf("08:30 - 09:20", "09:30 - 10:20", "10:30 - 11:20", "11:30 - 12:20", "13:30 - 14:20", "14:30 - 15:20", "15:30 - 16:20", "16:30 - 17:20")

    LaunchedEffect(success) { if (success) { showAddDialog = false; viewModel.clearAssignmentSuccess() } }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(title = { Text("Ders Atamaları", fontWeight = FontWeight.Bold, color = TextDark) },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = TextDark) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight))
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.clearAssignmentError(); showAddDialog = true }, shape = RoundedCornerShape(14.dp), containerColor = PrimaryBlue, contentColor = Color.White) { Icon(Icons.Default.Add, "Atama Yap") }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            // Inline sayı
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Toplam", color = TextLight, fontSize = 14.sp); Spacer(Modifier.width(8.dp))
                Text("${scheduleEntries.size}", fontWeight = FontWeight.Black, fontSize = 24.sp, color = SuccessGreen)
                Text(" ders atandı", color = TextLight, fontSize = 14.sp)
            }
            HorizontalDivider(color = CardBorder, modifier = Modifier.padding(horizontal = 20.dp))

            if (scheduleEntries.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.Assignment, null, tint = TextLight, modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(16.dp)); Text("Henüz atama yapılmamış", color = TextLight)
                    }
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), contentPadding = PaddingValues(top = 8.dp, bottom = 80.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(items = scheduleEntries, key = { it.id }) { entry ->
                        val teacher = teachers.find { it.id == entry.teacherId }
                        Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(SurfaceLight).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            // Sol: gün/saat bilgisi — düz renk kutu
                            Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(10.dp)).background(LightBlue), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(dayShorts.getOrElse(entry.day) { "?" }, fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PrimaryBlue)
                                    Text(timeSlots.getOrElse(entry.timeSlot) { "?" }.substringBefore(" -"), fontSize = 9.sp, color = PrimaryBlue.copy(alpha = 0.7f))
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${entry.courseCode} — ${entry.courseName}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                teacher?.let { Text("${it.title} ${it.name} ${it.surname}", fontSize = 12.sp, color = TextLight) }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.MeetingRoom, null, tint = PrimaryBlue, modifier = Modifier.size(12.dp)); Spacer(Modifier.width(4.dp))
                                    Text(entry.classroomId, fontSize = 12.sp, color = PrimaryBlue, fontWeight = FontWeight.Medium)
                                }
                            }
                            IconButton(onClick = { showDeleteDialog = entry.id }) { Icon(Icons.Default.Delete, "Sil", tint = ErrorRed.copy(alpha = 0.5f)) }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AssignmentDialog(teachers, courses, classrooms, days, timeSlots, error, isAssigning,
                onDismiss = { showAddDialog = false; viewModel.clearAssignmentError() },
                onConfirm = { course, teacher, classroom, day, timeSlot -> viewModel.assignSchedule(course.code, course.name, teacher.id, classroom.roomCode, day, timeSlot) })
        }

        if (showDeleteDialog != null) {
            AlertDialog(onDismissRequest = { showDeleteDialog = null }, containerColor = SurfaceLight, shape = RoundedCornerShape(16.dp),
                title = { Text("Atamayı Sil", fontWeight = FontWeight.Bold, color = TextDark) }, text = { Text("Bu ders atamasını silmek istediğinize emin misiniz?", color = TextLight) },
                confirmButton = { Button(onClick = { viewModel.deleteScheduleEntry(showDeleteDialog!!); showDeleteDialog = null }, colors = ButtonDefaults.buttonColors(containerColor = ErrorRed), shape = RoundedCornerShape(10.dp)) { Text("Sil") } },
                dismissButton = { TextButton(onClick = { showDeleteDialog = null }) { Text("İptal", color = TextLight) } })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentDialog(
    teachers: List<Teacher>, courses: List<Course>, classrooms: List<Classroom>,
    days: List<String>, timeSlots: List<String>, error: String?, isAssigning: Boolean,
    onDismiss: () -> Unit, onConfirm: (Course, Teacher, Classroom, Int, Int) -> Unit
) {
    var selectedCourse by remember { mutableStateOf<Course?>(null) }
    var selectedTeacher by remember { mutableStateOf<Teacher?>(null) }
    var selectedClassroom by remember { mutableStateOf<Classroom?>(null) }
    var selectedDay by remember { mutableIntStateOf(0) }
    var selectedTimeSlot by remember { mutableIntStateOf(0) }
    var courseExpanded by remember { mutableStateOf(false) }
    var teacherExpanded by remember { mutableStateOf(false) }
    var classroomExpanded by remember { mutableStateOf(false) }
    var timeExpanded by remember { mutableStateOf(false) }

    val uniqueCourses = remember(courses) { courses.distinctBy { it.code } }
    val filteredTeachers = remember(selectedCourse, teachers, courses) {
        if (selectedCourse == null) emptyList()
        else { val ids = courses.filter { it.code == selectedCourse?.code }.mapNotNull { it.teacherId }; teachers.filter { it.id in ids } }
    }
    LaunchedEffect(selectedCourse) {
        if (selectedCourse != null) {
            val ids = courses.filter { it.code == selectedCourse?.code }.mapNotNull { it.teacherId }
            if (selectedTeacher == null || selectedTeacher?.id !in ids) selectedTeacher = if (filteredTeachers.size == 1) filteredTeachers.first() else null
        } else selectedTeacher = null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(0.95f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        content = {
            Surface(shape = RoundedCornerShape(16.dp), color = SurfaceLight, modifier = Modifier.padding(16.dp)) {
                LazyColumn(modifier = Modifier.padding(24.dp)) {
                    item {
                        Text("Yeni Ders Ataması", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = TextDark)
                        Spacer(Modifier.height(16.dp))
                    }

                    if (error != null) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp).clip(RoundedCornerShape(10.dp)).background(ErrorRed.copy(alpha = 0.08f)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Warning, null, tint = ErrorRed, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text(error, color = ErrorRed, fontSize = 13.sp)
                            }
                        }
                    }

                    item {
                        Text("Ders", fontSize = 13.sp, color = TextLight, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        ExposedDropdownMenuBox(expanded = courseExpanded, onExpandedChange = { courseExpanded = it }) {
                            OutlinedTextField(value = selectedCourse?.let { "${it.code} - ${it.name}" } ?: "", onValueChange = {}, readOnly = true,
                                placeholder = { Text("Ders seçin", color = TextLight) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(courseExpanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent))
                            ExposedDropdownMenu(expanded = courseExpanded, onDismissRequest = { courseExpanded = false }) { uniqueCourses.forEach { c -> DropdownMenuItem(text = { Text("${c.code} - ${c.name}") }, onClick = { selectedCourse = c; courseExpanded = false }) } }
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    item {
                        Text("Hoca", fontSize = 13.sp, color = TextLight, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        ExposedDropdownMenuBox(expanded = teacherExpanded, onExpandedChange = { teacherExpanded = it }) {
                            OutlinedTextField(value = selectedTeacher?.let { "${it.title} ${it.name} ${it.surname}" } ?: "", onValueChange = {}, readOnly = true,
                                placeholder = { Text("Hoca seçin", color = TextLight) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(teacherExpanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent))
                            ExposedDropdownMenu(expanded = teacherExpanded, onDismissRequest = { teacherExpanded = false }) {
                                if (filteredTeachers.isEmpty()) DropdownMenuItem(text = { Text("Önce ders seçin", color = TextLight) }, onClick = { teacherExpanded = false })
                                else filteredTeachers.forEach { t -> DropdownMenuItem(text = { Text("${t.title} ${t.name} ${t.surname}") }, onClick = { selectedTeacher = t; teacherExpanded = false }) }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    item {
                        Text("Sınıf", fontSize = 13.sp, color = TextLight, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        ExposedDropdownMenuBox(expanded = classroomExpanded, onExpandedChange = { classroomExpanded = it }) {
                            OutlinedTextField(value = selectedClassroom?.let { "${it.roomCode} (${it.capacity} kişi)" } ?: "", onValueChange = {}, readOnly = true,
                                placeholder = { Text("Sınıf seçin", color = TextLight) }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(classroomExpanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent))
                            ExposedDropdownMenu(expanded = classroomExpanded, onDismissRequest = { classroomExpanded = false }) {
                                classrooms.forEach { cr -> DropdownMenuItem(text = { Text("${cr.roomCode} — ${cr.capacity} kişi") }, onClick = { selectedClassroom = cr; classroomExpanded = false }) }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    item {
                        Text("Gün", fontSize = 13.sp, color = TextLight, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            days.forEachIndexed { index, day ->
                                val isSelected = selectedDay == index
                                Box(modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(if (isSelected) PrimaryBlue else BackgroundLight).clickable { selectedDay = index }.padding(horizontal = 14.dp, vertical = 8.dp)) {
                                    Text(day.take(3), color = if (isSelected) Color.White else TextLight, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal, fontSize = 13.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(14.dp))
                    }

                    item {
                        Text("Saat Dilimi", fontSize = 13.sp, color = TextLight, fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(6.dp))
                        ExposedDropdownMenuBox(expanded = timeExpanded, onExpandedChange = { timeExpanded = it }) {
                            OutlinedTextField(value = timeSlots[selectedTimeSlot], onValueChange = {}, readOnly = true, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(timeExpanded) },
                                modifier = Modifier.fillMaxWidth().menuAnchor(), shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent))
                            ExposedDropdownMenu(expanded = timeExpanded, onDismissRequest = { timeExpanded = false }) { timeSlots.forEachIndexed { i, t -> DropdownMenuItem(text = { Text(t) }, onClick = { selectedTimeSlot = i; timeExpanded = false }) } }
                        }
                        Spacer(Modifier.height(24.dp))
                    }

                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TextButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("İptal", color = TextLight) }
                            Button(
                                onClick = { if (selectedCourse != null && selectedTeacher != null && selectedClassroom != null && !isAssigning) onConfirm(selectedCourse!!, selectedTeacher!!, selectedClassroom!!, selectedDay, selectedTimeSlot) },
                                enabled = selectedCourse != null && selectedTeacher != null && selectedClassroom != null && !isAssigning,
                                modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                if (isAssigning) { CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp) }
                                else { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Ata") }
                            }
                        }
                    }
                }
            }
        }
    )
}
