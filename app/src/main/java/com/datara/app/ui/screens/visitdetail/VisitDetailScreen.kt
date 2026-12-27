package com.datara.app.ui.screens.visitdetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.datara.app.data.model.VisitDetail
import com.datara.app.ui.components.DetailRow
import com.datara.app.ui.components.EmptyState
import com.datara.app.ui.components.ErrorState
import com.datara.app.ui.components.LoadingState
import com.datara.app.ui.components.SimulationBanner
import com.datara.app.ui.state.UiState
import com.datara.app.ui.util.formatTanggal
import com.datara.app.viewmodel.VisitDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitDetailScreen(
    viewModel: VisitDetailViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Detail Kunjungan") },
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
                message = "Data kunjungan simulasi tidak ditemukan.",
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            )
            is UiState.Success -> VisitDetailContent(
                detail = state.data,
                padding = padding
            )
        }
    }
}

@Composable
private fun VisitDetailContent(
    detail: VisitDetail,
    padding: PaddingValues
) {
    LazyColumn(
        modifier = Modifier
            .padding(padding)
            .fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SimulationBanner() }
        item {
            DetailSection(title = "Informasi Kunjungan") {
                DetailRow("Fasilitas kesehatan", detail.facility.namaFasilitas)
                DetailRow("Jenis fasilitas", detail.facility.jenisFasilitas)
                DetailRow("Lokasi", detail.facility.lokasi)
                DetailRow("Tanggal", formatTanggal(detail.visit.tanggal))
                DetailRow("Ringkasan", detail.visit.ringkasan)
            }
        }
        item {
            DetailSection(title = "Hasil Pemeriksaan") {
                if (detail.records.isEmpty()) {
                    Text(
                        text = "Belum ada catatan pemeriksaan simulasi.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    detail.records.forEach { record ->
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            DetailRow("Keluhan", record.keluhan)
                            DetailRow("Hasil pemeriksaan", record.hasilPemeriksaan)
                            DetailRow("Catatan dokter", record.catatanDokter)
                        }
                    }
                }
            }
        }
        item {
            DetailSection(title = "Informasi Obat") {
                if (detail.medications.isEmpty()) {
                    Text(
                        text = "Tidak ada resep obat pada kunjungan ini.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    detail.medications.forEach { medication ->
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = medication.namaObat,
                                style = MaterialTheme.typography.titleMedium
                            )
                            DetailRow("Dosis", medication.dosis)
                            DetailRow("Instruksi", medication.instruksi)
                        }
                    }
                }
            }
        }
        item {
            Text(
                text = "Informasi ini merupakan data simulasi. Rekam medis asli hanya boleh ditampilkan melalui integrasi resmi dan hak akses yang sah.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DetailSection(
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
