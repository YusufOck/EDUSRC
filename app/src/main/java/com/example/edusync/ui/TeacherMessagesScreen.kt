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
        topBar = { TopAppBar(title = { Text("Mesajlar", fontWeight = FontWeight.Bold, color = TextDark) }, colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)) }
    ) { padding ->
        if (chatSummaries.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Forum, null, modifier = Modifier.size(48.dp), tint = TextLight)
                    Spacer(Modifier.height(12.dp))
                    Text("Henüz mesaj yok.", color = TextLight)
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = { onChatClick("admin") }, shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)) {
                        Text("Admin'e Mesaj Gönder", fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(chatSummaries) { summary ->
                    ChatSummaryItem(summary, onClick = { onChatClick(summary.otherUserId) }, onDelete = { viewModel.deleteChat(summary.otherUserId) })
                }
            }
        }
    }
}
