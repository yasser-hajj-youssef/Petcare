
package com.example.petcare.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext


// ==========================================
// LIGHT THEME
// ==========================================

private val LightColorScheme = lightColorScheme(

    primary = PrimaryTeal,
    onPrimary = Color.White,

    primaryContainer = PrimaryTealSoft,
    onPrimaryContainer = PrimaryTealDark,

    secondary = AccentCoral,
    onSecondary = OnCoral,

    secondaryContainer = AccentCoralSoft,
    onSecondaryContainer = OnCoral,

    tertiary = WarningAmber,
    onTertiary = Color(0xFF503800),

    tertiaryContainer = WarningBackground,
    onTertiaryContainer = Color(0xFF503800),

    background = BackgroundLight,
    onBackground = TextPrimary,

    surface = SurfaceLight,
    onSurface = TextPrimary,

    surfaceVariant = Color(0xFFEAF0EB),
    onSurfaceVariant = TextSecondary,

    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFF1F5F1),
    surfaceContainer = Color(0xFFEAF0EB),
    surfaceContainerHigh = Color(0xFFE3EBE5),
    surfaceContainerHighest = Color(0xFFDBE6DF),

    outline = Color(0xFF82958B),
    outlineVariant = BorderLight,

    error = DangerRed,
    onError = Color.White,

    errorContainer = DangerBackground,
    onErrorContainer = Color(0xFF801F25),

    inverseSurface = DarkSurface,
    inverseOnSurface = DarkTextPrimary,
    inversePrimary = DarkPrimary,

    surfaceTint = PrimaryTeal
)


// ==========================================
// DARK THEME
// ==========================================

private val DarkColorScheme = darkColorScheme(

    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,

    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = Color(0xFFD2F5E8),

    secondary = DarkAccent,
    onSecondary = Color(0xFF492015),

    secondaryContainer = Color(0xFF563329),
    onSecondaryContainer = Color(0xFFFFDCD0),

    tertiary = DarkWarning,
    onTertiary = Color(0xFF503800),

    tertiaryContainer = Color(0xFF4B3C20),
    onTertiaryContainer = Color(0xFFFFE6AD),

    background = DarkBackground,
    onBackground = DarkTextPrimary,

    surface = DarkSurface,
    onSurface = DarkTextPrimary,

    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,

    surfaceContainerLowest = Color(0xFF0C1513),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceElevated,
    surfaceContainerHigh = Color(0xFF2B4038),
    surfaceContainerHighest = Color(0xFF344B43),

    outline = Color(0xFF8DA69B),
    outlineVariant = DarkBorder,

    error = DarkDanger,
    onError = Color(0xFF60191E),

    errorContainer = Color(0xFF51292D),
    onErrorContainer = Color(0xFFFFDADB),

    inverseSurface = Color(0xFFE5F0EB),
    inverseOnSurface = DarkBackground,
    inversePrimary = PrimaryTeal,

    surfaceTint = DarkPrimary
)


// ==========================================
// MAIN APPLICATION THEME
// ==========================================

@Composable
fun PetCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {

    val colorScheme = when {

        dynamicColor &&
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {

            val context = LocalContext.current

            if (darkTheme) {
                dynamicDarkColorScheme(context)
            } else {
                dynamicLightColorScheme(context)
            }
        }

        darkTheme -> DarkColorScheme

        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = PetCareShapes,
        content = content
    )
}
