package com.example.githubwidget.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat

/**
 * Extra colors Material doesn't have slots for. Read them with
 * `AppTheme.colors.success` etc.
 */
data class ExtraColors(
    /** Screen background behind cards. */
    val canvas: Color,
    /** Card / machined surface. */
    val card: Color,
    /** Slightly raised element inside a card (tracks, chips, tiles). */
    val raised: Color,
    val hairline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    /** The 5 GitHub green levels for decorative graphs in the app UI. */
    val graph: List<Color>,
    val isDark: Boolean,
)

private val LightExtra = ExtraColors(
    canvas = Color(0xFFF4F3EE),
    card = Color(0xFFFFFFFF),
    raised = Color(0xFFEAE8E0),
    hairline = Color(0xFFD2CFC5),
    textPrimary = Color(0xFF111112),
    textSecondary = Color(0xFF55544E),
    textTertiary = Color(0xFF77756D),
    success = Color(0xFF1A7F37),
    warning = Color(0xFF9A6700),
    danger = Color(0xFFCF222E),
    graph = listOf(Color(0xFFE8E6DE), Color(0xFF9BE9A8), Color(0xFF40C463), Color(0xFF30A14E), Color(0xFF216E39)),
    isDark = false,
)

// V2 Machined Hardware dark palette
private val DarkExtra = ExtraColors(
    canvas = Color(0xFF0A0A0C),
    card = Color(0xFF121216),
    raised = Color(0xFF1B1B20),
    hairline = Color(0xFF242429),
    textPrimary = Color(0xFFFAFAFA),
    textSecondary = Color(0xFF8B8B94),
    textTertiary = Color(0xFF5C5C66),
    success = Color(0xFF39D353),
    warning = Color(0xFFD29922),
    danger = Color(0xFFF85149),
    graph = listOf(Color(0xFF161B22), Color(0xFF0E4429), Color(0xFF006D32), Color(0xFF26A641), Color(0xFF39D353)),
    isDark = true,
)

private fun scheme(x: ExtraColors): ColorScheme {
    val base = if (x.isDark) darkColorScheme() else lightColorScheme()
    val primary = if (x.isDark) Color(0xFF39D353) else Color(0xFF1A7F37)
    val onPrimary = if (x.isDark) Color(0xFF051208) else Color.White
    return base.copy(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primary.copy(alpha = if (x.isDark) 0.16f else 0.14f),
        onPrimaryContainer = if (x.isDark) Color(0xFF7EE787) else x.textPrimary,
        secondary = primary,
        onSecondary = onPrimary,
        secondaryContainer = x.raised,
        onSecondaryContainer = x.textPrimary,
        background = x.canvas,
        onBackground = x.textPrimary,
        surface = x.card,
        onSurface = x.textPrimary,
        surfaceVariant = x.raised,
        onSurfaceVariant = x.textSecondary,
        surfaceContainerLowest = x.card,
        surfaceContainerLow = x.card,
        surfaceContainer = x.card,
        surfaceContainerHigh = x.card,
        surfaceContainerHighest = x.raised,
        outline = x.hairline,
        outlineVariant = x.hairline,
        error = x.danger,
        inverseSurface = x.textPrimary,
        inverseOnSurface = x.card,
    )
}

private val sans = FontFamily.SansSerif
private val mono = FontFamily.Monospace

private val AppTypography = Typography(
    displaySmall = TextStyle(fontFamily = sans, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 36.sp, letterSpacing = (-0.9).sp),
    headlineMedium = TextStyle(fontFamily = sans, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 30.sp, letterSpacing = (-0.7).sp),
    headlineSmall = TextStyle(fontFamily = sans, fontWeight = FontWeight.SemiBold, fontSize = 20.sp, lineHeight = 25.sp, letterSpacing = (-0.4).sp),
    titleLarge = TextStyle(fontFamily = sans, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, lineHeight = 23.sp, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontFamily = sans, fontWeight = FontWeight.SemiBold, fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.1).sp),
    titleSmall = TextStyle(fontFamily = sans, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 18.sp),
    bodyLarge = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontFamily = sans, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    labelLarge = TextStyle(fontFamily = mono, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 18.sp, letterSpacing = 0.5.sp),
    labelMedium = TextStyle(fontFamily = mono, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 15.sp, letterSpacing = 0.4.sp),
    labelSmall = TextStyle(fontFamily = mono, fontWeight = FontWeight.Medium, fontSize = 10.sp, lineHeight = 13.sp, letterSpacing = 1.1.sp),
)

// Crisp machined hardware radii — zero bubbly 24dp/28dp corners
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(3.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(4.dp),
    extraLarge = RoundedCornerShape(6.dp),
)

val LocalExtraColors = staticCompositionLocalOf { DarkExtra }

object AppTheme {
    val colors: ExtraColors @Composable get() = LocalExtraColors.current
}

@Composable
fun GhTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val extra = if (dark) DarkExtra else LightExtra
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }
    androidx.compose.runtime.CompositionLocalProvider(LocalExtraColors provides extra) {
        MaterialTheme(colorScheme = scheme(extra), typography = AppTypography, shapes = AppShapes, content = content)
    }
}
