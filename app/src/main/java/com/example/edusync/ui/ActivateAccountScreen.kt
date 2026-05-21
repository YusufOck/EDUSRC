package com.example.edusync.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.edusync.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivateAccountScreen(
    onActivationSuccess: () -> Unit,
    onNavigateBack: () -> Unit,
    viewModel: TeacherViewModel = hiltViewModel()
) {
    var step by remember { mutableIntStateOf(1) }
    var codeInput by remember { mutableStateOf("") }
    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var activatedTeacherName by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = SurfaceLight,
        topBar = {
            TopAppBar(
                title = { Text("Hesap Aktivasyonu", fontWeight = FontWeight.Bold, color = TextDark) },
                navigationIcon = { IconButton(onClick = onNavigateBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = TextDark) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = SurfaceLight)
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Adım göstergesi — yatay çubuk
            Row(modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)).background(CardBorder)) {
                Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(if (step >= 1) PrimaryBlue else Color.Transparent))
                Box(modifier = Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(2.dp)).background(if (step >= 2) PrimaryBlue else Color.Transparent))
            }
            Spacer(Modifier.height(8.dp))
            Text("Adım $step / 2", fontSize = 12.sp, color = TextLight)

            Spacer(Modifier.height(40.dp))

            if (step == 1) {
                Icon(Icons.Default.VpnKey, null, tint = PrimaryBlue, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(16.dp))
                Text("Aktivasyon Kodu", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(Modifier.height(8.dp))
                Text("Admin tarafından iletilen 6 haneli kodu girin.", color = TextLight, textAlign = TextAlign.Center, fontSize = 14.sp)

                Spacer(Modifier.height(32.dp))

                OutlinedTextField(
                    value = codeInput, onValueChange = { if (it.length <= 6) codeInput = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    placeholder = { Text("------", fontSize = 20.sp, color = TextLight, letterSpacing = 6.sp, textAlign = TextAlign.Center) },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 20.sp, letterSpacing = 6.sp, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, color = TextDark),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, cursorColor = PrimaryBlue)
                )

                if (errorMessage != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(errorMessage!!, color = ErrorRed, fontSize = 12.sp)
                }

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true; errorMessage = null
                            val vCode = viewModel.checkVerificationCode(codeInput)
                            if (vCode != null && !vCode.isUsed) {
                                val teacher = viewModel.getTeacherById(vCode.teacherId ?: -1)
                                activatedTeacherName = "${teacher?.title} ${teacher?.name} ${teacher?.surname}"
                                step = 2
                            } else { errorMessage = "Geçersiz veya kullanılmış kod!" }
                            isLoading = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    enabled = codeInput.length == 6 && !isLoading
                ) {
                    if (isLoading) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.5.dp)
                    else Text("Doğrula", fontWeight = FontWeight.SemiBold)
                }
            } else {
                Icon(Icons.Default.Person, null, tint = PrimaryBlue, modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(16.dp))
                Text("Hoşgeldiniz", fontSize = 14.sp, color = TextLight)
                Text(activatedTeacherName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextDark)
                Spacer(Modifier.height(8.dp))
                Text("Giriş bilgilerinizi belirleyin.", color = TextLight, fontSize = 14.sp)

                Spacer(Modifier.height(32.dp))

                OutlinedTextField(
                    value = usernameInput, onValueChange = { usernameInput = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Kullanıcı Adı") },
                    leadingIcon = { Icon(Icons.Default.Person, null, tint = TextLight) },
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, focusedLabelColor = PrimaryBlue)
                )

                Spacer(Modifier.height(14.dp))

                OutlinedTextField(
                    value = passwordInput, onValueChange = { passwordInput = it },
                    modifier = Modifier.fillMaxWidth(), singleLine = true,
                    label = { Text("Şifre") },
                    leadingIcon = { Icon(Icons.Default.Lock, null, tint = TextLight) },
                    visualTransformation = PasswordVisualTransformation(),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(focusedContainerColor = BackgroundLight, unfocusedContainerColor = BackgroundLight, focusedBorderColor = PrimaryBlue, unfocusedBorderColor = Color.Transparent, focusedLabelColor = PrimaryBlue)
                )

                if (errorMessage != null) {
                    Spacer(Modifier.height(12.dp))
                    Text(errorMessage!!, color = ErrorRed, fontSize = 12.sp)
                }

                Spacer(Modifier.height(32.dp))

                Button(
                    onClick = {
                        scope.launch {
                            isLoading = true
                            val success = viewModel.activateAccount(codeInput, usernameInput, passwordInput)
                            if (success) onActivationSuccess() else errorMessage = "Hesap oluşturulurken hata!"
                            isLoading = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                    enabled = usernameInput.isNotBlank() && passwordInput.length >= 6 && !isLoading
                ) {
                    if (isLoading) CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.5.dp)
                    else Text("Hesabı Tamamla", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
