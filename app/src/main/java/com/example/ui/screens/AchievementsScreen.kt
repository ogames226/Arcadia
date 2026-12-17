package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ArcadiaStrings
import com.example.model.AchievementId
import com.example.model.AppLanguage
import com.example.model.ArcadiaState
import com.example.ui.components.CoinPill
import com.example.ui.theme.LocalArcadiaPalette

private fun achievementIcon(id: AchievementId): ImageVector = when (id) {
    AchievementId.FIRST_WIN -> Icons.Rounded.EmojiEvents
    AchievementId.PLAY_10 -> Icons.Rounded.SportsEsports
    AchievementId.PLAY_25 -> Icons.Rounded.Bolt
    AchievementId.STREAK_3 -> Icons.Rounded.LocalFireDepartment
    AchievementId.STREAK_7 -> Icons.Rounded.Whatshot
    AchievementId.COINS_500 -> Icons.Rounded.MonetizationOn
    AchievementId.MASTER_2048 -> Icons.Rounded.GridOn
    AchievementId.SNAKE_CHARMER -> Icons.Rounded.Route
    AchievementId.QUIZ_GENIUS -> Icons.Rounded.Psychology
    AchievementId.BRICK_LEGEND -> Icons.Rounded.Dashboard
    AchievementId.BUBBLE_SNIPER -> Icons.Rounded.BubbleChart
    AchievementId.ALL_ROUNDER -> Icons.Rounded.Stars
}

@Composable
fun AchievementsScreen(
    state: ArcadiaState,
    onCoinsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalArcadiaPalette.current
    val lang = state.language
    val unlockedCount = state.unlockedAchievements.size
    val totalCount = AchievementId.entries.size

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = ArcadiaStrings.navAchievements(lang),
                        style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold),
                        color = palette.textPrimary
                    )
                    Text(
                        text = if (lang == AppLanguage.AR) {
                            "مفتوحة: $unlockedCount من $totalCount شارة"
                        } else {
                            "Unlocked: $unlockedCount of $totalCount badges"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary
                    )
                }
                CoinPill(coins = state.coins, onClick = onCoinsClick)
            }
        }

        // Progress summary card
        item {
            val progress = unlockedCount.toFloat() / totalCount.coerceAtLeast(1)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.surface)
                    .border(1.dp, palette.border, RoundedCornerShape(22.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (lang == AppLanguage.AR) "إحصائياتك" else "Your Stats",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.accent
                    )
                }
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = palette.accent,
                    trackColor = palette.surfaceAlt
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatMiniChip(
                        label = if (lang == AppLanguage.AR) "الألعاب" else "Played",
                        value = state.totalGamesPlayed.toString()
                    )
                    StatMiniChip(
                        label = if (lang == AppLanguage.AR) "الانتصارات" else "Wins",
                        value = state.totalWins.toString()
                    )
                    StatMiniChip(
                        label = if (lang == AppLanguage.AR) "السلسلة" else "Streak",
                        value = "${state.streakDays}d"
                    )
                }
            }
        }

        items(AchievementId.entries) { achievement ->
            val unlocked = achievement in state.unlockedAchievements
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(
                        if (unlocked) palette.surface
                        else palette.surface.copy(alpha = 0.55f)
                    )
                    .border(
                        1.dp,
                        if (unlocked) achievement.badgeColor.copy(alpha = 0.7f) else palette.border,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(14.dp)
                    .alpha(if (unlocked) 1f else 0.72f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(
                            if (unlocked) {
                                Brush.linearGradient(
                                    listOf(achievement.badgeColor, achievement.badgeColor.copy(alpha = 0.65f))
                                )
                            } else {
                                Brush.linearGradient(
                                    listOf(palette.surfaceAlt, palette.surfaceAlt)
                                )
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (unlocked) achievementIcon(achievement) else Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = if (unlocked) Color.White else palette.textSecondary,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = ArcadiaStrings.achievementTitle(achievement, lang),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = palette.textPrimary
                    )
                    Text(
                        text = ArcadiaStrings.achievementDesc(achievement, lang),
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                        color = palette.textSecondary
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(
                            if (unlocked) achievement.badgeColor.copy(alpha = 0.2f)
                            else palette.surfaceAlt
                        )
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = if (unlocked) {
                            if (lang == AppLanguage.AR) "مفتوح ✓" else "Earned ✓"
                        } else {
                            "+${achievement.rewardCoins}"
                        },
                        color = if (unlocked) achievement.badgeColor else palette.coinGold,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }
    }
}

@Composable
private fun StatMiniChip(label: String, value: String) {
    val palette = LocalArcadiaPalette.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            color = palette.textPrimary
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = palette.textSecondary
        )
    }
}
