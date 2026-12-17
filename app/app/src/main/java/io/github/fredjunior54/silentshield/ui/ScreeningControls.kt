package io.github.fredjunior54.silentshield.ui

import android.app.Activity
import android.app.role.RoleManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle.Event.ON_RESUME
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.fredjunior54.silentshield.R
import io.github.fredjunior54.silentshield.screening.BlockingPreferences
import java.io.IOException
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private sealed interface BlockingState {
    data object Loading : BlockingState

    data object Unreadable : BlockingState

    data class Ready(val enabled: Boolean) : BlockingState
}

private enum class ScreeningRole {
    Unavailable,
    NotHeld,
    Held,
}

private fun RoleManager?.screeningRole(): ScreeningRole =
    when {
        this == null || !isRoleAvailable(RoleManager.ROLE_CALL_SCREENING) ->
            ScreeningRole.Unavailable
        isRoleHeld(RoleManager.ROLE_CALL_SCREENING) -> ScreeningRole.Held
        else -> ScreeningRole.NotHeld
    }

private fun BlockingState.message(role: ScreeningRole, saveFailed: Boolean): Int? =
    when {
        this is BlockingState.Loading -> R.string.loading_settings
        this is BlockingState.Unreadable -> R.string.cannot_read_settings
        saveFailed -> R.string.cannot_save_settings
        role == ScreeningRole.Unavailable -> R.string.screening_unavailable
        role == ScreeningRole.NotHeld -> R.string.screening_role_needed
        else -> null
    }

@Composable
internal fun ScreeningControls(preferences: BlockingPreferences) {
    val roleManager = LocalContext.current.getSystemService(RoleManager::class.java)
    var role by remember(roleManager) { mutableStateOf(roleManager.screeningRole()) }
    LifecycleEventEffect(ON_RESUME) { role = roleManager.screeningRole() }

    val stateFlow =
        remember(preferences) {
            preferences.enabled
                .map<Boolean, BlockingState> { BlockingState.Ready(it) }
                .catch {
                    if (it !is IOException) throw it
                    emit(BlockingState.Unreadable)
                }
        }
    val state by stateFlow.collectAsStateWithLifecycle(initialValue = BlockingState.Loading)
    val scope = rememberCoroutineScope()
    var requestingRole by rememberSaveable { mutableStateOf(false) }
    var saving by remember { mutableStateOf(false) }
    var saveFailed by remember { mutableStateOf(false) }

    fun save(enabled: Boolean) {
        saving = true
        saveFailed = false
        scope.launch {
            try {
                preferences.setEnabled(enabled)
            } catch (_: IOException) {
                saveFailed = true
            } finally {
                saving = false
            }
        }
    }

    val requestRole =
        rememberLauncherForActivityResult(StartActivityForResult()) { result ->
            requestingRole = false
            role = roleManager.screeningRole()
            if (result.resultCode == Activity.RESULT_OK && role == ScreeningRole.Held) save(true)
        }

    MainScreen(
        checked = role == ScreeningRole.Held && (state as? BlockingState.Ready)?.enabled == true,
        enabled =
            state is BlockingState.Ready &&
                role != ScreeningRole.Unavailable &&
                !requestingRole &&
                !saving,
        message = state.message(role, saveFailed),
        onToggle = { enabled ->
            if (enabled && role == ScreeningRole.NotHeld && roleManager != null) {
                requestingRole = true
                requestRole.launch(
                    roleManager.createRequestRoleIntent(RoleManager.ROLE_CALL_SCREENING),
                )
            } else if (role == ScreeningRole.Held) {
                save(enabled)
            }
        },
    )
}
