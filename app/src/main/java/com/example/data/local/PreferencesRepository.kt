package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.AsrJuristicMethod
import com.example.domain.CalculationMethod
import com.example.domain.PrayerOffsets
import com.example.domain.PrayerType
import com.example.i18n.AppLanguage
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.mihrabDataStore: DataStore<Preferences> by preferencesDataStore(name = "mihrab_prefs")

enum class AdhanSoundMode(
    val key: String,
    val labelAr: String,
    val labelEn: String,
    val labelFr: String
) {
    ADHAN_CHIME("ADHAN_CHIME", "نغمة الأذان", "Adhan Chime", "Sonnerie Adhan"),
    SOFT_TONE("SOFT_TONE", "نغمة هادئة", "Soft Tone", "Ton doux"),
    SYSTEM_ALARM("SYSTEM_ALARM", "نغمة النظام", "System Tone", "Son système"),
    SILENT("SILENT", "صامت (إشعار فقط)", "Silent", "Silencieux");

    companion object {
        fun fromKey(key: String?): AdhanSoundMode =
            entries.firstOrNull { it.key == key } ?: ADHAN_CHIME
    }
}

enum class AlertDisplayBehavior(
    val key: String,
    val labelAr: String,
    val labelEn: String,
    val labelFr: String
) {
    SMART_ADAPTIVE("SMART_ADAPTIVE", "ذكي", "Smart", "Intelligent"),
    ALWAYS_FULL_SCREEN("ALWAYS_FULL_SCREEN", "ملء الشاشة", "Full Screen", "Plein écran"),
    COMPACT_BANNER_ONLY("COMPACT_BANNER_ONLY", "إشعار مصغّر", "Banner Only", "Bannière");

    companion object {
        fun fromKey(key: String?): AlertDisplayBehavior =
            entries.firstOrNull { it.key == key } ?: SMART_ADAPTIVE
    }
}

data class UserSettings(
    val language: AppLanguage = AppLanguage.AR,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val accentPalette: AccentPalette = AccentPalette.EMERALD,
    val fontScale: Float = 1.0f,
    val cityNameAr: String = "مكة المكرمة",
    val cityNameEn: String = "Makkah",
    val latitude: Double = 21.4225,
    val longitude: Double = 39.8262,
    val timeZoneId: String = "Asia/Riyadh",
    val calcMethod: CalculationMethod = CalculationMethod.UMM_AL_QURA,
    val asrMethod: AsrJuristicMethod = AsrJuristicMethod.SHAFI,
    val hijriOffset: Int = 0,
    val offsets: PrayerOffsets = PrayerOffsets(),
    val enabledAdhanPrayers: Set<String> = setOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA"),
    val preAlertMinutes: Int = 10,
    val muezzinName: String = "مشاري العفاسي",
    val adhanSoundMode: AdhanSoundMode = AdhanSoundMode.ADHAN_CHIME,
    val silentPrayerMode: Boolean = false,
    val alertDisplayBehavior: AlertDisplayBehavior = AlertDisplayBehavior.SMART_ADAPTIVE,
    val fullScreenOnAdhan: Boolean = true,
    val fullScreenOnPreAlert: Boolean = true,
    val showOngoingCountdownBar: Boolean = true,
    val travelModeEnabled: Boolean = false,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val selectedQariId: String = "ar.alafasy",
    val totalTasbihCount: Long = 0L,
    val qadaFastingRemaining: Int = 0,
    val appRatingStars: Int = 0,
    val appRatingRatedAt: Long = 0L
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent_palette")
        val FONT_SCALE = floatPreferencesKey("font_scale")
        val CITY_AR = stringPreferencesKey("city_ar")
        val CITY_EN = stringPreferencesKey("city_en")
        val LAT = doublePreferencesKey("latitude")
        val LON = doublePreferencesKey("longitude")
        val TZ = stringPreferencesKey("timezone_id")
        val CALC_METHOD = stringPreferencesKey("calc_method")
        val ASR_METHOD = stringPreferencesKey("asr_method")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val OFF_FAJR = intPreferencesKey("off_fajr")
        val OFF_SUNRISE = intPreferencesKey("off_sunrise")
        val OFF_DHUHR = intPreferencesKey("off_dhuhr")
        val OFF_ASR = intPreferencesKey("off_asr")
        val OFF_MAGHRIB = intPreferencesKey("off_maghrib")
        val OFF_ISHA = intPreferencesKey("off_isha")
        val ADHAN_SET = stringSetPreferencesKey("enabled_adhan")
        val PRE_ALERT = intPreferencesKey("pre_alert_min")
        val MUEZZIN = stringPreferencesKey("muezzin_name")
        val ADHAN_SOUND_MODE = stringPreferencesKey("adhan_sound_mode")
        val SILENT_MODE = booleanPreferencesKey("silent_prayer_mode")
        val ALERT_DISPLAY_BEHAVIOR = stringPreferencesKey("alert_display_behavior")
        val FULL_SCREEN_ON_ADHAN = booleanPreferencesKey("full_screen_on_adhan")
        val FULL_SCREEN_ON_PRE_ALERT = booleanPreferencesKey("full_screen_on_pre_alert")
        val SHOW_ONGOING_COUNTDOWN_BAR = booleanPreferencesKey("show_ongoing_countdown_bar")
        val TRAVEL_MODE = booleanPreferencesKey("travel_mode")
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val QARI_ID = stringPreferencesKey("qari_id")
        val TOTAL_TASBIH = longPreferencesKey("total_tasbih")
        val QADA_FASTING = intPreferencesKey("qada_fasting")
        val APP_RATING_STARS = intPreferencesKey("app_rating_stars")
        val APP_RATING_RATED_AT = longPreferencesKey("app_rating_rated_at")
    }

    val settingsFlow: Flow<UserSettings> = context.mihrabDataStore.data
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { p ->
            UserSettings(
                language = AppLanguage.fromCode(p[Keys.LANGUAGE]),
                themeMode = ThemeMode.fromKey(p[Keys.THEME_MODE]),
                accentPalette = AccentPalette.fromKey(p[Keys.ACCENT]),
                fontScale = (p[Keys.FONT_SCALE] ?: 1.0f).coerceIn(0.85f, 1.35f),
                cityNameAr = p[Keys.CITY_AR] ?: "مكة المكرمة",
                cityNameEn = p[Keys.CITY_EN] ?: "Makkah",
                latitude = p[Keys.LAT] ?: 21.4225,
                longitude = p[Keys.LON] ?: 39.8262,
                timeZoneId = p[Keys.TZ] ?: "Asia/Riyadh",
                calcMethod = CalculationMethod.fromKey(p[Keys.CALC_METHOD]),
                asrMethod = AsrJuristicMethod.fromKey(p[Keys.ASR_METHOD]),
                hijriOffset = (p[Keys.HIJRI_OFFSET] ?: 0).coerceIn(-2, 2),
                offsets = PrayerOffsets(
                    fajr = p[Keys.OFF_FAJR] ?: 0,
                    sunrise = p[Keys.OFF_SUNRISE] ?: 0,
                    dhuhr = p[Keys.OFF_DHUHR] ?: 0,
                    asr = p[Keys.OFF_ASR] ?: 0,
                    maghrib = p[Keys.OFF_MAGHRIB] ?: 0,
                    isha = p[Keys.OFF_ISHA] ?: 0
                ),
                enabledAdhanPrayers = p[Keys.ADHAN_SET] ?: setOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA"),
                preAlertMinutes = p[Keys.PRE_ALERT] ?: 10,
                muezzinName = p[Keys.MUEZZIN] ?: "مشاري العفاسي",
                adhanSoundMode = AdhanSoundMode.fromKey(p[Keys.ADHAN_SOUND_MODE]),
                silentPrayerMode = p[Keys.SILENT_MODE] ?: false,
                alertDisplayBehavior = AlertDisplayBehavior.fromKey(p[Keys.ALERT_DISPLAY_BEHAVIOR]),
                fullScreenOnAdhan = p[Keys.FULL_SCREEN_ON_ADHAN] ?: true,
                fullScreenOnPreAlert = p[Keys.FULL_SCREEN_ON_PRE_ALERT] ?: true,
                showOngoingCountdownBar = p[Keys.SHOW_ONGOING_COUNTDOWN_BAR] ?: true,
                travelModeEnabled = p[Keys.TRAVEL_MODE] ?: false,
                lastReadSurah = p[Keys.LAST_SURAH] ?: 1,
                lastReadAyah = p[Keys.LAST_AYAH] ?: 1,
                selectedQariId = p[Keys.QARI_ID] ?: "ar.alafasy",
                totalTasbihCount = p[Keys.TOTAL_TASBIH] ?: 0L,
                qadaFastingRemaining = p[Keys.QADA_FASTING] ?: 0,
                appRatingStars = (p[Keys.APP_RATING_STARS] ?: 0).coerceIn(0, 5),
                appRatingRatedAt = p[Keys.APP_RATING_RATED_AT] ?: 0L
            )
        }

    suspend fun setLanguage(language: AppLanguage) {
        context.mihrabDataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.mihrabDataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }

    suspend fun setAccentPalette(palette: AccentPalette) {
        context.mihrabDataStore.edit { it[Keys.ACCENT] = palette.key }
    }

    suspend fun setFontScale(scale: Float) {
        context.mihrabDataStore.edit { it[Keys.FONT_SCALE] = scale.coerceIn(0.85f, 1.35f) }
    }

    suspend fun setLocation(cityAr: String, cityEn: String, lat: Double, lon: Double, tzId: String) {
        context.mihrabDataStore.edit {
            it[Keys.CITY_AR] = cityAr
            it[Keys.CITY_EN] = cityEn
            it[Keys.LAT] = lat
            it[Keys.LON] = lon
            it[Keys.TZ] = tzId
        }
    }

    suspend fun setCalculationMethod(method: CalculationMethod) {
        context.mihrabDataStore.edit { it[Keys.CALC_METHOD] = method.key }
    }

    suspend fun setAsrMethod(method: AsrJuristicMethod) {
        context.mihrabDataStore.edit { it[Keys.ASR_METHOD] = method.key }
    }

    suspend fun setHijriOffset(offset: Int) {
        context.mihrabDataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun setPrayerOffset(type: PrayerType, minutes: Int) {
        val clamped = minutes.coerceIn(-30, 30)
        context.mihrabDataStore.edit {
            when (type) {
                PrayerType.FAJR -> it[Keys.OFF_FAJR] = clamped
                PrayerType.SUNRISE -> it[Keys.OFF_SUNRISE] = clamped
                PrayerType.DHUHR -> it[Keys.OFF_DHUHR] = clamped
                PrayerType.ASR -> it[Keys.OFF_ASR] = clamped
                PrayerType.MAGHRIB -> it[Keys.OFF_MAGHRIB] = clamped
                PrayerType.ISHA -> it[Keys.OFF_ISHA] = clamped
            }
        }
    }

    suspend fun togglePrayerAdhan(type: PrayerType) {
        context.mihrabDataStore.edit { prefs ->
            val current = (prefs[Keys.ADHAN_SET] ?: setOf("FAJR", "DHUHR", "ASR", "MAGHRIB", "ISHA")).toMutableSet()
            if (type.key in current) current.remove(type.key) else current.add(type.key)
            prefs[Keys.ADHAN_SET] = current
        }
    }

    suspend fun setAdhanOptions(preAlertMinutes: Int, muezzin: String, silentMode: Boolean) {
        context.mihrabDataStore.edit {
            it[Keys.PRE_ALERT] = preAlertMinutes.coerceIn(0, 45)
            it[Keys.MUEZZIN] = muezzin
            it[Keys.SILENT_MODE] = silentMode
        }
    }

    suspend fun setAdhanSoundMode(mode: AdhanSoundMode) {
        context.mihrabDataStore.edit {
            it[Keys.ADHAN_SOUND_MODE] = mode.key
            if (mode == AdhanSoundMode.SILENT) {
                it[Keys.SILENT_MODE] = true
            } else {
                it[Keys.SILENT_MODE] = false
            }
        }
    }

    suspend fun setAlertDisplayBehavior(behavior: AlertDisplayBehavior) {
        context.mihrabDataStore.edit {
            it[Keys.ALERT_DISPLAY_BEHAVIOR] = behavior.key
        }
    }

    suspend fun setFullScreenAlertTargets(onAdhan: Boolean, onPreAlert: Boolean) {
        context.mihrabDataStore.edit {
            it[Keys.FULL_SCREEN_ON_ADHAN] = onAdhan
            it[Keys.FULL_SCREEN_ON_PRE_ALERT] = onPreAlert
        }
    }

    suspend fun setShowOngoingCountdownBar(enabled: Boolean) {
        context.mihrabDataStore.edit {
            it[Keys.SHOW_ONGOING_COUNTDOWN_BAR] = enabled
        }
    }

    suspend fun setTravelMode(enabled: Boolean) {
        context.mihrabDataStore.edit { it[Keys.TRAVEL_MODE] = enabled }
    }

    suspend fun setLastReadQuran(surah: Int, ayah: Int) {
        context.mihrabDataStore.edit {
            it[Keys.LAST_SURAH] = surah.coerceIn(1, 114)
            it[Keys.LAST_AYAH] = ayah.coerceAtLeast(1)
        }
    }

    suspend fun setSelectedQari(qariId: String) {
        context.mihrabDataStore.edit { it[Keys.QARI_ID] = qariId }
    }

    suspend fun incrementTotalTasbih(delta: Long = 1L) {
        context.mihrabDataStore.edit {
            it[Keys.TOTAL_TASBIH] = ((it[Keys.TOTAL_TASBIH] ?: 0L) + delta).coerceAtLeast(0L)
        }
    }

    suspend fun setTotalTasbih(total: Long) {
        context.mihrabDataStore.edit { it[Keys.TOTAL_TASBIH] = total.coerceAtLeast(0L) }
    }

    suspend fun setQadaFasting(days: Int) {
        context.mihrabDataStore.edit { it[Keys.QADA_FASTING] = days.coerceIn(0, 1000) }
    }

    suspend fun saveAppRating(stars: Int) {
        val clamped = stars.coerceIn(1, 5)
        context.mihrabDataStore.edit {
            it[Keys.APP_RATING_STARS] = clamped
            it[Keys.APP_RATING_RATED_AT] = System.currentTimeMillis()
        }
    }
}
