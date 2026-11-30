// Call screening service providing incoming call warnings without blocking, featuring Huwag Sagutin and I-block actions and debug test numbers (FR-08).
package com.pupbn.gabay.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.telecom.Call
import android.telecom.CallScreeningService
import androidx.annotation.RequiresApi
import androidx.core.app.NotificationCompat
import com.pupbn.gabay.BuildConfig
import com.pupbn.gabay.MainActivity
import com.pupbn.gabay.data.local.GabayDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CallScreeningServiceImpl : CallScreeningService() {
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

    companion object {
        // Debug-only test numbers for testing call alerts. Easy to edit. Do not commit real numbers.
        val DEBUG_SCAM_TEST_NUMBERS = listOf("09123456789", "09987654321")
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection == Call.Details.DIRECTION_INCOMING) {
            val handle = callDetails.handle
            val rawNumber = handle?.schemeSpecificPart ?: return
            val normalized = normalizePhoneNumber(rawNumber)

            serviceScope.launch {
                try {
                    val db = GabayDatabase.getDatabase(applicationContext)
                    val scamRecord = db.scamDao().getScamNumber(normalized)
                    val isDebugMatch = BuildConfig.DEBUG && DEBUG_SCAM_TEST_NUMBERS.contains(normalized)

                    if (scamRecord != null || isDebugMatch) {
                        val note = scamRecord?.note ?: "DEBUG TEST SCAM NUMBER"
                        val response = CallResponse.Builder()
                            .setDisallowCall(false)
                            .build()
                        respondToCall(callDetails, response)

                        showScamCallNotification(normalized, note)
                    } else {
                        val response = CallResponse.Builder()
                            .setDisallowCall(false)
                            .build()
                        respondToCall(callDetails, response)
                    }
                } catch (e: Exception) {
                    val response = CallResponse.Builder()
                        .setDisallowCall(false)
                        .build()
                    respondToCall(callDetails, response)
                }
            }
        }
    }

    private fun normalizePhoneNumber(raw: String): String {
        var cleaned = raw.replace(Regex("[\\s\\-\\(\\)]"), "")
        if (cleaned.startsWith("+63")) {
            cleaned = "0" + cleaned.substring(3)
        } else if (cleaned.startsWith("63") && cleaned.length == 12) {
            cleaned = "0" + cleaned.substring(2)
        }
        return cleaned
    }

    private fun showScamCallNotification(number: String, note: String?) {
        val channelId = "scam_call_channel"
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager

        val channel = NotificationChannel(
            channelId,
            "Bala sa Papasok na Tawag",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Bala kapag ang papasok na tawag ay scam"
        }
        notificationManager.createNotificationChannel(channel)

        val mainIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, mainIntent, PendingIntent.FLAG_IMMUTABLE
        )

        val dismissIntent = Intent(this, MainActivity::class.java).setAction("com.pupbn.gabay.ACTION_DISMISS")
        val dismissPendingIntent = PendingIntent.getActivity(this, 1, dismissIntent, PendingIntent.FLAG_IMMUTABLE)

        val blockIntent = Intent(this, MainActivity::class.java).setAction("com.pupbn.gabay.ACTION_BLOCK")
        val blockPendingIntent = PendingIntent.getActivity(this, 2, blockIntent, PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Babala: Kahina-hinalang Tawag!")
            .setContentText("Numero: $number. ${note ?: "Nasa listahan ng scam."}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setContentIntent(pendingIntent)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Huwag Sagutin", dismissPendingIntent)
            .addAction(android.R.drawable.ic_menu_manage, "I-block", blockPendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(2026, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
    }
}
