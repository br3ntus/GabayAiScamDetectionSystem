// Home screen matching Home.png wireframe layout with blue hero card, sun icon, 2x2 grid of icon cards, and alert setup button.
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.R
import com.pupbn.gabay.ui.components.GabayScaffold
import com.pupbn.gabay.ui.theme.GabayAlertPink
import com.pupbn.gabay.ui.theme.GabayBorderBlue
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

    GabayScaffold(isHome = true) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Blue rounded hero card for checking messages/links
            Surface(
                onClick = onNavigateToCheckMessage,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = GabayPrimaryBlue
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Magandang araw!",
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Image(
                            painter = painterResource(id = R.drawable.ic_sun),
                            contentDescription = "Araw",
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Text(
                        text = "May natanggap ka bang kahina-hinalang mensahe o link? I-check natin.",
                        fontSize = 20.sp,
                        color = Color.White,
                        lineHeight = 28.sp
                    )

                    Row(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "I-check ang Mensahe o Link",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = GabayPrimaryBlue
                        )
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_forward),
                            contentDescription = null,
                            tint = GabayPrimaryBlue,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Iba pang tulong",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = GabayTextNavy
            )

            // 2x2 grid of icon cards
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. I-check ang Numero
                    HomeGridCard(
                        title = "I-check ang Numero",
                        iconRes = R.drawable.ic_call,
                        iconTint = GabayPrimaryBlue,
                        onClick = onNavigateToCheckNumber,
                        modifier = Modifier.weight(1f)
                    )
                    // 2. Mga Opisyal na Numero (yellow background)
                    HomeGridCard(
                        title = "Mga Opisyal na Numero",
                        iconRes = R.drawable.ic_list_alt,
                        iconTint = GabayTextNavy,
                        cardBg = GabaySupportYellow,
                        textColor = GabayTextNavy,
                        onClick = onNavigateToOfficialNumbers,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 3. Paano Mag-report ng Scam
                    HomeGridCard(
                        title = "Paano Mag-report ng Scam",
                        iconRes = R.drawable.ic_warning,
                        iconTint = GabayAlertPink,
                        onClick = onNavigateToReportGuide,
                        modifier = Modifier.weight(1f)
                    )
                    // 4. Paano Mag-block ng Numero
                    HomeGridCard(
                        title = "Paano Mag-block ng Numero",
                        iconRes = R.drawable.ic_block,
                        iconTint = GabayTextNavy,
                        onClick = onNavigateToBlockGuide,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Setting ng Tawag at Alerto outlined button
            OutlinedButton(
                onClick = onNavigateToCallAlertSetup,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, GabayTextNavy)
            ) {
                Text(
                    text = "Setting ng Tawag at Alerto",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = GabayTextNavy
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun HomeGridCard(
    title: String,
    iconRes: Int,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    cardBg: Color = Color.White,
    textColor: Color = GabayTextNavy
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 150.dp),
        shape = RoundedCornerShape(16.dp),
        color = cardBg,
        border = if (cardBg == Color.White) BorderStroke(2.dp, GabayBorderBlue) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (cardBg == Color.White) GabayBorderBlue.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
                lineHeight = 24.sp
            )
        }
    }
}
