package com.nothing.vpn.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val NothingRed = Color(0xFFD71921)
val NothingAccentInk = Color(0xFFFFFFFF)

private val DarkBg = Color(0xFF000000)
private val DarkSurface = Color(0xFF0C0C0C)
private val DarkRaised = Color(0xFF171717)
private val DarkLine = Color(0xFF262626)
private val DarkLine2 = Color(0xFF3A3A3A)
private val DarkMuted = Color(0xFF5A5A5A)
private val DarkSecondary = Color(0xFF8C8C8C)
private val DarkPrimary = Color(0xFFEDEDED)
private val DarkDisplay = Color(0xFFFFFFFF)
private val DarkAccentText = Color(0xFFFF4438)
private val DarkSuccess = Color(0xFF2CFFCC)
private val DarkWarning = Color(0xFFF2C94C)
private val DarkError = Color(0xFFFF5247)
private val DarkGlass = Color(0xE6101010)
private val DarkErrorContainer = Color(0xFF1A0A0A)

private val LightBg = Color(0xFFF2F2F2)
private val LightSurface = Color(0xFFFFFFFF)
private val LightRaised = Color(0xFFEDEDED)
private val LightLine = Color(0xFFE2E2E2)
private val LightLine2 = Color(0xFFCFCFCF)
private val LightMuted = Color(0xFF9A9A9A)
private val LightSecondary = Color(0xFF585A5A)
private val LightPrimary = Color(0xFF1C1C1C)
private val LightDisplay = Color(0xFF000000)
private val LightAccentText = Color(0xFFC2141C)
private val LightSuccess = Color(0xFF1C9C7C)
private val LightWarning = Color(0xFF9C6B00)
private val LightError = Color(0xFFD23B30)
private val LightGlass = Color(0xF5FFFFFF)
private val LightErrorContainer = Color(0xFFFBEAE8)

@Immutable
data class NothingPalette(
    val canvas: Color,
    val onCanvas: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val border: Color,
    val border2: Color,
    val ink: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val display: Color,
    val accentText: Color,
    val matrixGreen: Color,
    val warning: Color,
    val error: Color,
    val glass: Color,
    val invertedSurface: Color,
    val onInvertedSurface: Color,
    val pillNavFill: Color,
    val pillNavBorder: Color,
    val pillActiveBg: Color,
    val pillActiveIcon: Color,
    val topBtnFill: Color,
    val topBtnBorder: Color,
    val switchOffTrack: Color,
    val switchOffBorder: Color,
    val switchOffThumb: Color,
    val backdropDot: Color
)

val DarkNothingPalette = NothingPalette(
    canvas = DarkBg,
    onCanvas = DarkDisplay,
    surface = DarkSurface,
    surfaceElevated = DarkRaised,
    border = DarkLine,
    border2 = DarkLine2,
    ink = DarkPrimary,
    inkSecondary = DarkSecondary,
    inkMuted = DarkMuted,
    display = DarkDisplay,
    accentText = DarkAccentText,
    matrixGreen = DarkSuccess,
    warning = DarkWarning,
    error = DarkError,
    glass = DarkGlass,
    invertedSurface = DarkDisplay,
    onInvertedSurface = DarkBg,
    pillNavFill = DarkSurface,
    pillNavBorder = DarkLine2,
    pillActiveBg = DarkDisplay,
    pillActiveIcon = DarkBg,
    topBtnFill = Color.Transparent,
    topBtnBorder = DarkLine2,
    switchOffTrack = DarkLine2,
    switchOffBorder = DarkLine2,
    switchOffThumb = DarkMuted,
    backdropDot = Color.White.copy(alpha = 0.34f)
)

val CarbonDarkNothingPalette = DarkNothingPalette

val LightNothingPalette = NothingPalette(
    canvas = LightBg,
    onCanvas = LightDisplay,
    surface = LightSurface,
    surfaceElevated = LightRaised,
    border = LightLine,
    border2 = LightLine2,
    ink = LightPrimary,
    inkSecondary = LightSecondary,
    inkMuted = LightMuted,
    display = LightDisplay,
    accentText = LightAccentText,
    matrixGreen = LightSuccess,
    warning = LightWarning,
    error = LightError,
    glass = LightGlass,
    invertedSurface = LightDisplay,
    onInvertedSurface = LightBg,
    pillNavFill = LightSurface,
    pillNavBorder = LightLine2,
    pillActiveBg = LightDisplay,
    pillActiveIcon = LightBg,
    topBtnFill = Color.Transparent,
    topBtnBorder = LightLine2,
    switchOffTrack = LightLine2,
    switchOffBorder = LightLine2,
    switchOffThumb = LightMuted,
    backdropDot = Color.Black.copy(alpha = 0.30f)
)

val LocalNothingPalette = staticCompositionLocalOf { DarkNothingPalette }
val LocalNothingIsDark = staticCompositionLocalOf { true }
val LocalNothingIsOled = staticCompositionLocalOf { true }

val NothingCanvas: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.canvas

val NothingOnCanvas: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.onCanvas

val NothingSurface: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.surface

val NothingSurfaceElevated: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.surfaceElevated

val NothingBorder: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.border

val NothingInvertedSurface: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.invertedSurface

val NothingOnInvertedSurface: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.onInvertedSurface

val NothingPillNavFill: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.pillNavFill

val NothingPillActiveBg: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.pillActiveBg

val NothingPillActiveIcon: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.pillActiveIcon

val NothingTopBtnFill: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.topBtnFill

val NothingTopBtnBorder: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.topBtnBorder

val NothingSwitchOffTrack: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.switchOffTrack

val NothingSwitchOffBorder: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.switchOffBorder

val NothingSwitchOffThumb: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.switchOffThumb

val NothingBackdropDot: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.backdropDot

val NothingCream: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.canvas

val NothingCreamSurface: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.surface

val NothingCreamDivider: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.border

val NothingInk: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.ink

val NothingInkSecondary: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.inkSecondary

val NothingInkMuted: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.inkMuted

val NothingDisplayInk: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.display

val NothingLine2: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.border2

val NothingAccentText: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.accentText

val NothingSuccess: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.matrixGreen

val NothingWarning: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.warning

val NothingError: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.error

val NothingGlass: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.glass

val NothingMatrixGreen: Color
    @Composable @ReadOnlyComposable get() = LocalNothingPalette.current.matrixGreen

private fun nothingScheme(
    dark: Boolean, bg: Color, surface: Color, raised: Color, line: Color, line2: Color,
    secondary: Color, primary: Color, display: Color, error: Color, errorContainer: Color, success: Color
) = if (dark) darkColorScheme(
    primary = display, onPrimary = bg,
    primaryContainer = surface, onPrimaryContainer = primary,
    secondary = primary, onSecondary = bg,
    secondaryContainer = raised, onSecondaryContainer = primary,
    tertiary = success, onTertiary = bg,
    tertiaryContainer = surface, onTertiaryContainer = primary,
    error = error, onError = NothingAccentInk,
    errorContainer = errorContainer, onErrorContainer = error,
    background = bg, onBackground = primary,
    surface = bg, onSurface = primary,
    surfaceVariant = surface, onSurfaceVariant = secondary,
    outline = line2, outlineVariant = line,
    surfaceContainerLowest = bg, surfaceContainerLow = bg,
    surfaceContainer = surface, surfaceContainerHigh = raised, surfaceContainerHighest = raised,
    inverseSurface = display, inverseOnSurface = bg
) else lightColorScheme(
    primary = display, onPrimary = bg,
    primaryContainer = surface, onPrimaryContainer = primary,
    secondary = primary, onSecondary = bg,
    secondaryContainer = raised, onSecondaryContainer = primary,
    tertiary = success, onTertiary = Color.White,
    tertiaryContainer = surface, onTertiaryContainer = primary,
    error = error, onError = NothingAccentInk,
    errorContainer = errorContainer, onErrorContainer = error,
    background = bg, onBackground = primary,
    surface = bg, onSurface = primary,
    surfaceVariant = surface, onSurfaceVariant = secondary,
    outline = line2, outlineVariant = line,
    surfaceContainerLowest = surface, surfaceContainerLow = surface,
    surfaceContainer = surface, surfaceContainerHigh = raised, surfaceContainerHighest = raised,
    inverseSurface = display, inverseOnSurface = bg
)

val ExpressiveLightColorScheme = nothingScheme(
    false, LightBg, LightSurface, LightRaised, LightLine, LightLine2,
    LightSecondary, LightPrimary, LightDisplay, LightError, LightErrorContainer, LightSuccess
)
val ExpressiveDarkColorScheme = nothingScheme(
    true, DarkBg, DarkSurface, DarkRaised, DarkLine, DarkLine2,
    DarkSecondary, DarkPrimary, DarkDisplay, DarkError, DarkErrorContainer, DarkSuccess
)
val ExpressiveCarbonDarkColorScheme = ExpressiveDarkColorScheme
