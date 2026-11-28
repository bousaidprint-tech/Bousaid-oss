package com.bousaid.os.islamic.prayer

import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

enum class CalculationMethod(
    val id: String,
    val label: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaFixedMinutesAfterMaghrib: Int? = null
) {
    MWL("MWL", "Muslim World League", 18.0, 17.0),
    ISNA("ISNA", "ISNA (North America)", 15.0, 15.0),
    UMM_AL_QURA("UMM_AL_QURA", "Umm al-Qura (Makkah)", 18.5, 0.0, 90),
    EGYPTIAN("EGYPTIAN", "Egyptian General Authority", 19.5, 17.5),
    KARACHI("KARACHI", "University of Islamic Sciences, Karachi", 18.0, 18.0);

    companion object {
        fun fromId(id: String): CalculationMethod =
            entries.firstOrNull { it.id == id } ?: MWL
    }
}

data class DailyPrayerTimes(
    val fajr: LocalTime,
    val sunrise: LocalTime,
    val dhuhr: LocalTime,
    val asr: LocalTime,
    val maghrib: LocalTime,
    val isha: LocalTime
)

object PrayerTimeCalculator {

    fun calculate(
        date: LocalDate,
        latitude: Double,
        longitude: Double,
        zoneId: ZoneId = ZoneId.systemDefault(),
        method: CalculationMethod = CalculationMethod.MWL
    ): DailyPrayerTimes {
        val jd = julianDate(date.year, date.monthValue, date.dayOfMonth) - longitude / 360.0
        val d = jd - 2451545.0

        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2.0 * g))
        val e = 23.439 - 0.00000036 * d

        val ra = fixHour(atan2Deg(cosDeg(e) * sinDeg(l), cosDeg(l)) / 15.0)
        val decl = asinDeg(sinDeg(e) * sinDeg(l))
        val eqTime = q / 15.0 - ra

        val tzOffsetHours = zoneId.rules.getOffset(date.atStartOfDay()).totalSeconds / 3600.0
        val dhuhrHour = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqTime)

        val sunriseHour = dhuhrHour - sunAngleTime(0.833, latitude, decl)
        val sunsetHour = dhuhrHour + sunAngleTime(0.833, latitude, decl)
        val fajrHour = dhuhrHour - sunAngleTime(method.fajrAngle, latitude, decl)

        // Shafi'i Asr (shadow factor = 1)
        val asrAngle = -atanDeg(1.0 / (1.0 + tanDeg(kotlin.math.abs(latitude - decl))))
        val asrHour = dhuhrHour + sunAngleTime(asrAngle, latitude, decl)

        val ishaHour = if (method.ishaFixedMinutesAfterMaghrib != null) {
            sunsetHour + method.ishaFixedMinutesAfterMaghrib / 60.0
        } else {
            dhuhrHour + sunAngleTime(method.ishaAngle, latitude, decl)
        }

        return DailyPrayerTimes(
            fajr = toLocalTime(fajrHour),
            sunrise = toLocalTime(sunriseHour),
            dhuhr = toLocalTime(dhuhrHour),
            asr = toLocalTime(asrHour),
            maghrib = toLocalTime(sunsetHour),
            isha = toLocalTime(ishaHour)
        )
    }

    private fun sunAngleTime(angle: Double, lat: Double, decl: Double): Double {
        val numerator = -sinDeg(angle) - sinDeg(lat) * sinDeg(decl)
        val denominator = cosDeg(lat) * cosDeg(decl)
        val ratio = (numerator / denominator).coerceIn(-1.0, 1.0)
        return acosDeg(ratio) / 15.0
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun toLocalTime(hours: Double): LocalTime {
        val normalized = fixHour(hours)
        val h = floor(normalized).toInt().coerceIn(0, 23)
        val m = floor((normalized - h) * 60.0).toInt().coerceIn(0, 59)
        return LocalTime.of(h, m)
    }

    private fun fixAngle(a: Double): Double = a - 360.0 * floor(a / 360.0)
    private fun fixHour(h: Double): Double = h - 24.0 * floor(h / 24.0)
    private fun sinDeg(d: Double): Double = sin(Math.toRadians(d))
    private fun cosDeg(d: Double): Double = cos(Math.toRadians(d))
    private fun tanDeg(d: Double): Double = tan(Math.toRadians(d))
    private fun asinDeg(x: Double): Double = Math.toDegrees(asin(x))
    private fun acosDeg(x: Double): Double = Math.toDegrees(acos(x))
    private fun atanDeg(x: Double): Double = Math.toDegrees(atan(x))
    private fun atan2Deg(y: Double, x: Double): Double = Math.toDegrees(atan2(y, x))
}
