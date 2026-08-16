package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.DeepIndigoCard
import com.example.ui.theme.GlowIndigo
import com.example.ui.theme.GlowTeal
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.TealAccent
import kotlin.math.sin

@Composable
fun WaveformVisualizer(
    isRecording: Boolean,
    rmsDb: Float,
    modifier: Modifier = Modifier,
    barCount: Int = 32
) {
    val infiniteTransition = rememberInfiniteTransition(label = "waveform_anim")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "phase"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
    ) {
        val width = size.width
        val height = size.height
        val barWidth = (width / (barCount * 1.5f)).coerceIn(4f, 16f)
        val spacing = (width - (barCount * barWidth)) / (barCount + 1)
        val centerY = height / 2

        for (i in 0 until barCount) {
            val x = spacing + i * (barWidth + spacing)

            val baseHeight = if (isRecording) {
                val normalizedRms = (rmsDb / 10f).coerceIn(0.15f, 1f)
                val wave1 = sin(phase + (i * 0.35f)) * 0.4f + 0.6f
                val wave2 = sin(phase * 1.5f + (i * 0.2f)) * 0.3f + 0.5f
                val waveFactor = (wave1 + wave2) / 2f
                (height * 0.85f * normalizedRms * waveFactor * pulseScale).coerceIn(8f, height * 0.95f)
            } else {
                // Idle gentle resting wave
                val idleWave = sin((i * 0.3f)) * 0.2f + 0.3f
                height * 0.2f * idleWave
            }

            val top = centerY - (baseHeight / 2)
            val barBrush = Brush.verticalGradient(
                colors = if (isRecording) {
                    listOf(TealAccent, IndigoAccent)
                } else {
                    listOf(TealAccent.copy(alpha = 0.3f), DeepIndigoCard)
                },
                startY = top,
                endY = top + baseHeight
            )

            drawRoundRect(
                brush = barBrush,
                topLeft = Offset(x, top),
                size = Size(barWidth, baseHeight),
                cornerRadius = CornerRadius(barWidth / 2, barWidth / 2)
            )
        }
    }
}

@Composable
fun PulsingRecordingRing(
    isRecording: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "ring_anim")
    val scale1 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scale1"
    )
    val alpha1 by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha1"
    )

    val scale2 by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, delayMillis = 400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scale2"
    )
    val alpha2 by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, delayMillis = 400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "alpha2"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        if (isRecording) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val radius = (size.minDimension / 2) * 0.72f
                val center = Offset(size.width / 2, size.height / 2)

                // Outer pulse wave 2
                drawCircle(
                    color = IndigoAccent.copy(alpha = alpha2),
                    radius = radius * scale2,
                    center = center,
                    style = Stroke(width = 3.dp.toPx())
                )

                // Inner pulse wave 1
                drawCircle(
                    color = TealAccent.copy(alpha = alpha1),
                    radius = radius * scale1,
                    center = center,
                    style = Stroke(width = 4.dp.toPx())
                )

                // Glow background aura
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(GlowTeal.copy(alpha = 0.5f), GlowIndigo.copy(alpha = 0.2f), Color.Transparent),
                        center = center,
                        radius = radius * 1.4f
                    ),
                    radius = radius * 1.4f,
                    center = center
                )
            }
        }
    }
}
