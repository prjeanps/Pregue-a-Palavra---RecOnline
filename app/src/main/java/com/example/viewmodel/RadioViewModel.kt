package com.example.viewmodel

import android.app.Application
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.EqualizerPreset
import com.example.model.EqualizerSettings
import com.example.model.LocalAudioTrack
import com.example.model.LocalPlaylist
import com.example.model.PlaybackMode
import com.example.model.PlayerState
import com.example.model.ProgramItem
import com.example.model.RadioStation
import com.example.model.SongRequest
import com.example.model.TrackInfo
import com.example.player.LocalAudioScanner
import com.example.player.LocalMp3PlayerManager
import com.example.player.PlaylistRepository
import com.example.player.RadioPlayerManager
import com.example.util.ApkExporter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class RadioViewModel(application: Application) : AndroidViewModel(application) {

    val playerManager = RadioPlayerManager(application.applicationContext)
    val localPlayerManager = LocalMp3PlayerManager(application.applicationContext)
    val audioScanner = LocalAudioScanner(application.applicationContext)
    val playlistRepository = PlaylistRepository(application.applicationContext)

    val playerState = playerManager.playerState
    val currentStation = playerManager.currentStation
    val volume = playerManager.volume
    val isMuted = playerManager.isMuted
    val errorMessage = playerManager.errorMessage
    val sleepTimerSecondsLeft = playerManager.sleepTimerSecondsLeft

    // Local MP3 Player state
    val localPlayerTrack = localPlayerManager.currentTrack
    val isLocalPlayerPlaying = localPlayerManager.isPlaying
    val localPlayerPositionMs = localPlayerManager.currentPositionMs
    val localPlayerDurationMs = localPlayerManager.durationMs
    val localPlaybackMode = localPlayerManager.playbackMode
    val localErrorMessage = localPlayerManager.errorMessage

    private val _localTracks = MutableStateFlow<List<LocalAudioTrack>>(emptyList())
    val localTracks: StateFlow<List<LocalAudioTrack>> = _localTracks.asStateFlow()

    private val _playlists = MutableStateFlow<List<LocalPlaylist>>(emptyList())
    val playlists: StateFlow<List<LocalPlaylist>> = _playlists.asStateFlow()

    private val _isScanningAudio = MutableStateFlow(false)
    val isScanningAudio: StateFlow<Boolean> = _isScanningAudio.asStateFlow()

    private val _scanFeedback = MutableStateFlow<String?>(null)
    val scanFeedback: StateFlow<String?> = _scanFeedback.asStateFlow()

    private val _selectedPreset = MutableStateFlow(EqualizerPreset.BALANCED)
    val selectedPreset: StateFlow<EqualizerPreset> = _selectedPreset.asStateFlow()

    private val _equalizerSettings = MutableStateFlow(EqualizerSettings())
    val equalizerSettings: StateFlow<EqualizerSettings> = _equalizerSettings.asStateFlow()

    private val _showInstallDialog = MutableStateFlow(false)
    val showInstallDialog: StateFlow<Boolean> = _showInstallDialog.asStateFlow()

    private val _apkExportResult = MutableStateFlow<ApkExporter.ExportResult?>(null)
    val apkExportResult: StateFlow<ApkExporter.ExportResult?> = _apkExportResult.asStateFlow()

    private val _isExportingApk = MutableStateFlow(false)
    val isExportingApk: StateFlow<Boolean> = _isExportingApk.asStateFlow()

    private val _showCustomUrlDialog = MutableStateFlow(false)
    val showCustomUrlDialog: StateFlow<Boolean> = _showCustomUrlDialog.asStateFlow()

    private val _showPixDialog = MutableStateFlow(false)
    val showPixDialog: StateFlow<Boolean> = _showPixDialog.asStateFlow()

    val pixCnpjFormatted = "42.754.602/0001-84"
    val pixCnpjClean = "42754602000184"

    private val _requestSuccessMessage = MutableStateFlow<String?>(null)
    val requestSuccessMessage: StateFlow<String?> = _requestSuccessMessage.asStateFlow()

    // Program Schedule
    val programs: List<ProgramItem> = listOf(
        ProgramItem(
            id = "prog_1",
            title = "Despertar com Fé & Louvor",
            host = "Pr. Marcos Vinícius",
            timeSlot = "06:00 - 09:00",
            startHour = 6,
            endHour = 9,
            description = "Comece o dia na presença de Deus com oração, palavra de fé e louvores edificantes.",
            genre = "Devocional & Oração"
        ),
        ProgramItem(
            id = "prog_2",
            title = "Manhã de Adoração & Clássicos",
            host = "Mis. Patrícia Souza",
            timeSlot = "09:00 - 12:00",
            startHour = 9,
            endHour = 12,
            description = "Os grandes hinos da Harpa Cristã e clássicos da música gospel que marcaram vidas.",
            genre = "Worship & Hinos da Harpa"
        ),
        ProgramItem(
            id = "prog_3",
            title = "Conexão Louvor ao Meio-Dia",
            host = "Levita Renato",
            timeSlot = "12:00 - 14:00",
            startHour = 12,
            endHour = 14,
            description = "Louvores congregacionais e mensagens de ânimo para o seu intervalo de almoço.",
            genre = "Louvor Congregacional"
        ),
        ProgramItem(
            id = "prog_4",
            title = "Tarde de Avivamento & Pedidos",
            host = "Camila Ribeiro",
            timeSlot = "14:00 - 18:00",
            startHour = 14,
            endHour = 18,
            description = "A sua voz no ar! Peça seu louvor gospel favorito e mande recado abençoando sua família.",
            genre = "Pentecostal & Pedidos"
        ),
        ProgramItem(
            id = "prog_5",
            title = "Top 10 Gospel & Lançamentos",
            host = "Lucas Lima",
            timeSlot = "18:00 - 20:00",
            startHour = 18,
            endHour = 20,
            description = "Os louvores mais tocados do Brasil e os grandes lançamentos da adoração contemporânea.",
            genre = "Top Worship Brasil"
        ),
        ProgramItem(
            id = "prog_6",
            title = "Noite de Adoração & Intimidade",
            host = "Juliana Duarte",
            timeSlot = "20:00 - 23:00",
            startHour = 20,
            endHour = 23,
            description = "Sessão especial de worship, oração e louvores acústicos para encerrar o dia em comunhão.",
            genre = "Adoração & Oração"
        ),
        ProgramItem(
            id = "prog_7",
            title = "Vigília da Madrugada Rec",
            host = "Programação Especial",
            timeSlot = "23:00 - 06:00",
            startHour = 23,
            endHour = 6,
            description = "Música gospel contínua a noite inteira com seleção de louvores instrumentais e mensagens de paz.",
            genre = "Instrumental & Louvores"
        )
    )

    // Current Program computed dynamically
    private val _currentProgram = MutableStateFlow(determineCurrentProgram())
    val currentProgram: StateFlow<ProgramItem> = _currentProgram.asStateFlow()

    private val _nextProgram = MutableStateFlow(determineNextProgram())
    val nextProgram: StateFlow<ProgramItem> = _nextProgram.asStateFlow()

    private val _programProgress = MutableStateFlow(calculateCurrentProgramProgress())
    val programProgress: StateFlow<Float> = _programProgress.asStateFlow()

    private val _currentTimeFormatted = MutableStateFlow(formatCurrentTime())
    val currentTimeFormatted: StateFlow<String> = _currentTimeFormatted.asStateFlow()

    // History of tracks (100% Gospel - categorized by Época and Estilo)
    private val _recentTracks = MutableStateFlow(
        listOf(
            // Atual / Worship
            TrackInfo("t1", "A Casa É Sua", "Casa Worship", "Atual / Worship", "Worship & Louvor", "Agora no ar", isFavorite = true),
            TrackInfo("t2", "Todavia Me Alegrarei", "Samuel Messias", "Atual / Worship", "Worship & Louvor", "Há 4 min", isFavorite = false),
            TrackInfo("t3", "Bondade de Deus", "Isaías Saad", "Atual / Worship", "Worship & Louvor", "Há 8 min", isFavorite = true),
            TrackInfo("t4", "Alívio", "Jessé Aguiar", "Atual / Worship", "Acústico & Mensagem", "Há 12 min", isFavorite = false),
            TrackInfo("t5", "Lugar Secreto", "Gabriela Rocha", "Atual / Worship", "Worship & Intimidade", "Há 16 min", isFavorite = true),
            TrackInfo("t6", "Ruja o Leão", "Nívea Soares", "Atual / Worship", "Celebração", "Há 20 min", isFavorite = false),

            // Anos 2000 & 2010
            TrackInfo("t7", "Raridade", "Anderson Freire", "Anos 2000 & 2010", "Pop Gospel", "Há 24 min", isFavorite = true),
            TrackInfo("t8", "Faz Um Milagre em Mim", "Regis Danese", "Anos 2000 & 2010", "Louvor & Adoração", "Há 28 min", isFavorite = false),
            TrackInfo("t9", "Ressuscita-me", "Aline Barros", "Anos 2000 & 2010", "Louvor & Adoração", "Há 32 min", isFavorite = true),
            TrackInfo("t10", "Deus de Promessas", "Toque no Altar (Davi Sacer)", "Anos 2000 & 2010", "Congregacional", "Há 36 min", isFavorite = false),
            TrackInfo("t11", "Preciso de Ti", "Diante do Trono (Ana Paula Valadão)", "Anos 2000 & 2010", "Congregacional", "Há 40 min", isFavorite = true),
            TrackInfo("t12", "Todas as Coisas", "Fernandinho", "Anos 2000 & 2010", "Pop Rock Gospel", "Há 44 min", isFavorite = false),
            TrackInfo("t13", "O Escudo", "Voz da Verdade", "Anos 2000 & 2010", "Congregacional", "Há 48 min", isFavorite = true),

            // Anos 80 & 90
            TrackInfo("t14", "Segura na Mão de Deus", "Nelson Ned", "Anos 80 & 90", "Clássico Tradicional", "Há 52 min", isFavorite = false),
            TrackInfo("t15", "Primeiro Amor", "Rebanhão", "Anos 80 & 90", "Pop Rock Gospel", "Há 56 min", isFavorite = true),
            TrackInfo("t16", "Cem Ovelhas", "Ozéias de Paula", "Anos 80 & 90", "Raízes Gospel", "Há 1h atrás", isFavorite = false),
            TrackInfo("t17", "Renova-me", "Marcos Góes", "Anos 80 & 90", "Louvor Comunitário", "Há 1h atrás", isFavorite = true),

            // Pentecostal
            TrackInfo("t18", "Sabor de Mel", "Damares", "Pentecostal", "Pentecostal", "Há 1h atrás", isFavorite = false),
            TrackInfo("t19", "Advogado Fiel", "Bruna Karla", "Pentecostal", "Pentecostal & Adoração", "Há 1h atrás", isFavorite = true),
            TrackInfo("t20", "Santificação", "Elaine Martins", "Pentecostal", "Pentecostal", "Há 1h atrás", isFavorite = false),

            // Hinos da Harpa
            TrackInfo("t21", "Porque Ele Vive", "Harpa Cristã", "Hinos da Harpa", "Hinos Tradicionais", "Há 1h atrás", isFavorite = true),
            TrackInfo("t22", "Grandioso És Tu", "Harpa Cristã", "Hinos da Harpa", "Hinos Tradicionais", "Há 2h atrás", isFavorite = false),
            TrackInfo("t23", "Em Fervente Oração", "Harpa Cristã", "Hinos da Harpa", "Hinos Tradicionais", "Há 2h atrás", isFavorite = true)
        )
    )
    val recentTracks: StateFlow<List<TrackInfo>> = _recentTracks.asStateFlow()

    // Song requests
    private val _songRequests = MutableStateFlow(
        listOf(
            SongRequest("r1", "Irmão Carlos Eduardo", "São Paulo - SP", "Lugar Secreto", "Gabriela Rocha", "Peço esse louvor para abençoar toda a minha família!"),
            SongRequest("r2", "Irmã Mariana Silva", "Belo Horizonte - MG", "Raridade", "Anderson Freire", "Dedicada aos irmãos da igreja e ouvintes da RecOnLine!"),
            SongRequest("r3", "Diácono Rodrigo Alves", "Curitiba - PR", "Porque Ele Vive", "Harpa Cristã", "Uma grande bênção ouvir a rádio RecOnLine todos os dias no trabalho!")
        )
    )
    val songRequests: StateFlow<List<SongRequest>> = _songRequests.asStateFlow()

    init {
        // Pause radio if local MP3 begins playback
        localPlayerManager.onLocalPlaybackStarted = {
            if (playerManager.playerState.value == PlayerState.PLAYING) {
                playerManager.pause()
            }
        }

        loadSavedLocalData()

        // Ticker to refresh schedule states periodically
        viewModelScope.launch {
            while (true) {
                _currentProgram.value = determineCurrentProgram()
                _nextProgram.value = determineNextProgram()
                _programProgress.value = calculateCurrentProgramProgress()
                _currentTimeFormatted.value = formatCurrentTime()
                delay(30_000) // update every 30 seconds
            }
        }
    }

    fun togglePlayPause() {
        if (localPlayerManager.isPlaying.value) {
            localPlayerManager.pause()
        }
        playerManager.togglePlayPause()
    }

    fun selectStation(station: RadioStation) {
        if (localPlayerManager.isPlaying.value) {
            localPlayerManager.pause()
        }
        playerManager.selectStation(station)
    }

    fun setCustomStation(name: String, url: String) {
        playerManager.setCustomStation(name, url)
    }

    fun setVolume(vol: Float) = playerManager.setVolume(vol)

    fun toggleMute() = playerManager.toggleMute()

    fun setSleepTimer(minutes: Int) = playerManager.startSleepTimer(minutes)

    fun cancelSleepTimer() = playerManager.cancelSleepTimer()

    fun setEqualizerPreset(preset: EqualizerPreset) {
        _selectedPreset.value = preset
        val newSettings = when (preset) {
            EqualizerPreset.BALANCED -> EqualizerSettings.BALANCED
            EqualizerPreset.BASS_BOOST -> EqualizerSettings.BASS_BOOST
            EqualizerPreset.VOCAL -> EqualizerSettings.VOCAL
            EqualizerPreset.ACOUSTIC -> EqualizerSettings.ACOUSTIC
            EqualizerPreset.EIGHTIES -> EqualizerSettings.EIGHTIES
            EqualizerPreset.ELECTRONIC -> EqualizerSettings(
                voice = 0.55f,
                acoustic = 0.35f,
                eighties = 0.70f,
                delay = 0.30f,
                bass = 0.80f,
                mid = 0.50f,
                treble = 0.75f
            )
            EqualizerPreset.CUSTOM -> _equalizerSettings.value
        }
        applyEqualizerSettings(newSettings)
    }

    fun updateVoiceEffect(value: Float) {
        val updated = _equalizerSettings.value.copy(voice = value.coerceIn(0f, 1f))
        _selectedPreset.value = EqualizerPreset.CUSTOM
        applyEqualizerSettings(updated)
    }

    fun updateAcousticEffect(value: Float) {
        val updated = _equalizerSettings.value.copy(acoustic = value.coerceIn(0f, 1f))
        _selectedPreset.value = EqualizerPreset.CUSTOM
        applyEqualizerSettings(updated)
    }

    fun updateEightiesEffect(value: Float) {
        val updated = _equalizerSettings.value.copy(eighties = value.coerceIn(0f, 1f))
        _selectedPreset.value = EqualizerPreset.CUSTOM
        applyEqualizerSettings(updated)
    }

    fun updateDelayEffect(value: Float) {
        val updated = _equalizerSettings.value.copy(delay = value.coerceIn(0f, 1f))
        _selectedPreset.value = EqualizerPreset.CUSTOM
        applyEqualizerSettings(updated)
    }

    fun updateBassEffect(value: Float) {
        val updated = _equalizerSettings.value.copy(bass = value.coerceIn(0f, 1f))
        _selectedPreset.value = EqualizerPreset.CUSTOM
        applyEqualizerSettings(updated)
    }

    fun updateMidEffect(value: Float) {
        val updated = _equalizerSettings.value.copy(mid = value.coerceIn(0f, 1f))
        _selectedPreset.value = EqualizerPreset.CUSTOM
        applyEqualizerSettings(updated)
    }

    fun updateTrebleEffect(value: Float) {
        val updated = _equalizerSettings.value.copy(treble = value.coerceIn(0f, 1f))
        _selectedPreset.value = EqualizerPreset.CUSTOM
        applyEqualizerSettings(updated)
    }

    fun resetEqualizer() {
        setEqualizerPreset(EqualizerPreset.BALANCED)
    }

    private fun applyEqualizerSettings(settings: EqualizerSettings) {
        _equalizerSettings.value = settings
        playerManager.applyEqualizerSettings(settings)
        localPlayerManager.applyEqualizerSettings(settings)
    }

    fun setShowInstallDialog(show: Boolean) {
        _showInstallDialog.value = show
    }

    fun setShowCustomUrlDialog(show: Boolean) {
        _showCustomUrlDialog.value = show
    }

    fun setShowPixDialog(show: Boolean) {
        _showPixDialog.value = show
    }

    fun copyPixKey(context: android.content.Context) {
        try {
            val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
            val clip = android.content.ClipData.newPlainText("Chave PIX RecOnLine", pixCnpjClean)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Chave PIX copiada: $pixCnpjFormatted\nAbra o app do seu banco para colar.", Toast.LENGTH_LONG).show()
        } catch (e: Exception) {
            Toast.makeText(context, "Chave PIX: $pixCnpjFormatted", Toast.LENGTH_SHORT).show()
        }
    }

    fun toggleFavorite(trackId: String) {
        _recentTracks.value = _recentTracks.value.map { track ->
            if (track.id == trackId) {
                track.copy(isFavorite = !track.isFavorite)
            } else track
        }
    }

    fun submitSongRequest(listenerName: String, city: String, song: String, artist: String, message: String) {
        if (song.isBlank() && artist.isBlank()) return

        val newRequest = SongRequest(
            id = "req_${System.currentTimeMillis()}",
            listenerName = listenerName.ifBlank { "Ouvinte Anônimo" },
            city = city.ifBlank { "Brasil" },
            songTitle = song.ifBlank { "Sucesso da Programação" },
            artistName = artist.ifBlank { "RecOnLine" },
            message = message.ifBlank { "Um grande abraço para todos os ouvintes da RecOnLine!" }
        )

        _songRequests.value = listOf(newRequest) + _songRequests.value
        _requestSuccessMessage.value = "Pedido de música enviado com sucesso para a cabine da rádio!"
    }

    fun clearRequestMessage() {
        _requestSuccessMessage.value = null
    }

    fun shareApp() {
        try {
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Ouça a rádio RecOnLine ao vivo no seu celular com som de alta qualidade e programação 24h! Baixe o app ou ouça pelo navegador: https://reconline.com.br"
                )
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, "Compartilhar RecOnLine").apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            getApplication<Application>().startActivity(shareIntent)
        } catch (e: Exception) {
            Toast.makeText(getApplication<Application>(), "Compartilhar RecOnLine", Toast.LENGTH_SHORT).show()
        }
    }

    fun downloadApk() {
        downloadAndExportApk()
    }

    fun downloadAndExportApk() {
        viewModelScope.launch {
            _isExportingApk.value = true
            _showInstallDialog.value = true
            Toast.makeText(
                getApplication<Application>(),
                "Baixando APK do RecOnLine para seu celular...",
                Toast.LENGTH_SHORT
            ).show()

            val result = withContext(Dispatchers.IO) {
                ApkExporter.exportApk(getApplication<Application>())
            }
            _apkExportResult.value = result
            _isExportingApk.value = false

            if (result.success) {
                Toast.makeText(
                    getApplication<Application>(),
                    "RecOnLine.apk salvo na pasta Downloads!",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                Toast.makeText(
                    getApplication<Application>(),
                    result.errorMessage ?: "Erro ao gerar arquivo APK.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    fun shareApkToOtherDevice() {
        val result = _apkExportResult.value
        val uri = result?.contentUri
        if (uri != null) {
            ApkExporter.shareApkFile(getApplication<Application>(), uri)
        } else {
            downloadAndExportApk()
        }
    }

    fun installApkLocally() {
        val result = _apkExportResult.value
        val uri = result?.contentUri
        if (uri != null) {
            ApkExporter.promptInstallApk(getApplication<Application>(), uri)
        } else {
            downloadAndExportApk()
        }
    }

    fun openWhatsAppStudio(message: String = "Olá RecOnLine! Estou ouvindo a rádio pelo aplicativo.") {
        try {
            val encoded = java.net.URLEncoder.encode(message, "UTF-8")
            val uri = Uri.parse("https://api.whatsapp.com/send?text=$encoded")
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            getApplication<Application>().startActivity(intent)
        } catch (e: Exception) {
            try {
                // Secondary fallback: generic share with FLAG_ACTIVITY_NEW_TASK
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, message)
                }
                val chooser = Intent.createChooser(sendIntent, "Enviar para RecOnLine").apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                getApplication<Application>().startActivity(chooser)
            } catch (err: Exception) {
                Toast.makeText(
                    getApplication<Application>(),
                    "Não foi possível abrir o WhatsApp no momento.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    fun openInstagram(profileOrUrl: String = "https://www.instagram.com/prjeanrecon") {
        try {
            val finalUrl = when {
                profileOrUrl.startsWith("http://") || profileOrUrl.startsWith("https://") -> profileOrUrl
                profileOrUrl.startsWith("www.") -> "https://$profileOrUrl"
                else -> "https://www.instagram.com/$profileOrUrl"
            }
            val uri = Uri.parse(finalUrl)
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            getApplication<Application>().startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                getApplication<Application>(),
                "Não foi possível abrir o Instagram no momento.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun openYouTube(channelOrUrl: String = "https://www.youtube.com/@prjeanps") {
        try {
            val finalUrl = when {
                channelOrUrl.startsWith("http://") || channelOrUrl.startsWith("https://") -> channelOrUrl
                channelOrUrl.startsWith("www.") -> "https://$channelOrUrl"
                channelOrUrl.startsWith("@") -> "https://www.youtube.com/$channelOrUrl"
                else -> "https://www.youtube.com/@$channelOrUrl"
            }
            val uri = Uri.parse(finalUrl)
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            getApplication<Application>().startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                getApplication<Application>(),
                "Não foi possível abrir o YouTube no momento.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun openWebsite(siteUrl: String = "https://pregueapalavra.simdif.com") {
        try {
            val finalUrl = when {
                siteUrl.startsWith("http://") || siteUrl.startsWith("https://") -> siteUrl
                else -> "https://$siteUrl"
            }
            val uri = Uri.parse(finalUrl)
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            getApplication<Application>().startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                getApplication<Application>(),
                "Não foi possível abrir o site no momento.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val googleDriveFolderUrl = "https://drive.google.com/drive/folders/1jg778HuyWMHbJt6NNyGvexA7GTMwl0x_?usp=sharing"

    fun openDriveFolder(folderUrl: String = googleDriveFolderUrl) {
        try {
            val uri = Uri.parse(folderUrl)
            val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            getApplication<Application>().startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(
                getApplication<Application>(),
                "Não foi possível abrir o Google Drive.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun sharePixData() {
        try {
            val shareText = """
                🤝 Contribuição de Parceiros & Mantenedores - Rádio RecOnLine
                
                Apoie a transmissão da Palavra de Deus e dos Louvores!
                Chave PIX (CNPJ): $pixCnpjFormatted
                
                Acesse também o site: https://pregueapalavra.simdif.com
                YouTube: https://www.youtube.com/@prjeanps
                Instagram: https://www.instagram.com/prjeanrecon
            """.trimIndent()
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, shareText)
                type = "text/plain"
            }
            val chooser = Intent.createChooser(sendIntent, "Compartilhar Chave PIX").apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            getApplication<Application>().startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(getApplication<Application>(), "Chave PIX: $pixCnpjFormatted", Toast.LENGTH_SHORT).show()
        }
    }

    private fun determineCurrentProgram(): ProgramItem {
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        for (prog in programs) {
            if (prog.startHour <= prog.endHour) {
                if (currentHour in prog.startHour until prog.endHour) return prog
            } else {
                if (currentHour >= prog.startHour || currentHour < prog.endHour) return prog
            }
        }
        return programs.first()
    }

    private fun determineNextProgram(): ProgramItem {
        val current = determineCurrentProgram()
        val index = programs.indexOfFirst { it.id == current.id }
        return if (index != -1 && index + 1 < programs.size) {
            programs[index + 1]
        } else {
            programs.first()
        }
    }

    private fun calculateCurrentProgramProgress(): Float {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        val current = determineCurrentProgram()

        val start = current.startHour
        val end = if (current.endHour > current.startHour) current.endHour else current.endHour + 24
        val totalMinutes = (end - start) * 60
        if (totalMinutes <= 0) return 0.5f

        val currentMinutesFromStart = if (hour >= start) {
            (hour - start) * 60 + minute
        } else {
            (hour + 24 - start) * 60 + minute
        }

        return (currentMinutesFromStart.toFloat() / totalMinutes).coerceIn(0.05f, 0.98f)
    }

    private fun formatCurrentTime(): String {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val minute = cal.get(Calendar.MINUTE)
        return String.format("%02d:%02d", hour, minute)
    }

    private fun loadSavedLocalData() {
        viewModelScope.launch {
            val savedPlaylists = playlistRepository.loadPlaylists()
            _playlists.value = savedPlaylists

            val imported = playlistRepository.loadImportedTracks()
            val initial = if (imported.isEmpty()) {
                getStarterGospelTracks()
            } else {
                imported
            }
            _localTracks.value = initial
        }
    }

    fun scanDeviceAudio() {
        viewModelScope.launch {
            _isScanningAudio.value = true
            _scanFeedback.value = "Buscando músicas no celular..."
            try {
                val scanned = audioScanner.scanDeviceAudio()
                val imported = playlistRepository.loadImportedTracks()
                val combined = (scanned + imported).distinctBy { it.uriString }
                if (combined.isEmpty()) {
                    _localTracks.value = getStarterGospelTracks()
                    _scanFeedback.value = "Nenhum arquivo novo encontrado. Mostrando faixas de exemplo!"
                } else {
                    _localTracks.value = combined
                    _scanFeedback.value = "${combined.size} louvores disponíveis no celular!"
                }
            } catch (e: Exception) {
                _scanFeedback.value = "Erro ao buscar: ${e.localizedMessage}"
            } finally {
                _isScanningAudio.value = false
            }
        }
    }

    fun importAudioUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            _isScanningAudio.value = true
            val newlyImported = mutableListOf<LocalAudioTrack>()
            for (uri in uris) {
                val track = audioScanner.parseTrackFromUri(uri)
                if (track != null) {
                    newlyImported.add(track)
                }
            }
            if (newlyImported.isNotEmpty()) {
                val currentNonSamples = _localTracks.value.filter { !it.isSample }
                val updated = (newlyImported + currentNonSamples).distinctBy { it.uriString }
                _localTracks.value = updated
                playlistRepository.saveImportedTracks(updated)
                _scanFeedback.value = "${newlyImported.size} arquivo(s) importado(s) com sucesso!"
            } else {
                _scanFeedback.value = "Não foi possível carregar os arquivos selecionados."
            }
            _isScanningAudio.value = false
        }
    }

    fun clearScanFeedback() {
        _scanFeedback.value = null
    }

    fun playLocalTrack(track: LocalAudioTrack, queue: List<LocalAudioTrack> = _localTracks.value) {
        if (playerManager.playerState.value == PlayerState.PLAYING) {
            playerManager.pause()
        }
        localPlayerManager.playTrack(track, queue)
    }

    fun playLocalQueue(queue: List<LocalAudioTrack>, startIndex: Int = 0) {
        if (playerManager.playerState.value == PlayerState.PLAYING) {
            playerManager.pause()
        }
        localPlayerManager.playQueue(queue, startIndex)
    }

    fun playPlaylist(playlist: LocalPlaylist, shuffle: Boolean = false) {
        val tracksInPlaylist = _localTracks.value.filter { it.id in playlist.trackIds }
        if (tracksInPlaylist.isEmpty()) {
            Toast.makeText(getApplication(), "A playlist \"${playlist.name}\" está vazia. Adicione músicas a ela!", Toast.LENGTH_SHORT).show()
            return
        }
        val queue = if (shuffle) tracksInPlaylist.shuffled() else tracksInPlaylist
        playLocalQueue(queue, 0)
    }

    fun toggleLocalPlayPause() {
        if (!localPlayerManager.isPlaying.value && playerManager.playerState.value == PlayerState.PLAYING) {
            playerManager.pause()
        }
        localPlayerManager.togglePlayPause()
    }

    fun pauseLocalPlayer() = localPlayerManager.pause()

    fun seekLocalTo(positionMs: Long) = localPlayerManager.seekTo(positionMs)

    fun skipNextLocal() = localPlayerManager.skipNext()

    fun skipPreviousLocal() = localPlayerManager.skipPrevious()

    fun toggleLocalRepeatMode() = localPlayerManager.toggleRepeatMode()

    fun toggleLocalShuffle() = localPlayerManager.toggleShuffle()

    fun stopLocalPlayer() = localPlayerManager.stop()

    // Playlist CRUD
    fun createPlaylist(name: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return
        val newPlaylist = LocalPlaylist(
            id = "pl_${System.currentTimeMillis()}",
            name = trimmed,
            createdAt = System.currentTimeMillis()
        )
        val updated = _playlists.value + newPlaylist
        _playlists.value = updated
        playlistRepository.savePlaylists(updated)
        Toast.makeText(getApplication(), "Playlist \"$trimmed\" criada com sucesso!", Toast.LENGTH_SHORT).show()
    }

    fun deletePlaylist(playlistId: String) {
        val updated = _playlists.value.filter { it.id != playlistId }
        _playlists.value = updated
        playlistRepository.savePlaylists(updated)
        Toast.makeText(getApplication(), "Playlist removida", Toast.LENGTH_SHORT).show()
    }

    fun renamePlaylist(playlistId: String, newName: String) {
        val trimmed = newName.trim()
        if (trimmed.isBlank()) return
        val updated = _playlists.value.map {
            if (it.id == playlistId) it.copy(name = trimmed) else it
        }
        _playlists.value = updated
        playlistRepository.savePlaylists(updated)
    }

    fun addTrackToPlaylist(playlistId: String, trackId: String) {
        val updated = _playlists.value.map { pl ->
            if (pl.id == playlistId) {
                if (pl.trackIds.contains(trackId)) {
                    pl
                } else {
                    pl.copy(trackIds = pl.trackIds + trackId)
                }
            } else pl
        }
        _playlists.value = updated
        playlistRepository.savePlaylists(updated)
        val plName = updated.find { it.id == playlistId }?.name ?: "Playlist"
        Toast.makeText(getApplication(), "Música adicionada a $plName!", Toast.LENGTH_SHORT).show()
    }

    fun removeTrackFromPlaylist(playlistId: String, trackId: String) {
        val updated = _playlists.value.map { pl ->
            if (pl.id == playlistId) {
                pl.copy(trackIds = pl.trackIds.filter { it != trackId })
            } else pl
        }
        _playlists.value = updated
        playlistRepository.savePlaylists(updated)
    }

    private fun getStarterGospelTracks(): List<LocalAudioTrack> = listOf(
        LocalAudioTrack(
            id = "demo_1",
            title = "Porque Ele Vive (Harpa Cristã)",
            artist = "Harpa Cristã Oficial",
            album = "Hinos Inesquecíveis",
            durationMs = 245000L,
            uriString = "https://stream.zeno.fm/7k9hgy2su2zuv",
            fileSizeFormatted = "4.2 MB",
            isSample = true
        ),
        LocalAudioTrack(
            id = "demo_2",
            title = "A Casa É Sua (Ao Vivo)",
            artist = "Ministério de Louvor",
            album = "Adoração & Intimidade",
            durationMs = 310000L,
            uriString = "https://stream.zeno.fm/rwgn0f3rw38uv",
            fileSizeFormatted = "5.8 MB",
            isSample = true
        ),
        LocalAudioTrack(
            id = "demo_3",
            title = "Grandioso És Tu (Voz & Violão)",
            artist = "Acústico Louvor",
            album = "Momentos de Oração",
            durationMs = 215000L,
            uriString = "https://stream.zeno.fm/e000494uq2zuv",
            fileSizeFormatted = "3.9 MB",
            isSample = true
        ),
        LocalAudioTrack(
            id = "demo_4",
            title = "Em Fervente Oração (Voz da Vitória)",
            artist = "Coral Pentecostal",
            album = "Avivamento & Fé",
            durationMs = 198000L,
            uriString = "https://stream.zeno.fm/f3wvbbq5u2zuv",
            fileSizeFormatted = "3.5 MB",
            isSample = true
        )
    )

    override fun onCleared() {
        super.onCleared()
        playerManager.cleanup()
        localPlayerManager.cleanup()
    }
}
