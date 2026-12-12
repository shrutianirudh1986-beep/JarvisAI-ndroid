package com.jarvis.assistant.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jarvis.assistant.MainViewModel
import com.jarvis.assistant.data.Connection

@Composable
fun HomeScreen(vm: MainViewModel, onConfigure: () -> Unit) {
    val connection by vm.connection.collectAsStateWithLifecycle()
    LifecycleResumeEffect(Unit) {
        vm.refresh()
        onPauseOrDispose { }
    }
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(32.dp))
        Text("J.A.R.V.I.S.", style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.primary)
        Text("Just A Rather Very Intelligent System",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Backend", style = MaterialTheme.typography.titleMedium)
                Text(connection.describe())
            }
        }
        Text("Chat and voice are not built yet. They arrive in Phases 3 and 4.",
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = onConfigure) { Text("Connection settings") }
        OutlinedButton(onClick = vm::refresh) { Text("Check again") }
    }
}

private fun Connection.describe(): String = when (this) {
    Connection.NotConfigured -> "Not set up yet."
    Connection.Checking -> "Checking…"
    Connection.Offline -> "This phone is offline."
    is Connection.Online -> "Connected (v$version). " +
        if (geminiConfigured) "Gemini key is set on the server."
        else "No Gemini key on the server yet."
    is Connection.Failed -> message
}
