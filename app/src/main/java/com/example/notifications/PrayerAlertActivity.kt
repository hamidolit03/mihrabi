package com.example.notifications

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Snooze
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.MainActivity
import com.example.data.local.AdhanSoundMode
import com.example.domain.PrayerType
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.ui.components.AnimatedAdhanWaveBars
import com.example.ui.components.IslamicRosetteStyle
import com.example.ui.components.OrnamentCorner
import com.example.ui.components.islamicCornerRosette
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AtmosphericSkyCanvas
import com.example.ui.theme.DayTimePeriod
import com.example.ui.theme.MihrabTheme
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.rememberAtmosphereForPeriod
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PrayerAlertPayload(
    val prayerType: PrayerType,
    val formattedTime: String,
    val cityName: String,
    val muezzinName: String,
    val soundMode: AdhanSoundMode,
    val isPreAlert: Boolean,
    val preAlertMinutes: Int,
    val language: AppLanguage,
    val notifId: Int,
    val isPreviewLaunch: Boolean,
    val prayerEpochMillis: Long = 0L
)

/**
 * Dedicated full-screen Adhan / Prayer Time Alert Activity that wakes the screen and displays
 * over the lock screen even when Mihrab is closed, triggered via Android's Full-Screen Intent
 * notification pipeline and exact AlarmManager scheduling.
 */
class PrayerAlertActivity : ComponentActivity() {

    private val payloadState = mutableStateOf<PrayerAlertPayload?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        configureLockScreenDisplay()

        val initialPayload = parsePayload(intent)
        payloadState.value = initialPayload
        startAlertAudioIfNeeded(initialPayload)

        setContent {
            val payload = payloadState.value ?: initialPayload
            val playbackState by AdhanAudioPlayer.playbackState.collectAsStateWithLifecycle()
            val layoutDir = if (payload.language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

            MihrabTheme(
                themeMode = ThemeMode.DARK,
                accentPalette = AccentPalette.EMERALD
            ) {
                CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
                    BackHandler {
                        stopAndFinish(payload.notifId)
                    }
                    FullScreenPrayerAlertContent(
                        payload = payload,
                        playbackState = playbackState,
                        onToggleAudio = {
                            val active = playbackState.isPlaying || playbackState.isBuffering
                            if (active) {
                                AdhanAudioPlayer.stop()
                            } else {
                                val effectiveMode = effectiveAudioModeFor(payload)
                                if (effectiveMode != AdhanSoundMode.SILENT) {
                                    AdhanAudioPlayer.playAlertSound(
                                        context = applicationContext,
                                        mode = effectiveMode,
                                        muezzinName = payload.muezzinName,
                                        preferVoiceStream = effectiveMode == AdhanSoundMode.ADHAN_CHIME
                                    )
                                }
                            }
                        },
                        onSnoozeFiveMin = {
                            AdhanAudioPlayer.stop()
                            cancelNotification(payload.notifId)
                            AdhanReminderScheduler.scheduleSnoozeAlert(
                                context = applicationContext,
                                delayMinutes = 5,
                                prayerType = payload.prayerType,
                                formattedTime = payload.formattedTime,
                                cityName = payload.cityName,
                                muezzinName = payload.muezzinName,
                                soundMode = payload.soundMode,
                                language = payload.language
                            )
                            finish()
                        },
                        onOpenApp = {
                            AdhanAudioPlayer.stop()
                            cancelNotification(payload.notifId)
                            dismissKeyguardAndOpenMain()
                        },
                        onDismissAlert = {
                            stopAndFinish(payload.notifId)
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val updated = parsePayload(intent)
        payloadState.value = updated
        startAlertAudioIfNeeded(updated)
    }

    override fun onDestroy() {
        if (isFinishing) {
            AdhanAudioPlayer.stop()
        }
        super.onDestroy()
    }

    @Suppress("DEPRECATION")
    private fun configureLockScreenDisplay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON
            )
        }
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
    }

    private fun effectiveAudioModeFor(payload: PrayerAlertPayload): AdhanSoundMode = when {
        payload.soundMode == AdhanSoundMode.SILENT -> AdhanSoundMode.SILENT
        payload.isPreAlert -> AdhanSoundMode.SOFT_TONE
        else -> payload.soundMode
    }

    private fun startAlertAudioIfNeeded(payload: PrayerAlertPayload) {
        val effectiveMode = effectiveAudioModeFor(payload)
        if (effectiveMode == AdhanSoundMode.SILENT) return
        val current = AdhanAudioPlayer.playbackState.value
        val alreadyPlayingSame = (current.isPlaying || current.isBuffering) &&
            current.activeMuezzinName == MuezzinCatalog.findByName(payload.muezzinName).nameAr &&
            current.activeSoundMode == effectiveMode
        if (!alreadyPlayingSame) {
            AdhanAudioPlayer.playAlertSound(
                context = applicationContext,
                mode = effectiveMode,
                muezzinName = payload.muezzinName,
                preferVoiceStream = effectiveMode == AdhanSoundMode.ADHAN_CHIME
            )
        }
    }

    private fun cancelNotification(notifId: Int) {
        if (notifId > 0) {
            runCatching { NotificationManagerCompat.from(this).cancel(notifId) }
        }
    }

    private fun stopAndFinish(notifId: Int) {
        AdhanAudioPlayer.stop()
        cancelNotification(notifId)
        finish()
    }

    private fun dismissKeyguardAndOpenMain() {
        val openMain = {
            val mainIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            startActivity(mainIntent)
            finish()
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val km = getSystemService(KeyguardManager::class.java)
            if (km != null && km.isKeyguardLocked) {
                km.requestDismissKeyguard(this, object : KeyguardManager.KeyguardDismissCallback() {
                    override fun onDismissSucceeded() {
                        openMain()
                    }

                    override fun onDismissCancelled() {
                        openMain()
                    }

                    override fun onDismissError() {
                        openMain()
                    }
                })
                return
            }
        }
        openMain()
    }

    private fun parsePayload(intent: Intent): PrayerAlertPayload {
        val typeKey = intent.getStringExtra(EXTRA_PRAYER_TYPE_KEY)
        val prayerType = PrayerType.entries.firstOrNull { it.key == typeKey } ?: PrayerType.FAJR
        val formattedTime = intent.getStringExtra(EXTRA_FORMATTED_TIME)
            ?: SimpleDateFormat("HH:mm", Locale.US).format(Date())
        val cityName = intent.getStringExtra(EXTRA_CITY_NAME) ?: "مكة المكرمة"
        val muezzinName = intent.getStringExtra(EXTRA_MUEZZIN_NAME) ?: MuezzinCatalog.all.first().nameAr
        val soundMode = AdhanSoundMode.fromKey(intent.getStringExtra(EXTRA_SOUND_MODE))
        val isPreAlert = intent.getBooleanExtra(EXTRA_IS_PRE_ALERT, false)
        val preAlertMinutes = intent.getIntExtra(EXTRA_PRE_ALERT_MINUTES, 10).coerceAtLeast(1)
        val language = AppLanguage.fromCode(intent.getStringExtra(EXTRA_LANGUAGE_CODE))
        val notifId = intent.getIntExtra(EXTRA_NOTIF_ID, -1)
        val isPreview = intent.getBooleanExtra(EXTRA_IS_PREVIEW, false)
        val prayerEpochMillis = intent.getLongExtra(EXTRA_PRAYER_EPOCH_MILLIS, 0L)

        return PrayerAlertPayload(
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
    }

    companion object {
        const val EXTRA_PRAYER_TYPE_KEY = "prayer_alert_type_key"
        const val EXTRA_FORMATTED_TIME = "prayer_alert_formatted_time"
        const val EXTRA_CITY_NAME = "prayer_alert_city_name"
        const val EXTRA_MUEZZIN_NAME = "prayer_alert_muezzin_name"
        const val EXTRA_SOUND_MODE = "prayer_alert_sound_mode"
        const val EXTRA_IS_PRE_ALERT = "prayer_alert_is_pre_alert"
        const val EXTRA_PRE_ALERT_MINUTES = "prayer_alert_pre_minutes"
        const val EXTRA_LANGUAGE_CODE = "prayer_alert_language_code"
        const val EXTRA_NOTIF_ID = "prayer_alert_notif_id"
        const val EXTRA_IS_PREVIEW = "prayer_alert_is_preview"
        const val EXTRA_PRAYER_EPOCH_MILLIS = "prayer_alert_prayer_epoch_millis"

        fun createIntent(
            context: Context,
            prayerType: PrayerType,
            formattedTime: String,
            cityName: String,
            muezzinName: String,
            soundMode: AdhanSoundMode,
            isPreAlert: Boolean,
            preAlertMinutes: Int,
            language: AppLanguage,
            notifId: Int,
            isPreviewLaunch: Boolean = false,
            prayerEpochMillis: Long = 0L
        ): Intent {
            return Intent(context, PrayerAlertActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
                putExtra(EXTRA_PRAYER_TYPE_KEY, prayerType.key)
                putExtra(EXTRA_FORMATTED_TIME, formattedTime)
                putExtra(EXTRA_CITY_NAME, cityName)
                putExtra(EXTRA_MUEZZIN_NAME, muezzinName)
                putExtra(EXTRA_SOUND_MODE, soundMode.key)
                putExtra(EXTRA_IS_PRE_ALERT, isPreAlert)
                putExtra(EXTRA_PRE_ALERT_MINUTES, preAlertMinutes)
                putExtra(EXTRA_LANGUAGE_CODE, language.code)
                putExtra(EXTRA_NOTIF_ID, notifId)
                putExtra(EXTRA_IS_PREVIEW, isPreviewLaunch)
                putExtra(EXTRA_PRAYER_EPOCH_MILLIS, prayerEpochMillis)
            }
        }
    }
}

@Composable
private fun FullScreenPrayerAlertContent(
    payload: PrayerAlertPayload,
    playbackState: AdhanPlaybackState,
    onToggleAudio: () -> Unit,
    onSnoozeFiveMin: () -> Unit,
    onOpenApp: () -> Unit,
    onDismissAlert: () -> Unit
) {
    val lang = payload.language
    val period = when (payload.prayerType) {
        PrayerType.FAJR, PrayerType.SUNRISE -> DayTimePeriod.MORNING
        PrayerType.DHUHR -> DayTimePeriod.NOON
        PrayerType.ASR -> DayTimePeriod.ASR
        PrayerType.MAGHRIB -> DayTimePeriod.MAGHRIB
        PrayerType.ISHA -> DayTimePeriod.NIGHT
    }
    val atmosphere = rememberAtmosphereForPeriod(period = period, isDarkSurface = true)
    val prayerLabel = L10n.tr(lang, payload.prayerType.nameAr, payload.prayerType.nameEn, payload.prayerType.nameFr)
    val muezzinProfile = remember(payload.muezzinName) { MuezzinCatalog.findByName(payload.muezzinName) }
    val muezzinLabel = L10n.tr(lang, muezzinProfile.nameAr, muezzinProfile.nameEn, muezzinProfile.nameFr)
    val muezzinSub = L10n.tr(lang, muezzinProfile.subtitleAr, muezzinProfile.subtitleEn, muezzinProfile.subtitleFr)

    val totalPreWindowMs = (payload.preAlertMinutes.coerceAtLeast(1) * 60_000L)
    val targetPreEpochMs = remember(payload.prayerEpochMillis, payload.preAlertMinutes, payload.isPreAlert) {
        val now = System.currentTimeMillis()
        if (payload.prayerEpochMillis > now) payload.prayerEpochMillis else now + totalPreWindowMs
    }
    var remainingPreMs by remember(targetPreEpochMs) {
        mutableLongStateOf((targetPreEpochMs - System.currentTimeMillis()).coerceAtLeast(0L))
    }
    var nowClock by remember { mutableStateOf(SimpleDateFormat("HH:mm", Locale.US).format(Date())) }
    LaunchedEffect(payload.isPreAlert, targetPreEpochMs) {
        while (true) {
            val now = System.currentTimeMillis()
            nowClock = SimpleDateFormat("HH:mm", Locale.US).format(Date(now))
            if (payload.isPreAlert) {
                remainingPreMs = (targetPreEpochMs - now).coerceAtLeast(0L)
                kotlinx.coroutines.delay(1_000L)
            } else {
                kotlinx.coroutines.delay(15_000L)
            }
        }
    }
    val remainingPreFraction = (remainingPreMs.toFloat() / totalPreWindowMs.toFloat()).coerceIn(0f, 1f)
    val remainingPrePercent = (remainingPreFraction * 100f).toInt().coerceIn(0, 100)
    val remainingPreSecsTotal = remainingPreMs / 1000L
    val remainingPreFormatted = String.format(
        Locale.US,
        "%02d:%02d",
        remainingPreSecsTotal / 60L,
        remainingPreSecsTotal % 60L
    )

    val isAudioActive = playbackState.isPlaying || playbackState.isBuffering
    val pulseTransition = rememberInfiniteTransition(label = "fullscreenAdhanPulse")
    val outerPulseScale by pulseTransition.animateFloat(
        initialValue = 0.90f,
        targetValue = 1.38f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "outerPulseScale"
    )
    val outerPulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 0.06f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "outerPulseAlpha"
    )
    val innerPulseScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "innerPulseScale"
    )

    val headline = if (payload.isPreAlert) {
        L10n.tr(lang, "اقترب موعد صلاة $prayerLabel", "$prayerLabel Prayer Soon", "Prière $prayerLabel bientôt")
    } else {
        L10n.tr(lang, "حان الآن موعد صلاة $prayerLabel", "Time for $prayerLabel Prayer", "C'est l'heure de la prière $prayerLabel")
    }

    val callLine = when {
        payload.isPreAlert -> L10n.tr(
            lang,
            "بادر بالوضوء والسكينة قبل دخول وقت الصلاة",
            "Prepare with Wudu & tranquility before prayer",
            "Préparez-vous avec sérénité avant la prière"
        )
        payload.prayerType == PrayerType.FAJR -> L10n.tr(
            lang,
            "الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ • حَيَّ عَلَى الصَّلَاةِ",
            "Prayer is better than sleep • Come to Prayer",
            "La prière vaut mieux que le sommeil"
        )
        else -> L10n.tr(
            lang,
            "حَيَّ عَلَى الصَّلَاةِ • حَيَّ عَلَى الْفَلَاحِ",
            "Come to Prayer • Come to Success",
            "Venez à la prière • Venez à la réussite"
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(atmosphere.skyBrush)
            .testTag("fullscreen_prayer_alert_screen")
    ) {
        AtmosphericSkyCanvas(
            period = period,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.24f),
                            Color.Black.copy(alpha = 0.36f),
                            Color.Black.copy(alpha = 0.74f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .islamicCornerRosette(
                    style = IslamicRosetteStyle.ROYAL_TWELVE_STAR,
                    corner = OrnamentCorner.TOP_END,
                    radiusDp = 128.dp,
                    tint = atmosphere.accent.copy(alpha = 0.22f)
                )
                .islamicCornerRosette(
                    style = IslamicRosetteStyle.ANDALUSIAN_LATTICE,
                    corner = OrnamentCorner.BOTTOM_START,
                    radiusDp = 110.dp,
                    tint = atmosphere.accent.copy(alpha = 0.16f)
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .widthIn(max = 540.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top status bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, atmosphere.accent.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            tint = atmosphere.accent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = when {
                                payload.isPreviewLaunch && payload.isPreAlert -> L10n.tr(
                                    lang,
                                    "محرابي • معاينة التذكير المسبق",
                                    "Mihrabi • Pre-Prayer Preview",
                                    "Mihrabi • Aperçu rappel"
                                )
                                payload.isPreviewLaunch -> L10n.tr(
                                    lang,
                                    "محرابي • معاينة حية للشاشة الكاملة",
                                    "Mihrabi • Live Full-Screen Alert",
                                    "Mihrabi • Aperçu plein écran"
                                )
                                payload.isPreAlert -> L10n.tr(
                                    lang,
                                    "محرابي • تذكير قبل الصلاة",
                                    "Mihrabi • Pre-Prayer Reminder",
                                    "Mihrabi • Rappel avant prière"
                                )
                                else -> L10n.tr(
                                    lang,
                                    "محرابي • تنبيه الأذان",
                                    "Mihrabi • Prayer Alert",
                                    "Mihrabi • Alerte Adhan"
                                )
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                IconButton(
                    onClick = onDismissAlert,
                    modifier = Modifier.testTag("fullscreen_alert_close_icon")
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = L10n.tr(lang, "إغلاق التنبيه", "Close alert", "Fermer"),
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Center scrollable showcase (adapts gracefully to compact/landscape screens)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Spacer(Modifier.height(12.dp))

                // Pulsing luminous Mosque Emblem
                Box(
                    modifier = Modifier.size(132.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isAudioActive) {
                        Box(
                            modifier = Modifier
                                .size(124.dp)
                                .graphicsLayer {
                                    scaleX = outerPulseScale
                                    scaleY = outerPulseScale
                                    alpha = outerPulseAlpha
                                }
                                .clip(CircleShape)
                                .border(2.dp, atmosphere.accent, CircleShape)
                        )
                        Box(
                            modifier = Modifier
                                .size(98.dp)
                                .graphicsLayer {
                                    scaleX = innerPulseScale
                                    scaleY = innerPulseScale
                                    alpha = 0.35f
                                }
                                .clip(CircleShape)
                                .background(atmosphere.accent.copy(alpha = 0.18f))
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(atmosphere.accent.copy(alpha = 0.22f))
                            .border(2.dp, atmosphere.accent.copy(alpha = 0.85f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (payload.isPreAlert) Icons.Filled.NotificationsActive else Icons.Filled.Mosque,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                Text(
                    text = if (payload.isPreAlert) {
                        L10n.tr(lang, "استعد للصلاة", "Prepare for Prayer", "Préparez-vous")
                    } else {
                        L10n.tr(lang, "اللّٰهُ أَكْبَر • اللّٰهُ أَكْبَر", "Allahu Akbar • Allahu Akbar", "Allahu Akbar • Allahu Akbar")
                    },
                    fontFamily = AmiriFontFamily,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = atmosphere.accent,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = headline,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(10.dp))

                // Prayer Time & City Prominent Pill
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, atmosphere.accent.copy(alpha = 0.5f))
                ) {
                    Text(
                        text = "${payload.formattedTime}  •  ${payload.cityName}  •  $nowClock",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }

                Spacer(Modifier.height(12.dp))

                Text(
                    text = callLine,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.90f),
                    textAlign = TextAlign.Center
                )

                if (payload.isPreAlert) {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Black.copy(alpha = 0.34f),
                        border = BorderStroke(1.dp, atmosphere.accent.copy(alpha = 0.42f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("fullscreen_pre_remaining_bar")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = L10n.tr(
                                        lang,
                                        "شريط الوقت المتبقي للأذان",
                                        "Remaining time until Adhan",
                                        "Temps restant avant l'Adhan"
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFFFFE7B3)
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = atmosphere.accent
                                ) {
                                    Text(
                                        text = L10n.tr(
                                            lang,
                                            "متبقي $remainingPreFormatted • $remainingPrePercent%",
                                            "$remainingPreFormatted left • $remainingPrePercent%",
                                            "$remainingPreFormatted • $remainingPrePercent%"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF072228),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                val trackWidth = maxWidth
                                val dotSize = 12.dp
                                val dotOffset = ((trackWidth - dotSize) * remainingPreFraction).coerceIn(
                                    0.dp,
                                    (trackWidth - dotSize).coerceAtLeast(0.dp)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White.copy(alpha = 0.22f))
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(remainingPreFraction.coerceAtLeast(0.02f))
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFFC99232), Color(0xFFFFE7B3))
                                            )
                                        )
                                )
                                Box(
                                    modifier = Modifier
                                        .padding(start = dotOffset)
                                        .size(dotSize)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFFF4D2))
                                        .border(2.dp, Color(0xFFC99232), CircleShape)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(18.dp))

                // Embedded Live Adhan Audio Deck
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = Color.Black.copy(alpha = 0.40f),
                    border = BorderStroke(1.dp, atmosphere.accent.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            IconButton(
                                onClick = onToggleAudio,
                                enabled = payload.soundMode != AdhanSoundMode.SILENT || isAudioActive,
                                modifier = Modifier.testTag("fullscreen_alert_audio_toggle")
                            ) {
                                if (playbackState.isBuffering) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        strokeWidth = 2.5.dp,
                                        color = atmosphere.accent
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(atmosphere.accent),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = when {
                                                payload.soundMode == AdhanSoundMode.SILENT -> Icons.Filled.VolumeOff
                                                isAudioActive -> Icons.Filled.Stop
                                                else -> Icons.Filled.PlayArrow
                                            },
                                            contentDescription = if (isAudioActive) {
                                                L10n.tr(lang, "كتم وإيقاف الأذان", "Stop Adhan", "Arrêter")
                                            } else {
                                                L10n.tr(lang, "تشغيل الأذان", "Play Adhan", "Lire")
                                            },
                                            tint = Color(0xFF0E221D),
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (payload.isPreAlert) {
                                        L10n.tr(lang, "تذكير قبل الصلاة", "Pre-Prayer Reminder", "Rappel avant prière")
                                    } else {
                                        muezzinLabel
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = when {
                                        payload.soundMode == AdhanSoundMode.SILENT -> L10n.tr(
                                            lang,
                                            "الوضع الصامت مفعّل • تنبيه مرئي فقط",
                                            "Silent mode active • Visual alert only",
                                            "Mode silencieux • Alerte visuelle"
                                        )
                                        playbackState.isBuffering -> L10n.tr(
                                            lang,
                                            "جارٍ تشغيل صوت الأذان...",
                                            "Starting Adhan voice...",
                                            "Démarrage de l'Adhan..."
                                        )
                                        playbackState.isPlaying -> L10n.tr(
                                            lang,
                                            if (playbackState.isStreamingVoice) "صوت الأذان يعمل الآن • $muezzinSub" else "نغمة الأذان تعمل الآن",
                                            if (playbackState.isStreamingVoice) "Adhan playing • $muezzinSub" else "Adhan chime playing",
                                            if (playbackState.isStreamingVoice) "Adhan en cours • $muezzinSub" else "Sonnerie en cours"
                                        )
                                        else -> L10n.tr(
                                            lang,
                                            "تم إيقاف الصوت • اضغط لإعادة التشغيل",
                                            "Audio paused • Tap to replay",
                                            "Son arrêté • Appuyez pour relancer"
                                        )
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.82f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            AnimatedAdhanWaveBars(
                                isActive = playbackState.isPlaying,
                                barColor = atmosphere.accent
                            )
                        }

                        if (playbackState.isPlaying && playbackState.durationMs > 0) {
                            LinearProgressIndicator(
                                progress = { playbackState.progress },
                                color = atmosphere.accent,
                                trackColor = Color.White.copy(alpha = 0.22f),
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))
            }

            // Bottom Thumb-Friendly Action Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onDismissAlert,
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = atmosphere.accent,
                        contentColor = Color(0xFF0E221D)
                    ),
                    contentPadding = PaddingValues(vertical = 15.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("fullscreen_alert_stop_dismiss_btn")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Stop,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (payload.isPreAlert) {
                            L10n.tr(lang, "تم الاستعداد • إغلاق التذكير", "Ready • Dismiss Reminder", "Prêt • Fermer le rappel")
                        } else {
                            L10n.tr(lang, "إيقاف الأذان وإغلاق التنبيه", "Stop Adhan & Dismiss", "Arrêter et fermer")
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onSnoozeFiveMin,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.40f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        contentPadding = PaddingValues(vertical = 13.dp, horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fullscreen_alert_snooze_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Snooze,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = L10n.tr(lang, "غفوة 5 دقائق", "Snooze 5m", "Rappel 5 min"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenApp,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, atmosphere.accent.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White.copy(alpha = 0.12f),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(vertical = 13.dp, horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("fullscreen_alert_open_app_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = L10n.tr(lang, "فتح تطبيق محرابي", "Open Mihrabi", "Ouvrir Mihrabi"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
