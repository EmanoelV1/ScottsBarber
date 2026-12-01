package com.example.scottsbarber.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = CorBrancoDestaque,
    secondary = CorVinho,
    background = CorFundoEscuro,
    surface = CorCardEscuro,
    onPrimary = CorVinho,
    onBackground = CorBrancoDestaque,
    onSurface = CorBrancoDestaque
)

@Composable
fun ScottsBarberTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        content = content
    )
}