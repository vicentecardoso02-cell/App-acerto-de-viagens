package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

data class FrotaExtraColors(
    val profit: Color,
    val profitContainer: Color,
    val loss: Color,
    val lossContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val borderSubtle: Color,
)

private val LightExtraColors = FrotaExtraColors(
    profit = FreightEmerald,
    profitContainer = FreightEmeraldSoft,
    loss = ExpenseCrimson,
    lossContainer = ExpenseCrimsonSoft,
    warning = HighwayAmber,
    warningContainer = HighwayAmberSoft,
    info = RouteBlue,
    infoContainer = RouteBlueSoft,
    heroStart = Color(0xFF0F172A),
    heroEnd = Color(0xFF1E2F4A),
    borderSubtle = SlateLine,
)

private val DarkExtraColors = FrotaExtraColors(
    profit = FreightEmeraldBright,
    profitContainer = FreightEmeraldDarkSoft,
    loss = ExpenseCrimsonBright,
    lossContainer = ExpenseCrimsonDarkSoft,
    warning = HighwayAmberBright,
    warningContainer = HighwayAmberDarkSoft,
    info = RouteBlueBright,
    infoContainer = RouteBlueDarkSoft,
    heroStart = Color(0xFF111B2E),
    heroEnd = Color(0xFF1E2F4B),
    borderSubtle = CabDarkLine,
)

val LocalFrotaColors = staticCompositionLocalOf { LightExtraColors }

private val LightColorScheme = lightColorScheme(
    primary = HighwayAmber,
    onPrimary = Color.White,
    primaryContainer = HighwayAmberSoft,
    onPrimaryContainer = Color(0xFF78350F),
    secondary = SlateInk,
    onSecondary = Color.White,
    secondaryContainer = AsphaltContainer,
    onSecondaryContainer = SlateMidnight,
    tertiary = FreightEmerald,
    onTertiary = Color.White,
    tertiaryContainer = FreightEmeraldSoft,
    onTertiaryContainer = Color(0xFF064E3B),
    error = ExpenseCrimson,
    onError = Color.White,
    errorContainer = ExpenseCrimsonSoft,
    onErrorContainer = Color(0xFF7F1D1D),
    background = AsphaltLight,
    onBackground = SlateMidnight,
    surface = AsphaltSurface,
    onSurface = SlateMidnight,
    surfaceVariant = AsphaltContainer,
    onSurfaceVariant = SlateMuted,
    outline = Color(0xFFCBD5E1),
    outlineVariant = SlateLine,
)

private val DarkColorScheme = darkColorScheme(
    primary = HighwayAmberBright,
    onPrimary = Color(0xFF1C1003),
    primaryContainer = HighwayAmberDarkSoft,
    onPrimaryContainer = Color(0xFFFDE68A),
    secondary = Color(0xFFCBD5E1),
    onSecondary = SlateMidnight,
    secondaryContainer = CabDarkElevated,
    onSecondaryContainer = Color(0xFFE2E8F0),
    tertiary = FreightEmeraldBright,
    onTertiary = Color(0xFF022C22),
    tertiaryContainer = FreightEmeraldDarkSoft,
    onTertiaryContainer = Color(0xFFA7F3D0),
    error = ExpenseCrimsonBright,
    onError = Color(0xFF450A0A),
    errorContainer = ExpenseCrimsonDarkSoft,
    onErrorContainer = Color(0xFFFECACA),
    background = CabDarkBg,
    onBackground = Color(0xFFF1F5F9),
    surface = CabDarkSurface,
    onSurface = Color(0xFFF1F5F9),
    surfaceVariant = CabDarkElevated,
    onSurfaceVariant = SlateSubtle,
    outline = Color(0xFF334155),
    outlineVariant = CabDarkLine,
)

val FrotaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object FrotaTheme {
    val extra: FrotaExtraColors
        @Composable get() = LocalFrotaColors.current
}

@Composable
fun FrotaCargaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extraColors = if (darkTheme) DarkExtraColors else LightExtraColors

    CompositionLocalProvider(LocalFrotaColors provides extraColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = FrotaTypography,
            shapes = FrotaShapes,
            content = content
        )
    }
}
