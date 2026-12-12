package com.jarvis.assistant.ui

import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jarvis.assistant.AppContainer
import com.jarvis.assistant.MainViewModel

@Composable
fun JarvisNavigation(container: AppContainer) {
    val nav = rememberNavController()
    // Created outside NavHost so both screens share the activity-scoped instance.
    val vm: MainViewModel = viewModel(
        factory = viewModelFactory { initializer { MainViewModel(container) } }
    )
    Scaffold { insets ->
        NavHost(nav, startDestination = "home", Modifier.fillMaxSize().padding(insets)
            .consumeWindowInsets(insets).imePadding()) {
            composable("home") { HomeScreen(vm, onConfigure = { nav.navigate("connection") }) }
            composable("connection") { ConnectionScreen(vm, onDone = { nav.popBackStack() }) }
        }
    }
}
