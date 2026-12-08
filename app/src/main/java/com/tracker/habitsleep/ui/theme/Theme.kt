package com.tracker.habitsleep.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.tracker.habitsleep.data.AppThemeMode
import com.tracker.habitsleep.data.BackgroundType
import com.tracker.habitsleep.data.CustomizationState

private val BaseDarkColorScheme = darkColorScheme(
    primary = PrimaryIndigoLight,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF312E81),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = AccentTealLight,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF134E4A),
    onSecondaryContainer = Color(0xFFCCFBF1),
    background = DarkDeepBackground,
    surface = DarkSurface,
    surfaceVariant = DarkCardBg,
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF94A3B8),
    outline = DarkCardBorder,
    outlineVariant = Color(0xFF333B56)
)

private val BaseLightColorScheme = lightColorScheme(
    primary = PrimaryIndigo,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEEF2FF),
    onPrimaryContainer = Color(0xFF312E81),
    secondary = AccentTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0FDFA),
    onSecondaryContainer = Color(0xFF134E4A),
    background = SurfaceLight,
    surface = Color.White,
    surfaceVariant = Color(0xFFF1F5F9),
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF0F172A),
    onSurfaceVariant = Color(0xFF64748B),
    outline = BorderLight,
    outlineVariant = Color(0xFFCBD5E1)
)

@Composable
fun HabitSleepTrackerTheme(
    customizationState: CustomizationState = CustomizationState(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val systemInDark = isSystemInDarkTheme()
    val isDark = when (customizationState.themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemInDark
    }

    val hasCustomBg = customizationState.backgroundType != BackgroundType.NONE

    val baseScheme: ColorScheme = when {
        customizationState.useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> {
            val accent = Color(customizationState.customAccentColor)
            if (isDark) {
                BaseDarkColorScheme.copy(
                    primary = accent,
                    primaryContainer = accent.copy(alpha = 0.25f),
                    onPrimaryContainer = Color.White
                )
            } else {
                BaseLightColorScheme.copy(
                    primary = accent,
                    primaryContainer = accent.copy(alpha = 0.15f),
                    onPrimaryContainer = accent
                )
            }
        }
    }

    // When a wallpaper / gradient background is active, make background transparent and surfaces translucent
    val colorScheme = if (hasCustomBg) {
        if (isDark) {
            baseScheme.copy(
                background = Color.Transparent,
                surface = DarkSurface.copy(alpha = 0.82f),
                surfaceVariant = DarkCardBg.copy(alpha = 0.85f)
            )
        } else {
            baseScheme.copy(
                background = Color.Transparent,
                surface = Color.White.copy(alpha = 0.88f),
                surfaceVariant = Color(0xFFF1F5F9).copy(alpha = 0.90f)
            )
        }
    } else {
        baseScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !isDark
                controller.isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
