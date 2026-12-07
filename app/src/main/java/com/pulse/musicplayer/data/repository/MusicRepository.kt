package com.pulse.musicplayer.data.repository
import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.pulse.musicplayer.data.model.Song
import com.pulse.musicplayer.data.model.SortOrder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
class MusicRepository(private val context: Context) {
    suspend fun loadSongs(): List<Song> = withContext(Dispatchers.IO) {
        val songs = mutableListOf<Song>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID, MediaStore.Audio.Media.TITLE, MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM, MediaStore.Audio.Media.ALBUM_ID, MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA, MediaStore.Audio.Media.DATE_ADDED, MediaStore.Audio.Media.TRACK,
            MediaStore.Audio.Media.SIZE)
        // Only real music the user chose to keep: skip ringtones/notifications/alarms and
        // very short clips (YouTube Shorts audio, voice notes, sound effects) under 30s.
        // Duration 0 = metadata missing; keep those rather than hiding real songs.
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0" +
            " AND ${MediaStore.Audio.Media.IS_RINGTONE} = 0" +
            " AND ${MediaStore.Audio.Media.IS_NOTIFICATION} = 0" +
            " AND ${MediaStore.Audio.Media.IS_ALARM} = 0" +
            " AND (${MediaStore.Audio.Media.DURATION} >= 30000 OR ${MediaStore.Audio.Media.DURATION} = 0)"
        context.contentResolver.query(collection, projection, selection, null, "${MediaStore.Audio.Media.TITLE} ASC")?.use { c ->
            val idI = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val albumIdI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
            val durI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val dateI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
            val trackI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TRACK)
            val sizeI = c.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            while (c.moveToNext()) {
                val id = c.getLong(idI)
                songs += Song(id, c.getString(titleI) ?: "Unknown", c.getString(artistI) ?: "Unknown Artist",
                    c.getString(albumI) ?: "Unknown Album", c.getLong(albumIdI), c.getLong(durI),
                    ContentUris.withAppendedId(collection, id), c.getString(dataI) ?: "", c.getLong(dateI), c.getInt(trackI), c.getLong(sizeI))
            }
        }
        songs
    }
    fun sortSongs(songs: List<Song>, order: SortOrder): List<Song> = when (order) {
        SortOrder.TITLE -> songs.sortedBy { it.title.lowercase() }
        SortOrder.ARTIST -> songs.sortedBy { it.artist.lowercase() }
        SortOrder.ALBUM -> songs.sortedBy { it.album.lowercase() }
        SortOrder.DURATION -> songs.sortedBy { it.durationMs }
        SortOrder.DATE_ADDED -> songs.sortedByDescending { it.dateAddedSec }
    }
    fun search(songs: List<Song>, q: String): List<Song> {
        if (q.isBlank()) return songs
        val needle = q.trim().lowercase()
        return songs.filter { it.title.lowercase().contains(needle) || it.artist.lowercase().contains(needle) || it.album.lowercase().contains(needle) }
    }
}
