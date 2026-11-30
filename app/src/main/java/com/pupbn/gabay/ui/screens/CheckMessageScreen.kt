// Placeholder screen for checking message or link (FR-01, FR-02, FR-03).
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CheckMessageScreen(
    onBack: () -> Unit,
    onNavigateToResult: () -> Unit
) {
    var textInput by remember { mutableStateOf("") }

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
                text = "Suriin ang Mensahe o Link",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "I-paste o i-share ang kahina-hinalang mensahe dito.",
                style = MaterialTheme.typography.bodyLarge
            )

            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                placeholder = { Text("Ilagay ang mensahe dito...") }
            )

            Button(
                onClick = onNavigateToResult,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Suriin Ngayon", fontSize = 20.sp)
            }
        }
    }
}
