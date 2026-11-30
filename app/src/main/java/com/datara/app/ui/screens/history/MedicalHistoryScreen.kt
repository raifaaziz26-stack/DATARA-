package com.datara.app.ui.screens.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.datara.app.data.model.VisitSummary
import com.datara.app.ui.components.EmptyState
import com.datara.app.ui.components.SimulationBanner
import com.datara.app.ui.components.VisitCard

@Composable
fun MedicalHistoryScreen(
    visits: List<VisitSummary>,
    onVisitClick: (String) -> Unit,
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
                    text = "Riwayat Medis",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "Daftar kunjungan dari fasilitas kesehatan simulasi",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (visits.isEmpty()) {
            item { EmptyState("Belum ada data kunjungan simulasi.") }
        } else {
            items(visits, key = { it.visit.visitId }) { summary ->
                VisitCard(
                    summary = summary,
                    onClick = { onVisitClick(summary.visit.visitId) }
                )
            }
        }
        item {
            Text(
                text = "Data simulasi. Daftar ini bukan rekam medis resmi.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
