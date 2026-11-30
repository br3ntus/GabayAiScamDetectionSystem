// Call screening service inspecting incoming calls against known scam numbers (FR-08).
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
import com.pupbn.gabay.MainActivity
import com.pupbn.gabay.data.local.GabayDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class CallScreeningServiceImpl : CallScreeningService() {
    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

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

                    if (scamRecord != null) {
                        val response = CallResponse.Builder()
                            .setDisallowCall(true)
                            .setRejectCall(true)
                            .setSkipCallLog(false)
                            .setSkipNotification(false)
                            .build()
                        respondToCall(callDetails, response)

                        showScamCallNotification(normalized, scamRecord.note)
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

        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_alert)
            .setContentTitle("Babala: Kahina-hinalang Tawag!")
            .setContentText("Numero: $number. ${note ?: "Nasa listahan ng scam."}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_CALL)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(2026, notification)
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceJob.cancel()
    }
}
