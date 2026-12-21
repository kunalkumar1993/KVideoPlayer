package com.example.basicofandroid.data

data class HlsVideoItem(
    val id: String,
    val title: String,
    val url: String
)

data class HlsPlayerUiState(
    val videos: List<HlsVideoItem> = emptyList(),
    val selectedIndex: Int = 0,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isFullscreen: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val bufferedMs: Long = 0L,
    val errorMessage: String? = null
) {
    val currentVideo: HlsVideoItem? get() = videos.getOrNull(selectedIndex)
}