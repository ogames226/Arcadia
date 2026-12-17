package com.example.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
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
import kotlin.math.abs
import kotlin.random.Random

private fun createSolvablePuzzle(): List<Int> {
    val grid = MutableList(16) { if (it == 15) 0 else it + 1 }
    var emptyIdx = 15
    var prevIdx = -1
    repeat(110) {
        val r = emptyIdx / 4
        val c = emptyIdx % 4
        val neighbors = mutableListOf<Int>()
        if (r > 0) neighbors.add((r - 1) * 4 + c)
        if (r < 3) neighbors.add((r + 1) * 4 + c)
        if (c > 0) neighbors.add(r * 4 + (c - 1))
        if (c < 3) neighbors.add(r * 4 + (c + 1))
        val candidates = neighbors.filter { it != prevIdx }
        val pick = candidates[Random.nextInt(candidates.size)]
        grid[emptyIdx] = grid[pick]
        grid[pick] = 0
        prevIdx = emptyIdx
        emptyIdx = pick
    }
    return grid.toList()
}

private fun isPuzzleSolved(tiles: List<Int>): Boolean {
    for (i in 0 until 15) if (tiles[i] != i + 1) return false
    return tiles[15] == 0
}

@Composable
fun GameSlidingPuzzle(
    lang: AppLanguage,
    soundEngine: SoundEngine,
    onScoreChange: (Int) -> Unit,
    onFinish: (score: Int, won: Boolean) -> Unit
) {
    val palette = LocalArcadiaPalette.current
    var tiles by remember { mutableStateOf(createSolvablePuzzle()) }
    var moves by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var solved by remember { mutableStateOf(false) }

    LaunchedEffect(solved) {
        while (!solved) {
            delay(1000)
            elapsedSec++
        }
    }

    fun tapTile(index: Int) {
        if (solved || tiles[index] == 0) return
        val emptyIdx = tiles.indexOf(0)
        val r1 = index / 4
        val c1 = index % 4
        val r2 = emptyIdx / 4
        val c2 = emptyIdx % 4
        if (abs(r1 - r2) + abs(c1 - c2) == 1) {
            soundEngine.tap()
            val next = tiles.toMutableList()
            next[emptyIdx] = next[index]
            next[index] = 0
            tiles = next
            moves++
            val currentScore = (300 - moves * 2).coerceAtLeast(30)
            onScoreChange(currentScore)
            if (isPuzzleSolved(next)) {
                solved = true
                val finalScore = (350 - moves - elapsedSec).coerceAtLeast(80)
                onScoreChange(finalScore)
                onFinish(finalScore, true)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                .padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (lang == AppLanguage.AR) "الحركات: $moves" else "Moves: $moves",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            Text(
                text = if (lang == AppLanguage.AR) "الوقت: ${elapsedSec}ث" else "Time: ${elapsedSec}s",
                style = MaterialTheme.typography.titleMedium,
                color = palette.accent
            )
        }

        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 360.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(palette.surface)
                    .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
                    .padding(10.dp),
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
                            val idx = r * 4 + c
                            val num = tiles[idx]
                            val inPlace = num == idx + 1
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (num == 0) {
                                            Brush.linearGradient(listOf(palette.bgBottom, palette.bgBottom))
                                        } else if (inPlace) {
                                            Brush.linearGradient(listOf(Color(0xFF18D96B), Color(0xFF00B8A9)))
                                        } else {
                                            Brush.linearGradient(listOf(Color(0xFF28B8FA), Color(0xFF3B74FF)))
                                        }
                                    )
                                    .clickable(enabled = num != 0) { tapTile(idx) },
                                contentAlignment = Alignment.Center
                            ) {
                                if (num != 0) {
                                    Text(
                                        text = num.toString(),
                                        color = Color.White,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = if (lang == AppLanguage.AR) "اضغط على أي قطعة بجانب الفراغ لتحريكها" else "Tap any tile next to the empty space to slide it",
            style = MaterialTheme.typography.bodyMedium,
            color = palette.textSecondary
        )
    }
}
