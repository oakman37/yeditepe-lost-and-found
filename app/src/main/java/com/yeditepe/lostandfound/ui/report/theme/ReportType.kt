package com.yeditepe.lostandfound.ui.report.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.yeditepe.lostandfound.R

// ---------------------------------------------------------------------------
// FONTS — from the Figma design
// Inter: all body text, labels, fields, buttons
// Sora Bold: screen titles ("Report found item")
// Files are in res/font (SIL Open Font License, free to use)
// ---------------------------------------------------------------------------
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
    Font(R.font.inter_bold, FontWeight.Bold)
)

val Sora = FontFamily(
    Font(R.font.sora_bold, FontWeight.Bold)
)

// Material's default text styles, with Inter as the font everywhere
private val Default = Typography()

val ReportTypography = Typography(
    displayLarge = Default.displayLarge.copy(fontFamily = Inter),
    displayMedium = Default.displayMedium.copy(fontFamily = Inter),
    displaySmall = Default.displaySmall.copy(fontFamily = Inter),
    headlineLarge = Default.headlineLarge.copy(fontFamily = Inter),
    headlineMedium = Default.headlineMedium.copy(fontFamily = Inter),
    headlineSmall = Default.headlineSmall.copy(fontFamily = Inter),
    titleLarge = Default.titleLarge.copy(fontFamily = Inter),
    titleMedium = Default.titleMedium.copy(fontFamily = Inter),
    titleSmall = Default.titleSmall.copy(fontFamily = Inter),
    bodyLarge = Default.bodyLarge.copy(fontFamily = Inter),
    bodyMedium = Default.bodyMedium.copy(fontFamily = Inter),
    bodySmall = Default.bodySmall.copy(fontFamily = Inter),
    labelLarge = Default.labelLarge.copy(fontFamily = Inter),
    labelMedium = Default.labelMedium.copy(fontFamily = Inter),
    labelSmall = Default.labelSmall.copy(fontFamily = Inter)
)
