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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEngine
import com.example.data.QuizBank
import com.example.model.AppLanguage
import com.example.ui.theme.LocalArcadiaPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GameArabicQuiz(
    lang: AppLanguage,
    soundEngine: SoundEngine,
    onScoreChange: (Int) -> Unit,
    onFinish: (score: Int, won: Boolean) -> Unit
) {
    val palette = LocalArcadiaPalette.current
    val scope = rememberCoroutineScope()

    val roundQuestions = remember { QuizBank.allQuestions.shuffled().take(10) }
    var currentIndex by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var timeLeft by remember { mutableIntStateOf(15) }
    var finished by remember { mutableStateOf(false) }

    val q = roundQuestions[currentIndex]

    fun advanceOrFinish() {
        if (currentIndex + 1 >= roundQuestions.size) {
            finished = true
            onFinish(score, correctCount >= 6)
        } else {
            currentIndex++
            selectedOption = null
            timeLeft = 15
        }
    }

    LaunchedEffect(currentIndex, selectedOption, finished) {
        if (selectedOption == null && !finished) {
            while (timeLeft > 0 && selectedOption == null) {
                delay(1000)
                timeLeft--
            }
            if (timeLeft == 0 && selectedOption == null) {
                soundEngine.lose()
                selectedOption = -1
                delay(900)
                advanceOrFinish()
            }
        }
    }

    fun pickOption(optIdx: Int) {
        if (selectedOption != null || finished) return
        selectedOption = optIdx
        val isCorrect = optIdx == q.correctIndex
        if (isCorrect) {
            soundEngine.coin()
            correctCount++
            score += 10 + (timeLeft / 3)
            onScoreChange(score)
        } else {
            soundEngine.lose()
        }
        scope.launch {
            delay(850)
            advanceOrFinish()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Progress + Timer
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(palette.accent.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = q.category,
                        color = palette.accent,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Text(
                    text = if (lang == AppLanguage.AR) "سؤال ${currentIndex + 1} / ${roundQuestions.size}"
                    else "Q ${currentIndex + 1} / ${roundQuestions.size}",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary
                )
                Text(
                    text = "${timeLeft}s",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                    color = if (timeLeft <= 5) Color(0xFFFF5252) else palette.coinGold
                )
            }

            LinearProgressIndicator(
                progress = { timeLeft / 15f },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (timeLeft <= 5) Color(0xFFFF5252) else palette.accent,
                trackColor = palette.surfaceAlt
            )
        }

        // Question Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(palette.surface)
                .border(1.5.dp, palette.border, RoundedCornerShape(24.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = q.question,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 30.sp
                ),
                color = palette.textPrimary,
                textAlign = TextAlign.Center
            )
        }

        // Options
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            q.options.forEachIndexed { idx, opt ->
                val isSelected = selectedOption == idx
                val isCorrect = idx == q.correctIndex
                val bgColor = when {
                    selectedOption == null -> palette.surface
                    isCorrect -> Color(0xFF16A34A)
                    isSelected -> Color(0xFFDC2626)
                    else -> palette.surface.copy(alpha = 0.6f)
                }
                val textColor = if (selectedOption != null && (isCorrect || isSelected)) Color.White else palette.textPrimary

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(18.dp))
                        .background(bgColor)
                        .border(1.5.dp, palette.border, RoundedCornerShape(18.dp))
                        .clickable(enabled = selectedOption == null) { pickOption(idx) }
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = textColor,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
