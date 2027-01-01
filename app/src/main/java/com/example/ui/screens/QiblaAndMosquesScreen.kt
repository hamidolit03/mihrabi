package com.example.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.net.Uri
import android.provider.Settings
import android.view.Display
import android.view.Surface
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.domain.PrayerTimeCalculator
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.location.DeviceLocationHelper
import com.example.location.RealGpsFix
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
import com.example.viewmodel.MosquesUiState
import java.util.Locale
import kotlin.math.*

@Composable
fun QiblaAndMosquesScreen(
    viewModel: MihrabViewModel,
    initialSubTab: Int? = null,
    onClearInitialSubTab: () -> Unit = {},
    onOpenDrawer: () -> Unit = {}
) {
    val context = LocalContext.current
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val nowMillis by viewModel.nowMillis.collectAsStateWithLifecycle()
    val mosquesState by viewModel.mosquesState.collectAsStateWithLifecycle()
    val favoriteMosques by viewModel.favoriteMosques.collectAsStateWithLifecycle()
    val lang = settings.language
    val todaySchedule = remember(settings, nowMillis / 60_000L) { viewModel.computeScheduleForOffset(settings, 0) }
    val isDarkSurface = settings.themeMode == ThemeMode.DARK ||
        (settings.themeMode == ThemeMode.SYSTEM && isSystemInDarkTheme())
    val atmosphere = rememberDayTimeAtmosphere(nowMillis, todaySchedule, isDarkSurface)

    var selectedSubTab by remember { mutableIntStateOf(initialSubTab ?: 0) } // 0 = Qibla, 1 = Mosques

    LaunchedEffect(initialSubTab) {
        if (initialSubTab != null) {
            selectedSubTab = initialSubTab
            onClearInitialSubTab()
        }
    }

    val cityDisplayName = if (lang == AppLanguage.AR) settings.cityNameAr else settings.cityNameEn
    val heroBearing = remember(settings.latitude, settings.longitude) {
        PrayerTimeCalculator.calculateQiblaBearing(settings.latitude, settings.longitude)
    }
    val heroDistanceKm = remember(settings.latitude, settings.longitude) {
        PrayerTimeCalculator.calculateDistanceToMakkahKm(settings.latitude, settings.longitude)
    }
    val heroState = rememberCollapsibleHeroState(
        expandedHeight = 200.dp,
        collapsedHeight = 72.dp
    )
    val topBarBg by animateColorAsState(
        targetValue = if (heroState.collapseFraction > 0.02f) MaterialTheme.colorScheme.surface.copy(alpha = 0.96f) else Color.Transparent,
        animationSpec = tween(200),
        label = "qiblaTopBarBg"
    )
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_prayer_hero_1798404169176)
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
                    .testTag("qibla_pinned_top_bar"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    onClick = onOpenDrawer,
                    modifier = Modifier.testTag("qibla_drawer_menu_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Menu,
                        contentDescription = L10n.tr(lang, "القائمة الجانبية", "Open navigation menu", "Ouvrir le menu")
                    )
                }
                Text(
                    text = L10n.tr(lang, "القبلة والمساجد القريبة", "Qibla & Mosques", "Qibla & Mosquées"),
                    style = MaterialTheme.typography.titleLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }

            // 2. Pinned Collapsible Illuminated Qibla Banner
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
                        .testTag("qibla_hero_collapsible_card")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            model = R.drawable.img_prayer_hero_1798404169176,
                            contentDescription = L10n.tr(lang, "القبلة والمساجد", "Qibla & Mosques", "Qibla"),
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

                        // (B) Calligraphic Ayah & City Qibla Summary Pill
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
                                        "فَوَلِّ وَجْهَكَ شَطْرَ الْمَسْجِدِ الْحَرَامِ",
                                        "Turn Your Face Toward Al-Masjid Al-Haram",
                                        "Tourne ton visage vers la Mosquée Sacrée"
                                    ),
                                    fontFamily = AmiriFontFamily,
                                    fontSize = if (lang == AppLanguage.AR) 22.sp else 17.sp,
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
                                                imageVector = Icons.Filled.Explore,
                                                contentDescription = null,
                                                tint = atmosphere.accent,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = String.format(
                                                    Locale.US,
                                                    "%s • %.1f° • %,.0f %s",
                                                    cityDisplayName,
                                                    heroBearing,
                                                    heroDistanceKm,
                                                    L10n.tr(lang, "كم", "km", "km")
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

                        // (C) RTL-Safe Mode Switcher — ALWAYS stays locked inside the banner
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            MihrabSegmentedSwitch(
                                options = listOf(
                                    MihrabSegmentOption(
                                        label = L10n.tr(lang, "بوصلة القبلة", "Qibla Compass", "Boussole Qibla"),
                                        icon = Icons.Filled.Explore,
                                        testTag = "tab_qibla_compass"
                                    ),
                                    MihrabSegmentOption(
                                        label = L10n.tr(lang, "المساجد القريبة", "Mosques", "Mosquées"),
                                        icon = Icons.Filled.Mosque,
                                        testTag = "tab_nearby_mosques"
                                    )
                                ),
                                selectedIndex = selectedSubTab,
                                onSelect = { selectedSubTab = it },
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

            // 3. Scrollable Content Area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                if (selectedSubTab == 0) {
                    QiblaCompassView(
                        latitude = settings.latitude,
                        longitude = settings.longitude,
                        cityName = cityDisplayName,
                        lang = lang
                    )
                } else {
                    NearbyMosquesView(
                        viewModel = viewModel,
                        mosquesState = mosquesState,
                        favoriteIds = favoriteMosques.map { it.mosqueId }.toSet(),
                        lang = lang,
                        onNavigate = { lat, lon, name ->
                            val uri = Uri.parse("geo:$lat,$lon?q=$lat,$lon(${Uri.encode(name)})")
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun QiblaCompassView(
    latitude: Double,
    longitude: Double,
    cityName: String,
    lang: AppLanguage
) {
    val context = LocalContext.current
    val qiblaBearing = remember(latitude, longitude) {
        PrayerTimeCalculator.calculateQiblaBearing(latitude, longitude)
    }
    val distanceKm = remember(latitude, longitude) {
        PrayerTimeCalculator.calculateDistanceToMakkahKm(latitude, longitude)
    }

    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var magneticFieldMicroTesla by remember { mutableFloatStateOf(45f) }
    var hasSensor by remember { mutableStateOf(true) }
    var showCalibrationHelp by remember { mutableStateOf(false) }

    DisposableEffect(context) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val dm = context.getSystemService(DisplayManager::class.java)
        val rotSensor = sm.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val magSensor = sm.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
        val accSensor = sm.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (rotSensor == null && (magSensor == null || accSensor == null)) {
            hasSensor = false
            onDispose {}
        } else {
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val rotationMatrix = FloatArray(9)
                    val remappedMatrix = FloatArray(9)
                    val orientation = FloatArray(3)
                    val displayRotation = dm?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: Surface.ROTATION_0

                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                            remapForDisplay(rotationMatrix, remappedMatrix, displayRotation)
                            SensorManager.getOrientation(remappedMatrix, orientation)
                            val deg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                            azimuthDeg = deg
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            val mag = sqrt(
                                event.values[0] * event.values[0] +
                                    event.values[1] * event.values[1] +
                                    event.values[2] * event.values[2]
                            )
                            magneticFieldMicroTesla = mag
                            if (rotSensor == null && SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                                remapForDisplay(rotationMatrix, remappedMatrix, displayRotation)
                                SensorManager.getOrientation(remappedMatrix, orientation)
                                azimuthDeg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
                            }
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                        }
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
            }
            rotSensor?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            magSensor?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            if (rotSensor == null) {
                accSensor?.let { sm.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
            }
            onDispose { sm.unregisterListener(listener) }
        }
    }

    val relativeQibla = ((qiblaBearing.toFloat() - azimuthDeg + 540f) % 360f) - 180f
    val isAligned = abs(relativeQibla) <= 5f && hasSensor
    val animatedDialRotation by animateFloatAsState(
        targetValue = -azimuthDeg,
        animationSpec = spring(stiffness = 180f, dampingRatio = 0.78f),
        label = "dialRotation"
    )
    val animatedQiblaRotation by animateFloatAsState(
        targetValue = qiblaBearing.toFloat() - azimuthDeg,
        animationSpec = spring(stiffness = 180f, dampingRatio = 0.78f),
        label = "qiblaNeedleRotation"
    )
    val magneticInterference = magneticFieldMicroTesla < 22f || magneticFieldMicroTesla > 68f

    val primaryColor = MaterialTheme.colorScheme.primary
    val goldColor = MaterialTheme.colorScheme.secondary
    val outlineColor = MaterialTheme.colorScheme.outline
    val surfaceColor = MaterialTheme.colorScheme.surfaceContainer

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            if (magneticInterference) {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        Text(
                            text = L10n.tr(
                                lang,
                                "تداخل مغناطيسي مرتفع (${magneticFieldMicroTesla.toInt()} μT). حرّك الهاتف بشكل رقم 8 لمعايرة البوصلة.",
                                "Magnetic interference detected (${magneticFieldMicroTesla.toInt()} μT). Move device in a figure-8.",
                                "Interférence magnétique (${magneticFieldMicroTesla.toInt()} μT). Faites un 8 pour calibrer."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = surfaceColor),
                border = BorderStroke(
                    if (isAligned) 2.5.dp else 1.dp,
                    if (isAligned) primaryColor else outlineColor.copy(alpha = 0.3f)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (isAligned) {
                            L10n.tr(lang, "أنت متجه نحو القبلة الشريفة", "Aligned with the Qibla!", "Aligné avec la Qibla !")
                        } else {
                            L10n.tr(lang, "اتجاه الكعبة المشرفة من $cityName", "Qibla Direction from $cityName", "Direction Qibla depuis $cityName")
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = if (isAligned) primaryColor else MaterialTheme.colorScheme.onSurface
                    )

                    Box(
                        modifier = Modifier
                            .size(260.dp)
                            .padding(6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val radius = min(cx, cy) - 10f

                            // Outer sanctuary ring
                            drawCircle(
                                color = primaryColor.copy(alpha = 0.08f),
                                radius = radius,
                                center = Offset(cx, cy)
                            )
                            drawCircle(
                                color = if (isAligned) primaryColor else outlineColor.copy(alpha = 0.45f),
                                radius = radius,
                                center = Offset(cx, cy),
                                style = Stroke(width = 4f)
                            )

                            // Compass ticks rotating with device heading
                            rotate(degrees = animatedDialRotation, pivot = Offset(cx, cy)) {
                                for (angle in 0 until 360 step 10) {
                                    val rad = Math.toRadians(angle.toDouble())
                                    val isMajor = angle % 90 == 0
                                    val innerR = radius - if (isMajor) 22f else 12f
                                    drawLine(
                                        color = if (angle == 0) Color(0xFFD93829) else outlineColor.copy(alpha = if (isMajor) 0.9f else 0.4f),
                                        start = Offset(cx + innerR * sin(rad).toFloat(), cy - innerR * cos(rad).toFloat()),
                                        end = Offset(cx + (radius - 3f) * sin(rad).toFloat(), cy - (radius - 3f) * cos(rad).toFloat()),
                                        strokeWidth = if (isMajor) 4f else 2f,
                                        cap = StrokeCap.Round
                                    )
                                }
                            }

                            // Golden Qibla Pointer Needle
                            rotate(degrees = animatedQiblaRotation, pivot = Offset(cx, cy)) {
                                val tipY = cy - radius + 24f
                                val needlePath = Path().apply {
                                    moveTo(cx, tipY)
                                    lineTo(cx - 16f, cy)
                                    lineTo(cx, cy + 36f)
                                    lineTo(cx + 16f, cy)
                                    close()
                                }
                                drawPath(needlePath, color = if (isAligned) primaryColor else goldColor)
                                // Mini Kaaba cube badge at the tip
                                drawCircle(color = Color(0xFF1A1A1A), radius = 14f, center = Offset(cx, tipY + 4f))
                                drawCircle(color = Color(0xFFFFD885), radius = 14f, center = Offset(cx, tipY + 4f), style = Stroke(width = 3f))
                            }

                            drawCircle(color = primaryColor, radius = 10f, center = Offset(cx, cy))
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format(Locale.US, "%.1f°", qiblaBearing),
                                style = MaterialTheme.typography.headlineSmall,
                                color = primaryColor
                            )
                            Text(
                                text = L10n.tr(lang, "زاوية القبلة", "Qibla Angle", "Angle Qibla"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = String.format(Locale.US, "%,.0f كم", distanceKm),
                                style = MaterialTheme.typography.headlineSmall,
                                color = goldColor
                            )
                            Text(
                                text = L10n.tr(lang, "المسافة إلى مكة", "Distance to Makkah", "Distance La Mecque"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (!hasSensor) {
                        Text(
                            text = L10n.tr(
                                lang,
                                "لا يتوفر حساس بوصلة مغناطيسية في هذا الجهاز. استخدم زاوية القبلة (${qiblaBearing.toInt()}° من الشمال) أو اعرضها على الخريطة.",
                                "Compass sensor unavailable on this device. Use Qibla angle (${qiblaBearing.toInt()}° from North) or open map.",
                                "Capteur boussole indisponible. Utilisez l'angle (${qiblaBearing.toInt()}° du Nord)."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showCalibrationHelp = !showCalibrationHelp },
                    modifier = Modifier.weight(1f).testTag("qibla_calibration_button")
                ) {
                    Icon(Icons.Outlined.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(L10n.tr(lang, "معايرة وإرشادات", "Calibration", "Calibration"))
                }
                Button(
                    onClick = {
                        val uri = Uri.parse(
                            "https://www.google.com/maps/dir/?api=1&origin=$latitude,$longitude&destination=${PrayerTimeCalculator.KAABA_LAT},${PrayerTimeCalculator.KAABA_LON}"
                        )
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    },
                    modifier = Modifier.weight(1f).testTag("qibla_map_button")
                ) {
                    Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(L10n.tr(lang, "القبلة على الخريطة", "View on Map", "Voir sur carte"))
                }
            }
        }

        if (showCalibrationHelp) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = L10n.tr(lang, "إرشادات دقة البوصلة", "Compass Accuracy Tips", "Conseils de précision"),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = L10n.tr(
                                lang,
                                "• ضع الهاتف بشكل مستوٍ وأفقي بعيداً عن المعادن والمغناطيس.\n• حرّك الهاتف على شكل رقم (8) في الهواء لإعادة معايرة الحساس.\n• تعمل البوصلة دون إنترنت بالكامل بمجرد تحديد مدينتك.",
                                "• Hold device flat and away from magnets or metal cases.\n• Move device in a figure-8 motion to recalibrate.\n• Works fully offline once your city is selected.",
                                "• Tenez le téléphone à plat loin des aimants.\n• Effectuez un mouvement en 8 pour calibrer.\n• Fonctionne hors ligne après sélection de la ville."
                            ),
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

private fun remapForDisplay(inR: FloatArray, outR: FloatArray, rotation: Int) {
    when (rotation) {
        Surface.ROTATION_90 -> SensorManager.remapCoordinateSystem(inR, SensorManager.AXIS_Y, SensorManager.AXIS_MINUS_X, outR)
        Surface.ROTATION_180 -> SensorManager.remapCoordinateSystem(inR, SensorManager.AXIS_MINUS_X, SensorManager.AXIS_MINUS_Y, outR)
        Surface.ROTATION_270 -> SensorManager.remapCoordinateSystem(inR, SensorManager.AXIS_MINUS_Y, SensorManager.AXIS_X, outR)
        else -> System.arraycopy(inR, 0, outR, 0, 9)
    }
}

@Composable
private fun NearbyMosquesView(
    viewModel: MihrabViewModel,
    mosquesState: MosquesUiState,
    favoriteIds: Set<String>,
    lang: AppLanguage,
    onNavigate: (Double, Double, String) -> Unit
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var selectedRadiusMeters by remember { mutableIntStateOf(5000) }
    var hasAutoPrompted by remember { mutableStateOf(false) }
    var showSuggestDialog by remember { mutableStateOf(false) }
    var suggestMessage by remember { mutableStateOf<String?>(null) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        val granted = perms[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            perms[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            viewModel.locateRealGpsAndFetchMosques(selectedRadiusMeters)
        } else {
            viewModel.onMosqueLocationPermissionDenied()
        }
    }

    fun requestRealLocationAndFetch(radius: Int = selectedRadiusMeters) {
        selectedRadiusMeters = radius
        if (DeviceLocationHelper.hasLocationPermission(context)) {
            viewModel.locateRealGpsAndFetchMosques(radius)
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // Step 1 on entering Nearby Mosques: ensure real GPS location is determined first!
    LaunchedEffect(Unit) {
        val alreadyHasFix = mosquesState is MosquesUiState.Loaded ||
            mosquesState is MosquesUiState.LoadingMosques ||
            mosquesState is MosquesUiState.LocatingGps
        if (!alreadyHasFix) {
            if (DeviceLocationHelper.hasLocationPermission(context)) {
                viewModel.locateRealGpsAndFetchMosques(selectedRadiusMeters)
            } else if (!hasAutoPrompted) {
                hasAutoPrompted = true
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    // Keep radius chip synced if ViewModel auto-expanded from 5km -> 15km
    LaunchedEffect(mosquesState) {
        when (mosquesState) {
            is MosquesUiState.Loaded -> selectedRadiusMeters = mosquesState.radiusMeters
            is MosquesUiState.LoadingMosques -> selectedRadiusMeters = mosquesState.radiusMeters
            is MosquesUiState.FetchError -> selectedRadiusMeters = mosquesState.radiusMeters
            else -> Unit
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("nearby_mosques_container"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when (mosquesState) {
            is MosquesUiState.NeedsLocationPermission -> {
                StepStatusCard(
                    icon = Icons.Filled.MyLocation,
                    stepBadge = L10n.tr(lang, "الخطوة ١ من ٢ • الموقع الحقيقي", "Step 1 of 2 • Real GPS", "Étape 1/2 • Position GPS"),
                    title = L10n.tr(
                        lang,
                        "تحديد موقعك الحقيقي أولاً",
                        "Detect Your Real Location First",
                        "Localisez votre position réelle d'abord"
                    ),
                    message = L10n.tr(
                        lang,
                        "لعرض المساجد القريبة منك بدقة حقيقية وحساب المسافة الصحيحة إليها، يرجى السماح بالوصول إلى موقعك الجغرافي (GPS).",
                        "To fetch real mosques around you with accurate walking & driving distances, please allow GPS location access first.",
                        "Pour afficher les vraies mosquées autour de vous avec les distances exactes, autorisez l'accès GPS."
                    ),
                    primaryLabel = L10n.tr(lang, "السماح بتحديد الموقع وجلب المساجد", "Allow GPS & Find Mosques", "Autoriser le GPS"),
                    primaryTag = "grant_mosque_gps_button",
                    onPrimaryClick = { requestRealLocationAndFetch(selectedRadiusMeters) }
                )
            }

            is MosquesUiState.LocatingGps -> {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mosques_locating_gps_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = L10n.tr(lang, "الخطوة ١ من ٢ • تحديد الموقع الحقيقي", "Step 1 of 2 • Acquiring GPS", "Étape 1/2 • Localisation GPS"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        CircularProgressIndicator()
                        Text(
                            text = L10n.tr(
                                lang,
                                "جارٍ تحديد موقعك الحقيقي عبر GPS...",
                                "Acquiring your real GPS coordinates...",
                                "Acquisition de votre position GPS réelle..."
                            ),
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = L10n.tr(
                                lang,
                                "سيتم جلب المساجد القريبة فور تأكيد إحداثيات موقعك الحالي.",
                                "Nearby mosques will be fetched as soon as your GPS fix is confirmed.",
                                "Les mosquées proches seront chargées dès confirmation du GPS."
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is MosquesUiState.LocationError -> {
                StepStatusCard(
                    icon = Icons.Filled.LocationOff,
                    stepBadge = L10n.tr(lang, "تعذر تحديد الموقع الحقيقي", "GPS Location Needed", "GPS requis"),
                    title = if (mosquesState.isGpsDisabled) {
                        L10n.tr(lang, "خدمة الموقع (GPS) متوقفة", "GPS Location Is Off", "GPS désactivé")
                    } else {
                        L10n.tr(lang, "لم نتمكن من التقاط إشارة GPS", "Could Not Get GPS Fix", "Signal GPS introuvable")
                    },
                    message = mosquesState.message,
                    primaryLabel = L10n.tr(lang, "إعادة تحديد موقعي الحقيقي", "Retry Real GPS Location", "Réessayer le GPS"),
                    primaryTag = "retry_mosque_gps_button",
                    onPrimaryClick = { requestRealLocationAndFetch(selectedRadiusMeters) },
                    secondaryLabel = if (mosquesState.isGpsDisabled) {
                        L10n.tr(lang, "فتح إعدادات الموقع (GPS)", "Open Location Settings", "Paramètres GPS")
                    } else null,
                    onSecondaryClick = if (mosquesState.isGpsDisabled) {
                        { context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)) }
                    } else null
                )
            }

            is MosquesUiState.LoadingMosques -> {
                RealLocationConfirmedBanner(
                    fix = mosquesState.fix,
                    lang = lang,
                    onRefreshGps = { requestRealLocationAndFetch(selectedRadiusMeters) }
                )
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("mosques_loading_list_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = L10n.tr(lang, "الخطوة ٢ من ٢ • جلب المساجد القريبة", "Step 2 of 2 • Fetching Mosques", "Étape 2/2 • Recherche"),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                        CircularProgressIndicator()
                        Text(
                            text = L10n.tr(
                                lang,
                                "جارٍ البحث عن المساجد القريبة ضمن نطاق ${mosquesState.radiusMeters / 1000} كم...",
                                "Fetching mosques within ${mosquesState.radiusMeters / 1000} km of your location...",
                                "Recherche des mosquées dans un rayon de ${mosquesState.radiusMeters / 1000} km..."
                            ),
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            is MosquesUiState.FetchError -> {
                RealLocationConfirmedBanner(
                    fix = mosquesState.fix,
                    lang = lang,
                    onRefreshGps = { requestRealLocationAndFetch(selectedRadiusMeters) }
                )
                StepStatusCard(
                    icon = Icons.Filled.WifiOff,
                    stepBadge = L10n.tr(lang, "تم تحديد الموقع • تعذر الجلب", "GPS Ready • Network Error", "GPS prêt • Erreur réseau"),
                    title = L10n.tr(lang, "تعذر جلب المساجد القريبة", "Failed to Fetch Nearby Mosques", "Échec du chargement"),
                    message = mosquesState.message,
                    primaryLabel = L10n.tr(lang, "إعادة جلب المساجد", "Retry Fetch", "Réessayer"),
                    primaryTag = "retry_fetch_mosques_button",
                    onPrimaryClick = { viewModel.fetchMosquesForCurrentFix(mosquesState.radiusMeters) },
                    secondaryLabel = L10n.tr(lang, "فتح في خرائط Google", "Search in Google Maps", "Ouvrir Google Maps"),
                    onSecondaryClick = {
                        val uri = Uri.parse("geo:${mosquesState.fix.latitude},${mosquesState.fix.longitude}?q=mosque")
                        context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                    }
                )
            }

            is MosquesUiState.Loaded -> {
                RealLocationConfirmedBanner(
                    fix = mosquesState.fix,
                    lang = lang,
                    onRefreshGps = { requestRealLocationAndFetch(selectedRadiusMeters) }
                )

                // Search radius selector chips (2km, 5km, 10km, 25km)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(2000, 5000, 10000, 25000).forEach { rMeters ->
                        val km = rMeters / 1000
                        FilterChip(
                            selected = mosquesState.radiusMeters == rMeters,
                            onClick = {
                                selectedRadiusMeters = rMeters
                                viewModel.fetchMosquesForCurrentFix(rMeters)
                            },
                            label = {
                                Text(L10n.tr(lang, "$km كم", "$km km", "$km km"))
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mosque_radius_${km}km")
                        )
                    }
                }

                // Search + Re-detect GPS Refresh row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MihrabCompactSearchBar(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = L10n.tr(lang, "ابحث باسم المسجد أو الشارع...", "Search nearby mosques...", "Rechercher une mosquée..."),
                        inputTestTag = "mosques_search_input",
                        clearTestTag = "mosques_search_clear_button",
                        clearContentDescription = L10n.tr(lang, "مسح البحث", "Clear search", "Effacer"),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { requestRealLocationAndFetch(selectedRadiusMeters) },
                        modifier = Modifier.testTag("refresh_mosques_button")
                    ) {
                        Icon(
                            Icons.Filled.Refresh,
                            contentDescription = L10n.tr(lang, "تحديث الموقع والمساجد", "Refresh GPS & mosques", "Actualiser")
                        )
                    }
                }

                if (suggestMessage != null) {
                    Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(12.dp)) {
                        Text(
                            text = suggestMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                val filtered = mosquesState.mosques.filter {
                    search.isBlank() ||
                        it.name.contains(search, true) ||
                        it.city.contains(search, true) ||
                        it.address.contains(search, true)
                }

                if (mosquesState.mosques.isEmpty()) {
                    StepStatusCard(
                        icon = Icons.Outlined.Mosque,
                        stepBadge = L10n.tr(
                            lang,
                            "نطاق البحث: ${mosquesState.radiusMeters / 1000} كم",
                            "Radius: ${mosquesState.radiusMeters / 1000} km",
                            "Rayon : ${mosquesState.radiusMeters / 1000} km"
                        ),
                        title = L10n.tr(lang, "لا توجد مساجد مسجّلة ضمن هذا النطاق", "No Mosques Found in This Radius", "Aucune mosquée trouvée"),
                        message = L10n.tr(
                            lang,
                            "لم يتم العثور على مساجد ضمن ${mosquesState.radiusMeters / 1000} كم من موقعك الحالي على خرائط OpenStreetMap. يمكنك توسيع النطاق أو البحث عبر خرائط Google.",
                            "No mosques were listed within ${mosquesState.radiusMeters / 1000} km on OpenStreetMap. Try expanding the search radius or opening Google Maps.",
                            "Aucune mosquée trouvée dans ce rayon. Essayez d'élargir le rayon ou d'ouvrir Google Maps."
                        ),
                        primaryLabel = if (mosquesState.radiusMeters < 25000) {
                            L10n.tr(lang, "توسيع البحث إلى ٢٥ كم", "Expand to 25 km", "Élargir à 25 km")
                        } else {
                            L10n.tr(lang, "تحديث موقعي الحقيقي", "Re-detect GPS", "Actualiser GPS")
                        },
                        primaryTag = "expand_mosque_radius_button",
                        onPrimaryClick = {
                            if (mosquesState.radiusMeters < 25000) {
                                selectedRadiusMeters = 25000
                                viewModel.fetchMosquesForCurrentFix(25000)
                            } else {
                                requestRealLocationAndFetch(selectedRadiusMeters)
                            }
                        },
                        secondaryLabel = L10n.tr(lang, "البحث في خرائط Google", "Search in Google Maps", "Google Maps"),
                        onSecondaryClick = {
                            val uri = Uri.parse("geo:${mosquesState.fix.latitude},${mosquesState.fix.longitude}?q=mosque")
                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                        }
                    )
                } else {
                    Text(
                        text = L10n.tr(
                            lang,
                            "تم العثور على ${filtered.size} مسجد قريب ضمن ${mosquesState.radiusMeters / 1000} كم",
                            "Found ${filtered.size} nearby mosques within ${mosquesState.radiusMeters / 1000} km",
                            "${filtered.size} mosquées proches dans un rayon de ${mosquesState.radiusMeters / 1000} km"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        itemsIndexed(filtered, key = { _, it -> it.id }) { idx, mosque ->
                            val isFav = mosque.id in favoriteIds
                            val rosetteStyle = IslamicRosetteStyle.entries[idx % IslamicRosetteStyle.entries.size]
                            val distanceLabel = if (mosque.distanceKm < 1.0) {
                                val meters = (mosque.distanceKm * 1000).toInt().coerceAtLeast(10)
                                L10n.tr(lang, "$meters م", "$meters m", "$meters m")
                            } else {
                                String.format(
                                    Locale.US,
                                    "%.2f %s",
                                    mosque.distanceKm,
                                    L10n.tr(lang, "كم", "km", "km")
                                )
                            }

                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .islamicCornerRosette(
                                            style = rosetteStyle,
                                            corner = OrnamentCorner.BOTTOM_END,
                                            radiusDp = 64.dp
                                        )
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(mosque.name, style = MaterialTheme.typography.titleMedium)
                                        Text(mosque.address, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Surface(
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Text(
                                                text = distanceLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = { viewModel.toggleFavoriteMosque(mosque) }) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                                contentDescription = L10n.tr(lang, "المفضلة", "Favorite", "Favori"),
                                                tint = if (isFav) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        IconButton(onClick = { onNavigate(mosque.latitude, mosque.longitude, mosque.name) }) {
                                            Icon(
                                                imageVector = Icons.Filled.Directions,
                                                contentDescription = L10n.tr(lang, "توجيه للمسجد", "Navigate", "Itinéraire"),
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            OutlinedButton(
                                onClick = { showSuggestDialog = true },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Outlined.AddLocationAlt, contentDescription = null)
                                Spacer(Modifier.width(8.dp))
                                Text(L10n.tr(lang, "اقتراح مسجد جديد أو إبلاغ عن تعديل", "Suggest a Mosque / Report Info", "Suggérer une mosquée"))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSuggestDialog) {
        var name by remember { mutableStateOf("") }
        var city by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSuggestDialog = false },
            title = { Text(L10n.tr(lang, "اقتراح مسجد جديد", "Suggest Mosque", "Suggérer une mosquée")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(L10n.tr(lang, "اسم المسجد", "Mosque Name", "Nom")) })
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text(L10n.tr(lang, "المدينة والعنوان", "City & Address", "Ville et adresse")) })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        suggestMessage = L10n.tr(lang, "شكراً لك! تم حفظ اقتراح مسجد ($name) محلياً للمراجعة.", "Thank you! Mosque suggestion ($name) saved.", "Merci ! Suggestion enregistrée.")
                    }
                    showSuggestDialog = false
                }) { Text(L10n.tr(lang, "إرسال", "Submit", "Envoyer")) }
            },
            dismissButton = {
                TextButton(onClick = { showSuggestDialog = false }) { Text(L10n.tr(lang, "إلغاء", "Cancel", "Annuler")) }
            }
        )
    }
}

@Composable
private fun RealLocationConfirmedBanner(
    fix: RealGpsFix,
    lang: AppLanguage,
    onRefreshGps: () -> Unit
) {
    val cityName = if (lang == AppLanguage.AR) fix.cityAr else fix.cityEn
    val coords = String.format(Locale.US, "%.4f, %.4f", fix.latitude, fix.longitude)
    val accuracyPart = fix.accuracyMeters?.let { " • ±${it.toInt()}m" }.orEmpty()

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("confirmed_real_gps_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .islamicCornerRosette(
                    style = IslamicRosetteStyle.SUNBURST_FILIGREE,
                    corner = OrnamentCorner.TOP_END,
                    radiusDp = 58.dp
                )
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column {
                    Text(
                        text = L10n.tr(
                            lang,
                            "موقعك الحقيقي: $cityName",
                            "Real GPS: $cityName",
                            "Position GPS : $cityName"
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = "$coords$accuracyPart",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                }
            }
            IconButton(
                onClick = onRefreshGps,
                modifier = Modifier.testTag("redetect_real_gps_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.GpsFixed,
                    contentDescription = L10n.tr(lang, "إعادة تحديد الموقع", "Update GPS location", "Actualiser GPS"),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun StepStatusCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    stepBadge: String,
    title: String,
    message: String,
    primaryLabel: String,
    primaryTag: String,
    onPrimaryClick: () -> Unit,
    secondaryLabel: String? = null,
    onSecondaryClick: (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(50)
            ) {
                Text(
                    text = stepBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onPrimaryClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(primaryTag)
            ) {
                Text(primaryLabel)
            }
            if (secondaryLabel != null && onSecondaryClick != null) {
                OutlinedButton(
                    onClick = onSecondaryClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(secondaryLabel)
                }
            }
        }
    }
}
