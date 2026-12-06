package com.pulse.musicplayer.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pulse.musicplayer.equalizer.EqualizerManager
import com.pulse.musicplayer.ui.viewmodel.PlayerViewModel
@Composable fun EqualizerScreen(vm: PlayerViewModel) {
    val state by vm.state.collectAsState()
    val manager = remember(state.audioSessionId) { if (state.audioSessionId != 0) EqualizerManager(state.audioSessionId) else null }
    DisposableEffect(manager) { onDispose { manager?.release() } }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Equalizer", style = MaterialTheme.typography.headlineMedium); Spacer(Modifier.height(8.dp))
        if (manager == null) { Text("Start playback first — the equalizer attaches to the player's audio session."); return@Column }
        var enabled by remember { mutableStateOf(true) }
        Row { Switch(enabled, { enabled=it; manager.setEnabled(it) }); Text(" Enabled", Modifier.padding(top=10.dp)) }
        val (min, max) = manager.getBandRange()
        for (b in 0 until manager.bandCount) {
            val band = b.toShort(); var level by remember(band) { mutableFloatStateOf(manager.getBandLevel(band).toFloat()) }
            Text("${manager.getCenterFreq(band)/1000} Hz")
            Slider(value = level, onValueChange = { level=it; manager.setBandLevel(band, it.toInt().toShort()) }, valueRange = min.toFloat()..max.toFloat())
        }
        Text("Presets"); Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) { manager.presets().take(6).forEachIndexed { i, name -> AssistChip(onClick = { manager.usePreset(i.toShort()) }, label = { Text(name) }) } }
        var bass by remember { mutableFloatStateOf(manager.getBassBoost().toFloat()) }
        Text("Bass Boost"); Slider(value = bass, onValueChange = { bass=it; manager.setBassBoost(it.toInt().toShort()) }, valueRange = 0f..1000f)
    }
}
