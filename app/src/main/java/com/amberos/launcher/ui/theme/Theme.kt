package com.amberos.launcher.ui.theme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.amberos.launcher.data.AccentPreset
object AmberColors {
    val OledBlack = Color(0xFF000000)
    val FrostedSurface = Color(0xCC141416) // #141416 at ~80% alpha
    val FrostedElevated = Color(0xE01C1C1F)
    val HairlineBorder = Color(0x28FFFFFF)
    val TextPrimary = Color(0xFFF7F7F8)
    val TextSecondary = Color(0xFFA0A0A8)
    val TextTertiary = Color(0xFF6E6E76)
    val Destructive = Color(0xFFFF5A5F)
    val Success = Color(0xFF4CD69A)
    val DefaultAmber = Color(0xFFF0A860)
}
private val AmberTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Light,
        fontSize = 58.sp,
        lineHeight = 62.sp,
        letterSpacing = (-1.5).sp,
        color = AmberColors.TextPrimary
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 30.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.5).sp,
        color = AmberColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp,
        letterSpacing = (-0.3).sp,
        color = AmberColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = AmberColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = AmberColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = AmberColors.TextPrimary
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp,
        color = AmberColors.TextSecondary
    )
)
@Composable
fun AmberOSTheme(
    accentPreset: AccentPreset = AccentPreset.AMBER,
    content: @Composable () -> Unit
) {
    val accentColor = Color(accentPreset.hex)
    val colorScheme = darkColorScheme(
        primary = accentColor,
        onPrimary = Color.Black,
        secondary = accentColor.copy(alpha = 0.85f),
        background = AmberColors.OledBlack,
        onBackground = AmberColors.TextPrimary,
        surface = AmberColors.FrostedSurface,
        onSurface = AmberColors.TextPrimary,
        surfaceVariant = AmberColors.FrostedElevated,
        onSurfaceVariant = AmberColors.TextSecondary,
        outline = AmberColors.HairlineBorder,
        error = AmberColors.Destructive
    )
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AmberTypography,
        content = content
    )
}
