package org.witaqua.pwn.device.ui.theme

import android.app.Activity
import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import org.witaqua.pwn.device.AccentColor
import org.witaqua.pwn.device.AppThemeMode

/**
 * The colours the liquid-glass surfaces are built from. Kept apart from the
 * Material colour scheme: glass is layered translucency and specular edges,
 * which a tonal palette cannot express, while Material still needs a scheme for
 * the handful of widgets that come with it.
 */
@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val tint: Color,
    val tintDeep: Color,
    val backgroundBase: Color,
    val backgroundBaseAlt: Color,
    val glassFill: Color,
    val glassFillStrong: Color,
    val glassEdgeTop: Color,
    val glassEdgeBottom: Color,
    val hairline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val trackFill: Color,
    val selectedSegment: Color,
    val dialogFill: Color,
    val sheetFill: Color,
    val toggleOff: Color,
    val danger: Color,
    val warning: Color,
    val shadow: Color,
    val iconTile: Color,
    val orbA: Color,
    val orbB: Color,
    val orbC: Color,
)

val LocalGlassPalette = staticCompositionLocalOf {
    glassPaletteFor(tint = Color(0xFF0A84FF), dark = false)
}

private val SteriaTypography = Typography(
    displayLarge = TextStyle(fontSize = 40.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1).sp),
    displaySmall = TextStyle(fontSize = 34.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.6).sp),
    headlineLarge = TextStyle(fontSize = 33.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.7).sp),
    headlineMedium = TextStyle(fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 17.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 17.sp, lineHeight = 23.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 15.sp, lineHeight = 20.sp, fontWeight = FontWeight.Medium),
    labelMedium = TextStyle(fontSize = 13.sp, lineHeight = 17.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.3.sp),
)

private val SteriaShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

private fun accentSeed(context: Context, accentColor: AccentColor): Color = when (accentColor) {
    AccentColor.Dynamic -> Color(context.getColor(android.R.color.system_accent1_500))
    AccentColor.Blue -> Color(0xFF0A84FF)
    AccentColor.Violet -> Color(0xFFBF5AF2)
    AccentColor.Green -> Color(0xFF30D158)
    AccentColor.Orange -> Color(0xFFFF9F0A)
}

private fun glassPaletteFor(tint: Color, dark: Boolean): GlassPalette {
    val tintDeep = lerp(tint, Color.Black, if (dark) 0.24f else 0.16f)
    return if (dark) {
        GlassPalette(
            isDark = true,
            tint = tint,
            tintDeep = tintDeep,
            backgroundBase = Color(0xFF06070C),
            backgroundBaseAlt = Color(0xFF0C1020),
            glassFill = Color.White.copy(alpha = 0.055f),
            glassFillStrong = Color.White.copy(alpha = 0.115f),
            glassEdgeTop = Color.White.copy(alpha = 0.30f),
            glassEdgeBottom = Color.White.copy(alpha = 0.04f),
            hairline = Color.White.copy(alpha = 0.10f),
            textPrimary = Color(0xFFF4F5FA),
            textSecondary = Color(0xFF9BA1AF),
            trackFill = Color.White.copy(alpha = 0.09f),
            selectedSegment = Color.White.copy(alpha = 0.20f),
            dialogFill = Color(0xFF16171F).copy(alpha = 0.98f),
            sheetFill = Color(0xFF111219).copy(alpha = 0.99f),
            toggleOff = Color.White.copy(alpha = 0.22f),
            danger = Color(0xFFFF453A),
            warning = Color(0xFFFFB340),
            shadow = Color.Black,
            iconTile = Color.White.copy(alpha = 0.10f),
            orbA = tint.copy(alpha = 0.80f),
            orbB = Color(0xFFB34B8E).copy(alpha = 0.65f),
            orbC = Color(0xFF1F7FB0).copy(alpha = 0.70f),
        )
    } else {
        GlassPalette(
            isDark = false,
            tint = tint,
            tintDeep = tintDeep,
            backgroundBase = Color(0xFFEEF2FA),
            backgroundBaseAlt = Color(0xFFE2E8F6),
            glassFill = Color.White.copy(alpha = 0.42f),
            glassFillStrong = Color.White.copy(alpha = 0.64f),
            glassEdgeTop = Color.White.copy(alpha = 0.90f),
            glassEdgeBottom = Color.White.copy(alpha = 0.28f),
            hairline = Color(0xFF101018).copy(alpha = 0.08f),
            textPrimary = Color(0xFF0B0B12),
            textSecondary = Color(0xFF5B5B67),
            trackFill = Color(0xFF101018).copy(alpha = 0.07f),
            selectedSegment = Color.White.copy(alpha = 0.92f),
            dialogFill = Color(0xFFF7F8FC).copy(alpha = 0.97f),
            sheetFill = Color(0xFFF4F5FA).copy(alpha = 0.98f),
            toggleOff = Color(0xFF101018).copy(alpha = 0.16f),
            danger = Color(0xFFFF3B30),
            warning = Color(0xFFFF9500),
            shadow = Color(0xFF1B2030),
            iconTile = Color.White.copy(alpha = 0.58f),
            orbA = tint.copy(alpha = 0.70f),
            orbB = Color(0xFFFF77B0).copy(alpha = 0.55f),
            orbC = Color(0xFF66D9FF).copy(alpha = 0.60f),
        )
    }
}

@Composable
fun SteriaRootTheme(
    accentColor: AccentColor,
    themeMode: AppThemeMode,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val darkTheme = when (themeMode) {
        AppThemeMode.System -> isSystemInDarkTheme()
        AppThemeMode.Light -> false
        AppThemeMode.Dark -> true
    }
    val palette = glassPaletteFor(accentSeed(context, accentColor), darkTheme)
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = palette.tint,
            onPrimary = Color.White,
            primaryContainer = palette.tint.copy(alpha = 0.24f),
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.tint,
            onSecondary = Color.White,
            tertiary = palette.tint,
            onTertiary = Color.White,
            background = palette.backgroundBase,
            onBackground = palette.textPrimary,
            surface = palette.glassFillStrong,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.glassFill,
            onSurfaceVariant = palette.textSecondary,
            error = palette.danger,
            onError = Color.White,
        )
    } else {
        lightColorScheme(
            primary = palette.tint,
            onPrimary = Color.White,
            primaryContainer = palette.tint.copy(alpha = 0.18f),
            onPrimaryContainer = palette.textPrimary,
            secondary = palette.tint,
            onSecondary = Color.White,
            tertiary = palette.tint,
            onTertiary = Color.White,
            background = palette.backgroundBase,
            onBackground = palette.textPrimary,
            surface = palette.glassFillStrong,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.glassFill,
            onSurfaceVariant = palette.textSecondary,
            error = palette.danger,
            onError = Color.White,
        )
    }

    SideEffect {
        val window = (context as Activity).window
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !darkTheme
            isAppearanceLightNavigationBars = !darkTheme
        }
    }

    androidx.compose.runtime.CompositionLocalProvider(LocalGlassPalette provides palette) {
        MaterialTheme(
            colorScheme = scheme,
            typography = SteriaTypography,
            shapes = SteriaShapes,
            content = content,
        )
    }
}
