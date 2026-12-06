package com.pulse.musicplayer.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pulse.musicplayer.ui.components.SongItem
import com.pulse.musicplayer.ui.viewmodel.PlayerViewModel
@Composable fun PlaylistsScreen(vm: PlayerViewModel) {
    val playlists by vm.playlists.collectAsState(); val state by vm.state.collectAsState()
    var showCreate by remember { mutableStateOf(false) }; var name by remember { mutableStateOf("") }
    var renameId by remember { mutableStateOf<Long?>(null) }; var renameText by remember { mutableStateOf("") }
    var selectedId by remember { mutableStateOf<Long?>(null) }; var showAdd by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row { Text("Playlists", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f)); FloatingActionButton(onClick = { showCreate = true }) { Icon(Icons.Default.Add, "Create") } }
        Spacer(Modifier.height(12.dp))
        LazyColumn { items(playlists) { pw ->
            ListItem(headlineContent = { Text(pw.playlist.name) }, supportingContent = { Text("${pw.songCount} songs") },
                trailingContent = { Row { IconButton(onClick = { renameId = pw.playlist.id; renameText = pw.playlist.name }) { Icon(Icons.Default.Edit, "Rename") }; IconButton(onClick = { vm.deletePlaylist(pw.playlist.id) }) { Icon(Icons.Default.Delete, "Delete") } } },
                modifier = Modifier.fillMaxWidth())
            Row { TextButton(onClick = { selectedId = pw.playlist.id; showAdd = true }) { Text("Add songs") }; TextButton(onClick = { selectedId = if (selectedId==pw.playlist.id) null else pw.playlist.id }) { Text(if (selectedId==pw.playlist.id) "Hide songs" else "View songs") } }
            if (selectedId == pw.playlist.id) {
                val ids by vm.observePlaylistSongs(pw.playlist.id).collectAsState(initial = emptyList())
                val songs = ids.mapNotNull { id -> state.songs.firstOrNull { it.id == id } }
                if (songs.isEmpty()) Text("No songs yet", Modifier.padding(start = 16.dp))
                songs.forEach { s -> Row { Box(Modifier.weight(1f)) { SongItem(s, state.currentSong?.id==s.id, s.id in state.favorites, { vm.playSong(s, songs) }, { vm.toggleFavorite(s) }) }; IconButton(onClick = { vm.removeFromPlaylist(pw.playlist.id, s) }) { Icon(Icons.Default.Delete, "Remove") } } }
            }
        } }
    }
    if (showCreate) AlertDialog(onDismissRequest = { showCreate=false }, title = { Text("New Playlist") }, text = { OutlinedTextField(name, { name=it }, label = { Text("Name") }) }, confirmButton = { TextButton(onClick = { if(name.isNotBlank()){ vm.createPlaylist(name); name=""; showCreate=false } }) { Text("Create") } }, dismissButton = { TextButton(onClick={showCreate=false}){Text("Cancel")} })
    if (renameId != null) AlertDialog(onDismissRequest = { renameId=null }, title = { Text("Rename Playlist") }, text = { OutlinedTextField(renameText, { renameText=it }) }, confirmButton = { TextButton(onClick = { vm.renamePlaylist(renameId!!, renameText); renameId=null }) { Text("Save") } }, dismissButton = { TextButton(onClick={renameId=null}){Text("Cancel")} })
    if (showAdd && selectedId != null) AlertDialog(onDismissRequest = { showAdd=false }, title = { Text("Add Songs") }, text = { LazyColumn(Modifier.heightIn(max=400.dp)) { items(state.songs) { s -> ListItem(headlineContent={Text(s.title)}, supportingContent={Text(s.artist)}, trailingContent={ IconButton(onClick={ vm.addToPlaylist(selectedId!!, s) }){ Icon(Icons.Default.Add, "Add") } }) } } }, confirmButton = { TextButton(onClick={showAdd=false}){Text("Done")} })
}
