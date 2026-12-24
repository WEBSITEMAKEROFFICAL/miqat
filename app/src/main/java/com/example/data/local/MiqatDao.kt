package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MiqatDao {

    // Prayer schedule
    @Query("SELECT * FROM prayer_days WHERE dateKey = :dateKey LIMIT 1")
    fun observePrayerDay(dateKey: String): Flow<PrayerDayEntity?>

    @Query("SELECT * FROM prayer_days WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getPrayerDay(dateKey: String): PrayerDayEntity?

    @Query("SELECT * FROM prayer_days WHERE yearMonth = :yearMonth ORDER BY dateKey ASC")
    fun observeMonthSchedule(yearMonth: String): Flow<List<PrayerDayEntity>>

    @Query("SELECT COUNT(*) FROM prayer_days WHERE yearMonth = :yearMonth")
    suspend fun countDaysForMonth(yearMonth: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayerDays(days: List<PrayerDayEntity>)

    // Logs
    @Query("SELECT * FROM prayer_logs WHERE dateKey = :dateKey")
    fun observeLogsForDate(dateKey: String): Flow<List<PrayerLogEntity>>

    @Query("SELECT * FROM prayer_logs WHERE dateKey = :dateKey")
    suspend fun getLogsForDate(dateKey: String): List<PrayerLogEntity>

    @Query("SELECT * FROM prayer_logs ORDER BY completedAtMillis DESC LIMIT 70")
    fun observeRecentLogs(): Flow<List<PrayerLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayerLog(log: PrayerLogEntity)

    // Guarded apps
    @Query("SELECT * FROM guarded_apps ORDER BY isGuarded DESC, appLabel ASC")
    fun observeGuardedApps(): Flow<List<GuardedAppEntity>>

    @Query("SELECT packageName FROM guarded_apps WHERE isGuarded = 1")
    suspend fun getGuardedPackageNames(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGuardedApp(app: GuardedAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGuardedApps(apps: List<GuardedAppEntity>)

    @Query("UPDATE guarded_apps SET isGuarded = :isGuarded WHERE packageName = :packageName")
    suspend fun setAppGuarded(packageName: String, isGuarded: Boolean)

    @Query("UPDATE guarded_apps SET isGuarded = :isGuarded")
    suspend fun setAllAppsGuarded(isGuarded: Boolean)

    // Quiz questions
    @Query("SELECT COUNT(*) FROM quiz_questions")
    suspend fun countQuestions(): Int

    @Query("SELECT * FROM quiz_questions WHERE category = :category OR category IN ('general', 'wudu', 'adhkar')")
    suspend fun getQuestionsForPrayer(category: String): List<QuizQuestionEntity>

    @Query("SELECT * FROM quiz_questions")
    suspend fun getAllQuestions(): List<QuizQuestionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuestions(questions: List<QuizQuestionEntity>)
}
