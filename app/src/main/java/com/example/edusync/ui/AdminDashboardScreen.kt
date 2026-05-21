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
        // ── ÜST: Gradient Hero kart ──
        item {
            Box(
                modifier = Modifier.fillMaxWidth().height(200.dp)
                    .background(Brush.horizontalGradient(listOf(PrimaryBlue, Color(0xFF00897B))))
                    .statusBarsPadding()
            ) {
                // Sol üst: kapat
                IconButton(onClick = onLogout, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, "Çıkış", tint = Color.White.copy(alpha = 0.7f))
                }
                // Sol alt: selamlama
                Column(modifier = Modifier.align(Alignment.BottomStart).padding(start = 24.dp, bottom = 20.dp)) {
                    Text("Hoşgeldiniz!", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
                    Text("Yönetim Paneli", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.White)
                }
                // Sağ alt: 3 istatistik yatay
                Row(
                    modifier = Modifier.align(Alignment.BottomEnd).padding(end = 20.dp, bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    MiniStat(unassignedTeachers.size, "Hoca")
                    MiniStat(unassignedCourses.size, "Ders")
                    MiniStat(availableClassrooms.size, "Sınıf")
                }
            }
        }

        // ── YATAY KARTLAR: Her biri farklı renk, büyük ikonlu ──
        item {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ActionCard("Excel\nAktar", Icons.Default.FileUpload, Color(0xFF2E7D32), onNavigateToExcel)
                ActionCard("Kayıt\nKodları", Icons.Default.VpnKey, Color(0xFF6A1B9A), onNavigateToCodes)
                ActionCard("Sınıf\nYönetimi", Icons.Default.MeetingRoom, Color(0xFF00838F), onNavigateToClassrooms)
                ActionCard("Ders\nAtamaları", Icons.Default.Assignment, Color(0xFFE65100), onNavigateToAssignments)
            }
        }

        // ── ATANMAMIŞ HOCALAR — ince yatay şerit ──
        item {
            Spacer(Modifier.height(4.dp))
            SectionHeader("Atanmamış Hocalar", unassignedTeachers.size)
        }
        if (unassignedTeachers.isEmpty()) {
            item { EmptyHint("Tüm hocalar atanmış ✓", SuccessGreen) }
        } else {
            items(unassignedTeachers) { teacher ->
                CompactRow(
                    title = "${teacher.title} ${teacher.name} ${teacher.surname}",
                    subtitle = teacher.department.ifEmpty { "Bölüm yok" },
                    color = AccentCoral
                )
            }
        }

        // ── ATANMAMIŞ DERSLER ──
        item { Spacer(Modifier.height(12.dp)); SectionHeader("Atanmamış Dersler", unassignedCourses.size) }
        if (unassignedCourses.isEmpty()) {
            item { EmptyHint("Tüm dersler atanmış ✓", SuccessGreen) }
        } else {
            items(unassignedCourses) { course ->
                CompactRow(title = course.code, subtitle = course.name, color = WarningOrange)
            }
        }

        // ── MÜSAİT SINIFLAR ──
        item { Spacer(Modifier.height(12.dp)); SectionHeader("Müsait Sınıflar", availableClassrooms.size) }
        if (availableClassrooms.isEmpty()) {
            item { EmptyHint("Henüz sınıf yok", TextLight) }
        } else {
            items(availableClassrooms) { (classroom, freeSlots) ->
                CompactRow(
                    title = classroom.roomCode,
                    subtitle = "${classroom.capacity} kişilik · $freeSlots boş slot",
                    color = AccentMint
                )
            }
        }
    }
}

// ── Hero üzerindeki mini stat ──
@Composable
private fun MiniStat(count: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(count.toString(), fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color.White)
        Text(label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
    }
}

// ── Yatay scrolldaki aksiyon kartı — DİKEY büyük kart ──
@Composable
fun ActionCard(label: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(110.dp).height(120.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(color)
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Icon(icon, null, tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(28.dp))
        Text(label, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, lineHeight = 17.sp)
    }
}

// ── Kompakt liste satırı ——
@Composable
fun CompactRow(title: String, subtitle: String, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(12.dp)).background(SurfaceLight).padding(12.dp),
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

// ── Section header ──
@Composable
fun SectionHeader(title: String, count: Int) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark, modifier = Modifier.weight(1f))
        if (count > 0) {
            Text("$count", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue,
                modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(LightBlue).padding(horizontal = 8.dp, vertical = 2.dp))
        }
    }
}

@Composable
fun EmptyHint(text: String, color: Color) {
    Text(text, color = color, fontSize = 13.sp, fontWeight = FontWeight.Medium, modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp))
}
