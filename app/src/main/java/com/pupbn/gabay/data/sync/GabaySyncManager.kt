// Sync manager to synchronize scam database and check logs with Firestore (Phase 8), mirroring Firestore collections in Room transactions and enforcing hasSyncedOnce guard.
package com.pupbn.gabay.data.sync

import android.content.Context
import android.util.Log
import androidx.room.withTransaction
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.pupbn.gabay.data.local.GabayDatabase
import com.pupbn.gabay.data.local.entity.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class GabaySyncManager(private val context: Context) {
    private val firestore = FirebaseFirestore.getInstance()

    suspend fun syncWithFirestore() {
        withContext(Dispatchers.IO) {
            try {
                val db = GabayDatabase.getDatabase(context)
                val dao = db.scamDao()

                // 1. Scam Numbers Mirror
                val numbersSnapshot = firestore.collection("scamNumbers").get().await()
                if (numbersSnapshot != null && !numbersSnapshot.isEmpty) {
                    val allDocs = numbersSnapshot.documents
                    val activeDocs = allDocs.filter { it.getBoolean("isActive") == true }
                    val activeIds = activeDocs.map { it.id }

                    db.withTransaction {
                        if (activeIds.isNotEmpty()) {
                            dao.deleteScamNumbersNotIn(activeIds)
                        } else {
                            dao.deleteAllScamNumbers()
                        }
                        for (doc in activeDocs) {
                            val remoteId = doc.id
                            val phone = doc.getString("phoneNumber") ?: continue
                            val note = doc.getString("note")
                            dao.upsertScamNumber(
                                ScamNumberEntity(
                                    remoteId = remoteId,
                                    phoneNumber = phone,
                                    note = note,
                                    isActive = true
                                )
                            )
                        }
                    }
                }

                // 2. Scam Patterns Mirror
                val patternsSnapshot = firestore.collection("scamPatterns").get().await()
                if (patternsSnapshot != null && !patternsSnapshot.isEmpty) {
                    val allDocs = patternsSnapshot.documents
                    val activeDocs = allDocs.filter { it.getBoolean("isActive") == true }
                    val activeIds = activeDocs.map { it.id }

                    db.withTransaction {
                        if (activeIds.isNotEmpty()) {
                            dao.deleteScamPatternsNotIn(activeIds)
                        } else {
                            dao.deleteAllScamPatterns()
                        }
                        for (doc in activeDocs) {
                            val remoteId = doc.id
                            val typeCode = doc.getString("scamTypeCode") ?: "S1"
                            val patternType = doc.getString("patternType") ?: "keyword"
                            val patternText = doc.getString("patternText") ?: ""
                            val severity = doc.getLong("severity")?.toInt() ?: 1
                            val reasonFil = doc.getString("reasonFil") ?: ""

                            var typeId = dao.getScamTypeId(typeCode)
                            if (typeId == null) {
                                dao.insertScamType(ScamTypeEntity(code = typeCode, description = typeCode))
                                typeId = dao.getScamTypeId(typeCode) ?: 1L
                            }

                            dao.upsertScamPattern(
                                ScamPatternEntity(
                                    remoteId = remoteId,
                                    scamTypeId = typeId,
                                    patternType = patternType,
                                    patternText = patternText,
                                    severity = severity,
                                    reasonFil = reasonFil,
                                    isActive = true
                                )
                            )
                        }
                    }
                }

                // 3. Official Contacts Mirror
                val contactsSnapshot = firestore.collection("officialContacts").get().await()
                if (contactsSnapshot != null && !contactsSnapshot.isEmpty) {
                    val allDocs = contactsSnapshot.documents
                    val activeDocs = allDocs.filter { it.getBoolean("isActive") == true }
                    val activeIds = activeDocs.map { it.id }

                    db.withTransaction {
                        if (activeIds.isNotEmpty()) {
                            dao.deleteOfficialContactsNotIn(activeIds)
                        } else {
                            dao.deleteAllOfficialContacts()
                        }
                        for (doc in activeDocs) {
                            val remoteId = doc.id
                            val name = doc.getString("name") ?: continue
                            val category = doc.getString("category") ?: "Agency"
                            val phoneNumber = doc.getString("phoneNumber") ?: ""
                            val sourceUrl = doc.getString("sourceUrl") ?: ""
                            val isVerified = doc.getBoolean("isVerified") ?: false

                            dao.upsertOfficialContact(
                                OfficialContactEntity(
                                    remoteId = remoteId,
                                    name = name,
                                    category = category,
                                    phoneNumber = phoneNumber,
                                    sourceUrl = sourceUrl,
                                    verifiedOn = "2026-11-29",
                                    isVerified = isVerified,
                                    isActive = true
                                )
                            )
                        }
                    }
                }

                // 4. Guides Mirror
                for ((guideKey, guideTypeEnum) in listOf("report" to "Report", "block" to "Block")) {
                    val guideDoc = firestore.collection("guides").document(guideKey).get().await()
                    if (guideDoc != null && guideDoc.exists()) {
                        @Suppress("UNCHECKED_CAST")
                        val steps = guideDoc.get("steps") as? List<Map<String, Any>>
                        if (steps != null && steps.isNotEmpty()) {
                            val title = guideDoc.getString("title") ?: "Gabay"
                            val footerNote = guideDoc.getString("footerNote")

                            db.withTransaction {
                                val guideId = dao.insertGuide(GuideEntity(guideType = guideTypeEnum, title = title, footerNote = footerNote))
                                dao.clearGuideStepsForGuide(guideTypeEnum)
                                steps.forEachIndexed { index, stepMap ->
                                    val stepNo = (stepMap["stepNo"] as? Long)?.toInt() ?: (index + 1)
                                    val instruction = stepMap["instruction"] as? String ?: ""
                                    val sourceUrl = stepMap["sourceUrl"] as? String
                                    dao.insertGuideStep(GuideStepEntity(guideId = guideId, stepNo = stepNo, instruction = instruction, sourceUrl = sourceUrl))
                                }
                            }
                        }
                    }
                }

                // Set hasSyncedOnce = true
                val prefs = context.getSharedPreferences("gabay_prefs", Context.MODE_PRIVATE)
                prefs.edit().putBoolean("has_synced_once", true).apply()

            } catch (e: Exception) {
                Log.e("GabaySyncManager", "Firestore sync failed or threw exception, leaving local data unchanged", e)
            }
        }
    }

    suspend fun logCheckCount(checkType: String, result: String, layer: String) {
        withContext(Dispatchers.IO) {
            try {
                val dao = GabayDatabase.getDatabase(context).scamDao()
                dao.insertCheckLog(
                    CheckCountEntity(
                        checkType = checkType,
                        result = result,
                        layer = layer,
                        checkedAt = java.time.LocalDateTime.now().toString(),
                        isSynced = false
                    )
                )

                val data = mapOf(
                    "checkType" to checkType,
                    "result" to result,
                    "layer" to layer,
                    "checkedAt" to FieldValue.serverTimestamp()
                )
                firestore.collection("checkCounts").add(data)
            } catch (e: Exception) {
                Log.e("GabaySyncManager", "Failed to log check count to Firestore", e)
            }
        }
    }
}
