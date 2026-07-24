package com.example.notifications

import android.util.Log
import com.example.data.AppDatabase
import com.example.data.JobAlertNotification
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ApexFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)

        val data = remoteMessage.data
        val title = data["title"] ?: remoteMessage.notification?.title ?: "New Target Role Opening"
        val company = data["company"] ?: "Apex Partner Network"
        val location = data["location"] ?: "Remote / Hybrid"
        val salary = data["salary"] ?: "$130k - $180k"
        val atsScore = data["ats_score"]?.toIntOrNull() ?: 92

        // 1. Post System Notification
        NotificationHelper.showJobAlertNotification(
            context = applicationContext,
            title = title,
            company = company,
            salary = salary,
            location = location,
            atsScore = atsScore
        )

        // 2. Persist to Room DB so it shows in the app UI notification log
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val db = AppDatabase.getDatabase(applicationContext)
                db.careerDao().insertJobAlertNotification(
                    JobAlertNotification(
                        title = title,
                        company = company,
                        location = location,
                        salary = salary,
                        atsScore = atsScore,
                        timestamp = System.currentTimeMillis()
                    )
                )
            } catch (e: Exception) {
                Log.e("ApexFCM", "Failed to persist FCM alert to Room database", e)
            }
        }
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("ApexFCM", "Refreshed FCM Device Registration Token: $token")
        // Store in SharedPreferences or send to backend service
        val prefs = applicationContext.getSharedPreferences("fcm_prefs", MODE_PRIVATE)
        prefs.edit().putString("fcm_token", token).apply()
    }

    companion object {
        const val TAG = "ApexFirebaseMessagingService"
    }
}
