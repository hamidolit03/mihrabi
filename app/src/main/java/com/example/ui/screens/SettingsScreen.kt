package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.DisposableEffect
import com.example.data.local.AdhanSoundMode
import com.example.data.local.AlertDisplayBehavior
import com.example.domain.AsrJuristicMethod
import com.example.domain.CalculationMethod
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerTimeEntry
import com.example.domain.PrayerType
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.notifications.AdhanReminderScheduler
import com.example.ui.components.AdhanListeningStudioSection
import com.example.ui.components.IslamicAlertTone
import com.example.ui.components.IslamicConfirmDialog
import com.example.ui.components.IslamicValueSlider
import com.example.ui.components.MihrabSegmentOption
import com.example.ui.components.MihrabSegmentedSwitch
import com.example.ui.components.PrayerAlertPreviewDialog
import com.example.ui.components.RateAppDialog
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.rememberDayTimeAtmosphere
import com.example.viewmodel.MihrabViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MihrabViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val adhanPlaybackState by viewModel.adhanPlaybackState.collectAsStateWithLifecycle()
    val lang = settings.language

    var showCloudPanel by remember { mutableStateOf(false) }
    var showSilentModeConfirm by remember { mutableStateOf(false) }
    var showAlertPreviewDialog by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }
    var expandCalcMethods by remember { mutableStateOf(false) }
    var expandManualOffsets by remember { mutableStateOf(false) }
    var expandPerPrayerAlerts by remember { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasNotificationPermission by remember {
        mutableStateOf(AdhanReminderScheduler.hasNotificationPermission(context))
    }
    var canUseFullScreenAlert by remember {
        mutableStateOf(AdhanReminderScheduler.canUseFullScreenAlert(context))
    }
    var canScheduleExactAlarms by remember {
        mutableStateOf(AdhanReminderScheduler.canScheduleExactAlarms(context))
    }
    var pendingTestEntry by remember { mutableStateOf<PrayerTimeEntry?>(null) }
    var pendingTestIsPreAlert by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasNotificationPermission = AdhanReminderScheduler.hasNotificationPermission(context)
                canUseFullScreenAlert = AdhanReminderScheduler.canUseFullScreenAlert(context)
                canScheduleExactAlarms = AdhanReminderScheduler.canScheduleExactAlarms(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.stopAdhanSound()
        }
    }

    val todaySchedule = remember(settings, nowMillis / 60_000L) {
        viewModel.computeScheduleForOffset(settings, 0)
    }
    val tomorrowSchedule = remember(settings, nowMillis / 60_000L) {
        viewModel.computeScheduleForOffset(settings, 1)
    }
    val nextPrayer = remember(nowMillis, todaySchedule, tomorrowSchedule) {
        PrayerTimeCalculator.findNextPrayer(nowMillis, todaySchedule, tomorrowSchedule)
    }
    val isDarkSurface = settings.themeMode == ThemeMode.DARK ||
        (settings.themeMode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    val atmosphere = rememberDayTimeAtmosphere(
        nowMillis = nowMillis,
        todaySchedule = todaySchedule,
        isDarkSurface = isDarkSurface
    )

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
        } else if (hasNotificationPermission) {
            viewModel.showIslamicAlert(
                title = L10n.tr(lang, "تم تفعيل خدمة إشعارات الصلاة", "Prayer Notifications Enabled", "Notifications activées"),
                message = L10n.tr(
                    lang,
                    "ستصلك التنبيهات الصوتية عند دخول وقت كل صلاة بإذن الله.",
                    "You will receive local alerts & audio at every prayer.",
                    "Vous recevrez les alertes sonores à chaque prière."
                ),
                badgeText = L10n.tr(lang, "تفعيل خدمة", "Service Enabled", "Service activé"),
                tone = IslamicAlertTone.ENABLED
            )
        } else {
            pendingTestEntry = null
            viewModel.showIslamicAlert(
                title = L10n.tr(lang, "خدمة الإشعارات غير مفعّلة", "Notifications Permission Needed", "Autorisation requise"),
                message = L10n.tr(
                    lang,
                    "يرجى السماح بالإشعارات لتلقي تنبيهات دخول وقت الصلاة.",
                    "Please allow notifications to receive prayer alerts.",
                    "Veuillez autoriser les notifications."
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
            viewModel.syncOngoingCountdownBar()
            viewModel.triggerTestPrayerAlert(entry, isPreAlert = isPreAlert)
        }
    }

    if (showCloudPanel) {
        BackHandler { showCloudPanel = false }
        CloudSyncAndKhatmScreen(
            viewModel = viewModel,
            initialSection = 0,
            onBack = { showCloudPanel = false }
        )
        return
    }

    BackHandler { onBack() }

    val activeSoundMode = if (settings.silentPrayerMode) AdhanSoundMode.SILENT else settings.adhanSoundMode

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dedicated_settings_screen")
    ) {
        TopAppBar(
            title = {
                Column {
                    Text(
                        text = L10n.tr(lang, "الإعدادات", "Settings", "Paramètres"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = L10n.tr(lang, "المواقيت، الأذان، المظهر والمزامنة", "Prayer, Adhan, Appearance & Sync", "Horaires, Adhan, Thème & Cloud"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            navigationIcon = {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = L10n.tr(lang, "رجوع", "Back", "Retour")
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Cloud Sync & Backup Card
            item {
                Card(
                    onClick = { showCloudPanel = true },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_cloud_sync_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CloudSync,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = L10n.tr(lang, "المزامنة السحابية والنسخ الاحتياطي", "Cloud Sync & Backup", "Synchronisation Cloud"),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = L10n.tr(lang, "اختياري بالكامل • حفظ سجلات العبادات والختمات عبر Google", "Optional • Sync worship logs, bookmarks & Khatm via Google", "Optionnel • Sauvegarde via Google"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            // 2. Prayer Notifications & Adhan Audio Section
            item {
                SettingsSectionHeader(
                    icon = Icons.Filled.NotificationsActive,
                    title = L10n.tr(lang, "إشعارات الصلاة والتنبيهات الصوتية", "Prayer Notifications & Audio", "Alertes & Audio de Prière")
                )
            }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (!hasNotificationPermission) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = L10n.tr(lang, "إذن الإشعارات غير مفعّل بعد", "Notifications permission not granted", "Autorisation requise"),
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.weight(1f)
                                    )
                                    FilledTonalButton(
                                        onClick = {
                                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            } else {
                                                hasNotificationPermission = true
                                            }
                                        },
                                        modifier = Modifier.testTag("settings_enable_notifications_btn")
                                    ) {
                                        Text(L10n.tr(lang, "تفعيل", "Enable", "Activer"))
                                    }
                                }
                            }
                        }

                        // Background Full-Screen Adhan Alert Readiness Card
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("fullscreen_background_alert_readiness_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PhoneAndroid,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = L10n.tr(
                                            lang,
                                            "سلوك عرض تنبيهات الأذان والتذكير المسبق",
                                            "Adhan & Pre-Prayer Display Behavior",
                                            "Affichage des alertes Adhan et rappel"
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }

                                val behaviorOptions = listOf(
                                    AlertDisplayBehavior.SMART_ADAPTIVE,
                                    AlertDisplayBehavior.ALWAYS_FULL_SCREEN,
                                    AlertDisplayBehavior.COMPACT_BANNER_ONLY
                                )
                                MihrabSegmentedSwitch(
                                    options = behaviorOptions.map { mode ->
                                        MihrabSegmentOption(
                                            label = L10n.tr(lang, mode.labelAr, mode.labelEn, mode.labelFr),
                                            testTag = "settings_alert_mode_${mode.key.lowercase()}"
                                        )
                                    },
                                    selectedIndex = behaviorOptions.indexOf(settings.alertDisplayBehavior).coerceAtLeast(0),
                                    onSelect = { idx ->
                                        viewModel.setAlertDisplayBehavior(behaviorOptions[idx])
                                    }
                                )

                                Text(
                                    text = when (settings.alertDisplayBehavior) {
                                        AlertDisplayBehavior.SMART_ADAPTIVE -> L10n.tr(
                                            lang,
                                            "يفتح بملء الشاشة عند قفل الهاتف أو عدم استخدام تطبيق آخر، ويظهر كإشعار مصغّر بتصميم محرابي أثناء استخدام التطبيقات مع زر «ملء الشاشة».",
                                            "Opens full-screen when locked or idle; appears as a compact Mihrabi banner while using other apps with a one-tap Full-Screen button.",
                                            "Plein écran si verrouillé ou inactif ; bannière compacte Mihrabi dans les apps avec bouton Plein écran."
                                        )
                                        AlertDisplayBehavior.ALWAYS_FULL_SCREEN -> L10n.tr(
                                            lang,
                                            "يمنح الأولوية لفتح واجهة التنبيه بملء الشاشة للأذان والتذكير المسبق، وتبقى إشعارات الشريط متوافقة مع لون وتصميم التطبيق.",
                                            "Prioritizes full-screen alerts for both Adhan and pre-prayer reminders, with theme-matched shade notifications.",
                                            "Priorise l'écran complet pour l'Adhan et les rappels avec notifications assorties au thème."
                                        )
                                        AlertDisplayBehavior.COMPACT_BANNER_ONLY -> L10n.tr(
                                            lang,
                                            "تظهر جميع التنبيهات كإشعارات مصغّرة بتصميم محرابي دون فتح الشاشة تلقائياً، مع زر «ملء الشاشة» متى أردت.",
                                            "Shows compact Mihrabi banners only without auto-opening full screen; tap Full Screen anytime.",
                                            "Affiche uniquement des bannières compactes Mihrabi avec option Plein écran."
                                        )
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                if (settings.alertDisplayBehavior != AlertDisplayBehavior.COMPACT_BANNER_ONLY) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = L10n.tr(
                                                lang,
                                                "ملء الشاشة عند وقت الأذان",
                                                "Full-screen at Adhan time",
                                                "Plein écran à l'Adhan"
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Switch(
                                            checked = settings.fullScreenOnAdhan,
                                            onCheckedChange = { checked ->
                                                viewModel.setFullScreenAlertTargets(
                                                    onAdhan = checked,
                                                    onPreAlert = settings.fullScreenOnPreAlert
                                                )
                                            },
                                            modifier = Modifier.testTag("settings_fullscreen_adhan_switch")
                                        )
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = L10n.tr(
                                                lang,
                                                "ملء الشاشة للتذكير قبل الأذان",
                                                "Full-screen for pre-prayer alert",
                                                "Plein écran avant la prière"
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Switch(
                                            checked = settings.fullScreenOnPreAlert,
                                            onCheckedChange = { checked ->
                                                viewModel.setFullScreenAlertTargets(
                                                    onAdhan = settings.fullScreenOnAdhan,
                                                    onPreAlert = checked
                                                )
                                            },
                                            modifier = Modifier.testTag("settings_fullscreen_prealert_switch")
                                        )
                                    }
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                                // Persistent Next-Prayer Remaining Time Bar Toggle
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(end = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = L10n.tr(
                                                lang,
                                                "شريط الوقت المتبقي في شريط الإشعارات",
                                                "Notification Shade Remaining-Time Bar",
                                                "Barre du temps restant dans les notifications"
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = L10n.tr(
                                                lang,
                                                "يعرض شريطاً دائماً بتصميم محرابي مع عدّاد مباشر وشريط تقدم للصلاة القادمة",
                                                "Persistent silent Mihrabi bar with live countdown & progress bar until next prayer",
                                                "Barre silencieuse Mihrabi avec compte à rebours et progression en direct"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = settings.showOngoingCountdownBar,
                                        onCheckedChange = { checked ->
                                            if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                !AdhanReminderScheduler.hasNotificationPermission(context)
                                            ) {
                                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                            }
                                            viewModel.setShowOngoingCountdownBar(checked)
                                        },
                                        modifier = Modifier.testTag("settings_ongoing_countdown_bar_switch")
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f))

                                // 1. Lockscreen Full-Screen Intent Readiness
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (canUseFullScreenAlert) Icons.Filled.CheckCircle else Icons.Filled.Fullscreen,
                                            contentDescription = null,
                                            tint = if (canUseFullScreenAlert) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (canUseFullScreenAlert) {
                                                L10n.tr(lang, "واجهة الأذان الكاملة فوق شاشة القفل: مفعّلة", "Lockscreen Full-Screen Alert: Ready", "Écran verrouillé : Activé")
                                            } else {
                                                L10n.tr(lang, "اسمح بظهور واجهة الأذان على كامل الشاشة", "Allow Full-Screen Adhan Alerts", "Autoriser les alertes plein écran")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!canUseFullScreenAlert) {
                                        FilledTonalButton(
                                            onClick = {
                                                runCatching {
                                                    context.startActivity(
                                                        AdhanReminderScheduler.createFullScreenIntentSettingsIntent(context)
                                                    )
                                                }
                                            },
                                            modifier = Modifier.testTag("settings_enable_fullscreen_intent_btn")
                                        ) {
                                            Text(L10n.tr(lang, "تفعيل", "Enable", "Activer"))
                                        }
                                    }
                                }

                                // 2. Exact Alarm Readiness
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (canScheduleExactAlarms) Icons.Filled.CheckCircle else Icons.Filled.Schedule,
                                            contentDescription = null,
                                            tint = if (canScheduleExactAlarms) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (canScheduleExactAlarms) {
                                                L10n.tr(lang, "دقة انطلاق الأذان في الخلفية: مفعّلة", "Exact Background Alarm Timing: Ready", "Horaires exacts en arrière-plan : Activé")
                                            } else {
                                                L10n.tr(lang, "فعّل المنبّهات الدقيقة لضمان التوقيت التام", "Enable Exact Alarms for accurate Adhan", "Activer les alarmes exactes")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (!canScheduleExactAlarms) {
                                        FilledTonalButton(
                                            onClick = {
                                                runCatching {
                                                    context.startActivity(
                                                        AdhanReminderScheduler.createExactAlarmSettingsIntent(context)
                                                    )
                                                }
                                            },
                                            modifier = Modifier.testTag("settings_enable_exact_alarms_btn")
                                        ) {
                                            Text(L10n.tr(lang, "تفعيل", "Enable", "Activer"))
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { viewModel.openFullScreenPrayerAlert(nextPrayer.prayer) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("settings_open_fullscreen_adhan_now_btn")
                                    ) {
                                        Icon(Icons.Filled.Fullscreen, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = L10n.tr(lang, "فتح الشاشة الآن", "Open Now", "Ouvrir"),
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    }
                                    FilledTonalButton(
                                        onClick = { viewModel.scheduleBackgroundAlertTest(nextPrayer.prayer, 5) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("settings_test_background_5s_btn")
                                    ) {
                                        Icon(Icons.Filled.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = L10n.tr(lang, "اختبار بعد 5 ث", "Test in 5s", "Test 5s"),
                                            style = MaterialTheme.typography.labelMedium,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }

                        AdhanListeningStudioSection(
                            selectedMuezzinName = settings.muezzinName,
                            activeSoundMode = activeSoundMode,
                            playbackState = adhanPlaybackState,
                            lang = lang,
                            onSelectMuezzin = { voice ->
                                viewModel.setAdhanOptions(settings.preAlertMinutes, voice, settings.silentPrayerMode)
                            },
                            onSelectSoundMode = { mode ->
                                viewModel.setAdhanSoundMode(mode)
                            },
                            onPreviewMuezzin = { mode, voice ->
                                viewModel.previewAdhanSound(mode, voice)
                            },
                            onSeekAudio = { posMs ->
                                viewModel.seekAdhanSound(posMs)
                            },
                            onStopAudio = {
                                viewModel.stopAdhanSound()
                            },
                            onOpenAlertPreview = {
                                showAlertPreviewDialog = true
                            },
                            onSendRealTestNotification = {
                                requestOrTestPrayerAlert(nextPrayer.prayer)
                            }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                        IslamicValueSlider(
                            label = L10n.tr(lang, "التذكير المسبق قبل الصلاة", "Pre-alert before prayer", "Rappel avant prière"),
                            value = settings.preAlertMinutes,
                            valueRange = 0..45,
                            step = 5,
                            valueFormatter = { v ->
                                if (v == 0) L10n.tr(lang, "إيقاف", "Off", "Désactivé")
                                else L10n.tr(lang, "$v دقيقة", "$v min", "$v min")
                            },
                            minLabel = L10n.tr(lang, "إيقاف", "0", "0"),
                            maxLabel = L10n.tr(lang, "45 د", "45m", "45m"),
                            onValueChange = {},
                            onValueChangeFinished = { mins ->
                                viewModel.setAdhanOptions(mins, settings.muezzinName, settings.silentPrayerMode)
                            },
                            sliderTestTag = "settings_pre_alert_slider"
                        )

                        if (settings.preAlertMinutes > 0) {
                            FilledTonalButton(
                                onClick = { requestOrTestPrayerAlert(nextPrayer.prayer, isPreAlert = true) },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_test_pre_alert_notification_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.NotificationsActive,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = L10n.tr(
                                        lang,
                                        "تجربة إشعار التذكير قبل الصلاة (${settings.preAlertMinutes} د)",
                                        "Test Pre-Prayer Notification (${settings.preAlertMinutes}m)",
                                        "Tester le rappel avant prière (${settings.preAlertMinutes}m)"
                                    ),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = L10n.tr(lang, "وضع صامت مخصص للصلاة", "Silent prayer alert mode", "Mode silencieux prière"),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = L10n.tr(lang, "كتم الصوت والإبقاء على الإشعار المرئي فقط", "Mute sound and show visual alert only", "Couper le son uniquement"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = settings.silentPrayerMode,
                                onCheckedChange = { silent ->
                                    if (silent) showSilentModeConfirm = true
                                    else viewModel.setAdhanOptions(settings.preAlertMinutes, settings.muezzinName, false)
                                },
                                modifier = Modifier.testTag("silent_prayer_mode_switch")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                        // Per-prayer alert toggles (expandable)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { expandPerPrayerAlerts = !expandPerPrayerAlerts }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = L10n.tr(lang, "تخصيص التنبيه لكل صلاة", "Per-Prayer Alert Toggles", "Alertes par prière"),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = if (expandPerPrayerAlerts) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null
                            )
                        }
                        AnimatedVisibility(visible = expandPerPrayerAlerts) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                PrayerType.entries.forEach { pType ->
                                    val enabled = pType.key in settings.enabledAdhanPrayers
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (enabled) Icons.Filled.NotificationsActive else Icons.Outlined.NotificationsOff,
                                                contentDescription = null,
                                                tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Text(L10n.tr(lang, pType.nameAr, pType.nameEn, pType.nameFr))
                                        }
                                        Switch(
                                            checked = enabled,
                                            onCheckedChange = { viewModel.togglePrayerAdhan(pType) },
                                            modifier = Modifier.testTag("settings_prayer_alert_${pType.key}")
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Prayer Calculation, Travel & Hijri Section
            item {
                SettingsSectionHeader(
                    icon = Icons.Filled.Schedule,
                    title = L10n.tr(lang, "حساب مواقيت الصلاة والتقويم", "Prayer Calculation & Calendar", "Calcul des horaires & Calendrier")
                )
            }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Travel Mode toggle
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
                                Icon(Icons.Filled.Flight, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                                Column {
                                    Text(
                                        text = L10n.tr(lang, "وضع السفر (رخصة القصر)", "Travel Mode (Qasr)", "Mode Voyage (Qasr)"),
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Text(
                                        text = L10n.tr(lang, "تذكير بقصر الصلوات الرباعية أثناء السفر", "Show 2-Rak'ah Qasr hints while traveling", "Rappels de Qasr en voyage"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Switch(
                                checked = settings.travelModeEnabled,
                                onCheckedChange = { viewModel.setTravelMode(it) },
                                modifier = Modifier.testTag("settings_travel_mode_switch")
                            )
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                        // Calculation Method (expandable)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { expandCalcMethods = !expandCalcMethods }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = L10n.tr(lang, "طريقة الحساب الفلكي", "Calculation Method", "Méthode de calcul"),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = L10n.tr(lang, settings.calcMethod.titleAr, settings.calcMethod.titleEn, settings.calcMethod.titleFr),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = if (expandCalcMethods) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null
                            )
                        }
                        AnimatedVisibility(visible = expandCalcMethods) {
                            Column {
                                CalculationMethod.entries.forEach { method ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(10.dp))
                                            .clickable { viewModel.setCalculationMethod(method) }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = settings.calcMethod == method,
                                            onClick = { viewModel.setCalculationMethod(method) }
                                        )
                                        Text(
                                            text = L10n.tr(lang, method.titleAr, method.titleEn, method.titleFr),
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                        // Asr Juristic Method
                        Text(
                            text = L10n.tr(lang, "مذهب صلاة العصر", "Asr Juristic Method", "École juridique (Asr)"),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        AsrJuristicMethod.entries.forEach { m ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { viewModel.setAsrMethod(m) }
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = settings.asrMethod == m, onClick = { viewModel.setAsrMethod(m) })
                                Text(L10n.tr(lang, m.titleAr, m.titleEn, m.titleFr), style = MaterialTheme.typography.bodyMedium)
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                        // Hijri Offset Slider
                        IslamicValueSlider(
                            label = L10n.tr(lang, "تعديل رؤية الهلال (أيام)", "Hijri Sighting Offset", "Ajustement Hégirien"),
                            value = settings.hijriOffset,
                            valueRange = -2..2,
                            step = 1,
                            valueFormatter = { v ->
                                val unit = L10n.tr(lang, "يوم", "d", "j")
                                if (v > 0) "+$v $unit" else "$v $unit"
                            },
                            minLabel = "-2",
                            centerLabel = "0",
                            maxLabel = "+2",
                            onValueChange = {},
                            onValueChangeFinished = { offset -> viewModel.setHijriOffset(offset) },
                            sliderTestTag = "settings_hijri_offset_slider"
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                        // Manual Offsets (expandable)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { expandManualOffsets = !expandManualOffsets }
                                .padding(vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = L10n.tr(lang, "التعديل اليدوي للمواقيت (دقائق)", "Manual Prayer Offsets (min)", "Ajustements manuels (min)"),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Icon(
                                imageVector = if (expandManualOffsets) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null
                            )
                        }
                        AnimatedVisibility(visible = expandManualOffsets) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                PrayerType.entries.forEach { pType ->
                                    val cur = when (pType) {
                                        PrayerType.FAJR -> settings.offsets.fajr
                                        PrayerType.SUNRISE -> settings.offsets.sunrise
                                        PrayerType.DHUHR -> settings.offsets.dhuhr
                                        PrayerType.ASR -> settings.offsets.asr
                                        PrayerType.MAGHRIB -> settings.offsets.maghrib
                                        PrayerType.ISHA -> settings.offsets.isha
                                    }
                                    IslamicValueSlider(
                                        label = L10n.tr(lang, pType.nameAr, pType.nameEn, pType.nameFr),
                                        value = cur,
                                        valueRange = -30..30,
                                        step = 1,
                                        valueFormatter = { v ->
                                            val unit = L10n.tr(lang, "د", "m", "min")
                                            if (v > 0) "+$v $unit" else "$v $unit"
                                        },
                                        minLabel = "-30",
                                        centerLabel = "0",
                                        maxLabel = "+30",
                                        onValueChange = {},
                                        onValueChangeFinished = { mins -> viewModel.setPrayerOffset(pType, mins) },
                                        sliderTestTag = "settings_offset_slider_${pType.key}"
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Language, Appearance & Typography Section
            item {
                SettingsSectionHeader(
                    icon = Icons.Filled.Palette,
                    title = L10n.tr(lang, "اللغة والمظهر والتخصيص", "Language & Appearance", "Langue & Apparence")
                )
            }
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(L10n.tr(lang, "لغة التطبيق", "App Language", "Langue"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AppLanguage.entries.forEach { l ->
                                FilterChip(
                                    selected = settings.language == l,
                                    onClick = { viewModel.setLanguage(l) },
                                    label = { Text(l.nativeLabel) },
                                    modifier = Modifier.testTag("lang_${l.code}")
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                        Text(L10n.tr(lang, "المظهر (الليلي / النهاري)", "Appearance", "Thème"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                ThemeMode.SYSTEM to L10n.tr(lang, "النظام", "System", "Système"),
                                ThemeMode.LIGHT to L10n.tr(lang, "نهاري", "Light", "Clair"),
                                ThemeMode.DARK to L10n.tr(lang, "ليلي", "Dark", "Sombre")
                            ).forEach { (mode, label) ->
                                FilterChip(
                                    selected = settings.themeMode == mode,
                                    onClick = { viewModel.setThemeMode(mode) },
                                    label = { Text(label) }
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                        Text(L10n.tr(lang, "تخصيص الألوان", "Color Theme", "Couleurs"), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                listOf(
                                    AccentPalette.EMERALD to L10n.tr(lang, "زمردي", "Emerald", "Émeraude"),
                                    AccentPalette.SAPPHIRE to L10n.tr(lang, "أزرق ملكي", "Sapphire", "Saphir"),
                                    AccentPalette.GOLD to L10n.tr(lang, "ذهبي صحراوي", "Desert Gold", "Or"),
                                    AccentPalette.OLIVE to L10n.tr(lang, "زيتوني", "Olive", "Olive")
                                )
                            ) { (palette, label) ->
                                FilterChip(
                                    selected = settings.accentPalette == palette,
                                    onClick = { viewModel.setAccentPalette(palette) },
                                    label = { Text(label) }
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                        Text(
                            text = L10n.tr(
                                lang,
                                "حجم الخط (${(settings.fontScale * 100).toInt()}%)",
                                "Font Size (${(settings.fontScale * 100).toInt()}%)",
                                "Taille police (${(settings.fontScale * 100).toInt()}%)"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Slider(
                            value = settings.fontScale,
                            onValueChange = { viewModel.setFontScale(it) },
                            valueRange = 0.85f..1.30f,
                            steps = 8
                        )
                    }
                }
            }

            // 5. Rate Mihrabi Card
            item {
                val starGold = Color(0xFFD29A2B)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_rate_app_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = null,
                                    tint = starGold,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    text = L10n.tr(
                                        lang,
                                        "تقييم تطبيق محرابي",
                                        "Rate Mihrabi App",
                                        "Évaluer Mihrabi"
                                    ),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                for (i in 1..5) {
                                    val filled = settings.appRatingStars == 0 || i <= settings.appRatingStars
                                    Icon(
                                        imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarOutline,
                                        contentDescription = null,
                                        tint = if (filled) starGold else MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (settings.appRatingStars in 1..5) {
                                L10n.tr(
                                    lang,
                                    "تقييمك المحفوظ: ★ ${settings.appRatingStars}/5 — شكراً لدعمك! يمكنك تحديث تقييمك أو نشره على Google Play في أي وقت.",
                                    "Saved rating: ★ ${settings.appRatingStars}/5 — Thank you! Update or share your review on Google Play anytime.",
                                    "Note enregistrée : ★ ${settings.appRatingStars}/5 — Merci ! Vous pouvez mettre à jour ou publier sur Google Play."
                                )
                            } else {
                                L10n.tr(
                                    lang,
                                    "هل نال «محرابي» إعجابك؟ تقييمك الصادق يساعد الآخرين في اكتشاف تطبيق عبادة مجاني وخالٍ من الإعلانات.",
                                    "Enjoying Mihrabi? Your honest rating helps others discover a free, ad-free worship companion.",
                                    "Vous appréciez Mihrabi ? Votre avis aide d'autres utilisateurs à le découvrir."
                                )
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = { showRateDialog = true },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_rate_app_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (settings.appRatingStars in 1..5) {
                                    L10n.tr(lang, "تحديث التقييم أو التقييم على المتجر", "Update or Rate on Play Store", "Modifier ou noter")
                                } else {
                                    L10n.tr(lang, "قيّم التطبيق الآن", "Rate App Now", "Évaluer maintenant")
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // 6. Privacy & Values Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Text(
                                text = L10n.tr(lang, "مبادئ تطبيق محرابي والخصوصية", "Mihrabi Privacy & Values", "Principes & Confidentialité"),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            text = L10n.tr(
                                lang,
                                "• خالٍ من الإعلانات بالكامل.\n• يعمل دون اتصال للعبادات والمواقيت الأساسية.\n• لا يفرض تسجيل الدخول للخدمات اليومية.\n• يمكنك حذف بياناتك السحابية في أي وقت.",
                                "• 100% Ad-Free.\n• Offline-first for core prayers & worship.\n• No forced sign-in for daily use.\n• Full control to delete cloud data anytime.",
                                "• 100 % sans publicité.\n• Hors ligne pour les prières et invocations.\n• Connexion totalement optionnelle."
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showAlertPreviewDialog) {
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

    if (showRateDialog) {
        RateAppDialog(
            lang = lang,
            atmosphere = atmosphere,
            savedStars = settings.appRatingStars,
            onSaveRating = { stars, openedStore ->
                viewModel.saveAppRating(stars, openedStore)
            },
            onDismiss = { showRateDialog = false }
        )
    }

    if (showSilentModeConfirm) {
        IslamicConfirmDialog(
            title = L10n.tr(lang, "تفعيل الوضع الصامت للصلوات؟", "Enable Silent Prayer Mode?", "Activer le mode silencieux ?"),
            message = L10n.tr(
                lang,
                "سيتم تعطيل التنبيه الصوتي للأذان عند دخول أوقات الصلاة مع الإبقاء على الإشعارات البصرية فقط.",
                "Audible Adhan alerts will be muted at prayer times while keeping visual notifications.",
                "Le son de l'Adhan sera coupé ; seules les notifications visuelles resteront actives."
            ),
            badgeLabel = L10n.tr(lang, "تأكيد تعطيل الصوت", "Audio Mute Confirmation", "Confirmation"),
            confirmText = L10n.tr(lang, "تفعيل الصامت", "Mute Audio", "Activer"),
            cancelText = L10n.tr(lang, "إلغاء", "Cancel", "Annuler"),
            tone = IslamicAlertTone.DISABLED,
            onConfirm = {
                viewModel.setAdhanOptions(settings.preAlertMinutes, settings.muezzinName, true)
                viewModel.stopAdhanSound()
                showSilentModeConfirm = false
            },
            onDismiss = { showSilentModeConfirm = false }
        )
    }
}

@Composable
private fun SettingsSectionHeader(
    icon: ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 4.dp, start = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}
