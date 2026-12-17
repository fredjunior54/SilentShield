package io.github.fredjunior54.silentshield.screening

import android.telecom.Call
import android.telecom.CallScreeningService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ScreeningService : CallScreeningService() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val preferences by lazy { BlockingPreferences(this) }

    override fun onScreenCall(callDetails: Call.Details) {
        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING) return

        // Without READ_CONTACTS, Telecom only delivers eligible non-contact calls.
        scope.launch {
            val reject = shouldRejectCall { preferences.enabled.first() }
            respondToCall(
                callDetails,
                CallResponse.Builder().setDisallowCall(reject).setRejectCall(reject).build(),
            )
        }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }
}
