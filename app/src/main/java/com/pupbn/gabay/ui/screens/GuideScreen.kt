// Guide screen with Mag-report and Mag-block tabs remembering initialGuideType, numbered cards (>= 20sp), sourceUrl, and footer note (FR-13, FR-15, NFR-07).
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.data.local.GabayDatabase
import com.pupbn.gabay.data.local.dao.GuideStepInfo
import com.pupbn.gabay.ui.components.GabayScaffold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun GuideScreen(
    initialGuideType: String = "Report", // Report or Block
    guideTitle: String = "Gabay sa Pag-report at Pag-block",
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val dao = remember { GabayDatabase.getDatabase(context).scamDao() }
    var selectedTab by remember(initialGuideType) { mutableStateOf(if (initialGuideType == "Block") 1 else 0) }
    var steps by remember { mutableStateOf<List<GuideStepInfo>>(emptyList()) }

    val guideTypeStr = if (selectedTab == 0) "Report" else "Block"

    LaunchedEffect(selectedTab) {
        steps = withContext(Dispatchers.IO) {
            dao.getGuideSteps(guideTypeStr)
        }
    }

    val footerNote = steps.firstOrNull()?.footerNote

    GabayScaffold(title = guideTitle, onBack = onBack) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Mag-report", fontSize = 18.sp) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Mag-block", fontSize = 18.sp) }
                )
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                items(steps) { step ->
                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Hakbang ${step.stepNo}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 20.sp
                            )
                            Text(
                                text = step.instruction,
                                style = MaterialTheme.typography.bodyLarge,
                                fontSize = 20.sp
                            )
                            if (!step.sourceUrl.isNullOrBlank()) {
                                Text(
                                    text = "Pinagmulan: ${step.sourceUrl}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (!footerNote.isNullOrBlank()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Text(
                        text = footerNote,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
