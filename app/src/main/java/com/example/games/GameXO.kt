package com.example.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEngine
import com.example.model.AppLanguage
import com.example.ui.theme.LocalArcadiaPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private enum class XoMode { EASY, MEDIUM, HARD, TWO_PLAYER }

@Composable
fun GameXO(
    lang: AppLanguage,
    soundEngine: SoundEngine,
    onScoreChange: (Int) -> Unit,
    onFinish: (score: Int, won: Boolean) -> Unit
) {
    val palette = LocalArcadiaPalette.current
    val scope = rememberCoroutineScope()

    var mode by remember { mutableStateOf(XoMode.MEDIUM) }
    var board by remember { mutableStateOf(List(9) { "" }) }
    var currentTurn by remember { mutableStateOf("X") }
    var winLine by remember { mutableStateOf<List<Int>?>(null) }
    var isThinking by remember { mutableStateOf(false) }
    var roundOver by remember { mutableStateOf(false) }

    fun resetBoard(newMode: XoMode = mode) {
        mode = newMode
        board = List(9) { "" }
        currentTurn = "X"
        winLine = null
        isThinking = false
        roundOver = false
    }

    fun finishCheck(updatedBoard: List<String>, lastPlayer: String): Boolean {
        val line = findXoWinLine(updatedBoard)
        if (line != null) {
            winLine = line
            roundOver = true
            val won = when (mode) {
                XoMode.TWO_PLAYER -> true
                else -> lastPlayer == "X"
            }
            val pts = when {
                !won -> 15
                mode == XoMode.HARD -> 140
                mode == XoMode.MEDIUM -> 100
                mode == XoMode.EASY -> 70
                else -> 90
            }
            onScoreChange(pts)
            scope.launch {
                delay(550)
                onFinish(pts, won)
            }
            return true
        }
        if (updatedBoard.none { it.isEmpty() }) {
            roundOver = true
            val pts = 40
            onScoreChange(pts)
            scope.launch {
                delay(550)
                onFinish(pts, false)
            }
            return true
        }
        return false
    }

    fun handleTap(idx: Int) {
        if (roundOver || isThinking || board[idx].isNotEmpty()) return
        soundEngine.tap()
        val afterHuman = board.mapIndexed { i, v -> if (i == idx) currentTurn else v }
        board = afterHuman
        if (finishCheck(afterHuman, currentTurn)) return

        if (mode == XoMode.TWO_PLAYER) {
            currentTurn = if (currentTurn == "X") "O" else "X"
        } else {
            currentTurn = "O"
            isThinking = true
            scope.launch {
                delay(280)
                val aiIdx = pickAiMove(afterHuman, mode)
                if (aiIdx >= 0) {
                    soundEngine.pop()
                    val afterAi = afterHuman.mapIndexed { i, v -> if (i == aiIdx) "O" else v }
                    board = afterAi
                    if (!finishCheck(afterAi, "O")) {
                        currentTurn = "X"
                    }
                }
                isThinking = false
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        // Difficulty / Mode Selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            XoMode.entries.forEach { m ->
                val label = when (m) {
                    XoMode.EASY -> if (lang == AppLanguage.AR) "سهل" else "Easy"
                    XoMode.MEDIUM -> if (lang == AppLanguage.AR) "متوسط" else "Medium"
                    XoMode.HARD -> if (lang == AppLanguage.AR) "مستحيل" else "Hard"
                    XoMode.TWO_PLAYER -> if (lang == AppLanguage.AR) "لاعبين" else "2P"
                }
                val selected = mode == m
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (selected) palette.accent else palette.surface)
                        .border(1.dp, if (selected) palette.accent else palette.border, RoundedCornerShape(14.dp))
                        .clickable {
                            soundEngine.tap()
                            resetBoard(m)
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        color = if (selected) Color.White else palette.textSecondary,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Turn indicator
        Text(
            text = if (mode == XoMode.TWO_PLAYER) {
                if (lang == AppLanguage.AR) "دور اللاعب: $currentTurn" else "Player $currentTurn's Turn"
            } else {
                if (currentTurn == "X") {
                    if (lang == AppLanguage.AR) "دورك (X)" else "Your Turn (X)"
                } else {
                    if (lang == AppLanguage.AR) "يفكر الجهاز (O)..." else "AI Thinking (O)..."
                }
            },
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = if (currentTurn == "X") Color(0xFFFF648B) else Color(0xFF28B8FA)
        )

        // 3x3 Board
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 350.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.surface)
                    .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (r in 0 until 3) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        for (c in 0 until 3) {
                            val idx = r * 3 + c
                            val mark = board[idx]
                            val isWinCell = winLine?.contains(idx) == true
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        if (isWinCell) palette.accent.copy(alpha = 0.25f)
                                        else palette.surfaceAlt
                                    )
                                    .border(
                                        1.5.dp,
                                        if (isWinCell) palette.accent else palette.border,
                                        RoundedCornerShape(18.dp)
                                    )
                                    .clickable { handleTap(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = mark,
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (mark == "X") Color(0xFFFF648B) else Color(0xFF28B8FA)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private val xoWinLines = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
    listOf(0, 4, 8), listOf(2, 4, 6)
)

private fun findXoWinLine(board: List<String>): List<Int>? {
    return xoWinLines.firstOrNull { (a, b, c) ->
        board[a].isNotEmpty() && board[a] == board[b] && board[b] == board[c]
    }
}

private fun pickAiMove(board: List<String>, mode: XoMode): Int {
    val empty = board.indices.filter { board[it].isEmpty() }
    if (empty.isEmpty()) return -1

    return when (mode) {
        XoMode.EASY -> empty[Random.nextInt(empty.size)]
        XoMode.MEDIUM -> {
            // Win if possible, block if needed, else 60% smart / 40% random
            findWinningSpot(board, "O")?.let { return it }
            findWinningSpot(board, "X")?.let { return it }
            if (Random.nextFloat() < 0.6f && board[4].isEmpty()) return 4
            empty[Random.nextInt(empty.size)]
        }
        XoMode.HARD -> bestMinimaxMove(board)
        XoMode.TWO_PLAYER -> -1
    }
}

private fun findWinningSpot(board: List<String>, player: String): Int? {
    for (i in board.indices) {
        if (board[i].isEmpty()) {
            val test = board.toMutableList().apply { this[i] = player }
            if (findXoWinLine(test) != null) return i
        }
    }
    return null
}

private fun bestMinimaxMove(board: List<String>): Int {
    var bestScore = Int.MIN_VALUE
    var bestMove = -1
    for (i in board.indices) {
        if (board[i].isEmpty()) {
            val next = board.toMutableList().apply { this[i] = "O" }
            val score = minimax(next, 0, false)
            if (score > bestScore) {
                bestScore = score
                bestMove = i
            }
        }
    }
    return bestMove
}

private fun minimax(board: MutableList<String>, depth: Int, isMax: Boolean): Int {
    val winLine = findXoWinLine(board)
    if (winLine != null) {
        return if (board[winLine[0]] == "O") 10 - depth else depth - 10
    }
    if (board.none { it.isEmpty() }) return 0

    return if (isMax) {
        var best = Int.MIN_VALUE
        for (i in board.indices) {
            if (board[i].isEmpty()) {
                board[i] = "O"
                best = maxOf(best, minimax(board, depth + 1, false))
                board[i] = ""
            }
        }
        best
    } else {
        var best = Int.MAX_VALUE
        for (i in board.indices) {
            if (board[i].isEmpty()) {
                board[i] = "X"
                best = minOf(best, minimax(board, depth + 1, true))
                board[i] = ""
            }
        }
        best
    }
}
