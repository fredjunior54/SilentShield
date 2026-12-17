package io.github.fredjunior54.silentshield.screening

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.screeningPreferences by preferencesDataStore(name = "screening")
private val BlockingEnabled = booleanPreferencesKey("blocking_enabled")

internal class BlockingPreferences(context: Context) {
    private val store = context.applicationContext.screeningPreferences

    val enabled = store.data.map { it[BlockingEnabled] ?: false }

    suspend fun setEnabled(enabled: Boolean) {
        store.edit { it[BlockingEnabled] = enabled }
    }
}
