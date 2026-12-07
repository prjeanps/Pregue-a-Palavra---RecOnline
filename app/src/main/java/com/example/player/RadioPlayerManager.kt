package com.example.player

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.PowerManager
import android.util.Log
import com.example.model.PlayerState
import com.example.model.RadioStation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RadioPlayerManager(private val context: Context) {

    private val tag = "RadioPlayerManager"
    private var mediaPlayer: MediaPlayer? = null
    private val scope = CoroutineScope(Dispatchers.Main)
    private val effectsEngine = AudioEffectsEngine()

    private val _playerState = MutableStateFlow(PlayerState.IDLE)
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private val _volume = MutableStateFlow(0.50f)
    val volume: StateFlow<Float> = _volume.asStateFlow()

    private val _isMuted = MutableStateFlow(false)
    val isMuted: StateFlow<Boolean> = _isMuted.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _sleepTimerSecondsLeft = MutableStateFlow<Int?>(null)
    val sleepTimerSecondsLeft: StateFlow<Int?> = _sleepTimerSecondsLeft.asStateFlow()

    private var sleepTimerJob: Job? = null

    // Default preset radio stations (only the first and last options)
    val availableStations = listOf(
        RadioStation(
            id = "station_main",
            name = "RecOnLine Louvor & Adoração",
            tagLine = "A sua rádio gospel 24 horas no ar com muito louvor e edificação!",
            streamUrl = "https://stream.zeno.fm/rwgn0f3rw38uv",
            genre = "Louvor & Worship",
            bitrate = "128 kbps"
        ),
        RadioStation(
            id = "station_acoustic",
            name = "RecOnLine Acústico & Reflexão",
            tagLine = "Voz, violão e momentos de oração para acalmar a alma",
            streamUrl = "https://stream.zeno.fm/e000494uq2zuv",
            genre = "Acústico & Oração",
            bitrate = "128 kbps"
        )
    )

    private val _currentStation = MutableStateFlow(availableStations[0])
    val currentStation: StateFlow<RadioStation> = _currentStation.asStateFlow()

    fun selectStation(station: RadioStation) {
        val wasPlaying = _playerState.value == PlayerState.PLAYING
        _currentStation.value = station
        if (wasPlaying) {
            play(station.streamUrl)
        } else {
            stop()
        }
    }

    fun setCustomStation(name: String, url: String) {
        val custom = RadioStation(
            id = "station_custom_${System.currentTimeMillis()}",
            name = name.ifBlank { "RecOnLine Personalizada" },
            tagLine = "Transmissão personalizada do ouvinte",
            streamUrl = url,
            genre = "Web Rádio",
            bitrate = "Stream Direto"
        )
        _currentStation.value = custom
        play(url)
    }

    fun play(streamUrl: String = _currentStation.value.streamUrl) {
        try {
            _errorMessage.value = null
            _playerState.value = PlayerState.CONNECTING

            releasePlayer()

            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setWakeMode(context, PowerManager.PARTIAL_WAKE_LOCK)
                setDataSource(streamUrl)

                val vol = if (_isMuted.value) 0f else _volume.value
                setVolume(vol, vol)

                setOnPreparedListener { mp ->
                    Log.d(tag, "MediaPlayer preparado com sucesso!")
                    effectsEngine.attachToSession(mp.audioSessionId)
                    mp.start()
                    _playerState.value = PlayerState.PLAYING
                }

                setOnErrorListener { _, what, extra ->
                    Log.e(tag, "Erro no MediaPlayer: what=$what, extra=$extra")
                    _playerState.value = PlayerState.ERROR
                    _errorMessage.value = "Não foi possível conectar ao fluxo de áudio ($what). Verifique a conexão."
                    true
                }

                setOnBufferingUpdateListener { _, percent ->
                    Log.d(tag, "Buffering: $percent%")
                }

                prepareAsync()
            }
        } catch (e: Exception) {
            Log.e(tag, "Exceção ao iniciar áudio", e)
            _playerState.value = PlayerState.ERROR
            _errorMessage.value = "Falha ao abrir stream: ${e.localizedMessage ?: "Erro desconhecido"}"
        }
    }

    fun pause() {
        try {
            mediaPlayer?.let {
                if (it.isPlaying) {
                    it.pause()
                }
            }
            _playerState.value = PlayerState.PAUSED
        } catch (e: Exception) {
            Log.e(tag, "Erro ao pausar", e)
        }
    }

    fun resume() {
        try {
            if (mediaPlayer != null) {
                mediaPlayer?.start()
                _playerState.value = PlayerState.PLAYING
            } else {
                play()
            }
        } catch (e: Exception) {
            Log.e(tag, "Erro ao retomar reprodução", e)
            play()
        }
    }

    fun togglePlayPause() {
        when (_playerState.value) {
            PlayerState.PLAYING -> pause()
            PlayerState.PAUSED -> resume()
            PlayerState.IDLE, PlayerState.ERROR -> play()
            PlayerState.CONNECTING -> stop()
        }
    }

    fun stop() {
        releasePlayer()
        _playerState.value = PlayerState.IDLE
    }

    fun setVolume(vol: Float) {
        val clamped = vol.coerceIn(0f, 1f)
        _volume.value = clamped
        if (!_isMuted.value) {
            mediaPlayer?.setVolume(clamped, clamped)
        }
    }

    fun toggleMute() {
        val newMute = !_isMuted.value
        _isMuted.value = newMute
        val vol = if (newMute) 0f else _volume.value
        mediaPlayer?.setVolume(vol, vol)
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _sleepTimerSecondsLeft.value = null
            return
        }

        var remainingSeconds = minutes * 60
        _sleepTimerSecondsLeft.value = remainingSeconds

        sleepTimerJob = scope.launch {
            while (remainingSeconds > 0) {
                delay(1000)
                remainingSeconds -= 1
                _sleepTimerSecondsLeft.value = remainingSeconds
            }
            // Timer expired: stop playback smoothly
            pause()
            _sleepTimerSecondsLeft.value = null
        }
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        _sleepTimerSecondsLeft.value = null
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
            Log.e(tag, "Erro ao liberar MediaPlayer", e)
        } finally {
            mediaPlayer = null
        }
    }

    fun cleanup() {
        sleepTimerJob?.cancel()
        releasePlayer()
    }
}
