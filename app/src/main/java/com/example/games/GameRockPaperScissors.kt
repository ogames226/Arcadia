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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundEngine
import com.example.model.AppLanguage
import com.example.ui.theme.LocalArcadiaPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

private enum class RpsChoice(val emoji: String) {
    ROCK("✊"), PAPER("✋"), SCISSORS("✌️")
}

@Composable
fun GameRockPaperScissors(
    lang: AppLanguage,
    soundEngine: SoundEngine,
    onScoreChange: (Int) -> Unit,
    onFinish: (score: Int, won: Boolean) -> Unit
) {
    val palette = LocalArcadiaPalette.current
    val scope = rememberCoroutineScope()

    var twoPlayer by remember { mutableStateOf(false) }
    var p1Choice by remember { mutableStateOf<RpsChoice?>(null) }
    var p2Choice by remember { mutableStateOf<RpsChoice?>(null) }
    var waitingP2 by remember { mutableStateOf(false) }
    var p1Score by remember { mutableIntStateOf(0) }
    var p2Score by remember { mutableIntStateOf(0) }
    var round by remember { mutableIntStateOf(1) }
    var statusText by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }

    fun choiceName(c: RpsChoice): String = when (c) {
        RpsChoice.ROCK -> if (lang == AppLanguage.AR) "حجر" else "Rock"
        RpsChoice.PAPER -> if (lang == AppLanguage.AR) "ورقة" else "Paper"
        RpsChoice.SCISSORS -> if (lang == AppLanguage.AR) "مقص" else "Scissors"
    }

    fun resolveRound(c1: RpsChoice, c2: RpsChoice) {
        val result = when {
            c1 == c2 -> 0
            (c1 == RpsChoice.ROCK && c2 == RpsChoice.SCISSORS) ||
                (c1 == RpsChoice.PAPER && c2 == RpsChoice.ROCK) ||
                (c1 == RpsChoice.SCISSORS && c2 == RpsChoice.PAPER) -> 1
            else -> -1
        }
        if (result == 1) {
            soundEngine.coin()
            p1Score++
            statusText = if (lang == AppLanguage.AR) "فزت بهذه الجولة!" else "Player 1 wins round!"
        } else if (result == -1) {
            soundEngine.lose()
            p2Score++
            statusText = if (lang == AppLanguage.AR) {
                if (twoPlayer) "فاز اللاعب 2!" else "فاز الجهاز!"
            } else {
                if (twoPlayer) "Player 2 wins round!" else "AI wins round!"
            }
        } else {
            soundEngine.tap()
            statusText = if (lang == AppLanguage.AR) "تعادل!" else "Draw!"
        }
        onScoreChange(p1Score * 25)

        busy = true
        scope.launch {
            delay(1000)
            if (round >= 5 || p1Score == 3 || p2Score == 3) {
                val totalPts = p1Score * 25 + if (p1Score > p2Score) 30 else 0
                onScoreChange(totalPts)
                onFinish(totalPts, p1Score >= p2Score)
            } else {
                round++
                p1Choice = null
                p2Choice = null
                waitingP2 = false
                statusText = ""
            }
            busy = false
        }
    }

    fun onPick(choice: RpsChoice) {
        if (busy) return
        soundEngine.tap()
        if (!twoPlayer) {
            p1Choice = choice
            val ai = RpsChoice.entries[Random.nextInt(3)]
            p2Choice = ai
            resolveRound(choice, ai)
        } else {
            if (!waitingP2) {
                p1Choice = choice
                waitingP2 = true
            } else {
                p2Choice = choice
                waitingP2 = false
                resolveRound(p1Choice!!, choice)
            }
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Mode switcher
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            listOf(false to (if (lang == AppLanguage.AR) "ضد الجهاز" else "vs AI"), true to (if (lang == AppLanguage.AR) "لاعبين" else "2 Players")).forEach { (is2p, label) ->
                val sel = twoPlayer == is2p
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (sel) palette.accent else palette.surface)
                        .border(1.dp, if (sel) palette.accent else palette.border, RoundedCornerShape(14.dp))
                        .clickable {
                            twoPlayer = is2p
                            p1Score = 0
                            p2Score = 0
                            round = 1
                            p1Choice = null
                            p2Choice = null
                            waitingP2 = false
                            statusText = ""
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = if (sel) Color.White else palette.textSecondary, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Scoreboard
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(palette.surface)
                .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (lang == AppLanguage.AR) "أنت / ل1" else "You / P1", color = palette.textSecondary)
                Text("$p1Score", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF18D96B))
            }
            Text(
                text = if (lang == AppLanguage.AR) "جولة $round / 5" else "Round $round/5",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (twoPlayer) (if (lang == AppLanguage.AR) "لاعب 2" else "Player 2")
                    else (if (lang == AppLanguage.AR) "الجهاز" else "AI"),
                    color = palette.textSecondary
                )
                Text("$p2Score", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFF4D94))
            }
        }

        // Duel Arena
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(palette.surfaceAlt)
                        .border(1.5.dp, palette.border, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (waitingP2) "🔒" else (p1Choice?.emoji ?: "❔"),
                        fontSize = 42.sp
                    )
                }
                Text("VS", style = MaterialTheme.typography.titleLarge, color = palette.accent)
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(palette.surfaceAlt)
                        .border(1.5.dp, palette.border, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = p2Choice?.emoji ?: "❔", fontSize = 42.sp)
                }
            }

            Text(
                text = when {
                    statusText.isNotEmpty() -> statusText
                    waitingP2 -> if (lang == AppLanguage.AR) "الآن دور اللاعب 2 (اختر سراً)" else "Player 2 pick secretly"
                    else -> if (lang == AppLanguage.AR) "اختر حركتك!" else "Pick your move!"
                },
                style = MaterialTheme.typography.titleMedium,
                color = palette.textPrimary
            )
        }

        // Choice Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RpsChoice.entries.forEach { choice ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.surface)
                        .border(1.5.dp, palette.border, RoundedCornerShape(20.dp))
                        .clickable { onPick(choice) }
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(choice.emoji, fontSize = 36.sp)
                    Text(choiceName(choice), style = MaterialTheme.typography.labelLarge, color = palette.textPrimary)
                }
            }
        }
    }
}
