package com.pulse.musicplayer.ui.theme
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.pulse.musicplayer.data.preferences.ThemeMode
val Purple40 = Color(0xFF6750A4); val Purple80 = Color(0xFFD0BCFF); val Pink40 = Color(0xFF7D5260); val Pink80 = Color(0xFFEFB8C8)
private val DarkColors = darkColorScheme(primary = Purple80, secondary = Pink80)
private val LightColors = lightColorScheme(primary = Purple40, secondary = Pink40)
@Composable fun PulseTheme(mode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = when(mode){ ThemeMode.DARK->true; ThemeMode.LIGHT->false; ThemeMode.SYSTEM->isSystemInDarkTheme() }
    val context = LocalContext.current
    val colors = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) { if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context) } else if (dark) DarkColors else LightColors
    MaterialTheme(colorScheme = colors, typography = Typography(), content = content)
}
