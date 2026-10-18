package com.vangaribhai.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Obsidian = Color(0xFF090D0C)
val ElevatedSurface = Color(0xFF111917)
val Emerald = Color(0xFF10B981)
val Mint = Color(0xFF34D399)
val TrustCyan = Color(0xFF38BDF8)
val Amber = Color(0xFFF59E0B)
val Slate = Color(0xFF94A3B8)

private val VangariColors = darkColorScheme(
    primary = Emerald,
    onPrimary = Obsidian,
    primaryContainer = Color(0xFF064E3B),
    onPrimaryContainer = Mint,
    secondary = TrustCyan,
    onSecondary = Obsidian,
    background = Obsidian,
    onBackground = Color(0xFFF8FAFC),
    surface = Obsidian,
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = ElevatedSurface,
    onSurfaceVariant = Slate,
)

@Composable
fun VangariBhaiTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VangariColors, content = content)
}

