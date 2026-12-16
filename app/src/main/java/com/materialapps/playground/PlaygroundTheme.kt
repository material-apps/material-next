package com.materialapps.playground

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

/**
 * Material 3 Expressive theme on stock token values. Light and dark follow the system setting,
 * typography and shapes stay on the Material defaults (Roboto), and no dynamic color or custom
 * palette is applied so components render exactly as the spec defines them.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlaygroundTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialExpressiveTheme(
        colorScheme = if (darkTheme) darkColorScheme() else lightColorScheme(),
        content = content,
    )
}
