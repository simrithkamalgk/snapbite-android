package com.snapbite.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object SnapColors {
    val Emerald = Color(0xFF059669)
    val EmeraldBright = Color(0xFF10B981)
    val EmeraldDark = Color(0xFF064E3B)
    val EmeraldSoft = Color(0xFFD1FAE5)
    val MintTint = Color(0xFFECFDF5)

    val Citrus = Color(0xFFF59E0B)
    val CitrusDeep = Color(0xFFEA580C)
    val CitrusSoft = Color(0xFFFEF3C7)

    val Protein = Color(0xFF0284C7)
    val ProteinSoft = Color(0xFFE0F2FE)
    val Carbs = Color(0xFFD97706)
    val CarbsSoft = Color(0xFFFEF3C7)
    val Fat = Color(0xFFE11D48)
    val FatSoft = Color(0xFFFFE4E6)

    val Water = Color(0xFF0EA5E9)
    val WaterSoft = Color(0xFFE0F2FE)

    val BgLight = Color(0xFFF5FAF6)
    val CardLight = Color(0xFFFFFFFF)
    val BorderLight = Color(0xFFDDEEE3)
    val TextPrimaryLight = Color(0xFF0F2318)
    val TextMutedLight = Color(0xFF526D5E)

    val BgDark = Color(0xFF0B1410)
    val CardDark = Color(0xFF13221B)
    val BorderDark = Color(0xFF233B30)
}

private val LightScheme = lightColorScheme(
    primary = SnapColors.Emerald,
    onPrimary = Color.White,
    primaryContainer = SnapColors.EmeraldSoft,
    onPrimaryContainer = SnapColors.EmeraldDark,
    secondary = SnapColors.Citrus,
    onSecondary = Color(0xFF2B1800),
    secondaryContainer = SnapColors.CitrusSoft,
    onSecondaryContainer = Color(0xFF6B3400),
    tertiary = SnapColors.Protein,
    background = SnapColors.BgLight,
    onBackground = SnapColors.TextPrimaryLight,
    surface = SnapColors.BgLight,
    onSurface = SnapColors.TextPrimaryLight,
    surfaceVariant = Color(0xFFEAF4EE),
    onSurfaceVariant = SnapColors.TextMutedLight,
    surfaceContainerLowest = SnapColors.CardLight,
    surfaceContainerLow = Color(0xFFF8FCF9),
    surfaceContainer = Color(0xFFF0F7F2),
    outline = Color(0xFFBDD4C6),
    outlineVariant = SnapColors.BorderLight,
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val DarkScheme = darkColorScheme(
    primary = SnapColors.EmeraldBright,
    onPrimary = Color(0xFF022C1D),
    primaryContainer = Color(0xFF0B4F37),
    onPrimaryContainer = Color(0xFFA7F3D0),
    secondary = Color(0xFFFBBF24),
    onSecondary = Color(0xFF3A2000),
    secondaryContainer = Color(0xFF5B3404),
    onSecondaryContainer = Color(0xFFFDE68A),
    tertiary = Color(0xFF38BDF8),
    background = SnapColors.BgDark,
    onBackground = Color(0xFFEBF7F0),
    surface = SnapColors.BgDark,
    onSurface = Color(0xFFEBF7F0),
    surfaceVariant = Color(0xFF1A2E25),
    onSurfaceVariant = Color(0xFFA2C0B0),
    surfaceContainerLowest = SnapColors.CardDark,
    surfaceContainerLow = Color(0xFF15261E),
    surfaceContainer = Color(0xFF182C23),
    outline = Color(0xFF335444),
    outlineVariant = SnapColors.BorderDark,
    error = Color(0xFFF87171),
    onError = Color(0xFF3B0606)
)

private val SnapTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 36.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.8).sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp,
        lineHeight = 32.sp
    ),
    headlineSmall = TextStyle(
        fontSize = 21.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp,
        lineHeight = 28.sp
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        fontWeight = FontWeight.Bold,
        lineHeight = 24.sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 22.sp
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 22.sp
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 14.sp
    )
)

@Composable
fun SnapBiteTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkScheme else LightScheme,
        typography = SnapTypography,
        content = content
    )
}
