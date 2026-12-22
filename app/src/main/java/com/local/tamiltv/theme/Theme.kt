package com.local.tamiltv.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.local.tamiltv.R

object AlaguColors {
    val Obsidian = Color(0xFF141414)
    val PureBlack = Color(0xFF000000)
    val SurfaceElevated = Color(0xFF181818)
    val SurfaceCard = Color(0xFF101010)
    val Crimson = Color(0xFFE50914)
    val CrimsonDark = Color(0xFFB20710)
    val TextPrimary = Color(0xFFFFFFFF)
    val TextSecondary = Color(0xFFD2D2D2)
    val TextMuted = Color(0xFF808080)
    val SignalGreen = Color(0xFF46D369)
    val BorderSubtle = Color(0x2EFFFFFF)
    val BorderStrong = Color(0x66FFFFFF)
}

val AlaguSans = FontFamily(
    Font(R.font.jakarta_regular, FontWeight.Normal),
    Font(R.font.jakarta_medium, FontWeight.Medium),
    Font(R.font.jakarta_semibold, FontWeight.SemiBold),
    Font(R.font.jakarta_bold, FontWeight.Bold),
    Font(R.font.jakarta_extrabold, FontWeight.ExtraBold)
)

val AlaguDisplay = FontFamily(
    Font(R.font.bebas_neue, FontWeight.Normal)
)

private val AlaguDarkScheme = darkColorScheme(
    primary = AlaguColors.Crimson,
    onPrimary = AlaguColors.TextPrimary,
    secondary = AlaguColors.TextPrimary,
    onSecondary = AlaguColors.PureBlack,
    background = AlaguColors.Obsidian,
    onBackground = AlaguColors.TextPrimary,
    surface = AlaguColors.SurfaceElevated,
    onSurface = AlaguColors.TextPrimary,
    surfaceVariant = AlaguColors.SurfaceCard,
    onSurfaceVariant = AlaguColors.TextSecondary,
    outline = AlaguColors.BorderSubtle
)

val AlaguTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = AlaguSans,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp,
        letterSpacing = (-0.03).sp,
        color = AlaguColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontFamily = AlaguSans,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        letterSpacing = (-0.02).sp,
        color = AlaguColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = AlaguSans,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        letterSpacing = (-0.02).sp,
        color = AlaguColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = AlaguSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        color = AlaguColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = AlaguSans,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        color = AlaguColors.TextSecondary
    ),
    labelMedium = TextStyle(
        fontFamily = AlaguSans,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        letterSpacing = 0.08.sp,
        color = AlaguColors.TextPrimary
    ),
    labelSmall = TextStyle(
        fontFamily = AlaguSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 10.sp,
        letterSpacing = 0.06.sp,
        color = AlaguColors.TextSecondary
    )
)

val AlaguShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(4.dp)
)

@Composable
fun AlaguTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = AlaguDarkScheme,
        typography = AlaguTypography,
        shapes = AlaguShapes,
        content = content
    )
}
