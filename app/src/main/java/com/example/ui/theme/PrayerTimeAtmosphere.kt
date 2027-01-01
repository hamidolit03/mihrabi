package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.WbCloudy
import androidx.compose.material.icons.outlined.WbTwilight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.domain.DailyPrayerSchedule
import com.example.domain.PrayerType
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import kotlin.math.cos
import kotlin.math.sin

enum class DayTimePeriod(
    val labelAr: String,
    val labelEn: String,
    val labelFr: String,
    val icon: ImageVector
) {
    MORNING("الصباح", "Morning", "Matin", Icons.Outlined.WbTwilight),
    NOON("الظهيرة", "Noon", "Midi", Icons.Filled.LightMode),
    ASR("العصر", "Asr", "Asr", Icons.Outlined.WbCloudy),
    MAGHRIB("المغرب", "Maghrib", "Maghrib", Icons.Outlined.NightsStay),
    NIGHT("الليل", "Night", "Nuit", Icons.Filled.DarkMode);

    fun label(lang: AppLanguage): String = L10n.tr(lang, labelAr, labelEn, labelFr)
}

data class DayTimeAtmosphere(
    val period: DayTimePeriod,
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val overlayTop: Color,
    val overlayMid: Color,
    val overlayBottom: Color,
    val accent: Color,
    val borderGlow: Color,
    val badgeBg: Color,
    val progressStart: Color,
    val progressEnd: Color,
    val cardTintStart: Color,
    val cardTintEnd: Color,
    val screenAmbientTop: Color
) {
    val skyBrush: Brush
        get() = Brush.verticalGradient(listOf(skyTop, skyMid, skyBottom))

    val photoOverlayBrush: Brush
        get() = Brush.verticalGradient(listOf(overlayTop, overlayMid, overlayBottom))

    val horizontalOverlayBrush: Brush
        get() = Brush.horizontalGradient(listOf(overlayBottom, overlayMid, overlayTop))

    val cardTintBrush: Brush
        get() = Brush.linearGradient(listOf(cardTintStart, cardTintEnd))
}

/**
 * Resolves the exact Islamic time-of-day period from the calculated daily prayer schedule.
 * - Fajr .. Dhuhr   -> MORNING (الصباح)
 * - Dhuhr .. Asr    -> NOON (الظهيرة)
 * - Asr .. Maghrib  -> ASR (العصر)
 * - Maghrib .. Isha -> MAGHRIB (المغرب)
 * - Isha .. Fajr    -> NIGHT (الليل)
 */
fun resolveDayTimePeriod(
    nowMillis: Long,
    todaySchedule: DailyPrayerSchedule
): DayTimePeriod {
    val fajr = todaySchedule.entryFor(PrayerType.FAJR).epochMillis
    val dhuhr = todaySchedule.entryFor(PrayerType.DHUHR).epochMillis
    val asr = todaySchedule.entryFor(PrayerType.ASR).epochMillis
    val maghrib = todaySchedule.entryFor(PrayerType.MAGHRIB).epochMillis
    val isha = todaySchedule.entryFor(PrayerType.ISHA).epochMillis

    return when {
        nowMillis < fajr -> DayTimePeriod.NIGHT
        nowMillis < dhuhr -> DayTimePeriod.MORNING
        nowMillis < asr -> DayTimePeriod.NOON
        nowMillis < maghrib -> DayTimePeriod.ASR
        nowMillis < isha -> DayTimePeriod.MAGHRIB
        else -> DayTimePeriod.NIGHT
    }
}

private data class RawAtmosphereColors(
    val skyTop: Color,
    val skyMid: Color,
    val skyBottom: Color,
    val accent: Color,
    val borderGlow: Color,
    val progressStart: Color,
    val progressEnd: Color,
    val lightCardStart: Color,
    val lightCardEnd: Color,
    val darkCardStart: Color,
    val darkCardEnd: Color,
    val lightAmbient: Color,
    val darkAmbient: Color
)

private fun rawColorsFor(period: DayTimePeriod): RawAtmosphereColors = when (period) {
    // 1. Morning (الصباح): serene dawn sapphire-teal rising into warm rose-gold horizon
    DayTimePeriod.MORNING -> RawAtmosphereColors(
        skyTop = Color(0xFF12465C),
        skyMid = Color(0xFF1F6978),
        skyBottom = Color(0xFF8C534E),
        accent = Color(0xFFFFE5B8),
        borderGlow = Color(0xFFF2BC8D),
        progressStart = Color(0xFF5AD2C5),
        progressEnd = Color(0xFFFFD89E),
        lightCardStart = Color(0xFFFFF3E6),
        lightCardEnd = Color(0xFFE7F5F7),
        darkCardStart = Color(0xFF172C33),
        darkCardEnd = Color(0xFF2B2224),
        lightAmbient = Color(0x2EFFB98A),
        darkAmbient = Color(0x30266A78)
    )

    // 2. Noon (الظهيرة): radiant cerulean azure sky meeting sunlit emerald turquoise
    DayTimePeriod.NOON -> RawAtmosphereColors(
        skyTop = Color(0xFF0A4D73),
        skyMid = Color(0xFF116D94),
        skyBottom = Color(0xFF0E5E59),
        accent = Color(0xFFFFF1BA),
        borderGlow = Color(0xFF8EDBF0),
        progressStart = Color(0xFF63D9E8),
        progressEnd = Color(0xFFFFE799),
        lightCardStart = Color(0xFFE5F6FC),
        lightCardEnd = Color(0xFFE6F7F2),
        darkCardStart = Color(0xFF112936),
        darkCardEnd = Color(0xFF112D2B),
        lightAmbient = Color(0x2847B5E8),
        darkAmbient = Color(0x2E146B8E)
    )

    // 3. Asr (العصر): warm golden afternoon amber descending into sunlit bronze
    DayTimePeriod.ASR -> RawAtmosphereColors(
        skyTop = Color(0xFF5A3714),
        skyMid = Color(0xFF8C5319),
        skyBottom = Color(0xFF42230C),
        accent = Color(0xFFFFE6A3),
        borderGlow = Color(0xFFE8B054),
        progressStart = Color(0xFFE8A43C),
        progressEnd = Color(0xFFFFF0B8),
        lightCardStart = Color(0xFFFFF4DF),
        lightCardEnd = Color(0xFFFCE9CC),
        darkCardStart = Color(0xFF2D2113),
        darkCardEnd = Color(0xFF24190E),
        lightAmbient = Color(0x2CE8A348),
        darkAmbient = Color(0x30854E17)
    )

    // 4. Maghrib (المغرب): dramatic twilight plum-indigo melting into glowing sunset crimson-amber
    DayTimePeriod.MAGHRIB -> RawAtmosphereColors(
        skyTop = Color(0xFF241740),
        skyMid = Color(0xFF612349),
        skyBottom = Color(0xFF9C422B),
        accent = Color(0xFFFFD8AD),
        borderGlow = Color(0xFFED8E64),
        progressStart = Color(0xFFE67855),
        progressEnd = Color(0xFFFFD699),
        lightCardStart = Color(0xFFFCEBE6),
        lightCardEnd = Color(0xFFF2E6F5),
        darkCardStart = Color(0xFF28192C),
        darkCardEnd = Color(0xFF331D1A),
        lightAmbient = Color(0x2ED96A52),
        darkAmbient = Color(0x3666244A)
    )

    // 5. Night (الليل): deep starry midnight indigo & tranquil sanctuary emerald
    DayTimePeriod.NIGHT -> RawAtmosphereColors(
        skyTop = Color(0xFF061126),
        skyMid = Color(0xFF0B223B),
        skyBottom = Color(0xFF062921),
        accent = Color(0xFFFFE7B3),
        borderGlow = Color(0xFF6D9CC2),
        progressStart = Color(0xFF2CB67D),
        progressEnd = Color(0xFFFFE7B3),
        lightCardStart = Color(0xFFE9EFF7),
        lightCardEnd = Color(0xFFE6F3EE),
        darkCardStart = Color(0xFF101B29),
        darkCardEnd = Color(0xFF0E211D),
        lightAmbient = Color(0x241B3B6B),
        darkAmbient = Color(0x380D2B4A)
    )
}

@Composable
fun rememberDayTimeAtmosphere(
    nowMillis: Long,
    todaySchedule: DailyPrayerSchedule,
    isDarkSurface: Boolean = isSystemInDarkTheme()
): DayTimeAtmosphere {
    val period = resolveDayTimePeriod(nowMillis, todaySchedule)
    return rememberAtmosphereForPeriod(period, isDarkSurface)
}

@Composable
fun rememberAtmosphereForPeriod(
    period: DayTimePeriod,
    isDarkSurface: Boolean = isSystemInDarkTheme()
): DayTimeAtmosphere {
    val raw = rawColorsFor(period)
    val animSpec = tween<Color>(durationMillis = 750)

    val skyTop by animateColorAsState(raw.skyTop, animSpec, label = "skyTop")
    val skyMid by animateColorAsState(raw.skyMid, animSpec, label = "skyMid")
    val skyBottom by animateColorAsState(raw.skyBottom, animSpec, label = "skyBottom")
    val accent by animateColorAsState(raw.accent, animSpec, label = "skyAccent")
    val borderGlow by animateColorAsState(raw.borderGlow, animSpec, label = "skyBorder")
    val progressStart by animateColorAsState(raw.progressStart, animSpec, label = "progStart")
    val progressEnd by animateColorAsState(raw.progressEnd, animSpec, label = "progEnd")
    val cardTintStart by animateColorAsState(
        if (isDarkSurface) raw.darkCardStart else raw.lightCardStart, animSpec, label = "cardStart"
    )
    val cardTintEnd by animateColorAsState(
        if (isDarkSurface) raw.darkCardEnd else raw.lightCardEnd, animSpec, label = "cardEnd"
    )
    val screenAmbientTop by animateColorAsState(
        if (isDarkSurface) raw.darkAmbient else raw.lightAmbient, animSpec, label = "ambientTop"
    )

    return DayTimeAtmosphere(
        period = period,
        skyTop = skyTop,
        skyMid = skyMid,
        skyBottom = skyBottom,
        overlayTop = skyTop.copy(alpha = 0.72f),
        overlayMid = skyMid.copy(alpha = 0.80f),
        overlayBottom = skyBottom.copy(alpha = 0.92f),
        accent = accent,
        borderGlow = borderGlow,
        badgeBg = accent.copy(alpha = 0.22f),
        progressStart = progressStart,
        progressEnd = progressEnd,
        cardTintStart = cardTintStart,
        cardTintEnd = cardTintEnd,
        screenAmbientTop = screenAmbientTop
    )
}

/**
 * Draws lightweight celestial artwork inside hero cards & headers reflecting the current Islamic prayer time:
 * - MORNING: rising sun glow & gentle dawn rays
 * - NOON: bright zenith sun with radiant concentric halos
 * - ASR: golden afternoon sun casting warm diagonal rays
 * - MAGHRIB: glowing sunset orb on the horizon + twilight crescent & first stars
 * - NIGHT: luminous crescent moon + starry constellation sky
 */
@Composable
fun AtmosphericSkyCanvas(
    period: DayTimePeriod,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        when (period) {
            DayTimePeriod.MORNING -> {
                val sunCenter = Offset(w * 0.16f, h * 0.72f)
                val maxR = minOf(w, h) * 0.55f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x55FFE0A8), Color(0x22FFAE7A), Color.Transparent),
                        center = sunCenter,
                        radius = maxR
                    ),
                    radius = maxR,
                    center = sunCenter
                )
                drawCircle(color = Color(0x44FFF2D1), radius = 22.dp.toPx(), center = sunCenter)
                // Delicate dawn sun rays
                for (deg in -75..15 step 18) {
                    val rad = Math.toRadians(deg.toDouble())
                    val startR = 28.dp.toPx()
                    val endR = 62.dp.toPx()
                    drawLine(
                        color = Color(0x2EFFE5B8),
                        start = Offset(
                            sunCenter.x + startR * cos(rad).toFloat(),
                            sunCenter.y + startR * sin(rad).toFloat()
                        ),
                        end = Offset(
                            sunCenter.x + endR * cos(rad).toFloat(),
                            sunCenter.y + endR * sin(rad).toFloat()
                        ),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            DayTimePeriod.NOON -> {
                val sunCenter = Offset(w * 0.18f, h * 0.22f)
                val maxR = minOf(w, h) * 0.62f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x50FFF5C4), Color(0x1E87E2F5), Color.Transparent),
                        center = sunCenter,
                        radius = maxR
                    ),
                    radius = maxR,
                    center = sunCenter
                )
                drawCircle(color = Color(0x40FFF7D6), radius = 18.dp.toPx(), center = sunCenter)
                drawCircle(
                    color = Color(0x2AFFF3BD),
                    radius = 32.dp.toPx(),
                    center = sunCenter,
                    style = Stroke(width = 1.4.dp.toPx())
                )
                drawCircle(
                    color = Color(0x1AFFF3BD),
                    radius = 48.dp.toPx(),
                    center = sunCenter,
                    style = Stroke(width = 1.dp.toPx())
                )
            }

            DayTimePeriod.ASR -> {
                val sunCenter = Offset(w * 0.14f, h * 0.42f)
                val maxR = minOf(w, h) * 0.65f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x55FFD685), Color(0x26E89635), Color.Transparent),
                        center = sunCenter,
                        radius = maxR
                    ),
                    radius = maxR,
                    center = sunCenter
                )
                drawCircle(color = Color(0x45FFE6A3), radius = 20.dp.toPx(), center = sunCenter)
                // Warm angled afternoon light shafts
                for (i in 0..2) {
                    val yOff = i * 26.dp.toPx()
                    drawLine(
                        color = Color(0x1CFFE299),
                        start = Offset(sunCenter.x + 16.dp.toPx(), sunCenter.y - 12.dp.toPx() + yOff),
                        end = Offset(w * 0.72f, h * 0.85f + yOff * 0.3f),
                        strokeWidth = 10.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }
            }

            DayTimePeriod.MAGHRIB -> {
                val horizonCenter = Offset(w * 0.22f, h * 0.90f)
                val maxR = minOf(w, h) * 0.72f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x66FF9E57), Color(0x33D94E4E), Color.Transparent),
                        center = horizonCenter,
                        radius = maxR
                    ),
                    radius = maxR,
                    center = horizonCenter
                )
                // Setting sun glow near horizon
                drawCircle(color = Color(0x48FFBE78), radius = 24.dp.toPx(), center = horizonCenter)
                // Emerging twilight crescent high in the purple sky
                val moonCenter = Offset(w * 0.14f, h * 0.22f)
                drawCrescentArc(moonCenter, 11.dp.toPx(), Color(0x88FFE4B8))
                // First few twilight stars
                val stars = listOf(
                    Offset(w * 0.30f, h * 0.16f) to 1.8f,
                    Offset(w * 0.46f, h * 0.26f) to 1.4f,
                    Offset(w * 0.08f, h * 0.34f) to 1.5f
                )
                stars.forEach { (pt, r) ->
                    drawCircle(color = Color(0x99FFEBD1), radius = r.dp.toPx(), center = pt)
                }
            }

            DayTimePeriod.NIGHT -> {
                val moonCenter = Offset(w * 0.15f, h * 0.25f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0x40FFE8B3), Color(0x1465A8E0), Color.Transparent),
                        center = moonCenter,
                        radius = 58.dp.toPx()
                    ),
                    radius = 58.dp.toPx(),
                    center = moonCenter
                )
                drawCrescentArc(moonCenter, 15.dp.toPx(), Color(0xCCFFEAB8))

                // Starfield across upper night sky
                val stars = listOf(
                    Offset(w * 0.32f, h * 0.16f) to 1.8f,
                    Offset(w * 0.44f, h * 0.28f) to 1.3f,
                    Offset(w * 0.56f, h * 0.14f) to 1.6f,
                    Offset(w * 0.74f, h * 0.22f) to 1.2f,
                    Offset(w * 0.88f, h * 0.18f) to 1.9f,
                    Offset(w * 0.26f, h * 0.38f) to 1.1f,
                    Offset(w * 0.66f, h * 0.34f) to 1.4f,
                    Offset(w * 0.08f, h * 0.42f) to 1.5f
                )
                stars.forEach { (pt, r) ->
                    drawCircle(color = Color(0xB8FFF3D6), radius = r.dp.toPx(), center = pt)
                }
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCrescentArc(
    center: Offset,
    radius: Float,
    color: Color
) {
    val path = Path().apply {
        moveTo(center.x + radius * 0.25f, center.y - radius)
        cubicTo(
            center.x - radius * 0.95f, center.y - radius * 0.75f,
            center.x - radius * 0.95f, center.y + radius * 0.75f,
            center.x + radius * 0.25f, center.y + radius
        )
        cubicTo(
            center.x - radius * 0.35f, center.y + radius * 0.55f,
            center.x - radius * 0.35f, center.y - radius * 0.55f,
            center.x + radius * 0.25f, center.y - radius
        )
        close()
    }
    drawPath(path, color = color)
}
