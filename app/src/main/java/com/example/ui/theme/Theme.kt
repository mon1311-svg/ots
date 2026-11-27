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
data class OpsSemanticColors(
    val pending: Color,
    val pendingContainer: Color,
    val inProgress: Color,
    val inProgressContainer: Color,
    val inReview: Color,
    val inReviewContainer: Color,
    val completed: Color,
    val completedContainer: Color,
    val blocked: Color,
    val blockedContainer: Color,
    val critical: Color,
    val criticalContainer: Color,
    val high: Color,
    val highContainer: Color,
    val medium: Color,
    val mediumContainer: Color,
    val low: Color,
    val lowContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val subtleBorder: Color
)

private val LightOpsColors = OpsSemanticColors(
    pending = Amber600,
    pendingContainer = Amber100,
    inProgress = Cobalt600,
    inProgressContainer = Cobalt100,
    inReview = Violet600,
    inReviewContainer = Violet100,
    completed = Emerald600,
    completedContainer = Emerald100,
    blocked = Crimson600,
    blockedContainer = Crimson100,
    critical = Crimson600,
    criticalContainer = Crimson100,
    high = Amber600,
    highContainer = Amber100,
    medium = Sky600,
    mediumContainer = Sky100,
    low = Slate600,
    lowContainer = Slate200,
    heroStart = Slate900,
    heroEnd = Cobalt900,
    subtleBorder = Slate200
)

private val DarkOpsColors = OpsSemanticColors(
    pending = Amber400,
    pendingContainer = Amber900,
    inProgress = Sky400,
    inProgressContainer = Sky900,
    inReview = Violet400,
    inReviewContainer = Violet900,
    completed = Emerald400,
    completedContainer = Emerald900,
    blocked = Crimson400,
    blockedContainer = Crimson900,
    critical = Crimson400,
    criticalContainer = Crimson900,
    high = Amber400,
    highContainer = Amber900,
    medium = Sky400,
    mediumContainer = Sky900,
    low = Slate400,
    lowContainer = Slate800,
    heroStart = Slate950,
    heroEnd = Slate800,
    subtleBorder = Slate700
)

val LocalOpsColors = staticCompositionLocalOf { LightOpsColors }

private val LightColorScheme = lightColorScheme(
    primary = Cobalt600,
    onPrimary = Color.White,
    primaryContainer = Cobalt100,
    onPrimaryContainer = Cobalt900,
    secondary = Amber600,
    onSecondary = Color.White,
    secondaryContainer = Amber100,
    onSecondaryContainer = Amber900,
    tertiary = Sky600,
    onTertiary = Color.White,
    tertiaryContainer = Sky100,
    onTertiaryContainer = Sky900,
    background = Slate50,
    onBackground = Slate900,
    surface = Color.White,
    onSurface = Slate900,
    surfaceVariant = Slate100,
    onSurfaceVariant = Slate600,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Slate50,
    surfaceContainer = Slate100,
    surfaceContainerHigh = Slate200,
    outline = Slate400,
    outlineVariant = Slate200,
    error = Crimson600,
    onError = Color.White,
    errorContainer = Crimson100,
    onErrorContainer = Crimson900
)

private val DarkColorScheme = darkColorScheme(
    primary = Sky400,
    onPrimary = Slate950,
    primaryContainer = Cobalt900,
    onPrimaryContainer = Cobalt100,
    secondary = Amber400,
    onSecondary = Slate950,
    secondaryContainer = Amber900,
    onSecondaryContainer = Amber100,
    tertiary = Emerald400,
    onTertiary = Slate950,
    tertiaryContainer = Emerald900,
    onTertiaryContainer = Emerald100,
    background = Slate950,
    onBackground = Slate50,
    surface = Slate900,
    onSurface = Slate50,
    surfaceVariant = Slate800,
    onSurfaceVariant = Slate400,
    surfaceContainerLowest = Slate950,
    surfaceContainerLow = Slate900,
    surfaceContainer = Slate800,
    surfaceContainerHigh = Slate700,
    outline = Slate500,
    outlineVariant = Slate700,
    error = Crimson400,
    onError = Slate950,
    errorContainer = Crimson900,
    onErrorContainer = Crimson100
)

val OpsShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun TallerOpsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkOpsColors else LightOpsColors

    CompositionLocalProvider(LocalOpsColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = OpsShapes,
            content = content
        )
    }
}
