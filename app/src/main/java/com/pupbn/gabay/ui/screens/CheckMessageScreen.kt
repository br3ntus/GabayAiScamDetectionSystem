// Screen for checking message or link via paste or share intent (FR-01, FR-02, FR-03).
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CheckMessageScreen(
    initialText: String = "",
    onBack: () -> Unit,
    onRunCheck: (String) -> Unit
) {
    var textInput by remember { mutableStateOf(initialText) }
    val clipboardManager = LocalClipboardManager.current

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
                text = "I-paste o gamitin ang Paste button para sa kahina-hinalang mensahe.",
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        clipboardManager.getText()?.text?.let { clipboardText ->
                            textInput = clipboardText
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text("I-paste", fontSize = 18.sp)
                }

                Button(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            onRunCheck(textInput)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(56.dp)
                ) {
                    Text("Suriin", fontSize = 20.sp)
                }
            }
        }
    }
}
