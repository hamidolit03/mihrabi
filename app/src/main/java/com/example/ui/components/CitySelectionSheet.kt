package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditLocationAlt
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.UserSettings
import com.example.domain.CalculationMethod
import com.example.domain.CityLocation
import com.example.domain.PrayerOffsets
import com.example.domain.PrayerTimeCalculator
import com.example.domain.PrayerType
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.viewmodel.CitySearchUiState
import com.example.viewmodel.MihrabViewModel
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitySelectionSheet(
    viewModel: MihrabViewModel,
    settings: UserSettings,
    lang: AppLanguage,
    onRequestGps: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val keyboard = LocalSoftwareKeyboardController.current
    val searchState by viewModel.citySearchState.collectAsStateWithLifecycle()

    // 0 = Search Cities (Online + Offline), 1 = Customize Selection
    var activeTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    // Editable customization form fields (initialized from current settings)
    var editNameAr by remember(settings.cityNameAr) { mutableStateOf(settings.cityNameAr) }
    var editNameEn by remember(settings.cityNameEn) { mutableStateOf(settings.cityNameEn) }
    var editLatText by remember(settings.latitude) {
        mutableStateOf(String.format(Locale.US, "%.4f", settings.latitude))
    }
    var editLonText by remember(settings.longitude) {
        mutableStateOf(String.format(Locale.US, "%.4f", settings.longitude))
    }
    var editTimeZone by remember(settings.timeZoneId) { mutableStateOf(settings.timeZoneId) }
    var editCalcMethod by remember(settings.calcMethod) { mutableStateOf(settings.calcMethod) }
    var editOffsets by remember(settings.offsets) { mutableStateOf(settings.offsets) }
    var validationError by remember { mutableStateOf<String?>(null) }

    fun loadCityIntoEditor(city: CityLocation) {
        editNameAr = city.nameAr
        editNameEn = city.nameEn
        editLatText = String.format(Locale.US, "%.4f", city.latitude)
        editLonText = String.format(Locale.US, "%.4f", city.longitude)
        editTimeZone = city.timeZoneId
        validationError = null
        activeTab = 1
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.clearCitySearch() }
    }

    val offlineMatches = remember(searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) {
            PrayerTimeCalculator.presetCities
        } else {
            PrayerTimeCalculator.presetCities.filter {
                it.nameAr.contains(q, ignoreCase = true) ||
                    it.nameEn.contains(q, ignoreCase = true) ||
                    it.countryAr.contains(q, ignoreCase = true) ||
                    it.countryEn.contains(q, ignoreCase = true)
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.testTag("city_selection_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .heightIn(max = 620.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Sheet Title + GPS Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = L10n.tr(lang, "تحديد المدينة وتخصيصها", "City Selection & Customization", "Ville et personnalisation"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = L10n.tr(
                            lang,
                            "الحالية: ${settings.cityNameAr} (${settings.timeZoneId})",
                            "Current: ${settings.cityNameEn} (${settings.timeZoneId})",
                            "Actuelle : ${settings.cityNameEn} (${settings.timeZoneId})"
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                FilledTonalButton(
                    onClick = {
                        onRequestGps()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier.testTag("city_sheet_gps_button")
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(L10n.tr(lang, "موقعي GPS", "My GPS", "Mon GPS"))
                }
            }

            // Cohesive RTL-Safe Pill Mode Switcher: Search Cities vs Customize Selection
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val searchSelected = activeTab == 0
                    val searchBg by animateColorAsState(
                        targetValue = if (searchSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        animationSpec = tween(200),
                        label = "cityTabSearchBg"
                    )
                    val searchFg by animateColorAsState(
                        targetValue = if (searchSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(200),
                        label = "cityTabSearchFg"
                    )
                    Surface(
                        onClick = { activeTab = 0 },
                        shape = RoundedCornerShape(12.dp),
                        color = searchBg,
                        border = if (searchSelected) {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                        } else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("city_tab_search")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = null,
                                tint = searchFg,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = L10n.tr(lang, "بحث عن مدينة", "Search Cities", "Rechercher"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (searchSelected) FontWeight.Bold else FontWeight.Medium,
                                color = searchFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    val customSelected = activeTab == 1
                    val customBg by animateColorAsState(
                        targetValue = if (customSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        animationSpec = tween(200),
                        label = "cityTabCustomBg"
                    )
                    val customFg by animateColorAsState(
                        targetValue = if (customSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        animationSpec = tween(200),
                        label = "cityTabCustomFg"
                    )
                    Surface(
                        onClick = { activeTab = 1 },
                        shape = RoundedCornerShape(12.dp),
                        color = customBg,
                        border = if (customSelected) {
                            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                        } else null,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("city_tab_customize")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = null,
                                tint = customFg,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = L10n.tr(lang, "تعديل وتخصيص", "Customize", "Personnaliser"),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (customSelected) FontWeight.Bold else FontWeight.Medium,
                                color = customFg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            if (activeTab == 0) {
                // Sleek, Compact Single-Line Live Search Bar
                var isSearchFocused by remember { mutableStateOf(false) }
                val searchBorderColor by animateColorAsState(
                    targetValue = if (isSearchFocused) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    },
                    animationSpec = tween(180),
                    label = "citySearchBorder"
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(if (isSearchFocused) 1.5.dp else 1.dp, searchBorderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 12.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = null,
                            tint = if (isSearchFocused) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = L10n.tr(
                                        lang,
                                        "ابحث عن مدينة (فاس، جدة، مراكش...)",
                                        "Search city (Fez, Jeddah, Lyon...)",
                                        "Rechercher une ville..."
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { newVal ->
                                    searchQuery = newVal
                                    viewModel.searchCitiesOnline(newVal)
                                },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(
                                    onSearch = {
                                        keyboard?.hide()
                                        viewModel.searchCitiesOnline(searchQuery)
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .onFocusChanged { isSearchFocused = it.isFocused }
                                    .testTag("city_search_input")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    searchQuery = ""
                                    viewModel.clearCitySearch()
                                },
                                modifier = Modifier.testTag("city_search_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = L10n.tr(lang, "مسح البحث", "Clear search", "Effacer"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        } else {
                            Spacer(Modifier.width(8.dp))
                        }
                    }
                }

                // Travel Mode quick toggle strip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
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
                                text = L10n.tr(lang, "وضع السفر (إظهار رخصة القصر)", "Travel Mode (Qasr hint)", "Mode Voyage (Qasr)"),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                        Switch(
                            checked = settings.travelModeEnabled,
                            onCheckedChange = { viewModel.setTravelMode(it) },
                            modifier = Modifier.testTag("city_sheet_travel_switch")
                        )
                    }
                }

                // Combined Online Worldwide Results + Instant Offline Presets
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    // Online Search Status & Results Section
                    when (val st = searchState) {
                        is CitySearchUiState.Idle -> Unit
                        is CitySearchUiState.Searching -> {
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp
                                        )
                                        Text(
                                            text = L10n.tr(
                                                lang,
                                                "جارٍ البحث عالمياً عن «${st.query}»...",
                                                "Searching worldwide for \"${st.query}\"...",
                                                "Recherche mondiale pour « ${st.query} »..."
                                            ),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }

                        is CitySearchUiState.Error -> {
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = st.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                editNameAr = searchQuery.trim()
                                                editNameEn = searchQuery.trim()
                                                activeTab = 1
                                            }
                                        ) {
                                            Icon(Icons.Filled.EditLocationAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(L10n.tr(lang, "إدخال المدينة وتخصيصها يدوياً", "Enter & Customize Manually", "Saisir manuellement"))
                                        }
                                    }
                                }
                            }
                        }

                        is CitySearchUiState.Results -> {
                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp, start = 4.dp, end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Public,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = L10n.tr(
                                            lang,
                                            "نتائج البحث المباشر (${st.cities.size})",
                                            "Live Worldwide Results (${st.cities.size})",
                                            "Résultats en ligne (${st.cities.size})"
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            if (st.cities.isEmpty()) {
                                item {
                                    Surface(
                                        color = MaterialTheme.colorScheme.surfaceContainer,
                                        shape = RoundedCornerShape(14.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = L10n.tr(
                                                    lang,
                                                    "لم يتم العثور على نتائج مطابقة لـ «${st.query}». يمكنك إضافتها وتخصيصها يدوياً.",
                                                    "No exact results for \"${st.query}\". You can add and customize it manually.",
                                                    "Aucun résultat pour « ${st.query} ». Ajoutez-la manuellement."
                                                ),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            OutlinedButton(
                                                onClick = {
                                                    editNameAr = st.query
                                                    editNameEn = st.query
                                                    activeTab = 1
                                                }
                                            ) {
                                                Icon(Icons.Filled.EditLocationAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text(L10n.tr(lang, "تخصيص «${st.query}» يدوياً", "Customize \"${st.query}\"", "Personnaliser"))
                                            }
                                        }
                                    }
                                }
                            } else {
                                items(
                                    items = st.cities,
                                    key = { "online_${it.nameEn}_${it.latitude}_${it.longitude}" }
                                ) { city ->
                                    CityResultRow(
                                        city = city,
                                        lang = lang,
                                        isOnlineResult = true,
                                        onSelect = {
                                            viewModel.selectCity(city)
                                            onDismiss()
                                        },
                                        onCustomize = { loadCityIntoEditor(city) }
                                    )
                                }
                            }
                        }
                    }

                    // Offline Preset Cities Section
                    if (offlineMatches.isNotEmpty()) {
                        item {
                            Text(
                                text = if (searchQuery.isBlank()) {
                                    L10n.tr(lang, "المدن الشائعة (تعمل دون إنترنت)", "Popular Cities (Offline)", "Villes populaires (Hors ligne)")
                                } else {
                                    L10n.tr(lang, "من القائمة المحلية", "From Offline Presets", "Liste locale")
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                            )
                        }
                        items(
                            items = offlineMatches,
                            key = { "preset_${it.nameEn}_${it.latitude}" }
                        ) { city ->
                            CityResultRow(
                                city = city,
                                lang = lang,
                                isOnlineResult = false,
                                onSelect = {
                                    viewModel.selectCity(city)
                                    onDismiss()
                                },
                                onCustomize = { loadCityIntoEditor(city) }
                            )
                        }
                    }
                }
            } else {
                // Tab 2: Full User Customization Panel (Name, Coordinates, Timezone, Method, Prayer Offsets)
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item {
                        Text(
                            text = L10n.tr(
                                lang,
                                "عدّل اسم المدينة أو الإحداثيات أو المنطقة الزمنية وطريقة الحساب وضبط الدقائق بما يتطابق مع مسجدك المحلي.",
                                "Customize city name, coordinates, timezone, calculation method, and minute adjustments to match your local mosque.",
                                "Personnalisez le nom de ville, coordonnées, fuseau horaire, méthode de calcul et ajustements."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = editNameAr,
                                onValueChange = { editNameAr = it; validationError = null },
                                label = { Text(L10n.tr(lang, "اسم المدينة (عربي)", "City Name (Arabic)", "Ville (Arabe)")) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("custom_city_name_ar")
                            )
                            OutlinedTextField(
                                value = editNameEn,
                                onValueChange = { editNameEn = it; validationError = null },
                                label = { Text(L10n.tr(lang, "الاسم (إنجليزي)", "City Name (EN)", "Ville (EN)")) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("custom_city_name_en")
                            )
                        }
                    }

                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = editLatText,
                                onValueChange = { editLatText = it; validationError = null },
                                label = { Text(L10n.tr(lang, "خط العرض (Lat)", "Latitude", "Latitude")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("custom_city_lat")
                            )
                            OutlinedTextField(
                                value = editLonText,
                                onValueChange = { editLonText = it; validationError = null },
                                label = { Text(L10n.tr(lang, "خط الطول (Lon)", "Longitude", "Longitude")) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("custom_city_lon")
                            )
                        }
                    }

                    // TimeZone Selector
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedTextField(
                                value = editTimeZone,
                                onValueChange = { editTimeZone = it },
                                label = { Text(L10n.tr(lang, "المنطقة الزمنية (TimeZone)", "Time Zone ID", "Fuseau horaire")) },
                                leadingIcon = { Icon(Icons.Outlined.Schedule, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_city_tz")
                            )
                            val quickTimeZones = remember {
                                listOf(
                                    TimeZone.getDefault().id,
                                    "Africa/Casablanca",
                                    "Asia/Riyadh",
                                    "Africa/Cairo",
                                    "Asia/Dubai",
                                    "Africa/Algiers",
                                    "Africa/Tunis",
                                    "Europe/Paris",
                                    "Europe/London",
                                    "Asia/Istanbul",
                                    "America/New_York"
                                ).distinct()
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(quickTimeZones) { tz ->
                                    FilterChip(
                                        selected = editTimeZone == tz,
                                        onClick = { editTimeZone = tz },
                                        label = { Text(tz, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }
                        }
                    }

                    // Calculation Method Selector for this city
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = L10n.tr(lang, "طريقة حساب المواقيت لهذه المدينة", "Calculation Method", "Méthode de calcul"),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(CalculationMethod.entries) { method ->
                                    FilterChip(
                                        selected = editCalcMethod == method,
                                        onClick = { editCalcMethod = method },
                                        label = {
                                            Text(L10n.tr(lang, method.titleAr, method.titleEn, method.titleFr))
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Manual Minute Offsets for User Fine-Tuning (Sliders)
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = L10n.tr(
                                            lang,
                                            "ضبط يدوي لدقائق المواقيت (توافق المسجد المحلي)",
                                            "Fine-Tune Prayer Minutes (Local Mosque Match)",
                                            "Ajustement manuel (minutes)"
                                        ),
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (editOffsets != PrayerOffsets()) {
                                        androidx.compose.material3.TextButton(
                                            onClick = { editOffsets = PrayerOffsets() }
                                        ) {
                                            Text(L10n.tr(lang, "تصفير", "Reset", "Zéro"))
                                        }
                                    }
                                }
                                listOf(
                                    PrayerType.FAJR to editOffsets.fajr,
                                    PrayerType.DHUHR to editOffsets.dhuhr,
                                    PrayerType.ASR to editOffsets.asr,
                                    PrayerType.MAGHRIB to editOffsets.maghrib,
                                    PrayerType.ISHA to editOffsets.isha
                                ).forEach { (type, mins) ->
                                    val prayerTitle = when (lang) {
                                        AppLanguage.AR -> type.nameAr
                                        AppLanguage.EN -> type.nameEn
                                        AppLanguage.FR -> type.nameFr
                                    }
                                    IslamicValueSlider(
                                        label = prayerTitle,
                                        value = mins,
                                        valueRange = -30..30,
                                        step = 1,
                                        valueFormatter = { v ->
                                            val unit = L10n.tr(lang, "د", "m", "min")
                                            if (v > 0) "+$v $unit" else "$v $unit"
                                        },
                                        minLabel = "-30",
                                        centerLabel = "0",
                                        maxLabel = "+30",
                                        onValueChange = { next ->
                                            editOffsets = updateOffset(editOffsets, type, next)
                                        },
                                        sliderTestTag = "custom_city_offset_slider_${type.key}"
                                    )
                                }
                            }
                        }
                    }

                    if (validationError != null) {
                        item {
                            Text(
                                text = validationError!!,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                val parsedLat = editLatText.trim().replace(',', '.').toDoubleOrNull()
                                val parsedLon = editLonText.trim().replace(',', '.').toDoubleOrNull()
                                if (parsedLat == null || parsedLat !in -90.0..90.0 ||
                                    parsedLon == null || parsedLon !in -180.0..180.0
                                ) {
                                    validationError = L10n.tr(
                                        lang,
                                        "يرجى إدخال إحداثيات صحيحة (خط العرض بين -90 و 90، وخط الطول بين -180 و 180).",
                                        "Please enter valid coordinates (Lat -90..90, Lon -180..180).",
                                        "Veuillez saisir des coordonnées valides."
                                    )
                                    return@Button
                                }
                                viewModel.applyCustomCitySelection(
                                    cityNameAr = editNameAr,
                                    cityNameEn = editNameEn,
                                    latitude = parsedLat,
                                    longitude = parsedLon,
                                    timeZoneId = editTimeZone,
                                    calcMethod = editCalcMethod,
                                    offsets = editOffsets
                                )
                                onDismiss()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("save_custom_city_button")
                        ) {
                            Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(L10n.tr(lang, "حفظ وتطبيق اختيار المدينة", "Save & Apply City", "Enregistrer la ville"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CityResultRow(
    city: CityLocation,
    lang: AppLanguage,
    isOnlineResult: Boolean,
    onSelect: () -> Unit,
    onCustomize: () -> Unit
) {
    val title = if (lang == AppLanguage.AR) city.nameAr else city.nameEn
    val country = if (lang == AppLanguage.AR) city.countryAr else city.countryEn
    val coordsText = String.format(Locale.US, "%.2f, %.2f • %s", city.latitude, city.longitude, city.timeZoneId)

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onSelect)
    ) {
        ListItem(
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            headlineContent = {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            supportingContent = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    if (country.isNotBlank()) {
                        Text(
                            text = country,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = coordsText,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            },
            leadingContent = {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isOnlineResult) Icons.Filled.Public else Icons.Outlined.LocationCity,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            },
            trailingContent = {
                IconButton(
                    onClick = onCustomize,
                    modifier = Modifier.testTag("customize_city_${city.nameEn}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = L10n.tr(lang, "تعديل وتخصيص المدينة", "Customize city", "Personnaliser"),
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        )
    }
}

private fun updateOffset(current: PrayerOffsets, type: PrayerType, minutes: Int): PrayerOffsets = when (type) {
    PrayerType.FAJR -> current.copy(fajr = minutes)
    PrayerType.SUNRISE -> current.copy(sunrise = minutes)
    PrayerType.DHUHR -> current.copy(dhuhr = minutes)
    PrayerType.ASR -> current.copy(asr = minutes)
    PrayerType.MAGHRIB -> current.copy(maghrib = minutes)
    PrayerType.ISHA -> current.copy(isha = minutes)
}
