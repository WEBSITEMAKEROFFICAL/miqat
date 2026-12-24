package com.example.domain

import com.example.data.local.PrayerDayEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object PrayerTimeCalculator {

    fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(nowMillis))
    }

    fun currentYearMonth(nowMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat("yyyy-MM", Locale.US)
        return sdf.format(Date(nowMillis))
    }

    fun currentYearAndMonth(nowMillis: Long = System.currentTimeMillis()): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return cal.get(Calendar.YEAR) to (cal.get(Calendar.MONTH) + 1)
    }

    fun daysRemainingInCurrentMonth(nowMillis: Long = System.currentTimeMillis()): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val today = cal.get(Calendar.DAY_OF_MONTH)
        return (maxDay - today + 1).coerceAtLeast(0)
    }

    fun cleanTimeString(raw: String): String {
        // Aladhan returns "04:52 (+03)" or "04:52 (AST)"
        return raw.substringBefore(" ").trim()
    }

    fun parseMinutesOfDay(time24h: String): Int {
        val cleaned = cleanTimeString(time24h)
        val parts = cleaned.split(":")
        if (parts.size < 2) return 0
        val hour = parts[0].toIntOrNull() ?: 0
        val minute = parts[1].toIntOrNull() ?: 0
        return (hour.coerceIn(0, 23) * 60) + minute.coerceIn(0, 59)
    }

    fun formatArabic12Hour(time24h: String): String {
        val cleaned = cleanTimeString(time24h)
        val parts = cleaned.split(":")
        if (parts.size < 2) return cleaned
        val hour24 = parts[0].toIntOrNull() ?: 0
        val minute = parts[1].toIntOrNull() ?: 0
        val period = if (hour24 < 12) "ص" else "م"
        val hour12 = when {
            hour24 == 0 -> 12
            hour24 > 12 -> hour24 - 12
            else -> hour24
        }
        return String.format(Locale.US, "%d:%02d %s", hour12, minute, period)
    }

    fun prayerTimeFor(day: PrayerDayEntity, type: PrayerType): String {
        return when (type) {
            PrayerType.FAJR -> cleanTimeString(day.fajr)
            PrayerType.DHUHR -> cleanTimeString(day.dhuhr)
            PrayerType.ASR -> cleanTimeString(day.asr)
            PrayerType.MAGHRIB -> cleanTimeString(day.maghrib)
            PrayerType.ISHA -> cleanTimeString(day.isha)
        }
    }

    fun currentMinutesOfDay(nowMillis: Long = System.currentTimeMillis()): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun buildScheduleItems(
        day: PrayerDayEntity,
        completedKeys: Set<String>,
        nowMillis: Long = System.currentTimeMillis()
    ): List<PrayerScheduleItem> {
        val nowMin = currentMinutesOfDay(nowMillis)
        val entries = PrayerType.entries.map { type ->
            val raw = prayerTimeFor(day, type)
            type to raw
        }

        val currentIdx = entries.indexOfLast { (_, raw) ->
            parseMinutesOfDay(raw) <= nowMin
        }
        val nextIdx = entries.indexOfFirst { (_, raw) ->
            parseMinutesOfDay(raw) > nowMin
        }

        return entries.mapIndexed { idx, (type, raw) ->
            PrayerScheduleItem(
                type = type,
                timeText = raw,
                displayTime12h = formatArabic12Hour(raw),
                minutesOfDay = parseMinutesOfDay(raw),
                isCompleted = completedKeys.contains(type.key),
                isCurrent = idx == currentIdx,
                isNext = idx == nextIdx
            )
        }
    }

    fun findNextPrayer(
        today: PrayerDayEntity?,
        tomorrow: PrayerDayEntity?,
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<PrayerType, Long>? {
        if (today == null) return null
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        val nowMin = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

        for (type in PrayerType.entries) {
            val min = parseMinutesOfDay(prayerTimeFor(today, type))
            if (min > nowMin) {
                val target = Calendar.getInstance().apply {
                    timeInMillis = nowMillis
                    set(Calendar.HOUR_OF_DAY, min / 60)
                    set(Calendar.MINUTE, min % 60)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                return type to target.timeInMillis
            }
        }

        // Next prayer is tomorrow's Fajr
        val fajrSource = tomorrow ?: today
        val fajrMin = parseMinutesOfDay(prayerTimeFor(fajrSource, PrayerType.FAJR))
        val target = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, fajrMin / 60)
            set(Calendar.MINUTE, fajrMin % 60)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return PrayerType.FAJR to target.timeInMillis
    }

    fun findActiveUncompletedPrayer(
        today: PrayerDayEntity?,
        completedKeys: Set<String>,
        gracePeriodMinutes: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): PrayerType? {
        if (today == null) return null
        val nowMin = currentMinutesOfDay(nowMillis)
        // Check from latest passed prayer backwards
        val passed = PrayerType.entries
            .map { it to parseMinutesOfDay(prayerTimeFor(today, it)) }
            .filter { (_, min) -> nowMin >= min + gracePeriodMinutes }
            .lastOrNull() ?: return null

        val (prayer, _) = passed
        return if (!completedKeys.contains(prayer.key)) prayer else null
    }

    fun formatCountdown(millisRemaining: Long): String {
        val totalSeconds = (millisRemaining / 1000L).coerceAtLeast(0L)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }

    fun prayerTriggerMillis(
        dateKey: String,
        prayerTime24h: String,
        gracePeriodMinutes: Int = 0
    ): Long {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val date = sdf.parse(dateKey) ?: return System.currentTimeMillis()
        val cal = Calendar.getInstance().apply {
            time = date
            val min = parseMinutesOfDay(prayerTime24h) + gracePeriodMinutes
            set(Calendar.HOUR_OF_DAY, (min / 60).coerceIn(0, 23))
            set(Calendar.MINUTE, (min % 60).coerceIn(0, 59))
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }
}
