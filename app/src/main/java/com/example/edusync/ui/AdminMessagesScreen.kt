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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
                title = {
                    Column {
                        Text("Mesajlar", fontWeight = FontWeight.Bold, color = TextDark)
                        if (chatSummaries.isNotEmpty()) Text("${chatSummaries.size} sohbet", fontSize = 11.sp, color = TextLight)
                    }
                },
                actions = {
                    IconButton(onClick = { showNewChatDialog = true }) {
                        Icon(Icons.Default.Edit, "Yeni", tint = PrimaryBlue)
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
                    Text("Yeni sohbet başlatmak için sağ üstteki ikona dokunun", color = TextLight, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                items(chatSummaries) { summary ->
                    BigChatRow(summary, onClick = { onChatClick(summary.otherUserId) }, onDelete = { viewModel.deleteChat(summary.otherUserId) })
                }
            }
        }

        if (showNewChatDialog) {
            NewChatDialog(messageableTeachers, onDismiss = { showNewChatDialog = false }, onTeacherSelected = { username -> showNewChatDialog = false; onChatClick(username) })
        }
    }
}

// ── BÜYÜK CHAT SATIRI — Avatar SOL, büyük ve belirgin ──
@Composable
fun BigChatRow(summary: ChatSummary, onClick: () -> Unit, onDelete: () -> Unit) {
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    val hasUnread = summary.unreadCount > 0

    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Büyük avatar — 52dp
        Box(
            modifier = Modifier.size(52.dp).clip(CircleShape)
                .background(Brush.linearGradient(listOf(PrimaryBlue, Color(0xFF00897B)))),
            contentAlignment = Alignment.Center
        ) {
            Text(summary.otherUserName.firstOrNull()?.uppercase() ?: "?", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
        }

        Spacer(Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(summary.otherUserName, fontWeight = if (hasUnread) FontWeight.Bold else FontWeight.SemiBold, fontSize = 16.sp, color = TextDark, modifier = Modifier.weight(1f))
                Text(timeFormat.format(Date(summary.lastMessageTimestamp)), fontSize = 11.sp, color = if (hasUnread) PrimaryBlue else TextLight)
            }
            Spacer(Modifier.height(4.dp))
            Text(summary.lastMessage, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = if (hasUnread) TextDark else TextLight)
        }

        // Unread badge veya silme
        if (hasUnread) {
            Spacer(Modifier.width(8.dp))
            Box(modifier = Modifier.size(24.dp).clip(CircleShape).background(PrimaryBlue), contentAlignment = Alignment.Center) {
                Text(summary.unreadCount.toString(), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
    HorizontalDivider(modifier = Modifier.padding(start = 86.dp, end = 20.dp), color = CardBorder, thickness = 0.5.dp)
}

@Composable
fun NewChatDialog(teachers: List<Triple<Int, String, String?>>, onDismiss: () -> Unit, onTeacherSelected: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceLight, shape = RoundedCornerShape(16.dp),
        title = { Text("Yeni Mesaj", fontWeight = FontWeight.Bold, color = TextDark) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 400.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(teachers) { (_, fullName, username) ->
                    val isActivated = username != null
                    Row(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .background(if (isActivated) BackgroundLight else Color.Transparent)
                            .then(if (isActivated) Modifier.clickable { onTeacherSelected(username!!) } else Modifier)
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(if (isActivated) Brush.linearGradient(listOf(PrimaryBlue, Color(0xFF00897B))) else Brush.linearGradient(listOf(TextLight.copy(alpha = 0.2f), TextLight.copy(alpha = 0.2f)))), contentAlignment = Alignment.Center) {
                            Text(fullName.firstOrNull()?.uppercase() ?: "?", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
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
