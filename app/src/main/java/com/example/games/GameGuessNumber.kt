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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEngine
import com.example.model.AppLanguage
import com.example.ui.theme.LocalArcadiaPalette
import kotlin.math.abs
import kotlin.random.Random

@Composable
fun GameGuessNumber(
    lang: AppLanguage,
    soundEngine: SoundEngine,
    onScoreChange: (Int) -> Unit,
    onFinish: (score: Int, won: Boolean) -> Unit
) {
    val palette = LocalArcadiaPalette.current

    var maxRange by remember { mutableIntStateOf(100) }
    var secret by remember { mutableIntStateOf(Random.nextInt(1, maxRange + 1)) }
    var inputText by remember { mutableStateOf("") }
    var attemptsLeft by remember { mutableIntStateOf(7) }
    var hintText by remember {
        mutableStateOf(
            if (lang == AppLanguage.AR) "خمّن رقماً بين 1 و $maxRange" else "Guess a number between 1 and $maxRange"
        )
    }
    var history by remember { mutableStateOf<List<Pair<Int, String>>>(emptyList()) }
    var finished by remember { mutableStateOf(false) }

    fun resetWithRange(newMax: Int) {
        maxRange = newMax
        secret = Random.nextInt(1, newMax + 1)
        inputText = ""
        attemptsLeft = if (newMax <= 50) 6 else if (newMax <= 100) 7 else 9
        history = emptyList()
        finished = false
        hintText = if (lang == AppLanguage.AR) "خمّن رقماً بين 1 و $newMax" else "Guess between 1 and $newMax"
    }

    fun submitGuess() {
        if (finished) return
        val guess = inputText.toIntOrNull() ?: return
        if (guess < 1 || guess > maxRange) return
        inputText = ""

        if (guess == secret) {
            soundEngine.win()
            finished = true
            val pts = (attemptsLeft * 20 + (maxRange / 5)).coerceAtLeast(30)
            onScoreChange(pts)
            onFinish(pts, true)
            return
        }

        attemptsLeft--
        val diff = abs(guess - secret)
        val dirHint = if (guess < secret) {
            if (lang == AppLanguage.AR) "أعلى ⬆️" else "Higher ⬆️"
        } else {
            if (lang == AppLanguage.AR) "أقل ⬇️" else "Lower ⬇️"
        }
        val tempHint = when {
            diff <= 5 -> if (lang == AppLanguage.AR) "قريب جداً! 🔥" else "Very close! 🔥"
            diff <= 15 -> if (lang == AppLanguage.AR) "دافئ ☀️" else "Warm ☀️"
            else -> if (lang == AppLanguage.AR) "بعيد ❄️" else "Cold ❄️"
        }
        val msg = "$dirHint • $tempHint"
        hintText = msg
        history = listOf(guess to msg) + history

        if (attemptsLeft <= 0) {
            soundEngine.lose()
            finished = true
            hintText = if (lang == AppLanguage.AR) "الرقم السري كان $secret" else "Secret was $secret"
            onFinish(10, false)
        } else {
            soundEngine.tap()
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Range selector
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(50, 100, 500).forEach { r ->
                val sel = maxRange == r
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (sel) palette.accent else palette.surface)
                        .border(1.dp, if (sel) palette.accent else palette.border, RoundedCornerShape(14.dp))
                        .clickable {
                            soundEngine.tap()
                            resetWithRange(r)
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("1–$r", color = if (sel) Color.White else palette.textSecondary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Hint & input display
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(palette.surface)
                .border(1.5.dp, palette.border, RoundedCornerShape(22.dp))
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = if (lang == AppLanguage.AR) "المحاولات المتبقية: $attemptsLeft" else "Attempts left: $attemptsLeft",
                style = MaterialTheme.typography.labelLarge,
                color = palette.accent
            )
            Text(
                text = if (inputText.isEmpty()) "___" else inputText,
                fontSize = 38.sp,
                fontWeight = FontWeight.ExtraBold,
                color = palette.textPrimary
            )
            Text(
                text = hintText,
                style = MaterialTheme.typography.titleMedium,
                color = palette.coinGold,
                textAlign = TextAlign.Center
            )
        }

        // Recent guesses strip
        if (history.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                history.take(3).forEach { (g, h) ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(palette.surfaceAlt)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text("$g ($h)", style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                    }
                }
            }
        }

        // Custom numeric keypad
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            val keys = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("⌫", "0", "✓")
            )
            Column(
                modifier = Modifier.fillMaxWidth().widthIn(max = 340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                keys.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { key ->
                            val isSubmit = key == "✓"
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (isSubmit) palette.accent else palette.surface)
                                    .border(1.dp, palette.border, RoundedCornerShape(16.dp))
                                    .clickable {
                                        when (key) {
                                            "⌫" -> if (inputText.isNotEmpty()) inputText = inputText.dropLast(1)
                                            "✓" -> submitGuess()
                                            else -> if (inputText.length < 3) inputText += key
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = key,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isSubmit) Color.White else palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
