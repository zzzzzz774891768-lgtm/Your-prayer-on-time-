package com.alrashidi.salatak.ui.theme

import android.app.Activity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.alrashidi.salatak.model.AppThemeMode
import com.alrashidi.salatak.model.FontScaleOption

// Warm Parchment / Yellowish Mushaf Palette (Default)
val ParchmentBg = Color(0xFFFBF4DF)
val ParchmentSurface = Color(0xFFFFFDF5)
val ParchmentSurfaceAlt = Color(0xFFF5EACA)
val ParchmentOutline = Color(0xFFDFC98E)
val EmeraldPrimary = Color(0xFF1E4D3B)
val EmeraldSoft = Color(0xFF2D6A4F)
val GoldAccent = Color(0xFFC59624)
val InkDark = Color(0xFF262016)
val InkMuted = Color(0xFF6B5D45)

// Pure Light Palette
val PureLightBg = Color(0xFFF7F8F5)
val PureLightSurface = Color(0xFFFFFFFF)
val PureLightOutline = Color(0xFFD6E0D9)

// Warm Dark Night Palette
val NightBg = Color(0xFF141815)
val NightSurface = Color(0xFF1E2420)
val NightSurfaceAlt = Color(0xFF262E28)
val NightOutline = Color(0xFF39463D)
val NightText = Color(0xFFF5EEDA)
val NightMuted = Color(0xFFBEB49A)
val NightEmerald = Color(0xFF6AB291)
val NightGold = Color(0xFFE0B84C)

private val ParchmentScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color(0xFFFFFDF5),
    primaryContainer = Color(0xFFDCEBE2),
    onPrimaryContainer = Color(0xFF0E2B1F),
    secondary = GoldAccent,
    onSecondary = Color(0xFF262016),
    secondaryContainer = Color(0xFFF3E4B8),
    onSecondaryContainer = Color(0xFF3B2E0D),
    background = ParchmentBg,
    onBackground = InkDark,
    surface = ParchmentSurface,
    onSurface = InkDark,
    surfaceVariant = ParchmentSurfaceAlt,
    onSurfaceVariant = InkMuted,
    outline = ParchmentOutline,
    error = Color(0xFF9B2C2C)
)

private val PureLightScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9EDE3),
    onPrimaryContainer = Color(0xFF0D2B20),
    secondary = GoldAccent,
    onSecondary = Color(0xFF262016),
    secondaryContainer = Color(0xFFF3E7C4),
    onSecondaryContainer = Color(0xFF3E300C),
    background = PureLightBg,
    onBackground = Color(0xFF1A1F1C),
    surface = PureLightSurface,
    onSurface = Color(0xFF1A1F1C),
    surfaceVariant = Color(0xFFEDF2EE),
    onSurfaceVariant = Color(0xFF56635B),
    outline = PureLightOutline,
    error = Color(0xFF9B2C2C)
)

private val NightWarmScheme = darkColorScheme(
    primary = NightEmerald,
    onPrimary = Color(0xFF0B1F16),
    primaryContainer = Color(0xFF1D3B2E),
    onPrimaryContainer = Color(0xFFD6EFE2),
    secondary = NightGold,
    onSecondary = Color(0xFF2A2105),
    secondaryContainer = Color(0xFF3D3214),
    onSecondaryContainer = Color(0xFFF7E2A6),
    background = NightBg,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightSurfaceAlt,
    onSurfaceVariant = NightMuted,
    outline = NightOutline,
    error = Color(0xFFE07A7A)
)

private fun buildTypography(scale: Float): Typography = Typography(
    displaySmall = TextStyle(fontSize = (28 * scale).sp, fontWeight = FontWeight.Bold, lineHeight = (36 * scale).sp),
    headlineMedium = TextStyle(fontSize = (22 * scale).sp, fontWeight = FontWeight.Bold, lineHeight = (30 * scale).sp),
    titleLarge = TextStyle(fontSize = (18 * scale).sp, fontWeight = FontWeight.Bold, lineHeight = (26 * scale).sp),
    titleMedium = TextStyle(fontSize = (15 * scale).sp, fontWeight = FontWeight.SemiBold, lineHeight = (22 * scale).sp),
    bodyLarge = TextStyle(fontSize = (15 * scale).sp, fontWeight = FontWeight.Normal, lineHeight = (24 * scale).sp),
    bodyMedium = TextStyle(fontSize = (13 * scale).sp, fontWeight = FontWeight.Normal, lineHeight = (20 * scale).sp),
    labelLarge = TextStyle(fontSize = (13 * scale).sp, fontWeight = FontWeight.SemiBold, lineHeight = (18 * scale).sp),
    labelMedium = TextStyle(fontSize = (11 * scale).sp, fontWeight = FontWeight.Medium, lineHeight = (16 * scale).sp)
)

@Composable
fun SalatakTheme(
    themeMode: AppThemeMode = AppThemeMode.PARCHMENT,
    fontScale: FontScaleOption = FontScaleOption.NORMAL,
    content: @Composable () -> Unit
) {
    val colors = when (themeMode) {
        AppThemeMode.PARCHMENT -> ParchmentScheme
        AppThemeMode.LIGHT -> PureLightScheme
        AppThemeMode.DARK_WARM -> NightWarmScheme
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            window.statusBarColor = colors.background.toArgb()
            window.navigationBarColor = colors.surface.toArgb()
            val isLightBars = themeMode != AppThemeMode.DARK_WARM
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = isLightBars
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = isLightBars
        }
    }

    MaterialTheme(
        colorScheme = colors,
        typography = buildTypography(fontScale.scale),
        content = content
    )
}

@Composable
fun ParchmentPatternBackground(
    showPattern: Boolean,
    content: @Composable () -> Unit
) {
    val bg = MaterialTheme.colorScheme.background
    val patternColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bg)
    ) {
        if (showPattern) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val step = 120f
                val r = 24f
                var y = step / 2f
                while (y < size.height + step) {
                    var x = step / 2f
                    while (x < size.width + step) {
                        val diamond = Path().apply {
                            moveTo(x, y - r)
                            lineTo(x + r, y)
                            lineTo(x, y + r)
                            lineTo(x - r, y)
                            close()
                        }
                        drawPath(diamond, color = patternColor, style = Stroke(width = 1.5f))
                        drawCircle(color = patternColor, radius = 3f, center = Offset(x, y))
                        x += step
                    }
                    y += step
                }
            }
        }
        content()
    }
}
