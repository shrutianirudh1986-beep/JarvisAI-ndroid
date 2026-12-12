package com.jarvis.core.domain

import java.net.URI

sealed interface BackendUrlResult {
    data class Valid(val url: String) : BackendUrlResult
    data class Invalid(val reason: String) : BackendUrlResult
}

private val ipv4 = Regex("""(\d{1,3})\.(\d{1,3})\.(\d{1,3})\.(\d{1,3})""")

/** Loopback and RFC 1918 addresses only; hostnames are never treated as local. */
private fun isLocalHost(host: String): Boolean {
    if (host == "localhost") return true
    val octets = ipv4.matchEntire(host)?.groupValues?.drop(1)?.map { it.toInt() } ?: return false
    if (octets.any { it > 255 }) return false
    val (a, b) = octets
    return a == 127 || a == 10 || (a == 192 && b == 168) || (a == 172 && b in 16..31)
}

/**
 * HTTPS is required. Plain HTTP is accepted only when [allowLocalHttp] is set
 * (debug builds) and the host is on the local machine or network.
 */
fun parseBackendUrl(input: String, allowLocalHttp: Boolean): BackendUrlResult {
    val text = input.trim().trimEnd('/')
    if (text.isEmpty()) return BackendUrlResult.Invalid("Enter the backend address.")
    val uri = runCatching { URI(text) }.getOrNull()
    val host = uri?.host
    val scheme = uri?.scheme?.lowercase()
    if (uri == null || host == null || scheme !in setOf("http", "https")) {
        return BackendUrlResult.Invalid("Use a full address such as https://example.com")
    }
    if (uri.userInfo != null || uri.query != null || uri.fragment != null) {
        return BackendUrlResult.Invalid("The address cannot contain a password, query or #.")
    }
    if (scheme == "http" && !(allowLocalHttp && isLocalHost(host))) {
        return BackendUrlResult.Invalid("HTTPS is required.")
    }
    return BackendUrlResult.Valid(text)
}
