package com.datara.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val KondisiKhususContainer = Color(0xFFFFF3CD)
private val KondisiKhususContent = Color(0xFF664D03)

@Composable
fun PatientAlertBanner(
    alergi: String?,
    kondisiKhusus: String?,
    modifier: Modifier = Modifier
) {
    val alergiText = alergi?.trim().orEmpty()
    val kondisiText = kondisiKhusus?.trim().orEmpty()
    if (alergiText.isEmpty() && kondisiText.isEmpty()) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (alergiText.isNotEmpty()) {
            PatientAlertCard(
                text = "🔴 PERINGATAN ALERGI OBAT: $alergiText",
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer
            )
        }
        if (kondisiText.isNotEmpty()) {
            PatientAlertCard(
                text = "⚠️ KONDISI KHUSUS: $kondisiText",
                containerColor = KondisiKhususContainer,
                contentColor = KondisiKhususContent
            )
        }
    }
}

@Composable
private fun PatientAlertCard(
    text: String,
    containerColor: Color,
    contentColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
            contentColor = contentColor
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Peringatan pasien",
                tint = contentColor
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.titleSmall,
                color = contentColor
            )
        }
    }
}
