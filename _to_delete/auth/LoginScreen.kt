package com.example.skool.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.skool.SkoolApplication
import com.example.skool.data.ApiResult
import com.example.skool.data.BACKEND_BASE_URL
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavController) {
    val context = LocalContext.current
    val app = context.applicationContext as SkoolApplication
    val scope = rememberCoroutineScope()

    var isRegisterMode by remember { mutableStateOf(true) }
    var name by remember { mutableStateOf("") }
    var pin by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf("") }

    var showServerSettings by remember { mutableStateOf(false) }
    var serverUrlInput by remember { mutableStateOf("") }
    var serverSavedMessage by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        serverUrlInput = app.sessionManager.currentServerUrl() ?: BACKEND_BASE_URL
    }

    fun onSubmit() {
        if (name.trim().length < 2) {
            errorText = "Please enter your name (at least 2 letters)."
            return
        }
        if (!pin.matches(Regex("\\d{4,6}"))) {
            errorText = "PIN must be 4-6 digits."
            return
        }
        errorText = ""
        isLoading = true
        scope.launch {
            val result = if (isRegisterMode) {
                app.progressRepository.register(name.trim(), pin)
            } else {
                app.progressRepository.login(name.trim(), pin)
            }
            isLoading = false
            when (result) {
                is ApiResult.Success -> {
                    navController.navigate("dashboard") {
                        popUpTo("login") { inclusive = true }
                    }
                }
                is ApiResult.Failure -> {
                    errorText = result.message
                    // Reaching the server is the most common failure on a physical device
                    // (10.0.2.2 only works on the emulator), so surface the fix right away.
                    if (result.message.contains("reach the server", ignoreCase = true)) {
                        showServerSettings = true
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "School Fun!",
            fontSize = 34.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF333333)
        )
        Text(
            text = if (isRegisterMode) "Create your profile to start" else "Welcome back!",
            fontSize = 16.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Your name") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = pin,
            onValueChange = { if (it.length <= 6) pin = it.filter(Char::isDigit) },
            label = { Text("PIN (4-6 digits)") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth()
        )

        if (errorText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = errorText, color = Color(0xFFD32F2F), fontSize = 14.sp, textAlign = TextAlign.Center)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { onSubmit() },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
            } else {
                Text(if (isRegisterMode) "Create Profile" else "Log In", fontSize = 18.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        TextButton(onClick = { isRegisterMode = !isRegisterMode; errorText = "" }) {
            Text(
                if (isRegisterMode) "Already have a profile? Log in"
                else "New here? Create a profile"
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        TextButton(onClick = { showServerSettings = !showServerSettings }) {
            Text(if (showServerSettings) "Hide server settings" else "Server settings")
        }

        if (showServerSettings) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "On a physical phone, \"10.0.2.2\" only works for the Android " +
                    "emulator. Run the backend on your computer (npm start in the backend " +
                    "folder), find that computer's LAN IP (ipconfig on Windows), and enter " +
                    "it below, e.g. http://192.168.1.20:4000/. Your phone and computer must " +
                    "be on the same Wi-Fi network.",
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = serverUrlInput,
                onValueChange = { serverUrlInput = it; serverSavedMessage = "" },
                label = { Text("Backend server URL") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = {
                    val trimmed = serverUrlInput.trim()
                    if (trimmed.isNotEmpty()) {
                        app.useServerUrl(trimmed)
                        errorText = ""
                        serverSavedMessage = "Saved. Try again."
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save server address")
            }
            if (serverSavedMessage.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(serverSavedMessage, color = Color(0xFF2E7D32), fontSize = 13.sp)
            }
        }
    }
}
