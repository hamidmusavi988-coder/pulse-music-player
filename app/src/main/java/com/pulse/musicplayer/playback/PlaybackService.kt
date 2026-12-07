package com.pulse.musicplayer.playback
import android.app.PendingIntent
import android.content.Intent
import android.media.AudioManager
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import com.pulse.musicplayer.MainActivity
import com.pulse.musicplayer.data.local.AppDatabase
import com.pulse.musicplayer.data.repository.MusicRepository
import java.util.concurrent.Executors
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
@UnstableApi
class PlaybackService : MediaSessionService() {
    companion object { @Volatile var currentAudioSessionId: Int = 0 }
    private val resumptionExecutor = MoreExecutors.listeningDecorator(Executors.newSingleThreadExecutor())
    private var mediaSession: MediaSession? = null
    lateinit var player: ExoPlayer private set
    override fun onCreate() {
        super.onCreate()
        val audioAttrs = AudioAttributes.Builder().setUsage(C.USAGE_MEDIA).setContentType(C.AUDIO_CONTENT_TYPE_MUSIC).build()
        player = ExoPlayer.Builder(this).setAudioAttributes(audioAttrs, true)
            .setHandleAudioBecomingNoisy(true).setWakeMode(C.WAKE_MODE_LOCAL).build()
        currentAudioSessionId = player.audioSessionId
        // Continuous playback by default: when the queue ends it loops back to the start
        // instead of stopping (user can still switch repeat off / one in the app).
        player.repeatMode = Player.REPEAT_MODE_ALL
        // Audio focus is handled by ExoPlayer via setAudioAttributes(..., handleAudioFocus=true);
        // becoming-noisy (headphones unplugged) pauses via setHandleAudioBecomingNoisy(true).
        // NOTE: deliberately no stopSelf() on STATE_ENDED — stopping the service kills the
        // media session Android needs for media-panel resumption, so Pulse vanished from
        // the output switcher. The system manages the service lifecycle for session apps.
        val intent = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        mediaSession = MediaSession.Builder(this, player).setSessionActivity(intent)
            .setCallback(object : MediaSession.Callback {
                // Lets Android's media panel (Quick Settings / lock screen / output switcher)
                // offer Pulse for resumption like Spotify: when the user taps play there,
                // the system asks the service for something to play without opening the app.
                override fun onPlaybackResumption(
                    session: MediaSession,
                    controller: MediaSession.ControllerInfo
                ): ListenableFuture<MediaSession.MediaItemsWithStartPosition> =
                    resumptionExecutor.submit<MediaSession.MediaItemsWithStartPosition> {
                        val repo = MusicRepository(this@PlaybackService)
                        val all = runBlocking { repo.loadSongs() }
                        val db = AppDatabase.get(this@PlaybackService)
                        // Default for media-panel resumption: the user's first playlist, in playlist order.
                        val playlistIds = runBlocking {
                            val firstPlaylist = db.playlistDao().observePlaylists().first().firstOrNull()
                            if (firstPlaylist != null) db.playlistDao().observeSongIds(firstPlaylist.playlist.id).first() else emptyList()
                        }
                        val playlistSongs = playlistIds.mapNotNull { id -> all.firstOrNull { it.id == id } }
                        val recentIds = runBlocking { db.recentDao().observeIds().first() }
                        val recentSongs = recentIds.mapNotNull { id -> all.firstOrNull { it.id == id } }
                        val ordered = playlistSongs.ifEmpty { recentSongs }.ifEmpty { all }
                        val items = ordered.map { s ->
                            MediaItem.Builder().setMediaId(s.id.toString()).setUri(s.uri)
                                .setMediaMetadata(
                                    MediaMetadata.Builder().setTitle(s.title).setArtist(s.artist)
                                        .setAlbumTitle(s.album).setArtworkUri(s.albumArtUri).build()
                                ).build()
                        }
                        MediaSession.MediaItemsWithStartPosition(items, 0, 0L)
                    }
            }).build()
        @Suppress("UNUSED_VARIABLE") val am = getSystemService(AudioManager::class.java)
    }
    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? = mediaSession
    override fun onTaskRemoved(rootIntent: Intent?) {
        // Do NOT stopSelf() here: when the user swipes Pulse away, the session must stay
        // resumable so the phone's media panel keeps offering Pulse (Spotify behavior).
        super.onTaskRemoved(rootIntent)
    }
    override fun onDestroy() { mediaSession?.run { player.release(); release(); mediaSession = null }; resumptionExecutor.shutdown(); super.onDestroy() }
}
