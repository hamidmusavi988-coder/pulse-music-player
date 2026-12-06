package com.pulse.musicplayer.data.model
import android.net.Uri
data class Song(
    val id: Long, val title: String, val artist: String, val album: String,
    val albumId: Long, val durationMs: Long, val uri: Uri, val path: String,
    val dateAddedSec: Long, val track: Int = 0, val sizeBytes: Long = 0
) {
    val albumArtUri: Uri get() = Uri.parse("content://media/external/audio/albumart/$albumId")
    val durationText: String get() = formatDuration(durationMs)
    companion object { fun formatDuration(ms: Long): String { val s = ms/1000; return "%d:%02d".format(s/60, s%60) } }
}
enum class SortOrder { TITLE, ARTIST, ALBUM, DURATION, DATE_ADDED }
enum class RepeatMode { OFF, ALL, ONE }
