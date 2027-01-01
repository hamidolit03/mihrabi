package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.KeyguardManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.view.View
import android.widget.RemoteViews
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.local.AdhanSoundMode
import com.example.data.local.AlertDisplayBehavior
import com.example.data.local.PreferencesRepository
import com.example.domain.DailyPrayerSchedule
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerType
import com.example.i18n.AppLanguage
import com.example.ui.theme.AccentPalette
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

/**
 * Catalog of supported Muezzin voices with authentic public Adhan audio streams
 * and distinct local acoustic fallback tuning so auditioning always works both online and offline.
 */
data class MuezzinProfile(
    val id: String,
    val nameAr: String,
    val nameEn: String,
    val nameFr: String,
    val subtitleAr: String,
    val subtitleEn: String,
    val subtitleFr: String,
    val streamUrl: String,
    val fallbackPitch: Float,
    val fallbackSpeed: Float
)

object MuezzinCatalog {
    val all: List<MuezzinProfile> = listOf(
        MuezzinProfile(
            id = "alafasy",
            nameAr = "مشاري العفاسي",
            nameEn = "Mishary Alafasy",
            nameFr = "Mishary Alafasy",
            subtitleAr = "الكويت • أداء شجي وواضح",
            subtitleEn = "Kuwait • Clear melodic recitation",
            subtitleFr = "Koweït • Récitation claire et douce",
            streamUrl = "https://www.islamcan.com/audio/adhan/azan15.mp3",
            fallbackPitch = 1.00f,
            fallbackSpeed = 1.00f
        ),
        MuezzinProfile(
            id = "makkah",
            nameAr = "أذان المسجد الحرام",
            nameEn = "Masjid al-Haram (Makkah)",
            nameFr = "Mosquée Al-Haram (La Mecque)",
            subtitleAr = "مكة المكرمة • علي أحمد ملا",
            subtitleEn = "Makkah • Ali Ahmed Mulla",
            subtitleFr = "La Mecque • Ali Ahmed Mulla",
            streamUrl = "https://www.islamcan.com/audio/adhan/azan1.mp3",
            fallbackPitch = 0.92f,
            fallbackSpeed = 0.94f
        ),
        MuezzinProfile(
            id = "madinah",
            nameAr = "أذان المسجد النبوي",
            nameEn = "Al-Masjid an-Nabawi (Madinah)",
            nameFr = "Mosquée du Prophète (Médine)",
            subtitleAr = "المدينة المنورة • مقام حجازي هادئ",
            subtitleEn = "Madinah • Serene Hijazi maqam",
            subtitleFr = "Médine • Maqam Hijazi apaisant",
            streamUrl = "https://www.islamcan.com/audio/adhan/azan2.mp3",
            fallbackPitch = 1.07f,
            fallbackSpeed = 0.97f
        ),
        MuezzinProfile(
            id = "abdulbasit",
            nameAr = "عبد الباسط عبد الصمد",
            nameEn = "Abdul Basit Abdus Samad",
            nameFr = "Abdul Basit Abdus Samad",
            subtitleAr = "مصر • نبرة روحانية عميقة",
            subtitleEn = "Egypt • Classic deep spiritual tone",
            subtitleFr = "Égypte • Timbre spirituel classique",
            streamUrl = "https://www.islamcan.com/audio/adhan/azan12.mp3",
            fallbackPitch = 0.88f,
            fallbackSpeed = 0.91f
        ),
        MuezzinProfile(
            id = "alaqsa",
            nameAr = "أذان المسجد الأقصى",
            nameEn = "Al-Aqsa Mosque (Jerusalem)",
            nameFr = "Mosquée Al-Aqsa (Jérusalem)",
            subtitleAr = "القدس الشريف • أداء شامي أصيل",
            subtitleEn = "Jerusalem • Authentic Levantine call",
            subtitleFr = "Jérusalem • Appel traditionnel",
            streamUrl = "https://www.islamcan.com/audio/adhan/azan20.mp3",
            fallbackPitch = 1.03f,
            fallbackSpeed = 0.93f
        )
    )

    fun findByName(name: String?): MuezzinProfile =
        all.firstOrNull {
            it.nameAr == name || it.nameEn.equals(name, ignoreCase = true) || it.id == name
        } ?: all.first()
}

data class AdhanPlaybackState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val activeMuezzinName: String? = null,
    val activeSoundMode: AdhanSoundMode = AdhanSoundMode.ADHAN_CHIME,
    val isStreamingVoice: Boolean = false,
    val positionMs: Int = 0,
    val durationMs: Int = 0
) {
    val progress: Float
        get() = if (durationMs > 0) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

/**
 * Thread-safe local & streaming audio player for Muezzin Adhan voices, soft tones, and system tones.
 * Supports instant auditioning per Muezzin with live progress updates, automatic offline fallback,
 * playback on prayer entry, and clean dismissal from notification actions.
 */
object AdhanAudioPlayer {
    private var mediaPlayer: MediaPlayer? = null
    private var ringtone: Ringtone? = null
    private var sessionToken: Long = 0L
    private var progressJob: kotlinx.coroutines.Job? = null
    private var timeoutJob: kotlinx.coroutines.Job? = null
    private val playerScope = CoroutineScope(Dispatchers.Main.immediate)

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _playbackState = MutableStateFlow(AdhanPlaybackState())
    val playbackState: StateFlow<AdhanPlaybackState> = _playbackState.asStateFlow()

    @Synchronized
    fun playAlertSound(
        context: Context,
        mode: AdhanSoundMode,
        muezzinName: String = MuezzinCatalog.all.first().nameAr,
        preferVoiceStream: Boolean = false
    ) {
        stop()
        if (mode == AdhanSoundMode.SILENT) return

        val appCtx = context.applicationContext
        val profile = MuezzinCatalog.findByName(muezzinName)
        val token = ++sessionToken

        try {
            when (mode) {
                AdhanSoundMode.ADHAN_CHIME -> {
                    if (preferVoiceStream) {
                        startStreamingMuezzinWithFallback(appCtx, profile, token)
                    } else {
                        playBundledRawResource(
                            appCtx = appCtx,
                            resId = R.raw.prayer_adhan_chime,
                            mode = mode,
                            profile = profile,
                            token = token
                        )
                    }
                }

                AdhanSoundMode.SOFT_TONE -> {
                    playBundledRawResource(
                        appCtx = appCtx,
                        resId = R.raw.prayer_soft_tone,
                        mode = mode,
                        profile = profile,
                        token = token
                    )
                }

                AdhanSoundMode.SYSTEM_ALARM -> {
                    val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                    val rt = RingtoneManager.getRingtone(appCtx, uri)
                    if (rt != null) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                            rt.audioAttributes = AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                        }
                        rt.play()
                        ringtone = rt
                        _isPlaying.value = true
                        _playbackState.value = AdhanPlaybackState(
                            isPlaying = true,
                            isBuffering = false,
                            activeMuezzinName = profile.nameAr,
                            activeSoundMode = mode,
                            isStreamingVoice = false,
                            positionMs = 0,
                            durationMs = 5000
                        )
                        startRingtoneProgressTracker(token, rt)
                    }
                }

                AdhanSoundMode.SILENT -> Unit
            }
        } catch (_: Exception) {
            stop()
        }
    }

    @Synchronized
    private fun startStreamingMuezzinWithFallback(
        appCtx: Context,
        profile: MuezzinProfile,
        token: Long
    ) {
        _isPlaying.value = true
        _playbackState.value = AdhanPlaybackState(
            isPlaying = false,
            isBuffering = true,
            activeMuezzinName = profile.nameAr,
            activeSoundMode = AdhanSoundMode.ADHAN_CHIME,
            isStreamingVoice = true,
            positionMs = 0,
            durationMs = 0
        )

        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(attrs)
                setDataSource(profile.streamUrl)
                setOnPreparedListener { readyMp ->
                    synchronized(this@AdhanAudioPlayer) {
                        if (token != sessionToken) {
                            runCatching { readyMp.release() }
                            return@setOnPreparedListener
                        }
                        timeoutJob?.cancel()
                        timeoutJob = null
                        try {
                            readyMp.start()
                            _isPlaying.value = true
                            _playbackState.value = AdhanPlaybackState(
                                isPlaying = true,
                                isBuffering = false,
                                activeMuezzinName = profile.nameAr,
                                activeSoundMode = AdhanSoundMode.ADHAN_CHIME,
                                isStreamingVoice = true,
                                positionMs = 0,
                                durationMs = readyMp.duration.coerceAtLeast(0)
                            )
                            startMediaProgressTracker(token)
                        } catch (_: Exception) {
                            fallbackToLocalAdhanChime(appCtx, profile, token)
                        }
                    }
                }
                setOnCompletionListener {
                    synchronized(this@AdhanAudioPlayer) {
                        if (token == sessionToken) stop()
                    }
                }
                setOnErrorListener { _, _, _ ->
                    synchronized(this@AdhanAudioPlayer) {
                        if (token == sessionToken) {
                            fallbackToLocalAdhanChime(appCtx, profile, token)
                        }
                    }
                    true
                }
                prepareAsync()
            }
            mediaPlayer = mp

            // If network is unavailable or slow, fall back seamlessly after 4 seconds
            timeoutJob?.cancel()
            timeoutJob = playerScope.launch {
                kotlinx.coroutines.delay(4_000L)
                synchronized(this@AdhanAudioPlayer) {
                    if (token == sessionToken && _playbackState.value.isBuffering) {
                        fallbackToLocalAdhanChime(appCtx, profile, token)
                    }
                }
            }
        } catch (_: Exception) {
            fallbackToLocalAdhanChime(appCtx, profile, token)
        }
    }

    @Synchronized
    private fun fallbackToLocalAdhanChime(
        appCtx: Context,
        profile: MuezzinProfile,
        token: Long
    ) {
        if (token != sessionToken) return
        timeoutJob?.cancel()
        timeoutJob = null
        releaseCurrentMediaPlayerOnly()
        playBundledRawResource(
            appCtx = appCtx,
            resId = R.raw.prayer_adhan_chime,
            mode = AdhanSoundMode.ADHAN_CHIME,
            profile = profile,
            token = token
        )
    }

    @Synchronized
    private fun playBundledRawResource(
        appCtx: Context,
        resId: Int,
        mode: AdhanSoundMode,
        profile: MuezzinProfile,
        token: Long
    ) {
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val afd = appCtx.resources.openRawResourceFd(resId) ?: return
        val mp = MediaPlayer().apply {
            setAudioAttributes(attrs)
            setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            afd.close()
            setOnCompletionListener {
                synchronized(this@AdhanAudioPlayer) {
                    if (token == sessionToken) stop()
                }
            }
            setOnErrorListener { _, _, _ ->
                synchronized(this@AdhanAudioPlayer) {
                    if (token == sessionToken) stop()
                }
                true
            }
            prepare()
            if (mode == AdhanSoundMode.ADHAN_CHIME && Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                runCatching {
                    playbackParams = playbackParams
                        .setPitch(profile.fallbackPitch)
                        .setSpeed(profile.fallbackSpeed)
                }
            }
            start()
        }
        mediaPlayer = mp
        _isPlaying.value = true
        _playbackState.value = AdhanPlaybackState(
            isPlaying = true,
            isBuffering = false,
            activeMuezzinName = profile.nameAr,
            activeSoundMode = mode,
            isStreamingVoice = false,
            positionMs = 0,
            durationMs = mp.duration.coerceAtLeast(0)
        )
        startMediaProgressTracker(token)
    }

    private fun startMediaProgressTracker(token: Long) {
        progressJob?.cancel()
        progressJob = playerScope.launch {
            while (token == sessionToken) {
                val mp = synchronized(this@AdhanAudioPlayer) { mediaPlayer } ?: break
                val playing = runCatching { mp.isPlaying }.getOrDefault(false)
                if (!playing) break
                val pos = runCatching { mp.currentPosition }.getOrDefault(0).coerceAtLeast(0)
                val dur = runCatching { mp.duration }.getOrDefault(0).coerceAtLeast(0)
                _playbackState.value = _playbackState.value.copy(
                    isPlaying = true,
                    isBuffering = false,
                    positionMs = pos,
                    durationMs = dur
                )
                kotlinx.coroutines.delay(200L)
            }
        }
    }

    private fun startRingtoneProgressTracker(token: Long, rt: Ringtone) {
        progressJob?.cancel()
        progressJob = playerScope.launch {
            val startedAt = System.currentTimeMillis()
            while (token == sessionToken) {
                val elapsed = (System.currentTimeMillis() - startedAt).toInt()
                val stillPlaying = runCatching { rt.isPlaying }.getOrDefault(false)
                if (!stillPlaying || elapsed >= 6_000) {
                    if (token == sessionToken) stop()
                    break
                }
                _playbackState.value = _playbackState.value.copy(
                    isPlaying = true,
                    positionMs = elapsed.coerceAtMost(5_000),
                    durationMs = 5_000
                )
                kotlinx.coroutines.delay(200L)
            }
        }
    }

    @Synchronized
    fun seekTo(positionMs: Int) {
        val mp = mediaPlayer ?: return
        runCatching {
            val dur = mp.duration.coerceAtLeast(0)
            val clamped = positionMs.coerceIn(0, dur)
            mp.seekTo(clamped)
            _playbackState.value = _playbackState.value.copy(positionMs = clamped)
        }
    }

    @Synchronized
    private fun releaseCurrentMediaPlayerOnly() {
        try {
            mediaPlayer?.let { mp ->
                if (runCatching { mp.isPlaying }.getOrDefault(false)) {
                    mp.stop()
                }
                mp.release()
            }
        } catch (_: Exception) {
            // Ignored on release
        }
        mediaPlayer = null
    }

    @Synchronized
    fun stop() {
        sessionToken++
        timeoutJob?.cancel()
        timeoutJob = null
        progressJob?.cancel()
        progressJob = null

        releaseCurrentMediaPlayerOnly()

        try {
            ringtone?.stop()
        } catch (_: Exception) {
            // Ignored on stop
        }
        ringtone = null
        _isPlaying.value = false
        _playbackState.value = AdhanPlaybackState()
    }
}

/**
 * Receives scheduled prayer-time alarms (even when the app is closed or device is locked)
 * and delivers a full-screen Adhan Alert Activity + high-priority notification.
 */
class AdhanReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_STOP_AUDIO) {
            AdhanAudioPlayer.stop()
            val notifId = intent.getIntExtra(EXTRA_ID, -1)
            if (notifId != -1) {
                NotificationManagerCompat.from(context).cancel(notifId)
                AdhanReminderScheduler.cancelPreAlertBarRefresh(context, notifId)
            }
            return
        }

        if (intent.action == ACTION_DISMISS_PRE_ALERT_BAR) {
            val notifId = intent.getIntExtra(EXTRA_ID, -1)
            if (notifId != -1) {
                AdhanReminderScheduler.cancelPreAlertBarRefresh(context, notifId)
            }
            return
        }

        if (intent.action == ACTION_REFRESH_ONGOING_BAR) {
            val pendingResult = goAsync()
            val appContext = context.applicationContext
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    AdhanReminderScheduler.syncOngoingCountdownBarFromStoredSettings(appContext)
                } finally {
                    pendingResult.finish()
                }
            }
            return
        }

        if (intent.action == ACTION_REFRESH_PRE_ALERT_BAR) {
            val notifId = intent.getIntExtra(EXTRA_ID, 4200)
            val prayerEpochMillis = intent.getLongExtra(EXTRA_PRAYER_EPOCH_MILLIS, 0L)
            if (prayerEpochMillis <= System.currentTimeMillis() + 2_000L) {
                AdhanReminderScheduler.cancelPreAlertBarRefresh(context, notifId)
                return
            }
            val title = intent.getStringExtra(EXTRA_TITLE) ?: context.getString(R.string.app_name)
            val body = intent.getStringExtra(EXTRA_BODY) ?: ""
            val soundMode = AdhanSoundMode.fromKey(intent.getStringExtra(EXTRA_SOUND_MODE))
            val stopLabel = intent.getStringExtra(EXTRA_STOP_LABEL) ?: "حسناً • تم"
            val prayerTypeKey = intent.getStringExtra(EXTRA_PRAYER_TYPE_KEY)
            val prayerType = PrayerType.entries.firstOrNull { it.key == prayerTypeKey } ?: PrayerType.FAJR
            val formattedTime = intent.getStringExtra(EXTRA_FORMATTED_TIME) ?: ""
            val cityName = intent.getStringExtra(EXTRA_CITY_NAME) ?: "مكة المكرمة"
            val muezzinName = intent.getStringExtra(EXTRA_MUEZZIN_NAME) ?: MuezzinCatalog.all.first().nameAr
            val preAlertMinutes = intent.getIntExtra(EXTRA_PRE_ALERT_MINUTES, 10)
            val language = AppLanguage.fromCode(intent.getStringExtra(EXTRA_LANGUAGE_CODE))
            val isPreview = intent.getBooleanExtra(EXTRA_IS_PREVIEW, false)

            val pendingResult = goAsync()
            val appContext = context.applicationContext
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val liveSettings = runCatching {
                        PreferencesRepository(appContext).settingsFlow.first()
                    }.getOrNull()
                    val accentPalette = liveSettings?.accentPalette ?: AccentPalette.EMERALD
                    val fullScreenIntent = PrayerAlertActivity.createIntent(
                        context = appContext,
                        prayerType = prayerType,
                        formattedTime = formattedTime,
                        cityName = cityName,
                        muezzinName = muezzinName,
                        soundMode = soundMode,
                        isPreAlert = true,
                        preAlertMinutes = preAlertMinutes,
                        language = language,
                        notifId = notifId,
                        isPreviewLaunch = isPreview,
                        prayerEpochMillis = prayerEpochMillis
                    )
                    val openAlertLabel = when (language) {
                        AppLanguage.AR -> "فتح بملء الشاشة"
                        AppLanguage.EN -> "Open Full Screen"
                        AppLanguage.FR -> "Ouvrir plein écran"
                    }
                    AdhanReminderScheduler.postPrayerNotification(
                        context = appContext,
                        notifId = notifId,
                        title = title,
                        body = body,
                        soundMode = soundMode,
                        isPreAlert = true,
                        stopActionLabel = stopLabel,
                        alsoPlayDirectAudio = false,
                        muezzinName = muezzinName,
                        preferVoiceStream = false,
                        fullScreenAlertIntent = fullScreenIntent,
                        useFullScreenIntent = false,
                        openAlertActionLabel = openAlertLabel,
                        formattedTime = formattedTime,
                        preAlertMinutes = preAlertMinutes,
                        prayerEpochMillis = prayerEpochMillis,
                        prayerType = prayerType,
                        accentPalette = accentPalette,
                        language = language,
                        silentUpdate = true,
                        cityNameForRefresh = cityName,
                        isPreviewForRefresh = isPreview
                    )
                } finally {
                    pendingResult.finish()
                }
            }
            return
        }

        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val km = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        val wakeLock = runCatching {
            pm?.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "Mihrab:AdhanAlertWake")?.apply {
                acquire(10_000L)
            }
        }.getOrNull()

        val title = intent.getStringExtra(EXTRA_TITLE) ?: context.getString(R.string.app_name)
        val body = intent.getStringExtra(EXTRA_BODY) ?: ""
        val notifId = intent.getIntExtra(EXTRA_ID, 4100)
        val isPreAlert = intent.getBooleanExtra(EXTRA_IS_PRE_ALERT, false)
        val soundMode = AdhanSoundMode.fromKey(intent.getStringExtra(EXTRA_SOUND_MODE))
        val stopLabel = intent.getStringExtra(EXTRA_STOP_LABEL) ?: "إيقاف الأذان"
        val prayerTypeKey = intent.getStringExtra(EXTRA_PRAYER_TYPE_KEY)
        val prayerType = PrayerType.entries.firstOrNull { it.key == prayerTypeKey } ?: PrayerType.FAJR
        val formattedTime = intent.getStringExtra(EXTRA_FORMATTED_TIME) ?: ""
        val cityName = intent.getStringExtra(EXTRA_CITY_NAME) ?: "مكة المكرمة"
        val muezzinName = intent.getStringExtra(EXTRA_MUEZZIN_NAME) ?: MuezzinCatalog.all.first().nameAr
        val preAlertMinutes = intent.getIntExtra(EXTRA_PRE_ALERT_MINUTES, 10)
        val prayerEpochMillis = intent.getLongExtra(EXTRA_PRAYER_EPOCH_MILLIS, 0L)
        val language = AppLanguage.fromCode(intent.getStringExtra(EXTRA_LANGUAGE_CODE))
        val isPreview = intent.getBooleanExtra(EXTRA_IS_PREVIEW, false)

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val liveSettings = runCatching {
                    PreferencesRepository(appContext).settingsFlow.first()
                }.getOrNull()

                val accentPalette = liveSettings?.accentPalette ?: AccentPalette.EMERALD
                val behavior = liveSettings?.alertDisplayBehavior ?: AlertDisplayBehavior.SMART_ADAPTIVE
                val fullScreenAllowedForType = if (isPreAlert) {
                    liveSettings?.fullScreenOnPreAlert ?: true
                } else {
                    liveSettings?.fullScreenOnAdhan ?: true
                }

                val isLockedOrScreenOff = (km?.isKeyguardLocked == true) || (pm?.isInteractive == false)
                val isMihrabOpen = AdhanReminderScheduler.isAppInForeground

                val useFullScreenIntent = fullScreenAllowedForType &&
                    behavior != AlertDisplayBehavior.COMPACT_BANNER_ONLY

                val fullScreenIntent = PrayerAlertActivity.createIntent(
                    context = appContext,
                    prayerType = prayerType,
                    formattedTime = formattedTime,
                    cityName = cityName,
                    muezzinName = muezzinName,
                    soundMode = soundMode,
                    isPreAlert = isPreAlert,
                    preAlertMinutes = preAlertMinutes,
                    language = language,
                    notifId = notifId,
                    isPreviewLaunch = isPreview,
                    prayerEpochMillis = prayerEpochMillis
                )

                val openAlertLabel = if (isPreAlert) {
                    when (language) {
                        AppLanguage.AR -> "فتح بملء الشاشة"
                        AppLanguage.EN -> "Open Full Screen"
                        AppLanguage.FR -> "Ouvrir plein écran"
                    }
                } else {
                    when (language) {
                        AppLanguage.AR -> "فتح بملء الشاشة"
                        AppLanguage.EN -> "Open Full Screen"
                        AppLanguage.FR -> "Ouvrir plein écran"
                    }
                }
                val effectiveStopLabel = if (isPreAlert) {
                    when (language) {
                        AppLanguage.AR -> "حسناً • تم"
                        AppLanguage.EN -> "Got it"
                        AppLanguage.FR -> "Compris"
                    }
                } else {
                    stopLabel
                }

                AdhanReminderScheduler.postPrayerNotification(
                    context = appContext,
                    notifId = notifId,
                    title = title,
                    body = body,
                    soundMode = soundMode,
                    isPreAlert = isPreAlert,
                    stopActionLabel = effectiveStopLabel,
                    alsoPlayDirectAudio = false,
                    muezzinName = muezzinName,
                    preferVoiceStream = !isPreAlert && soundMode == AdhanSoundMode.ADHAN_CHIME,
                    fullScreenAlertIntent = fullScreenIntent,
                    useFullScreenIntent = useFullScreenIntent,
                    openAlertActionLabel = openAlertLabel,
                    formattedTime = formattedTime,
                    preAlertMinutes = preAlertMinutes,
                    prayerEpochMillis = prayerEpochMillis,
                    prayerType = prayerType,
                    accentPalette = accentPalette,
                    language = language,
                    cityNameForRefresh = cityName,
                    isPreviewForRefresh = isPreview
                )

                // If phone is locked/off or Mihrab itself is open and full-screen is allowed, launch immediately
                if (useFullScreenIntent && (isLockedOrScreenOff || isMihrabOpen)) {
                    runCatching { appContext.startActivity(fullScreenIntent) }
                }

                // Automatically keep upcoming prayers and persistent countdown bar updated
                if (!isPreview) {
                    runCatching {
                        AdhanReminderScheduler.rescheduleFromStoredSettings(appContext)
                        AdhanReminderScheduler.syncOngoingCountdownBarFromStoredSettings(appContext)
                    }
                }
            } finally {
                runCatching {
                    if (wakeLock?.isHeld == true) wakeLock.release()
                }
                pendingResult.finish()
            }
        }
    }

    companion object {
        const val ACTION_PRAYER_ALERT = "com.example.notifications.ACTION_PRAYER_ALERT"
        const val ACTION_STOP_AUDIO = "com.example.notifications.ACTION_STOP_AUDIO"
        const val ACTION_REFRESH_ONGOING_BAR = "com.example.notifications.ACTION_REFRESH_ONGOING_BAR"
        const val ACTION_REFRESH_PRE_ALERT_BAR = "com.example.notifications.ACTION_REFRESH_PRE_ALERT_BAR"
        const val ACTION_DISMISS_PRE_ALERT_BAR = "com.example.notifications.ACTION_DISMISS_PRE_ALERT_BAR"
        const val EXTRA_TITLE = "extra_title"
        const val EXTRA_BODY = "extra_body"
        const val EXTRA_ID = "extra_id"
        const val EXTRA_IS_PRE_ALERT = "extra_is_pre_alert"
        const val EXTRA_SOUND_MODE = "extra_sound_mode"
        const val EXTRA_STOP_LABEL = "extra_stop_label"
        const val EXTRA_PRAYER_TYPE_KEY = "extra_prayer_type_key"
        const val EXTRA_FORMATTED_TIME = "extra_formatted_time"
        const val EXTRA_CITY_NAME = "extra_city_name"
        const val EXTRA_MUEZZIN_NAME = "extra_muezzin_name"
        const val EXTRA_PRE_ALERT_MINUTES = "extra_pre_alert_minutes"
        const val EXTRA_PRAYER_EPOCH_MILLIS = "extra_prayer_epoch_millis"
        const val EXTRA_LANGUAGE_CODE = "extra_language_code"
        const val EXTRA_IS_PREVIEW = "extra_is_preview"
    }
}

/**
 * Re-schedules prayer notifications automatically after device restart or time/timezone changes.
 */
class PrayerAlarmBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    AdhanReminderScheduler.rescheduleFromStoredSettings(context.applicationContext)
                    AdhanReminderScheduler.syncOngoingCountdownBarFromStoredSettings(context.applicationContext)
                } catch (_: Exception) {
                    // Best-effort boot reschedule
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}

object AdhanReminderScheduler {
    @Volatile
    var isAppInForeground: Boolean = false

    fun sanctuaryBackgroundResFor(palette: AccentPalette): Int = when (palette) {
        AccentPalette.EMERALD -> R.drawable.bg_notif_sanctuary_emerald
        AccentPalette.SAPPHIRE -> R.drawable.bg_notif_sanctuary_sapphire
        AccentPalette.GOLD -> R.drawable.bg_notif_sanctuary_gold
        AccentPalette.OLIVE -> R.drawable.bg_notif_sanctuary_olive
    }

    fun notificationColorFor(palette: AccentPalette): Int = when (palette) {
        AccentPalette.EMERALD -> 0xFF0E4736.toInt()
        AccentPalette.SAPPHIRE -> 0xFF133654.toInt()
        AccentPalette.GOLD -> 0xFF4F380E.toInt()
        AccentPalette.OLIVE -> 0xFF253B1E.toInt()
    }

    const val CHANNEL_ADHAN_CHIME = "mihrab_prayer_adhan_v2"
    const val CHANNEL_SOFT_TONE = "mihrab_prayer_soft_v2"
    const val CHANNEL_SYSTEM_TONE = "mihrab_prayer_system_v2"
    const val CHANNEL_SILENT = "mihrab_prayer_silent_v2"
    const val CHANNEL_PRE_ALERT = "mihrab_prayer_pre_v3"
    const val CHANNEL_ONGOING_COUNTDOWN = "mihrab_ongoing_countdown_v1"
    const val NOTIF_ID_ONGOING_COUNTDOWN = 4050
    private const val REQ_REFRESH_ONGOING_BAR = 4891
    private const val REQ_REFRESH_PRE_ALERT_BASE = 7200

    fun rawSoundUri(context: Context, rawResId: Int): Uri {
        return Uri.parse("${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/$rawResId")
    }

    fun soundUriForMode(context: Context, mode: AdhanSoundMode): Uri? = when (mode) {
        AdhanSoundMode.ADHAN_CHIME -> rawSoundUri(context, R.raw.prayer_adhan_chime)
        AdhanSoundMode.SOFT_TONE -> rawSoundUri(context, R.raw.prayer_soft_tone)
        AdhanSoundMode.SYSTEM_ALARM -> RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        AdhanSoundMode.SILENT -> null
    }

    fun channelIdFor(mode: AdhanSoundMode, isPreAlert: Boolean): String {
        if (isPreAlert) return CHANNEL_PRE_ALERT
        return when (mode) {
            AdhanSoundMode.ADHAN_CHIME -> CHANNEL_ADHAN_CHIME
            AdhanSoundMode.SOFT_TONE -> CHANNEL_SOFT_TONE
            AdhanSoundMode.SYSTEM_ALARM -> CHANNEL_SYSTEM_TONE
            AdhanSoundMode.SILENT -> CHANNEL_SILENT
        }
    }

    @Volatile
    private var channelsInitialized = false

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        if (channelsInitialized) return
        val nm = context.getSystemService(NotificationManager::class.java) ?: return

        val alertAudioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_EVENT)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val channels = listOf(
            NotificationChannel(
                CHANNEL_ADHAN_CHIME,
                "تنبيه دخول وقت الصلاة (نغمة الأذان)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات وتنبيهات صوتية بنغمة الأذان عند دخول وقت كل صلاة"
                setSound(rawSoundUri(context, R.raw.prayer_adhan_chime), alertAudioAttrs)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 350, 200, 450)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
            NotificationChannel(
                CHANNEL_SOFT_TONE,
                "تنبيه دخول وقت الصلاة (نغمة هادئة)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات وتنبيهات بنغمة هادئة عند دخول وقت الصلاة"
                setSound(rawSoundUri(context, R.raw.prayer_soft_tone), alertAudioAttrs)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 220, 150, 220)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
            NotificationChannel(
                CHANNEL_SYSTEM_TONE,
                "تنبيه دخول وقت الصلاة (نغمة النظام)",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "إشعارات دخول وقت الصلاة بصوت النظام الافتراضي"
                setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION), alertAudioAttrs)
                enableVibration(true)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
            NotificationChannel(
                CHANNEL_SILENT,
                "تنبيهات الصلاة الصامتة",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "إشعارات بصرية فقط عند دخول وقت الصلاة دون صوت"
                setSound(null, null)
                enableVibration(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
            NotificationChannel(
                CHANNEL_PRE_ALERT,
                "التذكير قبل دخول وقت الصلاة",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "تذكير مسبق قبل موعد الصلاة بالدقائق المختارة بتصميم إسلامي بارز"
                setSound(rawSoundUri(context, R.raw.prayer_soft_tone), alertAudioAttrs)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 220, 140, 220)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            },
            NotificationChannel(
                CHANNEL_ONGOING_COUNTDOWN,
                "شريط الوقت المتبقي للصلاة القادمة",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "شريط دائم صامت في شريط الإشعارات يعرض الصلاة القادمة والوقت المتبقي بشكل مباشر"
                setSound(null, null)
                enableVibration(false)
                setShowBadge(false)
                lockscreenVisibility = Notification.VISIBILITY_PUBLIC
            }
        )

        channels.forEach { nm.createNotificationChannel(it) }
        channelsInitialized = true
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    fun canUseFullScreenAlert(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return true
        val nm = context.getSystemService(NotificationManager::class.java) ?: return true
        return nm.canUseFullScreenIntent()
    }

    fun createFullScreenIntentSettingsIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            Intent(
                Settings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
        }
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return true
        return am.canScheduleExactAlarms()
    }

    fun createExactAlarmSettingsIntent(context: Context): Intent {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Intent(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun launchFullScreenAlertNow(
        context: Context,
        prayerType: PrayerType,
        formattedTime: String,
        cityName: String,
        muezzinName: String,
        soundMode: AdhanSoundMode,
        silentMode: Boolean,
        isPreAlert: Boolean = false,
        preAlertMinutes: Int = 10,
        language: AppLanguage,
        notifId: Int = 4998,
        isPreviewLaunch: Boolean = false,
        prayerEpochMillis: Long = 0L
    ) {
        val effectiveMode = if (silentMode) AdhanSoundMode.SILENT else soundMode
        val intent = PrayerAlertActivity.createIntent(
            context = context,
            prayerType = prayerType,
            formattedTime = formattedTime,
            cityName = cityName,
            muezzinName = muezzinName,
            soundMode = effectiveMode,
            isPreAlert = isPreAlert,
            preAlertMinutes = preAlertMinutes,
            language = language,
            notifId = notifId,
            isPreviewLaunch = isPreviewLaunch,
            prayerEpochMillis = prayerEpochMillis
        )
        runCatching { context.startActivity(intent) }
    }

    fun postPrayerNotification(
        context: Context,
        notifId: Int,
        title: String,
        body: String,
        soundMode: AdhanSoundMode,
        isPreAlert: Boolean,
        stopActionLabel: String,
        alsoPlayDirectAudio: Boolean,
        muezzinName: String = MuezzinCatalog.all.first().nameAr,
        preferVoiceStream: Boolean = false,
        fullScreenAlertIntent: Intent? = null,
        useFullScreenIntent: Boolean = true,
        openAlertActionLabel: String? = null,
        formattedTime: String = "",
        preAlertMinutes: Int = 10,
        prayerEpochMillis: Long = 0L,
        prayerType: PrayerType = PrayerType.DHUHR,
        accentPalette: AccentPalette = AccentPalette.EMERALD,
        language: AppLanguage = AppLanguage.AR,
        silentUpdate: Boolean = false,
        cityNameForRefresh: String = "مكة المكرمة",
        isPreviewForRefresh: Boolean = false
    ): Boolean {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) {
            if (alsoPlayDirectAudio && soundMode != AdhanSoundMode.SILENT) {
                AdhanAudioPlayer.playAlertSound(
                    context = context,
                    mode = if (isPreAlert) AdhanSoundMode.SOFT_TONE else soundMode,
                    muezzinName = muezzinName,
                    preferVoiceStream = !isPreAlert && preferVoiceStream
                )
            }
            return false
        }

        val channelId = channelIdFor(soundMode, isPreAlert)

        val openIntent = fullScreenAlertIntent ?: Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            context,
            notifId + 5000,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(context, AdhanReminderReceiver::class.java).apply {
            action = AdhanReminderReceiver.ACTION_STOP_AUDIO
            putExtra(AdhanReminderReceiver.EXTRA_ID, notifId)
        }
        val stopPending = PendingIntent.getBroadcast(
            context,
            notifId + 9000,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val badgeText = formattedTime.ifBlank {
            when (language) {
                AppLanguage.AR -> "محرابي"
                else -> "Mihrabi"
            }
        }
        val compactFullScreenLabel = when (language) {
            AppLanguage.AR -> "ملء الشاشة"
            AppLanguage.EN -> "Full Screen"
            AppLanguage.FR -> "Plein écran"
        }
        val sanctuaryBgRes = sanctuaryBackgroundResFor(accentPalette)
        val notifAccentColor = notificationColorFor(accentPalette)
        val nowMs = System.currentTimeMillis()
        var preAlertRemainingMs = 0L

        val collapsedViews: RemoteViews
        val expandedViews: RemoteViews

        if (isPreAlert) {
            val mins = preAlertMinutes.coerceAtLeast(1)
            preAlertRemainingMs = if (prayerEpochMillis > nowMs) {
                prayerEpochMillis - nowMs
            } else {
                mins * 60_000L
            }
            val countdownBase = SystemClock.elapsedRealtime() + preAlertRemainingMs
            val countdownFormat = when (language) {
                AppLanguage.AR -> "متبقي %s"
                AppLanguage.EN -> "In %s"
                AppLanguage.FR -> "Dans %s"
            }
            val preInvocation = when (language) {
                AppLanguage.AR -> "استعد للصلاة • محرابي"
                AppLanguage.EN -> "Prepare for Prayer • Mihrabi"
                AppLanguage.FR -> "Préparez-vous • Mihrabi"
            }
            val preCueLine = when (language) {
                AppLanguage.AR -> "بادر بالوضوء والسكينة قبل دخول الوقت"
                AppLanguage.EN -> "Prepare with Wudu & tranquility before prayer"
                AppLanguage.FR -> "Préparez-vous avec sérénité avant la prière"
            }
            val prePrimaryBtnLabel = openAlertActionLabel?.takeIf { it.isNotBlank() } ?: when (language) {
                AppLanguage.AR -> "فتح بملء الشاشة"
                AppLanguage.EN -> "Open Full Screen"
                AppLanguage.FR -> "Ouvrir plein écran"
            }
            val preDismissLabel = stopActionLabel.ifBlank {
                when (language) {
                    AppLanguage.AR -> "حسناً • تم"
                    AppLanguage.EN -> "Got it"
                    AppLanguage.FR -> "Compris"
                }
            }

            val totalWindowMs = (mins * 60_000L).coerceAtLeast(60_000L)
            val remainingFraction = (preAlertRemainingMs.toFloat() / totalWindowMs.toFloat()).coerceIn(0f, 1f)
            val remainingProgressInt = (remainingFraction * 1000f).toInt().coerceIn(0, 1000)
            val remainingPercent = (remainingFraction * 100f).toInt().coerceIn(0, 100)
            val progressBarLabel = when (language) {
                AppLanguage.AR -> "شريط الوقت المتبقي للأذان"
                AppLanguage.EN -> "Remaining time until Adhan"
                AppLanguage.FR -> "Temps restant avant l'Adhan"
            }
            val progressPercentLabel = when (language) {
                AppLanguage.AR -> "متبقي $remainingPercent%"
                AppLanguage.EN -> "$remainingPercent% left"
                AppLanguage.FR -> "$remainingPercent% restant"
            }

            collapsedViews = RemoteViews(context.packageName, R.layout.notification_pre_prayer_collapsed).apply {
                setInt(R.id.notif_pre_root, "setBackgroundResource", sanctuaryBgRes)
                setChronometer(R.id.chr_pre_collapsed_countdown, countdownBase, countdownFormat, true)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    setChronometerCountDown(R.id.chr_pre_collapsed_countdown, true)
                }
                setTextViewText(R.id.tv_pre_collapsed_time, "• $badgeText")
                setTextViewText(R.id.tv_pre_title, title)
                setTextViewText(R.id.tv_pre_subtitle, body)
                setProgressBar(R.id.pb_pre_collapsed_remaining, 1000, remainingProgressInt, false)
                setTextViewText(R.id.btn_pre_compact_fullscreen, compactFullScreenLabel)
                setOnClickPendingIntent(R.id.btn_pre_compact_fullscreen, openPending)
            }

            expandedViews = RemoteViews(context.packageName, R.layout.notification_pre_prayer_expanded).apply {
                setInt(R.id.notif_pre_root, "setBackgroundResource", sanctuaryBgRes)
                setTextViewText(R.id.tv_pre_invocation, preInvocation)
                setTextViewText(R.id.tv_pre_title, title)
                setChronometer(R.id.chr_pre_expanded_countdown, countdownBase, countdownFormat, true)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    setChronometerCountDown(R.id.chr_pre_expanded_countdown, true)
                }
                setTextViewText(R.id.tv_pre_cue_primary, preCueLine)
                setTextViewText(R.id.tv_pre_body, body)
                setTextViewText(R.id.tv_pre_time_badge, badgeText)
                setTextViewText(R.id.tv_pre_progress_label, progressBarLabel)
                setTextViewText(R.id.tv_pre_progress_percent, progressPercentLabel)
                setProgressBar(R.id.pb_pre_expanded_remaining, 1000, remainingProgressInt, false)
                setTextViewText(R.id.btn_notif_open_alert, prePrimaryBtnLabel)
                setTextViewText(R.id.btn_notif_stop_audio, preDismissLabel)
                setOnClickPendingIntent(R.id.btn_notif_open_alert, openPending)
                setOnClickPendingIntent(R.id.btn_notif_stop_audio, stopPending)
            }
        } else {
            val elapsedMs = if (prayerEpochMillis in 1..nowMs) {
                (nowMs - prayerEpochMillis).coerceAtMost(6 * 3_600_000L)
            } else {
                0L
            }
            val elapsedBase = SystemClock.elapsedRealtime() - elapsedMs
            val elapsedFormat = when (language) {
                AppLanguage.AR -> "منذ %s"
                AppLanguage.EN -> "%s ago"
                AppLanguage.FR -> "Il y a %s"
            }
            val adhanEyebrow = when (language) {
                AppLanguage.AR -> "محرابي • $badgeText"
                AppLanguage.EN -> "Mihrabi • $badgeText"
                AppLanguage.FR -> "Mihrabi • $badgeText"
            }
            val invocationText = when (language) {
                AppLanguage.AR -> "اللّٰهُ أَكْبَر • اللّٰهُ أَكْبَر"
                AppLanguage.EN -> "Allahu Akbar • Allahu Akbar"
                AppLanguage.FR -> "Allahu Akbar • Allahu Akbar"
            }
            val adhanCallLine = if (prayerType == PrayerType.FAJR) {
                when (language) {
                    AppLanguage.AR -> "الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ • حَيَّ عَلَى الصَّلَاةِ"
                    AppLanguage.EN -> "Prayer is better than sleep • Come to Prayer"
                    AppLanguage.FR -> "La prière vaut mieux que le sommeil"
                }
            } else {
                when (language) {
                    AppLanguage.AR -> "حَيَّ عَلَى الصَّلَاةِ • حَيَّ عَلَى الْفَلَاحِ"
                    AppLanguage.EN -> "Come to Prayer • Come to Success"
                    AppLanguage.FR -> "Venez à la prière • Venez à la réussite"
                }
            }
            val primaryBtnLabel = openAlertActionLabel?.takeIf { it.isNotBlank() } ?: when (language) {
                AppLanguage.AR -> "فتح بملء الشاشة"
                AppLanguage.EN -> "Open Full Screen"
                AppLanguage.FR -> "Ouvrir plein écran"
            }

            collapsedViews = RemoteViews(context.packageName, R.layout.notification_prayer_collapsed).apply {
                setInt(R.id.notif_root, "setBackgroundResource", sanctuaryBgRes)
                setTextViewText(R.id.tv_notif_eyebrow, adhanEyebrow)
                setChronometer(R.id.chr_adhan_collapsed_elapsed, elapsedBase, "• $elapsedFormat", true)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    setChronometerCountDown(R.id.chr_adhan_collapsed_elapsed, false)
                }
                setTextViewText(R.id.tv_notif_title, title)
                setTextViewText(R.id.tv_notif_body, body)
                setTextViewText(R.id.btn_notif_compact_fullscreen, compactFullScreenLabel)
                setOnClickPendingIntent(R.id.btn_notif_compact_fullscreen, openPending)
            }

            expandedViews = RemoteViews(context.packageName, R.layout.notification_prayer_expanded).apply {
                setInt(R.id.notif_root, "setBackgroundResource", sanctuaryBgRes)
                setTextViewText(R.id.tv_notif_invocation, invocationText)
                setTextViewText(R.id.tv_notif_title, title)
                setTextViewText(R.id.tv_notif_call_line, adhanCallLine)
                setTextViewText(R.id.tv_notif_body, body)
                setTextViewText(R.id.tv_notif_time_badge, badgeText)
                setChronometer(R.id.chr_adhan_expanded_elapsed, elapsedBase, elapsedFormat, true)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                    setChronometerCountDown(R.id.chr_adhan_expanded_elapsed, false)
                }
                setTextViewText(R.id.btn_notif_open_alert, primaryBtnLabel)
                setTextViewText(R.id.btn_notif_stop_audio, stopActionLabel)
                setViewVisibility(R.id.btn_notif_open_alert, View.VISIBLE)
                setViewVisibility(R.id.btn_notif_stop_audio, View.VISIBLE)
                setOnClickPendingIntent(R.id.btn_notif_open_alert, openPending)
                setOnClickPendingIntent(R.id.btn_notif_stop_audio, stopPending)
            }
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.drawable.ic_notif_mosque)
            .setColor(notifAccentColor)
            .setContentTitle(title)
            .setContentText(body)
            .setCustomContentView(collapsedViews)
            .setCustomBigContentView(expandedViews)
            .setCustomHeadsUpContentView(expandedViews)
            .setPriority(if (isPreAlert) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_MAX)
            .setCategory(if (isPreAlert) NotificationCompat.CATEGORY_REMINDER else NotificationCompat.CATEGORY_ALARM)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(openPending)

        if (isPreAlert && preAlertRemainingMs > 0L) {
            builder.setWhen(nowMs + preAlertRemainingMs)
            builder.setUsesChronometer(true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                builder.setChronometerCountDown(true)
            }
            // Automatically clear the pre-prayer reminder when the exact Adhan starts (00:00)
            builder.setTimeoutAfter(preAlertRemainingMs)
            val dismissIntent = Intent(context, AdhanReminderReceiver::class.java).apply {
                action = AdhanReminderReceiver.ACTION_DISMISS_PRE_ALERT_BAR
                putExtra(AdhanReminderReceiver.EXTRA_ID, notifId)
            }
            val dismissPending = PendingIntent.getBroadcast(
                context,
                notifId + 9500,
                dismissIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            builder.setDeleteIntent(dismissPending)
        } else if (!isPreAlert) {
            builder.setWhen(if (prayerEpochMillis > 0L) prayerEpochMillis else nowMs)
            builder.setUsesChronometer(true)
        }

        if (silentUpdate) {
            builder.setOnlyAlertOnce(true)
            builder.setSilent(true)
        } else if (useFullScreenIntent && fullScreenAlertIntent != null) {
            builder.setFullScreenIntent(openPending, true)
        }

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O && !silentUpdate) {
            val soundUri = if (isPreAlert) {
                rawSoundUri(context, R.raw.prayer_soft_tone)
            } else {
                soundUriForMode(context, soundMode)
            }
            if (soundUri != null) {
                builder.setSound(soundUri)
                builder.setVibrate(longArrayOf(0, 300, 180, 350))
            } else {
                builder.setSilent(true)
            }
        }

        return try {
            NotificationManagerCompat.from(context).notify(notifId, builder.build())
            if (isPreAlert) {
                val effectiveTargetEpoch = if (prayerEpochMillis > nowMs) prayerEpochMillis else nowMs + preAlertRemainingMs
                if (preAlertRemainingMs > 62_000L) {
                    schedulePreAlertBarRefresh(
                        context = context,
                        notifId = notifId,
                        triggerAtMillis = nowMs + 60_000L,
                        title = title,
                        body = body,
                        soundMode = soundMode,
                        stopActionLabel = stopActionLabel,
                        prayerType = prayerType,
                        formattedTime = formattedTime,
                        cityName = cityNameForRefresh,
                        muezzinName = muezzinName,
                        preAlertMinutes = preAlertMinutes,
                        prayerEpochMillis = effectiveTargetEpoch,
                        language = language,
                        isPreview = isPreviewForRefresh
                    )
                } else {
                    cancelPreAlertBarRefresh(context, notifId)
                }
            }
            if (!silentUpdate && alsoPlayDirectAudio && soundMode != AdhanSoundMode.SILENT) {
                AdhanAudioPlayer.playAlertSound(
                    context = context,
                    mode = if (isPreAlert) AdhanSoundMode.SOFT_TONE else soundMode,
                    muezzinName = muezzinName,
                    preferVoiceStream = !isPreAlert && preferVoiceStream
                )
            }
            true
        } catch (_: SecurityException) {
            false
        }
    }

    /**
     * Schedules TWO distinct local notifications per enabled prayer across today and tomorrow:
     * 1) Exact Prayer Entry Notification + Audio Alert at entry.epochMillis
     * 2) Optional Separate Pre-Prayer Reminder at entry.epochMillis - preAlertMinutes
     */
    fun scheduleUpcomingReminders(
        context: Context,
        todaySchedule: DailyPrayerSchedule,
        tomorrowSchedule: DailyPrayerSchedule,
        enabledPrayers: Set<String>,
        preAlertMinutes: Int,
        muezzinName: String,
        soundMode: AdhanSoundMode,
        silentMode: Boolean,
        cityName: String,
        language: AppLanguage
    ) {
        ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = System.currentTimeMillis()
        val effectiveMode = if (silentMode) AdhanSoundMode.SILENT else soundMode
        val clampedPre = preAlertMinutes.coerceIn(0, 45)
        val stopLabel = when (language) {
            AppLanguage.AR -> "إيقاف التنبيه"
            AppLanguage.EN -> "Dismiss"
            AppLanguage.FR -> "Arrêter"
        }

        val schedules = listOf(todaySchedule, tomorrowSchedule)
        schedules.forEachIndexed { dayOffset, schedule ->
            schedule.entries.forEachIndexed { idx, entry ->
                val prayerLabel = when (language) {
                    AppLanguage.AR -> entry.type.nameAr
                    AppLanguage.EN -> entry.type.nameEn
                    AppLanguage.FR -> entry.type.nameFr
                }
                val isEnabled = entry.type.key in enabledPrayers

                // 1. Main Prayer Entry Alarm (fires right when prayer time begins)
                val entryReqCode = 4100 + dayOffset * 10 + idx
                val entryTitle = when (language) {
                    AppLanguage.AR -> "حان الآن موعد صلاة $prayerLabel"
                    AppLanguage.EN -> "Time for $prayerLabel Prayer"
                    AppLanguage.FR -> "C'est l'heure de la prière $prayerLabel"
                }
                val entryBody = when (effectiveMode) {
                    AdhanSoundMode.SILENT -> when (language) {
                        AppLanguage.AR -> "${entry.formatted24h()} • $cityName • تنبيه صامت"
                        AppLanguage.EN -> "${entry.formatted24h()} • $cityName • Silent alert"
                        AppLanguage.FR -> "${entry.formatted24h()} • $cityName • Mode silencieux"
                    }
                    else -> when (language) {
                        AppLanguage.AR -> "${entry.formatted24h()} • $cityName • $muezzinName"
                        AppLanguage.EN -> "${entry.formatted24h()} • $cityName • $muezzinName"
                        AppLanguage.FR -> "${entry.formatted24h()} • $cityName • $muezzinName"
                    }
                }
                val entryIntent = Intent(context, AdhanReminderReceiver::class.java).apply {
                    action = AdhanReminderReceiver.ACTION_PRAYER_ALERT
                    putExtra(AdhanReminderReceiver.EXTRA_ID, entryReqCode)
                    putExtra(AdhanReminderReceiver.EXTRA_TITLE, entryTitle)
                    putExtra(AdhanReminderReceiver.EXTRA_BODY, entryBody)
                    putExtra(AdhanReminderReceiver.EXTRA_IS_PRE_ALERT, false)
                    putExtra(AdhanReminderReceiver.EXTRA_SOUND_MODE, effectiveMode.key)
                    putExtra(AdhanReminderReceiver.EXTRA_STOP_LABEL, stopLabel)
                    putExtra(AdhanReminderReceiver.EXTRA_PRAYER_TYPE_KEY, entry.type.key)
                    putExtra(AdhanReminderReceiver.EXTRA_FORMATTED_TIME, entry.formatted24h())
                    putExtra(AdhanReminderReceiver.EXTRA_CITY_NAME, cityName)
                    putExtra(AdhanReminderReceiver.EXTRA_MUEZZIN_NAME, muezzinName)
                    putExtra(AdhanReminderReceiver.EXTRA_PRE_ALERT_MINUTES, clampedPre)
                    putExtra(AdhanReminderReceiver.EXTRA_PRAYER_EPOCH_MILLIS, entry.epochMillis)
                    putExtra(AdhanReminderReceiver.EXTRA_LANGUAGE_CODE, language.code)
                    putExtra(AdhanReminderReceiver.EXTRA_IS_PREVIEW, false)
                }
                val entryPending = PendingIntent.getBroadcast(
                    context,
                    entryReqCode,
                    entryIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                if (isEnabled && entry.epochMillis > now) {
                    scheduleAlarmCompat(context, alarmManager, entry.epochMillis, entryPending, useAlarmClock = true)
                } else {
                    alarmManager.cancel(entryPending)
                }

                // 2. Separate Pre-Alert Alarm (optional reminder before prayer enters)
                val preReqCode = 4200 + dayOffset * 10 + idx
                val preTriggerAt = entry.epochMillis - clampedPre * 60_000L
                val preTitle = when (language) {
                    AppLanguage.AR -> "اقترب موعد صلاة $prayerLabel"
                    AppLanguage.EN -> "$prayerLabel Prayer Soon"
                    AppLanguage.FR -> "Prière $prayerLabel bientôt"
                }
                val preBody = when (language) {
                    AppLanguage.AR -> "$cityName • موعد أذان $prayerLabel الساعة ${entry.formatted24h()}"
                    AppLanguage.EN -> "$cityName • $prayerLabel Adhan at ${entry.formatted24h()}"
                    AppLanguage.FR -> "$cityName • Adhan de $prayerLabel à ${entry.formatted24h()}"
                }
                val preStopLabel = when (language) {
                    AppLanguage.AR -> "حسناً • تم"
                    AppLanguage.EN -> "Got it"
                    AppLanguage.FR -> "Compris"
                }
                val preIntent = Intent(context, AdhanReminderReceiver::class.java).apply {
                    action = AdhanReminderReceiver.ACTION_PRAYER_ALERT
                    putExtra(AdhanReminderReceiver.EXTRA_ID, preReqCode)
                    putExtra(AdhanReminderReceiver.EXTRA_TITLE, preTitle)
                    putExtra(AdhanReminderReceiver.EXTRA_BODY, preBody)
                    putExtra(AdhanReminderReceiver.EXTRA_IS_PRE_ALERT, true)
                    putExtra(AdhanReminderReceiver.EXTRA_SOUND_MODE, effectiveMode.key)
                    putExtra(AdhanReminderReceiver.EXTRA_STOP_LABEL, preStopLabel)
                    putExtra(AdhanReminderReceiver.EXTRA_PRAYER_TYPE_KEY, entry.type.key)
                    putExtra(AdhanReminderReceiver.EXTRA_FORMATTED_TIME, entry.formatted24h())
                    putExtra(AdhanReminderReceiver.EXTRA_CITY_NAME, cityName)
                    putExtra(AdhanReminderReceiver.EXTRA_MUEZZIN_NAME, muezzinName)
                    putExtra(AdhanReminderReceiver.EXTRA_PRE_ALERT_MINUTES, clampedPre)
                    putExtra(AdhanReminderReceiver.EXTRA_PRAYER_EPOCH_MILLIS, entry.epochMillis)
                    putExtra(AdhanReminderReceiver.EXTRA_LANGUAGE_CODE, language.code)
                    putExtra(AdhanReminderReceiver.EXTRA_IS_PREVIEW, false)
                }
                val prePending = PendingIntent.getBroadcast(
                    context,
                    preReqCode,
                    preIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                if (isEnabled && clampedPre > 0 && preTriggerAt > now) {
                    scheduleAlarmCompat(context, alarmManager, preTriggerAt, prePending, useAlarmClock = false)
                } else {
                    alarmManager.cancel(prePending)
                }
            }
        }
    }

    suspend fun rescheduleFromStoredSettings(context: Context) {
        val prefs = PreferencesRepository(context)
        val s = prefs.settingsFlow.first()
        val tz = TimeZone.getTimeZone(s.timeZoneId)
        val todayCal = Calendar.getInstance(tz)
        val tomorrowCal = Calendar.getInstance(tz).apply { add(Calendar.DAY_OF_YEAR, 1) }

        val today = PrayerTimeCalculator.calculateForDate(
            year = todayCal.get(Calendar.YEAR),
            month1To12 = todayCal.get(Calendar.MONTH) + 1,
            day = todayCal.get(Calendar.DAY_OF_MONTH),
            latitude = s.latitude,
            longitude = s.longitude,
            timeZoneId = s.timeZoneId,
            method = s.calcMethod,
            asrMethod = s.asrMethod,
            offsets = s.offsets
        )
        val tomorrow = PrayerTimeCalculator.calculateForDate(
            year = tomorrowCal.get(Calendar.YEAR),
            month1To12 = tomorrowCal.get(Calendar.MONTH) + 1,
            day = tomorrowCal.get(Calendar.DAY_OF_MONTH),
            latitude = s.latitude,
            longitude = s.longitude,
            timeZoneId = s.timeZoneId,
            method = s.calcMethod,
            asrMethod = s.asrMethod,
            offsets = s.offsets
        )
        scheduleUpcomingReminders(
            context = context,
            todaySchedule = today,
            tomorrowSchedule = tomorrow,
            enabledPrayers = s.enabledAdhanPrayers,
            preAlertMinutes = s.preAlertMinutes,
            muezzinName = s.muezzinName,
            soundMode = s.adhanSoundMode,
            silentMode = s.silentPrayerMode,
            cityName = if (s.language == AppLanguage.AR) s.cityNameAr else s.cityNameEn,
            language = s.language
        )
    }

    fun sendTestPrayerNotification(
        context: Context,
        prayerType: PrayerType,
        formattedTime: String,
        cityName: String,
        muezzinName: String,
        soundMode: AdhanSoundMode,
        silentMode: Boolean,
        language: AppLanguage,
        isPreAlert: Boolean = false,
        preAlertMinutes: Int = 10,
        accentPalette: AccentPalette = AccentPalette.EMERALD,
        useFullScreenIntent: Boolean = false
    ): Boolean {
        val effectiveMode = if (silentMode) AdhanSoundMode.SILENT else soundMode
        val effectivePreMins = preAlertMinutes.takeIf { it > 0 } ?: 10
        val prayerLabel = when (language) {
            AppLanguage.AR -> prayerType.nameAr
            AppLanguage.EN -> prayerType.nameEn
            AppLanguage.FR -> prayerType.nameFr
        }
        val title = if (isPreAlert) {
            when (language) {
                AppLanguage.AR -> "اقترب موعد صلاة $prayerLabel"
                AppLanguage.EN -> "$prayerLabel Prayer Soon"
                AppLanguage.FR -> "Prière $prayerLabel bientôt"
            }
        } else {
            when (language) {
                AppLanguage.AR -> "حان الآن موعد صلاة $prayerLabel"
                AppLanguage.EN -> "Time for $prayerLabel Prayer"
                AppLanguage.FR -> "C'est l'heure de la prière $prayerLabel"
            }
        }
        val body = if (isPreAlert) {
            when (language) {
                AppLanguage.AR -> "$cityName • موعد أذان $prayerLabel الساعة $formattedTime"
                AppLanguage.EN -> "$cityName • $prayerLabel Adhan at $formattedTime"
                AppLanguage.FR -> "$cityName • Adhan de $prayerLabel à $formattedTime"
            }
        } else {
            when (language) {
                AppLanguage.AR -> "$formattedTime • $cityName • $muezzinName"
                AppLanguage.EN -> "$formattedTime • $cityName • $muezzinName"
                AppLanguage.FR -> "$formattedTime • $cityName • $muezzinName"
            }
        }
        val stopLabel = if (isPreAlert) {
            when (language) {
                AppLanguage.AR -> "حسناً • تم"
                AppLanguage.EN -> "Got it"
                AppLanguage.FR -> "Compris"
            }
        } else {
            when (language) {
                AppLanguage.AR -> "إيقاف الصوت"
                AppLanguage.EN -> "Stop Sound"
                AppLanguage.FR -> "Arrêter le son"
            }
        }
        val notifId = if (isPreAlert) 4995 else 4999
        val targetEpochMs = if (isPreAlert) {
            System.currentTimeMillis() + effectivePreMins * 60_000L
        } else {
            System.currentTimeMillis()
        }
        val fullScreenIntent = PrayerAlertActivity.createIntent(
            context = context,
            prayerType = prayerType,
            formattedTime = formattedTime,
            cityName = cityName,
            muezzinName = muezzinName,
            soundMode = effectiveMode,
            isPreAlert = isPreAlert,
            preAlertMinutes = if (isPreAlert) effectivePreMins else 0,
            language = language,
            notifId = notifId,
            isPreviewLaunch = true,
            prayerEpochMillis = targetEpochMs
        )
        val openLabel = when (language) {
            AppLanguage.AR -> "فتح بملء الشاشة"
            AppLanguage.EN -> "Open Full Screen"
            AppLanguage.FR -> "Ouvrir plein écran"
        }
        return postPrayerNotification(
            context = context,
            notifId = notifId,
            title = title,
            body = body,
            soundMode = effectiveMode,
            isPreAlert = isPreAlert,
            stopActionLabel = stopLabel,
            alsoPlayDirectAudio = true,
            muezzinName = muezzinName,
            preferVoiceStream = !isPreAlert && effectiveMode == AdhanSoundMode.ADHAN_CHIME,
            fullScreenAlertIntent = fullScreenIntent,
            useFullScreenIntent = useFullScreenIntent,
            openAlertActionLabel = openLabel,
            formattedTime = formattedTime,
            preAlertMinutes = effectivePreMins,
            prayerEpochMillis = targetEpochMs,
            prayerType = prayerType,
            accentPalette = accentPalette,
            language = language,
            cityNameForRefresh = cityName,
            isPreviewForRefresh = true
        )
    }

    /**
     * Schedules a real background AlarmManager Adhan or Pre-Prayer alert a few seconds from now so the user
     * can close Mihrab or lock their phone and watch the notification + full-screen alert appear.
     */
    fun scheduleDelayedBackgroundAlertTest(
        context: Context,
        delaySeconds: Int,
        prayerType: PrayerType,
        formattedTime: String,
        cityName: String,
        muezzinName: String,
        soundMode: AdhanSoundMode,
        silentMode: Boolean,
        language: AppLanguage,
        isPreAlert: Boolean = false,
        preAlertMinutes: Int = 10
    ) {
        ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val effectiveMode = if (silentMode) AdhanSoundMode.SILENT else soundMode
        val effectivePreMins = preAlertMinutes.takeIf { it > 0 } ?: 10
        val prayerLabel = when (language) {
            AppLanguage.AR -> prayerType.nameAr
            AppLanguage.EN -> prayerType.nameEn
            AppLanguage.FR -> prayerType.nameFr
        }
        val title = if (isPreAlert) {
            when (language) {
                AppLanguage.AR -> "اقترب موعد صلاة $prayerLabel"
                AppLanguage.EN -> "$prayerLabel Prayer Soon"
                AppLanguage.FR -> "Prière $prayerLabel bientôt"
            }
        } else {
            when (language) {
                AppLanguage.AR -> "حان الآن موعد صلاة $prayerLabel"
                AppLanguage.EN -> "Time for $prayerLabel Prayer"
                AppLanguage.FR -> "C'est l'heure de la prière $prayerLabel"
            }
        }
        val body = if (isPreAlert) {
            when (language) {
                AppLanguage.AR -> "$cityName • موعد أذان $prayerLabel الساعة $formattedTime"
                AppLanguage.EN -> "$cityName • $prayerLabel Adhan at $formattedTime"
                AppLanguage.FR -> "$cityName • Adhan de $prayerLabel à $formattedTime"
            }
        } else {
            "$formattedTime • $cityName • $muezzinName"
        }
        val stopLabel = if (isPreAlert) {
            when (language) {
                AppLanguage.AR -> "حسناً • تم"
                AppLanguage.EN -> "Got it"
                AppLanguage.FR -> "Compris"
            }
        } else {
            when (language) {
                AppLanguage.AR -> "إيقاف الأذان"
                AppLanguage.EN -> "Stop Adhan"
                AppLanguage.FR -> "Arrêter"
            }
        }
        val reqCode = if (isPreAlert) 4994 else 4997
        val triggerAt = System.currentTimeMillis() + delaySeconds.coerceIn(3, 60) * 1_000L
        val targetEpochMs = if (isPreAlert) triggerAt + effectivePreMins * 60_000L else triggerAt
        val intent = Intent(context, AdhanReminderReceiver::class.java).apply {
            action = AdhanReminderReceiver.ACTION_PRAYER_ALERT
            putExtra(AdhanReminderReceiver.EXTRA_ID, reqCode)
            putExtra(AdhanReminderReceiver.EXTRA_TITLE, title)
            putExtra(AdhanReminderReceiver.EXTRA_BODY, body)
            putExtra(AdhanReminderReceiver.EXTRA_IS_PRE_ALERT, isPreAlert)
            putExtra(AdhanReminderReceiver.EXTRA_SOUND_MODE, effectiveMode.key)
            putExtra(AdhanReminderReceiver.EXTRA_STOP_LABEL, stopLabel)
            putExtra(AdhanReminderReceiver.EXTRA_PRAYER_TYPE_KEY, prayerType.key)
            putExtra(AdhanReminderReceiver.EXTRA_FORMATTED_TIME, formattedTime)
            putExtra(AdhanReminderReceiver.EXTRA_CITY_NAME, cityName)
            putExtra(AdhanReminderReceiver.EXTRA_MUEZZIN_NAME, muezzinName)
            putExtra(AdhanReminderReceiver.EXTRA_PRE_ALERT_MINUTES, if (isPreAlert) effectivePreMins else 0)
            putExtra(AdhanReminderReceiver.EXTRA_PRAYER_EPOCH_MILLIS, targetEpochMs)
            putExtra(AdhanReminderReceiver.EXTRA_LANGUAGE_CODE, language.code)
            putExtra(AdhanReminderReceiver.EXTRA_IS_PREVIEW, true)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        scheduleAlarmCompat(context, alarmManager, triggerAt, pending, useAlarmClock = true)
    }

    /**
     * Schedules a real follow-up snooze alert from PrayerAlertActivity (e.g. 5 minutes later).
     */
    fun scheduleSnoozeAlert(
        context: Context,
        delayMinutes: Int,
        prayerType: PrayerType,
        formattedTime: String,
        cityName: String,
        muezzinName: String,
        soundMode: AdhanSoundMode,
        language: AppLanguage
    ) {
        ensureChannels(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val prayerLabel = when (language) {
            AppLanguage.AR -> prayerType.nameAr
            AppLanguage.EN -> prayerType.nameEn
            AppLanguage.FR -> prayerType.nameFr
        }
        val title = when (language) {
            AppLanguage.AR -> "تذكير بصلاة $prayerLabel"
            AppLanguage.EN -> "$prayerLabel Prayer Reminder"
            AppLanguage.FR -> "Rappel : Prière $prayerLabel"
        }
        val body = "$formattedTime • $cityName • $muezzinName"
        val stopLabel = when (language) {
            AppLanguage.AR -> "إيقاف الأذان"
            AppLanguage.EN -> "Stop Adhan"
            AppLanguage.FR -> "Arrêter"
        }
        val reqCode = 4996
        val intent = Intent(context, AdhanReminderReceiver::class.java).apply {
            action = AdhanReminderReceiver.ACTION_PRAYER_ALERT
            putExtra(AdhanReminderReceiver.EXTRA_ID, reqCode)
            putExtra(AdhanReminderReceiver.EXTRA_TITLE, title)
            putExtra(AdhanReminderReceiver.EXTRA_BODY, body)
            putExtra(AdhanReminderReceiver.EXTRA_IS_PRE_ALERT, false)
            putExtra(AdhanReminderReceiver.EXTRA_SOUND_MODE, soundMode.key)
            putExtra(AdhanReminderReceiver.EXTRA_STOP_LABEL, stopLabel)
            putExtra(AdhanReminderReceiver.EXTRA_PRAYER_TYPE_KEY, prayerType.key)
            putExtra(AdhanReminderReceiver.EXTRA_FORMATTED_TIME, formattedTime)
            putExtra(AdhanReminderReceiver.EXTRA_CITY_NAME, cityName)
            putExtra(AdhanReminderReceiver.EXTRA_MUEZZIN_NAME, muezzinName)
            putExtra(AdhanReminderReceiver.EXTRA_PRE_ALERT_MINUTES, 0)
            putExtra(AdhanReminderReceiver.EXTRA_LANGUAGE_CODE, language.code)
            putExtra(AdhanReminderReceiver.EXTRA_IS_PREVIEW, false)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val triggerAt = System.currentTimeMillis() + delayMinutes.coerceIn(1, 30) * 60_000L
        scheduleAlarmCompat(context, alarmManager, triggerAt, pending, useAlarmClock = true)
    }

    private fun scheduleAlarmCompat(
        context: Context,
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent,
        useAlarmClock: Boolean = false
    ) {
        try {
            val canUseExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            if (canUseExact) {
                if (useAlarmClock) {
                    val showIntent = Intent(context, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    }
                    val showPending = PendingIntent.getActivity(
                        context,
                        4899,
                        showIntent,
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                    alarmManager.setAlarmClock(
                        AlarmManager.AlarmClockInfo(triggerAtMillis, showPending),
                        pendingIntent
                    )
                } else {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
                }
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    private fun schedulePreAlertBarRefresh(
        context: Context,
        notifId: Int,
        triggerAtMillis: Long,
        title: String,
        body: String,
        soundMode: AdhanSoundMode,
        stopActionLabel: String,
        prayerType: PrayerType,
        formattedTime: String,
        cityName: String,
        muezzinName: String,
        preAlertMinutes: Int,
        prayerEpochMillis: Long,
        language: AppLanguage,
        isPreview: Boolean
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AdhanReminderReceiver::class.java).apply {
            action = AdhanReminderReceiver.ACTION_REFRESH_PRE_ALERT_BAR
            putExtra(AdhanReminderReceiver.EXTRA_ID, notifId)
            putExtra(AdhanReminderReceiver.EXTRA_TITLE, title)
            putExtra(AdhanReminderReceiver.EXTRA_BODY, body)
            putExtra(AdhanReminderReceiver.EXTRA_IS_PRE_ALERT, true)
            putExtra(AdhanReminderReceiver.EXTRA_SOUND_MODE, soundMode.key)
            putExtra(AdhanReminderReceiver.EXTRA_STOP_LABEL, stopActionLabel)
            putExtra(AdhanReminderReceiver.EXTRA_PRAYER_TYPE_KEY, prayerType.key)
            putExtra(AdhanReminderReceiver.EXTRA_FORMATTED_TIME, formattedTime)
            putExtra(AdhanReminderReceiver.EXTRA_CITY_NAME, cityName)
            putExtra(AdhanReminderReceiver.EXTRA_MUEZZIN_NAME, muezzinName)
            putExtra(AdhanReminderReceiver.EXTRA_PRE_ALERT_MINUTES, preAlertMinutes)
            putExtra(AdhanReminderReceiver.EXTRA_PRAYER_EPOCH_MILLIS, prayerEpochMillis)
            putExtra(AdhanReminderReceiver.EXTRA_LANGUAGE_CODE, language.code)
            putExtra(AdhanReminderReceiver.EXTRA_IS_PREVIEW, isPreview)
        }
        val reqCode = REQ_REFRESH_PRE_ALERT_BASE + (notifId and 0x3FF)
        val pending = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        runCatching {
            alarmManager.set(AlarmManager.RTC, triggerAtMillis, pending)
        }
    }

    fun cancelPreAlertBarRefresh(context: Context, notifId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, AdhanReminderReceiver::class.java).apply {
            action = AdhanReminderReceiver.ACTION_REFRESH_PRE_ALERT_BAR
        }
        val reqCode = REQ_REFRESH_PRE_ALERT_BASE + (notifId and 0x3FF)
        val pending = PendingIntent.getBroadcast(
            context,
            reqCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        runCatching { alarmManager.cancel(pending) }
    }

    /**
     * Posts or silently refreshes Mihrab's persistent Next-Prayer Remaining Time Bar
     * in the Android notification shade (with live Chronometer + golden visual ProgressBar).
     */
    fun updateOngoingCountdownBar(
        context: Context,
        yesterdaySchedule: DailyPrayerSchedule,
        todaySchedule: DailyPrayerSchedule,
        tomorrowSchedule: DailyPrayerSchedule,
        cityName: String,
        accentPalette: AccentPalette,
        language: AppLanguage,
        enabled: Boolean
    ) {
        if (!enabled) {
            cancelOngoingCountdownBar(context)
            return
        }
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val nowMs = System.currentTimeMillis()
        val nextPrayer = PrayerTimeCalculator.findNextPrayer(
            nowMillis = nowMs,
            todaySchedule = todaySchedule,
            tomorrowSchedule = tomorrowSchedule,
            yesterdaySchedule = yesterdaySchedule
        )
        val nextName = when (language) {
            AppLanguage.AR -> nextPrayer.prayer.type.nameAr
            AppLanguage.EN -> nextPrayer.prayer.type.nameEn
            AppLanguage.FR -> nextPrayer.prayer.type.nameFr
        }
        val prevName = when (language) {
            AppLanguage.AR -> nextPrayer.previousPrayer.type.nameAr
            AppLanguage.EN -> nextPrayer.previousPrayer.type.nameEn
            AppLanguage.FR -> nextPrayer.previousPrayer.type.nameFr
        }
        val remainingMs = nextPrayer.remainingMillis.coerceAtLeast(1_000L)
        val countdownBase = SystemClock.elapsedRealtime() + remainingMs
        val countdownFormat = when (language) {
            AppLanguage.AR -> "متبقي %s"
            AppLanguage.EN -> "In %s"
            AppLanguage.FR -> "Dans %s"
        }
        val elapsedProgressInt = (nextPrayer.elapsedFraction * 1000f).toInt().coerceIn(0, 1000)
        val remainingPercent = (nextPrayer.remainingFraction * 100f).toInt().coerceIn(0, 100)

        val collapsedTitle = when (language) {
            AppLanguage.AR -> "الصلاة القادمة: $nextName • ${nextPrayer.prayer.formatted24h()}"
            AppLanguage.EN -> "Next: $nextName • ${nextPrayer.prayer.formatted24h()}"
            AppLanguage.FR -> "Prochaine : $nextName • ${nextPrayer.prayer.formatted24h()}"
        }
        val expandedEyebrow = when (language) {
            AppLanguage.AR -> "محرابي • $cityName"
            AppLanguage.EN -> "Mihrabi • $cityName"
            AppLanguage.FR -> "Mihrabi • $cityName"
        }
        val expandedTitle = when (language) {
            AppLanguage.AR -> "الصلاة القادمة: $nextName (${nextPrayer.prayer.formatted24h()})"
            AppLanguage.EN -> "Next Prayer: $nextName (${nextPrayer.prayer.formatted24h()})"
            AppLanguage.FR -> "Prochaine Prière : $nextName (${nextPrayer.prayer.formatted24h()})"
        }
        val prevLabel = "$prevName ${nextPrayer.previousPrayer.formatted24h()}"
        val nextLabel = "$nextName ${nextPrayer.prayer.formatted24h()}"
        val percentShort = when (language) {
            AppLanguage.AR -> "متبقي $remainingPercent%"
            AppLanguage.EN -> "$remainingPercent% left"
            AppLanguage.FR -> "$remainingPercent% restant"
        }
        val percentLong = when (language) {
            AppLanguage.AR -> "الوقت المتبقي $remainingPercent%"
            AppLanguage.EN -> "Remaining $remainingPercent%"
            AppLanguage.FR -> "Restant $remainingPercent%"
        }
        val captionText = when (language) {
            AppLanguage.AR -> "شريط الوقت المتبقي • يتحدث تلقائياً عند دخول كل صلاة"
            AppLanguage.EN -> "Remaining time bar • Updates automatically for each prayer"
            AppLanguage.FR -> "Barre du temps restant • Mise à jour automatique"
        }

        val sanctuaryBgRes = sanctuaryBackgroundResFor(accentPalette)
        val notifAccentColor = notificationColorFor(accentPalette)

        val openMainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openMainPending = PendingIntent.getActivity(
            context,
            NOTIF_ID_ONGOING_COUNTDOWN + 100,
            openMainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val collapsedViews = RemoteViews(context.packageName, R.layout.notification_ongoing_countdown_collapsed).apply {
            setInt(R.id.notif_ongoing_root, "setBackgroundResource", sanctuaryBgRes)
            setTextViewText(R.id.tv_ongoing_title, collapsedTitle)
            setChronometer(R.id.chr_ongoing_collapsed_countdown, countdownBase, countdownFormat, true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                setChronometerCountDown(R.id.chr_ongoing_collapsed_countdown, true)
            }
            setProgressBar(R.id.pb_ongoing_collapsed_remaining, 1000, elapsedProgressInt, false)
            setTextViewText(R.id.tv_ongoing_prev_label, prevLabel)
            setTextViewText(R.id.tv_ongoing_percent, percentShort)
            setTextViewText(R.id.tv_ongoing_next_label, nextLabel)
        }

        val expandedViews = RemoteViews(context.packageName, R.layout.notification_ongoing_countdown_expanded).apply {
            setInt(R.id.notif_ongoing_root, "setBackgroundResource", sanctuaryBgRes)
            setTextViewText(R.id.tv_ongoing_eyebrow, expandedEyebrow)
            setTextViewText(R.id.tv_ongoing_title, expandedTitle)
            setChronometer(R.id.chr_ongoing_expanded_countdown, countdownBase, countdownFormat, true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                setChronometerCountDown(R.id.chr_ongoing_expanded_countdown, true)
            }
            setTextViewText(R.id.tv_ongoing_prev_label, prevLabel)
            setTextViewText(R.id.tv_ongoing_percent, percentLong)
            setTextViewText(R.id.tv_ongoing_next_label, nextLabel)
            setProgressBar(R.id.pb_ongoing_expanded_remaining, 1000, elapsedProgressInt, false)
            setTextViewText(R.id.tv_ongoing_caption, captionText)
        }

        val builder = NotificationCompat.Builder(context, CHANNEL_ONGOING_COUNTDOWN)
            .setSmallIcon(R.drawable.ic_notif_mosque)
            .setColor(notifAccentColor)
            .setContentTitle(collapsedTitle)
            .setContentText("$prevLabel • $percentShort • $nextLabel")
            .setCustomContentView(collapsedViews)
            .setCustomBigContentView(expandedViews)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_STATUS)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setContentIntent(openMainPending)

        runCatching {
            NotificationManagerCompat.from(context).notify(NOTIF_ID_ONGOING_COUNTDOWN, builder.build())
        }

        // Schedule next lightweight silent bar refresh (every 5 minutes or right when next prayer enters)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val refreshIntent = Intent(context, AdhanReminderReceiver::class.java).apply {
            action = AdhanReminderReceiver.ACTION_REFRESH_ONGOING_BAR
        }
        val refreshPending = PendingIntent.getBroadcast(
            context,
            REQ_REFRESH_ONGOING_BAR,
            refreshIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val nextRefreshDelayMs = minOf(5 * 60_000L, remainingMs + 1_500L).coerceAtLeast(15_000L)
        runCatching {
            if (nextRefreshDelayMs <= remainingMs + 2_000L && remainingMs <= 5 * 60_000L) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, nowMs + nextRefreshDelayMs, refreshPending)
            } else {
                alarmManager.set(AlarmManager.RTC, nowMs + nextRefreshDelayMs, refreshPending)
            }
        }
    }

    fun cancelOngoingCountdownBar(context: Context) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(NOTIF_ID_ONGOING_COUNTDOWN)
        }
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val refreshIntent = Intent(context, AdhanReminderReceiver::class.java).apply {
            action = AdhanReminderReceiver.ACTION_REFRESH_ONGOING_BAR
        }
        val refreshPending = PendingIntent.getBroadcast(
            context,
            REQ_REFRESH_ONGOING_BAR,
            refreshIntent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        runCatching { alarmManager.cancel(refreshPending) }
    }

    suspend fun syncOngoingCountdownBarFromStoredSettings(context: Context) {
        val prefs = PreferencesRepository(context)
        val s = prefs.settingsFlow.first()
        if (!s.showOngoingCountdownBar) {
            cancelOngoingCountdownBar(context)
            return
        }
        val tz = TimeZone.getTimeZone(s.timeZoneId)
        val yesterdayCal = Calendar.getInstance(tz).apply { add(Calendar.DAY_OF_YEAR, -1) }
        val todayCal = Calendar.getInstance(tz)
        val tomorrowCal = Calendar.getInstance(tz).apply { add(Calendar.DAY_OF_YEAR, 1) }

        val yesterday = PrayerTimeCalculator.calculateForDate(
            year = yesterdayCal.get(Calendar.YEAR),
            month1To12 = yesterdayCal.get(Calendar.MONTH) + 1,
            day = yesterdayCal.get(Calendar.DAY_OF_MONTH),
            latitude = s.latitude,
            longitude = s.longitude,
            timeZoneId = s.timeZoneId,
            method = s.calcMethod,
            asrMethod = s.asrMethod,
            offsets = s.offsets
        )
        val today = PrayerTimeCalculator.calculateForDate(
            year = todayCal.get(Calendar.YEAR),
            month1To12 = todayCal.get(Calendar.MONTH) + 1,
            day = todayCal.get(Calendar.DAY_OF_MONTH),
            latitude = s.latitude,
            longitude = s.longitude,
            timeZoneId = s.timeZoneId,
            method = s.calcMethod,
            asrMethod = s.asrMethod,
            offsets = s.offsets
        )
        val tomorrow = PrayerTimeCalculator.calculateForDate(
            year = tomorrowCal.get(Calendar.YEAR),
            month1To12 = tomorrowCal.get(Calendar.MONTH) + 1,
            day = tomorrowCal.get(Calendar.DAY_OF_MONTH),
            latitude = s.latitude,
            longitude = s.longitude,
            timeZoneId = s.timeZoneId,
            method = s.calcMethod,
            asrMethod = s.asrMethod,
            offsets = s.offsets
        )
        updateOngoingCountdownBar(
            context = context,
            yesterdaySchedule = yesterday,
            todaySchedule = today,
            tomorrowSchedule = tomorrow,
            cityName = if (s.language == AppLanguage.AR) s.cityNameAr else s.cityNameEn,
            accentPalette = s.accentPalette,
            language = s.language,
            enabled = s.showOngoingCountdownBar
        )
    }
}
