package com.yeditepe.lostandfound.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val YeditepeLightColorScheme = lightColorScheme(
    primary = BrandBlue,
    onPrimary = Color.White,
    primaryContainer = BrandBlueSoft,
    onPrimaryContainer = BrandBlue,
    background = BackgroundLight,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = ChipBgGray,
    onSurfaceVariant = TextSecondary,
    outline = BorderGray
)

@Composable
fun YeditepeLostFoundTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = YeditepeLightColorScheme,
        content = content
    )
}
