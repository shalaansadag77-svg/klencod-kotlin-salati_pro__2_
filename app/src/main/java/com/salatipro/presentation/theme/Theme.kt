package com.salatipro.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.salatipro.domain.model.AppColorAccent
import com.salatipro.domain.model.AppLanguage
import com.salatipro.domain.model.AppThemeMode

@Composable
fun SalatiProTheme(
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    accent: AppColorAccent = AppColorAccent.EMERALD,
    language: AppLanguage = AppLanguage.ARABIC,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val primaryColor = Color(accent.primaryHex)
    val deepColor = Color(accent.deepHex)

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = Color(0xFF34D399),
            onPrimary = Color(0xFF04261B),
            primaryContainer = deepColor,
            onPrimaryContainer = Color(0xFFD1FAE5),
            secondary = SkyAccent,
            onSecondary = Color(0xFF062535),
            background = DarkBackground,
            onBackground = DarkOnSurface,
            surface = DarkSurface,
            onSurface = DarkOnSurface,
            surfaceVariant = DarkSurfaceVariant,
            onSurfaceVariant = DarkOnSurfaceVariant,
            outline = DarkOutline
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            onPrimary = Color.White,
            primaryContainer = EmeraldSoftTint,
            onPrimaryContainer = deepColor,
            secondary = SkyAccent,
            onSecondary = Color.White,
            background = LightBackground,
            onBackground = LightOnSurface,
            surface = LightSurface,
            onSurface = LightOnSurface,
            surfaceVariant = LightSurfaceVariant,
            onSurfaceVariant = LightOnSurfaceVariant,
            outline = LightOutline
        )
    }

    val layoutDir = if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SalatiTypography,
            content = content
        )
    }
}
