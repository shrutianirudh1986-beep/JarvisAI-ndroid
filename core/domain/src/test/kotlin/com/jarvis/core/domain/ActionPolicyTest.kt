package com.jarvis.core.domain

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ActionPolicyTest {
    @Test fun sensitiveAlwaysAsks() {
        assertTrue(requiresConfirmation(ActionRisk.SENSITIVE, false))
        assertTrue(requiresConfirmation(ActionRisk.SENSITIVE, true))
    }

    @Test fun harmlessActionsRunUnlessContentIsUntrusted() {
        assertFalse(requiresConfirmation(ActionRisk.READ_ONLY, false))
        assertFalse(requiresConfirmation(ActionRisk.REVERSIBLE, false))
        assertTrue(requiresConfirmation(ActionRisk.READ_ONLY, true))
        assertTrue(requiresConfirmation(ActionRisk.REVERSIBLE, true))
    }
}
