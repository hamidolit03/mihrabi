package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp

enum class AccentPalette(val key: String) {
    EMERALD("EMERALD"),
    SAPPHIRE("SAPPHIRE"),
    GOLD("GOLD"),
    OLIVE("OLIVE");

    companion object {
        fun fromKey(key: String?): AccentPalette =
            entries.firstOrNull { it.key == key } ?: EMERALD
    }
}

enum class ThemeMode(val key: String) {
    SYSTEM("SYSTEM"),
    LIGHT("LIGHT"),
    DARK("DARK");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.key == key } ?: SYSTEM
    }
}

private val MihrabShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MihrabTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    accentPalette: AccentPalette = AccentPalette.EMERALD,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    val colorScheme = remember(darkTheme, accentPalette) {
        if (darkTheme) {
            val (primary, primaryContainer) = when (accentPalette) {
                AccentPalette.EMERALD -> EmeraldPrimaryDark to EmeraldPrimaryContainerDark
                AccentPalette.SAPPHIRE -> RoyalBluePrimaryDark to RoyalBlueContainerDark
                AccentPalette.GOLD -> DesertGoldPrimaryDark to DesertGoldContainerDark
                AccentPalette.OLIVE -> OliveSanctuaryPrimaryDark to OliveSanctuaryContainerDark
            }
            darkColorScheme(
                primary = primary,
                onPrimary = EmeraldOnPrimaryDark,
                primaryContainer = primaryContainer,
                onPrimaryContainer = EmeraldOnPrimaryContainerDark,
                secondary = GoldLeafDark,
                onSecondary = OnBurnishedGoldContainerLight,
                secondaryContainer = GoldLeafContainerDark,
                onSecondaryContainer = OnGoldLeafContainerDark,
                tertiary = SapphireTertiaryDark,
                tertiaryContainer = SapphireTertiaryContainerDark,
                background = ObsidianBackgroundDark,
                onBackground = TextPrimaryDark,
                surface = SanctuarySurfaceDark,
                onSurface = TextPrimaryDark,
                surfaceVariant = SurfaceVariantDark,
                onSurfaceVariant = TextSecondaryDark,
                surfaceContainerLow = SanctuarySurfaceDark,
                surfaceContainer = CardSurfaceDark,
                surfaceContainerHigh = SurfaceVariantDark,
                outline = OutlineDark
            )
        } else {
            val (primary, primaryContainer) = when (accentPalette) {
                AccentPalette.EMERALD -> EmeraldPrimaryLight to EmeraldPrimaryContainerLight
                AccentPalette.SAPPHIRE -> RoyalBluePrimaryLight to RoyalBlueContainerLight
                AccentPalette.GOLD -> DesertGoldPrimaryLight to DesertGoldContainerLight
                AccentPalette.OLIVE -> OliveSanctuaryPrimaryLight to OliveSanctuaryContainerLight
            }
            lightColorScheme(
                primary = primary,
                onPrimary = EmeraldOnPrimaryLight,
                primaryContainer = primaryContainer,
                onPrimaryContainer = EmeraldOnPrimaryContainerLight,
                secondary = BurnishedGoldLight,
                onSecondary = EmeraldOnPrimaryLight,
                secondaryContainer = BurnishedGoldContainerLight,
                onSecondaryContainer = OnBurnishedGoldContainerLight,
                tertiary = SapphireTertiaryLight,
                tertiaryContainer = SapphireTertiaryContainerLight,
                background = ParchmentBackgroundLight,
                onBackground = TextPrimaryLight,
                surface = AlabasterSurfaceLight,
                onSurface = TextPrimaryLight,
                surfaceVariant = SurfaceVariantLight,
                onSurfaceVariant = TextSecondaryLight,
                surfaceContainerLow = AlabasterSurfaceLight,
                surfaceContainer = CardSurfaceLight,
                surfaceContainerHigh = SurfaceVariantLight,
                outline = OutlineLight
            )
        }
    }
    val typography = remember(fontScale) { buildMihrabTypography(fontScale) }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        shapes = MihrabShapes,
        content = content
    )
}
