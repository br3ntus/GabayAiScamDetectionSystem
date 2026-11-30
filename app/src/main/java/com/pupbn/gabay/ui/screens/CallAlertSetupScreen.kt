// Placeholder screen for requesting call screening and notification permissions (FR-08, FR-19).
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CallAlertSetupScreen(
    onBack: () -> Unit
) {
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
                Text("Balik", fontSize = 18.sp)
            }

            Text(
                text = "Setting ng Tawag at Alerto",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "Payagan ang Gabay na suriin ang mga papasok na tawag para sa mga scam number.",
                style = MaterialTheme.typography.bodyLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { /* Request role / permissions in later phase */ },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Payagan ang Alerto sa Tawag", fontSize = 18.sp)
            }
        }
    }
}
