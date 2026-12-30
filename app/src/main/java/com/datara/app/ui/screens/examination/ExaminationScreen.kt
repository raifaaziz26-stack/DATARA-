package com.datara.app.ui.screens.examination

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.datara.app.ui.components.DetailRow
import com.datara.app.ui.components.ErrorState
import com.datara.app.ui.components.LoadingState
import com.datara.app.ui.components.PatientAlertBanner
import com.datara.app.ui.components.SimulationBanner
import com.datara.app.viewmodel.ExaminationUiState
import com.datara.app.viewmodel.ExaminationViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExaminationScreen(
    viewModel: ExaminationViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSuccess) {
        if (state.isSuccess) {
            viewModel.consumeSuccess()
            onSaved()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Catat Pemeriksaan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        when {
            state.isLoading -> LoadingState(Modifier.padding(padding))
            state.loadError != null -> ErrorState(
                message = state.loadError ?: "Gagal memuat data pasien.",
                onRetry = viewModel::retry,
                modifier = Modifier.padding(padding)
            )
            else -> ExaminationContent(
                state = state,
                padding = Modifier.padding(padding),
                viewModel = viewModel,
                onBack = onBack
            )
        }
    }
}

@Composable
private fun ExaminationContent(
    state: ExaminationUiState,
    padding: Modifier,
    viewModel: ExaminationViewModel,
    onBack: () -> Unit
) {
    Column(
        modifier = padding
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SimulationBanner()
        PatientAlertBanner(
            alergi = state.alergi,
            kondisiKhusus = state.kondisiKhusus
        )
        Text(
            text = "Form Input Rekam Medis",
            style = MaterialTheme.typography.headlineMedium
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DetailRow("Pasien", state.patientName)
                DetailRow("ID pasien", state.patientId)
                DetailRow("Fasilitas", state.facilityName)
                DetailRow("ID fasilitas", state.facilityId)
            }
        }

        FormSection(title = "Keluhan Utama") {
            FormField(
                value = state.keluhan,
                onValueChange = viewModel::onKeluhanChange,
                label = "Keluhan utama",
                enabled = !state.isSubmitting,
                minLines = 2
            )
        }
        FormSection(title = "Hasil Pemeriksaan (Suhu/Tensi/Diagnosa)") {
            FormField(
                value = state.hasilPemeriksaan,
                onValueChange = viewModel::onHasilPemeriksaanChange,
                label = "Hasil pemeriksaan",
                enabled = !state.isSubmitting,
                minLines = 2
            )
        }
        FormSection(title = "Catatan Dokter") {
            FormField(
                value = state.catatanDokter,
                onValueChange = viewModel::onCatatanDokterChange,
                label = "Catatan dokter",
                enabled = !state.isSubmitting,
                minLines = 2
            )
        }
        FormSection(title = "⚡ Resep Cepat / Templat Dokter") {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ExaminationViewModel.PRESCRIPTION_TEMPLATES) { template ->
                    AssistChip(
                        onClick = { viewModel.applyPrescriptionTemplate(template) },
                        label = { Text(template.label) },
                        enabled = !state.isSubmitting
                    )
                }
            }
        }
        FormSection(title = "Resep Obat (Opsional)") {
            Text(
                text = "Kosongkan seluruh kolom obat jika tidak ada resep.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            FormField(
                value = state.namaObat,
                onValueChange = viewModel::onNamaObatChange,
                label = "Nama obat",
                enabled = !state.isSubmitting,
                singleLine = true
            )
            FormField(
                value = state.dosis,
                onValueChange = viewModel::onDosisChange,
                label = "Dosis",
                enabled = !state.isSubmitting,
                singleLine = true
            )
            FormField(
                value = state.instruksi,
                onValueChange = viewModel::onInstruksiChange,
                label = "Aturan minum / instruksi",
                enabled = !state.isSubmitting,
                minLines = 2
            )
        }

        state.error?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = viewModel::submit,
            enabled = !state.isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (state.isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Simpan Rekam Medis")
            }
        }
        OutlinedButton(
            onClick = onBack,
            enabled = !state.isSubmitting,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Kembali")
        }
        Text(
            text = "Data simulasi. Aplikasi ini bukan pengganti rekam medis resmi atau SATUSEHAT.",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun FormSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                content = content
            )
        }
    }
}

@Composable
private fun FormField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean,
    singleLine: Boolean = false,
    minLines: Int = 1
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        enabled = enabled,
        singleLine = singleLine,
        minLines = minLines
    )
}
