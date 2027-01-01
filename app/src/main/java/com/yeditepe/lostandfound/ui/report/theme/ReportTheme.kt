package com.yeditepe.lostandfound.ui.report.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = YlfBlue,
    onPrimary = Color.White,
    primaryContainer = YlfBlueLight,
    onPrimaryContainer = YlfBlue,
    secondary = YlfTextSecondary,
    onSecondary = Color.White,
    secondaryContainer = YlfBlueLighter,
    onSecondaryContainer = YlfTextPrimary,
    background = YlfBackground,
    onBackground = YlfTextPrimary,
    surface = YlfSurface,
    onSurface = YlfTextPrimary,
    surfaceVariant = YlfBackground,
    onSurfaceVariant = YlfTextSecondary,
    surfaceContainerLowest = YlfSurface,
    surfaceContainerLow = YlfSurface,
    surfaceContainer = YlfSurface,
    surfaceContainerHigh = YlfSurface,
    surfaceContainerHighest = YlfSurface,
    outline = YlfBorder,
    outlineVariant = YlfBorderStrong,
    error = YlfError,
    onError = Color.White,
)

private val DarkColors = darkColorScheme(
    primary = YlfDarkBlue,
    onPrimary = YlfTextPrimary,           // dark text on the blue button in dark mode
    primaryContainer = YlfDarkBlueSoft,
    onPrimaryContainer = YlfDarkBlue,
    secondary = YlfDarkTextSecondary,
    onSecondary = YlfTextPrimary,
    secondaryContainer = YlfDarkBlueSoft,
    onSecondaryContainer = YlfDarkTextPrimary,
    background = YlfDarkBackground,
    onBackground = YlfDarkTextPrimary,
    surface = YlfDarkSurface,
    onSurface = YlfDarkTextPrimary,
    surfaceVariant = YlfDarkBackground,
    onSurfaceVariant = YlfDarkTextSecondary,
    surfaceContainerLowest = YlfDarkSurface,
    surfaceContainerLow = YlfDarkSurface,
    surfaceContainer = YlfDarkSurface,
    surfaceContainerHigh = YlfDarkSurface,
    surfaceContainerHighest = YlfDarkSurface,
    outline = YlfDarkBorder,
    outlineVariant = YlfDarkBorderStrong,
    error = YlfDarkError,
    onError = YlfTextPrimary,
)

/**
 * Design colours that have NO matching Material colour role.
 * Use them in screens like this:  YlfTheme.colors.muted
 */
data class YlfExtraColors(
    val muted: Color,       // chevrons of the selection fields
    val placeholder: Color, // placeholders and the building icon
    val label: Color,       // field labels ("Title", "Category" ...)
    val fieldText: Color,   // typed / selected values and sheet titles
    val note: Color,        // "0 / 3" counter and the info note
    val dash: Color,     // dashed border of the add-photo tiles
    val grabber: Color,  // handle at the top of a bottom sheet
    val scrim: Color     // dimmed background behind an open sheet
)

private val LightExtra = YlfExtraColors(
    muted = YlfTextHint,
    placeholder = YlfTextPlaceholder,
    label = YlfTextField,
    fieldText = YlfTextField,
    note = YlfTextSecondary,
    dash = YlfBlueDash,
    grabber = YlfBorderStrong,
    scrim = YlfTextPrimary.copy(alpha = 0.45f)
)

private val DarkExtra = YlfExtraColors(
    // Dark theme is unchanged (it comes from the prototype)
    muted = YlfDarkTextHint,
    placeholder = YlfDarkTextHint,
    label = YlfDarkTextSecondary,
    fieldText = YlfDarkTextPrimary,
    note = YlfDarkTextHint,
    dash = YlfDarkDash,
    grabber = YlfDarkBorderStrong,
    scrim = Color.Black.copy(alpha = 0.6f)
)

private val LocalYlfColors = staticCompositionLocalOf { LightExtra }

/** Easy access to the extra colours: YlfTheme.colors.muted */
object YlfTheme {
    val colors: YlfExtraColors
        @Composable get() = LocalYlfColors.current
}

/**
 * Theme of the Report screens (Developer 2). Named ReportTheme so it does not clash
 * with the app theme in ui/theme. The design has a Light / Dark / System setting (Figma 13 - Settings).
 * Default: follows the phone's setting (System).
 * When the Settings screen exists, pass the user's choice in darkTheme.
 */
@Composable
fun ReportTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // wallpaper-based colours are not used
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalYlfColors provides if (darkTheme) DarkExtra else LightExtra) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = ReportTypography,
            content = content
        )
    }
}
