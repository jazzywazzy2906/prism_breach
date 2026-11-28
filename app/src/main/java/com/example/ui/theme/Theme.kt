package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class PiezoExtendedColors(
    val pureBlack: Color = PureBlack,
    val elevatedCard: Color = ElevatedCard,
    val chipSurface: Color = ChipSurface,
    val ringBorder: Color = RingBorder,
    val subtleBorder: Color = SubtleBorder,
    val subText: Color = SubTextWhite,
    val mutedLabel: Color = MutedLabel,
    val accentBlue: Color = AccentBlue,
    val accentGreen: Color = AccentGreen,
    val alertOffWhite: Color = AlertOffWhite,
    val buttonDarkText: Color = ButtonDarkText
)

val LocalPiezoColors = staticCompositionLocalOf { PiezoExtendedColors() }

private val PiezoDarkColorScheme = darkColorScheme(
    primary = AccentBlue,
    onPrimary = ButtonDarkText,
    secondary = AccentGreen,
    onSecondary = ButtonDarkText,
    tertiary = AlertOffWhite,
    onTertiary = ButtonDarkText,
    background = PureBlack,
    onBackground = PureWhite,
    surface = ElevatedCard,
    onSurface = PureWhite,
    surfaceVariant = ChipSurface,
    onSurfaceVariant = MutedLabel,
    outline = RingBorder,
    outlineVariant = SubtleBorder,
    error = AlertOffWhite,
    onError = ButtonDarkText
)

@Composable
fun PiezoGridTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalPiezoColors provides PiezoExtendedColors()) {
        MaterialTheme(
            colorScheme = PiezoDarkColorScheme,
            typography = PiezoTypography,
            content = content
        )
    }
}
