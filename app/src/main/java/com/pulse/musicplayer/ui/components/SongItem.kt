package com.pulse.musicplayer.ui.components
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pulse.musicplayer.data.model.Song
@Composable fun SongItem(song: Song, isCurrent: Boolean, isFavorite: Boolean, onClick: () -> Unit, onFavorite: () -> Unit, onLongClick: (() -> Unit)? = null) {
    ListItem(
        headlineContent = { Text(song.title, color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface) },
        supportingContent = { Text("${song.artist} • ${song.album}") },
        trailingContent = { Row { Text(song.durationText); IconButton(onClick = onFavorite) { Icon(if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Favorite") } } },
        leadingContent = { AsyncImage(model = song.albumArtUri, contentDescription = null, modifier = Modifier.size(48.dp)) },
        modifier = Modifier.clickable { onClick() }
    )
}
@Composable fun formatTime(ms: Long): String = Song.formatDuration(ms)
