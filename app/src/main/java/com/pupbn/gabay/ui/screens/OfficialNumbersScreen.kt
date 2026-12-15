// Official Numbers screen matching Gabay UI v2 spec with CategoryChip, contact details, and robust 132dp min-width Tawag button with 24dp phone icon and no wrapping.
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.R
import com.pupbn.gabay.data.local.GabayDatabase
import com.pupbn.gabay.data.local.entity.OfficialContactEntity
import com.pupbn.gabay.ui.components.*
import com.pupbn.gabay.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun OfficialNumbersScreen(
    onBack: () -> Unit,
    onCallNumber: (String) -> Unit
) {
    val context = LocalContext.current
    val dao = remember { GabayDatabase.getDatabase(context).scamDao() }
    var contacts by remember { mutableStateOf<List<OfficialContactEntity>>(emptyList()) }
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        contacts = withContext(Dispatchers.IO) {
            dao.getAllOfficialContacts()
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.systemBars),
        topBar = {
            ScreenHeader(title = "Mga Opisyal na Numero", onBack = onBack)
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
            contacts.forEach { contact ->
                val filipinoCategory = when (contact.category.lowercase()) {
                    "bank" -> "Bangko"
                    "ewallet" -> "E-Wallet"
                    "agency" -> "Ahensya"
                    else -> contact.category
                }

                GabayCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = contact.name,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = GabayTextNavy
                            )
                            CategoryChip(text = filipinoCategory)
                            Text(
                                text = contact.phoneNumber,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Normal,
                                color = GabayTextNavy
                            )
                            if (!contact.isVerified) {
                                Text(
                                    text = "Hindi pa verified",
                                    fontSize = 20.sp,
                                    color = GabayMuted
                                )
                            }
                        }

                        Button(
                            onClick = { onCallNumber(contact.phoneNumber) },
                            modifier = Modifier
                                .defaultMinSize(minWidth = 132.dp)
                                .height(64.dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GabayPrimaryBlue,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            border = BorderStroke(3.dp, GabayTextNavy)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_call),
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                                Text(
                                    text = "Tawag",
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
