package com.pulse.musicplayer.ui.screens
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.pulse.musicplayer.lyrics.LrcParser
import com.pulse.musicplayer.lyrics.LyricLine
@Composable fun LyricsView(lines: List<LyricLine>, positionMs: Long) {
    if (lines.isEmpty()) { Text("No lyrics found. Place a .lrc file with the same name next to the audio file.", Modifier.padding(16.dp)); return }
    val current = LrcParser.currentIndex(lines, positionMs)
    val listState = rememberLazyListState()
    LaunchedEffect(current) { if (current >= 0) listState.animateScrollToItem(current) }
    LazyColumn(state = listState, modifier = Modifier.fillMaxWidth().heightIn(max = 300.dp)) {
        itemsIndexed(lines) { i, line ->
            Text(line.text.ifBlank { "♪" }, style = if (i==current) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
                color = if (i==current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp))
        }
    }
}
