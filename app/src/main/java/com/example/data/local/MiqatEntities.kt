package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "prayer_days")
data class PrayerDayEntity(
    @PrimaryKey val dateKey: String, // "YYYY-MM-DD"
    val yearMonth: String,           // "YYYY-MM"
    val hijriDay: String,
    val hijriMonthAr: String,
    val hijriYear: String,
    val weekdayAr: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val city: String,
    val country: String
)

@Entity(
    tableName = "prayer_logs",
    primaryKeys = ["dateKey", "prayerKey"]
)
data class PrayerLogEntity(
    val dateKey: String,
    val prayerKey: String,
    val completedAtMillis: Long,
    val quizCorrectCount: Int,
    val quizTotalAttempts: Int
)

@Entity(tableName = "guarded_apps")
data class GuardedAppEntity(
    @PrimaryKey val packageName: String,
    val appLabel: String,
    val isGuarded: Boolean
)

@Entity(tableName = "quiz_questions")
data class QuizQuestionEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: String,      // "fajr", "dhuhr", "asr", "maghrib", "isha", "general", "wudu", "adhkar"
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctIndex: Int,     // 0..3
    val explanation: String
)
