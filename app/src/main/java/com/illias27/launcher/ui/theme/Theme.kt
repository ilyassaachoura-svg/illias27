package com.illias27.launcher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

data class CristalThemeSpec(
    val id: String,
    val label: String,
    val backgroundBrush: Brush,
    val accent: Color
)

val CristalThemes = listOf(
    CristalThemeSpec(
        id = "aurore",
        label = "Aurore",
        backgroundBrush = Brush.linearGradient(
            listOf(Color(0xFF0F172A), Color(0xFF312E81), Color(0xFF0C4A6E), Color(0xFF701A75))
        ),
        accent = Color(0xFF38BDF8)
    ),
    CristalThemeSpec(
        id = "ocean",
        label = "Océan",
        backgroundBrush = Brush.linearGradient(
            listOf(Color(0xFF020617), Color(0xFF0B2545), Color(0xFF0E7490), Color(0xFF1D4ED8))
        ),
        accent = Color(0xFF22D3EE)
    ),
    CristalThemeSpec(
        id = "solaire",
        label = "Solaire",
        backgroundBrush = Brush.linearGradient(
            listOf(Color(0xFF271024), Color(0xFF7C2D12), Color(0xFFBE123C), Color(0xFF1E1B4B))
        ),
        accent = Color(0xFFFBBF24)
    ),
    CristalThemeSpec(
        id = "nuit",
        label = "Nuit",
        backgroundBrush = Brush.linearGradient(
            listOf(Color(0xFF020617), Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF064E3B))
        ),
        accent = Color(0xFF34D399)
    )
)

fun themeById(id: String): CristalThemeSpec =
    CristalThemes.firstOrNull { it.id == id } ?: CristalThemes.first()

val GlassSurface = Color.White.copy(alpha = 0.14f)
val GlassBorder = Color.White.copy(alpha = 0.28f)
val GlassDarkSurface = Color(0xFF0B1220).copy(alpha = 0.80f)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF38BDF8),
    secondary = Color(0xFFA78BFA),
    background = Color(0xFF090D16),
    surface = Color(0xFF111827),
    onPrimary = Color.White,
    onBackground = Color.White,
    onSurface = Color.White
)

@Composable
fun Illias27Theme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
