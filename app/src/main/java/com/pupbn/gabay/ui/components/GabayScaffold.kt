// Shared scaffold component matching wireframe headers (logo+wordmark on Home, circular bordered back button + bold navy title on other screens).
package com.pupbn.gabay.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.R
import com.pupbn.gabay.ui.theme.GabayTextNavy

@Composable
fun GabayScaffold(
    title: String? = null,
    isHome: Boolean = false,
    onBack: (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF4F7FF))
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (isHome) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.gabay_logo_blue),
                            contentDescription = "Gabay Logo",
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "Gabay",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = GabayTextNavy
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (onBack != null) {
                            Box(
                                modifier = Modifier
                                    .size(52.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(2.dp, GabayTextNavy, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                IconButton(onClick = onBack) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_arrow_back),
                                        contentDescription = "Balik",
                                        tint = GabayTextNavy,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                        if (title != null) {
                            Text(
                                text = title,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = GabayTextNavy
                            )
                        }
                    }
                }
            }
        },
        containerColor = Color(0xFFF4F7FF),
        content = content
    )
}
