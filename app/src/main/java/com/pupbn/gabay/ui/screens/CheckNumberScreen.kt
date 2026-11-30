// Screen for checking phone number against scam database with normalization (FR-07).
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.data.local.GabayDatabase
import com.pupbn.gabay.data.local.entity.CheckCountEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime

@Composable
fun CheckNumberScreen(
    onBack: () -> Unit
) {
    var phoneNumber by remember { mutableStateOf("") }
    var resultText by remember { mutableStateOf<String?>(null) }
    var isScam by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { GabayDatabase.getDatabase(context).scamDao() }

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
                text = "Suriin ang Numero",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { phoneNumber = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Hal. 09171234567 o +639171234567") },
                singleLine = true
            )

            Button(
                onClick = {
                    if (phoneNumber.isNotBlank()) {
                        scope.launch {
                            val normalized = normalizePhoneNumber(phoneNumber)
                            val scamRecord = withContext(Dispatchers.IO) {
                                dao.getScamNumber(normalized)
                            }
                            if (scamRecord != null) {
                                isScam = true
                                resultText = "SCAM: Ang numerong ito ay nasa listahan ng scam. ${scamRecord.note ?: ""}"
                                saveNumberLog(dao, "Scam", "NumberList")
                            } else {
                                isScam = false
                                resultText = "Walang Record. Tandaan: Hindi ibig sabihin nito ay ligtas na ang numero."
                                saveNumberLog(dao, "WalangRecord", "NumberList")
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
            ) {
                Text("Suriin ang Numero", fontSize = 20.sp)
            }

            resultText?.let { res ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isScam) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(
                        text = res,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }
    }
}

private fun normalizePhoneNumber(raw: String): String {
    var cleaned = raw.replace(Regex("[\\s\\-\\(\\)]"), "")
    if (cleaned.startsWith("+63")) {
        cleaned = "0" + cleaned.substring(3)
    } else if (cleaned.startsWith("63") && cleaned.length == 12) {
        cleaned = "0" + cleaned.substring(2)
    }
    return cleaned
}

private suspend fun saveNumberLog(dao: com.pupbn.gabay.data.local.dao.ScamDao, result: String, layer: String) {
    try {
        dao.insertCheckLog(
            CheckCountEntity(
                checkType = "Number",
                result = result,
                layer = layer,
                checkedAt = LocalDateTime.now().toString(),
                isSynced = false
            )
        )
    } catch (e: Exception) {
        // ignore
    }
}
