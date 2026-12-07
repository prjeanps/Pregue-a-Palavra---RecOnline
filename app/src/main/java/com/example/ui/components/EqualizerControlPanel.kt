package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Hearing
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Piano
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SurroundSound
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.EqualizerPreset
import com.example.model.EqualizerSettings
import com.example.ui.theme.RecCyanAccent
import com.example.ui.theme.RecOrangeLight
import com.example.ui.theme.RecOrangePrimary
import kotlin.math.roundToInt

@Composable
fun EqualizerControlPanel(
    equalizerSettings: EqualizerSettings,
    selectedPreset: EqualizerPreset,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSelectPreset: (EqualizerPreset) -> Unit,
    onVoiceChange: (Float) -> Unit,
    onAcousticChange: (Float) -> Unit,
    onEightiesChange: (Float) -> Unit,
    onDelayChange: (Float) -> Unit,
    onBassChange: (Float) -> Unit,
    onMidChange: (Float) -> Unit,
    onTrebleChange: (Float) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("equalizer_panel_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header: Title, Preset Badge, Expand/Collapse Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpanded() }
                    .padding(bottom = if (isExpanded) 12.dp else 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(RecCyanAccent.copy(alpha = 0.25f), RecOrangePrimary.copy(alpha = 0.25f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = "Equalizador",
                            tint = RecCyanAccent,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Equalizador & Efeitos de Som",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "Preset atual: ${selectedPreset.label}",
                            style = MaterialTheme.typography.bodySmall,
                            color = RecCyanAccent,
                            fontSize = 12.sp
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleExpanded,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("toggle_equalizer_expand_button")
                    ) {
                        Icon(
                            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                            contentDescription = if (isExpanded) "Recolher Equalizador" else "Expandir Equalizador",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Quick Preset Chips (Always visible so user can switch with 1-click)
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(EqualizerPreset.values().toList()) { preset ->
                    val isSelected = preset == selectedPreset
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectPreset(preset) },
                        label = {
                            Text(
                                text = preset.label,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = RecOrangePrimary,
                            selectedLabelColor = Color.White,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        border = null,
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.testTag("equalizer_preset_${preset.name.lowercase()}")
                    )
                }
            }

            // Expanded Detailed Sliders (Voice, Acoustic, 80s, Delay, Bass, Mid, Treble)
            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {
                    // Category: Efeitos Especiais (Voz, Acústico, Anos 80, Delay)
                    SectionHeader(
                        icon = Icons.Default.Tune,
                        title = "EFEITOS ESPECIAIS DE ÁUDIO"
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // 1. Efeito Voz
                    EffectSliderItem(
                        icon = Icons.Default.Mic,
                        name = "Efeito Voz",
                        description = "Destaca vozes principais e ministração ao vivo",
                        value = equalizerSettings.voice,
                        onValueChange = onVoiceChange,
                        tintColor = Color(0xFFFF7043),
                        testTag = "slider_effect_voice"
                    )

                    // 2. Efeito Acústico
                    EffectSliderItem(
                        icon = Icons.Default.Piano,
                        name = "Efeito Acústico",
                        description = "Ambiência pura para violão, piano e worship acústico",
                        value = equalizerSettings.acoustic,
                        onValueChange = onAcousticChange,
                        tintColor = Color(0xFF26A69A),
                        testTag = "slider_effect_acoustic"
                    )

                    // 3. Efeito Anos 80
                    EffectSliderItem(
                        icon = Icons.Default.SurroundSound,
                        name = "Efeito Anos 80",
                        description = "Estilo retrô vintage clássico gospel com ambiência rica",
                        value = equalizerSettings.eighties,
                        onValueChange = onEightiesChange,
                        tintColor = Color(0xFFAB47BC),
                        testTag = "slider_effect_eighties"
                    )

                    // 4. Efeito Delay
                    EffectSliderItem(
                        icon = Icons.Default.Repeat,
                        name = "Efeito Delay",
                        description = "Eco e repetições espaciais para som envolvente",
                        value = equalizerSettings.delay,
                        onValueChange = onDelayChange,
                        tintColor = Color(0xFF29B6F6),
                        testTag = "slider_effect_delay"
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Category: Frequências Fundamentais (Grave, Médio, Agudo)
                    SectionHeader(
                        icon = Icons.Default.Equalizer,
                        title = "FREQUÊNCIAS DO EQUALIZADOR"
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // 5. Efeito Grave (Bass)
                    EffectSliderItem(
                        icon = Icons.Default.Hearing,
                        name = "Efeito Grave",
                        description = "Contrabaixo, bumbo da bateria e corpo rítmico",
                        value = equalizerSettings.bass,
                        onValueChange = onBassChange,
                        tintColor = Color(0xFFFF5252),
                        testTag = "slider_effect_bass"
                    )

                    // 6. Efeito Médio (Mid)
                    EffectSliderItem(
                        icon = Icons.Default.MusicNote,
                        name = "Efeito Médio",
                        description = "Guitarras, teclados e presença instrumental",
                        value = equalizerSettings.mid,
                        onValueChange = onMidChange,
                        tintColor = Color(0xFFFFB300),
                        testTag = "slider_effect_mid"
                    )

                    // 7. Efeito Agudo (Treble)
                    EffectSliderItem(
                        icon = Icons.Default.GraphicEq,
                        name = "Efeito Agudo",
                        description = "Pratos, claridade, brilho cristalino e ar",
                        value = equalizerSettings.treble,
                        onValueChange = onTrebleChange,
                        tintColor = Color(0xFF42A5F5),
                        testTag = "slider_effect_treble"
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Reset / Default button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = onReset,
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("reset_equalizer_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Restaurar",
                                modifier = Modifier.size(16.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Restaurar Padrão",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    icon: ImageVector,
    title: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = RecCyanAccent,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = RecCyanAccent,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun EffectSliderItem(
    icon: ImageVector,
    name: String,
    description: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    tintColor: Color,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(tintColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = name,
                            tint = tintColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Column {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = description,
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }

                // Percent display
                Text(
                    text = "${(value * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = tintColor,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }

            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = tintColor,
                    activeTrackColor = tintColor,
                    inactiveTrackColor = tintColor.copy(alpha = 0.2f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
            )
        }
    }
}
