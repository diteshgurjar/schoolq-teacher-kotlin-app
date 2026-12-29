package com.educore.teacher.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * GuruTrack Teacher & Staff Design Tokens
 * Deep Navy Top Bar + Clean Off-White Surfaces + Emerald / Amber / Crimson Semantic Pills.
 */
object GuruPalette {
    val NavyDeep = Color(0xFF0F2B6B)
    val NavyPrimary = Color(0xFF173E8F)
    val NavyAccent = Color(0xFF2152B8)
    val RoyalBlue = Color(0xFF2563EB)

    val CanvasLight = Color(0xFFF4F7FC)
    val CardWhite = Color(0xFFFFFFFF)
    val SurfaceMutedLight = Color(0xFFEEF2F8)
    val OutlineLight = Color(0xFFDCE4F0)
    val TextPrimaryLight = Color(0xFF102447)
    val TextSecondaryLight = Color(0xFF5D6B82)

    val CanvasDark = Color(0xFF0A1120)
    val CardDark = Color(0xFF111A2E)
    val SurfaceMutedDark = Color(0xFF1B2742)
    val OutlineDark = Color(0xFF283654)
    val TextPrimaryDark = Color(0xFFF1F5F9)
    val TextSecondaryDark = Color(0xFF94A3B8)

    val PresentGreen = Color(0xFF16A34A)
    val PresentGreenBg = Color(0xFFDCFCE7)
    val AbsentRed = Color(0xFFDC2626)
    val AbsentRedBg = Color(0xFFFEE2E2)
    val WarningAmber = Color(0xFFB45309)
    val WarningAmberBg = Color(0xFFFEF3C7)
    val InfoBlue = Color(0xFF1D4ED8)
    val InfoBlueBg = Color(0xFFDBEAFE)
}

data class GuruExtraColors(
    val headerGradientStart: Color,
    val headerGradientEnd: Color,
    val cardBorder: Color,
    val mutedTileBg: Color,
    val presentFg: Color,
    val presentBg: Color,
    val absentFg: Color,
    val absentBg: Color,
    val warningFg: Color,
    val warningBg: Color,
    val infoFg: Color,
    val infoBg: Color
)

private val LightExtraColors = GuruExtraColors(
    headerGradientStart = GuruPalette.NavyDeep,
    headerGradientEnd = GuruPalette.NavyPrimary,
    cardBorder = GuruPalette.OutlineLight,
    mutedTileBg = GuruPalette.SurfaceMutedLight,
    presentFg = GuruPalette.PresentGreen,
    presentBg = GuruPalette.PresentGreenBg,
    absentFg = GuruPalette.AbsentRed,
    absentBg = GuruPalette.AbsentRedBg,
    warningFg = GuruPalette.WarningAmber,
    warningBg = GuruPalette.WarningAmberBg,
    infoFg = GuruPalette.InfoBlue,
    infoBg = GuruPalette.InfoBlueBg
)

private val DarkExtraColors = GuruExtraColors(
    headerGradientStart = Color(0xFF0B1C47),
    headerGradientEnd = Color(0xFF142D6B),
    cardBorder = GuruPalette.OutlineDark,
    mutedTileBg = GuruPalette.SurfaceMutedDark,
    presentFg = Color(0xFF4ADE80),
    presentBg = Color(0xFF064E3B),
    absentFg = Color(0xFFFCA5A5),
    absentBg = Color(0xFF7F1D1D),
    warningFg = Color(0xFFFCD34D),
    warningBg = Color(0xFF78350F),
    infoFg = Color(0xFF93C5FD),
    infoBg = Color(0xFF1E3A8A)
)

val LocalGuruColors = staticCompositionLocalOf { LightExtraColors }

private val GuruTypography = Typography(
    headlineSmall = TextStyle(fontSize = 21.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontSize = 15.5.sp, fontWeight = FontWeight.Bold),
    titleSmall = TextStyle(fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 14.5.sp, lineHeight = 20.sp),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    bodySmall = TextStyle(fontSize = 11.5.sp, lineHeight = 16.sp),
    labelMedium = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
)

private val GuruShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp)
)

@Composable
fun GuruTeacherTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val scheme = if (darkTheme) {
        darkColorScheme(
            primary = Color(0xFF60A5FA),
            onPrimary = Color(0xFF08142E),
            secondary = Color(0xFF38BDF8),
            onSecondary = Color(0xFF061B2E),
            background = GuruPalette.CanvasDark,
            onBackground = GuruPalette.TextPrimaryDark,
            surface = GuruPalette.CardDark,
            onSurface = GuruPalette.TextPrimaryDark,
            surfaceVariant = GuruPalette.SurfaceMutedDark,
            onSurfaceVariant = GuruPalette.TextSecondaryDark,
            outline = GuruPalette.OutlineDark,
            error = Color(0xFFF87171)
        )
    } else {
        lightColorScheme(
            primary = GuruPalette.NavyPrimary,
            onPrimary = Color.White,
            secondary = GuruPalette.RoyalBlue,
            onSecondary = Color.White,
            background = GuruPalette.CanvasLight,
            onBackground = GuruPalette.TextPrimaryLight,
            surface = GuruPalette.CardWhite,
            onSurface = GuruPalette.TextPrimaryLight,
            surfaceVariant = GuruPalette.SurfaceMutedLight,
            onSurfaceVariant = GuruPalette.TextSecondaryLight,
            outline = GuruPalette.OutlineLight,
            error = GuruPalette.AbsentRed
        )
    }

    val extras = if (darkTheme) DarkExtraColors else LightExtraColors
    CompositionLocalProvider(LocalGuruColors provides extras) {
        MaterialTheme(
            colorScheme = scheme,
            typography = GuruTypography,
            shapes = GuruShapes,
            content = content
        )
    }
}
