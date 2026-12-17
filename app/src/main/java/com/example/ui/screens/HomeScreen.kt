package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArcadiaStrings
import com.example.model.ArcadiaState
import com.example.model.GameId
import com.example.ui.components.ArcadiaSearchBar
import com.example.ui.components.CoinPill
import com.example.ui.components.GameGridCard
import com.example.ui.components.gameIconFor
import com.example.ui.theme.LocalArcadiaPalette
import java.util.Calendar

@Composable
fun HomeScreen(
    state: ArcadiaState,
    onOpenGame: (GameId) -> Unit,
    onSeeAllGames: () -> Unit,
    onCoinsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArcadiaPalette.current
    val lang = state.language
    var searchQuery by remember { mutableStateOf("") }
    val currentHour = remember { Calendar.getInstance().get(Calendar.HOUR_OF_DAY) }

    val popularGames = remember { GameId.entries.filter { it.isPopular } }
    val filteredGames = remember(searchQuery, lang) {
        if (searchQuery.isBlank()) popularGames
        else GameId.entries.filter {
            ArcadiaStrings.gameTitle(it, lang).contains(searchQuery.trim(), ignoreCase = true) ||
                ArcadiaStrings.gameSubtitle(it, lang).contains(searchQuery.trim(), ignoreCase = true)
        }
    }

    val isDailyDone = state.dailyChallengeCompletedDate == state.dailyChallenge.dateKey

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header: Arcadia title + subtitle + Coins pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ArcadiaStrings.appTitle(lang),
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = 30.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = palette.textPrimary
                    )
                    Text(
                        text = ArcadiaStrings.appSubtitle(lang),
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CoinPill(coins = state.coins, onClick = onCoinsClick)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(palette.surface.copy(alpha = 0.8f))
                            .border(1.dp, palette.border, RoundedCornerShape(50))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = null,
                            tint = Color(0xFFFF7A33),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = ArcadiaStrings.streakLabel(state.streakDays, lang),
                            color = palette.textSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Greeting micro-banner
        item {
            Text(
                text = ArcadiaStrings.greeting(currentHour, lang),
                style = MaterialTheme.typography.labelLarge,
                color = palette.accent
            )
        }

        // Search bar
        item {
            ArcadiaSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = ArcadiaStrings.searchGames(lang)
            )
        }

        // Daily Challenge Hero Card (only when not actively searching)
        if (searchQuery.isBlank()) {
            item {
                DailyChallengeHeroCard(
                    state = state,
                    isCompleted = isDailyDone,
                    onPlayClick = { onOpenGame(state.dailyChallenge.gameId) }
                )
            }
        }

        // Section header: Popular games + See all
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (searchQuery.isBlank()) ArcadiaStrings.popularGames(lang)
                    else ArcadiaStrings.categoryTitle(com.example.model.GameCategory.ALL, lang),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.textPrimary
                )
                Text(
                    text = ArcadiaStrings.seeAll(lang),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = palette.accent,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onSeeAllGames)
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("see_all_games_btn")
                )
            }
        }

        // 2-column Game Grid
        val rows = filteredGames.chunked(2)
        items(rows) { rowGames ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowGames.forEach { gameId ->
                    GameGridCard(
                        gameId = gameId,
                        lang = lang,
                        bestScore = state.highScores[gameId] ?: 0,
                        onClick = { onOpenGame(gameId) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowGames.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }

        // Recently Played Section
        if (searchQuery.isBlank()) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = ArcadiaStrings.recentlyPlayed(lang),
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                    color = palette.textPrimary
                )
            }

            if (state.recentGames.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(palette.surface.copy(alpha = 0.7f))
                            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
                            .padding(16.dp)
                    ) {
                        Text(
                            text = ArcadiaStrings.noRecentGames(lang),
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textSecondary
                        )
                    }
                }
            } else {
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(state.recentGames) { gameId ->
                            RecentGamePillCard(
                                gameId = gameId,
                                bestScore = state.highScores[gameId] ?: 0,
                                lang = lang,
                                onClick = { onOpenGame(gameId) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyChallengeHeroCard(
    state: ArcadiaState,
    isCompleted: Boolean,
    onPlayClick: () -> Unit
) {
    val palette = LocalArcadiaPalette.current
    val lang = state.language
    val challenge = state.dailyChallenge

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(14.dp, RoundedCornerShape(26.dp), ambientColor = palette.heroGradientEnd.copy(alpha = 0.45f))
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(palette.heroGradientStart, palette.heroGradientEnd)
                )
            )
            .clickable(onClick = onPlayClick)
            .testTag("daily_challenge_card")
    ) {
        // Concentric circles on trailing side matching reference style
        Canvas(modifier = Modifier.matchParentSize()) {
            val center = Offset(size.width * 0.80f, size.height * 0.50f)
            drawCircle(
                color = Color.White.copy(alpha = 0.14f),
                radius = size.height * 0.42f,
                center = center
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = size.height * 0.24f,
                center = center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.22f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = ArcadiaStrings.dailyChallengeTag(lang),
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.22f))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "+${challenge.rewardCoins}",
                        color = palette.coinGold,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
            }

            Text(
                text = if (isCompleted) {
                    ArcadiaStrings.dailyChallengeDone(lang)
                } else {
                    ArcadiaStrings.dailyChallengePrompt(challenge, lang)
                },
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = 23.sp,
                    fontWeight = FontWeight.ExtraBold,
                    lineHeight = 29.sp
                ),
                modifier = Modifier.fillMaxWidth(0.76f)
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White)
                    .clickable(onClick = onPlayClick)
                    .padding(horizontal = 18.dp, vertical = 9.dp)
                    .testTag("daily_challenge_play_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF0FA968),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Text(
                    text = ArcadiaStrings.playNow(lang),
                    color = palette.heroGradientStart,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                )
            }
        }
    }
}

@Composable
private fun RecentGamePillCard(
    gameId: GameId,
    bestScore: Int,
    lang: com.example.model.AppLanguage,
    onClick: () -> Unit
) {
    val palette = LocalArcadiaPalette.current
    Row(
        modifier = Modifier
            .width(195.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(palette.surface)
            .border(1.dp, palette.border, RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag("recent_game_${gameId.key}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Brush.linearGradient(listOf(gameId.gradientStart, gameId.gradientEnd))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = gameIconFor(gameId),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = ArcadiaStrings.gameTitle(gameId, lang),
                style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.sp),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = ArcadiaStrings.bestScoreLabel(bestScore, lang),
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary
            )
        }
        Icon(
            imageVector = Icons.Rounded.PlayArrow,
            contentDescription = null,
            tint = palette.accent,
            modifier = Modifier.size(20.dp)
        )
    }
}
