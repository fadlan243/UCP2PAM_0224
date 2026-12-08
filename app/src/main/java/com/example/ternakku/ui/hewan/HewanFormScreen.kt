@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.ui.hewan

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.LoadingBox
import com.example.ternakku.ui.components.NeuButton
import com.example.ternakku.ui.components.NeuHeader
import com.example.ternakku.ui.components.NeuTextField
import com.example.ternakku.ui.theme.Bg
import com.example.ternakku.ui.theme.Green
import com.example.ternakku.ui.theme.Slate
import com.example.ternakku.ui.theme.TextMain
import com.example.ternakku.ui.theme.TextSub
import com.example.ternakku.ui.theme.neuRaised
import com.example.ternakku.util.Formatters

@Composable
fun HewanFormScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    vm: HewanFormViewModel = viewModel(factory = AppViewModelProvider.FormFactory)
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        vm.events.collect { event ->
            if (event is FormEvent.Saved) {
                Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                onSaved()
            }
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
        if (state.isLoading) {
            LoadingBox(Modifier.padding(padding))
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            NeuHeader(title = if (vm.isEdit) "Edit Hewan" else "Tambah Hewan", onBack = onBack)

            NeuTextField(
                value = state.nama,
                onValueChange = { input -> if (input.none { it.isDigit() }) vm.onNamaChange(input) },
                label = "Nama Hewan",
                placeholder = "Hanya huruf, tanpa angka",
                error = state.namaError,
                enabled = !state.isSaving
            )
            NeuTextField(
                value = state.jenis,
                onValueChange = { input -> if (input.none { it.isDigit() }) vm.onJenisChange(input) },
                label = "Jenis",
                placeholder = "Contoh: Sapi, Kambing",
                error = state.jenisError,
                enabled = !state.isSaving
            )
            NeuTextField(
                value = if (state.tanggalLahir.isBlank()) "" else Formatters.tanggalIndo(state.tanggalLahir),
                onValueChange = {},
                label = "Tanggal Lahir",
                placeholder = "Pilih tanggal",
                error = state.tanggalError,
                readOnly = true,
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }, enabled = !state.isSaving) {
                        Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal", tint = Green)
                    }
                }
            )
            NeuTextField(
                value = state.harga,
                onValueChange = { input ->
                    // hanya angka (backend: harga numeric & > 0, kolom INTEGER)
                    if (input.all { it.isDigit() } && input.length <= 10) vm.onHargaChange(input)
                },
                label = "Harga (Rp)",
                placeholder = "0",
                error = state.hargaError,
                enabled = !state.isSaving,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Status", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = TextSub)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatusOption(
                        label = "Tersedia",
                        selected = state.status == StatusHewan.TERSEDIA,
                        enabled = !state.isSaving,
                        onClick = { vm.onStatusChange(StatusHewan.TERSEDIA) },
                        modifier = Modifier.weight(1f)
                    )
                    // Terjual hanya muncul saat mode edit
                    if (vm.isEdit) {
                        StatusOption(
                            label = "Terjual",
                            selected = state.status == StatusHewan.TERJUAL,
                            enabled = !state.isSaving,
                            onClick = { vm.onStatusChange(StatusHewan.TERJUAL) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            NeuButton(
                text = if (vm.isEdit) "Simpan Perubahan" else "Simpan",
                onClick = vm::save,
                enabled = !state.isSaving,
                loading = state.isSaving
            )
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = Formatters.apiDateToMillis(state.tanggalLahir),
            // tanggal lahir tidak boleh di masa depan
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcTimeMillis <= System.currentTimeMillis()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { vm.onTanggalChange(Formatters.millisToApiDate(it)) }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("Batal") } }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun StatusOption(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .height(46.dp)
            .neuRaised(radius = 16.dp, offset = 4.dp, blur = 8.dp, fill = if (selected) Green else Slate)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else TextMain
        )
    }
}