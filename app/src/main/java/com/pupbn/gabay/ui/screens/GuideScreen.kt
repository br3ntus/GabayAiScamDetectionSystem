// Guide screen matching Gabay UI v2 spec with two weight(1f) toggle buttons ("Mag-report" / "Mag-block"), NumberedStepRows without "Hakbang N" labels, no source URLs on screen, and plain muted footer text.
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.data.local.GabayDatabase
import com.pupbn.gabay.data.local.dao.GuideStepInfo
import com.pupbn.gabay.ui.components.*
import com.pupbn.gabay.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun GuideScreen(
    initialGuideType: String = "Report", // Report or Block
    guideTitle: String = "Report at Block",
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val dao = remember { GabayDatabase.getDatabase(context).scamDao() }
    var selectedTab by remember(initialGuideType) { mutableStateOf(if (initialGuideType == "Block") 1 else 0) }
    var steps by remember { mutableStateOf<List<GuideStepInfo>>(emptyList()) }
    val scrollState = rememberScrollState()

    val guideTypeStr = if (selectedTab == 0) "Report" else "Block"

    LaunchedEffect(selectedTab) {
        steps = withContext(Dispatchers.IO) {
            dao.getGuideSteps(guideTypeStr)
        }
    }

    val footerNote = steps.firstOrNull()?.footerNote

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
        topBar = {
            ScreenHeader(title = guideTitle, onBack = onBack)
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                GabayButton(
                    variant = if (selectedTab == 0) ButtonVariant.Blue else ButtonVariant.Outline,
                    text = "Mag-report",
                    onClick = { selectedTab = 0 },
                    modifier = Modifier.weight(1f)
                )

                GabayButton(
                    variant = if (selectedTab == 1) ButtonVariant.Blue else ButtonVariant.Outline,
                    text = "Mag-block",
                    onClick = { selectedTab = 1 },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            steps.forEach { step ->
                NumberedStepRow(
                    n = step.stepNo.toInt(),
                    text = step.instruction
                )
            }

            if (!footerNote.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = footerNote,
                    fontSize = 20.sp,
                    color = GabayMuted,
                    lineHeight = 28.sp
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
