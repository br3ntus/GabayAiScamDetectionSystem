// Home screen matching Gabay UI v2 spec with hero card, sun icon, 2x2 grid of icon tiles, and alert setup button.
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
import com.pupbn.gabay.ui.components.*
import com.pupbn.gabay.ui.theme.*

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

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(GabayBackgroundBlue)
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.gabay_logo_blue),
                    contentDescription = "Gabay Logo",
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "Gabay",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = GabayTextNavy
                )
            }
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
            // Hero card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(GabayPrimaryBlue)
                    .padding(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 60.dp), // space for sun mascot
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Magandang araw!",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "May natanggap ka bang kahina-hinalang mensahe o link?",
                        fontSize = 20.sp,
                        color = Color.White,
                        lineHeight = 28.sp
                    )

                    HeroCtaButton(
                        text = "I-check ang Mensahe o Link",
                        onClick = onNavigateToCheckMessage
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.ic_sun),
                    contentDescription = "Sun mascot",
                    modifier = Modifier
                        .size(76.dp, 71.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 4.dp, y = (-4).dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Iba pang tulong",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = GabayTextNavy
            )

            // 2x2 grid
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HomeTile(
                        title = "I-check ang Numero",
                        iconRes = R.drawable.ic_call,
                        circleBg = GabayPrimaryBlue,
                        iconTint = Color.White,
                        onClick = onNavigateToCheckNumber,
                        modifier = Modifier.weight(1f)
                    )
                    HomeTile(
                        title = "Mga Opisyal na Numero",
                        iconRes = R.drawable.ic_list_alt,
                        circleBg = GabaySupportYellow,
                        iconTint = GabayTextNavy,
                        onClick = onNavigateToOfficialNumbers,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    HomeTile(
                        title = "Paano Mag-report ng Scam",
                        iconRes = R.drawable.ic_warning,
                        circleBg = GabayAlertPink,
                        iconTint = GabayTextNavy,
                        onClick = onNavigateToReportGuide,
                        modifier = Modifier.weight(1f)
                    )
                    HomeTile(
                        title = "Paano Mag-block ng Numero",
                        iconRes = R.drawable.ic_block,
                        circleBg = GabayTextNavy,
                        iconTint = Color.White,
                        onClick = onNavigateToBlockGuide,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            GabayButton(
                variant = ButtonVariant.Outline,
                text = "Setting ng Tawag at Alerto",
                onClick = onNavigateToCallAlertSetup,
                modifier = Modifier.height(56.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun HomeTile(
    title: String,
    iconRes: Int,
    circleBg: Color,
    iconTint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(150.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(3.dp, GabayBorderBlue)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(circleBg)
                    .border(3.dp, GabayTextNavy, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(32.dp)
                )
            }
            Text(
                text = title,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = GabayTextNavy,
                textAlign = TextAlign.Center,
                lineHeight = 24.sp
            )
        }
    }
}
