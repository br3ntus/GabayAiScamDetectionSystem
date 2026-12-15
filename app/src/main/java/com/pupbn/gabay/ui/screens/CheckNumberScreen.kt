// Check Number screen matching Gabay UI v2 spec with phone input field, check button, status card, and official numbers link button.
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.data.local.GabayDatabase
import com.pupbn.gabay.data.local.entity.CheckCountEntity
import com.pupbn.gabay.ui.components.*
import com.pupbn.gabay.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDateTime

@Composable
fun CheckNumberScreen(
    onBack: () -> Unit,
    onNavigateToOfficialNumbers: () -> Unit
) {
    var phoneNumber by remember { mutableStateOf("") }
    var resultLabel by remember { mutableStateOf<String?>(null) }
    var resultReason by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val dao = remember { GabayDatabase.getDatabase(context).scamDao() }
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
        topBar = {
            ScreenHeader(title = "I-check ang Numero", onBack = onBack)
        },
        containerColor = GabayBackgroundBlue
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Isulat ang numero",
                fontSize = 22.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                color = GabayTextNavy
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(3.dp, GabayTextNavy)
            ) {
                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    placeholder = { Text("09XX XXX XXXX", fontSize = 24.sp, color = GabayMuted) },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 24.sp, color = GabayTextNavy),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        disabledBorderColor = Color.Transparent
                    )
                )
            }

            GabayButton(
                variant = ButtonVariant.Blue,
                text = "I-check ang Numero",
                onClick = {
                    if (phoneNumber.isNotBlank()) {
                        scope.launch {
                            val normalized = normalizePhoneNumber(phoneNumber)
                            val scamRecord = withContext(Dispatchers.IO) {
                                dao.getScamNumber(normalized)
                            }
                            if (scamRecord != null) {
                                resultLabel = "Scam"
                                resultReason = "Ang numerong ito ay nasa listahan ng scam. ${scamRecord.note ?: ""}"
                                saveNumberLog(dao, "Scam", "NumberList")
                            } else {
                                resultLabel = "WalangRecord"
                                resultReason = "Wala ang numerong ito sa listahan ng scam. Hindi ibig sabihin na ligtas ito."
                                saveNumberLog(dao, "WalangRecord", "NumberList")
                            }
                        }
                    }
                }
            )

            resultLabel?.let { label ->
                Spacer(modifier = Modifier.height(4.dp))
                StatusCard(
                    state = label,
                    reason = resultReason ?: ""
                )

                if (label == "WalangRecord") {
                    Spacer(modifier = Modifier.height(4.dp))
                    GabayButton(
                        variant = ButtonVariant.Outline,
                        text = "Tingnan ang Opisyal na Numero",
                        onClick = onNavigateToOfficialNumbers
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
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
