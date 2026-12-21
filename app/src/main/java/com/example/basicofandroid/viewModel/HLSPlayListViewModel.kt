package com.example.basicofandroid.viewModel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.basicofandroid.data.HlsPlayerUiState
import com.example.basicofandroid.data.HlsVideoItem
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@UnstableApi
@OptIn(UnstableApi::class)
class HlsPlaylistViewModel(
    appContext: Context
) : ViewModel() {

    private val context = appContext.applicationContext

    // Ensure media3-exoplayer-hls is in dependencies so DefaultMediaSourceFactory
    // automatically builds HlsMediaSource for .m3u8 URIs.
    val player: ExoPlayer = ExoPlayer.Builder(context).build().apply {
        playWhenReady = true
    }

    private val _uiState = MutableStateFlow(
        HlsPlayerUiState(
            videos = listOf(
                HlsVideoItem("1", "HLS Stream 1", "https://demo.unified-streaming.com/k8s/features/stable/video/tears-of-steel/tears-of-steel.ism/.m3u8"),
                HlsVideoItem("2", "HLS Stream 2", "https://test-streams.mux.dev/x36xhzz/x36xhzz.m3u8"),
                HlsVideoItem("3", "HLS Stream 3", "https://devstreaming-cdn.apple.com/videos/streaming/examples/img_bipbop_adv_example_fmp4/master.m3u8")
            )
        )
    )
    val uiState: StateFlow<HlsPlayerUiState> = _uiState.asStateFlow()

    private var pollJob: Job? = null

    private val listener = object : Player.Listener {
        override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
            val idx = player.currentMediaItemIndex.coerceAtLeast(0)
            _uiState.update {
                it.copy(
                    selectedIndex = idx,
                    positionMs = 0L,
                    durationMs = 0L,
                    bufferedMs = 0L,
                    errorMessage = null
                )
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            _uiState.update { state ->
                state.copy(
                    isBuffering = playbackState == Player.STATE_BUFFERING,
                    errorMessage = if (playbackState != Player.STATE_IDLE) null else state.errorMessage,
                    durationMs = player.duration.takeIf { it != C.TIME_UNSET }?.coerceAtLeast(0L) ?: state.durationMs
                )
            }
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _uiState.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onPlayerError(error: PlaybackException) {
            val msg = when (error.errorCode) {
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
                PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
                    "Network error while loading .m3u8 stream."
                PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS,
                PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
                    "HLS manifest/segment unreachable (${error.errorCode})."
                else -> "Playback failed: ${error.errorCodeName}"
            }
            _uiState.update { it.copy(isBuffering = false, errorMessage = msg) }
        }
    }

    init {
        player.addListener(listener)
        loadPlaylist(_uiState.value.videos, startIndex = 0)
        startProgressPolling()
    }

    private fun loadPlaylist(videos: List<HlsVideoItem>, startIndex: Int) {
        if (videos.isEmpty()) return
        val mediaItems = videos.map { item ->
            MediaItem.Builder()
                .setMediaId(item.id)
                .setUri(item.url)
                .setMimeType(MimeTypes.APPLICATION_M3U8)
                .build()
        }
        player.setMediaItems(mediaItems, startIndex, C.TIME_UNSET)
        player.prepare()
        player.play()
    }

    fun selectVideo(index: Int) {
        val count = _uiState.value.videos.size
        if (index !in 0 until count) return
        _uiState.update { it.copy(selectedIndex = index, errorMessage = null, isBuffering = true) }
        player.seekTo(index, C.TIME_UNSET)
        player.prepare()
        player.play()
    }

    fun togglePlayPause() {
        if (player.isPlaying) player.pause() else player.play()
    }

    fun seekTo(positionMs: Long) {
        val safeMs = positionMs.coerceAtLeast(0L)
        player.seekTo(safeMs)
        _uiState.update { it.copy(positionMs = safeMs) }
    }

    fun retry() {
        val idx = _uiState.value.selectedIndex
        val pos = player.currentPosition.coerceAtLeast(0L)
        _uiState.update { it.copy(errorMessage = null, isBuffering = true) }
        player.seekTo(idx, pos)
        player.prepare()
        player.play()
    }

    fun setFullscreen(enabled: Boolean) {
        _uiState.update { it.copy(isFullscreen = enabled) }
    }

    @androidx.annotation.OptIn(UnstableApi::class)
    private fun startProgressPolling() {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (isActive) {
                if (!player.isReleased) {
                    val duration = player.duration.takeIf { it != C.TIME_UNSET }?.coerceAtLeast(0L) ?: 0L
                    _uiState.update {
                        it.copy(
                            positionMs = player.currentPosition.coerceAtLeast(0L),
                            durationMs = duration,
                            bufferedMs = player.bufferedPosition.coerceAtLeast(0L)
                        )
                    }
                }
                delay(250L)
            }
        }
    }

    override fun onCleared() {
        pollJob?.cancel()
        player.removeListener(listener)
        player.release()
        super.onCleared()
    }
}
