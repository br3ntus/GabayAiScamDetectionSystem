// Result screen matching Gabay UI v2 spec with status card, muted reminder, and guide action buttons.
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.ui.components.*
import com.pupbn.gabay.ui.theme.*

@Composable
fun ResultScreen(
    label: String,
    reason: String,
    note: String?,
    onBack: () -> Unit,
    onNavigateToReportGuide: () -> Unit,
    onNavigateToBlockGuide: () -> Unit
) {
    val scrollState = rememberScrollState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
        topBar = {
            ScreenHeader(title = "Resulta", onBack = onBack)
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
            StatusCard(
                label = label,
                reason = reason
            )

            if (!note.isNullOrBlank()) {
                Text(
                    text = "Paalala: $note",
                    fontSize = 20.sp,
                    color = GabayAlertPink
                )
            }

            Text(
                text = "Paalala: Hindi kaya ng Gabay mahuli ang lahat ng uri ng scam.",
                fontSize = 20.sp,
                color = GabayMuted,
                lineHeight = 28.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (label == "Scam" || label == "MagIngat") {
                GabayButton(
                    variant = ButtonVariant.Yellow,
                    text = "Paano Mag-report",
                    onClick = onNavigateToReportGuide
                )

                GabayButton(
                    variant = ButtonVariant.Outline,
                    text = "Paano Mag-block",
                    onClick = onNavigateToBlockGuide
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
