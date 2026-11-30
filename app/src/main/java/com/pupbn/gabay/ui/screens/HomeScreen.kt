// Home screen of Gabay featuring five main action buttons (Check message/link, Check number, Official numbers, Report guide, Block guide) and call alert setup.
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(
    onNavigateToCheckMessage: () -> Unit,
    onNavigateToCheckNumber: () -> Unit,
    onNavigateToOfficialNumbers: () -> Unit,
    onNavigateToReportGuide: () -> Unit,
    onNavigateToBlockGuide: () -> Unit,
    onNavigateToCallAlertSetup: () -> Unit,
    onBack: () -> Unit = {}
) {
    val scrollState = rememberScrollState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Gabay - PANG-ALAGA SA SCAM",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Pumili ng nais mong gawin:",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // 1. Check message or link
            GabayHomeButton(
                text = "Suriin ang Mensahe o Link",
                onClick = onNavigateToCheckMessage
            )

            // 2. Check number
            GabayHomeButton(
                text = "Suriin ang Numero ng Telepono",
                onClick = onNavigateToCheckNumber
            )

            // 3. Official numbers
            GabayHomeButton(
                text = "Mga Opisyal na Numero",
                onClick = onNavigateToOfficialNumbers
            )

            // 4. Report guide
            GabayHomeButton(
                text = "Gabay sa Pag-report ng Scam",
                onClick = onNavigateToReportGuide
            )

            // 5. Block guide
            GabayHomeButton(
                text = "Gabay sa Pag-block ng Numero",
                onClick = onNavigateToBlockGuide
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Call alert setup
            OutlinedButton(
                onClick = onNavigateToCallAlertSetup,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text(
                    text = "Setting ng Tawag at Alerto",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun GabayHomeButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        )
    ) {
        Text(
            text = text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
    }
}
