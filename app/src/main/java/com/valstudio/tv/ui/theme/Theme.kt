package com.valstudio.tv.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun ValStudioTvTheme(
    accentColor: Color = Color(0xFF38BDF8),
    content: @Composable () -> Unit
) {
    val scheme = darkColorScheme(
        primary = accentColor,
        background = Color(0xFF090B10),
        surface = Color(0xFF111622),
        onBackground = Color(0xFFF8FAFC),
        onSurface = Color(0xFFF8FAFC),
        onSurfaceVariant = Color(0xFF94A3B8)
    )

    MaterialTheme(
        colorScheme = scheme,
        content = content
    )
}
