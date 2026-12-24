package com.example.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.example.R

object NotificationHelper {
    const val CHANNEL_GUARD = "miqat_guard_channel"
    const val CHANNEL_PRAYER = "miqat_prayer_channel"
    const val NOTIFICATION_ID_GUARD = 1001
    const val NOTIFICATION_ID_PRAYER = 2001

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return

            val guardChannel = NotificationChannel(
                CHANNEL_GUARD,
                context.getString(R.string.notification_channel_guard_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.notification_channel_guard_desc)
                setShowBadge(false)
            }

            val prayerChannel = NotificationChannel(
                CHANNEL_PRAYER,
                context.getString(R.string.notification_channel_prayer_name),
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = context.getString(R.string.notification_channel_prayer_desc)
                enableVibration(true)
            }

            nm.createNotificationChannel(guardChannel)
            nm.createNotificationChannel(prayerChannel)
        }
    }
}
