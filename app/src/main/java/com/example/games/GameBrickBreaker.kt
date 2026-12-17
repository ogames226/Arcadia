package com.example.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEngine
import com.example.model.AppLanguage
import com.example.ui.theme.LocalArcadiaPalette
import kotlinx.coroutines.isActive
import kotlin.math.abs

private data class Brick(
    val row: Int,
    val col: Int,
    val hp: Int,
    val color: Color
)

private val brickRowColors = listOf(
    Color(0xFFFF4D94),
    Color(0xFFFF8C42),
    Color(0xFFFFD233),
    Color(0xFF18D96B),
    Color(0xFF28B8FA)
)

private fun createInitialBricks(): List<Brick> {
    val list = mutableListOf<Brick>()
    for (r in 0 until 5) {
        for (c in 0 until 7) {
            list.add(Brick(r, c, hp = if (r == 0) 2 else 1, color = brickRowColors[r]))
        }
    }
    return list
}

@Composable
fun GameBrickBreaker(
    lang: AppLanguage,
    soundEngine: SoundEngine,
    onScoreChange: (Int) -> Unit,
    onFinish: (score: Int, won: Boolean) -> Unit
) {
    val palette = LocalArcadiaPalette.current

    var paddleX by remember { mutableFloatStateOf(0.5f) }
    var ballX by remember { mutableFloatStateOf(0.5f) }
    var ballY by remember { mutableFloatStateOf(0.80f) }
    var velX by remember { mutableFloatStateOf(0.42f) }
    var velY by remember { mutableFloatStateOf(-0.58f) }
    var bricks by remember { mutableStateOf(createInitialBricks()) }
    var lives by remember { mutableIntStateOf(3) }
    var score by remember { mutableIntStateOf(0) }
    var ended by remember { mutableStateOf(false) }
    var canvasWidth by remember { mutableFloatStateOf(1f) }
    var tick by remember { mutableLongStateOf(0L) }

    val paddleW = 0.24f
    val paddleY = 0.89f
    val ballR = 0.022f

    LaunchedEffect(ended) {
        var lastNanos = 0L
        while (isActive && !ended) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) lastNanos = nanos
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.04f)
                lastNanos = nanos

                var nx = ballX + velX * dt
                var ny = ballY + velY * dt

                // Wall bounces
                if (nx < ballR) {
                    nx = ballR
                    velX = abs(velX)
                    soundEngine.bounce()
                } else if (nx > 1f - ballR) {
                    nx = 1f - ballR
                    velX = -abs(velX)
                    soundEngine.bounce()
                }
                if (ny < ballR) {
                    ny = ballR
                    velY = abs(velY)
                    soundEngine.bounce()
                }

                // Paddle bounce
                if (velY > 0 && ny + ballR >= paddleY && ny - ballR <= paddleY + 0.03f &&
                    abs(nx - paddleX) <= paddleW / 2f + ballR
                ) {
                    soundEngine.bounce()
                    ny = paddleY - ballR
                    val offset = ((nx - paddleX) / (paddleW / 2f)).coerceIn(-1f, 1f)
                    velX = offset * 0.62f
                    velY = -abs(velY).coerceAtLeast(0.54f)
                }

                // Brick collisions
                val brickW = 1f / 7f
                val brickH = 0.052f
                val topOffset = 0.08f
                val updatedBricks = mutableListOf<Brick>()
                var hitOne = false

                for (b in bricks) {
                    val left = b.col * brickW + 0.008f
                    val right = (b.col + 1) * brickW - 0.008f
                    val top = topOffset + b.row * (brickH + 0.012f)
                    val bottom = top + brickH

                    if (!hitOne && nx + ballR > left && nx - ballR < right && ny + ballR > top && ny - ballR < bottom) {
                        hitOne = true
                        soundEngine.pop()
                        velY = -velY
                        score += 10
                        onScoreChange(score)
                        if (b.hp > 1) {
                            updatedBricks.add(b.copy(hp = b.hp - 1))
                        }
                    } else {
                        updatedBricks.add(b)
                    }
                }
                bricks = updatedBricks

                if (bricks.isEmpty()) {
                    ended = true
                    val finalScore = score + lives * 30
                    onScoreChange(finalScore)
                    onFinish(finalScore, true)
                } else if (ny > 1.03f) {
                    soundEngine.lose()
                    lives--
                    if (lives <= 0) {
                        ended = true
                        onFinish(score, false)
                    } else {
                        nx = paddleX
                        ny = 0.80f
                        velX = if (velX >= 0) 0.40f else -0.40f
                        velY = -0.58f
                    }
                }

                ballX = nx
                ballY = ny
                tick++
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (lang == AppLanguage.AR) "اسحب المضرب لتحطيم الطوب" else "Drag paddle to smash bricks",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
            Text(
                text = "❤️".repeat(lives.coerceAtLeast(0)),
                style = MaterialTheme.typography.titleMedium
            )
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0E0922))
                    .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
                    .onSizeChanged { canvasWidth = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            paddleX = (paddleX + dragAmount.x / canvasWidth).coerceIn(paddleW / 2f, 1f - paddleW / 2f)
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            paddleX = (offset.x / canvasWidth).coerceIn(paddleW / 2f, 1f - paddleW / 2f)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    @Suppress("UNUSED_VARIABLE")
                    val frame = tick

                    val brickW = size.width / 7f
                    val brickH = size.height * 0.052f
                    val topOffset = size.height * 0.08f
                    val gap = size.width * 0.008f

                    for (b in bricks) {
                        val left = b.col * brickW + gap
                        val top = topOffset + b.row * (brickH + size.height * 0.012f)
                        drawRoundRect(
                            color = if (b.hp > 1) Color.White else b.color,
                            topLeft = Offset(left, top),
                            size = Size(brickW - gap * 2, brickH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        if (b.hp > 1) {
                            drawRoundRect(
                                color = b.color.copy(alpha = 0.85f),
                                topLeft = Offset(left + 3f, top + 3f),
                                size = Size(brickW - gap * 2 - 6f, brickH - 6f),
                                cornerRadius = CornerRadius(8f, 8f)
                            )
                        }
                    }

                    // Paddle
                    val pw = paddleW * size.width
                    val ph = size.height * 0.025f
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(Color(0xFF9D3BFF), Color(0xFFF0449B))),
                        topLeft = Offset(paddleX * size.width - pw / 2f, paddleY * size.height),
                        size = Size(pw, ph),
                        cornerRadius = CornerRadius(ph / 2f, ph / 2f)
                    )

                    // Ball
                    val br = ballR * size.width
                    drawCircle(
                        color = Color.White,
                        radius = br,
                        center = Offset(ballX * size.width, ballY * size.height)
                    )
                }
            }
        }
    }
}
