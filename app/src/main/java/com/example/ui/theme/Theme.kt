package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val HorizonLightColorScheme = lightColorScheme(
    primary = PrimaryViolet,
    onPrimary = Color.White,
    primaryContainer = SoftLavender,
    onPrimaryContainer = TextPrimaryNavy,
    secondary = PrimaryBlue,
    onSecondary = Color.White,
    secondaryContainer = KpiBlueBg,
    onSecondaryContainer = TextPrimaryNavy,
    tertiary = AcceptedGreenMid,
    onTertiary = Color.White,
    background = AppBackgroundLight,
    onBackground = TextPrimaryNavy,
    surface = CardWhite,
    onSurface = TextPrimaryNavy,
    surfaceVariant = SoftLavender,
    onSurfaceVariant = TextSecondarySlate,
    surfaceTint = PrimaryViolet,
    outline = SubtleBorder,
    error = ErrorRedMid,
    onError = Color.White
)

private val HorizonDarkColorScheme = darkColorScheme(
    primary = SidebarActiveStart,
    onPrimary = Color.White,
    primaryContainer = SurfaceVariantDark,
    onPrimaryContainer = TextPrimaryDark,
    secondary = CyanGlow,
    onSecondary = SidebarNavyTop,
    secondaryContainer = SurfaceVariantDark,
    onSecondaryContainer = TextPrimaryDark,
    tertiary = AcceptedGreenMid,
    onTertiary = Color.White,
    background = AppBackgroundDark,
    onBackground = TextPrimaryDark,
    surface = CardDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    surfaceTint = SidebarActiveStart,
    outline = Color(0xFF8A401F),
    error = ErrorRedMid,
    onError = Color.White
)

val HorizonShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun EcoleHorizonTheme(
    themeMode: String = "CLAIR",
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        "SOMBRE" -> true
        "SYSTEME" -> isSystemInDarkTheme()
        else -> false
    }

    MaterialTheme(
        colorScheme = if (useDark) HorizonDarkColorScheme else HorizonLightColorScheme,
        typography = HorizonTypography,
        shapes = HorizonShapes,
        content = content
    )
}
