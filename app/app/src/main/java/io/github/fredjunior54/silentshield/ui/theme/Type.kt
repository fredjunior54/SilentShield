package io.github.fredjunior54.silentshield.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp

private val SystemSans = FontFamily.SansSerif
private val Defaults = Typography()

internal val SilentShieldTypography =
    Typography(
        displayLarge = Defaults.displayLarge.copy(fontFamily = SystemSans, fontSize = 48.sp),
        displayMedium = Defaults.displayMedium.copy(fontFamily = SystemSans, fontSize = 48.sp),
        displaySmall = Defaults.displaySmall.copy(fontFamily = SystemSans, fontSize = 32.sp),
        headlineLarge = Defaults.headlineLarge.copy(fontFamily = SystemSans, fontSize = 32.sp),
        headlineMedium = Defaults.headlineMedium.copy(fontFamily = SystemSans, fontSize = 28.sp),
        headlineSmall = Defaults.headlineSmall.copy(fontFamily = SystemSans, fontSize = 22.sp),
        titleLarge = Defaults.titleLarge.copy(fontFamily = SystemSans, fontSize = 22.sp),
        titleMedium = Defaults.titleMedium.copy(fontFamily = SystemSans, fontSize = 16.sp),
        titleSmall = Defaults.titleSmall.copy(fontFamily = SystemSans, fontSize = 14.sp),
        bodyLarge = Defaults.bodyLarge.copy(fontFamily = SystemSans, fontSize = 16.sp),
        bodyMedium = Defaults.bodyMedium.copy(fontFamily = SystemSans, fontSize = 14.sp),
        bodySmall = Defaults.bodySmall.copy(fontFamily = SystemSans, fontSize = 12.sp),
        labelLarge = Defaults.labelLarge.copy(fontFamily = SystemSans, fontSize = 14.sp),
        labelMedium = Defaults.labelMedium.copy(fontFamily = SystemSans, fontSize = 12.sp),
        labelSmall = Defaults.labelSmall.copy(fontFamily = SystemSans, fontSize = 12.sp),
    )
