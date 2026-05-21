package com.example.edusync.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.edusync.data.Course
import com.example.edusync.data.ScheduleStatus
import com.example.edusync.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherScheduleScreen(
    teacherId: Int,
    isReadOnly: Boolean = false,
    onNavigateBack: (() -> Unit)? = null,
    onLogout: (() -> Unit)? = null,
    viewModel: TeacherViewModel = hiltViewModel()
) {
    LaunchedEffect(teacherId) { viewModel.selectTeacher(teacherId) }

    val teacher by viewModel.currentTeacher.collectAsState()
    val availabilityMap by viewModel.availabilityMap.collectAsState()
    val courses by viewModel.teacherCourses.collectAsState()
    val isAdminEditing by viewModel.isAdminEditing.collectAsState()
    val conflictError by viewModel.conflictError.collectAsState()
    val classrooms by viewModel.classrooms.collectAsState()
    val scheduleEntries by viewModel.scheduleEntries.collectAsState()
    val isAssigning by viewModel.isAssigning.collectAsState()

    var showNoteDialog by remember { mutableStateOf(false) }
    var showAssignDialog by remember { mutableStateOf(false) }
    var selectedSlot by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var noteInput by remember { mutableStateOf("") }

    val days = listOf("Pzt", "Sal", "Çar", "Per", "Cum")
    val timeSlots = listOf(
        "08:30 - 09:20", "09:30 - 10:20", "10:30 - 11:20", "11:30 - 12:20",
        "13:30 - 14:20", "14:30 - 15:20", "15:30 - 16:20", "16:30 - 17:20"
    )

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            teacher?.let { "${it.title} ${it.name} ${it.surname}" } ?: "Yükleniyor...",
                            fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark
                        )
                        teacher?.let { t ->
                            val (stText, stColor) = when (t.scheduleStatus) {
                                ScheduleStatus.PENDING -> "Onay Bekliyor" to WarningOrange
                                ScheduleStatus.APPROVED -> "Onaylandı" to SuccessGreen
                                ScheduleStatus.REJECTED -> (if (isReadOnly) "Revize İstendi" else "Revize Gerekli") to ErrorRed
                                ScheduleStatus.ADMIN_PROPOSAL -> (if (isReadOnly) "Öneri Gönderildi" else "Yeni Öneri") to AccentPurple
                            }
                            Row(modifier = Modifier.padding(top = 2.dp).clip(RoundedCornerShape(6.dp)).background(stColor.copy(alpha = 0.08f)).padding(horizontal = 8.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(stColor))
                                Spacer(Modifier.width(6.dp))
                                Text(stText, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = stColor)
                            }
                        }
                    }
                },
                navigationIcon = {
                    if (onNavigateBack != null) IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = TextDark) }
                },
                actions = {
                    if (isReadOnly) {
                        IconButton(onClick = { if (isAdminEditing) viewModel.cancelAdminEdit() else viewModel.startAdminEdit() }) {
                            Icon(if (isAdminEditing) Icons.Default.EditOff else Icons.Default.Edit, "Düzenle", tint = if (isAdminEditing) PrimaryBlue else TextLight)
                        }
                    }
                    if (onLogout != null) IconButton(onClick = onLogout) { Icon(Icons.AutoMirrored.Filled.ExitToApp, "Çıkış", tint = ErrorRed) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)
            )
        },
        bottomBar = {
            if (isReadOnly && isAdminEditing) {
                Box(modifier = Modifier.fillMaxWidth().background(SurfaceLight).padding(16.dp)) {
                    Button(onClick = { showNoteDialog = true }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                        Icon(Icons.AutoMirrored.Filled.Send, null); Spacer(Modifier.width(8.dp)); Text("Programı Gönder", fontWeight = FontWeight.Bold)
                    }
                }
            } else if (!isReadOnly) {
                val status = teacher?.scheduleStatus
                if (status == ScheduleStatus.ADMIN_PROPOSAL) {
                    Row(modifier = Modifier.fillMaxWidth().background(SurfaceLight).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(onClick = { viewModel.approveAdminProposal() }, modifier = Modifier.weight(1f).height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.CheckCircle, null); Spacer(Modifier.width(6.dp)); Text("Onayla")
                        }
                        Button(onClick = { showNoteDialog = true }, modifier = Modifier.weight(1f).height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = ErrorRed), shape = RoundedCornerShape(12.dp)) {
                            Icon(Icons.Default.Cancel, null); Spacer(Modifier.width(6.dp)); Text("Reddet")
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

            // Not
            val msgToShow = if (isReadOnly) { if (teacher?.scheduleStatus == ScheduleStatus.REJECTED) teacher?.teacherNote else "" }
            else { if (teacher?.scheduleStatus == ScheduleStatus.ADMIN_PROPOSAL) teacher?.adminNote else "" }
            AnimatedVisibility(visible = !msgToShow.isNullOrEmpty()) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clip(RoundedCornerShape(10.dp)).background(LightBlue).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ChatBubbleOutline, null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(if (isReadOnly) "Hoca'dan Gerekçe" else "Admin'den Not", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
                        Text(msgToShow ?: "", fontSize = 13.sp, color = TextDark)
                    }
                }
            }

            // Çakışma
            AnimatedVisibility(visible = conflictError != null) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clip(RoundedCornerShape(10.dp)).background(ErrorRed.copy(alpha = 0.08f)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Error, null, tint = ErrorRed, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(conflictError ?: "", color = ErrorRed, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { viewModel.clearConflictError() }, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Close, null, modifier = Modifier.size(14.dp), tint = ErrorRed) }
                }
            }

            // Gün başlıkları
            Row(modifier = Modifier.fillMaxWidth().padding(top = 10.dp, start = 12.dp, end = 12.dp)) {
                Spacer(Modifier.width(46.dp))
                days.forEach { day ->
                    Text(day, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, color = PrimaryBlue, fontSize = 12.sp)
                }
            }

            // Takvim grid
            LazyColumn(modifier = Modifier.fillMaxSize().padding(12.dp)) {
                itemsIndexed(timeSlots) { slotIndex, time ->
                    Row(modifier = Modifier.fillMaxWidth().height(62.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(time.substringBefore(" -"), modifier = Modifier.width(46.dp), fontSize = 10.sp, color = TextLight, textAlign = TextAlign.Center)
                        for (dayIndex in 0..4) {
                            val slotData = availabilityMap["${dayIndex}_${slotIndex}"]
                            val isBusy = slotData?.isBusy ?: false
                            val isLunch = slotIndex == 4

                            Box(
                                modifier = Modifier
                                    .weight(1f).fillMaxHeight().padding(1.5.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        when {
                                            isLunch -> CardBorder.copy(alpha = 0.3f)
                                            isBusy -> PrimaryBlue
                                            else -> AccentMint.copy(alpha = 0.08f)
                                        }
                                    )
                                    .clickable(enabled = !isLunch && isAdminEditing) {
                                        if (isBusy) viewModel.clearSlot(dayIndex, slotIndex)
                                        else { selectedSlot = dayIndex to slotIndex; showAssignDialog = true }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isLunch) Text("—", fontSize = 12.sp, color = TextLight)
                                else if (isBusy && slotData != null) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(2.dp)) {
                                        Text(slotData.courseCode, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                        Text(slotData.classroom, fontSize = 7.sp, color = Color.White.copy(alpha = 0.75f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                } else {
                                    Icon(Icons.Default.Add, null, tint = AccentMint.copy(alpha = 0.3f), modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Ders atama dialog
        if (showAssignDialog && selectedSlot != null) {
            var selectedCourse by remember { mutableStateOf<Course?>(null) }
            var classroomInput by remember { mutableStateOf("") }
            var expanded by remember { mutableStateOf(false) }
            val (dayIndex, slotIndex) = selectedSlot!!
            val usedClassrooms = scheduleEntries.filter { it.day == dayIndex && it.timeSlot == slotIndex }.map { it.classroomId }.toSet()
            val availableClassrooms = classrooms.filter { it.roomCode !in usedClassrooms }

            AlertDialog(
                onDismissRequest = { if (!isAssigning) showAssignDialog = false },
                containerColor = SurfaceLight, shape = RoundedCornerShape(16.dp),
                title = { Text("Ders Ata", fontWeight = FontWeight.Bold, color = TextDark) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Ders", fontSize = 12.sp, color = TextLight, fontWeight = FontWeight.Bold)
                        courses.forEach { course ->
                            Row(
                                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                                    .background(if (selectedCourse == course) LightBlue else BackgroundLight)
                                    .clickable { selectedCourse = course }.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = selectedCourse == course, onClick = { selectedCourse = course }, colors = RadioButtonDefaults.colors(selectedColor = PrimaryBlue, unselectedColor = TextLight))
                                Text("${course.code} - ${course.name}", fontSize = 12.sp, color = TextDark)
                            }
                        }
                        Text("Derslik", fontSize = 12.sp, color = TextLight, fontWeight = FontWeight.Bold)
                        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                            OutlinedTextField(
                                value = classroomInput, onValueChange = {}, readOnly = true,
                                label = { Text(if (availableClassrooms.isEmpty()) "Müsait Derslik Yok" else "Derslik Seçin") },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                                shape = RoundedCornerShape(12.dp), modifier = Modifier.menuAnchor().fillMaxWidth(),
                                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, focusedLabelColor = PrimaryBlue)
                            )
                            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                availableClassrooms.forEach { cr -> DropdownMenuItem(text = { Text("${cr.roomCode} (${cr.capacity} kişi)") }, onClick = { classroomInput = cr.roomCode; expanded = false }) }
                            }
                        }
                    }
                },
                confirmButton = { Button(enabled = selectedCourse != null && classroomInput.isNotBlank() && !isAssigning, onClick = { viewModel.assignCourse(dayIndex, slotIndex, selectedCourse!!, classroomInput); showAssignDialog = false }, shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                    if (isAssigning) { CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp) } else Text("Ata")
                } },
                dismissButton = { TextButton(enabled = !isAssigning, onClick = { showAssignDialog = false }) { Text("İptal", color = TextLight) } }
            )
        }

        // Not dialog
        if (showNoteDialog) {
            AlertDialog(
                onDismissRequest = { showNoteDialog = false }, containerColor = SurfaceLight, shape = RoundedCornerShape(16.dp),
                title = { Text(if (isReadOnly) "Hocaya Öneri Notu" else "Reddetme Gerekçesi", fontWeight = FontWeight.Bold, color = TextDark) },
                text = {
                    OutlinedTextField(value = noteInput, onValueChange = { noteInput = it }, modifier = Modifier.fillMaxWidth().height(120.dp),
                        placeholder = { Text("Mesajınızı yazın...", color = TextLight) }, shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, cursorColor = PrimaryBlue))
                },
                confirmButton = { Button(onClick = { if (isReadOnly) viewModel.submitAdminProposal(noteInput) else viewModel.rejectAdminProposal(noteInput); showNoteDialog = false; noteInput = "" }, shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) { Text("Gönder") } },
                dismissButton = { TextButton(onClick = { showNoteDialog = false }) { Text("İptal", color = TextLight) } }
            )
        }
    }
}
