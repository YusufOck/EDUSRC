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
import androidx.compose.material.icons.automirrored.filled.Send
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
import com.example.edusync.data.Message
import com.example.edusync.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    currentUserId: String,
    targetUserId: String,
    onNavigateBack: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    var messageText by remember { mutableStateOf("") }
    val messages by viewModel.messages.collectAsState()
    val listState = androidx.compose.foundation.lazy.rememberLazyListState()

    LaunchedEffect(currentUserId, targetUserId) {
        viewModel.initUser(currentUserId)
        viewModel.setTargetUser(targetUserId)
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
            viewModel.markAsRead()
        }
    }

    Scaffold(
        containerColor = BackgroundLight,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(32.dp).clip(CircleShape).background(PrimaryBlue.copy(alpha = 0.08f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                (if (targetUserId == "admin") "A" else targetUserId.firstOrNull()?.uppercase() ?: "?"),
                                fontWeight = FontWeight.Bold, color = PrimaryBlue, fontSize = 13.sp
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(if (targetUserId == "admin") "Admin" else targetUserId, fontWeight = FontWeight.SemiBold, color = TextDark, fontSize = 16.sp)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri", tint = TextDark)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier.fillMaxWidth().background(SurfaceLight).padding(horizontal = 12.dp, vertical = 10.dp).imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = messageText, onValueChange = { messageText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Mesaj yazın...", color = TextLight) },
                    shape = RoundedCornerShape(12.dp), maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight,
                        focusedBorderColor = Color.Transparent, unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextDark, unfocusedTextColor = TextDark, cursorColor = PrimaryBlue
                    )
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = { if (messageText.isNotBlank()) { viewModel.sendMessage(messageText); messageText = "" } },
                    modifier = Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(PrimaryBlue)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, "Gönder", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 12.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(messages, key = { it.id }) { message ->
                MessageBubble(message, isMe = message.senderId == currentUserId)
            }
        }
    }
}

@Composable
fun MessageBubble(message: Message, isMe: Boolean) {
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }

    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = if (isMe) Alignment.End else Alignment.Start) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(RoundedCornerShape(4.dp))  // ◀ Köşeler kare — tamamen farklı
                .background(if (isMe) PrimaryBlue else SurfaceLight)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column {
                Text(message.content, color = if (isMe) Color.White else TextDark, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Row(modifier = Modifier.align(Alignment.End), verticalAlignment = Alignment.CenterVertically) {
                    Text(timeFormat.format(Date(message.timestamp)), fontSize = 10.sp, color = if (isMe) Color.White.copy(alpha = 0.6f) else TextLight)
                    if (isMe) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            if (message.isRead) Icons.Default.DoneAll else Icons.Default.Check, null,
                            modifier = Modifier.size(12.dp),
                            tint = if (message.isRead) AccentMint else Color.White.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}
