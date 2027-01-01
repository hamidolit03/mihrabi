package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.PrayerType
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.ui.components.IslamicRosetteStyle
import com.example.ui.components.IslamicValueSlider
import com.example.ui.components.OrnamentCorner
import com.example.ui.components.islamicCornerRosette
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AtmosphericSkyCanvas
import com.example.ui.theme.StatusLateAmber
import com.example.ui.theme.StatusMosqueGreen
import com.example.ui.theme.StatusOnTimeTeal
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.rememberDayTimeAtmosphere
import com.example.viewmodel.MihrabViewModel
import java.util.Locale

@Composable
fun WorshipTrackerScreen(
    viewModel: MihrabViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val logs by viewModel.worshipLogs.collectAsStateWithLifecycle()
    val goals by viewModel.worshipGoals.collectAsStateWithLifecycle()
    val lang = settings.language
    val todaySchedule = remember(settings, nowMillis / 60_000L) { viewModel.computeScheduleForOffset(settings, 0) }
    val isDarkSurface = settings.themeMode == ThemeMode.DARK ||
        (settings.themeMode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    val atmosphere = rememberDayTimeAtmosphere(nowMillis, todaySchedule, isDarkSurface)

    val todayKey = viewModel.todayDateKey
    val todayLog = remember(logs, todayKey) { logs.firstOrNull { it.dateKey == todayKey } }
    val streak = remember(logs) { viewModel.calculateWorshipStreak(logs) }

    val weeklyLogs = remember(logs) { logs.take(7) }
    val monthlyLogs = remember(logs) { logs.take(30) }
    val weeklyRate = remember(weeklyLogs) {
        if (weeklyLogs.isEmpty()) 0
        else {
            val completed = weeklyLogs.sumOf { l ->
                listOf(l.fajrStatus, l.dhuhrStatus, l.asrStatus, l.maghribStatus, l.ishaStatus).count { it != "NONE" }
            }
            ((completed * 100) / (weeklyLogs.size * 5)).coerceIn(0, 100)
        }
    }
    val monthlyRate = remember(monthlyLogs) {
        if (monthlyLogs.isEmpty()) 0
        else {
            val completed = monthlyLogs.sumOf { l ->
                listOf(l.fajrStatus, l.dhuhrStatus, l.asrStatus, l.maghribStatus, l.ishaStatus).count { it != "NONE" }
            }
            ((completed * 100) / (monthlyLogs.size * 5)).coerceIn(0, 100)
        }
    }

    var showAddGoal by remember { mutableStateOf(false) }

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
            title = L10n.tr(lang, "تتبع العبادات اليومية", "Worship Tracker", "Suivi des Adorations"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Stats Summary Row
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard(
                        title = L10n.tr(lang, "الاستمرارية", "Streak", "Série"),
                        value = "$streak ${L10n.tr(lang, "يوم", "d", "j")}",
                        accent = MaterialTheme.colorScheme.secondary,
                        tintBrush = atmosphere.cardTintBrush,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = L10n.tr(lang, "أسبوعي", "Weekly", "Semaine"),
                        value = "$weeklyRate%",
                        accent = MaterialTheme.colorScheme.primary,
                        tintBrush = atmosphere.cardTintBrush,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = L10n.tr(lang, "شهري", "Monthly", "Mois"),
                        value = "$monthlyRate%",
                        accent = StatusOnTimeTeal,
                        tintBrush = atmosphere.cardTintBrush,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 5 Obligatory Prayers Logger
            item {
                Text(
                    text = L10n.tr(lang, "صلوات اليوم ($todayKey)", "Today's 5 Prayers ($todayKey)", "5 Prières du jour"),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            itemsIndexed(PrayerType.entries.filter { it.isObligatory }) { idx, prayer ->
                val status = when (prayer) {
                    PrayerType.FAJR -> todayLog?.fajrStatus ?: "NONE"
                    PrayerType.DHUHR -> todayLog?.dhuhrStatus ?: "NONE"
                    PrayerType.ASR -> todayLog?.asrStatus ?: "NONE"
                    PrayerType.MAGHRIB -> todayLog?.maghribStatus ?: "NONE"
                    PrayerType.ISHA -> todayLog?.ishaStatus ?: "NONE"
                    PrayerType.SUNRISE -> "NONE"
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .islamicCornerRosette(
                                style = IslamicRosetteStyle.entries[idx % IslamicRosetteStyle.entries.size],
                                corner = OrnamentCorner.TOP_END,
                                radiusDp = 64.dp
                            )
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = L10n.tr(lang, prayer.nameAr, prayer.nameEn, prayer.nameFr),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                Triple("MOSQUE", L10n.tr(lang, "في المسجد", "Mosque", "Mosquée"), StatusMosqueGreen),
                                Triple("ON_TIME", L10n.tr(lang, "في وقتها", "On Time", "À l'heure"), StatusOnTimeTeal),
                                Triple("LATE", L10n.tr(lang, "قضاء", "Late", "Rattrapée"), StatusLateAmber),
                                Triple("NONE", L10n.tr(lang, "لم تُسجّل", "None", "Aucun"), MaterialTheme.colorScheme.outline)
                            ).forEach { (code, label, tint) ->
                                FilterChip(
                                    selected = status == code,
                                    onClick = { viewModel.updatePrayerStatus(todayKey, prayer, code) },
                                    label = { Text(label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = tint.copy(alpha = 0.2f),
                                        selectedLabelColor = tint
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Sunnah & Voluntary Worship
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
                                style = IslamicRosetteStyle.ROYAL_TWELVE_STAR,
                                corner = OrnamentCorner.TOP_END,
                                radiusDp = 94.dp
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = L10n.tr(lang, "النوافل وصيام التطوع", "Sunnah Prayers & Fasting", "Prières Surérogatoires & Jeûne"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        SunnahCheckRow(L10n.tr(lang, "صلاة الضحى", "Duha Prayer", "Prière Duha"), todayLog?.duhaDone == true) {
                            viewModel.toggleSunnahWorship(todayKey, "duha")
                        }
                        SunnahCheckRow(L10n.tr(lang, "صلاة الوتر", "Witr Prayer", "Prière Witr"), todayLog?.witrDone == true) {
                            viewModel.toggleSunnahWorship(todayKey, "witr")
                        }
                        SunnahCheckRow(L10n.tr(lang, "قيام الليل", "Qiyam al-Layl", "Qiyam al-Layl"), todayLog?.qiyamDone == true) {
                            viewModel.toggleSunnahWorship(todayKey, "qiyam")
                        }
                        SunnahCheckRow(L10n.tr(lang, "صيام اليوم (فرض أو نافلة)", "Fasted Today", "Jeûne aujourd'hui"), todayLog?.fastingDone == true) {
                            viewModel.toggleSunnahWorship(todayKey, "fasting")
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        IslamicValueSlider(
                            label = L10n.tr(lang, "أيام قضاء الصيام المتبقية", "Qada Fasting Remaining", "Jours de jeûne à rattraper"),
                            value = settings.qadaFastingRemaining,
                            valueRange = 0..60,
                            step = 1,
                            valueFormatter = { v -> L10n.tr(lang, "$v يوم", "$v d", "$v j") },
                            minLabel = "0",
                            maxLabel = "60",
                            onValueChange = {},
                            onValueChangeFinished = { days -> viewModel.setQadaFasting(days) },
                            sliderTestTag = "worship_qada_slider"
                        )
                    }
                }
            }

            // Custom Worship Goals (TR-009)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = L10n.tr(lang, "أهداف العبادة الأسبوعية", "Weekly Worship Goals", "Objectifs hebdomadaires"),
                        style = MaterialTheme.typography.titleMedium
                    )
                    FilledTonalButton(onClick = { showAddGoal = true }, modifier = Modifier.testTag("add_worship_goal_btn")) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(L10n.tr(lang, "هدف جديد", "New Goal", "Ajouter"))
                    }
                }
            }

            if (goals.isEmpty()) {
                item {
                    Text(
                        text = L10n.tr(lang, "أضف هدفاً مثل: قراءة سورة الكهف، صيام الإثنين والخميس، أو ورد يومي.", "Add a goal like Surah Al-Kahf, Mon/Thu fasting, or daily Quran reading.", "Ajoutez un objectif spirituel hebdomadaire."),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(goals, key = { it.id }) { goal ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .islamicCornerRosette(
                                    style = IslamicRosetteStyle.SUNBURST_FILIGREE,
                                    corner = OrnamentCorner.BOTTOM_END,
                                    radiusDp = 62.dp
                                )
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(goal.title, style = MaterialTheme.typography.titleSmall)
                                LinearProgressIndicator(
                                    progress = { (goal.completedThisWeek.toFloat() / goal.targetPerWeek.coerceAtLeast(1)).coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50))
                                )
                                Text("${goal.completedThisWeek} / ${goal.targetPerWeek}", style = MaterialTheme.typography.labelSmall)
                            }
                            Row {
                                IconButton(onClick = { viewModel.incrementWorshipGoal(goal) }) {
                                    Icon(Icons.Filled.AddTask, contentDescription = "Increment goal", tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = { viewModel.deleteWorshipGoal(goal.id) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete goal")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddGoal) {
        var title by remember { mutableStateOf("") }
        var target by remember { mutableStateOf("7") }
        AlertDialog(
            onDismissRequest = { showAddGoal = false },
            title = { Text(L10n.tr(lang, "إنشاء هدف عبادة", "New Worship Goal", "Nouvel Objectif")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text(L10n.tr(lang, "الهدف (مثال: ورد القرآن اليومي)", "Goal Title", "Titre")) })
                    OutlinedTextField(value = target, onValueChange = { target = it.filter { c -> c.isDigit() } }, label = { Text(L10n.tr(lang, "عدد المرات أسبوعياً", "Times per week", "Fois / semaine")) })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.addWorshipGoal(title, target.toIntOrNull() ?: 7)
                    showAddGoal = false
                }) { Text(L10n.tr(lang, "حفظ", "Save", "Enregistrer")) }
            },
            dismissButton = {
                TextButton(onClick = { showAddGoal = false }) { Text(L10n.tr(lang, "إلغاء", "Cancel", "Annuler")) }
            }
        )
    }
}

@Composable
fun RamadanScreen(
    viewModel: MihrabViewModel,
    onBack: () -> Unit
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val logs by viewModel.worshipLogs.collectAsStateWithLifecycle()
    val lang = settings.language

    val todaySchedule = remember(settings, nowMillis / 60_000L) { viewModel.computeScheduleForOffset(settings, 0) }
    val tomorrowSchedule = remember(settings, nowMillis / 60_000L) { viewModel.computeScheduleForOffset(settings, 1) }
    val todayLog = remember(logs, viewModel.todayDateKey) { logs.firstOrNull { it.dateKey == viewModel.todayDateKey } }
    val isDarkSurface = settings.themeMode == ThemeMode.DARK ||
        (settings.themeMode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    val atmosphere = rememberDayTimeAtmosphere(nowMillis, todaySchedule, isDarkSurface)

    val maghribMillis = todaySchedule.entryFor(PrayerType.MAGHRIB).epochMillis
    val fajrTodayMillis = todaySchedule.entryFor(PrayerType.FAJR).epochMillis
    val fajrTomorrowMillis = tomorrowSchedule.entryFor(PrayerType.FAJR).epochMillis

    val isFastingWindow = nowMillis in fajrTodayMillis..maghribMillis
    val targetMillis = if (isFastingWindow) maghribMillis else if (nowMillis < fajrTodayMillis) fajrTodayMillis else fajrTomorrowMillis
    val diffSecs = ((targetMillis - nowMillis).coerceAtLeast(0L)) / 1000L
    val countdown = String.format(Locale.US, "%02d:%02d:%02d", diffSecs / 3600, (diffSecs % 3600) / 60, diffSecs % 60)

    var familyMembers by remember { mutableIntStateOf(4) }
    var fitrPerPerson by remember { mutableStateOf("25") }
    var khatmCompletedDays by remember { mutableIntStateOf(1) }

    val imsakiyahDays = remember(settings) {
        (0 until 30).map { offset -> viewModel.computeScheduleForOffset(settings, offset) }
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
            title = L10n.tr(lang, "رمضان والصيام", "Ramadan & Fasting", "Ramadan & Jeûne"),
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Banner with Ramadan Lantern Artwork & Time-of-Day Sky
            item {
                val previewPainter = if (LocalInspectionMode.current) painterResource(R.drawable.img_ramadan_banner_1798404171400) else null
                Card(
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.dp, atmosphere.borderGlow.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth().height(198.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = R.drawable.img_ramadan_banner_1798404171400,
                            contentDescription = "Ramadan crescent and lantern",
                            placeholder = previewPainter,
                            error = previewPainter,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(atmosphere.horizontalOverlayBrush)
                        )
                        AtmosphericSkyCanvas(
                            period = atmosphere.period,
                            modifier = Modifier.matchParentSize()
                        )
                        Column(
                            modifier = Modifier.fillMaxSize().padding(18.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isFastingWindow) {
                                        L10n.tr(lang, "العد التنازلي للإفطار (المغرب)", "Countdown to Iftar (Maghrib)", "Compte à rebours Iftar")
                                    } else {
                                        L10n.tr(lang, "العد التنازلي للسحور والفجر", "Countdown to Suhoor / Fajr", "Compte à rebours Sahour")
                                    },
                                    color = atmosphere.accent,
                                    style = MaterialTheme.typography.titleMedium,
                                    modifier = Modifier.weight(1f)
                                )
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
                                            color = atmosphere.accent,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                            Text(
                                text = countdown,
                                color = Color.White,
                                fontSize = 38.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = L10n.tr(
                                    lang,
                                    "الإمساك: ${todaySchedule.imsakTime}   •   الإفطار: ${todaySchedule.iftarTime}",
                                    "Imsak: ${todaySchedule.imsakTime}   •   Iftar: ${todaySchedule.iftarTime}",
                                    "Imsak : ${todaySchedule.imsakTime}   •   Iftar : ${todaySchedule.iftarTime}"
                                ),
                                color = Color(0xFFE7F5EE),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Daily Fasting & Taraweeh Tracker
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = L10n.tr(lang, "متابعة الصيام والتراويح اليوم", "Today's Fasting & Taraweeh", "Jeûne & Tarawih"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        SunnahCheckRow(L10n.tr(lang, "أتممت صيام اليوم بحمد الله", "Completed today's fast", "Jeûne accompli"), todayLog?.fastingDone == true) {
                            viewModel.toggleSunnahWorship(viewModel.todayDateKey, "fasting")
                        }
                        SunnahCheckRow(L10n.tr(lang, "صلاة التراويح / القيام", "Prayed Taraweeh", "Prière de Tarawih"), todayLog?.taraweehDone == true) {
                            viewModel.toggleSunnahWorship(viewModel.todayDateKey, "taraweeh")
                        }
                        IslamicValueSlider(
                            label = L10n.tr(lang, "ورد ختم القرآن (جزء / يوم)", "Quran Khatm Plan (Juz/day)", "Plan Khatm (Juz/jour)"),
                            value = khatmCompletedDays,
                            valueRange = 0..30,
                            step = 1,
                            valueFormatter = { v -> "$v / 30" },
                            minLabel = "0",
                            maxLabel = "30",
                            onValueChange = { khatmCompletedDays = it },
                            sliderTestTag = "ramadan_khatm_slider"
                        )
                    }
                }
            }

            // Laylat al-Qadr & Last 10 Nights (RM-012, RM-013)
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = L10n.tr(lang, "العشر الأواخر وليلة القدر", "Last 10 Nights & Laylat al-Qadr", "Les 10 Dernières Nuits"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = "اللَّهُمَّ إِنَّكَ عَفُوٌّ تُحِبُّ الْعَفْوَ فَاعْفُ عَنِّي",
                            fontFamily = AmiriFontFamily,
                            fontSize = 22.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = L10n.tr(
                                lang,
                                "تُتحرّى ليلة القدر في الليالي الوترية من العشر الأواخر (٢١، ٢٣، ٢٥، ٢٧، ٢٩ رمضان) بالقيام، الدعاء، قراءة القرآن، والصدقة.",
                                "Seek Laylat al-Qadr in the odd nights of the last 10 nights (21, 23, 25, 27, 29) through night prayer, Quran, charity, and dua.",
                                "Recherchez la Nuit du Destin durant les nuits impaires des dix derniers jours."
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            // Zakat al-Fitr Calculator (RM-014)
            item {
                val perPerson = fitrPerPerson.toDoubleOrNull() ?: 0.0
                val totalFitr = familyMembers * perPerson
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = L10n.tr(lang, "حاسبة زكاة الفطر", "Zakat al-Fitr Calculator", "Calculateur Zakat al-Fitr"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        IslamicValueSlider(
                            label = L10n.tr(lang, "عدد أفراد الأسرة", "Household Members", "Membres du foyer"),
                            value = familyMembers,
                            valueRange = 1..30,
                            step = 1,
                            valueFormatter = { v -> L10n.tr(lang, "$v أفراد", "$v", "$v") },
                            minLabel = "1",
                            maxLabel = "30",
                            onValueChange = { familyMembers = it },
                            sliderTestTag = "ramadan_fitr_members_slider"
                        )
                        OutlinedTextField(
                            value = fitrPerPerson,
                            onValueChange = { fitrPerPerson = it.filter { ch -> ch.isDigit() || ch == '.' } },
                            label = { Text(L10n.tr(lang, "قيمة الفرد الواحد بعملتك المحلية", "Amount per person (local currency)", "Montant par personne")) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = L10n.tr(
                                    lang,
                                    "إجمالي زكاة الفطر المستحقة: ${String.format(Locale.US, "%.2f", totalFitr)} (تُخرج قبل صلاة العيد)",
                                    "Total Zakat al-Fitr Due: ${String.format(Locale.US, "%.2f", totalFitr)} (pay before Eid prayer)",
                                    "Total Zakat al-Fitr : ${String.format(Locale.US, "%.2f", totalFitr)}"
                                ),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // 30-Day Imsakiyah Schedule (RM-001)
            item {
                Text(
                    text = L10n.tr(lang, "إمساكية ٣٠ يوماً القادمة", "30-Day Imsakiyah Schedule", "Calendrier Imsakiyah (30 jours)"),
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(imsakiyahDays) { day ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(day.dateKey, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("${L10n.tr(lang, "إمساك", "Imsak", "Imsak")} ${day.imsakTime}", style = MaterialTheme.typography.bodySmall)
                    Text("${L10n.tr(lang, "فجر", "Fajr", "Fajr")} ${day.entryFor(PrayerType.FAJR).formatted24h()}", style = MaterialTheme.typography.bodySmall)
                    Text("${L10n.tr(lang, "إفطار", "Iftar", "Iftar")} ${day.iftarTime}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun SubScreenTopBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("subscreen_back_button")) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
        }
        Text(text = title, style = MaterialTheme.typography.titleLarge)
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    accent: Color,
    tintBrush: Brush? = null,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (tintBrush != null) Color.Transparent else MaterialTheme.colorScheme.surfaceContainer
        ),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .then(if (tintBrush != null) Modifier.background(tintBrush) else Modifier)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent, fontWeight = FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SunnahCheckRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Checkbox(checked = checked, onCheckedChange = { onToggle() })
    }
}
