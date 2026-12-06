package com.pulse.musicplayer.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pulse.musicplayer.ui.components.SongItem
import com.pulse.musicplayer.ui.viewmodel.PlayerViewModel
@Composable fun FavoritesScreen(vm: PlayerViewModel, onSongClick: () -> Unit = {}) {
    val state by vm.state.collectAsState(); val favs = state.songs.filter { it.id in state.favorites }
    Column(Modifier.fillMaxSize()) { Text("Favorites", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(16.dp))
        if (favs.isEmpty()) Text("Tap the heart on any song to add it here.", Modifier.padding(16.dp))
        else LazyColumn { items(favs) { s -> SongItem(s, state.currentSong?.id==s.id, true, { vm.playSong(s, favs); onSongClick() }, { vm.toggleFavorite(s) }) } } }
}
