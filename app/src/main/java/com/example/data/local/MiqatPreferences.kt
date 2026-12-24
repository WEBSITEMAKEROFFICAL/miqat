package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.ActivePrayerLockInfo
import com.example.domain.PrayerType
import com.example.domain.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.miqatDataStore by preferencesDataStore(name = "miqat_preferences")

data class MiqatSettings(
    val activatedYearMonth: String = "",
    val lastSyncTimestamp: Long = 0L,
    val cityQuery: String = "Makkah",
    val countryQuery: String = "Saudi Arabia",
    val cityArabicLabel: String = "مكة المكرمة",
    val calculationMethod: Int = 4,
    val guardEnabled: Boolean = true,
    val strictMode: Boolean = true,
    val lockAllNewAppsByDefault: Boolean = false,
    val gracePeriodMinutes: Int = 0,
    val questionsPerPrayer: Int = 3,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val onboardingCompleted: Boolean = false,
    val emergencyUnlockUsedForKey: String = "",
    val activeLock: ActivePrayerLockInfo = ActivePrayerLockInfo(
        isLocked = false,
        prayerType = PrayerType.DHUHR,
        triggeredAtMillis = 0L,
        dateKey = ""
    )
)

class MiqatPreferences(private val context: Context) {

    private object Keys {
        val ACTIVATED_YEAR_MONTH = stringPreferencesKey("activated_year_month")
        val LAST_SYNC_TIMESTAMP = longPreferencesKey("last_sync_timestamp")
        val CITY_QUERY = stringPreferencesKey("city_query")
        val COUNTRY_QUERY = stringPreferencesKey("country_query")
        val CITY_ARABIC_LABEL = stringPreferencesKey("city_arabic_label")
        val CALCULATION_METHOD = intPreferencesKey("calculation_method")
        val GUARD_ENABLED = booleanPreferencesKey("guard_enabled")
        val STRICT_MODE = booleanPreferencesKey("strict_mode")
        val LOCK_ALL_BY_DEFAULT = booleanPreferencesKey("lock_all_by_default")
        val GRACE_PERIOD_MINUTES = intPreferencesKey("grace_period_minutes")
        val QUESTIONS_PER_PRAYER = intPreferencesKey("questions_per_prayer")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val EMERGENCY_UNLOCK_KEY = stringPreferencesKey("emergency_unlock_key")

        // Active lock state
        val IS_LOCKED = booleanPreferencesKey("active_is_locked")
        val LOCKED_PRAYER_KEY = stringPreferencesKey("active_locked_prayer_key")
        val LOCK_TRIGGERED_AT = longPreferencesKey("active_lock_triggered_at")
        val LOCK_DATE_KEY = stringPreferencesKey("active_lock_date_key")
        val LOCK_IS_PREVIEW = booleanPreferencesKey("active_lock_is_preview")
        val TEMP_PAUSE_UNTIL = longPreferencesKey("temp_pause_until")
    }

    val settingsFlow: Flow<MiqatSettings> = context.miqatDataStore.data.map { prefs ->
        MiqatSettings(
            activatedYearMonth = prefs[Keys.ACTIVATED_YEAR_MONTH] ?: "",
            lastSyncTimestamp = prefs[Keys.LAST_SYNC_TIMESTAMP] ?: 0L,
            cityQuery = prefs[Keys.CITY_QUERY] ?: "Makkah",
            countryQuery = prefs[Keys.COUNTRY_QUERY] ?: "Saudi Arabia",
            cityArabicLabel = prefs[Keys.CITY_ARABIC_LABEL] ?: "مكة المكرمة",
            calculationMethod = prefs[Keys.CALCULATION_METHOD] ?: 4,
            guardEnabled = prefs[Keys.GUARD_ENABLED] ?: true,
            strictMode = prefs[Keys.STRICT_MODE] ?: true,
            lockAllNewAppsByDefault = prefs[Keys.LOCK_ALL_BY_DEFAULT] ?: false,
            gracePeriodMinutes = prefs[Keys.GRACE_PERIOD_MINUTES] ?: 0,
            questionsPerPrayer = prefs[Keys.QUESTIONS_PER_PRAYER] ?: 3,
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
            onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            emergencyUnlockUsedForKey = prefs[Keys.EMERGENCY_UNLOCK_KEY] ?: "",
            activeLock = ActivePrayerLockInfo(
                isLocked = prefs[Keys.IS_LOCKED] ?: false,
                prayerType = PrayerType.fromKey(prefs[Keys.LOCKED_PRAYER_KEY]),
                triggeredAtMillis = prefs[Keys.LOCK_TRIGGERED_AT] ?: 0L,
                dateKey = prefs[Keys.LOCK_DATE_KEY] ?: "",
                isManualPreview = prefs[Keys.LOCK_IS_PREVIEW] ?: false
            )
        )
    }

    suspend fun getSettings(): MiqatSettings = settingsFlow.first()

    suspend fun getTempPauseUntil(): Long {
        return context.miqatDataStore.data.first()[Keys.TEMP_PAUSE_UNTIL] ?: 0L
    }

    suspend fun setMonthlyActivation(
        yearMonth: String,
        timestamp: Long,
        cityQuery: String,
        countryQuery: String,
        cityArabicLabel: String,
        method: Int
    ) {
        context.miqatDataStore.edit { prefs ->
            prefs[Keys.ACTIVATED_YEAR_MONTH] = yearMonth
            prefs[Keys.LAST_SYNC_TIMESTAMP] = timestamp
            prefs[Keys.CITY_QUERY] = cityQuery
            prefs[Keys.COUNTRY_QUERY] = countryQuery
            prefs[Keys.CITY_ARABIC_LABEL] = cityArabicLabel
            prefs[Keys.CALCULATION_METHOD] = method
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun updateCity(cityQuery: String, countryQuery: String, cityArabicLabel: String, method: Int) {
        context.miqatDataStore.edit { prefs ->
            prefs[Keys.CITY_QUERY] = cityQuery
            prefs[Keys.COUNTRY_QUERY] = countryQuery
            prefs[Keys.CITY_ARABIC_LABEL] = cityArabicLabel
            prefs[Keys.CALCULATION_METHOD] = method
        }
    }

    suspend fun updateCalculationMethod(method: Int) {
        context.miqatDataStore.edit { it[Keys.CALCULATION_METHOD] = method }
    }

    suspend fun setGuardEnabled(enabled: Boolean) {
        context.miqatDataStore.edit { it[Keys.GUARD_ENABLED] = enabled }
    }

    suspend fun setStrictMode(enabled: Boolean) {
        context.miqatDataStore.edit { it[Keys.STRICT_MODE] = enabled }
    }

    suspend fun setGracePeriodMinutes(minutes: Int) {
        context.miqatDataStore.edit { it[Keys.GRACE_PERIOD_MINUTES] = minutes.coerceIn(0, 30) }
    }

    suspend fun setQuestionsPerPrayer(count: Int) {
        context.miqatDataStore.edit { it[Keys.QUESTIONS_PER_PRAYER] = count.coerceIn(2, 5) }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.miqatDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setActiveLock(
        isLocked: Boolean,
        prayerType: PrayerType,
        dateKey: String,
        isManualPreview: Boolean = false
    ) {
        context.miqatDataStore.edit { prefs ->
            prefs[Keys.IS_LOCKED] = isLocked
            prefs[Keys.LOCKED_PRAYER_KEY] = prayerType.key
            prefs[Keys.LOCK_DATE_KEY] = dateKey
            prefs[Keys.LOCK_TRIGGERED_AT] = if (isLocked) System.currentTimeMillis() else 0L
            prefs[Keys.LOCK_IS_PREVIEW] = isManualPreview
            if (!isLocked) {
                prefs[Keys.TEMP_PAUSE_UNTIL] = 0L
            }
        }
    }

    suspend fun grantEmergencyPause(prayerDateAndKey: String, durationMillis: Long = 2 * 60 * 1000L) {
        context.miqatDataStore.edit { prefs ->
            prefs[Keys.EMERGENCY_UNLOCK_KEY] = prayerDateAndKey
            prefs[Keys.TEMP_PAUSE_UNTIL] = System.currentTimeMillis() + durationMillis
        }
    }
}
