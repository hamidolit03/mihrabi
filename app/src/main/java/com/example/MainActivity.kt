package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Mosque
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.content.QuranContentRepository
import com.example.data.local.MihrabDatabase
import com.example.data.local.PreferencesRepository
import com.example.data.remote.MosqueOverpassService
import com.example.i18n.L10n
import com.example.ui.components.IslamicEventBannerHost
import com.example.ui.components.MihrabDrawerContent
import com.example.ui.components.MoroccanRotatingAppBackdrop
import com.example.ui.screens.AdhkarTasbihScreen
import com.example.ui.screens.PrayerHomeScreen
import com.example.ui.screens.QiblaAndMosquesScreen
import com.example.ui.screens.QuranScreen
import com.example.ui.screens.ServicesHubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MihrabTheme
import com.example.viewmodel.MihrabViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MihrabAppRoot()
        }
    }

    override fun onStart() {
        super.onStart()
        com.example.notifications.AdhanReminderScheduler.isAppInForeground = true
    }

    override fun onStop() {
        super.onStop()
        com.example.notifications.AdhanReminderScheduler.isAppInForeground = false
    }
}

private data class NavDestination(
    val index: Int,
    val tag: String,
    val labelAr: String,
    val labelEn: String,
    val labelFr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
fun MihrabAppRoot() {
    val viewModel: MihrabViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY]!!
                val db = MihrabDatabase.getInstance(app)
                val dao = db.mihrabDao()
                MihrabViewModel(
                    appContext = app.applicationContext,
                    prefs = PreferencesRepository(app.applicationContext),
                    dao = dao,
                    quranRepo = QuranContentRepository(dao),
                    mosqueService = MosqueOverpassService()
                )
            }
        }
    )

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val activeAlert by viewModel.activeAlert.collectAsStateWithLifecycle()
    val lang = settings.language
    val layoutDirection = if (lang.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val drawerScope = rememberCoroutineScope()

    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var pendingServiceSubRoute by rememberSaveable { mutableStateOf<String?>(null) }
    var pendingAdhkarSubTab by rememberSaveable { mutableStateOf<Int?>(null) }
    var pendingQiblaSubTab by rememberSaveable { mutableStateOf<Int?>(null) }
    var activeDrawerRoute by rememberSaveable { mutableStateOf("prayer") }
    var showSettingsScreen by rememberSaveable { mutableStateOf(false) }

    val openDrawer: () -> Unit = {
        drawerScope.launch { drawerState.open() }
    }
    val closeDrawer: () -> Unit = {
        drawerScope.launch { drawerState.close() }
    }

    val destinations = listOf(
        NavDestination(
            index = 0,
            tag = "nav_prayer",
            labelAr = "الصلاة",
            labelEn = "Prayer",
            labelFr = "Prière",
            selectedIcon = Icons.Filled.Mosque,
            unselectedIcon = Icons.Outlined.Mosque
        ),
        NavDestination(
            index = 1,
            tag = "nav_quran",
            labelAr = "القرآن",
            labelEn = "Quran",
            labelFr = "Coran",
            selectedIcon = Icons.Filled.AutoStories,
            unselectedIcon = Icons.Outlined.AutoStories
        ),
        NavDestination(
            index = 2,
            tag = "nav_adhkar",
            labelAr = "الأذكار",
            labelEn = "Adhkar",
            labelFr = "Adhkar",
            selectedIcon = Icons.Filled.SelfImprovement,
            unselectedIcon = Icons.Outlined.SelfImprovement
        ),
        NavDestination(
            index = 3,
            tag = "nav_qibla",
            labelAr = "القبلة",
            labelEn = "Qibla",
            labelFr = "Qibla",
            selectedIcon = Icons.Filled.Explore,
            unselectedIcon = Icons.Outlined.Explore
        ),
        NavDestination(
            index = 4,
            tag = "nav_services",
            labelAr = "الخدمات",
            labelEn = "Services",
            labelFr = "Services",
            selectedIcon = Icons.Filled.GridView,
            unselectedIcon = Icons.Outlined.GridView
        )
    )

    val selectMainTab: (Int) -> Unit = { index ->
        showSettingsScreen = false
        selectedTab = index
        activeDrawerRoute = when (index) {
            0 -> "prayer"
            1 -> "quran"
            2 -> "adhkar"
            3 -> "qibla"
            else -> "services"
        }
    }

    val handleQuickNavigate: (String) -> Unit = { route ->
        activeDrawerRoute = route
        when (route) {
            "settings" -> showSettingsScreen = true
            "prayer" -> {
                showSettingsScreen = false
                selectedTab = 0
            }
            "quran" -> {
                showSettingsScreen = false
                selectedTab = 1
            }
            "adhkar" -> {
                showSettingsScreen = false
                pendingAdhkarSubTab = 0
                selectedTab = 2
            }
            "tasbih" -> {
                showSettingsScreen = false
                pendingAdhkarSubTab = 1
                selectedTab = 2
            }
            "qibla" -> {
                showSettingsScreen = false
                pendingQiblaSubTab = 0
                selectedTab = 3
            }
            "mosques" -> {
                showSettingsScreen = false
                pendingQiblaSubTab = 1
                selectedTab = 3
            }
            else -> {
                showSettingsScreen = false
                pendingServiceSubRoute = route
                selectedTab = 4
            }
        }
    }

    MihrabTheme(
        themeMode = settings.themeMode,
        accentPalette = settings.accentPalette,
        fontScale = settings.fontScale
    ) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                BackHandler(enabled = drawerState.isOpen) {
                    closeDrawer()
                }
                BackHandler(enabled = !drawerState.isOpen && !showSettingsScreen && selectedTab != 0) {
                    selectMainTab(0)
                }

                BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                    // Subtle partially-peeking slowly rotating Moroccan geometric backdrop across all screens
                    MoroccanRotatingAppBackdrop(modifier = Modifier.fillMaxSize())

                    val useNavRail = maxWidth >= 600.dp
                    val shouldComposeDrawer by remember {
                        derivedStateOf {
                            drawerState.currentValue == DrawerValue.Open ||
                                drawerState.targetValue == DrawerValue.Open ||
                                drawerState.isAnimationRunning
                        }
                    }

                    ModalNavigationDrawer(
                        drawerState = drawerState,
                        gesturesEnabled = !showSettingsScreen,
                        drawerContent = {
                            if (shouldComposeDrawer) {
                                MihrabDrawerContent(
                                    viewModel = viewModel,
                                    activeRoute = if (showSettingsScreen) "settings" else activeDrawerRoute,
                                    onNavigate = handleQuickNavigate,
                                    onCloseDrawer = closeDrawer
                                )
                            } else {
                                ModalDrawerSheet(
                                    modifier = Modifier
                                        .widthIn(min = 296.dp, max = 336.dp)
                                        .fillMaxHeight(),
                                    drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    windowInsets = WindowInsets(0, 0, 0, 0)
                                ) {}
                            }
                        }
                    ) {
                        if (showSettingsScreen) {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                containerColor = Color.Transparent,
                                contentWindowInsets = WindowInsets.safeDrawing
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .widthIn(max = 840.dp)
                                    ) {
                                        SettingsScreen(
                                            viewModel = viewModel,
                                            onBack = {
                                                showSettingsScreen = false
                                                activeDrawerRoute = when (selectedTab) {
                                                    0 -> "prayer"
                                                    1 -> "quran"
                                                    2 -> "adhkar"
                                                    3 -> "qibla"
                                                    else -> "services"
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        } else if (useNavRail) {
                            Row(modifier = Modifier.fillMaxSize()) {
                                NavigationRail(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .statusBarsPadding(),
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    header = {
                                        IconButton(
                                            onClick = openDrawer,
                                            modifier = Modifier.testTag("nav_rail_menu_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Menu,
                                                contentDescription = L10n.tr(lang, "القائمة الجانبية", "Navigation Menu", "Menu")
                                            )
                                        }
                                    }
                                ) {
                                    destinations.forEach { dest ->
                                        val selected = selectedTab == dest.index
                                        val label = L10n.tr(lang, dest.labelAr, dest.labelEn, dest.labelFr)
                                        NavigationRailItem(
                                            selected = selected,
                                            onClick = { selectMainTab(dest.index) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = label
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = label,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            modifier = Modifier.testTag(dest.tag)
                                        )
                                    }
                                }
                                Scaffold(
                                    modifier = Modifier.weight(1f),
                                    containerColor = Color.Transparent,
                                    contentWindowInsets = WindowInsets.safeDrawing
                                ) { innerPadding ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding),
                                        contentAlignment = Alignment.TopCenter
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .widthIn(max = 840.dp)
                                        ) {
                                            ActiveTabContent(
                                                selectedTab = selectedTab,
                                                viewModel = viewModel,
                                                pendingServiceSubRoute = pendingServiceSubRoute,
                                                onClearPendingSubRoute = { pendingServiceSubRoute = null },
                                                pendingAdhkarSubTab = pendingAdhkarSubTab,
                                                onClearPendingAdhkarSubTab = { pendingAdhkarSubTab = null },
                                                pendingQiblaSubTab = pendingQiblaSubTab,
                                                onClearPendingQiblaSubTab = { pendingQiblaSubTab = null },
                                                onQuickNavigate = handleQuickNavigate,
                                                onOpenSettings = {
                                                    activeDrawerRoute = "settings"
                                                    showSettingsScreen = true
                                                },
                                                onOpenDrawer = openDrawer
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            Scaffold(
                                modifier = Modifier.fillMaxSize(),
                                containerColor = Color.Transparent,
                                contentWindowInsets = WindowInsets.safeDrawing,
                                bottomBar = {
                                    NavigationBar(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                                    ) {
                                        destinations.forEach { dest ->
                                            val selected = selectedTab == dest.index
                                            val label = L10n.tr(lang, dest.labelAr, dest.labelEn, dest.labelFr)
                                            NavigationBarItem(
                                                selected = selected,
                                                onClick = { selectMainTab(dest.index) },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                        contentDescription = label
                                                    )
                                                },
                                                label = {
                                                    Text(
                                                        text = label,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                },
                                                modifier = Modifier.testTag(dest.tag)
                                            )
                                        }
                                    }
                                }
                            ) { innerPadding ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(innerPadding)
                                ) {
                                    ActiveTabContent(
                                        selectedTab = selectedTab,
                                        viewModel = viewModel,
                                        pendingServiceSubRoute = pendingServiceSubRoute,
                                        onClearPendingSubRoute = { pendingServiceSubRoute = null },
                                        pendingAdhkarSubTab = pendingAdhkarSubTab,
                                        onClearPendingAdhkarSubTab = { pendingAdhkarSubTab = null },
                                        pendingQiblaSubTab = pendingQiblaSubTab,
                                        onClearPendingQiblaSubTab = { pendingQiblaSubTab = null },
                                        onQuickNavigate = handleQuickNavigate,
                                        onOpenSettings = {
                                            activeDrawerRoute = "settings"
                                            showSettingsScreen = true
                                        },
                                        onOpenDrawer = openDrawer
                                    )
                                }
                            }
                        }
                    }

                    // Global Ornamental Islamic Alert Banner Overlay for sensitive events
                    IslamicEventBannerHost(
                        alert = activeAlert,
                        onDismiss = { viewModel.dismissIslamicAlert() },
                        modifier = Modifier.align(Alignment.TopCenter)
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveTabContent(
    selectedTab: Int,
    viewModel: MihrabViewModel,
    pendingServiceSubRoute: String?,
    onClearPendingSubRoute: () -> Unit,
    pendingAdhkarSubTab: Int?,
    onClearPendingAdhkarSubTab: () -> Unit,
    pendingQiblaSubTab: Int?,
    onClearPendingQiblaSubTab: () -> Unit,
    onQuickNavigate: (String) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDrawer: () -> Unit
) {
    when (selectedTab) {
        0 -> PrayerHomeScreen(
            viewModel = viewModel,
            onQuickNavigate = onQuickNavigate,
            onOpenDrawer = onOpenDrawer
        )
        1 -> QuranScreen(
            viewModel = viewModel,
            onOpenDrawer = onOpenDrawer
        )
        2 -> AdhkarTasbihScreen(
            viewModel = viewModel,
            initialSubTab = pendingAdhkarSubTab,
            onClearInitialSubTab = onClearPendingAdhkarSubTab,
            onOpenDrawer = onOpenDrawer
        )
        3 -> QiblaAndMosquesScreen(
            viewModel = viewModel,
            initialSubTab = pendingQiblaSubTab,
            onClearInitialSubTab = onClearPendingQiblaSubTab,
            onOpenDrawer = onOpenDrawer
        )
        4 -> ServicesHubScreen(
            viewModel = viewModel,
            initialSubRoute = pendingServiceSubRoute,
            onClearInitialSubRoute = onClearPendingSubRoute,
            onOpenSettings = onOpenSettings,
            onOpenDrawer = onOpenDrawer
        )
    }
}
