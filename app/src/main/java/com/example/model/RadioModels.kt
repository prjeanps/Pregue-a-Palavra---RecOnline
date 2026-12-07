package com.example.model

data class RadioStation(
    val id: String,
    val name: String,
    val tagLine: String,
    val streamUrl: String,
    val genre: String,
    val bitrate: String = "128 kbps",
    val logoDrawableName: String = "reconline_icon"
)

data class ProgramItem(
    val id: String,
    val title: String,
    val host: String,
    val timeSlot: String,
    val startHour: Int,
    val endHour: Int,
    val description: String,
    val genre: String = "Louvor & Adoração",
    val dayOfWeek: String = "Todos"
) {
    fun isLiveAt(hour: Int): Boolean {
        return if (startHour < endHour) {
            hour in startHour until endHour
        } else {
            hour >= startHour || hour < endHour
        }
    }

    fun isNextAfter(currentLiveHour: Int): Boolean {
        val nextSlotStart = if (startHour < endHour) endHour else endHour
        return startHour == nextSlotStart
    }
}

data class TrackInfo(
    val id: String,
    val title: String,
    val artist: String,
    val era: String = "Atual / Worship", // "Atual / Worship", "Anos 2000", "Anos 80 & 90", "Hinos da Harpa"
    val style: String = "Worship & Louvor", // "Worship & Louvor", "Pentecostal", "Acústico & MPB Gospel", "Pop Rock Gospel", "Congregacional"
    val playedAt: String,
    val isFavorite: Boolean = false,
    val albumArtUrl: String? = null
)

data class SongRequest(
    val id: String,
    val listenerName: String,
    val city: String,
    val songTitle: String,
    val artistName: String,
    val message: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "Recebido no estúdio"
)

enum class PlayerState {
    IDLE,
    CONNECTING,
    PLAYING,
    PAUSED,
    ERROR
}

enum class EqualizerPreset(val label: String) {
    BALANCED("Equilibrado"),
    BASS_BOOST("Graves & Bateria"),
    VOCAL("Voz & Ministro"),
    ACOUSTIC("Violão & Piano"),
    EIGHTIES("Anos 80 Vintage"),
    ELECTRONIC("Pop & Ritmo"),
    CUSTOM("Personalizado")
}
