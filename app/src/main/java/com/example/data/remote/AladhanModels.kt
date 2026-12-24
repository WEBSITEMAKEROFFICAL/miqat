package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class AladhanCalendarResponse(
    @Json(name = "code") val code: Int,
    @Json(name = "status") val status: String,
    @Json(name = "data") val data: List<AladhanDayData>
)

@JsonClass(generateAdapter = true)
data class AladhanDayData(
    @Json(name = "timings") val timings: AladhanTimings,
    @Json(name = "date") val date: AladhanDate
)

@JsonClass(generateAdapter = true)
data class AladhanTimings(
    @Json(name = "Fajr") val fajr: String,
    @Json(name = "Sunrise") val sunrise: String,
    @Json(name = "Dhuhr") val dhuhr: String,
    @Json(name = "Asr") val asr: String,
    @Json(name = "Maghrib") val maghrib: String,
    @Json(name = "Isha") val isha: String
)

@JsonClass(generateAdapter = true)
data class AladhanDate(
    @Json(name = "gregorian") val gregorian: AladhanGregorian,
    @Json(name = "hijri") val hijri: AladhanHijri
)

@JsonClass(generateAdapter = true)
data class AladhanGregorian(
    @Json(name = "date") val date: String, // "DD-MM-YYYY"
    @Json(name = "weekday") val weekday: AladhanWeekday
)

@JsonClass(generateAdapter = true)
data class AladhanWeekday(
    @Json(name = "en") val en: String,
    @Json(name = "ar") val ar: String? = null
)

@JsonClass(generateAdapter = true)
data class AladhanHijri(
    @Json(name = "day") val day: String,
    @Json(name = "year") val year: String,
    @Json(name = "month") val month: AladhanHijriMonth,
    @Json(name = "weekday") val weekday: AladhanWeekday
)

@JsonClass(generateAdapter = true)
data class AladhanHijriMonth(
    @Json(name = "ar") val ar: String,
    @Json(name = "en") val en: String
)
