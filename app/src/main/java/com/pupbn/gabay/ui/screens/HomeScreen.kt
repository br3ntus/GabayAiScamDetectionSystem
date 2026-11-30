// Home screen of Gabay matching exact layout requirements (greeting, big primary button, 2x2 grid, smaller outlined button, scrollable, material-icons-core).
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.ui.components.GabayScaffold
import com.pupbn.gabay.ui.theme.GabayPrimaryBlue
import com.pupbn.gabay.ui.theme.GabaySupportYellow
import com.pupbn.gabay.ui.theme.GabayTextNavy

@Composable
fun HomeScreen(
    onNavigateToCheckMessage: () -> Unit,
    onNavigateToCheckNumber: () -> Unit,
    onNavigateToOfficialNumbers: () -> Unit,
    onNavigateToReportGuide: () -> Unit,
    onNavigateToBlockGuide: () -> Unit,
    onNavigateToCallAlertSetup: () -> Unit
) {
    val scrollState = rememberScrollState()

    GabayScaffold(title = "Gabay - PANG-ALAGA SA SCAM") { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Magandang araw! Ano ang gusto mong i-check?",
                style = MaterialTheme.typography.titleLarge,
                color = GabayTextNavy,
                textAlign = TextAlign.Center,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(4.dp))

            // a. One BIG primary button: "I-check ang Mensahe o Link" (at least 140dp tall, blue #0A6CFF, white text >= 26sp, leading icon)
            Button(
                onClick = onNavigateToCheckMessage,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 140.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = GabayPrimaryBlue,
                    contentColor = Color.White
                ),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = "Icon para sa Mensahe",
                        modifier = Modifier.size(48.dp),
                        tint = Color.White
                    )
                    Text(
                        text = "I-check ang Mensahe o Link",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Start
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // b. 2x2 grid of equal square box buttons (each at least 150dp tall)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. I-check ang Numero (white, 3dp navy border, navy text >= 20sp)
                    GridSquareButton(
                        text = "I-check ang Numero",
                        icon = Icons.Default.Phone,
                        backgroundColor = Color.White,
                        textColor = GabayTextNavy,
                        borderColor = GabayTextNavy,
                        onClick = onNavigateToCheckNumber,
                        modifier = Modifier.weight(1f)
                    )
                    // 2. Mga Opisyal na Numero (yellow #FFC400 with navy text)
                    GridSquareButton(
                        text = "Mga Opisyal na Numero",
                        icon = Icons.Default.List,
                        backgroundColor = GabaySupportYellow,
                        textColor = GabayTextNavy,
                        borderColor = null,
                        onClick = onNavigateToOfficialNumbers,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 3. Paano Mag-report ng Scam (white, 3dp navy border, navy text >= 20sp)
                    GridSquareButton(
                        text = "Paano Mag-report ng Scam",
                        icon = Icons.Default.Warning,
                        backgroundColor = Color.White,
                        textColor = GabayTextNavy,
                        borderColor = GabayTextNavy,
                        onClick = onNavigateToReportGuide,
                        modifier = Modifier.weight(1f)
                    )
                    // 4. Paano Mag-block ng Numero (white, 3dp navy border, navy text >= 20sp)
                    GridSquareButton(
                        text = "Paano Mag-block ng Numero",
                        icon = Icons.Default.Close,
                        backgroundColor = Color.White,
                        textColor = GabayTextNavy,
                        borderColor = GabayTextNavy,
                        onClick = onNavigateToBlockGuide,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // c. Below the grid, smaller outlined button "Setting ng Tawag at Alerto"
            OutlinedButton(
                onClick = onNavigateToCallAlertSetup,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                border = BorderStroke(2.dp, GabayPrimaryBlue)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Setting Icon",
                        tint = GabayPrimaryBlue
                    )
                    Text(
                        text = "Setting ng Tawag at Alerto",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = GabayPrimaryBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun GridSquareButton(
    text: String,
    icon: ImageVector,
    backgroundColor: Color,
    textColor: Color,
    borderColor: Color?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 150.dp),
        shape = MaterialTheme.shapes.medium,
        color = backgroundColor,
        border = borderColor?.let { BorderStroke(3.dp, it) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                modifier = Modifier.size(40.dp),
                tint = textColor
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = text,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }
    }
}
