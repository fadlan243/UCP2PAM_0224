package com.example.ternakku.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.ui.theme.*

@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(color = Green)
    }
}

@Composable
fun EmptyState(message: String) {
    Box(Modifier.fillMaxSize().padding(32.dp), contentAlignment = Alignment.Center) {
        Text(message, color = TextSub, textAlign = TextAlign.Center, fontSize = 14.sp)
    }
}

@Composable
fun ErrorState(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, color = Red, textAlign = TextAlign.Center, fontSize = 14.sp)
        Spacer(Modifier.height(16.dp))
        NeuButton(text = "Coba Lagi", onClick = onRetry, modifier = Modifier.width(180.dp))
    }
}

@Composable
fun StatusBadge(status: String?) {
    val tersedia = status.equals(StatusHewan.TERSEDIA, ignoreCase = true)
    Text(
        text = if (tersedia) "Tersedia" else "Terjual",
        color = if (tersedia) Color.White else TextMain,
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .background(if (tersedia) Green else Slate, RoundedCornerShape(50))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Bg,
        shape = RoundedCornerShape(24.dp),
        title = { Text(title, fontWeight = FontWeight.Bold, color = TextMain) },
        text = { Text(message, color = TextSub, fontSize = 14.sp) },
        confirmButton = {
            NeuButton(text = confirmText, onClick = onConfirm, color = Red, modifier = Modifier.width(110.dp))
        },
        dismissButton = {
            NeuButton(text = "Batal", onClick = onDismiss, color = Slate, modifier = Modifier.width(110.dp))
        }
    )
}