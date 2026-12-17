package io.github.fredjunior54.silentshield.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
internal data class Spacing(
    val small: Dp = 8.dp,
    val medium: Dp = 12.dp,
    val large: Dp = 16.dp,
    val section: Dp = 24.dp,
    val touchTarget: Dp = 48.dp,
    val logoWidth: Dp = 192.dp,
    val dialogLogoWidth: Dp = 144.dp,
)

internal val LocalSpacing = staticCompositionLocalOf { Spacing() }

internal val MaterialTheme.spacing: Spacing
    @Composable get() = LocalSpacing.current
