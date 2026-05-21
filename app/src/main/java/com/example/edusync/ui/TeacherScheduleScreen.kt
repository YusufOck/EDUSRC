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
    teacherId: Int, isReadOnly: Boolean = false,
    onNavigateBack: (() -> Unit)? = null, onLogout: (() -> Unit)? = null,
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
    var selectedDayIndex by remember { mutableIntStateOf(0) }

    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri")
    val daysFull = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday")
    val timeSlots = listOf("08:30 - 09:20", "09:30 - 10:20", "10:30 - 11:20", "11:30 - 12:20", "13:30 - 14:20", "14:30 - 15:20", "15:30 - 16:20", "16:30 - 17:20")

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(teacher?.let { "${it.title} ${it.name} ${it.surname}" } ?: "Loading...", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                        teacher?.let { t ->
                            val (stText, stColor) = when (t.scheduleStatus) {
                                ScheduleStatus.PENDING -> "Pending Approval" to WarningOrange
                                ScheduleStatus.APPROVED -> "Approved" to SuccessGreen
                                ScheduleStatus.REJECTED -> (if (isReadOnly) "Revision Requested" else "Revision Required") to ErrorRed
                                ScheduleStatus.ADMIN_PROPOSAL -> (if (isReadOnly) "Proposal Sent" else "New Proposal") to AccentPurple
                            }
                            Text(stText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = stColor)
                        }
                    }
                },
                navigationIcon = { if (onNavigateBack != null) IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextDark) } },
                actions = {
                    if (isReadOnly) IconButton(onClick = { if (isAdminEditing) viewModel.cancelAdminEdit() else viewModel.startAdminEdit() }) { Icon(if (isAdminEditing) Icons.Default.EditOff else Icons.Default.Edit, "Edit", tint = if (isAdminEditing) PrimaryBlue else TextLight) }
                    if (onLogout != null) IconButton(onClick = onLogout) { Icon(Icons.AutoMirrored.Filled.ExitToApp, "Logout", tint = ErrorRed) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)
            )
        },
        bottomBar = {
            if (isReadOnly && isAdminEditing) {
                Box(modifier = Modifier.fillMaxWidth().background(SurfaceLight).padding(16.dp)) {
                    Button(onClick = { showNoteDialog = true }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                        Icon(Icons.AutoMirrored.Filled.Send, null); Spacer(Modifier.width(8.dp)); Text("Submit Schedule", fontWeight = FontWeight.Bold)
                    }
                }
            } else if (!isReadOnly && teacher?.scheduleStatus == ScheduleStatus.ADMIN_PROPOSAL) {
                Row(modifier = Modifier.fillMaxWidth().background(SurfaceLight).padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(onClick = { viewModel.approveAdminProposal() }, modifier = Modifier.weight(1f).height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen), shape = RoundedCornerShape(14.dp)) { Icon(Icons.Default.CheckCircle, null); Spacer(Modifier.width(6.dp)); Text("Approve") }
                    Button(onClick = { showNoteDialog = true }, modifier = Modifier.weight(1f).height(48.dp), colors = ButtonDefaults.buttonColors(containerColor = ErrorRed), shape = RoundedCornerShape(14.dp)) { Icon(Icons.Default.Cancel, null); Spacer(Modifier.width(6.dp)); Text("Reject") }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {
            val msgToShow = if (isReadOnly) { if (teacher?.scheduleStatus == ScheduleStatus.REJECTED) teacher?.teacherNote else "" } else { if (teacher?.scheduleStatus == ScheduleStatus.ADMIN_PROPOSAL) teacher?.adminNote else "" }
            AnimatedVisibility(visible = !msgToShow.isNullOrEmpty()) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp).clip(RoundedCornerShape(12.dp)).background(LightBlue).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ChatBubbleOutline, null, tint = PrimaryBlue, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(10.dp))
                    Column { Text(if (isReadOnly) "Lecturer's Note" else "Admin's Note", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue); Text(msgToShow ?: "", fontSize = 13.sp, color = TextDark) }
                }
            }

            AnimatedVisibility(visible = conflictError != null) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp).clip(RoundedCornerShape(12.dp)).background(ErrorRed.copy(alpha = 0.08f)).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Error, null, tint = ErrorRed, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp)); Text(conflictError ?: "", color = ErrorRed, fontSize = 12.sp, modifier = Modifier.weight(1f))
                    IconButton(onClick = { viewModel.clearConflictError() }, modifier = Modifier.size(24.dp)) { Icon(Icons.Default.Close, null, modifier = Modifier.size(14.dp), tint = ErrorRed) }
                }
            }

            // Day selector
            Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                days.forEachIndexed { index, day ->
                    val isSelected = selectedDayIndex == index
                    val busyCount = (0..7).count { slot -> availabilityMap["${index}_$slot"]?.isBusy == true }
                    Column(modifier = Modifier.width(64.dp).clip(RoundedCornerShape(14.dp)).background(if (isSelected) PrimaryBlue else SurfaceLight).clickable { selectedDayIndex = index }.padding(vertical = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(day, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (isSelected) Color.White else TextDark)
                        Spacer(Modifier.height(4.dp))
                        Text("$busyCount classes", fontSize = 10.sp, color = if (isSelected) Color.White.copy(alpha = 0.7f) else TextLight)
                    }
                }
            }

            // Time slot cards
            LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                itemsIndexed(timeSlots) { slotIndex, time ->
                    val slotData = availabilityMap["${selectedDayIndex}_$slotIndex"]
                    val isBusy = slotData?.isBusy ?: false; val isLunch = slotIndex == 4

                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(when { isLunch -> WarningOrange.copy(alpha = 0.06f); isBusy -> PrimaryBlue.copy(alpha = 0.06f); else -> SurfaceLight })
                            .clickable(enabled = !isLunch && isAdminEditing) { if (isBusy) viewModel.clearSlot(selectedDayIndex, slotIndex) else { selectedSlot = selectedDayIndex to slotIndex; showAssignDialog = true } }.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.width(64.dp)) {
                            Text(time.substringBefore(" -"), fontWeight = FontWeight.Black, fontSize = 16.sp, color = if (isBusy) PrimaryBlue else TextLight)
                            Text(time.substringAfter("- "), fontSize = 11.sp, color = TextLight)
                        }
                        Box(modifier = Modifier.width(3.dp).height(44.dp).clip(RoundedCornerShape(2.dp)).background(when { isLunch -> WarningOrange; isBusy -> PrimaryBlue; else -> CardBorder }))
                        Spacer(Modifier.width(14.dp))

                        if (isLunch) { Row(verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.FreeBreakfast, null, tint = WarningOrange, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Lunch Break", color = WarningOrange, fontWeight = FontWeight.Medium) } }
                        else if (isBusy && slotData != null) { Column(modifier = Modifier.weight(1f)) { Text(slotData.courseCode, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark); Text(slotData.courseName, fontSize = 12.sp, color = TextLight, maxLines = 1, overflow = TextOverflow.Ellipsis) }; Text(slotData.classroom, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryBlue, modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(LightBlue).padding(horizontal = 10.dp, vertical = 5.dp)) }
                        else { Text("Available", color = AccentMint, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f)); if (isAdminEditing) Icon(Icons.Default.Add, null, tint = AccentMint, modifier = Modifier.size(20.dp)) }
                    }
                }
            }
        }

        // Assignment wizard
        if (showAssignDialog && selectedSlot != null) {
            var selectedCourse by remember { mutableStateOf<Course?>(null) }
            var classroomInput by remember { mutableStateOf("") }
            var expanded by remember { mutableStateOf(false) }
            var wizardStep by remember { mutableIntStateOf(1) }
            val (dayIndex, slotIndex) = selectedSlot!!
            val usedClassrooms = scheduleEntries.filter { it.day == dayIndex && it.timeSlot == slotIndex }.map { it.classroomId }.toSet()
            val availableClassroomList = classrooms.filter { it.roomCode !in usedClassrooms }

            AlertDialog(onDismissRequest = { if (!isAssigning) showAssignDialog = false }, containerColor = SurfaceLight, shape = RoundedCornerShape(20.dp),
                title = {
                    Column {
                        Text("Assign Course", fontWeight = FontWeight.Bold, color = TextDark, fontSize = 20.sp)
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(CardBorder)) {
                            Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(if (wizardStep >= 1) PrimaryBlue else Color.Transparent))
                            Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(if (wizardStep >= 2) PrimaryBlue else Color.Transparent))
                        }
                        Text("Step $wizardStep of 2", fontSize = 11.sp, color = TextLight)
                    }
                },
                text = {
                    Column {
                        if (wizardStep == 1) {
                            Text("Select Course", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextDark); Spacer(Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                courses.forEach { course ->
                                    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if (selectedCourse == course) LightBlue else BackgroundLight).clickable { selectedCourse = course }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(if (selectedCourse == course) PrimaryBlue else TextLight.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) { Icon(Icons.Default.Book, null, tint = if (selectedCourse == course) Color.White else TextLight, modifier = Modifier.size(18.dp)) }
                                        Spacer(Modifier.width(12.dp)); Column { Text(course.code, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextDark); Text(course.name, fontSize = 11.sp, color = TextLight, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                    }
                                }
                            }
                        } else {
                            Text("Select Classroom", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextDark); Spacer(Modifier.height(10.dp))
                            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                                OutlinedTextField(value = classroomInput, onValueChange = {}, readOnly = true, label = { Text(if (availableClassroomList.isEmpty()) "No Rooms Available" else "Choose Classroom") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }, shape = RoundedCornerShape(14.dp), modifier = Modifier.menuAnchor().fillMaxWidth(), colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, focusedLabelColor = PrimaryBlue))
                                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) { availableClassroomList.forEach { cr -> DropdownMenuItem(text = { Text("${cr.roomCode} (${cr.capacity} seats)") }, onClick = { classroomInput = cr.roomCode; expanded = false }) } }
                            }
                            if (selectedCourse != null) { Spacer(Modifier.height(12.dp)); Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(LightBlue).padding(10.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Info, null, tint = PrimaryBlue, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(8.dp)); Text("Selected: ${selectedCourse!!.code} — ${daysFull[dayIndex]} ${timeSlots[slotIndex]}", fontSize = 12.sp, color = PrimaryBlue) } }
                        }
                    }
                },
                confirmButton = {
                    if (wizardStep == 1) { Button(enabled = selectedCourse != null, onClick = { wizardStep = 2 }, shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) { Text("Next"); Spacer(Modifier.width(4.dp)); Icon(Icons.Default.ArrowForward, null, modifier = Modifier.size(16.dp)) } }
                    else { Button(enabled = selectedCourse != null && classroomInput.isNotBlank() && !isAssigning, onClick = { viewModel.assignCourse(dayIndex, slotIndex, selectedCourse!!, classroomInput); showAssignDialog = false }, shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)) { if (isAssigning) CircularProgressIndicator(modifier = Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp) else { Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Assign") } } }
                },
                dismissButton = {
                    if (wizardStep == 2) { TextButton(onClick = { wizardStep = 1 }) { Icon(Icons.Default.ArrowBack, null, modifier = Modifier.size(16.dp)); Spacer(Modifier.width(4.dp)); Text("Back", color = TextLight) } }
                    else { TextButton(enabled = !isAssigning, onClick = { showAssignDialog = false }) { Text("Cancel", color = TextLight) } }
                }
            )
        }

        if (showNoteDialog) {
            AlertDialog(onDismissRequest = { showNoteDialog = false }, containerColor = SurfaceLight, shape = RoundedCornerShape(16.dp),
                title = { Text(if (isReadOnly) "Proposal Note" else "Rejection Reason", fontWeight = FontWeight.Bold, color = TextDark) },
                text = { OutlinedTextField(value = noteInput, onValueChange = { noteInput = it }, modifier = Modifier.fillMaxWidth().height(120.dp), placeholder = { Text("Write your message...", color = TextLight) }, shape = RoundedCornerShape(14.dp), colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, cursorColor = PrimaryBlue)) },
                confirmButton = { Button(onClick = { if (isReadOnly) viewModel.submitAdminProposal(noteInput) else viewModel.rejectAdminProposal(noteInput); showNoteDialog = false; noteInput = "" }, shape = RoundedCornerShape(10.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) { Text("Send") } },
                dismissButton = { TextButton(onClick = { showNoteDialog = false }) { Text("Cancel", color = TextLight) } }
            )
        }
    }
}
