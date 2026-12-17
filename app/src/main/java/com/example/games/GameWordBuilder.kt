package com.example.games

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Backspace
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEngine
import com.example.data.WordBank
import com.example.model.AppLanguage
import com.example.ui.theme.LocalArcadiaPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GameWordBuilder(
    lang: AppLanguage,
    soundEngine: SoundEngine,
    onScoreChange: (Int) -> Unit,
    onFinish: (score: Int, won: Boolean) -> Unit
) {
    val palette = LocalArcadiaPalette.current
    val scope = rememberCoroutineScope()

    val puzzles = remember(lang) { WordBank.wordsFor(lang).shuffled().take(5) }
    var roundIdx by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var solvedCount by remember { mutableIntStateOf(0) }

    val currentPuzzle = puzzles[roundIdx]
    val targetChars = remember(roundIdx, lang) { currentPuzzle.word.toList() }
    var scrambledPool by remember(roundIdx, lang) {
        mutableStateOf(
            targetChars.mapIndexed { idx, ch -> idx to ch }.shuffled()
        )
    }
    var pickedIndices by remember(roundIdx, lang) { mutableStateOf<List<Int>>(emptyList()) }
    var feedbackColor by remember(roundIdx, lang) { mutableStateOf<Color?>(null) }

    fun nextRound() {
        if (roundIdx + 1 >= puzzles.size) {
            onFinish(score, solvedCount >= 3)
        } else {
            roundIdx++
        }
    }

    fun pickLetter(poolIdx: Int) {
        if (poolIdx in pickedIndices || feedbackColor != null) return
        soundEngine.tap()
        val nextPicked = pickedIndices + poolIdx
        pickedIndices = nextPicked

        if (nextPicked.size == targetChars.size) {
            val formed = nextPicked.map { idx -> scrambledPool[idx].second }.joinToString("")
            if (formed == currentPuzzle.word) {
                soundEngine.win()
                feedbackColor = Color(0xFF16A34A)
                solvedCount++
                score += 25
                onScoreChange(score)
                scope.launch {
                    delay(700)
                    nextRound()
                }
            } else {
                soundEngine.lose()
                feedbackColor = Color(0xFFDC2626)
                scope.launch {
                    delay(550)
                    pickedIndices = emptyList()
                    feedbackColor = null
                }
            }
        }
    }

    fun useHint() {
        if (feedbackColor != null) return
        soundEngine.tap()
        val nextPos = pickedIndices.size
        if (nextPos < targetChars.size) {
            val neededChar = targetChars[nextPos]
            val matchPoolIdx = scrambledPool.indices.firstOrNull { i ->
                i !in pickedIndices && scrambledPool[i].second == neededChar
            }
            if (matchPoolIdx != null) {
                pickLetter(matchPoolIdx)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (lang == AppLanguage.AR) "الكلمة ${roundIdx + 1} من ${puzzles.size}"
                else "Word ${roundIdx + 1} of ${puzzles.size}",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            TextButton(onClick = { nextRound() }) {
                Text(
                    text = if (lang == AppLanguage.AR) "تخطي" else "Skip",
                    color = palette.textSecondary
                )
            }
        }

        // Hint Card
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(palette.surface)
                .border(1.5.dp, palette.border, RoundedCornerShape(22.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.AR) "التلميح" else "Hint",
                style = MaterialTheme.typography.labelLarge,
                color = palette.accent
            )
            Text(
                text = if (lang == AppLanguage.AR) currentPuzzle.hintAr else currentPuzzle.hintEn,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = palette.textPrimary,
                textAlign = TextAlign.Center
            )
        }

        // Answer slots
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth()
        ) {
            for (pos in targetChars.indices) {
                val ch = pickedIndices.getOrNull(pos)?.let { scrambledPool[it].second.toString() } ?: ""
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(feedbackColor ?: palette.surfaceAlt)
                        .border(
                            1.5.dp,
                            if (ch.isNotEmpty()) palette.accent else palette.border,
                            RoundedCornerShape(14.dp)
                        )
                        .clickable(enabled = ch.isNotEmpty() && feedbackColor == null) {
                            pickedIndices = pickedIndices.take(pos)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = ch,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (feedbackColor != null) Color.White else palette.textPrimary
                    )
                }
            }
        }

        // Scrambled letter tiles
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            modifier = Modifier.fillMaxWidth()
        ) {
            scrambledPool.forEachIndexed { idx, (_, ch) ->
                val used = idx in pickedIndices
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (used) palette.surface.copy(alpha = 0.3f) else palette.accentSecondary)
                        .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                        .clickable(enabled = !used) { pickLetter(idx) },
                    contentAlignment = Alignment.Center
                ) {
                    if (!used) {
                        Text(
                            text = ch.toString(),
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }

        // Actions
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedButton(
                onClick = {
                    if (pickedIndices.isNotEmpty() && feedbackColor == null) {
                        soundEngine.tap()
                        pickedIndices = pickedIndices.dropLast(1)
                    }
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Rounded.Backspace, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (lang == AppLanguage.AR) "مسح" else "Undo")
            }
            Button(
                onClick = { useHint() },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = palette.accent)
            ) {
                Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = Color.White)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (lang == AppLanguage.AR) "كشف حرف" else "Hint",
                    color = Color.White
                )
            }
        }
    }
}
