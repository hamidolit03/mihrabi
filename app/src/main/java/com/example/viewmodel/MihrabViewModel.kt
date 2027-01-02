package com.example.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.content.QuranAyah
import com.example.data.content.QuranCatalog
import com.example.data.content.QuranContentRepository
import com.example.data.local.*
import com.example.data.remote.CitySearchService
import com.example.data.remote.MosqueOverpassService
import com.example.data.remote.MosquePlace
import com.example.domain.*
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.location.DeviceLocationHelper
import com.example.location.RealGpsFix
import com.example.location.RealLocationResult
import com.example.notifications.AdhanAudioPlayer
import com.example.notifications.AdhanPlaybackState
import com.example.notifications.AdhanReminderScheduler
import com.example.ui.components.IslamicAlertEvent
import com.example.ui.components.IslamicAlertTone
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

sealed interface SurahLoadState {
    data object Idle : SurahLoadState
    data object Loading : SurahLoadState
    data class Ready(val surahNumber: Int, val ayahs: List<QuranAyah>) : SurahLoadState
    data class Error(val surahNumber: Int, val message: String) : SurahLoadState
}

sealed interface MosquesUiState {
    data object NeedsLocationPermission : MosquesUiState
    data object LocatingGps : MosquesUiState
    data class LocationError(
        val message: String,
        val isGpsDisabled: Boolean = false
    ) : MosquesUiState
    data class LoadingMosques(
        val fix: RealGpsFix,
        val radiusMeters: Int
    ) : MosquesUiState
    data class Loaded(
        val fix: RealGpsFix,
        val radiusMeters: Int,
        val mosques: List<MosquePlace>
    ) : MosquesUiState
    data class FetchError(
        val fix: RealGpsFix,
        val radiusMeters: Int,
        val message: String
    ) : MosquesUiState
}

sealed interface CitySearchUiState {
    data object Idle : CitySearchUiState
    data class Searching(val query: String) : CitySearchUiState
    data class Results(val query: String, val cities: List<CityLocation>) : CitySearchUiState
    data class Error(val query: String, val message: String) : CitySearchUiState
}

class MihrabViewModel(
    private val appContext: Context,
    private val prefs: PreferencesRepository,
    private val dao: MihrabDao,
    private val quranRepo: QuranContentRepository,
    private val mosqueService: MosqueOverpassService,
    private val citySearchService: CitySearchService = CitySearchService()
) : ViewModel() {

    val settings: StateFlow<UserSettings> = prefs.settingsFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UserSettings()
    )

    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    val nowMillis: StateFlow<Long> = _nowMillis.asStateFlow()

    val worshipLogs: StateFlow<List<WorshipLogEntity>> = dao.observeWorshipLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val bookmarks: StateFlow<List<QuranBookmarkEntity>> = dao.observeBookmarks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val customAdhkar: StateFlow<List<CustomDhikrEntity>> = dao.observeCustomAdhkar()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val favoriteDhikrIds: StateFlow<Set<String>> = dao.observeFavoriteDhikrIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptySet())

    val favoriteMosques: StateFlow<List<FavoriteMosqueEntity>> = dao.observeFavoriteMosques()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val memorizationProgress: StateFlow<List<MemorizationProgressEntity>> = dao.observeMemorizationProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val worshipGoals: StateFlow<List<WorshipGoalEntity>> = dao.observeWorshipGoals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    private val _surahLoadState = MutableStateFlow<SurahLoadState>(SurahLoadState.Idle)
    val surahLoadState: StateFlow<SurahLoadState> = _surahLoadState.asStateFlow()

    private val _mosquesState = MutableStateFlow<MosquesUiState>(MosquesUiState.NeedsLocationPermission)
    val mosquesState: StateFlow<MosquesUiState> = _mosquesState.asStateFlow()

    private val _citySearchState = MutableStateFlow<CitySearchUiState>(CitySearchUiState.Idle)
    val citySearchState: StateFlow<CitySearchUiState> = _citySearchState.asStateFlow()
    private var citySearchJob: Job? = null

    private var lastConfirmedGpsFix: RealGpsFix? = null

    val todayDateKey: String
        get() {
            val cal = Calendar.getInstance()
            return String.format(
                Locale.US,
                "%04d-%02d-%02d",
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH) + 1,
                cal.get(Calendar.DAY_OF_MONTH)
            )
        }

    val isAdhanAudioPlaying: StateFlow<Boolean> = AdhanAudioPlayer.isPlaying
    val adhanPlaybackState: StateFlow<AdhanPlaybackState> = AdhanAudioPlayer.playbackState

    private val _activeAlert = MutableStateFlow<IslamicAlertEvent?>(null)
    val activeAlert: StateFlow<IslamicAlertEvent?> = _activeAlert.asStateFlow()

    fun showIslamicAlert(
        title: String,
        message: String,
        badgeText: String,
        tone: IslamicAlertTone,
        durationMillis: Long = 3800L
    ) {
        _activeAlert.value = IslamicAlertEvent(
            title = title,
            message = message,
            badgeText = badgeText,
            tone = tone,
            durationMillis = durationMillis
        )
    }

    fun dismissIslamicAlert() {
        _activeAlert.value = null
    }

    private var lastLiveAlertKey: String? = null
    @Volatile
    private var cachedTodayKey: String = ""
    @Volatile
    private var cachedTodaySchedule: DailyPrayerSchedule? = null
    @Volatile
    private var cachedSettingsSignature: Int = 0

    init {
        viewModelScope.launch(Dispatchers.Default) {
            while (true) {
                val now = System.currentTimeMillis()
                _nowMillis.value = now
                checkLivePrayerEntry(now)
                delay(1000L)
            }
        }
        viewModelScope.launch(Dispatchers.IO) {
            // Defer initial AlarmManager & NotificationChannel IPCs slightly so the first UI frame commits cleanly
            delay(350L)
            prefs.settingsFlow
                .distinctUntilChangedBy { s ->
                    listOf(
                        s.latitude,
                        s.longitude,
                        s.timeZoneId,
                        s.calcMethod,
                        s.asrMethod,
                        s.offsets,
                        s.enabledAdhanPrayers,
                        s.preAlertMinutes,
                        s.muezzinName,
                        s.adhanSoundMode,
                        s.silentPrayerMode,
                        s.cityNameAr,
                        s.cityNameEn,
                        s.language,
                        s.accentPalette,
                        s.showOngoingCountdownBar
                    )
                }
                .collectLatest { s ->
                    val yesterday = computeScheduleForOffset(s, -1)
                    val today = computeScheduleForOffset(s, 0)
                    val tomorrow = computeScheduleForOffset(s, 1)
                    val city = if (s.language == AppLanguage.AR) s.cityNameAr else s.cityNameEn
                    AdhanReminderScheduler.scheduleUpcomingReminders(
                        context = appContext,
                        todaySchedule = today,
                        tomorrowSchedule = tomorrow,
                        enabledPrayers = s.enabledAdhanPrayers,
                        preAlertMinutes = s.preAlertMinutes,
                        muezzinName = s.muezzinName,
                        soundMode = s.adhanSoundMode,
                        silentMode = s.silentPrayerMode,
                        cityName = city,
                        language = s.language
                    )
                    AdhanReminderScheduler.updateOngoingCountdownBar(
                        context = appContext,
                        yesterdaySchedule = yesterday,
                        todaySchedule = today,
                        tomorrowSchedule = tomorrow,
                        cityName = city,
                        accentPalette = s.accentPalette,
                        language = s.language,
                        enabled = s.showOngoingCountdownBar
                    )
                }
        }
    }

    private fun checkLivePrayerEntry(nowMillis: Long) {
        val s = settings.value
        val sig = listOf(s.latitude, s.longitude, s.timeZoneId, s.calcMethod, s.asrMethod, s.offsets).hashCode()
        val keyToday = todayDateKey
        val today = if (cachedTodaySchedule != null && cachedTodayKey == keyToday && cachedSettingsSignature == sig) {
            cachedTodaySchedule!!
        } else {
            computeScheduleForOffset(s, 0).also {
                cachedTodaySchedule = it
                cachedTodayKey = keyToday
                cachedSettingsSignature = sig
            }
        }
        val matched = today.entries.firstOrNull { entry ->
            entry.type.key in s.enabledAdhanPrayers &&
                nowMillis >= entry.epochMillis &&
                (nowMillis - entry.epochMillis) < 2_500L
        } ?: return

        val key = "${today.dateKey}_${matched.type.key}"
        if (lastLiveAlertKey == key) return
        lastLiveAlertKey = key

        val effectiveMode = if (s.silentPrayerMode) AdhanSoundMode.SILENT else s.adhanSoundMode
        val prayerLabel = when (s.language) {
            AppLanguage.AR -> matched.type.nameAr
            AppLanguage.EN -> matched.type.nameEn
            AppLanguage.FR -> matched.type.nameFr
        }
        val city = if (s.language == AppLanguage.AR) s.cityNameAr else s.cityNameEn
        val title = when (s.language) {
            AppLanguage.AR -> "حان الآن موعد صلاة $prayerLabel"
            AppLanguage.EN -> "Time for $prayerLabel Prayer"
            AppLanguage.FR -> "C'est l'heure de la prière $prayerLabel"
        }
        val body = "${matched.formatted24h()} • $city • ${s.muezzinName}"
        val stopLabel = when (s.language) {
            AppLanguage.AR -> "إيقاف التنبيه"
            AppLanguage.EN -> "Dismiss"
            AppLanguage.FR -> "Arrêter"
        }
        val fullScreenIntent = com.example.notifications.PrayerAlertActivity.createIntent(
            context = appContext,
            prayerType = matched.type,
            formattedTime = matched.formatted24h(),
            cityName = city,
            muezzinName = s.muezzinName,
            soundMode = effectiveMode,
            isPreAlert = false,
            preAlertMinutes = s.preAlertMinutes,
            language = s.language,
            notifId = 4100 + matched.type.ordinal,
            isPreviewLaunch = false,
            prayerEpochMillis = matched.epochMillis
        )
        val openLabel = when (s.language) {
            AppLanguage.AR -> "فتح بملء الشاشة"
            AppLanguage.EN -> "Open Full Screen"
            AppLanguage.FR -> "Ouvrir plein écran"
        }
        val shouldOpenFullScreen = s.fullScreenOnAdhan &&
            s.alertDisplayBehavior != AlertDisplayBehavior.COMPACT_BANNER_ONLY
        AdhanReminderScheduler.postPrayerNotification(
            context = appContext,
            notifId = 4100 + matched.type.ordinal,
            title = title,
            body = body,
            soundMode = effectiveMode,
            isPreAlert = false,
            stopActionLabel = stopLabel,
            alsoPlayDirectAudio = !shouldOpenFullScreen,
            muezzinName = s.muezzinName,
            preferVoiceStream = effectiveMode == AdhanSoundMode.ADHAN_CHIME,
            fullScreenAlertIntent = fullScreenIntent,
            useFullScreenIntent = shouldOpenFullScreen,
            openAlertActionLabel = openLabel,
            formattedTime = matched.formatted24h(),
            preAlertMinutes = s.preAlertMinutes,
            prayerEpochMillis = matched.epochMillis,
            prayerType = matched.type,
            accentPalette = s.accentPalette,
            language = s.language,
            cityNameForRefresh = city
        )
        syncOngoingCountdownBar()
        if (shouldOpenFullScreen) {
            AdhanReminderScheduler.launchFullScreenAlertNow(
                context = appContext,
                prayerType = matched.type,
                formattedTime = matched.formatted24h(),
                cityName = city,
                muezzinName = s.muezzinName,
                soundMode = s.adhanSoundMode,
                silentMode = s.silentPrayerMode,
                isPreAlert = false,
                preAlertMinutes = s.preAlertMinutes,
                language = s.language,
                notifId = 4100 + matched.type.ordinal,
                isPreviewLaunch = false,
                prayerEpochMillis = matched.epochMillis
            )
        }
    }

    fun computeScheduleForOffset(s: UserSettings, dayOffset: Int): DailyPrayerSchedule {
        val tz = TimeZone.getTimeZone(s.timeZoneId)
        val cal = Calendar.getInstance(tz).apply {
            add(Calendar.DAY_OF_YEAR, dayOffset)
        }
        return PrayerTimeCalculator.calculateForDate(
            year = cal.get(Calendar.YEAR),
            month1To12 = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH),
            latitude = s.latitude,
            longitude = s.longitude,
            timeZoneId = s.timeZoneId,
            method = s.calcMethod,
            asrMethod = s.asrMethod,
            offsets = s.offsets
        )
    }

    fun computeMonthlySchedule(s: UserSettings, year: Int, month1To12: Int): List<DailyPrayerSchedule> {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(s.timeZoneId)).apply {
            set(year, month1To12 - 1, 1)
        }
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        return (1..maxDays).map { day ->
            PrayerTimeCalculator.calculateForDate(
                year = year,
                month1To12 = month1To12,
                day = day,
                latitude = s.latitude,
                longitude = s.longitude,
                timeZoneId = s.timeZoneId,
                method = s.calcMethod,
                asrMethod = s.asrMethod,
                offsets = s.offsets
            )
        }
    }

    fun selectCity(city: CityLocation) {
        viewModelScope.launch {
            val lang = settings.value.language
            prefs.setLocation(city.nameAr, city.nameEn, city.latitude, city.longitude, city.timeZoneId)
            val label = if (lang == AppLanguage.AR) city.nameAr else city.nameEn
            showIslamicAlert(
                title = L10n.tr(lang, "تم تحديث موقع الصلاة إلى $label", "Prayer Location Updated: $label", "Ville mise à jour : $label"),
                message = L10n.tr(lang, "أُعيد ضبط مواقيت الصلاة واتجاه القبلة وجدولة التنبيهات تلقائياً.", "Prayer times, Qibla, and alerts have been recalculated.", "Horaires, Qibla et alertes recalculés."),
                badgeText = L10n.tr(lang, "تحديث الموقع", "Location", "Lieu"),
                tone = IslamicAlertTone.ENABLED
            )
        }
    }

    fun updateGpsLocation(cityAr: String, cityEn: String, lat: Double, lon: Double) {
        viewModelScope.launch {
            val lang = settings.value.language
            val tzId = TimeZone.getDefault().id
            prefs.setLocation(cityAr, cityEn, lat, lon, tzId)
            val label = if (lang == AppLanguage.AR) cityAr else cityEn
            showIslamicAlert(
                title = L10n.tr(lang, "تم تفعيل الموقع الجغرافي: $label", "GPS Location Active: $label", "GPS activé : $label"),
                message = L10n.tr(lang, "تم حساب مواقيت الصلاة والقبلة وفق إحداثيات موقعك الحالي.", "Prayer times & Qibla updated from your GPS coordinates.", "Horaires et Qibla calculés selon votre GPS."),
                badgeText = L10n.tr(lang, "خدمة الموقع", "GPS Service", "Service GPS"),
                tone = IslamicAlertTone.ENABLED
            )
        }
    }

    fun searchCitiesOnline(query: String) {
        val clean = query.trim()
        citySearchJob?.cancel()
        if (clean.length < 2) {
            _citySearchState.value = CitySearchUiState.Idle
            return
        }
        citySearchJob = viewModelScope.launch {
            _citySearchState.value = CitySearchUiState.Searching(clean)
            delay(350L)
            val lang = settings.value.language
            val result = citySearchService.searchCities(appContext, clean, lang)
            result.fold(
                onSuccess = { list ->
                    _citySearchState.value = CitySearchUiState.Results(clean, list)
                },
                onFailure = {
                    _citySearchState.value = CitySearchUiState.Error(
                        query = clean,
                        message = L10n.tr(
                            lang,
                            "تعذر الاتصال بخدمة البحث عن المدن. يمكنك الاختيار من القائمة المحلية أو إدخال مدينتك يدوياً.",
                            "Could not reach the online city search service. Pick from offline presets or enter coordinates manually.",
                            "Service de recherche hors ligne. Choisissez une ville locale ou saisissez vos coordonnées."
                        )
                    )
                }
            )
        }
    }

    fun clearCitySearch() {
        citySearchJob?.cancel()
        _citySearchState.value = CitySearchUiState.Idle
    }

    fun applyCustomCitySelection(
        cityNameAr: String,
        cityNameEn: String,
        latitude: Double,
        longitude: Double,
        timeZoneId: String,
        calcMethod: CalculationMethod,
        offsets: PrayerOffsets
    ) {
        viewModelScope.launch {
            val lang = settings.value.language
            val cleanAr = cityNameAr.trim().ifBlank { cityNameEn.trim().ifBlank { "موقعي" } }
            val cleanEn = cityNameEn.trim().ifBlank { cleanAr }
            val cleanTz = timeZoneId.trim().ifBlank { TimeZone.getDefault().id }
            prefs.setLocation(cleanAr, cleanEn, latitude.coerceIn(-90.0, 90.0), longitude.coerceIn(-180.0, 180.0), cleanTz)
            if (settings.value.calcMethod != calcMethod) {
                prefs.setCalculationMethod(calcMethod)
            }
            prefs.setPrayerOffset(PrayerType.FAJR, offsets.fajr)
            prefs.setPrayerOffset(PrayerType.SUNRISE, offsets.sunrise)
            prefs.setPrayerOffset(PrayerType.DHUHR, offsets.dhuhr)
            prefs.setPrayerOffset(PrayerType.ASR, offsets.asr)
            prefs.setPrayerOffset(PrayerType.MAGHRIB, offsets.maghrib)
            prefs.setPrayerOffset(PrayerType.ISHA, offsets.isha)

            val label = if (lang == AppLanguage.AR) cleanAr else cleanEn
            showIslamicAlert(
                title = L10n.tr(lang, "تم حفظ وتخصيص مدينة $label", "Saved Custom City: $label", "Ville enregistrée : $label"),
                message = L10n.tr(
                    lang,
                    "تم تحديث المواقيت والإحداثيات والمنطقة الزمنية وإعادة جدولة التنبيهات بنجاح.",
                    "Prayer times, coordinates, timezone, and alerts have been updated.",
                    "Horaires, coordonnées, fuseau horaire et alertes mis à jour."
                ),
                badgeText = L10n.tr(lang, "تخصيص الموقع", "Custom City", "Ville personnalisée"),
                tone = IslamicAlertTone.ENABLED
            )
        }
    }

    fun setLanguage(lang: AppLanguage) = viewModelScope.launch { prefs.setLanguage(lang) }
    fun setThemeMode(mode: ThemeMode) = viewModelScope.launch { prefs.setThemeMode(mode) }
    fun setAccentPalette(palette: AccentPalette) = viewModelScope.launch { prefs.setAccentPalette(palette) }
    fun setFontScale(scale: Float) = viewModelScope.launch { prefs.setFontScale(scale) }

    fun setCalculationMethod(method: CalculationMethod) {
        viewModelScope.launch {
            val lang = settings.value.language
            prefs.setCalculationMethod(method)
            val methodName = L10n.tr(lang, method.titleAr, method.titleEn, method.titleFr)
            showIslamicAlert(
                title = L10n.tr(lang, "تغيير طريقة الحساب الفلكي", "Calculation Method Updated", "Méthode de calcul modifiée"),
                message = L10n.tr(lang, "تم اعتماد ($methodName) وإعادة جدولة تنبيهات الصلوات.", "Now using $methodName with updated prayer schedules.", "Méthode active : $methodName."),
                badgeText = L10n.tr(lang, "إعداد فقهي", "Prayer Method", "Méthode"),
                tone = IslamicAlertTone.SENSITIVE
            )
        }
    }

    fun setAsrMethod(method: AsrJuristicMethod) {
        viewModelScope.launch {
            val lang = settings.value.language
            prefs.setAsrMethod(method)
            val mName = L10n.tr(lang, method.titleAr, method.titleEn, method.titleFr)
            showIslamicAlert(
                title = L10n.tr(lang, "تعديل مذهب صلاة العصر", "Asr Juristic Method Updated", "École juridique (Asr) modifiée"),
                message = L10n.tr(lang, "تم ضبط وقت العصر وفق $mName.", "Asr time updated to $mName.", "Asr réglé sur $mName."),
                badgeText = L10n.tr(lang, "إعداد فقهي", "Juristic Rule", "Règle Fiqh"),
                tone = IslamicAlertTone.SENSITIVE
            )
        }
    }

    fun setHijriOffset(offset: Int) {
        viewModelScope.launch {
            val lang = settings.value.language
            prefs.setHijriOffset(offset)
            val sign = if (offset >= 0) "+$offset" else "$offset"
            showIslamicAlert(
                title = L10n.tr(lang, "تم تعديل رؤية الهلال ($sign يوم)", "Hijri Sighting Adjusted ($sign d)", "Calendrier hégirien ajusté ($sign j)"),
                message = L10n.tr(lang, "تم تحديث التقويم الهجري والمناسبات الإسلامية.", "Hijri calendar & Islamic occasions updated.", "Dates et occasions islamiques mises à jour."),
                badgeText = L10n.tr(lang, "التقويم الهجري", "Hijri Calendar", "Calendrier"),
                tone = IslamicAlertTone.SENSITIVE
            )
        }
    }

    fun setPrayerOffset(type: PrayerType, minutes: Int) = viewModelScope.launch { prefs.setPrayerOffset(type, minutes) }

    fun togglePrayerAdhan(type: PrayerType) {
        viewModelScope.launch {
            val s = settings.value
            val lang = s.language
            val willEnable = type.key !in s.enabledAdhanPrayers
            prefs.togglePrayerAdhan(type)
            val prayerName = when (lang) {
                AppLanguage.AR -> type.nameAr
                AppLanguage.EN -> type.nameEn
                AppLanguage.FR -> type.nameFr
            }
            if (willEnable) {
                showIslamicAlert(
                    title = L10n.tr(lang, "تم تفعيل تنبيه صلاة $prayerName", "$prayerName Alert Enabled", "Alerte $prayerName activée"),
                    message = L10n.tr(
                        lang,
                        "سيصلك إشعار محلي وتنبيه صوتي فور دخول الوقت — بارك الله في أوقاتك.",
                        "You will receive a local notification & audio alert at $prayerName.",
                        "Vous recevrez une alerte sonore à l'heure de $prayerName."
                    ),
                    badgeText = L10n.tr(lang, "تفعيل خدمة", "Service Enabled", "Service activé"),
                    tone = IslamicAlertTone.ENABLED
                )
            } else {
                showIslamicAlert(
                    title = L10n.tr(lang, "تم تعطيل تنبيه صلاة $prayerName", "$prayerName Alert Disabled", "Alerte $prayerName désactivée"),
                    message = L10n.tr(
                        lang,
                        "لن تصلك تنبيهات لهذه الصلاة حتى تعيد تفعيل الجرس من جديد.",
                        "Alerts for $prayerName are paused until re-enabled.",
                        "Les alertes pour $prayerName sont en pause."
                    ),
                    badgeText = L10n.tr(lang, "تعطيل خدمة", "Service Disabled", "Service désactivé"),
                    tone = IslamicAlertTone.DISABLED
                )
            }
        }
    }

    fun setAdhanOptions(preAlertMinutes: Int, muezzin: String, silentMode: Boolean) {
        viewModelScope.launch {
            val prev = settings.value
            val lang = prev.language
            prefs.setAdhanOptions(preAlertMinutes, muezzin, silentMode)
            if (prev.silentPrayerMode != silentMode) {
                if (silentMode) {
                    showIslamicAlert(
                        title = L10n.tr(lang, "تم تفعيل الوضع الصامت للصلوات", "Silent Prayer Mode Enabled", "Mode silencieux activé"),
                        message = L10n.tr(
                            lang,
                            "تم كتم التنبيه الصوتي للأذان وستصل الإشعارات بصرياً فقط.",
                            "Audio alerts are muted; visual notifications remain active.",
                            "Le son de l'Adhan est coupé ; notifications visuelles actives."
                        ),
                        badgeText = L10n.tr(lang, "تعطيل الصوت", "Audio Muted", "Son coupé"),
                        tone = IslamicAlertTone.DISABLED
                    )
                } else {
                    showIslamicAlert(
                        title = L10n.tr(lang, "تم إعادة تفعيل التنبيه الصوتي", "Prayer Audio Restored", "Son de l'Adhan réactivé"),
                        message = L10n.tr(
                            lang,
                            "سيُرفع التنبيه الصوتي عند دخول وقت كل صلاة مفعّلة.",
                            "Audio alerts will sound at each enabled prayer time.",
                            "L'alerte sonore retentira à chaque prière activée."
                        ),
                        badgeText = L10n.tr(lang, "تفعيل الصوت", "Audio Active", "Son activé"),
                        tone = IslamicAlertTone.ENABLED
                    )
                }
            }
        }
    }

    fun setAdhanSoundMode(mode: AdhanSoundMode) {
        viewModelScope.launch {
            val lang = settings.value.language
            prefs.setAdhanSoundMode(mode)
            val modeLabel = L10n.tr(lang, mode.labelAr, mode.labelEn, mode.labelFr)
            if (mode == AdhanSoundMode.SILENT) {
                AdhanAudioPlayer.stop()
                showIslamicAlert(
                    title = L10n.tr(lang, "تم تعطيل صوت الأذان (صامت)", "Prayer Sound Muted (Silent)", "Son Adhan désactivé"),
                    message = L10n.tr(lang, "ستظهر إشعارات الصلاة بصمت دون صوت.", "Prayer alerts will appear silently.", "Les alertes seront silencieuses."),
                    badgeText = L10n.tr(lang, "تعطيل الصوت", "Sound Off", "Silencieux"),
                    tone = IslamicAlertTone.DISABLED
                )
            } else {
                showIslamicAlert(
                    title = L10n.tr(lang, "تم تفعيل $modeLabel", "Sound Activated: $modeLabel", "Son activé : $modeLabel"),
                    message = L10n.tr(lang, "سيعمل هذا التنبيه الصوتي تلقائياً عند دخول كل صلاة.", "This audio alert will play automatically at prayer time.", "Ce son retentira automatiquement à l'heure de la prière."),
                    badgeText = L10n.tr(lang, "تفعيل التنبيه الصوتي", "Audio Enabled", "Audio activé"),
                    tone = IslamicAlertTone.ENABLED
                )
            }
        }
    }

    fun setAlertDisplayBehavior(behavior: AlertDisplayBehavior) {
        viewModelScope.launch {
            val lang = settings.value.language
            prefs.setAlertDisplayBehavior(behavior)
            val label = L10n.tr(lang, behavior.labelAr, behavior.labelEn, behavior.labelFr)
            val desc = when (behavior) {
                AlertDisplayBehavior.SMART_ADAPTIVE -> L10n.tr(
                    lang,
                    "سيفتح التنبيه بملء الشاشة عند قفل الهاتف أو عدم استخدام تطبيق آخر، ويظهر مصغراً أثناء استخدام التطبيقات مع زر الفتح بملء الشاشة.",
                    "Full-screen when locked or idle; compact banner with Full-Screen button while using other apps.",
                    "Plein écran si verrouillé/inactif ; bannière compacte avec bouton plein écran dans une app."
                )
                AlertDisplayBehavior.ALWAYS_FULL_SCREEN -> L10n.tr(
                    lang,
                    "سيتم إعطاء الأولوية لفتح التنبيهات بملء الشاشة للصلوات والتنبيهات المفعّلة.",
                    "Full-screen display prioritized for all enabled prayer alerts.",
                    "Affichage plein écran prioritaire pour les alertes activées."
                )
                AlertDisplayBehavior.COMPACT_BANNER_ONLY -> L10n.tr(
                    lang,
                    "ستظهر جميع التنبيهات كإشعارات مصغّرة بتصميم محرابي مع خيار الفتح بملء الشاشة عند الضغط.",
                    "All alerts will stay as compact Mihrabi banners with an option to open full screen.",
                    "Toutes les alertes resteront en bannière compacte Mihrabi avec option plein écran."
                )
            }
            showIslamicAlert(
                title = L10n.tr(lang, "سلوك عرض التنبيهات: $label", "Alert Display: $label", "Affichage : $label"),
                message = desc,
                badgeText = L10n.tr(lang, "تخصيص التنبيهات", "Alert Style", "Style d'alerte"),
                tone = IslamicAlertTone.ENABLED
            )
        }
    }

    fun setFullScreenAlertTargets(onAdhan: Boolean, onPreAlert: Boolean) {
        viewModelScope.launch {
            prefs.setFullScreenAlertTargets(onAdhan, onPreAlert)
        }
    }

    fun setShowOngoingCountdownBar(enabled: Boolean) {
        viewModelScope.launch {
            val lang = settings.value.language
            prefs.setShowOngoingCountdownBar(enabled)
            if (enabled) {
                syncOngoingCountdownBar()
                showIslamicAlert(
                    title = L10n.tr(lang, "تم تفعيل شريط الوقت المتبقي", "Remaining Time Bar Enabled", "Barre du temps restant activée"),
                    message = L10n.tr(
                        lang,
                        "يظهر الآن شريط دائم في شريط إشعارات الهاتف يعرض الصلاة القادمة والوقت المتبقي بشكل مباشر.",
                        "A silent live bar now shows the next prayer and remaining time in your notification shade.",
                        "Une barre silencieuse affiche désormais la prochaine prière et le temps restant."
                    ),
                    badgeText = L10n.tr(lang, "شريط الوقت", "Live Bar", "Barre active"),
                    tone = IslamicAlertTone.ENABLED
                )
            } else {
                AdhanReminderScheduler.cancelOngoingCountdownBar(appContext)
                showIslamicAlert(
                    title = L10n.tr(lang, "تم إخفاء شريط الوقت المتبقي", "Remaining Time Bar Hidden", "Barre du temps restant masquée"),
                    message = L10n.tr(
                        lang,
                        "تمت إزالة الشريط الدائم من شريط الإشعارات، وستستمر تنبيهات الأذان بشكل طبيعي.",
                        "Persistent countdown bar removed. Prayer alerts will continue normally.",
                        "Barre permanente retirée. Les alertes de prière continuent normalement."
                    ),
                    badgeText = L10n.tr(lang, "إيقاف الشريط", "Bar Off", "Masquée"),
                    tone = IslamicAlertTone.DISABLED
                )
            }
        }
    }

    fun saveAppRating(stars: Int, openedStore: Boolean = false) {
        val clamped = stars.coerceIn(1, 5)
        viewModelScope.launch {
            prefs.saveAppRating(clamped)
            val lang = settings.value.language
            showIslamicAlert(
                title = L10n.tr(
                    lang,
                    "جزاك الله خيراً على تقييمك",
                    "Thank You for Rating Mihrabi",
                    "Merci pour votre évaluation"
                ),
                message = if (openedStore) {
                    L10n.tr(
                        lang,
                        "تم حفظ تقييمك ($clamped/5 ★) وجارٍ فتح نافذة التقييم في متجر Google Play.",
                        "Your rating ($clamped/5 ★) was saved and Google Play review is opening.",
                        "Votre note ($clamped/5 ★) est enregistrée et Google Play s'ouvre."
                    )
                } else {
                    L10n.tr(
                        lang,
                        "تم حفظ تقييمك لتطبيق محرابي ($clamped/5 ★). يسعدنا دائماً سماع مقترحاتك لتطوير التطبيق.",
                        "Your rating ($clamped/5 ★) for Mihrabi has been saved. We always welcome your feedback.",
                        "Votre note ($clamped/5 ★) pour Mihrabi a été enregistrée. Merci pour votre soutien."
                    )
                },
                badgeText = "★ $clamped/5",
                tone = IslamicAlertTone.ENABLED
            )
        }
    }

    fun syncOngoingCountdownBar() {
        viewModelScope.launch(Dispatchers.IO) {
            val s = settings.value
            AdhanReminderScheduler.updateOngoingCountdownBar(
                context = appContext,
                yesterdaySchedule = computeScheduleForOffset(s, -1),
                todaySchedule = computeScheduleForOffset(s, 0),
                tomorrowSchedule = computeScheduleForOffset(s, 1),
                cityName = if (s.language == AppLanguage.AR) s.cityNameAr else s.cityNameEn,
                accentPalette = s.accentPalette,
                language = s.language,
                enabled = s.showOngoingCountdownBar
            )
        }
    }

    fun previewAdhanSound(mode: AdhanSoundMode, muezzinName: String = settings.value.muezzinName) {
        val current = AdhanAudioPlayer.playbackState.value
        val isSamePlaying = (current.isPlaying || current.isBuffering) &&
            current.activeSoundMode == mode &&
            current.activeMuezzinName == muezzinName
        if (isSamePlaying) {
            AdhanAudioPlayer.stop()
        } else {
            AdhanAudioPlayer.playAlertSound(
                context = appContext,
                mode = mode,
                muezzinName = muezzinName,
                preferVoiceStream = mode == AdhanSoundMode.ADHAN_CHIME
            )
        }
    }

    fun startAdhanPreviewForce(mode: AdhanSoundMode, muezzinName: String = settings.value.muezzinName) {
        if (mode == AdhanSoundMode.SILENT) {
            AdhanAudioPlayer.stop()
            return
        }
        AdhanAudioPlayer.playAlertSound(
            context = appContext,
            mode = mode,
            muezzinName = muezzinName,
            preferVoiceStream = mode == AdhanSoundMode.ADHAN_CHIME
        )
    }

    fun seekAdhanSound(positionMs: Int) {
        AdhanAudioPlayer.seekTo(positionMs)
    }

    fun stopAdhanSound() {
        AdhanAudioPlayer.stop()
    }

    fun triggerTestPrayerAlert(entry: PrayerTimeEntry, isPreAlert: Boolean = false): Boolean {
        val s = settings.value
        val lang = s.language
        val city = if (lang == AppLanguage.AR) s.cityNameAr else s.cityNameEn
        val effectivePreMins = s.preAlertMinutes.takeIf { it > 0 } ?: 10
        val posted = AdhanReminderScheduler.sendTestPrayerNotification(
            context = appContext,
            prayerType = entry.type,
            formattedTime = entry.formatted24h(),
            cityName = city,
            muezzinName = s.muezzinName,
            soundMode = s.adhanSoundMode,
            silentMode = s.silentPrayerMode,
            language = lang,
            isPreAlert = isPreAlert,
            preAlertMinutes = effectivePreMins,
            accentPalette = s.accentPalette,
            useFullScreenIntent = false
        )
        showIslamicAlert(
            title = if (isPreAlert) {
                L10n.tr(lang, "تجربة إشعار التذكير قبل الصلاة", "Pre-Prayer Notification Preview", "Aperçu du rappel avant prière")
            } else {
                L10n.tr(lang, "تجربة التنبيه الصوتي والإشعار", "Prayer Alert Preview", "Test d'alerte de prière")
            },
            message = if (isPreAlert) {
                L10n.tr(
                    lang,
                    "تم إرسال إشعار التذكير المسبق قبل صلاة ${entry.type.nameAr} بـ $effectivePreMins دقيقة إلى شريط إشعارات الهاتف.",
                    "Sent pre-prayer reminder ($effectivePreMins min before ${entry.type.nameEn}) to your notification shade.",
                    "Rappel envoyé ($effectivePreMins min avant ${entry.type.nameFr})."
                )
            } else {
                L10n.tr(
                    lang,
                    "هكذا سيصلك التنبيه عند دخول وقت صلاة ${entry.type.nameAr} (${entry.formatted24h()}).",
                    "Previewing alert for ${entry.type.nameEn} (${entry.formatted24h()}).",
                    "Aperçu de l'alerte pour ${entry.type.nameFr} (${entry.formatted24h()})."
                )
            },
            badgeText = if (isPreAlert) {
                L10n.tr(lang, "تذكير قبل الصلاة", "Pre-Prayer Alert", "Rappel")
            } else {
                L10n.tr(lang, "تنبيه الصلاة", "Prayer Alert", "Alerte")
            },
            tone = IslamicAlertTone.ENABLED
        )
        return posted
    }

    fun openFullScreenPrayerAlert(entry: PrayerTimeEntry, isPreAlert: Boolean = false) {
        val s = settings.value
        val lang = s.language
        val city = if (lang == AppLanguage.AR) s.cityNameAr else s.cityNameEn
        AdhanAudioPlayer.stop()
        AdhanReminderScheduler.launchFullScreenAlertNow(
            context = appContext,
            prayerType = entry.type,
            formattedTime = entry.formatted24h(),
            cityName = city,
            muezzinName = s.muezzinName,
            soundMode = s.adhanSoundMode,
            silentMode = s.silentPrayerMode,
            isPreAlert = isPreAlert,
            preAlertMinutes = s.preAlertMinutes.takeIf { it > 0 } ?: 10,
            language = lang,
            notifId = 4998,
            isPreviewLaunch = true
        )
    }

    fun scheduleBackgroundAlertTest(entry: PrayerTimeEntry, delaySeconds: Int = 5, isPreAlert: Boolean = false) {
        val s = settings.value
        val lang = s.language
        val city = if (lang == AppLanguage.AR) s.cityNameAr else s.cityNameEn
        val effectivePreMins = s.preAlertMinutes.takeIf { it > 0 } ?: 10
        AdhanReminderScheduler.scheduleDelayedBackgroundAlertTest(
            context = appContext,
            delaySeconds = delaySeconds,
            prayerType = entry.type,
            formattedTime = entry.formatted24h(),
            cityName = city,
            muezzinName = s.muezzinName,
            soundMode = s.adhanSoundMode,
            silentMode = s.silentPrayerMode,
            language = lang,
            isPreAlert = isPreAlert,
            preAlertMinutes = effectivePreMins
        )
        showIslamicAlert(
            title = if (isPreAlert) {
                L10n.tr(
                    lang,
                    "تمت جدولة تذكير قبل الصلاة بعد $delaySeconds ثوانٍ",
                    "Pre-Prayer Alert Scheduled (${delaySeconds}s)",
                    "Rappel programmé (${delaySeconds}s)"
                )
            } else {
                L10n.tr(
                    lang,
                    "تمت جدولة تنبيه خارج التطبيق بعد $delaySeconds ثوانٍ",
                    "Background Alert Scheduled (${delaySeconds}s)",
                    "Alerte arrière-plan programmée (${delaySeconds}s)"
                )
            },
            message = L10n.tr(
                lang,
                "أغلق التطبيق أو اقفل شاشة الهاتف الآن لتشاهد ظهور واجهة الأذان الكاملة تلقائياً.",
                "Close the app or lock your screen now to see the full-screen Adhan UI appear automatically.",
                "Fermez l'application ou verrouillez l'écran pour voir l'interface Adhan apparaître."
            ),
            badgeText = L10n.tr(lang, "تجربة في الخلفية", "Background Test", "Test arrière-plan"),
            tone = IslamicAlertTone.ENABLED,
            durationMillis = 4800L
        )
    }

    fun setTravelMode(enabled: Boolean) {
        viewModelScope.launch {
            val lang = settings.value.language
            prefs.setTravelMode(enabled)
            if (enabled) {
                showIslamicAlert(
                    title = L10n.tr(lang, "تم تفعيل وضع السفر (القصر)", "Travel Mode (Qasr) Enabled", "Mode Voyage (Qasr) activé"),
                    message = L10n.tr(
                        lang,
                        "أُضيفت تذكيرات قصر الصلاة الرباعية — استودعناك الله في سفرك.",
                        "Qasr 2-Rak'ah hints are now active. Safe travels!",
                        "Rappels de Qasr (2 Rak'ats) activés. Bon voyage !"
                    ),
                    badgeText = L10n.tr(lang, "تفعيل خدمة", "Service Enabled", "Service activé"),
                    tone = IslamicAlertTone.SENSITIVE
                )
            } else {
                showIslamicAlert(
                    title = L10n.tr(lang, "تم تعطيل وضع السفر", "Travel Mode Disabled", "Mode Voyage désactivé"),
                    message = L10n.tr(
                        lang,
                        "عادت الصلوات للوضع المعتاد — حمداً لله على سلامة الوصول.",
                        "Prayer display returned to standard resident mode.",
                        "Affichage revenu au mode résident habituel."
                    ),
                    badgeText = L10n.tr(lang, "تعطيل خدمة", "Service Disabled", "Service désactivé"),
                    tone = IslamicAlertTone.DISABLED
                )
            }
        }
    }
    fun setSelectedQari(qariId: String) = viewModelScope.launch { prefs.setSelectedQari(qariId) }
    fun setQadaFasting(days: Int) = viewModelScope.launch { prefs.setQadaFasting(days) }

    fun loadSurah(surahNumber: Int) {
        viewModelScope.launch {
            _surahLoadState.value = SurahLoadState.Loading
            prefs.setLastReadQuran(surahNumber, 1)
            val result = quranRepo.loadSurahAyahs(surahNumber)
            _surahLoadState.value = result.fold(
                onSuccess = { ayahs -> SurahLoadState.Ready(surahNumber, ayahs) },
                onFailure = { err ->
                    SurahLoadState.Error(
                        surahNumber,
                        err.localizedMessage ?: "تعذر تحميل السورة، يرجى التحقق من الاتصال بالإنترنت."
                    )
                }
            )
        }
    }

    fun saveLastReadAyah(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch { prefs.setLastReadQuran(surahNumber, ayahNumber) }
    }

    fun toggleBookmark(surahNumber: Int, surahName: String, ayahNumber: Int, note: String = "") {
        viewModelScope.launch {
            val id = "bm_${surahNumber}_${ayahNumber}"
            val exists = bookmarks.value.any { it.bookmarkId == id }
            if (exists && note.isBlank()) {
                dao.deleteBookmark(id)
            } else {
                dao.upsertBookmark(
                    QuranBookmarkEntity(
                        bookmarkId = id,
                        surahNumber = surahNumber,
                        surahName = surahName,
                        ayahNumber = ayahNumber,
                        note = note.trim().take(500)
                    )
                )
            }
        }
    }

    fun removeBookmark(bookmarkId: String) = viewModelScope.launch { dao.deleteBookmark(bookmarkId) }

    fun updateMemorization(surahNumber: Int, memorizedAyahs: Int, totalAyahs: Int) {
        viewModelScope.launch {
            dao.upsertMemorization(
                MemorizationProgressEntity(
                    surahNumber = surahNumber,
                    memorizedAyahs = memorizedAyahs.coerceIn(0, totalAyahs),
                    totalAyahs = totalAyahs
                )
            )
        }
    }

    fun toggleFavoriteDhikr(dhikrId: String) {
        viewModelScope.launch {
            if (dhikrId in favoriteDhikrIds.value) {
                dao.removeFavoriteDhikr(dhikrId)
            } else {
                dao.addFavoriteDhikr(FavoriteDhikrEntity(dhikrId))
            }
        }
    }

    fun addCustomDhikr(title: String, arabicText: String, targetCount: Int) {
        val cleanTitle = title.trim().take(120)
        val cleanArabic = arabicText.trim().take(1000)
        if (cleanTitle.isBlank() || cleanArabic.isBlank()) return
        viewModelScope.launch {
            val id = "dh_${UUID.randomUUID().toString().replace("-", "").take(10)}"
            dao.upsertCustomDhikr(
                CustomDhikrEntity(
                    dhikrId = id,
                    title = cleanTitle,
                    arabicText = cleanArabic,
                    targetCount = targetCount.coerceIn(1, 10000)
                )
            )
        }
    }

    fun deleteCustomDhikr(id: String) = viewModelScope.launch { dao.deleteCustomDhikr(id) }

    fun recordTasbihTap(increment: Int = 1) {
        viewModelScope.launch {
            prefs.incrementTotalTasbih(increment.toLong())
            val key = todayDateKey
            val existing = dao.getWorshipLog(key) ?: WorshipLogEntity(dateKey = key)
            dao.upsertWorshipLog(
                existing.copy(
                    tasbihCount = (existing.tasbihCount + increment).coerceIn(0, 100000),
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    fun updatePrayerStatus(dateKey: String, prayerType: PrayerType, status: String) {
        viewModelScope.launch {
            val existing = dao.getWorshipLog(dateKey) ?: WorshipLogEntity(dateKey = dateKey)
            val updated = when (prayerType) {
                PrayerType.FAJR -> existing.copy(fajrStatus = status)
                PrayerType.DHUHR -> existing.copy(dhuhrStatus = status)
                PrayerType.ASR -> existing.copy(asrStatus = status)
                PrayerType.MAGHRIB -> existing.copy(maghribStatus = status)
                PrayerType.ISHA -> existing.copy(ishaStatus = status)
                PrayerType.SUNRISE -> existing
            }.copy(updatedAtMillis = System.currentTimeMillis())
            dao.upsertWorshipLog(updated)
        }
    }

    fun toggleSunnahWorship(dateKey: String, field: String) {
        viewModelScope.launch {
            val existing = dao.getWorshipLog(dateKey) ?: WorshipLogEntity(dateKey = dateKey)
            val updated = when (field) {
                "witr" -> existing.copy(witrDone = !existing.witrDone)
                "duha" -> existing.copy(duhaDone = !existing.duhaDone)
                "qiyam" -> existing.copy(qiyamDone = !existing.qiyamDone)
                "fasting" -> existing.copy(fastingDone = !existing.fastingDone)
                "taraweeh" -> existing.copy(taraweehDone = !existing.taraweehDone)
                else -> existing
            }.copy(updatedAtMillis = System.currentTimeMillis())
            dao.upsertWorshipLog(updated)
        }
    }

    fun addWorshipGoal(title: String, targetPerWeek: Int) {
        val clean = title.trim().take(80)
        if (clean.isBlank()) return
        viewModelScope.launch {
            dao.upsertWorshipGoal(
                WorshipGoalEntity(title = clean, targetPerWeek = targetPerWeek.coerceIn(1, 30))
            )
        }
    }

    fun incrementWorshipGoal(goal: WorshipGoalEntity) {
        viewModelScope.launch {
            val next = if (goal.completedThisWeek >= goal.targetPerWeek) 0 else goal.completedThisWeek + 1
            dao.upsertWorshipGoal(goal.copy(completedThisWeek = next))
        }
    }

    fun deleteWorshipGoal(id: Int) = viewModelScope.launch { dao.deleteWorshipGoal(id) }

    fun onMosqueLocationPermissionDenied() {
        _mosquesState.value = MosquesUiState.NeedsLocationPermission
    }

    /**
     * Step 1: Strictly acquire the user's real device GPS location first.
     * Step 2: Only after a real GPS fix succeeds, fetch nearby mosques from OpenStreetMap Overpass.
     */
    fun locateRealGpsAndFetchMosques(radiusMeters: Int = 5000) {
        viewModelScope.launch {
            val lang = settings.value.language
            if (!DeviceLocationHelper.hasLocationPermission(appContext)) {
                _mosquesState.value = MosquesUiState.NeedsLocationPermission
                return@launch
            }

            _mosquesState.value = MosquesUiState.LocatingGps

            when (val locResult = DeviceLocationHelper.fetchRealCurrentLocation(appContext)) {
                is RealLocationResult.PermissionMissing -> {
                    _mosquesState.value = MosquesUiState.NeedsLocationPermission
                }
                is RealLocationResult.LocationDisabled -> {
                    _mosquesState.value = MosquesUiState.LocationError(
                        message = L10n.tr(
                            lang,
                            "خدمة الموقع (GPS) متوقفة في جهازك. يرجى تفعيل الموقع أولاً لجلب المساجد القريبة منك.",
                            "Device Location (GPS) is turned off. Please enable GPS first to find mosques near you.",
                            "Le GPS est désactivé. Activez la localisation pour trouver les mosquées proches."
                        ),
                        isGpsDisabled = true
                    )
                }
                is RealLocationResult.Unavailable -> {
                    _mosquesState.value = MosquesUiState.LocationError(
                        message = L10n.tr(
                            lang,
                            "تعذر التقاط إشارة GPS حالياً. تأكد من تفعيل الموقع وتوفر إشارة ثم أعد المحاولة.",
                            "Unable to acquire a real GPS signal right now. Please ensure location is active and try again.",
                            "Impossible d'obtenir un signal GPS pour le moment. Réessayez."
                        ),
                        isGpsDisabled = false
                    )
                }
                is RealLocationResult.Success -> {
                    val fix = locResult.fix
                    lastConfirmedGpsFix = fix
                    // Persist confirmed real GPS location for Prayer Times & Qibla as well
                    val tzId = TimeZone.getDefault().id
                    prefs.setLocation(fix.cityAr, fix.cityEn, fix.latitude, fix.longitude, tzId)
                    queryNearbyMosquesForFix(fix, radiusMeters, allowAutoExpand = radiusMeters <= 5000)
                }
            }
        }
    }

    fun fetchMosquesForCurrentFix(radiusMeters: Int) {
        val fix = lastConfirmedGpsFix
        if (fix == null) {
            locateRealGpsAndFetchMosques(radiusMeters)
            return
        }
        viewModelScope.launch {
            queryNearbyMosquesForFix(fix, radiusMeters, allowAutoExpand = false)
        }
    }

    private suspend fun queryNearbyMosquesForFix(
        fix: RealGpsFix,
        radiusMeters: Int,
        allowAutoExpand: Boolean
    ) {
        val lang = settings.value.language
        val cityLabel = if (lang == AppLanguage.AR) fix.cityAr else fix.cityEn
        val unnamedLabel = L10n.tr(lang, "مسجد قريب", "Nearby Mosque", "Mosquée proche")

        _mosquesState.value = MosquesUiState.LoadingMosques(fix = fix, radiusMeters = radiusMeters)

        val firstResult = mosqueService.fetchNearbyMosques(
            latitude = fix.latitude,
            longitude = fix.longitude,
            cityFallback = cityLabel,
            radiusMeters = radiusMeters,
            unnamedLabel = unnamedLabel
        )

        firstResult.fold(
            onSuccess = { list ->
                if (list.isEmpty() && allowAutoExpand && radiusMeters < 15_000) {
                    val expandedRadius = 15_000
                    _mosquesState.value = MosquesUiState.LoadingMosques(fix = fix, radiusMeters = expandedRadius)
                    val expandedResult = mosqueService.fetchNearbyMosques(
                        latitude = fix.latitude,
                        longitude = fix.longitude,
                        cityFallback = cityLabel,
                        radiusMeters = expandedRadius,
                        unnamedLabel = unnamedLabel
                    )
                    expandedResult.fold(
                        onSuccess = { expandedList ->
                            _mosquesState.value = MosquesUiState.Loaded(
                                fix = fix,
                                radiusMeters = expandedRadius,
                                mosques = expandedList
                            )
                        },
                        onFailure = {
                            _mosquesState.value = MosquesUiState.Loaded(
                                fix = fix,
                                radiusMeters = radiusMeters,
                                mosques = emptyList()
                            )
                        }
                    )
                } else {
                    _mosquesState.value = MosquesUiState.Loaded(
                        fix = fix,
                        radiusMeters = radiusMeters,
                        mosques = list
                    )
                }
            },
            onFailure = {
                _mosquesState.value = MosquesUiState.FetchError(
                    fix = fix,
                    radiusMeters = radiusMeters,
                    message = L10n.tr(
                        lang,
                        "تم تحديد موقعك الحقيقي بنجاح، لكن تعذر الاتصال بخدمة الخرائط لجلب المساجد. تحقق من الإنترنت وأعد المحاولة.",
                        "Your real GPS location was found, but the mosque directory could not be reached. Check your connection and retry.",
                        "Position GPS confirmée, mais impossible de charger les mosquées. Vérifiez votre connexion."
                    )
                )
            }
        )
    }

    fun toggleFavoriteMosque(mosque: MosquePlace) {
        viewModelScope.launch {
            val exists = favoriteMosques.value.any { it.mosqueId == mosque.id }
            if (exists) {
                dao.deleteFavoriteMosque(mosque.id)
            } else {
                dao.upsertFavoriteMosque(
                    FavoriteMosqueEntity(
                        mosqueId = mosque.id,
                        name = mosque.name,
                        address = mosque.address,
                        latitude = mosque.latitude,
                        longitude = mosque.longitude,
                        city = mosque.city
                    )
                )
            }
        }
    }

    fun calculateWorshipStreak(logs: List<WorshipLogEntity>): Int {
        val map = logs.associateBy { it.dateKey }
        val cal = Calendar.getInstance()
        var streak = 0
        for (i in 0 until 60) {
            val key = String.format(
                Locale.US, "%04d-%02d-%02d",
                cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH)
            )
            val log = map[key]
            val prayedCount = if (log != null) {
                listOf(log.fajrStatus, log.dhuhrStatus, log.asrStatus, log.maghribStatus, log.ishaStatus)
                    .count { it != "NONE" }
            } else 0
            if (prayedCount >= 5) {
                streak++
            } else if (i > 0) {
                break
            }
            cal.add(Calendar.DAY_OF_YEAR, -1)
        }
        return streak
    }

    fun getDailyVerseAndHadith(): Pair<String, String> {
        val dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        val highlights = listOf(
            "﴿إِنَّ الصَّلَاةَ كَانَتْ عَلَى الْمُؤْمِنِينَ كِتَابًا مَّوْقُوتًا﴾" to "سورة النساء: 103",
            "﴿أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ﴾" to "سورة الرعد: 28",
            "﴿فَإِنَّ مَعَ الْعُسْرِ يُسْرًا ۝ إِنَّ مَعَ الْعُسْرِ يُسْرًا﴾" to "سورة الشرح: 5-6",
            "﴿وَقُل رَّبِّ زِدْنِي عِلْمًا﴾" to "سورة طه: 114",
            "﴿رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً﴾" to "سورة البقرة: 201",
            "﴿وَاسْتَعِينُوا بِالصَّبْرِ وَالصَّلَاةِ﴾" to "سورة البقرة: 45"
        )
        return highlights[dayOfYear % highlights.size]
    }

    override fun onCleared() {
        AdhanAudioPlayer.stop()
        super.onCleared()
    }
}
