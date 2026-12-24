package com.example.domain

enum class PrayerType(
    val key: String,
    val arabicName: String,
    val rakatCount: Int,
    val shortHint: String
) {
    FAJR("fajr", "الفجر", 2, "ركعتان جهراً • وقبلها سُنة ركعتين"),
    DHUHR("dhuhr", "الظهر", 4, "أربع ركعات سرّاً • تفتح أبواب السماء"),
    ASR("asr", "العصر", 4, "أربع ركعات سرّاً • الصلاة الوسطى"),
    MAGHRIB("maghrib", "المغرب", 3, "ثلاث ركعات • يجهر في الأوليين"),
    ISHA("isha", "العشاء", 4, "أربع ركعات • يجهر في الأوليين");

    companion object {
        fun fromKey(key: String?): PrayerType {
            return entries.firstOrNull { it.key == key } ?: DHUHR
        }
    }
}

enum class ThemeMode(val key: String, val arabicLabel: String) {
    SYSTEM("system", "تلقائي"),
    LIGHT("light", "نهاري"),
    DARK("dark", "ليلي");

    companion object {
        fun fromKey(key: String?): ThemeMode = entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

data class CityPreset(
    val city: String,
    val country: String,
    val arabicLabel: String,
    val defaultMethod: Int
)

val POPULAR_ARAB_CITIES = listOf(
    CityPreset("Makkah", "Saudi Arabia", "مكة المكرمة", 4),
    CityPreset("Madinah", "Saudi Arabia", "المدينة المنورة", 4),
    CityPreset("Riyadh", "Saudi Arabia", "الرياض", 4),
    CityPreset("Jeddah", "Saudi Arabia", "جدة", 4),
    CityPreset("Cairo", "Egypt", "القاهرة", 5),
    CityPreset("Alexandria", "Egypt", "الإسكندرية", 5),
    CityPreset("Amman", "Jordan", "عمّان", 23),
    CityPreset("Jerusalem", "Palestine", "القدس", 23),
    CityPreset("Baghdad", "Iraq", "بغداد", 3),
    CityPreset("Kuwait City", "Kuwait", "الكويت", 9),
    CityPreset("Doha", "Qatar", "الدوحة", 10),
    CityPreset("Dubai", "United Arab Emirates", "دبي", 16),
    CityPreset("Abu Dhabi", "United Arab Emirates", "أبوظبي", 16),
    CityPreset("Muscat", "Oman", "مسقط", 4),
    CityPreset("Manama", "Bahrain", "المنامة", 4),
    CityPreset("Beirut", "Lebanon", "بيروت", 3),
    CityPreset("Casablanca", "Morocco", "الدار البيضاء", 21),
    CityPreset("Rabat", "Morocco", "الرباط", 21),
    CityPreset("Algiers", "Algeria", "الجزائر", 19),
    CityPreset("Tunis", "Tunisia", "تونس", 18),
    CityPreset("Khartoum", "Sudan", "الخرطوم", 5),
    CityPreset("Sanaa", "Yemen", "صنعاء", 4),
    CityPreset("Istanbul", "Turkey", "إسطنبول", 13),
    CityPreset("London", "United Kingdom", "لندن", 3)
)

data class CalculationMethodOption(
    val id: Int,
    val arabicName: String
)

val CALCULATION_METHODS = listOf(
    CalculationMethodOption(4, "أم القرى — مكة المكرمة"),
    CalculationMethodOption(5, "الهيئة المصرية العامة للمساحة"),
    CalculationMethodOption(3, "رابطة العالم الإسلامي"),
    CalculationMethodOption(23, "وزارة الأوقاف — الأردن"),
    CalculationMethodOption(9, "الكويت"),
    CalculationMethodOption(10, "قطر"),
    CalculationMethodOption(16, "دبي — الإمارات"),
    CalculationMethodOption(18, "تونس"),
    CalculationMethodOption(19, "الجزائر"),
    CalculationMethodOption(21, "المغرب"),
    CalculationMethodOption(13, "رئاسة الشؤون الدينية — تركيا"),
    CalculationMethodOption(2, "الجمعية الإسلامية لأمريكا الشمالية (ISNA)")
)

data class PrayerScheduleItem(
    val type: PrayerType,
    val timeText: String,       // 24h "04:52"
    val displayTime12h: String, // "4:52 ص"
    val minutesOfDay: Int,
    val isCompleted: Boolean,
    val isCurrent: Boolean,
    val isNext: Boolean
)

data class MonthlyActivationStatus(
    val isActivatedForCurrentMonth: Boolean,
    val hasAnyCachedData: Boolean,
    val currentYearMonth: String,
    val activatedYearMonth: String,
    val lastSyncTimestamp: Long,
    val daysCached: Int,
    val daysRemainingInMonth: Int,
    val cityArabicLabel: String,
    val cityQuery: String,
    val countryQuery: String
)

data class PermissionHealth(
    val hasUsageStats: Boolean,
    val hasOverlay: Boolean,
    val hasNotifications: Boolean,
    val hasExactAlarm: Boolean
) {
    val coreGrantedCount: Int
        get() = listOf(hasUsageStats, hasOverlay, hasNotifications, hasExactAlarm).count { it }
    val allGranted: Boolean
        get() = hasUsageStats && hasOverlay && hasNotifications
}

data class ActivePrayerLockInfo(
    val isLocked: Boolean,
    val prayerType: PrayerType,
    val triggeredAtMillis: Long,
    val dateKey: String,
    val isManualPreview: Boolean = false
)

data class AdhkarItem(
    val id: Int,
    val text: String,
    val targetCount: Int,
    val benefit: String
)

val POST_PRAYER_ADHKAR = listOf(
    AdhkarItem(1, "أستغفر الله", 3, "قال النبي ﷺ كان إذا انصرف من صلاته استغفر ثلاثاً"),
    AdhkarItem(2, "سبحان الله", 33, "تُكتب لك ثلاث وثلاثون تسبيحة"),
    AdhkarItem(3, "الحمد لله", 33, "تمتلئ بها الموازين حمداً وشكراً"),
    AdhkarItem(4, "الله أكبر", 34, "تمام المائة؛ غُفرت خطاياه وإن كانت مثل زبد البحر")
)
