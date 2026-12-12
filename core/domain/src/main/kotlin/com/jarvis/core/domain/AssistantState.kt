package com.jarvis.core.domain

enum class AssistantState { STANDBY, LISTENING, THINKING, SPEAKING }

enum class AssistantEvent {
    WAKE_WORD, TALK_PRESSED, SPEECH_ENDED, TEXT_SUBMITTED,
    RESPONSE_STARTED, RESPONSE_FINISHED, USER_INTERRUPTED, CANCELLED, FAILED
}

/** Pure transition function. An event that makes no sense in a state is ignored. */
fun AssistantState.next(event: AssistantEvent): AssistantState {
    if (event == AssistantEvent.CANCELLED || event == AssistantEvent.FAILED) {
        return AssistantState.STANDBY
    }
    return when (this) {
        AssistantState.STANDBY -> when (event) {
            AssistantEvent.WAKE_WORD, AssistantEvent.TALK_PRESSED -> AssistantState.LISTENING
            AssistantEvent.TEXT_SUBMITTED -> AssistantState.THINKING
            else -> this
        }
        AssistantState.LISTENING -> when (event) {
            AssistantEvent.SPEECH_ENDED, AssistantEvent.TEXT_SUBMITTED -> AssistantState.THINKING
            else -> this
        }
        AssistantState.THINKING -> when (event) {
            AssistantEvent.RESPONSE_STARTED -> AssistantState.SPEAKING
            AssistantEvent.RESPONSE_FINISHED -> AssistantState.STANDBY
            AssistantEvent.TALK_PRESSED, AssistantEvent.USER_INTERRUPTED -> AssistantState.LISTENING
            else -> this
        }
        AssistantState.SPEAKING -> when (event) {
            AssistantEvent.RESPONSE_FINISHED -> AssistantState.STANDBY
            // Barge-in. The wake word also counts, so the user can talk over a reply.
            AssistantEvent.TALK_PRESSED, AssistantEvent.USER_INTERRUPTED,
            AssistantEvent.WAKE_WORD -> AssistantState.LISTENING
            else -> this
        }
    }
}
