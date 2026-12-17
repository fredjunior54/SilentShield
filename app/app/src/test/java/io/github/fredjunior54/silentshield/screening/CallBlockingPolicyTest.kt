package io.github.fredjunior54.silentshield.screening

import java.io.IOException
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CallBlockingPolicyTest {
    @Test
    fun rejectsAnEligibleCallWhenBlockingIsEnabled() = runTest {
        assertTrue(shouldRejectCall { true })
    }

    @Test
    fun allowsAnEligibleCallWhenBlockingIsDisabled() = runTest {
        assertFalse(shouldRejectCall { false })
    }

    @Test
    fun allowsTheCallIfPreferencesAreUnreadable() = runTest {
        assertFalse(shouldRejectCall { throw IOException("Preferences unavailable") })
    }

    @Test
    fun allowsTheCallIfPreferencesDoNotRespondInTime() = runTest {
        assertFalse(shouldRejectCall { awaitCancellation() })
    }
}
