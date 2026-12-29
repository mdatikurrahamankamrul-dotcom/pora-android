package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val PoraDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimaryDarkTheme,
    onPrimary = OnEmeraldDarkTheme,
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = OnEmeraldContainerDark,
    secondary = SoftGoldDarkTheme,
    onSecondary = Color(0xFF3A2B00),
    secondaryContainer = Color(0xFF4A3804),
    onSecondaryContainer = Color(0xFFFFE08D),
    tertiary = Color(0xFF8BB8FF),
    onTertiary = Color(0xFF002F65),
    tertiaryContainer = Color(0xFF0E3C73),
    onTertiaryContainer = Color(0xFFD6E3FF),
    background = DarkEmeraldBackground,
    onBackground = TextPrimaryDark,
    surface = DarkCharcoalSurface,
    onSurface = TextPrimaryDark,
    surfaceVariant = DarkElevatedSurface,
    onSurfaceVariant = TextSecondaryDark,
    outline = OutlineDark,
    error = Color(0xFFFFB4AB),
)

private val PoraLightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = PureWhiteSurface,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = OnEmeraldContainer,
    secondary = SoftGold,
    onSecondary = TextPrimaryLight,
    secondaryContainer = SoftGoldContainer,
    onSecondaryContainer = OnSoftGoldContainer,
    tertiary = MadrasaSapphire,
    onTertiary = PureWhiteSurface,
    tertiaryContainer = MadrasaContainer,
    onTertiaryContainer = Color(0xFF082E5C),
    background = LightIvoryBackground,
    onBackground = TextPrimaryLight,
    surface = PureWhiteSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = SoftSurfaceVariant,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight,
    error = SemanticError,
)

val PoraShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun PoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) PoraDarkColorScheme else PoraLightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PoraShapes,
        content = content,
    )
}
