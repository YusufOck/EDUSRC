package com.example.edusync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.edusync.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalScheduleScreen(
    viewModel: TeacherViewModel = hiltViewModel()
) {
    val groupedSchedules by viewModel.groupedGlobalSchedules.collectAsState()

    var selectedDayIndex by remember { mutableIntStateOf(0) }
    var showDetailDialog by remember { mutableStateOf(false) }
    var selectedSlotIndex by remember { mutableIntStateOf(0) }

    val days = listOf("Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma")
    val dayShort = listOf("Pzt", "Sal", "Çar", "Per", "Cum")
    val timeSlots = listOf(
        "08:30 - 09:20", "09:30 - 10:20", "10:30 - 11:20", "11:30 - 12:20",
        "13:30 - 14:20", "14:30 - 15:20", "15:30 - 16:20", "16:30 - 17:20"
    )

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = { Text("Genel Program", fontWeight = FontWeight.Bold, color = TextDark) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

            // ── Gün seçici — BÜYÜK TAB KARTLAR, yatay scroll ──
            Row(
                modifier = Modifier.fillMaxWidth().background(SurfaceLight)
                    .horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                days.forEachIndexed { index, day ->
                    val isSelected = selectedDayIndex == index
                    val lessonsForDay = (0..7).sumOf { slot -> (groupedSchedules["${index}_$slot"] ?: emptyList()).size }
                    Column(
                        modifier = Modifier
                            .width(80.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isSelected) PrimaryBlue else BackgroundLight)
                            .clickable { selectedDayIndex = index }
                            .padding(vertical = 14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(dayShort[index], fontWeight = FontWeight.Bold, fontSize = 14.sp, color = if (isSelected) Color.White else TextDark)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "$lessonsForDay ders",
                            fontSize = 11.sp,
                            color = if (isSelected) Color.White.copy(alpha = 0.7f) else TextLight
                        )
                    }
                }
            }

            // ── HER SAAT İÇİN YATAY KART SCROLL ──
            Column(
                modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                timeSlots.forEachIndexed { slotIndex, time ->
                    val isLunch = slotIndex == 4
                    val lessonsAtThisTime = groupedSchedules["${selectedDayIndex}_${slotIndex}"] ?: emptyList()

                    // Saat başlığı
                    Spacer(Modifier.height(8.dp))
                    Text(time, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (isLunch) WarningOrange else PrimaryBlue)
                    Spacer(Modifier.height(6.dp))

                    if (isLunch) {
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(WarningOrange.copy(alpha = 0.06f)).padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.FreeBreakfast, null, tint = WarningOrange, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(10.dp))
                            Text("Öğle Arası", color = WarningOrange, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                        }
                    } else if (lessonsAtThisTime.isEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(SurfaceLight).padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(AccentMint.copy(alpha = 0.3f)))
                            Spacer(Modifier.width(10.dp))
                            Text("Boş Slot", color = TextLight, fontSize = 14.sp)
                        }
                    } else {
                        // ── YATAY KART CAROUSEL — her ders bir kart ──
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            itemsIndexed(lessonsAtThisTime) { _, (teacher, av) ->
                                Column(
                                    modifier = Modifier
                                        .width(180.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(SurfaceLight)
                                        .clickable { selectedSlotIndex = slotIndex; showDetailDialog = true }
                                        .padding(14.dp)
                                ) {
                                    // Derslik — sağ üst badge
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(PrimaryBlue))
                                        Text(av.classroom, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = PrimaryBlue,
                                            modifier = Modifier.clip(RoundedCornerShape(4.dp)).background(LightBlue).padding(horizontal = 6.dp, vertical = 2.dp))
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(av.courseCode, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                                    Text(av.courseName, fontSize = 12.sp, color = TextLight, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(Modifier.height(8.dp))
                                    Text("${teacher.title} ${teacher.name}", fontSize = 11.sp, color = TextLight, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(20.dp))
            }
        }

        // ── Detay dialog ──
        if (showDetailDialog) {
            val lessons = groupedSchedules["${selectedDayIndex}_${selectedSlotIndex}"] ?: emptyList()
            AlertDialog(
                onDismissRequest = { showDetailDialog = false },
                containerColor = SurfaceLight, shape = RoundedCornerShape(16.dp),
                title = { Text("${days[selectedDayIndex]} · ${timeSlots[selectedSlotIndex]}", fontWeight = FontWeight.Bold, color = TextDark) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        lessons.forEach { (teacher, av) ->
                            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(BackgroundLight).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${teacher.title} ${teacher.name} ${teacher.surname}", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = TextDark)
                                    Text("${av.courseCode} — ${av.courseName}", fontSize = 12.sp, color = TextLight)
                                }
                                Text(av.classroom, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrimaryBlue, modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(LightBlue).padding(horizontal = 10.dp, vertical = 5.dp))
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showDetailDialog = false }) { Text("Kapat", color = PrimaryBlue) } }
            )
        }
    }
}
