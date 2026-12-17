package io.github.fredjunior54.silentshield.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

@Composable
internal fun SilentShieldTheme(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalSpacing provides Spacing()) {
        MaterialTheme(
            colorScheme = MochaColorScheme,
            typography = SilentShieldTypography,
            shapes = SilentShieldShapes,
            content = content,
        )
    }
}
