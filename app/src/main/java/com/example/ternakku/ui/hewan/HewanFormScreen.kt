@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ternakku.ui.hewan

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.data.model.StatusHewan
import com.example.ternakku.ui.AppViewModelProvider
import com.example.ternakku.ui.components.LoadingBox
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
        topBar = {
            TopAppBar(
                title = { Text(if (vm.isEdit) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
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
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OutlinedTextField(
                value = state.nama,
                onValueChange = { input -> if (input.none { it.isDigit() }) vm.onNamaChange(input) },
                label = { Text("Nama Hewan") },
                singleLine = true,
                isError = state.namaError != null,
                supportingText = { Text(state.namaError ?: "Hanya huruf, tanpa angka") },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.jenis,
                onValueChange = { input -> if (input.none { it.isDigit() }) vm.onJenisChange(input) },
                label = { Text("Jenis (contoh: Sapi, Kambing)") },
                singleLine = true,
                isError = state.jenisError != null,
                supportingText = { Text(state.jenisError ?: "Hanya huruf, tanpa angka") },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = if (state.tanggalLahir.isBlank()) "" else Formatters.tanggalIndo(state.tanggalLahir),
                onValueChange = {},
                readOnly = true,
                label = { Text("Tanggal Lahir") },
                isError = state.tanggalError != null,
                supportingText = { state.tanggalError?.let { Text(it) } },
                trailingIcon = {
                    IconButton(onClick = { showDatePicker = true }, enabled = !state.isSaving) {
                        Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal")
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = state.harga,
                onValueChange = { input ->
                    // hanya angka (backend: harga numeric & > 0, kolom INTEGER)
                    if (input.all { it.isDigit() } && input.length <= 10) vm.onHargaChange(input)
                },
                label = { Text("Harga (Rp)") },
                singleLine = true,
                isError = state.hargaError != null,
                supportingText = { state.hargaError?.let { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status", style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = state.status == StatusHewan.TERSEDIA,
                    onClick = { vm.onStatusChange(StatusHewan.TERSEDIA) },
                    label = { Text("Tersedia") }
                )
                FilterChip(
                    selected = state.status == StatusHewan.TERJUAL,
                    onClick = { vm.onStatusChange(StatusHewan.TERJUAL) },
                    label = { Text("Terjual") }
                )
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = vm::save,
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(Modifier.size(22.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text(if (vm.isEdit) "Simpan Perubahan" else "Simpan")
                }
            }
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