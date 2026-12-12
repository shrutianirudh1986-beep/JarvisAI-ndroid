package com.jarvis.assistant.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val colors = darkColorScheme(
    primary = Color(0xFF22D3EE),
    onPrimary = Color(0xFF00222B),
    secondary = Color(0xFF3B82F6),
    background = Color(0xFF050B18),
    onBackground = Color(0xFFE6F6FF),
    surface = Color(0xFF0B1426),
    onSurface = Color(0xFFE6F6FF),
    onSurfaceVariant = Color(0xFF9DB4CC),
)

/** Dark only, by design. The full design system is Phase 2. */
@Composable
fun JarvisTheme(content: @Composable () -> Unit) =
    MaterialTheme(colorScheme = colors, content = content)
