package com.example.edusync.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.edusync.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminExcelImportScreen(
    onNavigateBack: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val importState by viewModel.importState.collectAsState(initial = null)
    val previewItems by viewModel.excelPreview.collectAsState(initial = null)

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? -> uri?.let { viewModel.loadPreview(context, it) } }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = { Text("Excel İçe Aktar", fontWeight = FontWeight.Bold, color = TextDark) },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = TextDark) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            val currentPreview = previewItems
            Column(modifier = Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                if (currentPreview == null) {
                    Spacer(Modifier.weight(1f))
                    Box(modifier = Modifier.size(80.dp).clip(RoundedCornerShape(20.dp)).background(LightBlue), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.CloudUpload, null, modifier = Modifier.size(40.dp), tint = PrimaryBlue)
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("Dosya Yükle", fontWeight = FontWeight.Bold, fontSize = 22.sp, color = TextDark)
                    Spacer(Modifier.height(8.dp))
                    Text("Ders ve Hoca Listesi Excel Dosyası\nCourse Code | Course Name | Lecturer", color = TextLight, fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 20.sp)
                    Spacer(Modifier.height(28.dp))
                    Button(onClick = { launcher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                        Icon(Icons.Default.FileUpload, null, modifier = Modifier.size(20.dp)); Spacer(Modifier.width(8.dp)); Text("Dosya Seç", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.weight(1.2f))
                } else {
                    Text("Önizleme", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    Spacer(Modifier.height(12.dp))
                    Column(modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(SurfaceLight)) {
                        LazyColumn(modifier = Modifier.padding(12.dp)) {
                            items(currentPreview) { item ->
                                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                                    Text("${item.courseCode}: ${item.courseName}", fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = TextDark)
                                    Text("Hoca: ${item.lecturer}", fontSize = 12.sp, color = PrimaryBlue)
                                    HorizontalDivider(modifier = Modifier.padding(top = 6.dp), thickness = 0.5.dp, color = CardBorder)
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { viewModel.clearImportState() }, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp)) { Text("İptal", color = TextLight) }
                        Button(onClick = { viewModel.confirmImport(context) }, modifier = Modifier.weight(1f).height(48.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen)) {
                            Text("Onayla ve Aktar", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            when (val state = importState) {
                is ImportResult.Loading -> { Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.3f)), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = PrimaryBlue) } }
                is ImportResult.Success -> { AlertDialog(onDismissRequest = { viewModel.clearImportState() }, containerColor = SurfaceLight, icon = { Icon(Icons.Default.CheckCircle, null, tint = SuccessGreen, modifier = Modifier.size(48.dp)) }, title = { Text("Başarılı", color = TextDark) }, text = { Text("${state.count} kayıt aktarıldı.", color = TextLight) }, confirmButton = { TextButton(onClick = { viewModel.clearImportState() }) { Text("Tamam", color = PrimaryBlue) } }) }
                is ImportResult.Error -> { AlertDialog(onDismissRequest = { viewModel.clearImportState() }, containerColor = SurfaceLight, title = { Text("Hata", color = ErrorRed) }, text = { Text(state.message, color = TextLight) }, confirmButton = { TextButton(onClick = { viewModel.clearImportState() }) { Text("Kapat", color = PrimaryBlue) } }) }
                else -> {}
            }
        }
    }
}
