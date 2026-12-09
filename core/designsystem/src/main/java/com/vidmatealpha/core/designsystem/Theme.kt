package com.vidmatealpha.core.designsystem

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val AlphaBlue = Color(0xFF2F6FED)
private val AlphaBlueDark = Color(0xFF9DBBFF)
private val AlphaTeal = Color(0xFF006B5F)
private val AlphaTealDark = Color(0xFF53DBC9)
private val AlphaCoral = Color(0xFFB3261E)
private val AlphaCoralDark = Color(0xFFFFB4AB)

private val LightColors = lightColorScheme(
    primary = AlphaBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDCE3FF),
    onPrimaryContainer = Color(0xFF00174A),
    secondary = AlphaTeal,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF9FF2E4),
    onSecondaryContainer = Color(0xFF00201C),
    error = AlphaCoral,
    onError = Color.White,
    background = Color(0xFFFAF8FF),
    onBackground = Color(0xFF1A1B21),
    surface = Color(0xFFFAF8FF),
    onSurface = Color(0xFF1A1B21),
    surfaceVariant = Color(0xFFE2E2EC),
    onSurfaceVariant = Color(0xFF45464F),
)

private val DarkColors = darkColorScheme(
    primary = AlphaBlueDark,
    onPrimary = Color(0xFF002B75),
    primaryContainer = Color(0xFF0B47A1),
    onPrimaryContainer = Color(0xFFDCE3FF),
    secondary = AlphaTealDark,
    onSecondary = Color(0xFF003731),
    secondaryContainer = Color(0xFF005048),
    onSecondaryContainer = Color(0xFF9FF2E4),
    error = AlphaCoralDark,
    onError = Color(0xFF690005),
    background = Color(0xFF12131A),
    onBackground = Color(0xFFE3E1E9),
    surface = Color(0xFF12131A),
    onSurface = Color(0xFFE3E1E9),
    surfaceVariant = Color(0xFF45464F),
    onSurfaceVariant = Color(0xFFC6C6D0),
)

val AlphaTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, lineHeight = 36.sp),
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold, lineHeight = 30.sp),
    titleLarge = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.SemiBold, lineHeight = 26.sp),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, lineHeight = 22.sp),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium),
)

@Composable
fun VidMateAlphaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AlphaTypography,
        content = content,
    )
}
