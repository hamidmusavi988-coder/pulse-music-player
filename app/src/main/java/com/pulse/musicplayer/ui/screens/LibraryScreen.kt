package com.pulse.musicplayer.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pulse.musicplayer.data.model.SortOrder
import com.pulse.musicplayer.ui.components.SongItem
import com.pulse.musicplayer.ui.viewmodel.PlayerViewModel
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun LibraryScreen(vm: PlayerViewModel, onSongClick: () -> Unit) {
    val state by vm.state.collectAsState(); var sortMenu by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        Text("Library", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(16.dp))
        OutlinedTextField(state.searchQuery, { vm.setSearch(it) }, Modifier.fillMaxWidth().padding(horizontal = 16.dp), placeholder = { Text("Search title, artist, album") }, leadingIcon = { Icon(Icons.Default.Search, null) }, singleLine = true)
        Row(Modifier.padding(8.dp)) {
            Text("${state.songs.size} songs", Modifier.weight(1f).padding(8.dp))
            Box { IconButton(onClick = { sortMenu = true }) { Icon(Icons.Default.Sort, "Sort") }
                DropdownMenu(sortMenu, { sortMenu = false }) { SortOrder.entries.forEach { o -> DropdownMenuItem(text = { Text(o.name.replace('_',' ')) }, onClick = { vm.setSort(o); sortMenu = false }) } } }
        }
        if (state.recentSongs.isNotEmpty()) { Text("Recently Played", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
            LazyColumn(Modifier.heightIn(max = 160.dp)) { items(state.recentSongs.take(5)) { s -> SongItem(s, state.currentSong?.id==s.id, s.id in state.favorites, { vm.playSong(s, state.recentSongs); onSongClick() }, { vm.toggleFavorite(s) }) } }
            HorizontalDivider() }
        if (state.isLoading) { CircularProgressIndicator(Modifier.padding(24.dp)) }
        else if (state.songs.isEmpty()) { Text("No songs found. Grant audio permission and add music to your device.", Modifier.padding(16.dp)) }
        else LazyColumn { items(state.songs, key = { it.id }) { s -> SongItem(s, state.currentSong?.id==s.id, s.id in state.favorites, { vm.playSong(s); onSongClick() }, { vm.toggleFavorite(s) }) } }
    }
}
