package com.example.edusync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.edusync.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminVerificationCodeScreen(onNavigateBack: () -> Unit, viewModel: AdminViewModel = hiltViewModel()) {
    val codes by viewModel.verificationCodes.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val clipboardManager = LocalClipboardManager.current
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(title = { Text("Access Codes", fontWeight = FontWeight.Bold, color = TextDark) },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextDark) } },
                actions = { IconButton(onClick = { showAddDialog = true }) { Icon(Icons.Default.Add, "New", tint = PrimaryBlue) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight))
        }
    ) { padding ->
        if (codes.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(72.dp).clip(CircleShape).background(LightBlue), contentAlignment = Alignment.Center) { Icon(Icons.Default.VpnKey, null, tint = PrimaryBlue, modifier = Modifier.size(32.dp)) }
                    Spacer(Modifier.height(16.dp)); Text("No codes generated yet", fontWeight = FontWeight.SemiBold, color = TextDark)
                    Text("Tap + to create an access code", fontSize = 12.sp, color = TextLight)
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(codes) { code ->
                    Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(SurfaceLight).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(if (code.isUsed) CardBorder else LightBlue), contentAlignment = Alignment.Center) { Icon(Icons.Default.VpnKey, null, tint = if (code.isUsed) TextLight else PrimaryBlue, modifier = Modifier.size(18.dp)) }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(code.createdBy, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = if (code.isUsed) TextLight else TextDark)
                            Text(code.code, fontWeight = FontWeight.Bold, fontSize = 18.sp, color = if (code.isUsed) TextLight else PrimaryBlue, letterSpacing = 2.sp)
                        }
                        if (!code.isUsed) { IconButton(onClick = { clipboardManager.setText(AnnotatedString(code.code)) }) { Icon(Icons.Default.ContentCopy, "Copy", tint = TextLight) } }
                        else { Text("Used", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ErrorRed, modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(ErrorRed.copy(alpha = 0.08f)).padding(horizontal = 8.dp, vertical = 4.dp)) }
                    }
                }
            }
        }
        if (showAddDialog) {
            AlertDialog(onDismissRequest = { showAddDialog = false }, containerColor = SurfaceLight, shape = RoundedCornerShape(16.dp),
                title = { Text("Select Lecturer", fontWeight = FontWeight.Bold, color = TextDark) },
                text = {
                    LazyColumn(modifier = Modifier.heightIn(max = 400.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        items(teachers) { teacher ->
                            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(BackgroundLight).clickable { viewModel.generateCodeForTeacher(teacher.id); showAddDialog = false }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(PrimaryBlue.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) { Text("${teacher.name.firstOrNull() ?: ""}", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PrimaryBlue) }
                                Spacer(Modifier.width(12.dp)); Text("${teacher.title} ${teacher.name} ${teacher.surname}", color = TextDark)
                            }
                        }
                    }
                },
                confirmButton = { TextButton(onClick = { showAddDialog = false }) { Text("Cancel", color = TextLight) } }
            )
        }
    }
}
