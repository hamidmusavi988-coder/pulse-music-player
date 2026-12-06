package com.pulse.musicplayer.ui.components
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pulse.musicplayer.ui.viewmodel.PlayerUiState
@Composable fun MiniPlayer(state: PlayerUiState, onOpen: () -> Unit, onToggle: () -> Unit, onNext: () -> Unit) {
    val song = state.currentSong ?: return
    Surface(tonalElevation = 3.dp, modifier = Modifier.fillMaxWidth().clickable { onOpen() }) {
        Column {
            LinearProgressIndicator(progress = { if (state.durationMs>0) state.positionMs.toFloat()/state.durationMs else 0f }, modifier = Modifier.fillMaxWidth())
            Row(Modifier.padding(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                AsyncImage(song.albumArtUri, null, Modifier.size(48.dp)); Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) { Text(song.title, maxLines = 1); Text(song.artist, style = MaterialTheme.typography.bodySmall, maxLines = 1) }
                IconButton(onClick = onToggle) { Icon(if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play/Pause") }
                IconButton(onClick = onNext) { Icon(Icons.Default.SkipNext, "Next") }
            }
        }
    }
}
