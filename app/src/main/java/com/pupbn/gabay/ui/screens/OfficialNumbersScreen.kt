// Placeholder screen displaying official hotline numbers of banks, e-wallets, and agencies with one-tap call (FR-09, FR-10).
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun OfficialNumbersScreen(
    onBack: () -> Unit,
    onCallNumber: (String) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Button(onClick = onBack) {
                Text("Balik", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Mga Opisyal na Numero",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    OfficialContactCard(
                        name = "CICC Hotline",
                        category = "Agency",
                        number = "1326",
                        onCall = onCallNumber
                    )
                }
                item {
                    OfficialContactCard(
                        name = "GCash Official",
                        category = "EWallet",
                        number = "2882",
                        onCall = onCallNumber
                    )
                }
            }
        }
    }
}

@Composable
fun OfficialContactCard(
    name: String,
    category: String,
    number: String,
    onCall: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = MaterialTheme.typography.titleLarge)
                Text(text = "Kaurian: $category", style = MaterialTheme.typography.bodyLarge)
                Text(text = "Numero: $number", style = MaterialTheme.typography.bodyLarge)
            }
            Button(
                onClick = { onCall(number) },
                modifier = Modifier.height(56.dp)
            ) {
                Text("Tawag", fontSize = 18.sp)
            }
        }
    }
}
