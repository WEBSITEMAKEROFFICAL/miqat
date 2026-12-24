package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.MiqatApplication
import com.example.data.local.MiqatSettings
import com.example.data.local.PrayerDayEntity
import com.example.data.local.PrayerLogEntity
import com.example.data.repository.InstalledAppItem
import com.example.data.repository.SyncResult
import com.example.domain.MonthlyActivationStatus
import com.example.domain.PermissionHealth
import com.example.domain.PrayerScheduleItem
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerType
import com.example.domain.ThemeMode
import com.example.service.PermissionChecker
import com.example.service.PrayerAlarmScheduler
import com.example.service.PrayerGuardService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HomeSnapshot(
    val todayDay: PrayerDayEntity? = null,
    val scheduleItems: List<PrayerScheduleItem> = emptyList(),
    val completedTodayCount: Int = 0,
    val nextPrayerName: String = "",
    val nextPrayerType: PrayerType? = null,
    val countdownText: String = "00:00:00",
    val streakDays: Int = 0,
    val weekCompletionMap: List<Pair<String, Int>> = emptyList() // day label -> completed count out of 5
)

sealed class SyncUiState {
    data object Idle : SyncUiState()
    data object Loading : SyncUiState()
    data class Success(val message: String) : SyncUiState()
    data class Error(val message: String, val isOffline: Boolean) : SyncUiState()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = (application as MiqatApplication).repository

    val settings: StateFlow<MiqatSettings> = repo.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MiqatSettings()
    )

    val activationStatus: StateFlow<MonthlyActivationStatus> = repo.observeActivationStatus().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MonthlyActivationStatus(
            isActivatedForCurrentMonth = false,
            hasAnyCachedData = false,
            currentYearMonth = PrayerTimeCalculator.currentYearMonth(),
            activatedYearMonth = "",
            lastSyncTimestamp = 0L,
            daysCached = 0,
            daysRemainingInMonth = PrayerTimeCalculator.daysRemainingInCurrentMonth(),
            cityArabicLabel = "مكة المكرمة",
            cityQuery = "Makkah",
            countryQuery = "Saudi Arabia"
        )
    )

    val monthSchedule: StateFlow<List<PrayerDayEntity>> = repo.observeCurrentMonthSchedule().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private val _tickerMillis = MutableStateFlow(System.currentTimeMillis())
    private val _syncState = MutableStateFlow<SyncUiState>(SyncUiState.Idle)
    val syncState: StateFlow<SyncUiState> = _syncState.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledAppItem>>(emptyList())
    val installedApps: StateFlow<List<InstalledAppItem>> = _installedApps.asStateFlow()

    private val _appsLoading = MutableStateFlow(false)
    val appsLoading: StateFlow<Boolean> = _appsLoading.asStateFlow()

    private val _permissionHealth = MutableStateFlow(PermissionChecker.inspect(application))
    val permissionHealth: StateFlow<PermissionHealth> = _permissionHealth.asStateFlow()

    private val _isOnline = MutableStateFlow(repo.isOnline())
    val isOnline: StateFlow<Boolean> = _isOnline.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val homeSnapshot: StateFlow<HomeSnapshot> = combine(
        repo.observeTodaySchedule(),
        repo.observeTodayLogs(),
        repo.recentLogsFlow,
        _tickerMillis
    ) { todayDay, todayLogs, recentLogs, now ->
        val completedKeys = todayLogs.map { it.prayerKey }.toSet()
        val items = if (todayDay != null) {
            PrayerTimeCalculator.buildScheduleItems(todayDay, completedKeys, now)
        } else {
            emptyList()
        }
        val nextPair = PrayerTimeCalculator.findNextPrayer(todayDay, null, now)
        val countdown = if (nextPair != null) {
            PrayerTimeCalculator.formatCountdown(nextPair.second - now)
        } else {
            "--:--:--"
        }
        val (streak, weekList) = computeStreakAndWeek(recentLogs, now)

        HomeSnapshot(
            todayDay = todayDay,
            scheduleItems = items,
            completedTodayCount = completedKeys.size,
            nextPrayerName = nextPair?.first?.arabicName ?: "",
            nextPrayerType = nextPair?.first,
            countdownText = countdown,
            streakDays = streak,
            weekCompletionMap = weekList
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeSnapshot()
    )

    init {
        startClockTicker()
        loadInstalledApps()
        refreshRuntimeStatus()
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                _tickerMillis.value = System.currentTimeMillis()
                delay(1000L)
            }
        }
    }

    fun refreshRuntimeStatus() {
        _permissionHealth.value = PermissionChecker.inspect(getApplication())
        _isOnline.value = repo.isOnline()
        viewModelScope.launch {
            repo.evaluateAndSyncLockState()
            val currentSettings = repo.preferences.getSettings()
            if (currentSettings.guardEnabled) {
                val today = repo.getTodayPrayerDay()
                if (today != null) {
                    PrayerAlarmScheduler.scheduleDayAlarms(
                        context = getApplication(),
                        day = today,
                        gracePeriodMinutes = currentSettings.gracePeriodMinutes
                    )
                    if (PermissionChecker.hasNotificationPermission(getApplication()) ||
                        PermissionChecker.hasUsageStatsPermission(getApplication())
                    ) {
                        PrayerGuardService.start(getApplication())
                    }
                }
            }
        }
    }

    fun loadInstalledApps() {
        viewModelScope.launch {
            _appsLoading.value = true
            _installedApps.value = repo.refreshInstalledApps()
            _appsLoading.value = false
        }
    }

    fun toggleAppGuarded(item: InstalledAppItem, guarded: Boolean) {
        _installedApps.update { list ->
            list.map { if (it.packageName == item.packageName) it.copy(isGuarded = guarded) else it }
                .sortedWith(compareByDescending<InstalledAppItem> { it.isGuarded }.thenBy { it.label.lowercase() })
        }
        viewModelScope.launch {
            repo.setAppGuarded(item.packageName, item.label, guarded)
        }
    }

    fun setAllAppsGuarded(guarded: Boolean) {
        val current = _installedApps.value
        _installedApps.value = current.map { it.copy(isGuarded = guarded) }
        viewModelScope.launch {
            repo.setMultipleAppsGuarded(current, guarded)
            _snackbarMessage.value = if (guarded) "تم تفعيل قفل جميع التطبيقات المختارة" else "تم إلغاء قفل جميع التطبيقات"
        }
    }

    fun syncMonthlyByCity(
        cityQuery: String,
        countryQuery: String,
        cityArabicLabel: String,
        method: Int
    ) {
        viewModelScope.launch {
            _syncState.value = SyncUiState.Loading
            _isOnline.value = repo.isOnline()
            when (val result = repo.syncMonthlyScheduleByCity(cityQuery, countryQuery, cityArabicLabel, method)) {
                is SyncResult.Success -> {
                    _syncState.value = SyncUiState.Success(
                        "تم تفعيل الشهر بنجاح! تم حفظ ${result.daysSaved} يوماً لـ ${result.cityArabic} (يعمل دون إنترنت)."
                    )
                    refreshRuntimeStatus()
                }
                is SyncResult.Error -> {
                    _syncState.value = SyncUiState.Error(result.message, result.isOffline)
                }
            }
        }
    }

    fun syncMonthlyByCoordinates(
        latitude: Double,
        longitude: Double,
        cityArabicLabel: String,
        method: Int
    ) {
        viewModelScope.launch {
            _syncState.value = SyncUiState.Loading
            _isOnline.value = repo.isOnline()
            when (val result = repo.syncMonthlyScheduleByCoordinates(latitude, longitude, cityArabicLabel, method)) {
                is SyncResult.Success -> {
                    _syncState.value = SyncUiState.Success(
                        "تم تحديد موقعك وتفعيل الشهر بنجاح (${result.daysSaved} يوماً دون إنترنت)."
                    )
                    refreshRuntimeStatus()
                }
                is SyncResult.Error -> {
                    _syncState.value = SyncUiState.Error(result.message, result.isOffline)
                }
            }
        }
    }

    fun clearSyncState() {
        _syncState.value = SyncUiState.Idle
    }

    fun setGuardEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repo.preferences.setGuardEnabled(enabled)
            if (enabled) {
                refreshRuntimeStatus()
                _snackbarMessage.value = "تم تفعيل حارس الصلاة"
            } else {
                PrayerAlarmScheduler.cancelAllAlarms(getApplication())
                PrayerGuardService.stop(getApplication())
                _snackbarMessage.value = "تم إيقاف حارس الصلاة مؤقتاً"
            }
        }
    }

    fun setStrictMode(enabled: Boolean) {
        viewModelScope.launch {
            repo.preferences.setStrictMode(enabled)
        }
    }

    fun setGracePeriodMinutes(minutes: Int) {
        viewModelScope.launch {
            repo.preferences.setGracePeriodMinutes(minutes)
            val today = repo.getTodayPrayerDay()
            if (today != null) {
                PrayerAlarmScheduler.scheduleDayAlarms(getApplication(), today, minutes)
            }
        }
    }

    fun setQuestionsPerPrayer(count: Int) {
        viewModelScope.launch {
            repo.preferences.setQuestionsPerPrayer(count)
        }
    }

    fun setCalculationMethod(methodId: Int) {
        viewModelScope.launch {
            repo.preferences.updateCalculationMethod(methodId)
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            repo.setThemeMode(mode)
        }
    }

    fun triggerPreviewLock(onReady: (PrayerType) -> Unit) {
        val currentPrayer = homeSnapshot.value.scheduleItems.firstOrNull { it.isCurrent }?.type
            ?: PrayerType.DHUHR
        viewModelScope.launch {
            repo.triggerManualLockPreview(currentPrayer)
            onReady(currentPrayer)
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun postMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    private fun computeStreakAndWeek(
        logs: List<PrayerLogEntity>,
        nowMillis: Long
    ): Pair<Int, List<Pair<String, Int>>> {
        val countByDate = logs.groupBy { it.dateKey }.mapValues { it.value.size }
        val dayFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val arDayFmt = SimpleDateFormat("EEE", Locale("ar"))

        val weekList = (6 downTo 0).map { daysAgo ->
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -daysAgo)
            }
            val key = dayFmt.format(Date(cal.timeInMillis))
            val label = arDayFmt.format(Date(cal.timeInMillis)).take(6)
            label to (countByDate[key] ?: 0).coerceAtMost(5)
        }

        // Consecutive days with at least 1 prayer logged (counting from today or yesterday)
        var streak = 0
        for (daysAgo in 0..30) {
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                add(Calendar.DAY_OF_YEAR, -daysAgo)
            }
            val key = dayFmt.format(Date(cal.timeInMillis))
            val count = countByDate[key] ?: 0
            if (count > 0) {
                streak++
            } else if (daysAgo > 0) {
                break
            }
        }
        return streak to weekList
    }
}
