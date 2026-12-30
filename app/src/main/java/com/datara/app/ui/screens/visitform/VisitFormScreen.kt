package com.datara.app.ui.screens.visitform

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.datara.app.ui.components.EmptyState
import com.datara.app.ui.components.ErrorState
import com.datara.app.ui.components.LoadingState
import com.datara.app.ui.components.SimulationBanner
import com.datara.app.ui.state.UiState
import com.datara.app.viewmodel.VisitFormState
import com.datara.app.viewmodel.VisitFormViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitFormScreen(
    viewModel: VisitFormViewModel,
    onBack: () -> Unit,
    onSaved: (visitId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val successData = (uiState as? UiState.Success)?.data

    LaunchedEffect(successData?.savedVisitId) {
        val savedVisitId = successData?.savedVisitId
        if (savedVisitId != null) {
            viewModel.consumeSaved()
            onSaved(savedVisitId)
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        if (successData?.context?.isEdit == true) {
                            "Edit Kunjungan Simulasi"
                        } else {
                            "Tambah Kunjungan Simulasi"
                        }
                    )
                },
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
        when (val state = uiState) {
            UiState.Loading -> LoadingState(Modifier.padding(padding))
            is UiState.Error -> ErrorState(
                message = state.message,
                onRetry = viewModel::retry,
                modifier = Modifier.padding(padding)
            )
            UiState.Empty -> EmptyState(
                message = "Form kunjungan simulasi tidak tersedia.",
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            )
            is UiState.Success -> VisitFormContent(
                state = state.data,
                padding = padding,
                viewModel = viewModel,
                onCancel = onBack
            )
        }
    }
}

@Composable
private fun VisitFormContent(
    state: VisitFormState,
    padding: PaddingValues,
    viewModel: VisitFormViewModel,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(padding)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SimulationBanner()
        Text(
            text = if (state.context.isEdit) {
                "Edit Kunjungan Simulasi"
            } else {
                "Tambah Kunjungan Simulasi"
            },
            style = MaterialTheme.typography.headlineMedium
        )
        Text(
            text = "Data yang disimpan adalah data simulasi dan akan terlihat di riwayat pasien.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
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
                DetailRow("Pasien", state.context.patientName)
                DetailRow("ID pasien", state.context.patientId)
                DetailRow("Fasilitas", state.context.facilityName)
                DetailRow("ID fasilitas", state.context.facilityId)
            }
        }

        FormSection(title = "Informasi Kunjungan") {
            VisitTextField(
                value = state.tanggal,
                onValueChange = viewModel::onTanggalChange,
                label = "Tanggal (YYYY-MM-DD)",
                error = state.errors.tanggal,
                enabled = !state.isSaving,
                singleLine = true
            )
            VisitTextField(
                value = state.ringkasan,
                onValueChange = viewModel::onRingkasanChange,
                label = "Ringkasan kunjungan",
                error = state.errors.ringkasan,
                enabled = !state.isSaving,
                minLines = 2
            )
        }

        FormSection(title = "Hasil Pemeriksaan") {
            VisitTextField(
                value = state.keluhan,
                onValueChange = viewModel::onKeluhanChange,
                label = "Keluhan",
                error = state.errors.keluhan,
                enabled = !state.isSaving,
                minLines = 2
            )
            VisitTextField(
                value = state.hasilPemeriksaan,
                onValueChange = viewModel::onHasilPemeriksaanChange,
                label = "Hasil pemeriksaan",
                error = state.errors.hasilPemeriksaan,
                enabled = !state.isSaving,
                minLines = 2
            )
            VisitTextField(
                value = state.catatanDokter,
                onValueChange = viewModel::onCatatanDokterChange,
                label = "Catatan dokter",
                error = state.errors.catatanDokter,
                enabled = !state.isSaving,
                minLines = 2
            )
        }

        FormSection(title = "Obat (Opsional)") {
            Text(
                text = "Kosongkan seluruh kolom obat jika tidak ada resep pada kunjungan ini.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            VisitTextField(
                value = state.namaObat,
                onValueChange = viewModel::onNamaObatChange,
                label = "Nama obat",
                error = null,
                enabled = !state.isSaving,
                singleLine = true
            )
            VisitTextField(
                value = state.dosis,
                onValueChange = viewModel::onDosisChange,
                label = "Dosis",
                error = null,
                enabled = !state.isSaving,
                singleLine = true
            )
            VisitTextField(
                value = state.instruksiObat,
                onValueChange = viewModel::onInstruksiObatChange,
                label = "Instruksi",
                error = null,
                enabled = !state.isSaving,
                minLines = 2
            )
            state.errors.obat?.let { message ->
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        state.saveError?.let { message ->
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = viewModel::submit,
            enabled = !state.isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(
                    if (state.context.isEdit) {
                        "Simpan Perubahan"
                    } else {
                        "Simpan Kunjungan Simulasi"
                    }
                )
            }
        }
        OutlinedButton(
            onClick = onCancel,
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Batal")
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
private fun VisitTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    error: String?,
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
        isError = error != null,
        singleLine = singleLine,
        minLines = minLines,
        supportingText = if (error != null) {
            { Text(error) }
        } else {
            null
        }
    )
}
