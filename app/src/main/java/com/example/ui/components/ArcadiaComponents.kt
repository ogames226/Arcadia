package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArcadiaStrings
import com.example.model.AppLanguage
import com.example.model.GameId
import com.example.model.MainTab
import com.example.ui.theme.LocalArcadiaPalette
import java.text.NumberFormat
import java.util.Locale

fun gameIconFor(id: GameId): ImageVector = when (id) {
    GameId.GAME_2048 -> Icons.Rounded.GridView
    GameId.SNAKE -> Icons.Rounded.Route
    GameId.MEMORY -> Icons.Rounded.Style
    GameId.XO -> Icons.Rounded.Close
    GameId.SLIDING_PUZZLE -> Icons.Rounded.Extension
    GameId.ARABIC_QUIZ -> Icons.Rounded.Quiz
    GameId.OBSTACLE_DODGE -> Icons.Rounded.RocketLaunch
    GameId.BRICK_BREAKER -> Icons.Rounded.Dashboard
    GameId.ROCK_PAPER_SCISSORS -> Icons.Rounded.BackHand
    GameId.GUESS_NUMBER -> Icons.Rounded.Pin
    GameId.WORD_BUILDER -> Icons.Rounded.Spellcheck
    GameId.BUBBLE_SHOOTER -> Icons.Rounded.BubbleChart
}

@Composable
fun ArcadiaBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalArcadiaPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.accentSecondary.copy(alpha = if (palette.isDark) 0.16f else 0.08f),
                        Color.Transparent
                    ),
                    center = Offset(size.width * 0.5f, size.height * 0.22f),
                    radius = size.width * 0.8f
                ),
                center = Offset(size.width * 0.5f, size.height * 0.22f),
                radius = size.width * 0.8f
            )
        }
        content()
    }
}

@Composable
fun CoinPill(
    coins: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArcadiaPalette.current
    val formatted = NumberFormat.getNumberInstance(Locale.US).format(coins)
    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(palette.surfaceAlt.copy(alpha = 0.85f))
            .border(1.dp, palette.border, RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .testTag("coin_pill"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFFFE45E), palette.coinGold)
                    )
                )
        )
        Text(
            text = formatted,
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 14.sp
            ),
            color = palette.textPrimary
        )
    }
}

@Composable
fun ArcadiaSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalArcadiaPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(50.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(palette.surface.copy(alpha = 0.9f))
            .border(1.dp, palette.border, RoundedCornerShape(25.dp))
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = placeholder,
            tint = palette.textSecondary,
            modifier = Modifier.size(20.dp)
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (query.isEmpty()) {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textSecondary.copy(alpha = 0.8f)
                )
            }
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = palette.textPrimary,
                    fontSize = 15.sp
                ),
                cursorBrush = SolidColor(palette.accent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input")
            )
        }
        if (query.isNotEmpty()) {
            IconButton(
                onClick = { onQueryChange("") },
                modifier = Modifier.testTag("clear_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Clear",
                    tint = palette.textSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun GameGridCard(
    gameId: GameId,
    lang: AppLanguage,
    bestScore: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = ArcadiaStrings.gameTitle(gameId, lang)
    val playText = ArcadiaStrings.playLabel(lang)
    val icon = gameIconFor(gameId)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(142.dp)
            .shadow(8.dp, RoundedCornerShape(22.dp), ambientColor = gameId.gradientEnd.copy(alpha = 0.35f))
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.linearGradient(
                    colors = listOf(gameId.gradientStart, gameId.gradientEnd)
                )
            )
            .clickable(onClick = onClick)
            .testTag("game_card_${gameId.key}")
    ) {
        // Concentric glowing rings on top-end corner matching reference image
        Canvas(modifier = Modifier.fillMaxSize()) {
            val ringCenter = Offset(size.width * 0.84f, size.height * 0.18f)
            drawCircle(
                color = Color.White.copy(alpha = 0.16f),
                radius = size.minDimension * 0.36f,
                center = ringCenter
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = size.minDimension * 0.22f,
                center = ringCenter
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                if (bestScore > 0) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color.Black.copy(alpha = 0.22f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "★ $bestScore",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    color = Color.White,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.24f))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = playText,
                        color = Color.White,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            letterSpacing = 0.4.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun FloatingBottomNav(
    selectedTab: MainTab,
    lang: AppLanguage,
    onSelect: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArcadiaPalette.current
    val items = listOf(
        Triple(MainTab.HOME, Icons.Rounded.Home, ArcadiaStrings.navHome(lang)),
        Triple(MainTab.GAMES, Icons.Rounded.SportsEsports, ArcadiaStrings.navGames(lang)),
        Triple(MainTab.ACHIEVEMENTS, Icons.Rounded.EmojiEvents, ArcadiaStrings.navAchievements(lang)),
        Triple(MainTab.SETTINGS, Icons.Rounded.Settings, ArcadiaStrings.navSettings(lang))
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 18.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .shadow(16.dp, RoundedCornerShape(34.dp), ambientColor = Color.Black.copy(alpha = 0.45f))
                .clip(RoundedCornerShape(34.dp))
                .background(palette.navBarBg)
                .border(1.dp, palette.border, RoundedCornerShape(34.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (tab, icon, label) ->
                val isSelected = selectedTab == tab
                val bgColor by animateColorAsState(
                    targetValue = if (isSelected) palette.accent else palette.surfaceAlt.copy(alpha = 0.65f),
                    animationSpec = spring(),
                    label = "navBg"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) Color.White else palette.textSecondary,
                    label = "navTint"
                )
                val pillWidth by animateDpAsState(
                    targetValue = if (isSelected) 92.dp else 48.dp,
                    animationSpec = spring(),
                    label = "navWidth"
                )

                Row(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .widthIn(min = pillWidth)
                        .clip(RoundedCornerShape(24.dp))
                        .background(bgColor)
                        .clickable { onSelect(tab) }
                        .padding(horizontal = if (isSelected) 12.dp else 0.dp)
                        .testTag("nav_${tab.name.lowercase()}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                    if (isSelected) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            color = Color.White,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
