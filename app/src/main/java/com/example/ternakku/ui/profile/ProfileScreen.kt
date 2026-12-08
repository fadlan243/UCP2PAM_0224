package com.example.ternakku.ui.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.ConfirmDialog
import com.example.ternakku.ui.components.InitialAvatar
import com.example.ternakku.ui.components.NeuButton
import com.example.ternakku.ui.components.NeuTextField
import com.example.ternakku.ui.hewan.HewanListViewModel
import com.example.ternakku.ui.theme.Bg
import com.example.ternakku.ui.theme.Red
import com.example.ternakku.ui.theme.TextSub
import com.example.ternakku.ui.theme.neuRaised

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onLoggedOut: () -> Unit,
    vm: HewanListViewModel = viewModel(factory = AppViewModelProvider.ListFactory)
) {
    val username by vm.username.collectAsStateWithLifecycle(initialValue = null)
    var askLogout by remember { mutableStateOf(false) }

    Scaffold(containerColor = Bg) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Box(
                    Modifier
                        .size(52.dp)
                        .neuRaised(radius = 16.dp, offset = 5.dp, blur = 10.dp)
                        .clip(CircleShape)
                        .clickable(role = Role.Button, onClickLabel = "Kembali", onClick = onBack),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                }
                Text("Profil Saya", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
            }

            Column(
                Modifier.padding(top = 16.dp).fillMaxWidthCentered(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                InitialAvatar(name = username, size = 110.dp)
                Text(
                    username?.takeIf { it.isNotBlank() } ?: "Peternak",
                    fontSize = 24.sp, fontWeight = FontWeight.Bold
                )
                Text("Peternak", fontSize = 13.sp, color = TextSub)
            }

            NeuTextField(
                value = username.orEmpty(),
                onValueChange = {},
                label = "Username",
                readOnly = true
            )

            Spacer(Modifier.weight(1f))
            NeuButton(text = "Keluar", onClick = { askLogout = true }, color = Red)
            Spacer(Modifier.height(8.dp))
        }
    }

    if (askLogout) {
        ConfirmDialog(
            title = "Logout",
            message = "Yakin mau keluar dari akun?",
            confirmText = "Keluar",
            onConfirm = {
                askLogout = false
                vm.logout(onLoggedOut)
            },
            onDismiss = { askLogout = false }
        )
    }
}

private fun Modifier.fillMaxWidthCentered(): Modifier = this.then(Modifier.fillMaxWidth())