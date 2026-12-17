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
import kotlin.random.Random

private data class FallingItem(
    var xNorm: Float,
    var yNorm: Float,
    val speed: Float,
    val radiusNorm: Float,
    val isStar: Boolean
)

@Composable
fun GameObstacleDodge(
    lang: AppLanguage,
    soundEngine: SoundEngine,
    onScoreChange: (Int) -> Unit,
    onFinish: (score: Int, won: Boolean) -> Unit
) {
    val palette = LocalArcadiaPalette.current

    var playerX by remember { mutableFloatStateOf(0.5f) }
    var items by remember { mutableStateOf<List<FallingItem>>(emptyList()) }
    var score by remember { mutableIntStateOf(0) }
    var lives by remember { mutableIntStateOf(3) }
    var gameOver by remember { mutableStateOf(false) }
    var canvasWidth by remember { mutableFloatStateOf(1f) }
    var tick by remember { mutableLongStateOf(0L) }

    LaunchedEffect(gameOver) {
        var lastNanos = 0L
        var spawnTimer = 0f
        var survivalAcc = 0f
        while (isActive && !gameOver) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) lastNanos = nanos
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
                lastNanos = nanos

                val difficulty = 1f + (score / 120f).coerceAtMost(2.2f)
                spawnTimer += dt
                if (spawnTimer >= (0.55f / difficulty).coerceAtLeast(0.22f)) {
                    spawnTimer = 0f
                    val isStar = Random.nextFloat() < 0.22f
                    items = items + FallingItem(
                        xNorm = Random.nextFloat() * 0.86f + 0.07f,
                        yNorm = -0.05f,
                        speed = (0.36f + Random.nextFloat() * 0.22f) * difficulty,
                        radiusNorm = if (isStar) 0.036f else (0.045f + Random.nextFloat() * 0.025f),
                        isStar = isStar
                    )
                }

                survivalAcc += dt
                if (survivalAcc >= 0.5f) {
                    survivalAcc = 0f
                    score += 3
                    onScoreChange(score)
                }

                val surviving = mutableListOf<FallingItem>()
                val playerY = 0.87f
                val playerR = 0.052f

                for (item in items) {
                    val ny = item.yNorm + item.speed * dt
                    val hit = abs(item.xNorm - playerX) < (item.radiusNorm + playerR * 0.85f) &&
                        abs(ny - playerY) < (item.radiusNorm + playerR * 0.85f)

                    if (hit) {
                        if (item.isStar) {
                            soundEngine.coin()
                            score += 20
                            onScoreChange(score)
                        } else {
                            soundEngine.lose()
                            lives--
                            if (lives <= 0) {
                                gameOver = true
                                onFinish(score, score >= 120)
                            }
                        }
                    } else if (ny < 1.08f) {
                        surviving.add(item.copy(yNorm = ny))
                    }
                }
                items = surviving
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
                text = if (lang == AppLanguage.AR) "اسحب يميناً ويساراً للتفادي" else "Drag left/right to dodge",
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
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFF0A1026), Color(0xFF1A0F3B)))
                    )
                    .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
                    .onSizeChanged { canvasWidth = it.width.toFloat().coerceAtLeast(1f) }
                    .pointerInput(Unit) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            playerX = (playerX + dragAmount.x / canvasWidth).coerceIn(0.08f, 0.92f)
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            playerX = (offset.x / canvasWidth).coerceIn(0.08f, 0.92f)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Use tick to force redraw at 60fps
                    @Suppress("UNUSED_VARIABLE")
                    val frame = tick

                    // Falling obstacles & stars
                    for (item in items) {
                        val cx = item.xNorm * size.width
                        val cy = item.yNorm * size.height
                        val r = item.radiusNorm * size.width
                        if (item.isStar) {
                            drawCircle(Color(0xFFFFD233).copy(alpha = 0.25f), radius = r * 1.5f, center = Offset(cx, cy))
                            drawCircle(Color(0xFFFFD233), radius = r, center = Offset(cx, cy))
                        } else {
                            drawRoundRect(
                                brush = Brush.linearGradient(listOf(Color(0xFFFF4D94), Color(0xFFFF7A45))),
                                topLeft = Offset(cx - r, cy - r),
                                size = Size(r * 2, r * 2),
                                cornerRadius = CornerRadius(r * 0.45f, r * 0.45f)
                            )
                        }
                    }

                    // Player neon glider
                    val px = playerX * size.width
                    val py = 0.87f * size.height
                    val pr = 0.052f * size.width
                    drawCircle(Color(0xFF00D2FF).copy(alpha = 0.25f), radius = pr * 1.6f, center = Offset(px, py))
                    drawCircle(
                        brush = Brush.linearGradient(listOf(Color(0xFF00D2FF), Color(0xFF7B2FF7))),
                        radius = pr,
                        center = Offset(px, py)
                    )
                    drawCircle(Color.White, radius = pr * 0.42f, center = Offset(px, py))
                }
            }
        }
    }
}
