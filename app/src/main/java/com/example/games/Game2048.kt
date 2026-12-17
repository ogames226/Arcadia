package com.example.games

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEngine
import com.example.model.AppLanguage
import com.example.ui.theme.LocalArcadiaPalette
import kotlin.math.abs
import kotlin.random.Random

private enum class Dir2048 { UP, DOWN, LEFT, RIGHT }

@Composable
fun Game2048(
    lang: AppLanguage,
    soundEngine: SoundEngine,
    onScoreChange: (Int) -> Unit,
    onFinish: (score: Int, won: Boolean) -> Unit
) {
    val palette = LocalArcadiaPalette.current
    var board by remember { mutableStateOf(createInitial2048Board()) }
    var score by remember { mutableIntStateOf(0) }
    var hasEnded by remember { mutableStateOf(false) }

    fun applyMove(dir: Dir2048) {
        if (hasEnded) return
        val (nextBoard, gained, moved) = move2048(board, dir)
        if (!moved) return
        if (gained > 0) soundEngine.merge() else soundEngine.tap()
        val withSpawn = spawnTile2048(nextBoard)
        board = withSpawn
        score += gained
        onScoreChange(score)

        val reached2048 = withSpawn.any { row -> row.any { it >= 2048 } }
        if (reached2048) {
            hasEnded = true
            onFinish(score, true)
        } else if (!canMove2048(withSpawn)) {
            hasEnded = true
            onFinish(score, score >= 500)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = if (lang == AppLanguage.AR) "اسحب في أي اتجاه لدمج الأرقام المتشابهة" else "Swipe in any direction to merge matching tiles",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary
        )

        // Force LTR on game board so physical left/right swipes match column indices
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            var dragX by remember { mutableFloatStateOf(0f) }
            var dragY by remember { mutableFloatStateOf(0f) }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 370.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.surface)
                    .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = {
                                dragX = 0f
                                dragY = 0f
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragX += dragAmount.x
                                dragY += dragAmount.y
                            },
                            onDragEnd = {
                                if (abs(dragX) > 36f || abs(dragY) > 36f) {
                                    if (abs(dragX) > abs(dragY)) {
                                        applyMove(if (dragX > 0) Dir2048.RIGHT else Dir2048.LEFT)
                                    } else {
                                        applyMove(if (dragY > 0) Dir2048.DOWN else Dir2048.UP)
                                    }
                                }
                            }
                        )
                    }
                    .padding(10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (r in 0 until 4) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (c in 0 until 4) {
                                val value = board[r][c]
                                val tileColor by animateColorAsState(
                                    targetValue = tileColor2048(value, palette.surfaceAlt),
                                    label = "tileColor"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(tileColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (value > 0) {
                                        Text(
                                            text = value.toString(),
                                            color = if (value <= 4) Color(0xFF1F1638) else Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = when {
                                                value >= 1024 -> 20.sp
                                                value >= 100 -> 24.sp
                                                else -> 28.sp
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Accessible touch D-pad for quick taps
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilledTonalIconButton(onClick = { applyMove(Dir2048.UP) }) {
                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Up")
                }
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    FilledTonalIconButton(onClick = { applyMove(Dir2048.LEFT) }) {
                        Icon(Icons.Rounded.KeyboardArrowLeft, contentDescription = "Left")
                    }
                    FilledTonalIconButton(onClick = { applyMove(Dir2048.DOWN) }) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Down")
                    }
                    FilledTonalIconButton(onClick = { applyMove(Dir2048.RIGHT) }) {
                        Icon(Icons.Rounded.KeyboardArrowRight, contentDescription = "Right")
                    }
                }
            }
        }
    }
}

private fun tileColor2048(value: Int, emptyColor: Color): Color = when (value) {
    0 -> emptyColor
    2 -> Color(0xFFFFE7D1)
    4 -> Color(0xFFFFD0A8)
    8 -> Color(0xFFFF9F5A)
    16 -> Color(0xFFFF7A45)
    32 -> Color(0xFFFA4E5E)
    64 -> Color(0xFFE62E78)
    128 -> Color(0xFF9C47FF)
    256 -> Color(0xFF7D3BFF)
    512 -> Color(0xFF28B8FA)
    1024 -> Color(0xFF00C9A7)
    else -> Color(0xFFFFD233)
}

private fun createInitial2048Board(): List<List<Int>> {
    val empty = List(4) { List(4) { 0 } }
    return spawnTile2048(spawnTile2048(empty))
}

private fun spawnTile2048(board: List<List<Int>>): List<List<Int>> {
    val empties = mutableListOf<Pair<Int, Int>>()
    for (r in 0 until 4) for (c in 0 until 4) if (board[r][c] == 0) empties.add(r to c)
    if (empties.isEmpty()) return board
    val (r, c) = empties[Random.nextInt(empties.size)]
    val value = if (Random.nextFloat() < 0.9f) 2 else 4
    return board.mapIndexed { ri, row ->
        if (ri != r) row else row.mapIndexed { ci, cell -> if (ci == c) value else cell }
    }
}

private fun slideRowLeft(row: List<Int>): Pair<List<Int>, Int> {
    val nonZero = row.filter { it != 0 }.toMutableList()
    val merged = mutableListOf<Int>()
    var gained = 0
    var i = 0
    while (i < nonZero.size) {
        if (i + 1 < nonZero.size && nonZero[i] == nonZero[i + 1]) {
            val v = nonZero[i] * 2
            merged.add(v)
            gained += v
            i += 2
        } else {
            merged.add(nonZero[i])
            i += 1
        }
    }
    while (merged.size < 4) merged.add(0)
    return merged to gained
}

private fun move2048(board: List<List<Int>>, dir: Dir2048): Triple<List<List<Int>>, Int, Boolean> {
    var totalGain = 0
    val next = MutableList(4) { MutableList(4) { 0 } }

    when (dir) {
        Dir2048.LEFT -> {
            for (r in 0 until 4) {
                val (res, g) = slideRowLeft(board[r])
                totalGain += g
                next[r] = res.toMutableList()
            }
        }
        Dir2048.RIGHT -> {
            for (r in 0 until 4) {
                val (res, g) = slideRowLeft(board[r].reversed())
                totalGain += g
                next[r] = res.reversed().toMutableList()
            }
        }
        Dir2048.UP -> {
            for (c in 0 until 4) {
                val col = List(4) { r -> board[r][c] }
                val (res, g) = slideRowLeft(col)
                totalGain += g
                for (r in 0 until 4) next[r][c] = res[r]
            }
        }
        Dir2048.DOWN -> {
            for (c in 0 until 4) {
                val col = List(4) { r -> board[3 - r][c] }
                val (res, g) = slideRowLeft(col)
                totalGain += g
                val rev = res.reversed()
                for (r in 0 until 4) next[r][c] = rev[r]
            }
        }
    }

    val moved = next != board
    return Triple(next.map { it.toList() }, totalGain, moved)
}

private fun canMove2048(board: List<List<Int>>): Boolean {
    for (r in 0 until 4) {
        for (c in 0 until 4) {
            if (board[r][c] == 0) return true
            if (r + 1 < 4 && board[r][c] == board[r + 1][c]) return true
            if (c + 1 < 4 && board[r][c] == board[r][c + 1]) return true
        }
    }
    return false
}
