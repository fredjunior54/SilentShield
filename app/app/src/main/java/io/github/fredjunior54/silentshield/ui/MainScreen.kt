package io.github.fredjunior54.silentshield.ui

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import io.github.fredjunior54.silentshield.R
import io.github.fredjunior54.silentshield.ui.theme.SilentShieldTheme
import io.github.fredjunior54.silentshield.ui.theme.spacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun MainScreen(
    checked: Boolean,
    enabled: Boolean,
    @StringRes message: Int?,
    onToggle: (Boolean) -> Unit,
) {
    var aboutOpen by rememberSaveable { mutableStateOf(false) }
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                colors =
                    TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                actions = {
                    IconButton(onClick = { aboutOpen = true }) {
                        Icon(
                            painter = painterResource(R.drawable.ic_info),
                            contentDescription = stringResource(R.string.about_action),
                        )
                    }
                },
            )
        },
    ) { insets ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(insets).consumeWindowInsets(insets)) {
            Column(
                modifier =
                    Modifier.fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .padding(MaterialTheme.spacing.section),
                verticalArrangement =
                    Arrangement.spacedBy(MaterialTheme.spacing.section, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                val logo = painterResource(R.drawable.app_logo)
                Image(
                    painter = logo,
                    contentDescription = null,
                    modifier =
                        Modifier.widthIn(max = MaterialTheme.spacing.logoWidth).fillMaxWidth(),
                )
                BlockingSwitch(checked, enabled, onToggle)
                if (message != null) {
                    Text(
                        text = stringResource(message),
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
    if (aboutOpen) AboutDialog(onDismiss = { aboutOpen = false })
}

@Composable
private fun BlockingSwitch(checked: Boolean, enabled: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier =
            Modifier.heightIn(min = MaterialTheme.spacing.touchTarget)
                .toggleable(
                    checked,
                    enabled = enabled,
                    role = Role.Switch,
                    onValueChange = onToggle,
                )
                .padding(horizontal = MaterialTheme.spacing.large),
        horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.block_non_contacts),
            modifier = Modifier.weight(1f, fill = false),
        )
        Switch(checked = checked, enabled = enabled, onCheckedChange = null)
    }
}

@Preview(name = "System light", uiMode = Configuration.UI_MODE_NIGHT_NO)
@Preview(name = "System dark", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MainScreenPreview() {
    SilentShieldTheme {
        MainScreen(
            checked = false,
            enabled = true,
            message = R.string.screening_role_needed,
            onToggle = {},
        )
    }
}
