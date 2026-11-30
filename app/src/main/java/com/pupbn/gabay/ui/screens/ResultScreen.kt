// Screen showing scam check results with text label, icon, reason, and limit reminder (FR-03, FR-04, FR-05, FR-06, NFR-03).
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.ui.theme.GabayAlertPink
import com.pupbn.gabay.ui.theme.GabayPrimaryBlue
import com.pupbn.gabay.ui.theme.GabaySupportYellow

@Composable
fun ResultScreen(
    label: String,
    reason: String,
    note: String?,
    onBack: () -> Unit,
    onNavigateToReportGuide: () -> Unit,
    onNavigateToBlockGuide: () -> Unit
) {
    val statusColor: Color
    val statusText: String
    val icon = when (label) {
        "Scam" -> {
            statusColor = GabayAlertPink
            statusText = "SCAM"
            Icons.Default.Warning
        }
        "MagIngat" -> {
            statusColor = GabaySupportYellow
            statusText = "MAG-INGAT"
            Icons.Default.Info
        }
        else -> {
            statusColor = GabayPrimaryBlue
            statusText = "MUKHANG AYOS"
            Icons.Default.Info
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Button(onClick = onBack, modifier = Modifier.align(Alignment.Start)) {
                Text("Balik sa Home", fontSize = 18.sp)
            }

            Text(
                text = "Resulta ng Pagsusuri",
                style = MaterialTheme.typography.titleLarge
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = statusColor)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = Color.Black, modifier = Modifier.size(48.dp))
                    Column {
                        Text(text = statusText, fontSize = 24.sp, color = Color.Black)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = reason, fontSize = 20.sp, color = Color.Black)
                    }
                }
            }

            if (!note.isNullOrBlank()) {
                Text(
                    text = "Paalala: $note",
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Text(
                text = "Paalala: Hindi kaya ng Gabay mahuli ang lahat ng uri ng scam.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.weight(1f))

            if (label == "Scam" || label == "MagIngat") {
                Button(
                    onClick = onNavigateToReportGuide,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Gabay sa Pag-report", fontSize = 18.sp)
                }

                Button(
                    onClick = onNavigateToBlockGuide,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Gabay sa Pag-block", fontSize = 18.sp)
                }
            }
        }
    }
}
