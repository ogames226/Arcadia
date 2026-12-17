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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEngine
import com.example.model.AppLanguage
import com.example.ui.theme.LocalArcadiaPalette
import kotlinx.coroutines.isActive
import kotlin.math.*
import kotlin.random.Random

private val bubblePalette = listOf(
    Color(0xFFFF4D94),
    Color(0xFF28B8FA),
    Color(0xFF18D96B),
    Color(0xFFFFD233),
    Color(0xFF9C47FF)
)

private const val B_ROWS = 10
private const val B_COLS = 8

private data class FlyingBubble(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    val colorIdx: Int
)

@Composable
fun GameBubbleShooter(
    lang: AppLanguage,
    soundEngine: SoundEngine,
    onScoreChange: (Int) -> Unit,
    onFinish: (score: Int, won: Boolean) -> Unit
) {
    val palette = LocalArcadiaPalette.current

    var grid by remember {
        mutableStateOf(
            Array(B_ROWS) { r ->
                IntArray(B_COLS) { if (r < 4) Random.nextInt(bubblePalette.size) else -1 }
            }
        )
    }
    var aimAngle by remember { mutableFloatStateOf(-PI.toFloat() / 2f) }
    var currentColor by remember { mutableIntStateOf(Random.nextInt(bubblePalette.size)) }
    var nextColor by remember { mutableIntStateOf(Random.nextInt(bubblePalette.size)) }
    var flying by remember { mutableStateOf<FlyingBubble?>(null) }
    var shotsLeft by remember { mutableIntStateOf(28) }
    var score by remember { mutableIntStateOf(0) }
    var ended by remember { mutableStateOf(false) }
    var boxW by remember { mutableFloatStateOf(1f) }
    var boxH by remember { mutableFloatStateOf(1f) }
    var tick by remember { mutableLongStateOf(0L) }

    fun cellCenter(r: Int, c: Int, cellR: Float): Offset {
        val xOffset = if (r % 2 == 1) cellR else 0f
        return Offset(
            x = cellR * 1.15f + c * cellR * 2.05f + xOffset,
            y = cellR * 1.15f + r * cellR * 1.80f
        )
    }

    fun popClusterAndDrop(startR: Int, startC: Int, colorIdx: Int, g: Array<IntArray>): Int {
        val visited = mutableSetOf<Pair<Int, Int>>()
        val queue = ArrayDeque<Pair<Int, Int>>()
        queue.add(startR to startC)
        visited.add(startR to startC)

        fun neighbors(r: Int, c: Int): List<Pair<Int, Int>> {
            val offsets = if (r % 2 == 0) {
                listOf(-1 to -1, -1 to 0, 0 to -1, 0 to 1, 1 to -1, 1 to 0)
            } else {
                listOf(-1 to 0, -1 to 1, 0 to -1, 0 to 1, 1 to 0, 1 to 1)
            }
            return offsets.mapNotNull { (dr, dc) ->
                val nr = r + dr
                val nc = c + dc
                if (nr in 0 until B_ROWS && nc in 0 until B_COLS) nr to nc else null
            }
        }

        while (queue.isNotEmpty()) {
            val (r, c) = queue.removeFirst()
            for ((nr, nc) in neighbors(r, c)) {
                if ((nr to nc) !in visited && g[nr][nc] == colorIdx) {
                    visited.add(nr to nc)
                    queue.add(nr to nc)
                }
            }
        }

        var popped = 0
        if (visited.size >= 3) {
            for ((r, c) in visited) {
                g[r][c] = -1
                popped++
            }
            // Drop floating islands not connected to top row
            val anchored = mutableSetOf<Pair<Int, Int>>()
            val q = ArrayDeque<Pair<Int, Int>>()
            for (c in 0 until B_COLS) {
                if (g[0][c] != -1) {
                    anchored.add(0 to c)
                    q.add(0 to c)
                }
            }
            while (q.isNotEmpty()) {
                val (r, c) = q.removeFirst()
                for ((nr, nc) in neighbors(r, c)) {
                    if ((nr to nc) !in anchored && g[nr][nc] != -1) {
                        anchored.add(nr to nc)
                        q.add(nr to nc)
                    }
                }
            }
            for (r in 0 until B_ROWS) {
                for (c in 0 until B_COLS) {
                    if (g[r][c] != -1 && (r to c) !in anchored) {
                        g[r][c] = -1
                        popped += 2
                    }
                }
            }
        }
        return popped
    }

    fun shootBubble() {
        if (flying != null || ended || shotsLeft <= 0) return
        soundEngine.tap()
        val speed = 0.95f
        flying = FlyingBubble(
            x = 0.5f,
            y = 0.90f,
            vx = cos(aimAngle) * speed,
            vy = sin(aimAngle) * speed,
            colorIdx = currentColor
        )
        currentColor = nextColor
        nextColor = Random.nextInt(bubblePalette.size)
        shotsLeft--
    }

    LaunchedEffect(ended) {
        var lastNanos = 0L
        while (isActive && !ended) {
            withFrameNanos { nanos ->
                if (lastNanos == 0L) lastNanos = nanos
                val dt = ((nanos - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.04f)
                lastNanos = nanos

                val fb = flying
                if (fb != null) {
                    val cellR = 1f / (B_COLS * 2.15f)
                    var nx = fb.x + fb.vx * dt
                    var ny = fb.y + fb.vy * dt
                    var nvx = fb.vx

                    if (nx < cellR) {
                        nx = cellR
                        nvx = abs(nvx)
                        soundEngine.bounce()
                    } else if (nx > 1f - cellR) {
                        nx = 1f - cellR
                        nvx = -abs(nvx)
                        soundEngine.bounce()
                    }

                    // Check collision with existing bubbles or ceiling
                    var snapped = ny <= cellR * 1.2f
                    if (!snapped) {
                        outer@ for (r in 0 until B_ROWS) {
                            for (c in 0 until B_COLS) {
                                if (grid[r][c] != -1) {
                                    val cc = cellCenter(r, c, cellR)
                                    val dx = nx - cc.x
                                    val dy = ny - cc.y
                                    if (dx * dx + dy * dy <= (cellR * 1.9f) * (cellR * 1.9f)) {
                                        snapped = true
                                        break@outer
                                    }
                                }
                            }
                        }
                    }

                    if (snapped) {
                        // Find closest empty slot
                        var bestR = 0
                        var bestC = 0
                        var bestDist = Float.MAX_VALUE
                        for (r in 0 until B_ROWS) {
                            for (c in 0 until B_COLS) {
                                if (grid[r][c] == -1) {
                                    val cc = cellCenter(r, c, cellR)
                                    val d = (nx - cc.x) * (nx - cc.x) + (ny - cc.y) * (ny - cc.y)
                                    if (d < bestDist) {
                                        bestDist = d
                                        bestR = r
                                        bestC = c
                                    }
                                }
                            }
                        }
                        val nextGrid = Array(B_ROWS) { r -> grid[r].copyOf() }
                        nextGrid[bestR][bestC] = fb.colorIdx
                        val popped = popClusterAndDrop(bestR, bestC, fb.colorIdx, nextGrid)
                        if (popped > 0) {
                            soundEngine.pop()
                            score += popped * 15
                            onScoreChange(score)
                        } else {
                            soundEngine.tap()
                        }
                        grid = nextGrid
                        flying = null

                        val anyLeft = nextGrid.any { row -> row.any { it != -1 } }
                        val overflow = nextGrid[B_ROWS - 1].any { it != -1 }
                        if (!anyLeft) {
                            ended = true
                            val bonus = shotsLeft * 10
                            val finalScore = score + bonus
                            onScoreChange(finalScore)
                            onFinish(finalScore, true)
                        } else if (overflow || shotsLeft <= 0) {
                            ended = true
                            onFinish(score, score >= 140)
                        }
                    } else {
                        flying = fb.copy(x = nx, y = ny, vx = nvx)
                    }
                }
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
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (lang == AppLanguage.AR) "صوّب ثم اترك للإطلاق" else "Aim & release to shoot",
                style = MaterialTheme.typography.bodyMedium,
                color = palette.textSecondary
            )
            Text(
                text = if (lang == AppLanguage.AR) "طلقات: $shotsLeft" else "Shots: $shotsLeft",
                style = MaterialTheme.typography.titleMedium,
                color = palette.accent
            )
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xFF0E0A24))
                    .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
                    .onSizeChanged {
                        boxW = it.width.toFloat().coerceAtLeast(1f)
                        boxH = it.height.toFloat().coerceAtLeast(1f)
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDrag = { change, _ ->
                                change.consume()
                                val dx = change.position.x - boxW * 0.5f
                                val dy = change.position.y - boxH * 0.90f
                                val angle = atan2(dy, dx).coerceIn(-PI.toFloat() + 0.22f, -0.22f)
                                aimAngle = angle
                            },
                            onDragEnd = { shootBubble() }
                        )
                    }
                    .pointerInput(Unit) {
                        detectTapGestures { pos ->
                            val dx = pos.x - boxW * 0.5f
                            val dy = pos.y - boxH * 0.90f
                            aimAngle = atan2(dy, dx).coerceIn(-PI.toFloat() + 0.22f, -0.22f)
                            shootBubble()
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    @Suppress("UNUSED_VARIABLE")
                    val frame = tick
                    val cellR = size.width / (B_COLS * 2.15f)

                    // Grid bubbles
                    for (r in 0 until B_ROWS) {
                        for (c in 0 until B_COLS) {
                            val idx = grid[r][c]
                            if (idx != -1) {
                                val xOff = if (r % 2 == 1) cellR else 0f
                                val cx = cellR * 1.15f + c * cellR * 2.05f + xOff
                                val cy = cellR * 1.15f + r * cellR * 1.80f
                                val col = bubblePalette[idx]
                                drawCircle(col, radius = cellR * 0.92f, center = Offset(cx, cy))
                                drawCircle(
                                    Color.White.copy(alpha = 0.35f),
                                    radius = cellR * 0.28f,
                                    center = Offset(cx - cellR * 0.28f, cy - cellR * 0.28f)
                                )
                            }
                        }
                    }

                    // Aim dotted line
                    val launcher = Offset(size.width * 0.5f, size.height * 0.90f)
                    val endX = launcher.x + cos(aimAngle) * size.height * 0.38f
                    val endY = launcher.y + sin(aimAngle) * size.height * 0.38f
                    drawLine(
                        color = Color.White.copy(alpha = 0.5f),
                        start = launcher,
                        end = Offset(endX, endY),
                        strokeWidth = 4f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 12f))
                    )

                    // Flying bubble
                    flying?.let { fb ->
                        val col = bubblePalette[fb.colorIdx]
                        drawCircle(
                            color = col,
                            radius = cellR * 0.92f,
                            center = Offset(fb.x * size.width, fb.y * size.height)
                        )
                    }

                    // Current & Next bubble at launcher
                    drawCircle(
                        color = bubblePalette[currentColor],
                        radius = cellR * 0.98f,
                        center = launcher
                    )
                    drawCircle(
                        color = bubblePalette[nextColor],
                        radius = cellR * 0.58f,
                        center = Offset(size.width * 0.14f, size.height * 0.92f)
                    )
                }
            }
        }
    }
}
