package com.bousaid.os.core.util

import java.time.LocalDate
import java.time.chrono.HijrahDate
import java.time.temporal.ChronoField

data class HijriDateInfo(
    val year: Int,
    val month: Int,
    val day: Int,
    val monthNameEn: String,
    val monthNameAr: String,
    val monthNameFr: String,
    val isRamadan: Boolean
)

object HijriCalendar {

    private val monthsEn = listOf(
        "Muharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )

    private val monthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )

    private val monthsFr = listOf(
        "Mouharram", "Safar", "Rabi al-Awwal", "Rabi al-Thani",
        "Joumada al-Oula", "Joumada al-Akhira", "Rajab", "Chaabane",
        "Ramadan", "Chawwal", "Dhou al-Qi'da", "Dhou al-Hijja"
    )

    fun today(date: LocalDate = LocalDate.now()): HijriDateInfo {
        val hijrah = HijrahDate.from(date)
        val year = hijrah.get(ChronoField.YEAR)
        val month = hijrah.get(ChronoField.MONTH_OF_YEAR)
        val day = hijrah.get(ChronoField.DAY_OF_MONTH)
        val idx = (month - 1).coerceIn(0, 11)
        return HijriDateInfo(
            year = year,
            month = month,
            day = day,
            monthNameEn = monthsEn[idx],
            monthNameAr = monthsAr[idx],
            monthNameFr = monthsFr[idx],
            isRamadan = month == 9
        )
    }
}
