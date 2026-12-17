package com.example.games

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.SoundEngine
import com.example.model.AppLanguage
import com.example.ui.theme.LocalArcadiaPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class MemoryCard(
    val id: Int,
    val pairId: Int,
    val icon: ImageVector,
    val color: Color,
    val revealed: Boolean = false,
    val matched: Boolean = false
)

private val memoryPairs = listOf(
    Icons.Rounded.Star to Color(0xFFFFD233),
    Icons.Rounded.Favorite to Color(0xFFFF4D94),
    Icons.Rounded.Bolt to Color(0xFF28B8FA),
    Icons.Rounded.RocketLaunch to Color(0xFFFF8C42),
    Icons.Rounded.Diamond to Color(0xFF9C47FF),
    Icons.Rounded.Pets to Color(0xFF18D96B),
    Icons.Rounded.MusicNote to Color(0xFF00E5FF),
    Icons.Rounded.LocalFireDepartment to Color(0xFFFF5E57)
)

private fun buildMemoryDeck(): List<MemoryCard> {
    val cards = mutableListOf<MemoryCard>()
    var idx = 0
    memoryPairs.forEachIndexed { pairId, (icon, color) ->
        cards.add(MemoryCard(idx++, pairId, icon, color))
        cards.add(MemoryCard(idx++, pairId, icon, color))
    }
    return cards.shuffled()
}

@Composable
fun GameMemory(
    lang: AppLanguage,
    soundEngine: SoundEngine,
    onScoreChange: (Int) -> Unit,
    onFinish: (score: Int, won: Boolean) -> Unit
) {
    val palette = LocalArcadiaPalette.current
    val scope = rememberCoroutineScope()

    var cards by remember { mutableStateOf(buildMemoryDeck()) }
    var firstIndex by remember { mutableStateOf<Int?>(null) }
    var isBusy by remember { mutableStateOf(false) }
    var moves by remember { mutableIntStateOf(0) }
    var matches by remember { mutableIntStateOf(0) }
    var score by remember { mutableIntStateOf(0) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    LaunchedEffect(finished) {
        while (!finished) {
            delay(1000)
            elapsedSec++
        }
    }

    fun onCardTap(index: Int) {
        if (isBusy || finished) return
        val card = cards[index]
        if (card.revealed || card.matched) return

        soundEngine.tap()
        cards = cards.mapIndexed { i, c -> if (i == index) c.copy(revealed = true) else c }

        val first = firstIndex
        if (first == null) {
            firstIndex = index
        } else {
            moves++
            val firstCard = cards[first]
            if (firstCard.pairId == card.pairId) {
                soundEngine.merge()
                matches++
                score += 30
                onScoreChange(score)
                cards = cards.mapIndexed { i, c ->
                    if (i == index || i == first) c.copy(matched = true) else c
                }
                firstIndex = null
                if (matches == memoryPairs.size) {
                    finished = true
                    val speedBonus = (120 - elapsedSec).coerceAtLeast(0)
                    val finalScore = score + speedBonus
                    onScoreChange(finalScore)
                    onFinish(finalScore, true)
                }
            } else {
                isBusy = true
                scope.launch {
                    delay(650)
                    cards = cards.mapIndexed { i, c ->
                        if (i == index || i == first) c.copy(revealed = false) else c
                    }
                    firstIndex = null
                    isBusy = false
                }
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
                text = if (lang == AppLanguage.AR) "الأزواج: $matches/${memoryPairs.size}" else "Pairs: $matches/${memoryPairs.size}",
                style = MaterialTheme.typography.titleMedium,
                color = palette.accent
            )
            Text(
                text = "${elapsedSec}s",
                style = MaterialTheme.typography.titleMedium,
                color = palette.textSecondary
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 380.dp)
                .aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            for (r in 0 until 4) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    for (c in 0 until 4) {
                        val idx = r * 4 + c
                        val card = cards[idx]
                        val showFace = card.revealed || card.matched
                        val cardScale by animateFloatAsState(
                            targetValue = if (showFace) 1f else 0.96f,
                            animationSpec = tween(180),
                            label = "cardScale"
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleX = cardScale
                                    scaleY = cardScale
                                }
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (showFace) {
                                        Brush.linearGradient(
                                            listOf(card.color, card.color.copy(alpha = 0.72f))
                                        )
                                    } else {
                                        Brush.linearGradient(
                                            listOf(palette.surfaceAlt, palette.surface)
                                        )
                                    }
                                )
                                .border(
                                    1.5.dp,
                                    if (card.matched) Color.White.copy(alpha = 0.8f) else palette.border,
                                    RoundedCornerShape(18.dp)
                                )
                                .clickable { onCardTap(idx) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (showFace) {
                                Icon(
                                    imageVector = card.icon,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            } else {
                                Text(
                                    text = "?",
                                    color = palette.textSecondary,
                                    style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
