package com.bousaid.os.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import com.bousaid.os.core.locale.AppLanguage

private val LightColors = lightColorScheme(
    primary = BousaidEmerald,
    onPrimary = Color.White,
    secondary = BousaidGold,
    onSecondary = Color.White,
    background = LightCanvas,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMuted,
    outline = LightOutline,
    error = AlertCrimson
)

private val DarkColors = darkColorScheme(
    primary = BousaidEmeraldBright,
    onPrimary = DarkCanvas,
    secondary = BousaidGoldSoft,
    onSecondary = DarkCanvas,
    background = DarkCanvas,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkOutline,
    error = AlertCrimson
)

@Composable
fun BousaidTheme(
    darkTheme: Boolean,
    language: AppLanguage,
    content: @Composable () -> Unit
) {
    val direction = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides direction) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = BousaidTypography,
            content = content
        )
    }
}
