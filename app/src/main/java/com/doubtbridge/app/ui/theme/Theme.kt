package com.doubtbridge.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.doubtbridge.app.R

/**
 * DoubtBridge dark scheme - the default look of the app.
 */
private val DoubtBridgeDarkColorScheme = darkColorScheme(
    primary = OrangePrimary,
    onPrimary = Color.White,
    primaryContainer = OrangeContainer,
    onPrimaryContainer = OrangeOnContainer,

    secondary = OrangePrimaryLight,
    onSecondary = Color(0xFF2A1405),
    secondaryContainer = Color(0xFF3A2A1B),
    onSecondaryContainer = Color(0xFFFFDCC8),

    tertiary = StatusInfo,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF16305A),
    onTertiaryContainer = Color(0xFFD5E3FF),

    background = DarkBackground,
    onBackground = DarkTextPrimary,

    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceTint = OrangePrimary,

    surfaceDim = DarkSurfaceDim,
    surfaceBright = DarkSurfaceBright,
    surfaceContainerLowest = DarkSurfaceContainerLowest,
    surfaceContainerLow = DarkSurfaceContainerLow,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceContainerHigh,
    surfaceContainerHighest = DarkSurfaceContainerHighest,

    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,

    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,

    inverseSurface = DarkTextPrimary,
    inverseOnSurface = Color(0xFF1E1F26),
    inversePrimary = OrangePrimaryVariant,

    scrim = Color(0xFF000000)
)

/**
 * DoubtBridge light scheme, used when the user turns the dark theme off in Settings.
 */
private val DoubtBridgeLightColorScheme = lightColorScheme(
    primary = OrangePrimary,
    onPrimary = Color.White,
    primaryContainer = OrangeOnContainer,
    onPrimaryContainer = Color(0xFF39190A),

    secondary = OrangePrimaryVariant,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDCC8),
    onSecondaryContainer = Color(0xFF2A1405),

    tertiary = StatusInfo,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD5E3FF),
    onTertiaryContainer = Color(0xFF001B3F),

    background = LightBackground,
    onBackground = LightTextPrimary,

    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    surfaceTint = OrangePrimary,

    surfaceDim = LightSurfaceContainer,
    surfaceBright = LightSurfaceContainerLowest,
    surfaceContainerLowest = LightSurfaceContainerLowest,
    surfaceContainerLow = LightSurfaceContainerLow,
    surfaceContainer = LightSurfaceContainer,
    surfaceContainerHigh = LightSurfaceContainerHigh,
    surfaceContainerHighest = LightSurfaceContainerHighest,

    outline = LightOutline,
    outlineVariant = LightOutlineVariant,

    error = ErrorRedDark,
    onError = Color.White,
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),

    inverseSurface = LightTextPrimary,
    inverseOnSurface = Color(0xFFF5F5F7),
    inversePrimary = OrangePrimaryLight,

    scrim = Color(0xFF000000)
)

/**
 * Root theme of the app.
 *
 * Dark mode is the default (LPU Live style). The Settings screen persists a flag that is
 * later passed in as [darkTheme].
 */
@Composable
fun DoubtBridgeTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DoubtBridgeDarkColorScheme else DoubtBridgeLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            val controller = WindowCompat.getInsetsController(window, view)
            // Keep the system bars readable for the current scheme.
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DoubtBridgeTypography,
        shapes = DoubtBridgeShapes,
        content = content
    )
}

/** Kept as an alias so the generated template previews/other code keep compiling. */
@Composable
fun DoubtBridgeFacultyLinkApplicationTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) = DoubtBridgeTheme(darkTheme = darkTheme, content = content)

/**
 * Global app canvas: a very subtle gradient replacing a flat background colour.
 *
 * Dark  -> #14151A into a barely-there warm orange-charcoal and back to near-black.
 * Light -> soft creamy white into light grey.
 *
 * Wrap the root content with this (see MainActivity). Individual screens that need their own
 * solid surface can still set one; Dashboard and Login stay transparent so this canvas shows.
 */
@Composable
fun DoubtBridgeAppBackground(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val gradient = if (darkTheme) {
        listOf(
            Color(0xFF14151A),
            Color(0xFF1C1716),   // deep black + a whisper of orange
            Color(0xFF101116)
        )
    } else {
        listOf(
            Color(0xFFFFFDF9),   // creamy white
            Color(0xFFF7F4F0),
            Color(0xFFF1F2F6)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.linearGradient(gradient))
    ) {
        content()
    }
}

/**
 * Large, centred, low-opacity brand mark that sits *behind* Dashboard and Login content.
 * Uses the launcher foreground so the watermark is the real DoubtBridge logo.
 */
@Composable
fun DoubtBridgeWatermark(modifier: Modifier = Modifier) {
    Icon(
        painter = painterResource(id = R.drawable.ic_launcher_foreground),
        contentDescription = null,
        tint = OrangePrimary.copy(alpha = 0.07f),
        modifier = modifier.size(300.dp)
    )
}
