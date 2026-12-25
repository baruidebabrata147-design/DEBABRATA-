package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val MehfilColorScheme = darkColorScheme(
    primary = MarigoldGold,
    onPrimary = Color(0xFF231604),
    primaryContainer = MarigoldDeep,
    onPrimaryContainer = MarigoldSoft,
    secondary = GulabRose,
    onSecondary = Color(0xFF2B0913),
    secondaryContainer = GulabDeep,
    onSecondaryContainer = GulabSoft,
    tertiary = MonsoonTeal,
    onTertiary = Color(0xFF062523),
    tertiaryContainer = MonsoonDeep,
    onTertiaryContainer = Color(0xFFC3F4EF),
    background = MidnightPlum,
    onBackground = WarmIvory,
    surface = VelvetPlum,
    onSurface = WarmIvory,
    surfaceVariant = RoyalPlum,
    onSurfaceVariant = MutedSand,
    surfaceContainerLowest = Color(0xFF0D0813),
    surfaceContainerLow = VelvetPlum,
    surfaceContainer = RoyalPlum,
    surfaceContainerHigh = DuskPlum,
    surfaceContainerHighest = Color(0xFF3A2850),
    outline = BorderPlum,
    outlineVariant = Color(0xFF2D203C),
    error = ErrorCrimson,
    onError = Color(0xFF2B060B)
)

private val MehfilShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun MehfilTheme(content: @Composable () -> Unit) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = false
                    isAppearanceLightNavigationBars = false
                }
            }
        }
    }

    MaterialTheme(
        colorScheme = MehfilColorScheme,
        typography = AppTypography,
        shapes = MehfilShapes,
        content = content
    )
}
