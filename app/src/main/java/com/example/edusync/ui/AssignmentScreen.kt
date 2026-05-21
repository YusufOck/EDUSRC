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
import androidx.compose.ui.graphics.Brush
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
            TopAppBar(
                title = {
                    Column {
                        Text("Ders Atamaları", fontWeight = FontWeight.Bold, color = TextDark)
                        Text("${scheduleEntries.size} atama", fontSize = 11.sp, color = TextLight)
                    }
                },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = TextDark) } },
                actions = { IconButton(onClick = { viewModel.clearAssignmentError(); showAddDialog = true }) { Icon(Icons.Default.Add, "Ekle", tint = PrimaryBlue) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)
            )
        }
    ) { padding ->
        if (scheduleEntries.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(72.dp).clip(CircleShape).background(LightBlue), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Assignment, null, tint = PrimaryBlue, modifier = Modifier.size(32.dp))
                    }
                    Spacer(Modifier.height(16.dp)); Text("Henüz atama yok", fontWeight = FontWeight.SemiBold, color = TextDark)
                    Text("Yeni atama yapmak için sağ üst butonu kullanın", color = TextLight, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(items = scheduleEntries, key = { it.id }) { entry ->
                    val teacher = teachers.find { it.id == entry.teacherId }
                    // ── TAM GENİŞLİK SATIR — bölücü çizgili (kart değil) ──
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { }.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Sol: Renkli gün/saat kutusu
                        Box(modifier = Modifier.size(52.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(PrimaryBlue, Color(0xFF00897B)))), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(dayShorts.getOrElse(entry.day) { "?" }, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
                                Text(timeSlots.getOrElse(entry.timeSlot) { "?" }.substringBefore(" -"), fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.courseCode, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                            Text(entry.courseName, fontSize = 13.sp, color = TextLight, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                teacher?.let {
                                    Icon(Icons.Default.Person, null, tint = TextLight, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(4.dp))
                                    Text("${it.title} ${it.name}", fontSize = 12.sp, color = TextLight)
                                }
                                Spacer(Modifier.width(12.dp))
                                Icon(Icons.Default.MeetingRoom, null, tint = PrimaryBlue, modifier = Modifier.size(14.dp)); Spacer(Modifier.width(4.dp))
                                Text(entry.classroomId, fontSize = 12.sp, color = PrimaryBlue, fontWeight = FontWeight.Medium)
                            }
                        }
                        IconButton(onClick = { showDeleteDialog = entry.id }, modifier = Modifier.size(32.dp)) {
                            Icon(Icons.Default.Delete, "Sil", tint = ErrorRed.copy(alpha = 0.4f), modifier = Modifier.size(18.dp))
                        }
                    }
                    HorizontalDivider(modifier = Modifier.padding(start = 86.dp, end = 20.dp), color = CardBorder, thickness = 0.5.dp)
                }
            }
        }

        // ── ADIM ADIM WİZARD — 3 adım ──
        if (showAddDialog) {
            AssignmentWizard(teachers, courses, classrooms, days, timeSlots, error, isAssigning,
                onDismiss = { showAddDialog = false; viewModel.clearAssignmentError() },
                onConfirm = { course, teacher, classroom, day, timeSlot -> viewModel.assignSchedule(course.code, course.name, teacher.id, classroom.roomCode, day, timeSlot) })
        }

        if (showDeleteDialog != null) {
            AlertDialog(onDismissRequest = { showDeleteDialog = null }, containerColor = SurfaceLight, shape = RoundedCornerShape(16.dp),
                title = { Text("Atamayı Sil", fontWeight = FontWeight.Bold, color = TextDark) }, text = { Text("Bu ders atamasını silmek istediğinize emin misiniz?", color = TextLight) },
                confirmButton = { Button(onClick = { viewModel.deleteScheduleEntry(showDeleteDialog!!); showDeleteDialog = null }, colors = ButtonDefaults.buttonColors(containerColor = ErrorRed), shape = RoundedCornerShape(12.dp)) { Text("Sil") } },
                dismissButton = { TextButton(onClick = { showDeleteDialog = null }) { Text("İptal", color = TextLight) } })
        }
    }
}

// ── 3 ADIMLI WİZARD ──
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentWizard(
    teachers: List<Teacher>, courses: List<Course>, classrooms: List<Classroom>,
    days: List<String>, timeSlots: List<String>, error: String?, isAssigning: Boolean,
    onDismiss: () -> Unit, onConfirm: (Course, Teacher, Classroom, Int, Int) -> Unit
) {
    var step by remember { mutableIntStateOf(1) }
    var selectedCourse by remember { mutableStateOf<Course?>(null) }
    var selectedTeacher by remember { mutableStateOf<Teacher?>(null) }
    var selectedClassroom by remember { mutableStateOf<Classroom?>(null) }
    var selectedDay by remember { mutableIntStateOf(0) }
    var selectedTimeSlot by remember { mutableIntStateOf(0) }

    val uniqueCourses = remember(courses) { courses.distinctBy { it.code } }

    // Ders seçilince hocaları her zaman güncelle
    val filteredTeachers by remember {
        derivedStateOf {
            val sc = selectedCourse ?: return@derivedStateOf emptyList<Teacher>()
            val teacherIds = courses.filter { it.code == sc.code }.mapNotNull { it.teacherId }
            teachers.filter { it.id in teacherIds }
        }
    }

    // Ders değişince hoca seçimini sıfırla veya tek hocayı otomatik seç
    LaunchedEffect(selectedCourse) {
        if (selectedCourse == null) {
            selectedTeacher = null
        } else {
            val teacherIds = courses.filter { it.code == selectedCourse?.code }.mapNotNull { it.teacherId }
            val matching = teachers.filter { it.id in teacherIds }
            selectedTeacher = when {
                matching.size == 1 -> matching.first()
                selectedTeacher != null && selectedTeacher!!.id in teacherIds -> selectedTeacher
                else -> null
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(0.95f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        content = {
            Surface(shape = RoundedCornerShape(20.dp), color = SurfaceLight, modifier = Modifier.padding(16.dp)) {
                Column(modifier = Modifier.padding(24.dp)) {
                    // Başlık + Progress
                    Text("Yeni Atama", fontWeight = FontWeight.Black, fontSize = 22.sp, color = TextDark)
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(CardBorder)) {
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(if (step >= 1) PrimaryBlue else Color.Transparent))
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(if (step >= 2) PrimaryBlue else Color.Transparent))
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(if (step >= 3) PrimaryBlue else Color.Transparent))
                    }
                    Text("Adım $step / 3", fontSize = 11.sp, color = TextLight, modifier = Modifier.padding(top = 4.dp))

                    // Hata
                    if (error != null) {
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(ErrorRed.copy(alpha = 0.08f)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Warning, null, tint = ErrorRed, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text(error, color = ErrorRed, fontSize = 13.sp)
                        }
                    }

                    Spacer(Modifier.height(16.dp))

                    when (step) {
                        1 -> {
                            // ADIM 1: Ders seç
                            Text("Ders Seçin", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)
                            Spacer(Modifier.height(8.dp))
                            LazyColumn(modifier = Modifier.heightIn(max = 180.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(uniqueCourses) { course ->
                                    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if (selectedCourse == course) LightBlue else BackgroundLight).clickable { selectedCourse = course; selectedTeacher = null }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(32.dp).clip(RoundedCornerShape(8.dp)).background(if (selectedCourse == course) PrimaryBlue else TextLight.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Book, null, tint = if (selectedCourse == course) Color.White else TextLight, modifier = Modifier.size(16.dp))
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column { Text(course.code, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark); Text(course.name, fontSize = 11.sp, color = TextLight, maxLines = 1) }
                                    }
                                }
                            }

                            // Hoca seçimi — HER ZAMAN göster (tek hoca bile olsa)
                            if (selectedCourse != null && filteredTeachers.isNotEmpty()) {
                                Spacer(Modifier.height(14.dp))
                                HorizontalDivider(color = CardBorder)
                                Spacer(Modifier.height(14.dp))
                                Text("Hoca Seçin", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)
                                Spacer(Modifier.height(8.dp))
                                filteredTeachers.forEach { t ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (selectedTeacher == t) LightBlue else BackgroundLight)
                                            .clickable { selectedTeacher = t }
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier.size(36.dp).clip(CircleShape)
                                                .background(if (selectedTeacher == t) PrimaryBlue else TextLight.copy(alpha = 0.1f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Default.Person, null, tint = if (selectedTeacher == t) Color.White else TextLight, modifier = Modifier.size(18.dp))
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column {
                                            Text("${t.title} ${t.name} ${t.surname}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextDark)
                                            Text(t.department.ifEmpty { "Bilgisayar Müh." }, fontSize = 11.sp, color = TextLight)
                                        }
                                        Spacer(Modifier.weight(1f))
                                        if (selectedTeacher == t) {
                                            Icon(Icons.Default.CheckCircle, null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                                        }
                                    }
                                }
                            } else if (selectedCourse != null && filteredTeachers.isEmpty()) {
                                Spacer(Modifier.height(14.dp))
                                Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(WarningOrange.copy(alpha = 0.08f)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, null, tint = WarningOrange, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Bu derse atanmış hoca bulunamadı", fontSize = 13.sp, color = WarningOrange)
                                }
                            }
                        }
                        2 -> {
                            // ADIM 2: Gün + Saat seç
                            Text("Gün ve Saat", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)
                            Spacer(Modifier.height(10.dp))
                            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                days.forEachIndexed { index, day ->
                                    Column(modifier = Modifier.width(58.dp).clip(RoundedCornerShape(12.dp)).background(if (selectedDay == index) PrimaryBlue else BackgroundLight).clickable { selectedDay = index }.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(day.take(3), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (selectedDay == index) Color.White else TextDark)
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                            Text("Saat Dilimi", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextDark)
                            Spacer(Modifier.height(6.dp))
                            LazyColumn(modifier = Modifier.heightIn(max = 200.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(timeSlots.size) { i ->
                                    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (selectedTimeSlot == i) LightBlue else BackgroundLight).clickable { selectedTimeSlot = i }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = selectedTimeSlot == i, onClick = { selectedTimeSlot = i }, colors = RadioButtonDefaults.colors(selectedColor = PrimaryBlue))
                                        Text(timeSlots[i], fontSize = 14.sp, color = TextDark)
                                    }
                                }
                            }
                        }
                        3 -> {
                            // ADIM 3: Derslik seç + onay
                            Text("Derslik Seç", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextDark)
                            Spacer(Modifier.height(10.dp))
                            LazyColumn(modifier = Modifier.heightIn(max = 160.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                items(classrooms) { cr ->
                                    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (selectedClassroom == cr) LightBlue else BackgroundLight).clickable { selectedClassroom = cr }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(selected = selectedClassroom == cr, onClick = { selectedClassroom = cr }, colors = RadioButtonDefaults.colors(selectedColor = PrimaryBlue))
                                        Column { Text(cr.roomCode, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark); Text("${cr.capacity} kişilik", fontSize = 11.sp, color = TextLight) }
                                    }
                                }
                            }
                            // Özet
                            Spacer(Modifier.height(12.dp))
                            Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(LightBlue).padding(12.dp)) {
                                Text("Özet", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                                Text("${selectedCourse?.code} — ${selectedCourse?.name}", fontSize = 12.sp, color = TextDark)
                                selectedTeacher?.let { Text("${it.title} ${it.name} ${it.surname}", fontSize = 12.sp, color = TextLight) }
                                Text("${days[selectedDay]} · ${timeSlots[selectedTimeSlot]}", fontSize = 12.sp, color = TextLight)
                                selectedClassroom?.let { Text("Derslik: ${it.roomCode}", fontSize = 12.sp, color = PrimaryBlue) }
                            }
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    // Alt butonlar
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (step > 1) {
                            OutlinedButton(onClick = { step-- }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("Geri", color = TextLight) }
                        } else {
                            OutlinedButton(onClick = onDismiss, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) { Text("İptal", color = TextLight) }
                        }
                        if (step < 3) {
                            val canProceed = when (step) { 1 -> selectedCourse != null && selectedTeacher != null; else -> true }
                            Button(enabled = canProceed, onClick = { step++ }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                                Text("İleri"); Spacer(Modifier.width(4.dp)); Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(16.dp))
                            }
                        } else {
                            Button(
                                enabled = selectedCourse != null && selectedTeacher != null && selectedClassroom != null && !isAssigning,
                                onClick = { onConfirm(selectedCourse!!, selectedTeacher!!, selectedClassroom!!, selectedDay, selectedTimeSlot) },
                                modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)
                            ) {
                                if (isAssigning) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                else { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Ata") }
                            }
                        }
                    }
                }
            }
        }
    )
}
