package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

/**
 * Reusable Material 3 Slider replacing manual plus/minus numeric steppers.
 * Supports smooth drag previews and optional deferred commit on release (`onValueChangeFinished`)
 * so persistent DataStore writes or ornamental alert banners fire cleanly once per adjustment.
 */
@Composable
fun IslamicValueSlider(
    label: String,
    value: Int,
    valueRange: IntRange,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    step: Int = 1,
    valueFormatter: (Int) -> String = { it.toString() },
    minLabel: String? = null,
    maxLabel: String? = null,
    centerLabel: String? = null,
    onValueChangeFinished: ((Int) -> Unit)? = null,
    trailingAction: (@Composable () -> Unit)? = null,
    sliderTestTag: String? = null
) {
    val safeStep = step.coerceAtLeast(1)
    val clampedValue = value.coerceIn(valueRange.first, valueRange.last)
    var dragValue by remember(clampedValue) { mutableFloatStateOf(clampedValue.toFloat()) }

    val displayInt = snapToStep(dragValue, valueRange, safeStep)
    val totalIntervals = ((valueRange.last - valueRange.first) / safeStep).coerceAtLeast(1)
    val discreteSteps = if (totalIntervals in 2..20) totalIntervals - 1 else 0

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = valueFormatter(displayInt),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                if (trailingAction != null) {
                    trailingAction()
                }
            }
        }

        Slider(
            value = dragValue.coerceIn(valueRange.first.toFloat(), valueRange.last.toFloat()),
            onValueChange = { raw ->
                dragValue = raw
                val snapped = snapToStep(raw, valueRange, safeStep)
                if (onValueChangeFinished == null && snapped != clampedValue) {
                    onValueChange(snapped)
                }
            },
            onValueChangeFinished = {
                val finalVal = snapToStep(dragValue, valueRange, safeStep)
                dragValue = finalVal.toFloat()
                if (onValueChangeFinished != null) {
                    if (finalVal != clampedValue) {
                        onValueChangeFinished(finalVal)
                    }
                } else {
                    onValueChange(finalVal)
                }
            },
            valueRange = valueRange.first.toFloat()..valueRange.last.toFloat(),
            steps = discreteSteps,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary,
                inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant
            ),
            modifier = Modifier
                .fillMaxWidth()
                .then(if (sliderTestTag != null) Modifier.testTag(sliderTestTag) else Modifier)
        )

        if (minLabel != null || centerLabel != null || maxLabel != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = minLabel.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (centerLabel != null) {
                    Text(
                        text = centerLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = maxLabel.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun snapToStep(raw: Float, range: IntRange, step: Int): Int {
    val stepsFromStart = ((raw - range.first) / step).roundToInt()
    return (range.first + stepsFromStart * step).coerceIn(range.first, range.last)
}
