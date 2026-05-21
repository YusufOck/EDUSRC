package com.example.edusync.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.edusync.R
import com.example.edusync.data.UserRole
import com.example.edusync.ui.theme.*

@Composable
fun LoginScreen(
    onLoginSuccess: (UserRole, Int?, String) -> Unit,
    onNavigateToActivation: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val loginState by viewModel.loginState.collectAsState()
    val isLoading = loginState is LoginResult.Loading

    LaunchedEffect(loginState) {
        if (loginState is LoginResult.Success) {
            val user = (loginState as LoginResult.Success).user
            onLoginSuccess(user.role, user.teacherId, user.username)
            viewModel.resetState()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // ── Top: Logo as full background ──
        Box(
            modifier = Modifier.fillMaxWidth().weight(0.40f),
            contentAlignment = Alignment.Center
        ) {
            // Logo fills the entire top area
            Image(
                painter = painterResource(id = R.drawable.edusync_logo),
                contentDescription = "EduSync Logo",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )

            // Semi-transparent overlay for text readability
            Box(
                modifier = Modifier.fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )

            // Text overlay
            Column(
                modifier = Modifier.align(Alignment.BottomStart)
                    .padding(start = 28.dp, bottom = 32.dp)
            ) {
                Text("EduSync", fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text("Academic Management Platform", fontSize = 14.sp, color = Color.White.copy(alpha = 0.85f))
            }
        }

        // ── Bottom: White form ──
        Column(
            modifier = Modifier.fillMaxWidth().weight(0.60f).offset(y = (-20).dp)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(SurfaceLight).padding(horizontal = 28.dp, vertical = 32.dp)
        ) {
            Text("Sign In", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Text("Enter your credentials to continue", fontSize = 13.sp, color = TextLight)
            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                value = username, onValueChange = { username = it },
                modifier = Modifier.fillMaxWidth(), label = { Text("Username") },
                leadingIcon = { Icon(Icons.Default.Person, null, tint = TextLight) },
                singleLine = true, enabled = !isLoading, shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, focusedTextColor = TextDark, unfocusedTextColor = TextDark, cursorColor = PrimaryBlue, focusedLabelColor = PrimaryBlue)
            )
            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = password, onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(), label = { Text("Password") },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = TextLight) },
                trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = TextLight) } },
                singleLine = true, enabled = !isLoading,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, focusedTextColor = TextDark, unfocusedTextColor = TextDark, cursorColor = PrimaryBlue, focusedLabelColor = PrimaryBlue)
            )

            if (loginState is LoginResult.Error) {
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(ErrorRed.copy(alpha = 0.08f)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ErrorOutline, null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text((loginState as LoginResult.Error).message, color = ErrorRed, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(28.dp))

            Button(
                onClick = { viewModel.login(username, password) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                else Text("Sign In", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }

            Spacer(Modifier.weight(1f))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                TextButton(onClick = onNavigateToActivation, enabled = !isLoading) {
                    Text("New lecturer? ", color = TextLight, fontSize = 13.sp)
                    Text("Activate Account", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
