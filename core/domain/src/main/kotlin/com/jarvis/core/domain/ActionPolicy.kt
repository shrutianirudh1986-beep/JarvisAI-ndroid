package com.jarvis.core.domain

/** How much harm a device action could do if the model got it wrong. */
enum class ActionRisk {
    /** Only shows something, e.g. open an app or a settings screen. */
    READ_ONLY,
    /** Changes something on this phone that is easy to undo, e.g. add a note. */
    REVERSIBLE,
    /** Sends, deletes, spends or shares. */
    SENSITIVE
}

/**
 * Decides whether the app must ask before running a tool the model requested.
 * [fromUntrustedContent] is true when the request was influenced by a web page,
 * document, image or notification, which may contain injected instructions.
 */
fun requiresConfirmation(risk: ActionRisk, fromUntrustedContent: Boolean): Boolean = when (risk) {
    ActionRisk.SENSITIVE -> true
    ActionRisk.REVERSIBLE, ActionRisk.READ_ONLY -> fromUntrustedContent
}
