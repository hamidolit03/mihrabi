package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.gestures.DraggableState
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp

data class MihrabSegmentOption(
    val label: String,
    val icon: ImageVector? = null,
    val testTag: String = ""
)

/**
 * RTL-safe rounded pill switcher that avoids Material 3 SegmentedButton's corner bleed
 * in Arabic RTL layouts and keeps colors tightly harmonized with the app's palette.
 */
@Composable
fun MihrabSegmentedSwitch(
    options: List<MihrabSegmentOption>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    onDarkBanner: Boolean = false,
    bannerAccent: Color = MaterialTheme.colorScheme.primary
) {
    val containerColor = if (onDarkBanner) {
        Color.Black.copy(alpha = 0.36f)
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val containerBorder = if (onDarkBanner) {
        Color.White.copy(alpha = 0.24f)
    } else {
        MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, containerBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            options.forEachIndexed { index, option ->
                val selected = index == selectedIndex
                val targetBg = when {
                    selected && onDarkBanner -> bannerAccent
                    selected -> MaterialTheme.colorScheme.primaryContainer
                    else -> Color.Transparent
                }
                val targetFg = when {
                    selected && onDarkBanner -> Color(0xFF0E221D)
                    selected -> MaterialTheme.colorScheme.onPrimaryContainer
                    onDarkBanner -> Color.White.copy(alpha = 0.90f)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                val bg by animateColorAsState(
                    targetValue = targetBg,
                    animationSpec = tween(200),
                    label = "segmentBg_$index"
                )
                val fg by animateColorAsState(
                    targetValue = targetFg,
                    animationSpec = tween(200),
                    label = "segmentFg_$index"
                )

                Surface(
                    onClick = { if (enabled) onSelect(index) },
                    enabled = enabled,
                    shape = RoundedCornerShape(12.dp),
                    color = bg,
                    border = if (selected && !onDarkBanner) {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                    } else null,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .then(if (option.testTag.isNotEmpty()) Modifier.testTag(option.testTag) else Modifier)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (option.icon != null) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = fg,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(5.dp))
                        }
                        Text(
                            text = option.label,
                            style = if (options.size >= 4) MaterialTheme.typography.labelMedium else MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = fg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

/**
 * Compact single-line search bar (50.dp height) with smooth focus border glow,
 * concise 1-line placeholder, and accessible 48.dp clear button.
 */
@Composable
fun MihrabCompactSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    inputTestTag: String = "compact_search_input",
    clearTestTag: String = "compact_search_clear_button",
    clearContentDescription: String = "Clear",
    onDarkBanner: Boolean = false,
    bannerAccent: Color = MaterialTheme.colorScheme.primary,
    onSearch: (() -> Unit)? = null
) {
    val keyboard = LocalSoftwareKeyboardController.current
    var isFocused by remember { mutableStateOf(false) }

    val borderColor by animateColorAsState(
        targetValue = when {
            isFocused && onDarkBanner -> bannerAccent
            isFocused -> MaterialTheme.colorScheme.primary
            onDarkBanner -> Color.White.copy(alpha = 0.30f)
            else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.34f)
        },
        animationSpec = tween(180),
        label = "compactSearchBorder"
    )
    val bgColor = when {
        onDarkBanner && isFocused -> Color.Black.copy(alpha = 0.46f)
        onDarkBanner -> Color.Black.copy(alpha = 0.32f)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val iconTint = when {
        isFocused && onDarkBanner -> bannerAccent
        isFocused -> MaterialTheme.colorScheme.primary
        onDarkBanner -> Color.White.copy(alpha = 0.88f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val textColor = if (onDarkBanner) Color.White else MaterialTheme.colorScheme.onSurface
    val placeholderColor = if (onDarkBanner) {
        Color.White.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
    }
    val cursorColor = if (onDarkBanner) bannerAccent else MaterialTheme.colorScheme.primary

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = bgColor,
        border = BorderStroke(if (isFocused) 1.5.dp else 1.dp, borderColor),
        modifier = modifier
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
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = placeholderColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = textColor),
                    cursorBrush = SolidColor(cursorColor),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            keyboard?.hide()
                            onSearch?.invoke()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { isFocused = it.isFocused }
                        .testTag(inputTestTag)
                )
            }
            if (value.isNotEmpty()) {
                IconButton(
                    onClick = { onValueChange("") },
                    modifier = Modifier.testTag(clearTestTag)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = clearContentDescription,
                        tint = if (onDarkBanner) Color.White.copy(alpha = 0.86f) else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Stable
class CollapsibleHeroState(
    val expandedHeight: Dp,
    val collapsedHeight: Dp,
    private val maxCollapsePx: Float,
    private val offsetState: androidx.compose.runtime.MutableFloatState,
    val nestedScrollConnection: NestedScrollConnection,
    val draggableState: DraggableState
) {
    val collapseFraction: Float
        get() = if (maxCollapsePx <= 0f) 0f else (-offsetState.floatValue / maxCollapsePx).coerceIn(0f, 1f)

    val currentHeight: Dp
        get() = lerp(expandedHeight, collapsedHeight, collapseFraction)

    val headerFadeAlpha: Float
        get() = (1f - collapseFraction * 1.85f).coerceIn(0f, 1f)

    val secondaryFadeAlpha: Float
        get() = (1f - collapseFraction * 2.15f).coerceIn(0f, 1f)

    val cornerRadius: Dp
        get() = lerp(24.dp, 20.dp, collapseFraction)
}

@Composable
fun rememberCollapsibleHeroState(
    expandedHeight: Dp,
    collapsedHeight: Dp
): CollapsibleHeroState {
    val density = LocalDensity.current
    val maxCollapsePx = with(density) { (expandedHeight - collapsedHeight).coerceAtLeast(0.dp).toPx() }
    val offsetState = remember { mutableFloatStateOf(0f) }

    LaunchedEffect(maxCollapsePx) {
        offsetState.floatValue = offsetState.floatValue.coerceIn(-maxCollapsePx, 0f)
    }

    val nestedScrollConnection = remember(maxCollapsePx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0f && offsetState.floatValue > -maxCollapsePx) {
                    val prev = offsetState.floatValue
                    val next = (prev + available.y).coerceIn(-maxCollapsePx, 0f)
                    offsetState.floatValue = next
                    return Offset(0f, next - prev)
                }
                return Offset.Zero
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                if (available.y > 0f && offsetState.floatValue < 0f) {
                    val prev = offsetState.floatValue
                    val next = (prev + available.y).coerceIn(-maxCollapsePx, 0f)
                    offsetState.floatValue = next
                    return Offset(0f, next - prev)
                }
                return Offset.Zero
            }
        }
    }

    val draggableState = rememberDraggableState { delta ->
        offsetState.floatValue = (offsetState.floatValue + delta).coerceIn(-maxCollapsePx, 0f)
    }

    return remember(expandedHeight, collapsedHeight, maxCollapsePx, nestedScrollConnection, draggableState) {
        CollapsibleHeroState(
            expandedHeight = expandedHeight,
            collapsedHeight = collapsedHeight,
            maxCollapsePx = maxCollapsePx,
            offsetState = offsetState,
            nestedScrollConnection = nestedScrollConnection,
            draggableState = draggableState
        )
    }
}
