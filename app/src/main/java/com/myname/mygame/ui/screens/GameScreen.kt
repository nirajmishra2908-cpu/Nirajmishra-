package com.myname.mygame.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.myname.mygame.ui.theme.BallCoral
import com.myname.mygame.ui.theme.BallHighlight
import com.myname.mygame.ui.theme.CyanSecondaryDark
import com.myname.mygame.ui.theme.UrgentRed
import kotlinx.coroutines.delay
import kotlin.math.hypot
import kotlin.random.Random

/**
 * Game Screen:
 * Simple Tap Game where the player taps a moving ball to score points
 * within a 30-second countdown timer.
 */
@Composable
fun GameScreen(
    highScore: Int,
    onBallTapped: () -> Unit,
    onBackClick: () -> Unit,
    onGameOver: (finalScore: Int) -> Unit
) {
    val totalSeconds = 30

    var score by remember { mutableIntStateOf(0) }
    var timeLeft by remember { mutableIntStateOf(totalSeconds) }
    var isGameFinished by remember { mutableStateOf(false) }

    // Visual tap burst ring state
    var burstCenter by remember { mutableStateOf<Offset?>(null) }
    var burstAlpha by remember { mutableFloatStateOf(0f) }
    var burstRadius by remember { mutableFloatStateOf(0f) }

    // Ball position and velocity in pixels
    var ballX by remember { mutableFloatStateOf(-1f) }
    var ballY by remember { mutableFloatStateOf(-1f) }
    var velocityX by remember { mutableFloatStateOf(380f) }
    var velocityY by remember { mutableFloatStateOf(320f) }

    // 30-second countdown timer
    LaunchedEffect(Unit) {
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
        }
        if (!isGameFinished) {
            isGameFinished = true
            onGameOver(score)
        }
    }

    val displayedBest = maxOf(highScore, score)
    val timerUrgent = timeLeft <= 5

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Top HUD Card: Back button, Score, High Score, Timer
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Home"
                            )
                        }

                        HudStat(
                            label = "Score",
                            value = score.toString(),
                            valueColor = MaterialTheme.colorScheme.primary
                        )

                        HudStat(
                            label = "Best",
                            value = displayedBest.toString(),
                            valueColor = MaterialTheme.colorScheme.secondary
                        )

                        HudStat(
                            label = "Time",
                            value = "${timeLeft}s",
                            valueColor = if (timerUrgent) UrgentRed else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { timeLeft / totalSeconds.toFloat() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                        color = if (timerUrgent) UrgentRed else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Playable Arena Box
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(22.dp)
                    )
            ) {
                val density = LocalDensity.current
                val arenaWidthPx = constraints.maxWidth.toFloat()
                val arenaHeightPx = constraints.maxHeight.toFloat()
                val ballRadiusPx = with(density) { 36.dp.toPx() }
                val touchPaddingPx = with(density) { 18.dp.toPx() }

                // Initialize ball near center when layout size is ready
                LaunchedEffect(arenaWidthPx, arenaHeightPx) {
                    if (arenaWidthPx > 0f && arenaHeightPx > 0f && ballX < 0f) {
                        ballX = arenaWidthPx / 2f
                        ballY = arenaHeightPx / 2f
                    }
                }

                // Frame-by-frame smooth movement loop
                LaunchedEffect(arenaWidthPx, arenaHeightPx, isGameFinished) {
                    if (arenaWidthPx <= 0f || arenaHeightPx <= 0f) return@LaunchedEffect

                    var lastNanos = withFrameNanos { it }
                    while (!isGameFinished) {
                        val currentNanos = withFrameNanos { it }
                        val dt = ((currentNanos - lastNanos) / 1_000_000_000f).coerceAtMost(0.05f)
                        lastNanos = currentNanos

                        if (ballX >= 0f && ballY >= 0f) {
                            var nextX = ballX + velocityX * dt
                            var nextY = ballY + velocityY * dt

                            // Bounce smoothly off arena edges
                            if (nextX - ballRadiusPx < 0f) {
                                nextX = ballRadiusPx
                                velocityX = kotlin.math.abs(velocityX)
                            } else if (nextX + ballRadiusPx > arenaWidthPx) {
                                nextX = arenaWidthPx - ballRadiusPx
                                velocityX = -kotlin.math.abs(velocityX)
                            }

                            if (nextY - ballRadiusPx < 0f) {
                                nextY = ballRadiusPx
                                velocityY = kotlin.math.abs(velocityY)
                            } else if (nextY + ballRadiusPx > arenaHeightPx) {
                                nextY = arenaHeightPx - ballRadiusPx
                                velocityY = -kotlin.math.abs(velocityY)
                            }

                            ballX = nextX
                            ballY = nextY
                        }

                        // Fade out tap burst ring
                        if (burstAlpha > 0f) {
                            burstRadius += 260f * dt
                            burstAlpha = (burstAlpha - 2.6f * dt).coerceAtLeast(0f)
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(arenaWidthPx, arenaHeightPx, isGameFinished) {
                            detectTapGestures { tapOffset ->
                                if (isGameFinished || ballX < 0f) return@detectTapGestures

                                val distance = hypot(tapOffset.x - ballX, tapOffset.y - ballY)
                                if (distance <= ballRadiusPx + touchPaddingPx) {
                                    // Player hit the moving ball!
                                    score += 1
                                    onBallTapped()

                                    // Trigger tap burst animation at the hit position
                                    burstCenter = Offset(ballX, ballY)
                                    burstRadius = ballRadiusPx
                                    burstAlpha = 1f

                                    // Jump ball to a new random spot and slightly ramp speed
                                    val minX = ballRadiusPx + 12f
                                    val maxX = (arenaWidthPx - ballRadiusPx - 12f).coerceAtLeast(minX + 1f)
                                    val minY = ballRadiusPx + 12f
                                    val maxY = (arenaHeightPx - ballRadiusPx - 12f).coerceAtLeast(minY + 1f)

                                    ballX = minX + Random.nextFloat() * (maxX - minX)
                                    ballY = minY + Random.nextFloat() * (maxY - minY)

                                    val baseSpeed = 380f + (score * 10f).coerceAtMost(320f)
                                    velocityX = if (Random.nextBoolean()) baseSpeed else -baseSpeed
                                    velocityY = if (Random.nextBoolean()) baseSpeed * 0.85f else -baseSpeed * 0.85f
                                }
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Draw tap burst feedback ring
                        val centerBurst = burstCenter
                        if (centerBurst != null && burstAlpha > 0f) {
                            drawCircle(
                                color = CyanSecondaryDark.copy(alpha = burstAlpha),
                                radius = burstRadius,
                                center = centerBurst,
                                style = Stroke(width = 6f)
                            )
                        }

                        // Draw the moving target ball
                        if (ballX >= 0f && ballY >= 0f) {
                            val center = Offset(ballX, ballY)

                            // Soft outer ring
                            drawCircle(
                                color = CyanSecondaryDark.copy(alpha = 0.25f),
                                radius = ballRadiusPx + 10f,
                                center = center
                            )

                            // Vibrant radial ball body
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(BallHighlight, BallCoral),
                                    center = Offset(
                                        ballX - ballRadiusPx * 0.3f,
                                        ballY - ballRadiusPx * 0.3f
                                    ),
                                    radius = ballRadiusPx * 1.35f
                                ),
                                radius = ballRadiusPx,
                                center = center
                            )

                            // Crisp highlight dot
                            drawCircle(
                                color = Color.White.copy(alpha = 0.85f),
                                radius = ballRadiusPx * 0.22f,
                                center = Offset(
                                    ballX - ballRadiusPx * 0.28f,
                                    ballY - ballRadiusPx * 0.28f
                                )
                            )
                        }
                    }

                    // Helpful hint when round begins
                    if (score == 0 && timeLeft >= 27) {
                        Text(
                            text = "Tap the moving ball!",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HudStat(
    label: String,
    value: String,
    valueColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = valueColor
        )
    }
}
