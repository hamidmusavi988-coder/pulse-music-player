package com.pulse.musicplayer.ui.screens
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pulse.musicplayer.ui.components.SongItem
import com.pulse.musicplayer.ui.viewmodel.PlayerViewModel
@Composable fun PlaylistsScreen(vm: PlayerViewModel) {
    val playlists by vm.playlists.collectAsState(); val state by vm.state.collectAsState()
    var showCreate by remember { mutableStateOf(false) }; var name by remember { mutableStateOf("") }
    var renameId by remember { mutableStateOf<Long?>(null) }; var renameText by remember { mutableStateOf("") }
    var selectedId by remember { mutableStateOf<Long?>(null) }; var showAdd by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxWidth().background(Brush.horizontalGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.secondaryContainer))).padding(20.dp)) {
                Column {
                    Text("Your Playlists", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    Text("${playlists.size} playlists · the first one is your media-panel default", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            if (playlists.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.QueueMusic, null, Modifier.size(56.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(10.dp))
                        Text("No playlists yet", style = MaterialTheme.typography.titleMedium)
                        Text("Tap + New to create your first one", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            LazyColumn(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) { items(playlists) { pw ->
                val ids by vm.observePlaylistSongs(pw.playlist.id).collectAsState(initial = emptyList())
                val songs = ids.mapNotNull { id -> state.songs.firstOrNull { it.id == id } }
                val expanded = selectedId == pw.playlist.id
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = if (expanded) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(Modifier.padding(14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val cover = songs.firstOrNull()?.albumArtUri
                            if (cover != null) AsyncImage(cover, null, Modifier.size(58.dp).clip(RoundedCornerShape(14.dp)))
                            else Surface(Modifier.size(58.dp), shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primary) { Box(contentAlignment = Alignment.Center) { Icon(Icons.Default.QueueMusic, null, tint = MaterialTheme.colorScheme.onPrimary) } }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(pw.playlist.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text("${pw.songCount} songs", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            FilledIconButton(
                                onClick = { if (songs.isNotEmpty()) vm.playSong(songs.first(), songs) },
                                enabled = songs.isNotEmpty(),
                                colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary)
                            ) { Icon(Icons.Default.PlayArrow, "Play playlist") }
                        }
                        Row {
                            TextButton(onClick = { selectedId = pw.playlist.id; showAdd = true }) { Text("Add songs") }
                            TextButton(onClick = { selectedId = if (expanded) null else pw.playlist.id }) { Text(if (expanded) "Hide songs" else "View songs") }
                            Spacer(Modifier.weight(1f))
                            IconButton(onClick = { renameId = pw.playlist.id; renameText = pw.playlist.name }) { Icon(Icons.Default.Edit, "Rename") }
                            IconButton(onClick = { vm.deletePlaylist(pw.playlist.id) }) { Icon(Icons.Default.Delete, "Delete") }
                        }
                        if (expanded) {
                            if (songs.isEmpty()) Text("No songs yet — tap Add songs", Modifier.padding(start = 6.dp, bottom = 6.dp))
                            songs.forEach { s -> Row { Box(Modifier.weight(1f)) { SongItem(s, state.currentSong?.id==s.id, s.id in state.favorites, { vm.playSong(s, songs) }, { vm.toggleFavorite(s) }) }; IconButton(onClick = { vm.removeFromPlaylist(pw.playlist.id, s) }) { Icon(Icons.Default.Delete, "Remove") } } }
                        }
                    }
                }
            } }
        }
        ExtendedFloatingActionButton(
            onClick = { showCreate = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(18.dp),
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary
        ) { Icon(Icons.Default.Add, null); Spacer(Modifier.width(6.dp)); Text("New") }
    }
    if (showCreate) AlertDialog(onDismissRequest = { showCreate=false }, title = { Text("New Playlist") }, text = { OutlinedTextField(name, { name=it }, label = { Text("Name") }) }, confirmButton = { TextButton(onClick = { if(name.isNotBlank()){ vm.createPlaylist(name); name=""; showCreate=false } }) { Text("Create") } }, dismissButton = { TextButton(onClick={showCreate=false}){Text("Cancel")} })
    if (renameId != null) AlertDialog(onDismissRequest = { renameId=null }, title = { Text("Rename Playlist") }, text = { OutlinedTextField(renameText, { renameText=it }) }, confirmButton = { TextButton(onClick = { vm.renamePlaylist(renameId!!, renameText); renameId=null }) { Text("Save") } }, dismissButton = { TextButton(onClick={renameId=null}){Text("Cancel")} })
    if (showAdd && selectedId != null) AlertDialog(onDismissRequest = { showAdd=false }, title = { Text("Add Songs") }, text = { LazyColumn(Modifier.heightIn(max=400.dp)) { items(state.songs) { s -> ListItem(headlineContent={Text(s.title)}, supportingContent={Text(s.artist)}, trailingContent={ IconButton(onClick={ vm.addToPlaylist(selectedId!!, s) }){ Icon(Icons.Default.Add, "Add") } }) } } }, confirmButton = { TextButton(onClick={showAdd=false}){Text("Done")} })
}
