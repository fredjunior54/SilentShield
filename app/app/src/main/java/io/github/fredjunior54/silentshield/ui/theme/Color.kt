package io.github.fredjunior54.silentshield.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.graphics.Color

private val Crust = Color(0xFF11111B)
private val Mantle = Color(0xFF181825)
private val Base = Color(0xFF1E1E2E)
private val Surface0 = Color(0xFF313244)
private val Surface1 = Color(0xFF45475A)
private val Surface2 = Color(0xFF585B70)
private val Overlay2 = Color(0xFF9399B2)
private val Subtext0 = Color(0xFFA6ADC8)
private val Text = Color(0xFFCDD6F4)
private val Mauve = Color(0xFFCBA6F7)
private val Lavender = Color(0xFFB4BEFE)
private val Teal = Color(0xFF94E2D5)
private val Red = Color(0xFFF38BA8)
internal val WordmarkBlue = Color(0xFF89B4FA)

internal val MochaColorScheme =
    darkColorScheme(
        primary = Mauve,
        onPrimary = Crust,
        primaryContainer = Surface0,
        onPrimaryContainer = Mauve,
        inversePrimary = Crust,
        secondary = Lavender,
        onSecondary = Crust,
        secondaryContainer = Surface1,
        onSecondaryContainer = Lavender,
        tertiary = Teal,
        onTertiary = Crust,
        tertiaryContainer = Surface1,
        onTertiaryContainer = Teal,
        background = Base,
        onBackground = Text,
        surface = Base,
        onSurface = Text,
        surfaceVariant = Surface0,
        onSurfaceVariant = Subtext0,
        surfaceTint = Mauve,
        inverseSurface = Text,
        inverseOnSurface = Crust,
        error = Red,
        onError = Crust,
        errorContainer = Surface0,
        onErrorContainer = Red,
        outline = Subtext0,
        outlineVariant = Overlay2,
        scrim = Crust,
        surfaceBright = Surface2,
        surfaceDim = Mantle,
        surfaceContainerLowest = Crust,
        surfaceContainerLow = Mantle,
        surfaceContainer = Base,
        surfaceContainerHigh = Surface0,
        surfaceContainerHighest = Surface1,
        primaryFixed = Mauve,
        primaryFixedDim = Lavender,
        onPrimaryFixed = Crust,
        onPrimaryFixedVariant = Surface0,
        secondaryFixed = Lavender,
        secondaryFixedDim = Lavender,
        onSecondaryFixed = Crust,
        onSecondaryFixedVariant = Surface0,
        tertiaryFixed = Teal,
        tertiaryFixedDim = Teal,
        onTertiaryFixed = Crust,
        onTertiaryFixedVariant = Surface0,
    )
