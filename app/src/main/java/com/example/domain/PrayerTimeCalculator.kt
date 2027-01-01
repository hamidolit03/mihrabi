package com.example.domain

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.*

enum class CalculationMethod(
    val key: String,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val fajrAngle: Double,
    val ishaAngle: Double,
    val ishaMinutesAfterMaghrib: Int? = null
) {
    UMM_AL_QURA("UMM_AL_QURA", "أم القرى (مكة)", "Umm al-Qura (Makkah)", "Oumm al-Qoura (La Mecque)", 18.5, 0.0, 90),
    MWL("MWL", "رابطة العالم الإسلامي", "Muslim World League", "Ligue Islamique Mondiale", 18.0, 17.0),
    EGYPT("EGYPT", "الهيئة المصرية العامة", "Egyptian Authority", "Autorité Égyptienne", 19.5, 17.5),
    MOROCCO("MOROCCO", "وزارة الأوقاف المغربية", "Moroccan Ministry / UOIF", "Ministère Marocain / UOIF", 19.0, 17.0),
    ISNA("ISNA", "أمريكا الشمالية (ISNA)", "North America (ISNA)", "Amérique du Nord (ISNA)", 15.0, 15.0),
    KARACHI("KARACHI", "جامعة كراتشي", "Univ. of Karachi", "Université de Karachi", 18.0, 18.0),
    KUWAIT("KUWAIT", "الكويت والخليج", "Kuwait / Gulf", "Koweït / Golfe", 18.0, 17.5);

    companion object {
        fun fromKey(key: String?): CalculationMethod =
            entries.firstOrNull { it.key == key } ?: UMM_AL_QURA
    }
}

enum class AsrJuristicMethod(
    val key: String,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val shadowFactor: Double
) {
    SHAFI("SHAFI", "الجمهور (الشافعي والمالكي والحنبلي)", "Standard (Shafi'i / Maliki / Hanbali)", "Standard (Chaféite / Malékite)", 1.0),
    HANAFI("HANAFI", "المذهب الحنفي", "Hanafi", "Hanafite", 2.0);

    companion object {
        fun fromKey(key: String?): AsrJuristicMethod =
            entries.firstOrNull { it.key == key } ?: SHAFI
    }
}

enum class PrayerType(
    val key: String,
    val nameAr: String,
    val nameEn: String,
    val nameFr: String,
    val isObligatory: Boolean = true
) {
    FAJR("FAJR", "الفجر", "Fajr", "Fajr", true),
    SUNRISE("SUNRISE", "الشروق", "Sunrise", "Lever du soleil", false),
    DHUHR("DHUHR", "الظهر", "Dhuhr", "Dhouhr", true),
    ASR("ASR", "العصر", "Asr", "Asr", true),
    MAGHRIB("MAGHRIB", "المغرب", "Maghrib", "Maghrib", true),
    ISHA("ISHA", "العشاء", "Isha", "Icha", true)
}

data class PrayerOffsets(
    val fajr: Int = 0,
    val sunrise: Int = 0,
    val dhuhr: Int = 0,
    val asr: Int = 0,
    val maghrib: Int = 0,
    val isha: Int = 0
)

data class CityLocation(
    val nameAr: String,
    val nameEn: String,
    val countryAr: String,
    val countryEn: String,
    val latitude: Double,
    val longitude: Double,
    val timeZoneId: String
)

data class PrayerTimeEntry(
    val type: PrayerType,
    val hour: Int,
    val minute: Int,
    val epochMillis: Long
) {
    fun formatted24h(): String = String.format(Locale.US, "%02d:%02d", hour, minute)
}

data class DailyPrayerSchedule(
    val dateKey: String,
    val entries: List<PrayerTimeEntry>,
    val imsakTime: String,
    val iftarTime: String
) {
    fun entryFor(type: PrayerType): PrayerTimeEntry = entries.first { it.type == type }
}

data class NextPrayerInfo(
    val prayer: PrayerTimeEntry,
    val previousPrayer: PrayerTimeEntry,
    val remainingMillis: Long,
    val totalIntervalMillis: Long,
    val elapsedFraction: Float,
    val remainingFraction: Float,
    val isTomorrow: Boolean
)

object PrayerTimeCalculator {
    const val KAABA_LAT = 21.422487
    const val KAABA_LON = 39.826206

    val presetCities: List<CityLocation> = listOf(
        CityLocation("مكة المكرمة", "Makkah", "السعودية", "Saudi Arabia", 21.4225, 39.8262, "Asia/Riyadh"),
        CityLocation("المدينة المنورة", "Madinah", "السعودية", "Saudi Arabia", 24.4672, 39.6112, "Asia/Riyadh"),
        CityLocation("الرياض", "Riyadh", "السعودية", "Saudi Arabia", 24.7136, 46.6753, "Asia/Riyadh"),
        CityLocation("الدار البيضاء", "Casablanca", "المغرب", "Morocco", 33.5731, -7.5898, "Africa/Casablanca"),
        CityLocation("الرباط", "Rabat", "المغرب", "Morocco", 34.0209, -6.8416, "Africa/Casablanca"),
        CityLocation("القاهرة", "Cairo", "مصر", "Egypt", 30.0444, 31.2357, "Africa/Cairo"),
        CityLocation("القدس الشريف", "Jerusalem", "فلسطين", "Palestine", 31.7683, 35.2137, "Asia/Jerusalem"),
        CityLocation("دبي", "Dubai", "الإمارات", "UAE", 25.2048, 55.2708, "Asia/Dubai"),
        CityLocation("الدوحة", "Doha", "قطر", "Qatar", 25.2854, 51.5310, "Asia/Qatar"),
        CityLocation("الكويت", "Kuwait City", "الكويت", "Kuwait", 29.3759, 47.9774, "Asia/Kuwait"),
        CityLocation("عمّان", "Amman", "الأردن", "Jordan", 31.9454, 35.9284, "Asia/Amman"),
        CityLocation("الجزائر", "Algiers", "الجزائر", "Algeria", 36.7538, 3.0588, "Africa/Algiers"),
        CityLocation("تونس", "Tunis", "تونس", "Tunisia", 36.8065, 10.1815, "Africa/Tunis"),
        CityLocation("بغداد", "Baghdad", "العراق", "Iraq", 33.3152, 44.3661, "Asia/Baghdad"),
        CityLocation("مسقط", "Muscat", "عُمان", "Oman", 23.5880, 58.3829, "Asia/Muscat"),
        CityLocation("إسطنبول", "Istanbul", "تركيا", "Turkey", 41.0082, 28.9784, "Europe/Istanbul"),
        CityLocation("جاكرتا", "Jakarta", "إندونيسيا", "Indonesia", -6.2088, 106.8456, "Asia/Jakarta"),
        CityLocation("كوالالمبور", "Kuala Lumpur", "ماليزيا", "Malaysia", 3.1390, 101.6869, "Asia/Kuala_Lumpur"),
        CityLocation("كراتشي", "Karachi", "باكستان", "Pakistan", 24.8607, 67.0011, "Asia/Karachi"),
        CityLocation("باريس", "Paris", "فرنسا", "France", 48.8566, 2.3522, "Europe/Paris"),
        CityLocation("لندن", "London", "المملكة المتحدة", "UK", 51.5074, -0.1278, "Europe/London"),
        CityLocation("برلين", "Berlin", "ألمانيا", "Germany", 52.5200, 13.4050, "Europe/Berlin"),
        CityLocation("نيويورك", "New York", "أمريكا", "USA", 40.7128, -74.0060, "America/New_York"),
        CityLocation("تورنتو", "Toronto", "كندا", "Canada", 43.6532, -79.3832, "America/Toronto")
    )

    fun calculateForDate(
        year: Int,
        month1To12: Int,
        day: Int,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        method: CalculationMethod = CalculationMethod.UMM_AL_QURA,
        asrMethod: AsrJuristicMethod = AsrJuristicMethod.SHAFI,
        offsets: PrayerOffsets = PrayerOffsets()
    ): DailyPrayerSchedule {
        val tz = TimeZone.getTimeZone(timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            set(year, month1To12 - 1, day, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val tzOffsetHours = tz.getOffset(cal.timeInMillis) / 3_600_000.0
        val jd = julianDate(year, month1To12, day) - longitude / (15.0 * 24.0)

        val (declination, eqTime) = sunPosition(jd)
        val dhuhrDecimal = fixHour(12.0 + tzOffsetHours - longitude / 15.0 - eqTime)

        val sunriseDecimal = dhuhrDecimal - sunAngleTime(0.833, latitude, declination)
        val maghribDecimal = dhuhrDecimal + sunAngleTime(0.833, latitude, declination)
        val fajrDecimal = dhuhrDecimal - sunAngleTime(method.fajrAngle, latitude, declination)

        val asrAngle = -Math.toDegrees(
            atan(1.0 / (asrMethod.shadowFactor + tan(Math.toRadians(abs(latitude - declination)))))
        )
        val asrDecimal = dhuhrDecimal + sunAngleTime(asrAngle, latitude, declination)

        val ishaDecimal = if (method.ishaMinutesAfterMaghrib != null) {
            maghribDecimal + method.ishaMinutesAfterMaghrib / 60.0
        } else {
            dhuhrDecimal + sunAngleTime(method.ishaAngle, latitude, declination)
        }

        val rawHours = mapOf(
            PrayerType.FAJR to (fajrDecimal + offsets.fajr / 60.0),
            PrayerType.SUNRISE to (sunriseDecimal + offsets.sunrise / 60.0),
            PrayerType.DHUHR to (dhuhrDecimal + offsets.dhuhr / 60.0),
            PrayerType.ASR to (asrDecimal + offsets.asr / 60.0),
            PrayerType.MAGHRIB to (maghribDecimal + offsets.maghrib / 60.0),
            PrayerType.ISHA to (ishaDecimal + offsets.isha / 60.0)
        )

        val entries = PrayerType.entries.map { type ->
            val hDec = fixHour(rawHours.getValue(type))
            val totalMinutes = (hDec * 60.0).roundToInt().coerceIn(0, 23 * 60 + 59)
            val hr = totalMinutes / 60
            val min = totalMinutes % 60
            val entryCal = Calendar.getInstance(tz).apply {
                set(year, month1To12 - 1, day, hr, min, 0)
                set(Calendar.MILLISECOND, 0)
            }
            PrayerTimeEntry(type = type, hour = hr, minute = min, epochMillis = entryCal.timeInMillis)
        }

        val imsakTotal = ((fixHour(rawHours.getValue(PrayerType.FAJR)) * 60.0).roundToInt() - 10).coerceAtLeast(0)
        val imsakStr = String.format(Locale.US, "%02d:%02d", imsakTotal / 60, imsakTotal % 60)
        val iftarStr = entries.first { it.type == PrayerType.MAGHRIB }.formatted24h()
        val dateKey = String.format(Locale.US, "%04d-%02d-%02d", year, month1To12, day)

        return DailyPrayerSchedule(
            dateKey = dateKey,
            entries = entries,
            imsakTime = imsakStr,
            iftarTime = iftarStr
        )
    }

    fun findNextPrayer(
        nowMillis: Long,
        todaySchedule: DailyPrayerSchedule,
        tomorrowSchedule: DailyPrayerSchedule,
        yesterdaySchedule: DailyPrayerSchedule? = null
    ): NextPrayerInfo {
        val nextIndex = todaySchedule.entries.indexOfFirst { it.epochMillis > nowMillis }
        val isTomorrow = nextIndex == -1
        val nextEntry: PrayerTimeEntry
        val prevEntry: PrayerTimeEntry

        if (!isTomorrow) {
            nextEntry = todaySchedule.entries[nextIndex]
            prevEntry = if (nextIndex > 0) {
                todaySchedule.entries[nextIndex - 1]
            } else {
                yesterdaySchedule?.entryFor(PrayerType.ISHA)
                    ?: todaySchedule.entryFor(PrayerType.ISHA).let { isha ->
                        isha.copy(epochMillis = isha.epochMillis - 86_400_000L)
                    }
            }
        } else {
            nextEntry = tomorrowSchedule.entryFor(PrayerType.FAJR)
            prevEntry = todaySchedule.entryFor(PrayerType.ISHA)
        }

        val totalInterval = (nextEntry.epochMillis - prevEntry.epochMillis).coerceAtLeast(1L)
        val remaining = (nextEntry.epochMillis - nowMillis).coerceIn(0L, totalInterval)
        val remainingFraction = (remaining.toFloat() / totalInterval.toFloat()).coerceIn(0f, 1f)
        val elapsedFraction = (1f - remainingFraction).coerceIn(0f, 1f)

        return NextPrayerInfo(
            prayer = nextEntry,
            previousPrayer = prevEntry,
            remainingMillis = remaining,
            totalIntervalMillis = totalInterval,
            elapsedFraction = elapsedFraction,
            remainingFraction = remainingFraction,
            isTomorrow = isTomorrow
        )
    }

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Double {
        val lat1 = Math.toRadians(latitude)
        val lon1 = Math.toRadians(longitude)
        val lat2 = Math.toRadians(KAABA_LAT)
        val lon2 = Math.toRadians(KAABA_LON)
        val dLon = lon2 - lon1
        val y = sin(dLon) * cos(lat2)
        val x = cos(lat1) * sin(lat2) - sin(lat1) * cos(lat2) * cos(dLon)
        return (Math.toDegrees(atan2(y, x)) + 360.0) % 360.0
    }

    fun calculateDistanceToMakkahKm(latitude: Double, longitude: Double): Double {
        return haversineKm(latitude, longitude, KAABA_LAT, KAABA_LON)
    }

    fun haversineKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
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

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sin(Math.toRadians(g)) + 0.020 * sin(Math.toRadians(2 * g)))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cos(Math.toRadians(e)) * sin(Math.toRadians(l)), cos(Math.toRadians(l)))) / 15.0
        val decl = Math.toDegrees(asin(sin(Math.toRadians(e)) * sin(Math.toRadians(l))))
        val eqTime = q / 15.0 - fixHour(ra)
        return decl to eqTime
    }

    private fun sunAngleTime(angle: Double, latitude: Double, declination: Double): Double {
        val latRad = Math.toRadians(latitude)
        val decRad = Math.toRadians(declination)
        val cosVal = (-sin(Math.toRadians(angle)) - sin(latRad) * sin(decRad)) /
            (cos(latRad) * cos(decRad))
        val clamped = cosVal.coerceIn(-0.9999, 0.9999)
        return Math.toDegrees(acos(clamped)) / 15.0
    }

    private fun fixAngle(a: Double): Double {
        var res = a - 360.0 * floor(a / 360.0)
        if (res < 0) res += 360.0
        return res
    }

    private fun fixHour(h: Double): Double {
        var res = h - 24.0 * floor(h / 24.0)
        if (res < 0) res += 24.0
        return res
    }
}
