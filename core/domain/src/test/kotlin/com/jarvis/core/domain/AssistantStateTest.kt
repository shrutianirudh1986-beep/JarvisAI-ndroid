package com.jarvis.core.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class AssistantStateTest {
    private fun run(vararg events: AssistantEvent) =
        events.fold(AssistantState.STANDBY) { state, event -> state.next(event) }

    @Test fun fullVoiceTurn() {
        assertEquals(AssistantState.STANDBY, run(
            AssistantEvent.WAKE_WORD, AssistantEvent.SPEECH_ENDED,
            AssistantEvent.RESPONSE_STARTED, AssistantEvent.RESPONSE_FINISHED))
    }

    @Test fun bargeInReturnsToListening() {
        assertEquals(AssistantState.LISTENING, run(
            AssistantEvent.TALK_PRESSED, AssistantEvent.SPEECH_ENDED,
            AssistantEvent.RESPONSE_STARTED, AssistantEvent.USER_INTERRUPTED))
    }

    @Test fun failureAlwaysReturnsToStandby() {
        AssistantState.entries.forEach {
            assertEquals(AssistantState.STANDBY, it.next(AssistantEvent.FAILED))
        }
    }

    @Test fun nonsenseEventIsIgnored() {
        assertEquals(AssistantState.STANDBY, run(AssistantEvent.RESPONSE_STARTED))
    }
}
