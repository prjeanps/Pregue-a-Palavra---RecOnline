package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.RecCyanAccent
import com.example.ui.theme.RecOrangeLight
import com.example.ui.theme.RecOrangePrimary

@Composable
fun AudioEqualizerVisualizer(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    barCount: Int = 18,
    maxHeight: Dp = 48.dp
) {
    val transition = rememberInfiniteTransition(label = "equalizer_anim")

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(maxHeight),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        val delays = listOf(0, 150, 300, 200, 450, 100, 350, 250, 50, 400, 180, 320, 280, 120, 390, 80, 230, 160)

        for (i in 0 until barCount) {
            val delay = delays.getOrElse(i) { (i * 70) % 500 }
            val heightFraction by transition.animateFloat(
                initialValue = 0.15f,
                targetValue = if (isPlaying) 0.95f else 0.15f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 350 + (i % 5) * 80,
                        delayMillis = delay,
                        easing = FastOutSlowInEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar_$i"
            )

            val barHeight = if (isPlaying) {
                maxHeight * heightFraction
            } else {
                maxHeight * 0.12f
            }

            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(barHeight)
                    .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                RecOrangeLight,
                                RecOrangePrimary,
                                if (i % 4 == 0) RecCyanAccent else RecOrangePrimary
                            )
                        )
                    )
            )
        }
    }
}
