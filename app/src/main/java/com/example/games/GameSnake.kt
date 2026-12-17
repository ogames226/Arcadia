package com.example.games

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEngine
import com.example.model.AppLanguage
import com.example.ui.theme.LocalArcadiaPalette
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.random.Random

private enum class SnakeDir(val dx: Int, val dy: Int) {
    UP(0, -1), DOWN(0, 1), LEFT(-1, 0), RIGHT(1, 0)
}

private data class GridPt(val x: Int, val y: Int)

@Composable
fun GameSnake(
    lang: AppLanguage,
    soundEngine: SoundEngine,
    onScoreChange: (Int) -> Unit,
    onFinish: (score: Int, won: Boolean) -> Unit
) {
    val palette = LocalArcadiaPalette.current
    val cols = 16
    val rows = 18

    var snake by remember { mutableStateOf(listOf(GridPt(8, 9), GridPt(7, 9), GridPt(6, 9))) }
    var dir by remember { mutableStateOf(SnakeDir.RIGHT) }
    var nextDir by remember { mutableStateOf(SnakeDir.RIGHT) }
    var food by remember { mutableStateOf(GridPt(12, 9)) }
    var score by remember { mutableIntStateOf(0) }
    var dead by remember { mutableStateOf(false) }

    fun spawnFood(body: List<GridPt>): GridPt {
        val occupied = body.toSet()
        val free = mutableListOf<GridPt>()
        for (y in 0 until rows) for (x in 0 until cols) {
            val pt = GridPt(x, y)
            if (pt !in occupied) free.add(pt)
        }
        return if (free.isEmpty()) GridPt(0, 0) else free[Random.nextInt(free.size)]
    }

    fun setDirection(d: SnakeDir) {
        if (d.dx + dir.dx != 0 || d.dy + dir.dy != 0) {
            nextDir = d
        }
    }

    LaunchedEffect(dead) {
        while (!dead) {
            val tickMs = (145L - (score / 10) * 3L).coerceAtLeast(75L)
            delay(tickMs)
            dir = nextDir
            val head = snake.first()
            val newHead = GridPt(head.x + dir.dx, head.y + dir.dy)

            val hitWall = newHead.x !in 0 until cols || newHead.y !in 0 until rows
            val ateFood = newHead == food
            val bodyToCheck = if (ateFood) snake else snake.dropLast(1)
            val hitSelf = newHead in bodyToCheck

            if (hitWall || hitSelf) {
                dead = true
                onFinish(score, score >= 100)
                break
            }

            val updatedSnake = if (ateFood) {
                soundEngine.coin()
                score += 10
                onScoreChange(score)
                val full = listOf(newHead) + snake
                food = spawnFood(full)
                full
            } else {
                listOf(newHead) + snake.dropLast(1)
            }
            snake = updatedSnake
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = if (lang == AppLanguage.AR) "اسحب أو استخدم الأسهم لتوجيه الثعبان" else "Swipe or use arrows to steer the snake",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary
        )

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            var dragX by remember { mutableFloatStateOf(0f) }
            var dragY by remember { mutableFloatStateOf(0f) }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.surface)
                    .border(1.5.dp, palette.border, RoundedCornerShape(22.dp))
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { dragX = 0f; dragY = 0f },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragX += dragAmount.x
                                dragY += dragAmount.y
                                if (abs(dragX) > 28f || abs(dragY) > 28f) {
                                    if (abs(dragX) > abs(dragY)) {
                                        setDirection(if (dragX > 0) SnakeDir.RIGHT else SnakeDir.LEFT)
                                    } else {
                                        setDirection(if (dragY > 0) SnakeDir.DOWN else SnakeDir.UP)
                                    }
                                    dragX = 0f
                                    dragY = 0f
                                }
                            }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
                    val cellW = size.width / cols
                    val cellH = size.height / rows

                    // Subtle grid dots
                    for (y in 0 until rows) {
                        for (x in 0 until cols) {
                            drawCircle(
                                color = palette.border.copy(alpha = 0.25f),
                                radius = 1.5f,
                                center = Offset((x + 0.5f) * cellW, (y + 0.5f) * cellH)
                            )
                        }
                    }

                    // Food glow
                    val foodCenter = Offset((food.x + 0.5f) * cellW, (food.y + 0.5f) * cellH)
                    drawCircle(
                        color = Color(0xFFFF4D94).copy(alpha = 0.28f),
                        radius = minOf(cellW, cellH) * 0.62f,
                        center = foodCenter
                    )
                    drawCircle(
                        color = Color(0xFFFF4D94),
                        radius = minOf(cellW, cellH) * 0.36f,
                        center = foodCenter
                    )

                    // Snake segments
                    snake.forEachIndexed { idx, seg ->
                        val color = if (idx == 0) Color(0xFF18D96B) else Color(0xFF00B8A9)
                        val pad = if (idx == 0) 1.5f else 2.5f
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(seg.x * cellW + pad, seg.y * cellH + pad),
                            size = Size(cellW - pad * 2, cellH - pad * 2),
                            cornerRadius = CornerRadius(cellW * 0.3f, cellW * 0.3f)
                        )
                    }
                }
            }

            // On-screen D-pad
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                FilledTonalIconButton(onClick = { setDirection(SnakeDir.UP) }) {
                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Up")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    FilledTonalIconButton(onClick = { setDirection(SnakeDir.LEFT) }) {
                        Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = "Left")
                    }
                    FilledTonalIconButton(onClick = { setDirection(SnakeDir.DOWN) }) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Down")
                    }
                    FilledTonalIconButton(onClick = { setDirection(SnakeDir.RIGHT) }) {
                        Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = "Right")
                    }
                }
            }
        }
    }
}
