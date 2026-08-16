package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val NoteFlowColorScheme = darkColorScheme(
    primary = TealAccent,
    onPrimary = DeepIndigoBgDarker,
    primaryContainer = DeepIndigoSurfaceVariant,
    onPrimaryContainer = TealAccent,
    secondary = IndigoAccent,
    onSecondary = TextPrimary,
    secondaryContainer = DeepIndigoSurfaceVariant,
    onSecondaryContainer = IndigoAccentLight,
    tertiary = IndigoPurpleAccent,
    onTertiary = TextPrimary,
    background = DeepIndigoBg,
    onBackground = TextPrimary,
    surface = DeepIndigoSurface,
    onSurface = TextPrimary,
    surfaceVariant = DeepIndigoSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = DeepIndigoCard,
    surfaceContainerHigh = DeepIndigoCardHover,
    outline = CardBorder,
    outlineVariant = CardBorderHighlight,
    error = ErrorRed,
    onError = TextPrimary
)

val NoteFlowShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp), // 16dp rounded corners on cards
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun NoteFlowAITheme(
    content: @Composable () -> Unit
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = DeepIndigoBg.toArgb()
                window.navigationBarColor = DeepIndigoBgDarker.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = NoteFlowColorScheme,
        typography = Typography,
        shapes = NoteFlowShapes,
        content = content
    )
}
