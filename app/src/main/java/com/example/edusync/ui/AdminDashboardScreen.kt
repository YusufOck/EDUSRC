package com.example.edusync.ui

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
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.edusync.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onLogout: () -> Unit,
    onNavigateToExcel: () -> Unit,
    onNavigateToCodes: () -> Unit,
    onNavigateToClassrooms: () -> Unit = {},
    onNavigateToAssignments: () -> Unit = {},
    viewModel: AdminViewModel = hiltViewModel()
) {
    val unassignedTeachers by viewModel.unassignedTeachers.collectAsState()
    val unassignedCourses by viewModel.unassignedCourses.collectAsState()
    val availableClassrooms by viewModel.availableClassrooms.collectAsState()

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(BackgroundLight),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // ── Hero Banner ──
        item {
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp)
                    .background(Brush.horizontalGradient(listOf(PrimaryBlue, Color(0xFF00897B))))
                    .statusBarsPadding()
            ) {
                IconButton(onClick = onLogout, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, "Logout", tint = Color.White.copy(alpha = 0.7f))
                }
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(start = 24.dp, bottom = 20.dp)) {
                    Text("Welcome!", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
                    Text("Admin Panel", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
                Row(modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MiniStat(unassignedTeachers.size, "Lecturers")
                    MiniStat(unassignedCourses.size, "Courses")
                    MiniStat(availableClassrooms.size, "Rooms")
                }
            }
        }

        // ── Action Cards ──
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionCard("Import\nExcel", Icons.Default.FileUpload, Color(0xFF2E7D32), onNavigateToExcel)
                ActionCard("Access\nCodes", Icons.Default.VpnKey, Color(0xFF6A1B9A), onNavigateToCodes)
                ActionCard("Manage\nRooms", Icons.Default.MeetingRoom, Color(0xFF00838F), onNavigateToClassrooms)
                ActionCard("Course\nAssign", Icons.Default.Assignment, Color(0xFFE65100), onNavigateToAssignments)
            }
        }

        // ── Unassigned Lecturers ──
        item { Spacer(Modifier.height(4.dp)); SectionHeader("Unassigned Lecturers", unassignedTeachers.size) }
        if (unassignedTeachers.isEmpty()) {
            item { EmptyHint("All lecturers assigned ✓", SuccessGreen) }
        } else {
            items(unassignedTeachers) { teacher ->
                CompactRow(title = "${teacher.title} ${teacher.name} ${teacher.surname}", subtitle = teacher.department.ifEmpty { "No department" }, color = AccentCoral)
            }
        }

        // ── Unassigned Courses ──
        item { Spacer(Modifier.height(12.dp)); SectionHeader("Unassigned Courses", unassignedCourses.size) }
        if (unassignedCourses.isEmpty()) {
            item { EmptyHint("All courses assigned ✓", SuccessGreen) }
        } else {
            items(unassignedCourses) { course ->
                CompactRow(title = course.code, subtitle = course.name, color = WarningOrange)
            }
        }

        // ── Available Classrooms ──
        item { Spacer(Modifier.height(12.dp)); SectionHeader("Available Classrooms", availableClassrooms.size) }
        if (availableClassrooms.isEmpty()) {
            item { EmptyHint("No classrooms yet", TextLight) }
        } else {
            items(availableClassrooms) { (classroom, freeSlots) ->
                CompactRow(title = classroom.roomCode, subtitle = "${classroom.capacity} seats · $freeSlots free slots", color = AccentMint)
            }
        }
    }
}

@Composable
private fun MiniStat(count: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count.toString(), fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
        Text(label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
    }
}

@Composable
fun ActionCard(label: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Column(
        modifier = Modifier.width(110.dp).height(120.dp).clip(RoundedCornerShape(18.dp)).background(color).clickable(onClick = onClick).padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(28.dp))
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 17.sp)
    }
}

@Composable
fun CompactRow(title: String, subtitle: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 3.dp).clip(RoundedCornerShape(12.dp)).background(SurfaceLight).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(4.dp).height(36.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextDark, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, fontSize = 12.sp, color = TextLight, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
fun SectionHeader(title: String, count: Int) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark, modifier = Modifier.weight(1f))
        if (count > 0) {
            Text("$count", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue, modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(LightBlue).padding(horizontal = 8.dp, vertical = 2.dp))
        }
    }
}

@Composable
fun EmptyHint(text: String, color: Color) {
    Text(text, color = color, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
}
