package com.example.myapplication.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import kotlin.random.Random

@Composable
fun AudioWaveformVisualizer(
    modifier: Modifier = Modifier,
    isRecording: Boolean = false,
    isPlaying: Boolean = false,
    amplitude: Float = 0f,
    barCount: Int = 30
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.tertiary
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)

    val phaseAnim = remember { Animatable(0f) }

    LaunchedEffect(isRecording || isPlaying) {
        if (isRecording || isPlaying) {
            phaseAnim.animateTo(
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                )
            )
        } else {
            phaseAnim.snapTo(0f)
        }
    }

    Box(modifier = modifier.fillMaxWidth().height(80.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(80.dp)) {
            val canvasWidth = size.width
            val canvasHeight = size.height
            val barWidth = (canvasWidth / (barCount * 1.5f)).coerceAtLeast(6f)
            val gap = barWidth * 0.5f

            val brush = Brush.verticalGradient(
                colors = listOf(primaryColor, secondaryColor)
            )

            for (i in 0 until barCount) {
                val x = i * (barWidth + gap) + gap

                val factor = if (isRecording) {
                    // Dynamic height based on MIC amplitude + index variation
                    val wave = Math.sin((i.toDouble() / barCount) * Math.PI).toFloat()
                    val randomBoost = (Random.nextFloat() * 0.3f) + 0.7f
                    (amplitude * wave * randomBoost).coerceIn(0.08f, 1.0f)
                } else if (isPlaying) {
                    // Animated sinusoidal wave when playing
                    val phase = phaseAnim.value * 2 * Math.PI.toFloat()
                    val wave = (Math.sin((i * 0.4f + phase).toDouble()) + 1.2) / 2.2
                    (wave.toFloat()).coerceIn(0.15f, 0.95f)
                } else {
                    // Static subtle height when idle
                    0.08f
                }

                val barHeight = (canvasHeight * factor).coerceAtLeast(6f)
                val topY = (canvasHeight - barHeight) / 2f

                drawRoundRect(
                    brush = if (isRecording || isPlaying) brush else Brush.linearGradient(listOf(inactiveColor, inactiveColor)),
                    topLeft = Offset(x, topY),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
                )
            }
        }
    }
}
