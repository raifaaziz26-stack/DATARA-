package com.datara.app.ui.screens.nakesvisits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.datara.app.ui.components.EmptyState
import com.datara.app.ui.components.ErrorState
import com.datara.app.ui.components.LoadingState
import com.datara.app.ui.components.SimulationBanner
import com.datara.app.ui.components.VisitCard
import com.datara.app.ui.state.UiState
import com.datara.app.viewmodel.NakesVisitsData
import com.datara.app.viewmodel.NakesVisitsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NakesVisitsScreen(
    viewModel: NakesVisitsViewModel,
    onBack: () -> Unit,
    onVisitClick: (String) -> Unit,
    onAddVisit: (patientId: String, facilityId: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.refresh()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Kunjungan Pasien") },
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
                message = "Data kunjungan simulasi tidak tersedia.",
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            )
            is UiState.Success -> NakesVisitsContent(
                data = state.data,
                padding = padding,
                onVisitClick = onVisitClick,
                onAddVisit = onAddVisit
            )
        }
    }
}

@Composable
private fun NakesVisitsContent(
    data: NakesVisitsData,
    padding: PaddingValues,
    onVisitClick: (String) -> Unit,
    onAddVisit: (patientId: String, facilityId: String) -> Unit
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
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = data.patientUser.nama,
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Pasien simulasi • ${data.patient.patientId}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item {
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
                    Text(
                        text = data.facility.namaFasilitas,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${data.facility.jenisFasilitas} • ${data.facility.lokasi}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Kunjungan di fasilitas ini hanya dapat dikelola selama persetujuan akses pasien aktif.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = {
                            onAddVisit(data.patient.patientId, data.facility.facilityId)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Tambah Kunjungan Simulasi")
                    }
                }
            }
        }
        item {
            Text(
                text = "Riwayat kunjungan simulasi (${data.visits.size})",
                style = MaterialTheme.typography.titleLarge
            )
        }
        if (data.visits.isEmpty()) {
            item {
                EmptyState(
                    message = "Belum ada kunjungan simulasi di fasilitas ini.",
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            items(data.visits, key = { it.visit.visitId }) { summary ->
                VisitCard(
                    summary = summary,
                    onClick = { onVisitClick(summary.visit.visitId) }
                )
            }
        }
        item {
            Text(
                text = "Data simulasi. Perubahan hanya tersimpan di perangkat ini dan bukan rekam medis resmi.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
