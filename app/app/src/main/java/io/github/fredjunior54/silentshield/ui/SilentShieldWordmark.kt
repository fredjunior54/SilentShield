package io.github.fredjunior54.silentshield.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import io.github.fredjunior54.silentshield.R
import io.github.fredjunior54.silentshield.ui.theme.WordmarkBlue

private const val SHIELD = "Shield"

@Composable
internal fun SilentShieldWordmark() {
    val name = stringResource(R.string.app_name)
    Text(
        text =
            buildAnnotatedString {
                append(name)
                if (name.endsWith(SHIELD)) {
                    addStyle(
                        SpanStyle(color = WordmarkBlue),
                        name.length - SHIELD.length,
                        name.length,
                    )
                }
            },
        color = MaterialTheme.colorScheme.onSurface,
    )
}
