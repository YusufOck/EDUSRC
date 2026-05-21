package com.example.edusync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.edusync.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherMessagesScreen(
    currentUsername: String,
    onChatClick: (String) -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val chatSummaries by viewModel.chatSummaries.collectAsState()
    LaunchedEffect(currentUsername) { viewModel.initUser(currentUsername) }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mesajlar", fontWeight = FontWeight.Bold, color = TextDark)
                        if (chatSummaries.isNotEmpty()) Text("${chatSummaries.size} sohbet", fontSize = 11.sp, color = TextLight)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)
            )
        }
    ) { padding ->
        if (chatSummaries.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.size(72.dp).clip(CircleShape).background(LightBlue), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Forum, null, modifier = Modifier.size(32.dp), tint = PrimaryBlue)
                    }
                    Spacer(Modifier.height(16.dp))
                    Text("Henüz mesaj yok", fontWeight = FontWeight.SemiBold, color = TextDark)
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = { onChatClick("admin") }, shape = RoundedCornerShape(14.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                        Text("Admin'e Mesaj Gönder", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(vertical = 8.dp)) {
                items(chatSummaries) { summary ->
                    BigChatRow(summary, onClick = { onChatClick(summary.otherUserId) }, onDelete = { viewModel.deleteChat(summary.otherUserId) })
                }
            }
        }
    }
}
