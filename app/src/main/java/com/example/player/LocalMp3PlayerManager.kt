package com.example.player

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.PowerManager
import android.util.Log
import com.example.model.LocalAudioTrack
import com.example.model.PlaybackMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class LocalMp3PlayerManager(private val context: Context) {

    private val tag = "LocalMp3PlayerManager"
    private var mediaPlayer: MediaPlayer? = null
    private val scope = CoroutineScope(Dispatchers.Main)
    private val effectsEngine = AudioEffectsEngine()

    private val _currentTrack = MutableStateFlow<LocalAudioTrack?>(null)
    val currentTrack: StateFlow<LocalAudioTrack?> = _currentTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _currentQueue = MutableStateFlow<List<LocalAudioTrack>>(emptyList())
    val currentQueue: StateFlow<List<LocalAudioTrack>> = _currentQueue.asStateFlow()

    private val _currentIndex = MutableStateFlow(0)
    val currentIndex: StateFlow<Int> = _currentIndex.asStateFlow()

    private val _playbackMode = MutableStateFlow(PlaybackMode.NORMAL)
    val playbackMode: StateFlow<PlaybackMode> = _playbackMode.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    var onLocalPlaybackStarted: (() -> Unit)? = null

    private var progressJob: Job? = null

    fun playTrack(track: LocalAudioTrack, queue: List<LocalAudioTrack> = listOf(track)) {
        val targetIndex = queue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        _currentQueue.value = queue
        _currentIndex.value = targetIndex
        startPlayingTrack(track)
    }

    fun playQueue(queue: List<LocalAudioTrack>, startIndex: Int = 0) {
        if (queue.isEmpty()) return
        val validIndex = startIndex.coerceIn(0, queue.size - 1)
        _currentQueue.value = queue
        _currentIndex.value = validIndex
        startPlayingTrack(queue[validIndex])
    }

    private fun startPlayingTrack(track: LocalAudioTrack) {
        _errorMessage.value = null
        _currentTrack.value = track
        _currentPositionMs.value = 0L

        onLocalPlaybackStarted?.invoke()
        releasePlayer()

        try {
            val uri = Uri.parse(track.uriString)
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setWakeMode(context, PowerManager.PARTIAL_WAKE_LOCK)
                setDataSource(context, uri)

                setOnPreparedListener { mp ->
                    Log.d(tag, "Local track prepared: ${track.title}")
                    _durationMs.value = mp.duration.toLong().coerceAtLeast(track.durationMs)
                    mp.start()
                    _isPlaying.value = true
                    startProgressTracker()

                    try {
                        effectsEngine.attachToSession(mp.audioSessionId)
                    } catch (t: Throwable) {
                        Log.w(tag, "Erro ao vincular efeitos ao mp3 local: ${t.message}")
                    }
                }

                setOnCompletionListener {
                    handleTrackCompletion()
                }

                setOnErrorListener { _, what, extra ->
                    Log.e(tag, "MediaPlayer local error: what=$what extra=$extra")
                    _isPlaying.value = false
                    _errorMessage.value = "Não foi possível reproduzir o arquivo de áudio ($what)."
                    stopProgressTracker()
                    true
                }

                prepareAsync()
            }
        } catch (e: Exception) {
            Log.e(tag, "Exceção ao tocar arquivo local", e)
            _errorMessage.value = "Erro ao abrir ${track.title}: ${e.localizedMessage ?: "Erro desconhecido"}"
            _isPlaying.value = false
        }
    }

    fun togglePlayPause() {
        val mp = mediaPlayer
        if (mp != null) {
            if (_isPlaying.value) {
                mp.pause()
                _isPlaying.value = false
                stopProgressTracker()
            } else {
                onLocalPlaybackStarted?.invoke()
                mp.start()
                _isPlaying.value = true
                startProgressTracker()
            }
        } else {
            val track = _currentTrack.value
            if (track != null) {
                startPlayingTrack(track)
            } else if (_currentQueue.value.isNotEmpty()) {
                playQueue(_currentQueue.value, 0)
            }
        }
    }

    fun pause() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.pause()
                }
            }
            _isPlaying.value = false
            stopProgressTracker()
        } catch (e: Exception) {
            Log.e(tag, "Erro ao pausar", e)
        }
    }

    fun seekTo(positionMs: Long) {
        try {
            val clamped = positionMs.coerceIn(0L, _durationMs.value.coerceAtLeast(1L))
            mediaPlayer?.seekTo(clamped.toInt())
            _currentPositionMs.value = clamped
        } catch (e: Exception) {
            Log.e(tag, "Erro ao alterar posição", e)
        }
    }

    fun skipNext() {
        val queue = _currentQueue.value
        if (queue.isEmpty()) return

        when (_playbackMode.value) {
            PlaybackMode.SHUFFLE -> {
                val nextIdx = (queue.indices).random()
                _currentIndex.value = nextIdx
                startPlayingTrack(queue[nextIdx])
            }
            PlaybackMode.REPEAT_ONE -> {
                val current = _currentTrack.value
                if (current != null) {
                    startPlayingTrack(current)
                }
            }
            PlaybackMode.REPEAT_ALL -> {
                val nextIdx = (_currentIndex.value + 1) % queue.size
                _currentIndex.value = nextIdx
                startPlayingTrack(queue[nextIdx])
            }
            PlaybackMode.NORMAL -> {
                val nextIdx = _currentIndex.value + 1
                if (nextIdx < queue.size) {
                    _currentIndex.value = nextIdx
                    startPlayingTrack(queue[nextIdx])
                } else {
                    // Reached end of queue
                    stop()
                }
            }
        }
    }

    fun skipPrevious() {
        val queue = _currentQueue.value
        if (queue.isEmpty()) return

        // If played more than 3 seconds, restart current track
        if (_currentPositionMs.value > 3000L) {
            seekTo(0L)
            return
        }

        val prevIdx = if (_currentIndex.value > 0) {
            _currentIndex.value - 1
        } else if (_playbackMode.value == PlaybackMode.REPEAT_ALL) {
            queue.size - 1
        } else {
            0
        }

        _currentIndex.value = prevIdx
        startPlayingTrack(queue[prevIdx])
    }

    fun toggleRepeatMode() {
        _playbackMode.value = when (_playbackMode.value) {
            PlaybackMode.NORMAL -> PlaybackMode.REPEAT_ALL
            PlaybackMode.REPEAT_ALL -> PlaybackMode.REPEAT_ONE
            PlaybackMode.REPEAT_ONE -> PlaybackMode.NORMAL
            PlaybackMode.SHUFFLE -> PlaybackMode.REPEAT_ALL
        }
    }

    fun toggleShuffle() {
        _playbackMode.value = if (_playbackMode.value == PlaybackMode.SHUFFLE) {
            PlaybackMode.NORMAL
        } else {
            PlaybackMode.SHUFFLE
        }
    }

    private fun handleTrackCompletion() {
        val queue = _currentQueue.value
        if (queue.isEmpty()) {
            stop()
            return
        }

        when (_playbackMode.value) {
            PlaybackMode.REPEAT_ONE -> {
                _currentTrack.value?.let { startPlayingTrack(it) }
            }
            PlaybackMode.SHUFFLE -> {
                val nextIdx = (queue.indices).random()
                _currentIndex.value = nextIdx
                startPlayingTrack(queue[nextIdx])
            }
            PlaybackMode.REPEAT_ALL -> {
                val nextIdx = (_currentIndex.value + 1) % queue.size
                _currentIndex.value = nextIdx
                startPlayingTrack(queue[nextIdx])
            }
            PlaybackMode.NORMAL -> {
                val nextIdx = _currentIndex.value + 1
                if (nextIdx < queue.size) {
                    _currentIndex.value = nextIdx
                    startPlayingTrack(queue[nextIdx])
                } else {
                    stop()
                }
            }
        }
    }

    fun stop() {
        stopProgressTracker()
        releasePlayer()
        _isPlaying.value = false
        _currentPositionMs.value = 0L
    }

    private fun startProgressTracker() {
        stopProgressTracker()
        progressJob = scope.launch {
            while (isActive) {
                try {
                    mediaPlayer?.let { mp ->
                        if (mp.isPlaying) {
                            _currentPositionMs.value = mp.currentPosition.toLong()
                        }
                    }
                } catch (e: Exception) {
                    // Ignore transient exceptions during state changes
                }
                delay(300)
            }
        }
    }

    private fun stopProgressTracker() {
        progressJob?.cancel()
        progressJob = null
    }

    fun applyEqualizerSettings(settings: com.example.model.EqualizerSettings) {
        effectsEngine.applySettings(settings)
    }

    private fun releasePlayer() {
        try {
            effectsEngine.release()
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.stop()
                }
                it.reset()
                it.release()
            }
        } catch (e: Exception) {
            Log.e(tag, "Erro ao liberar player", e)
        } finally {
            mediaPlayer = null
        }
    }

    fun cleanup() {
        stopProgressTracker()
        releasePlayer()
    }
}
