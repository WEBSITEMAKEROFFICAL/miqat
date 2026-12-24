package com.example.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.local.PrayerDayEntity
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerType

object PrayerAlarmScheduler {

    const val EXTRA_PRAYER_KEY = "extra_prayer_key"
    const val EXTRA_DATE_KEY = "extra_date_key"

    fun scheduleDayAlarms(
        context: Context,
        day: PrayerDayEntity,
        gracePeriodMinutes: Int,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val canExact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

        PrayerType.entries.forEachIndexed { idx, prayer ->
            val time24h = PrayerTimeCalculator.prayerTimeFor(day, prayer)
            val triggerAt = PrayerTimeCalculator.prayerTriggerMillis(
                dateKey = day.dateKey,
                prayerTime24h = time24h,
                gracePeriodMinutes = gracePeriodMinutes
            )
            if (triggerAt <= nowMillis) return@forEachIndexed

            val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
                putExtra(EXTRA_PRAYER_KEY, prayer.key)
                putExtra(EXTRA_DATE_KEY, day.dateKey)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                300 + idx,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            try {
                if (canExact) {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAt,
                        pendingIntent
                    )
                } else {
                    alarmManager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerAt,
                        pendingIntent
                    )
                }
            } catch (_: SecurityException) {
                alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
            }
        }
    }

    fun cancelAllAlarms(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        PrayerType.entries.forEachIndexed { idx, _ ->
            val intent = Intent(context, PrayerAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                300 + idx,
                intent,
                PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
            )
            if (pendingIntent != null) {
                alarmManager.cancel(pendingIntent)
            }
        }
    }
}
