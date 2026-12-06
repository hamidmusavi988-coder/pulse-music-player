package com.pulse.musicplayer.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pulse.musicplayer.data.preferences.ThemeMode
import com.pulse.musicplayer.ui.viewmodel.PlayerViewModel
import kotlinx.coroutines.launch
@Composable fun SettingsScreen(vm: PlayerViewModel) {
    val settings by vm.prefs.settings.collectAsState(initial = null); val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Settings", style = MaterialTheme.typography.headlineMedium); Spacer(Modifier.height(16.dp))
        Text("Theme", style = MaterialTheme.typography.titleMedium)
        ThemeMode.entries.forEach { mode -> Row { RadioButton(selected = settings?.themeMode==mode, onClick = { scope.launch { vm.prefs.setTheme(mode) } }); Text(mode.name.lowercase().replaceFirstChar { it.uppercase() }, Modifier.padding(top=12.dp)) } }
        Spacer(Modifier.height(16.dp)); Text("Gapless playback", style = MaterialTheme.typography.titleMedium)
        Row { Switch(checked = settings?.gapless ?: true, onCheckedChange = { v -> scope.launch { vm.prefs.setGapless(v) } }); Text(if (settings?.gapless==false) " Off" else " On", Modifier.padding(top=12.dp)) }
        Spacer(Modifier.height(16.dp)); Text("Default playback speed: ${settings?.playbackSpeed ?: 1f}x")
        Text("About: Pulse Music Player 1.0.0 — Kotlin, Compose Material3, Media3 ExoPlayer.", Modifier.padding(top=24.dp))
    }
}
