package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.audio.SoundEngine
import com.example.data.ArcadiaStore
import com.example.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ArcadiaViewModel(application: Application) : AndroidViewModel(application) {
    private val store = ArcadiaStore(application)
    val soundEngine = SoundEngine(application)

    private val _state = MutableStateFlow(store.loadState())
    val state: StateFlow<ArcadiaState> = _state.asStateFlow()

    init {
        soundEngine.soundEnabled = _state.value.soundEnabled
        soundEngine.vibrationEnabled = _state.value.vibrationEnabled
    }

    fun setTheme(themeId: AppThemeId) {
        val current = _state.value
        if (themeId !in current.unlockedThemes) return
        soundEngine.tap()
        val updated = current.copy(selectedTheme = themeId)
        _state.value = updated
        store.saveState(updated)
    }

    fun unlockOrSelectTheme(themeId: AppThemeId): Boolean {
        val current = _state.value
        if (themeId in current.unlockedThemes) {
            setTheme(themeId)
            return true
        }
        if (current.coins < themeId.priceCoins) {
            soundEngine.lose()
            return false
        }
        soundEngine.coin()
        val updated = current.copy(
            coins = current.coins - themeId.priceCoins,
            unlockedThemes = current.unlockedThemes + themeId,
            selectedTheme = themeId
        )
        _state.value = updated
        store.saveState(updated)
        return true
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundEngine.soundEnabled = enabled
        if (enabled) soundEngine.tap()
        _state.update {
            val next = it.copy(soundEnabled = enabled)
            store.saveState(next)
            next
        }
    }

    fun setVibrationEnabled(enabled: Boolean) {
        soundEngine.vibrationEnabled = enabled
        if (enabled) soundEngine.vibrate(25)
        _state.update {
            val next = it.copy(vibrationEnabled = enabled)
            store.saveState(next)
            next
        }
    }

    fun setLanguage(language: AppLanguage) {
        soundEngine.tap()
        _state.update {
            val next = it.copy(language = language)
            store.saveState(next)
            next
        }
    }

    fun resetAllData() {
        soundEngine.tap()
        val fresh = store.resetAll()
        soundEngine.soundEnabled = fresh.soundEnabled
        soundEngine.vibrationEnabled = fresh.vibrationEnabled
        _state.value = fresh
    }

    fun recordGameResult(gameId: GameId, score: Int, won: Boolean): GameSessionResult {
        val current = _state.value
        val prevBest = current.highScores[gameId] ?: 0
        val isNewRecord = score > prevBest
        val newBest = maxOf(prevBest, score)

        val newHighScores = current.highScores.toMutableMap().apply { put(gameId, newBest) }
        val newPlayCounts = current.playCounts.toMutableMap().apply {
            put(gameId, (this[gameId] ?: 0) + 1)
        }
        val newRecent = (listOf(gameId) + current.recentGames.filter { it != gameId }).take(5)
        val totalPlayed = current.totalGamesPlayed + 1
        val totalWins = current.totalWins + if (won) 1 else 0

        // Base coin reward from score & win
        val baseCoins = (if (won) 20 else 8) + (score / 25).coerceIn(0, 45) + (if (isNewRecord && score > 0) 15 else 0)

        // Check Daily Challenge completion
        val today = store.todayDateKey()
        val daily = current.dailyChallenge
        val alreadyDailyDone = current.dailyChallengeCompletedDate == today
        val completedDailyNow = !alreadyDailyDone && daily.gameId == gameId && score >= daily.targetScore
        val dailyBonus = if (completedDailyNow) daily.rewardCoins else 0

        var runningCoins = current.coins + baseCoins + dailyBonus

        // Evaluate Achievements
        val newlyUnlocked = mutableListOf<AchievementId>()
        val unlocked = current.unlockedAchievements.toMutableSet()

        fun check(id: AchievementId, condition: Boolean) {
            if (condition && id !in unlocked) {
                unlocked.add(id)
                newlyUnlocked.add(id)
                runningCoins += id.rewardCoins
            }
        }

        check(AchievementId.FIRST_WIN, totalWins >= 1)
        check(AchievementId.PLAY_10, totalPlayed >= 10)
        check(AchievementId.PLAY_25, totalPlayed >= 25)
        check(AchievementId.STREAK_3, current.streakDays >= 3)
        check(AchievementId.STREAK_7, current.streakDays >= 7)
        check(AchievementId.COINS_500, runningCoins >= 500)
        check(AchievementId.MASTER_2048, (newHighScores[GameId.GAME_2048] ?: 0) >= 1000)
        check(AchievementId.SNAKE_CHARMER, (newHighScores[GameId.SNAKE] ?: 0) >= 150)
        check(AchievementId.QUIZ_GENIUS, (newHighScores[GameId.ARABIC_QUIZ] ?: 0) >= 80)
        check(AchievementId.BRICK_LEGEND, (newHighScores[GameId.BRICK_BREAKER] ?: 0) >= 200)
        check(AchievementId.BUBBLE_SNIPER, (newHighScores[GameId.BUBBLE_SHOOTER] ?: 0) >= 180)
        check(AchievementId.ALL_ROUNDER, newPlayCounts.keys.size >= 8)

        val updatedState = current.copy(
            coins = runningCoins,
            highScores = newHighScores,
            playCounts = newPlayCounts,
            totalWins = totalWins,
            totalGamesPlayed = totalPlayed,
            recentGames = newRecent,
            unlockedAchievements = unlocked,
            dailyChallengeCompletedDate = if (completedDailyNow) today else current.dailyChallengeCompletedDate
        )
        _state.value = updatedState
        store.saveState(updatedState)

        if (won || completedDailyNow || newlyUnlocked.isNotEmpty()) {
            soundEngine.win()
        } else {
            soundEngine.lose()
        }

        return GameSessionResult(
            gameId = gameId,
            score = score,
            won = won,
            coinsEarned = baseCoins,
            bestScore = newBest,
            isNewRecord = isNewRecord,
            dailyChallengeCompletedNow = completedDailyNow,
            dailyBonusCoins = dailyBonus,
            newlyUnlockedAchievements = newlyUnlocked
        )
    }
}
