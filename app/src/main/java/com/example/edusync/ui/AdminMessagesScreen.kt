package com.example.edusync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import com.example.edusync.data.ChatSummary
import com.example.edusync.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminMessagesScreen(
    onChatClick: (String) -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val chatSummaries by viewModel.chatSummaries.collectAsState()
    val messageableTeachers by viewModel.messageableTeachers.collectAsState()
    var showNewChatDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.initUser("admin") }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = { Text("Mesajlar", fontWeight = FontWeight.Bold, color = TextDark) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showNewChatDialog = true }, shape = RoundedCornerShape(14.dp), containerColor = PrimaryBlue, contentColor = Color.White) {
                Icon(Icons.Default.Add, "Yeni Sohbet")
            }
        }
    ) { padding ->
        if (chatSummaries.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Forum, null, modifier = Modifier.size(48.dp), tint = TextLight)
                    Spacer(Modifier.height(12.dp))
                    Text("Henüz mesaj yok.", color = TextLight)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(chatSummaries) { summary ->
                    ChatSummaryItem(summary, onClick = { onChatClick(summary.otherUserId) }, onDelete = { viewModel.deleteChat(summary.otherUserId) })
                }
            }
        }

        if (showNewChatDialog) {
            NewChatDialog(messageableTeachers, onDismiss = { showNewChatDialog = false }, onTeacherSelected = { username -> showNewChatDialog = false; onChatClick(username) })
        }
    }
}

@Composable
fun ChatSummaryItem(summary: ChatSummary, onClick: () -> Unit, onDelete: () -> Unit) {
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val hasUnread = summary.unreadCount > 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceLight)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Sol kenarda renkli çizgi — unread için
        if (hasUnread) {
            Box(modifier = Modifier.width(3.dp).height(44.dp).clip(RoundedCornerShape(2.dp)).background(PrimaryBlue))
            Spacer(Modifier.width(12.dp))
        }

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(summary.otherUserName, fontWeight = if (hasUnread) FontWeight.Bold else FontWeight.SemiBold, fontSize = 15.sp, color = TextDark, modifier = Modifier.weight(1f))
                Text(timeFormat.format(Date(summary.lastMessageTimestamp)), fontSize = 11.sp, color = TextLight)
            }
            Spacer(Modifier.height(4.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(summary.lastMessage, fontSize = 13.sp, maxLines = 1, color = TextLight, modifier = Modifier.weight(1f))
                if (hasUnread) {
                    Box(modifier = Modifier.padding(start = 8.dp).size(20.dp).clip(CircleShape).background(PrimaryBlue), contentAlignment = Alignment.Center) {
                        Text(summary.unreadCount.toString(), color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.width(8.dp))

        // Sağda avatar
        Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(PrimaryBlue.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center
        ) {
            Text(summary.otherUserName.firstOrNull()?.uppercase() ?: "?", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = PrimaryBlue)
        }

        IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
            Icon(Icons.Default.Delete, null, tint = TextLight.copy(alpha = 0.4f), modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun NewChatDialog(teachers: List<Triple<Int, String, String?>>, onDismiss: () -> Unit, onTeacherSelected: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceLight, shape = RoundedCornerShape(16.dp),
        title = { Text("Mesaj Gönder", fontWeight = FontWeight.Bold, color = TextDark) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 400.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(teachers) { (_, fullName, username) ->
                    val isActivated = username != null
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                            .background(if (isActivated) BackgroundLight else Color.Transparent)
                            .then(if (isActivated) Modifier.clickable { onTeacherSelected(username!!) } else Modifier)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(if (isActivated) PrimaryBlue.copy(alpha = 0.08f) else TextLight.copy(alpha = 0.08f)), contentAlignment = Alignment.Center) {
                            Text(fullName.firstOrNull()?.uppercase() ?: "?", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = if (isActivated) PrimaryBlue else TextLight)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(fullName, fontWeight = FontWeight.Medium, color = if (isActivated) TextDark else TextLight)
                            if (!isActivated) Text("Aktivasyon Bekliyor", color = WarningOrange, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal", color = TextLight) } }
    )
}
