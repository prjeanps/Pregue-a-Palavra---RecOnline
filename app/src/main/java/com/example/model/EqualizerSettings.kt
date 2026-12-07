package com.example.model

/**
 * Representa os ajustes do equalizador e efeitos de áudio.
 * Todos os valores variam de 0f a 1f (0% a 100%), com 0.5f sendo o padrão (neutro/balanceado).
 */
data class EqualizerSettings(
    val voice: Float = 0.50f,        // Efeito Voz (destaque vocal / médios vocais)
    val acoustic: Float = 0.50f,     // Efeito Acústico (ambiência cristalina / violão / piano)
    val eighties: Float = 0.50f,     // Efeito Anos 80 (estilo vintage sintetizador / chorus & reverb 80s)
    val delay: Float = 0.20f,        // Efeito Delay (eco / repetição espacial)
    val bass: Float = 0.55f,         // Efeito Grave (frequências baixas / bumbo / contrabaixo)
    val mid: Float = 0.50f,          // Efeito Médio (corpo e presença de instrumentos e voz)
    val treble: Float = 0.55f,       // Efeito Agudo (brilho, pratos e claridade)
    val isEnabled: Boolean = true
) {
    companion object {
        val BALANCED = EqualizerSettings(
            voice = 0.50f,
            acoustic = 0.50f,
            eighties = 0.20f,
            delay = 0.15f,
            bass = 0.50f,
            mid = 0.50f,
            treble = 0.50f
        )

        val BASS_BOOST = EqualizerSettings(
            voice = 0.50f,
            acoustic = 0.40f,
            eighties = 0.30f,
            delay = 0.10f,
            bass = 0.85f,
            mid = 0.45f,
            treble = 0.60f
        )

        val VOCAL = EqualizerSettings(
            voice = 0.90f,
            acoustic = 0.60f,
            eighties = 0.25f,
            delay = 0.25f,
            bass = 0.35f,
            mid = 0.75f,
            treble = 0.65f
        )

        val ACOUSTIC = EqualizerSettings(
            voice = 0.60f,
            acoustic = 0.90f,
            eighties = 0.20f,
            delay = 0.20f,
            bass = 0.45f,
            mid = 0.55f,
            treble = 0.75f
        )

        val EIGHTIES = EqualizerSettings(
            voice = 0.65f,
            acoustic = 0.30f,
            eighties = 0.90f,
            delay = 0.45f,
            bass = 0.60f,
            mid = 0.65f,
            treble = 0.80f
        )
    }
}
