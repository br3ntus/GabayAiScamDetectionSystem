// Check Message screen matching Gabay UI v2 spec with sharing guide steps card, paste field, and action buttons.
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.ui.components.*
import com.pupbn.gabay.ui.theme.*

@Composable
fun CheckMessageScreen(
    initialText: String = "",
    onBack: () -> Unit,
    onRunCheck: (String) -> Unit
) {
    var textInput by remember { mutableStateOf(initialText) }
    val clipboardManager = LocalClipboardManager.current
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
        topBar = {
            ScreenHeader(title = "I-check ang Mensahe", onBack = onBack)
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
            GabayCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "Pinakamadali: I-share sa Gabay",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = GabayTextNavy
                    )
                    NumberedStepRow(n = 1, text = "Buksan ang mensahe.")
                    NumberedStepRow(n = 2, text = "Pindutin ang Share.")
                    NumberedStepRow(n = 3, text = "Piliin ang Gabay.")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "O i-paste dito",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = GabayTextNavy
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = Color.White,
                border = BorderStroke(3.dp, GabayTextNavy)
            ) {
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp),
                    placeholder = { Text("Ilagay ang mensahe dito...", fontSize = 20.sp, color = GabayMuted) },
                    textStyle = androidx.compose.ui.text.TextStyle(fontSize = 24.sp, color = GabayTextNavy),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        disabledBorderColor = Color.Transparent
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GabayButton(
                    variant = ButtonVariant.Outline,
                    text = "I-paste",
                    onClick = {
                        clipboardManager.getText()?.text?.let { clipboardText ->
                            textInput = clipboardText
                        }
                    },
                    modifier = Modifier.weight(1f)
                )

                GabayButton(
                    variant = ButtonVariant.Blue,
                    text = "I-check",
                    onClick = {
                        if (textInput.isNotBlank()) {
                            onRunCheck(textInput)
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
