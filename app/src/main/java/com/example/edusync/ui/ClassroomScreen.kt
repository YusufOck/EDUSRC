package com.example.edusync.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.edusync.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassroomScreen(
    onNavigateBack: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val classrooms by viewModel.classrooms.collectAsState()
    val error by viewModel.classroomError.collectAsState()
    val classroomImportState by viewModel.classroomImportState.collectAsState()
    val classroomPreview by viewModel.classroomPreview.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf<String?>(null) }
    val classroomExcelLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> uri?.let { viewModel.loadClassroomPreview(context, it) } }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = { Column { Text("Sınıflar", fontWeight = FontWeight.Bold, color = TextDark); Text("${classrooms.size} sınıf kayıtlı", fontSize = 11.sp, color = TextLight) } },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = TextDark) } },
                actions = {
                    IconButton(onClick = { classroomExcelLauncher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") }) { Icon(Icons.Default.FileUpload, "Excel", tint = SuccessGreen) }
                    IconButton(onClick = { showAddDialog = true }) { Icon(Icons.Default.Add, "Ekle", tint = PrimaryBlue) }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            AnimatedVisibility(visible = error != null) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp).clip(RoundedCornerShape(12.dp)).background(ErrorRed.copy(alpha = 0.08f)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Error, null, tint = ErrorRed); Spacer(Modifier.width(8.dp)); Text(error ?: "", color = ErrorRed, modifier = Modifier.weight(1f))
                    IconButton(onClick = { viewModel.clearClassroomError() }) { Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp), tint = ErrorRed) }
                }
            }

            if (classrooms.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(modifier = Modifier.size(72.dp).clip(CircleShape).background(LightBlue), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.MeetingRoom, null, tint = PrimaryBlue, modifier = Modifier.size(32.dp))
                        }
                        Spacer(Modifier.height(16.dp)); Text("Henüz sınıf yok", fontWeight = FontWeight.SemiBold, color = TextDark)
                    }
                }
            } else {
                // ── 2 SÜTUNLU GRID — dikey kartlar ──
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(items = classrooms, key = { it.id }) { classroom ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceLight),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                // Üst sağ: silme
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    IconButton(onClick = { showDeleteDialog = classroom.id }, modifier = Modifier.size(24.dp)) {
                                        Icon(Icons.Default.Delete, "Sil", tint = ErrorRed.copy(alpha = 0.4f), modifier = Modifier.size(14.dp))
                                    }
                                }
                                // Ortada: büyük kod
                                Box(modifier = Modifier.size(56.dp).clip(RoundedCornerShape(14.dp)).background(Brush.linearGradient(listOf(PrimaryBlue, Color(0xFF00897B)))), contentAlignment = Alignment.Center) {
                                    Text(classroom.roomCode.take(3), fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color.White)
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(classroom.roomCode, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = TextDark)
                                Text("${classroom.capacity} kişilik", fontSize = 12.sp, color = TextLight)
                                if (classroom.department.isNotEmpty()) Text(classroom.department, fontSize = 11.sp, color = PrimaryBlue, textAlign = TextAlign.Center)
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            var roomCode by remember { mutableStateOf("") }; var capacity by remember { mutableStateOf("") }; var department by remember { mutableStateOf("") }
            AlertDialog(onDismissRequest = { showAddDialog = false }, containerColor = SurfaceLight, shape = RoundedCornerShape(20.dp),
                title = { Text("Yeni Sınıf", fontWeight = FontWeight.Bold, color = TextDark) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(value = roomCode, onValueChange = { roomCode = it }, label = { Text("Sınıf Kodu *") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, focusedLabelColor = PrimaryBlue))
                        OutlinedTextField(value = capacity, onValueChange = { capacity = it.filter { c -> c.isDigit() } }, label = { Text("Kapasite *") }, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), shape = RoundedCornerShape(14.dp), colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, focusedLabelColor = PrimaryBlue))
                        OutlinedTextField(value = department, onValueChange = { department = it }, label = { Text("Bina / Bölüm") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, focusedLabelColor = PrimaryBlue))
                    }
                },
                confirmButton = { Button(enabled = roomCode.isNotBlank() && capacity.isNotBlank(), onClick = { viewModel.addClassroom(roomCode.trim(), capacity.toIntOrNull() ?: 0, department.trim()); showAddDialog = false }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) { Text("Ekle") } },
                dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("İptal", color = TextLight) } }
            )
        }

        if (showDeleteDialog != null) {
            AlertDialog(onDismissRequest = { showDeleteDialog = null }, containerColor = SurfaceLight, shape = RoundedCornerShape(16.dp),
                title = { Text("Sınıfı Sil", fontWeight = FontWeight.Bold, color = TextDark) }, text = { Text("Bu sınıfı silmek istediğinize emin misiniz?", color = TextLight) },
                confirmButton = { Button(onClick = { viewModel.deleteClassroom(showDeleteDialog!!); showDeleteDialog = null }, colors = ButtonDefaults.buttonColors(containerColor = ErrorRed), shape = RoundedCornerShape(12.dp)) { Text("Sil") } },
                dismissButton = { TextButton(onClick = { showDeleteDialog = null }) { Text("İptal", color = TextLight) } }
            )
        }

        val currentPreview = classroomPreview
        if (currentPreview != null) {
            AlertDialog(onDismissRequest = { viewModel.clearClassroomImportState() }, containerColor = SurfaceLight, shape = RoundedCornerShape(16.dp),
                title = { Text("Sınıf Önizleme", fontWeight = FontWeight.Bold, color = TextDark) },
                text = { LazyColumn(modifier = Modifier.heightIn(max = 300.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) { items(currentPreview) { item -> Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(BackgroundLight).padding(10.dp)) { Column(modifier = Modifier.weight(1f)) { Text(item.roomCode, fontWeight = FontWeight.SemiBold, color = TextDark); Text("${item.capacity} kişi · ${item.department}", fontSize = 11.sp, color = TextLight) } } } } },
                confirmButton = { Button(onClick = { viewModel.confirmClassroomImport(context) }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)) { Text("Aktar") } },
                dismissButton = { TextButton(onClick = { viewModel.clearClassroomImportState() }) { Text("İptal", color = TextLight) } }
            )
        }

        when (val state = classroomImportState) {
            is ImportResult.Loading -> { Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryBlue) } }
            is ImportResult.Success -> { AlertDialog(onDismissRequest = { viewModel.clearClassroomImportState() }, containerColor = SurfaceLight, icon = { Icon(Icons.Default.CheckCircle, null, tint = SuccessGreen) }, title = { Text("Başarılı", color = TextDark) }, text = { Text("${state.count} sınıf aktarıldı.", color = TextLight) }, confirmButton = { TextButton(onClick = { viewModel.clearClassroomImportState() }) { Text("Tamam", color = PrimaryBlue) } }) }
            is ImportResult.Error -> { AlertDialog(onDismissRequest = { viewModel.clearClassroomImportState() }, containerColor = SurfaceLight, title = { Text("Hata", color = ErrorRed) }, text = { Text(state.message, color = TextLight) }, confirmButton = { TextButton(onClick = { viewModel.clearClassroomImportState() }) { Text("Kapat", color = PrimaryBlue) } }) }
            else -> {}
        }
    }
}
