package com.example.edusync.ui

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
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

    // ── SPLIT EKRAN: Üst yarı renkli hero, alt yarı beyaz form ──
    Column(modifier = Modifier.fillMaxSize()) {
        // ── Üst yarı: Gradient hero ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.38f)
                .background(Brush.verticalGradient(listOf(PrimaryBlue, DeepBlue))),
            contentAlignment = Alignment.BottomStart
        ) {
            Column(modifier = Modifier.padding(start = 28.dp, bottom = 32.dp)) {
                Icon(Icons.Default.School, null, tint = Color.White.copy(alpha = 0.3f), modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(12.dp))
                Text("EduSync", fontSize = 32.sp, fontWeight = FontWeight.Black, color = Color.White)
                Text("Akademik Yönetim Platformu", fontSize = 14.sp, color = Color.White.copy(alpha = 0.7f))
            }
        }

        // ── Alt yarı: Beyaz form, yukarı taşan köşe ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.62f)
                .offset(y = (-20).dp)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(SurfaceLight)
                .padding(horizontal = 28.dp, vertical = 32.dp)
        ) {
            Text("Giriş Yap", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Text("Devam etmek için bilgilerinizi girin", fontSize = 13.sp, color = TextLight)

            Spacer(Modifier.height(28.dp))

            // Username — filled rounded box
            OutlinedTextField(
                value = username, onValueChange = { username = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Kullanıcı Adı") },
                leadingIcon = { Icon(Icons.Default.Person, null, tint = TextLight) },
                singleLine = true, enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight,
                    focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = TextDark, unfocusedTextColor = TextDark,
                    cursorColor = PrimaryBlue, focusedLabelColor = PrimaryBlue
                )
            )

            Spacer(Modifier.height(14.dp))

            // Password
            OutlinedTextField(
                value = password, onValueChange = { password = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Şifre") },
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = TextLight) },
                trailingIcon = { IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = TextLight) } },
                singleLine = true, enabled = !isLoading,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight,
                    focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent,
                    focusedTextColor = TextDark, unfocusedTextColor = TextDark,
                    cursorColor = PrimaryBlue, focusedLabelColor = PrimaryBlue
                )
            )

            // Hata
            if (loginState is LoginResult.Error) {
                Spacer(Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(ErrorRed.copy(alpha = 0.08f)).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ErrorOutline, null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text((loginState as LoginResult.Error).message, color = ErrorRed, fontSize = 13.sp)
                }
            }

            Spacer(Modifier.height(28.dp))

            // Buton — tam genişlik
            Button(
                onClick = { viewModel.login(username, password) },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                enabled = !isLoading
            ) {
                if (isLoading) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
                else Text("Giriş Yap", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }

            Spacer(Modifier.weight(1f))

            // Altta aktivasyon
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                TextButton(onClick = onNavigateToActivation, enabled = !isLoading) {
                    Text("Yeni hoca mısınız? ", color = TextLight, fontSize = 13.sp)
                    Text("Hesabını Aktive Et", color = PrimaryBlue, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }
        }
    }
}
