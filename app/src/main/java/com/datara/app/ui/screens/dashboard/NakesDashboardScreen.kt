package com.datara.app.ui.screens.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.datara.app.data.repository.ConsentedPatientSummary
import com.datara.app.data.repository.NakesDashboardData
import com.datara.app.ui.components.EmptyState
import com.datara.app.ui.components.ErrorState
import com.datara.app.ui.components.LoadingState
import com.datara.app.ui.components.SimulationBanner
import com.datara.app.ui.state.UiState
import com.datara.app.ui.util.formatTanggal
import com.datara.app.viewmodel.NakesDashboardViewModel

@Composable
fun NakesDashboardScreen(
    viewModel: NakesDashboardViewModel,
    onVisitClick: (String) -> Unit,
    onOpenVisits: (patientId: String, facilityId: String) -> Unit,
    onAddVisit: (patientId: String, facilityId: String) -> Unit,
    onExamineClick: (patientId: String, facilityId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.refresh()
    }

    when (val state = uiState) {
        UiState.Loading -> LoadingState(modifier)
        is UiState.Error -> ErrorState(
            message = state.message,
            onRetry = viewModel::retry,
            modifier = modifier
        )
        UiState.Empty -> NakesEmptyContent(modifier)
        is UiState.Success -> NakesDashboardContent(
            data = state.data,
            onVisitClick = onVisitClick,
            onOpenVisits = onOpenVisits,
            onAddVisit = onAddVisit,
            onExamineClick = onExamineClick,
            modifier = modifier
        )
    }
}

@Composable
private fun NakesEmptyContent(modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SimulationBanner() }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Dashboard Tenaga Kesehatan",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Hanya pasien dengan persetujuan akses data simulasi yang ditampilkan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item { EmptyState("Belum ada pasien yang memberikan persetujuan akses data.", modifier = Modifier.fillMaxWidth()) }
    }
}

@Composable
private fun NakesDashboardContent(
    data: NakesDashboardData,
    onVisitClick: (String) -> Unit,
    onOpenVisits: (patientId: String, facilityId: String) -> Unit,
    onAddVisit: (patientId: String, facilityId: String) -> Unit,
    onExamineClick: (patientId: String, facilityId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { SimulationBanner() }
        item {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Dashboard Tenaga Kesehatan",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Halo, ${data.user.nama}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
            Text(
                text = "Daftar pasien yang memberikan izin berbagi ringkasan data kesehatan simulasi untuk kebutuhan pelayanan.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        items(data.patients, key = { "${it.consent.consentId}-${it.patient.patientId}-${it.facility.facilityId}" }) { item ->
            ConsentedPatientCard(
                item = item,
                onVisitClick = onVisitClick,
                onOpenVisits = onOpenVisits,
                onAddVisit = onAddVisit,
                onExamineClick = onExamineClick
            )
        }
        item {
            Text(
                text = "Data simulasi. Akses hanya diberikan sesuai persetujuan pasien dan bukan pengganti rekam medis resmi.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ConsentedPatientCard(
    item: ConsentedPatientSummary,
    onVisitClick: (String) -> Unit,
    onOpenVisits: (patientId: String, facilityId: String) -> Unit,
    onAddVisit: (patientId: String, facilityId: String) -> Unit,
    onExamineClick: (patientId: String, facilityId: String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.patientUser.nama,
                    style = MaterialTheme.typography.titleMedium
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Izin aktif",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text(
                text = "${item.patient.patientId} • ${item.facility.namaFasilitas} (${item.facility.jenisFasilitas})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Izin diperbarui ${formatTanggal(item.consent.updatedAt)} (Data Simulasi)",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            val visit = item.latestVisit
            if (visit == null) {
                Text(
                    text = "Belum ada kunjungan simulasi di fasilitas ini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "${formatTanggal(visit.visit.tanggal)} • ${visit.visit.ringkasan}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = {
                    onOpenVisits(item.patient.patientId, item.facility.facilityId)
                }) {
                    Text("Semua Kunjungan")
                }
                if (visit != null) {
                    TextButton(onClick = { onVisitClick(visit.visit.visitId) }) {
                        Text("Lihat Detail")
                    }
                }
            }
            OutlinedButton(
                onClick = {
                    onAddVisit(item.patient.patientId, item.facility.facilityId)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Tambah Kunjungan Simulasi")
            }
            OutlinedButton(
                onClick = {
                    onExamineClick(item.patient.patientId, item.facility.facilityId)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Catat Pemeriksaan")
            }
        }
    }
}
