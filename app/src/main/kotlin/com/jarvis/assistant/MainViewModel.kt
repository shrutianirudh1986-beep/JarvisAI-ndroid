package com.jarvis.assistant

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.jarvis.assistant.data.Connection
import com.jarvis.core.domain.BackendUrlResult
import com.jarvis.core.domain.parseBackendUrl
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(private val container: AppContainer) : ViewModel() {
    private val _connection = MutableStateFlow<Connection>(Connection.NotConfigured)
    val connection = _connection.asStateFlow()
    private var check: Job? = null

    val savedUrl: String get() = container.settings.backendUrl.orEmpty()
    val hasToken: Boolean get() = container.settings.token() != null

    fun refresh() {
        check?.cancel()
        val url = container.settings.backendUrl
        val token = container.settings.token()
        if (url == null || token == null) {
            _connection.value = Connection.NotConfigured
            return
        }
        _connection.value = Connection.Checking
        check = viewModelScope.launch {
            _connection.value = container.backend.status(url, token)
        }
    }

    /** Returns an error message, or null when saved. */
    fun save(urlInput: String, tokenInput: String): String? {
        val url = when (val result = parseBackendUrl(urlInput, BuildConfig.ALLOW_LOCAL_HTTP)) {
            is BackendUrlResult.Invalid -> return result.reason
            is BackendUrlResult.Valid -> result.url
        }
        // A saved token is only reused for the address it was entered for.
        val token = tokenInput.trim().ifEmpty {
            container.settings.token()?.takeIf { url == container.settings.backendUrl }.orEmpty()
        }
        if (token.isEmpty()) return "Enter the access token for this address."
        runCatching { container.settings.save(url, token) }
            .onFailure { return "This device could not store the token securely." }
        refresh()
        return null
    }

    fun forget() {
        container.settings.clear()
        refresh()
    }
}
