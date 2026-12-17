package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

enum class AppLanguage {
    AR, EN
}

enum class AppThemeId(val priceCoins: Int, val isBaseTheme: Boolean) {
    DARK_NEON(0, true),
    PURPLE(0, true),
    LIGHT(0, true),
    CYBER_EMERALD(200, false),
    MIDNIGHT_GOLD(350, false),
    SUNSET_DRIVE(500, false)
}

enum class MainTab {
    HOME, GAMES, ACHIEVEMENTS, SETTINGS
}

enum class GameCategory {
    ALL, BRAIN, ARCADE, LUCK, TWO_PLAYER
}

enum class GameId(
    val key: String,
    val categories: List<GameCategory>,
    val gradientStart: Color,
    val gradientEnd: Color,
    val isPopular: Boolean
) {
    GAME_2048("2048", listOf(GameCategory.BRAIN), Card2048Start, Card2048End, true),
    SNAKE("snake", listOf(GameCategory.ARCADE), CardSnakeStart, CardSnakeEnd, true),
    MEMORY("memory", listOf(GameCategory.BRAIN), CardMemoryStart, CardMemoryEnd, true),
    XO("xo", listOf(GameCategory.BRAIN, GameCategory.TWO_PLAYER), CardXoStart, CardXoEnd, true),
    SLIDING_PUZZLE("puzzle", listOf(GameCategory.BRAIN), CardPuzzleStart, CardPuzzleEnd, true),
    ARABIC_QUIZ("quiz", listOf(GameCategory.BRAIN), CardQuizStart, CardQuizEnd, true),
    OBSTACLE_DODGE("dodge", listOf(GameCategory.ARCADE), CardDodgeStart, CardDodgeEnd, false),
    BRICK_BREAKER("brick", listOf(GameCategory.ARCADE), CardBrickStart, CardBrickEnd, false),
    ROCK_PAPER_SCISSORS("rps", listOf(GameCategory.LUCK, GameCategory.TWO_PLAYER), CardRpsStart, CardRpsEnd, false),
    GUESS_NUMBER("guess", listOf(GameCategory.LUCK, GameCategory.BRAIN), CardGuessStart, CardGuessEnd, false),
    WORD_BUILDER("word", listOf(GameCategory.BRAIN), CardWordStart, CardWordEnd, false),
    BUBBLE_SHOOTER("bubble", listOf(GameCategory.ARCADE), CardBubbleStart, CardBubbleEnd, false)
}

enum class AchievementId(
    val rewardCoins: Int,
    val badgeColor: Color
) {
    FIRST_WIN(50, Color(0xFFFFD233)),
    PLAY_10(80, Color(0xFF28B8FA)),
    PLAY_25(150, Color(0xFF9C47FF)),
    STREAK_3(100, Color(0xFFFF6E4A)),
    STREAK_7(250, Color(0xFFF0449B)),
    COINS_500(75, Color(0xFFFFB400)),
    MASTER_2048(120, Color(0xFFFF5959)),
    SNAKE_CHARMER(100, Color(0xFF18D96B)),
    QUIZ_GENIUS(120, Color(0xFFFFC107)),
    BRICK_LEGEND(100, Color(0xFFFF4D94)),
    BUBBLE_SNIPER(100, Color(0xFF7D6CFF)),
    ALL_ROUNDER(200, Color(0xFF00D2FF))
}

data class DailyChallenge(
    val dateKey: String,
    val gameId: GameId,
    val targetScore: Int,
    val rewardCoins: Int
)

data class GameSessionResult(
    val gameId: GameId,
    val score: Int,
    val won: Boolean,
    val coinsEarned: Int,
    val bestScore: Int,
    val isNewRecord: Boolean,
    val dailyChallengeCompletedNow: Boolean,
    val dailyBonusCoins: Int,
    val newlyUnlockedAchievements: List<AchievementId>
)

data class ArcadiaState(
    val coins: Int = 150,
    val highScores: Map<GameId, Int> = emptyMap(),
    val playCounts: Map<GameId, Int> = emptyMap(),
    val totalWins: Int = 0,
    val totalGamesPlayed: Int = 0,
    val recentGames: List<GameId> = emptyList(),
    val unlockedAchievements: Set<AchievementId> = emptySet(),
    val unlockedThemes: Set<AppThemeId> = setOf(AppThemeId.DARK_NEON, AppThemeId.PURPLE, AppThemeId.LIGHT),
    val selectedTheme: AppThemeId = AppThemeId.DARK_NEON,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val language: AppLanguage = AppLanguage.AR,
    val streakDays: Int = 1,
    val lastActiveDate: String = "",
    val dailyChallengeCompletedDate: String = "",
    val dailyChallenge: DailyChallenge
)
