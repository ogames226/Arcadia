package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArcadiaStrings
import com.example.model.ArcadiaState
import com.example.model.GameCategory
import com.example.model.GameId
import com.example.ui.components.ArcadiaSearchBar
import com.example.ui.components.CoinPill
import com.example.ui.components.GameGridCard
import com.example.ui.theme.LocalArcadiaPalette

@Composable
fun GamesScreen(
    state: ArcadiaState,
    onOpenGame: (GameId) -> Unit,
    onCoinsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArcadiaPalette.current
    val lang = state.language
    var selectedCategory by remember { mutableStateOf(GameCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredGames = remember(selectedCategory, searchQuery, lang) {
        GameId.entries.filter { game ->
            val catMatch = selectedCategory == GameCategory.ALL || selectedCategory in game.categories
            val queryMatch = searchQuery.isBlank() ||
                ArcadiaStrings.gameTitle(game, lang).contains(searchQuery.trim(), ignoreCase = true) ||
                ArcadiaStrings.gameSubtitle(game, lang).contains(searchQuery.trim(), ignoreCase = true)
            catMatch && queryMatch
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = ArcadiaStrings.navGames(lang),
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary
                    )
                    Text(
                        text = if (lang == com.example.model.AppLanguage.AR) "12 لعبة سريعة أوفلاين" else "12 instant offline mini-games",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
                CoinPill(coins = state.coins, onClick = onCoinsClick)
            }
        }

        item {
            ArcadiaSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = ArcadiaStrings.searchGames(lang)
            )
        }

        item {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(GameCategory.entries) { category ->
                    val isSelected = selectedCategory == category
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .background(if (isSelected) palette.accent else palette.surface)
                            .border(
                                1.dp,
                                if (isSelected) palette.accent else palette.border,
                                RoundedCornerShape(50)
                            )
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("cat_${category.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ArcadiaStrings.categoryTitle(category, lang),
                            color = if (isSelected) Color.White else palette.textSecondary,
                            style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp)
                        )
                    }
                }
            }
        }

        if (filteredGames.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(palette.surface)
                        .border(1.dp, palette.border, RoundedCornerShape(20.dp))
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (lang == com.example.model.AppLanguage.AR) "لا توجد ألعاب مطابقة للبحث" else "No matching games found",
                        color = palette.textSecondary,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        } else {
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
        }
    }
}
