package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Six distinct Islamic geometric rosette medallions inspired by traditional
 * laser-cut golden shamsa & girih art.
 */
enum class IslamicRosetteStyle {
    /** 12-pointed interlaced star with outer kite-diamond scalloped ring. */
    ROYAL_TWELVE_STAR,

    /** 12-fold Andalusian lattice rosette with scalloped outer arch crown. */
    ANDALUSIAN_LATTICE,

    /** 16-fold dense Damascus geometric diamond star mesh. */
    DAMASCUS_MESH,

    /** 24-ray delicate radial sunburst filigree with concentric lancets. */
    SUNBURST_FILIGREE,

    /** 16-fold hollow concentric diamond-lattice ring medallion. */
    DIAMOND_RING_NET,

    /** 12-pointed layered double-petal lotus star medallion. */
    LOTUS_STAR_TWELVE
}

enum class OrnamentCorner {
    TOP_START,
    TOP_END,
    BOTTOM_START,
    BOTTOM_END
}

/**
 * Draws a partial Islamic geometric rosette ornament peeking gracefully from a single
 * corner of a card container. Only a quarter-to-third arc of the medallion enters the
 * card bounds so the full shape is never shown, preserving clean typography and calm space.
 *
 * Uses [Modifier.drawWithCache] so all geometric [Path] objects are built once per size
 * change and reused across frames at 60/120fps.
 */
fun Modifier.islamicCornerRosette(
    style: IslamicRosetteStyle = IslamicRosetteStyle.ROYAL_TWELVE_STAR,
    corner: OrnamentCorner = OrnamentCorner.BOTTOM_END,
    tint: Color? = null,
    alpha: Float? = null,
    radiusDp: Dp? = null,
    rotationDegrees: Float = 0f
): Modifier = composed {
    val isDark = isSystemInDarkTheme() || MaterialTheme.colorScheme.surface.red < 0.35f
    val resolvedAlpha = alpha ?: if (isDark) 0.24f else 0.16f
    val baseGoldLight = tint ?: Color(0xFFF3D58D)
    val baseGoldMid = tint?.copy(
        red = (tint.red * 0.88f).coerceIn(0f, 1f),
        green = (tint.green * 0.85f).coerceIn(0f, 1f),
        blue = (tint.blue * 0.78f).coerceIn(0f, 1f)
    ) ?: Color(0xFFD2A447)
    val baseGoldDeep = tint?.copy(
        red = (tint.red * 0.70f).coerceIn(0f, 1f),
        green = (tint.green * 0.66f).coerceIn(0f, 1f),
        blue = (tint.blue * 0.56f).coerceIn(0f, 1f)
    ) ?: Color(0xFF9E7730)
    val shadowColor = if (isDark) Color.Black.copy(alpha = resolvedAlpha * 0.75f)
    else Color.Black.copy(alpha = resolvedAlpha * 0.28f)

    drawWithCache {
        val w = size.width
        val h = size.height
        val minDim = min(w, h)
        val radius = radiusDp?.toPx() ?: (minDim * 0.88f).coerceIn(58.dp.toPx(), 138.dp.toPx())

        // Anchor center slightly outside the chosen corner so ~28%–36% peeks into the card
        val inset = radius * 0.12f
        val isRtl = layoutDirection == LayoutDirection.Rtl
        val onRight = when (corner) {
            OrnamentCorner.TOP_START, OrnamentCorner.BOTTOM_START -> isRtl
            OrnamentCorner.TOP_END, OrnamentCorner.BOTTOM_END -> !isRtl
        }
        val onBottom = corner == OrnamentCorner.BOTTOM_START || corner == OrnamentCorner.BOTTOM_END

        val cx = if (onRight) w + inset else -inset
        val cy = if (onBottom) h + inset else -inset

        val primaryPath = Path()
        val secondaryPath = Path()
        buildRosetteGeometry(
            style = style,
            cx = cx,
            cy = cy,
            radius = radius,
            rotationRad = rotationDegrees * (PI / 180.0),
            primary = primaryPath,
            secondary = secondaryPath
        )

        val metallicBrush = Brush.linearGradient(
            colors = listOf(
                baseGoldLight.copy(alpha = resolvedAlpha * 1.12f),
                baseGoldMid.copy(alpha = resolvedAlpha),
                baseGoldDeep.copy(alpha = resolvedAlpha * 0.82f)
            ),
            start = Offset(cx - radius, cy - radius),
            end = Offset(cx + radius, cy + radius)
        )
        val fineBrush = Brush.linearGradient(
            colors = listOf(
                baseGoldLight.copy(alpha = resolvedAlpha * 0.78f),
                baseGoldMid.copy(alpha = resolvedAlpha * 0.68f)
            ),
            start = Offset(cx - radius, cy - radius),
            end = Offset(cx + radius, cy + radius)
        )
        val glowBrush = Brush.radialGradient(
            colors = listOf(
                baseGoldLight.copy(alpha = resolvedAlpha * 0.34f),
                baseGoldMid.copy(alpha = resolvedAlpha * 0.10f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = radius * 1.05f
        )

        val primaryStroke = Stroke(
            width = 1.35.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val secondaryStroke = Stroke(
            width = 0.85.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val shadowOffset = 1.3.dp.toPx()

        onDrawBehind {
            clipRect {
                // Soft warm corner aura beneath the geometric filigree
                drawCircle(
                    brush = glowBrush,
                    radius = radius * 1.05f,
                    center = Offset(cx, cy)
                )

                // Subtle embossed drop-shadow layer for 3D laser-cut medallion feel
                translate(left = shadowOffset, top = shadowOffset) {
                    drawPath(
                        path = primaryPath,
                        color = shadowColor,
                        style = primaryStroke
                    )
                }

                // Fine inner lattice lines
                drawPath(
                    path = secondaryPath,
                    brush = fineBrush,
                    style = secondaryStroke
                )

                // Crisp primary golden geometric structure
                drawPath(
                    path = primaryPath,
                    brush = metallicBrush,
                    style = primaryStroke
                )
            }
        }
    }
}

private fun pt(cx: Float, cy: Float, r: Float, angleRad: Double): Offset {
    return Offset(
        x = cx + (r * cos(angleRad)).toFloat(),
        y = cy + (r * sin(angleRad)).toFloat()
    )
}

private fun Path.addClosedPolygon(points: List<Offset>) {
    if (points.isEmpty()) return
    moveTo(points.first().x, points.first().y)
    for (i in 1 until points.size) {
        lineTo(points[i].x, points[i].y)
    }
    close()
}

private fun Path.addCircleApprox(cx: Float, cy: Float, r: Float, segments: Int = 48) {
    val pts = List(segments) { i ->
        pt(cx, cy, r, (2.0 * PI * i) / segments)
    }
    addClosedPolygon(pts)
}

private fun buildRosetteGeometry(
    style: IslamicRosetteStyle,
    cx: Float,
    cy: Float,
    radius: Float,
    rotationRad: Double,
    primary: Path,
    secondary: Path
) {
    when (style) {
        IslamicRosetteStyle.ROYAL_TWELVE_STAR -> buildRoyalTwelveStar(cx, cy, radius, rotationRad, primary, secondary)
        IslamicRosetteStyle.ANDALUSIAN_LATTICE -> buildAndalusianLattice(cx, cy, radius, rotationRad, primary, secondary)
        IslamicRosetteStyle.DAMASCUS_MESH -> buildDamascusMesh(cx, cy, radius, rotationRad, primary, secondary)
        IslamicRosetteStyle.SUNBURST_FILIGREE -> buildSunburstFiligree(cx, cy, radius, rotationRad, primary, secondary)
        IslamicRosetteStyle.DIAMOND_RING_NET -> buildDiamondRingNet(cx, cy, radius, rotationRad, primary, secondary)
        IslamicRosetteStyle.LOTUS_STAR_TWELVE -> buildLotusStarTwelve(cx, cy, radius, rotationRad, primary, secondary)
    }
}

/**
 * Style 1: 12-pointed star with outer crown crest & small diamond cutouts in every lobe.
 */
private fun buildRoyalTwelveStar(
    cx: Float,
    cy: Float,
    r: Float,
    rot: Double,
    primary: Path,
    secondary: Path
) {
    val n = 12
    val step = 2.0 * PI / n

    // Outer 24-vertex crown crest
    val outerCrest = ArrayList<Offset>(n * 2)
    for (i in 0 until n) {
        val a0 = rot + i * step
        val aMid = a0 + step * 0.5
        outerCrest.add(pt(cx, cy, r * 0.99f, a0))
        outerCrest.add(pt(cx, cy, r * 0.87f, aMid))
    }
    primary.addClosedPolygon(outerCrest)

    // Small diamond/kite accents tucked into outer scalloped border
    for (i in 0 until n) {
        val a = rot + i * step
        val halfW = step * 0.14
        val pTop = pt(cx, cy, r * 0.95f, a)
        val pRight = pt(cx, cy, r * 0.86f, a + halfW)
        val pBot = pt(cx, cy, r * 0.78f, a)
        val pLeft = pt(cx, cy, r * 0.86f, a - halfW)
        secondary.addClosedPolygon(listOf(pTop, pRight, pBot, pLeft))
    }

    // Mid 12-gon interlaced dodecagram ring
    val midRing = ArrayList<Offset>(n * 2)
    for (i in 0 until n) {
        val a = rot + i * step + step * 0.5
        midRing.add(pt(cx, cy, r * 0.74f, a))
        midRing.add(pt(cx, cy, r * 0.62f, a + step * 0.5))
    }
    primary.addClosedPolygon(midRing)

    // Classic 12-pointed interlaced star ({12/5} chord lines)
    for (i in 0 until n) {
        val a1 = rot + i * step
        val a2 = rot + ((i + 5) % n) * step
        val p1 = pt(cx, cy, r * 0.68f, a1)
        val p2 = pt(cx, cy, r * 0.68f, a2)
        primary.moveTo(p1.x, p1.y)
        primary.lineTo(p2.x, p2.y)
    }

    // Inner 12-pointed star & central ring
    val innerStar = ArrayList<Offset>(n * 2)
    for (i in 0 until n) {
        val a = rot + i * step
        innerStar.add(pt(cx, cy, r * 0.44f, a))
        innerStar.add(pt(cx, cy, r * 0.24f, a + step * 0.5))
    }
    secondary.addClosedPolygon(innerStar)
    primary.addCircleApprox(cx, cy, r * 0.18f, 24)
}

/**
 * Style 2: 12-fold Andalusian lattice with scalloped arches and geometric star web.
 */
private fun buildAndalusianLattice(
    cx: Float,
    cy: Float,
    r: Float,
    rot: Double,
    primary: Path,
    secondary: Path
) {
    val n = 12
    val step = 2.0 * PI / n

    // Scalloped 36-point floral outer rim
    val rim = ArrayList<Offset>(n * 3)
    for (i in 0 until n) {
        val a0 = rot + i * step
        rim.add(pt(cx, cy, r * 0.99f, a0))
        rim.add(pt(cx, cy, r * 0.94f, a0 + step * 0.28))
        rim.add(pt(cx, cy, r * 0.86f, a0 + step * 0.50))
        rim.add(pt(cx, cy, r * 0.94f, a0 + step * 0.72))
    }
    primary.addClosedPolygon(rim)

    // Concentric diamond lattice tiers
    val tiers = floatArrayOf(0.84f, 0.68f, 0.50f, 0.34f, 0.20f)
    for (t in 0 until tiers.size - 1) {
        val rOut = r * tiers[t]
        val rIn = r * tiers[t + 1]
        val phase = if (t % 2 == 0) 0.0 else step * 0.5
        val targetPath = if (t % 2 == 0) primary else secondary
        for (i in 0 until n) {
            val a = rot + i * step + phase
            val pOuter = pt(cx, cy, rOut, a)
            val pLeft = pt(cx, cy, rIn, a - step * 0.5)
            val pRight = pt(cx, cy, rIn, a + step * 0.5)
            targetPath.moveTo(pLeft.x, pLeft.y)
            targetPath.lineTo(pOuter.x, pOuter.y)
            targetPath.lineTo(pRight.x, pRight.y)
        }
    }

    // Radial spokes inside the inner half
    for (i in 0 until n) {
        val a = rot + i * step
        val p1 = pt(cx, cy, r * 0.20f, a)
        val p2 = pt(cx, cy, r * 0.68f, a)
        secondary.moveTo(p1.x, p1.y)
        secondary.lineTo(p2.x, p2.y)
    }
    primary.addCircleApprox(cx, cy, r * 0.16f, 24)
}

/**
 * Style 3: 16-fold Damascus interlaced star mesh.
 */
private fun buildDamascusMesh(
    cx: Float,
    cy: Float,
    r: Float,
    rot: Double,
    primary: Path,
    secondary: Path
) {
    val n = 16
    val step = 2.0 * PI / n

    // Outer 16-pointed star outline
    val outerStar = ArrayList<Offset>(n * 2)
    for (i in 0 until n) {
        val a = rot + i * step
        outerStar.add(pt(cx, cy, r * 0.99f, a))
        outerStar.add(pt(cx, cy, r * 0.87f, a + step * 0.5))
    }
    primary.addClosedPolygon(outerStar)

    // Interlaced {16/3} and {16/5} star polygons for rich girih diamond mesh
    for (i in 0 until n) {
        val a1 = rot + i * step
        val a3 = rot + ((i + 3) % n) * step
        val p1 = pt(cx, cy, r * 0.87f, a1 + step * 0.5)
        val p3 = pt(cx, cy, r * 0.87f, a3 + step * 0.5)
        primary.moveTo(p1.x, p1.y)
        primary.lineTo(p3.x, p3.y)

        val a5 = rot + ((i + 5) % n) * step
        val q1 = pt(cx, cy, r * 0.70f, a1)
        val q5 = pt(cx, cy, r * 0.70f, a5)
        secondary.moveTo(q1.x, q1.y)
        secondary.lineTo(q5.x, q5.y)
    }

    // Inner 16-petal rosette star
    val innerStar = ArrayList<Offset>(n * 2)
    for (i in 0 until n) {
        val a = rot + i * step
        innerStar.add(pt(cx, cy, r * 0.42f, a))
        innerStar.add(pt(cx, cy, r * 0.24f, a + step * 0.5))
    }
    primary.addClosedPolygon(innerStar)
    secondary.addCircleApprox(cx, cy, r * 0.17f, 24)
}

/**
 * Style 4: 24-ray radial sunburst filigree with concentric lancet arches.
 */
private fun buildSunburstFiligree(
    cx: Float,
    cy: Float,
    r: Float,
    rot: Double,
    primary: Path,
    secondary: Path
) {
    val n = 24
    val step = 2.0 * PI / n

    // Outer delicate pointed arch perimeter
    val outer = ArrayList<Offset>(n * 2)
    for (i in 0 until n) {
        val a = rot + i * step
        outer.add(pt(cx, cy, r * 0.99f, a))
        outer.add(pt(cx, cy, r * 0.92f, a + step * 0.5))
    }
    primary.addClosedPolygon(outer)

    // 24 slender radial rays from core to perimeter
    for (i in 0 until n) {
        val a = rot + i * step
        val pIn = pt(cx, cy, r * 0.20f, a)
        val pOut = pt(cx, cy, r * 0.99f, a)
        if (i % 2 == 0) {
            primary.moveTo(pIn.x, pIn.y)
            primary.lineTo(pOut.x, pOut.y)
        } else {
            secondary.moveTo(pIn.x, pIn.y)
            secondary.lineTo(pOut.x, pOut.y)
        }
    }

    // Concentric lancet zigzag rings
    val rings = listOf(0.84f to 0.72f, 0.64f to 0.48f, 0.40f to 0.28f)
    rings.forEachIndexed { idx, (rHigh, rLow) ->
        val pts = ArrayList<Offset>(n * 2)
        for (i in 0 until n) {
            val a = rot + i * step + (if (idx % 2 == 1) step * 0.5 else 0.0)
            pts.add(pt(cx, cy, r * rHigh, a))
            pts.add(pt(cx, cy, r * rLow, a + step * 0.5))
        }
        (if (idx == 0) primary else secondary).addClosedPolygon(pts)
    }

    primary.addCircleApprox(cx, cy, r * 0.20f, 32)
}

/**
 * Style 5: 16-fold hollow concentric diamond-net ring medallion.
 */
private fun buildDiamondRingNet(
    cx: Float,
    cy: Float,
    r: Float,
    rot: Double,
    primary: Path,
    secondary: Path
) {
    val n = 16
    val step = 2.0 * PI / n

    // Clean outer and inner frame circles
    primary.addCircleApprox(cx, cy, r * 0.98f, 48)
    primary.addCircleApprox(cx, cy, r * 0.30f, 32)

    // 4 staggered diamond-net bands between 0.30R and 0.98R
    val radii = floatArrayOf(0.98f, 0.82f, 0.66f, 0.50f, 0.30f)
    for (band in 0 until radii.size - 1) {
        val rA = r * radii[band]
        val rB = r * radii[band + 1]
        val shift = (band % 2) * (step * 0.5)
        val path = if (band == 0 || band == 2) primary else secondary
        for (i in 0 until n) {
            val a = rot + i * step + shift
            val top = pt(cx, cy, rA, a)
            val left = pt(cx, cy, rB, a - step * 0.5)
            val right = pt(cx, cy, rB, a + step * 0.5)
            path.moveTo(left.x, left.y)
            path.lineTo(top.x, top.y)
            path.lineTo(right.x, right.y)
        }
    }
}

/**
 * Style 6: 12-pointed layered double-petal lotus star medallion.
 */
private fun buildLotusStarTwelve(
    cx: Float,
    cy: Float,
    r: Float,
    rot: Double,
    primary: Path,
    secondary: Path
) {
    val n = 12
    val step = 2.0 * PI / n

    // Outer 12 broad arched petals
    val outerPetals = ArrayList<Offset>(n * 4)
    for (i in 0 until n) {
        val a = rot + i * step
        outerPetals.add(pt(cx, cy, r * 0.99f, a))
        outerPetals.add(pt(cx, cy, r * 0.93f, a + step * 0.24))
        outerPetals.add(pt(cx, cy, r * 0.82f, a + step * 0.50))
        outerPetals.add(pt(cx, cy, r * 0.93f, a + step * 0.76))
    }
    primary.addClosedPolygon(outerPetals)

    // Middle shifted 12 pointed lotus petals
    for (i in 0 until n) {
        val a = rot + i * step + step * 0.5
        val tip = pt(cx, cy, r * 0.86f, a)
        val sideL = pt(cx, cy, r * 0.64f, a - step * 0.34)
        val sideR = pt(cx, cy, r * 0.64f, a + step * 0.34)
        val base = pt(cx, cy, r * 0.42f, a)
        primary.addClosedPolygon(listOf(tip, sideR, base, sideL))
    }

    // Inner 24-point starburst filigree petals
    val innerBurst = ArrayList<Offset>(n * 4)
    for (i in 0 until n * 2) {
        val a = rot + i * (step * 0.5)
        innerBurst.add(pt(cx, cy, r * 0.58f, a))
        innerBurst.add(pt(cx, cy, r * 0.28f, a + step * 0.25))
    }
    secondary.addClosedPolygon(innerBurst)
    primary.addCircleApprox(cx, cy, r * 0.22f, 24)
}

/**
 * Full-screen subtle app backdrop displaying the user's golden Moroccan art medallion
 * partially peeking from the trailing bottom corner with a calm, continuous slow rotation.
 *
 * Uses [Modifier.graphicsLayer] to drive rotation exclusively in the render layer so the
 * animation never triggers recompositions.
 */
@Composable
fun MoroccanRotatingAppBackdrop(
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme() || MaterialTheme.colorScheme.surface.red < 0.35f
    val backdropAlpha = if (isDark) 0.14f else 0.18f
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val density = LocalDensity.current

    val infiniteTransition = rememberInfiniteTransition(label = "moroccanBackdropTransition")
    val rotationDeg = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 120_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "moroccanSlowRotation"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
    ) {
        val artSize = (minOf(maxWidth, maxHeight) * 2.15f).coerceIn(720.dp, 1120.dp)
        val artSizePx = with(density) { artSize.toPx() }
        val horizontalDir = if (isRtl) -1f else 1f

        Image(
            painter = painterResource(id = R.drawable.bg_art_moroccan),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .requiredSize(artSize)
                .graphicsLayer {
                    // Anchor center near the outer bottom-end corner so a grand partial arc of the 2x medallion peeks into the screen
                    translationX = horizontalDir * artSizePx * 0.44f
                    translationY = artSizePx * 0.36f
                    rotationZ = rotationDeg.value
                    alpha = backdropAlpha
                }
        )
    }
}

