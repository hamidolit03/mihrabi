package com.example.domain

import com.example.i18n.AppLanguage
import java.util.Calendar
import kotlin.math.floor

data class HijriDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..30
) {
    fun monthName(lang: AppLanguage): String = HijriCalendarEngine.monthName(month, lang)

    fun formatted(lang: AppLanguage): String = when (lang) {
        AppLanguage.AR -> "$day ${monthName(lang)} $year هـ"
        AppLanguage.EN -> "$day ${monthName(lang)} $year AH"
        AppLanguage.FR -> "$day ${monthName(lang)} $year H"
    }
}

data class GregorianDate(val year: Int, val month: Int, val day: Int)

data class IslamicOccasion(
    val id: String,
    val hijriMonth: Int,
    val hijriDay: Int,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val descriptionAr: String,
    val descriptionEn: String,
    val descriptionFr: String,
    val daysRemaining: Int
)

object HijriCalendarEngine {
    private val monthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة"
    )
    private val monthsEn = listOf(
        "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
        "Ramadan", "Shawwal", "Dhu al-Qi'dah", "Dhu al-Hijjah"
    )
    private val monthsFr = listOf(
        "Mouharram", "Safar", "Rabi' al-Awwal", "Rabi' al-Thani",
        "Joumada al-Oula", "Joumada al-Akhira", "Rajab", "Cha'ban",
        "Ramadan", "Chawwal", "Dhou al-Qi'da", "Dhou al-Hijja"
    )

    fun monthName(month1To12: Int, lang: AppLanguage): String {
        val idx = (month1To12 - 1).coerceIn(0, 11)
        return when (lang) {
            AppLanguage.AR -> monthsAr[idx]
            AppLanguage.EN -> monthsEn[idx]
            AppLanguage.FR -> monthsFr[idx]
        }
    }

    fun gregorianToHijri(year: Int, month1To12: Int, day: Int, offsetDays: Int = 0): HijriDate {
        val jd = gregorianToJulianDay(year, month1To12, day) + offsetDays
        return julianDayToHijri(jd)
    }

    fun hijriToGregorian(hYear: Int, hMonth1To12: Int, hDay: Int, offsetDays: Int = 0): GregorianDate {
        val jd = hijriToJulianDay(hYear, hMonth1To12, hDay) - offsetDays
        return julianDayToGregorian(jd)
    }

    fun todayHijri(offsetDays: Int = 0): HijriDate {
        val cal = Calendar.getInstance()
        return gregorianToHijri(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
            offsetDays
        )
    }

    fun upcomingOccasions(today: HijriDate, offsetDays: Int = 0): List<IslamicOccasion> {
        val todayJd = hijriToJulianDay(today.year, today.month, today.day)
        data class RawOccasion(
            val id: String,
            val m: Int,
            val d: Int,
            val ar: String,
            val en: String,
            val fr: String,
            val dAr: String,
            val dEn: String,
            val dFr: String
        )
        val raw = listOf(
            RawOccasion("ramadan", 9, 1, "بداية شهر رمضان", "Start of Ramadan", "Début du Ramadan", "شهر الصيام والقرآن والرحمة", "Month of fasting, Quran, and mercy", "Mois du jeûne, du Coran et de la miséricorde"),
            RawOccasion("qadr", 9, 27, "ليلة القدر (المتحراة)", "Laylat al-Qadr (27th)", "Nuit du Destin (27e)", "خير من ألف شهر في العشر الأواخر", "Better than a thousand months", "Meilleure que mille mois"),
            RawOccasion("eid_fitr", 10, 1, "عيد الفطر المبارك", "Eid al-Fitr", "Aïd al-Fitr", "فرحة إتمام صيام شهر رمضان", "Celebration marking the end of Ramadan", "Fête marquant la fin du Ramadan"),
            RawOccasion("arafah", 12, 9, "يوم عرفة", "Day of Arafah", "Jour d'Arafat", "صيامه يكفّر سنتين وهو أعظم أيام الدعاء", "Fasting expiates two years; peak day of Hajj", "Le jeûne expie deux années; grand jour du Hajj"),
            RawOccasion("eid_adha", 12, 10, "عيد الأضحى المبارك", "Eid al-Adha", "Aïd al-Adha", "عيد التضحية والحج الأكبر", "Festival of Sacrifice", "Fête du Sacrifice"),
            RawOccasion("new_year", 1, 1, "رأس السنة الهجرية", "Islamic New Year", "Nouvel An Hégirien", "بداية العام الهجري الجديد", "Beginning of the new Hijri year", "Début de la nouvelle année hégirienne"),
            RawOccasion("ashura", 1, 10, "يوم عاشوراء", "Day of Ashura", "Jour d'Achoura", "يُستحب صيامه مع يوم قبله أو بعده", "Recommended day of voluntary fasting", "Jour recommandé de jeûne surérogatoire"),
            RawOccasion("mawlid", 3, 12, "ذكرى المولد النبوي", "Prophet's Birth Remembrance", "Commémoration de la Naissance", "استحضار السيرة النبوية العطرة", "Reflecting on the Prophetic biography", "Méditation sur la Sira du Prophète"),
            RawOccasion("isra", 7, 27, "ذكرى الإسراء والمعراج", "Isra and Mi'raj", "Isra et Mi'raj", "رحلة الإسراء وفرض الصلوات الخمس", "The Night Journey when the five prayers were ordained", "Le Voyage Nocturne et l'institution des 5 prières"),
            RawOccasion("shaban", 8, 15, "ليلة النصف من شعبان", "Mid-Sha'ban", "Mi-Cha'ban", "الاستعداد الروحي لشهر رمضان", "Spiritual preparation for Ramadan", "Préparation spirituelle pour le Ramadan")
        )
        return raw.map { item ->
            var targetJd = hijriToJulianDay(today.year, item.m, item.d)
            if (targetJd < todayJd) {
                targetJd = hijriToJulianDay(today.year + 1, item.m, item.d)
            }
            val diff = (targetJd - todayJd).coerceAtLeast(0)
            IslamicOccasion(
                id = item.id,
                hijriMonth = item.m,
                hijriDay = item.d,
                titleAr = item.ar,
                titleEn = item.en,
                titleFr = item.fr,
                descriptionAr = item.dAr,
                descriptionEn = item.dEn,
                descriptionFr = item.dFr,
                daysRemaining = diff
            )
        }.sortedBy { it.daysRemaining }
    }

    private fun gregorianToJulianDay(y: Int, m: Int, d: Int): Int {
        val a = (14 - m) / 12
        val yr = y + 4800 - a
        val mo = m + 12 * a - 3
        return d + (153 * mo + 2) / 5 + 365 * yr + yr / 4 - yr / 100 + yr / 400 - 32045
    }

    private fun julianDayToGregorian(jd: Int): GregorianDate {
        val l = jd + 68569
        val n = (4 * l) / 146097
        val l2 = l - (146097 * n + 3) / 4
        val i = (4000 * (l2 + 1)) / 1461001
        val l3 = l2 - (1461 * i) / 4 + 31
        val j = (80 * l3) / 2447
        val d = l3 - (2447 * j) / 80
        val l4 = j / 11
        val m = j + 2 - 12 * l4
        val y = 100 * (n - 49) + i + l4
        return GregorianDate(y, m, d)
    }

    private fun hijriToJulianDay(year: Int, month: Int, day: Int): Int {
        return day +
            ceilInt(29.5 * (month - 1)) +
            (year - 1) * 354 +
            floor((3.0 + 11.0 * year) / 30.0).toInt() +
            1948440 - 385
    }

    private fun julianDayToHijri(jd: Int): HijriDate {
        val l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        val l2 = l - 10631 * n + 354
        val j = ((10985 - l2) / 5316) * ((50 * l2) / 17719) + (l2 / 5670) * ((43 * l2) / 15238)
        val l3 = l2 - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val month = (24 * l3) / 709
        val day = l3 - (709 * month) / 24
        val year = 30 * n + j - 30
        return HijriDate(year = year, month = month.coerceIn(1, 12), day = day.coerceIn(1, 30))
    }

    private fun ceilInt(x: Double): Int = kotlin.math.ceil(x).toInt()
}
