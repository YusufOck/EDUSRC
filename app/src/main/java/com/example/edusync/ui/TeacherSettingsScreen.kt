package com.example.edusync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.edusync.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherSettingsScreen(onLogout: () -> Unit) {
    Scaffold(
        containerColor = BackgroundLight,
        topBar = { TopAppBar(title = { Text("Ayarlar", fontWeight = FontWeight.Bold, color = TextDark) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(SurfaceLight).padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(48.dp).clip(RoundedCornerShape(12.dp)).background(PrimaryBlue), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.School, null, tint = Color.White, modifier = Modifier.size(24.dp))
                }
                Spacer(Modifier.width(16.dp))
                Column {
                    Text("EduSync", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
                    Text("Akademik Yönetim Platformu", fontSize = 12.sp, color = TextLight)
                }
            }
            Spacer(Modifier.weight(1f))
            Button(onClick = onLogout, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = ErrorRed.copy(alpha = 0.08f))) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = ErrorRed); Spacer(Modifier.width(10.dp)); Text("Çıkış Yap", fontWeight = FontWeight.SemiBold, color = ErrorRed)
            }
        }
    }
}
