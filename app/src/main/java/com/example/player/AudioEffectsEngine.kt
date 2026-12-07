package com.example.player

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.PresetReverb
import android.util.Log
import com.example.model.EqualizerSettings

/**
 * Gerencia a aplicação de efeitos de áudio (Equalizer, BassBoost, Reverb)
 * no MediaPlayer ativo via audioSessionId de forma 100% segura e resiliente.
 * Não interrompe a reprodução de áudio caso efeitos de hardware não sejam suportados
 * ou falhem no dispositivo/emulador.
 */
class AudioEffectsEngine {

    private val tag = "AudioEffectsEngine"

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var presetReverb: PresetReverb? = null
    private var currentSessionId: Int? = null

    var currentSettings: EqualizerSettings = EqualizerSettings()
        private set

    fun attachToSession(audioSessionId: Int) {
        if (audioSessionId <= 0) return
        if (currentSessionId == audioSessionId && (equalizer != null || bassBoost != null)) {
            applySettings(currentSettings)
            return
        }

        release()
        currentSessionId = audioSessionId

        // Inicializa Equalizer de forma isolada e protegida
        try {
            equalizer = Equalizer(0, audioSessionId).apply {
                enabled = true
            }
        } catch (t: Throwable) {
            Log.w(tag, "Equalizer nativo não disponível ou falhou para a sessão $audioSessionId: ${t.message}")
            equalizer = null
        }

        // Inicializa BassBoost de forma isolada e protegida
        try {
            bassBoost = BassBoost(0, audioSessionId).apply {
                enabled = true
            }
        } catch (t: Throwable) {
            Log.w(tag, "BassBoost nativo não disponível: ${t.message}")
            bassBoost = null
        }

        // Inicializa PresetReverb de forma isolada e protegida
        try {
            presetReverb = PresetReverb(0, audioSessionId).apply {
                enabled = true
            }
        } catch (t: Throwable) {
            Log.w(tag, "PresetReverb nativo não disponível: ${t.message}")
            presetReverb = null
        }

        applySettings(currentSettings)
    }

    fun applySettings(settings: EqualizerSettings) {
        currentSettings = settings

        // 1. Aplica BassBoost
        try {
            bassBoost?.let { bb ->
                if (bb.strengthSupported) {
                    val strength = (settings.bass * 1000).toInt().coerceIn(0, 1000).toShort()
                    bb.setStrength(strength)
                }
            }
        } catch (t: Throwable) {
            Log.w(tag, "Erro ao ajustar BassBoost: ${t.message}")
        }

        // 2. Aplica bandas do Equalizador
        try {
            equalizer?.let { eq ->
                val numBands = eq.numberOfBands.toInt()
                if (numBands > 0) {
                    val bandRange = eq.bandLevelRange
                    val minLevel = bandRange[0]
                    val maxLevel = bandRange[1]
                    val range = maxLevel - minLevel

                    for (band in 0 until numBands) {
                        val freq = eq.getCenterFreq(band.toShort())
                        val freqHz = freq / 1000

                        val targetFactor = when {
                            freqHz < 250 -> settings.bass
                            freqHz in 250..800 -> (settings.bass * 0.4f + settings.mid * 0.6f)
                            freqHz in 801..3500 -> (settings.voice * 0.65f + settings.mid * 0.35f)
                            freqHz in 3501..8000 -> (settings.acoustic * 0.5f + settings.treble * 0.5f)
                            else -> (settings.treble * 0.7f + settings.acoustic * 0.3f)
                        }.coerceIn(0f, 1f)

                        val calculatedLevel = (minLevel + (targetFactor * range)).toInt().toShort()
                        eq.setBandLevel(band.toShort(), calculatedLevel)
                    }
                }
            }
        } catch (t: Throwable) {
            Log.w(tag, "Erro ao ajustar bandas do Equalizer: ${t.message}")
        }

        // 3. Aplica reverberação
        try {
            presetReverb?.let { rev ->
                val preset = when {
                    settings.eighties > 0.65f -> PresetReverb.PRESET_LARGEHALL
                    settings.acoustic > 0.65f -> PresetReverb.PRESET_MEDIUMHALL
                    settings.delay > 0.50f -> PresetReverb.PRESET_LARGEROOM
                    settings.acoustic > 0.40f || settings.delay > 0.30f -> PresetReverb.PRESET_SMALLROOM
                    else -> PresetReverb.PRESET_NONE
                }
                rev.preset = preset
            }
        } catch (t: Throwable) {
            Log.w(tag, "Erro ao ajustar PresetReverb: ${t.message}")
        }
    }

    fun release() {
        try {
            equalizer?.release()
        } catch (_: Throwable) {}
        try {
            bassBoost?.release()
        } catch (_: Throwable) {}
        try {
            presetReverb?.release()
        } catch (_: Throwable) {}
        equalizer = null
        bassBoost = null
        presetReverb = null
        currentSessionId = null
    }
}
