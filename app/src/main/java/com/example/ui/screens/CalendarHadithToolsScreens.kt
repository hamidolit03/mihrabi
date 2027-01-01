package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.content.IslamicKnowledgeCatalog
import com.example.domain.HijriCalendarEngine
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.ui.components.IslamicRosetteStyle
import com.example.ui.components.IslamicValueSlider
import com.example.ui.components.MihrabCompactSearchBar
import com.example.ui.components.MihrabSegmentOption
import com.example.ui.components.MihrabSegmentedSwitch
import com.example.ui.components.OrnamentCorner
import com.example.ui.components.islamicCornerRosette
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AtmosphericSkyCanvas
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.rememberDayTimeAtmosphere
import com.example.viewmodel.MihrabViewModel
import java.util.Calendar
import java.util.Locale

@Composable
fun HijriCalendarScreen(
    viewModel: MihrabViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val lang = settings.language
    val todaySchedule = remember(settings, nowMillis / 60_000L) { viewModel.computeScheduleForOffset(settings, 0) }
    val isDarkSurface = settings.themeMode == ThemeMode.DARK ||
        (settings.themeMode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    val atmosphere = rememberDayTimeAtmosphere(nowMillis, todaySchedule, isDarkSurface)
    val todayHijri = remember(settings.hijriOffset) { HijriCalendarEngine.todayHijri(settings.hijriOffset) }
    val occasions = remember(todayHijri, settings.hijriOffset) {
        HijriCalendarEngine.upcomingOccasions(todayHijri, settings.hijriOffset)
    }

    val now = Calendar.getInstance()
    var convYear by remember { mutableStateOf(now.get(Calendar.YEAR).toString()) }
    var convMonth by remember { mutableStateOf((now.get(Calendar.MONTH) + 1).toString()) }
    var convDay by remember { mutableStateOf(now.get(Calendar.DAY_OF_MONTH).toString()) }
    var gregToHijriMode by remember { mutableStateOf(true) }

    val convertedResult = remember(convYear, convMonth, convDay, gregToHijriMode, settings.hijriOffset, lang) {
        val y = convYear.toIntOrNull()
        val m = convMonth.toIntOrNull()?.coerceIn(1, 12)
        val d = convDay.toIntOrNull()?.coerceIn(1, 31)
        if (y == null || m == null || d == null || y < 1300) {
            L10n.tr(lang, "أدخل تاريخاً صحيحاً", "Enter a valid date", "Date invalide")
        } else if (gregToHijriMode) {
            HijriCalendarEngine.gregorianToHijri(y, m, d, settings.hijriOffset).formatted(lang)
        } else {
            val g = HijriCalendarEngine.hijriToGregorian(y, m, d.coerceAtMost(30), settings.hijriOffset)
            String.format(Locale.US, "%04d-%02d-%02d", g.year, g.month, g.day)
        }
    }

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
            title = L10n.tr(lang, "التقويم الإسلامي والهجري", "Islamic Hijri Calendar", "Calendrier Hégirien"),
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Today Hijri + Moon Sighting Offset (CL-007, CL-008) with Time-of-Day Celestial Sky Header
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, atmosphere.borderGlow.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(atmosphere.skyBrush)
                        ) {
                            AtmosphericSkyCanvas(
                                period = atmosphere.period,
                                modifier = Modifier.matchParentSize()
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = atmosphere.badgeBg,
                                    shape = RoundedCornerShape(50),
                                    border = BorderStroke(0.75.dp, atmosphere.borderGlow.copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                                Text(
                                    text = todayHijri.formatted(lang),
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFF5DC),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                        ) {
                            IslamicValueSlider(
                                label = L10n.tr(lang, "تعديل الرؤية المحلية للهلال", "Moon Sighting Offset", "Ajustement lunaire"),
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
                                sliderTestTag = "calendar_hijri_offset_slider"
                            )
                        }
                    }
                }
            }

            // Date Converter (CL-003)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .islamicCornerRosette(
                                style = IslamicRosetteStyle.DAMASCUS_MESH,
                                corner = OrnamentCorner.TOP_END,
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
                            Text(
                                text = L10n.tr(lang, "محوّل التاريخ الهجري والميلادي", "Date Converter", "Convertisseur de date"),
                                style = MaterialTheme.typography.titleMedium
                            )
                            TextButton(onClick = {
                                gregToHijriMode = !gregToHijriMode
                                if (gregToHijriMode) {
                                    convYear = now.get(Calendar.YEAR).toString()
                                    convMonth = (now.get(Calendar.MONTH) + 1).toString()
                                    convDay = now.get(Calendar.DAY_OF_MONTH).toString()
                                } else {
                                    convYear = todayHijri.year.toString()
                                    convMonth = todayHijri.month.toString()
                                    convDay = todayHijri.day.toString()
                                }
                            }) {
                                Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (gregToHijriMode) L10n.tr(lang, "ميلادي ← هجري", "Greg → Hijri", "Grég → Hég") else L10n.tr(lang, "هجري ← ميلادي", "Hijri → Greg", "Hég → Grég"))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(value = convYear, onValueChange = { convYear = it.filter(Char::isDigit).take(4) }, label = { Text(L10n.tr(lang, "السنة", "Year", "Année")) }, modifier = Modifier.weight(1.2f), singleLine = true)
                            OutlinedTextField(value = convMonth, onValueChange = { convMonth = it.filter(Char::isDigit).take(2) }, label = { Text(L10n.tr(lang, "الشهر", "Month", "Mois")) }, modifier = Modifier.weight(1f), singleLine = true)
                            OutlinedTextField(value = convDay, onValueChange = { convDay = it.filter(Char::isDigit).take(2) }, label = { Text(L10n.tr(lang, "اليوم", "Day", "Jour")) }, modifier = Modifier.weight(1f), singleLine = true)
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = convertedResult,
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Upcoming Islamic Occasions (CL-005)
            item {
                Text(
                    text = L10n.tr(lang, "المناسبات الإسلامية القادمة", "Upcoming Islamic Occasions", "Événements Islamiques"),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            itemsIndexed(occasions, key = { _, it -> it.id }) { idx, occ ->
                Card(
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
                                radiusDp = 64.dp
                            )
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(L10n.tr(lang, occ.titleAr, occ.titleEn, occ.titleFr), style = MaterialTheme.typography.titleSmall)
                            Text(L10n.tr(lang, occ.descriptionAr, occ.descriptionEn, occ.descriptionFr), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${occ.hijriDay} ${HijriCalendarEngine.monthName(occ.hijriMonth, lang)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = L10n.tr(lang, "${occ.daysRemaining} يوم", "${occ.daysRemaining}d", "${occ.daysRemaining}j"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HadithAndLearningScreen(
    viewModel: MihrabViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val lang = settings.language
    val todaySchedule = remember(settings, nowMillis / 60_000L) { viewModel.computeScheduleForOffset(settings, 0) }
    val isDarkSurface = settings.themeMode == ThemeMode.DARK ||
        (settings.themeMode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    val atmosphere = rememberDayTimeAtmosphere(nowMillis, todaySchedule, isDarkSurface)

    var tab by remember { mutableIntStateOf(0) } // 0=Hadith, 1=Faith/Iman, 2=Learning, 3=99 Names
    var search by remember { mutableStateOf("") }
    var selectedHadithCat by remember { mutableStateOf("ALL") }
    var selectedGuideCat by remember { mutableStateOf("ALL") }

    val hadithCategories = remember {
        IslamicKnowledgeCatalog.nawawiHadiths.map { it.category }.distinct()
    }
    val guideCategories = remember {
        IslamicKnowledgeCatalog.learningGuides.map { it.categoryAr }.distinct()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to atmosphere.screenAmbientTop,
                    0.30f to Color.Transparent
                )
            )
    ) {
        SubScreenTopBar(
            title = L10n.tr(lang, "الحديث والإيمان وتعلم الدين", "Hadith, Faith & Learning", "Hadiths, Foi & Éducation"),
            onBack = onBack
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MihrabSegmentedSwitch(
                options = listOf(
                    MihrabSegmentOption(
                        label = L10n.tr(lang, "الحديث", "Hadith", "Hadiths"),
                        testTag = "knowledge_tab_hadith"
                    ),
                    MihrabSegmentOption(
                        label = L10n.tr(lang, "الإيمان", "Faith", "Foi"),
                        testTag = "knowledge_tab_faith"
                    ),
                    MihrabSegmentOption(
                        label = L10n.tr(lang, "الدين", "Learn", "Cours"),
                        testTag = "knowledge_tab_learn"
                    ),
                    MihrabSegmentOption(
                        label = L10n.tr(lang, "الأسماء", "Names", "Noms"),
                        testTag = "knowledge_tab_names"
                    )
                ),
                selectedIndex = tab,
                onSelect = { tab = it; search = "" }
            )

            MihrabCompactSearchBar(
                value = search,
                onValueChange = { search = it },
                placeholder = when (tab) {
                    0 -> L10n.tr(lang, "ابحث في الأحاديث النبوية...", "Search Hadiths...", "Rechercher un Hadith...")
                    1 -> L10n.tr(lang, "ابحث في أركان الإيمان والعقيدة...", "Search Faith & Iman...", "Rechercher sur la Foi...")
                    2 -> L10n.tr(lang, "ابحث في دروس تعلم الدين...", "Search Islamic guides...", "Rechercher un cours...")
                    else -> L10n.tr(lang, "ابحث في أسماء الله الحسنى...", "Search 99 Names...", "Rechercher les 99 Noms...")
                },
                inputTestTag = "knowledge_search_input",
                clearTestTag = "knowledge_search_clear_button",
                clearContentDescription = L10n.tr(lang, "مسح البحث", "Clear search", "Effacer")
            )

            when (tab) {
                0 -> {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedHadithCat == "ALL",
                                onClick = { selectedHadithCat = "ALL" },
                                label = { Text(L10n.tr(lang, "الكل (${IslamicKnowledgeCatalog.nawawiHadiths.size})", "All (${IslamicKnowledgeCatalog.nawawiHadiths.size})", "Tous")) }
                            )
                        }
                        items(hadithCategories) { cat ->
                            FilterChip(
                                selected = selectedHadithCat == cat,
                                onClick = { selectedHadithCat = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    val itemsList = IslamicKnowledgeCatalog.nawawiHadiths.filter {
                        val catOk = selectedHadithCat == "ALL" || it.category == selectedHadithCat
                        val qOk = search.isBlank() ||
                            it.titleAr.contains(search, true) ||
                            it.arabicText.contains(search, true) ||
                            it.category.contains(search, true) ||
                            it.titleEn.contains(search, true) ||
                            it.sharhAr.contains(search, true)
                        catOk && qOk
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        itemsIndexed(itemsList, key = { _, it -> it.number }) { idx, h ->
                            val rosetteStyle = IslamicRosetteStyle.entries[idx % IslamicRosetteStyle.entries.size]
                            val rosetteCorner = if (idx % 2 == 0) OrnamentCorner.TOP_END else OrnamentCorner.BOTTOM_START
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .islamicCornerRosette(
                                            style = rosetteStyle,
                                            corner = rosetteCorner,
                                            radiusDp = 82.dp
                                        )
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${h.number}. ${if (lang == AppLanguage.AR) h.titleAr else h.titleEn}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(50)) {
                                            Text(
                                                text = h.gradeAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = h.arabicText,
                                        fontFamily = AmiriFontFamily,
                                        fontSize = 21.sp,
                                        lineHeight = 35.sp,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Text(
                                        text = "${h.category} • الراوي: ${h.narratorAr} • المصدر: ${h.sourceAr}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (lang == AppLanguage.AR) "الشرح والفائدة: ${h.sharhAr}" else L10n.tr(lang, h.sharhAr, h.summaryEn, h.summaryFr),
                                            style = MaterialTheme.typography.bodySmall,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    val faithList = IslamicKnowledgeCatalog.faithPillarsAndTopics.filter {
                        search.isBlank() ||
                            it.titleAr.contains(search, true) ||
                            it.titleEn.contains(search, true) ||
                            it.pillarBadgeAr.contains(search, true) ||
                            it.ayahOrHadithAr.contains(search, true) ||
                            it.pointsAr.any { p -> p.contains(search, true) }
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        itemsIndexed(faithList, key = { _, it -> it.id }) { idx, f ->
                            val rosetteStyle = IslamicRosetteStyle.entries[idx % IslamicRosetteStyle.entries.size]
                            Card(
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                border = BorderStroke(1.dp, atmosphere.borderGlow.copy(alpha = 0.3f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .islamicCornerRosette(
                                            style = rosetteStyle,
                                            corner = OrnamentCorner.TOP_END,
                                            tint = atmosphere.accent,
                                            radiusDp = 88.dp
                                        )
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = L10n.tr(lang, f.titleAr, f.titleEn, f.titleFr),
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = f.pillarBadgeAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                        shape = RoundedCornerShape(14.dp),
                                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = f.ayahOrHadithAr,
                                                fontFamily = AmiriFontFamily,
                                                fontSize = 20.sp,
                                                lineHeight = 32.sp,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                            Text(
                                                text = f.ayahSourceAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.secondary,
                                                textAlign = TextAlign.End,
                                                modifier = Modifier.fillMaxWidth()
                                            )
                                        }
                                    }

                                    val points = if (lang == AppLanguage.AR) f.pointsAr else f.pointsEn
                                    points.forEach { point ->
                                        Text(
                                            text = point,
                                            style = MaterialTheme.typography.bodySmall,
                                            lineHeight = 22.sp
                                        )
                                    }

                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(10.dp),
                                            verticalAlignment = Alignment.Top,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.AutoAwesome,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.secondary,
                                                modifier = Modifier.size(16.dp).padding(top = 2.dp)
                                            )
                                            Text(
                                                text = if (lang == AppLanguage.AR) "أثر إيماني: ${f.reflectionAr}" else "Reflection: ${f.reflectionEn}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = selectedGuideCat == "ALL",
                                onClick = { selectedGuideCat = "ALL" },
                                label = { Text(L10n.tr(lang, "الكل (${IslamicKnowledgeCatalog.learningGuides.size})", "All (${IslamicKnowledgeCatalog.learningGuides.size})", "Tous")) }
                            )
                        }
                        items(guideCategories) { cat ->
                            FilterChip(
                                selected = selectedGuideCat == cat,
                                onClick = { selectedGuideCat = cat },
                                label = { Text(cat) }
                            )
                        }
                    }

                    val guides = IslamicKnowledgeCatalog.learningGuides.filter {
                        val catOk = selectedGuideCat == "ALL" || it.categoryAr == selectedGuideCat
                        val qOk = search.isBlank() ||
                            it.titleAr.contains(search, true) ||
                            it.titleEn.contains(search, true) ||
                            it.categoryAr.contains(search, true) ||
                            it.stepsAr.any { s -> s.contains(search, true) }
                        catOk && qOk
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        itemsIndexed(guides, key = { _, it -> it.id }) { idx, g ->
                            val rosetteStyle = IslamicRosetteStyle.entries[idx % IslamicRosetteStyle.entries.size]
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .islamicCornerRosette(
                                            style = rosetteStyle,
                                            corner = OrnamentCorner.TOP_END,
                                            radiusDp = 86.dp
                                        )
                                        .padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = L10n.tr(lang, g.titleAr, g.titleEn, g.titleFr),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(50)) {
                                            Text(
                                                text = g.categoryAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    val steps = if (lang == AppLanguage.AR) g.stepsAr else g.stepsEn
                                    steps.forEach { step ->
                                        Text(step, style = MaterialTheme.typography.bodySmall, lineHeight = 22.sp)
                                    }
                                    Text(
                                        text = "المصدر: ${g.referenceAr}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
                3 -> {
                    val names = IslamicKnowledgeCatalog.allahNames.filter {
                        search.isBlank() ||
                            it.arabic.contains(search, true) ||
                            it.transliteration.contains(search, true) ||
                            it.meaningAr.contains(search, true) ||
                            it.meaningEn.contains(search, true)
                    }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        itemsIndexed(names, key = { _, it -> it.number }) { idx, n ->
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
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
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(12.dp)) {
                                        Text(
                                            text = n.arabic,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${n.number}. ${n.transliteration}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                        Text(L10n.tr(lang, n.meaningAr, n.meaningEn, n.meaningFr), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun IslamicToolsScreen(
    viewModel: MihrabViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val lang = settings.language

    var cashText by remember { mutableStateOf("") }
    var goldGramsText by remember { mutableStateOf("") }
    var goldPricePerGramText by remember { mutableStateOf("85") }
    var investmentsText by remember { mutableStateOf("") }
    var debtsText by remember { mutableStateOf("") }

    val cash = cashText.toDoubleOrNull() ?: 0.0
    val goldGrams = goldGramsText.toDoubleOrNull() ?: 0.0
    val goldPrice = goldPricePerGramText.toDoubleOrNull() ?: 85.0
    val investments = investmentsText.toDoubleOrNull() ?: 0.0
    val debts = debtsText.toDoubleOrNull() ?: 0.0

    val nisabThreshold = 85.0 * goldPrice
    val netZakatable = (cash + goldGrams * goldPrice + investments - debts).coerceAtLeast(0.0)
    val isZakatDue = netZakatable >= nisabThreshold && nisabThreshold > 0
    val zakatAmount = if (isZakatDue) netZakatable * 0.025 else 0.0

    val distToMakkah = remember(settings.latitude, settings.longitude) {
        PrayerTimeCalculator.calculateDistanceToMakkahKm(settings.latitude, settings.longitude)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = L10n.tr(lang, "الأدوات الإسلامية وحاسبة الزكاة", "Islamic Tools & Zakat", "Outils & Calculateur Zakat"),
            onBack = onBack
        )
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Zakat Calculator (TL-001, TL-002, TL-003)
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = L10n.tr(lang, "حاسبة زكاة المال والذهب والأصول (٢.٥٪)", "Zakat Calculator (Cash, Gold & Assets — 2.5%)", "Calculateur Zakat (2,5 %)"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedTextField(
                            value = cashText,
                            onValueChange = { cashText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text(L10n.tr(lang, "السيولة النقدية والمدخرات البنكية", "Cash & Bank Savings", "Épargne liquide")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("zakat_cash_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = goldGramsText,
                                onValueChange = { goldGramsText = it.filter { c -> c.isDigit() || c == '.' } },
                                label = { Text(L10n.tr(lang, "وزن الذهب (غرام عيار ٢٤)", "Gold (grams 24k)", "Or (grammes)")) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = goldPricePerGramText,
                                onValueChange = { goldPricePerGramText = it.filter { c -> c.isDigit() || c == '.' } },
                                label = { Text(L10n.tr(lang, "سعر غرام الذهب", "Gold price / g", "Prix or / g")) },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        OutlinedTextField(
                            value = investmentsText,
                            onValueChange = { investmentsText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text(L10n.tr(lang, "الأسهم وعروض التجارة والأصول الزكوية", "Stocks & Business Assets", "Actifs commerciaux")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = debtsText,
                            onValueChange = { debtsText = it.filter { c -> c.isDigit() || c == '.' } },
                            label = { Text(L10n.tr(lang, "الديون المستحقة عليك (تُخصم)", "Short-term Debts (deducted)", "Dettes déductibles")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            color = if (isZakatDue) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = L10n.tr(
                                        lang,
                                        "نصاب الزكاة (٨٥غ ذهب): ${String.format(Locale.US, "%,.2f", nisabThreshold)}",
                                        "Nisab Threshold (85g gold): ${String.format(Locale.US, "%,.2f", nisabThreshold)}",
                                        "Seuil du Nisab (85g or) : ${String.format(Locale.US, "%,.2f", nisabThreshold)}"
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = L10n.tr(
                                        lang,
                                        "صافي المال الخاضع للزكاة: ${String.format(Locale.US, "%,.2f", netZakatable)}",
                                        "Net Zakatable Wealth: ${String.format(Locale.US, "%,.2f", netZakatable)}",
                                        "Patrimoine net : ${String.format(Locale.US, "%,.2f", netZakatable)}"
                                    ),
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = if (isZakatDue) {
                                        L10n.tr(lang, "الزكاة الواجبة: ${String.format(Locale.US, "%,.2f", zakatAmount)}", "Zakat Due (2.5%): ${String.format(Locale.US, "%,.2f", zakatAmount)}", "Zakat due (2,5 %) : ${String.format(Locale.US, "%,.2f", zakatAmount)}")
                                    } else {
                                        L10n.tr(lang, "لم يبلغ المال النصاب بعد (لا تجب الزكاة)", "Below Nisab threshold (No Zakat due)", "Sous le seuil du Nisab")
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Haramain Official Broadcasts (TL-012)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = L10n.tr(lang, "البث الرسمي للحرمين الشريفين", "Official Haramain Live Streams", "Direct des Deux Mosquées Saintes"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/@SaudiQuranTv/live")))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.LiveTv, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(L10n.tr(lang, "مكة المكرمة", "Makkah Live", "La Mecque"))
                            }
                            OutlinedButton(
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/@SaudiSunnahTv/live")))
                                },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Filled.LiveTv, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(L10n.tr(lang, "المدينة المنورة", "Madinah Live", "Médine"))
                            }
                        }
                    }
                }
            }

            // Makkah Distance & Travel Mode Summary (TL-007, TL-008)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = L10n.tr(lang, "المسافة إلى الكعبة المشرفة", "Distance to the Kaaba", "Distance vers la Kaaba"),
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = String.format(Locale.US, "%,.1f km • %s", distToMakkah, settings.cityNameAr),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Switch(
                            checked = settings.travelModeEnabled,
                            onCheckedChange = { viewModel.setTravelMode(it) }
                        )
                    }
                }
            }
        }
    }
}
