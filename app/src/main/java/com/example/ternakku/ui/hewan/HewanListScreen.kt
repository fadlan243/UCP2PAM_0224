@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.ui.hewan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.EmptyState
import com.example.ternakku.ui.components.ErrorState
import com.example.ternakku.ui.components.InitialAvatar
import com.example.ternakku.ui.components.LoadingBox
import com.example.ternakku.ui.components.NeuTextField
import com.example.ternakku.ui.components.StatusBadge
import com.example.ternakku.ui.components.StockCompareCard
import com.example.ternakku.ui.theme.Bg
import com.example.ternakku.ui.theme.Blue
import com.example.ternakku.ui.theme.Green
import com.example.ternakku.ui.theme.TextSub
import com.example.ternakku.ui.theme.neuInset
import com.example.ternakku.ui.theme.neuRaised
import com.example.ternakku.util.Formatters

@Composable
fun HewanListScreen(
    onAdd: () -> Unit,
    onOpen: (Int) -> Unit,
    @Suppress("UNUSED_PARAMETER") onEdit: (Int) -> Unit,
    onProfile: () -> Unit,
    onLoggedOut: () -> Unit,
    vm: HewanListViewModel = viewModel(factory = AppViewModelProvider.ListFactory)
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val username by vm.username.collectAsStateWithLifecycle(initialValue = null)
    val snackbar = remember { SnackbarHostState() }

    // Tiap balik ke halaman ini data diambil ulang biar selalu sinkron
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.load() }

    LaunchedEffect(Unit) {
        vm.messages.collect { snackbar.showSnackbar(it) }
    }

    Scaffold(
        containerColor = Bg,
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = { NeuBottomBar(onAdd = onAdd, onProfile = onProfile) }
    ) { padding ->
        val list = state.filtered

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    InitialAvatar(name = username)
                    Column(Modifier.weight(1f)) {
                        Text("Selamat datang,", fontSize = 13.sp, color = TextSub)
                        Text(
                            username?.takeIf { it.isNotBlank() } ?: "Peternak",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Box(
                        Modifier
                            .size(48.dp)
                            .neuRaised(radius = 24.dp, offset = 5.dp, blur = 10.dp, fill = Blue)
                            .clip(CircleShape)
                            .clickable(
                                role = Role.Button,
                                onClickLabel = "Buka profil",
                                onClick = onProfile
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = "Buka profil",
                            tint = Color.White
                        )
                    }
                }
            }

            item {
                Text(
                    "Katalog Hewan",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                NeuTextField(
                    value = state.query,
                    onValueChange = vm::onQueryChange,
                    placeholder = "Cari nama atau jenis hewan...",
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.query.isNotEmpty()) {
                            IconButton(onClick = { vm.onQueryChange("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                            }
                        }
                    }
                )
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChip(
                        "Semua",
                        state.statusFilter == null
                    ) { vm.onStatusFilterChange(null) }
                    StatusChip("Tersedia", state.statusFilter == StatusHewan.TERSEDIA) {
                        vm.onStatusFilterChange(StatusHewan.TERSEDIA)
                    }
                    StatusChip("Terjual", state.statusFilter == StatusHewan.TERJUAL) {
                        vm.onStatusFilterChange(StatusHewan.TERJUAL)
                    }
                }
            }

            // Isi: loading / error / kosong / daftar
            when {
                state.isLoading && state.items.isEmpty() -> item {
                    Box(
                        Modifier.fillParentMaxWidth().height(280.dp),
                        Alignment.Center
                    ) { LoadingBox() }
                }

                state.errorMessage != null && state.items.isEmpty() -> item {
                    Box(Modifier.fillParentMaxWidth().height(280.dp), Alignment.Center) {
                        ErrorState(state.errorMessage.orEmpty(), onRetry = vm::load)
                    }
                }

                list.isEmpty() -> item {
                    Box(Modifier.fillParentMaxWidth().height(280.dp), Alignment.Center) {
                        EmptyState(
                            if (state.items.isEmpty()) "Belum ada data hewan.\nTekan menu Tambah untuk menambah."
                            else "Tidak ada hewan yang cocok dengan pencarian."
                        )
                    }
                }

                else -> {
                    items(list, key = { it.id }) { item ->
                        HewanItem(
                            item = item,
                            onClick = { onOpen(item.id) },
                            modifier = Modifier.animateItem()   // animasi saat filter/hapus
                        )
                    }
                    item { StockCompareCard(data = state.stokTersedia) }
                }
            }
        }
    }
}

@Composable
private fun StatusChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Bg,
            selectedContainerColor = Green,
            selectedLabelColor = Color.White
        )
    )
}

@Composable
private fun HewanItem(item: HewanDto, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .neuRaised(radius = 22.dp, offset = 6.dp, blur = 12.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Box(
            Modifier.size(52.dp).neuInset(),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Pets, contentDescription = null, tint = Green)
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(item.nama, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Text(item.jenis, fontSize = 13.sp, color = TextSub)
            Text(
                Formatters.rupiah(item.harga),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = Green
            )
        }
        StatusBadge(item.status)
    }
}

@Composable
private fun NeuBottomBar(onAdd: () -> Unit, onProfile: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .navigationBarsPadding()          // <- angkat bar di atas tombol sistem
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .neuRaised(radius = 24.dp, offset = 6.dp, blur = 12.dp)
            .height(68.dp),
        horizontalArrangement = Arrangement.SpaceAround,
        verticalAlignment = Alignment.CenterVertically
    ) {
        BottomItem("Katalog", Icons.AutoMirrored.Filled.List, selected = true, onClick = {})
        BottomItem("Tambah", Icons.Default.Add, selected = false, onClick = onAdd)
        BottomItem("Profil", Icons.Default.Person, selected = false, onClick = onProfile)
    }
}

@Composable
private fun BottomItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    val tint = if (selected) Green else TextSub
    Column(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(role = Role.Tab, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icon, contentDescription = null, tint = tint)
        Text(label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = tint)
    }
}