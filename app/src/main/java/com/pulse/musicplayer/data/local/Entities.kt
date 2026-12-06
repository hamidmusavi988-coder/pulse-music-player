package com.pulse.musicplayer.data.local
import androidx.room.*
@Entity(tableName = "playlists")
data class PlaylistEntity(@PrimaryKey(autoGenerate = true) val id: Long = 0, val name: String, val createdAt: Long = System.currentTimeMillis())
@Entity(tableName = "playlist_songs", primaryKeys = ["playlistId", "songId"],
    foreignKeys = [ForeignKey(entity = PlaylistEntity::class, parentColumns = ["id"], childColumns = ["playlistId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("songId")])
data class PlaylistSongCrossRef(val playlistId: Long, val songId: Long, val position: Int = 0)
@Entity(tableName = "favorites")
data class FavoriteEntity(@PrimaryKey val songId: Long, val addedAt: Long = System.currentTimeMillis())
@Entity(tableName = "recently_played")
data class RecentEntity(@PrimaryKey val songId: Long, val playedAt: Long = System.currentTimeMillis())
data class PlaylistWithCount(@Embedded val playlist: PlaylistEntity, @ColumnInfo(name = "songCount") val songCount: Int)
