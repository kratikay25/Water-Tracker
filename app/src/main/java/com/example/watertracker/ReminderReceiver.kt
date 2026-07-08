package com.example.watertracker

import android.app.*
import android.content.*
import android.os.Build
import androidx.core.app.NotificationCompat

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        // ✅ SMART STOP LOGIC
        val prefs = context.getSharedPreferences("waterApp", Context.MODE_PRIVATE)
        val count = prefs.getInt("count", 0)
        val goal = prefs.getInt("goal", 8)

        if (count >= goal) return

        val channelId = "water_reminder"

        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Water Reminder",
                NotificationManager.IMPORTANCE_HIGH
            )
            manager.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setContentTitle("💧 Drink Water")
            .setContentText("Stay hydrated!")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()

        manager.notify(1, notification)
    }
}