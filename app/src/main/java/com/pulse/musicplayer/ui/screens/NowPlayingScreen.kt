package com.pulse.musicplayer.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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
    val gradient = Brush.verticalGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.background, MaterialTheme.colorScheme.background))
    Box(Modifier.fillMaxSize().background(gradient)) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(12.dp))
            Surface(shape = RoundedCornerShape(32.dp), tonalElevation = 8.dp, shadowElevation = 16.dp) {
                AsyncImage(song.albumArtUri, null, Modifier.size(300.dp).clip(RoundedCornerShape(32.dp)))
            }
            Spacer(Modifier.height(24.dp))
            Text(song.title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(4.dp))
            Text(song.artist, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary, textAlign = TextAlign.Center)
            Text(song.album, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
            Spacer(Modifier.height(16.dp))
            var sliderPos by remember(state.positionMs) { mutableFloatStateOf(state.positionMs.toFloat()) }
            Slider(value = sliderPos, onValueChange = { sliderPos = it }, onValueChangeFinished = { vm.seekTo(sliderPos.toLong()) }, valueRange = 0f..state.durationMs.toFloat().coerceAtLeast(1f),
                colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primary, activeTrackColor = MaterialTheme.colorScheme.primary, inactiveTrackColor = MaterialTheme.colorScheme.primaryContainer))
            Row(Modifier.fillMaxWidth()) { Text(Song.formatDuration(state.positionMs), Modifier.weight(1f), style = MaterialTheme.typography.labelMedium); Text(Song.formatDuration(state.durationMs), style = MaterialTheme.typography.labelMedium) }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = { vm.toggleShuffle() }) { Icon(Icons.Default.Shuffle, "Shuffle", tint = if (state.shuffle) MaterialTheme.colorScheme.secondary else LocalContentColor.current) }
                IconButton(onClick = { vm.previous() }, Modifier.size(52.dp)) { Icon(Icons.Default.SkipPrevious, "Previous", Modifier.size(34.dp)) }
                FilledIconButton(onClick = { vm.togglePlayPause() }, Modifier.size(76.dp), colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary)) { Icon(if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow, "Play/Pause", Modifier.size(38.dp)) }
                IconButton(onClick = { vm.next() }, Modifier.size(52.dp)) { Icon(Icons.Default.SkipNext, "Next", Modifier.size(34.dp)) }
                IconButton(onClick = { vm.cycleRepeat() }) { Icon(if (state.repeatMode==RepeatMode.ONE) Icons.Default.RepeatOne else Icons.Default.Repeat, "Repeat: ${state.repeatMode}", tint = if (state.repeatMode!=RepeatMode.OFF) MaterialTheme.colorScheme.secondary else LocalContentColor.current) }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AssistChip(onClick = { vm.toggleFavorite(song) }, label = { Text(if (song.id in state.favorites) "Favorited" else "Favorite") }, leadingIcon = { Icon(if (song.id in state.favorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder, null, tint = MaterialTheme.colorScheme.secondary) })
                AssistChip(onClick = { showLyrics = !showLyrics }, label = { Text("Lyrics") }, leadingIcon = { Icon(Icons.Default.Lyrics, null) })
                AssistChip(onClick = { showTimer = true }, label = { Text("Timer") }, leadingIcon = { Icon(Icons.Default.Timer, null) })
                AssistChip(onClick = { showQueue = true }, label = { Text("Queue") }, leadingIcon = { Icon(Icons.Default.QueueMusic, null) })
            }
            Spacer(Modifier.height(14.dp))
            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Text("Playback speed · ${state.speed}x", style = MaterialTheme.typography.labelLarge)
                    Slider(value = state.speed, onValueChange = { vm.setSpeed(it) }, valueRange = 0.5f..2f, steps = 5)
                }
            }
            state.sleepTimerRemainingMs?.let { Text("Sleep timer: ${Song.formatDuration(it)} remaining", Modifier.padding(top = 10.dp)); TextButton(onClick = { vm.cancelSleepTimer() }) { Text("Cancel timer") } }
            if (showLyrics) { Spacer(Modifier.height(8.dp)); LyricsView(state.lyrics, state.positionMs) }
            Spacer(Modifier.height(16.dp))
        }
    }
    if (showTimer) AlertDialog(onDismissRequest = { showTimer = false }, title = { Text("Sleep Timer") }, text = { Column { listOf(5,10,15,30,45,60).forEach { m -> TextButton(onClick = { vm.setSleepTimer(m); showTimer = false }) { Text("$m minutes") } } } }, confirmButton = { TextButton(onClick = { showTimer = false }) { Text("Close") } })
    if (showQueue) ModalBottomSheet(onDismissRequest = { showQueue = false }) { Text("Queue", Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge); LazyColumn { items(state.queue) { s -> SongItem(s, s.id==song.id, s.id in state.favorites, { vm.playSong(s, state.queue) }, { vm.toggleFavorite(s) }) } } }
}
