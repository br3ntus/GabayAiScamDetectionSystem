// Screen showing step-by-step guides for reporting and blocking scams with offline support (FR-13, FR-15, NFR-07).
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
import com.pupbn.gabay.data.local.dao.GuideStepInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun GuideScreen(
    guideType: String, // Report, Block
    guideTitle: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val dao = remember { GabayDatabase.getDatabase(context).scamDao() }
    var steps by remember { mutableStateOf<List<GuideStepInfo>>(emptyList()) }
    var currentStepIndex by remember { mutableStateOf(0) }

    LaunchedEffect(guideType) {
        steps = withContext(Dispatchers.IO) {
            dao.getGuideSteps(guideType)
        }
    }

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
                text = guideTitle,
                style = MaterialTheme.typography.titleLarge
            )

            if (steps.isNotEmpty()) {
                val step = steps[currentStepIndex]
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Hakbang ${step.stepNo} ng ${steps.size}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = step.instruction,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 22.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    if (currentStepIndex > 0) {
                        OutlinedButton(
                            onClick = { currentStepIndex-- },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        ) {
                            Text("Nakaraan", fontSize = 18.sp)
                        }
                    }

                    if (currentStepIndex < steps.size - 1) {
                        Button(
                            onClick = { currentStepIndex++ },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                        ) {
                            Text("Susunod", fontSize = 18.sp)
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Walang gabay na nahanap.", style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}
