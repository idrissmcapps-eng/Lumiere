package com.example.ui.theme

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
data class GlassPalette(
    val isDarkGlass: Boolean,
    val surface: Color,
    val surfaceStrong: Color,
    val widgetSurface: Color,
    val dockSurface: Color,
    val border: Color,
    val subtleBorder: Color,
    val onGlass: Color,
    val onGlassMuted: Color,
    val chipFill: Color,
    val activeChipFill: Color,
    val activeChipContent: Color,
    val overlayScrim: Color,
    val iconFolderFill: Color,
    val accent: Color,
    val statusBarContent: Color,
    val homeLabelColor: Color,
)

private val LightGlassPalette = GlassPalette(
    isDarkGlass = false,
    surface = LightGlassSurface,
    surfaceStrong = LightGlassSurfaceStrong,
    widgetSurface = LightWidgetSurface,
    dockSurface = LightGlassDock,
    border = LightGlassBorder,
    subtleBorder = LightGlassSubtleBorder,
    onGlass = LightOnGlass,
    onGlassMuted = LightOnGlassMuted,
    chipFill = Color(0x280D1528),
    activeChipFill = AzureBlue,
    activeChipContent = Color.White,
    overlayScrim = ScrimLight,
    iconFolderFill = Color(0x52FFFFFF),
    accent = AzureBlue,
    statusBarContent = Color.White,
    homeLabelColor = Color.White,
)

private val DarkGlassPalette = GlassPalette(
    isDarkGlass = true,
    surface = DarkGlassSurface,
    surfaceStrong = DarkGlassSurfaceStrong,
    widgetSurface = DarkWidgetSurface,
    dockSurface = DarkGlassDock,
    border = DarkGlassBorder,
    subtleBorder = DarkGlassSubtleBorder,
    onGlass = DarkOnGlass,
    onGlassMuted = DarkOnGlassMuted,
    chipFill = Color(0x28FFFFFF),
    activeChipFill = AzureBlue,
    activeChipContent = Color.White,
    overlayScrim = ScrimDark,
    iconFolderFill = Color(0x42111828),
    accent = AzureBlue,
    statusBarContent = Color.White,
    homeLabelColor = Color.White,
)

val LocalGlassPalette = staticCompositionLocalOf { DarkGlassPalette }

private val LumiereDarkColorScheme = darkColorScheme(
    primary = AzureBlue,
    onPrimary = Color.White,
    secondary = SkyCyan,
    onSecondary = Color(0xFF002033),
    tertiary = IndigoTint,
    background = Color(0xFF090E1A),
    onBackground = DarkOnGlass,
    surface = Color(0xFF121826),
    onSurface = DarkOnGlass,
    surfaceVariant = Color(0xFF1C2538),
    onSurfaceVariant = DarkOnGlassMuted,
    error = CoralTint,
)

private val LumiereLightColorScheme = lightColorScheme(
    primary = AzureBlueDeep,
    onPrimary = Color.White,
    secondary = SkyCyan,
    onSecondary = Color(0xFF002033),
    tertiary = IndigoTint,
    background = Color(0xFFF0F4FA),
    onBackground = LightOnGlass,
    surface = Color(0xFFFFFFFF),
    onSurface = LightOnGlass,
    surfaceVariant = Color(0xFFE5ECF6),
    onSurfaceVariant = LightOnGlassMuted,
    error = CoralTint,
)

private val LumiereShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp),
)

@Composable
fun LumiereTheme(
    darkGlass: Boolean,
    content: @Composable () -> Unit,
) {
    val palette = if (darkGlass) DarkGlassPalette else LightGlassPalette
    val colorScheme = if (darkGlass) LumiereDarkColorScheme else LumiereLightColorScheme
    CompositionLocalProvider(LocalGlassPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LumiereTypography,
            shapes = LumiereShapes,
            content = content,
        )
    }
}
