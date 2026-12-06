package com.pulse.musicplayer.ui.theme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.pulse.musicplayer.data.preferences.ThemeMode
// Pulse brand palette: deep violet + magenta on rich near-black (dark) / soft lavender-white (light)
val VioletPrimary = Color(0xFF7C4DFF)
val VioletPrimaryDark = Color(0xFFB79CFF)
val MagentaSecondary = Color(0xFFFF4D8D)
val MagentaSecondaryDark = Color(0xFFFF8FBC)
val DarkBg = Color(0xFF12101A)
val DarkSurface = Color(0xFF1C1929)
val LightBg = Color(0xFFF7F4FF)
private val DarkColors = darkColorScheme(
    primary = VioletPrimaryDark, secondary = MagentaSecondaryDark, tertiary = Color(0xFF6EE7D8),
    background = DarkBg, surface = DarkSurface, surfaceVariant = Color(0xFF2A2540),
    primaryContainer = Color(0xFF372B5E), onPrimaryContainer = Color(0xFFE4DCFF),
    secondaryContainer = Color(0xFF5E2440), onSecondaryContainer = Color(0xFFFFD9E8)
)
private val LightColors = lightColorScheme(
    primary = VioletPrimary, secondary = MagentaSecondary, tertiary = Color(0xFF00897B),
    background = LightBg, surface = Color(0xFFFFFFFF), surfaceVariant = Color(0xFFE9E2FF),
    primaryContainer = Color(0xFFE4DCFF), onPrimaryContainer = Color(0xFF2A1A5E),
    secondaryContainer = Color(0xFFFFD9E8), onSecondaryContainer = Color(0xFF5E1030)
)
@Composable fun PulseTheme(mode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = when(mode){ ThemeMode.DARK->true; ThemeMode.LIGHT->false; ThemeMode.SYSTEM->isSystemInDarkTheme() }
    MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, typography = Typography(), content = content)
}
