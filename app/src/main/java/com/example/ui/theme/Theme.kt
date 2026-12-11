package com.example.ui.theme

import android.graphics.Color as AndroidColor
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.data.BrandAccent
import com.example.data.ThemeSettings
import com.example.data.ThemeVibe

@Immutable
data class CampusMateExtendedColors(
    val success: Color,
    val onSuccess: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val warning: Color,
    val onWarning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val primary90: Color,
    val primary95: Color,
    val secondary90: Color,
    val secondary95: Color,
    val brandLogoBg: Color,
    val onBrandLogoBg: Color
)

val LocalCampusMateColors = staticCompositionLocalOf {
    CampusMateExtendedColors(
        success = SuccessLight,
        onSuccess = OnSuccessLight,
        successContainer = SuccessContainerLight,
        onSuccessContainer = OnSuccessContainerLight,
        warning = WarningLight,
        onWarning = OnWarningLight,
        warningContainer = WarningContainerLight,
        onWarningContainer = OnWarningContainerLight,
        primary90 = Primary90Light,
        primary95 = Primary95Light,
        secondary90 = Secondary90Light,
        secondary95 = Secondary95Light,
        brandLogoBg = LightPrimary,
        onBrandLogoBg = LightOnPrimary
    )
}

private val BaseLightColorScheme = lightColorScheme(
    primary = LightPrimary,
    onPrimary = LightOnPrimary,
    primaryContainer = LightPrimaryContainer,
    onPrimaryContainer = LightOnPrimaryContainer,
    secondary = LightSecondary,
    onSecondary = LightOnSecondary,
    secondaryContainer = LightSecondaryContainer,
    onSecondaryContainer = LightOnSecondaryContainer,
    tertiary = LightTertiary,
    onTertiary = LightOnTertiary,
    tertiaryContainer = LightTertiaryContainer,
    onTertiaryContainer = LightOnTertiaryContainer,
    error = LightError,
    onError = LightOnError,
    errorContainer = LightErrorContainer,
    onErrorContainer = LightOnErrorContainer,
    background = LightBackground,
    onBackground = LightOnBackground,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    surfaceDim = LightSurfaceDim,
    surfaceBright = LightSurfaceBright,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,
    outline = LightOutline,
    outlineVariant = LightOutlineVariant,
    inverseSurface = LightInverseSurface,
    inverseOnSurface = LightInverseOnSurface,
    inversePrimary = LightInversePrimary
)

private val BaseDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    tertiaryContainer = DarkTertiaryContainer,
    onTertiaryContainer = DarkOnTertiaryContainer,
    error = DarkError,
    onError = DarkOnError,
    errorContainer = DarkErrorContainer,
    onErrorContainer = DarkOnErrorContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceDim = DarkSurfaceDim,
    surfaceBright = DarkSurfaceBright,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    inverseSurface = DarkInverseSurface,
    inverseOnSurface = DarkInverseOnSurface,
    inversePrimary = DarkInversePrimary
)

val CampusMateShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

fun parseHexColor(hex: String, fallback: Color): Color = runCatching {
    Color(AndroidColor.parseColor(hex))
}.getOrDefault(fallback)

private fun contrastTextFor(bg: Color): Color =
    if (bg.luminance() > 0.5f) Color(0xFF0F172A) else Color(0xFFFFFFFF)

@Composable
fun CampusMateTheme(
    themeSettings: ThemeSettings = ThemeSettings(),
    content: @Composable () -> Unit
) {
    val isDark = themeSettings.isDarkMode
    val baseScheme = if (isDark) BaseDarkColorScheme else BaseLightColorScheme

    val colorScheme = if (themeSettings.vibe != ThemeVibe.Default && !isDark) {
        val bg = parseHexColor(themeSettings.customBgHex, LightBackground)
        val surf = parseHexColor(themeSettings.customSurfaceHex, LightSurfaceContainerLowest)
        val acc = parseHexColor(themeSettings.customAccentHex, LightPrimary)
        val onBg = contrastTextFor(bg)
        val onAcc = contrastTextFor(acc)
        baseScheme.copy(
            background = bg,
            surface = bg,
            onBackground = onBg,
            onSurface = onBg,
            surfaceContainerLowest = surf,
            primary = acc,
            onPrimary = onAcc
        )
    } else {
        baseScheme
    }

    val logoColors: Pair<Color, Color> = when {
        themeSettings.vibe != ThemeVibe.Default && !isDark -> {
            val acc = parseHexColor(themeSettings.customAccentHex, LightPrimary)
            acc to contrastTextFor(acc)
        }
        themeSettings.accent == BrandAccent.Secondary -> colorScheme.secondary to colorScheme.onSecondary
        themeSettings.accent == BrandAccent.Success ->
            if (isDark) SuccessDark to OnSuccessDark else SuccessLight to OnSuccessLight
        themeSettings.accent == BrandAccent.Warning ->
            if (isDark) WarningDark to OnWarningDark else WarningLight to OnWarningLight
        else -> colorScheme.primary to colorScheme.onPrimary
    }

    val extendedColors = if (isDark) {
        CampusMateExtendedColors(
            success = SuccessDark,
            onSuccess = OnSuccessDark,
            successContainer = SuccessContainerDark,
            onSuccessContainer = OnSuccessContainerDark,
            warning = WarningDark,
            onWarning = OnWarningDark,
            warningContainer = WarningContainerDark,
            onWarningContainer = OnWarningContainerDark,
            primary90 = Primary90Dark,
            primary95 = Primary95Dark,
            secondary90 = Secondary90Dark,
            secondary95 = Secondary95Dark,
            brandLogoBg = logoColors.first,
            onBrandLogoBg = logoColors.second
        )
    } else {
        CampusMateExtendedColors(
            success = SuccessLight,
            onSuccess = OnSuccessLight,
            successContainer = SuccessContainerLight,
            onSuccessContainer = OnSuccessContainerLight,
            warning = WarningLight,
            onWarning = OnWarningLight,
            warningContainer = WarningContainerLight,
            onWarningContainer = OnWarningContainerLight,
            primary90 = Primary90Light,
            primary95 = Primary95Light,
            secondary90 = Secondary90Light,
            secondary95 = Secondary95Light,
            brandLogoBg = logoColors.first,
            onBrandLogoBg = logoColors.second
        )
    }

    CompositionLocalProvider(LocalCampusMateColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CampusMateTypography,
            shapes = CampusMateShapes,
            content = content
        )
    }
}
