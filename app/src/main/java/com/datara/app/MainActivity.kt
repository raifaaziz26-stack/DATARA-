package com.datara.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Blue = Color(0xFF1769AA)
private val PaleBlue = Color(0xFFEAF3FB)
private val Ink = Color(0xFF19324D)
private val Muted = Color(0xFF6B7C8F)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { DataraApp() }
    }
}

data class MedicalVisit(
    val date: String,
    val facility: String,
    val doctor: String,
    val summary: String,
    val category: String
)

private val sampleVisits = listOf(
    MedicalVisit("12 November 2026", "Klinik Sehat Sentosa", "dr. Andi Pratama", "Konsultasi kesehatan umum", "Pemeriksaan"),
    MedicalVisit("03 September 2026", "RS Harapan Bangsa", "dr. Maya Putri", "Pemeriksaan tekanan darah", "Pemeriksaan"),
    MedicalVisit("18 Juli 2026", "Laboratorium Medika", "Petugas Laboratorium", "Pemeriksaan darah lengkap", "Laboratorium")
)

@Composable
fun DataraApp() {
    var loggedIn by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) }
    var selectedVisit by remember { mutableStateOf<MedicalVisit?>(null) }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Blue,
            secondary = Color(0xFF4A90C2),
            background = Color(0xFFF6F8FB),
            surface = Color.White
        )
    ) {
        Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFFF6F8FB)) {
            when {
                !loggedIn -> LoginScreen(onLogin = { loggedIn = true })
                selectedVisit != null -> VisitDetailScreen(
                    visit = selectedVisit!!,
                    onBack = { selectedVisit = null }
                )
                else -> MainShell(
                    selectedTab = selectedTab,
                    onTabSelected = { selectedTab = it },
                    onLogout = { loggedIn = false; selectedTab = 0 },
                    onVisitSelected = { selectedVisit = it }
                )
            }
        }
    }
}

@Composable
private fun LoginScreen(onLogin: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(82.dp).background(Blue, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.MedicalServices, contentDescription = null, tint = Color.White, modifier = Modifier.size(42.dp))
        }
        Spacer(Modifier.height(18.dp))
        Text("DATARA", fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Blue)
        Text("Satu Data Kesehatan, Terhubung", color = Muted)
        Spacer(Modifier.height(36.dp))
        var email by remember { mutableStateOf("") }
        var password by remember { mutableStateOf("") }
        OutlinedTextField(
            value = email, onValueChange = { email = it },
            label = { Text("Email") }, leadingIcon = { Icon(Icons.Default.Email, null) },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password, onValueChange = { password = it },
            label = { Text("Kata sandi") }, leadingIcon = { Icon(Icons.Default.Lock, null) },
            modifier = Modifier.fillMaxWidth(), singleLine = true
        )
        Spacer(Modifier.height(20.dp))
        Button(onClick = onLogin, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Masuk")
        }
        Spacer(Modifier.height(12.dp))
        Text("Mode demonstrasi: tekan Masuk untuk mencoba aplikasi.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun MainShell(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onLogout: () -> Unit,
    onVisitSelected: (MedicalVisit) -> Unit
) {
    Scaffold(
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0, onClick = { onTabSelected(0) },
                    icon = { Icon(Icons.Default.Home, null) }, label = { Text("Beranda") }
                )
                NavigationBarItem(
                    selected = selectedTab == 1, onClick = { onTabSelected(1) },
                    icon = { Icon(Icons.Default.History, null) }, label = { Text("Riwayat") }
                )
                NavigationBarItem(
                    selected = selectedTab == 2, onClick = { onTabSelected(2) },
                    icon = { Icon(Icons.Default.Person, null) }, label = { Text("Profil") }
                )
            }
        }
    ) { padding ->
        when (selectedTab) {
            0 -> DashboardScreen(Modifier.padding(padding), onVisitSelected)
            1 -> HistoryScreen(Modifier.padding(padding), onVisitSelected)
            else -> ProfileScreen(Modifier.padding(padding), onLogout)
        }
    }
}

@Composable
private fun DashboardScreen(
    modifier: Modifier = Modifier,
    onVisitSelected: (MedicalVisit) -> Unit
) {
    LazyColumn(modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        item {
            Spacer(Modifier.height(22.dp))
            Text("Selamat datang,", color = Muted)
            Text("Agil Kurniawan", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(18.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Blue), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(20.dp)) {
                    Text("RINGKASAN KESEHATAN", color = Color.White.copy(alpha = .8f), fontSize = 11.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("Riwayat kesehatan Anda", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text("Informasi dari fasilitas kesehatan yang terhubung", color = Color.White.copy(alpha = .85f), fontSize = 12.sp)
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        SummaryPill("3", "Kunjungan")
                        SummaryPill("2", "Fasilitas")
                        SummaryPill("1", "Lab")
                    }
                }
            }
            Spacer(Modifier.height(22.dp))
            Text("Riwayat terbaru", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Ink)
            Spacer(Modifier.height(8.dp))
        }
        items(sampleVisits.take(2)) { visit ->
            VisitCard(visit, onClick = { onVisitSelected(visit) })
        }
        item {
            Spacer(Modifier.height(12.dp))
            Text("Catatan: data pada aplikasi ini hanya contoh untuk demonstrasi.", color = Muted, fontSize = 11.sp)
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SummaryPill(value: String, label: String) {
    Column(Modifier.background(Color.White.copy(alpha = .16f), RoundedCornerShape(12.dp)).padding(horizontal = 14.dp, vertical = 10.dp)) {
        Text(value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(label, color = Color.White, fontSize = 11.sp)
    }
}

@Composable
private fun HistoryScreen(modifier: Modifier = Modifier, onVisitSelected: (MedicalVisit) -> Unit) {
    Column(modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Spacer(Modifier.height(24.dp))
        Text("Riwayat Medis", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
        Text("Daftar kunjungan dari fasilitas kesehatan", color = Muted)
        Spacer(Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(sampleVisits) { visit -> VisitCard(visit, onClick = { onVisitSelected(visit) }) }
        }
    }
}

@Composable
private fun VisitCard(visit: MedicalVisit, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp).clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(44.dp).background(PaleBlue, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                Icon(if (visit.category == "Laboratorium") Icons.Default.Science else Icons.Default.LocalHospital, null, tint = Blue)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(visit.facility, fontWeight = FontWeight.SemiBold, color = Ink)
                Text(visit.summary, color = Muted, fontSize = 12.sp)
                Text(visit.date, color = Muted, fontSize = 11.sp)
            }
            Icon(Icons.Default.ChevronRight, null, tint = Muted)
        }
    }
}

@Composable
private fun VisitDetailScreen(visit: MedicalVisit, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        TextButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null); Spacer(Modifier.width(6.dp)); Text("Kembali") }
        Spacer(Modifier.height(12.dp))
        Text("Detail Kunjungan", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(18.dp))
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailRow("Fasilitas kesehatan", visit.facility)
                DetailRow("Tanggal", visit.date)
                DetailRow("Tenaga kesehatan", visit.doctor)
                DetailRow("Jenis catatan", visit.category)
                DetailRow("Ringkasan", visit.summary)
            }
        }
        Spacer(Modifier.height(14.dp))
        Text("Informasi ini merupakan data simulasi. Rekam medis asli hanya boleh ditampilkan melalui integrasi resmi dan hak akses yang sah.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(label, color = Muted, fontSize = 12.sp)
        Text(value, color = Ink, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun ProfileScreen(modifier: Modifier = Modifier, onLogout: () -> Unit) {
    Column(modifier.fillMaxSize().padding(20.dp)) {
        Spacer(Modifier.height(24.dp))
        Text("Profil Saya", fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(20.dp))
        Card(shape = RoundedCornerShape(16.dp)) {
            Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                DetailRow("Nama lengkap", "Agil Kurniawan")
                DetailRow("Email", "agil@example.com")
                DetailRow("Nomor identitas", "••••••••••••")
                DetailRow("Peran", "Pasien (mode demonstrasi)")
            }
        }
        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text("Keluar")
        }
    }
}
