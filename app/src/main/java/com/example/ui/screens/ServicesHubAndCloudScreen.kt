package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import coil.compose.AsyncImage
import com.example.R
import com.example.auth.authStateFlow
import com.example.auth.onGoogleSignInClicked
import com.example.auth.performGoogleSignOut
import com.example.data.cloud.FirestoreSyncRepository
import com.example.data.cloud.KhatmGroupDoc
import com.example.data.local.MihrabDatabase
import com.example.data.local.PreferencesRepository
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.ui.components.IslamicAlertTone
import com.example.ui.components.IslamicConfirmDialog
import com.example.ui.components.IslamicRosetteStyle
import com.example.ui.components.MihrabAuthScreen
import com.example.ui.components.MihrabCompactSearchBar
import com.example.ui.components.MihrabSegmentOption
import com.example.ui.components.MihrabSegmentedSwitch
import com.example.ui.components.OrnamentCorner
import com.example.ui.components.islamicCornerRosette
import com.example.ui.components.rememberCollapsibleHeroState
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AtmosphericSkyCanvas
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.rememberDayTimeAtmosphere
import com.example.viewmodel.CloudSyncViewModel
import com.example.viewmodel.CloudUiState
import com.example.viewmodel.MihrabViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun ServicesHubScreen(
    viewModel: MihrabViewModel,
    initialSubRoute: String? = null,
    onClearInitialSubRoute: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onOpenDrawer: () -> Unit = {}
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val lang = settings.language
    val todaySchedule = remember(settings, nowMillis / 60_000L) { viewModel.computeScheduleForOffset(settings, 0) }
    val isDarkSurface = settings.themeMode == ThemeMode.DARK ||
        (settings.themeMode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    val atmosphere = rememberDayTimeAtmosphere(nowMillis, todaySchedule, isDarkSurface)
    var activeSubRoute by remember { mutableStateOf<String?>(initialSubRoute) }

    LaunchedEffect(initialSubRoute) {
        if (initialSubRoute != null) {
            if (initialSubRoute == "settings") {
                onOpenSettings()
            } else {
                activeSubRoute = initialSubRoute
            }
            onClearInitialSubRoute()
        }
    }

    if (activeSubRoute != null) {
        BackHandler { activeSubRoute = null }
        when (activeSubRoute) {
            "worship" -> WorshipTrackerScreen(viewModel = viewModel, onBack = { activeSubRoute = null })
            "ramadan" -> RamadanScreen(viewModel = viewModel, onBack = { activeSubRoute = null })
            "calendar" -> HijriCalendarScreen(viewModel = viewModel, onBack = { activeSubRoute = null })
            "hadith" -> HadithAndLearningScreen(viewModel = viewModel, onBack = { activeSubRoute = null })
            "zakat" -> IslamicToolsScreen(viewModel = viewModel, onBack = { activeSubRoute = null })
            "khatm" -> CloudSyncAndKhatmScreen(viewModel = viewModel, initialSection = 1, onBack = { activeSubRoute = null })
            "cloud_sync" -> CloudSyncAndKhatmScreen(viewModel = viewModel, initialSection = 0, onBack = { activeSubRoute = null })
            else -> activeSubRoute = null
        }
        return
    }

    data class ServiceCardData(
        val route: String,
        val titleAr: String,
        val titleEn: String,
        val titleFr: String,
        val subtitleAr: String,
        val subtitleEn: String,
        val icon: ImageVector
    )

    val services = listOf(
        ServiceCardData("worship", "تتبع العبادات", "Worship Tracker", "Suivi des Adorations", "تسجيل الصلوات، السنن، الاستمرارية والأهداف", "Prayers, Sunnah, streaks & weekly goals", Icons.Filled.CheckCircle),
        ServiceCardData("ramadan", "رمضان والصيام", "Ramadan & Fasting", "Ramadan & Jeûne", "الإمساكية، العد التنازلي، الختمة وزكاة الفطر", "Imsakiyah, countdown, Khatm & Fitr", Icons.Filled.NightsStay),
        ServiceCardData("calendar", "التقويم الهجري", "Hijri Calendar", "Calendrier Hégirien", "تحويل التاريخ، المناسبات وتعديل الهلال", "Date converter, occasions & sighting offset", Icons.Filled.DateRange),
        ServiceCardData("hadith", "الحديث والإيمان وتعلم الدين", "Hadith, Faith & Learning", "Hadiths, Foi & Éducation", "٣٠ حديثاً نبوياً، أركان الإيمان، دروس تعلم الدين، وأسماء الله الحسنى", "30 Hadiths, 6 Pillars of Faith, Islamic guides & 99 Names", Icons.Filled.MenuBook),
        ServiceCardData("zakat", "الأدوات وحاسبة الزكاة", "Zakat & Tools", "Zakat & Outils", "زكاة المال والذهب، بث الحرمين، وضع السفر", "Zakat calculator, Haramain Live, Travel", Icons.Filled.Calculate),
        ServiceCardData("khatm", "مجموعات ختم القرآن", "Khatm Circles", "Cercles de Khatm", "ختمات جماعية عائلية متزامنة سحابياً", "Collaborative 30-Juz family Khatm circles", Icons.Filled.Groups),
        ServiceCardData("settings", "الإعدادات والتخصيص", "Settings & Preferences", "Paramètres", "المواقيت، الأذان، اللغة، المظهر والمزامنة السحابية", "Prayer, Adhan, language, theme & cloud sync", Icons.Filled.Settings)
    )

    var serviceSearch by remember { mutableStateOf("") }
    val filteredServices = remember(serviceSearch) {
        if (serviceSearch.isBlank()) services
        else services.filter {
            it.titleAr.contains(serviceSearch, true) ||
                it.titleEn.contains(serviceSearch, true) ||
                it.titleFr.contains(serviceSearch, true) ||
                it.subtitleAr.contains(serviceSearch, true) ||
                it.subtitleEn.contains(serviceSearch, true)
        }
    }

    val heroState = rememberCollapsibleHeroState(
        expandedHeight = 204.dp,
        collapsedHeight = 72.dp
    )
    val topBarBg by animateColorAsState(
        targetValue = if (heroState.collapseFraction > 0.02f) MaterialTheme.colorScheme.surface.copy(alpha = 0.96f) else Color.Transparent,
        animationSpec = tween(200),
        label = "servicesTopBarBg"
    )
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_ramadan_banner_1798404171400)
    } else null

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(heroState.nestedScrollConnection)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    Brush.verticalGradient(
                        0f to atmosphere.screenAmbientTop,
                        1f to Color.Transparent
                    )
                )
        )

        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Pinned Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(topBarBg)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("services_pinned_top_bar"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.testTag("services_drawer_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = L10n.tr(lang, "القائمة الجانبية", "Open navigation menu", "Ouvrir le menu")
                    )
                }
                Text(
                    text = L10n.tr(lang, "الخدمات الإسلامية المتكاملة", "Islamic Services Hub", "Services Islamiques"),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            // 2. Pinned Collapsible Illuminated Services Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(topBarBg)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 2.dp,
                        bottom = lerp(10.dp, 8.dp, heroState.collapseFraction)
                    )
                    .draggable(
                        orientation = Orientation.Vertical,
                        state = heroState.draggableState
                    )
            ) {
                Card(
                    shape = RoundedCornerShape(heroState.cornerRadius),
                    elevation = CardDefaults.cardElevation(defaultElevation = lerp(4.dp, 6.dp, heroState.collapseFraction)),
                    border = BorderStroke(1.dp, atmosphere.borderGlow.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(heroState.currentHeight)
                        .testTag("services_hero_collapsible_card")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = R.drawable.img_ramadan_banner_1798404171400,
                            contentDescription = L10n.tr(lang, "الخدمات الإسلامية", "Islamic Services", "Services"),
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
                        if (heroState.collapseFraction > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(Color.Black.copy(alpha = 0.24f * heroState.collapseFraction))
                            )
                        }
                        AtmosphericSkyCanvas(
                            period = atmosphere.period,
                            modifier = Modifier.matchParentSize()
                        )

                        // (A) Period Badge — fades smoothly on scroll
                        if (heroState.headerFadeAlpha > 0.01f) {
                            Surface(
                                color = atmosphere.badgeBg,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.75.dp, atmosphere.borderGlow.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .graphicsLayer {
                                        alpha = heroState.headerFadeAlpha
                                        translationY = -16.dp.toPx() * heroState.collapseFraction
                                    }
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
                                        color = atmosphere.accent,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        // (B) Calligraphic Title & Summary Pill — fade out progressively on scroll
                        if (heroState.headerFadeAlpha > 0.01f) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .padding(top = 18.dp, start = 16.dp, end = 16.dp)
                                    .graphicsLayer {
                                        alpha = heroState.headerFadeAlpha
                                        translationY = -22.dp.toPx() * heroState.collapseFraction
                                        val s = 1f - 0.08f * heroState.collapseFraction
                                        scaleX = s
                                        scaleY = s
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = L10n.tr(lang, "بوابة محرابي الروحانية", "Mihrabi Sanctuary Hub", "Portail Mihrabi"),
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 25.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = atmosphere.accent,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (heroState.secondaryFadeAlpha > 0.01f) {
                                    Surface(
                                        color = Color(0x36FFFFFF),
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(0.75.dp, atmosphere.borderGlow.copy(alpha = 0.5f)),
                                        modifier = Modifier.graphicsLayer { alpha = heroState.secondaryFadeAlpha }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Widgets,
                                                contentDescription = null,
                                                tint = atmosphere.accent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = L10n.tr(
                                                    lang,
                                                    "العبادات • رمضان • التقويم • الحديث • الزكاة • الختم",
                                                    "Worship • Ramadan • Hijri • Hadith • Zakat • Khatm",
                                                    "Adorations • Ramadan • Hégire • Hadiths • Zakat"
                                                ),
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelMedium,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // (C) Compact Search Bar — ALWAYS stays locked cleanly inside the banner
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            MihrabCompactSearchBar(
                                value = serviceSearch,
                                onValueChange = { serviceSearch = it },
                                placeholder = L10n.tr(lang, "ابحث في الخدمات (الزكاة، رمضان، الحديث...)", "Search services (Zakat, Ramadan, Hadith...)", "Rechercher un service..."),
                                inputTestTag = "services_search_input",
                                clearTestTag = "services_search_clear_button",
                                clearContentDescription = L10n.tr(lang, "مسح البحث", "Clear search", "Effacer"),
                                onDarkBanner = true,
                                bannerAccent = atmosphere.accent
                            )
                        }
                    }
                }
            }

            if (heroState.collapseFraction > 0.92f) {
                HorizontalDivider(
                    thickness = 0.75.dp,
                    color = atmosphere.borderGlow.copy(alpha = 0.30f)
                )
            }

            // 3. Scrollable Services List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp)
            ) {
                itemsIndexed(filteredServices, key = { _, it -> it.route }) { idx, item ->
                    val rosetteStyle = IslamicRosetteStyle.entries[idx % IslamicRosetteStyle.entries.size]
                    val rosetteCorner = if (idx % 2 == 0) OrnamentCorner.BOTTOM_END else OrnamentCorner.TOP_END
                    Card(
                        onClick = {
                            if (item.route == "settings") onOpenSettings()
                            else activeSubRoute = item.route
                        },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth().testTag("service_card_${item.route}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .islamicCornerRosette(
                                    style = rosetteStyle,
                                    corner = rosetteCorner,
                                    radiusDp = 64.dp
                                )
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = L10n.tr(lang, item.titleAr, item.titleEn, item.titleFr),
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = if (lang == AppLanguage.AR) item.subtitleAr else item.subtitleEn,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CloudSyncAndKhatmScreen(
    viewModel: MihrabViewModel,
    initialSection: Int = 0, // 0 = Backup/Sync, 1 = Khatm Circles
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val lang = settings.language
    val todaySchedule = remember(settings, nowMillis / 60_000L) { viewModel.computeScheduleForOffset(settings, 0) }
    val isDarkSurface = settings.themeMode == ThemeMode.DARK ||
        (settings.themeMode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    val atmosphere = rememberDayTimeAtmosphere(nowMillis, todaySchedule, isDarkSurface)

    // Strictly reactive Firebase Auth state gating: ZERO Firestore reads/writes when signed out
    val currentUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to atmosphere.screenAmbientTop,
                    0.34f to Color.Transparent
                )
            )
    ) {
        SubScreenTopBar(
            title = if (initialSection == 1) {
                L10n.tr(lang, "مجموعات ختم القرآن", "Quran Khatm Circles", "Cercles de Khatm")
            } else {
                L10n.tr(lang, "المزامنة السحابية والنسخ", "Cloud Backup & Sync", "Synchronisation Cloud")
            },
            onBack = onBack
        )

        val user = currentUser
        if (user == null) {
            // Unauthenticated state: Full Sign In, Sign Up, Password Reset + Google, Facebook & Email providers
            MihrabAuthScreen(
                lang = lang,
                atmosphere = atmosphere,
                onAuthSuccess = { provider ->
                    viewModel.showIslamicAlert(
                        title = L10n.tr(
                            lang,
                            "تم تسجيل الدخول عبر $provider بنجاح",
                            "Signed in with $provider",
                            "Connecté via $provider"
                        ),
                        message = L10n.tr(
                            lang,
                            "أصبحت سجلات عباداتك ومجموعات ختم القرآن متزامنة بأمان.",
                            "Your worship records and Khatm circles are securely connected.",
                            "Vos données et cercles Khatm sont connectés."
                        ),
                        badgeText = L10n.tr(lang, "تفعيل خدمة", "Service Enabled", "Service activé"),
                        tone = IslamicAlertTone.ENABLED
                    )
                }
            )
        } else {
            // Authenticated Session: Keyed by user.uid so sign-out or account switch cleanly disposes listeners
            key(user.uid) {
                AuthenticatedCloudContent(
                    currentUserId = user.uid,
                    userDisplayName = user.displayName ?: user.email ?: "مستخدم محرابي",
                    mihrabViewModel = viewModel,
                    initialSection = initialSection,
                    lang = lang
                )
            }
        }
    }
}

@Composable
private fun AuthenticatedCloudContent(
    currentUserId: String,
    userDisplayName: String,
    mihrabViewModel: MihrabViewModel,
    initialSection: Int,
    lang: AppLanguage
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val cloudVm: CloudSyncViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val firestore = FirebaseFirestore.getInstance(dbId)
                val repo = FirestoreSyncRepository(firestore)
                val dao = MihrabDatabase.getInstance(app).mihrabDao()
                val prefs = PreferencesRepository(app)
                CloudSyncViewModel(repo, dao, prefs, currentUserId)
            }
        }
    )

    val settings by mihrabViewModel.settings.collectAsStateWithLifecycle()
    val worshipLogs by mihrabViewModel.worshipLogs.collectAsStateWithLifecycle()
    val bookmarks by mihrabViewModel.bookmarks.collectAsStateWithLifecycle()
    val customAdhkar by mihrabViewModel.customAdhkar.collectAsStateWithLifecycle()
    val khatmState by cloudVm.khatmGroupsState.collectAsStateWithLifecycle()
    val statusMsg by cloudVm.statusMessage.collectAsStateWithLifecycle()
    val isBusy by cloudVm.isBusy.collectAsStateWithLifecycle()

    var section by remember { mutableIntStateOf(initialSection) }
    var showCreateGroup by remember { mutableStateOf(false) }
    var showJoinGroup by remember { mutableStateOf(false) }
    var showConfirmSignOut by remember { mutableStateOf(false) }
    var showConfirmDeleteCloud by remember { mutableStateOf(false) }
    var pendingDeleteGroupId by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Account Header Card
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .islamicCornerRosette(
                        style = IslamicRosetteStyle.ROYAL_TWELVE_STAR,
                        corner = OrnamentCorner.TOP_END,
                        radiusDp = 68.dp
                    )
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(userDisplayName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        L10n.tr(lang, "متصل بالمزامنة السحابية الآمنة", "Connected to Secure Cloud Sync", "Connecté au Cloud"),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                OutlinedButton(
                    onClick = { showConfirmSignOut = true },
                    modifier = Modifier.testTag("sign_out_button")
                ) {
                    Text(L10n.tr(lang, "خروج", "Sign Out", "Déconnexion"))
                }
            }
        }

        MihrabSegmentedSwitch(
            options = listOf(
                MihrabSegmentOption(
                    label = L10n.tr(lang, "النسخ والاستعادة", "Backup & Restore", "Sauvegarde"),
                    icon = Icons.Filled.CloudSync,
                    testTag = "cloud_tab_backup"
                ),
                MihrabSegmentOption(
                    label = L10n.tr(lang, "مجموعات الختم", "Khatm Circles", "Cercles Khatm"),
                    icon = Icons.Filled.Groups,
                    testTag = "cloud_tab_khatm"
                )
            ),
            selectedIndex = section,
            onSelect = { section = it }
        )

        if (statusMsg != null) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(statusMsg!!, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    IconButton(onClick = { cloudVm.clearStatus() }) {
                        Icon(Icons.Filled.Close, contentDescription = "Dismiss")
                    }
                }
            }
        }

        if (section == 0) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        cloudVm.backupNow(settings, worshipLogs, bookmarks, customAdhkar)
                        mihrabViewModel.showIslamicAlert(
                            title = L10n.tr(lang, "جارٍ حفظ النسخة الاحتياطية", "Cloud Backup Started", "Sauvegarde en cours"),
                            message = L10n.tr(lang, "تُحفَظ سجلات عباداتك وعلامات المصحف وأذكارك في السحابة.", "Saving your worship logs, bookmarks & custom adhkar.", "Sauvegarde de vos données en cours."),
                            badgeText = L10n.tr(lang, "مزامنة سحابية", "Cloud Sync", "Cloud"),
                            tone = IslamicAlertTone.ENABLED
                        )
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("cloud_backup_now_button")
                ) {
                    Icon(Icons.Filled.CloudUpload, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(L10n.tr(lang, "نسخ احتياطي الآن إلى السحابة", "Back Up Now to Cloud", "Sauvegarder maintenant"))
                }
                OutlinedButton(
                    onClick = {
                        cloudVm.restoreNow()
                        mihrabViewModel.showIslamicAlert(
                            title = L10n.tr(lang, "جارٍ استعادة بياناتك السحابية", "Restoring Cloud Data", "Restauration en cours"),
                            message = L10n.tr(lang, "يتم جلب سجلاتك وعلاماتك المرجعية إلى جهازك الآن.", "Downloading your saved records to this device.", "Téléchargement de vos données sauvegardées."),
                            badgeText = L10n.tr(lang, "مزامنة سحابية", "Cloud Sync", "Cloud"),
                            tone = IslamicAlertTone.SENSITIVE
                        )
                    },
                    enabled = !isBusy,
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("cloud_restore_now_button")
                ) {
                    Icon(Icons.Filled.CloudDownload, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(L10n.tr(lang, "استعادة بياناتي من السحابة", "Restore My Data from Cloud", "Restaurer mes données"))
                }
                TextButton(
                    onClick = { showConfirmDeleteCloud = true },
                    enabled = !isBusy,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.fillMaxWidth().testTag("delete_cloud_data_button")
                ) {
                    Icon(Icons.Outlined.DeleteForever, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text(L10n.tr(lang, "حذف بياناتي السحابية نهائياً (خصوصية)", "Delete All My Cloud Data", "Supprimer mes données Cloud"))
                }
            }
        } else {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { showCreateGroup = true }, modifier = Modifier.weight(1f).testTag("create_khatm_group_btn")) {
                    Icon(Icons.Filled.GroupAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(L10n.tr(lang, "إنشاء ختمة", "New Circle", "Créer"))
                }
                OutlinedButton(onClick = { showJoinGroup = true }, modifier = Modifier.weight(1f).testTag("join_khatm_group_btn")) {
                    Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(L10n.tr(lang, "انضمام برمز", "Join by ID", "Rejoindre"))
                }
            }

            when (val st = khatmState) {
                is CloudUiState.Loading -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is CloudUiState.Error -> Text(st.message, color = MaterialTheme.colorScheme.error)
                is CloudUiState.Success -> {
                    if (st.data.isEmpty()) {
                        Text(
                            text = L10n.tr(lang, "لم تنضم لأي مجموعة ختم بعد. أنشئ ختمة عائلية وشارك رمزها!", "No Khatm circles yet. Create a family Khatm and share its invite ID!", "Aucun cercle de Khatm pour l'instant."),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(24.dp)
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                            items(st.data, key = { it.id }) { group ->
                                KhatmGroupCard(
                                    group = group,
                                    isOwner = group.ownerId == currentUserId,
                                    lang = lang,
                                    onToggleJuz = { juz -> cloudVm.toggleJuz(group, juz) },
                                    onShare = {
                                        val shareText = "🕌 أدعوك للمشاركة في مجموعة ختم القرآن (${group.title}) على تطبيق محرابي!\nرمز الانضمام: ${group.id}"
                                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, shareText)
                                        }, "مشاركة رمز الختمة"))
                                    },
                                    onDelete = { pendingDeleteGroupId = group.id }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateGroup) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCreateGroup = false },
            title = { Text(L10n.tr(lang, "إنشاء مجموعة ختم القرآن", "Create Khatm Circle", "Créer un cercle Khatm")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(L10n.tr(lang, "اسم المجموعة", "Circle Name", "Nom")) })
                    OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text(L10n.tr(lang, "وصف قصير", "Description", "Description")) })
                }
            },
            confirmButton = {
                Button(onClick = {
                    cloudVm.createKhatmGroup(title, desc)
                    showCreateGroup = false
                }) { Text(L10n.tr(lang, "إنشاء", "Create", "Créer")) }
            },
            dismissButton = {
                TextButton(onClick = { showCreateGroup = false }) { Text(L10n.tr(lang, "إلغاء", "Cancel", "Annuler")) }
            }
        )
    }

    if (showJoinGroup) {
        var code by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showJoinGroup = false },
            title = { Text(L10n.tr(lang, "الانضمام إلى ختمة", "Join Khatm Circle", "Rejoindre un cercle")) },
            text = {
                OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text(L10n.tr(lang, "رمز المجموعة (khatm_...)", "Group ID (khatm_...)", "Code du cercle")) })
            },
            confirmButton = {
                Button(onClick = {
                    cloudVm.joinKhatmGroup(code)
                    showJoinGroup = false
                }) { Text(L10n.tr(lang, "انضمام", "Join", "Rejoindre")) }
            },
            dismissButton = {
                TextButton(onClick = { showJoinGroup = false }) { Text(L10n.tr(lang, "إلغاء", "Cancel", "Annuler")) }
            }
        )
    }

    if (showConfirmSignOut) {
        IslamicConfirmDialog(
            title = L10n.tr(lang, "تعطيل المزامنة وتسجيل الخروج؟", "Sign Out of Cloud Sync?", "Déconnexion du Cloud ?"),
            message = L10n.tr(
                lang,
                "ستتوقف المزامنة السحابية ومجموعات الختم على هذا الجهاز، وتبقى جميع الخدمات الأساسية تعمل دون اتصال.",
                "Cloud sync and Khatm circles will pause on this device. All core offline services remain available.",
                "La synchronisation Cloud sera mise en pause. Les services hors ligne restent accessibles."
            ),
            badgeLabel = L10n.tr(lang, "تعطيل خدمة سحابية", "Cloud Service", "Service Cloud"),
            confirmText = L10n.tr(lang, "تسجيل الخروج", "Sign Out", "Déconnexion"),
            cancelText = L10n.tr(lang, "بقاء متصلاً", "Stay Signed In", "Annuler"),
            tone = IslamicAlertTone.DISABLED,
            onConfirm = {
                showConfirmSignOut = false
                performGoogleSignOut(credentialManager, scope)
                mihrabViewModel.showIslamicAlert(
                    title = L10n.tr(lang, "تم تعطيل المزامنة وتسجيل الخروج", "Signed Out Safely", "Déconnecté"),
                    message = L10n.tr(lang, "يمكنك إعادة الاتصال متى شئت من إعدادات المزامنة.", "You can reconnect anytime from Cloud Settings.", "Vous pouvez vous reconnecter à tout moment."),
                    badgeText = L10n.tr(lang, "تعطيل خدمة", "Service Disabled", "Service désactivé"),
                    tone = IslamicAlertTone.DISABLED
                )
            },
            onDismiss = { showConfirmSignOut = false }
        )
    }

    if (showConfirmDeleteCloud) {
        IslamicConfirmDialog(
            title = L10n.tr(lang, "حذف جميع بياناتك السحابية نهائياً؟", "Delete All Cloud Data?", "Supprimer vos données Cloud ?"),
            message = L10n.tr(
                lang,
                "سيتم مسح النسخة الاحتياطية لسجلات العبادات وعلامات القرآن والأذكار المخصصة من السحابة ولا يمكن التراجع عن هذا الإجراء.",
                "Your backed-up worship logs, Quran bookmarks, and custom adhkar will be permanently removed from the cloud.",
                "Vos sauvegardes dans le Cloud seront définitivement supprimées."
            ),
            badgeLabel = L10n.tr(lang, "إجراء حساس لا يُتراجع عنه", "Sensitive Action", "Action sensible"),
            confirmText = L10n.tr(lang, "حذف نهائي", "Delete Permanently", "Supprimer"),
            cancelText = L10n.tr(lang, "إلغاء", "Cancel", "Annuler"),
            tone = IslamicAlertTone.WARNING,
            onConfirm = {
                showConfirmDeleteCloud = false
                cloudVm.deleteCloudData()
                mihrabViewModel.showIslamicAlert(
                    title = L10n.tr(lang, "تم حذف البيانات السحابية", "Cloud Data Deleted", "Données Cloud supprimées"),
                    message = L10n.tr(lang, "حُذفت نسختك السحابية احتراماً لخصوصيتك وتبقى بياناتك المحلية محفوظة.", "Your cloud backup was erased while local device data remains safe.", "Votre sauvegarde Cloud a été effacée."),
                    badgeText = L10n.tr(lang, "الخصوصية", "Privacy", "Confidentialité"),
                    tone = IslamicAlertTone.WARNING
                )
            },
            onDismiss = { showConfirmDeleteCloud = false }
        )
    }

    val groupIdToDelete = pendingDeleteGroupId
    if (groupIdToDelete != null) {
        IslamicConfirmDialog(
            title = L10n.tr(lang, "حذف مجموعة ختم القرآن؟", "Delete Khatm Circle?", "Supprimer le cercle Khatm ?"),
            message = L10n.tr(
                lang,
                "سيتم حذف هذه الختمة الجماعية وإزالتها لدى جميع الأعضاء المشاركين.",
                "This collaborative Khatm circle will be permanently deleted for all members.",
                "Ce cercle de Khatm sera supprimé pour tous les membres."
            ),
            badgeLabel = L10n.tr(lang, "تأكيد حذف الختمة", "Delete Circle", "Supprimer"),
            confirmText = L10n.tr(lang, "حذف المجموعة", "Delete Circle", "Supprimer"),
            cancelText = L10n.tr(lang, "إلغاء", "Cancel", "Annuler"),
            tone = IslamicAlertTone.WARNING,
            onConfirm = {
                cloudVm.deleteKhatmGroup(groupIdToDelete)
                pendingDeleteGroupId = null
                mihrabViewModel.showIslamicAlert(
                    title = L10n.tr(lang, "تم حذف مجموعة الختم", "Khatm Circle Deleted", "Cercle Khatm supprimé"),
                    message = L10n.tr(lang, "أُغلقت المجموعة وحُذفت من السحابة.", "The Khatm circle has been removed.", "Le cercle a été supprimé."),
                    badgeText = L10n.tr(lang, "ختم القرآن", "Khatm", "Khatm"),
                    tone = IslamicAlertTone.WARNING
                )
            },
            onDismiss = { pendingDeleteGroupId = null }
        )
    }
}

@Composable
private fun KhatmGroupCard(
    group: KhatmGroupDoc,
    isOwner: Boolean,
    lang: AppLanguage,
    onToggleJuz: (Int) -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {
    val completedSet = group.completedJuz.map { it.toInt() }.toSet()
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .islamicCornerRosette(
                    style = IslamicRosetteStyle.ANDALUSIAN_LATTICE,
                    corner = OrnamentCorner.TOP_END,
                    radiusDp = 82.dp
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(group.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    Text(
                        "${completedSet.size}/30 ${L10n.tr(lang, "جزء مكتمل", "Juz Done", "Juz lus")} • ${group.memberUids.size} ${L10n.tr(lang, "عضو", "members", "membres")}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text("ID: ${group.id}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
                Row {
                    IconButton(onClick = onShare) {
                        Icon(Icons.Outlined.Share, contentDescription = "Share circle")
                    }
                    if (isOwner) {
                        IconButton(onClick = onDelete) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete circle")
                        }
                    }
                }
            }
            LinearProgressIndicator(
                progress = { (completedSet.size / 30f).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(50))
            )
            // Compact 30-Juz Interactive Selector Rows (6 rows x 5 buttons)
            (0 until 6).forEach { rowIdx ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { col ->
                        val juz = rowIdx * 5 + col
                        val done = juz in completedSet
                        Surface(
                            onClick = { if (group.status != "COMPLETED") onToggleJuz(juz) },
                            shape = RoundedCornerShape(10.dp),
                            color = if (done) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "$juz",
                                    color = if (done) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = if (done) FontWeight.Bold else FontWeight.Normal,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
