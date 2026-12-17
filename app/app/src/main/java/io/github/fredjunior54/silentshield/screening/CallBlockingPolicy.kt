package io.github.fredjunior54.silentshield.screening

import java.io.IOException
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.withTimeoutOrNull

private val PreferenceReadDeadline = 1.seconds

internal suspend fun shouldRejectCall(readEnabled: suspend () -> Boolean): Boolean =
    try {
        withTimeoutOrNull(PreferenceReadDeadline) { readEnabled() } ?: false
    } catch (_: IOException) {
        false
    }
