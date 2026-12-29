package com.educore.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class BrandFlavor { ADMIN, TEACHER, DRIVER }

object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
}

object EduColors {
    val Indigo = Color(0xFF4338CA)
    val Blue = Color(0xFF2563EB)
    val AcademicTeal = Color(0xFF0F766E)
    val DriverNavy = Color(0xFF0F2744)
    val DriverRoyalBlue = Color(0xFF1555ED)
    val DriverSlate = Color(0xFF1E293B)
    val DriverAmber = Color(0xFFEA580C)
    val WhatsAppGreen = Color(0xFF0B8A3E)

    val LightBackground = Color(0xFFF6F8FC)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceAlt = Color(0xFFEEF2F7)
    val LightText = Color(0xFF0F172A)
    val LightTextMuted = Color(0xFF5B657A)
    val LightOutline = Color(0xFFDCE3EE)

    val DarkBackground = Color(0xFF0B1120)
    val DarkSurface = Color(0xFF111827)
    val DarkSurfaceAlt = Color(0xFF1E293B)
    val DarkText = Color(0xFFF1F5F9)
    val DarkTextMuted = Color(0xFF94A3B8)
    val DarkOutline = Color(0xFF273449)

    val Success = Color(0xFF16A36A)
    val Warning = Color(0xFFF59E0B)
    val Error = Color(0xFFDC4444)
}

private val EduTypography = Typography(
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontSize = 13.5.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp),
    labelMedium = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
)

private val EduShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp)
)

@Composable
fun EduCoreTheme(
    flavor: BrandFlavor,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val primaryLight = when (flavor) {
        BrandFlavor.ADMIN -> EduColors.Indigo
        BrandFlavor.TEACHER -> EduColors.AcademicTeal
        BrandFlavor.DRIVER -> EduColors.DriverRoyalBlue
    }
    val secondaryLight = when (flavor) {
        BrandFlavor.ADMIN -> EduColors.Blue
        BrandFlavor.TEACHER -> EduColors.Blue
        BrandFlavor.DRIVER -> EduColors.DriverNavy
    }
    val primaryDark = when (flavor) {
        BrandFlavor.ADMIN -> Color(0xFF818CF8)
        BrandFlavor.TEACHER -> Color(0xFF2DD4BF)
        BrandFlavor.DRIVER -> Color(0xFF60A5FA)
    }

    val colors = if (darkTheme) {
        darkColorScheme(
            primary = primaryDark,
            onPrimary = Color(0xFF090D16),
            secondary = secondaryLight,
            onSecondary = Color.White,
            background = EduColors.DarkBackground,
            onBackground = EduColors.DarkText,
            surface = EduColors.DarkSurface,
            onSurface = EduColors.DarkText,
            surfaceVariant = EduColors.DarkSurfaceAlt,
            onSurfaceVariant = EduColors.DarkTextMuted,
            outline = EduColors.DarkOutline,
            error = Color(0xFFF87171)
        )
    } else {
        lightColorScheme(
            primary = primaryLight,
            onPrimary = Color.White,
            secondary = secondaryLight,
            onSecondary = Color.White,
            background = EduColors.LightBackground,
            onBackground = EduColors.LightText,
            surface = EduColors.LightSurface,
            onSurface = EduColors.LightText,
            surfaceVariant = EduColors.LightSurfaceAlt,
            onSurfaceVariant = EduColors.LightTextMuted,
            outline = EduColors.LightOutline,
            error = EduColors.Error
        )
    }

    MaterialTheme(
        colorScheme = colors,
        typography = EduTypography,
        shapes = EduShapes,
        content = content
    )
}
