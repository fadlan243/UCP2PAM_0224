@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.ui.hewan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.ConfirmDialog
import com.example.ternakku.ui.components.EmptyState
import com.example.ternakku.ui.components.ErrorState
import com.example.ternakku.ui.components.LoadingBox
import com.example.ternakku.ui.components.StatusBadge
import com.example.ternakku.util.Formatters

@Composable
fun HewanListScreen(
    onAdd: () -> Unit,
    onOpen: (Int) -> Unit,
    onEdit: (Int) -> Unit,
    onLoggedOut: () -> Unit,
    vm: HewanListViewModel = viewModel(factory = AppViewModelProvider.ListFactory)
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val username by vm.username.collectAsStateWithLifecycle(initialValue = null)
    val snackbar = remember { SnackbarHostState() }
    var toDelete by remember { mutableStateOf<HewanDto?>(null) }
    var askLogout by remember { mutableStateOf(false) }

    // Tiap balik ke halaman ini (habis tambah/edit/hapus) data diambil ulang biar selalu sinkron
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.load() }

    LaunchedEffect(Unit) {
        vm.messages.collect { snackbar.showSnackbar(it) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("TernakKu", fontWeight = FontWeight.Bold)
                        if (!username.isNullOrBlank()) {
                            Text("Halo, $username", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { vm.load() }) { Icon(Icons.Default.Refresh, contentDescription = "Refresh") }
                    IconButton(onClick = { askLogout = true }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, contentDescription = "Tambah hewan") }
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {

            OutlinedTextField(
                value = state.query,
                onValueChange = vm::onQueryChange,
                placeholder = { Text("Cari nama atau jenis hewan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { vm.onQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )

            Row(
                Modifier.padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = state.statusFilter == null,
                    onClick = { vm.onStatusFilterChange(null) },
                    label = { Text("Semua") }
                )
                FilterChip(
                    selected = state.statusFilter == StatusHewan.TERSEDIA,
                    onClick = { vm.onStatusFilterChange(StatusHewan.TERSEDIA) },
                    label = { Text("Tersedia") }
                )
                FilterChip(
                    selected = state.statusFilter == StatusHewan.TERJUAL,
                    onClick = { vm.onStatusFilterChange(StatusHewan.TERJUAL) },
                    label = { Text("Terjual") }
                )
            }

            val list = state.filtered
            when {
                state.isLoading && state.items.isEmpty() -> LoadingBox()
                state.errorMessage != null && state.items.isEmpty() ->
                    ErrorState(state.errorMessage.orEmpty(), onRetry = vm::load)
                list.isEmpty() -> EmptyState(
                    if (state.items.isEmpty()) "Belum ada data hewan.\nTekan tombol + untuk menambah."
                    else "Tidak ada hewan yang cocok dengan pencarian."
                )
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(list, key = { it.id }) { item ->
                        HewanItem(
                            item = item,
                            onClick = { onOpen(item.id) },
                            onEdit = { onEdit(item.id) },
                            onDelete = { toDelete = item }
                        )
                    }
                }
            }
        }
    }

    toDelete?.let { item ->
        ConfirmDialog(
            title = "Hapus Hewan",
            message = "Yakin mau menghapus \"${item.nama}\"? Data yang dihapus tidak bisa dikembalikan.",
            confirmText = "Hapus",
            onConfirm = {
                vm.delete(item)
                toDelete = null
            },
            onDismiss = { toDelete = null }
        )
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

@Composable
private fun HewanItem(
    item: HewanDto,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(item.jenis, style = MaterialTheme.typography.bodyMedium)
                Text(
                    Formatters.rupiah(item.harga),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                StatusBadge(item.status)
                Row {
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, contentDescription = "Edit") }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Hapus", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}