// Screen showing scam check results with specific vector icon and uppercase text label (SCAM, MAG-INGAT, MUKHANG AYOS, WALANG RECORD) and navy text on pink/yellow cards (FR-03, FR-04, FR-05, FR-06, NFR-03).
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.R
import com.pupbn.gabay.ui.components.GabayScaffold
import com.pupbn.gabay.ui.theme.GabayAlertPink
import com.pupbn.gabay.ui.theme.GabayPrimaryBlue
import com.pupbn.gabay.ui.theme.GabaySupportYellow
import com.pupbn.gabay.ui.theme.GabayTextNavy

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
    val textColor: Color
    val iconRes = when (label) {
        "Scam" -> {
            statusColor = GabayAlertPink
            statusText = "SCAM"
            textColor = GabayTextNavy
            R.drawable.ic_cancel
        }
        "MagIngat" -> {
            statusColor = GabaySupportYellow
            statusText = "MAG-INGAT"
            textColor = GabayTextNavy
            R.drawable.ic_warning
        }
        "WalangRecord" -> {
            statusColor = GabaySupportYellow
            statusText = "WALANG RECORD"
            textColor = GabayTextNavy
            R.drawable.ic_warning
        }
        else -> {
            statusColor = GabayPrimaryBlue
            statusText = "MUKHANG AYOS"
            textColor = Color.White
            R.drawable.ic_check_circle
        }
    }

    GabayScaffold(title = "Resulta ng Pagsusuri", onBack = onBack) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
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
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = textColor,
                        modifier = Modifier.size(48.dp)
                    )
                    Column {
                        Text(
                            text = statusText.uppercase(),
                            fontSize = 24.sp,
                            color = textColor,
                            fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = reason,
                            fontSize = 20.sp,
                            color = textColor
                        )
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
                    Text("Paano Mag-report ng Scam", fontSize = 18.sp)
                }

                Button(
                    onClick = onNavigateToBlockGuide,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Text("Paano Mag-block ng Numero", fontSize = 18.sp)
                }
            }
        }
    }
}
