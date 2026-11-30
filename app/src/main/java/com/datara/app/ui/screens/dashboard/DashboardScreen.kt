package com.datara.app.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.datara.app.data.model.Patient
import com.datara.app.data.model.User
import com.datara.app.data.model.VisitSummary
import com.datara.app.ui.components.EmptyState
import com.datara.app.ui.components.SimulationBanner
import com.datara.app.ui.components.VisitCard

@Composable
fun DashboardScreen(
    user: User,
    patient: Patient,
    visits: List<VisitSummary>,
    onVisitClick: (String) -> Unit,
    onOpenHistory: () -> Unit,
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
                    text = "Selamat datang,",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = user.nama,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Pasien simulasi • ${patient.patientId}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        item { SummaryCard(visits) }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Riwayat terbaru",
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(onClick = onOpenHistory) {
                    Text("Lihat semua")
                }
            }
        }
        if (visits.isEmpty()) {
            item { EmptyState("Belum ada data kunjungan simulasi.") }
        } else {
            items(visits.take(2), key = { it.visit.visitId }) { summary ->
                VisitCard(
                    summary = summary,
                    onClick = { onVisitClick(summary.visit.visitId) }
                )
            }
        }
        item {
            Text(
                text = "Catatan: data pada aplikasi ini adalah data simulasi. DATARA bukan alat diagnosis otomatis.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SummaryCard(visits: List<VisitSummary>) {
    val facilityCount = visits.map { it.facility.facilityId }.distinct().size
    val laboratoryCount = visits.count { it.facility.jenisFasilitas.contains("Laboratorium", ignoreCase = true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "RINGKASAN KESEHATAN",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f)
            )
            Text(
                text = "Riwayat kesehatan Anda",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
            Text(
                text = "Informasi dari fasilitas kesehatan simulasi",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SummaryPill(visits.size.toString(), "Kunjungan")
                SummaryPill(facilityCount.toString(), "Fasilitas")
                SummaryPill(laboratoryCount.toString(), "Lab")
            }
        }
    }
}

@Composable
private fun SummaryPill(value: String, label: String) {
    Column(
        modifier = Modifier
            .background(Color.White.copy(alpha = 0.16f), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White
        )
    }
}
