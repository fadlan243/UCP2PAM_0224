@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.ui.hewan

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.ConfirmDialog
import com.example.ternakku.ui.components.ErrorState
import com.example.ternakku.ui.components.LoadingBox
import com.example.ternakku.ui.components.StatusBadge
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
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (state.item != null) {
                        IconButton(onClick = { onEdit(vm.id) }) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
                        IconButton(onClick = { askDelete = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        val item = state.item
        when {
            item != null -> Column(
                Modifier.fillMaxSize().padding(padding).padding(16.dp).verticalScroll(rememberScrollState())
            ) {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.nama, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            StatusBadge(item.status)
                        }
                        HorizontalDivider()
                        DetailRow("Jenis", item.jenis)
                        DetailRow("Tanggal Lahir", Formatters.tanggalIndo(item.tanggalLahir))
                        DetailRow("Harga", Formatters.rupiah(item.harga))
                    }
                }
            }
            state.isLoading -> LoadingBox(Modifier.padding(padding))
            else -> ErrorState(state.errorMessage ?: "Data tidak ditemukan", onRetry = vm::load, modifier = Modifier.padding(padding))
        }
    }

    if (askDelete) {
        ConfirmDialog(
            title = "Hapus Hewan",
            message = "Yakin mau menghapus data ini?",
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
private fun DetailRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyLarge)
    }
}