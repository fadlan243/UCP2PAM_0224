package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.ternakku.data.local.TokenManager
import com.example.ternakku.ui.components.LoadingBox
import com.example.ternakku.ui.navigation.AppNavHost
import com.example.ternakku.ui.navigation.Routes
// PENTING: ini theme bawaan project kamu (ui/theme/Theme.kt). Nama fungsinya = "<NamaProject>Theme".
// Kalau project kamu bernama UCP2PAM, ganti jadi: import com.example.ternakku.ui.theme.UCP2PAMTheme
import com.example.ternakku.ui.theme.TernakKuTheme
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val container = (application as TernakApplication).container
        val freshLaunch = savedInstanceState == null

        setContent {
            TernakKuTheme { // <- sesuaikan dengan nama theme bawaan kamu
                Surface(Modifier.fillMaxSize()) {
                    AppRoot(container.tokenManager, freshLaunch)
                }
            }
        }
    }
}

@Composable
private fun AppRoot(tokenManager: TokenManager, freshLaunch: Boolean) {
    var startDestination by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (startDestination == null) {
            // app dibuka dari awal -> hapus sesi lama, user wajib login lagi
            if (freshLaunch) tokenManager.clear()
            startDestination = Routes.LOGIN
        }
    }

    startDestination?.let { AppNavHost(it) } ?: LoadingBox()
}