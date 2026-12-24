package com.example.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.data.local.GuardedAppEntity
import com.example.data.local.MiqatDao
import com.example.data.local.MiqatPreferences
import com.example.data.local.MiqatSettings
import com.example.data.local.PrayerDayEntity
import com.example.data.local.PrayerLogEntity
import com.example.data.local.QuizQuestionEntity
import com.example.data.local.SeedQuizQuestions
import com.example.data.remote.AladhanApiService
import com.example.data.remote.AladhanDayData
import com.example.domain.MonthlyActivationStatus
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerType
import com.example.domain.ThemeMode
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

sealed class SyncResult {
    data class Success(val daysSaved: Int, val cityArabic: String) : SyncResult()
    data class Error(val message: String, val isOffline: Boolean = false) : SyncResult()
}

class MiqatRepository(
    private val context: Context,
    private val dao: MiqatDao,
    val preferences: MiqatPreferences
) {
    private val appsProvider = InstalledAppsProvider(context)

    private val api: AladhanApiService by lazy {
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(logging)
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.aladhan.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AladhanApiService::class.java)
    }

    val settingsFlow: Flow<MiqatSettings> = preferences.settingsFlow
    val recentLogsFlow: Flow<List<PrayerLogEntity>> = dao.observeRecentLogs()
    val guardedAppsFlow: Flow<List<GuardedAppEntity>> = dao.observeGuardedApps()

    fun observeTodaySchedule(): Flow<PrayerDayEntity?> {
        return dao.observePrayerDay(PrayerTimeCalculator.todayDateKey())
    }

    fun observeTodayLogs(): Flow<List<PrayerLogEntity>> {
        return dao.observeLogsForDate(PrayerTimeCalculator.todayDateKey())
    }

    fun observeCurrentMonthSchedule(): Flow<List<PrayerDayEntity>> {
        return dao.observeMonthSchedule(PrayerTimeCalculator.currentYearMonth())
    }

    fun observeActivationStatus(): Flow<MonthlyActivationStatus> {
        val ym = PrayerTimeCalculator.currentYearMonth()
        return combine(settingsFlow, dao.observeMonthSchedule(ym)) { settings, days ->
            MonthlyActivationStatus(
                isActivatedForCurrentMonth = settings.activatedYearMonth == ym && days.isNotEmpty(),
                hasAnyCachedData = days.isNotEmpty(),
                currentYearMonth = ym,
                activatedYearMonth = settings.activatedYearMonth,
                lastSyncTimestamp = settings.lastSyncTimestamp,
                daysCached = days.size,
                daysRemainingInMonth = PrayerTimeCalculator.daysRemainingInCurrentMonth(),
                cityArabicLabel = settings.cityArabicLabel,
                cityQuery = settings.cityQuery,
                countryQuery = settings.countryQuery
            )
        }
    }

    fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    suspend fun ensureQuizQuestionsSeeded() = withContext(Dispatchers.IO) {
        if (dao.countQuestions() == 0) {
            dao.insertQuestions(SeedQuizQuestions.all)
        }
    }

    suspend fun syncMonthlyScheduleByCity(
        cityQuery: String,
        countryQuery: String,
        cityArabicLabel: String,
        method: Int
    ): SyncResult = withContext(Dispatchers.IO) {
        if (!isOnline()) {
            return@withContext SyncResult.Error(
                message = "لا يوجد اتصال بالإنترنت حالياً. يرجى الاتصال مرة واحدة هذا الشهر لتحميل مواقيت الصلاة وتفعيل التطبيق.",
                isOffline = true
            )
        }
        try {
            val (year, month) = PrayerTimeCalculator.currentYearAndMonth()
            val response = api.getMonthlyCalendarByCity(
                year = year,
                month = month,
                city = cityQuery,
                country = countryQuery,
                method = method
            )
            if (response.code != 200 || response.data.isEmpty()) {
                return@withContext SyncResult.Error("تعذّر جلب مواقيت الصلاة للمدينة المختارة. تأكد من الاسم وحاول مجدداً.")
            }

            val entities = response.data.map { mapToEntity(it, cityQuery, countryQuery) }
            dao.insertPrayerDays(entities)
            val ym = PrayerTimeCalculator.currentYearMonth()
            preferences.setMonthlyActivation(
                yearMonth = ym,
                timestamp = System.currentTimeMillis(),
                cityQuery = cityQuery,
                countryQuery = countryQuery,
                cityArabicLabel = cityArabicLabel,
                method = method
            )
            ensureQuizQuestionsSeeded()
            SyncResult.Success(daysSaved = entities.size, cityArabic = cityArabicLabel)
        } catch (e: Exception) {
            SyncResult.Error("حدث خطأ أثناء الاتصال بخادم المواقيت: ${e.localizedMessage ?: "حاول مجدداً"}")
        }
    }

    suspend fun syncMonthlyScheduleByCoordinates(
        latitude: Double,
        longitude: Double,
        cityArabicLabel: String,
        method: Int
    ): SyncResult = withContext(Dispatchers.IO) {
        if (!isOnline()) {
            return@withContext SyncResult.Error(
                message = "لا يوجد اتصال بالإنترنت حالياً. يرجى الاتصال مرة واحدة هذا الشهر لتحميل مواقيت الصلاة وتفعيل التطبيق.",
                isOffline = true
            )
        }
        try {
            val (year, month) = PrayerTimeCalculator.currentYearAndMonth()
            val response = api.getMonthlyCalendarByCoordinates(
                year = year,
                month = month,
                latitude = latitude,
                longitude = longitude,
                method = method
            )
            if (response.code != 200 || response.data.isEmpty()) {
                return@withContext SyncResult.Error("تعذّر جلب مواقيت الصلاة لموقعك الحالي.")
            }
            val label = cityArabicLabel.ifBlank { "موقعي الحالي" }
            val entities = response.data.map { mapToEntity(it, label, "GPS") }
            dao.insertPrayerDays(entities)
            val ym = PrayerTimeCalculator.currentYearMonth()
            preferences.setMonthlyActivation(
                yearMonth = ym,
                timestamp = System.currentTimeMillis(),
                cityQuery = label,
                countryQuery = "GPS",
                cityArabicLabel = label,
                method = method
            )
            ensureQuizQuestionsSeeded()
            SyncResult.Success(daysSaved = entities.size, cityArabic = label)
        } catch (e: Exception) {
            SyncResult.Error("حدث خطأ أثناء جلب المواقيت حسب الموقع: ${e.localizedMessage ?: "حاول مجدداً"}")
        }
    }

    private fun mapToEntity(day: AladhanDayData, city: String, country: String): PrayerDayEntity {
        // Aladhan date format: "DD-MM-YYYY" -> "YYYY-MM-DD"
        val parts = day.date.gregorian.date.split("-")
        val isoDate = if (parts.size == 3) "${parts[2]}-${parts[1]}-${parts[0]}" else day.date.gregorian.date
        val ym = isoDate.take(7)
        val weekdayAr = day.date.hijri.weekday.ar ?: day.date.gregorian.weekday.ar ?: translateWeekday(day.date.gregorian.weekday.en)
        return PrayerDayEntity(
            dateKey = isoDate,
            yearMonth = ym,
            hijriDay = day.date.hijri.day,
            hijriMonthAr = day.date.hijri.month.ar,
            hijriYear = day.date.hijri.year,
            weekdayAr = weekdayAr,
            fajr = PrayerTimeCalculator.cleanTimeString(day.timings.fajr),
            sunrise = PrayerTimeCalculator.cleanTimeString(day.timings.sunrise),
            dhuhr = PrayerTimeCalculator.cleanTimeString(day.timings.dhuhr),
            asr = PrayerTimeCalculator.cleanTimeString(day.timings.asr),
            maghrib = PrayerTimeCalculator.cleanTimeString(day.timings.maghrib),
            isha = PrayerTimeCalculator.cleanTimeString(day.timings.isha),
            city = city,
            country = country
        )
    }

    private fun translateWeekday(en: String): String = when (en.lowercase()) {
        "saturday" -> "السبت"
        "sunday" -> "الأحد"
        "monday" -> "الإثنين"
        "tuesday" -> "الثلاثاء"
        "wednesday" -> "الأربعاء"
        "thursday" -> "الخميس"
        "friday" -> "الجمعة"
        else -> en
    }

    suspend fun getTodayPrayerDay(): PrayerDayEntity? = withContext(Dispatchers.IO) {
        dao.getPrayerDay(PrayerTimeCalculator.todayDateKey())
    }

    suspend fun getTomorrowPrayerDay(): PrayerDayEntity? = withContext(Dispatchers.IO) {
        val tomorrowMillis = System.currentTimeMillis() + 24L * 60L * 60L * 1000L
        dao.getPrayerDay(PrayerTimeCalculator.todayDateKey(tomorrowMillis))
    }

    suspend fun refreshInstalledApps(): List<InstalledAppItem> = withContext(Dispatchers.IO) {
        val savedList = dao.getGuardedPackageNames().toSet()
        val items = appsProvider.loadLaunchableApps(savedList.associateWith { true })
        // Persist any new apps seamlessly only if DB was empty
        if (savedList.isEmpty() && items.isNotEmpty()) {
            dao.upsertGuardedApps(appsProvider.toEntities(items))
        }
        items
    }

    suspend fun setAppGuarded(packageName: String, label: String, isGuarded: Boolean) = withContext(Dispatchers.IO) {
        dao.upsertGuardedApp(GuardedAppEntity(packageName, label, isGuarded))
    }

    suspend fun setMultipleAppsGuarded(items: List<InstalledAppItem>, guarded: Boolean) = withContext(Dispatchers.IO) {
        dao.upsertGuardedApps(items.map { GuardedAppEntity(it.packageName, it.label, guarded) })
    }

    suspend fun getGuardedPackageNames(): Set<String> = withContext(Dispatchers.IO) {
        dao.getGuardedPackageNames().toSet()
    }

    suspend fun loadQuizDeck(prayerType: PrayerType, requiredCount: Int): List<QuizQuestionEntity> = withContext(Dispatchers.IO) {
        ensureQuizQuestionsSeeded()
        val pool = dao.getQuestionsForPrayer(prayerType.key).ifEmpty { dao.getAllQuestions() }
        val prayerSpecific = pool.filter { it.category == prayerType.key }.shuffled()
        val generalPool = pool.filter { it.category != prayerType.key }.shuffled()
        // Prioritize at least 1 prayer-specific question, then fill with shuffled general/wudu/adhkar questions
        val ordered = prayerSpecific.take(2) + generalPool + prayerSpecific.drop(2)
        ordered.distinctBy { it.id }.take((requiredCount + 6).coerceAtLeast(10))
    }

    suspend fun recordPrayerCompletedAndUnlock(
        prayerType: PrayerType,
        dateKey: String,
        correctCount: Int,
        totalAttempts: Int,
        isManualPreview: Boolean
    ) = withContext(Dispatchers.IO) {
        if (!isManualPreview) {
            val targetDate = dateKey.ifBlank { PrayerTimeCalculator.todayDateKey() }
            dao.insertPrayerLog(
                PrayerLogEntity(
                    dateKey = targetDate,
                    prayerKey = prayerType.key,
                    completedAtMillis = System.currentTimeMillis(),
                    quizCorrectCount = correctCount,
                    quizTotalAttempts = totalAttempts
                )
            )
        }
        preferences.setActiveLock(
            isLocked = false,
            prayerType = prayerType,
            dateKey = dateKey,
            isManualPreview = false
        )
    }

    suspend fun evaluateAndSyncLockState() = withContext(Dispatchers.IO) {
        val settings = preferences.getSettings()
        if (!settings.guardEnabled) return@withContext
        val today = dao.getPrayerDay(PrayerTimeCalculator.todayDateKey()) ?: return@withContext
        val todayKey = PrayerTimeCalculator.todayDateKey()
        val completedKeys = dao.getLogsForDate(todayKey).map { it.prayerKey }.toSet()
        val uncompleted = PrayerTimeCalculator.findActiveUncompletedPrayer(
            today = today,
            completedKeys = completedKeys,
            gracePeriodMinutes = settings.gracePeriodMinutes
        )
        if (uncompleted != null) {
            val alreadyLockedSame = settings.activeLock.isLocked &&
                !settings.activeLock.isManualPreview &&
                settings.activeLock.prayerType == uncompleted &&
                settings.activeLock.dateKey == todayKey
            if (!alreadyLockedSame) {
                preferences.setActiveLock(
                    isLocked = true,
                    prayerType = uncompleted,
                    dateKey = todayKey,
                    isManualPreview = false
                )
            }
        } else if (settings.activeLock.isLocked && !settings.activeLock.isManualPreview) {
            preferences.setActiveLock(
                isLocked = false,
                prayerType = settings.activeLock.prayerType,
                dateKey = todayKey,
                isManualPreview = false
            )
        }
    }

    suspend fun triggerManualLockPreview(prayerType: PrayerType) = withContext(Dispatchers.IO) {
        preferences.setActiveLock(
            isLocked = true,
            prayerType = prayerType,
            dateKey = PrayerTimeCalculator.todayDateKey(),
            isManualPreview = true
        )
    }

    suspend fun getTodayCompletedKeys(): Set<String> = withContext(Dispatchers.IO) {
        dao.getLogsForDate(PrayerTimeCalculator.todayDateKey()).map { it.prayerKey }.toSet()
    }

    suspend fun setThemeMode(mode: ThemeMode) = preferences.setThemeMode(mode)
}
