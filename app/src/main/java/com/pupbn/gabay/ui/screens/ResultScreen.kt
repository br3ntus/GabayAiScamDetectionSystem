// Placeholder screen showing scam check results with reason and limitations (FR-03, FR-04, FR-05, FR-06).
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ResultScreen(
    onBack: () -> Unit,
    onNavigateToReportGuide: () -> Unit,
    onNavigateToBlockGuide: () -> Unit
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
                Text("Balik sa Home", fontSize = 18.sp)
            }

            Text(
                text = "Resulta ng Pagsusuri",
                style = MaterialTheme.typography.titleLarge
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Mag-ingat", style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Naglalaman ito ng kahina-hinalang link. Huwag magbigay ng personal na impormasyon.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Text(
                text = "Paalala: Hindi kaya ng Gabay mahuli ang lahat ng uri ng scam.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.weight(1f))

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
