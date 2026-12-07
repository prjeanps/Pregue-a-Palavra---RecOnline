package com.example.model

data class LocalAudioTrack(
    val id: String,
    val title: String,
    val artist: String = "Desconhecido",
    val album: String = "Áudio Local",
    val durationMs: Long = 0L,
    val uriString: String,
    val fileSizeFormatted: String = "",
    val isSample: Boolean = false
) {
    val durationFormatted: String
        get() {
            if (durationMs <= 0) return "--:--"
            val totalSeconds = durationMs / 1000
            val minutes = totalSeconds / 60
            val seconds = totalSeconds % 60
            return "%d:%02d".format(minutes, seconds)
        }
}

data class LocalPlaylist(
    val id: String,
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val trackIds: List<String> = emptyList()
)

enum class PlaybackMode {
    NORMAL,
    REPEAT_ONE,
    REPEAT_ALL,
    SHUFFLE
}
