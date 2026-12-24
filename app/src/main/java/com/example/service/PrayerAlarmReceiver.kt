package com.example.service

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.example.LockOverlayActivity
import com.example.MiqatApplication
import com.example.R
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class PrayerAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val prayerKey = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_PRAYER_KEY)
        val dateKey = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_DATE_KEY)
            ?: PrayerTimeCalculator.todayDateKey()
        val prayerType = PrayerType.fromKey(prayerKey)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as? MiqatApplication ?: return@launch
                val repo = app.repository
                val settings = repo.preferences.getSettings()
                if (!settings.guardEnabled) return@launch

                val completedKeys = repo.getTodayCompletedKeys()
                if (completedKeys.contains(prayerType.key)) return@launch

                repo.preferences.setActiveLock(
                    isLocked = true,
                    prayerType = prayerType,
                    dateKey = dateKey,
                    isManualPreview = false
                )

                NotificationHelper.ensureChannels(context)
                val lockIntent = Intent(context, LockOverlayActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    putExtra(LockOverlayActivity.EXTRA_PRAYER_KEY, prayerType.key)
                    putExtra(LockOverlayActivity.EXTRA_DATE_KEY, dateKey)
                }
                val contentPending = PendingIntent.getActivity(
                    context,
                    prayerType.ordinal + 50,
                    lockIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val notification = NotificationCompat.Builder(context, NotificationHelper.CHANNEL_PRAYER)
                    .setSmallIcon(R.mipmap.ic_launcher)
                    .setContentTitle("حان وقت صلاة ${prayerType.arabicName}")
                    .setContentText("تم قفل التطبيقات المختارة. صلِّ ثم أجب عن الأسئلة للفتح.")
                    .setPriority(NotificationCompat.PRIORITY_HIGH)
                    .setCategory(NotificationCompat.CATEGORY_ALARM)
                    .setAutoCancel(true)
                    .setContentIntent(contentPending)
                    .build()

                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                if (PermissionChecker.hasNotificationPermission(context)) {
                    nm?.notify(NotificationHelper.NOTIFICATION_ID_PRAYER, notification)
                }

                // Ensure guard foreground service is running
                PrayerGuardService.start(context)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
