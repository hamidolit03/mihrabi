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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.audio.QuranAudioPlayerManager
import com.example.audio.QuranPlaybackState
import com.example.data.content.QuranAyah
import com.example.data.content.QuranCatalog
import com.example.data.content.SurahInfo
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.ui.components.IslamicRosetteStyle
import com.example.ui.components.IslamicValueSlider
import com.example.ui.components.MihrabCompactSearchBar
import com.example.ui.components.OrnamentCorner
import com.example.ui.components.QariSelectorBottomSheet
import com.example.ui.components.QuranFullPlayerSheet
import com.example.ui.components.QuranMiniPlayerBar
import com.example.ui.components.islamicCornerRosette
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AtmosphericSkyCanvas
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.rememberDayTimeAtmosphere
import com.example.viewmodel.MihrabViewModel
import com.example.viewmodel.SurahLoadState

@Composable
fun QuranScreen(
    viewModel: MihrabViewModel,
    onOpenDrawer: () -> Unit = {}
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val memProgress by viewModel.memorizationProgress.collectAsStateWithLifecycle()
    val surahLoadState by viewModel.surahLoadState.collectAsStateWithLifecycle()
    val playbackState by QuranAudioPlayerManager.state.collectAsStateWithLifecycle()
    val lang = settings.language
    val todaySchedule = remember(settings, nowMillis / 60_000L) {
        viewModel.computeScheduleForOffset(settings, 0)
    }
    val isDarkSurface = settings.themeMode == ThemeMode.DARK ||
        (settings.themeMode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    val atmosphere = rememberDayTimeAtmosphere(
        nowMillis = nowMillis,
        todaySchedule = todaySchedule,
        isDarkSurface = isDarkSurface
    )

    var activeSurah by remember { mutableStateOf<SurahInfo?>(null) }
    var activeTab by remember { mutableIntStateOf(0) } // 0=Surahs, 1=Juz, 2=Bookmarks, 3=Hifz
    var searchQuery by remember { mutableStateOf("") }
    var showFullPlayerSheet by remember { mutableStateOf(false) }
    var showQariSheet by remember { mutableStateOf(false) }

    LaunchedEffect(settings.selectedQariId) {
        QuranAudioPlayerManager.setQari(settings.selectedQariId)
    }

    if (activeSurah != null) {
        val currentSurah = activeSurah!!
        BackHandler { activeSurah = null }
        LaunchedEffect(currentSurah.number) {
            viewModel.loadSurah(currentSurah.number)
        }
        SurahReaderView(
            surah = currentSurah,
            loadState = surahLoadState,
            selectedQariId = settings.selectedQariId,
            playbackState = playbackState,
            bookmarkedAyahKeys = bookmarks.map { it.bookmarkId }.toSet(),
            lang = lang,
            onBack = { activeSurah = null },
            onOpenQariSheet = { showQariSheet = true },
            onOpenFullPlayer = { showFullPlayerSheet = true },
            onBookmarkAyah = { ayahNum, note ->
                viewModel.toggleBookmark(currentSurah.number, currentSurah.nameAr, ayahNum, note)
            },
            onSaveLastRead = { ayahNum -> viewModel.saveLastReadAyah(currentSurah.number, ayahNum) },
            onRetry = { viewModel.loadSurah(currentSurah.number) }
        )
        if (showFullPlayerSheet && playbackState.isActive) {
            QuranFullPlayerSheet(
                playbackState = playbackState,
                lang = lang,
                showOpenSurahButton = playbackState.surah?.number != currentSurah.number,
                onTogglePlayPause = { QuranAudioPlayerManager.togglePlayPause() },
                onPreviousAyah = { QuranAudioPlayerManager.skipPreviousAyah() },
                onNextAyah = { QuranAudioPlayerManager.skipNextAyah() },
                onSeekFraction = { QuranAudioPlayerManager.seekToFraction(it) },
                onCycleSpeed = { QuranAudioPlayerManager.cyclePlaybackSpeed() },
                onCycleRepeat = { QuranAudioPlayerManager.cycleRepeatMode() },
                onOpenReciterPicker = { showQariSheet = true },
                onOpenSurah = { activeSurah = it },
                onRetry = {
                    playbackState.surah?.let {
                        QuranAudioPlayerManager.playSurah(it, playbackState.currentAyah, settings.selectedQariId)
                    }
                },
                onDismiss = { showFullPlayerSheet = false }
            )
        }
        if (showQariSheet) {
            QariSelectorBottomSheet(
                selectedQariId = settings.selectedQariId,
                lang = lang,
                onSelectQari = { qari ->
                    viewModel.setSelectedQari(qari.id)
                    QuranAudioPlayerManager.setQari(qari.id)
                },
                onDismiss = { showQariSheet = false }
            )
        }
        return
    }

    val lastReadSurahInfo = remember(settings.lastReadSurah) {
        QuranCatalog.surahs.firstOrNull { it.number == settings.lastReadSurah } ?: QuranCatalog.surahs.first()
    }

    val filteredSurahs = remember(searchQuery) {
        if (searchQuery.isBlank()) QuranCatalog.surahs
        else QuranCatalog.surahs.filter {
            it.nameAr.contains(searchQuery, true) ||
                it.nameEn.contains(searchQuery, true) ||
                it.meaningEn.contains(searchQuery, true) ||
                it.number.toString() == searchQuery.trim()
        }
    }

    val density = LocalDensity.current
    val showSearchInHero = activeTab == 0
    val expandedHeroHeight = if (showSearchInHero) 264.dp else 202.dp
    val collapsedHeroHeight = if (showSearchInHero) 122.dp else 66.dp
    val maxCollapsePx = with(density) { (expandedHeroHeight - collapsedHeroHeight).toPx() }
    var heroOffsetPx by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(maxCollapsePx) {
        heroOffsetPx = heroOffsetPx.coerceIn(-maxCollapsePx, 0f)
    }

    val collapseFraction by remember(maxCollapsePx) {
        derivedStateOf {
            if (maxCollapsePx <= 0f) 0f else (-heroOffsetPx / maxCollapsePx).coerceIn(0f, 1f)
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

    val surahListState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf {
            collapseFraction > 0.02f || surahListState.firstVisibleItemIndex > 0 || surahListState.firstVisibleItemScrollOffset > 8
        }
    }
    val topBarBg by animateColorAsState(
        targetValue = if (isScrolled) MaterialTheme.colorScheme.surface.copy(alpha = 0.96f) else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "quranTopBarBg"
    )

    val tabs = listOf(
        L10n.tr(lang, "السور", "Surahs", "Sourates"),
        L10n.tr(lang, "الأجزاء", "Juz", "Juz"),
        L10n.tr(lang, "العلامات", "Bookmarks", "Favoris"),
        L10n.tr(lang, "الحفظ", "Hifz", "Mémorisation")
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(heroNestedScrollConnection)
    ) {
        // Subtle ambient sky wash at top of screen reflecting current prayer atmosphere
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
                    .testTag("quran_pinned_top_bar"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.testTag("quran_drawer_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = L10n.tr(lang, "القائمة الجانبية", "Open navigation menu", "Ouvrir le menu")
                    )
                }
                Text(
                    text = L10n.tr(lang, "القرآن الكريم والتلاوات", "Holy Quran", "Saint Coran"),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                val activeQari = remember(settings.selectedQariId) { QuranCatalog.qariById(settings.selectedQariId) }
                Surface(
                    onClick = { showQariSheet = true },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("quran_top_qari_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = L10n.tr(lang, "تغيير القارئ", "Switch Reciter", "Récitateur"),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (lang == AppLanguage.AR) {
                                activeQari.nameAr.substringAfterLast(" ")
                            } else {
                                activeQari.nameEn.substringAfterLast(" ")
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // 2. Pinned Collapsible Illuminated Quran Banner containing Title, Resume CTA, Tabs & Search Bar
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_quran_banner_1798404175420)
            } else null

            // Auxiliary elements fade out smoothly as user scrolls up, leaving Tabs + Search locked cleanly inside the banner
            val headerFadeAlpha = (1f - collapseFraction * 1.85f).coerceIn(0f, 1f)
            val resumeFadeAlpha = (1f - collapseFraction * 2.15f).coerceIn(0f, 1f)
            val heroCornerRadius = lerp(24.dp, 20.dp, collapseFraction)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(topBarBg)
                    .padding(
                        start = 16.dp,
                        end = 16.dp,
                        top = 2.dp,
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
                        .testTag("quran_hero_collapsible_card")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = R.drawable.img_quran_banner_1798404175420,
                            contentDescription = L10n.tr(lang, "القرآن الكريم", "Holy Quran", "Saint Coran"),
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
                                    .background(Color.Black.copy(alpha = 0.24f * collapseFraction))
                            )
                        }
                        AtmosphericSkyCanvas(
                            period = atmosphere.period,
                            modifier = Modifier.matchParentSize()
                        )

                        // (A) Period Badge — fades out smoothly on scroll
                        if (headerFadeAlpha > 0.01f) {
                            Surface(
                                color = atmosphere.badgeBg,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.75.dp, atmosphere.borderGlow.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp)
                                    .graphicsLayer {
                                        alpha = headerFadeAlpha
                                        translationY = -16.dp.toPx() * collapseFraction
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

                        // (B) Calligraphic Title & Resume Reading Pill — fade out progressively on scroll
                        if (headerFadeAlpha > 0.01f) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .padding(top = 18.dp, start = 16.dp, end = 16.dp)
                                    .graphicsLayer {
                                        alpha = headerFadeAlpha
                                        translationY = -22.dp.toPx() * collapseFraction
                                        val s = 1f - 0.08f * collapseFraction
                                        scaleX = s
                                        scaleY = s
                                    },
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = L10n.tr(lang, "القرآن الكريم", "The Noble Quran", "Le Saint Coran"),
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 26.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = atmosphere.accent
                                )
                                if (resumeFadeAlpha > 0.01f) {
                                    Surface(
                                        onClick = { activeSurah = lastReadSurahInfo },
                                        color = Color(0x36FFFFFF),
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(0.75.dp, atmosphere.borderGlow.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .graphicsLayer { alpha = resumeFadeAlpha }
                                            .testTag("quran_continue_card")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                Icons.Filled.Bookmark,
                                                contentDescription = null,
                                                tint = atmosphere.accent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = L10n.tr(
                                                    lang,
                                                    "متابعة القراءة: سورة ${lastReadSurahInfo.nameAr} • آية ${settings.lastReadAyah}",
                                                    "Resume: ${lastReadSurahInfo.nameEn} • Ayah ${settings.lastReadAyah}",
                                                    "Reprendre : ${lastReadSurahInfo.nameEn} • Verset ${settings.lastReadAyah}"
                                                ),
                                                color = Color.White,
                                                style = MaterialTheme.typography.labelLarge,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // (C) Tabs + Search Bar moved inside the Banner — ALWAYS stay visible and lock in place when collapsed
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                items(tabs.indices.toList()) { idx ->
                                    val selected = activeTab == idx
                                    FilterChip(
                                        selected = selected,
                                        onClick = { activeTab = idx },
                                        label = {
                                            Text(
                                                text = tabs[idx],
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = Color.Black.copy(alpha = 0.34f),
                                            labelColor = Color.White.copy(alpha = 0.92f),
                                            selectedContainerColor = atmosphere.accent,
                                            selectedLabelColor = Color(0xFF0E221D)
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = Color.White.copy(alpha = 0.30f),
                                            selectedBorderColor = atmosphere.accent
                                        ),
                                        modifier = Modifier.testTag("quran_tab_$idx")
                                    )
                                }
                            }

                            if (showSearchInHero) {
                                MihrabCompactSearchBar(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = L10n.tr(
                                        lang,
                                        "ابحث عن سورة بالاسم أو الرقم...",
                                        "Search Surah by name or number...",
                                        "Rechercher une sourate..."
                                    ),
                                    inputTestTag = "quran_search_input",
                                    clearTestTag = "quran_search_clear_button",
                                    clearContentDescription = L10n.tr(lang, "مسح البحث", "Clear search", "Effacer"),
                                    onDarkBanner = true,
                                    bannerAccent = atmosphere.accent
                                )
                            }
                        }
                    }
                }
            }

            if (collapseFraction > 0.92f) {
                HorizontalDivider(
                    thickness = 0.75.dp,
                    color = atmosphere.borderGlow.copy(alpha = 0.30f)
                )
            }

            // 3. Scrollable Tab Content Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                when (activeTab) {
                    0 -> {
                        LazyColumn(
                            state = surahListState,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                    itemsIndexed(filteredSurahs, key = { _, it -> it.number }) { idx, surah ->
                        val isOfflineReady = surah.number in QuranCatalog.offlineSurahs
                        val isThisSurahPlaying = playbackState.surah?.number == surah.number && playbackState.isPlaying
                        val isThisSurahActive = playbackState.surah?.number == surah.number
                        val rosetteStyle = IslamicRosetteStyle.entries[idx % IslamicRosetteStyle.entries.size]
                        Surface(
                            onClick = { activeSurah = surah },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isThisSurahActive) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(
                                if (isThisSurahActive) 1.5.dp else 1.dp,
                                if (isThisSurahActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("surah_item_${surah.number}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .islamicCornerRosette(
                                        style = rosetteStyle,
                                        corner = OrnamentCorner.BOTTOM_END,
                                        radiusDp = 56.dp
                                    )
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${surah.number}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (lang == AppLanguage.AR) "سورة ${surah.nameAr}" else "${surah.nameEn} • ${surah.nameAr}",
                                            style = MaterialTheme.typography.titleMedium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${if (surah.revelationType == "Makki") L10n.tr(lang, "مكية", "Makki", "Mecquoise") else L10n.tr(lang, "مدنية", "Madani", "Médinoise")} • ${surah.ayahCount} ${L10n.tr(lang, "آية", "Ayahs", "versets")} • ${L10n.tr(lang, "الجزء", "Juz", "Juz")} ${surah.startJuz}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (isOfflineReady) {
                                        Icon(
                                            imageVector = Icons.Filled.OfflinePin,
                                            contentDescription = L10n.tr(lang, "متاحة دون إنترنت", "Offline available", "Hors ligne"),
                                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.78f),
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (isThisSurahActive) {
                                                QuranAudioPlayerManager.togglePlayPause()
                                            } else {
                                                QuranAudioPlayerManager.playSurah(surah, 1, settings.selectedQariId)
                                            }
                                        },
                                        modifier = Modifier.testTag("surah_play_button_${surah.number}")
                                    ) {
                                        Icon(
                                            imageVector = if (isThisSurahPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                                            contentDescription = L10n.tr(lang, "تشغيل السورة", "Play Surah", "Écouter la sourate"),
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            1 -> {
                val juzList = remember { (1..30).toList() }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    itemsIndexed(juzList) { idx, juz ->
                        val surahsInJuz = QuranCatalog.surahs.filter { it.startJuz == juz }
                        val firstSurah = surahsInJuz.firstOrNull() ?: QuranCatalog.surahs.first()
                        Card(
                            onClick = { activeSurah = firstSurah },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .islamicCornerRosette(
                                        style = IslamicRosetteStyle.entries[idx % IslamicRosetteStyle.entries.size],
                                        corner = OrnamentCorner.BOTTOM_END,
                                        radiusDp = 56.dp
                                    )
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = L10n.tr(lang, "الجزء $juz • الحزب ${juz * 2 - 1} - ${juz * 2}", "Juz $juz • Hizb ${juz * 2 - 1}-${juz * 2}", "Juz $juz • Hizb ${juz * 2 - 1}-${juz * 2}"),
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = surahsInJuz.take(4).joinToString("، ") { it.nameAr }.ifBlank { firstSurah.nameAr },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Icon(Icons.Filled.ChevronRight, contentDescription = null)
                            }
                        }
                    }
                }
            }
            2 -> {
                if (bookmarks.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(40.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Outlined.BookmarkBorder, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                            Text(
                                text = L10n.tr(lang, "لا توجد علامات مرجعية بعد. اضغط على أيقونة العلامة بجانب أي آية لحفظها.", "No bookmarks yet. Tap the bookmark icon next to any verse to save it.", "Aucun favori pour l'instant."),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                        items(bookmarks, key = { it.bookmarkId }) { bm ->
                            Card(
                                onClick = {
                                    activeSurah = QuranCatalog.surahs.firstOrNull { it.number == bm.surahNumber }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .islamicCornerRosette(
                                            style = IslamicRosetteStyle.LOTUS_STAR_TWELVE,
                                            corner = OrnamentCorner.BOTTOM_END,
                                            radiusDp = 56.dp
                                        )
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "سورة ${bm.surahName} • آية ${bm.ayahNumber}",
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        if (bm.note.isNotBlank()) {
                                            Text(bm.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                    IconButton(onClick = { viewModel.removeBookmark(bm.bookmarkId) }) {
                                        Icon(Icons.Outlined.Delete, contentDescription = L10n.tr(lang, "حذف", "Delete", "Supprimer"))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            3 -> {
                val memMap = memProgress.associateBy { it.surahNumber }
                val totalMemorizedAyahs = memProgress.sumOf { it.memorizedAyahs }
                val juzAmma = remember { QuranCatalog.surahs.filter { it.startJuz == 30 } }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .islamicCornerRosette(
                                    style = IslamicRosetteStyle.ROYAL_TWELVE_STAR,
                                    corner = OrnamentCorner.TOP_END,
                                    radiusDp = 76.dp
                                )
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = L10n.tr(lang, "متابعة حفظ ومراجعة جزء عمّ", "Hifz & Revision Tracker (Juz Amma)", "Suivi de Mémorisation (Juz Amma)"),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = L10n.tr(lang, "إجمالي الآيات المحفوظة: $totalMemorizedAyahs آية", "Total Memorized: $totalMemorizedAyahs Ayahs", "Total mémorisé : $totalMemorizedAyahs versets"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                        items(juzAmma, key = { it.number }) { surah ->
                            val saved = memMap[surah.number]?.memorizedAyahs ?: 0
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(modifier = Modifier.padding(14.dp)) {
                                    IslamicValueSlider(
                                        label = L10n.tr(lang, "سورة ${surah.nameAr}", "Surah ${surah.nameEn}", "Sourate ${surah.nameEn}"),
                                        value = saved,
                                        valueRange = 0..surah.ayahCount,
                                        step = 1,
                                        valueFormatter = { v -> "$v / ${surah.ayahCount}" },
                                        minLabel = "0",
                                        maxLabel = "${surah.ayahCount}",
                                        onValueChange = {},
                                        onValueChangeFinished = { ayahs ->
                                            viewModel.updateMemorization(surah.number, ayahs, surah.ayahCount)
                                        },
                                        trailingAction = {
                                            IconButton(
                                                onClick = { viewModel.updateMemorization(surah.number, surah.ayahCount, surah.ayahCount) }
                                            ) {
                                                Icon(
                                                    Icons.Filled.DoneAll,
                                                    contentDescription = L10n.tr(lang, "إتمام السورة", "Complete Surah", "Terminer"),
                                                    tint = if (saved >= surah.ayahCount) MaterialTheme.colorScheme.primary
                                                    else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        sliderTestTag = "hifz_slider_${surah.number}"
                                    )
                                }
                            }
                        }
                    }
                }
            }
                }
            }

            // Floating Mini Full-Surah Audio Player Bar
            if (playbackState.isActive) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    QuranMiniPlayerBar(
                        playbackState = playbackState,
                        lang = lang,
                        onTogglePlayPause = { QuranAudioPlayerManager.togglePlayPause() },
                        onNextAyah = { QuranAudioPlayerManager.skipNextAyah() },
                        onOpenFullPlayer = { showFullPlayerSheet = true },
                        onClose = { QuranAudioPlayerManager.stop() }
                    )
                }
            }
        }
    }

    if (showFullPlayerSheet && playbackState.isActive) {
        QuranFullPlayerSheet(
            playbackState = playbackState,
            lang = lang,
            showOpenSurahButton = true,
            onTogglePlayPause = { QuranAudioPlayerManager.togglePlayPause() },
            onPreviousAyah = { QuranAudioPlayerManager.skipPreviousAyah() },
            onNextAyah = { QuranAudioPlayerManager.skipNextAyah() },
            onSeekFraction = { QuranAudioPlayerManager.seekToFraction(it) },
            onCycleSpeed = { QuranAudioPlayerManager.cyclePlaybackSpeed() },
            onCycleRepeat = { QuranAudioPlayerManager.cycleRepeatMode() },
            onOpenReciterPicker = { showQariSheet = true },
            onOpenSurah = { activeSurah = it },
            onRetry = {
                playbackState.surah?.let {
                    QuranAudioPlayerManager.playSurah(it, playbackState.currentAyah, settings.selectedQariId)
                }
            },
            onDismiss = { showFullPlayerSheet = false }
        )
    }

    if (showQariSheet) {
        QariSelectorBottomSheet(
            selectedQariId = settings.selectedQariId,
            lang = lang,
            onSelectQari = { qari ->
                viewModel.setSelectedQari(qari.id)
                QuranAudioPlayerManager.setQari(qari.id)
            },
            onDismiss = { showQariSheet = false }
        )
    }
}

@Composable
private fun SurahReaderView(
    surah: SurahInfo,
    loadState: SurahLoadState,
    selectedQariId: String,
    playbackState: QuranPlaybackState,
    bookmarkedAyahKeys: Set<String>,
    lang: AppLanguage,
    onBack: () -> Unit,
    onOpenQariSheet: () -> Unit,
    onOpenFullPlayer: () -> Unit,
    onBookmarkAyah: (Int, String) -> Unit,
    onSaveLastRead: (Int) -> Unit,
    onRetry: () -> Unit
) {
    val context = LocalContext.current
    var showTafsir by remember { mutableStateOf(true) }
    var showTranslation by remember { mutableStateOf(lang != AppLanguage.AR) }
    var tajweedHighlight by remember { mutableStateOf(true) }
    var quranFontSize by remember { mutableFloatStateOf(26f) }
    var noteDialogAyah by remember { mutableStateOf<Int?>(null) }

    val ayahListState = rememberLazyListState()
    val activeQari = remember(selectedQariId) { QuranCatalog.qariById(selectedQariId) }
    val isThisSurahActive = playbackState.surah?.number == surah.number
    val playingAyah = if (isThisSurahActive && (playbackState.isPlaying || playbackState.isBuffering || playbackState.isPaused)) {
        playbackState.currentAyah
    } else null

    // Auto-scroll smoothly to the currently recited Ayah
    LaunchedEffect(isThisSurahActive, playbackState.currentAyah, loadState) {
        if (isThisSurahActive && loadState is SurahLoadState.Ready) {
            val hasBasmalah = surah.number != 9 && surah.number != 1
            val targetIdx = (playbackState.currentAyah - 1 + if (hasBasmalah) 1 else 0)
                .coerceIn(0, (loadState.ayahs.size + if (hasBasmalah) 1 else 0) - 1)
            ayahListState.animateScrollToItem(targetIdx)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Top Reader Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("surah_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = L10n.tr(lang, "رجوع", "Back", "Retour"))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("سورة ${surah.nameAr}", style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${surah.nameEn} • ${surah.ayahCount} ${L10n.tr(lang, "آية", "Ayahs", "versets")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Row {
                IconButton(onClick = { quranFontSize = (quranFontSize - 2f).coerceAtLeast(20f) }) {
                    Icon(Icons.Filled.TextDecrease, contentDescription = "Smaller font")
                }
                IconButton(onClick = { quranFontSize = (quranFontSize + 2f).coerceAtMost(38f) }) {
                    Icon(Icons.Filled.TextIncrease, contentDescription = "Larger font")
                }
            }
        }

        // Full Surah Audio + Reciter Quick Control Strip
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        if (isThisSurahActive) {
                            QuranAudioPlayerManager.togglePlayPause()
                        } else {
                            QuranAudioPlayerManager.playSurah(surah, 1, selectedQariId)
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("reader_play_full_surah_button")
                ) {
                    Icon(
                        imageVector = if (isThisSurahActive && playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                        text = if (isThisSurahActive && playbackState.isPlaying) {
                            L10n.tr(lang, "إيقاف مؤقت", "Pause", "Pause")
                        } else {
                            L10n.tr(lang, "تشغيل السورة", "Play Surah", "Écouter")
                        },
                        maxLines = 1
                    )
                }

                Surface(
                    onClick = onOpenQariSheet,
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("reader_select_qari_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.RecordVoiceOver,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (lang == AppLanguage.AR) activeQari.nameAr else activeQari.nameEn,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // Reader Display Options Bar
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 4.dp)
        ) {
            item {
                FilterChip(
                    selected = showTafsir,
                    onClick = { showTafsir = !showTafsir },
                    label = { Text(L10n.tr(lang, "التفسير الميسر", "Tafsir", "Tafsir")) }
                )
            }
            item {
                FilterChip(
                    selected = showTranslation,
                    onClick = { showTranslation = !showTranslation },
                    label = { Text(L10n.tr(lang, "الترجمة", "Translation", "Traduction")) }
                )
            }
            item {
                FilterChip(
                    selected = tajweedHighlight,
                    onClick = { tajweedHighlight = !tajweedHighlight },
                    label = { Text(L10n.tr(lang, "ألوان التجويد", "Tajweed", "Tajwid")) }
                )
            }
            item {
                AssistChip(
                    onClick = { QuranAudioPlayerManager.cyclePlaybackSpeed() },
                    label = { Text("${playbackState.playbackSpeed}x") }
                )
            }
        }

        if (playbackState.errorCode != null) {
            Text(
                text = L10n.tr(lang, "يتطلب الاستماع للتلاوة اتصالاً بالإنترنت.", "Internet connection required to stream audio.", "Connexion internet requise pour l'audio."),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when (loadState) {
                is SurahLoadState.Idle, is SurahLoadState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is SurahLoadState.Error -> {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(loadState.message, textAlign = TextAlign.Center)
                            Button(onClick = onRetry) {
                                Text(L10n.tr(lang, "إعادة المحاولة", "Retry", "Réessayer"))
                            }
                        }
                    }
                }
                is SurahLoadState.Ready -> {
                    LazyColumn(
                        state = ayahListState,
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (surah.number != 9 && surah.number != 1) {
                            item {
                                Text(
                                    text = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ",
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 26.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                                )
                            }
                        }
                        items(loadState.ayahs, key = { it.numberInSurah }) { ayah ->
                            val isPlaying = playingAyah == ayah.numberInSurah && playbackState.isPlaying
                            val isActiveAyah = playingAyah == ayah.numberInSurah
                            val isBookmarked = "bm_${surah.number}_${ayah.numberInSurah}" in bookmarkedAyahKeys
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isActiveAyah) MaterialTheme.colorScheme.primaryContainer
                                    else MaterialTheme.colorScheme.surfaceContainer
                                ),
                                border = if (isActiveAyah) BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary) else null,
                                modifier = Modifier.fillMaxWidth()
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
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = "${ayah.numberInSurah}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                        Row {
                                            IconButton(onClick = {
                                                if (isActiveAyah) {
                                                    QuranAudioPlayerManager.togglePlayPause()
                                                } else {
                                                    QuranAudioPlayerManager.playSurah(surah, ayah.numberInSurah, selectedQariId)
                                                }
                                            }) {
                                                Icon(
                                                    imageVector = if (isPlaying) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                                                    contentDescription = L10n.tr(lang, "استماع للآية", "Play verse", "Écouter"),
                                                    tint = MaterialTheme.colorScheme.primary
                                                )
                                            }
                                            IconButton(onClick = {
                                                onSaveLastRead(ayah.numberInSurah)
                                                noteDialogAyah = ayah.numberInSurah
                                            }) {
                                                Icon(
                                                    imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                                                    contentDescription = L10n.tr(lang, "علامة مرجعية وملاحظة", "Bookmark & note", "Signet"),
                                                    tint = if (isBookmarked) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            IconButton(onClick = {
                                                val share = "${ayah.arabicText}\n\n[سورة ${surah.nameAr}: ${ayah.numberInSurah}]\n${if (showTafsir) ayah.tafsirAr else ""}"
                                                context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                                                    type = "text/plain"
                                                    putExtra(Intent.EXTRA_TEXT, share)
                                                }, L10n.tr(lang, "مشاركة الآية", "Share Ayah", "Partager")))
                                            }) {
                                                Icon(Icons.Outlined.Share, contentDescription = L10n.tr(lang, "مشاركة", "Share", "Partager"))
                                            }
                                        }
                                    }

                                    val styledArabic = remember(ayah.arabicText, tajweedHighlight) {
                                        if (!tajweedHighlight) buildAnnotatedString { append(ayah.arabicText) }
                                        else applySimpleTajweedHighlight(ayah.arabicText)
                                    }
                                    Text(
                                        text = styledArabic,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = quranFontSize.sp,
                                        lineHeight = (quranFontSize * 1.8f).sp,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    if (showTafsir && ayah.tafsirAr.isNotBlank()) {
                                        Surface(
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "التفسير الميسر: ${ayah.tafsirAr}",
                                                style = MaterialTheme.typography.bodySmall,
                                                modifier = Modifier.padding(10.dp)
                                            )
                                        }
                                    }
                                    if (showTranslation) {
                                        val trText = if (lang == AppLanguage.FR) ayah.translationFr else ayah.translationEn
                                        if (trText.isNotBlank()) {
                                            Text(
                                                text = trText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Docked Mini Player Bar inside Reader
        if (playbackState.isActive) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                QuranMiniPlayerBar(
                    playbackState = playbackState,
                    lang = lang,
                    onTogglePlayPause = { QuranAudioPlayerManager.togglePlayPause() },
                    onNextAyah = { QuranAudioPlayerManager.skipNextAyah() },
                    onOpenFullPlayer = onOpenFullPlayer,
                    onClose = { QuranAudioPlayerManager.stop() }
                )
            }
        }
    }

    if (noteDialogAyah != null) {
        val ayahNum = noteDialogAyah!!
        var noteText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { noteDialogAyah = null },
            title = { Text(L10n.tr(lang, "حفظ علامة وملاحظة (آية $ayahNum)", "Save Bookmark & Note (Ayah $ayahNum)", "Signet & Note")) },
            text = {
                OutlinedTextField(
                    value = noteText,
                    onValueChange = { noteText = it },
                    label = { Text(L10n.tr(lang, "ملاحظة تدبر اختيارية", "Optional reflection note", "Note optionnelle")) },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    onBookmarkAyah(ayahNum, noteText)
                    noteDialogAyah = null
                }) { Text(L10n.tr(lang, "حفظ", "Save", "Enregistrer")) }
            },
            dismissButton = {
                TextButton(onClick = { noteDialogAyah = null }) { Text(L10n.tr(lang, "إلغاء", "Cancel", "Annuler")) }
            }
        )
    }
}

private fun applySimpleTajweedHighlight(text: String) = buildAnnotatedString {
    val qalqalah = setOf('ق', 'ط', 'ب', 'ج', 'د')
    val ghunnah = setOf('ن', 'م')
    text.forEachIndexed { idx, ch ->
        val next = text.getOrNull(idx + 1)
        when {
            ch == 'ّ' || (ch in ghunnah && next == 'ّ') -> withStyle(SpanStyle(color = Color(0xFF158059))) { append(ch) }
            ch in qalqalah && next == 'ْ' -> withStyle(SpanStyle(color = Color(0xFF1D4ED8))) { append(ch) }
            ch == 'ٰ' || ch == 'ٓ' -> withStyle(SpanStyle(color = Color(0xFFB45309))) { append(ch) }
            else -> append(ch)
        }
    }
}
