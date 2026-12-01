package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.ui.unit.dp

@Immutable
data class NexusExtendedColors(
    val sidebarBg: Color,
    val sidebarText: Color,
    val sidebarActiveBg: Color,
    val sidebarActiveAccent: Color,
    val cardBorder: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val softBlueAccent: Color,
    val softBlueSurface: Color,
    val subtleSurface: Color
)

val LocalNexusColors = staticCompositionLocalOf {
    NexusExtendedColors(
        sidebarBg = DeepNavy,
        sidebarText = WarmCreamText,
        sidebarActiveBg = NavyMid,
        sidebarActiveAccent = SoftBlue,
        cardBorder = WarmBorder,
        success = SageSuccess,
        successContainer = SageContainerLight,
        warning = AmberWarning,
        warningContainer = AmberContainerLight,
        danger = CoralDanger,
        dangerContainer = CoralContainerLight,
        softBlueAccent = SoftBlue,
        softBlueSurface = SoftBlueContainer,
        subtleSurface = SoftCreamContainer
    )
}

private val LightColorScheme = lightColorScheme(
    primary = DeepNavy,
    onPrimary = WarmWhiteSurface,
    primaryContainer = SoftBlueContainer,
    onPrimaryContainer = DeepNavy,
    secondary = SoftBlue,
    onSecondary = WarmWhiteSurface,
    secondaryContainer = SoftCreamContainer,
    onSecondaryContainer = DeepNavy,
    tertiary = TealAccent,
    onTertiary = WarmWhiteSurface,
    background = CreamBackground,
    onBackground = DeepNavy,
    surface = WarmWhiteSurface,
    onSurface = DeepNavy,
    surfaceVariant = SoftCreamContainer,
    onSurfaceVariant = NavySlate,
    outline = WarmBorder,
    outlineVariant = WarmBorder,
    error = CoralDanger,
    onError = WarmWhiteSurface,
    errorContainer = CoralContainerLight,
    onErrorContainer = CoralDanger
)

private val DarkColorScheme = darkColorScheme(
    primary = SoftBlueMuted,
    onPrimary = DarkNavyBg,
    primaryContainer = DarkNavyElevated,
    onPrimaryContainer = WarmCreamText,
    secondary = SoftBlue,
    onSecondary = DarkNavyBg,
    secondaryContainer = DarkNavyCard,
    onSecondaryContainer = WarmCreamText,
    tertiary = TealAccent,
    onTertiary = DarkNavyBg,
    background = DarkNavyBg,
    onBackground = WarmCreamText,
    surface = DarkNavySurface,
    onSurface = WarmCreamText,
    surfaceVariant = DarkNavyCard,
    onSurfaceVariant = MutedCreamText,
    outline = DarkBorder,
    outlineVariant = DarkBorder,
    error = CoralDanger,
    onError = DarkNavyBg,
    errorContainer = CoralContainerDark,
    onErrorContainer = CoralDanger
)

val HomeNexusShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun HomeNexusTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) {
        NexusExtendedColors(
            sidebarBg = Color(0xFF080F1B),
            sidebarText = WarmCreamText,
            sidebarActiveBg = DarkNavyElevated,
            sidebarActiveAccent = SoftBlueMuted,
            cardBorder = DarkBorder,
            success = Color(0xFF56B88D),
            successContainer = SageContainerDark,
            warning = Color(0xFFF0A754),
            warningContainer = AmberContainerDark,
            danger = Color(0xFFEC7A7A),
            dangerContainer = CoralContainerDark,
            softBlueAccent = SoftBlueMuted,
            softBlueSurface = DarkNavyElevated,
            subtleSurface = DarkNavyCard
        )
    } else {
        NexusExtendedColors(
            sidebarBg = DeepNavy,
            sidebarText = WarmCreamText,
            sidebarActiveBg = NavyMid,
            sidebarActiveAccent = SoftBlue,
            cardBorder = WarmBorder,
            success = SageSuccess,
            successContainer = SageContainerLight,
            warning = AmberWarning,
            warningContainer = AmberContainerLight,
            danger = CoralDanger,
            dangerContainer = CoralContainerLight,
            softBlueAccent = SoftBlue,
            softBlueSurface = SoftBlueContainer,
            subtleSurface = SoftCreamContainer
        )
    }

    CompositionLocalProvider(LocalNexusColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = HomeNexusShapes,
            content = content
        )
    }
}
