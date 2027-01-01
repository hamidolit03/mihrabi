package com.example.ui.screens

import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.content.AdhkarCatalog
import com.example.data.content.DhikrCategory
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.ui.components.IslamicRosetteStyle
import com.example.ui.components.MihrabCompactSearchBar
import com.example.ui.components.MihrabSegmentOption
import com.example.ui.components.MihrabSegmentedSwitch
import com.example.ui.components.OrnamentCorner
import com.example.ui.components.islamicCornerRosette
import com.example.ui.components.rememberCollapsibleHeroState
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AtmosphericSkyCanvas
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.rememberDayTimeAtmosphere
import com.example.viewmodel.MihrabViewModel
import java.util.Locale

@Composable
fun AdhkarTasbihScreen(
    viewModel: MihrabViewModel,
    initialSubTab: Int? = null,
    onClearInitialSubTab: () -> Unit = {},
    onOpenDrawer: () -> Unit = {}
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val customAdhkar by viewModel.customAdhkar.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteDhikrIds.collectAsStateWithLifecycle()
    val worshipLogs by viewModel.worshipLogs.collectAsStateWithLifecycle()
    val lang = settings.language
    val todaySchedule = remember(settings, nowMillis / 60_000L) { viewModel.computeScheduleForOffset(settings, 0) }
    val isDarkSurface = settings.themeMode == ThemeMode.DARK ||
        (settings.themeMode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    val atmosphere = rememberDayTimeAtmosphere(nowMillis, todaySchedule, isDarkSurface)

    var subTab by remember { mutableIntStateOf(initialSubTab ?: 0) } // 0 = Adhkar, 1 = Electronic Tasbih

    LaunchedEffect(initialSubTab) {
        if (initialSubTab != null) {
            subTab = initialSubTab
            onClearInitialSubTab()
        }
    }

    // Local on-device Android TTS for listening to Adhkar (AD-012)
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                instance?.language = Locale("ar")
                ttsReady = true
            }
        }
        instance
    }
    DisposableEffect(Unit) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var showCreateDialog by remember { mutableStateOf(false) }

    val todayTasbih = worshipLogs.firstOrNull { it.dateKey == viewModel.todayDateKey }?.tasbihCount ?: 0
    val showSearchInHero = subTab == 0
    val heroState = rememberCollapsibleHeroState(
        expandedHeight = if (showSearchInHero) 268.dp else 198.dp,
        collapsedHeight = if (showSearchInHero) 132.dp else 72.dp
    )
    val topBarBg by animateColorAsState(
        targetValue = if (heroState.collapseFraction > 0.02f) MaterialTheme.colorScheme.surface.copy(alpha = 0.96f) else Color.Transparent,
        animationSpec = tween(200),
        label = "adhkarTopBarBg"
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
                .height(280.dp)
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
                    .testTag("adhkar_pinned_top_bar"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.testTag("adhkar_drawer_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = L10n.tr(lang, "القائمة الجانبية", "Open navigation menu", "Ouvrir le menu")
                    )
                }
                Text(
                    text = L10n.tr(lang, "الأذكار والمسبحة", "Adhkar & Tasbih", "Invocations & Tasbih"),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (subTab == 0) {
                    IconButton(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.testTag("add_custom_dhikr_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AddCircleOutline,
                            contentDescription = L10n.tr(lang, "إضافة ذكر مخصص", "Add custom dhikr", "Ajouter"),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // 2. Pinned Collapsible Illuminated Adhkar Banner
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
                        .testTag("adhkar_hero_collapsible_card")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = R.drawable.img_ramadan_banner_1798404171400,
                            contentDescription = L10n.tr(lang, "الأذكار والمسبحة", "Adhkar & Tasbih", "Invocations"),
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

                        // (A) Period Badge — fades out smoothly on scroll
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

                        // (B) Calligraphic Verse & Live Summary Pill — fade out progressively on scroll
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
                                    text = L10n.tr(
                                        lang,
                                        "أَلَا بِذِكْرِ اللَّهِ تَطْمَئِنُّ الْقُلُوبُ",
                                        "In the Remembrance of Allah Do Hearts Find Rest",
                                        "Par le rappel d'Allah les cœurs s'apaisent"
                                    ),
                                    fontFamily = AmiriFontFamily,
                                    fontSize = if (lang == AppLanguage.AR) 23.sp else 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = atmosphere.accent,
                                    textAlign = TextAlign.Center,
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
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                tint = atmosphere.accent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = L10n.tr(
                                                    lang,
                                                    "تسبيح اليوم: $todayTasbih • المفضلة: ${favoriteIds.size}",
                                                    "Today's Tasbih: $todayTasbih • Favorites: ${favoriteIds.size}",
                                                    "Tasbih : $todayTasbih • Favoris : ${favoriteIds.size}"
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

                        // (C) Mode Switcher + Compact Search Bar — ALWAYS stay visible & locked when collapsed
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MihrabSegmentedSwitch(
                                options = listOf(
                                    MihrabSegmentOption(
                                        label = L10n.tr(lang, "الأذكار والأدعية", "Adhkar & Duas", "Invocations"),
                                        icon = Icons.Filled.AutoStories,
                                        testTag = "tab_adhkar_library"
                                    ),
                                    MihrabSegmentOption(
                                        label = L10n.tr(lang, "المسبحة الإلكترونية", "Tasbih", "Tasbih"),
                                        icon = Icons.Filled.TouchApp,
                                        testTag = "tab_electronic_tasbih"
                                    )
                                ),
                                selectedIndex = subTab,
                                onSelect = { subTab = it },
                                onDarkBanner = true,
                                bannerAccent = atmosphere.accent
                            )
                            if (showSearchInHero) {
                                MihrabCompactSearchBar(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = L10n.tr(lang, "ابحث في الأذكار والأدعية...", "Search Adhkar & Duas...", "Rechercher..."),
                                    inputTestTag = "adhkar_search_input",
                                    clearTestTag = "adhkar_search_clear_button",
                                    clearContentDescription = L10n.tr(lang, "مسح البحث", "Clear search", "Effacer"),
                                    onDarkBanner = true,
                                    bannerAccent = atmosphere.accent
                                )
                            }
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

            // 3. Scrollable Content Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                if (subTab == 0) {
                    AdhkarLibraryView(
                        viewModel = viewModel,
                        customAdhkar = customAdhkar,
                        favoriteIds = favoriteIds,
                        search = searchQuery,
                        showCreateDialog = showCreateDialog,
                        onDismissCreateDialog = { showCreateDialog = false },
                        lang = lang,
                        onSpeak = { text ->
                            if (ttsReady) tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "dhikr_tts")
                        },
                        onShare = { text ->
                            context.startActivity(
                                Intent.createChooser(
                                    Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, text)
                                    },
                                    L10n.tr(lang, "مشاركة الذكر", "Share Dhikr", "Partager")
                                )
                            )
                        },
                        onHaptic = { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) }
                    )
                } else {
                    ElectronicTasbihView(
                        totalLifetime = settings.totalTasbihCount,
                        todayCount = todayTasbih,
                        lang = lang,
                        onTapIncrement = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.recordTasbihTap(1)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdhkarLibraryView(
    viewModel: MihrabViewModel,
    customAdhkar: List<com.example.data.local.CustomDhikrEntity>,
    favoriteIds: Set<String>,
    search: String,
    showCreateDialog: Boolean,
    onDismissCreateDialog: () -> Unit,
    lang: AppLanguage,
    onSpeak: (String) -> Unit,
    onShare: (String) -> Unit,
    onHaptic: () -> Unit
) {
    var selectedCategoryKey by remember { mutableStateOf("ALL") }
    val remainingCounts = remember { mutableStateMapOf<String, Int>() }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FilterChip(
                    selected = selectedCategoryKey == "ALL",
                    onClick = { selectedCategoryKey = "ALL" },
                    label = { Text(L10n.tr(lang, "الكل", "All", "Tous")) }
                )
            }
            item {
                FilterChip(
                    selected = selectedCategoryKey == "FAV",
                    onClick = { selectedCategoryKey = "FAV" },
                    label = { Text(L10n.tr(lang, "المفضلة", "Favorites", "Favoris")) }
                )
            }
            item {
                FilterChip(
                    selected = selectedCategoryKey == "CUSTOM",
                    onClick = { selectedCategoryKey = "CUSTOM" },
                    label = { Text(L10n.tr(lang, "أذكاري (${customAdhkar.size})", "Custom (${customAdhkar.size})", "Perso (${customAdhkar.size})")) }
                )
            }
            items(DhikrCategory.entries) { cat ->
                FilterChip(
                    selected = selectedCategoryKey == cat.key,
                    onClick = { selectedCategoryKey = cat.key },
                    label = { Text(L10n.tr(lang, cat.titleAr, cat.titleEn, cat.titleFr)) }
                )
            }
        }

        val filteredBuiltIn = remember(selectedCategoryKey, search, favoriteIds) {
            if (selectedCategoryKey == "CUSTOM") emptyList()
            else AdhkarCatalog.items.filter { item ->
                val catMatch = when (selectedCategoryKey) {
                    "ALL" -> true
                    "FAV" -> item.id in favoriteIds
                    else -> item.category.key == selectedCategoryKey
                }
                val qMatch = search.isBlank() ||
                    item.titleAr.contains(search, true) ||
                    item.arabicText.contains(search, true) ||
                    item.translationEn.contains(search, true)
                catMatch && qMatch
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            if (selectedCategoryKey == "CUSTOM" || selectedCategoryKey == "ALL") {
                items(customAdhkar.filter { search.isBlank() || it.title.contains(search, true) || it.arabicText.contains(search, true) }, key = { it.dhikrId }) { custom ->
                    val left = remainingCounts[custom.dhikrId] ?: custom.targetCount
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .islamicCornerRosette(
                                    style = IslamicRosetteStyle.LOTUS_STAR_TWELVE,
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
                                Text(custom.title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                                IconButton(onClick = { viewModel.deleteCustomDhikr(custom.dhikrId) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete custom dhikr")
                                }
                            }
                            Text(
                                text = custom.arabicText,
                                fontFamily = AmiriFontFamily,
                                fontSize = 22.sp,
                                lineHeight = 36.sp,
                                textAlign = TextAlign.Right,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Button(
                                onClick = {
                                    onHaptic()
                                    remainingCounts[custom.dhikrId] = if (left > 0) left - 1 else custom.targetCount
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(if (left > 0) "${L10n.tr(lang, "المتبقي", "Left", "Restant")}: $left" else L10n.tr(lang, "مكتمل • اضغط للإعادة", "Done • Tap to reset", "Terminé"))
                            }
                        }
                    }
                }
            }

            itemsIndexed(filteredBuiltIn, key = { _, it -> it.id }) { idx, item ->
                val left = remainingCounts[item.id] ?: item.repeatCount
                val isFav = item.id in favoriteIds
                val rosetteStyle = IslamicRosetteStyle.entries[idx % IslamicRosetteStyle.entries.size]
                val rosetteCorner = if (idx % 2 == 0) OrnamentCorner.TOP_END else OrnamentCorner.BOTTOM_START
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(
                        1.dp,
                        if (left == 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .islamicCornerRosette(
                                style = rosetteStyle,
                                corner = rosetteCorner,
                                radiusDp = 86.dp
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
                                Text(item.titleAr, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                Text(item.referenceAr, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Row {
                                IconButton(onClick = { onSpeak(item.arabicText) }) {
                                    Icon(Icons.Outlined.VolumeUp, contentDescription = L10n.tr(lang, "استماع", "Listen", "Écouter"))
                                }
                                IconButton(onClick = { viewModel.toggleFavoriteDhikr(item.id) }) {
                                    Icon(
                                        imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = L10n.tr(lang, "مفضلة", "Favorite", "Favori"),
                                        tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onShare("${item.titleAr}\n\n${item.arabicText}\n(${item.referenceAr})") }) {
                                    Icon(Icons.Outlined.Share, contentDescription = L10n.tr(lang, "مشاركة", "Share", "Partager"))
                                }
                            }
                        }

                        Text(
                            text = item.arabicText,
                            fontFamily = AmiriFontFamily,
                            fontSize = 23.sp,
                            lineHeight = 38.sp,
                            textAlign = TextAlign.Right,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (lang != AppLanguage.AR) {
                            Text(
                                text = if (lang == AppLanguage.FR) item.translationFr else item.translationEn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = {
                                onHaptic()
                                remainingCounts[item.id] = if (left > 0) left - 1 else item.repeatCount
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (left == 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (left > 0) {
                                    L10n.tr(lang, "التكرار المتبقي: $left / ${item.repeatCount}", "Remaining: $left / ${item.repeatCount}", "Restant : $left / ${item.repeatCount}")
                                } else {
                                    L10n.tr(lang, "تم بحمد الله ✓ (اضغط للإعادة)", "Completed ✓ (Tap to reset)", "Terminé ✓")
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var title by remember { mutableStateOf("") }
        var arabic by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("33") }
        AlertDialog(
            onDismissRequest = onDismissCreateDialog,
            title = { Text(L10n.tr(lang, "إنشاء ذكر أو دعاء مخصص", "Create Custom Dhikr", "Nouvelle invocation")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(L10n.tr(lang, "العنوان", "Title", "Titre")) })
                    OutlinedTextField(value = arabic, onValueChange = { arabic = it }, label = { Text(L10n.tr(lang, "نص الذكر", "Dhikr Text", "Texte")) }, minLines = 2)
                    OutlinedTextField(value = target, onValueChange = { target = it.filter { ch -> ch.isDigit() } }, label = { Text(L10n.tr(lang, "العدد المستهدف", "Target Count", "Objectif")) })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addCustomDhikr(title, arabic, target.toIntOrNull() ?: 33)
                    onDismissCreateDialog()
                }) { Text(L10n.tr(lang, "حفظ", "Save", "Enregistrer")) }
            },
            dismissButton = {
                TextButton(onClick = onDismissCreateDialog) { Text(L10n.tr(lang, "إلغاء", "Cancel", "Annuler")) }
            }
        )
    }
}

@Composable
private fun ElectronicTasbihView(
    totalLifetime: Long,
    todayCount: Int,
    lang: AppLanguage,
    onTapIncrement: () -> Unit
) {
    var selectedPresetIdx by remember { mutableIntStateOf(0) }
    var target by remember { mutableIntStateOf(33) }
    var sessionCount by remember { mutableIntStateOf(0) }
    val preset = AdhkarCatalog.tasbihPresets[selectedPresetIdx]
    val progress by animateFloatAsState(
        targetValue = (sessionCount.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 260f, dampingRatio = 0.72f),
        label = "tasbihRingProgress"
    )
    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = MaterialTheme.colorScheme.secondary
    val trackColor = MaterialTheme.colorScheme.surfaceVariant

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Preset Dhikr Chips
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            items(AdhkarCatalog.tasbihPresets.indices.toList()) { idx ->
                val p = AdhkarCatalog.tasbihPresets[idx]
                FilterChip(
                    selected = selectedPresetIdx == idx,
                    onClick = {
                        selectedPresetIdx = idx
                        target = p.defaultTarget
                        sessionCount = 0
                    },
                    label = { Text(if (lang == AppLanguage.AR) p.arabic else p.transliteration) }
                )
            }
        }

        // Target Selector Chips
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            listOf(33, 99, 100, 1000).forEach { goal ->
                FilterChip(
                    selected = target == goal,
                    onClick = { target = goal; sessionCount = 0 },
                    label = { Text("$goal") }
                )
            }
        }

        // Phrase Display
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(
                text = preset.arabic,
                fontFamily = AmiriFontFamily,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = primaryColor,
                textAlign = TextAlign.Center
            )
            if (lang != AppLanguage.AR) {
                Text(
                    text = if (lang == AppLanguage.FR) preset.meaningFr else preset.meaningEn,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Tactile Circular Tasbih Tap Button
        Box(
            modifier = Modifier
                .size(240.dp)
                .clip(CircleShape)
                .clickable {
                    sessionCount = if (sessionCount + 1 >= target) 0 else sessionCount + 1
                    onTapIncrement()
                }
                .testTag("tasbih_tap_circle"),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 18.dp.toPx()
                val pad = strokeWidth / 2f + 6.dp.toPx()
                drawCircle(
                    color = primaryColor.copy(alpha = 0.08f),
                    radius = size.minDimension / 2f - pad
                )
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = Size(size.width - pad * 2, size.height - pad * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = if (progress >= 0.99f) goldColor else primaryColor,
                    startAngle = -90f,
                    sweepAngle = progress * 360f,
                    useCenter = false,
                    topLeft = Offset(pad, pad),
                    size = Size(size.width - pad * 2, size.height - pad * 2),
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "$sessionCount",
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold,
                    color = primaryColor
                )
                Text(
                    text = "/ $target",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = L10n.tr(lang, "اضغط للتسبيح", "Tap to count", "Appuyez"),
                    style = MaterialTheme.typography.labelSmall,
                    color = goldColor
                )
            }
        }

        // Stats & Reset Footer
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .islamicCornerRosette(
                        style = IslamicRosetteStyle.DIAMOND_RING_NET,
                        corner = OrnamentCorner.BOTTOM_END,
                        radiusDp = 62.dp
                    )
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(L10n.tr(lang, "تسبيح اليوم", "Today", "Aujourd'hui"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$todayCount", style = MaterialTheme.typography.titleLarge, color = primaryColor)
                }
                Column {
                    Text(L10n.tr(lang, "الإجمالي الكلي", "All-time", "Total"), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("$totalLifetime", style = MaterialTheme.typography.titleLarge, color = goldColor)
                }
                OutlinedButton(onClick = { sessionCount = 0 }, modifier = Modifier.testTag("tasbih_reset_button")) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(L10n.tr(lang, "تصفير", "Reset", "Réinit."))
                }
            }
        }
    }
}
