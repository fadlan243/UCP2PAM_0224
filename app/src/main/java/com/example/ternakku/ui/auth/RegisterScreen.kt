package com.example.ternakku.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.NeuButton
import com.example.ternakku.ui.components.NeuHeader
import com.example.ternakku.ui.components.NeuTextField
import com.example.ternakku.ui.theme.Bg
import com.example.ternakku.ui.theme.TextSub

@Composable
fun RegisterScreen(
    onRegisterSuccess: (email: String) -> Unit,
    onBack: () -> Unit,
    vm: AuthViewModel = viewModel(factory = AppViewModelProvider.AuthFactory)
) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    var username by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            if (event is AuthEvent.RegisterSuccess) onRegisterSuccess(event.email)
        }
    }
    LaunchedEffect(state.errorMessage) {
        state.errorMessage?.let {
            snackbar.showSnackbar(it)
            vm.clearError()
        }
    }

    Scaffold(
        containerColor = Bg,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            NeuHeader(title = "Daftar Akun", onBack = onBack)
            Text("Buat Akun", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("Daftar untuk mulai mengelola ternak", fontSize = 13.sp, color = TextSub)

            NeuTextField(
                value = username,
                onValueChange = { username = it },
                label = "Username",
                placeholder = "Minimal 3 karakter, tanpa spasi",
                error = state.usernameError,
                enabled = !state.isLoading
            )
            NeuTextField(
                value = email,
                onValueChange = { email = it },
                label = "Email",
                placeholder = "nama@email.com",
                error = state.emailError,
                enabled = !state.isLoading,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
            )
            NeuTextField(
                value = password,
                onValueChange = { password = it },
                label = "Password",
                placeholder = "Minimal 8 karakter",
                error = state.passwordError,
                enabled = !state.isLoading,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            NeuTextField(
                value = confirm,
                onValueChange = { confirm = it },
                label = "Konfirmasi Password",
                placeholder = "Ulangi password",
                error = state.confirmError,
                enabled = !state.isLoading,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )

            Spacer(Modifier.height(8.dp))
            NeuButton(
                text = "Daftar",
                onClick = { vm.register(username, email, password, confirm) },
                loading = state.isLoading
            )
        }
    }
}