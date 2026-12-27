package com.datara.app.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.datara.app.data.repository.ProfileData
import com.datara.app.ui.components.DetailRow
import com.datara.app.ui.components.EmptyState
import com.datara.app.ui.components.ErrorState
import com.datara.app.ui.components.LoadingState
import com.datara.app.ui.components.SimulationBanner
import com.datara.app.ui.state.UiState
import com.datara.app.ui.util.formatTanggal
import com.datara.app.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onLogout: () -> Unit,
    onOpenConsent: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (val state = uiState) {
        UiState.Loading -> LoadingState(modifier)
        is UiState.Error -> ErrorState(
            message = state.message,
            onRetry = viewModel::retry,
            modifier = modifier
        )
        UiState.Empty -> EmptyState(
            message = "Profil simulasi tidak tersedia.",
            modifier = modifier
        )
        is UiState.Success -> ProfileContent(
            data = state.data,
            onLogout = onLogout,
            onOpenConsent = onOpenConsent,
            modifier = modifier
        )
    }
}

@Composable
private fun ProfileContent(
    data: ProfileData,
    onLogout: () -> Unit,
    onOpenConsent: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SimulationBanner()
        Text(
            text = "Profil Saya",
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
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                DetailRow("Nama lengkap", data.user.nama)
                DetailRow("Email", data.user.email)
                data.patient?.let { patient ->
                    DetailRow("Tanggal lahir", formatTanggal(patient.tanggalLahir))
                    DetailRow("Alamat", patient.alamat)
                }
                DetailRow("Peran", roleLabel(data.user.role))
            }
        }
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Status prototipe",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Data pada aplikasi ini adalah data simulasi. DATARA adalah aplikasi pendukung, bukan pengganti SATUSEHAT atau alat diagnosis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (data.user.role == "PASIEN" && onOpenConsent != null) {
            Button(
                onClick = onOpenConsent,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Persetujuan Akses Data")
            }
        }
        Spacer(Modifier.height(4.dp))
        OutlinedButton(
            onClick = onLogout,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Keluar")
        }
    }
}

private fun roleLabel(role: String): String {
    return when (role) {
        "PASIEN" -> "Pasien (mode demonstrasi)"
        "NAKES" -> "Tenaga kesehatan (mode demonstrasi)"
        "ADMIN" -> "Administrator (mode demonstrasi)"
        else -> role
    }
}
