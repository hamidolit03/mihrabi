package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AmiriFontFamily

enum class IslamicAlertTone {
    ENABLED,    // Activating a service / positive confirmation (Emerald & Gold)
    DISABLED,   // Deactivating / pausing a service (Warm Bronze-Amber & Gold)
    SENSITIVE,  // Sensitive configuration change: travel, method, location (Royal Sapphire & Gold)
    WARNING     // Destructive or high-sensitivity caution (Deep Terracotta/Crimson & Gold)
}

data class IslamicAlertEvent(
    val id: Long = System.nanoTime(),
    val title: String,
    val message: String,
    val badgeText: String,
    val tone: IslamicAlertTone,
    val durationMillis: Long = 3800L
)

private data class TonePalette(
    val gradientStart: Color,
    val gradientEnd: Color,
    val borderGold: Color,
    val accentGold: Color,
    val badgeBg: Color,
    val icon: ImageVector
)

private fun paletteFor(tone: IslamicAlertTone): TonePalette = when (tone) {
    IslamicAlertTone.ENABLED -> TonePalette(
        gradientStart = Color(0xFF0A4735),
        gradientEnd = Color(0xFF062C20),
        borderGold = Color(0xFFD9AE58),
        accentGold = Color(0xFFFFE7B3),
        badgeBg = Color(0x33FFD885),
        icon = Icons.Filled.NotificationsActive
    )
    IslamicAlertTone.DISABLED -> TonePalette(
        gradientStart = Color(0xFF4A341C),
        gradientEnd = Color(0xFF2B1E10),
        borderGold = Color(0xFFD4A259),
        accentGold = Color(0xFFFBE1B0),
        badgeBg = Color(0x33F2C478),
        icon = Icons.Outlined.NotificationsOff
    )
    IslamicAlertTone.SENSITIVE -> TonePalette(
        gradientStart = Color(0xFF13385A),
        gradientEnd = Color(0xFF0A2036),
        borderGold = Color(0xFFDAB467),
        accentGold = Color(0xFFFFE9BD),
        badgeBg = Color(0x339AC9FF),
        icon = Icons.Filled.AutoAwesome
    )
    IslamicAlertTone.WARNING -> TonePalette(
        gradientStart = Color(0xFF6B1E1E),
        gradientEnd = Color(0xFF3E1010),
        borderGold = Color(0xFFE0A458),
        accentGold = Color(0xFFFFDFC2),
        badgeBg = Color(0x33FF9E8A),
        icon = Icons.Filled.WarningAmber
    )
}

/**
 * Draws a subtle Islamic 8-pointed Rub el Hizb star geometry (two rotated squares + inner ring)
 */
private fun DrawScope.drawRubElHizbStar(
    center: Offset,
    radius: Float,
    strokeColor: Color,
    fillColor: Color? = null,
    strokeWidth: Float = 2f
) {
    val side = radius * 1.4142f
    val topLeft = Offset(center.x - side / 2f, center.y - side / 2f)
    val squareSize = Size(side, side)

    if (fillColor != null) {
        drawRect(color = fillColor, topLeft = topLeft, size = squareSize)
        rotate(degrees = 45f, pivot = center) {
            drawRect(color = fillColor, topLeft = topLeft, size = squareSize)
        }
    }
    drawRect(
        color = strokeColor,
        topLeft = topLeft,
        size = squareSize,
        style = Stroke(width = strokeWidth)
    )
    rotate(degrees = 45f, pivot = center) {
        drawRect(
            color = strokeColor,
            topLeft = topLeft,
            size = squareSize,
            style = Stroke(width = strokeWidth)
        )
    }
    drawCircle(
        color = strokeColor.copy(alpha = strokeColor.alpha * 0.7f),
        radius = radius * 0.56f,
        center = center,
        style = Stroke(width = strokeWidth * 0.8f)
    )
}

/**
 * Global floating Islamic-ornamental alert banner host.
 * Renders at the top of the screen below the status bar with spring motion,
 * Rub el Hizb geometric filigree, Amiri classical typography, and smooth auto-dismiss progress.
 */
@Composable
fun IslamicEventBannerHost(
    alert: IslamicAlertEvent?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val progress = remember(alert?.id) { Animatable(1f) }

    LaunchedEffect(alert?.id) {
        if (alert != null) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            progress.snapTo(1f)
            progress.animateTo(
                targetValue = 0f,
                animationSpec = tween(
                    durationMillis = alert.durationMillis.toInt().coerceAtLeast(1500),
                    easing = LinearEasing
                )
            )
            onDismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        AnimatedVisibility(
            visible = alert != null,
            enter = slideInVertically(
                initialOffsetY = { -it - 40 },
                animationSpec = spring(
                    dampingRatio = 0.78f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(tween(220)) + scaleIn(initialScale = 0.94f, animationSpec = tween(220)),
            exit = slideOutVertically(
                targetOffsetY = { -it - 40 },
                animationSpec = tween(220)
            ) + fadeOut(tween(180))
        ) {
            val current = alert ?: return@AnimatedVisibility
            val palette = paletteFor(current.tone)

            Card(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.25.dp, palette.borderGold.copy(alpha = 0.85f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .testTag("islamic_event_banner")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(palette.gradientStart, palette.gradientEnd)
                            )
                        )
                        .drawBehind {
                            // Subtle geometric Rub el Hizb watermark ornament in background corners
                            drawRubElHizbStar(
                                center = Offset(size.width * 0.92f, size.height * 0.25f),
                                radius = size.height * 0.44f,
                                strokeColor = palette.accentGold.copy(alpha = 0.10f),
                                strokeWidth = 2f
                            )
                            drawRubElHizbStar(
                                center = Offset(size.width * 0.08f, size.height * 0.85f),
                                radius = size.height * 0.32f,
                                strokeColor = palette.accentGold.copy(alpha = 0.08f),
                                strokeWidth = 1.6f
                            )
                            // Delicate inner gold border line
                            val inset = 6.dp.toPx()
                            drawRoundRect(
                                color = palette.borderGold.copy(alpha = 0.22f),
                                topLeft = Offset(inset, inset),
                                size = Size(size.width - inset * 2f, size.height - inset * 2f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(16.dp.toPx()),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Ornamental 8-pointed Islamic Star Icon Medallion
                            Box(
                                modifier = Modifier.size(46.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawRubElHizbStar(
                                        center = center,
                                        radius = size.minDimension * 0.44f,
                                        strokeColor = palette.borderGold,
                                        fillColor = palette.badgeBg,
                                        strokeWidth = 2.2f
                                    )
                                }
                                Icon(
                                    imageVector = palette.icon,
                                    contentDescription = null,
                                    tint = palette.accentGold,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            // Classical Amiri Title + Clean Body + Ornamental Tag
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = palette.badgeBg,
                                        shape = RoundedCornerShape(50),
                                        border = BorderStroke(0.6.dp, palette.borderGold.copy(alpha = 0.5f))
                                    ) {
                                        Text(
                                            text = "۞ ${current.badgeText}",
                                            color = palette.accentGold,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = current.title,
                                    color = Color.White,
                                    fontFamily = AmiriFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    lineHeight = 23.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = current.message,
                                    color = Color(0xE6F4F0E6),
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.testTag("dismiss_islamic_banner_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "إغلاق التنبيه",
                                    tint = palette.accentGold.copy(alpha = 0.85f),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        // Subtle animated golden timer hairline along bottom edge
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(Color(0x22FFFFFF))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(fraction = progress.value.coerceIn(0f, 1f))
                                    .height(3.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(palette.borderGold, palette.accentGold)
                                        )
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Ornamental Islamic Confirmation Dialog with Mihrab pointed arch header,
 * Rub el Hizb star emblem, and classical Amiri heading for sensitive / destructive actions.
 */
@Composable
fun IslamicConfirmDialog(
    title: String,
    message: String,
    badgeLabel: String,
    confirmText: String,
    cancelText: String,
    tone: IslamicAlertTone = IslamicAlertTone.WARNING,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val palette = paletteFor(tone)
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.5.dp, palette.borderGold.copy(alpha = 0.8f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .widthIn(max = 420.dp)
                .testTag("islamic_confirm_dialog")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Mihrab Arch Ornamental Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(106.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(palette.gradientStart, palette.gradientEnd)
                            )
                        )
                        .drawBehind {
                            // Subtle pointed Mihrab arch silhouette
                            val w = size.width
                            val h = size.height
                            val archPath = Path().apply {
                                moveTo(w * 0.22f, h)
                                quadraticTo(w * 0.22f, h * 0.26f, w * 0.50f, h * 0.08f)
                                quadraticTo(w * 0.78f, h * 0.26f, w * 0.78f, h)
                                close()
                            }
                            drawPath(
                                path = archPath,
                                color = palette.accentGold.copy(alpha = 0.09f)
                            )
                            drawPath(
                                path = archPath,
                                color = palette.borderGold.copy(alpha = 0.35f),
                                style = Stroke(width = 1.5.dp.toPx())
                            )
                            drawRubElHizbStar(
                                center = Offset(w * 0.14f, h * 0.5f),
                                radius = 16.dp.toPx(),
                                strokeColor = palette.accentGold.copy(alpha = 0.16f),
                                strokeWidth = 1.4f
                            )
                            drawRubElHizbStar(
                                center = Offset(w * 0.86f, h * 0.5f),
                                radius = 16.dp.toPx(),
                                strokeColor = palette.accentGold.copy(alpha = 0.16f),
                                strokeWidth = 1.4f
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier.size(54.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawRubElHizbStar(
                                    center = center,
                                    radius = size.minDimension * 0.44f,
                                    strokeColor = palette.borderGold,
                                    fillColor = palette.badgeBg,
                                    strokeWidth = 2.5f
                                )
                            }
                            Icon(
                                imageVector = if (tone == IslamicAlertTone.WARNING) Icons.Filled.Shield else palette.icon,
                                contentDescription = null,
                                tint = palette.accentGold,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Surface(
                            color = palette.badgeBg,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.6.dp, palette.borderGold.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "۞ $badgeLabel",
                                color = palette.accentGold,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            )
                        }
                    }
                }

                // Content Body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = title,
                        fontFamily = AmiriFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        lineHeight = 30.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    // Ornamental Gold Divider (── ۞ ──)
                    Row(
                        modifier = Modifier.fillMaxWidth(0.65f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(palette.borderGold.copy(alpha = 0.45f))
                        )
                        Text(
                            text = " ۞ ",
                            color = palette.borderGold,
                            fontSize = 14.sp
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(1.dp)
                                .background(palette.borderGold.copy(alpha = 0.45f))
                        )
                    }

                    Text(
                        text = message,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("islamic_dialog_cancel")
                        ) {
                            Text(cancelText)
                        }
                        Button(
                            onClick = onConfirm,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (tone == IslamicAlertTone.WARNING) {
                                    MaterialTheme.colorScheme.error
                                } else {
                                    MaterialTheme.colorScheme.primary
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("islamic_dialog_confirm")
                        ) {
                            Text(confirmText)
                        }
                    }
                }
            }
        }
    }
}
