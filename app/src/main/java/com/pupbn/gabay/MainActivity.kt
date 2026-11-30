// Main activity of Gabay hosting the Navigation Compose graph and application theme.
package com.pupbn.gabay

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pupbn.gabay.ui.screens.*
import com.pupbn.gabay.ui.theme.GabayTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GabayTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    NavHost(navController = navController, startDestination = "home") {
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
                                onBack = { navController.popBackStack() },
                                onNavigateToResult = { navController.navigate("result") }
                            )
                        }
                        composable("result") {
                            ResultScreen(
                                onBack = { navController.popBackStack("home", inclusive = false) },
                                onNavigateToReportGuide = { navController.navigate("report_guide") },
                                onNavigateToBlockGuide = { navController.navigate("block_guide") }
                            )
                        }
                        composable("check_number") {
                            CheckNumberScreen(
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("official_numbers") {
                            OfficialNumbersScreen(
                                onBack = { navController.popBackStack() },
                                onCallNumber = { number ->
                                    val intent = Intent(Intent.ACTION_DIAL).apply {
                                        data = Uri.parse("tel:$number")
                                    }
                                    startActivity(intent)
                                }
                            )
                        }
                        composable("report_guide") {
                            GuideScreen(
                                guideTitle = "Gabay sa Pag-report ng Scam",
                                onBack = { navController.popBackStack() }
                            )
                        }
                        composable("block_guide") {
                            GuideScreen(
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
