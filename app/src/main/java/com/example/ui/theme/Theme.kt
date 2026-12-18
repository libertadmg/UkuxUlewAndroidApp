package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.data.local.ThemeMode

@Immutable
data class UkuxExtendedColors(
    val background: Color,
    val surface: Color,
    val border: Color,
    val sandBlock: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val accent: Color,
    val onAccent: Color,
    val cautionBg: Color,
    val cautionText: Color,
    val isDark: Boolean
)

val LocalUkuxColors = staticCompositionLocalOf {
    UkuxExtendedColors(
        background = EditorialBackground,
        surface = EditorialSurface,
        border = EditorialBorder,
        sandBlock = EditorialSandBlock,
        textPrimary = EditorialTextPrimary,
        textSecondary = EditorialTextSecondary,
        accent = EditorialAccent,
        onAccent = EditorialOnAccent,
        cautionBg = CautionEditorialBg,
        cautionText = CautionEditorialText,
        isDark = false
    )
}

private val EditorialColorScheme = lightColorScheme(
    primary = EditorialAccent,
    onPrimary = EditorialOnAccent,
    primaryContainer = EditorialSandBlock,
    onPrimaryContainer = EditorialTextPrimary,
    secondary = EditorialTextSecondary,
    onSecondary = EditorialSurface,
    secondaryContainer = EditorialSandBlock,
    onSecondaryContainer = EditorialTextPrimary,
    background = EditorialBackground,
    onBackground = EditorialTextPrimary,
    surface = EditorialSurface,
    onSurface = EditorialTextPrimary,
    surfaceVariant = EditorialSandBlock,
    onSurfaceVariant = EditorialTextSecondary,
    outline = EditorialBorder,
    outlineVariant = EditorialBorder
)

private val PureLightColorScheme = lightColorScheme(
    primary = LightAccent,
    onPrimary = LightOnAccent,
    primaryContainer = LightSandBlock,
    onPrimaryContainer = LightTextPrimary,
    secondary = LightTextSecondary,
    onSecondary = LightSurface,
    secondaryContainer = LightSandBlock,
    onSecondaryContainer = LightTextPrimary,
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSandBlock,
    onSurfaceVariant = LightTextSecondary,
    outline = LightBorder,
    outlineVariant = LightBorder
)

private val UkuxDarkColorScheme = darkColorScheme(
    primary = DarkAccent,
    onPrimary = DarkOnAccent,
    primaryContainer = DarkSandBlock,
    onPrimaryContainer = DarkTextPrimary,
    secondary = DarkTextSecondary,
    onSecondary = DarkSurface,
    secondaryContainer = DarkSandBlock,
    onSecondaryContainer = DarkTextPrimary,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSandBlock,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = DarkBorder
)

val UkuxShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

object UkuxThemeTokens {
    val colors: UkuxExtendedColors
        @Composable
        get() = LocalUkuxColors.current
}

@Composable
fun UkuxUlewTheme(
    themeMode: ThemeMode = ThemeMode.EDITORIAL,
    content: @Composable () -> Unit
) {
    val (colorScheme, extended) = when (themeMode) {
        ThemeMode.EDITORIAL -> EditorialColorScheme to UkuxExtendedColors(
            background = EditorialBackground,
            surface = EditorialSurface,
            border = EditorialBorder,
            sandBlock = EditorialSandBlock,
            textPrimary = EditorialTextPrimary,
            textSecondary = EditorialTextSecondary,
            accent = EditorialAccent,
            onAccent = EditorialOnAccent,
            cautionBg = CautionEditorialBg,
            cautionText = CautionEditorialText,
            isDark = false
        )
        ThemeMode.LIGHT -> PureLightColorScheme to UkuxExtendedColors(
            background = LightBackground,
            surface = LightSurface,
            border = LightBorder,
            sandBlock = LightSandBlock,
            textPrimary = LightTextPrimary,
            textSecondary = LightTextSecondary,
            accent = LightAccent,
            onAccent = LightOnAccent,
            cautionBg = CautionEditorialBg,
            cautionText = CautionEditorialText,
            isDark = false
        )
        ThemeMode.DARK -> UkuxDarkColorScheme to UkuxExtendedColors(
            background = DarkBackground,
            surface = DarkSurface,
            border = DarkBorder,
            sandBlock = DarkSandBlock,
            textPrimary = DarkTextPrimary,
            textSecondary = DarkTextSecondary,
            accent = DarkAccent,
            onAccent = DarkOnAccent,
            cautionBg = CautionDarkBg,
            cautionText = CautionDarkText,
            isDark = true
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !extended.isDark
                controller.isAppearanceLightNavigationBars = !extended.isDark
            }
        }
    }

    CompositionLocalProvider(LocalUkuxColors provides extended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = UkuxTypography,
            shapes = UkuxShapes,
            content = content
        )
    }
}
