package com.example.ternakku.ui.hewan

import android.widget.Toast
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.ConfirmDialog
import com.example.ternakku.ui.components.ErrorState
import com.example.ternakku.ui.components.LoadingBox
import com.example.ternakku.ui.components.NeuButton
import com.example.ternakku.ui.components.NeuHeader
import com.example.ternakku.ui.components.StatusBadge
import com.example.ternakku.ui.theme.Bg
import com.example.ternakku.ui.theme.Green
import com.example.ternakku.ui.theme.Red
import com.example.ternakku.ui.theme.Slate
import com.example.ternakku.ui.theme.TextSub
import com.example.ternakku.ui.theme.neuInset
import com.example.ternakku.ui.theme.neuRaised
import com.example.ternakku.util.Formatters

@Composable
fun HewanDetailScreen(
    onBack: () -> Unit,
    onEdit: (Int) -> Unit,
    onDeleted: () -> Unit,
    vm: HewanDetailViewModel = viewModel(factory = AppViewModelProvider.DetailFactory)
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var askDelete by remember { mutableStateOf(false) }

    // reload tiap resume, jadi setelah edit datanya langsung update
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.load() }

    LaunchedEffect(Unit) {
        vm.deleted.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            onDeleted()
        }
    }
    LaunchedEffect(Unit) {
        vm.messages.collect { snackbar.showSnackbar(it) }
    }

    Scaffold(
        containerColor = Bg,
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val item = state.item
        when {
            item != null -> Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 24.dp, vertical = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                NeuHeader(title = "Detail Hewan", onBack = onBack)

                Box(
                    Modifier.fillMaxWidth().height(170.dp).neuRaised(radius = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Pets, contentDescription = null, tint = Green, modifier = Modifier.size(80.dp))
                }

                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        item.nama,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f).padding(end = 12.dp)
                    )
                    StatusBadge(item.status)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    InfoBox("Jenis", item.jenis, Modifier.weight(1f))
                    InfoBox("Tanggal Lahir", Formatters.tanggalIndo(item.tanggalLahir), Modifier.weight(1f))
                }
                InfoBox("Harga", Formatters.rupiah(item.harga), Modifier.fillMaxWidth())

                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    NeuButton(text = "Edit", onClick = { onEdit(vm.id) }, modifier = Modifier.weight(1f))
                    NeuButton(text = "Hapus", onClick = { askDelete = true }, color = Red, modifier = Modifier.weight(1f))
                }
            }
            state.isLoading -> LoadingBox(Modifier.padding(padding))
            else -> ErrorState(
                state.errorMessage ?: "Data tidak ditemukan",
                onRetry = vm::load,
                modifier = Modifier.padding(padding)
            )
        }
    }

    if (askDelete) {
        ConfirmDialog(
            title = "Hapus Hewan",
            message = "Yakin mau menghapus data ini? Data yang dihapus tidak bisa dikembalikan.",
            confirmText = "Hapus",
            onConfirm = {
                askDelete = false
                vm.delete()
            },
            onDismiss = { askDelete = false }
        )
    }
}

@Composable
private fun InfoBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier.neuInset(fill = Slate.copy(alpha = 0.4f)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(label, fontSize = 12.sp, color = TextSub)
        Text(value, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
    }
}