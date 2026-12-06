package com.pulse.musicplayer.data.local
import androidx.room.*
import kotlinx.coroutines.flow.Flow
@Dao interface PlaylistDao {
    @Query("SELECT p.*, COUNT(ps.songId) AS songCount FROM playlists p LEFT JOIN playlist_songs ps ON ps.playlistId=p.id GROUP BY p.id ORDER BY p.createdAt DESC")
    fun observePlaylists(): Flow<List<PlaylistWithCount>>
    @Insert suspend fun insert(p: PlaylistEntity): Long
    @Query("UPDATE playlists SET name=:name WHERE id=:id") suspend fun rename(id: Long, name: String)
    @Query("DELETE FROM playlists WHERE id=:id") suspend fun deleteById(id: Long)
    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun addSong(ref: PlaylistSongCrossRef)
    @Query("DELETE FROM playlist_songs WHERE playlistId=:pid AND songId=:sid") suspend fun removeSong(pid: Long, sid: Long)
    @Query("SELECT songId FROM playlist_songs WHERE playlistId=:pid ORDER BY position ASC") fun observeSongIds(pid: Long): Flow<List<Long>>
    @Query("SELECT COALESCE(MAX(position),-1) FROM playlist_songs WHERE playlistId=:pid") suspend fun maxPosition(pid: Long): Int
}
@Dao interface FavoriteDao {
    @Query("SELECT songId FROM favorites ORDER BY addedAt DESC") fun observeIds(): Flow<List<Long>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun add(f: FavoriteEntity)
    @Query("DELETE FROM favorites WHERE songId=:id") suspend fun remove(id: Long)
    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE songId=:id)") suspend fun isFavorite(id: Long): Boolean
}
@Dao interface RecentDao {
    @Query("SELECT songId FROM recently_played ORDER BY playedAt DESC LIMIT 50") fun observeIds(): Flow<List<Long>>
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun add(r: RecentEntity)
    @Query("DELETE FROM recently_played WHERE songId NOT IN (SELECT songId FROM recently_played ORDER BY playedAt DESC LIMIT 50)") suspend fun trim()
}
