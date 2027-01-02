package com.example.ui.components

import android.content.Intent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BrightnessAuto
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.authStateFlow
import com.example.data.content.QuranCatalog
import com.example.domain.HijriCalendarEngine
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AtmosphericSkyCanvas
import com.example.ui.theme.DayTimeAtmosphere
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.rememberDayTimeAtmosphere
import com.example.viewmodel.MihrabViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.util.Locale

private data class DrawerNavEntry(
    val route: String,
    val titleAr: String,
    val titleEn: String,
    val titleFr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeText: String? = null
)

@Composable
fun MihrabDrawerContent(
    viewModel: MihrabViewModel,
    activeRoute: String,
    onNavigate: (String) -> Unit,
    onCloseDrawer: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val worshipLogs by viewModel.worshipLogs.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val currentUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(
        initialValue = Firebase.auth.currentUser
    )
    val lang = settings.language

    var showSilentModeConfirm by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPoliciesDialog by remember { mutableStateOf(false) }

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
    val isDarkSurface = settings.themeMode == ThemeMode.DARK ||
        (settings.themeMode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    val atmosphere = rememberDayTimeAtmosphere(
        nowMillis = nowMillis,
        todaySchedule = todaySchedule,
        isDarkSurface = isDarkSurface
    )
    val todayLog = remember(worshipLogs, viewModel.todayDateKey) {
        worshipLogs.firstOrNull { it.dateKey == viewModel.todayDateKey }
    }
    val prayersDoneToday = remember(todayLog) {
        if (todayLog == null) 0
        else listOf(
            todayLog.fajrStatus,
            todayLog.dhuhrStatus,
            todayLog.asrStatus,
            todayLog.maghribStatus,
            todayLog.ishaStatus
        ).count { it != "NONE" }
    }
    val todayTasbih = todayLog?.tasbihCount ?: 0
    val lastReadSurah = remember(settings.lastReadSurah) {
        QuranCatalog.surahs.firstOrNull { it.number == settings.lastReadSurah }
            ?: QuranCatalog.surahs.first()
    }

    val coreWorshipItems = remember(lang, lastReadSurah, bookmarks.size, todayTasbih) {
        listOf(
            DrawerNavEntry(
                route = "prayer",
                titleAr = "مواقيت الصلاة والأذان",
                titleEn = "Prayer Times & Adhan",
                titleFr = "Horaires & Adhan",
                selectedIcon = Icons.Filled.Mosque,
                unselectedIcon = Icons.Outlined.Mosque
            ),
            DrawerNavEntry(
                route = "quran",
                titleAr = "القرآن الكريم والتلاوات",
                titleEn = "Holy Quran & Audio",
                titleFr = "Saint Coran & Audio",
                selectedIcon = Icons.Filled.AutoStories,
                unselectedIcon = Icons.Outlined.AutoStories,
                badgeText = if (lang == AppLanguage.AR) lastReadSurah.nameAr else lastReadSurah.nameEn
            ),
            DrawerNavEntry(
                route = "adhkar",
                titleAr = "الأذكار والأدعية اليومية",
                titleEn = "Daily Adhkar & Duas",
                titleFr = "Adhkar & Invocations",
                selectedIcon = Icons.Filled.SelfImprovement,
                unselectedIcon = Icons.Outlined.SelfImprovement
            ),
            DrawerNavEntry(
                route = "tasbih",
                titleAr = "المسبحة الإلكترونية",
                titleEn = "Electronic Tasbih",
                titleFr = "Tasbih Électronique",
                selectedIcon = Icons.Filled.TouchApp,
                unselectedIcon = Icons.Outlined.TouchApp,
                badgeText = if (todayTasbih > 0) "$todayTasbih" else null
            ),
            DrawerNavEntry(
                route = "qibla",
                titleAr = "بوصلة القبلة",
                titleEn = "Qibla Compass",
                titleFr = "Boussole Qibla",
                selectedIcon = Icons.Filled.Explore,
                unselectedIcon = Icons.Outlined.Explore
            ),
            DrawerNavEntry(
                route = "mosques",
                titleAr = "المساجد القريبة",
                titleEn = "Nearby Mosques",
                titleFr = "Mosquées proches",
                selectedIcon = Icons.Filled.LocationOn,
                unselectedIcon = Icons.Filled.LocationOn
            )
        )
    }

    val servicesItems = remember(prayersDoneToday) {
        listOf(
            DrawerNavEntry(
                route = "worship",
                titleAr = "تتبع العبادات والأهداف",
                titleEn = "Worship Tracker & Goals",
                titleFr = "Suivi des Adorations",
                selectedIcon = Icons.Filled.CheckCircle,
                unselectedIcon = Icons.Outlined.CheckCircle,
                badgeText = "$prayersDoneToday/5"
            ),
            DrawerNavEntry(
                route = "ramadan",
                titleAr = "رمضان والصيام والإمساكية",
                titleEn = "Ramadan & Fasting",
                titleFr = "Ramadan & Jeûne",
                selectedIcon = Icons.Filled.NightsStay,
                unselectedIcon = Icons.Outlined.NightsStay
            ),
            DrawerNavEntry(
                route = "calendar",
                titleAr = "التقويم الهجري والمناسبات",
                titleEn = "Hijri Calendar & Events",
                titleFr = "Calendrier Hégirien",
                selectedIcon = Icons.Filled.DateRange,
                unselectedIcon = Icons.Outlined.DateRange
            ),
            DrawerNavEntry(
                route = "hadith",
                titleAr = "الحديث والتعليم الإسلامي",
                titleEn = "Hadith & Islamic Learning",
                titleFr = "Hadiths & Éducation",
                selectedIcon = Icons.Filled.MenuBook,
                unselectedIcon = Icons.Outlined.MenuBook
            ),
            DrawerNavEntry(
                route = "zakat",
                titleAr = "حاسبة الزكاة والأدوات",
                titleEn = "Zakat Calculator & Tools",
                titleFr = "Calculateur Zakat",
                selectedIcon = Icons.Filled.Calculate,
                unselectedIcon = Icons.Outlined.Calculate
            ),
            DrawerNavEntry(
                route = "khatm",
                titleAr = "مجموعات ختم القرآن",
                titleEn = "Quran Khatm Circles",
                titleFr = "Cercles de Khatm",
                selectedIcon = Icons.Filled.Groups,
                unselectedIcon = Icons.Outlined.Groups
            ),
            DrawerNavEntry(
                route = "cloud_sync",
                titleAr = "المزامنة السحابية والنسخ",
                titleEn = "Cloud Sync & Backup",
                titleFr = "Synchronisation Cloud",
                selectedIcon = Icons.Filled.CloudDone,
                unselectedIcon = Icons.Outlined.CloudSync
            )
        )
    }

    ModalDrawerSheet(
        modifier = Modifier
            .widthIn(min = 296.dp, max = 336.dp)
            .fillMaxHeight()
            .testTag("mihrab_navigation_drawer"),
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxHeight()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            // 1. Illuminated Islamic Mihrab Hero Header with Live Countdown + Time-of-Day Sky
            item {
                DrawerHeroHeader(
                    lang = lang,
                    cityName = if (lang == AppLanguage.AR) settings.cityNameAr else settings.cityNameEn,
                    hijriDate = todayHijri.formatted(lang),
                    nextPrayer = nextPrayer,
                    atmosphere = atmosphere,
                    travelMode = settings.travelModeEnabled,
                    userDisplayName = currentUser?.displayName ?: currentUser?.email,
                    onCloudClick = {
                        onCloseDrawer()
                        onNavigate("cloud_sync")
                    },
                    onCloseDrawer = onCloseDrawer
                )
            }

            // 2. Today's Worship Mini-Dashboard Attachment
            item {
                DrawerDailySummaryStrip(
                    lang = lang,
                    prayersDone = prayersDoneToday,
                    lastSurahName = if (lang == AppLanguage.AR) lastReadSurah.nameAr else lastReadSurah.nameEn,
                    tasbihCount = todayTasbih,
                    onOpenWorship = {
                        onCloseDrawer()
                        onNavigate("worship")
                    },
                    onOpenQuran = {
                        onCloseDrawer()
                        onNavigate("quran")
                    },
                    onOpenTasbih = {
                        onCloseDrawer()
                        onNavigate("tasbih")
                    }
                )
            }

            // 3. Core Worship Section
            item {
                DrawerSectionLabel(
                    text = L10n.tr(lang, "العبادات الأساسية", "Core Worship", "Adorations")
                )
            }
            coreWorshipItems.forEach { entry ->
                item(key = "core_${entry.route}") {
                    val selected = activeRoute == entry.route
                    val label = L10n.tr(lang, entry.titleAr, entry.titleEn, entry.titleFr)
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        selected = selected,
                        onClick = {
                            onCloseDrawer()
                            onNavigate(entry.route)
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
                                contentDescription = null
                            )
                        },
                        badge = entry.badgeText?.let { badge ->
                            {
                                Surface(
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .testTag("drawer_item_${entry.route}")
                    )
                }
            }

            item {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                )
            }

            // 4. Integrated Islamic Services Section
            item {
                DrawerSectionLabel(
                    text = L10n.tr(lang, "الخدمات الإسلامية المتكاملة", "Islamic Services", "Services Islamiques")
                )
            }
            servicesItems.forEach { entry ->
                item(key = "srv_${entry.route}") {
                    val selected = activeRoute == entry.route
                    val label = L10n.tr(lang, entry.titleAr, entry.titleEn, entry.titleFr)
                    NavigationDrawerItem(
                        label = {
                            Text(
                                text = label,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            )
                        },
                        selected = selected,
                        onClick = {
                            onCloseDrawer()
                            onNavigate(entry.route)
                        },
                        icon = {
                            Icon(
                                imageVector = if (selected) entry.selectedIcon else entry.unselectedIcon,
                                contentDescription = null
                            )
                        },
                        badge = entry.badgeText?.let { badge ->
                            {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = badge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        },
                        colors = NavigationDrawerItemDefaults.colors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer
                        ),
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .testTag("drawer_item_${entry.route}")
                    )
                }
            }

            item {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                )
            }

            // 5. Internal Quick Controls Attachment (Theme, Travel Mode, Silent Prayer Mode, Language)
            item {
                DrawerQuickControlsCard(
                    lang = lang,
                    themeMode = settings.themeMode,
                    travelModeEnabled = settings.travelModeEnabled,
                    silentPrayerMode = settings.silentPrayerMode,
                    onCycleTheme = {
                        val nextMode = when (settings.themeMode) {
                            ThemeMode.SYSTEM -> ThemeMode.DARK
                            ThemeMode.DARK -> ThemeMode.LIGHT
                            ThemeMode.LIGHT -> ThemeMode.SYSTEM
                        }
                        viewModel.setThemeMode(nextMode)
                    },
                    onToggleTravel = { enabled -> viewModel.setTravelMode(enabled) },
                    onToggleSilent = { enabled ->
                        if (enabled) {
                            showSilentModeConfirm = true
                        } else {
                            viewModel.setAdhanOptions(
                                settings.preAlertMinutes,
                                settings.muezzinName,
                                false
                            )
                        }
                    },
                    onSelectLanguage = { newLang -> viewModel.setLanguage(newLang) }
                )
            }

            item {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)
                )
            }

            // 6. Settings, Share App & About Mihrab Footer Actions
            item {
                DrawerSectionLabel(
                    text = L10n.tr(lang, "التطبيق والإعدادات", "App & Preferences", "Application")
                )
            }

            item {
                val settingsSelected = activeRoute == "settings"
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = L10n.tr(lang, "الإعدادات الكاملة", "All Settings", "Paramètres complets"),
                            fontWeight = if (settingsSelected) FontWeight.SemiBold else FontWeight.Medium
                        )
                    },
                    selected = settingsSelected,
                    onClick = {
                        onCloseDrawer()
                        onNavigate("settings")
                    },
                    icon = {
                        Icon(
                            imageVector = if (settingsSelected) Icons.Filled.Settings else Icons.Outlined.Settings,
                            contentDescription = null
                        )
                    },
                    modifier = Modifier
                        .padding(NavigationDrawerItemDefaults.ItemPadding)
                        .testTag("drawer_item_settings")
                )
            }

            item {
                NavigationDrawerItem(
                    label = {
                        Text(L10n.tr(lang, "مشاركة تطبيق محرابي", "Share Mihrabi App", "Partager Mihrabi"))
                    },
                    selected = false,
                    onClick = {
                        val shareMsg = L10n.tr(
                            lang,
                            "🕌 تطبيق محرابي — رفيقك اليومي لمواقيت الصلاة والأذان، القرآن الكريم، القبلة، الأذكار والمسبحة مجاناً وبدون إعلانات.\n$MIHRABI_WEBSITE_URL",
                            "🕌 Mihrabi — Your daily Islamic companion for accurate Prayer Times, Holy Quran, Qibla, Adhkar & Worship Tracker. Free & Ad-Free.\n$MIHRABI_WEBSITE_URL",
                            "🕌 Mihrabi — Votre compagnon islamique quotidien : horaires de prière, Coran, Qibla et Adhkar. Gratuit et sans publicité.\n$MIHRABI_WEBSITE_URL"
                        )
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, shareMsg)
                        }
                        context.startActivity(
                            Intent.createChooser(
                                shareIntent,
                                L10n.tr(lang, "مشاركة التطبيق", "Share App", "Partager")
                            )
                        )
                        onCloseDrawer()
                    },
                    icon = { Icon(Icons.Outlined.Share, contentDescription = null) },
                    modifier = Modifier
                        .padding(NavigationDrawerItemDefaults.ItemPadding)
                        .testTag("drawer_item_share")
                )
            }

            item {
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = L10n.tr(
                                lang,
                                "تقييم تطبيق محرابي",
                                "Rate Mihrabi App",
                                "Évaluer Mihrabi"
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    selected = false,
                    onClick = { showRateDialog = true },
                    icon = {
                        Icon(
                            imageVector = if (settings.appRatingStars > 0) Icons.Filled.Star else Icons.Outlined.StarOutline,
                            contentDescription = null,
                            tint = if (settings.appRatingStars > 0) Color(0xFFD29A2B) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    },
                    badge = if (settings.appRatingStars in 1..5) {
                        {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer
                            ) {
                                Text(
                                    text = "★ ${settings.appRatingStars}/5",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    } else null,
                    modifier = Modifier
                        .padding(NavigationDrawerItemDefaults.ItemPadding)
                        .testTag("drawer_item_rate_app")
                )
            }

            item {
                NavigationDrawerItem(
                    label = {
                        Text(L10n.tr(lang, "من نحن", "About Us", "Qui sommes-nous"))
                    },
                    selected = false,
                    onClick = { showAboutDialog = true },
                    icon = { Icon(Icons.Outlined.Info, contentDescription = null) },
                    modifier = Modifier
                        .padding(NavigationDrawerItemDefaults.ItemPadding)
                        .testTag("drawer_item_about_us")
                )
            }

            item {
                NavigationDrawerItem(
                    label = {
                        Text(
                            text = L10n.tr(
                                lang,
                                "سياسات الاستخدام والخصوصية",
                                "Terms of Use & Privacy",
                                "Conditions & Confidentialité"
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    selected = false,
                    onClick = { showPoliciesDialog = true },
                    icon = { Icon(Icons.Outlined.Policy, contentDescription = null) },
                    modifier = Modifier
                        .padding(NavigationDrawerItemDefaults.ItemPadding)
                        .testTag("drawer_item_terms_privacy")
                )
            }

            // 7. Subtle Privacy & Version Footer
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = L10n.tr(
                            lang,
                            "محرابي • الإصدار 2.0",
                            "Mihrabi • Version 2.0",
                            "Mihrabi • Version 2.0"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = L10n.tr(
                            lang,
                            "مجاني بدون إعلانات • يعمل دون إنترنت • يحترم خصوصيتك",
                            "Free & Ad-Free • Offline-First • Privacy Respected",
                            "Gratuit sans pub • Hors ligne • Respect de la vie privée"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    // Confirmation dialog when enabling Silent Prayer Mode from the quick drawer switch
    if (showSilentModeConfirm) {
        IslamicConfirmDialog(
            title = L10n.tr(
                lang,
                "تفعيل الوضع الصامت للصلوات؟",
                "Enable Silent Prayer Mode?",
                "Activer le mode silencieux ?"
            ),
            message = L10n.tr(
                lang,
                "سيتم كتم صوت الأذان والتنبيه الصوتي لجميع الصلوات مع بقاء الإشعارات البصرية فقط.",
                "Audio alerts and Adhan chimes will be muted for all prayers while visual notifications remain active.",
                "Les alertes sonores seront coupées ; seules les notifications visuelles resteront actives."
            ),
            badgeLabel = L10n.tr(lang, "إجراء حساس للتنبيهات", "Alert Setting", "Réglage sensible"),
            confirmText = L10n.tr(lang, "نعم، كتم الصوت", "Mute Sound", "Couper le son"),
            cancelText = L10n.tr(lang, "تراجع", "Cancel", "Annuler"),
            tone = IslamicAlertTone.DISABLED,
            onConfirm = {
                showSilentModeConfirm = false
                viewModel.setAdhanOptions(settings.preAlertMinutes, settings.muezzinName, true)
            },
            onDismiss = { showSilentModeConfirm = false }
        )
    }

    // Ornamental "من نحن" (About Us) Dialog
    if (showAboutDialog) {
        AboutUsDialog(
            lang = lang,
            atmosphere = atmosphere,
            onOpenPolicies = {
                showAboutDialog = false
                showPoliciesDialog = true
            },
            onDismiss = { showAboutDialog = false }
        )
    }

    // "سياسات الاستخدام والخصوصية" (Terms of Use & Privacy Policy) Dialog
    if (showPoliciesDialog) {
        TermsAndPrivacyDialog(
            lang = lang,
            atmosphere = atmosphere,
            onDismiss = { showPoliciesDialog = false }
        )
    }

    // "تقييم تطبيق محرابي" (Rate Mihrabi) Dialog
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
}

@Composable
private fun DrawerHeroHeader(
    lang: AppLanguage,
    cityName: String,
    hijriDate: String,
    nextPrayer: com.example.domain.NextPrayerInfo,
    atmosphere: DayTimeAtmosphere,
    travelMode: Boolean,
    userDisplayName: String?,
    onCloudClick: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    val totalSecs = nextPrayer.remainingMillis / 1000L
    val hrs = totalSecs / 3600L
    val mins = (totalSecs % 3600L) / 60L
    val secs = totalSecs % 60L
    val countdown = String.format(Locale.US, "%02d:%02d:%02d", hrs, mins, secs)
    val nextName = when (lang) {
        AppLanguage.AR -> nextPrayer.prayer.type.nameAr
        AppLanguage.EN -> nextPrayer.prayer.type.nameEn
        AppLanguage.FR -> nextPrayer.prayer.type.nameFr
    }
    val animatedElapsed by animateFloatAsState(
        targetValue = nextPrayer.elapsedFraction,
        animationSpec = tween(500),
        label = "drawer_next_prayer_progress"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(atmosphere.skyBrush)
    ) {
        AtmosphericSkyCanvas(
            period = atmosphere.period,
            modifier = Modifier.matchParentSize()
        )
        // Subtle geometric Rub el Hizb watermark in the corner
        Canvas(modifier = Modifier.matchParentSize()) {
            val starCenter = Offset(size.width * 0.14f, size.height * 0.28f)
            val radius = 58.dp.toPx()
            val side = radius * 1.414f
            val tl = Offset(starCenter.x - side / 2f, starCenter.y - side / 2f)
            val sqSize = Size(side, side)
            val strokeColor = Color(0x18FFE7B3)
            drawRect(strokeColor, tl, sqSize, style = Stroke(width = 1.6f))
            rotate(45f, starCenter) {
                drawRect(strokeColor, tl, sqSize, style = Stroke(width = 1.6f))
            }
            drawCircle(strokeColor, radius * 0.52f, starCenter, style = Stroke(width = 1.2f))

            // Subtle luminous bottom arch divider line
            drawLine(
                color = atmosphere.borderGlow.copy(alpha = 0.55f),
                start = Offset(0f, size.height - 1f),
                end = Offset(size.width, size.height - 1f),
                strokeWidth = 2f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Brand + Close Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0x33FFD885))
                            .border(1.2.dp, Color(0xFFD9AE58), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mosque,
                            contentDescription = null,
                            tint = Color(0xFFFFE7B3),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = L10n.tr(lang, "محرابي", "Mihrabi", "Mihrabi"),
                            fontFamily = AmiriFontFamily,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFF5DC),
                            lineHeight = 26.sp
                        )
                        Text(
                            text = hijriDate,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xDDF4E4C1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onCloseDrawer,
                    modifier = Modifier.testTag("drawer_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = L10n.tr(lang, "إغلاق القائمة", "Close menu", "Fermer le menu"),
                        tint = Color(0xFFFFE7B3)
                    )
                }
            }

            // Location + Time-of-Day + Travel Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = atmosphere.accent,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = cityName,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (travelMode) {
                        Surface(
                            color = atmosphere.badgeBg,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Flight,
                                    contentDescription = null,
                                    tint = atmosphere.accent,
                                    modifier = Modifier.size(11.dp)
                                )
                                Text(
                                    text = L10n.tr(lang, "سفر", "Travel", "Voyage"),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = atmosphere.accent
                                )
                            }
                        }
                    }
                }
                Surface(
                    color = atmosphere.badgeBg,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(0.75.dp, atmosphere.borderGlow.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = atmosphere.period.icon,
                            contentDescription = null,
                            tint = atmosphere.accent,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = atmosphere.period.label(lang),
                            style = MaterialTheme.typography.labelSmall,
                            color = atmosphere.accent,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Live Next Prayer Mini-Card Attachment
            Surface(
                color = Color(0x28FFFFFF),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, atmosphere.borderGlow.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = L10n.tr(
                                lang,
                                "القادمة: $nextName (${nextPrayer.prayer.formatted24h()})",
                                "Next: $nextName (${nextPrayer.prayer.formatted24h()})",
                                "Suivante : $nextName (${nextPrayer.prayer.formatted24h()})"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color(0xFFE5F6EF),
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = countdown,
                            style = MaterialTheme.typography.labelLarge,
                            color = atmosphere.accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(5.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0x33FFFFFF))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animatedElapsed.coerceIn(0.03f, 1f))
                                .height(5.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(atmosphere.progressStart, atmosphere.progressEnd)
                                    )
                                )
                        )
                    }
                }
            }

            // Account / Cloud Sync Status Attachment
            Surface(
                onClick = onCloudClick,
                color = Color(0x22000000),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0x33FFFFFF)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drawer_cloud_status_card")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (userDisplayName != null) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                        contentDescription = null,
                        tint = if (userDisplayName != null) Color(0xFF7CE8B5) else Color(0xFFFFD885),
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = userDisplayName ?: L10n.tr(
                                lang,
                                "الوضع المحلي (دون تسجيل)",
                                "Offline Local Mode",
                                "Mode local hors ligne"
                            ),
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (userDisplayName != null) {
                                L10n.tr(lang, "المزامنة السحابية مفعّلة", "Cloud sync connected", "Cloud connecté")
                            } else {
                                L10n.tr(lang, "اضغط لتفعيل النسخ السحابي والختمات", "Tap for Cloud Backup & Khatm", "Activer la sauvegarde Cloud")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xCCFFE7B3),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerDailySummaryStrip(
    lang: AppLanguage,
    prayersDone: Int,
    lastSurahName: String,
    tasbihCount: Int,
    onOpenWorship: () -> Unit,
    onOpenQuran: () -> Unit,
    onOpenTasbih: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SummaryMiniTile(
            title = "$prayersDone/5",
            subtitle = L10n.tr(lang, "صلوات اليوم", "Prayers", "Prières"),
            icon = Icons.Filled.CheckCircle,
            onClick = onOpenWorship,
            modifier = Modifier.weight(1f).testTag("drawer_stat_prayers")
        )
        SummaryMiniTile(
            title = lastSurahName,
            subtitle = L10n.tr(lang, "آخر قراءة", "Last Surah", "Coran"),
            icon = Icons.Filled.AutoStories,
            onClick = onOpenQuran,
            modifier = Modifier.weight(1f).testTag("drawer_stat_quran")
        )
        SummaryMiniTile(
            title = "$tasbihCount",
            subtitle = L10n.tr(lang, "تسبيحة", "Tasbih", "Tasbih"),
            icon = Icons.Filled.TouchApp,
            onClick = onOpenTasbih,
            modifier = Modifier.weight(1f).testTag("drawer_stat_tasbih")
        )
    }
}

@Composable
private fun SummaryMiniTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun DrawerSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
    )
}

@Composable
private fun DrawerQuickControlsCard(
    lang: AppLanguage,
    themeMode: ThemeMode,
    travelModeEnabled: Boolean,
    silentPrayerMode: Boolean,
    onCycleTheme: () -> Unit,
    onToggleTravel: (Boolean) -> Unit,
    onToggleSilent: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = L10n.tr(lang, "التحكم السريع", "Quick Controls", "Contrôles rapides"),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 6.dp)
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.22f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Quick Theme Mode Row
                val themeLabel = when (themeMode) {
                    ThemeMode.SYSTEM -> L10n.tr(lang, "تلقائي (النظام)", "System", "Système")
                    ThemeMode.LIGHT -> L10n.tr(lang, "نهاري فاتح", "Light", "Clair")
                    ThemeMode.DARK -> L10n.tr(lang, "ليلي داكن", "Dark", "Sombre")
                }
                val themeIcon = when (themeMode) {
                    ThemeMode.SYSTEM -> Icons.Outlined.BrightnessAuto
                    ThemeMode.LIGHT -> Icons.Filled.LightMode
                    ThemeMode.DARK -> Icons.Filled.DarkMode
                }
                Surface(
                    onClick = onCycleTheme,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("drawer_quick_theme_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = themeIcon,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = L10n.tr(lang, "مظهر التطبيق", "Theme", "Thème"),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = themeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                // Travel Mode Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Flight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = L10n.tr(lang, "وضع السفر (القصر)", "Travel Mode (Qasr)", "Mode Voyage"),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Switch(
                        checked = travelModeEnabled,
                        onCheckedChange = onToggleTravel,
                        modifier = Modifier.testTag("drawer_travel_switch")
                    )
                }

                // Silent Prayer Mode Switch
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsOff,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = L10n.tr(lang, "الوضع الصامت للصلاة", "Silent Prayer Mode", "Mode Silencieux"),
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Switch(
                        checked = silentPrayerMode,
                        onCheckedChange = onToggleSilent,
                        modifier = Modifier.testTag("drawer_silent_switch")
                    )
                }

                // Quick Language Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        AppLanguage.AR to "العربية",
                        AppLanguage.EN to "EN",
                        AppLanguage.FR to "FR"
                    ).forEach { (itemLang, label) ->
                        FilterChip(
                            selected = lang == itemLang,
                            onClick = { onSelectLanguage(itemLang) },
                            label = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 1
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("drawer_lang_${itemLang.code}")
                        )
                    }
                }
            }
        }
    }
}
