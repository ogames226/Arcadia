package com.example.data

import android.content.Context
import com.example.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

class ArcadiaStore(context: Context) {
    private val prefs = context.getSharedPreferences("arcadia_offline_store_v1", Context.MODE_PRIVATE)

    fun todayDateKey(): String {
        val cal = Calendar.getInstance()
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun yesterdayDateKey(): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, -1)
        return String.format(
            Locale.US,
            "%04d-%02d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun dailyChallengeFor(dateKey: String): DailyChallenge {
        val cal = Calendar.getInstance()
        val seed = cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR)
        val candidates = listOf(
            GameId.GAME_2048 to 600,
            GameId.SNAKE to 100,
            GameId.MEMORY to 180,
            GameId.XO to 100,
            GameId.SLIDING_PUZZLE to 150,
            GameId.ARABIC_QUIZ to 70,
            GameId.OBSTACLE_DODGE to 120,
            GameId.BRICK_BREAKER to 150,
            GameId.ROCK_PAPER_SCISSORS to 60,
            GameId.GUESS_NUMBER to 80,
            GameId.WORD_BUILDER to 80,
            GameId.BUBBLE_SHOOTER to 140
        )
        val index = kotlin.math.abs(seed) % candidates.size
        val (gameId, target) = candidates[index]
        return DailyChallenge(
            dateKey = dateKey,
            gameId = gameId,
            targetScore = target,
            rewardCoins = 150
        )
    }

    fun loadState(): ArcadiaState {
        val today = todayDateKey()
        val yesterday = yesterdayDateKey()

        val raw = prefs.getString("state_json", null)
        if (raw == null) {
            val initial = ArcadiaState(
                coins = 150,
                streakDays = 1,
                lastActiveDate = today,
                dailyChallenge = dailyChallengeFor(today)
            )
            saveState(initial)
            return initial
        }

        return try {
            val obj = JSONObject(raw)
            val coins = obj.optInt("coins", 150)
            val totalWins = obj.optInt("totalWins", 0)
            val totalPlayed = obj.optInt("totalGamesPlayed", 0)

            val highScores = mutableMapOf<GameId, Int>()
            obj.optJSONObject("highScores")?.let { hs ->
                for (g in GameId.entries) {
                    if (hs.has(g.key)) highScores[g] = hs.optInt(g.key, 0)
                }
            }

            val playCounts = mutableMapOf<GameId, Int>()
            obj.optJSONObject("playCounts")?.let { pc ->
                for (g in GameId.entries) {
                    if (pc.has(g.key)) playCounts[g] = pc.optInt(g.key, 0)
                }
            }

            val recentGames = mutableListOf<GameId>()
            obj.optJSONArray("recentGames")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val key = arr.optString(i)
                    GameId.entries.find { it.key == key }?.let { recentGames.add(it) }
                }
            }

            val achievements = mutableSetOf<AchievementId>()
            obj.optJSONArray("unlockedAchievements")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val name = arr.optString(i)
                    runCatching { AchievementId.valueOf(name) }.getOrNull()?.let { achievements.add(it) }
                }
            }

            val themes = mutableSetOf(AppThemeId.DARK_NEON, AppThemeId.PURPLE, AppThemeId.LIGHT)
            obj.optJSONArray("unlockedThemes")?.let { arr ->
                for (i in 0 until arr.length()) {
                    val name = arr.optString(i)
                    runCatching { AppThemeId.valueOf(name) }.getOrNull()?.let { themes.add(it) }
                }
            }

            val selectedTheme = runCatching {
                AppThemeId.valueOf(obj.optString("selectedTheme", AppThemeId.DARK_NEON.name))
            }.getOrDefault(AppThemeId.DARK_NEON)

            val lang = runCatching {
                AppLanguage.valueOf(obj.optString("language", AppLanguage.AR.name))
            }.getOrDefault(AppLanguage.AR)

            val lastDate = obj.optString("lastActiveDate", today)
            var streak = obj.optInt("streakDays", 1)
            if (lastDate != today) {
                streak = if (lastDate == yesterday) streak + 1 else 1
            }

            val state = ArcadiaState(
                coins = coins,
                highScores = highScores,
                playCounts = playCounts,
                totalWins = totalWins,
                totalGamesPlayed = totalPlayed,
                recentGames = recentGames,
                unlockedAchievements = achievements,
                unlockedThemes = themes,
                selectedTheme = selectedTheme,
                soundEnabled = obj.optBoolean("soundEnabled", true),
                vibrationEnabled = obj.optBoolean("vibrationEnabled", true),
                language = lang,
                streakDays = streak,
                lastActiveDate = today,
                dailyChallengeCompletedDate = obj.optString("dailyChallengeCompletedDate", ""),
                dailyChallenge = dailyChallengeFor(today)
            )
            if (lastDate != today) saveState(state)
            state
        } catch (_: Exception) {
            ArcadiaState(
                coins = 150,
                streakDays = 1,
                lastActiveDate = today,
                dailyChallenge = dailyChallengeFor(today)
            )
        }
    }

    fun saveState(state: ArcadiaState) {
        val obj = JSONObject().apply {
            put("coins", state.coins)
            put("totalWins", state.totalWins)
            put("totalGamesPlayed", state.totalGamesPlayed)
            put("selectedTheme", state.selectedTheme.name)
            put("soundEnabled", state.soundEnabled)
            put("vibrationEnabled", state.vibrationEnabled)
            put("language", state.language.name)
            put("streakDays", state.streakDays)
            put("lastActiveDate", state.lastActiveDate)
            put("dailyChallengeCompletedDate", state.dailyChallengeCompletedDate)

            put("highScores", JSONObject().apply {
                state.highScores.forEach { (k, v) -> put(k.key, v) }
            })
            put("playCounts", JSONObject().apply {
                state.playCounts.forEach { (k, v) -> put(k.key, v) }
            })
            put("recentGames", JSONArray().apply {
                state.recentGames.forEach { put(it.key) }
            })
            put("unlockedAchievements", JSONArray().apply {
                state.unlockedAchievements.forEach { put(it.name) }
            })
            put("unlockedThemes", JSONArray().apply {
                state.unlockedThemes.forEach { put(it.name) }
            })
        }
        prefs.edit().putString("state_json", obj.toString()).apply()
    }

    fun resetAll(): ArcadiaState {
        prefs.edit().clear().apply()
        val today = todayDateKey()
        val fresh = ArcadiaState(
            coins = 150,
            streakDays = 1,
            lastActiveDate = today,
            dailyChallenge = dailyChallengeFor(today)
        )
        saveState(fresh)
        return fresh
    }
}
