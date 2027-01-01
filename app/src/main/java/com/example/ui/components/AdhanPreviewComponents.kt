package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mosque
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.NotificationsOff
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.AdhanSoundMode
import com.example.domain.DailyPrayerSchedule
import com.example.domain.PrayerTimeEntry
import com.example.domain.PrayerType
import com.example.i18n.AppLanguage
import com.example.i18n.L10n
import com.example.notifications.AdhanPlaybackState
import com.example.notifications.MuezzinCatalog
import com.example.notifications.MuezzinProfile
import com.example.ui.theme.AccentPalette
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.AtmosphericSkyCanvas
import com.example.ui.theme.DayTimePeriod
import com.example.ui.theme.rememberAtmosphereForPeriod
import java.util.Locale
import kotlinx.coroutines.delay

private fun formatAudioDuration(ms: Int): String {
    val totalSeconds = (ms.coerceAtLeast(0) / 1000)
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format(Locale.US, "%02d:%02d", mins, secs)
}

private fun dayTimePeriodForPrayer(type: PrayerType): DayTimePeriod = when (type) {
    PrayerType.FAJR, PrayerType.SUNRISE -> DayTimePeriod.MORNING
    PrayerType.DHUHR -> DayTimePeriod.NOON
    PrayerType.ASR -> DayTimePeriod.ASR
    PrayerType.MAGHRIB -> DayTimePeriod.MAGHRIB
    PrayerType.ISHA -> DayTimePeriod.NIGHT
}

private fun prayerDisplayName(type: PrayerType, lang: AppLanguage): String =
    L10n.tr(lang, type.nameAr, type.nameEn, type.nameFr)

private fun muezzinDisplayName(profile: MuezzinProfile, lang: AppLanguage): String =
    L10n.tr(lang, profile.nameAr, profile.nameEn, profile.nameFr)

private fun muezzinSubtitle(profile: MuezzinProfile, lang: AppLanguage): String =
    L10n.tr(lang, profile.subtitleAr, profile.subtitleEn, profile.subtitleFr)

/**
 * Compact 5-bar animated Islamic equalizer indicating live Adhan playback.
 */
@Composable
fun AnimatedAdhanWaveBars(
    isActive: Boolean,
    barColor: Color,
    modifier: Modifier = Modifier
) {
    val baseFractions = remember { listOf(0.35f, 0.72f, 1.0f, 0.62f, 0.40f) }
    val infinite = rememberInfiniteTransition(label = "adhanWave")
    val phase1 by infinite.animateFloat(
        initialValue = 0.28f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 480, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave1"
    )
    val phase2 by infinite.animateFloat(
        initialValue = 0.95f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 620, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave2"
    )
    val phase3 by infinite.animateFloat(
        initialValue = 0.40f,
        targetValue = 0.98f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 530, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave3"
    )

    Row(
        modifier = modifier.height(22.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        baseFractions.forEachIndexed { index, restFraction ->
            val dynamicFraction = if (!isActive) {
                restFraction * 0.42f
            } else {
                when (index) {
                    0 -> phase1
                    1 -> phase2
                    2 -> phase3
                    3 -> (phase1 * 0.7f + phase2 * 0.3f).coerceIn(0.25f, 1f)
                    else -> (phase2 * 0.6f + phase3 * 0.4f).coerceIn(0.25f, 1f)
                }
            }
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height((20f * dynamicFraction).dp.coerceAtLeast(4.dp))
                    .clip(RoundedCornerShape(4.dp))
                    .background(barColor.copy(alpha = if (isActive) 0.95f else 0.45f))
            )
        }
    }
}

/**
 * Interactive Muezzin selector & live Adhan audio audition studio embedded in Settings.
 * Allows tapping any Muezzin to select and immediately listen to their voice,
 * scrubbing the audio progress, and launching the full Prayer Time Alert Preview.
 */
@Composable
fun AdhanListeningStudioSection(
    selectedMuezzinName: String,
    activeSoundMode: AdhanSoundMode,
    playbackState: AdhanPlaybackState,
    lang: AppLanguage,
    onSelectMuezzin: (String) -> Unit,
    onSelectSoundMode: (AdhanSoundMode) -> Unit,
    onPreviewMuezzin: (AdhanSoundMode, String) -> Unit,
    onSeekAudio: (Int) -> Unit,
    onStopAudio: () -> Unit,
    onOpenAlertPreview: () -> Unit,
    onSendRealTestNotification: () -> Unit
) {
    val selectedProfile = remember(selectedMuezzinName) {
        MuezzinCatalog.findByName(selectedMuezzinName)
    }
    val isAnyAudioActive = playbackState.isPlaying || playbackState.isBuffering
    val isSelectedPlaying = isAnyAudioActive &&
        playbackState.activeMuezzinName == selectedProfile.nameAr &&
        playbackState.activeSoundMode == activeSoundMode

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // 1. Muezzin Voices List with direct per-Muezzin audition button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = L10n.tr(lang, "اختيار المؤذن والاستماع لصوت الأذان", "Muezzin Voice & Adhan Audition", "Voix du Muezzin & Écoute"),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = L10n.tr(lang, "${MuezzinCatalog.all.size} أصوات", "${MuezzinCatalog.all.size} voices", "${MuezzinCatalog.all.size} voix"),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            MuezzinCatalog.all.forEach { profile ->
                val isSelected = selectedProfile.id == profile.id
                val isThisPlaying = playbackState.isPlaying && playbackState.activeMuezzinName == profile.nameAr
                val isThisBuffering = playbackState.isBuffering && playbackState.activeMuezzinName == profile.nameAr

                val containerColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f)
                    },
                    animationSpec = tween(220),
                    label = "muezzinCardBg"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.72f)
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.18f)
                    },
                    animationSpec = tween(220),
                    label = "muezzinCardBorder"
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = containerColor,
                    border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectMuezzin(profile.nameAr) }
                        .testTag("muezzin_option_${profile.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isSelected) Icons.Filled.CheckCircle else Icons.Filled.RecordVoiceOver,
                                contentDescription = null,
                                tint = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = muezzinDisplayName(profile, lang),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (isThisBuffering) {
                                    L10n.tr(lang, "جارٍ تحميل صوت الأذان...", "Loading Adhan voice...", "Chargement de l'Adhan...")
                                } else if (isThisPlaying) {
                                    if (playbackState.isStreamingVoice) {
                                        L10n.tr(lang, "جاري الاستماع لصوت الأذان الكامل", "Playing authentic Adhan voice", "Lecture de la voix de l'Adhan")
                                    } else {
                                        L10n.tr(lang, "جاري تشغيل نغمة الأذان المخصصة", "Playing tuned Adhan chime", "Lecture de la sonnerie Adhan")
                                    }
                                } else {
                                    muezzinSubtitle(profile, lang)
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isThisPlaying || isThisBuffering) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        if (isThisPlaying) {
                            AnimatedAdhanWaveBars(
                                isActive = true,
                                barColor = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Dedicated 48.dp touch target play/stop audition button for each Muezzin
                        IconButton(
                            onClick = {
                                if (!isSelected) {
                                    onSelectMuezzin(profile.nameAr)
                                }
                                val previewMode = if (activeSoundMode == AdhanSoundMode.SILENT) {
                                    AdhanSoundMode.ADHAN_CHIME
                                } else {
                                    activeSoundMode
                                }
                                onPreviewMuezzin(previewMode, profile.nameAr)
                            },
                            modifier = Modifier.testTag("audition_muezzin_${profile.id}")
                        ) {
                            if (isThisBuffering) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.2.dp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isThisPlaying) MaterialTheme.colorScheme.errorContainer
                                            else MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isThisPlaying) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                        contentDescription = if (isThisPlaying) {
                                            L10n.tr(lang, "إيقاف صوت الأذان", "Stop Adhan voice", "Arrêter l'Adhan")
                                        } else {
                                            L10n.tr(lang, "الاستماع لصوت ${profile.nameAr}", "Listen to ${profile.nameEn}", "Écouter ${profile.nameFr}")
                                        },
                                        tint = if (isThisPlaying) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Sound mode chips
        Text(
            text = L10n.tr(lang, "نمط التنبيه الصوتي عند دخول الصلاة", "Prayer Entry Audio Mode", "Mode sonore d'alerte"),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(AdhanSoundMode.entries) { mode ->
                FilterChip(
                    selected = activeSoundMode == mode,
                    onClick = { onSelectSoundMode(mode) },
                    label = { Text(L10n.tr(lang, mode.labelAr, mode.labelEn, mode.labelFr)) },
                    modifier = Modifier.testTag("sound_mode_${mode.key}")
                )
            }
        }

        // 3. Dedicated Selected Adhan Listening Deck (Live player card)
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.42f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("selected_adhan_player_card")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .islamicCornerRosette(
                        style = IslamicRosetteStyle.SUNBURST_FILIGREE,
                        corner = OrnamentCorner.TOP_END,
                        radiusDp = 58.dp
                    )
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (activeSoundMode == AdhanSoundMode.SILENT) {
                                Icons.Filled.VolumeOff
                            } else {
                                Icons.Filled.GraphicEq
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = L10n.tr(
                                lang,
                                "الأذان المحدد: ${muezzinDisplayName(selectedProfile, lang)}",
                                "Selected Adhan: ${muezzinDisplayName(selectedProfile, lang)}",
                                "Adhan choisi : ${muezzinDisplayName(selectedProfile, lang)}"
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = when {
                                activeSoundMode == AdhanSoundMode.SILENT -> L10n.tr(
                                    lang,
                                    "الوضع الصامت مفعّل — إشعار مرئي دون صوت",
                                    "Silent mode active — visual alert only",
                                    "Mode silencieux actif — alerte visuelle"
                                )
                                isSelectedPlaying && playbackState.isBuffering -> L10n.tr(
                                    lang,
                                    "جارٍ تجهيز تلاوة الأذان...",
                                    "Preparing Adhan recitation...",
                                    "Préparation de l'Adhan..."
                                )
                                isSelectedPlaying -> L10n.tr(
                                    lang,
                                    if (playbackState.isStreamingVoice) "يعمل الآن • صوت الأذان الكامل" else "يعمل الآن • نغمة الأذان",
                                    if (playbackState.isStreamingVoice) "Playing now • Full Adhan Voice" else "Playing now • Adhan Tone",
                                    if (playbackState.isStreamingVoice) "En cours • Voix complète" else "En cours • Sonnerie"
                                )
                                else -> L10n.tr(
                                    lang,
                                    "${activeSoundMode.labelAr} • اضغط للاستماع والتجربة",
                                    "${activeSoundMode.labelEn} • Tap to listen",
                                    "${activeSoundMode.labelFr} • Appuyez pour écouter"
                                )
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    AnimatedAdhanWaveBars(
                        isActive = playbackState.isPlaying,
                        barColor = MaterialTheme.colorScheme.primary
                    )
                }

                // Live progress scrubber while playing
                if (playbackState.isPlaying && playbackState.durationMs > 0) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Slider(
                            value = playbackState.positionMs.toFloat().coerceIn(0f, playbackState.durationMs.toFloat()),
                            onValueChange = { onSeekAudio(it.toInt()) },
                            valueRange = 0f..playbackState.durationMs.toFloat().coerceAtLeast(1f),
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .testTag("adhan_preview_seek_slider")
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatAudioDuration(playbackState.positionMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = formatAudioDuration(playbackState.durationMs),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else if (playbackState.isBuffering) {
                    LinearProgressIndicator(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }

                // Primary listening + alert preview actions
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            if (isAnyAudioActive) {
                                onStopAudio()
                            } else {
                                onPreviewMuezzin(activeSoundMode, selectedProfile.nameAr)
                            }
                        },
                        enabled = activeSoundMode != AdhanSoundMode.SILENT || isAnyAudioActive,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preview_adhan_sound_button")
                    ) {
                        Icon(
                            imageVector = if (isAnyAudioActive) Icons.Filled.Stop else Icons.Filled.VolumeUp,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isAnyAudioActive) {
                                L10n.tr(lang, "إيقاف الأذان", "Stop Adhan", "Arrêter")
                            } else {
                                L10n.tr(lang, "استماع للأذان", "Listen Adhan", "Écouter")
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = onOpenAlertPreview,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("preview_prayer_alert_modal_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Visibility,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = L10n.tr(lang, "معاينة التنبيه", "Preview Alert", "Aperçu Alerte"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedButton(
                    onClick = onSendRealTestNotification,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("test_prayer_notification_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = L10n.tr(
                            lang,
                            "إرسال إشعار تجريبي لشريط إشعارات الجهاز",
                            "Send Real Device System Notification",
                            "Envoyer une vraie notification système"
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Rich, realistic Prayer / Adhan Time Alert Preview dialog.
 * Lets users experience BOTH:
 * 1) How the Android notification banner appears (Prayer Entry or Pre-Prayer Reminder)
 * 2) Full atmospheric Prayer Time Entry alert with live selected Muezzin Adhan playback,
 *    prayer switcher (Fajr..Isha) with real times, audio waveform, mute/stop controls,
 *    and a one-tap real Android system notification test.
 */
@Composable
fun PrayerAlertPreviewDialog(
    todaySchedule: DailyPrayerSchedule,
    initialPrayerType: PrayerType,
    cityName: String,
    muezzinName: String,
    activeSoundMode: AdhanSoundMode,
    preAlertMinutes: Int,
    playbackState: AdhanPlaybackState,
    accentPalette: AccentPalette = AccentPalette.EMERALD,
    lang: AppLanguage,
    onPlayPreviewAudio: (AdhanSoundMode, String) -> Unit,
    onStopAudio: () -> Unit,
    onSeekAudio: (Int) -> Unit,
    onSendRealNotification: (PrayerTimeEntry, Boolean) -> Unit,
    onOpenFullScreenAlert: (PrayerTimeEntry, Boolean) -> Unit = { _, _ -> },
    onScheduleBackgroundAlertTest: (PrayerTimeEntry, Boolean) -> Unit = { _, _ -> },
    onDismiss: () -> Unit
) {
    val obligatoryPrayers = remember(todaySchedule) {
        todaySchedule.entries.filter { it.type.isObligatory }
    }
    val initialObligatory = remember(initialPrayerType) {
        if (initialPrayerType.isObligatory) initialPrayerType else PrayerType.FAJR
    }
    var selectedPrayerType by remember { mutableStateOf(initialObligatory) }
    var isPreAlertMode by remember { mutableStateOf(false) }
    var notificationSentFeedback by remember { mutableStateOf<String?>(null) }

    val selectedEntry = remember(obligatoryPrayers, selectedPrayerType) {
        obligatoryPrayers.firstOrNull { it.type == selectedPrayerType } ?: obligatoryPrayers.first()
    }
    val selectedProfile = remember(muezzinName) { MuezzinCatalog.findByName(muezzinName) }
    val prayerLabel = prayerDisplayName(selectedEntry.type, lang)
    val muezzinLabel = muezzinDisplayName(selectedProfile, lang)
    val previewPreMinutes = preAlertMinutes.takeIf { it > 0 } ?: 10
    var previewRemainingSeconds by remember(isPreAlertMode, selectedPrayerType, previewPreMinutes) {
        mutableIntStateOf(previewPreMinutes * 60)
    }
    var previewElapsedSeconds by remember(isPreAlertMode, selectedPrayerType) {
        mutableIntStateOf(0)
    }
    LaunchedEffect(isPreAlertMode, selectedPrayerType, previewPreMinutes) {
        if (isPreAlertMode) {
            while (previewRemainingSeconds > 0) {
                delay(1_000L)
                previewRemainingSeconds = (previewRemainingSeconds - 1).coerceAtLeast(0)
            }
        } else {
            while (true) {
                delay(1_000L)
                previewElapsedSeconds += 1
            }
        }
    }
    val previewCountdownText = formatAudioDuration(previewRemainingSeconds * 1000)
    val previewElapsedText = formatAudioDuration(previewElapsedSeconds * 1000)
    val previewRemainingFraction = (previewRemainingSeconds.toFloat() / (previewPreMinutes * 60).coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val previewRemainingPercent = (previewRemainingFraction * 100f).toInt().coerceIn(0, 100)

    val previewSoundMode = remember(isPreAlertMode, activeSoundMode) {
        when {
            activeSoundMode == AdhanSoundMode.SILENT -> AdhanSoundMode.SILENT
            isPreAlertMode -> AdhanSoundMode.SOFT_TONE
            else -> activeSoundMode
        }
    }

    val isDark = isSystemInDarkTheme()
    val period = dayTimePeriodForPrayer(selectedEntry.type)
    val atmosphere = rememberAtmosphereForPeriod(period = period, isDarkSurface = isDark)

    // Auto-play the matching audio whenever the preview opens or switches between Adhan Entry / Pre-Alert
    LaunchedEffect(isPreAlertMode, previewSoundMode, selectedProfile.nameAr) {
        if (previewSoundMode != AdhanSoundMode.SILENT) {
            onPlayPreviewAudio(previewSoundMode, selectedProfile.nameAr)
        } else {
            onStopAudio()
        }
    }

    // Always clean up playback when leaving the preview
    DisposableEffect(Unit) {
        onDispose {
            onStopAudio()
        }
    }

    val isAudioActive = playbackState.isPlaying || playbackState.isBuffering

    // Concentric pulsing ring animation for active prayer alert emblem
    val pulseTransition = rememberInfiniteTransition(label = "alertPulse")
    val pulseScale by pulseTransition.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val notificationTitle = if (isPreAlertMode) {
        L10n.tr(
            lang,
            "اقترب موعد صلاة $prayerLabel",
            "$prayerLabel Prayer Soon",
            "Prière $prayerLabel bientôt"
        )
    } else {
        L10n.tr(
            lang,
            "حان الآن موعد صلاة $prayerLabel",
            "Time for $prayerLabel Prayer",
            "C'est l'heure de la prière $prayerLabel"
        )
    }

    val notificationBody = if (isPreAlertMode) {
        L10n.tr(
            lang,
            "$cityName • موعد أذان $prayerLabel الساعة ${selectedEntry.formatted24h()}",
            "$cityName • $prayerLabel Adhan at ${selectedEntry.formatted24h()}",
            "$cityName • Adhan de $prayerLabel à ${selectedEntry.formatted24h()}"
        )
    } else if (activeSoundMode == AdhanSoundMode.SILENT) {
        L10n.tr(
            lang,
            "${selectedEntry.formatted24h()} • $cityName • تنبيه صامت",
            "${selectedEntry.formatted24h()} • $cityName • Silent alert",
            "${selectedEntry.formatted24h()} • $cityName • Mode silencieux"
        )
    } else {
        "${selectedEntry.formatted24h()} • $cityName • $muezzinLabel"
    }

    Dialog(
        onDismissRequest = {
            onStopAudio()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 8.dp,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 520.dp)
                .testTag("prayer_alert_preview_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = L10n.tr(lang, "معاينة تنبيه وقت الأذان والصلاة", "Adhan & Prayer Alert Preview", "Aperçu d'alerte de prière"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = L10n.tr(lang, "شاهد واستمع لما يظهر عند دخول وقت الصلاة", "See & hear how alerts arrive at prayer time", "Voyez et écoutez l'alerte de prière"),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            onStopAudio()
                            onDismiss()
                        },
                        modifier = Modifier.testTag("alert_preview_close_icon_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = L10n.tr(lang, "إغلاق المعاينة", "Close preview", "Fermer l'aperçu")
                        )
                    }
                }

                // Mode toggle: Exact Prayer Entry vs Pre-Alert Reminder
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !isPreAlertMode,
                        onClick = { isPreAlertMode = false },
                        label = {
                            Text(
                                text = L10n.tr(lang, "دخول وقت الأذان", "Exact Adhan Time", "Heure d'Adhan"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Mosque, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("alert_preview_mode_exact")
                    )
                    FilterChip(
                        selected = isPreAlertMode,
                        onClick = { isPreAlertMode = true },
                        label = {
                            Text(
                                text = L10n.tr(lang, "قبل الصلاة ($previewPreMinutes د)", "Pre-Alert (${previewPreMinutes}m)", "Rappel (${previewPreMinutes}m)"),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(Icons.Outlined.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("alert_preview_mode_pre")
                    )
                }

                // Prayer selector chips (Fajr .. Isha)
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(obligatoryPrayers) { entry ->
                        val isCurrent = entry.type == selectedEntry.type
                        FilterChip(
                            selected = isCurrent,
                            onClick = {
                                selectedPrayerType = entry.type
                                notificationSentFeedback = null
                            },
                            label = {
                                Text("${prayerDisplayName(entry.type, lang)} • ${entry.formatted24h()}")
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("alert_preview_prayer_${entry.type.key}")
                        )
                    }
                }

                // PART 1: Simulated Android System Notification Banner Preview (matches real Islamic RemoteViews)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = L10n.tr(lang, "معاينة إشعار شريط النظام", "System Notification Banner Preview", "Aperçu de la bannière système"),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    val notifGradient = when (accentPalette) {
                        AccentPalette.EMERALD -> Brush.linearGradient(listOf(Color(0xFF104233), Color(0xFF0B271E), Color(0xFF071712)))
                        AccentPalette.SAPPHIRE -> Brush.linearGradient(listOf(Color(0xFF184266), Color(0xFF0E2740), Color(0xFF081726)))
                        AccentPalette.GOLD -> Brush.linearGradient(listOf(Color(0xFF523A12), Color(0xFF30210B), Color(0xFF1A1206)))
                        AccentPalette.OLIVE -> Brush.linearGradient(listOf(Color(0xFF2C4624), Color(0xFF1A2B15), Color(0xFF0F1A0C)))
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.3.dp, Color(0xFFE0B760)),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("alert_preview_notification_banner")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(notifGradient)
                                .islamicCornerRosette(
                                    style = IslamicRosetteStyle.ROYAL_TWELVE_STAR,
                                    corner = OrnamentCorner.TOP_END,
                                    radiusDp = 64.dp,
                                    tint = Color(0x38FFE7B3)
                                )
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isPreAlertMode) Color(0x40F5D383) else Color(0x30FFD885)
                                            )
                                            .border(1.3.dp, Color(0xE0E5BE6C), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isPreAlertMode) Icons.Filled.NotificationsActive else Icons.Filled.Mosque,
                                            contentDescription = null,
                                            tint = Color(0xFFFFF3D4),
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isPreAlertMode) {
                                                L10n.tr(lang, "استعد للصلاة • محرابي", "Prepare for Prayer • Mihrabi", "Préparez-vous • Mihrabi")
                                            } else {
                                                L10n.tr(lang, "اللّٰهُ أَكْبَر • اللّٰهُ أَكْبَر", "Allahu Akbar • Allahu Akbar", "Allahu Akbar • Allahu Akbar")
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFF5D586),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = notificationTitle,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                if (isPreAlertMode) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(Color(0xFFF5D586), Color(0xFFD4A246))
                                                )
                                            )
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = L10n.tr(
                                                lang,
                                                "متبقي $previewCountdownText",
                                                "In $previewCountdownText",
                                                "Dans $previewCountdownText"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF072228)
                                        )
                                    }
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.End,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = Color(0x30FFD885),
                                            border = BorderStroke(0.8.dp, Color(0xB8D9AE58))
                                        ) {
                                            Text(
                                                text = selectedEntry.formatted24h(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFFFE7B3),
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                            )
                                        }
                                        Text(
                                            text = L10n.tr(
                                                lang,
                                                "منذ $previewElapsedText",
                                                "$previewElapsedText ago",
                                                "Il y a $previewElapsedText"
                                            ),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xE6F5D586)
                                        )
                                    }
                                }
                            }

                            if (isPreAlertMode) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(1.dp)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color.Transparent, Color(0x99F0CB74), Color.Transparent)
                                            )
                                        )
                                )
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Color(0x2E021216),
                                    border = BorderStroke(0.9.dp, Color(0x66E0B760)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 11.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = L10n.tr(
                                                        lang,
                                                        "بادر بالوضوء والسكينة قبل دخول الوقت",
                                                        "Prepare with Wudu & tranquility before prayer",
                                                        "Préparez-vous avec sérénité avant la prière"
                                                    ),
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFFFF3D4),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = L10n.tr(
                                                        lang,
                                                        "$cityName • موعد أذان $prayerLabel الساعة ${selectedEntry.formatted24h()}",
                                                        "$cityName • $prayerLabel Adhan at ${selectedEntry.formatted24h()}",
                                                        "$cityName • Adhan de $prayerLabel à ${selectedEntry.formatted24h()}"
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xDCF0E9D8),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color(0x30FFD885),
                                                border = BorderStroke(0.8.dp, Color(0xB8D9AE58))
                                            ) {
                                                Text(
                                                    text = selectedEntry.formatted24h(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFFFE7B3),
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        // Live Remaining-Time Visual Progress Bar (matches Android RemoteViews)
                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = L10n.tr(
                                                        lang,
                                                        "شريط الوقت المتبقي للأذان",
                                                        "Remaining time until Adhan",
                                                        "Temps restant avant l'Adhan"
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xCCF5D586),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = L10n.tr(
                                                        lang,
                                                        "متبقي $previewRemainingPercent%",
                                                        "$previewRemainingPercent% left",
                                                        "$previewRemainingPercent% restant"
                                                    ),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFFFE7B3)
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(50))
                                                    .background(Color(0x38FFFFFF))
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(previewRemainingFraction.coerceAtLeast(0.02f))
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(50))
                                                        .background(
                                                            Brush.horizontalGradient(
                                                                listOf(Color(0xFFC99232), Color(0xFFFFF0C7))
                                                            )
                                                        )
                                                )
                                            }
                                        }
                                    }
                                }
                            } else {
                                Text(
                                    text = notificationBody,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xE6F3EAD9),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Matching Gold + Frosted Pill Action Buttons
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFFF2CE79), Color(0xFFCFA044))
                                            )
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = L10n.tr(lang, "فتح بملء الشاشة", "Open Full Screen", "Ouvrir plein écran"),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF072228),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .height(36.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(Color(0x26FFFFFF))
                                        .border(1.dp, Color(0x99E8C882), RoundedCornerShape(13.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isPreAlertMode) {
                                            L10n.tr(lang, "حسناً • تم", "Got it", "Compris")
                                        } else {
                                            L10n.tr(lang, "إيقاف الصوت", "Stop Sound", "Arrêter le son")
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFE7B3),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                // PART 2: Atmospheric Full Prayer Entry Alert Experience Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.2.dp, atmosphere.borderGlow.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("alert_preview_atmospheric_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(atmosphere.skyBrush)
                    ) {
                        AtmosphericSkyCanvas(
                            period = period,
                            modifier = Modifier.matchParentSize()
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color.Black.copy(alpha = 0.16f),
                                            Color.Black.copy(alpha = 0.34f),
                                            Color.Black.copy(alpha = 0.58f)
                                        )
                                    )
                                )
                        )

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .islamicCornerRosette(
                                    style = IslamicRosetteStyle.ROYAL_TWELVE_STAR,
                                    corner = OrnamentCorner.TOP_END,
                                    radiusDp = 76.dp,
                                    tint = atmosphere.accent.copy(alpha = 0.24f)
                                )
                                .padding(horizontal = 18.dp, vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Pulsing glowing emblem
                            Box(
                                modifier = Modifier.size(76.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (isAudioActive) {
                                    Box(
                                        modifier = Modifier
                                            .size(74.dp)
                                            .graphicsLayer {
                                                scaleX = pulseScale
                                                scaleY = pulseScale
                                                alpha = pulseAlpha
                                            }
                                            .clip(CircleShape)
                                            .border(2.dp, atmosphere.accent, CircleShape)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(atmosphere.accent.copy(alpha = 0.22f))
                                        .border(1.5.dp, atmosphere.accent.copy(alpha = 0.75f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPreAlertMode) Icons.Filled.NotificationsActive else Icons.Filled.Mosque,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }

                            // Calligraphic invocation
                            Text(
                                text = if (isPreAlertMode) {
                                    L10n.tr(lang, "استعد للصلاة", "Prepare for Prayer", "Préparez-vous pour la prière")
                                } else {
                                    L10n.tr(lang, "اللّٰهُ أَكْبَر • اللّٰهُ أَكْبَر", "Allahu Akbar • Allahu Akbar", "Allahu Akbar • Allahu Akbar")
                                },
                                fontFamily = AmiriFontFamily,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = atmosphere.accent,
                                textAlign = TextAlign.Center
                            )

                            Text(
                                text = notificationTitle,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )

                            // Exact Prayer Time + City pill
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, atmosphere.accent.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "${selectedEntry.formatted24h()}  •  $cityName",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }

                            // Special Fajr or Adhan call line
                            Text(
                                text = when {
                                    isPreAlertMode -> L10n.tr(
                                        lang,
                                        "متبقي $previewCountdownText • بادر بالوضوء والسكينة",
                                        "$previewCountdownText remaining • Prepare with tranquility",
                                        "$previewCountdownText restantes • Préparez-vous sereinement"
                                    )
                                    selectedEntry.type == PrayerType.FAJR -> L10n.tr(
                                        lang,
                                        "الصَّلَاةُ خَيْرٌ مِنَ النَّوْمِ • حَيَّ عَلَى الصَّلَاةِ",
                                        "Prayer is better than sleep • Come to Prayer",
                                        "La prière vaut mieux que le sommeil"
                                    )
                                    else -> L10n.tr(
                                        lang,
                                        "حَيَّ عَلَى الصَّلَاةِ • حَيَّ عَلَى الْفَلَاحِ",
                                        "Come to Prayer • Come to Success",
                                        "Venez à la prière • Venez à la réussite"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f),
                                textAlign = TextAlign.Center
                            )

                            if (isPreAlertMode) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.White.copy(alpha = 0.22f))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(previewRemainingFraction.coerceAtLeast(0.02f))
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(Color(0xFFC99232), Color(0xFFFFF0C7))
                                                )
                                            )
                                    )
                                }
                            }

                            Spacer(Modifier.height(2.dp))

                            // Live Adhan Audio Controller inside the Alert Card
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color.Black.copy(alpha = 0.34f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (isAudioActive) {
                                                    onStopAudio()
                                                } else if (previewSoundMode != AdhanSoundMode.SILENT) {
                                                    onPlayPreviewAudio(previewSoundMode, selectedProfile.nameAr)
                                                }
                                            },
                                            enabled = previewSoundMode != AdhanSoundMode.SILENT || isAudioActive,
                                            modifier = Modifier.testTag("alert_preview_play_stop_button")
                                        ) {
                                            if (playbackState.isBuffering) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(22.dp),
                                                    strokeWidth = 2.4.dp,
                                                    color = atmosphere.accent
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(38.dp)
                                                        .clip(CircleShape)
                                                        .background(atmosphere.accent),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = when {
                                                            previewSoundMode == AdhanSoundMode.SILENT -> Icons.Filled.VolumeOff
                                                            isAudioActive -> Icons.Filled.Stop
                                                            else -> Icons.Filled.PlayArrow
                                                        },
                                                        contentDescription = if (isAudioActive) {
                                                            L10n.tr(lang, "إيقاف صوت الأذان", "Stop Adhan", "Arrêter")
                                                        } else {
                                                            L10n.tr(lang, "تشغيل صوت الأذان", "Play Adhan", "Lire")
                                                        },
                                                        tint = Color(0xFF0E221D),
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isPreAlertMode) {
                                                    L10n.tr(lang, "نغمة التذكير المسبق", "Pre-Alert Soft Tone", "Sonnerie de rappel")
                                                } else {
                                                    muezzinLabel
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = when {
                                                    previewSoundMode == AdhanSoundMode.SILENT -> L10n.tr(
                                                        lang,
                                                        "صامت — إشعار مرئي فقط",
                                                        "Silent — visual alert only",
                                                        "Silencieux — alerte visuelle"
                                                    )
                                                    playbackState.isBuffering -> L10n.tr(
                                                        lang,
                                                        "جارٍ تحميل صوت المؤذن...",
                                                        "Loading Muezzin voice...",
                                                        "Chargement de la voix..."
                                                    )
                                                    playbackState.isPlaying -> {
                                                        val timeStr = if (playbackState.durationMs > 0) {
                                                            " • ${formatAudioDuration(playbackState.positionMs)} / ${formatAudioDuration(playbackState.durationMs)}"
                                                        } else ""
                                                        L10n.tr(
                                                            lang,
                                                            "جاري التشغيل$timeStr",
                                                            "Playing$timeStr",
                                                            "En cours$timeStr"
                                                        )
                                                    }
                                                    else -> L10n.tr(
                                                        lang,
                                                        "اضغط لإعادة تشغيل الصوت",
                                                        "Tap to replay sound",
                                                        "Appuyez pour réécouter"
                                                    )
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.8f)
                                            )
                                        }

                                        AnimatedAdhanWaveBars(
                                            isActive = playbackState.isPlaying,
                                            barColor = atmosphere.accent
                                        )
                                    }

                                    if (playbackState.isPlaying && playbackState.durationMs > 0) {
                                        LinearProgressIndicator(
                                            progress = { playbackState.progress },
                                            color = atmosphere.accent,
                                            trackColor = Color.White.copy(alpha = 0.22f),
                                            strokeCap = StrokeCap.Round,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (notificationSentFeedback != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = notificationSentFeedback!!,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Full-screen & Background Lock-Screen Alert Test Actions
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = L10n.tr(
                                lang,
                                "تجربة ظهور واجهة الأذان على شاشة الهاتف",
                                "Test Full-Screen Phone Alert",
                                "Tester l'écran d'alerte plein écran"
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onStopAudio()
                                    onDismiss()
                                    onOpenFullScreenAlert(selectedEntry, isPreAlertMode)
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("alert_preview_open_fullscreen_now_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Fullscreen,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = L10n.tr(lang, "شاشة كاملة الآن", "Full Screen Now", "Plein écran"),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            FilledTonalButton(
                                onClick = {
                                    onStopAudio()
                                    onScheduleBackgroundAlertTest(selectedEntry, isPreAlertMode)
                                    notificationSentFeedback = if (isPreAlertMode) {
                                        L10n.tr(
                                            lang,
                                            "تمت الجدولة! أغلق التطبيق الآن ليصلك إشعار التذكير قبل الصلاة بالتصميم الجديد بعد 5 ثوانٍ.",
                                            "Scheduled! Close the app now to see the redesigned pre-prayer alert in 5s.",
                                            "Programmé ! Fermez l'app — le rappel apparaîtra dans 5s."
                                        )
                                    } else {
                                        L10n.tr(
                                            lang,
                                            "تمت الجدولة! أغلق التطبيق أو اقفل الشاشة الآن لتظهر واجهة الأذان تلقائياً بعد 5 ثوانٍ.",
                                            "Scheduled! Close the app or lock your phone now — the full-screen Adhan UI will appear in 5s.",
                                            "Programmé ! Fermez l'app ou verrouillez l'écran — l'interface Adhan apparaîtra dans 5s."
                                        )
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("alert_preview_background_5s_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Timer,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = L10n.tr(lang, "خارج التطبيق (5 ث)", "Closed App (5s)", "Hors app (5s)"),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                // Bottom actions: Send Real System Notification + Close Preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalButton(
                        onClick = {
                            onSendRealNotification(selectedEntry, isPreAlertMode)
                            notificationSentFeedback = if (isPreAlertMode) {
                                L10n.tr(
                                    lang,
                                    "تم إرسال إشعار التذكير قبل صلاة $prayerLabel إلى شريط إشعارات الجهاز.",
                                    "Pre-prayer reminder notification sent for $prayerLabel.",
                                    "Notification de rappel envoyée pour la prière $prayerLabel."
                                )
                            } else {
                                L10n.tr(
                                    lang,
                                    "تم إرسال إشعار حقيقي لصلاة $prayerLabel إلى شريط إشعارات الجهاز.",
                                    "Real system notification sent for $prayerLabel prayer.",
                                    "Notification système envoyée pour la prière $prayerLabel."
                                )
                            }
                        },
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .testTag("alert_preview_send_real_notification_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.NotificationsActive,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = L10n.tr(lang, "إشعار حقيقي", "Send Real Alert", "Notification réelle"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Button(
                        onClick = {
                            onStopAudio()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("alert_preview_close_button")
                    ) {
                        Text(
                            text = L10n.tr(lang, "إغلاق المعاينة", "Close", "Fermer"),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
