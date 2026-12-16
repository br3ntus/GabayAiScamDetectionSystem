// Call Alert Setup screen matching Gabay UI v2 spec with explanation card, "Paano i-on" steps card, and action buttons.
package com.pupbn.gabay.ui.screens

import android.app.role.RoleManager
import android.content.Context
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.ui.components.*
import com.pupbn.gabay.ui.theme.*

@Composable
fun CallAlertSetupScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var statusMessage by remember { mutableStateOf("I-click ang button sa itaas upang paganahin ang alerto sa tawag.") }
    val scrollState = rememberScrollState()

    val roleLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        statusMessage = if (result.resultCode == android.app.Activity.RESULT_OK) {
            "Tagumpay! Nakatakda na ang Gabay bilang Call Screening app."
        } else {
            "Hindi pinahintulutan ang Call Screening. Gumagana pa rin ang ibang bahagi ng Gabay."
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
            if (roleManager?.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) == true) {
                if (!roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
                    val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                    roleLauncher.launch(intent)
                } else {
                    statusMessage = "Aktibo na ang Call Screening role."
                }
            }
        } else {
            statusMessage = "Kinakailangan ang pahintulot upang magbigay ng babala."
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
        topBar = {
            ScreenHeader(title = "Babala sa Tawag", onBack = onBack)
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
                Text(
                    text = "Payagan ang Gabay na suriin ang mga papasok na tawag para sa mga scam number.",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Normal,
                    color = GabayTextNavy,
                    lineHeight = 28.sp
                )
            }

            GabayCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "Paano i-on",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = GabayTextNavy
                    )
                    NumberedStepRow(n = 1, text = "Pindutin ang I-on.")
                    NumberedStepRow(n = 2, text = "Piliin ang Gabay.")
                    NumberedStepRow(n = 3, text = "Pindutin ang Oo.")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            GabayButton(
                variant = ButtonVariant.Blue,
                text = "I-on ang Babala",
                onClick = {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        val roleManager = context.getSystemService(Context.ROLE_SERVICE) as? RoleManager
                        if (roleManager?.isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) == true) {
                            if (!roleManager.isRoleHeld(RoleManager.ROLE_CALL_SCREENING)) {
                                val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING)
                                roleLauncher.launch(intent)
                            }
                        }
                    }
                }
            )

            GabayButton(
                variant = ButtonVariant.Outline,
                text = "Mamaya na lang",
                onClick = onBack
            )

            Text(
                text = "Gumagana pa rin ang ibang bahagi ng Gabay kahit hindi ito i-on.",
                fontSize = 20.sp,
                color = GabayMuted,
                lineHeight = 28.sp
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
