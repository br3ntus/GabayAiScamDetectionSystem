// Main activity of Gabay hosting Navigation Compose, message checking engine, shared intent handler, block action handler, and dark status bar icons.
package com.pupbn.gabay

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pupbn.gabay.data.checker.CheckResult
import com.pupbn.gabay.data.checker.MessageCheckerEngine
import com.pupbn.gabay.data.local.GabayDatabase
import com.pupbn.gabay.data.sync.GabaySyncManager
import com.pupbn.gabay.ui.screens.*
import com.pupbn.gabay.ui.theme.GabayTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    private lateinit var checkerEngine: MessageCheckerEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )

        val db = GabayDatabase.getDatabase(applicationContext)
        checkerEngine = MessageCheckerEngine(db.scamDao())

        // Ensure seeding on app start if empty and sync with Firestore
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                GabayDatabase.seedDatabaseIfEmpty(applicationContext, db.scamDao())
                val syncManager = GabaySyncManager(applicationContext)
                syncManager.syncWithFirestore()
            } catch (e: Exception) {
                // ignore
            }
        }

        var sharedText: String? = null
        var startDestination = "home"

        if (intent?.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
            startDestination = "check_message"
        } else if (intent?.action == "com.pupbn.gabay.ACTION_BLOCK") {
            startDestination = "block_guide"
        }

        setContent {
            GabayTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    var checkResultState by remember { mutableStateOf<CheckResult?>(null) }
                    var isLoading by remember { mutableStateOf(false) }

                    NavHost(navController = navController, startDestination = startDestination) {
                        composable("home") {
                            HomeScreen(
                                onNavigateToCheckMessage = { navController.navigate("check_message") },
                                onNavigateToCheckNumber = { navController.navigate("check_number") },
                                onNavigateToOfficialNumbers = { navController.navigate("official_numbers") },
                                onNavigateToReportGuide = { navController.navigate("report_guide") },
                                onNavigateToBlockGuide = { navController.navigate("block_guide") },
                                onNavigateToCallAlertSetup = { navController.navigate("call_alert_setup") }
                            )
                        }
                        composable("check_message") {
                            CheckMessageScreen(
                                initialText = sharedText ?: "",
                                onBack = {
                                    sharedText = null
                                    navController.popBackStack()
                                },
                                onRunCheck = { textToEval ->
                                    isLoading = true
                                    lifecycleScope.launch {
                                        val result = withContext(Dispatchers.IO) {
                                            checkerEngine.checkMessage(textToEval)
                                        }
                                        checkResultState = result
                                        isLoading = false
                                        navController.navigate("result")
                                    }
                                }
                            )
                        }
                        composable("result") {
                            val res = checkResultState
                            ResultScreen(
                                label = res?.label ?: "MagIngat",
                                reason = res?.reason ?: "Suriin nang mabuti ang mensahe.",
                                note = res?.note,
                                onBack = { navController.popBackStack("home", inclusive = false) },
                                onNavigateToReportGuide = { navController.navigate("report_guide") },
                                onNavigateToBlockGuide = { navController.navigate("block_guide") }
                            )
                        }
                        composable("check_number") {
                            CheckNumberScreen(
                                onBack = { navController.popBackStack() },
                                onNavigateToOfficialNumbers = { navController.navigate("official_numbers") }
                            )
                        }
                        composable("official_numbers") {
                            OfficialNumbersScreen(
                                onBack = { navController.popBackStack() },
                                onCallNumber = { number ->
                                    val dialIntent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:$number")
                                    }
                                    startActivity(dialIntent)
                                }
                            )
                        }
                        composable("report_guide") {
                            GuideScreen(
                                initialGuideType = "Report",
                                guideTitle = "Gabay sa Pag-report ng Scam",
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("block_guide") {
                            GuideScreen(
                                initialGuideType = "Block",
                                guideTitle = "Gabay sa Pag-block ng Numero",
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("call_alert_setup") {
                            CallAlertSetupScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
