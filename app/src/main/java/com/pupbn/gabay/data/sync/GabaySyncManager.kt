// Sync manager to synchronize scam database and check logs with backend API when online (NFR-07, Phase 8).
package com.pupbn.gabay.data.sync

import android.content.Context
import android.util.Log
import com.pupbn.gabay.BuildConfig
import com.pupbn.gabay.data.local.GabayDatabase
import com.pupbn.gabay.data.local.entity.ScamNumberEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

class GabaySyncManager(private val context: Context) {
    private val client = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .build()
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun syncWithBackend() {
        val apiUrl = BuildConfig.GABAY_API_URL
        if (apiUrl.isBlank()) return

        withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder().url("$apiUrl/api/sync").get().build()
                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful) {
                        val bodyString = response.body?.string()
                        if (!bodyString.isNullOrBlank()) {
                            val root = json.parseToJsonElement(bodyString).jsonObject
                            val numbers = root["scamNumbers"]?.jsonArray
                            val dao = GabayDatabase.getDatabase(context).scamDao()

                            numbers?.forEach { el ->
                                val obj = el.jsonObject
                                val phone = obj["phoneNumber"]?.jsonPrimitive?.content ?: ""
                                val note = obj["note"]?.jsonPrimitive?.content
                                if (phone.isNotBlank()) {
                                    dao.insertScamNumber(ScamNumberEntity(phoneNumber = phone, note = note))
                                }
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("GabaySyncManager", "Sync failed, continuing with local data", e)
            }
        }
    }
}
