package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.games.*
import com.example.model.AppLanguage
import com.example.model.GameId
import com.example.model.GameSessionResult
import com.example.model.MainTab
import com.example.ui.components.ArcadiaBackground
import com.example.ui.components.FloatingBottomNav
import com.example.ui.screens.*
import com.example.ui.theme.ArcadiaTheme
import com.example.viewmodel.ArcadiaViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ArcadiaRootApp()
        }
    }
}

@Composable
fun ArcadiaRootApp(viewModel: ArcadiaViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showSplash by remember { mutableStateOf(true) }
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var activeGame by remember { mutableStateOf<GameId?>(null) }
    var gameNonce by remember { mutableIntStateOf(0) }
    var currentScore by remember { mutableIntStateOf(0) }
    var pendingResult by remember { mutableStateOf<GameSessionResult?>(null) }

    LaunchedEffect(Unit) {
        delay(850)
        showSplash = false
    }

    val layoutDir = if (state.language == AppLanguage.AR) LayoutDirection.Rtl else LayoutDirection.Ltr

    ArcadiaTheme(themeId = state.selectedTheme) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
            Box(modifier = Modifier.fillMaxSize()) {
                val openGame = activeGame
                if (openGame != null) {
                    BackHandler {
                        viewModel.soundEngine.tap()
                        pendingResult = null
                        activeGame = null
                    }

                    GameScaffold(
                        gameId = openGame,
                        lang = state.language,
                        score = currentScore,
                        bestScore = state.highScores[openGame] ?: 0,
                        soundEnabled = state.soundEnabled,
                        onToggleSound = { viewModel.setSoundEnabled(!state.soundEnabled) },
                        onRestart = {
                            viewModel.soundEngine.tap()
                            pendingResult = null
                            currentScore = 0
                            gameNonce++
                        },
                        onBack = {
                            viewModel.soundEngine.tap()
                            pendingResult = null
                            activeGame = null
                        }
                    ) {
                        key(openGame, gameNonce) {
                            val finishHandler: (Int, Boolean) -> Unit = { score, won ->
                                if (pendingResult == null) {
                                    currentScore = score
                                    pendingResult = viewModel.recordGameResult(openGame, score, won)
                                }
                            }
                            when (openGame) {
                                GameId.GAME_2048 -> Game2048(
                                    lang = state.language,
                                    soundEngine = viewModel.soundEngine,
                                    onScoreChange = { currentScore = it },
                                    onFinish = finishHandler
                                )
                                GameId.SNAKE -> GameSnake(
                                    lang = state.language,
                                    soundEngine = viewModel.soundEngine,
                                    onScoreChange = { currentScore = it },
                                    onFinish = finishHandler
                                )
                                GameId.MEMORY -> GameMemory(
                                    lang = state.language,
                                    soundEngine = viewModel.soundEngine,
                                    onScoreChange = { currentScore = it },
                                    onFinish = finishHandler
                                )
                                GameId.XO -> GameXO(
                                    lang = state.language,
                                    soundEngine = viewModel.soundEngine,
                                    onScoreChange = { currentScore = it },
                                    onFinish = finishHandler
                                )
                                GameId.SLIDING_PUZZLE -> GameSlidingPuzzle(
                                    lang = state.language,
                                    soundEngine = viewModel.soundEngine,
                                    onScoreChange = { currentScore = it },
                                    onFinish = finishHandler
                                )
                                GameId.ARABIC_QUIZ -> GameArabicQuiz(
                                    lang = state.language,
                                    soundEngine = viewModel.soundEngine,
                                    onScoreChange = { currentScore = it },
                                    onFinish = finishHandler
                                )
                                GameId.OBSTACLE_DODGE -> GameObstacleDodge(
                                    lang = state.language,
                                    soundEngine = viewModel.soundEngine,
                                    onScoreChange = { currentScore = it },
                                    onFinish = finishHandler
                                )
                                GameId.BRICK_BREAKER -> GameBrickBreaker(
                                    lang = state.language,
                                    soundEngine = viewModel.soundEngine,
                                    onScoreChange = { currentScore = it },
                                    onFinish = finishHandler
                                )
                                GameId.ROCK_PAPER_SCISSORS -> GameRockPaperScissors(
                                    lang = state.language,
                                    soundEngine = viewModel.soundEngine,
                                    onScoreChange = { currentScore = it },
                                    onFinish = finishHandler
                                )
                                GameId.GUESS_NUMBER -> GameGuessNumber(
                                    lang = state.language,
                                    soundEngine = viewModel.soundEngine,
                                    onScoreChange = { currentScore = it },
                                    onFinish = finishHandler
                                )
                                GameId.WORD_BUILDER -> GameWordBuilder(
                                    lang = state.language,
                                    soundEngine = viewModel.soundEngine,
                                    onScoreChange = { currentScore = it },
                                    onFinish = finishHandler
                                )
                                GameId.BUBBLE_SHOOTER -> GameBubbleShooter(
                                    lang = state.language,
                                    soundEngine = viewModel.soundEngine,
                                    onScoreChange = { currentScore = it },
                                    onFinish = finishHandler
                                )
                            }
                        }
                    }

                    pendingResult?.let { result ->
                        GameResultOverlay(
                            result = result,
                            lang = state.language,
                            onPlayAgain = {
                                viewModel.soundEngine.tap()
                                pendingResult = null
                                currentScore = 0
                                gameNonce++
                            },
                            onBackHome = {
                                viewModel.soundEngine.tap()
                                pendingResult = null
                                activeGame = null
                            }
                        )
                    }
                } else {
                    if (currentTab != MainTab.HOME) {
                        BackHandler { currentTab = MainTab.HOME }
                    }

                    ArcadiaBackground {
                        Crossfade(
                            targetState = currentTab,
                            animationSpec = tween(220),
                            label = "tabCrossfade"
                        ) { tab ->
                            val launchGame: (GameId) -> Unit = { id ->
                                viewModel.soundEngine.tap()
                                currentScore = 0
                                pendingResult = null
                                gameNonce++
                                activeGame = id
                            }
                            when (tab) {
                                MainTab.HOME -> HomeScreen(
                                    state = state,
                                    onOpenGame = launchGame,
                                    onSeeAllGames = {
                                        viewModel.soundEngine.tap()
                                        currentTab = MainTab.GAMES
                                    },
                                    onCoinsClick = {
                                        viewModel.soundEngine.tap()
                                        currentTab = MainTab.SETTINGS
                                    }
                                )
                                MainTab.GAMES -> GamesScreen(
                                    state = state,
                                    onOpenGame = launchGame,
                                    onCoinsClick = {
                                        viewModel.soundEngine.tap()
                                        currentTab = MainTab.SETTINGS
                                    }
                                )
                                MainTab.ACHIEVEMENTS -> AchievementsScreen(
                                    state = state,
                                    onCoinsClick = {
                                        viewModel.soundEngine.tap()
                                        currentTab = MainTab.SETTINGS
                                    }
                                )
                                MainTab.SETTINGS -> SettingsScreen(
                                    state = state,
                                    onUnlockOrSelectTheme = { viewModel.unlockOrSelectTheme(it) },
                                    onSoundToggle = { viewModel.setSoundEnabled(it) },
                                    onVibrationToggle = { viewModel.setVibrationEnabled(it) },
                                    onLanguageChange = { viewModel.setLanguage(it) },
                                    onResetData = { viewModel.resetAllData() }
                                )
                            }
                        }

                        FloatingBottomNav(
                            selectedTab = currentTab,
                            lang = state.language,
                            onSelect = {
                                viewModel.soundEngine.tap()
                                currentTab = it
                            },
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }
                }

                ArcadiaSplashOverlay(
                    visible = showSplash,
                    lang = state.language
                )
            }
        }
    }
}
