// Screen displaying official hotline numbers of banks, e-wallets, and agencies with verification status and one-tap call (FR-09, FR-10).
package com.pupbn.gabay.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pupbn.gabay.data.local.GabayDatabase
import com.pupbn.gabay.data.local.entity.OfficialContactEntity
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

    LaunchedEffect(Unit) {
        contacts = withContext(Dispatchers.IO) {
            dao.getAllOfficialContacts()
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Button(onClick = onBack) {
                Text("Balik", fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Mga Opisyal na Numero",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(contacts) { contact ->
                    OfficialContactCard(
                        name = contact.name,
                        category = contact.category,
                        number = contact.phoneNumber,
                        isVerified = contact.isVerified,
                        onCall = onCallNumber
                    )
                }
            }
        }
    }
}

@Composable
fun OfficialContactCard(
    name: String,
    category: String,
    number: String,
    isVerified: Boolean,
    onCall: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = name, style = MaterialTheme.typography.titleLarge)
                Text(text = "Kaurian: $category", style = MaterialTheme.typography.bodyLarge)
                Text(text = "Numero: $number", style = MaterialTheme.typography.bodyLarge)
                if (!isVerified) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Hindi pa verified",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Button(
                onClick = { onCall(number) },
                modifier = Modifier.height(56.dp)
            ) {
                Text("Tawag", fontSize = 18.sp)
            }
        }
    }
}
