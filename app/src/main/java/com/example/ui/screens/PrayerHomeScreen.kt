package com.example.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AdhanSoundMode
import com.example.domain.*
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.location.DeviceLocationHelper
import com.example.location.RealLocationResult
import com.example.notifications.AdhanReminderScheduler
import com.example.notifications.MuezzinCatalog
import com.example.ui.components.AnimatedAdhanWaveBars
import com.example.ui.components.CitySelectionSheet
import com.example.ui.components.IslamicAlertTone
import com.example.ui.components.IslamicConfirmDialog
import com.example.ui.components.IslamicRosetteStyle
import com.example.ui.components.OrnamentCorner
import com.example.ui.components.PrayerAlertPreviewDialog
import com.example.ui.components.islamicCornerRosette
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AtmosphericSkyCanvas
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.rememberDayTimeAtmosphere
import com.example.viewmodel.MihrabViewModel
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerHomeScreen(
    viewModel: MihrabViewModel,
    onQuickNavigate: (String) -> Unit,
    onOpenDrawer: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val worshipLogs by viewModel.worshipLogs.collectAsStateWithLifecycle()
    val lang = settings.language

    val yesterdaySchedule = remember(settings, nowMillis / 60_000L) {
        viewModel.computeScheduleForOffset(settings, -1)
    }
    val todaySchedule = remember(settings, nowMillis / 60_000L) {
        viewModel.computeScheduleForOffset(settings, 0)
    }
    val tomorrowSchedule = remember(settings, nowMillis / 60_000L) {
        viewModel.computeScheduleForOffset(settings, 1)
    }
    val nextPrayer = remember(nowMillis, todaySchedule, tomorrowSchedule, yesterdaySchedule) {
        PrayerTimeCalculator.findNextPrayer(nowMillis, todaySchedule, tomorrowSchedule, yesterdaySchedule)
    }
    val todayHijri = remember(settings.hijriOffset, nowMillis / 3_600_000L) {
        HijriCalendarEngine.todayHijri(settings.hijriOffset)
    }
    val todayLog = remember(worshipLogs, viewModel.todayDateKey) {
        worshipLogs.firstOrNull { it.dateKey == viewModel.todayDateKey }
    }
    val dailyHighlight = remember { viewModel.getDailyVerseAndHadith() }
    val isDarkSurface = settings.themeMode == ThemeMode.DARK ||
        (settings.themeMode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    val atmosphere = rememberDayTimeAtmosphere(
        nowMillis = nowMillis,
        todaySchedule = todaySchedule,
        isDarkSurface = isDarkSurface
    )

    val isAdhanAudioPlaying by viewModel.isAdhanAudioPlaying.collectAsStateWithLifecycle()
    val adhanPlaybackState by viewModel.adhanPlaybackState.collectAsStateWithLifecycle()
    var hasNotificationPermission by remember {
        mutableStateOf(AdhanReminderScheduler.hasNotificationPermission(context))
    }
    var pendingTestEntry by remember { mutableStateOf<PrayerTimeEntry?>(null) }
    var pendingTestIsPreAlert by remember { mutableStateOf(false) }
    var alertFeedback by remember { mutableStateOf<String?>(null) }

    var showCitySheet by remember { mutableStateOf(false) }
    var showMonthlySheet by remember { mutableStateOf(false) }
    var showAlertPreviewDialog by remember { mutableStateOf(false) }
    var gpsStatus by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasNotificationPermission = granted || AdhanReminderScheduler.hasNotificationPermission(context)
        if (hasNotificationPermission) {
            viewModel.syncOngoingCountdownBar()
        }
        val pending = pendingTestEntry
        if (hasNotificationPermission && pending != null) {
            pendingTestEntry = null
            viewModel.triggerTestPrayerAlert(pending, isPreAlert = pendingTestIsPreAlert)
            alertFeedback = null
        } else if (hasNotificationPermission) {
            viewModel.showIslamicAlert(
                title = L10n.tr(lang, "تم تفعيل خدمة إشعارات الصلاة", "Prayer Notifications Enabled", "Notifications de prière activées"),
                message = L10n.tr(
                    lang,
                    "ستصلك التنبيهات الصوتية عند دخول وقت كل صلاة بإذن الله.",
                    "You will now receive local alerts and audio at every prayer.",
                    "Vous recevrez les alertes sonores à chaque prière."
                ),
                badgeText = L10n.tr(lang, "تفعيل خدمة", "Service Enabled", "Service activé"),
                tone = IslamicAlertTone.ENABLED
            )
            alertFeedback = null
        } else {
            pendingTestEntry = null
            viewModel.showIslamicAlert(
                title = L10n.tr(lang, "خدمة الإشعارات غير مفعّلة", "Notifications Permission Needed", "Autorisation requise"),
                message = L10n.tr(
                    lang,
                    "يرجى السماح بالإشعارات لتلقي تنبيهات دخول وقت الصلاة.",
                    "Please allow notifications to receive prayer alerts.",
                    "Veuillez autoriser les notifications pour les prières."
                ),
                badgeText = L10n.tr(lang, "تنبيه هام", "Important", "Important"),
                tone = IslamicAlertTone.WARNING
            )
        }
    }

    fun requestOrTestPrayerAlert(entry: PrayerTimeEntry = nextPrayer.prayer, isPreAlert: Boolean = false) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !AdhanReminderScheduler.hasNotificationPermission(context)) {
            pendingTestEntry = entry
            pendingTestIsPreAlert = isPreAlert
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            hasNotificationPermission = true
            viewModel.triggerTestPrayerAlert(entry, isPreAlert = isPreAlert)
            alertFeedback = if (isPreAlert) {
                L10n.tr(
                    lang,
                    "تم إرسال إشعار التذكير المسبق قبل الصلاة.",
                    "Pre-prayer reminder notification sent.",
                    "Notification de rappel avant prière envoyée."
                )
            } else {
                L10n.tr(
                    lang,
                    "تم إرسال إشعار تجريبي وتشغيل التنبيه الصوتي.",
                    "Test prayer notification and audio alert sent.",
                    "Notification test et alerte sonore envoyées."
                )
            }
        }
    }

    fun fetchDeviceGps() {
        scope.launch {
            gpsStatus = L10n.tr(lang, "جارٍ تحديد موقعك الحقيقي عبر GPS...", "Acquiring real GPS location...", "Localisation GPS...")
            when (val res = DeviceLocationHelper.fetchRealCurrentLocation(context)) {
                is RealLocationResult.Success -> {
                    val fix = res.fix
                    viewModel.updateGpsLocation(fix.cityAr, fix.cityEn, fix.latitude, fix.longitude)
                    gpsStatus = null
                }
                is RealLocationResult.LocationDisabled -> {
                    gpsStatus = L10n.tr(lang, "يرجى تفعيل خدمة الموقع (GPS) في جهازك أولاً", "Please enable GPS Location on your device", "Veuillez activer le GPS")
                }
                is RealLocationResult.PermissionMissing -> {
                    gpsStatus = L10n.tr(lang, "يرجى السماح بصلاحية الموقع أولاً", "Please allow location permission", "Autorisez la localisation")
                }
                is RealLocationResult.Unavailable -> {
                    gpsStatus = L10n.tr(lang, "تعذر التقاط إشارة GPS حالياً، أعد المحاولة أو اختر المدينة يدوياً", "GPS signal unavailable, retry or pick city manually", "GPS indisponible, réessayez ou choisissez la ville")
                }
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) fetchDeviceGps()
        else gpsStatus = L10n.tr(lang, "يرجى اختيار مدينتك من القائمة", "Please pick your city manually", "Choisissez votre ville manuellement")
    }

    val gregFormatted = remember(nowMillis / 3_600_000L, lang) {
        val loc = when (lang) {
            AppLanguage.AR -> Locale("ar")
            AppLanguage.EN -> Locale.ENGLISH
            AppLanguage.FR -> Locale.FRENCH
        }
        SimpleDateFormat("EEEE، d MMMM yyyy", loc).format(Date(nowMillis))
    }

    val listState = rememberLazyListState()
    val density = LocalDensity.current
    val expandedHeroHeight = 290.dp
    val collapsedHeroHeight = 108.dp
    val maxCollapsePx = remember(density) {
        with(density) { (expandedHeroHeight - collapsedHeroHeight).toPx().coerceAtLeast(1f) }
    }
    var heroOffsetPx by remember { mutableFloatStateOf(0f) }
    val collapseFraction by remember(maxCollapsePx) {
        derivedStateOf {
            (-heroOffsetPx / maxCollapsePx).coerceIn(0f, 1f)
        }
    }
    val currentHeroHeight = lerp(expandedHeroHeight, collapsedHeroHeight, collapseFraction)

    val heroNestedScrollConnection = remember(maxCollapsePx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0f && heroOffsetPx > -maxCollapsePx) {
                    val prev = heroOffsetPx
                    val next = (prev + available.y).coerceIn(-maxCollapsePx, 0f)
                    heroOffsetPx = next
                    return Offset(0f, next - prev)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (available.y > 0f && heroOffsetPx < 0f) {
                    val prev = heroOffsetPx
                    val next = (prev + available.y).coerceIn(-maxCollapsePx, 0f)
                    heroOffsetPx = next
                    return Offset(0f, next - prev)
                }
                return Offset.Zero
            }
        }
    }

    val heroDraggableState = rememberDraggableState { delta ->
        heroOffsetPx = (heroOffsetPx + delta).coerceIn(-maxCollapsePx, 0f)
    }

    val isScrolled by remember {
        derivedStateOf {
            collapseFraction > 0.02f || listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 8
        }
    }
    val isListScrolledUnderPinnedHero by remember {
        derivedStateOf {
            collapseFraction > 0.95f && (listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 4)
        }
    }
    val topBarBg by animateColorAsState(
        targetValue = if (isScrolled) MaterialTheme.colorScheme.surface.copy(alpha = 0.96f) else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "prayerTopBarBg"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(heroNestedScrollConnection)
    ) {
        // Subtle ambient sky wash at top of screen reflecting Morning / Noon / Asr / Maghrib / Night
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(280.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(atmosphere.screenAmbientTop, Color.Transparent)
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Pinned Top Location & Actions Header (stays fixed while scrolling)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(topBarBg)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("prayer_pinned_top_bar")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier.testTag("prayer_drawer_menu_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Menu,
                                contentDescription = L10n.tr(lang, "القائمة الجانبية", "Open navigation menu", "Ouvrir le menu"),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Surface(
                            onClick = { showCitySheet = true },
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                            modifier = Modifier.testTag("city_picker_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocationOn,
                                    contentDescription = L10n.tr(lang, "الموقع", "Location", "Lieu"),
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (lang == AppLanguage.AR) settings.cityNameAr else settings.cityNameEn,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (settings.travelModeEnabled) {
                                    Icon(
                                        imageVector = Icons.Filled.Flight,
                                        contentDescription = L10n.tr(lang, "وضع السفر", "Travel Mode", "Mode Voyage"),
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.KeyboardArrowDown,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                        IconButton(
                            onClick = {
                                val hasPerm = ContextCompat.checkSelfPermission(
                                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                                ) == PackageManager.PERMISSION_GRANTED
                                if (hasPerm) fetchDeviceGps()
                                else locationPermissionLauncher.launch(
                                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                                )
                            },
                            modifier = Modifier.testTag("gps_locate_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.MyLocation,
                                contentDescription = L10n.tr(lang, "تحديد الموقع تلقائياً", "Detect GPS", "Localiser par GPS"),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { onQuickNavigate("settings") },
                            modifier = Modifier.testTag("adhan_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = L10n.tr(lang, "الإعدادات", "Settings", "Paramètres"),
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(
                            onClick = {
                                val shareText = buildString {
                                    append("🕌 مواقيت الصلاة في ${settings.cityNameAr}\n")
                                    append("📅 ${todayHijri.formatted(lang)}\n\n")
                                    todaySchedule.entries.forEach { e ->
                                        append("• ${e.type.nameAr}: ${e.formatted24h()}\n")
                                    }
                                    append("\n— تطبيق محرابي")
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, shareText)
                                }
                                context.startActivity(Intent.createChooser(intent, L10n.tr(lang, "مشاركة المواقيت", "Share Prayer Times", "Partager")))
                            },
                            modifier = Modifier.testTag("share_times_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Share,
                                contentDescription = L10n.tr(lang, "مشاركة مواقيت الصلاة", "Share prayer times", "Partager horaires")
                            )
                        }
                    }
                }
                if (gpsStatus != null) {
                    Text(
                        text = gpsStatus!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(top = 4.dp, start = 6.dp)
                    )
                }
            }
            // 2. Pinned Collapsible Hero Countdown Card with Generated Mosque Artwork
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_prayer_hero_1798404169176)
            } else null

            val totalSecs = nextPrayer.remainingMillis / 1000L
            val hrs = totalSecs / 3600L
            val mins = (totalSecs % 3600L) / 60L
            val secs = totalSecs % 60L
            val countdownText = String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
            val nextName = when (lang) {
                AppLanguage.AR -> nextPrayer.prayer.type.nameAr
                AppLanguage.EN -> nextPrayer.prayer.type.nameEn
                AppLanguage.FR -> nextPrayer.prayer.type.nameFr
            }
            val prevName = when (lang) {
                AppLanguage.AR -> nextPrayer.previousPrayer.type.nameAr
                AppLanguage.EN -> nextPrayer.previousPrayer.type.nameEn
                AppLanguage.FR -> nextPrayer.previousPrayer.type.nameFr
            }
            val animatedElapsed by animateFloatAsState(
                targetValue = nextPrayer.elapsedFraction,
                animationSpec = tween(durationMillis = 500),
                label = "next_prayer_elapsed_progress"
            )
            val remainingPercent = (nextPrayer.remainingFraction * 100f).toInt().coerceIn(0, 100)

            // Smooth progressive fade-out for auxiliary elements; Next Prayer & Remaining Time bar stay visible
            val topMetaAlpha = (1f - collapseFraction * 1.85f).coerceIn(0f, 1f)
            val bigCountdownAlpha = (1f - collapseFraction * 2.0f).coerceIn(0f, 1f)
            val bottomMetaAlpha = (1f - collapseFraction * 1.85f).coerceIn(0f, 1f)
            val compactCountdownAlpha = ((collapseFraction - 0.55f) / 0.45f).coerceIn(0f, 1f)
            val heroCornerRadius = lerp(26.dp, 20.dp, collapseFraction)
            val nextPrayerTopPadding = lerp(60.dp, 14.dp, collapseFraction)
            val progressBarBottomPadding = lerp(72.dp, 14.dp, collapseFraction)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(topBarBg)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = lerp(10.dp, 8.dp, collapseFraction)
                    )
                    .draggable(
                        orientation = Orientation.Vertical,
                        state = heroDraggableState
                    )
            ) {
                Card(
                    shape = RoundedCornerShape(heroCornerRadius),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = lerp(4.dp, 6.dp, collapseFraction)
                    ),
                    border = BorderStroke(1.dp, atmosphere.borderGlow.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(currentHeroHeight)
                        .testTag("prayer_hero_collapsible_card")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = R.drawable.img_prayer_hero_1798404169176,
                            contentDescription = L10n.tr(lang, "خلفية المسجد", "Mosque courtyard hero", "Cour de mosquée"),
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(atmosphere.photoOverlayBrush)
                        )
                        if (collapseFraction > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(Color.Black.copy(alpha = 0.18f * collapseFraction))
                            )
                        }
                        AtmosphericSkyCanvas(
                            period = atmosphere.period,
                            modifier = Modifier.matchParentSize()
                        )

                        // (A) Top Period, Hijri & Gregorian Row — gradually fades out when scrolling up
                        if (topMetaAlpha > 0.01f) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 20.dp, top = 18.dp)
                                    .graphicsLayer {
                                        alpha = topMetaAlpha
                                        translationY = -18.dp.toPx() * collapseFraction
                                    },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = atmosphere.badgeBg,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(0.75.dp, atmosphere.borderGlow.copy(alpha = 0.5f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = atmosphere.period.icon,
                                                contentDescription = null,
                                                tint = atmosphere.accent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = atmosphere.period.label(lang),
                                                color = atmosphere.accent,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                    Surface(
                                        color = Color(0x2EFFFFFF),
                                        shape = RoundedCornerShape(50)
                                    ) {
                                        Text(
                                            text = todayHijri.formatted(lang),
                                            color = atmosphere.accent,
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = gregFormatted,
                                    color = Color(0xCCFFFFFF),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // (B) Next Prayer Header — ALWAYS stays visible and glides smoothly to the top when collapsed
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 20.dp, top = nextPrayerTopPadding),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = L10n.tr(
                                    lang,
                                    "الصلاة القادمة: $nextName (${nextPrayer.prayer.formatted24h()})",
                                    "Next Prayer: $nextName (${nextPrayer.prayer.formatted24h()})",
                                    "Prochaine Prière : $nextName (${nextPrayer.prayer.formatted24h()})"
                                ),
                                color = Color(0xFFE5F6EF),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (compactCountdownAlpha > 0.01f) {
                                Surface(
                                    color = Color(0x38000000),
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(0.75.dp, atmosphere.borderGlow.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .padding(start = 8.dp)
                                        .graphicsLayer { alpha = compactCountdownAlpha }
                                ) {
                                    Text(
                                        text = countdownText,
                                        color = Color(0xFFFFE7B3),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }

                        // (C) Large Countdown Digits — gradually fades out when collapsing
                        if (bigCountdownAlpha > 0.01f) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .padding(
                                        start = 20.dp,
                                        end = 20.dp,
                                        top = lerp(90.dp, 46.dp, collapseFraction)
                                    )
                                    .graphicsLayer {
                                        alpha = bigCountdownAlpha
                                        val scale = 1f - 0.14f * collapseFraction
                                        scaleX = scale
                                        scaleY = scale
                                    },
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = countdownText,
                                    color = Color.White,
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.5.sp
                                )
                                Text(
                                    text = L10n.tr(lang, "متبقي", "left", "restant"),
                                    color = Color(0xFFFFD885),
                                    style = MaterialTheme.typography.labelLarge,
                                    modifier = Modifier.padding(bottom = 8.dp)
                                )
                            }
                        }

                        // (D) Remaining Time Visual Progress Bar — ALWAYS stays visible and locks neatly at bottom of compact card
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(
                                    start = 20.dp,
                                    end = 20.dp,
                                    bottom = progressBarBottomPadding
                                )
                                .testTag("next_prayer_progress_bar"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "$prevName ${nextPrayer.previousPrayer.formatted24h()}",
                                    color = Color(0xCCFFFFFF),
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    color = Color(0x33FFD885),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = L10n.tr(
                                            lang,
                                            "الوقت المتبقي $remainingPercent%",
                                            "$remainingPercent% left",
                                            "$remainingPercent% restant"
                                        ),
                                        color = Color(0xFFFFE7B3),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                                Text(
                                    text = "$nextName ${nextPrayer.prayer.formatted24h()}",
                                    color = Color(0xFFFFE7B3),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            BoxWithConstraints(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(12.dp),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                val trackWidth = maxWidth
                                val fillFraction = animatedElapsed.coerceIn(0f, 1f)
                                val dotSize = 12.dp
                                val dotOffset = ((trackWidth - dotSize) * fillFraction).coerceIn(
                                    0.dp,
                                    (trackWidth - dotSize).coerceAtLeast(0.dp)
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color(0x38FFFFFF))
                                        .border(0.75.dp, Color(0x45FFE7B3), RoundedCornerShape(50))
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = fillFraction.coerceAtLeast(0.02f))
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(
                                            Brush.horizontalGradient(
                                                colors = if (lang.isRtl) {
                                                    listOf(
                                                        atmosphere.progressEnd,
                                                        atmosphere.accent,
                                                        atmosphere.progressStart
                                                    )
                                                } else {
                                                    listOf(
                                                        atmosphere.progressStart,
                                                        atmosphere.accent,
                                                        atmosphere.progressEnd
                                                    )
                                                }
                                            )
                                        )
                                )

                                Box(
                                    modifier = Modifier
                                        .offset(x = dotOffset)
                                        .size(dotSize)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFFF7E3))
                                        .border(2.dp, atmosphere.borderGlow, CircleShape)
                                )
                            }
                        }

                        // (E) Bottom Imsak/Iftar & Monthly Schedule Row — gradually fades out when scrolling up
                        if (bottomMetaAlpha > 0.01f) {
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
                                    .graphicsLayer {
                                        alpha = bottomMetaAlpha
                                        translationY = 18.dp.toPx() * collapseFraction
                                    },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = L10n.tr(
                                        lang,
                                        "الإمساك ${todaySchedule.imsakTime} • الإفطار ${todaySchedule.iftarTime}",
                                        "Imsak ${todaySchedule.imsakTime} • Iftar ${todaySchedule.iftarTime}",
                                        "Imsak ${todaySchedule.imsakTime} • Iftar ${todaySchedule.iftarTime}"
                                    ),
                                    color = Color(0xDDF4E4C1),
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Surface(
                                    onClick = {
                                        if (bottomMetaAlpha > 0.25f) showMonthlySheet = true
                                    },
                                    color = Color(0x33FFD885),
                                    shape = RoundedCornerShape(50),
                                    modifier = Modifier.testTag("monthly_schedule_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CalendarMonth,
                                            contentDescription = null,
                                            tint = Color(0xFFFFE7B3),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = L10n.tr(lang, "الجدول الشهري", "Monthly", "Mensuel"),
                                            color = Color(0xFFFFE7B3),
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (isListScrolledUnderPinnedHero) {
                HorizontalDivider(
                    color = atmosphere.borderGlow.copy(alpha = 0.28f),
                    thickness = 0.8.dp
                )
            }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("prayer_home_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {

        // 3. Quick Shortcuts Strip
        item {
            data class QuickItem(val route: String, val labelAr: String, val labelEn: String, val labelFr: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
            val shortcuts = listOf(
                QuickItem("worship", "متابعة العبادات", "Worship", "Suivi", Icons.Filled.CheckCircle),
                QuickItem("ramadan", "رمضان والصيام", "Ramadan", "Ramadan", Icons.Filled.NightsStay),
                QuickItem("calendar", "التقويم الهجري", "Hijri", "Calendrier", Icons.Filled.DateRange),
                QuickItem("hadith", "الحديث والتعليم", "Hadith", "Hadiths", Icons.Filled.MenuBook),
                QuickItem("zakat", "حاسبة الزكاة", "Zakat", "Zakat", Icons.Filled.Calculate),
                QuickItem("khatm", "ختم القرآن", "Khatm", "Khatm", Icons.Filled.Groups)
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(shortcuts) { item ->
                    Surface(
                        onClick = { onQuickNavigate(item.route) },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.testTag("shortcut_${item.route}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = item.icon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = L10n.tr(lang, item.labelAr, item.labelEn, item.labelFr),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // 3.5 Local Prayer Notifications & Audio Alert Control Banner
        item {
            val enabledObligatoryCount = PrayerType.entries
                .filter { it.isObligatory && it.key in settings.enabledAdhanPrayers }
                .size
            val effectiveMode = if (settings.silentPrayerMode) AdhanSoundMode.SILENT else settings.adhanSoundMode
            val modeLabel = L10n.tr(lang, effectiveMode.labelAr, effectiveMode.labelEn, effectiveMode.labelFr)

            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (!hasNotificationPermission) {
                        MaterialTheme.colorScheme.secondaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainer
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (!hasNotificationPermission) MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                    else MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("prayer_alerts_status_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .islamicCornerRosette(
                            style = IslamicRosetteStyle.ANDALUSIAN_LATTICE,
                            corner = OrnamentCorner.BOTTOM_END,
                            radiusDp = 66.dp
                        )
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (effectiveMode == AdhanSoundMode.SILENT) {
                                        Icons.Outlined.NotificationsOff
                                    } else {
                                        Icons.Filled.NotificationsActive
                                    },
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (!hasNotificationPermission) {
                                        L10n.tr(lang, "تفعيل إشعارات وتنبيهات الصلاة", "Enable Prayer Alerts", "Activer les alertes de prière")
                                    } else {
                                        L10n.tr(
                                            lang,
                                            "تنبيهات الصلاة ($enabledObligatoryCount/5) • $modeLabel",
                                            "Prayer Alerts ($enabledObligatoryCount/5) • $modeLabel",
                                            "Alertes ($enabledObligatoryCount/5) • $modeLabel"
                                        )
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val activeMuezzinProfile = remember(settings.muezzinName) {
                                    MuezzinCatalog.findByName(settings.muezzinName)
                                }
                                val activeMuezzinLabel = L10n.tr(
                                    lang,
                                    activeMuezzinProfile.nameAr,
                                    activeMuezzinProfile.nameEn,
                                    activeMuezzinProfile.nameFr
                                )
                                Text(
                                    text = if (!hasNotificationPermission) {
                                        L10n.tr(
                                            lang,
                                            "اسمح بالإشعارات المحلية والتنبيه الصوتي • $activeMuezzinLabel",
                                            "Allow local notifications & sound • $activeMuezzinLabel",
                                            "Autorisez les alertes sonores • $activeMuezzinLabel"
                                        )
                                    } else if (adhanPlaybackState.isBuffering) {
                                        L10n.tr(
                                            lang,
                                            "جارٍ تحميل صوت الأذان ($activeMuezzinLabel)...",
                                            "Loading Adhan voice ($activeMuezzinLabel)...",
                                            "Chargement de l'Adhan ($activeMuezzinLabel)..."
                                        )
                                    } else if (adhanPlaybackState.isPlaying) {
                                        L10n.tr(
                                            lang,
                                            "يعمل الآن: $activeMuezzinLabel",
                                            "Now playing: $activeMuezzinLabel",
                                            "Lecture en cours : $activeMuezzinLabel"
                                        )
                                    } else if (settings.preAlertMinutes > 0) {
                                        L10n.tr(
                                            lang,
                                            "$activeMuezzinLabel • وتذكير قبل ${settings.preAlertMinutes} د",
                                            "$activeMuezzinLabel • ${settings.preAlertMinutes}m pre-alert",
                                            "$activeMuezzinLabel • rappel ${settings.preAlertMinutes} min"
                                        )
                                    } else {
                                        L10n.tr(
                                            lang,
                                            "المؤذن المحدد: $activeMuezzinLabel",
                                            "Selected Muezzin: $activeMuezzinLabel",
                                            "Muezzin choisi : $activeMuezzinLabel"
                                        )
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (adhanPlaybackState.isPlaying || adhanPlaybackState.isBuffering) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    }
                                )
                            }
                        }

                        if (!hasNotificationPermission) {
                            FilledTonalButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        hasNotificationPermission = true
                                    }
                                },
                                modifier = Modifier.testTag("enable_notifications_button")
                            ) {
                                Text(L10n.tr(lang, "تفعيل", "Enable", "Activer"))
                            }
                        } else if (adhanPlaybackState.isPlaying) {
                            AnimatedAdhanWaveBars(
                                isActive = true,
                                barColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    // Quick Audition & Prayer Alert Preview actions directly from Home
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isAudioRunning = isAdhanAudioPlaying || adhanPlaybackState.isBuffering
                        OutlinedButton(
                            onClick = {
                                if (isAudioRunning) {
                                    viewModel.stopAdhanSound()
                                } else {
                                    val listenMode = if (effectiveMode == AdhanSoundMode.SILENT) {
                                        AdhanSoundMode.ADHAN_CHIME
                                    } else {
                                        effectiveMode
                                    }
                                    viewModel.previewAdhanSound(listenMode, settings.muezzinName)
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_listen_adhan_button")
                        ) {
                            Icon(
                                imageVector = if (isAudioRunning) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = if (isAudioRunning) {
                                    L10n.tr(lang, "إيقاف الأذان", "Stop Adhan", "Arrêter")
                                } else {
                                    L10n.tr(lang, "استماع للأذان", "Listen Adhan", "Écouter")
                                },
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        FilledTonalButton(
                            onClick = { showAlertPreviewDialog = true },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("home_preview_prayer_alert_button")
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = L10n.tr(lang, "معاينة التنبيه", "Preview Alert", "Aperçu"),
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (alertFeedback != null) {
                        Text(
                            text = alertFeedback!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // 4. Daily Prayer Times List (with Adhan bell + quick prayer log check)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = L10n.tr(lang, "مواقيت اليوم", "Today's Prayers", "Prières du jour"),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = when (lang) {
                        AppLanguage.AR -> settings.calcMethod.titleAr
                        AppLanguage.EN -> settings.calcMethod.titleEn
                        AppLanguage.FR -> settings.calcMethod.titleFr
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        itemsIndexed(todaySchedule.entries, key = { _, it -> it.type.key }) { index, entry ->
            val isNext = !nextPrayer.isTomorrow && nextPrayer.prayer.type == entry.type
            val adhanEnabled = entry.type.key in settings.enabledAdhanPrayers
            val loggedStatus = when (entry.type) {
                PrayerType.FAJR -> todayLog?.fajrStatus ?: "NONE"
                PrayerType.DHUHR -> todayLog?.dhuhrStatus ?: "NONE"
                PrayerType.ASR -> todayLog?.asrStatus ?: "NONE"
                PrayerType.MAGHRIB -> todayLog?.maghribStatus ?: "NONE"
                PrayerType.ISHA -> todayLog?.ishaStatus ?: "NONE"
                PrayerType.SUNRISE -> "NONE"
            }
            val rosetteStyle = IslamicRosetteStyle.entries[index % IslamicRosetteStyle.entries.size]
            val rosetteCorner = if (index % 2 == 0) OrnamentCorner.BOTTOM_END else OrnamentCorner.TOP_END

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (isNext) Color.Transparent else MaterialTheme.colorScheme.surfaceContainer,
                border = if (isNext) BorderStroke(1.5.dp, atmosphere.borderGlow)
                else BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(if (isNext) Modifier.background(atmosphere.cardTintBrush) else Modifier)
                        .islamicCornerRosette(
                            style = rosetteStyle,
                            corner = rosetteCorner,
                            tint = if (isNext) atmosphere.accent else null,
                            alpha = if (isNext) 0.28f else null,
                            radiusDp = 64.dp
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isNext) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when (entry.type) {
                                        PrayerType.FAJR -> Icons.Outlined.WbTwilight
                                        PrayerType.SUNRISE -> Icons.Outlined.WbSunny
                                        PrayerType.DHUHR -> Icons.Filled.LightMode
                                        PrayerType.ASR -> Icons.Outlined.WbCloudy
                                        PrayerType.MAGHRIB -> Icons.Outlined.NightsStay
                                        PrayerType.ISHA -> Icons.Filled.DarkMode
                                    },
                                    contentDescription = null,
                                    tint = if (isNext) MaterialTheme.colorScheme.onPrimary
                                    else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = when (lang) {
                                        AppLanguage.AR -> entry.type.nameAr
                                        AppLanguage.EN -> entry.type.nameEn
                                        AppLanguage.FR -> entry.type.nameFr
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isNext) MaterialTheme.colorScheme.onPrimaryContainer
                                    else MaterialTheme.colorScheme.onSurface
                                )
                                if (settings.travelModeEnabled && (entry.type == PrayerType.DHUHR || entry.type == PrayerType.ASR || entry.type == PrayerType.ISHA)) {
                                    Text(
                                        text = L10n.tr(lang, "قصر: ركعتان للمسافر", "Travel Qasr: 2 Rak'ahs", "Voyage : 2 Rak'ats"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                } else if (isNext) {
                                    val remSecs = nextPrayer.remainingMillis / 1000L
                                    val remHrs = remSecs / 3600L
                                    val remMins = (remSecs % 3600L) / 60L
                                    Text(
                                        text = L10n.tr(
                                            lang,
                                            "الصلاة القادمة • متبقي ${remHrs}س ${remMins}د",
                                            "Up next • ${remHrs}h ${remMins}m left",
                                            "Prochaine • ${remHrs}h ${remMins}m"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = entry.formatted24h(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isNext) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                            if (entry.type.isObligatory) {
                                IconButton(
                                    onClick = {
                                        val nextStatus = when (loggedStatus) {
                                            "NONE" -> "ON_TIME"
                                            "ON_TIME" -> "MOSQUE"
                                            else -> "NONE"
                                        }
                                        viewModel.updatePrayerStatus(viewModel.todayDateKey, entry.type, nextStatus)
                                    },
                                    modifier = Modifier.testTag("log_prayer_${entry.type.key}")
                                ) {
                                    Icon(
                                        imageVector = when (loggedStatus) {
                                            "MOSQUE" -> Icons.Filled.Mosque
                                            "ON_TIME", "LATE" -> Icons.Filled.CheckCircle
                                            else -> Icons.Outlined.RadioButtonUnchecked
                                        },
                                        contentDescription = L10n.tr(lang, "تسجيل أداء الصلاة", "Log prayer", "Enregistrer prière"),
                                        tint = if (loggedStatus != "NONE") MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    viewModel.togglePrayerAdhan(entry.type)
                                },
                                modifier = Modifier.testTag("adhan_toggle_${entry.type.key}")
                            ) {
                                Icon(
                                    imageVector = if (adhanEnabled) Icons.Filled.NotificationsActive else Icons.Outlined.NotificationsOff,
                                    contentDescription = L10n.tr(lang, "تبديل تنبيه الأذان", "Toggle Adhan alert", "Activer Adhan"),
                                    tint = if (adhanEnabled) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    if (isNext) {
                        LinearProgressIndicator(
                            progress = { nextPrayer.elapsedFraction },
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 14.dp, bottom = 10.dp)
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .testTag("next_prayer_row_progress_bar")
                        )
                    }
                }
            }
        }

        // 5. Daily Verse & Spiritual Highlight Card (CM-008)
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                border = BorderStroke(1.dp, atmosphere.borderGlow.copy(alpha = 0.42f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(atmosphere.cardTintBrush)
                        .islamicCornerRosette(
                            style = IslamicRosetteStyle.ROYAL_TWELVE_STAR,
                            corner = OrnamentCorner.TOP_END,
                            tint = atmosphere.accent,
                            alpha = 0.26f,
                            radiusDp = 96.dp
                        )
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = L10n.tr(lang, "إشراقة اليوم", "Daily Reflection", "Pensée du jour"),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                    Text(
                        text = dailyHighlight.first,
                        fontFamily = AmiriFontFamily,
                        fontSize = 22.sp,
                        lineHeight = 36.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = dailyHighlight.second,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
        }
            }
        }
    }

    // Interactive Prayer & Adhan Time Alert Preview Modal
    if (showAlertPreviewDialog) {
        val activeSoundMode = if (settings.silentPrayerMode) AdhanSoundMode.SILENT else settings.adhanSoundMode
        PrayerAlertPreviewDialog(
            todaySchedule = todaySchedule,
            initialPrayerType = nextPrayer.prayer.type,
            cityName = if (lang == AppLanguage.AR) settings.cityNameAr else settings.cityNameEn,
            muezzinName = settings.muezzinName,
            activeSoundMode = activeSoundMode,
            preAlertMinutes = settings.preAlertMinutes,
            playbackState = adhanPlaybackState,
            accentPalette = settings.accentPalette,
            lang = lang,
            onPlayPreviewAudio = { mode, voice ->
                viewModel.startAdhanPreviewForce(mode, voice)
            },
            onStopAudio = {
                viewModel.stopAdhanSound()
            },
            onSeekAudio = { posMs ->
                viewModel.seekAdhanSound(posMs)
            },
            onSendRealNotification = { entry, isPre ->
                requestOrTestPrayerAlert(entry, isPreAlert = isPre)
            },
            onOpenFullScreenAlert = { entry, isPre ->
                viewModel.openFullScreenPrayerAlert(entry, isPre)
            },
            onScheduleBackgroundAlertTest = { entry, isPre ->
                viewModel.scheduleBackgroundAlertTest(entry, 5, isPreAlert = isPre)
            },
            onDismiss = {
                showAlertPreviewDialog = false
            }
        )
    }

    // City Picker Sheet with Live Worldwide Search Service & Full User Customization
    if (showCitySheet) {
        CitySelectionSheet(
            viewModel = viewModel,
            settings = settings,
            lang = lang,
            onRequestGps = {
                val hasPerm = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (hasPerm) fetchDeviceGps()
                else locationPermissionLauncher.launch(
                    arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                )
            },
            onDismiss = { showCitySheet = false }
        )
    }

    // Monthly & Yearly Prayer Schedule Sheet (PR-012, PR-013)
    if (showMonthlySheet) {
        val nowCal = Calendar.getInstance()
        var selectedMonth by remember { mutableIntStateOf(nowCal.get(Calendar.MONTH) + 1) }
        val selectedYear = nowCal.get(Calendar.YEAR)
        val monthRows = remember(settings, selectedMonth, selectedYear) {
            viewModel.computeMonthlySchedule(settings, selectedYear, selectedMonth)
        }
        ModalBottomSheet(onDismissRequest = { showMonthlySheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .heightIn(max = 560.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = L10n.tr(lang, "الجدول الشهري والسنوي ($selectedYear)", "Monthly / Yearly Table ($selectedYear)", "Calendrier ($selectedYear)"),
                        style = MaterialTheme.typography.titleLarge
                    )
                    Row {
                        IconButton(onClick = { selectedMonth = if (selectedMonth <= 1) 12 else selectedMonth - 1 }) {
                            Icon(Icons.Filled.ChevronLeft, contentDescription = "Prev month")
                        }
                        Text("$selectedMonth", modifier = Modifier.align(Alignment.CenterVertically), style = MaterialTheme.typography.titleMedium)
                        IconButton(onClick = { selectedMonth = if (selectedMonth >= 12) 1 else selectedMonth + 1 }) {
                            Icon(Icons.Filled.ChevronRight, contentDescription = "Next month")
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(10.dp))
                        .padding(vertical = 8.dp, horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(L10n.tr(lang, "اليوم", "Day", "Jour"), style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(34.dp))
                    Text(L10n.tr(lang, "فجر", "Fajr", "Fajr"), style = MaterialTheme.typography.labelSmall)
                    Text(L10n.tr(lang, "ظهر", "Dhuhr", "Dhouhr"), style = MaterialTheme.typography.labelSmall)
                    Text(L10n.tr(lang, "عصر", "Asr", "Asr"), style = MaterialTheme.typography.labelSmall)
                    Text(L10n.tr(lang, "مغرب", "Magh", "Magh"), style = MaterialTheme.typography.labelSmall)
                    Text(L10n.tr(lang, "عشاء", "Isha", "Icha"), style = MaterialTheme.typography.labelSmall)
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(monthRows) { row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(row.dateKey.takeLast(2), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, modifier = Modifier.width(34.dp))
                            Text(row.entryFor(PrayerType.FAJR).formatted24h(), style = MaterialTheme.typography.bodySmall)
                            Text(row.entryFor(PrayerType.DHUHR).formatted24h(), style = MaterialTheme.typography.bodySmall)
                            Text(row.entryFor(PrayerType.ASR).formatted24h(), style = MaterialTheme.typography.bodySmall)
                            Text(row.entryFor(PrayerType.MAGHRIB).formatted24h(), style = MaterialTheme.typography.bodySmall)
                            Text(row.entryFor(PrayerType.ISHA).formatted24h(), style = MaterialTheme.typography.bodySmall)
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.15f))
                    }
                }
            }
        }
    }
}
