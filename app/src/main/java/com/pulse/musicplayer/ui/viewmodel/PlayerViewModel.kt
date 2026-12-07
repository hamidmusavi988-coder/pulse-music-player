package com.pulse.musicplayer.ui.viewmodel
import android.app.Application
import android.content.ComponentName
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.MoreExecutors
import com.pulse.musicplayer.data.local.*
import com.pulse.musicplayer.data.model.*
import com.pulse.musicplayer.data.preferences.PreferencesManager
import com.pulse.musicplayer.data.repository.MusicRepository
import com.pulse.musicplayer.lyrics.*
import com.pulse.musicplayer.playback.PlaybackService
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
data class PlayerUiState(
    val songs: List<Song> = emptyList(), val queue: List<Song> = emptyList(),
    val currentSong: Song? = null, val isPlaying: Boolean = false,
    val positionMs: Long = 0, val durationMs: Long = 0,
    val shuffle: Boolean = false, val repeatMode: RepeatMode = RepeatMode.ALL,
    val speed: Float = 1f, val searchQuery: String = "", val sortOrder: SortOrder = SortOrder.TITLE,
    val favorites: Set<Long> = emptySet(), val recentIds: List<Long> = emptyList(),
    val sleepTimerRemainingMs: Long? = null, val lyrics: List<LyricLine> = emptyList(),
    val isLoading: Boolean = true, val audioSessionId: Int = 0
) {
    val filteredSongs: List<Song> get() = songs
    val recentSongs: List<Song> get() = recentIds.mapNotNull { id -> songs.firstOrNull { it.id == id } }
}
@UnstableApi
class PlayerViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = MusicRepository(app)
    private val db = AppDatabase.get(app)
    val prefs = PreferencesManager(app)
    private var controller: MediaController? = null
    private var sleepJob: Job? = null
    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()
    val playlists: StateFlow<List<PlaylistWithCount>> = db.playlistDao().observePlaylists().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    private val playlistSongIds = MutableStateFlow<Map<Long, List<Long>>>(emptyMap())
    init {
        connectController()
        viewModelScope.launch { db.favoriteDao().observeIds().collect { ids -> _state.update { it.copy(favorites = ids.toSet()) } } }
        viewModelScope.launch { db.recentDao().observeIds().collect { ids -> _state.update { it.copy(recentIds = ids) } } }
        viewModelScope.launch { prefs.settings.collect { s -> _state.update { it.copy(speed = s.playbackSpeed, sortOrder = runCatching { SortOrder.valueOf(s.sortOrder) }.getOrDefault(SortOrder.TITLE)) } } }
        startProgressTicker()
    }
    private fun connectController() {
        val token = SessionToken(getApplication(), ComponentName(getApplication(), PlaybackService::class.java))
        val future = MediaController.Builder(getApplication(), token).buildAsync()
        future.addListener({
            controller = future.get()
            controller?.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(p: Boolean) { _state.update { it.copy(isPlaying = p) } }
                override fun onMediaItemTransition(item: MediaItem?, reason: Int) { onTrackChanged() }
                override fun onPlaybackParametersChanged(p: PlaybackParameters) { _state.update { it.copy(speed = p.speed) } }
                override fun onShuffleModeEnabledChanged(v: Boolean) { _state.update { it.copy(shuffle = v) } }
                override fun onRepeatModeChanged(m: Int) { _state.update { it.copy(repeatMode = when(m){ Player.REPEAT_MODE_ONE->RepeatMode.ONE; Player.REPEAT_MODE_ALL->RepeatMode.ALL; else->RepeatMode.OFF }) } }
            })
            _state.update { it.copy(audioSessionId = PlaybackService.currentAudioSessionId, repeatMode = when(controller?.repeatMode){ Player.REPEAT_MODE_ONE->RepeatMode.ONE; Player.REPEAT_MODE_OFF->RepeatMode.OFF; else->RepeatMode.ALL }) }
            onTrackChanged()
        }, MoreExecutors.directExecutor())
    }
    private fun onTrackChanged() {
        val c = controller ?: return
        val item = c.currentMediaItem ?: return
        val song = _state.value.songs.firstOrNull { it.id.toString() == item.mediaId } ?: _state.value.queue.firstOrNull { it.id.toString() == item.mediaId }
        _state.update { it.copy(currentSong = song, durationMs = c.duration.coerceAtLeast(0)) }
        if (song != null) viewModelScope.launch {
            db.recentDao().add(RecentEntity(song.id)); db.recentDao().trim()
            _state.update { it.copy(lyrics = withContext(Dispatchers.IO) { LrcParser.loadFor(song.path) }) }
        }
    }
    private fun startProgressTicker() { viewModelScope.launch { while (isActive) { controller?.let { c -> _state.update { it.copy(positionMs = c.currentPosition.coerceAtLeast(0), durationMs = c.duration.coerceAtLeast(0), isPlaying = c.isPlaying) } }; delay(500) } } }
    fun loadSongs() { viewModelScope.launch { _state.update { it.copy(isLoading = true) }; val songs = repo.loadSongs(); allSongs = songs; val sorted = repo.sortSongs(songs, _state.value.sortOrder); _state.update { it.copy(songs = sorted, isLoading = false) } } }
    fun setSearch(q: String) { _state.update { it.copy(searchQuery = q) }; applyFilter() }
    fun setSort(order: SortOrder) { _state.update { it.copy(sortOrder = order) }; viewModelScope.launch { prefs.setSort(order.name) }; applyFilter() }
    private fun applyFilter() { val s = _state.value; val filtered = repo.sortSongs(repo.search(repo.sortSongs(loadAll(), s.sortOrder), s.searchQuery), s.sortOrder); _state.update { it.copy(songs = filtered) } }
    // Keep full library separately via songs being filtered would lose data; we reload search from controller queue fallback:
    private var allSongs: List<Song> = emptyList()
    private fun loadAll(): List<Song> = if (allSongs.isNotEmpty()) allSongs else _state.value.songs
    fun playSong(song: Song, queue: List<Song> = _state.value.songs) {
        if (allSongs.isEmpty() && _state.value.songs.isNotEmpty()) allSongs = _state.value.songs
        val c = controller ?: return
        val items = queue.map { s -> MediaItem.Builder().setMediaId(s.id.toString()).setUri(s.uri).setMediaMetadata(MediaMetadata.Builder().setTitle(s.title).setArtist(s.artist).setAlbumTitle(s.album).setArtworkUri(s.albumArtUri).build()).build() }
        c.setMediaItems(items, queue.indexOf(song).coerceAtLeast(0), 0L); c.prepare(); c.play()
        _state.update { it.copy(queue = queue, currentSong = song) }
    }
    fun togglePlayPause() { controller?.let { if (it.isPlaying) it.pause() else it.play() } }
    fun next() { controller?.seekToNextMediaItem() }
    fun previous() { controller?.seekToPreviousMediaItem() }
    fun seekTo(ms: Long) { controller?.seekTo(ms) }
    fun toggleShuffle() { controller?.let { it.shuffleModeEnabled = !it.shuffleModeEnabled } }
    fun cycleRepeat() { controller?.let { val next = when(it.repeatMode){ Player.REPEAT_MODE_OFF->Player.REPEAT_MODE_ALL; Player.REPEAT_MODE_ALL->Player.REPEAT_MODE_ONE; else->Player.REPEAT_MODE_OFF }; it.repeatMode = next } }
    fun setSpeed(v: Float) { controller?.setPlaybackSpeed(v); viewModelScope.launch { prefs.setSpeed(v) }; _state.update { it.copy(speed = v) } }
    fun setSleepTimer(minutes: Int) {
        sleepJob?.cancel(); if (minutes <= 0) { _state.update { it.copy(sleepTimerRemainingMs = null) }; return }
        val total = minutes * 60_000L; val start = System.currentTimeMillis()
        sleepJob = viewModelScope.launch { while (isActive) { val rem = total - (System.currentTimeMillis()-start); if (rem <= 0) { controller?.pause(); _state.update { it.copy(sleepTimerRemainingMs = null) }; break }; _state.update { it.copy(sleepTimerRemainingMs = rem) }; delay(1000) } }
    }
    fun cancelSleepTimer() = setSleepTimer(0)
    fun toggleFavorite(song: Song) { viewModelScope.launch { if (db.favoriteDao().isFavorite(song.id)) db.favoriteDao().remove(song.id) else db.favoriteDao().add(FavoriteEntity(song.id)) } }
    fun createPlaylist(name: String) { viewModelScope.launch { db.playlistDao().insert(PlaylistEntity(name = name.trim())) } }
    fun renamePlaylist(id: Long, name: String) { viewModelScope.launch { db.playlistDao().rename(id, name.trim()) } }
    fun deletePlaylist(id: Long) { viewModelScope.launch { db.playlistDao().deleteById(id) } }
    fun addToPlaylist(pid: Long, song: Song) { viewModelScope.launch { val pos = db.playlistDao().maxPosition(pid)+1; db.playlistDao().addSong(PlaylistSongCrossRef(pid, song.id, pos)) } }
    fun removeFromPlaylist(pid: Long, song: Song) { viewModelScope.launch { db.playlistDao().removeSong(pid, song.id) } }
    fun observePlaylistSongs(pid: Long): Flow<List<Long>> = db.playlistDao().observeSongIds(pid)
    fun audioSessionId(): Int = if (PlaybackService.currentAudioSessionId != 0) PlaybackService.currentAudioSessionId else _state.value.audioSessionId
    override fun onCleared() { controller?.release(); super.onCleared() }
}
