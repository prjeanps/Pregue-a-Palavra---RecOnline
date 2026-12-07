package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ProgramItem
import com.example.ui.components.ProgramTimelineCard
import com.example.ui.theme.RecOrangePrimary

@Composable
fun ScheduleScreen(
    programs: List<ProgramItem>,
    currentProgram: ProgramItem,
    nextProgram: ProgramItem,
    currentTimeFormatted: String,
    modifier: Modifier = Modifier
) {
    val days = listOf("Hoje", "Segunda a Sexta", "Sábado", "Domingo")
    var selectedDay by remember { mutableStateOf("Hoje") }
    var expandedItemIndex by remember { mutableStateOf<String?>(currentProgram.id) }

    val infiniteTransition = rememberInfiniteTransition(label = "schedule_pulse_tab")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sched_pulse_alpha_tab"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Grade de Programação",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Horários e locutores da RecOnLine 24 horas",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Surface(
                shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Text(
                    text = currentTimeFormatted,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = RecOrangePrimary
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Day filter chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(days) { day ->
                val isSelected = selectedDay == day
                FilterChip(
                    selected = isSelected,
                    onClick = { selectedDay = day },
                    label = { Text(day, fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RecOrangePrimary,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.testTag("schedule_day_chip_$day")
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Program list
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(programs) { program ->
                val isCurrent = program.id == currentProgram.id
                val isNext = program.id == nextProgram.id
                val isExpanded = expandedItemIndex == program.id

                ProgramTimelineCard(
                    program = program,
                    isCurrent = isCurrent,
                    isNext = isNext,
                    isExpanded = isExpanded,
                    pulseAlpha = pulseAlpha,
                    onClick = {
                        expandedItemIndex = if (isExpanded) null else program.id
                    }
                )
            }
        }
    }
}
