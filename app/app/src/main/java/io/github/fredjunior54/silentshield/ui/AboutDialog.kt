package io.github.fredjunior54.silentshield.ui

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import io.github.fredjunior54.silentshield.BuildConfig
import io.github.fredjunior54.silentshield.R
import io.github.fredjunior54.silentshield.ui.theme.SilentShieldTheme
import io.github.fredjunior54.silentshield.ui.theme.spacing

private const val PROJECT_URL = "https://github.com/fredjunior54/SilentShield"

@Composable
internal fun AboutDialog(onDismiss: () -> Unit) {
    val uriHandler = LocalUriHandler.current
    var linkFailed by rememberSaveable { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { SilentShieldWordmark() },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium),
            ) {
                Image(
                    painter = painterResource(R.drawable.app_logo),
                    contentDescription = null,
                    modifier =
                        Modifier.align(Alignment.CenterHorizontally)
                            .widthIn(max = MaterialTheme.spacing.dialogLogoWidth)
                            .fillMaxWidth(),
                )
                Text(stringResource(R.string.about_description))
                Column {
                    Text(
                        text = stringResource(R.string.about_version, BuildConfig.VERSION_NAME),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(
                        text = stringResource(R.string.about_maintainer),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                if (linkFailed) Text(stringResource(R.string.about_browser_unavailable))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.about_close)) }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    try {
                        uriHandler.openUri(PROJECT_URL)
                        onDismiss()
                    } catch (_: IllegalArgumentException) {
                        linkFailed = true
                    }
                },
            ) {
                Text(stringResource(R.string.about_project_page))
            }
        },
    )
}

@Preview(name = "System light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "System dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AboutDialogPreview() {
    SilentShieldTheme { AboutDialog(onDismiss = {}) }
}
