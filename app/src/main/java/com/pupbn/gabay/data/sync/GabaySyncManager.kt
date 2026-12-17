// Sync manager to synchronize scam database and check logs with Firestore (Phase 8), using remoteId stable key for upserting scam numbers.
package com.pupbn.gabay.data.sync

import android.content.Context
import android.util.Log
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

                // If Room is empty, run seed first
                if (dao.getAllOfficialContacts().isEmpty()) {
                    GabayDatabase.seedDatabaseIfEmpty(dao)
                }

                // Fetch scamNumbers where isActive == true
                val numbersSnapshot = firestore.collection("scamNumbers")
                    .whereEqualTo("isActive", true)
                    .get()
                    .await()

                if (!numbersSnapshot.isEmpty) {
                    for (doc in numbersSnapshot.documents) {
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

                // Fetch scamPatterns where isActive == true
                val patternsSnapshot = firestore.collection("scamPatterns")
                    .whereEqualTo("isActive", true)
                    .get()
                    .await()

                if (!patternsSnapshot.isEmpty) {
                    dao.clearScamPatterns()
                    for (doc in patternsSnapshot.documents) {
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

                        dao.insertScamPattern(
                            ScamPatternEntity(
                                scamTypeId = typeId,
                                patternType = patternType,
                                patternText = patternText,
                                severity = severity,
                                reasonFil = reasonFil
                            )
                        )
                    }
                }

                // Fetch officialContacts where isActive == true
                val contactsSnapshot = firestore.collection("officialContacts")
                    .whereEqualTo("isActive", true)
                    .get()
                    .await()

                if (!contactsSnapshot.isEmpty) {
                    dao.clearOfficialContacts()
                    for (doc in contactsSnapshot.documents) {
                        val name = doc.getString("name") ?: continue
                        val category = doc.getString("category") ?: "Agency"
                        val phoneNumber = doc.getString("phoneNumber") ?: ""
                        val sourceUrl = doc.getString("sourceUrl") ?: ""
                        val isVerified = doc.getBoolean("isVerified") ?: false

                        dao.insertOfficialContact(
                            OfficialContactEntity(
                                name = name,
                                category = category,
                                phoneNumber = phoneNumber,
                                sourceUrl = sourceUrl,
                                verifiedOn = "2026-11-29",
                                isVerified = isVerified
                            )
                        )
                    }
                }

                // Fetch guides (report, block)
                val reportDoc = firestore.collection("guides").document("report").get().await()
                val blockDoc = firestore.collection("guides").document("block").get().await()
                if (reportDoc.exists() || blockDoc.exists()) {
                    dao.clearGuideSteps()
                    dao.clearGuides()

                    for ((guideType, docSnapshot) in listOf("Report" to reportDoc, "Block" to blockDoc)) {
                        if (docSnapshot.exists()) {
                            val title = docSnapshot.getString("title") ?: "Gabay"
                            val footerNote = docSnapshot.getString("footerNote")

                            val guideId = dao.insertGuide(GuideEntity(guideType = guideType, title = title, footerNote = footerNote))
                            @Suppress("UNCHECKED_CAST")
                            val steps = docSnapshot.get("steps") as? List<Map<String, Any>>
                            steps?.forEach { stepMap ->
                                val stepNo = (stepMap["stepNo"] as? Long)?.toInt() ?: 1
                                val instruction = stepMap["instruction"] as? String ?: ""
                                val sourceUrl = stepMap["sourceUrl"] as? String
                                dao.insertGuideStep(GuideStepEntity(guideId = guideId, stepNo = stepNo, instruction = instruction, sourceUrl = sourceUrl))
                            }
                        }
                    }
                }

            } catch (e: Exception) {
                Log.e("GabaySyncManager", "Firestore sync failed, keeping local Room data", e)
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
