// Shared Gabay UI v2 design system components (buttons, cards, headers, status cards with state normalization, step rows, chips).
package com.pupbn.gabay.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.pupbn.gabay.ui.theme.*

enum class ButtonVariant {
    Blue, Yellow, Pink, Outline
}

@Composable
fun GabayButton(
    variant: ButtonVariant = ButtonVariant.Blue,
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val containerColor = when (variant) {
        ButtonVariant.Blue -> GabayPrimaryBlue
        ButtonVariant.Yellow -> GabaySupportYellow
        ButtonVariant.Pink -> GabayAlertPink
        ButtonVariant.Outline -> Color.White
    }

    val contentColor = when (variant) {
        ButtonVariant.Blue -> Color.White
        ButtonVariant.Yellow -> GabayTextNavy
        ButtonVariant.Pink -> GabayTextNavy
        ButtonVariant.Outline -> GabayTextNavy
    }

    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp),
        enabled = enabled,
        shape = RoundedCornerShape(20.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = containerColor.copy(alpha = 0.5f),
            disabledContentColor = contentColor.copy(alpha = 0.5f)
        ),
        border = BorderStroke(3.dp, GabayTextNavy)
    ) {
        Text(
            text = text,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun HeroCtaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp),
        shape = RoundedCornerShape(36.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White,
            contentColor = GabayTextNavy
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = text,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                color = GabayTextNavy
            )
            Icon(
                painter = painterResource(id = R.drawable.ic_arrow_forward),
                contentDescription = null,
                tint = GabayTextNavy,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun GabayCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(3.dp, GabayBorderBlue),
        content = {
            Column(
                modifier = Modifier.padding(18.dp),
                content = content
            )
        }
    )
}

@Composable
fun ScreenHeader(
    title: String,
    onBack: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (onBack != null) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(3.dp, GabayTextNavy, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_back),
                        contentDescription = "Balik",
                        tint = GabayTextNavy,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
        Text(
            text = title,
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = GabayTextNavy
        )
    }
}

@Composable
fun StatusCard(
    state: String,
    reason: String
) {
    val normalized = state.lowercase().replace(Regex("[\\s-]"), "")
    val (statusColor, textColor, iconRes, labelText, labelSize) = when (normalized) {
        "scam" -> Quad5(GabayAlertPink, GabayTextNavy, R.drawable.ic_cancel, "SCAM", 36.sp)
        "magingat" -> Quad5(GabaySupportYellow, GabayTextNavy, R.drawable.ic_warning, "MAG-INGAT", 36.sp)
        "walangrecord" -> Quad5(GabaySupportYellow, GabayTextNavy, R.drawable.ic_warning, "WALANG RECORD", 28.sp)
        "mukhangayos" -> Quad5(GabayPrimaryBlue, Color.White, R.drawable.ic_check_circle, "MUKHANG AYOS", 36.sp)
        else -> Quad5(GabaySupportYellow, GabayTextNavy, R.drawable.ic_warning, "MAG-INGAT", 36.sp)
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = statusColor,
        border = BorderStroke(3.dp, GabayTextNavy)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (textColor == Color.White) GabayTextNavy else Color.White)
                        .border(3.dp, GabayTextNavy, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = if (textColor == Color.White) Color.White else GabayTextNavy,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Text(
                    text = labelText,
                    fontSize = labelSize,
                    fontWeight = FontWeight.Bold,
                    color = textColor
                )
            }
            Text(
                text = reason,
                fontSize = 20.sp,
                fontWeight = FontWeight.Normal,
                color = textColor,
                lineHeight = 28.sp
            )
        }
    }
}

@Composable
fun NumberedStepRow(
    n: Int,
    text: String
) {
    GabayCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(GabaySupportYellow)
                    .border(3.dp, GabayTextNavy, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = n.toString(),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = GabayTextNavy
                )
            }
            Text(
                text = text,
                fontSize = 20.sp,
                fontWeight = FontWeight.Normal,
                color = GabayTextNavy,
                modifier = Modifier.weight(1f),
                lineHeight = 28.sp
            )
        }
    }
}

@Composable
fun CategoryChip(text: String) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = GabaySupportYellow,
        border = BorderStroke(2.dp, GabayTextNavy)
    ) {
        Text(
            text = text,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = GabayTextNavy,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

data class Quad5<A, B, C, D, E>(val first: A, val second: B, val third: C, val fourth: D, val fifth: E)
