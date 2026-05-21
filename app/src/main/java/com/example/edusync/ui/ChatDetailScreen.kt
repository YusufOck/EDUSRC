package com.example.edusync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.graphics.Brush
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
    val listState = rememberLazyListState()

    // Initialize once
    LaunchedEffect(Unit) {
        viewModel.initUser(currentUserId)
        viewModel.setTargetUser(targetUserId)
    }

    // Scroll to bottom when new messages arrive
    val messageCount = messages.size
    LaunchedEffect(messageCount) {
        if (messageCount > 0) {
            listState.animateScrollToItem(messageCount - 1)
        }
    }

    // Mark as read only when there are actual unread incoming messages
    val unreadIncoming = remember(messages) {
        messages.count { it.receiverId == currentUserId && !it.isRead }
    }
    LaunchedEffect(unreadIncoming) {
        if (unreadIncoming > 0) {
            viewModel.markAsRead()
        }
    }

    // Use Column instead of Scaffold for proper IME handling
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        // ── Top Bar ──
        Surface(color = SurfaceLight, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier.fillMaxWidth().height(64.dp).padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = TextDark)
                }
                Spacer(Modifier.width(4.dp))
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape)
                        .background(Brush.linearGradient(listOf(PrimaryBlue, Color(0xFF00897B)))),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (targetUserId == "admin") "A" else targetUserId.firstOrNull()?.uppercase() ?: "?",
                        fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(
                        if (targetUserId == "admin") "Admin" else targetUserId,
                        fontWeight = FontWeight.Bold, color = TextDark, fontSize = 16.sp
                    )
                    Text("Online", fontSize = 11.sp, color = AccentMint)
                }
            }
        }

        // ── Messages List — fills all remaining space ──
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            items(messages, key = { it.id }) { message ->
                MessageBubble(message, isMe = message.senderId == currentUserId)
            }
        }

        // ── Input Bar — always visible ──
        Surface(color = SurfaceLight, tonalElevation = 2.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Type a message...", color = TextLight) },
                    shape = RoundedCornerShape(24.dp),
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = BackgroundLight,
                        unfocusedContainerColor = BackgroundLight,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextDark,
                        unfocusedTextColor = TextDark,
                        cursorColor = PrimaryBlue
                    )
                )
                Spacer(Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (messageText.isNotBlank()) {
                            viewModel.sendMessage(messageText)
                            messageText = ""
                        }
                    },
                    modifier = Modifier.size(48.dp).clip(CircleShape).background(PrimaryBlue)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, "Send", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun MessageBubble(message: Message, isMe: Boolean) {
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale.getDefault()) }
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    if (isMe) RoundedCornerShape(16.dp, 4.dp, 16.dp, 16.dp)
                    else RoundedCornerShape(4.dp, 16.dp, 16.dp, 16.dp)
                )
                .background(if (isMe) PrimaryBlue else SurfaceLight)
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Column {
                Text(message.content, color = if (isMe) Color.White else TextDark, fontSize = 15.sp)
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        timeFormat.format(Date(message.timestamp)),
                        fontSize = 10.sp,
                        color = if (isMe) Color.White.copy(alpha = 0.6f) else TextLight
                    )
                    if (isMe) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            if (message.isRead) Icons.Default.DoneAll else Icons.Default.Check,
                            null,
                            modifier = Modifier.size(12.dp),
                            tint = if (message.isRead) AccentMint else Color.White.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }
    }
}
