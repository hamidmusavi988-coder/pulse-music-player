package com.pulse.musicplayer.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pulse.musicplayer.data.model.RepeatMode
import com.pulse.musicplayer.data.model.Song
import com.pulse.musicplayer.ui.components.SongItem
import com.pulse.musicplayer.ui.viewmodel.PlayerViewModel
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun NowPlayingScreen(vm: PlayerViewModel) {
    val state by vm.state.collectAsState(); val song = state.currentSong
    var showQueue by remember { mutableStateOf(false) }; var showTimer by remember { mutableStateOf(false) }; var showLyrics by remember { mutableStateOf(false) }
    if (song == null) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Nothing playing — pick a song from Library") }; return }
    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        AsyncImage(song.albumArtUri, null, Modifier.size(280.dp))
        Spacer(Modifier.height(16.dp)); Text(song.title, style = MaterialTheme.typography.headlineSmall); Text(song.artist, style = MaterialTheme.typography.bodyLarge); Text(song.album, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        var sliderPos by remember(state.positionMs) { mutableFloatStateOf(state.positionMs.toFloat()) }
        Slider(value = sliderPos, onValueChange = { sliderPos = it }, onValueChangeFinished = { vm.seekTo(sliderPos.toLong()) }, valueRange = 0f..state.durationMs.toFloat().coerceAtLeast(1f))
        Row(Modifier.fillMaxWidth()) { Text(Song.formatDuration(state.positionMs), Modifier.weight(1f)); Text(Song.formatDuration(state.durationMs)) }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { vm.toggleShuffle() }) { Icon(Icons.Default.Shuffle, "Shuffle", tint = if (state.shuffle) MaterialTheme.colorScheme.primary else LocalContentColor.current) }
            IconButton(onClick = { vm.previous() }) { Icon(Icons.Default.SkipPrevious, "Previous") }
            FilledIconButton(onClick = { vm.togglePlayPause() }, Modifier.size(64.dp)) { Icon(if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play/Pause") }
            IconButton(onClick = { vm.next() }) { Icon(Icons.Default.SkipNext, "Next") }
            IconButton(onClick = { vm.cycleRepeat() }) { Icon(if (state.repeatMode==RepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat, "Repeat: ${state.repeatMode}") }
        }
        Row {
            IconButton(onClick = { vm.toggleFavorite(song) }) { Icon(if (song.id in state.favorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder, "Favorite") }
            IconButton(onClick = { showLyrics = !showLyrics }) { Icon(Icons.Default.Lyrics, "Lyrics") }
            IconButton(onClick = { showTimer = true }) { Icon(Icons.Default.Timer, "Sleep timer") }
            IconButton(onClick = { showQueue = true }) { Icon(Icons.Default.QueueMusic, "Queue") }
        }
        Text("Speed: ${state.speed}x")
        Slider(value = state.speed, onValueChange = { vm.setSpeed(it) }, valueRange = 0.5f..2f, steps = 5)
        state.sleepTimerRemainingMs?.let { Text("Sleep timer: ${Song.formatDuration(it)} remaining"); TextButton(onClick = { vm.cancelSleepTimer() }) { Text("Cancel timer") } }
        if (showLyrics) LyricsView(state.lyrics, state.positionMs)
    }
    if (showTimer) AlertDialog(onDismissRequest = { showTimer = false }, title = { Text("Sleep Timer") }, text = { Column { listOf(5,10,15,30,45,60).forEach { m -> TextButton(onClick = { vm.setSleepTimer(m); showTimer = false }) { Text("$m minutes") } } } }, confirmButton = { TextButton(onClick = { showTimer = false }) { Text("Close") } })
    if (showQueue) ModalBottomSheet(onDismissRequest = { showQueue = false }) { Text("Queue", Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge); LazyColumn { items(state.queue) { s -> SongItem(s, s.id==song.id, s.id in state.favorites, { vm.playSong(s, state.queue) }, { vm.toggleFavorite(s) }) } } }
}
